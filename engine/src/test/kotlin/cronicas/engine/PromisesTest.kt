package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class PromisesTest {
    @Test fun compromissoIndividualComDesfechoColetivoNasQuatroAventuras() {
        val cases = mapOf("q_ilda" to "ilda_resgatada", "q2_aina" to "aina_livre",
            "q_elinor" to "elinor_resgatada", "q_lucio" to "lucio_salvo")
        for (content in TestKit.all) {
            val quest = content.quests.first { it.id in cases }.id
            val store = SaveStore(TestKit.tempDir(), content)
            val game = TestKit.newSession(content = content, store = store)
            val s = game.state
            val npc = content.scenes.firstNotNullOf { scene ->
                s.sceneId = scene.id
                game.engine.npcsHere(s).firstOrNull()
            }
            game.setActive(0)
            s.quests[quest] = QuestState()
            val line = s.promiseOptions(npc.id).first { it.contains("Ilda") || it.contains("Ainá") ||
                it.contains("resgatar Elinor") || it.contains("Lúcio") }
            game.talkFree(npc.id, line)
            game.talkFree(npc.id, Text.fold(line).trimEnd('.'))
            assertFalse(line in s.promiseOptions(npc.id))
            repeat(6) { game.talkFree(npc.id, "Prometo voltar no dia $it") }
            game.setActive(1)
            repeat(2) { game.engine.applyEffects(s, listOf(Effect.SetFlag(cases.getValue(quest))), "ato", mutableListOf()) }
            assertNull(s.bond(npc.id))
            game.save()
            val restored = store.importBackup(store.exportBackup(s.id))
            val bond = restored.bond(npc.id, "pc0")!!
            assertEquals(listOf(PromiseResult(line, true)), bond.results)
            assertEquals(5, bond.promises.size)
            assertEquals(1, bond.trust)
            assertFalse(line in restored.promiseOptions(npc.id))
        }
    }

    @Test fun segredoGuardadoNaoEquivaleAVerdadeRevelada() {
        val game = TestKit.newSession()
        val s = game.state
        val npc = game.engine.content.npcs.first().id
        game.setActive(0)
        s.contact(npc, promise = "Prometo contar a verdade")
        s.contact(npc, promise = "Prometo contar a verdade se puder")
        game.setActive(1)
        s.contact(npc, promise = "Prometo guardar o segredo")
        game.engine.applyEffects(s, listOf(Effect.SetFlag("segredo_guardado"),
            Effect.Quest("q_verdade", QuestStatus.CONCLUIDA)), "escolha", mutableListOf())
        assertEquals(-1, s.bond(npc, "pc0")!!.trust)
        assertEquals(listOf("Prometo contar a verdade se puder"), s.bond(npc, "pc0")!!.promises)
        assertEquals(1, s.bond(npc, "pc1")!!.trust)
    }

    @Test fun falhaExplicitaEncerraUmaUnicaVez() {
        val c = TestKit.all.first { it.quests.any { q -> q.id == "q2_mar" } }
        val game = TestKit.newSession(content = c)
        val s = game.state
        val npc = c.npcs.first().id
        s.quests["q2_mar"] = QuestState()
        val line = s.promiseOptions(npc).first { "Grande Onda" in it }
        s.registerPromise(c, npc, line)
        repeat(2) { game.engine.applyEffects(s, listOf(Effect.Quest("q2_mar", QuestStatus.FALHOU)), "onda", mutableListOf()) }
        assertEquals(listOf(PromiseResult(line, false)), s.bond(npc)!!.results)
        assertEquals(-1, s.bond(npc)!!.trust)
        assertTrue(runCatching { s.registerPromise(c, npc, line) }.exceptionOrNull() is RuleViolation)
    }
}
