package cronicas.engine

/**
 * Prepara textos para a voz do narrador (TTS do aparelho e voz neural).
 *
 * A fala soa menos robótica quando: as frases são ditas uma a uma, com a pausa que a pontuação pede
 * (pergunta e exclamação respiram mais que ponto final; reticências, mais ainda); frases longas quebram
 * nas cláusulas (ponto-e-vírgula, dois-pontos, travessão) para a voz respirar; cada trecho leva um fator
 * de ritmo e de tom conforme a pontuação (pergunta sobe, exclamação aperta, hesitação arrasta); as falas
 * de personagens (entre aspas ou depois de travessão) usam outra voz ou outro tom; e abreviações de
 * regras ("PV", "CD", "1d6") são lidas por extenso. Esta parte é pura e testada na JVM.
 *
 * A voz neural (Piper) não aceita marcação de prosódia: quem chama aplica [SpeechSegment.rateFactor]
 * no length_scale e [SpeechSegment.pitchFactor] no repitch, e a pausa vira silêncio entre sínteses.
 * No TTS do Android os fatores viram velocidade/tom do trecho e a pausa, silêncio enfileirado.
 */
/** Gênero da voz de quem fala. NEUTRO = narração ou personagem sem gênero definido (voz do narrador/personagem padrão). */
enum class VoiceGender { FEMININO, MASCULINO, NEUTRO }

/** Um trecho a falar: [dialogue] = fala de personagem; [voice] = gênero de quem fala, para casar a voz. */
data class SpeechPart(val text: String, val dialogue: Boolean, val voice: VoiceGender = VoiceGender.NEUTRO)

data class SpeechSegment(
    val text: String,
    val dialogue: Boolean,
    val pauseAfterMs: Int,
    /** Ritmo do trecho em relação ao ritmo escolhido (1 = normal; <1 arrasta, >1 aperta). */
    val rateFactor: Float = 1f,
    /** Tom do trecho em relação ao tom escolhido (1 = normal; >1 sobe, <1 desce). */
    val pitchFactor: Float = 1f,
    /** Gênero de quem fala neste trecho (só faz diferença em diálogo). */
    val voice: VoiceGender = VoiceGender.NEUTRO,
)

/**
 * Escolha de voz por gênero, pura e testável. Não há voz neural feminina em pt-BR no Piper
 * (Faber e Cadu são masculinas), então a personagem feminina usa a voz de personagem com o tom
 * subido — o repitch desloca também os formantes, o que convence mais que só acelerar.
 * No TTS do Android, quando há voz feminina/masculina instalada (o nome costuma dizer
 * "female"/"male", ex.: pt-br-x-afs#female_1-local), ela é escolhida; sem ela, o tom compensa.
 */
object VoiceCasting {
    /** Multiplicador de tom da fala de personagem, conforme o gênero e se há voz própria para ele. */
    fun pitchFor(voice: VoiceGender, hasOwnVoice: Boolean): Float = when (voice) {
        VoiceGender.FEMININO -> if (hasOwnVoice) 1.05f else 1.22f
        VoiceGender.MASCULINO -> if (hasOwnVoice) 0.97f else 0.86f
        VoiceGender.NEUTRO -> if (hasOwnVoice) 1f else 0.86f
    }

    /** O nome da voz do Android indica o gênero? ("female" contém "male": testar o feminino primeiro.) */
    fun genderOfVoiceName(name: String): VoiceGender {
        val n = name.lowercase()
        return when {
            "female" in n || "feminina" in n || "_f_" in n || "#f" in n -> VoiceGender.FEMININO
            "male" in n || "masculina" in n || "_m_" in n || "#m" in n -> VoiceGender.MASCULINO
            else -> VoiceGender.NEUTRO
        }
    }

    /** Primeira voz da lista (já ordenada por qualidade) com o gênero pedido, ou null para cair no tom. */
    fun pickVoiceName(names: List<String>, voice: VoiceGender): String? =
        if (voice == VoiceGender.NEUTRO) null else names.firstOrNull { genderOfVoiceName(it) == voice }
}

object SpeechScript {
    const val CLAUSE_PAUSE = 130
    const val SENTENCE_PAUSE = 180
    const val QUESTION_PAUSE = 340
    const val EXCLAIM_PAUSE = 320
    const val ELLIPSIS_PAUSE = 480
    const val PARAGRAPH_PAUSE = 560
    const val SPEAKER_PAUSE = 300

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

    /** Pausa que a pontuação final do trecho pede. */
    internal fun pauseFor(text: String): Int {
        val end = text.trimEnd('"', '”', '»', ')', ' ')
        return when {
            end.endsWith("…") || end.endsWith("...") -> ELLIPSIS_PAUSE
            end.endsWith("?!") || end.endsWith("!?") -> QUESTION_PAUSE + 20
            end.endsWith("?") -> QUESTION_PAUSE
            end.endsWith("!") -> EXCLAIM_PAUSE
            end.endsWith(";") -> CLAUSE_PAUSE + 50
            end.endsWith(":") -> CLAUSE_PAUSE + 30
            end.endsWith(",") || end.endsWith("—") -> CLAUSE_PAUSE
            else -> SENTENCE_PAUSE
        }
    }

    /** Ritmo e tom do trecho conforme a pontuação: pergunta sobe, exclamação aperta, hesitação arrasta. */
    internal fun prosody(text: String, dialogue: Boolean): Pair<Float, Float> {
        val end = text.trimEnd('"', '”', '»', ')', ' ')
        var (rate, pitch) = when {
            end.endsWith("…") || end.endsWith("...") -> 0.88f to 0.95f
            end.endsWith("?!") || end.endsWith("!?") -> 1.02f to 1.10f
            end.endsWith("?") -> 0.97f to 1.07f
            end.endsWith("!") -> 1.04f to 1.08f
            // frase curta e seca ("Demoraram.") pesa mais devagar e mais grave
            dialogue && end.length <= 30 && end.endsWith(".") -> 0.94f to 0.98f
            else -> 1f to 1f
        }
        // palavra gritada em maiúsculas ("NÃO!") ganha um empurrão de tom
        if (Regex("\\b[A-ZÁÉÍÓÚÂÊÔÃÕÇ]{3,}\\b").containsMatchIn(text)) { rate *= 0.97f; pitch *= 1.04f }
        return rate to pitch
    }

    /**
     * Frase longa quebra nas cláusulas (ponto-e-vírgula, dois-pontos, travessão) para a voz respirar
     * e a entonação não achatar num bloco só. Só quebra com os dois lados substanciais; nenhuma letra some.
     */
    internal fun clauses(sentence: String): List<String> {
        if (sentence.length <= 120) return listOf(sentence)
        val cuts = listOf("; ", ": ", " — ")
        var best = -1; var bestSep = ""
        for (sep in cuts) {
            var i = sentence.indexOf(sep)
            while (i >= 0) {
                val left = i + sep.trimEnd().length
                if (left >= 30 && sentence.length - (i + sep.length) >= 30 &&
                    (best < 0 || kotlin.math.abs(left - sentence.length / 2) < kotlin.math.abs(best - sentence.length / 2))) {
                    best = i; bestSep = sep
                }
                i = sentence.indexOf(sep, i + 1)
            }
        }
        if (best < 0) return listOf(sentence)
        val head = sentence.substring(0, best + bestSep.trimEnd().length).trim()
        val tail = sentence.substring(best + bestSep.length).trim()
        if (head.isEmpty() || tail.isEmpty()) return listOf(sentence)
        return clauses(head) + clauses(tail)
    }

    /**
     * Monta o roteiro de fala.
     * @param parts trechos na ordem, com `true` quando o trecho inteiro é fala de um personagem (ex.: resposta de NPC).
     */
    @JvmName("buildPairs")
    fun build(parts: List<Pair<String, Boolean>>, maxChars: Int = 3800): List<SpeechSegment> =
        build(parts.map { SpeechPart(it.first, it.second) }, maxChars)

    fun build(parts: List<SpeechPart>, maxChars: Int = 3800): List<SpeechSegment> {
        require(maxChars > 0)
        val segs = mutableListOf<SpeechSegment>()
        for ((part, wholeIsDialogue, voice) in parts) {
            val paragraphs = part.split(paragraphRe).map { it.trim() }.filter { it.isNotEmpty() }
            for (para in paragraphs) {
                val pieces = if (wholeIsDialogue) listOf(para to true) else splitDialogue(para)
                for ((piece, dialogue) in pieces) {
                    val sents = sentences(normalize(piece)).flatMap { clauses(it) }.flatMap { chunks(it, maxChars) }
                    for ((i, s) in sents.withIndex()) {
                        val (rate, pitch) = prosody(s, dialogue)
                        // a última frase do trecho respira como troca de voz, sem encurtar a pausa da pontuação
                        var pause = if (i == sents.lastIndex) maxOf(SPEAKER_PAUSE, pauseFor(s)) else pauseFor(s)
                        // frase curta e seca de personagem ("Demoraram.") respira antes da seguinte
                        if (dialogue && s.length <= 30 && s.endsWith(".")) pause = maxOf(pause, SPEAKER_PAUSE)
                        segs += SpeechSegment(s, dialogue, pause, rate, pitch, if (dialogue) voice else VoiceGender.NEUTRO)
                    }
                }
                if (segs.isNotEmpty()) segs[segs.lastIndex] = segs.last().copy(pauseAfterMs = PARAGRAPH_PAUSE)
            }
        }
        // junta frases muito curtas de narração para não picotar a fala — mas nunca achata a frase de
        // impacto de um personagem ("Demoraram.") nem uma pergunta, exclamação ou hesitação: a pausa
        // e a prosódia delas são justamente a entonação.
        val merged = mutableListOf<SpeechSegment>()
        for (s in segs) {
            val prev = merged.lastOrNull()
            if (prev != null && !prev.dialogue && prev.dialogue == s.dialogue && prev.pauseAfterMs == SENTENCE_PAUSE &&
                s.text.endsWith(".") && prev.text.length < 25 && prev.text.length + s.text.length < maxChars)
                merged[merged.lastIndex] = SpeechSegment(prev.text + " " + s.text, s.dialogue, s.pauseAfterMs, s.rateFactor, s.pitchFactor, s.voice)
            else merged += s
        }
        if (merged.isNotEmpty()) merged[merged.lastIndex] = merged.last().copy(pauseAfterMs = 0)
        return merged
    }
}
