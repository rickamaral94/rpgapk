package cronicas.engine

import cronicas.engine.campaign.Brisa2Campaign

// Explicit exceptions for duels and encounters already balanced with scripted allies.
internal fun supportsEncounter(id: String, faction: String): Boolean = when (id) {
    "e_ugra", "e_duelo_taren", "e_morvan_aliados", "e_dragao_aliados", "e_bruma_vila_aliados" -> false
    "e_goblins_entrada", "e_gorgolho" -> faction != "goblins"
    "e_guardas_castelo" -> faction != "castelo"
    "e_gruta", "e_final_taren" -> faction != "recife"
    "e_farol", "e_salinas_guardas", "e_salinas", "e_armazem", "e_final_quina",
    "e2_patrulha", "e2_sino", "e2_casco", "e2_garca", "e2_final_otilia" -> faction != "consorcio"
    "e_enfermeiros", "e_arauto", "e_ferraz", "e_afogados" -> faction != "asilo" && faction != "irmandade"
    else -> true
}

internal fun CampaignState.emptyReef() = (sceneId == "a2_gruta" && flag("recife_inimigo") > 0) ||
    contentId == Brisa2Campaign.ID && sceneId == "b2_recife" &&
    flag("antes_recife_inimigo") > 0 && flag("tregua_taren") == 0 && flag("aina_livre") == 0

internal fun CampaignState.inheritPolitics(prev: CampaignState) {
    val p = politics
    val old = prev.politics
    p.regional.putAll(old.regional)
    p.standing.putAll(old.standing)
    p.strength.putAll(old.strength)
    p.rulers.putAll(old.rulers)
    p.treaties.putAll(old.treaties)
    val entries = old.history.map { "Capítulo anterior · $it" } +
        old.mail.map { "Durante o ano · Notícia do ano anterior — ${it.news}" }
    p.history.addAll(entries.takeLast(79))
    old.mission?.let { id ->
        prev.regions().find { it.id == id }?.let {
            p.history.add("Durante o ano · A missão “${it.mission}” expirou sem entrega ou pagamento.")
        }
    }
    prev.rewardLedger.filter { it.startsWith("honor/") }.forEach { rewardLedger.add(it) }
}

// A returned object is no longer carried. Do not remove ordinary equipment or unspent quest items.
internal fun CampaignState.retireStoryItems() {
    val retired = buildSet {
        if (flag("sino_tocado") > 0) add("badalo")
        when (sceneId) {
            "fim_luz", "fim_passagem", "fim_pacto", "fim_vendida", "fim_bruma" -> add("pedra_aurora")
            "fim2_carta", "fim2_queimada", "fim2_silencio" -> add("carta_sal")
            "fim_sono", "fim_pacto_fogo", "fim_sombrio" -> add("coroa_brasa")
        }
    }
    if (retired.isNotEmpty()) characters.forEach { hero -> hero.inventory.removeAll { it.itemId in retired } }
}

internal fun CampaignState.closeDispatch() {
    if (phase != Phase.FIM) return
    val id = politics.mission ?: return
    val task = regions().firstOrNull { it.id == id }?.mission ?: id
    politics.history.add("$clockLabel · A missão “$task” terminou sem entrega ou pagamento.")
    if (politics.history.size > 80) politics.history.removeAt(0)
    politics.mission = null
    politics.destination = null
}
