package cronicas.engine

import kotlinx.serialization.Serializable

@Serializable
data class PromiseResult(val line: String, val kept: Boolean)

private class Pledge(
    val quest: String, val event: String, val phrase: String,
    val opposite: String? = null, val aliases: List<String> = emptyList()
) {
    val line = "Prometo $phrase."
    private val forms = (aliases + phrase).map { Text.fold("Prometo $it") }
    fun matches(text: String) = Text.fold(text).trimEnd('.', '!') in forms
    fun result(state: CampaignState): Boolean? = when {
        state.flag(event) > 0 -> true
        opposite != null && state.flag(opposite) > 0 -> false
        state.quests[quest]?.status == QuestStatus.FALHOU -> false
        event != quest -> null
        state.quests[quest]?.status == QuestStatus.CONCLUIDA -> true
        else -> null
    }
}

// Only exact commitments can be settled. A conditional or a longer sentence stays free text.
private val pledges = listOf(
    Pledge("q_ilda", "ilda_resgatada", "resgatar Ilda", aliases = listOf("salvar Ilda", "resgatar Ilda Maresia", "salvar a Ilda")),
    Pledge("q_verdade", "verdade_revelada", "revelar a verdade", "segredo_guardado", listOf("contar a verdade")),
    Pledge("q_verdade", "segredo_guardado", "guardar o segredo", "verdade_revelada"),
    Pledge("q2_aina", "aina_livre", "libertar Ainá", aliases = listOf("salvar Ainá", "resgatar Ainá")),
    Pledge("q2_mar", "q2_mar", "trazer o mar de volta sem a Grande Onda"),
    Pledge("q2_vila", "evacuacao", "evacuar a vila"),
    Pledge("q_elinor", "elinor_resgatada", "resgatar Elinor", aliases = listOf("salvar Elinor")),
    Pledge("q_elinor", "q_elinor", "trazer Elinor de volta para casa"),
    Pledge("q_traidor", "q_traidor", "desmascarar o traidor"),
    Pledge("q_lucio", "lucio_salvo", "salvar Lúcio", aliases = listOf("tirar Lúcio da Grande Sessão", "resgatar Lúcio")),
    Pledge("q_celeste", "celeste_encontrada", "encontrar Irmã Celeste"),
    Pledge("q_celeste", "celeste_sepultada", "dar descanso a Celeste"),
    Pledge("q_carta", "q_carta", "impedir que a Porta se abra por completo")
)

private fun CampaignState.pledge(content: CampaignContent, line: String) =
    pledges.firstOrNull { p -> content.quests.any { it.id == p.quest } && p.matches(line) }

fun CampaignState.promiseOptions(npc: String): List<String> {
    val pending = bond(npc)?.promises.orEmpty()
    return pledges.filter { p ->
        quests[p.quest]?.status == QuestStatus.ATIVA && p.result(this) == null && pending.none(p::matches)
    }.map { it.line }
}

internal fun CampaignState.registerPromise(content: CampaignContent, npc: String, line: String): Boolean {
    val rule = pledge(content, line)
    if (rule != null && rule.result(this) != null) throw RuleViolation("Esse desfecho já aconteceu. Escolha outra promessa.")
    val pending = bond(npc)?.promises.orEmpty()
    val same = pending.firstOrNull { it.equals(line, true) || rule?.matches(it) == true }
    // Limit free prose without ever evicting an objective the party is pursuing.
    val free = pending.filter { pledge(content, it) == null }
    if (same == null && rule == null && free.size >= 5) {
        rememberNpc(npc, activeCharacter.id) { it.copy(promises = it.promises - free.first()) }
    }
    contact(npc, promise = same ?: line)
    return rule != null
}

internal fun CampaignState.resolvePromises(content: CampaignContent, event: String, notify: (String) -> Unit) {
    if (pledges.none { it.event == event || it.opposite == event || it.quest == event }) return
    for (i in npcMemories.indices) {
        val m = npcMemories[i]
        val done = m.promises.mapNotNull { line ->
            val rule = pledge(content, line) ?: return@mapNotNull null
            if (event != rule.event && event != rule.opposite && event != rule.quest) return@mapNotNull null
            rule.result(this)?.let { PromiseResult(line, it) }
        }
        if (done.isEmpty()) continue
        val who = characters.firstOrNull { it.id == m.hero } ?: continue
        val npc = content.npcs.firstOrNull { it.id == m.npc } ?: continue
        val delta = done.count { it.kept } * 2 - done.size
        val kept = done.count { it.kept }
        npcMemories[i] = m.copy(promises = m.promises - done.map { it.line }.toSet(),
            results = m.results + done, trust = (m.trust + delta).coerceIn(-3, 3))
            .shifted(gratitude = kept - (done.size - kept), resentment = (done.size - kept) - kept)
        for (result in done) {
            val status = if (result.kept) "cumprida" else "não cumprida"
            notify("Promessa $status · ${who.name} → ${npc.name} · «${result.line}»")
        }
    }
}
