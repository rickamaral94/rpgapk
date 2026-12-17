package cronicas.engine

data class SessionRecap(val id: String, val scene: String, val image: String, val action: String?, val pending: String)

fun CampaignContent.sessionRecap(state: CampaignState): SessionRecap {
    val scene = scene(state.sceneId)
    val lastAction = state.log.lastOrNull { it.kind == LogKind.JOGADOR }?.text
        ?.trim()?.takeIf { it.isNotEmpty() }?.let {
            val excerpt = if (it.length <= 180) it else it.take(177).substringBeforeLast(' ') + "…"
            "No diário do grupo, a última ação foi registrada assim: “$excerpt”"
        }
    val quest = state.quests.entries.lastOrNull { it.value.status == QuestStatus.ATIVA }
        ?.let { entry -> quests.firstOrNull { it.id == entry.key } }
    val pending = when (state.phase) {
        Phase.TESTE_PENDENTE -> "Falta rolar o dado para resolver o teste."
        Phase.COMBATE -> if (state.combat?.outcome != null) "O combate terminou. Falta resolver o desfecho."
            else "O combate aguarda o grupo na rodada ${state.combat?.round ?: 1}."
        Phase.CENA -> quest?.let { "A missão “${it.nome}” continua em aberto." } ?: "Cabe ao grupo decidir o próximo passo."
        Phase.FIM -> "A aventura chegou ao fim."
    }
    return SessionRecap(state.id, "Ato ${scene.act} · ${scene.title}", storyImage(state), lastAction, pending)
}
