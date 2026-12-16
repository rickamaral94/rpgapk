package cronicas.engine

fun CampaignContent.visitedScenes(state: CampaignState): List<Scene> =
    scenes.filter { (state.sceneVisits[it.id] ?: 0) > 0 || (!state.prologuePending && it.id == state.sceneId) }

fun CampaignContent.knownPlaces(state: CampaignState): List<LocationDef> {
    val visited = visitedScenes(state).map { it.location }.toSet()
    return locations.filter { it.id in state.discovered || it.id in visited }
}

fun CampaignContent.clueOrigin(state: CampaignState, id: String): Scene? {
    if (id !in state.clues) return null
    val message = "Nova pista: ${clue(id).nome}"
    val entry = state.log.firstOrNull { it.kind == LogKind.RECOMPENSA && it.text == message } ?: return null
    return visitedScenes(state).firstOrNull { it.id == entry.sceneId }
}
