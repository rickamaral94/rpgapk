package cronicas.engine

import cronicas.engine.campaign.*
import org.junit.Assert.*
import org.junit.Test

class GuardTest {
    @Test fun cannotReceiveReinforcementsFromOpponent() {
        for ((scene, encounter, faction) in listOf(
            Triple("a2_salinas","e_salinas","consorcio"),
            Triple("b3_sino","e2_final_otilia","consorcio"),
            Triple("c2_orcs","e_ugra","orcs"),
            Triple("c3_porta","e_ferraz","irmandade")
        )) {
            val c = TestKit.all.single { it.hasScene(scene) }
            val game = TestKit.newSession(content = c)
            val s = game.state
            s.sceneId = scene
            assertEquals(faction, c.region(s)?.id)
            s.relations[faction] = 3
            game.engine.combat.start(s,encounter,mutableListOf())
            assertTrue(s.combat!!.log.none { it.contains("Reforços de") })
        }
    }

    @Test fun desertedGrottoHasNoVisitorsOrServices() {
        val c = Brisa2Campaign.content
        val g = TestKit.newSession(content = c)
        val s = g.state
        s.flags["antes_recife_inimigo"] = 1
        s.sceneId = "b1_gruta"
        assertEquals(listOf("taren"),g.engine.npcsHere(s).map { it.id })
        s.sceneId = "b2_recife"
        assertTrue(g.engine.npcsHere(s).isEmpty())
        assertTrue(c.civicOptions(s).isEmpty())
        s.flags["tregua_taren"] = 1
        assertTrue(g.engine.npcsHere(s).any { it.id == "taren" })
    }

    @Test fun chapterBoundaryArchivesButDoesNotReplay() {
        val g = TestKit.newSession()
        val prev = g.state
        g.engine.enterScene(prev,"fim_luz",mutableListOf())
        prev.politics.history.add("Acordo firmado")
        prev.politics.mail.add(Dispatch("vila","vila",1,prev.storyTime+10,"Aviso do cais"))
        prev.politics.mission = "vila"
        prev.politics.destination = "vila"
        prev.rewardLedger.add("honor/vila")
        val next = GameEngine(Brisa2Campaign.content,DefaultRng(9)).continueFrom(prev,"Ano seguinte").first
        assertTrue("honor/vila" in next.rewardLedger)
        assertTrue(next.politics.history.any { "Acordo firmado" in it })
        assertTrue(next.politics.history.any { "Aviso do cais" in it })
        assertTrue(next.politics.history.any { "expirou" in it })
        assertTrue(next.politics.mail.isEmpty())
        assertNull(next.politics.mission)
        assertEquals(1,prev.politics.mail.size)
        assertEquals(prev.activeCharacter.gold,next.activeCharacter.gold)
    }

    @Test fun unfinishedDeliveryClosesOnce() {
        for (c in TestKit.all) {
            val game = TestKit.newSession(content = c)
            val s = game.state
            s.politics.mission = "vila"
            s.politics.destination = "vila"
            game.engine.enterScene(s,c.endings.first().id,mutableListOf())
            s.closeDispatch()
            assertNull(s.politics.mission)
            assertEquals(1,s.politics.history.count { "sem entrega" in it })
        }
    }

    @Test fun returnedArtifactsLeaveTheBag() {
        for ((end,item) in listOf("fim_luz" to "pedra_aurora", "fim2_carta" to "carta_sal", "fim_sono" to "coroa_brasa")) {
            val c = TestKit.all.single { it.hasScene(end) }
            val g = TestKit.newSession(content = c)
            val hero = g.state.characters.last()
            val before = hero.inventory.map { it.itemId }
            hero.inventory.add(ItemStack(item))
            g.engine.enterScene(g.state,end,mutableListOf())
            assertEquals(before,hero.inventory.map { it.itemId })
        }
    }
}
