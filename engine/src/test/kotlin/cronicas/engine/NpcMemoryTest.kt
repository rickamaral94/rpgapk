package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class NpcMemoryTest {
    @Test fun promessaIsoladaPorHeroiENpcSobreviveAoBackup() {
        for (content in TestKit.all) {
            val store = SaveStore(TestKit.tempDir(), content)
            val game = TestKit.newSession(content = content, store = store)
            val s = game.state
            val npc = content.scenes.firstNotNullOf { scene ->
                s.sceneId = scene.id
                game.engine.npcsHere(s).firstOrNull()
            }
            game.setActive(0)
            repeat(2) { game.talkFree(npc.id, "Prometo voltar ao amanhecer") }
            assertEquals(1, s.bond(npc.id)!!.promises.size)
            assertEquals(0, s.bond(npc.id)!!.trust)
            assertTrue(npc.personalContext(s).contains("amanhecer"))
            assertFalse(content.npcs.first { it.id != npc.id }.personalContext(s).contains("amanhecer"))
            game.setActive(1)
            assertNull(s.bond(npc.id))
            assertFalse(Prompts.context(game.engine, s, dialogue = true).contains("Prometo voltar"))
            game.talkFree(npc.id, "Prometo encontrar a chave")
            val restored = store.importBackup(store.exportBackup(s.id))
            assertEquals(s.npcMemories, restored.npcMemories)
            assertEquals(listOf("Prometo encontrar a chave"), restored.bond(npc.id, "pc1")!!.promises)
            assertTrue(TestKit.newSession(content = content).state.npcMemories.isEmpty())
        }
    }

    @Test fun efeitosNaoDuplicamNemTrocamOAutor() {
        for (content in TestKit.all) {
            val game = TestKit.newSession(content = content)
            val s = game.state
            val npc = content.npcs.first()
            repeat(2) {
                game.engine.applyEffects(s, listOf(Effect.Relation(npc.id, -1)), "ato", mutableListOf(), "pc1")
            }
            assertEquals(-1, s.bond(npc.id, "pc1")!!.trust)
            assertNull(s.bond(npc.id, "pc0"))
            game.setActive(1)
            assertEquals(Expression.DESCONFIANCA, npc.reaction(s))
            game.engine.applyEffects(s, listOf(Effect.Relation(npc.id, 1)), "outro", mutableListOf(), "pc0")
            game.setActive(0)
            assertEquals(Expression.ALEGRIA, npc.reaction(s))
        }
    }

    @Test fun repeticaoDePerguntaSoParaOHeroiQuePerguntou() {
        val game = TestKit.newSession()
        val s = game.state
        val npc = game.engine.content.scenes.firstNotNullOf { scene ->
            s.sceneId = scene.id
            game.engine.npcsHere(s).firstOrNull { game.engine.availableTopics(s, it).isNotEmpty() }
        }
        val topic = game.engine.availableTopics(s, npc).first()
        game.setActive(0)
        game.talkTopic(npc.id, topic.id)
        assertTrue(npc.recall(s, topic.id, topic.answer).contains("já falamos"))
        game.setActive(1)
        assertEquals(topic.answer, npc.recall(s, topic.id, topic.answer))
    }
}
