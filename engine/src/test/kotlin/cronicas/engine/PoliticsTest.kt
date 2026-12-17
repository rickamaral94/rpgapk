package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class PoliticsTest {
    private fun GameSession.visit(r: Region) {
        state.sceneId = engine.content.scenes.first { !it.ending && it.location in r.locations && (it.id in civicHubs || it.id == "b2_garca") }.id
    }

    @Test fun rumorsAndBackupsAcrossAllCampaigns() {
        assertEquals(4, TestKit.all.size)
        assertEquals(7, (-3..3).map { rankName(it) }.distinct().size)
        for (c in TestKit.all) {
            val store = SaveStore(TestKit.tempDir(), c)
            val game = TestKit.newSession(content = c, store = store)
            val s = game.state
            val home = s.regions().first()
            for (r in s.regions()) {
                assertTrue(c.factions.any { it.id == r.id })
                game.visit(r)
                assertEquals(r, c.region(s))
            }
            game.visit(home)
            s.relations.clear()
            val start = s.storyTime
            game.civic(CivicAction.HELP, s.sceneId)
            assertEquals(start + 30, s.storyTime)
            assertEquals(1, s.factionRank(home.id))
            assertEquals(0, s.relation(home.id))
            assertEquals(-1, c.marketShift(s))
            assertTrue(runCatching { game.civic(CivicAction.HELP,s.sceneId) }.exceptionOrNull() is RuleViolation)
            game.engine.advanceClock(s,89)
            assertTrue(s.politics.gossip.isEmpty())
            game.save()
            val restored = store.importBackup(store.exportBackup(s.id))
            assertEquals(s.politics.mail,restored.politics.mail)
            game.engine.advanceClock(restored,1)
            assertEquals(-1, restored.localRank(home.rival))
            assertTrue(restored.politics.mail.isEmpty())
            assertTrue(restored.politics.gossip.containsKey(home.rival))
        }
    }

    @Test fun missionsAndHonorsPayOnce() {
        for (c in TestKit.all) {
            val game = TestKit.newSession(content = c)
            val s = game.state
            val home = s.regions().first()
            game.visit(home)
            s.relations[home.id] = 2
            val coins = s.activeCharacter.gold
            game.civic(CivicAction.CONTRACT,s.sceneId)
            assertFalse(c.civicOptions(s).any { it.action == CivicAction.DELIVER })
            game.visit(s.regions()[1])
            game.civic(CivicAction.DELIVER,s.sceneId)
            assertEquals(coins+4,s.activeCharacter.gold)
            assertEquals(3,s.factionRank(home.id))
            game.visit(home)
            game.civic(CivicAction.HONOR,s.sceneId)
            assertTrue(c.civicOptions(s).none { it.action in listOf(CivicAction.CONTRACT,CivicAction.HONOR,CivicAction.DELIVER) })
        }
    }

    @Test fun changesOfControlTreatiesAndPursuit() {
        for (c in TestKit.all) {
            val game = TestKit.newSession(content = c)
            val s = game.state
            val r = s.regions().first()
            game.visit(r)
            s.relations.clear()
            s.politics.regional[r.id] = -3
            assertTrue(c.pursued(s))
            assertEquals(2,c.marketShift(s))
            game.civic(CivicAction.EVADE,s.sceneId)
            assertFalse(c.pursued(s))
            s.politics.strength[r.id] = 15
            s.politics.strength[r.rival] = 80
            game.engine.advanceClock(s,360)
            assertEquals(r.rival,s.ruler(r.id))
            s.politics.strength.clear()
            s.relations[r.id] = 1
            s.relations[r.rival] = 1
            game.engine.advanceClock(s,360)
            assertTrue(s.friends(r.id,r.rival))
            s.relations[r.id] = -1
            game.engine.advanceClock(s,360)
            assertFalse(s.friends(r.id,r.rival))
        }
    }

    @Test fun alliesProvideReinforcements() {
        val game = TestKit.newSession()
        val s = game.state
        s.sceneId = "a1_taverna"
        s.relations["vila"] = 2
        game.choose("briga")
        assertTrue(s.combat!!.log.any { it.contains("Reforços") })
    }
}
