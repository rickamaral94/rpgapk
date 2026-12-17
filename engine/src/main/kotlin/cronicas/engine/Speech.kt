package cronicas.engine

/**
 * Prepara textos para a voz do narrador (TTS do aparelho).
 *
 * A fala soa menos robótica quando: as frases são ditas uma a uma, com pausas curtas entre frases e mais longas
 * entre parágrafos; as falas de personagens (entre aspas ou depois de travessão) usam outra voz ou outro tom;
 * e abreviações de regras ("PV", "CD", "1d6") são lidas por extenso. Esta parte é pura e testada na JVM.
 */
data class SpeechSegment(val text: String, val dialogue: Boolean, val pauseAfterMs: Int)

object SpeechScript {
    const val SENTENCE_PAUSE = 180
    const val PARAGRAPH_PAUSE = 520
    const val SPEAKER_PAUSE = 260

    private val numberWords = listOf("zero", "um", "dois", "três", "quatro", "cinco", "seis", "sete", "oito", "nove", "dez",
        "onze", "doze", "treze", "quatorze", "quinze", "dezesseis", "dezessete", "dezoito", "dezenove", "vinte")

    private fun num(n: String): String = n.toIntOrNull()?.let { numberWords.getOrNull(it) } ?: n

    // Regex compiladas uma vez: normalize/sentences rodam por frase, na linha da síntese de voz.
    private val hourRe = Regex("""\b\d{1,2}h(?:\d{2})?\b""")
    private val marksRe = Regex("[*_#>\\[\\]{}|]")
    private val diceBonusRe = Regex("\\b(\\d+)d(\\d+)\\s*\\+\\s*(\\d+)\\b")
    private val diceRe = Regex("\\b(\\d+)d(\\d+)\\b")
    private val dieRe = Regex("\\bd(\\d+)\\b")
    private val pvRe = Regex("\\bPV\\b")
    private val cdRe = Regex("\\bCD\\b")
    private val xpRe = Regex("\\bXP\\b")
    private val plusRe = Regex("(?<=\\s|^)\\+(\\d+)")
    private val ellipsisRe = Regex("…+")
    private val spacesRe = Regex("[ \\t]+")
    private val sentenceRe = Regex("[^.!?…]+(?:[.!?…]+[\"”»)]?|$)")
    private val paragraphRe = Regex("\\n\\s*\\n|\\n")

    /** Lê por extenso termos de regra e remove marcas que o TTS soletraria. */
    fun normalize(text: String): String {
        var t = cronicas.engine.voice.PtText.expandTitles(text)
        t = t.replace(hourRe) { cronicas.engine.voice.PtText.normalize(it.value) }
        t = t.replace(marksRe, "")
        // dados: 2d6+3 -> "dois dados de seis mais três"; d20 -> "dado de vinte"
        t = t.replace(diceBonusRe) { m ->
            val q = m.groupValues[1]; val f = m.groupValues[2]; val b = m.groupValues[3]
            "${if (q == "1") "um dado" else "${num(q)} dados"} de ${num(f)} mais ${num(b)}"
        }
        t = t.replace(diceRe) { m ->
            val q = m.groupValues[1]; val f = m.groupValues[2]
            "${if (q == "1") "um dado" else "${num(q)} dados"} de ${num(f)}"
        }
        t = t.replace(dieRe) { m -> "um dado de ${num(m.groupValues[1])}" }
        t = t.replace(pvRe, "pontos de vida")
        t = t.replace(cdRe, "dificuldade")
        t = t.replace(xpRe, "experiência")
        t = t.replace(plusRe) { m -> "mais ${m.groupValues[1]}" }
        t = t.replace("...", "…").replace(ellipsisRe, "…")
        t = t.replace(spacesRe, " ")
        return t.trim()
    }

    // O apóstrofo dentro de Sant’Ana ou d'água faz parte da palavra.
    private val dialoguePattern = Regex("""(?:“([^”]+)”|"([^"]+)"|«([^»]+)»|(?<![\p{L}\d])['‘](.+?)['’](?![\p{L}\d]))""")

    /** Separa falas de personagens (entre aspas “” "" ou «» ou após travessão no começo da linha) da narração. */
    fun splitDialogue(paragraph: String): List<Pair<String, Boolean>> {
        val p = paragraph.trim()
        if (p.startsWith("—") || p.startsWith("– ") || p.startsWith("- ")) return listOf(p.trimStart('—', '–', '-', ' ') to true)
        val out = mutableListOf<Pair<String, Boolean>>()
        val re = dialoguePattern
        var last = 0
        for (m in re.findAll(p)) {
            if (m.range.first > last) out += p.substring(last, m.range.first) to false
            out += (m.groupValues.drop(1).first { it.isNotEmpty() }) to true
            last = m.range.last + 1
        }
        if (last < p.length) out += p.substring(last) to false
        return out.map { it.first.trim().trim(',', ';').trim() to it.second }.filter { it.first.any { c -> c.isLetterOrDigit() } }
    }

    /** Quebra em frases, mantendo a pontuação final. */
    fun sentences(text: String): List<String> =
        sentenceRe.findAll(text).map { it.value.trim() }.filter { it.any { c -> c.isLetterOrDigit() } }.toList()

    private fun chunks(sentence: String, limit: Int): List<String> {
        if (sentence.length <= limit) return listOf(sentence)
        val parts = mutableListOf<String>()
        var start = 0
        while (sentence.length - start > limit) {
            // prefere cortar numa vírgula/ponto-e-vírgula da segunda metade: a voz respira melhor
            // e nenhuma síntese vira um bloco gigante sem ponto final (parágrafo de IA só com vírgulas)
            val window = sentence.substring(start, start + limit)
            val punct = window.lastIndexOfAny(charArrayOf(',', ';', '—'))
            val space = sentence.lastIndexOf(' ', start + limit)
            val end = when {
                punct > limit / 2 -> start + punct + 1
                space > start -> space
                else -> start + limit
            }
            parts += sentence.substring(start, end)
            start = end
            while (start < sentence.length && sentence[start].isWhitespace()) start++
        }
        if (start < sentence.length) parts += sentence.substring(start)
        return parts
    }

    /**
     * Monta o roteiro de fala.
     * @param parts trechos na ordem, com `true` quando o trecho inteiro é fala de um personagem (ex.: resposta de NPC).
     */
    fun build(parts: List<Pair<String, Boolean>>, maxChars: Int = 3800): List<SpeechSegment> {
        require(maxChars > 0)
        val segs = mutableListOf<SpeechSegment>()
        for ((part, wholeIsDialogue) in parts) {
            val paragraphs = part.split(paragraphRe).map { it.trim() }.filter { it.isNotEmpty() }
            for (para in paragraphs) {
                val pieces = if (wholeIsDialogue) listOf(para to true) else splitDialogue(para)
                for ((piece, dialogue) in pieces) {
                    val sents = sentences(normalize(piece)).flatMap { chunks(it, maxChars) }
                    for ((i, s) in sents.withIndex()) {
                        segs += SpeechSegment(s, dialogue, if (i == sents.lastIndex) SPEAKER_PAUSE else SENTENCE_PAUSE)
                    }
                }
                if (segs.isNotEmpty()) segs[segs.lastIndex] = segs.last().copy(pauseAfterMs = PARAGRAPH_PAUSE)
            }
        }
        // junta frases muito curtas da mesma voz para não picotar a fala
        val merged = mutableListOf<SpeechSegment>()
        for (s in segs) {
            val prev = merged.lastOrNull()
            if (prev != null && prev.dialogue == s.dialogue && prev.pauseAfterMs == SENTENCE_PAUSE && prev.text.length < 25 && prev.text.length + s.text.length < maxChars)
                merged[merged.lastIndex] = SpeechSegment(prev.text + " " + s.text, s.dialogue, s.pauseAfterMs)
            else merged += s
        }
        if (merged.isNotEmpty()) merged[merged.lastIndex] = merged.last().copy(pauseAfterMs = 0)
        return merged
    }
}
