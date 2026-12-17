package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class RoadEventTest {
    @Test fun catalogoCobreTodosOsAtosESorteioNaoConsomeDados() {
        assertEquals(28, roadEvents.distinctBy { it.id }.size)
        for (c in TestKit.all) {
            val scenes = c.scenes.filter { sc -> roadEvents.any { it.scene == sc.id } }
            assertEquals(listOf(1, 2, 3), scenes.map { it.act }.sorted())
            for (sc in scenes) {
                val options = roadEvents.filter { it.scene == sc.id && it.requires == null }
                val seen = (1L..32L).map { seed ->
                    val s = CampaignState("id", "Teste", seed, seed, c.id, c.version, sceneId = sc.id)
                    s.openRoadEvent(sc)
                    s.roadEvent()!!.id
                }.toSet()
                assertEquals(options.map { it.id }.toSet(), seen)
            }
            val game = TestKit.newSession(content = c)
            val twin = TestKit.newSession(content = c)
            game.state.openRoadEvent(scenes.first())
            assertEquals(twin.engine.rng.roll(20), game.engine.rng.roll(20))
        }
    }

    @Test fun backupConservaEncontroERecompensaUnica() {
        for (c in TestKit.all) {
            val store = SaveStore(TestKit.tempDir(), c)
            val game = TestKit.newSession(content = c, store = store)
            val scene = c.scenes.first { sc -> roadEvents.any { it.scene == sc.id } }
            game.engine.enterScene(game.state, scene.id, mutableListOf())
            val event = game.state.roadEvent()!!
            game.save()
            game.state = store.importBackup(store.exportBackup(game.state.id))
            val s = game.state
            assertEquals(event, s.roadEvent())
            game.setActive(1)
            game.respondRoad(event.id, true)
            assertTrue(runCatching { game.respondRoad(event.id, true) }.exceptionOrNull() is RuleViolation)
            val restored = store.load(s.id)
            assertNull(restored.roadEvent())
            val memory = restored.chronicle.single { it.kind == MemoryKind.ROAD }
            assertEquals("pc1", memory.actor)
            assertTrue(c.describeMemory(restored, memory)!!.contains(event.outcome))
            game.engine.enterScene(restored, scene.id, mutableListOf())
            assertNull(restored.roadEvent())
        }
    }

    @Test fun escolhasGeramRetornoSomenteQuandoAceitas() {
        for (follow in roadEvents.filter { it.requires != null }) {
            val first = roadEvents.single { it.id == follow.requires }
            val content = TestKit.all.single { it.hasScene(first.scene) }
            for (action in listOf("accepted", "declined", "left")) {
                val game = TestKit.newSession(content = content)
                val s = game.state
                game.engine.enterScene(s, first.scene, mutableListOf())
                s.pendingRoad = first.id
                if (action != "left") game.respondRoad(first.id, action == "accepted")
                game.engine.enterScene(s, follow.scene, mutableListOf())
                assertEquals(action, s.chronicle.single { it.kind == MemoryKind.ROAD }.result)
                assertEquals(action == "accepted", s.roadEvent() == follow)
                game.engine.enterScene(s, first.scene, mutableListOf())
                assertNull(s.roadEvent())
            }
        }
    }

    @Test fun cadaPremioRespeitaLimitesEFase() {
        for (event in roadEvents) {
            val c = TestKit.all.single { it.hasScene(event.scene) }
            val game = TestKit.newSession(content = c)
            val s = game.state
            s.sceneId = event.scene
            s.pendingRoad = event.id
            s.phase = Phase.TESTE_PENDENTE
            assertTrue(runCatching { game.respondRoad(event.id, true) }.exceptionOrNull() is RuleViolation)
            s.phase = Phase.CENA
            val hero = s.activeCharacter
            val gold = hero.gold
            hero.hp = hero.maxHp - 1
            s.characters.first { it != hero }.hp = 0
            game.respondRoad(event.id, true)
            when (event.reward) {
                RoadReward.APOIO -> assertTrue(hero.has(Condition.AJUDADO))
                RoadReward.MOEDAS -> assertEquals(gold + 2, hero.gold)
                RoadReward.FOLEGO -> assertEquals(hero.maxHp, hero.hp)
            }
            assertEquals(0, s.characters.first { it != hero }.hp)
        }
    }
}
