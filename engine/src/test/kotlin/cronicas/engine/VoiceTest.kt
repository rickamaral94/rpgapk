package cronicas.engine

import cronicas.engine.voice.PiperVoiceConfig
import cronicas.engine.voice.PtPhonemizer
import cronicas.engine.voice.PtText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceTest {
    private val ph = PtPhonemizer()
    private fun say(t: String) = ph.phonemize(t).joinToString(" ") { it.joinToString("") }
    private val config by lazy {
        PiperVoiceConfig.parse(javaClass.getResource("/voz/pt_BR-faber-medium.onnx.json")!!.readText())
    }

    @Test fun textoParaVoz() {
        assertEquals("Às três horas e trinta e três, doze moedas.", PtText.normalize("Às 3h33, 12 moedas."))
        assertEquals("Ato dois, a maré sobe.", PtText.normalize("Ato II · a maré sobe."))
        assertEquals("doutor Silva, fim.", PtText.normalize("Dr. Silva (fim)."))
        assertFalse(PtText.normalize("três pistas (fim) , e mais").contains(" ,"))
        assertEquals("mil novecentos e vinte e seis", PtText.normalize("1926"))
    }

    /** Frases conferidas contra a pronúncia que as vozes aprenderam (referência gerada no computador, tools/voice). */
    @Test fun pronunciaIgualAReferencia() {
        val casos = mapOf(
            "Algo grande se mexe lá em cima, nos galhos." to "ˈaʊɡʊ ɡɾˈɐ̃ndʒɪ sɪ mˈɛʃɪ lˈa eɪn sˈimɐ, nʊz ɡˈaʎʊs.",
            "Caminho de pedra que só aparece na maré baixa." to "kˌɐmˈiɲʊ dʒɪ pˈɛdɾɐ kɪ sˈɔ ˌapaɾˈɛsɪ na maɾˈɛ bˈaɪʃɐ.",
            "E o eco aponta para baixo, muito abaixo do farol." to "iʲ u ˈɛkw ˌapˈõntɐ pˌaɾɐ bˈaɪʃʊ, mˈũɪ̃tw ˌabˈaɪʃʊ dʊ faɾˈɔw.",
            "Vocês avançam pelo salão quente, entre os mortos." to "vosˈez ˌavˈɐ̃nsɐ̃ʊ̃ pˌelʊ salˈɐ̃ʊ̃ kˈẽntʃɪ, ˈẽntɾiʲ ʊz mˈɔɾtʊs.",
            "Em Porto Aurífero, ela guiaria cem navios." to "eɪm pˈoɾtw ˌaʊɾˈifeɾʊ, ˈɛlɐ ɡˌiʲaɾˈiʲɐ sˈeɪn nˌavˈiʲʊs.",
            "Olhar a janela acesa do outro lado do canal" to "oʎˈaɾ a ʒˌɐnˈɛlɐ ˌasˈezɐ dw ˈoʊtɾʊ lˈadʊ dʊ kɐ̃nˈaʊ",
        )
        for ((t, ref) in casos) assertEquals(t, java.text.Normalizer.normalize(ref, java.text.Normalizer.Form.NFD), say(t))
    }

    @Test fun ligacaoEntrePalavras() {
        assertEquals("dʒj ˌumɐ kˈazɐ.", java.text.Normalizer.normalize(say("de uma casa."), java.text.Normalizer.Form.NFC))
        val nfc = { t: String -> java.text.Normalizer.normalize(say(t), java.text.Normalizer.Form.NFC) }
        assertTrue(nfc("com elas."), nfc("com elas.").startsWith("kõŋ "))
        assertTrue(nfc("os olhos."), nfc("os olhos.").startsWith("ʊz "))
        assertTrue(nfc("os passos."), nfc("os passos.").startsWith("ʊs "))
    }

    @Test fun frasesEPausas() {
        val s = ph.phonemize("Primeira frase, com vírgula. Segunda frase! Terceira?")
        assertEquals(3, s.size)
        assertEquals(".", s[0].last()); assertEquals("!", s[1].last()); assertEquals("?", s[2].last())
        assertTrue(s[0].joinToString("").contains(", "))
    }

    @Test fun idsNoFormatoDoPiper() {
        val ids = config.toIds(listOf("m", "a", "ɪ", "s", "."))
        val m = config.phonemeIdMap
        // ^ _ m _ aɪ _ s _ . _ $
        val esperado = listOf("^", "_", "m", "_", "aɪ", "_", "s", "_", ".", "_", "$").map { m.getValue(it).single().toLong() }
        assertEquals(esperado, ids.toList())
    }

    /** Todo texto das três aventuras vira fonemas que a voz conhece e treinou (nada é pulado em silêncio). */
    @Test fun todoTextoDasAventurasViraFonemasConhecidos() {
        val trained = config.phonemeCounts.keys + setOf("ɔɪ")
        val unknown = mutableListOf<String>()
        var sentences = 0
        for (t in VoiceCorpusDump.campaignTexts()) for (seg in SpeechScript.build(listOf(t to false))) {
            for (s in ph.phonemize(PtText.normalize(seg.text))) {
                sentences++
                config.toIds(s, unknown)
                config.mergeClusters(s).filter { it !in trained }.let { unknown += it }
            }
        }
        assertTrue(sentences > 3000)
        assertEquals("fonemas fora da voz: ${unknown.groupingBy { it }.eachCount()}", 0, unknown.size)
    }
}
