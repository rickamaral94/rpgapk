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

    @Test fun textoSemLetrasNaoGeraFala() {
        assertTrue(SpeechScript.build(listOf("***\n\n---" to false)).isEmpty())
    }
}
