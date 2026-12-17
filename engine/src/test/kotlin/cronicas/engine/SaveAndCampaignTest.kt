package cronicas.engine

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import kotlin.random.Random

class SaveAndCampaignTest {

    @Test fun salvarCarregarEVariasCampanhas() {
        val dir = TestKit.tempDir()
        val store = SaveStore(dir, TestKit.content)
        val a = TestKit.newSession(1, seed = 11, store = store)
        val b = TestKit.newSession(3, seed = 12, store = store)
        a.choose("aceitar")
        val list = store.list()
        assertEquals(2, list.size)
        val la = store.load(a.state.id)
        assertEquals("a1_vila", la.sceneId)
        assertEquals(a.state.log.size, la.log.size)
        assertEquals(3, store.load(b.state.id).characters.size)
    }

    @Test fun saveCorrompidoRecuperaDaCopia() {
        val dir = TestKit.tempDir()
        val store = SaveStore(dir, TestKit.content)
        val a = TestKit.newSession(1, seed = 21, store = store)
        a.choose("aceitar") // gera .bak
        File(dir, "campanha_${a.state.id}.json").writeText("{lixo")
        val s = store.load(a.state.id)
        assertEquals(a.state.id, s.id)
    }

    @Test fun saveCorrompidoContinuaListadoPelaCopia() {
        val dir = TestKit.tempDir()
        val store = SaveStore(dir, TestKit.content)
        val a = TestKit.newSession(1, seed = 22, store = store)
        a.choose("aceitar") // gera .bak
        File(dir, "campanha_${a.state.id}.json").writeText("{lixo")
        assertEquals(listOf(a.state.id), store.list().map { it.id })
        // apagar remove também um .tmp esquecido de gravação interrompida
        File(dir, "campanha_${a.state.id}.json.tmp").writeText("parcial")
        store.delete(a.state.id)
        assertTrue(dir.listFiles().orEmpty().isEmpty())
    }

    @Test fun exportarERestaurarBackup() {
        val dir = TestKit.tempDir()
        val store = SaveStore(dir, TestKit.content)
        val a = TestKit.newSession(2, seed = 31, store = store)
        a.choose("aceitar"); a.choose("ir_casa"); a.choose("acalmar"); a.roll(listOf(20))
        val backup = store.exportBackup(a.state.id)
        // restaura em outro "aparelho" (diretório vazio)
        val other = SaveStore(TestKit.tempDir(), TestKit.content)
        val r = other.importBackup(backup)
        assertEquals(a.state.id, r.id)
        assertEquals(a.state.sceneId, r.sceneId)
        assertEquals(a.state.clues, r.clues)
        assertEquals(a.state.characters.map { it.xp }, r.characters.map { it.xp })
        assertEquals(a.state.rewardLedger, r.rewardLedger)
        assertTrue(r.characters.any { it.itemCount("chave_farol") > 0 })
        // restaurar no mesmo aparelho cria uma cópia, não sobrescreve
        val copy = store.importBackup(backup)
        assertNotEquals(a.state.id, copy.id)
        assertEquals(2, store.list().size)
        // e a campanha restaurada continua jogável
        val sess = GameSession(GameEngine(TestKit.content), r, GuidedMaster()) { other.save(it) }
        val ending = Bot(sess).play()
        assertNotNull(ending)
    }

@Test fun saveDa172CarregaNaVersaoAtual() {
        // Formato da 1.7.2: sem os campos que entraram depois (vínculo de
        // companheiro, relógio/marés, política, memória de NPC, crônica).
        // Todos têm valor padrão; o backup antigo precisa importar e jogar.
        val store = SaveStore(TestKit.tempDir(), TestKit.content)
        val a = TestKit.newSession(2, seed = 51, store = store)
        a.choose("aceitar"); a.choose("ir_casa"); a.choose("acalmar"); a.roll(listOf(20))
        val novos = listOf(
            "companionBond", "companionLeft", "storyMinutes", "tideAt",
            "errandDue", "errandResult", "pendingRoad", "politics",
            "npcMemories", "chronicle",
        )
        var json = kotlinx.serialization.json.Json.parseToJsonElement(
            GameJson.encodeToString(CampaignState.serializer(), a.state),
        ) as kotlinx.serialization.json.JsonObject
        json = kotlinx.serialization.json.JsonObject(json.filterKeys { it !in novos })
        val campanhaAntiga = json.toString()
        val backup = GameJson.encodeToString(
            BackupFile(exportadoEm = 1L, sha256 = SaveStore.sha256(campanhaAntiga), campanha = campanhaAntiga),
        )
        val other = SaveStore(TestKit.tempDir(), TestKit.content)
        val r = other.importBackup(backup)
        assertEquals(a.state.id, r.id)
        assertEquals(a.state.sceneId, r.sceneId)
        assertEquals(a.state.clues, r.clues)
        assertEquals(a.state.rewardLedger, r.rewardLedger)
        assertTrue(r.npcMemories.isEmpty())
        assertTrue(r.chronicle.isEmpty())
        val sess = GameSession(GameEngine(TestKit.content), r, GuidedMaster()) { other.save(it) }
        assertNotNull(Bot(sess).play())
    }

    @Test fun backupAdulteradoERejeitado() {
        val store = SaveStore(TestKit.tempDir(), TestKit.content)
        val a = TestKit.newSession(1, seed = 41, store = store)
        val backup = store.exportBackup(a.state.id).replace("Marta", "Mirta")
        try { store.importBackup(backup); fail() } catch (e: BackupException) { assertTrue(e.message!!.contains("corrompido")) }
        try { store.importBackup("{}"); fail() } catch (e: BackupException) { }
    }

    // ---------------------------------------------------------------- campanhas completas no modo guiado

    private val pactoPrefs = mapOf(
        "a1_chegada" to listOf("observar", "aceitar"),
        "a1_vila" to listOf("ir_taverna", "ir_casa", "ir_docas", "ir_passadico"),
        "a1_taverna" to listOf("boatos", "observar_rosa", "confrontar_rosa", "voltar"),
        "a1_casa" to listOf("acalmar", "vasculhar", "curar_tome", "voltar"),
        "a1_docas" to listOf("nilo", "destrocos", "voltar"),
        "a1_farol" to listOf("escutar", "blefar", "lutar"),
        "a1_farol_topo" to listOf("examinar", "arcanismo", "descer"),
        "a1_conselho" to listOf("pressionar", "fim_ato1"),
        "a2_encruzilhada" to listOf("ir_arquivo", "ir_gruta", "ir_salinas", "ir_armazem", "ir_benedita", "preparar"),
        "a2_arquivo" to listOf("pesquisar", "simbolos", "voltar"),
        "a2_gruta" to listOf("devolver_concha", "mostrar_pagina", "prova", "aprender_canto", "voltar"),
        "a2_salinas" to listOf("convencer_rosa", "infiltrar", "voltar"),
        "a2_armazem" to listOf("arrombar", "voltar"),
        "a2_ilda" to listOf("ouvir_ilda", "seguir"),
        "a2_benedita" to listOf("revelar", "anular", "voltar"),
        "a2_noite_bruma" to listOf("cantar"),
        "a3_descida" to listOf("alcapao"),
        "a3_porta" to listOf("cantar"),
        "a3_confronto" to listOf("mediar"),
        "a3_decisao" to listOf("pacto"),
    )

    @Test fun campanhaCompleta_finalDoPacto() {
        val s = TestKit.newSession(2, seed = 100)
        val end = Bot(s, pactoPrefs, dice = 20).play()
        assertEquals("fim_pacto", end)
        assertEquals(Phase.FIM, s.state.phase)
        assertTrue(s.state.characters.all { it.level >= 4 })
        assertTrue(s.engine.epilogue(s.state).contains("Ilda Maresia voltou"))
        assertTrue(s.state.log.none { it.source == Source.IA })
    }

    @Test fun campanhaCompleta_finalDaVenda() {
        val prefs = mapOf(
            "a1_chegada" to listOf("aceitar"),
            "a1_vila" to listOf("ir_casa", "ir_passadico"),
            "a1_casa" to listOf("acalmar", "voltar"),
            "a1_farol" to listOf("lutar"),
            "a1_farol_topo" to listOf("descer"),
            "a1_conselho" to listOf("fim_ato1"),
            "a2_encruzilhada" to listOf("ir_salinas", "ir_arquivo", "preparar"),
            "a2_salinas" to listOf("ouvir_quina", "aceitar_acordo", "voltar"),
            "a2_arquivo" to listOf("voltar"),
            "a2_noite_bruma" to listOf("defender_aliados", "defender"),
            "a3_descida" to listOf("alcapao", "nadar"),
            "a3_porta" to listOf("cantar", "forcar"),
            "a3_confronto" to listOf("lutar_taren"),
            "a3_decisao" to listOf("vender"),
        )
        val s = TestKit.newSession(3, seed = 200)
        val end = Bot(s, prefs, dice = 20, log = { println(it) }).play()
        assertEquals("fim_vendida", end)
        assertTrue("acordo_consorcio" in s.state.flags)
    }

    @Test fun campanhaCompleta_reacenderOFarol_soloAoVivo() {
        val prefs = mapOf("a3_decisao" to listOf("reacender"), "a3_confronto" to listOf("lutar_quina", "escapar"))
        val s = TestKit.newSession(1, seed = 300)
        val end = Bot(s, prefs, dice = 18).play()
        assertEquals("fim_luz", end)
    }

    @Test fun falharTodasAsRolagensNaoTravaACampanha() {
        val s = TestKit.newSession(2, seed = 400)
        val bot = Bot(s, dice = 1)
        val end = bot.play()
        assertNotNull("a campanha deve terminar mesmo falhando tudo (passos: ${bot.steps})", end)
        println("Falhando tudo: final = $end em ${bot.steps} passos")
    }

    @Test fun jogadasAleatoriasSempreTerminam() {
        val endings = mutableMapOf<String, Int>()
        for (seed in 1..40L) {
            for (n in listOf(1, 4)) {
                val s = TestKit.newSession(n, seed = seed * 10 + n)
                val bot = Bot(s, random = Random(seed))
                val end = bot.play(4000)
                assertNotNull("seed $seed, $n jogadores: não terminou em ${bot.steps} passos (cena ${s.state.sceneId}, fase ${s.state.phase})", end)
                endings[end!!] = (endings[end] ?: 0) + 1
                // invariantes do estado oficial
                for (c in s.state.characters) {
                    assertTrue(c.hp in 1..c.maxHp)
                    assertEquals(Rules.levelForXp(c.xp).coerceAtMost(Rules.MAX_LEVEL), c.level)
                }
                assertEquals(s.state.rewardLedger.size, s.state.rewardLedger.toSet().size)
            }
        }
        println("Finais em 80 jogos aleatórios: $endings")
        assertTrue(endings.size >= 2)
    }
}
