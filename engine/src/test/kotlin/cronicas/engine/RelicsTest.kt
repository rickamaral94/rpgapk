package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class RelicsTest {
    private fun visitSeller(game: GameSession, set: RelicSet) {
        game.state.sceneId = game.engine.content.scenes.first { set.merchant in it.npcs }.id
    }

    @Test fun oitoConjuntosPrecoPistasEBackup() {
        assertEquals(16, relics.size)
        for (c in TestKit.all) {
            val sets = relicSets.filter { it.campaign == c.id }
            assertEquals(2, sets.size)
            for (set in sets) {
                val store = SaveStore(TestKit.tempDir(), c)
                val game = TestKit.newSession(content = c, store = store)
                val s = game.state
                val hero = s.activeCharacter
                val defense = Calc.defense(hero)
                val skill = Calc.skillBonus(hero, set.first)
                val before = hero.gold
                visitSeller(game, set)
                s.deed(set.merchant, hero.id, "ajuda", 1)
                val offer = game.engine.relicOffers(s, set.merchant).single { it.relic.family == set }
                assertEquals(offer.relic.basePrice - 1, offer.price)
                game.acquireRelic(offer.relic.id)
                assertEquals(before - offer.price, hero.gold)
                assertEquals(skill + 1, Calc.skillBonus(hero, set.first))
                assertTrue(runCatching { game.acquireRelic(offer.relic.id) }.exceptionOrNull() is RuleViolation)
                s.sceneId = c.scene(set.scene).id
                s.clues.remove(set.clue)
                assertNull(s.cacheHere())
                s.clues.add(c.clue(set.clue).id)
                val gem = s.cacheHere()!!
                assertEquals(set, gem.family)
                game.acquireRelic(gem.id)
                assertNull(s.cacheHere())
                assertEquals(set, hero.completeSet())
                assertEquals(2, hero.relicBonus(set.second))
                assertEquals(defense + (if (set.bonus == PairBonus.GUARD) 1 else 0), Calc.defense(hero))
                val copy = store.importBackup(store.exportBackup(s.id))
                assertEquals(set, copy.activeCharacter.completeSet())
                assertEquals(2, copy.chronicle.count { it.kind == MemoryKind.RELIC })
                assertNull(copy.cacheHere())
                game.changeRelic(hero.id, gem.id, s.characters[1].id)
                assertNull(hero.completeSet())
                assertEquals(defense, Calc.defense(hero))
                assertEquals(0, hero.relicBonus(set.second))
                assertEquals(1, s.characters[1].itemCount(gem.id))
                assertNull(s.characters[1].worn(JewelSlot.CHARM))
                assertNull(s.cacheHere())
            }
        }
    }

    @Test fun compraInvalidaNaoGastaESubstituicaoNaoAcumula() {
        val game = TestKit.newSession()
        val s = game.state
        val hero = s.activeCharacter
        val set = relicSets.first()
        val id = Relic(set, JewelSlot.BROOCH).id
        assertTrue(runCatching { game.acquireRelic(id) }.exceptionOrNull() is RuleViolation)
        visitSeller(game, set)
        hero.gold = 1
        assertTrue(runCatching { game.acquireRelic(id) }.exceptionOrNull() is RuleViolation)
        assertEquals(1, hero.gold)
        hero.gold = 15
        game.acquireRelic(id)
        val other = game.engine.relicOffers(s, set.merchant).single().relic
        game.acquireRelic(other.id)
        assertEquals(1, hero.relicBonus(set.first))
        assertEquals(0, hero.relicBonus(other.skill))
        game.changeRelic(hero.id, other.id)
        assertEquals(0, hero.relicBonus(set.first))
        assertEquals(1, hero.relicBonus(other.skill))
        game.changeRelic(hero.id, other.id)
        assertNull(hero.worn(JewelSlot.BROOCH))
    }

    @Test fun rolagemUsaPecaDeQuemRolaEBloqueiaTrocaDuranteTeste() {
        val game = TestKit.newSession()
        val s = game.state
        val set = relicSets.first()
        visitSeller(game, set)
        game.setActive(1)
        val hero = s.activeCharacter
        val id = Relic(set, JewelSlot.BROOCH).id
        game.acquireRelic(id)
        game.setActive(0)
        game.engine.proposeFreeCheck(s, set.first, null, Rules.Dificuldade.MEDIA, "Observar", "Percepção")
        assertTrue(runCatching { game.changeRelic(hero.id, id) }.exceptionOrNull() is RuleViolation)
        game.roll(List(game.engine.pendingD20Count(s, hero.id)) { 12 }, hero.id)
        assertEquals(12 + Calc.skillBonus(hero, set.first), s.lastCheck!!.total)
        assertTrue(s.lastCheck!!.bonusParts.contains("relíquias +1"))
    }

    @Test fun iniciativaDoConjuntoEAplicadaUmaVez() {
        val game = TestKit.newSession()
        val s = game.state
        val set = relicSets[1]
        visitSeller(game, set)
        game.acquireRelic(Relic(set, JewelSlot.BROOCH).id)
        s.sceneId = set.scene
        s.clues.add(set.clue)
        game.acquireRelic(s.cacheHere()!!.id)
        val twin = s.deepCopy()
        val hero = s.activeCharacter.id
        twin.activeCharacter.wornRelics.clear()
        fun initiative(st: CampaignState): Int {
            GameEngine(TestKit.content, DefaultRng(70L)).combat.start(st, "e_briga", mutableListOf())
            return st.combat!!.order.single { it.id == hero }.initiative
        }
        assertEquals(initiative(twin) + 2, initiative(s))
        assertTrue(runCatching { game.changeRelic(hero, Relic(set, JewelSlot.BROOCH).id) }.exceptionOrNull() is RuleViolation)
    }
}
