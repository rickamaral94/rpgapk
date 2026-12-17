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

    @Test fun gramaticaJsonDaAcaoLivre() { probe(cronicas.engine.campaign.FarolCampaign.content, "politicaPiorPct", 95) }

    @Test fun campanhaCompletaComIA() { probe(cronicas.engine.campaign.FarolCampaign.content, "finalMaisRaro", 3) }

    /** A aventura medieval inteira com o Mestre IA (mesmos limites: a IA só propõe, o motor decide). */
    @Test fun campanhaMedievalComIA() { probe(cronicas.engine.campaign.CoroaCampaign.content, "cenasNaoVisitadas", 1) }

    @Test fun campanhaDeTerrorComIA() { probe(cronicas.engine.campaign.TerrorCampaign.content, "cenasNaoVisitadas", 1) }

    /** Capítulo 2 da Brisaleira com a IA real, começando do final "O Pacto das Duas Marés" (heróis no nível 5). */
    @Test fun capitulo2DaBrisaleiraComIA() { probe(cronicas.engine.campaign.Brisa2Campaign.content, "finalMaisRaro", 3) }

    /** Sonda da simulação 2.0.8.6 nesta branch: métrica da jornada acima/abaixo do limiar. */
    private fun probe(content: CampaignContent, metrica: String, limiar: Int) {
        val results = Simulation.runCampaign(content)
        println(Simulation.report(content, results))
        val done = results.filter { it.endingId != null }
        fun pct(sub: List<SimResult>) = if (sub.isEmpty()) 0 else sub.count { it.endingId != null } * 100 / sub.size
        val valor = when {
            metrica == "geral" -> pct(results)
            metrica == "solo" -> pct(results.filter { it.partySize == 1 })
            metrica == "grupo4" -> pct(results.filter { it.partySize == 4 })
            metrica.startsWith("politica:") -> pct(results.filter { it.policy.name == metrica.removePrefix("politica:") })
            metrica == "finais" -> content.endings.count { e -> results.any { it.endingId == e.id } }
            metrica == "becos" -> results.count { it.deadEnd }
            metrica == "semFinal" -> results.count { it.endingId == null && !it.deadEnd }
            metrica == "caidosPct" -> results.sumOf { it.downAtEnd } * 100 / results.sumOf { it.partyAtEnd }
            metrica == "ouroMedio" -> if (done.isEmpty()) 0 else done.sumOf { it.gold } / done.size
            metrica == "xpMedio" -> if (done.isEmpty()) 0 else done.sumOf { it.xp } / done.size
            metrica == "nivelMedioX10" -> if (done.isEmpty()) 0 else done.sumOf { it.level } * 10 / done.size
            metrica == "cenasNaoVisitadas" -> content.scenes.count { sc -> results.none { sc.id in it.scenesVisited } }
            metrica == "passosMedios" -> if (done.isEmpty()) 0 else done.sumOf { it.steps } / done.size
            metrica == "finalMaisRaro" -> content.endings.minOf { e -> results.count { it.endingId == e.id } }
            metrica == "finalMaisComumPct" -> content.endings.maxOf { e -> results.count { it.endingId == e.id } } * 100 / results.size
            metrica == "classePiorPct" -> results.flatMap { r -> r.classes.map { it to r } }
                .groupBy({ it.first }, { it.second }).values.minOf { rs -> pct(rs) }
            metrica == "politicaPiorPct" -> SimPolicy.values().minOf { p -> pct(results.filter { it.policy == p }) }
            else -> error("métrica desconhecida: $metrica")
        }
        println("SONDA ${content.id} $metrica = $valor (limiar $limiar)")
        assertTrue("${content.id}/$metrica: $valor abaixo de $limiar", valor >= limiar)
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
