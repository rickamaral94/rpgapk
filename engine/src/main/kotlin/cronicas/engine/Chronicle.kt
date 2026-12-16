package cronicas.engine

import kotlinx.serialization.Serializable

@Serializable
enum class MemoryKind(val title: String) {
    ARRIVAL("Chegada"), DECISION("Escolha"), CLUE("Pista"), MILESTONE("Marco"),
    QUEST("Missão"), RELATION("Relação"), BATTLE("Combate"), ENDING("Desfecho"), ROAD("Encontro"), ALLY("Companhia"), RELIC("Relíquia"), CALENDAR("Calendário")
}

@Serializable
data class Memory(
    val kind: MemoryKind,
    val subject: String,
    val scene: String,
    val visit: Int,
    val result: String = "",
    val actor: String? = null,
    val recovered: Boolean = false
)

internal fun CampaignState.record(kind: MemoryKind, subject: String, result: String = "", actor: String? = null) {
    val memory = Memory(kind, subject, sceneId, sceneVisits[sceneId] ?: 0, result, actor)
    if (chronicle.lastOrNull() != memory) chronicle.add(memory)
}

/** Only authored facts enter long-term context. Player input and generated prose stay in the log. */
fun CampaignContent.describeMemory(state: CampaignState, memory: Memory): String? {
    val id = memory.subject
    val scene = scenes.firstOrNull { it.id == memory.scene }
    return when (memory.kind) {
        MemoryKind.CALENDAR -> when (memory.subject) {
            "watch" -> "O grupo investigou o acontecimento “${memory.result}”."
            "bell" -> "Às 03:33, o sino chamou os sonâmbulos."
            "start" -> "O grupo aceitou a tarefa “${state.errand()?.name}”."
            "expired" -> "O prazo para “${state.errand()?.name}” terminou."
            "done" -> "O grupo concluiu “${state.errand()?.name}”."
            else -> null
        }
        MemoryKind.RELIC -> {
            val piece = relics[id] ?: return null
            val who = state.characters.firstOrNull { it.id == memory.actor }?.name ?: "O grupo"
            "$who ${if (piece.brooch) "comprou" else "descobriu"} ${piece.name} · ${piece.family.name}."
        }
        MemoryKind.ALLY -> {
            val name = npcs.firstOrNull { it.id == id }?.name ?: return null
            val who = state.characters.firstOrNull { it.id == memory.actor }?.name ?: "O grupo"
            when (memory.result) {
                "join" -> "$who convidou $name para a jornada."
                "warning" -> "$name discordou de uma decisão do grupo."
                "left" -> "$name decidiu abandonar a jornada."
                "dismiss" -> "O grupo se despediu de $name."
                else -> null
            }
        }
        MemoryKind.ROAD -> state.describeRoad(memory)
        MemoryKind.ARRIVAL -> scene?.let { "O grupo chegou a “${it.title}”." }
        MemoryKind.MILESTONE -> milestones.firstOrNull { it.id == id && id in state.milestones }?.resumo
        MemoryKind.CLUE -> clues.firstOrNull { it.id == id && id in state.clues }?.let { "Vocês descobriram a pista “${it.nome}”." }
        MemoryKind.DECISION -> {
            val choice = scene?.choices?.firstOrNull { it.id == id } ?: return null
            val who = state.characters.firstOrNull { it.id == memory.actor }?.name ?: "O grupo"
            val result = when (memory.result) {
                "ok" -> " O teste teve sucesso."
                "fail" -> " O teste falhou."
                else -> ""
            }
            "$who escolheu “${choice.label}”.$result"
        }
        MemoryKind.RELATION -> {
            val name = factions.firstOrNull { it.id == id }?.nome ?: npcs.firstOrNull { it.id == id }?.name ?: return null
            when (memory.result) {
                "+" -> "A relação com $name melhorou."
                "-" -> "A relação com $name piorou."
                else -> "A relação com $name era ${if (memory.result == "friendly") "amistosa" else "hostil"}."
            }
        }
        MemoryKind.QUEST -> {
            val quest = quests.firstOrNull { it.id == id && id in state.quests } ?: return null
            when (memory.result) {
                QuestStatus.CONCLUIDA.name -> "O grupo concluiu “${quest.nome}”."
                QuestStatus.FALHOU.name -> "A missão “${quest.nome}” fracassou."
                else -> "O grupo iniciou “${quest.nome}”."
            }
        }
        MemoryKind.BATTLE -> {
            val battle = encounters.firstOrNull { it.id == id } ?: return null
            val outcome = CombatOutcome.entries.firstOrNull { it.name == memory.result } ?: return null
            "Em “${battle.title}”, o desfecho foi ${outcome.nome.lowercase()}."
        }
        MemoryKind.ENDING -> endings.firstOrNull { it.id == id && state.endingId == id }?.let { "A jornada terminou em “${it.title}”." }
    }
}

/** A save without the new field may have lost the order of older events. */
internal fun CampaignContent.restoreChronicle(state: CampaignState) {
    if (state.chronicle.isNotEmpty()) return
    fun recover(kind: MemoryKind, id: String, scene: String = "", result: String = "") {
        state.chronicle.add(Memory(kind, id, scene, 0, result, recovered = true))
    }
    for (id in state.sceneVisits.keys) if (hasScene(id) && state.sceneVisits.getValue(id) > 0)
        recover(MemoryKind.ARRIVAL, id, id)
    for (id in state.milestones) recover(MemoryKind.MILESTONE, id)
    for (id in state.clues) recover(MemoryKind.CLUE, id, clueOrigin(state, id)?.id.orEmpty())
    for ((id, quest) in state.quests) recover(MemoryKind.QUEST, id, result = quest.status.name)
    for ((id, score) in state.relations) if (score != 0)
        recover(MemoryKind.RELATION, id, result = if (score > 0) "friendly" else "hostile")
    for (key in state.usedChoices.distinct()) {
        val scene = scenes.firstOrNull { it.id == key.substringBefore('/') } ?: continue
        val choice = scene.choices.firstOrNull { it.id == key.substringAfter('/') } ?: continue
        if (choice.kind == ChoiceKind.DECIDIR) recover(MemoryKind.DECISION, choice.id, scene.id)
    }
    state.endingId?.let { recover(MemoryKind.ENDING, it, it) }
}

internal fun CampaignContent.returnMemory(state: CampaignState): String? {
    val visits = state.sceneVisits[state.sceneId] ?: 0
    if (visits < 2 || state.reentry || state.phase != Phase.CENA || state.prologuePending) return null
    return state.chronicle.asReversed().firstNotNullOfOrNull { memory ->
        if (memory.scene == state.sceneId && memory.visit < visits &&
            memory.kind in setOf(MemoryKind.CLUE, MemoryKind.MILESTONE, MemoryKind.BATTLE, MemoryKind.ROAD, MemoryKind.DECISION))
            describeMemory(state, memory) else null
    }
}

internal fun CampaignContent.memoryContext(state: CampaignState): String {
    val location = scene(state.sceneId).location
    val latest = state.chronicle.asReversed().filter { it.kind != MemoryKind.ARRIVAL }
        .distinctBy { Triple(it.kind, it.subject, if (it.kind == MemoryKind.DECISION) it.scene else "") }
    val relevant = latest.sortedByDescending {
        when {
            it.scene == state.sceneId -> 3
            hasScene(it.scene) && scene(it.scene).location == location -> 2
            it.kind == MemoryKind.DECISION || it.kind == MemoryKind.BATTLE || it.kind == MemoryKind.ROAD -> 1
            else -> 0
        }
    }
    return relevant.asSequence().mapNotNull { memory ->
        val fact = describeMemory(state, memory) ?: return@mapNotNull null
        val place = if (hasScene(memory.scene)) " [${scene(memory.scene).title}]" else ""
        "-$place $fact".replace('\n', ' ').take(160)
    }.distinct().take(4).joinToString("\n")
}
