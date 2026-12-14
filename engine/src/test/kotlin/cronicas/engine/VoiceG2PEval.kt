package cronicas.engine

import cronicas.engine.voice.PtPhonemizer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.text.Normalizer

/**
 * Ferramenta: mede o fonetizador contra a referência do Piper/eSpeak gerada no computador (tools/voice).
 * Só roda com RPG_VOICE_REF=<ref.jsonl>[:<ref2.jsonl>]. Com RPG_VOICE_LEX=<arquivo>, deriva do primeiro arquivo o léxico
 * de exceções: para cada palavra que as regras erram, a forma base (e se é átona) que mais acerta em todos os contextos.
 */
class VoiceG2PEval {
    private val wordRe = Regex("[\\p{L}]+(?:['’-][\\p{L}]+)*")
    private val punct = charArrayOf(',', '.', '!', '?', ';', ':')

    private fun nfc(s: String) = Normalizer.normalize(s, Normalizer.Form.NFC)
    private fun cps(s: String): List<String> =
        Normalizer.normalize(s, Normalizer.Form.NFD).codePoints().toArray().map { String(java.lang.Character.toChars(it)) }

    private fun edit(a: List<String>, b: List<String>): Int {
        val d = IntArray(b.size + 1) { it }
        for (i in 1..a.size) {
            var prev = d[0]; d[0] = i
            for (j in 1..b.size) {
                val t = d[j]
                d[j] = minOf(d[j] + 1, d[j - 1] + 1, prev + if (a[i - 1] == b[j - 1]) 0 else 1)
                prev = t
            }
        }
        return d[b.size]
    }

    /** Uma ocorrência de palavra na referência: texto, forma na frase, forma da palavra seguinte (null = pausa). */
    private class Occ(val word: String, val ref: String, val next: String?)

    private class Sent(val text: String, val ref: List<String>, val occ: List<Occ>?)

    private fun load(path: String): List<Sent> = File(path).readLines().filter { it.isNotBlank() }.map { line ->
        val o = Json.parseToJsonElement(line).jsonObject
        val text = o["t"]!!.jsonPrimitive.content
        val ref = o["p"]!!.jsonArray.map { s -> s.jsonArray.joinToString("") { it.jsonPrimitive.content } }
        val tw = wordRe.findAll(text).map { it.value.lowercase() }.toList()
        val occ = mutableListOf<Occ>()
        for (s in ref) {
            val raw = nfc(s).split(' ').filter { it.trim(*punct).isNotEmpty() }
            for ((k, r) in raw.withIndex()) {
                val pause = r.last() in punct || k == raw.lastIndex
                occ += Occ("", r.trim(*punct), if (pause) null else raw[k + 1].trim(*punct))
            }
        }
        Sent(text, ref, if (occ.size == tw.size) occ.mapIndexed { i, x -> Occ(tw[i], x.ref, x.next) } else null)
    }

    private fun measure(label: String, data: List<Sent>, ph: PtPhonemizer, skip: Set<String> = emptySet()) {
        var words = 0; var okWords = 0; var tokens = 0; var errs = 0
        val bad = mutableMapOf<String, Int>()
        for (s in data) {
            val mine = ph.phonemize(s.text)
            val refFlat = cps(s.ref.joinToString(" "))
            val mineFlat = cps(mine.joinToString(" ") { it.joinToString("") })
            tokens += refFlat.size; errs += edit(mineFlat, refFlat)
            val occ = s.occ ?: continue
            val mw = nfc(mineFlat.joinToString("")).split(' ').map { it.trim(*punct) }.filter { it.isNotEmpty() }
            if (mw.size != occ.size) continue
            for ((k, o) in occ.withIndex()) {
                if (o.word in skip) continue
                words++
                if (mw[k] == o.ref) okWords++ else {
                    val key = "${o.word}: ${mw[k]} -> ${o.ref}"
                    bad[key] = (bad[key] ?: 0) + 1
                }
            }
        }
        println("== $label: palavras iguais à referência $okWords/$words (${"%.1f".format(100.0 * okWords / words)}%)" +
            if (skip.isEmpty()) "; erro por fonema ${"%.2f".format(100.0 * errs / tokens)}%" else "")
        for ((k, n) in bad.entries.sortedByDescending { it.value }.take(50)) println("   $n× $k")
    }

    private fun deriveLexicon(data: List<Sent>, rules: PtPhonemizer): List<String> {
        val byWord = data.flatMap { it.occ ?: emptyList() }.groupBy { it.word }
        val out = mutableListOf<String>()
        for ((w, occ) in byWord.toSortedMap()) {
            fun score(base: String, un: Boolean) = occ.count { o -> nfc(rules.inContext(base, un, o.next)) == o.ref }
            val ruleScore = score(nfc(rules.wordPron(w)), false)
            if (ruleScore == occ.size) continue
            val cands = occ.map { it.ref }.toSet().flatMap { f ->
                listOf(f, if ('ˈ' !in f) f.replaceFirst('ˌ', 'ˈ') else f, if ('ˈ' !in f && 'ˌ' !in f) f else f.replace("ˈ", "").replace("ˌ", ""))
            }.toSet()
            var best = ""; var bestUn = false; var bestScore = -1
            for (c in cands) for (un in listOf(false, true)) {
                val sc = score(c, un)
                if (sc > bestScore || (sc == bestScore && !un && bestUn)) { best = c; bestUn = un; bestScore = sc }
            }
            if (bestScore > ruleScore) out += "$w\t$best" + if (bestUn) "\tátona" else ""
        }
        return out
    }

    /** RPG_VOICE_IDS=<frases.txt>:<saida.jsonl>: números de entrada do modelo, por frase, para sintetizar no computador. */
    @Test fun ids() {
        val arg = System.getenv("RPG_VOICE_IDS").orEmpty().split(':')
        assumeTrue("defina RPG_VOICE_IDS", arg.size == 2)
        val config = cronicas.engine.voice.PiperVoiceConfig.parse(javaClass.getResource("/voz/pt_BR-faber-medium.onnx.json")!!.readText())
        val ph = PtPhonemizer()
        File(arg[1]).printWriter().use { out ->
            for (line in File(arg[0]).readLines().filter { it.isNotBlank() }) {
                val sents = ph.phonemize(line)
                val ids = sents.joinToString(",", "[", "]") { s -> config.toIds(s).joinToString(",", "[", "]") }
                val phs = sents.joinToString(" ") { it.joinToString("") }
                out.println("{\"t\": ${kotlinx.serialization.json.JsonPrimitive(line).toString()}, \"p\": ${kotlinx.serialization.json.JsonPrimitive(phs).toString()}, \"ids\": $ids}")
            }
        }
    }

    @Test fun medir() {
        val paths = System.getenv("RPG_VOICE_REF").orEmpty().split(':').filter { it.isNotBlank() }
        assumeTrue("defina RPG_VOICE_REF", paths.isNotEmpty())
        val rules = PtPhonemizer(emptyMap())
        val lexPath = System.getenv("RPG_VOICE_LEX").orEmpty()
        val sets = paths.map { it to load(it) }
        if (lexPath.isNotBlank()) {
            val lines = deriveLexicon(sets.first().second, rules)
            File(lexPath).writeText("# palavra\tfonemas[\tátona] — gerado por VoiceG2PEval a partir da referência; não editar à mão\n" +
                lines.joinToString("\n") + "\n")
            println("léxico: ${lines.size} exceções escritas em $lexPath")
        }
        val lex = if (lexPath.isNotBlank()) PtPhonemizer.parseLexicon(File(lexPath).readLines()) else PtPhonemizer.defaultLexicon
        val withLex = PtPhonemizer(lex)
        val firstVocab = sets.first().second.flatMap { it.occ ?: emptyList() }.map { it.word }.toSet()
        for ((i, pair) in sets.withIndex()) {
            val (p, data) = pair
            val name = File(p).parentFile?.name ?: p
            measure("$name · só regras", data, rules)
            measure("$name · regras + léxico", data, withLex)
            // palavras que o léxico não viu: mede as regras em texto novo (o que a IA pode escrever)
            if (i > 0) measure("$name · só palavras ausentes do primeiro arquivo (texto novo)", data, withLex, skip = firstVocab)
        }
    }
}
