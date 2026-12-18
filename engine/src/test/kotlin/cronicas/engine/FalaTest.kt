package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

/**
 * Rodada de fala 2.0.10 (camadas 1 e 3): prompt com exemplos e instruções de estilo,
 * e entonação no roteiro de voz. Determinístico: nenhuma guarda pode enfraquecer.
 */
class FalaTest {

    // ---------------------------------------------------------------- camada 1: prompt

    @Test fun promptTemEstiloExemplosEGuardasIntactas() {
        for (content in TestKit.all) {
            val p = Prompts.system(content)
            // estilo: ritmo, pontuação como entonação, humor com limite
            assertTrue(p, p.contains("Pontuação é entonação"))
            assertTrue(p, p.contains("reticências"))
            assertTrue(p, p.contains("Humor e calor cabem quando a cena permite"))
            assertTrue(p, p.contains("recolha o humor"))
            assertTrue(p, p.contains("frase genérica"))
            // exemplos de tom, marcados como não-fatos
            assertTrue(p, p.contains("Exemplos de tom"))
            assertTrue(p, p.contains("não são fatos da história"))
            assertTrue(p, p.contains("não copie as palavras"))
            // guardas intactas, palavra por palavra nas partes críticas
            assertTrue(p, p.contains("Use apenas os FATOS fornecidos. Não invente pistas, segredos, itens, recompensas"))
            assertTrue(p, p.contains("Nunca revele o que o grupo ainda não descobriu"))
            assertTrue(p, p.contains("Nunca decida nem mude o resultado de dados"))
            assertTrue(p, p.contains("Não fale de mecânicas, números, pontos de vida ou XP"))
            // orçamento: o sistema inteiro cabe folgado no contexto de 4096 do Qwen2.5-1.5B
            println("system ${content.title}: ${p.length} caracteres")
            assertTrue("prompt de sistema grande demais: ${p.length}", p.length < 5200)
        }
    }

    @Test fun exemplosCombinamComOClimaDaCampanha() {
        val fantasia = Prompts.system(TestKit.content)
        assertTrue(fantasia.contains("Taverneiro fofoqueiro"))
        assertTrue(fantasia.contains("Guarda seca"))
        assertTrue(fantasia.contains("Vilão educado"))
        val terror = Prompts.system(cronicas.engine.campaign.TerrorCampaign.content)
        assertFalse("terror sem exemplo bem-humorado de taverna", terror.contains("Taverneiro fofoqueiro"))
        assertTrue(terror.contains("copie a contenção"))
        assertTrue(terror.contains("Não invente visões"))
    }

    private class CapturaBackend(val resposta: String) : LlmBackend {
        override val modelName = "captura de teste"
        var system = ""; var user = ""
        override fun generate(system: String, user: String, grammar: String?, maxTokens: Int, temperature: Float, onText: ((String) -> Boolean)?): String {
            this.system = system; this.user = user; return resposta
        }
    }

    @Test fun tarefaDaFalaPedeReacaoPontuacaoEHumorDoHumorAtual() {
        val s = TestKit.newSession(2, seed = 7)
        s.choose("aceitar"); s.choose("ir_taverna")
        val backend = CapturaBackend("Forasteiro? Ah, meu amigo... uns seis de casaco pardo, pagando com moeda nova do Consórcio e rondando o passadiço.")
        val reply = AiMaster(backend).npcReply(s.engine, s.state, "joca", "Viu algum forasteiro diferente por aqui?")
        assertEquals(Source.IA, reply.source)
        val u = backend.user
        assertTrue(u, u.contains("Comece reagindo à pergunta"))
        assertTrue(u, u.contains("use a pontuação para a voz"))
        assertTrue(u, u.contains("rancoroso ou com medo, nada de graça"))
        assertTrue(u, u.contains("PERSONALIDADE:"))
        // o fato oficial continua sendo a única fonte da informação
        assertTrue(u, u.contains("fato oficial"))
    }

    @Test fun humorAtualLevaInstrucaoDePontuacao() {
        assertTrue(Mood.MEDO.tone.contains("reticências"))
        assertTrue(Mood.RANCOR.tone.contains("sem graça"))
        assertTrue(Mood.GRATIDAO.tone.contains("graça breve"))
    }

    // ---------------------------------------------------------------- camada 3: entonação

    @Test fun pausaSegueAPontuacao() {
        val segs = SpeechScript.build(listOf(
            "A chuva bate no telhado. Vocês ouviram isso? O sino tocou sozinho! E depois... silêncio." to false,
        ))
        val pauses = segs.map { it.text to it.pauseAfterMs }
        assertEquals(SpeechScript.SENTENCE_PAUSE, pauses.first { it.first.endsWith("telhado.") }.second)
        assertEquals(SpeechScript.QUESTION_PAUSE, pauses.first { it.first.endsWith("isso?") }.second)
        assertEquals(SpeechScript.EXCLAIM_PAUSE, pauses.first { it.first.endsWith("sozinho!") }.second)
        assertEquals(SpeechScript.ELLIPSIS_PAUSE, pauses.first { it.first.endsWith("depois…") }.second)
        assertEquals(0, segs.last().pauseAfterMs)
        assertTrue(SpeechScript.ELLIPSIS_PAUSE > SpeechScript.QUESTION_PAUSE)
        assertTrue(SpeechScript.QUESTION_PAUSE > SpeechScript.SENTENCE_PAUSE)
    }

    @Test fun prosodiaSegueAPontuacao() {
        val segs = SpeechScript.build(listOf(
            "Vocês ouviram isso? O sino tocou sozinho! E depois... silêncio total na vila inteira." to false,
        ))
        val q = segs.first { it.text.endsWith("isso?") }
        assertTrue("pergunta sobe o tom", q.pitchFactor > 1f)
        val e = segs.first { it.text.endsWith("sozinho!") }
        assertTrue("exclamação aperta o ritmo e sobe o tom", e.rateFactor > 1f && e.pitchFactor > 1f)
        val h = segs.first { it.text.endsWith("depois…") }
        assertTrue("hesitação arrasta e desce o tom", h.rateFactor < 1f && h.pitchFactor < 1f)
        val plain = SpeechScript.build(listOf("A chuva bate nas janelas da estalagem cheia de gente." to false)).single()
        assertEquals(1f, plain.rateFactor, 0.001f); assertEquals(1f, plain.pitchFactor, 0.001f)
    }

    @Test fun falaCurtaDePersonagemNaoAchata() {
        val segs = SpeechScript.build(listOf(
            "Demoraram. O mar não espera, e eu também não — mas sentem, que a sopa ainda está quente." to true,
        ))
        assertEquals("Demoraram.", segs.first().text)
        assertTrue(segs.first().dialogue)
        assertTrue("frase seca pesa mais devagar", segs.first().rateFactor < 1f)
        assertTrue(segs.first().pauseAfterMs >= SpeechScript.SPEAKER_PAUSE)
    }

    @Test fun fraseLongaQuebraNaClausulaSemPerderLetras() {
        val longa = "Os mergulhadores descem pelo cabo de aço até o casco partido, com as lanternas acesas " +
            "debaixo da água escura; lá embaixo, entre as tábuas podres e as redes velhas, eles procuram o cofre " +
            "de chumbo que o Consórcio jura não existir."
        val segs = SpeechScript.build(listOf(longa to false), maxChars = 220)
        assertTrue("quebrou na cláusula: $segs", segs.size >= 2)
        assertTrue(segs.first().text.endsWith(";"))
        assertEquals(SpeechScript.CLAUSE_PAUSE + 50, segs.first().pauseAfterMs)
        fun letters(parts: List<SpeechSegment>) = parts.joinToString("") { it.text }.filter { it.isLetterOrDigit() }
        assertEquals(longa.filter { it.isLetterOrDigit() }, letters(segs))
        assertTrue(segs.all { it.text.length <= 220 })
    }

    @Test fun palavraGritadaGanhaTom() {
        val segs = SpeechScript.build(listOf("Ninguém passa daqui, NÃO passa!" to true))
        assertTrue(segs.single().pitchFactor > 1.08f)
    }

    @Test fun tetoDeFraseEFallbackContinuam() {
        // correções da 2.0.8.8: teto por trecho e texto sem letras não gera fala
        val longo = (1..40).joinToString(", ") { "a maré sobe devagar sobre as pedras do cais número $it" }
        val segs = SpeechScript.build(listOf(longo to false), maxChars = 220)
        assertTrue(segs.all { it.text.length <= 220 })
        assertTrue(SpeechScript.build(listOf("***\n\n---" to false)).isEmpty())
        assertEquals(0, segs.last().pauseAfterMs)
    }
}
