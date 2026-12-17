package cronicas.engine

// Reuse an establishing shot from the same adventure when the default painting
// shows someone who is no longer there. Keep the chosen image in the log.
private val alternateViews = mapOf(
    "a2_gruta" to "cena_gruta_eco",
    "b1_gruta" to "cena_b1_leito",
    "b2_recife" to "cena_b1_leito",
    "c2_castelo" to "cena_castelo",
    "c2_enfermaria" to "cena_quarto_noite"
)

private fun CampaignState.needsAlternateView() = when (sceneId) {
    "a2_gruta" -> flag("recife_inimigo") > 0
    "b1_gruta" -> flag("antes_recife_inimigo") > 0
    "b2_recife" -> emptyReef()
    "c2_castelo" -> flag("rodrigo_preso") > 0 || flag("rodrigo_fugiu") > 0
    "c2_enfermaria" -> flag("lucio_salvo") > 0
    else -> false
}

/** A seleção só lê o estado da partida. Nenhuma imagem altera o save ou as regras. */
data class SceneArt(val sceneId: String, val flag: String, val image: String)

fun CampaignContent.storyImage(state: CampaignState): String {
    if (state.prologuePending && coverImage.isNotBlank()) return coverImage
    state.endingId?.let { return ending(it).image }
    state.combat?.let { fight ->
        val base = encounter(fight.encounterId).image
        return if (fight.round % 2 == 0) roundImages[fight.encounterId] ?: base else base
    }
    if (state.needsAlternateView()) return alternateViews.getValue(state.sceneId)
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
        scene(entry.sceneId).image == it || alternateViews[entry.sceneId] == it ||
            sceneVariants.any { variant -> variant.sceneId == entry.sceneId && variant.image == it } ||
            endings.any { ending -> ending.id == entry.sceneId && ending.image == it }
    }
}
