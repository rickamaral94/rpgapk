package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class ChronicleTest {
    @Test fun memoriaSobreviveAoHistoricoEBackupNasQuatroAventuras() {
        for (content in TestKit.all) {
            val store = SaveStore(TestKit.tempDir(), content)
            val session = TestKit.newSession(content = content, store = store)
            val state = session.state
            val engine = session.engine
            val clue = content.clues.first { it.id !in state.clues }
            val effects = listOf(Effect.AddClue(clue.id))
            repeat(2) { engine.applyEffects(state, effects, "memoria", mutableListOf()) }
            assertEquals(1, state.chronicle.count { it.kind == MemoryKind.CLUE && it.subject == clue.id })
            assertNull(content.returnMemory(state))
            repeat(610) { engine.log(state, LogKind.SISTEMA, "registro $it") }
            assertFalse(state.log.any { clue.nome in it.text })
            session.save()
            val restored = store.importBackup(store.exportBackup(state.id))
            assertEquals(state.chronicle, restored.chronicle)
            assertNotEquals(state.id, restored.id)
            assertTrue(content.memoryContext(restored).contains(clue.nome))
            assertTrue(Prompts.context(engine, restored).contains("MEMÓRIAS DO GRUPO"))
            restored.sceneVisits[restored.sceneId] = 2
            assertTrue(GuidedMaster().sceneNarration(engine, restored).text.contains(clue.nome))
            assertTrue(content.memoryContext(restored).length <= 643)
            assertFalse(TestKit.newSession(content = content).state.chronicle.any { it.subject == clue.id && it.kind == MemoryKind.CLUE })
        }
    }

    @Test fun recuperaSaveAntigoSemDuplicarNemInventarOrigem() {
        val store = SaveStore(TestKit.tempDir(), TestKit.content)
        val game = TestKit.newSession(store = store)
        val state = game.state
        val clue = TestKit.content.clues.first()
        if (clue.id !in state.clues) state.clues.add(clue.id)
        state.chronicle.clear()
        state.log.clear()
        game.save()
        val recovered = store.load(state.id)
        val entry = recovered.chronicle.single { it.kind == MemoryKind.CLUE && it.subject == clue.id }
        assertTrue(entry.recovered)
        assertTrue(entry.scene.isBlank())
        store.save(recovered)
        assertEquals(recovered.chronicle, store.load(state.id).chronicle)
    }
}
