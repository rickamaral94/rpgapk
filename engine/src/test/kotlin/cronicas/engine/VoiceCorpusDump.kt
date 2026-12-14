package cronicas.engine

import cronicas.engine.campaign.Campaigns
import cronicas.engine.voice.PtText
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.util.IdentityHashMap

/**
 * Ferramenta (não é teste de regra): junta todo texto que o narrador pode falar nas três aventuras, já preparado
 * para a voz, uma frase por linha. Serve para conferir o fonetizador contra a referência (tools/voice).
 * Só roda com RPG_VOICE_CORPUS=<pasta>.
 */
class VoiceCorpusDump {
    companion object {
        /** Todo texto (3 palavras ou mais) guardado nas aventuras. */
        fun campaignTexts(): List<String> {
            val texts = mutableListOf<String>()
            for (c in Campaigns.all) VoiceCorpusDump().collect(c, texts, IdentityHashMap())
            return texts.distinct()
        }
    }

    private fun collect(o: Any?, out: MutableList<String>, seen: IdentityHashMap<Any, Unit>) {
        when (o) {
            null -> return
            is String -> { if (o.trim().split(Regex("\\s+")).size >= 3) out += o; return }
            is Number, is Boolean, is Char, is Enum<*> -> return
        }
        if (seen.put(o!!, Unit) != null) return
        when (o) {
            is Map<*, *> -> o.values.forEach { collect(it, out, seen) }
            is Iterable<*> -> o.forEach { collect(it, out, seen) }
            is Array<*> -> o.forEach { collect(it, out, seen) }
            else -> {
                if (!o.javaClass.name.startsWith("cronicas")) return
                var c: Class<*>? = o.javaClass
                while (c != null && c.name.startsWith("cronicas")) {
                    for (f in c.declaredFields) {
                        if (java.lang.reflect.Modifier.isStatic(f.modifiers)) continue
                        runCatching { f.isAccessible = true; collect(f.get(o), out, seen) }
                    }
                    c = c.superclass
                }
            }
        }
    }

    @Test fun dump() {
        val dir = System.getenv("RPG_VOICE_CORPUS").orEmpty()
        assumeTrue("defina RPG_VOICE_CORPUS para gerar o corpus", dir.isNotBlank())
        val texts = campaignTexts().toMutableList()
        System.getenv("RPG_VOICE_EXTRA").orEmpty().split(':').filter { it.isNotBlank() }.forEach { p ->
            File(p).readLines().forEach { l -> Regex("^\\[[A-Z]+/IA\\]\\s*(.*)").find(l)?.let { texts += it.groupValues[1] } }
        }
        val lines = linkedSetOf<String>()
        for (t in texts.distinct()) for (s in SpeechScript.build(listOf(t to false))) {
            for (sent in SpeechScript.sentences(PtText.normalize(s.text))) lines += sent
        }
        File(dir).mkdirs()
        File(dir, "corpus.txt").writeText(lines.joinToString("\n") + "\n")
        println("corpus: ${lines.size} frases de ${texts.size} textos")
    }
}
