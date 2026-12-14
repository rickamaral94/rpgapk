package cronicas.engine.voice

/**
 * Prepara texto em português para a voz neural: escreve por extenso números, horas, ordinais, porcentagens,
 * abreviações e siglas, e troca pontuação que a voz não lê (aspas, travessões) por pausas.
 * Os termos de regra do jogo ("PV", "2d6") já vêm por extenso de [cronicas.engine.SpeechScript.normalize].
 */
object PtText {
    private val units = listOf("zero", "um", "dois", "três", "quatro", "cinco", "seis", "sete", "oito", "nove", "dez",
        "onze", "doze", "treze", "quatorze", "quinze", "dezesseis", "dezessete", "dezoito", "dezenove")
    private val tens = listOf("", "", "vinte", "trinta", "quarenta", "cinquenta", "sessenta", "setenta", "oitenta", "noventa")
    private val hundreds = listOf("", "cento", "duzentos", "trezentos", "quatrocentos", "quinhentos", "seiscentos",
        "setecentos", "oitocentos", "novecentos")

    private fun fem(word: String, f: Boolean): String = if (!f) word else when (word) {
        "um" -> "uma"; "dois" -> "duas"
        else -> if (word.endsWith("entos")) word.removeSuffix("os") + "as" else word
    }

    private fun below1000(n: Int, f: Boolean): String {
        require(n in 0..999)
        if (n == 100) return "cem"
        val parts = mutableListOf<String>()
        val h = n / 100; val r = n % 100
        if (h > 0) parts += fem(hundreds[h], f)
        if (r in 1..19) parts += fem(units[r], f)
        else if (r >= 20) {
            parts += tens[r / 10]
            if (r % 10 > 0) parts += fem(units[r % 10], f)
        }
        return parts.joinToString(" e ")
    }

    /** Número inteiro por extenso ("1926" -> "mil novecentos e vinte e seis"). [feminine] para "duas moedas". */
    fun cardinal(n: Long, feminine: Boolean = false): String {
        if (n < 0) return "menos " + cardinal(-n, feminine)
        if (n < 1000) return if (n == 0L) "zero" else below1000(n.toInt(), feminine)
        if (n >= 1_000_000_000_000L) return n.toString().map { units[it - '0'] }.joinToString(" ")
        val groups = mutableListOf<Pair<Int, Int>>()   // (valor do grupo, escala: 0 unidades, 1 mil, 2 milhão, 3 bilhão)
        var x = n; var scale = 0
        while (x > 0) { groups += (x % 1000).toInt() to scale; x /= 1000; scale++ }
        val words = mutableListOf<String>()
        for ((g, s) in groups.reversed()) {
            if (g == 0) continue
            val w = when (s) {
                0 -> below1000(g, feminine)
                1 -> if (g == 1) "mil" else below1000(g, feminine) + " mil"
                2 -> if (g == 1) "um milhão" else below1000(g, false) + " milhões"
                else -> if (g == 1) "um bilhão" else below1000(g, false) + " bilhões"
            }
            words += w
        }
        // "mil e cem", "mil e vinte"; mas "mil novecentos e vinte"
        val last = groups.first().first
        return if (words.size > 1 && (last < 100 || last % 100 == 0) && last != 0)
            words.dropLast(1).joinToString(" ") + " e " + words.last()
        else words.joinToString(" ")
    }

    private val ordinalUnits = listOf("", "primeir", "segund", "terceir", "quart", "quint", "sext", "sétim", "oitav", "non")
    private val ordinalTens = listOf("", "décim", "vigésim", "trigésim", "quadragésim", "quinquagésim", "sexagésim", "septuagésim", "octogésim", "nonagésim")

    fun ordinal(n: Int, feminine: Boolean): String {
        if (n !in 1..99) return cardinal(n.toLong(), feminine)
        val end = if (feminine) "a" else "o"
        val parts = mutableListOf<String>()
        if (n / 10 > 0) parts += ordinalTens[n / 10] + end
        if (n % 10 > 0) parts += ordinalUnits[n % 10] + end
        return parts.joinToString(" ")
    }

    private val masculineInA = setOf("dia", "dias", "mapa", "mapas", "problema", "problemas", "planeta", "planetas", "poeta",
        "poetas", "sistema", "sistemas", "tema", "temas", "idioma", "idiomas", "clima", "programa", "programas", "fantasma", "fantasmas")

    private fun nextIsFeminine(rest: String): Boolean {
        val w = Regex("^\\s*([\\p{L}]+)").find(rest)?.groupValues?.get(1)?.lowercase() ?: return false
        if (w in masculineInA) return false
        return w.endsWith("a") || w.endsWith("as") || w in setOf("vez", "vezes", "noite", "noites", "hora", "horas", "moeda", "moedas")
    }

    private val abbreviations = listOf(
        "Dra." to "doutora", "Dr." to "doutor", "Sra." to "senhora", "Srta." to "senhorita", "Sr." to "senhor",
        "Sto." to "santo", "Sta." to "santa", "Pe." to "padre", "nº" to "número", "Nº" to "número", "etc." to "etcétera",
    )

    // Os dois narradores precisam dos títulos expandidos antes da divisão em frases.
    private val titles = abbreviations.filter { it.first.endsWith('.') && it.first != "etc." }.toMap()
    private val titlePattern = Regex("""\b(?:Dra?|Srta|Sra?|Sto|Sta|Pe)\.(?=\s|$)""")

    fun expandTitles(text: String): String = titlePattern.replace(text) { titles.getValue(it.value) }

    private val letterNames = mapOf('a' to "á", 'b' to "bê", 'c' to "cê", 'd' to "dê", 'e' to "é", 'f' to "éfe", 'g' to "gê",
        'h' to "agá", 'i' to "i", 'j' to "jota", 'k' to "cá", 'l' to "éle", 'm' to "ême", 'n' to "êne", 'o' to "ó", 'p' to "pê",
        'q' to "quê", 'r' to "érre", 's' to "ésse", 't' to "tê", 'u' to "u", 'v' to "vê", 'w' to "dáblio", 'x' to "xis",
        'y' to "ípsilon", 'z' to "zê")

    /** Palavras em maiúsculas que se leem como palavra, não letra por letra. */
    private val capsWords = setOf("EU", "OU", "OS", "AS", "UM", "AO", "NO", "NA", "DE", "DO", "DA", "EM", "SE", "ME", "TE", "LÁ", "JÁ", "SÓ", "NÃO", "SIM", "FIM", "MAR", "SAL", "ATO", "VOZ", "PAZ", "LUZ")

    private fun roman(r: String): Int {
        val v = mapOf('I' to 1, 'V' to 5, 'X' to 10)
        var total = 0
        for (i in r.indices) { val a = v[r[i]]!!; val b = if (i + 1 < r.length) v[r[i + 1]]!! else 0; total += if (a < b) -a else a }
        return total
    }

    fun normalize(input: String): String {
        var t = input
        for ((a, b) in abbreviations) t = t.replace(a, b)
        // horas: 3h33, 3h
        t = t.replace(Regex("\\b(\\d{1,2})h(\\d{2})\\b")) { m ->
            val h = m.groupValues[1].toInt(); val mi = m.groupValues[2].toInt()
            cardinal(h.toLong(), true) + (if (h == 1) " hora" else " horas") + (if (mi > 0) " e " + cardinal(mi.toLong()) else "")
        }
        t = t.replace(Regex("\\b(\\d{1,2})h\\b")) { m -> val h = m.groupValues[1].toInt(); cardinal(h.toLong(), true) + if (h == 1) " hora" else " horas" }
        // ordinais: 1º, 2ª
        t = t.replace(Regex("\\b(\\d{1,2})([ºª°])")) { m -> ordinal(m.groupValues[1].toInt(), m.groupValues[2] == "ª") }
        t = t.replace(Regex("(\\d+)\\s?%")) { m -> cardinal(m.groupValues[1].toLong()) + " por cento" }
        t = t.replace(Regex("\\b(\\d+),(\\d+)\\b")) { m -> cardinal(m.groupValues[1].toLong()) + " vírgula " + cardinal(m.groupValues[2].toLong()) }
        t = t.replace(Regex("\\b(\\d+)\\s*[x×]\\s*(\\d+)\\b")) { m -> "${m.groupValues[1]} vezes ${m.groupValues[2]}" }
        t = t.replace(Regex("(?<=\\s|^)[-−–](\\d+)")) { m -> "menos " + m.groupValues[1] }
        t = t.replace(Regex("(?<=\\s|^)\\+(\\d+)")) { m -> "mais " + m.groupValues[1] }
        // números de milhar com ponto: 1.117.320
        t = t.replace(Regex("\\b\\d{1,3}(?:\\.\\d{3})+\\b")) { m -> m.value.replace(".", "") }
        t = Regex("\\d+").replace(t) { m ->
            val n = m.value.toLongOrNull() ?: return@replace m.value
            cardinal(n, nextIsFeminine(t.substring(m.range.last + 1)))
        }
        t = t.replace("&", " e ").replace("=", " igual a ").replace(Regex("(?<=\\s)\\+(?=\\s)"), " mais ")
        // algarismos romanos depois de nome: "Ato II" -> "Ato dois"; "Pedro II" -> "Pedro segundo"
        t = Regex("\\b(\\p{Lu}\\p{Ll}+) (I{1,3}|IV|V|VI{1,3}|IX|X)\\b").replace(t) { m ->
            val n = roman(m.groupValues[2])
            val w = m.groupValues[1]
            w + " " + if (w in setOf("Ato", "Capítulo", "Parte", "Livro", "Sessão", "Ala", "Livro")) cardinal(n.toLong()) else ordinal(n, false)
        }
        // siglas de 2 ou 3 letras: letra por letra
        t = Regex("\\b[A-Z]{2,3}\\b").replace(t) { m ->
            if (m.value in capsWords) m.value.lowercase() else m.value.lowercase().map { letterNames[it] ?: it.toString() }.joinToString(" ")
        }
        // pontuação que a voz não lê
        t = t.replace(Regex("[“”\"«»]"), "")
        t = t.replace(Regex("\\s*[—–]\\s*"), ", ").replace(Regex("\\s-\\s"), ", ")
        t = t.replace(Regex("[()\\[\\]]"), ", ")
        t = t.replace("…", ".").replace(Regex("\\s*[·•|/]\\s*"), ", ")
        t = t.replace(Regex("\\s*,\\s*(,\\s*)+"), ", ").replace(Regex("^\\s*,\\s*"), "").replace(Regex(",\\s*([.!?])"), "$1")
        t = t.replace(Regex("[ \\t\\n]+"), " ")
        t = t.replace(Regex(" ([,.!?;:])"), "$1")
        return t.trim()
    }
}
