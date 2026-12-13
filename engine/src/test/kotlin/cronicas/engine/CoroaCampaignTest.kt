package cronicas.engine

import cronicas.engine.campaign.CoroaCampaign
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

/** Campanhas completas da aventura medieval "A Coroa de Brasa" no modo guiado. */
class CoroaCampaignTest {
    private val content = CoroaCampaign.content

    private fun session(n: Int, seed: Long) = TestKit.newSession(n, seed = seed, content = content)

    /** Caminho "diplomático": salva Elinor negociando, desmascara o traidor, reúne aliados e faz o dragão dormir. */
    private val sonoPrefs = mapOf(
        "c1_javali" to listOf("berta", "bardo", "aceitar"),
        "c1_praca" to listOf("bento", "ir_moinho", "ir_estrada"),
        "c1_moinho" to listOf("flechas", "rastrear", "consolar", "estrada"),
        "c1_estrada" to listOf("evitar", "toca"),
        "c1_toca_entrada" to listOf("blefar"),
        "c1_toca_salao" to listOf("ouvir", "negociar", "voltar_aldeia"),
        "c1_noite" to listOf("barricada", "defender"),
        "c1_convocacao" to listOf("perguntar", "partir"),
        "c2_encruzilhada" to listOf("ir_castelo", "ir_torre", "ir_bosque", "conselho"),
        "c2_castelo" to listOf("isolda", "observar", "ir_cripta", "ir_aposentos", "expor", "guarda", "voltar"),
        "c2_cripta" to listOf("inscricao", "caixao", "rastros", "voltar"),
        "c2_aposentos" to listOf("estantes", "gaveta", "voltar"),
        "c2_torre" to listOf("runas"),
        "c2_torre_topo" to listOf("segredo", "amuleto", "plano", "palavra", "convencer", "voltar"),
        "c2_bosque" to listOf("aranhas", "soltar"),
        "c2_orcs" to listOf("ouvir", "alianca", "caminho", "voltar"),
        "c2_conselho" to listOf("planejar", "partir"),
        "c3_sope" to listOf("minas", "assalto", "ponte"),
        "c3_minas" to listOf("guiar"),
        "c3_salao" to listOf("aldemar", "roubar", "lutar_aliados", "lutar"),
        "c3_despertar" to listOf("palavra"),
    )

    @Test fun campanhaCompleta_oSonoDoDragao() {
        val s = session(2, 1000)
        val end = Bot(s, sonoPrefs, dice = 20).play()
        assertEquals("fim_sono", end)
        val st = s.state
        for (f in listOf("elinor_resgatada", "pacto_goblin", "rodrigo_preso", "castelo_aliado", "aldemar_aliado", "orcs_aliados", "palavra_sono", "chegada_secreta", "morvan_derrotado"))
            assertTrue("faltou $f", f in st.flags)
        assertTrue(st.characters.all { it.level >= 4 })
        val ep = s.engine.epilogue(st)
        assertTrue(ep.contains("Elinor voltou para casa"))
        assertTrue(ep.contains("Heróis de Corvalto"))
        assertTrue(st.log.none { it.source == Source.IA })
    }

    @Test fun campanhaCompleta_oPactoDoFogo_quatroJogadores() {
        val prefs = sonoPrefs + mapOf("c3_despertar" to listOf("devolver"))
        val s = session(4, 1100)
        val end = Bot(s, prefs, dice = 19).play()
        assertEquals("fim_pacto_fogo", end)
    }

    @Test fun campanhaCompleta_matarODragao_soloPelaPonte() {
        val prefs = mapOf(
            "c1_javali" to listOf("aceitar"),
            "c1_praca" to listOf("ir_estrada"),
            "c1_estrada" to listOf("lobos", "toca"),
            "c1_toca_entrada" to listOf("atacar"),
            "c1_toca_salao" to listOf("lutar", "voltar_aldeia"),
            "c1_noite" to listOf("defender"),
            "c1_convocacao" to listOf("partir"),
            "c2_encruzilhada" to listOf("ir_bosque", "ir_torre", "conselho"),
            "c2_bosque" to listOf("aranhas", "soltar"),
            "c2_orcs" to listOf("duelo", "voltar"),
            "c2_torre" to listOf("forcar"),
            "c2_torre_topo" to listOf("convencer", "voltar"),
            "c2_conselho" to listOf("partir"),
            "c3_sope" to listOf("ponte"),
            "c3_ponte" to listOf("lutar"),
            "c3_ossario" to listOf("lutar"),
            "c3_salao" to listOf("lutar_aliados", "lutar"),
            "c3_despertar" to listOf("lutar_aliados", "lutar"),
        )
        val s = session(1, 1200)
        val end = Bot(s, prefs, dice = 20).play()
        assertEquals("fim_dragao", end)
        assertTrue("orcs_aliados" in s.state.flags)
    }

    @Test fun fugirDoDragaoQueimaOVale() {
        val prefs = sonoPrefs + mapOf("c3_despertar" to listOf("fugir"))
        val s = session(2, 1300)
        assertEquals("fim_chamas", Bot(s, prefs, dice = 20).play())
    }

    @Test fun falharTodasAsRolagensNaoTravaACampanha() {
        for (n in listOf(1, 3)) {
            val s = session(n, 1400L + n)
            val bot = Bot(s, dice = 1)
            val end = bot.play()
            assertNotNull("a campanha deve terminar mesmo falhando tudo (passos: ${bot.steps}, cena ${s.state.sceneId})", end)
            println("Coroa, falhando tudo com $n: final = $end em ${bot.steps} passos")
        }
    }

    @Test fun jogadasAleatoriasSempreTerminam() {
        val endings = mutableMapOf<String, Int>()
        for (seed in 1..40L) {
            for (n in listOf(1, 2, 4)) {
                val s = session(n, seed * 10 + n)
                val bot = Bot(s, random = Random(seed))
                val end = bot.play(4000)
                assertNotNull("seed $seed, $n jogadores: não terminou em ${bot.steps} passos (cena ${s.state.sceneId}, fase ${s.state.phase})", end)
                endings[end!!] = (endings[end] ?: 0) + 1
                for (c in s.state.characters) {
                    assertTrue(c.hp in 1..c.maxHp)
                    assertEquals(Rules.levelForXp(c.xp).coerceAtMost(Rules.MAX_LEVEL), c.level)
                }
                assertEquals(s.state.rewardLedger.size, s.state.rewardLedger.toSet().size)
            }
        }
        println("Coroa — finais em 120 jogos aleatórios: $endings")
        assertTrue(endings.size >= 3)
    }

    @Test fun saveDaAventuraMedievalReabreNaMesmaAventura() {
        val dir = TestKit.tempDir()
        val store = SaveStore(dir, TestKit.all)
        val a = session(2, 1500)
        store.save(a.state)
        store.save(TestKit.newSession(1, seed = 1502).state)
        val list = store.list()
        assertTrue(list.any { it.contentId == CoroaCampaign.ID && it.adventure == "A Coroa de Brasa" })
        assertTrue(list.any { it.contentId == "luz_de_brisaleira" })
        val back = store.load(a.state.id)
        assertEquals(CoroaCampaign.ID, back.contentId)
        assertEquals("c1_javali", back.sceneId)
        // backup exportado e reimportado continua sendo da aventura medieval
        val json = store.exportBackup(a.state.id)
        val imported = store.importBackup(json)
        assertEquals(CoroaCampaign.ID, imported.contentId)
    }
}
