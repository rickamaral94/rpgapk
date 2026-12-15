package cronicas.engine

/** A seleção só lê o estado da partida. Nenhuma imagem altera o save ou as regras. */
data class SceneArt(val sceneId: String, val flag: String, val image: String)

fun CampaignContent.storyImage(state: CampaignState): String {
    if (state.prologuePending && coverImage.isNotBlank()) return coverImage
    state.endingId?.let { return ending(it).image }
    state.combat?.let { fight ->
        val base = encounter(fight.encounterId).image
        return if (fight.round % 2 == 0) roundImages[fight.encounterId] ?: base else base
    }
    return sceneVariants.firstOrNull { it.sceneId == state.sceneId && state.flag(it.flag) > 0 }?.image
        ?: scene(state.sceneId).image
}

fun CampaignContent.discoveryImage(state: CampaignState, entry: LogEntry): String? {
    if (entry.kind != LogKind.RECOMPENSA || clueImages.isEmpty()) return null
    val found = clues.firstOrNull { it.id in state.clues && entry.text == "Nova pista: ${it.nome}" }
    return found?.let { clueImages[it.id] }
}
