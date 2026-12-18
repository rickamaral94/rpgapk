package cronicas.engine

enum class Expression(val gesture: String) {
    MEDO("Os olhos se arregalam."),
    ALEGRIA("Um sorriso se abre."),
    DESCONFIANCA("O olhar se estreita."),
    RAIVA("O rosto se fecha.")
}

fun Npc.portraitFor(expression: Expression?): String {
    if (expression == null) return portrait
    // Personagem menor sem acervo de expressões (retrato reaproveitado de
    // adversário, ex.: Bento das Cordas): mantém o retrato base em vez de
    // apontar para imagens que não existem no APK.
    if (!portrait.startsWith("npc_") && id != "aina") return portrait
    val base = if (id == "aina") "npc_aina" else portrait
    return "${base}_${expression.name.lowercase()}"
}

fun Npc.reaction(state: CampaignState, topic: String? = null): Expression? {
    val bond = state.bond(id)
    val personal = bond?.trust ?: 0
    when (bond?.mood()) {
        Mood.RANCOR -> return Expression.RAIVA
        Mood.MEDO -> return Expression.MEDO
        Mood.GRATIDAO -> if (topic == null) return Expression.ALEGRIA
        else -> {}
    }
    if (personal < 0) return if (personal <= -2) Expression.RAIVA else Expression.DESCONFIANCA
    if (personal > 0 && topic == null) return Expression.ALEGRIA
    val trust = state.relation(faction ?: id)
    if (trust <= -2) return Expression.RAIVA
    return when ("$id/$topic") {
        "tome/noite", "tome/sino", "ilda/onda", "ilda/tome", "nilo/naufragio",
        "salua/aina", "aina/porque", "salua/rachadura", "benedita/lanternas", "anselmo/estrela",
        "iracema/tiao", "elias/confissao", "arrais/mar", "celeste/onde", "lucio/nome",
        "berta/monte", "hugo/elinor", "gorgolho/ossudos", "aldemar/plano",
        "estivador_docas/confissao" -> Expression.MEDO

        "rosa/duvidas", "ilda/quina", "taren/raiva", "taren/irma", "quina/posto",
        "bento/ataques", "brunilda/rodrigo", "ugra/norte", "vharzul/brasa" -> Expression.RAIVA

        "joca/rosa", "joca/forasteiros", "rosa/quem", "rosa/otilia", "tome/garca",
        "joca/mergulhadores", "benedita/consorcio", "quina/direito", "otilia/carta",
        "benedita/salinas", "anselmo/contas", "anselmo/arquivo", "salua/ilda", "ferraz/celeste", "arrais/reconhece",
        "iracema/ilha", "isolda/pai", "rodrigo/cripta", "aldemar/morvan",
        "estivador_docas/caixote" -> Expression.DESCONFIANCA

        "joca/alcaide", "berta/boatos", "gorgolho/tuneis", "morvan/porque",
        "ferraz/boasvindas" -> Expression.ALEGRIA

        else -> when {
            trust < 0 -> Expression.DESCONFIANCA
            trust >= 2 -> Expression.ALEGRIA
            else -> null
        }
    }
}

fun LogEntry.expression(): Expression? = Expression.entries.firstOrNull { it.name == reaction }
