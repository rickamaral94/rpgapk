package cronicas.engine

import cronicas.engine.campaign.*
import org.junit.Assert.*
import org.junit.Test

class EditorialTest {
    @Test fun retratosMantemOsIdsDasFichas() {
        for ((campaign, prefix) in listOf(FarolCampaign.content to "retrato_0", TerrorCampaign.content to "retrato_t0")) {
            assertEquals((1..8).map { prefix + it }, campaign.portraits.take(8).map { it.first })
        }
    }

    @Test fun cadaClasseTemDoisRetratosExclusivos() {
        val seen = mutableSetOf<String>()
        // Um capítulo de continuação usa os mesmos retratos da aventura que continua (ArtTest confere).
        for (c in Campaigns.all.filter { it.continues == null }) {
            val draft = CharacterDraft.blank(c)
            assertEquals(c.classIds.toSet(), c.classPortraits.keys)
            assertEquals(c.classPortraits.getValue(draft.clazz).female, draft.portrait)
            for (id in c.classIds) {
                val pair = c.classPortraits.getValue(id)
                for (portrait in listOf(pair.female, pair.male)) {
                    assertTrue(seen.add(portrait))
                    assertEquals(1, c.portraits.count { it.first == portrait })
                }
                draft.selectClass(c, id)
                assertEquals(pair.female, draft.portrait)
            }
            draft.portrait = c.classPortraits.getValue(draft.clazz).male
            for (id in c.classIds) {
                draft.selectClass(c, id)
                assertEquals(c.classPortraits.getValue(id).male, draft.portrait)
            }
            val extra = c.portraits.first { it.first !in seen }.first
            draft.portrait = extra
            draft.selectClass(c, c.classIds.first())
            assertEquals(extra, draft.portrait)
        }
    }

    @Test fun narradorRespeitaHorasTitulosEFalas() {
        val line = "Em Sant'Ana, o Dr. Ferraz diz às 3h33. 'Fechem a porta!'"
        val parts = SpeechScript.build(listOf(line to false))
        assertEquals(listOf(false, true), parts.map { it.dialogue })
        assertEquals("Em Sant'Ana, o doutor Ferraz diz às três horas e trinta e três.", parts.first().text)
        assertEquals("Fechem a porta!", parts.last().text)
    }

    @Test fun limiteDaVozNaoCortaOFinal() {
        val text = "A chuva parou e vocês ouvem passos perto da porta do moinho."
        val parts = SpeechScript.build(listOf(text to true), maxChars = 14)
        assertTrue(parts.all { it.dialogue && it.text.length <= 14 })
        assertEquals(text, parts.joinToString(" ") { it.text })
        assertEquals(0, parts.last().pauseAfterMs)
    }

    @Test fun lucioSalvoNaoVoltaParaAFila() {
        val g = TestKit.newSession(content = TerrorCampaign.content)
        val s = g.state
        s.sceneId = "c2_enfermaria"
        assertTrue(g.engine.sceneText(s).contains("Vocês demoraram"))
        s.flags["lucio_salvo"] = 1
        assertFalse(g.engine.sceneText(s).contains("Vocês demoraram"))
        assertFalse(g.engine.npcsHere(s).any { it.id == "lucio" })
        s.sceneId = "c2_sessao"
        assertFalse(g.engine.sceneText(s).contains("segura uma vela"))
        s.flags.remove("lucio_salvo")
        assertTrue(g.engine.sceneText(s).contains("segura uma vela"))
    }

    @Test fun cadaEncontroMostraApenasQuemEstaPresente() {
        val g = TestKit.newSession(content = FarolCampaign.content)
        val s = g.state
        s.sceneId = "a2_salinas"
        assertFalse(g.engine.sceneText(s).contains("remendam redes"))
        assertTrue(g.engine.sceneText(s).contains("toma chá"))
        s.flags["quina_fugiu"] = 1
        assertFalse(g.engine.sceneText(s).contains("toma chá"))
        s.sceneId = "a2_gruta"
        assertTrue(g.engine.sceneText(s).contains("remendam redes"))
        s.flags["recife_inimigo"] = 1
        assertFalse(g.engine.sceneText(s).contains("remendam redes"))
    }

    @Test fun respostaInterrompidaNaoTerminaEmTitulo() {
        val first = "Vocês encontram a porta do consultório aberta."
        for (tail in listOf("O Dr. Ferraz aponta para", "O Dr.", "A Dra. Celeste")) {
            assertEquals(first, Prompts.polish("$first $tail", emptyList()))
        }
    }

    @Test fun roteiroInteiroMantemAsPalavrasComLimiteCurto() {
        for (line in VoiceCorpusDump.campaignTexts()) {
            val input = listOf(line to false)
            val normal = SpeechScript.build(input)
            val short = SpeechScript.build(input, maxChars = 80)
            assertTrue(line, short.isNotEmpty() && short.all { it.text.isNotBlank() && it.text.length <= 80 })
            fun letters(parts: List<SpeechSegment>) =
                parts.joinToString("") { it.text }.filter { it.isLetterOrDigit() }
            assertEquals(line, letters(normal), letters(short))
        }
    }

    @Test fun oResgateMudaAFlorestaEAPrisaoMudaOCastelo() {
        val g = TestKit.newSession(content = CoroaCampaign.content)
        val s = g.state
        s.sceneId = "c2_bosque"
        assertTrue(g.engine.sceneText(s).contains("preso numa teia"))
        s.flags["aranhas_vencidas"] = 1
        s.flags["batedor_salvo"] = 1
        assertFalse(g.engine.sceneText(s).contains("preso numa teia"))
        s.sceneId = "c2_castelo"
        assertTrue(g.engine.npcsHere(s).any { it.id == "rodrigo" })
        s.flags["rodrigo_preso"] = 1
        assertFalse(g.engine.npcsHere(s).any { it.id == "rodrigo" })
        assertFalse(g.engine.sceneText(s).contains("gira um anel"))
    }
}
