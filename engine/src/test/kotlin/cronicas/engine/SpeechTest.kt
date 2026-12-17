package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class SpeechTest {
    @Test fun leTermosDeRegraPorExtenso() {
        assertEquals("Role um dado de vinte contra dificuldade 13.", SpeechScript.normalize("Role d20 contra CD 13."))
        assertEquals("Sofre dois dados de seis mais três de dano e perde pontos de vida.", SpeechScript.normalize("Sofre 2d6+3 de dano e perde PV."))
        assertEquals("Ganha 20 de experiência.", SpeechScript.normalize("Ganha 20 de **XP**."))
    }

    @Test fun separaFalasDaNarracao() {
        val parts = SpeechScript.splitDialogue("Hugo agarra a mão de vocês. \"Levaram ela para a floresta!\" Ele engole o choro.")
        assertEquals(listOf("Hugo agarra a mão de vocês." to false, "Levaram ela para a floresta!" to true, "Ele engole o choro." to false), parts)
        assertEquals(listOf("Ninguém passa!" to true), SpeechScript.splitDialogue("— Ninguém passa!"))
    }

    @Test fun roteiroTemPausasEFalaDeNpcComOutraVoz() {
        val segs = SpeechScript.build(listOf(
            "A chuva bate nas janelas da estalagem, que está cheia. Lá dentro há fogo.\n\nDe repente a porta se abre." to false,
            "Goblins levaram a minha filha!" to true,
        ))
        assertTrue(segs.size >= 3)
        assertTrue(segs.any { it.pauseAfterMs == SpeechScript.PARAGRAPH_PAUSE })
        assertTrue(segs.last().dialogue)
        assertEquals(0, segs.last().pauseAfterMs)
        assertTrue(segs.none { it.text.contains('*') || it.text.isBlank() })
    }

    @Test fun paragrafoLongoSemPontoFinalQuebraEmTrechosCurtos() {
        // parágrafo típico de IA: só vírgulas, sem ponto final — não pode virar uma síntese gigante
        val longo = (1..40).joinToString(", ") { "a maré sobe devagar sobre as pedras do cais número $it" }
        val segs = SpeechScript.build(listOf(longo to false), maxChars = 220)
        assertTrue(segs.size > 3)
        assertTrue(segs.all { it.text.length <= 220 })
        assertTrue(segs.dropLast(1).all { it.text.endsWith(",") })
    }

    @Test fun textoSemLetrasNaoGeraFala() {
        assertTrue(SpeechScript.build(listOf("***\n\n---" to false)).isEmpty())
    }
}
