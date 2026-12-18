package cronicas.engine

import cronicas.engine.campaign.*
import org.junit.Assert.*
import org.junit.Test

/** Textos que precisam acompanhar o que já aconteceu na partida. */
class StateTextTest {
    private fun farol() = TestKit.newSession(content = FarolCampaign.content)

    @Test fun voltarAUmaCenaNaoRepeteAApresentacao() {
        val g = farol(); val s = g.state
        s.sceneId = "a2_encruzilhada"
        s.sceneVisits["a2_encruzilhada"] = 1
        val first = g.engine.sceneText(s)
        s.sceneVisits["a2_encruzilhada"] = 3
        val again = g.engine.sceneText(s)
        assertNotEquals(first, again)
        assertTrue(again.startsWith("Vocês voltam"))
        // Pedir a descrição de novo mostra a apresentação inteira.
        g.engine.describeFull = true
        try { assertEquals(first, g.engine.sceneText(s)) } finally { g.engine.describeFull = false }
    }

    @Test fun oMotivoDaVantagemMostraSoQuemEstaAjudando() {
        val g = farol(); val s = g.state
        val check = Act3.scenes.first { it.id == "a3_confronto" }.choices.first { it.id == "mediar" }.check!!
        s.flags["rosa_aliada"] = 1
        assertEquals("Rosa confirma cada palavra", check.whyFor(s))
        s.flags["ilda_resgatada"] = 1
        assertEquals("Ilda confirma cada palavra; Rosa confirma cada palavra", check.whyFor(s))
    }

    @Test fun revelarEGuardarOSegredoSeExcluem() {
        val g = farol(); val s = g.state
        s.sceneId = "a2_benedita"
        s.clues.add("lanternas_falsas")
        fun disponivel(id: String) = g.engine.choiceViews(s).any { it.choice.id == id && it.available }
        assertTrue(disponivel("revelar")); assertTrue(disponivel("silencio"))
        s.flags["verdade_revelada"] = 1
        assertFalse(disponivel("silencio"))
        s.flags.remove("verdade_revelada"); s.flags["segredo_guardado"] = 1
        assertFalse(disponivel("revelar"))
    }

    @Test fun depoisDoResgateNinguemFalaDeIldaComoPresa() {
        val g = farol(); val s = g.state
        s.sceneId = "a2_salinas"
        s.clues.add("nome_quina")
        val quina = g.engine.npcsHere(s).first { it.id == "quina" }
        assertTrue(g.engine.availableTopics(s, quina).any { it.id == "ilda" })
        s.flags["ilda_resgatada"] = 1
        val topics = g.engine.availableTopics(s, quina).map { it.id }
        assertFalse("ilda" in topics); assertTrue("ilda_solta" in topics)
        val ouvir = Act2.scenes.first { it.id == "a2_salinas" }.choices.first { it.id == "ouvir_quina" }.success.textFor(s)
        assertFalse(ouvir.contains("solto Ilda"))
        s.sceneId = "a2_armazem"
        assertFalse(g.engine.sceneText(s).contains("jogam dados"))
    }

    @Test fun aManhaDepoisDaBrumaExplicaComoOGrupoSabeOndeEstaAPedra() {
        val g = farol(); val s = g.state
        s.sceneId = "a2_revelacao"
        assertTrue(g.engine.sceneText(s).contains("Ninguém sabe ao certo onde a pedra está"))
        s.clues.add("cancao_ilda")
        assertTrue(g.engine.sceneText(s).contains("Tomé"))
        s.flags["capitao_revelou"] = 1
        assertTrue(g.engine.sceneText(s).contains("Capitão Afogado"))
        s.flags["ilda_resgatada"] = 1
        val t = g.engine.sceneText(s)
        assertTrue(t.contains("Ilda não perde tempo")); assertFalse(t.contains("Capitão Afogado"))
    }

    @Test fun oEpilogoAcompanhaOFinalAlcancado() {
        val g = TestKit.newSession(content = CoroaCampaign.content); val s = g.state
        s.relations["castelo"] = 2; s.relations["vila"] = 1; s.flags["aldemar_aliado"] = 1
        s.endingId = "fim_sono"
        val feliz = g.engine.epilogue(s)
        assertTrue(feliz.contains("aclamada baronesa")); assertTrue(feliz.contains("aprendizes do vale"))
        s.endingId = "fim_sombrio"
        val sombrio = g.engine.epilogue(s)
        assertFalse(sombrio.contains("aclamada baronesa")); assertFalse(sombrio.contains("aprendizes do vale"))
        assertFalse(sombrio.contains("quadro torto"))
        assertTrue(sombrio.contains("trabalha em segredo contra Morvan"))

        val t = TestKit.newSession(content = TerrorCampaign.content); val ts = t.state
        ts.flags["lucio_salvo"] = 1; ts.flags["lucio_amigo"] = 1; ts.relations["vila"] = 2
        ts.endingId = "fim_sonho"
        val sonho = t.engine.epilogue(ts)
        assertFalse(sonho.contains("mora na pensão")); assertFalse(sonho.contains("sino toca"))
        assertTrue(sonho.contains("Na cama ao lado"))
    }

    @Test fun depoisDeUmaLutaNoMesmoLugarACenaNaoEReapresentada() {
        val g = TestKit.newSession(content = TerrorCampaign.content); val s = g.state
        s.sceneId = "c2_hidroterapia"; s.sceneVisits["c2_hidroterapia"] = 2; s.reentry = true
        assertEquals("", g.engine.entryText(s))
        s.usedChoices.add("c2_hidroterapia/cisterna")
        assertTrue(g.engine.entryText(s).contains("pano cinza"))
        s.reentry = false
        assertTrue(g.engine.entryText(s).startsWith("Vocês voltam à sala de banhos"))
    }

    @Test fun perguntarAoBarqueiroNaoFechaOAcordo() {
        val g = TestKit.newSession(content = TerrorCampaign.content); val s = g.state
        s.sceneId = "c1_cais"
        val arrais = g.engine.npcsHere(s).first { it.id == "arrais" }
        assertTrue(g.engine.availableTopics(s, arrais).first { it.id == "travessia" }.effects.isEmpty())
        fun disponivel(id: String) = g.engine.choiceViews(s).any { it.choice.id == id && it.available }
        assertTrue(disponivel("convencer"))
        s.flags["arrais_pago"] = 1; s.flags["arrais_aceita"] = 1
        assertFalse(disponivel("convencer")); assertFalse(disponivel("pagar"))
    }
}
