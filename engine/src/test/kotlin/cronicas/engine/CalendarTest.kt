package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class CalendarTest {
    @Test fun quatroEntregasTurnosEBackupSemTempoReal() {
        for (content in TestKit.all) {
            val store = SaveStore(TestKit.tempDir(), content)
            val game = TestKit.newSession(content = content, store = store)
            val s = game.state
            val task = s.errand()!!
            game.engine.enterScene(s, task.hub, mutableListOf())
            s.storyMinutes = 60
            assertFalse(s.onShift())
            assertTrue(runCatching { game.timedTask() }.exceptionOrNull() is RuleViolation)
            s.storyMinutes = task.hours.first * 60
            game.timedTask()
            game.waitHalfHour()
            val restored = store.importBackup(store.exportBackup(s.id))
            assertEquals(s.storyTime, restored.storyTime)
            assertEquals(90, restored.errandDue!! - restored.storyTime)
            assertTrue(Prompts.context(game.engine, restored).contains(restored.clockLabel))
            repeat(3) { game.waitHalfHour() }
            assertEquals("expired", s.errandResult)
            assertTrue(game.engine.choiceViews(s).any { it.available })
            game.state = restored
            game.engine.enterScene(restored, task.destination, mutableListOf())
            val gold = restored.activeCharacter.gold
            game.timedTask()
            assertEquals("done", restored.errandResult)
            assertEquals(gold + 2, restored.activeCharacter.gold)
            assertTrue(runCatching { game.timedTask() }.exceptionOrNull() is RuleViolation)
        }
    }

    @Test fun testeSoCobraNaResolucaoEDescansoNaoDuplica() {
        val game = TestKit.newSession()
        val s = game.state
        val base = s.storyTime
        game.choose("observar")
        assertEquals(base, s.storyTime)
        game.roll(List(game.engine.pendingD20Count(s)) { 16 })
        assertEquals(base + 10, s.storyTime)
        game.choose("aceitar")
        val plaza = s.storyTime
        game.choose("descanso_curto")
        assertEquals(plaza + 60, s.storyTime)
        game.choose("ir_taverna")
        assertEquals(plaza + 75, s.storyTime)
        game.talkTopic("joca", "ilda")
        assertEquals(plaza + 80, s.storyTime)
        game.engine.applyEffects(s, listOf(Effect.Rest(true)), "test", mutableListOf())
        assertEquals(plaza + 560, s.storyTime)
    }

    @Test fun madrugadaDoBreuEMareSemRetrocesso() {
        val game = TestKit.newSession(content = TestKit.all.single { it.lucidez })
        val s = game.state
        for (scene in listOf("c1_pensao_noite", "c1_sonho", "c1_madrugada")) {
            val before = s.storyTime
            game.engine.enterScene(s, scene, mutableListOf())
            assertTrue(s.storyTime >= before)
        }
        assertEquals("Dia 2 · 03:33 · Madrugada", s.clockLabel)
        assertEquals(1, s.chronicle.count { it.subject == "bell" })
        val sea = TestKit.newSession(content = TestKit.all.single { it.hasScene("b1_sino") })
        sea.engine.enterScene(sea.state, "b1_sino", mutableListOf())
        assertEquals(1440, sea.state.storyTime)
        sea.engine.enterScene(sea.state, "b2_amanhecer", mutableListOf())
        val due = sea.state.tideAt!!
        sea.engine.enterScene(sea.state, "b3_vespera", mutableListOf())
        assertEquals(due - 360, sea.state.storyTime)
        assertEquals(due, sea.state.tideAt)
    }

    @Test fun eventosDependemDaHoraENaoRepetem() {
        for ((scene, hour) in mapOf("a1_docas" to 21, "b2_amanhecer" to 8, "c1_estrada" to 22,
            "c2_encruzilhada" to 10, "c1_largo" to 20)) {
            val game = TestKit.newSession(content = TestKit.all.single { it.hasScene(scene) })
            val s = game.state
            s.sceneId = scene
            s.storyMinutes = if (hour >= 19) 600 else 1200
            assertNull(s.watch())
            s.storyMinutes = hour * 60
            game.observeWatch(scene)
            assertEquals(hour * 60 + 10, s.storyTime)
            assertNull(s.deepCopy().watch())
        }
    }

    @Test fun seisPeriodosESaveSemRelogio() {
        val s = TestKit.newSession().state
        s.storyMinutes = null
        s.sceneId = "a2_revelacao"
        assertEquals("Dia 3 · 06:00 · Amanhecer", s.deepCopy().clockLabel)
        assertEquals(DayPart.entries.toList(), listOf(0, 5, 7, 12, 17, 19).map {
            s.storyMinutes = it * 60
            s.period
        })
    }
}
