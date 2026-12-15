package cronicas.engine

/**
 * Palavra de época ou pouco usada hoje, explicada durante o jogo.
 * Na tela, a palavra aparece sublinhada no texto e mostra o significado quando tocada.
 * O diário reúne, na aba Glossário, as que já apareceram na partida.
 * @param forms grafias reconhecidas no texto, como plural e feminino; [term] entra sempre.
 */
data class GlossaryTerm(val term: String, val meaning: String, val forms: List<String> = emptyList()) {
    internal val regex: Regex by lazy {
        val all = (listOf(term) + forms).distinct().sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) }
        Regex("(?<![\\p{L}\\p{N}])(?:$all)(?![\\p{L}\\p{N}])", setOf(RegexOption.IGNORE_CASE))
    }
}

object Glossary {
    data class Hit(val start: Int, val end: Int, val term: GlossaryTerm)

    /** Ocorrências dos termos em [text], sem sobreposição. A mais longa vence; empatadas, a que vem antes. */
    fun find(text: String, terms: List<GlossaryTerm>): List<Hit> {
        if (text.isEmpty() || terms.isEmpty()) return emptyList()
        val all = terms.flatMap { t -> t.regex.findAll(text).map { Hit(it.range.first, it.range.last + 1, t) } }
            .sortedWith(compareBy<Hit> { it.start }.thenByDescending { it.end - it.start })
        val out = mutableListOf<Hit>()
        var end = 0
        for (h in all) if (h.start >= end) { out += h; end = h.end }
        return out
    }

    /** Termos que já apareceram no diário da partida, na ordem em que surgiram. */
    fun seen(s: CampaignState, terms: List<GlossaryTerm>): List<GlossaryTerm> {
        val out = LinkedHashSet<GlossaryTerm>()
        for (e in s.log) {
            if (out.size == terms.size) break
            find(e.text, terms).forEach { out += it.term }
        }
        return out.toList()
    }
}
