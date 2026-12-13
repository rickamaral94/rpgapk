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

    @Test fun gramaticaJsonDaAcaoLivre() {
        val l = llm()
        val s = TestKit.newSession(2, seed = 7)
        s.choose("aceitar"); s.choose("ir_taverna")
        val ai = AiMaster(l)
        val plan = ai.interpretFreeAction(s.engine, s.state, "Eu me aproximo do balcão e pergunto ao taverneiro se viu algum forasteiro estranho")
        println("Plano da IA: $plan  erro=${ai.lastError}")
        assertNull(ai.lastError)
        assertTrue(plan is FreeActionPlan.Talk || plan is FreeActionPlan.UseChoice || plan is FreeActionPlan.Test || plan is FreeActionPlan.Narrate)
        val reply = ai.npcReply(s.engine, s.state, "joca", "Viu algum forasteiro diferente por aqui?")
        println("Joca (IA): ${reply.text}  assunto=${reply.topicId}  erro=${reply.fallbackReason}")
        assertEquals(Source.IA, reply.source)
        l.close()
    }

    @Test fun campanhaCompletaComIA() {
        val l = llm()
        val timed = Timed(l)
        val ai = AiMaster(timed)
        val engine = GameEngine(TestKit.content, DefaultRng(77))
        val (state, ev) = engine.newCampaign("Teste IA", TestKit.party(2), DmMode.IA, id = "ia")
        val out = File(System.getProperty("java.io.tmpdir"), "campanha_ia_transcricao.txt").also { it.writeText("") }
        val session = GameSession(engine, state, ai) {}
        session.start(ev)
        val prefs = mapOf(
            "a1_chegada" to listOf("aceitar"),
            "a1_vila" to listOf("ir_taverna", "ir_casa", "ir_passadico"),
            "a1_taverna" to listOf("boatos", "observar_rosa", "voltar"),
            "a1_casa" to listOf("acalmar", "vasculhar", "voltar"),
            "a1_farol" to listOf("escutar", "lutar"),
            "a1_farol_topo" to listOf("examinar", "descer"),
            "a1_conselho" to listOf("fim_ato1"),
            "a2_encruzilhada" to listOf("ir_gruta", "ir_arquivo", "ir_armazem", "ir_benedita", "preparar"),
            "a2_gruta" to listOf("devolver_concha", "mostrar_pagina", "prova", "aprender_canto", "voltar"),
            "a2_arquivo" to listOf("pesquisar", "voltar"),
            "a2_armazem" to listOf("arrombar", "invadir"),
            "a2_ilda" to listOf("ouvir_ilda", "seguir"),
            "a2_benedita" to listOf("revelar", "voltar"),
            "a2_noite_bruma" to listOf("cantar", "defender_aliados", "defender"),
            "a3_descida" to listOf("alcapao", "nadar"),
            "a3_porta" to listOf("cantar", "forcar"),
            "a3_confronto" to listOf("mediar", "lutar_quina"),
            "a3_decisao" to listOf("libertar", "reacender"),
        )
        // Ações livres digitadas, interpretadas pela IA (testes, conversas ou narração)
        val free = mapOf(
            "a1_vila" to "Olho para o farol apagado e tento ouvir se há algum som vindo do mar",
            "a1_taverna" to "Pergunto ao taverneiro Joca se ele viu forasteiros estranhos na vila",
            "a1_docas" to "Tento escalar os destroços para ver o porão do barco",
            "a2_gruta" to "Cumprimento Saluá com respeito e digo que viemos ouvir a história do seu povo",
            "a3_porta" to "Encosto a mão na parede de madrepérola e escuto os ecos",
        )
        val bot = Bot(session, prefs, dice = 17, freeActions = free, log = { out.appendText(it + "\n") })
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
    }
}
