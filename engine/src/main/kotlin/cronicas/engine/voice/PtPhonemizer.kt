package cronicas.engine.voice

import java.text.Normalizer

/**
 * Fonetizador do português do Brasil para as vozes Piper (formato de fonemas do eSpeak NG, IPA).
 *
 * Escrito do zero, por regras (sílabas, acento tônico, vogais abertas e fechadas, nasais, "ti/di" chiados,
 * "r" forte e fraco, "s" entre vogais, ligação entre palavras), mais um léxico curto de exceções
 * (palavras gramaticais átonas e pronúncias que as regras não acertam). Não usa o eSpeak: o eSpeak é GPL e não
 * vai no app; ele só serviu de régua no computador (tools/voice) para medir este fonetizador.
 *
 * Saída: uma lista de frases, cada uma uma lista de "fonemas" no formato do Piper (um ponto de código por item,
 * com acentos combinados separados), com espaço entre palavras e a pontuação da frase.
 */
class PtPhonemizer(private val lexicon: Map<String, Entry> = defaultLexicon) {

    // ------------------------------------------------------------------ frases e palavras
    private sealed interface Tok
    private data class Word(val text: String) : Tok
    private data class Punct(val p: Char) : Tok

    private fun tokenize(text: String): List<Tok> {
        val out = mutableListOf<Tok>()
        val re = Regex("[\\p{L}]+(?:['’-][\\p{L}]+)*|[,.!?;:]")
        for (m in re.findAll(text)) {
            val v = m.value
            out += if (v.length == 1 && v[0] in ",.!?;:") Punct(v[0]) else Word(v)
        }
        return out
    }

    /** Texto (já normalizado por [PtText]) -> frases de fonemas. */
    fun phonemize(text: String): List<List<String>> {
        val toks = tokenize(text)
        val sentences = mutableListOf<MutableList<Tok>>(mutableListOf())
        for (t in toks) {
            sentences.last().add(t)
            if (t is Punct && t.p in ".!?") sentences.add(mutableListOf())
        }
        return sentences.filter { s -> s.any { it is Word } }.map { sentence(it) }
    }

    private fun sentence(toks: List<Tok>): List<String> {
        // pronúncia de cada palavra isolada, depois a ligação com a palavra seguinte
        val words = toks.map { t -> if (t is Word) entry(t.text) else null }
        val out = StringBuilder()
        for ((i, t) in toks.withIndex()) {
            when (t) {
                is Word -> {
                    val e = words[i]!!
                    val next = toks.getOrNull(i + 1)
                    val nextP = if (next is Word) words[i + 1]!!.pron else null
                    val p = inContext(e.pron, e.unstressed, nextP)
                    if (out.isNotEmpty() && out.last() != ' ') out.append(' ')
                    out.append(p)
                }
                is Punct -> {
                    while (out.isNotEmpty() && out.last() == ' ') out.setLength(out.length - 1)
                    out.append(t.p)
                    if (t.p !in ".!?") out.append(' ')
                }
            }
        }
        val s = out.toString().trimEnd()
        return Normalizer.normalize(s, Normalizer.Form.NFD).codePoints().toArray().map { String(Character.toChars(it)) }
    }

    /** Pronúncia de uma palavra na frase: [next] é a palavra seguinte, ou null antes de pausa. */
    internal fun inContext(pron: String, unstressed: Boolean, next: String?): String {
        var p = pron
        if (unstressed && next != null) {
            // palavra gramatical átona no meio da frase: monossílabo perde o acento, as outras ficam com o secundário
            val nuclei = Normalizer.normalize(p, Normalizer.Form.NFD).count { it in VOWEL_PH && it != 'ɪ' && it != 'ʊ' } +
                Regex("[ɪʊ](?![̃])").findAll(p).count { m -> m.range.first == 0 || p[m.range.first - 1] !in VOWEL_PH }
            p = if (nuclei <= 1) p.replace("ˈ", "") else p.replace('ˈ', 'ˌ')
        }
        return link(p, next)
    }

    /** Ligação entre palavras, como na fala corrida. */
    internal fun link(p: String, next: String?): String {
        if (next == null) return p
        val nextStart = next.trimStart('ˈ', 'ˌ').firstOrNull() ?: return p
        val nextVowel = nextStart in VOWEL_PH
        val nextVoiced = nextStart in "bdɡvzʒmnɲlʎɾ"
        var q = p
        val before = Normalizer.normalize(q.dropLast(1), Normalizer.Form.NFD).lastOrNull()
        when {
            q.endsWith("s") || q.endsWith("z") -> q = q.dropLast(1) + if (nextVowel || nextVoiced) "z" else "s"
            q.endsWith("m") && (before == '\u0303' || before == 'ɪ') -> q = q.dropLast(1) + when {
                nextVowel -> "ŋ"
                nextStart in "pbm" -> "m"
                nextStart in "kɡ" -> "ŋ"
                else -> "n"
            }
        }
        if (nextVowel) {
            when {
                q == "ʊ" -> q = "u"
                // antes da conjunção "e" (lida "i") o "u" final fica
                q.endsWith("ʊ") && !q.endsWith("ˈʊ") && !q.endsWith("ɐ̃ʊ̃") && q != "aʊ" &&
                    next.trimStart('ˈ', 'ˌ').let { it != "i" && it != "iʲ" } -> q = q.dropLast(1) + "w"
                q.endsWith("ɪ") && before != null && before in VOWEL_PH -> q += "ʲ"     // ditongo: "foi", "vai" -> foɪʲ
                q.endsWith("ɪ") && !q.endsWith("ˈɪ") -> q = q.dropLast(1) + when (before) {
                    'ɾ' -> "iʲ"; 'k', 'ɡ', 'l' -> "ɪʲ"; else -> "j"
                }
                q.endsWith("ˈɪ") -> q += "ʲ"
                q == "i" -> q = "iʲ"
            }
        }
        return q
    }

    class Entry(val pron: String, val unstressed: Boolean)

    internal fun entry(raw: String): Entry {
        val w = Normalizer.normalize(raw.lowercase().replace('’', '\''), Normalizer.Form.NFC)
        lexicon[w]?.let { return it }
        return Entry(wordPron(w), false)
    }

    // ------------------------------------------------------------------ palavra

    fun wordPron(raw: String): String {
        val w = Normalizer.normalize(raw.lowercase().replace('’', '\''), Normalizer.Form.NFC)
        lexicon[w]?.let { return it.pron }
        if ('-' in w) {
            // palavras compostas e pronomes ligados ("sentou-se", "escudo-de-ferro"): cada parte com o próprio acento,
            // as partes gramaticais átonas sem acento
            val parts = w.split('-').filter { it.isNotEmpty() }
            return parts.mapIndexed { i, part ->
                val e = entry(part)
                val p = if (e.unstressed) inContext(e.pron, true, "") else e.pron
                if (i < parts.lastIndex) Normalizer.normalize(p, Normalizer.Form.NFC) else p
            }.joinToString("")
        }
        if ('\'' in w) return wordPron(w.replace("'", ""))
        if (w.length > 7 && w.endsWith("mente") && isV(w[w.length - 6])) {
            // advérbio em -mente: a base perde o acento principal (fica com o timbre dela) e "mente" leva o acento
            val base = wordPron(w.dropLast(5))
            return base.replace("ˈ", "") + "mˈẽntʃɪ"
        }
        return rules(w)
    }

    private class V(val base: Char, val accent: Char?) {   // accent: ´ ^ ~ ` ¨
        var glide = false
        var nasal = false          // vogal seguida de m/n em fim de sílaba
        var ph = ""
    }
    private class C(var ph: String)

    private fun baseOf(c: Char): Pair<Char, Char?>? = when (c) {
        'a' -> 'a' to null; 'á' -> 'a' to '´'; 'â' -> 'a' to '^'; 'ã' -> 'a' to '~'; 'à' -> 'a' to '`'
        'e' -> 'e' to null; 'é' -> 'e' to '´'; 'ê' -> 'e' to '^'; 'ẽ' -> 'e' to '~'
        'i' -> 'i' to null; 'í' -> 'i' to '´'; 'y' -> 'i' to null; 'ï' -> 'i' to '¨'
        'o' -> 'o' to null; 'ó' -> 'o' to '´'; 'ô' -> 'o' to '^'; 'õ' -> 'o' to '~'
        'u' -> 'u' to null; 'ú' -> 'u' to '´'; 'ü' -> 'u' to '¨'
        else -> null
    }

    private fun isV(c: Char?) = c != null && baseOf(c) != null
    private fun isFront(c: Char?) = c != null && baseOf(c)?.first in setOf('e', 'i')

    private fun rules(w: String): String {
        val units = mutableListOf<Any>()   // V ou C
        var i = 0
        fun at(k: Int) = w.getOrNull(k)
        while (i < w.length) {
            val c = w[i]
            val b = baseOf(c)
            if (b != null) { units += V(b.first, b.second); i++; continue }
            when (c) {
                'h' -> i++
                'c' -> when {
                    at(i + 1) == 'h' -> { units += C("ʃ"); i += 2 }
                    isFront(at(i + 1)) -> { units += C("s"); i++ }
                    else -> { units += C("k"); i++ }
                }
                'ç' -> { units += C("s"); i++ }
                'q' -> {
                    if (at(i + 1) == 'u' || at(i + 1) == 'ü') {
                        val after = at(i + 2)
                        units += C("k")
                        if (at(i + 1) == 'ü' || (isV(after) && !isFront(after))) units += C("w")
                        i += 2
                    } else { units += C("k"); i++ }
                }
                'g' -> when {
                    (at(i + 1) == 'u' || at(i + 1) == 'ü') && isV(at(i + 2)) -> {
                        units += C("ɡ")
                        if (at(i + 1) == 'ü' || !isFront(at(i + 2))) units += C("w")
                        i += 2
                    }
                    isFront(at(i + 1)) -> { units += C("ʒ"); i++ }
                    else -> { units += C("ɡ"); i++ }
                }
                'j' -> { units += C("ʒ"); i++ }
                'l' -> when {
                    at(i + 1) == 'h' -> { units += C("ʎ"); i += 2 }
                    !isV(at(i + 1)) -> { units += C("L"); i++ }       // "l" em fim de sílaba soa como "u"
                    else -> { units += C("l"); i++ }
                }
                'n' -> if (at(i + 1) == 'h') { units += C("ɲ"); i += 2 } else { units += C("N"); i++ }
                'm' -> { units += C("M"); i++ }
                'r' -> {
                    val prev = at(i - 1)
                    when {
                        at(i + 1) == 'r' -> { units += C("x"); i += 2 }
                        i == 0 || prev in setOf('n', 'l', 's') -> { units += C("x"); i++ }
                        else -> { units += C("ɾ"); i++ }
                    }
                }
                's' -> when {
                    at(i + 1) == 's' -> { units += C("s"); i += 2 }
                    at(i + 1) == 'c' && isFront(at(i + 2)) -> { units += C("s"); i += 2 }
                    at(i + 1) == 'ç' -> { units += C("s"); i += 2 }
                    i > 0 && isV(at(i - 1)) && isV(at(i + 1)) -> { units += C("z"); i++ }
                    i == 0 -> { units += C("s"); i++ }
                    else -> { units += C("S"); i++ }        // decidido depois (s/z conforme o som seguinte)
                }
                'x' -> {
                    when {
                        i == 1 && at(0) == 'e' && isV(at(2)) -> units += C("z")
                        i == 1 && at(0) == 'e' -> units += C("s")
                        i == w.lastIndex && i > 0 -> units += C("ks")
                        else -> units += C("ʃ")
                    }
                    i++
                }
                'z' -> { units += C(if (i == w.lastIndex) "S" else "z"); i++ }
                'k' -> { units += C("k"); i++ }
                'w' -> { units += C("w"); i++ }
                'b', 'd', 'f', 'p', 't', 'v' -> { units += C(c.toString()); i++ }
                else -> i++
            }
        }

        val vs = units.filterIsInstance<V>()
        if (vs.isEmpty()) return units.joinToString("") { (it as C).ph.replace("N", "n").replace("M", "m").replace("S", "s") }

        // semivogais: i/u depois de vogal formam ditongo, salvo hiato (i/u tônico antes de r, l, z, m, n, nh em fim de sílaba)
        for ((k, u) in units.withIndex()) {
            if (u !is V || (u.base != 'i' && u.base != 'u') || u.accent == '´') continue
            val prev = units.getOrNull(k - 1)
            if (prev !is V || prev.glide) continue
            if (prev.base == u.base) continue
            val n1 = units.getOrNull(k + 1); val n2 = units.getOrNull(k + 2)
            val closesSyllable = n1 is C && n1.ph in setOf("ɾ", "L", "S", "N", "M") && (n2 == null || n2 is C)
            val beforeNh = n1 is C && n1.ph == "ɲ"
            if (closesSyllable && !(n1 is C && n1.ph == "S" && n2 == null) || beforeNh) continue
            // "ão", "õe", "ãe" e ditongos orais
            u.glide = true
        }
        // "ão"/"õe"/"ãe": a segunda vogal é semivogal nasal
        for ((k, u) in units.withIndex()) {
            if (u !is V) continue
            val prev = units.getOrNull(k - 1)
            if (prev is V && prev.accent == '~' && (u.base == 'o' || u.base == 'e')) u.glide = true
        }

        val nuclei = units.filterIsInstance<V>().filter { !it.glide }
        val stressed: V = stressOf(w, nuclei)

        // nasais: vogal + m/n em fim de sílaba
        for ((k, u) in units.withIndex()) {
            if (u !is C || (u.ph != "N" && u.ph != "M")) continue
            val prev = units.getOrNull(k - 1)
            val next = units.getOrNull(k + 1)
            if (prev is V && next !is V) prev.nasal = true
        }

        // realização das vogais
        val lastNucleus = nuclei.last()
        val stressIdx = nuclei.indexOf(stressed)
        for ((k, u) in units.withIndex()) {
            if (u !is V) continue
            val isStressed = u === stressed
            val ni = nuclei.indexOf(u)
            val after = units.subList(k + 1, units.size)
            val final = !u.glide && ni == nuclei.lastIndex && ni > stressIdx &&
                after.all { it is C && (it.ph == "S" || it.ph == "N" || it.ph == "M") }
            u.ph = when {
                u.glide -> when {
                    u.base == 'i' || u.base == 'e' -> {
                        val prev = units.getOrNull(k - 1) as? V
                        when {
                            prev != null && prev.accent == '~' && prev.base == 'a' -> "j"
                            prev != null && prev.accent == '~' -> "ɪ̃"
                            else -> "ɪ"
                        }
                    }
                    else -> if (units.getOrNull(k - 1).let { it is V && it.accent == '~' }) "ʊ̃" else "ʊ"
                }
                u.accent == '~' -> when (u.base) { 'a' -> "ɐ̃"; 'o' -> "õ"; 'e' -> "ẽ"; else -> u.base + "̃" }
                u.nasal -> when (u.base) { 'a' -> "ɐ̃"; 'e' -> "ẽ"; 'i' -> "ĩ"; 'o' -> "õ"; else -> "ũ" }
                u.accent == '´' -> when (u.base) { 'e' -> "ɛ"; 'o' -> "ɔ"; else -> u.base.toString() }
                u.accent == '^' -> when (u.base) { 'a' -> "ɐ"; else -> u.base.toString() }
                final -> when (u.base) { 'a' -> "ɐ"; 'e' -> "ɪ"; 'o' -> "ʊ"; else -> u.base.toString() }
                u.base == 'a' && units.getOrNull(k + 1).let { it is C && it.ph == "ɲ" } -> "ɐ̃"
                isStressed && u.base == 'o' && units.getOrNull(k + 1).let { it is C && it.ph == "ɲ" } -> "õ"
                u.base == 'a' && nasalOnset(units, k) -> if (isStressed) "ɐ̃" else "ɐ"
                isStressed -> stressedVowel(w, u, units, k)
                else -> u.base.toString()
            }
        }
        // vogal i/u átona antes de outra vogal no fim da palavra: "mistério" -> j, "saluá" -> w
        for ((k, u) in units.withIndex()) {
            if (u !is V || u.glide || u === stressed || u.accent != null) continue
            val next = units.getOrNull(k + 1)
            if (next is V && !next.glide) {
                if (u.base == 'i' && nuclei.indexOf(u) > stressIdx) u.ph = "j"
                if (u.base == 'u' && next.base == 'o' && nuclei.indexOf(next) == stressIdx && u.ph == "u") u.ph = "w"
            }
        }

        // consoantes que dependem do som seguinte
        val sb = StringBuilder()
        val many = nuclei.size >= 3 && stressIdx >= 1
        for ((k, u) in units.withIndex()) {
            when (u) {
                is V -> {
                    if (u === stressed) sb.append('ˈ')
                    else if (many && u === nuclei.first()) sb.append('ˌ')
                    else if (stressIdx >= 4 && u === nuclei[2]) sb.append('ˌ')   // palavra longa: outro acento secundário
                    sb.append(u.ph)
                    // "i" tônico antes de outra vogal ganha a semivogal de ligação: "fria" -> fɾˈiʲɐ
                    val next = units.getOrNull(k + 1)
                    if ((u.ph == "i" || u.ph == "ɪ") && next is V && !next.glide) sb.append('ʲ')
                }
                is C -> {
                    val next = units.drop(k + 1).firstOrNull()
                    val nextPh = (next as? V)?.ph ?: (next as? C)?.ph
                    sb.append(when (u.ph) {
                        "t" -> if (nextPh != null && (nextPh.startsWith("i") || nextPh.startsWith("ɪ") || nextPh.startsWith("ĩ") || nextPh == "j")) "tʃ" else "t"
                        "d" -> if (nextPh != null && (nextPh.startsWith("i") || nextPh.startsWith("ɪ") || nextPh.startsWith("ĩ") || nextPh == "j")) "dʒ" else "d"
                        "N", "M" -> {
                            val prev = units.getOrNull(k - 1)
                            when {
                                next is V -> if (u.ph == "N") "n" else "m"
                                prev is V && prev.ph == "ẽ" && next is C && next.ph == "S" && k + 2 == units.size -> {
                                    sb.setLength(sb.length - prev.ph.length); sb.append("eɪ"); "n"
                                }
                                prev is V && next == null -> when {
                                    prev.ph == "ẽ" || prev.ph == "e" -> { sb.setLength(sb.length - prev.ph.length); sb.append("eɪ"); "m" }
                                    prev.ph == "ɐ̃" && prev !== stressed -> { sb.setLength(sb.length - prev.ph.length); sb.append("ɐ̃ʊ̃"); "" }
                                    else -> "m"
                                }
                                nextPh != null && (nextPh == "p" || nextPh == "b") -> "m"
                                nextPh != null && (nextPh == "k" || nextPh == "ɡ") -> "ŋ"
                                else -> "n"
                            }
                        }
                        "S" -> if (nextPh != null && nextPh in setOf("b", "d", "ɡ", "v", "z", "ʒ", "m", "n", "l", "ɾ", "M", "N")) "z" else "s"
                        "L" -> {
                            val prev = units.getOrNull(k - 1)
                            if (prev is V && (prev.ph.startsWith("o") || prev.ph.startsWith("ɔ") || prev.ph.startsWith("u"))) "w" else "ʊ"
                        }
                        else -> u.ph
                    })
                }
            }
        }
        return sb.toString()
    }

    private fun stressOf(w: String, nuclei: List<V>): V {
        nuclei.firstOrNull { it.accent == '´' || it.accent == '^' }?.let { return it }
        nuclei.firstOrNull { it.accent == '~' }?.let { return it }
        if (nuclei.size == 1) return nuclei[0]
        val paroxytone = Regex("([aeo]s?|[ae]m|ens)$").containsMatchIn(w) &&
            !Regex("(que|gue)s?$").let { false }
        return if (paroxytone) nuclei[nuclei.size - 2] else nuclei.last()
    }

    /** Consoante nasal seguida de vogal logo depois desta vogal ("cama", "ano", "banho"). */
    private fun nasalOnset(units: List<Any>, k: Int): Boolean {
        val n1 = units.getOrNull(k + 1); val n2 = units.getOrNull(k + 2)
        return n1 is C && (((n1.ph == "N" || n1.ph == "M") && n2 is V) || n1.ph == "ɲ")
    }

    /**
     * Vogal tônica "e"/"o" sem acento gráfico: aberta (ɛ, ɔ) ou fechada (e, o). Tabela tirada da contagem da referência
     * por grupo de consoantes entre a tônica e a vogal final; acerta a maioria, não todas (o resto vai no léxico).
     */
    private fun stressedVowel(w: String, u: V, units: List<Any>, k: Int): String {
        if (u.base != 'e' && u.base != 'o') return u.base.toString()
        val open = isOpen(w, u.base, units, k)
        return if (u.base == 'e') (if (open) "ɛ" else "e") else (if (open) "ɔ" else "o")
    }

    private fun isOpen(w: String, b: Char, units: List<Any>, k: Int): Boolean {
        if (nasalOnset(units, k)) return false
        val rest = units.subList(k + 1, units.size)
        val next = rest.firstOrNull()
        if (next is V) return false
        val m = Regex("([^aeiouáéíóúâêôãõày]*)([aeo])(s?)$|([^aeiouáéíóúâêôãõày]*)([ae])m$").find(w)
        if (m == null || !rest.any { it is V }) {
            // oxítona: "papel", "anel", "sol", "voz" abertos; "amor", "fazer", "você" fechados
            val tail = w.takeLast(2)
            return tail == "el" || tail == "ol" || tail == "oz" || w.endsWith("éis") || w.endsWith("óis")
        }
        val c = (m.groups[1]?.value ?: m.groups[4]?.value ?: "")
        val f = (m.groups[2]?.value ?: (m.groups[5]?.value + "m"))
        val plural = m.groups[3]?.value == "s"
        if (c.length >= 2 && (c[0] == 'r' || c[0] == 'l') && c != "lh" && c != "rç") return true
        return if (b == 'e') when (c) {
            "n", "m", "nh", "j", "s", "z", "lh", "gr", "rç", "sc", "sm" -> false
            "l" -> f != "e"
            "d" -> f == "a"
            "t" -> f != "e"
            "r" -> f == "a" || f == "e"
            "ç" -> f != "o"
            else -> true
        } else when (c) {
            "n", "m", "nh", "d", "b", "gr", "g" -> false
            "lh" -> f == "e"
            "s" -> f == "a" || plural
            "r" -> f != "e"
            "st", "ç" -> f != "o"
            "v" -> !(f == "o" && !plural)
            else -> true
        }
    }

    companion object {
        const val VOWEL_PH = "aeiouɐɛɔɪʊĩũẽõ"

        val defaultLexicon: Map<String, Entry> by lazy {
            val res = PtPhonemizer::class.java.getResourceAsStream("/cronicas/engine/voice/pt_br_lexico.txt") ?: return@lazy emptyMap()
            parseLexicon(res.bufferedReader().readLines())
        }

        /** Linhas "palavra<TAB>fonemas[<TAB>átona]". */
        fun parseLexicon(lines: List<String>): Map<String, Entry> =
            lines.mapNotNull { l ->
                if (l.isBlank() || l.startsWith("#")) return@mapNotNull null
                val f = l.split('\t')
                if (f.size < 2) null else Normalizer.normalize(f[0], Normalizer.Form.NFC) to
                    Entry(Normalizer.normalize(f[1], Normalizer.Form.NFC), f.getOrNull(2) == "átona")
            }.toMap()

    }
}
