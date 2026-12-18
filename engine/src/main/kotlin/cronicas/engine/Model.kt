package cronicas.engine

import kotlinx.serialization.Serializable

/*
 * Estado OFICIAL da campanha. Somente o motor (GameEngine/CombatEngine) altera estes objetos.
 * O mestre (IA ou guiado) apenas lê um resumo e devolve texto ou PROPOSTAS, que o motor valida.
 */

@Serializable
data class ItemStack(val itemId: String, var qty: Int = 1)

@Serializable
data class ActiveCondition(val condition: Condition, var rounds: Int = -1) // -1 = até ser removida/descanso

@Serializable
class Character(
    val id: String,
    var playerName: String,
    var name: String,
    var portrait: String,
    var origin: String,
    var clazz: String,
    val attrs: MutableMap<Attr, Int>,
    val skills: MutableList<Skill>,
    val spells: MutableList<String>,
    var level: Int = 1,
    var xp: Int = 0,
    var maxHp: Int = 1,
    var hp: Int = 1,
    val inventory: MutableList<ItemStack> = mutableListOf(),
    var weapon: String = "",
    var armor: String? = null,
    var shield: Boolean = false,
    val conditions: MutableList<ActiveCondition> = mutableListOf(),
    val resources: MutableMap<Resource, Int> = mutableMapOf(),
    var gold: Int = 0,
    var pendingAttrPoints: Int = 0,
    var notes: String = "",
    /** Terror: Lucidez atual e máxima. maxLucidez 0 = aventura sem essa mecânica. Só o motor altera. */
    var lucidez: Int = 0,
    var maxLucidez: Int = 0,
    /** Vezes em que a mente quebrou fora de combate (cada uma tira 1 de Lucidez máxima para sempre). */
    var scars: Int = 0,
    val wornRelics: MutableMap<JewelSlot, String> = mutableMapOf(),
) {
    fun has(c: Condition) = conditions.any { it.condition == c }
    fun remove(c: Condition) { conditions.removeAll { it.condition == c } }
    fun add(c: Condition, rounds: Int = -1) {
        val existing = conditions.firstOrNull { it.condition == c }
        if (existing != null) { if (rounds == -1 || (existing.rounds != -1 && rounds > existing.rounds)) existing.rounds = rounds }
        else conditions.add(ActiveCondition(c, rounds))
    }
    val isDown: Boolean get() = hp <= 0 || has(Condition.INCONSCIENTE) || has(Condition.PERDIDO)
    fun itemCount(id: String) = inventory.filter { it.itemId == id }.sumOf { it.qty }
}

@Serializable
enum class DmMode(val nome: String) { IA("Mestre IA local"), GUIADO("Mestre guiado (roteiro pronto)") }

@Serializable
enum class Phase { CENA, TESTE_PENDENTE, COMBATE, FIM }

@Serializable
/** VISAO: alucinação do roteiro que só um personagem abalado ou delirante percebe (aventura de terror). */
enum class LogKind { NARRACAO, JOGADOR, ROLAGEM, SISTEMA, NPC, COMBATE, RECOMPENSA, VISAO }

/** Quem produziu o texto — mostrado na interface para nunca confundir IA com roteiro. */
@Serializable
enum class Source(val rotulo: String) { IA("IA"), ROTEIRO("Roteiro"), MOTOR("Regras"), JOGADOR("Jogador") }

@Serializable
data class LogEntry(
    val id: Long,
    val kind: LogKind,
    val text: String,
    val source: Source,
    val speaker: String? = null,
    val sceneId: String = "",
    val manual: Boolean = false,
    val illustration: String? = null,
    val reaction: String? = null,
    val commentary: String? = null,
)

@Serializable
enum class QuestStatus(val nome: String) { ATIVA("Ativa"), CONCLUIDA("Concluída"), FALHOU("Falhou") }

@Serializable
data class QuestState(var status: QuestStatus = QuestStatus.ATIVA, var stage: Int = 0)

/** Tipo de rolagem, para a interface escolher animação e som. */
@Serializable
enum class DiceKind { TESTE, ATAQUE, MAGIA, RESISTENCIA }

/**
 * Uma rolagem de d20 já resolvida pelo motor. [rolls] são os d20 (2 com vantagem/desvantagem), [kept] o que valeu.
 * [target] é a CD ou Defesa, ou null quando é secreta. [critical] e [fumble] seguem as regras (ataques); em testes
 * comuns o 20 e o 1 naturais não mudam nada além do total.
 */
@Serializable
data class DiceEvent(
    val seq: Long,
    val who: String,
    val label: String,
    val rolls: List<Int>,
    val kept: Int,
    val total: Int,
    val target: Int?,
    val success: Boolean,
    val kind: DiceKind,
    val manual: Boolean = false,
    /** Rolado por um inimigo (ataque contra o grupo ou resistência a uma magia). */
    val byEnemy: Boolean = false,
    val critical: Boolean = false,
    val fumble: Boolean = false,
    val damage: Int? = null,
    /** Ataque à distância (arco, besta, arremesso): a interface toca o som de flecha em vez do golpe. */
    val ranged: Boolean = false,
)

@Serializable
enum class CheckOrigin { OPCAO, ACAO_LIVRE }

@Serializable
data class PendingCheck(
    val id: String,
    val origin: CheckOrigin,
    val sceneId: String,
    val choiceId: String? = null,
    val skill: Skill? = null,
    val attr: Attr,
    val dc: Int,
    val dcRevealed: Boolean,
    var characterId: String,
    val reason: String,
    val playerText: String = "",
    /** Faixa proposta pelo mestre (fixada ANTES da rolagem). */
    val tier: String = "",
)

@Serializable
data class CheckResult(
    val checkId: String,
    val characterName: String,
    val label: String,
    val rolls: List<Int>,
    val kept: Int,
    val bonus: Int,
    val bonusParts: List<String>,
    val total: Int,
    val dc: Int,
    val dcRevealed: Boolean,
    val success: Boolean,
    val manual: Boolean,
    val advantage: Boolean,
    val disadvantage: Boolean,
    val critical: Boolean = false,
    val fumble: Boolean = false,
) {
    fun explain(): String = buildString {
        append("$characterName — $label: ")
        append(if (rolls.size > 1) "d20 ${rolls.joinToString(" e ")} (${if (advantage) "vantagem" else "desvantagem"}: fica ${kept})" else "d20 = $kept")
        append(" ${Text.signed(bonus)}")
        if (bonusParts.isNotEmpty()) append(" (${bonusParts.joinToString(", ")})")
        append(" = $total")
        append(if (dcRevealed) " contra CD $dc" else " (CD secreta)")
        append(if (success) " → SUCESSO" else " → FALHA")
        if (manual) append(" [dado físico]")
    }
}

@Serializable
data class EnemyState(
    val uid: String,
    val defId: String,
    val name: String,
    var hp: Int,
    val maxHp: Int,
    var zone: Zone,
    val conditions: MutableList<ActiveCondition> = mutableListOf(),
    var fled: Boolean = false,
    var surrendered: Boolean = false,
    var cooldown: Int = 0,
) {
    val active: Boolean get() = hp > 0 && !fled && !surrendered
    fun has(c: Condition) = conditions.any { it.condition == c }
    fun remove(c: Condition) { conditions.removeAll { it.condition == c } }
    fun add(c: Condition, rounds: Int) {
        val e = conditions.firstOrNull { it.condition == c }
        if (e != null) e.rounds = maxOf(e.rounds, rounds) else conditions.add(ActiveCondition(c, rounds))
    }
}

@Serializable
data class Combatant(val id: String, val isPlayer: Boolean, val initiative: Int)

@Serializable
enum class CombatOutcome(val nome: String) { VITORIA("Vitória"), FUGA("Fuga"), NEGOCIACAO("Acordo"), RENDICAO("Rendição"), DERROTA("Derrota") }

@Serializable
class CombatState(
    val encounterId: String,
    var round: Int = 1,
    val order: MutableList<Combatant> = mutableListOf(),
    var turn: Int = 0,
    val enemies: MutableList<EnemyState> = mutableListOf(),
    val zones: MutableMap<String, Zone> = mutableMapOf(),
    var moved: Boolean = false,
    var acted: Boolean = false,
    var bonusUsed: Boolean = false,
    var sneakUsed: Boolean = false,
    var negotiationTried: Boolean = false,
    val log: MutableList<String> = mutableListOf(),
    var outcome: CombatOutcome? = null,
    var outcomeApplied: Boolean = false,
    var actionStart: Long = 0,
    var allyActed: Boolean = false,
)

@Serializable
class CampaignState(
    val id: String,
    var name: String,
    val createdAt: Long,
    var updatedAt: Long,
    val contentId: String,
    val contentVersion: Int,
    var dmPreference: DmMode = DmMode.GUIADO,
    var passDeviceScreen: Boolean = true,
    var autoRotate: Boolean = true,
    val characters: MutableList<Character> = mutableListOf(),
    var activeIndex: Int = 0,
    var sceneId: String = "",
    var companionBond: CompanionBond? = null,
    var companionLeft: Boolean = false,
    var storyMinutes: Int? = null,
    var tideAt: Int? = null,
    var errandDue: Int? = null,
    var errandResult: String? = null,
    var pendingRoad: String? = null,
    var phase: Phase = Phase.CENA,
    var pendingCheck: PendingCheck? = null,
    var lastCheck: CheckResult? = null,
    var combat: CombatState? = null,
    val flags: MutableMap<String, Int> = mutableMapOf(),
    val clues: MutableList<String> = mutableListOf(),
    val quests: MutableMap<String, QuestState> = mutableMapOf(),
    val politics: Politics = Politics(),
    val relations: MutableMap<String, Int> = mutableMapOf(),
    val metNpcs: MutableList<String> = mutableListOf(),
    val npcMemories: MutableList<NpcMemory> = mutableListOf(),
    val milestones: MutableList<String> = mutableListOf(),
    val discovered: MutableList<String> = mutableListOf(),
    val usedChoices: MutableList<String> = mutableListOf(),
    val rewardLedger: MutableList<String> = mutableListOf(),
    val chronicle: MutableList<Memory> = mutableListOf(),
    val log: MutableList<LogEntry> = mutableListOf(),
    var logSeq: Long = 0,
    var endingId: String? = null,
    var decisions: Int = 0,
    var sceneVisits: MutableMap<String, Int> = mutableMapOf(),
    /** Ações livres já resolvidas — impede aplicar a mesma proposta duas vezes. */
    val resolvedActions: MutableList<String> = mutableListOf(),
    /** Perguntas já feitas aos personagens ("npc/assunto"), para o texto não repetir o que já foi dito. */
    val askedTopics: MutableList<String> = mutableListOf(),
    /** Tipos de adversário já enfrentados (ids de EnemyDef), em ordem, para o diário. */
    val facedEnemies: MutableList<String> = mutableListOf(),
    /** A cena foi reaberta sem o grupo sair dela (por exemplo, depois de uma luta ali mesmo). */
    var reentry: Boolean = false,
    /** O prefácio foi lido e a primeira cena ainda não começou (o grupo precisa tocar em "Começar a jornada"). */
    var prologuePending: Boolean = false,
    /** Últimas rolagens de d20 já decididas pelo motor, para a interface animar o dado e tocar sons. Só leitura para a tela. */
    val diceFeed: MutableList<DiceEvent> = mutableListOf(),
    var diceSeq: Long = 0,
    /** Capítulo anterior: id da campanha de onde estes heróis vieram (null = começou neste capítulo). */
    var prequelId: String? = null,
    /** Capítulo seguinte: id da campanha que continuou esta história. Uma campanha só continua uma vez. */
    var sequelId: String? = null,
    /** Como terminou o capítulo anterior (id do final), venha ele de um save ou da escolha do grupo. */
    var priorEndingId: String? = null,
    /** Relógios de pressão por id (2.1.0). Save antigo sem o campo carrega com o mapa vazio. */
    val pressure: MutableMap<String, Int> = mutableMapOf(),
) {
    /** Registra uma rolagem JÁ resolvida (o valor nunca vem da interface). Guarda só as últimas. */
    fun recordDice(e: (Long) -> DiceEvent) {
        diceSeq++
        diceFeed.add(e(diceSeq))
        while (diceFeed.size > 16) diceFeed.removeAt(0)
    }

    val activeCharacter: Character get() = characters[activeIndex.coerceIn(0, characters.lastIndex)]
    fun flag(name: String) = flags[name] ?: 0
    fun relation(id: String) = relations[id] ?: 0
    fun char(id: String) = characters.first { it.id == id }
}
