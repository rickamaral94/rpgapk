package cronicas.engine

import java.io.File
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class QualityTest {
    @Test fun absentCharactersAndSavedIllustrations() {
        for ((scene,flag,npc) in listOf(
            Triple("a2_gruta","recife_inimigo","taren"),
            Triple("b1_gruta","antes_recife_inimigo","salua"),
            Triple("b2_recife","antes_recife_inimigo","taren"),
            Triple("c2_castelo","rodrigo_preso","rodrigo"),
            Triple("c2_castelo","rodrigo_fugiu","rodrigo"),
            Triple("c2_enfermaria","lucio_salvo","lucio")
        )) {
            val c = TestKit.all.single { it.hasScene(scene) }
            val g = TestKit.newSession(content = c)
            val s = g.state
            s.sceneId = scene
            s.flags.remove(flag)
            val old = c.storyImage(s)
            s.flags[flag] = 1
            assertTrue(g.engine.npcsHere(s).none { it.id == npc })
            val after = c.storyImage(s)
            assertNotEquals(old, after)
            assertTrue(c.scenes.any { it.image == after } || c.encounters.any { it.image == after })
            val entry = LogEntry(1, LogKind.NARRACAO, "Cena", Source.ROTEIRO, sceneId = scene, illustration = after)
            s.flags.remove(flag)
            assertEquals(after, c.eventImage(s,entry))
            assertEquals(old, c.eventImage(s,entry.copy(illustration = old)))
        }
    }

    @Test fun masterAndServicesRespectEmptyCaves() {
        for ((scene,flag) in listOf("a2_gruta" to "recife_inimigo","b2_recife" to "antes_recife_inimigo")) {
            val c = TestKit.all.single { it.hasScene(scene) }
            val g = TestKit.newSession(content = c)
            val s = g.state
            s.sceneId = scene
            s.flags[flag] = 1
            assertTrue(g.engine.npcsHere(s).isEmpty())
            assertTrue(c.civicOptions(s).isEmpty())
            assertTrue(g.engine.sceneText(s).contains("vazia"))
            assertTrue(Prompts.context(g.engine,s).contains("A gruta está vazia"))
        }
    }

    @Test fun everySceneAndBattleHasAnImageAndValidNarrative() {
        val dir = listOf(File("../app/src/main/assets/img"),File("app/src/main/assets/img")).first { it.isDirectory }
        var scenes = 0
        for (c in TestKit.all) {
            val g = TestKit.newSession(content = c)
            val s = g.state
            for (sc in c.scenes) {
                s.sceneId = sc.id
                assertTrue(sc.id,File(dir,c.storyImage(s)+".jpg").isFile)
                assertTrue(sc.id,g.engine.sceneText(s).isNotBlank())
                if (!sc.ending) {
                    scenes++
                    assertNotNull(sc.id,c.region(s))
                }
            }
            for (enc in c.encounters) {
                val battle = CombatState(enc.id)
                s.combat = battle
                for (round in 1..3) {
                    battle.round = round
                    assertTrue(enc.id,File(dir,c.storyImage(s)+".jpg").isFile)
                }
            }
        }
        assertEquals(109,scenes) // 104 + 5 cenas de investigação da 2.3.0 (mergulhadores, engenharia, ossos, carta régia, dívida e sal)
    }

    @Test fun prolongedDreamStillEndsAtTheSameBell() {
        val g = TestKit.newSession(content = TestKit.all.single { it.lucidez })
        val s = g.state
        g.engine.enterScene(s,"c1_sonho",mutableListOf())
        g.engine.advanceClock(s,60)
        g.choose("acordar")
        assertEquals(1440 + 213,s.storyTime)
    }

    @Test fun defeatDoesNotCompleteTheCrownQuest() {
        val c = TestKit.all.single { it.hasScene("fim_sombrio") }
        for (end in c.endings) {
            val g = TestKit.newSession(content = c)
            g.engine.enterScene(g.state,end.id,mutableListOf())
            assertEquals(end.id in setOf("fim_chamas","fim_sombrio"),
                g.state.quests["q_coroa"]?.status == QuestStatus.FALHOU)
        }
    }

    @Test fun completeRunsAfterBackupRestoreWithOneToFourHeroes() {
        for (c in TestKit.all) for (size in 1..4) {
            val store = SaveStore(TestKit.tempDir(),c)
            val game = TestKit.newSession(n = size,seed = size.toLong(),content = c)
            val state = game.state
            val first = game.engine.choiceViews(state).first { it.available }
            game.choose(first.choice.id)
            store.save(state)
            game.state = store.importBackup(store.exportBackup(state.id))
            val end = Bot(game,random = Random(100+size)).play(4000)
            val s = game.state
            val where = "${c.title}, $size, ${s.sceneId}"
            assertNotNull(where,end)
            assertEquals(where,Phase.FIM,s.phase)
            assertTrue(where,s.quests.values.none { it.status == QuestStatus.ATIVA })
            assertTrue(where,s.characters.all { it.gold >= 0 && it.inventory.all { stack -> stack.qty > 0 } })
            assertEquals(where,s.rewardLedger.size,s.rewardLedger.distinct().size)
            assertEquals(where,c.ending(s.endingId!!).image,c.storyImage(s))
            assertTrue(where,game.engine.epilogue(s).isNotBlank())
        }
    }
}
