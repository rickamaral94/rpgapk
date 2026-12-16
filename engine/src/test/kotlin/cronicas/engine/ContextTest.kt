package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class ContextTest {
    @Test fun riskyAndFinalScenesBlockServicesEvenOnDirectRequests() {
        for (scene in listOf("a3_decisao","b3_onda","b3_contrato","c3_furia","c1_sonho","c2_contencao","c3_porta")) {
            val c = TestKit.all.single { it.hasScene(scene) }
            val g = TestKit.newSession(content = c)
            val s = g.state
            s.sceneId = scene
            s.regions().forEach { s.relations[it.id] = 3 }
            s.politics.mission = "vila"
            s.politics.destination = "x"
            assertTrue(scene, c.civicOptions(s).isEmpty())
            assertTrue(runCatching { g.civic(CivicAction.DELIVER,scene) }.exceptionOrNull() is RuleViolation)
        }
        assertTrue(civicHubs.all { id -> TestKit.all.any { it.hasScene(id) } })
    }

    @Test fun lateArrivalAndNoonRest() {
        val g = TestKit.newSession()
        val s = g.state
        g.engine.enterScene(s,"a1_conselho",mutableListOf())
        g.engine.advanceClock(s,15)
        g.choose("fim_ato1")
        assertEquals(1440+720,s.storyTime)
        g.engine.advanceClock(s,490)
        val before = s.storyTime
        g.engine.enterScene(s,"a2_noite_bruma",mutableListOf())
        assertEquals(before,s.storyTime)
    }

    @Test fun signedAlliancesAndDeclaredEnemiesTakePrecedence() {
        val s = TestKit.newSession().state
        s.politics.standing["consorcio"] = -5
        s.flags["acordo_consorcio"] = 1
        assertTrue(s.factionRank("consorcio") > 0)
        s.flags["recife_inimigo"] = 1
        s.politics.standing["recife"] = 4
        assertTrue(s.factionRank("recife") < 0)
        assertEquals(0,s.relation("recife"))
    }
}
