package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class CompanionTest {
    private val homes = mapOf("joca" to "a1_taverna", "salua" to "b1_gruta",
        "berta" to "c1_javali", "elias" to "c1_igreja")

    private fun recruit(c: CampaignContent, store: SaveStore? = null): GameSession {
        val game = TestKit.newSession(n = 4, content = c, store = store)
        val s = game.state
        val id = s.allyProfile()!!.npc
        val scene = homes.getValue(id)
        s.sceneId = scene
        s.sceneVisits[scene] = 1
        s.flags.remove("antes_recife_inimigo")
        game.setActive(0)
        assertTrue(runCatching { game.inviteAlly(id) }.exceptionOrNull() is RuleViolation)
        val topics = game.engine.availableTopics(s, c.npc(id))
        topics.take(2).forEach { game.talkTopic(id, it.id) }
        if (id == "salua") {
            game.choose("prometer")
            game.roll(List(game.engine.pendingD20Count(s, "pc0")) { 20 }, "pc0")
        } else game.askFavor(id, Favor.SEGREDO)
        game.setActive(1)
        assertNotNull(s.inviteBlocked(id))
        game.setActive(0)
        game.inviteAlly(id)
        assertEquals(4, s.characters.size)
        assertEquals(id, s.travelAlly()?.npc)
        assertTrue(runCatching { game.inviteAlly(id) }.exceptionOrNull() is RuleViolation)
        return game
    }

    @Test fun quatroConvitesReaisBackupEPartida() {
        for (c in TestKit.all) {
            val store = SaveStore(TestKit.tempDir(), c)
            val game = recruit(c, store)
            val s = game.state
            val ally = s.travelAlly()!!
            game.state = store.importBackup(store.exportBackup(s.id))
            assertEquals(s.companionBond, game.state.companionBond)
            assertTrue(Prompts.context(game.engine, game.state).contains("ACOMPANHA O GRUPO"))
            val dest = ally.comments.keys.first()
            game.engine.enterScene(game.state, dest, mutableListOf())
            assertTrue(game.state.log.any { it.text == ally.comments[dest] })
            game.dismissAlly()
            assertNull(game.state.travelAlly())
            assertTrue(store.load(game.state.id).companionLeft)
            assertNotNull(game.state.inviteBlocked(ally.npc))
        }
    }

    @Test fun apoioUmaVezMesmoRestaurandoCombate() {
        for (c in TestKit.all) {
            val game = recruit(c)
            val s = game.state
            val ally = s.travelAlly()!!
            val hero = s.activeCharacter
            hero.hp = 1
            s.combat = CombatState(c.encounters.first().id)
            s.phase = Phase.COMBATE
            assertNotNull(game.engine.allySupport(s))
            when (ally.npc) {
                "berta" -> assertEquals(5, hero.hp)
                "salua" -> assertEquals(4, hero.hp)
                else -> assertTrue(hero.has(Condition.AJUDADO))
            }
            assertNull(game.engine.allySupport(s.deepCopy()))
            assertTrue(runCatching { game.dismissAlly() }.exceptionOrNull() is RuleViolation)
        }
    }

    @Test fun combateRealRegistraComentarioSemMudarIniciativa() {
        val game = recruit(TestKit.content)
        game.choose("briga")
        val cs = game.state.combat!!
        assertTrue(cs.allyActed)
        assertEquals(4, cs.order.count { it.isPlayer })
        assertEquals(1, cs.log.count { it.contains(game.state.travelAlly()!!.battle) })
    }

    @Test fun discordanciaSemDuplicacaoERuptura() {
        val game = recruit(TestKit.content)
        val s = game.state
        repeat(2) { game.engine.applyEffects(s, listOf(Effect.SetFlag("segredo_guardado")), "segredo", mutableListOf()) }
        assertEquals(1, s.companionBond!!.objections)
        game.engine.applyEffects(s, listOf(Effect.SetFlag("vendeu_pedra")), "venda", mutableListOf())
        assertNull(s.travelAlly())
        assertTrue(s.companionLeft)
        assertEquals(listOf("join", "warning", "left"), s.chronicle.filter { it.kind == MemoryKind.ALLY }.map { it.result })
    }
}
