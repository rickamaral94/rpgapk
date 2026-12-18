package cronicas.engine

/*
 * Estrutura de dados da aventura. O conteúdo é escrito em Campaign*.kt e validado por testes
 * (todas as cenas alcançáveis, todas as referências existentes, nenhum beco sem saída).
 */

sealed class Cond {
    abstract fun eval(s: CampaignState): Boolean
    abstract fun describe(c: CampaignContent): String

    data class Flag(val name: String, val min: Int = 1) : Cond() {
        override fun eval(s: CampaignState) = s.flag(name) >= min
        override fun describe(c: CampaignContent) = c.flagNames[name] ?: name
    }
    data class NoFlag(val name: String) : Cond() {
        override fun eval(s: CampaignState) = s.flag(name) <= 0
        override fun describe(c: CampaignContent) = "não: ${c.flagNames[name] ?: name}"
    }
    data class Clue(val id: String) : Cond() {
        override fun eval(s: CampaignState) = id in s.clues
        override fun describe(c: CampaignContent) = "pista \"${c.clue(id).nome}\""
    }
    data class Item(val id: String) : Cond() {
        override fun eval(s: CampaignState) = s.characters.any { ch -> ch.itemCount(id) > 0 }
        override fun describe(c: CampaignContent) = "item \"${Rules.item(id).nome}\""
    }
    /** O grupo inteiro carrega menos de [max] unidades do item (estoque de loja: não acumular sem limite). */
    data class ItemLessThan(val id: String, val max: Int) : Cond() {
        override fun eval(s: CampaignState) = s.characters.sumOf { it.itemCount(id) } < max
        override fun describe(c: CampaignContent) = "carregar menos de $max \"${Rules.item(id).nome}\""
    }
    data class Relation(val id: String, val min: Int) : Cond() {
        override fun eval(s: CampaignState) = s.relation(id) >= min
        override fun describe(c: CampaignContent) = "relação com ${c.factionName(id)} pelo menos ${Text.signed(min)}"
    }
    data class RelationBelow(val id: String, val max: Int) : Cond() {
        override fun eval(s: CampaignState) = s.relation(id) < max
        override fun describe(c: CampaignContent) = "relação com ${c.factionName(id)} abaixo de ${Text.signed(max)}"
    }
    data class Origin(val id: String) : Cond() {
        override fun eval(s: CampaignState) = s.characters.any { it.origin == id && !it.isDown }
        override fun describe(c: CampaignContent) = "alguém com a origem ${Rules.origin(id).nome}"
    }
    data class Clazz(val id: String) : Cond() {
        override fun eval(s: CampaignState) = s.characters.any { it.clazz == id && !it.isDown }
        override fun describe(c: CampaignContent) = "alguém da classe ${Rules.clazz(id).nome}"
    }
    data class Visited(val sceneId: String) : Cond() {
        override fun eval(s: CampaignState) = (s.sceneVisits[sceneId] ?: 0) > 0
        override fun describe(c: CampaignContent) = "ter passado por ${c.scene(sceneId).title}"
    }
    data class NotVisited(val sceneId: String) : Cond() {
        override fun eval(s: CampaignState) = (s.sceneVisits[sceneId] ?: 0) == 0
        override fun describe(c: CampaignContent) = "ainda não ter ido a ${c.scene(sceneId).title}"
    }
    /** O grupo está agora nesta cena (para falas que dependem de onde a conversa acontece). */
    data class Here(val sceneId: String) : Cond() {
        override fun eval(s: CampaignState) = s.sceneId == sceneId
        override fun describe(c: CampaignContent) = "estar em ${c.scene(sceneId).title}"
    }
    /** O grupo já fez esta pergunta a este personagem (para não repetir a mesma conversa numa escolha). */
    data class Asked(val npcId: String, val topicId: String) : Cond() {
        override fun eval(s: CampaignState) = "$npcId/$topicId" in s.askedTopics
        override fun describe(c: CampaignContent) = "já ter conversado com ${c.npc(npcId).name} sobre isso"
    }
    /** A campanha terminou num destes finais (para epílogos que só cabem em certos desfechos). */
    data class Ending(val ids: List<String>) : Cond() {
        override fun eval(s: CampaignState) = s.endingId in ids
        override fun describe(c: CampaignContent) = "terminar em ${ids.joinToString(" ou ") { id -> c.endings.firstOrNull { it.id == id }?.title ?: id }}"
    }
    data class Used(val sceneId: String, val choiceId: String) : Cond() {
        override fun eval(s: CampaignState) = "$sceneId/$choiceId" in s.usedChoices
        override fun describe(c: CampaignContent) = "ter feito outra ação antes"
    }
    data class All(val items: List<Cond>) : Cond() {
        override fun eval(s: CampaignState) = items.all { it.eval(s) }
        override fun describe(c: CampaignContent) = items.joinToString(" e ") { it.describe(c) }
    }
    data class AnyOf(val items: List<Cond>) : Cond() {
        override fun eval(s: CampaignState) = items.any { it.eval(s) }
        override fun describe(c: CampaignContent) = items.joinToString(" ou ") { it.describe(c) }
    }
    data class Not(val inner: Cond) : Cond() {
        override fun eval(s: CampaignState) = !inner.eval(s)
        override fun describe(c: CampaignContent) = "não (${inner.describe(c)})"
    }
    data class CountAtLeast(val n: Int, val items: List<Cond>) : Cond() {
        override fun eval(s: CampaignState) = items.count { it.eval(s) } >= n
        override fun describe(c: CampaignContent) = "pelo menos $n entre: " + items.joinToString(", ") { it.describe(c) }
    }
    /** Alguém do grupo (de pé ou não) com Lucidez até [max]. Abre caminhos que só quem delira enxerga. */
    data class LucidezAtMost(val max: Int) : Cond() {
        override fun eval(s: CampaignState) = s.characters.any { it.maxLucidez > 0 && it.lucidez <= max }
        override fun describe(c: CampaignContent) = "alguém com Lucidez $max ou menos"
    }
    /** Todo o grupo com Lucidez de pelo menos [min]. */
    data class LucidezAtLeast(val min: Int) : Cond() {
        override fun eval(s: CampaignState) = s.characters.all { it.maxLucidez == 0 || it.lucidez >= min }
        override fun describe(c: CampaignContent) = "todo o grupo com Lucidez $min ou mais"
    }
    /** Relógio de pressão já avançou pelo menos [min] (o antagonista já agiu). */
    data class PressureAtLeast(val clockId: String, val min: Int) : Cond() {
        override fun eval(s: CampaignState) = s.pressureOf(clockId) >= min
        override fun describe(c: CampaignContent) = "o prazo já avançou $min"
    }
    /** Relógio de pressão ainda não chegou a [max]: ainda dá tempo. */
    data class PressureBelow(val clockId: String, val max: Int) : Cond() {
        override fun eval(s: CampaignState) = s.pressureOf(clockId) < max
        override fun describe(c: CampaignContent) = "ainda haver tempo"
    }
    object Always : Cond() {
        override fun eval(s: CampaignState) = true
        override fun describe(c: CampaignContent) = "sempre"
    }
}

fun all(vararg c: Cond) = Cond.All(c.toList())
fun any(vararg c: Cond) = Cond.AnyOf(c.toList())
fun flag(n: String, min: Int = 1) = Cond.Flag(n, min)
fun noFlag(n: String) = Cond.NoFlag(n)
fun clue(id: String) = Cond.Clue(id)
fun item(id: String) = Cond.Item(id)
fun rel(id: String, min: Int) = Cond.Relation(id, min)
fun not(c: Cond) = Cond.Not(c)

enum class Alvo { ATIVO, TODOS }

sealed class Effect {
    data class AddClue(val id: String) : Effect()
    data class SetFlag(val name: String, val value: Int = 1) : Effect()
    data class Relation(val id: String, val delta: Int) : Effect()
    data class Xp(val amount: Int) : Effect()
    /** [repeatable]: compra de loja — aplica toda vez, fora do livro-razão de recompensas únicas. */
    data class GiveItem(val id: String, val qty: Int = 1, val repeatable: Boolean = false) : Effect()
    data class TakeItem(val id: String, val qty: Int = 1) : Effect()
    data class Gold(val amount: Int, val repeatable: Boolean = false) : Effect()
    data class Damage(val dice: String, val target: Alvo = Alvo.ATIVO) : Effect()
    data class Heal(val dice: String, val target: Alvo = Alvo.TODOS) : Effect()
    data class AddCondition(val condition: Condition, val target: Alvo = Alvo.ATIVO) : Effect()
    data class Quest(val id: String, val status: QuestStatus = QuestStatus.ATIVA, val stage: Int = 0) : Effect()
    data class Reveal(val locationId: String) : Effect()
    data class Milestone(val id: String) : Effect()
    data class Rest(val long: Boolean) : Effect()
    data class Meet(val npcId: String) : Effect()
    /**
     * Horror: cada alvo rola d20 + Intuição contra [dc] (o motor rola, à vista de todos) e perde [onSuccess] ou [onFail]
     * de Lucidez. Acontece uma vez só por origem: rever a mesma coisa não assusta de novo.
     */
    data class Horror(val dc: Int, val onSuccess: String, val onFail: String, val target: Alvo = Alvo.TODOS, val what: String = "") : Effect()
    /** Ganha (ou perde, se [loss]) Lucidez direto, sem teste. Uma vez por origem. */
    data class Lucidez(val dice: String, val loss: Boolean = false, val target: Alvo = Alvo.TODOS) : Effect()
    /**
     * Avança um relógio de pressão (ação demorada). Uma vez por origem, pelo livro-razão:
     * repetir a mesma cena não faz o antagonista agir duas vezes.
     */
    data class Pressure(val clockId: String, val amount: Int = 1) : Effect()
    /** Efeito aplicado apenas se a condição for verdadeira no momento. */
    data class If(val cond: Cond, val then: List<Effect>, val otherwise: List<Effect> = emptyList()) : Effect()
}

enum class ChoiceKind(val nome: String) {
    INVESTIGAR("Investigar"), CONVERSAR("Conversar"), LUTAR("Lutar"), MOVER("Ir para"), FURTIVO("Furtividade"),
    DESCANSAR("Descansar"), DECIDIR("Decidir"), ARRISCAR("Arriscar")
}

data class Check(
    val skill: Skill?,
    val attr: Attr = skill?.attr ?: Attr.INU,
    val dc: Int,
    val hidden: Boolean = false,
    val advantageIf: Cond? = null,
    val advantageWhy: String = "",
) {
    /**
     * Motivo da vantagem para mostrar ao jogador. Quando a condição é "qualquer um de" e o motivo traz uma alternativa
     * por condição, separadas por " / ", mostra só as que valem agora (nada de "Ilda / Rosa confirmam").
     */
    fun whyFor(s: CampaignState): String {
        val c = advantageIf
        val parts = advantageWhy.split(" / ").map { it.trim() }
        if (c is Cond.AnyOf && parts.size == c.items.size && parts.size > 1) {
            val held = c.items.indices.filter { c.items[it].eval(s) }.map { parts[it] }
            if (held.isNotEmpty()) return held.joinToString("; ")
        }
        return advantageWhy
    }
}

data class Outcome(
    val text: String, val effects: List<Effect> = emptyList(), val next: String? = null, val combat: String? = null,
    /** Frases acrescentadas ao texto quando a condição vale no momento do resultado (antes dos efeitos). */
    val variants: List<Pair<Cond, String>> = emptyList(),
) {
    fun textFor(s: CampaignState): String {
        val extra = variants.filter { it.first.eval(s) }.map { it.second }
        return (listOf(text) + extra).filter { it.isNotBlank() }.joinToString("\n\n")
    }
}

data class Choice(
    val id: String,
    val label: String,
    val kind: ChoiceKind,
    val hint: String = "",
    val requires: Cond? = null,
    val showLocked: Boolean = false,
    val check: Check? = null,
    val combat: String? = null,
    val success: Outcome,
    val failure: Outcome? = null,
    val once: Boolean = true,
    val keywords: List<String> = emptyList(),
    val partialPayment: Boolean = false,
)

/** O que uma ação livre (fora das opções) pode render nesta cena. A IA nunca inventa recompensas além disso. */
data class Improv(
    val successEffects: List<Effect> = emptyList(),
    val failureEffects: List<Effect> = emptyList(),
    val note: String = "",
)

data class Scene(
    val id: String,
    val act: Int,
    val title: String,
    val location: String,
    val image: String,
    val narration: String,
    val variants: List<Pair<Cond, String>> = emptyList(),
    val aiBrief: String,
    val npcs: List<String> = emptyList(),
    val onEnter: List<Effect> = emptyList(),
    val choices: List<Choice>,
    val improv: Improv = Improv(),
    val ending: Boolean = false,
    /** Texto curto para quando o grupo VOLTA a esta cena (em vez de repetir a descrição inteira). */
    val revisit: String = "",
    /** Descrições que SUBSTITUEM a principal quando a condição vale (a primeira que valer), p. ex. o lugar depois de esvaziado. */
    val instead: List<Pair<Cond, String>> = emptyList(),
)

data class Spawn(val enemyId: String, val minParty: Int = 1)

data class EnemySpecial(
    val nome: String,
    val everyRounds: Int,
    val condition: Condition? = null,
    val conditionRounds: Int = 1,
    val save: Attr = Attr.VIG,
    val dc: Int = 12,
    val areaDamage: String = "",
    val description: String,
    /** Terror: quem falhar no teste também perde esta quantidade de Lucidez. */
    val lucidezLoss: String = "",
)

data class EnemyDef(
    val id: String,
    val name: String,
    val description: String,
    val hp: Int,
    val defense: Int,
    val attackBonus: Int,
    val damage: String,
    val ranged: Boolean,
    val initiative: Int,
    val xp: Int,
    val image: String,
    val morale: Boolean = true,
    val special: EnemySpecial? = null,
    val saves: Map<Attr, Int> = emptyMap(),
    /** Retrato fora do combate (diário). Vazio: usa a imagem de combate. */
    val portrait: String = "",
) {
    val journalImage: String get() = portrait.ifBlank { image }
}

data class Negotiation(val skills: List<Skill>, val dc: Int, val pitch: String, val requires: Cond? = null)

data class Encounter(
    val id: String,
    val title: String,
    val image: String,
    val intro: String,
    val terrain: String,
    val spawns: List<Spawn>,
    val enemiesStartNear: Boolean = false,
    val negotiation: Negotiation? = null,
    val fleeDc: Int = 12,
    val canFlee: Boolean = true,
    val canSurrender: Boolean = true,
    val outcomes: Map<CombatOutcome, Outcome>,
    val aiBrief: String,
)

data class Topic(
    val id: String,
    val question: String,
    val answer: String,
    val requires: Cond? = null,
    val clue: String? = null,
    val relationDelta: Int = 0,
    val effects: List<Effect> = emptyList(),
)

data class Npc(
    val id: String,
    val name: String,
    val role: String,
    val description: String,
    val motivation: String,
    val portrait: String,
    val faction: String? = null,
    val persona: String,
    val topics: List<Topic>,
    /** Quando o personagem aparece nas cenas em que está listado (null = sempre). */
    val presentIf: Cond? = null,
    /** Gênero da voz do personagem; por padrão, o do registro [NpcVoices] para este id. */
    val voice: VoiceGender = NpcVoices.byId[id] ?: VoiceGender.NEUTRO,
)

/**
 * Gênero da voz de cada NPC, pelo id, lido do conteúdo (nome, papel, descrição e pronomes).
 * Os ids se repetem entre capítulos sempre para o mesmo personagem e o mesmo gênero.
 * NPC novo sem entrada aqui fala com a voz neutra de personagem até ser registrado.
 */
object NpcVoices {
    val byId: Map<String, VoiceGender> = mapOf(
        // A Luz de Brisaleira e Brisaleira II
        "benedita" to VoiceGender.FEMININO, "rosa" to VoiceGender.FEMININO,
        "salua" to VoiceGender.FEMININO, "ilda" to VoiceGender.FEMININO,
        "aina" to VoiceGender.FEMININO, "otilia" to VoiceGender.FEMININO,
        "joca" to VoiceGender.MASCULINO, "tome" to VoiceGender.MASCULINO,
        "nilo" to VoiceGender.MASCULINO, "quina" to VoiceGender.MASCULINO,
        "taren" to VoiceGender.MASCULINO, "anselmo" to VoiceGender.MASCULINO, "estivador_docas" to VoiceGender.MASCULINO,
        // A Coroa de Brasa (Ugra: "Ela bate no peito"; Vharzul: "ele sempre a quis")
        "berta" to VoiceGender.FEMININO, "isolda" to VoiceGender.FEMININO,
        "brunilda" to VoiceGender.FEMININO, "ugra" to VoiceGender.FEMININO,
        "bento" to VoiceGender.MASCULINO, "hugo" to VoiceGender.MASCULINO,
        "gorgolho" to VoiceGender.MASCULINO, "rodrigo" to VoiceGender.MASCULINO,
        "aldemar" to VoiceGender.MASCULINO, "morvan" to VoiceGender.MASCULINO,
        "vharzul" to VoiceGender.MASCULINO,
        // O Que Sonha Sob o Sal
        "iracema" to VoiceGender.FEMININO, "celeste" to VoiceGender.FEMININO,
        "elias" to VoiceGender.MASCULINO, "arrais" to VoiceGender.MASCULINO,
        "ferraz" to VoiceGender.MASCULINO, "lucio" to VoiceGender.MASCULINO,
    )
}

data class ClueDef(val id: String, val nome: String, val texto: String)
data class QuestDef(val id: String, val nome: String, val etapas: List<String>)
data class LocationDef(val id: String, val nome: String, val x: Float, val y: Float, val descricao: String, val links: List<String> = emptyList())
data class Faction(val id: String, val nome: String, val descricao: String)
data class MilestoneDef(val id: String, val resumo: String)
/**
 * Uma parte do prefácio, lido antes da primeira cena para situar o grupo: o mundo, o que aconteceu, quem são,
 * onde estão. Com [party], o motor acrescenta os nomes de quem está na mesa.
 */
data class PrologueSection(val heading: String, val text: String, val party: Boolean = false, val cond: Cond? = null)

data class EndingDef(val id: String, val title: String, val image: String, val text: String)

/**
 * Um final do capítulo anterior, do ponto de vista do capítulo de continuação. Serve para começar o capítulo
 * sem um save do anterior: o grupo escolhe "como terminou a história" e o motor grava as marcas [flags]
 * (com o prefixo "antes_") e as relações [relations] que esse final costuma deixar.
 */
data class PriorEnding(
    val id: String,
    val title: String,
    val summary: String,
    val flags: List<String> = emptyList(),
    val relations: Map<String, Int> = emptyMap(),
)
data class EpilogueFragment(val cond: Cond, val text: String)
/** Personagem pronto para quem quer começar rápido. */
data class ClassPortraits(val female: String, val male: String)

data class Pregen(val name: String, val clazz: String, val origin: String, val portrait: String)

class CampaignContent(
    val id: String,
    val version: Int,
    val title: String,
    val synopsis: String,
    val worldBrief: String,
    val startScene: String,
    val scenes: List<Scene>,
    val encounters: List<Encounter>,
    val enemies: List<EnemyDef>,
    val npcs: List<Npc>,
    val clues: List<ClueDef>,
    val quests: List<QuestDef>,
    val locations: List<LocationDef>,
    val factions: List<Faction>,
    val milestones: List<MilestoneDef>,
    val endings: List<EndingDef>,
    val epilogue: List<EpilogueFragment>,
    val flagNames: Map<String, String>,
    val actTitles: Map<Int, String>,
    /** Título da lista de heróis no epílogo (ex.: "Heróis de Brisaleira"). */
    val heroesLabel: String = "Heróis",
    /** Frase curta para o cartão da aventura. */
    val tagline: String = "",
    /** Imagem de capa (tela inicial e escolha de aventura) e imagem de fundo do mapa. */
    val coverImage: String = "",
    val mapImage: String = "mapa_base",
    /** Classes, origens e retratos oferecidos na criação de personagem desta aventura. */
    val classIds: List<String> = Rules.classes.keys.toList(),
    /** Prefácio da jornada. Vazio: a campanha começa direto na primeira cena. */
    val prologue: List<PrologueSection> = emptyList(),
    /** Palavras de época explicadas durante o jogo (texto sublinhado e aba Glossário do diário). */
    val glossary: List<GlossaryTerm> = emptyList(),
    val originIds: List<String> = Rules.origins.keys.toList(),
    val portraits: List<Pair<String, String>> = emptyList(),
    val classPortraits: Map<String, ClassPortraits> = emptyMap(),
    val pregens: List<Pregen> = emptyList(),
    /** Termos que a IA não pode citar enquanto a pista correspondente não foi descoberta. */
    val secretTerms: Map<String, List<String>> = emptyMap(),
    /** Nome da moeda no plural, por extenso (ex.: "moedas de sal"). */
    val currency: String = "moedas",
    /** Trilha de música por local, com exceções por cena e por encontro (ex.: chefes). Nomes de assets/audio/musica. */
    val locationMusic: Map<String, String> = emptyMap(),
    val sceneMusic: Map<String, String> = emptyMap(),
    val encounterMusic: Map<String, String> = emptyMap(),
    /** Usa a mecânica de Lucidez (terror). */
    val lucidez: Boolean = false,
    /** Clima visual e sonoro da aventura: "aventura" ou "terror" (tema escuro, voz grave, sussurros). */
    val mood: String = "aventura",
    /** Trilhas padrão: do final, do combate comum e de quando nenhum local define outra. */
    val finalTrack: String = "final",
    val combatTrack: String = "combate",
    val defaultTrack: String = "vila",
    /** Efeito sonoro tocado ao entrar numa cena (sino, rangido, grito ao longe...). Nomes de assets/audio/sfx. */
    val sceneSfx: Map<String, String> = emptyMap(),
    /**
     * Sons de ambiente que o app toca baixinho, de um lado ou de outro, de tempos em tempos (sem hora certa) enquanto
     * o grupo está numa cena: respiração, passos, rangidos. Nomes de assets/audio/sfx. Não mudam nada no jogo.
     */
    val ambientSfx: List<String> = emptyList(),
    /** Alucinações (com {nome}) que quem está abalado ou delirante percebe ao entrar numa cena. */
    val hallucinations: List<String> = emptyList(),
    /**
     * Capítulo de continuação: id da aventura que este capítulo continua (null = aventura independente).
     * Os heróis de uma campanha terminada daquela aventura podem seguir para esta, com nível, itens e relações.
     */
    val continues: String? = null,
    /** Número do capítulo, para os cartões ("Capítulo 2"). */
    val chapter: Int = 1,
    /** Nível máximo nesta aventura. */
    val maxLevel: Int = Rules.MAX_LEVEL,
    /** XP de quem começa este capítulo sem vir do anterior (ficha nova ou recém-chegado à mesa). */
    val startingXp: Int = 0,
    /** Finais possíveis do capítulo anterior, para quem começa sem o save dele. O primeiro é o padrão. */
    val priorEndings: List<PriorEnding> = emptyList(),
    val sceneAmbience: Map<String, List<String>> = emptyMap(),
    val roundImages: Map<String, String> = emptyMap(),
    val clueImages: Map<String, String> = emptyMap(),
    val sceneVariants: List<SceneArt> = emptyList(),
    /** Relógios de pressão da aventura (vazio = sem relógio, como nas jornadas ainda não revisitadas). */
    val pressureClocks: List<PressureClockDef> = emptyList(),
) {
    /** Qual trilha toca agora: final, combate (ou a do chefe), a da cena ou a do local. */
    fun musicFor(s: CampaignState): String = when {
        s.phase == Phase.FIM || hasScene(s.sceneId) && scene(s.sceneId).ending -> finalTrack
        s.combat != null && s.combat!!.outcome == null -> encounterMusic[s.combat!!.encounterId] ?: combatTrack
        else -> sceneMusic[s.sceneId] ?: hasScene(s.sceneId).let { if (it) locationMusic[scene(s.sceneId).location] else null } ?: defaultTrack
    }

    init {
        require(classIds.all { it in Rules.classes }) { "Classe inexistente em $id" }
        require(originIds.all { it in Rules.origins }) { "Origem inexistente em $id" }
        require(maxLevel in 1..Rules.LEVEL_CAP) { "Nível máximo inválido em $id" }
        require(continues == null || priorEndings.isNotEmpty()) { "Capítulo de continuação sem finais anteriores em $id" }
    }
    val classes: List<ClassDef> get() = classIds.map { Rules.clazz(it) }
    val origins: List<OriginDef> get() = originIds.map { Rules.origin(it) }
    private val sceneMap = scenes.associateBy { it.id }
    private val encMap = encounters.associateBy { it.id }
    private val enemyMap = enemies.associateBy { it.id }
    private val npcMap = npcs.associateBy { it.id }
    private val clueMap = clues.associateBy { it.id }
    fun scene(id: String) = sceneMap[id] ?: error("Cena desconhecida: $id")
    fun encounter(id: String) = encMap[id] ?: error("Encontro desconhecido: $id")
    fun enemy(id: String) = enemyMap[id] ?: error("Inimigo desconhecido: $id")
    fun npc(id: String) = npcMap[id] ?: error("NPC desconhecido: $id")
    fun clue(id: String) = clueMap[id] ?: error("Pista desconhecida: $id")
    fun quest(id: String) = quests.first { it.id == id }
    fun location(id: String) = locations.first { it.id == id }
    fun ending(id: String) = endings.first { it.id == id }
    fun milestone(id: String) = milestones.first { it.id == id }
    fun factionName(id: String) = factions.firstOrNull { it.id == id }?.nome ?: npcs.firstOrNull { it.id == id }?.name ?: id
    fun hasScene(id: String) = id in sceneMap
}
