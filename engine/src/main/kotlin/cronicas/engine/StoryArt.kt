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

/** Only display paintings from this adventure, including when importing a backup. */
fun CampaignContent.eventImage(state: CampaignState, entry: LogEntry): String? {
    discoveryImage(state, entry)?.let { return it }
    if (entry.kind == LogKind.COMBATE) {
        return encounters.firstOrNull {
            entry.illustration == it.image || (entry.illustration == null && entry.text == "Combate: ${it.title}. ${it.intro}")
        }?.image
    }
    if (entry.kind != LogKind.NARRACAO || !hasScene(entry.sceneId)) return null
    val image = entry.illustration ?: return null
    return image.takeIf {
        scene(entry.sceneId).image == it || sceneVariants.any { variant -> variant.image == it } ||
            endings.any { ending -> ending.id == entry.sceneId && ending.image == it }
    }
}
