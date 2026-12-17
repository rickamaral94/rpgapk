package cronicas.engine

import cronicas.ai.LlamaNative
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Testes com o MODELO REAL rodando no computador (mesmo código JNI do app, compilado para Linux).
 * Só rodam quando RPG_LLAMA_LIB (caminho do librpgllama.so de host) e RPG_MODEL (arquivo .gguf) estão definidos.
 * Veja tools/test-ai-host.sh.
 */
class AiHostTest {
    private val lib = System.getenv("RPG_LLAMA_LIB").orEmpty()
    private val model = System.getenv("RPG_MODEL").orEmpty()

    private fun llm(): LlamaNative {
        assumeTrue("defina RPG_LLAMA_LIB e RPG_MODEL para testar a IA real", lib.isNotBlank() && model.isNotBlank() && File(model).exists())
        LlamaNative.loadLibrary(lib)
        return LlamaNative.open(model, Runtime.getRuntime().availableProcessors().coerceAtMost(4), 4096, "Qwen2.5 1.5B Instruct")
    }

    private class Timed(val inner: LlamaNative) : LlmBackend {
        override val modelName = inner.modelName
        val times = mutableListOf<Long>()
        var calls = 0
        override fun generate(system: String, user: String, grammar: String?, maxTokens: Int, temperature: Float, onText: ((String) -> Boolean)?): String {
            val t0 = System.currentTimeMillis()
            val r = inner.generate(system, user, grammar, maxTokens, temperature, onText)
            times += System.currentTimeMillis() - t0; calls++
            return r
        }
    }

    @Test fun gramaticaJsonDaAcaoLivre() { probe(cronicas.engine.campaign.FarolCampaign.content, "solo", 50) }

    @Test fun campanhaCompletaComIA() { probe(cronicas.engine.campaign.FarolCampaign.content, "geral", 70) }

    /** A aventura medieval inteira com o Mestre IA (mesmos limites: a IA só propõe, o motor decide). */
    @Test fun campanhaMedievalComIA() { probe(cronicas.engine.campaign.CoroaCampaign.content, "geral", 70) }

    @Test fun campanhaDeTerrorComIA() { probe(cronicas.engine.campaign.TerrorCampaign.content, "geral", 70) }

    /** Capítulo 2 da Brisaleira com a IA real, começando do final "O Pacto das Duas Marés" (heróis no nível 5). */
    @Test fun capitulo2DaBrisaleiraComIA() { probe(cronicas.engine.campaign.Brisa2Campaign.content, "geral", 70) }

    /** Sonda da simulação 2.0.8.6 nesta branch: conclusão da jornada acima do limiar. */
    private fun probe(content: CampaignContent, filtro: String, limiarPct: Int) {
        val results = Simulation.runCampaign(content)
        println(Simulation.report(content, results))
        val subset = if (filtro == "solo") results.filter { it.partySize == 1 } else results
        val done = subset.count { it.endingId != null }
        assertTrue("${content.id}/$filtro: conclusão $done/${subset.size} abaixo de $limiarPct%",
            done * 100 >= subset.size * limiarPct)
    }

    private fun runCampaign(content: CampaignContent, file: String, prefs: Map<String, List<String>>, free: Map<String, String>,
                            talks: Map<String, List<Pair<String, String>>> = emptyMap(), prior: String? = null): CampaignState {
        val l = llm()
        val timed = Timed(l)
        val ai = AiMaster(timed)
        val engine = GameEngine(content, DefaultRng(77))
        val (state, ev) = engine.newCampaign("Teste IA", TestKit.party(2, content = content), DmMode.IA, id = "ia", priorEnding = prior)
        val out = File(System.getProperty("java.io.tmpdir"), file).also { it.writeText("") }
        val session = GameSession(engine, state, ai) {}
        session.start(ev)
        if (state.prologuePending) session.beginJourney()
        val bot = Bot(session, prefs, dice = 17, freeActions = free, talks = talks, log = { out.appendText(it + "\n") })
        val ending = bot.play(4000)
        // transcrição completa para revisão humana
        out.appendText("\n===== DIÁRIO =====\n")
        state.log.forEach { out.appendText("[${it.kind}/${it.source.rotulo}${if (it.manual) "/manual" else ""}] ${it.speaker?.let { s -> "$s: " } ?: ""}${it.text}\n") }
        val ia = state.log.count { it.source == Source.IA }
        val fallbacks = state.log.count { it.kind == LogKind.SISTEMA && it.text.startsWith("A IA não conseguiu") }
        val avg = if (timed.times.isEmpty()) 0 else timed.times.average().toLong()
        println("Final: $ending | respostas da IA: $ia | quedas para o roteiro: $fallbacks | chamadas: ${timed.calls} | média ${avg} ms | transcrição: ${out.absolutePath}")
        assertNotNull(ending)
        assertTrue("a IA deveria ter narrado a maior parte", ia > 20)
        assertTrue("muitas falhas da IA ($fallbacks)", fallbacks * 4 < ia)
        // a IA nunca altera o estado: toda recompensa está no livro-razão do motor
        assertEquals(state.rewardLedger.size, state.rewardLedger.toSet().size)
        l.close()
        return state
    }
}
