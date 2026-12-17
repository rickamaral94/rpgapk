package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

/** Limpeza do texto gerado pelo modelo (casos tirados da transcrição real da campanha com IA). */
class PromptsTest {
    @Test fun tiraRepeticoesListasERegras() {
        val raw = """A faroleira liberta Ilda Maresia, que estava amarrada a uma cadeira. Ela ergue o queixo e diz: "Demoraram."

A faroleira liberta Ilda Maresia, que estava amarrada a uma cadeira. Marta Salgueiro — Teste de Intuição: d20 17 e 17 = 17 contra CD 13 → SUCESSO. O vento uiva lá fora.

Tarefas:
1. Ilda pode dizer algo sobre o farol."""
        val t = Prompts.polish(raw, emptyList())
        assertEquals(1, Regex("A faroleira liberta").findAll(t).count())
        assertFalse(t.contains("d20")); assertFalse(t.contains("Tarefas")); assertFalse(t.contains("1."))
        assertTrue(t.contains("O vento uiva lá fora."))
    }

    @Test fun naoRepeteNarracaoAnteriorECortaFraseIncompleta() {
        val prev = listOf("A praça está escura e a bruma sobe devagar pela ladeira.")
        val t = Prompts.polish("A praça está escura e a bruma sobe devagar pela ladeira. Joca acena do balcão da taverna. E então o vento", prev)
        assertEquals("Joca acena do balcão da taverna.", t)
    }

    /** Casos da partida do capítulo 2 da Brisaleira com a IA real (1.7.0). */
    @Test fun tiraAnuncioRotuloDeNomeEEcoDaOpcao() {
        val acao = listOf("Olhar a baía com atenção, do alto da estrada")
        val names = listOf("Marta Salgueiro", "Ilda Maresia")
        val t = Prompts.polish("Aqui está a cena:\nMarta Salgueiro: Olhar a baía com atenção, do alto da estrada.\n\nIlda Maresia: \"Até que enfim\", diz a faroleira, apontando a luneta para o navio branco.", emptyList(), names, acao)
        assertFalse(t, t.contains("Aqui está"))
        assertFalse(t, t.contains("Olhar a baía"))
        assertFalse(t, t.startsWith("Ilda Maresia:"))
        assertTrue(t, t.contains("apontando a luneta para o navio branco"))
    }

    @Test fun ecoDaFalaDoJogadorNaoViraFalaDoPersonagem() {
        val player = "Pergunto ao Tomé o que a Ilda diria se visse a baía assim"
        val reply = runCatching { Prompts.polish("Pergunto ao Tomé o que a Ilda diria se visse a baía assim.", emptyList(), echoes = listOf(player)) }
        assertTrue("o eco some e a fala cai para o roteiro", reply.isFailure)
    }

    @Test fun tiraTituloDaCenaSoltoEFraseQueAcabaEmDoisPontos() {
        val t = Prompts.polish("O amanhecer\n\nAmanhece. O mar volta onde sempre esteve.\n\nConsequência concreta:\n\nOs barcos flutuam de novo nas docas.", emptyList(), echoes = listOf("O amanhecer"))
        assertFalse(t, t.startsWith("O amanhecer"))
        assertFalse(t, t.contains("Consequência"))
        assertTrue(t, t.contains("Os barcos flutuam"))
    }

    @Test fun tiraPedacosDoPedido() {
        val t = Prompts.polish("Este resultado é definitivo. Na primeira frase, diga o que o personagem conseguiu ou o que impediu a ação. Ato II: O Casco da Estrela - Resolução. Saluá abraça Ainá sem dizer nada.", emptyList())
        assertEquals("Saluá abraça Ainá sem dizer nada.", t)
    }

    @Test fun narracaoQueCitaAAcaoEAcrescentaFica() {
        val acao = listOf("Ajudar os moradores a levar os peixes para as poças fundas")
        val t = Prompts.polish("Ilan Corvo ajuda os moradores a levar os peixes para as poças fundas, e um velho pescador aperta a mão dele com força.", emptyList(), echoes = acao)
        assertTrue(t, t.contains("velho pescador"))
    }

    @Test fun palavraFalhaMinusculaNaoESuprimida() {
        val t = Prompts.polish("A corda escorrega e a tentativa falha por pouco. Vocês recuam, encharcados.", emptyList())
        assertTrue(t.contains("falha por pouco"))
    }

    @Test(expected = IllegalStateException::class)
    fun textoSoComRegrasViraErroParaUsarORoteiro() { Prompts.polish("d20 = 17 contra CD 12 → SUCESSO", emptyList()) }

    @Test fun falaPrecisaTransmitirOFatoOficial() {
        val answer = "Seis forasteiros de casaco pardo chegaram há uma semana e pagam com moeda nova do Consórcio."
        assertTrue(Prompts.conveys("Vi sim: uns seis forasteiros de casaco pardo, pagando com moeda nova do Consórcio.", answer))
        assertFalse(Prompts.conveys("Seus vizinhos são como as almas dos marinheiros mortos. Não sei de forasteiro nenhum.", answer))
    }
}

/** Segunda tentativa do Mestre IA: modelo pequeno falha uma vez, a guarda continua valendo na outra. */
class AiMasterRetryTest {
    private class FilaBackend(vararg respostas: String) : LlmBackend {
        override val modelName = "fila de teste"
        private val fila = ArrayDeque(respostas.toList())
        var chamadas = 0
            private set
        override fun generate(system: String, user: String, grammar: String?, maxTokens: Int, temperature: Float, onText: ((String) -> Boolean)?): String {
            chamadas++
            return fila.removeFirst()
        }
    }

    private fun sessaoNaTaverna(): GameSession {
        val s = TestKit.newSession(2, seed = 7)
        s.choose("aceitar"); s.choose("ir_taverna")
        return s
    }

    @Test fun falaQueNaoTransmiteOFatoTentaDeNovoAntesDoRoteiro() {
        // a pergunta casa direto com o assunto "forasteiros": o modelo só escreve a fala
        val backend = FilaBackend(
            "Seus vizinhos são como as almas dos marinheiros mortos. Não sei de forasteiro nenhum.",
            "Vi sim: uns seis forasteiros de casaco pardo, pagando com moeda nova do Consórcio e rondando o passadiço.",
        )
        val s = sessaoNaTaverna()
        val ai = AiMaster(backend)
        val reply = ai.npcReply(s.engine, s.state, "joca", "Viu algum forasteiro diferente por aqui?")
        assertEquals(Source.IA, reply.source)
        assertEquals("forasteiros", reply.topicId)
        assertEquals(2, backend.chamadas)
        assertNull(ai.lastError)
    }

    @Test fun falaQueNuncaTransmiteOFatoCaiParaORoteiro() {
        val backend = FilaBackend(
            "Não sei de nada disso, amigo.",
            "Também não vi ninguém diferente por aqui.",
            "Nunca reparei em gente nova na vila, não.",
        )
        val s = sessaoNaTaverna()
        val ai = AiMaster(backend)
        val reply = ai.npcReply(s.engine, s.state, "joca", "Viu algum forasteiro diferente por aqui?")
        assertEquals(Source.ROTEIRO, reply.source)
        assertEquals("forasteiros", reply.topicId)
        assertEquals(3, backend.chamadas)
    }

    @Test fun interpretacaoForaDoFormatoTentaDeNovo() {
        val backend = FilaBackend(
            "claro! aqui está o plano que você pediu",
            """{"tipo":"teste","pericia":"ATLETISMO","dificuldade":"media","narracao":"Você procura apoio nas pedras do muro."}""",
        )
        val s = sessaoNaTaverna()
        val ai = AiMaster(backend)
        val plan = ai.interpretFreeAction(s.engine, s.state, "Tento escalar o muro dos fundos")
        assertTrue(plan is FreeActionPlan.Test)
        assertEquals(2, backend.chamadas)
        assertNull(ai.lastError)
    }
}

class SpeakerTest {
    @org.junit.Test fun tiraNomeEAspasDaFala() {
        org.junit.Assert.assertEquals("Sim, vi. São uns seis de casaco pardo.", Prompts.stripSpeaker("Joca Ferrugem: \"Sim, vi. São uns seis de casaco pardo.", "Joca Ferrugem"))
        org.junit.Assert.assertEquals("Demoraram.", Prompts.stripSpeaker("Ilda: “Demoraram.”", "Ilda Maresia"))
    }
}
