package cronicas.engine

enum class Expression(val gesture: String) {
    MEDO("Os olhos se arregalam."),
    ALEGRIA("Um sorriso se abre."),
    DESCONFIANCA("O olhar se estreita."),
    RAIVA("O rosto se fecha.")
}

private val expressivePortraits = setOf("npc_joca", "npc_ilda", "npc_rosa", "npc_tome")

fun Npc.portraitFor(expression: Expression?): String =
    if (expression == null || portrait !in expressivePortraits) portrait
    else "${portrait}_${expression.name.lowercase()}"

fun Npc.reaction(state: CampaignState, topic: String? = null): Expression? {
    val trust = state.relation(faction ?: id)
    if (trust <= -2) return Expression.RAIVA
    return when ("$portrait/$topic") {
        "npc_tome/noite", "npc_tome/sino", "npc_ilda/onda", "npc_ilda/tome" -> Expression.MEDO
        "npc_rosa/duvidas", "npc_ilda/quina" -> Expression.RAIVA
        "npc_joca/rosa", "npc_joca/forasteiros", "npc_rosa/quem", "npc_rosa/otilia",
        "npc_tome/garca", "npc_joca/mergulhadores" -> Expression.DESCONFIANCA
        "npc_joca/alcaide" -> Expression.ALEGRIA
        else -> when {
            trust < 0 -> Expression.DESCONFIANCA
            trust >= 2 -> Expression.ALEGRIA
            else -> null
        }
    }
}

fun LogEntry.expression(): Expression? = Expression.entries.firstOrNull { it.name == reaction }
