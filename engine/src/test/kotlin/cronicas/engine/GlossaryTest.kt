package cronicas.engine

import cronicas.engine.campaign.Brisa2Campaign
import cronicas.engine.campaign.Campaigns
import cronicas.engine.campaign.CoroaCampaign
import cronicas.engine.campaign.FarolCampaign
import cronicas.engine.campaign.TerrorCampaign
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Palavras de época explicadas durante o jogo (2026 lendo textos de 1926 e de mundos medievais). */
class GlossaryTest {
    private val src = listOf(File("src/main/kotlin/cronicas/engine/campaign"), File("engine/src/main/kotlin/cronicas/engine/campaign")).firstOrNull { it.isDirectory }

    /** Texto que o jogador lê: os literais dos arquivos da campanha, sem as listas de palavras-chave e sem ids. */
    private fun shownText(prefix: String): String {
        val dir = src ?: return ""
        val files = dir.listFiles().orEmpty().filter { f ->
            f.name.endsWith(".kt") && f.name != "Glossarios.kt" &&
                (if (prefix.isEmpty()) !f.name.startsWith("Coroa") && !f.name.startsWith("Terror") && !f.name.startsWith("Brisa2") else f.name.startsWith(prefix))
        }
        return files.joinToString("\n") { f ->
            val t = f.readText().replace(Regex("palavras = listOf\\([^)]*\\)"), "")
            (Regex("\"\"\"(.*?)\"\"\"", RegexOption.DOT_MATCHES_ALL).findAll(t).map { it.groupValues[1] } +
                Regex("\"((?:[^\"\\\\\\n]|\\\\.)*)\"").findAll(t.replace(Regex("\"\"\"(.*?)\"\"\"", RegexOption.DOT_MATCHES_ALL), "")).map { it.groupValues[1] }
                    .filter { !Regex("^[a-z0-9_]+$").matches(it) }).joinToString("\n")
        }
    }

    @Test fun todoTermoApareceNoTextoDaCampanha() {
        src ?: return
        for ((c, prefix) in listOf(FarolCampaign.content to "", CoroaCampaign.content to "Coroa", TerrorCampaign.content to "Terror", Brisa2Campaign.content to "Brisa2")) {
            val text = shownText(prefix)
            val missing = c.glossary.filter { Glossary.find(text, listOf(it)).isEmpty() }.map { it.term }
            // Ladinagem e Arcanismo são perícias: aparecem nas dicas dos testes de todas as campanhas.
            assertEquals("${c.id}: termos sem uso no texto", emptyList<String>(), missing)
        }
    }

    @Test fun glossariosBemFormados() {
        for (c in Campaigns.all) {
            assertTrue(c.id, c.glossary.size >= 25)
            assertEquals(c.id, c.glossary.size, c.glossary.map { it.term.lowercase() }.toSet().size)
            for (t in c.glossary) {
                assertTrue(t.term, t.meaning.isNotBlank() && t.meaning.trimEnd().last() in ".\"")
                assertTrue(t.term, t.meaning.length < 220)
            }
        }
        val terror = TerrorCampaign.content.glossary.map { it.term }
        for (w in listOf("asilo", "mil-réis", "Arrais", "lampião", "hidroterapia", "coreto", "beata", "barbitúrico")) assertTrue(w, w in terror)
        val coroa = CoroaCampaign.content.glossary.map { it.term }
        for (w in listOf("estalagem", "regedor", "tabardo", "cota de malha", "balista", "virotes")) assertTrue(w, w in coroa)
        assertTrue("Consórcio" in FarolCampaign.content.glossary.map { it.term })
    }

    @Test fun encontraPalavraInteiraSemDiferenciarMaiusculas() {
        val g = CoroaCampaign.content.glossary
        val text = "O guarda de tabardo negro, cota de malha e elmo. Os Elmos brilham. Elmores não conta."
        val hits = Glossary.find(text, g)
        assertEquals(listOf("tabardo", "cota de malha", "elmo", "Elmos"), hits.map { text.substring(it.start, it.end) })
        assertEquals("elmo", hits[3].term.term)
        val t = TerrorCampaign.content.glossary
        assertEquals(listOf("Asilo"), Glossary.find("Asilo Santa Clara; asilado", t).map { "Asilo Santa Clara; asilado".substring(it.start, it.end) })
    }

    @Test fun prefacioDoTerrorJaExplicaOAsiloEODiarioOMostra() {
        val s = TestKit.newSession(1, content = TerrorCampaign.content, prologo = true)
        val seen = Glossary.seen(s.state, TerrorCampaign.content.glossary).map { it.term }
        assertTrue(seen.toString(), "asilo" in seen)
        val prologo = s.state.log.first { it.speaker == PROLOGUE_SPEAKER }.text
        assertTrue("o próprio texto explica a palavra", prologo.contains("\"asilo\" era o nome dos hospitais psiquiátricos"))
    }

    @Test fun mestreIaSabeQueOsJogadoresVivemEm2026() {
        val p = Prompts.system(TerrorCampaign.content)
        assertTrue(p.contains("2026"))
        assertTrue(p, p.contains("(por exemplo: asilo, mil-réis"))
    }
}
