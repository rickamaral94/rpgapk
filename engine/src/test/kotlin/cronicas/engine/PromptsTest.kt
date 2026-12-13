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

class SpeakerTest {
    @org.junit.Test fun tiraNomeEAspasDaFala() {
        org.junit.Assert.assertEquals("Sim, vi. São uns seis de casaco pardo.", Prompts.stripSpeaker("Joca Ferrugem: \"Sim, vi. São uns seis de casaco pardo.", "Joca Ferrugem"))
        org.junit.Assert.assertEquals("Demoraram.", Prompts.stripSpeaker("Ilda: “Demoraram.”", "Ilda Maresia"))
    }
}
