package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class AtlasTest {
    @Test fun mapaEGrimorioRespeitamDescobertasEmCadaAventura() {
        for (content in TestKit.all) {
            val game = TestKit.newSession(content = content)
            val state = game.state
            val scene = content.scene(state.sceneId)
            val current = content.location(scene.location)
            val other = content.locations.first { it.id != current.id }
            state.discovered.clear()
            assertEquals(content.title, listOf(current), content.knownPlaces(state))
            state.discovered.add(other.id)
            assertTrue(other in content.knownPlaces(state))
            assertFalse(content.visitedScenes(state).any { it.location == other.id })
            val clue = content.clues.first()
            state.clues.clear()
            game.engine.log(state, LogKind.RECOMPENSA, "Nova pista: ${clue.nome}")
            assertNull(content.clueOrigin(state, clue.id))
            state.clues.add(clue.id)
            val copy = state.deepCopy()
            assertEquals(scene, content.clueOrigin(copy, clue.id))
            assertEquals(content.knownPlaces(state), content.knownPlaces(copy))
            copy.log.clear()
            assertNull(content.clueOrigin(copy, clue.id))
        }
    }
}
