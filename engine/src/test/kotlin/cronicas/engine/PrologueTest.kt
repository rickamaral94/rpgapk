package cronicas.engine

import cronicas.engine.campaign.*
import org.junit.Assert.*
import org.junit.Test

/** O prefácio situa o grupo antes da primeira cena, e o jogo só começa quando o grupo pede. */
class PrologueTest {
    private val todas = listOf(FarolCampaign.content, CoroaCampaign.content, TerrorCampaign.content)

    @Test fun cadaCampanhaTemPrefacioComOndeEQuem() {
        for (c in todas) {
            val titulos = c.prologue.map { it.heading }
            assertTrue("${c.id}: $titulos", "Onde vocês estão" in titulos && "Quem são vocês" in titulos)
            assertTrue(c.id, c.prologue.any { it.party })
        }
    }

    @Test fun oJogoSoComecaDepoisDoPrefacio() {
        for (c in todas) {
            val g = TestKit.newSession(content = c, prologo = true); val s = g.state
            assertTrue(s.prologuePending)
            assertEquals(c.startScene, s.sceneId)
            assertEquals(0, s.sceneVisits[c.startScene] ?: 0)
            val pref = s.log.single { it.speaker == PROLOGUE_SPEAKER }
            assertEquals(LogKind.NARRACAO, pref.kind)
            assertEquals(Source.ROTEIRO, pref.source)
            s.characters.forEach { assertTrue(pref.text.contains(it.name)) }
            assertTrue(g.engine.choiceViews(s).isEmpty())
            assertTrue(g.engine.npcsHere(s).isEmpty())
            assertThrows(RuleViolation::class.java) { g.engine.choose(s, c.scene(c.startScene).choices.first().id) }
            assertNotNull(g.freeAction("olho em volta"))
            assertFalse(g.redescribeScene())

            g.beginJourney()
            assertFalse(s.prologuePending)
            assertEquals(1, s.sceneVisits[c.startScene])
            assertTrue(g.engine.choiceViews(s).isNotEmpty())
            // a narração da primeira cena vem depois do prefácio
            val narr = s.log.filter { it.kind == LogKind.NARRACAO }
            assertEquals(PROLOGUE_SPEAKER, narr.first().speaker)
            assertTrue(narr.size >= 2)
            assertThrows(RuleViolation::class.java) { g.engine.beginJourney(s) }
        }
    }

    @Test fun aVozLeOsTitulosSemOSimbolo() {
        val g = TestKit.newSession(content = TerrorCampaign.content, prologo = true)
        val txt = g.state.log.single { it.speaker == PROLOGUE_SPEAKER }.text
        val partes = SpeechScript.build(listOf(txt to false))
        assertFalse(partes.any { it.text.contains("#") })
        // o título é dito sozinho, com a pausa de parágrafo, antes do texto
        assertEquals("Brasil, 1926", partes.first().text.trim())
        assertEquals(SpeechScript.PARAGRAPH_PAUSE, partes.first().pauseAfterMs)
    }

    @Test fun oPrefacioPendenteSobreviveAoSave() {
        val dir = TestKit.tempDir()
        val store = SaveStore(dir, Campaigns.all)
        val g = TestKit.newSession(content = CoroaCampaign.content, store = store, prologo = true)
        g.save()
        val back = store.load(g.state.id)
        assertTrue(back.prologuePending)
    }
}
