package cronicas.engine

import cronicas.engine.campaign.CoroaWorld

// Charges on choices are voluntary. Losses on encounters are penalties and can drain a purse.
internal fun Choice.requiredFunds(): Int {
    fun Outcome.cost() = effects.filterIsInstance<Effect.Gold>().sumOf { (-it.amount).coerceAtLeast(0) }
    return if (partialPayment) 1 else maxOf(success.cost(), failure?.cost() ?: 0)
}

// Used for live outcomes and pre-patch saves. Never grant money or items on load.
internal fun CampaignContent.settleObjectives(s: CampaignState, ending: Boolean, notify: (String) -> Unit) {
    for ((id, q) in s.quests) {
        if (q.status != QuestStatus.ATIVA) continue
        val done = when (id) {
            "q_faccoes" -> s.flag("acordo_consorcio") > 0 || s.flag("canto_passagem") > 0 ||
                (s.relation("recife") >= 2 && s.flag("recife_inimigo") == 0)
            "q2_vila" -> s.flag("evacuacao") > 0
            "q_aliados" -> CoroaWorld.aliados.eval(s)
            "q_lucio" -> s.flag("lucio_salvo") > 0
            "q_ilda" -> s.flag("ilda_resgatada") > 0 || (ending && s.flag("quina_derrotado") > 0)
            "q2_aina" -> s.flag("aina_livre") > 0
            "q_elinor" -> ending && s.flag("elinor_resgatada") > 0
            else -> false
        }
        if (!done && !ending) continue
        val def = quests.firstOrNull { it.id == id } ?: continue
        if (done) q.stage = def.etapas.lastIndex
        q.status = if (done) QuestStatus.CONCLUIDA else QuestStatus.FALHOU
        s.resolvePromises(this, id, notify)
        s.record(MemoryKind.QUEST, id, q.status.name)
        notify("Missão ${if (done) "concluída" else "não cumprida"} · ${def.nome}")
    }
}
