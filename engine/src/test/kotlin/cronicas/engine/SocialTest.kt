package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class SocialTest {
    private fun gameAt(scene: String): GameSession {
        val content = TestKit.all.single { c -> c.scenes.any { it.id == scene } }
        val game = TestKit.newSession(content = content)
        game.state.sceneId = scene
        game.state.sceneVisits[scene] = 1
        game.setActive(0)
        return game
    }

    @Test fun quatroConfidenciasSemRecompensaDuplicada() {
        for ((scene, id, choice) in listOf(Triple("a1_taverna", "joca", "observar_rosa"),
            Triple("b1_taverna", "joca", "ouvir_mergulhadores"), Triple("c1_javali", "berta", "bardo"),
            Triple("c1_igreja", "elias", "livro"))) {
            val game = gameAt(scene)
            val s = game.state
            val e = game.engine
            val npc = e.content.npc(id)
            val topics = e.availableTopics(s, npc)
            assertTrue(scene, topics.size >= 2)
            repeat(2) { game.talkTopic(id, topics.first().id) }
            assertFalse(scene, e.offers(s, id).any { it.favor == Favor.SEGREDO && it.enabled })
            game.talkTopic(id, topics[1].id)
            assertTrue(scene, e.offers(s, id).any { it.favor == Favor.SEGREDO && it.enabled })
            game.setActive(1)
            assertTrue(runCatching { game.askFavor(id, Favor.SEGREDO) }.exceptionOrNull() is RuleViolation)
            game.setActive(0)
            val xp = s.activeCharacter.xp
            game.askFavor(id, Favor.SEGREDO)
            assertEquals(xp, s.activeCharacter.xp)
            assertEquals(1, s.deepCopy().bond(id)!!.confidences.size)
            assertFalse(e.choiceViews(s).any { it.choice.id == choice })
            assertTrue(runCatching { game.askFavor(id, Favor.SEGREDO) }.exceptionOrNull() is RuleViolation)
            assertTrue(scene, when (scene) {
                "a1_taverna" -> "insignia_rosa" in s.clues
                "b1_taverna" -> s.flag("ouviu_moca") == 1
                "c1_javali" -> s.flag("lenda_brasa") == 1
                else -> s.flag("obitos_vistos") == 1
            })
        }
    }

    @Test fun descontoUsaApenasOuroDoHeroiEKitFunciona() {
        for ((scene, npc) in mapOf("a1_taverna" to "joca", "b1_taverna" to "joca",
            "c1_javali" to "berta", "c1_pensao" to "iracema")) {
            val game = gameAt(scene)
            val s = game.state
            val hero = s.activeCharacter
            hero.resources[Resource.KIT] = 0
            val otherGold = s.characters[1].gold
            fun kit() = game.engine.offers(s, npc).first { it.favor == Favor.KIT }
            assertEquals(5, kit().price)
            s.deed(npc, hero.id, "ajuda", 1)
            assertEquals(4, kit().price)
            s.deed(npc, hero.id, "outra ajuda", 1)
            assertEquals(3, kit().price)
            hero.gold = 2
            assertTrue(runCatching { game.askFavor(npc, Favor.KIT) }.exceptionOrNull() is RuleViolation)
            hero.gold = 5
            game.askFavor(npc, Favor.KIT)
            assertEquals(2, hero.gold)
            assertEquals(otherGold, s.characters[1].gold)
            assertNotNull(Calc.kitItem(hero))
            assertEquals(3, hero.resources.getValue(Resource.KIT))
            assertFalse(game.engine.offers(s.deepCopy(), npc).any { it.favor == Favor.KIT })
        }
    }

    @Test fun recusaPreservaEscolhasEConselhoNaoSeRepete() {
        val game = gameAt("a1_taverna")
        val s = game.state
        s.deed("joca", s.activeCharacter.id, "ofensa", -1)
        assertFalse(game.engine.offers(s, "joca").any { it.enabled })
        assertTrue(game.engine.choiceViews(s).any { it.choice.id == "observar_rosa" && it.available })
        assertTrue(game.engine.availableTopics(s, game.engine.content.npc("joca")).isNotEmpty())
        game.setActive(1)
        s.deed("joca", s.activeCharacter.id, "ajuda", 1)
        game.askFavor("joca", Favor.APOIO)
        assertTrue(s.activeCharacter.has(Condition.AJUDADO))
        s.activeCharacter.remove(Condition.AJUDADO)
        assertTrue(runCatching { game.askFavor("joca", Favor.APOIO) }.exceptionOrNull() is RuleViolation)
    }
}
