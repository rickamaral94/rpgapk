package cronicas.engine

import java.util.UUID

/** Eventos produzidos pelo motor, para a interface e para o mestre narrar. */
sealed class GameEvent {
    data class SceneEntered(val sceneId: String, val firstVisit: Boolean) : GameEvent()
    /** Fatos oficiais de um resultado (texto do roteiro), que o mestre pode narrar com suas palavras. */
    data class OutcomeFacts(val actionLabel: String, val success: Boolean?, val text: String, val freeAction: Boolean = false, val playerText: String = "", val illustration: String? = null) : GameEvent()
    data class CheckRequested(val check: PendingCheck) : GameEvent()
    data class Rolled(val result: CheckResult) : GameEvent()
    data class Reward(val text: String) : GameEvent()
    data class LevelUp(val report: LevelUpReport) : GameEvent()
    data class CombatStarted(val encounterId: String) : GameEvent()
    data class CombatLine(val text: String) : GameEvent()
    data class CombatEnded(val outcome: CombatOutcome) : GameEvent()
    data class NpcAnswer(val npcId: String, val topicId: String, val text: String) : GameEvent()
    data class Info(val text: String) : GameEvent()
    data class Ending(val endingId: String) : GameEvent()
    /** Terror: a Lucidez de alguém mudou (a interface toca sussurros, batimentos, vibra). */
    /** Alucinação do roteiro para quem está abalado ou delirante; a sessão a registra depois da narração da cena. */
    data class Vision(val characterName: String, val text: String) : GameEvent()
    data class LucidezChanged(val characterName: String, val delta: Int, val value: Int, val max: Int) : GameEvent()
}

class RuleViolation(msg: String) : Exception(msg)

data class ChoiceView(val choice: Choice, val available: Boolean, val lockedReason: String?, val checkText: String?)

/** Fonte de d20: usa primeiro os valores de dado físico informados, depois o gerador. */
class D20Source(private val rng: Rng, manual: List<Int>?) {
    private val queue = ArrayDeque(manual ?: emptyList())
    fun next(): Pair<Int, Boolean> {
        if (queue.isNotEmpty()) {
            val v = queue.removeFirst()
            if (v !in 1..20) throw RuleViolation("O valor do dado físico deve ser de 1 a 20 (recebido: $v).")
            return v to true
        }
        return rng.roll(20) to false
    }
}

/** Quem "fala" a entrada do prefácio no diário (a interface mostra essa entrada como um cartão próprio). */
const val PROLOGUE_SPEAKER = "Prefácio"

class GameEngine(val content: CampaignContent, val rng: Rng = DefaultRng()) {
    val combat = CombatEngine(this)

    // ------------------------------------------------------------------ criação
    /**
     * Nova campanha. Num capítulo de continuação começado sem o save do anterior, [priorEnding] diz como terminou
     * o capítulo anterior (um dos [CampaignContent.priorEndings]; o primeiro, se vier nulo) e as fichas novas
     * recebem [CampaignContent.startingXp].
     */
    fun newCampaign(
        name: String, characters: List<Character>, dm: DmMode, now: Long = System.currentTimeMillis(),
        id: String = UUID.randomUUID().toString(), priorEnding: String? = null,
    ): Pair<CampaignState, List<GameEvent>> {
        require(characters.size in 1..4) { "A mesa comporta de 1 a 4 personagens." }
        val s = CampaignState(id = id, name = name, createdAt = now, updatedAt = now, contentId = content.id, contentVersion = content.version, dmPreference = dm)
        s.characters.addAll(characters)
        if (content.lucidez) characters.forEach { Lucidity.init(it) }
        if (content.continues != null) {
            val prior = priorEnding?.let { pid -> content.priorEndings.firstOrNull { it.id == pid } ?: throw RuleViolation("Final anterior desconhecido: $pid") }
                ?: content.priorEndings.first()
            applyPriorEnding(s, prior.id, prior.flags.associateWith { 1 }, prior.relations)
            characters.forEach { raiseToXp(s, it, content.startingXp) }
        }
        s.passDeviceScreen = characters.map { it.playerName.trim().lowercase() }.distinct().size > 1
        val ev = mutableListOf<GameEvent>()
        log(s, LogKind.SISTEMA, "Campanha \"${name}\" iniciada com ${characters.joinToString { "${it.name} (${it.playerName})" }}.")
        return start(s, ev)
    }

    /**
     * Continua a história de uma campanha terminada da aventura anterior: os mesmos heróis (nível, XP, itens,
     * moedas, atributos), as relações e as marcas do capítulo anterior (com o prefixo "antes_"). Itens de missão
     * do capítulo anterior ficam guardados como marcas ("antes_item_<id>"), não na mochila. [newcomers] são
     * fichas novas que entram na mesa agora; chegam com a média de XP do grupo. A campanha anterior não muda,
     * a não ser pelo vínculo [CampaignState.sequelId], que impede continuar a mesma história duas vezes.
     */
    fun continueFrom(
        prev: CampaignState, name: String, newcomers: List<Character> = emptyList(), dm: DmMode = prev.dmPreference,
        now: Long = System.currentTimeMillis(), id: String = UUID.randomUUID().toString(), drop: Set<String> = emptySet(),
    ): Pair<CampaignState, List<GameEvent>> {
        if (content.continues == null || prev.contentId != content.continues) throw RuleViolation("Esta aventura não continua aquela história.")
        val ending = prev.endingId ?: throw RuleViolation("A história anterior ainda não terminou.")
        if (prev.sequelId != null) throw RuleViolation("Esta história já foi continuada.")
        val veterans = prev.characters.filter { it.id !in drop }.map { copyOf(it) }
        if (veterans.isEmpty()) throw RuleViolation("Escolha pelo menos um herói do capítulo anterior.")
        val all = veterans + newcomers
        require(all.size in 1..4) { "A mesa comporta de 1 a 4 personagens." }
        val s = CampaignState(id = id, name = name, createdAt = now, updatedAt = now, contentId = content.id, contentVersion = content.version, dmPreference = dm)
        s.prequelId = prev.id
        s.characters.addAll(all)
        val missionItems = mutableSetOf<String>()
        for (c in veterans) {
            for (st in c.inventory.filter { Rules.items[it.itemId]?.missao == true }) missionItems += st.itemId
            c.inventory.removeAll { Rules.items[it.itemId]?.missao == true || Rules.items[it.itemId] == null }
            c.conditions.clear()
            // um ano depois: quem vem do capítulo anterior começa pelo menos no nível deste capítulo
            raiseToXp(s, c, content.startingXp)
            c.hp = c.maxHp
        }
        val avgXp = veterans.sumOf { it.xp } / veterans.size
        newcomers.forEach { raiseToXp(s, it, maxOf(avgXp, content.startingXp)) }
        val carried = prev.flags.filterValues { it > 0 }.toMutableMap()
        prev.clues.forEach { carried["pista_$it"] = 1 }
        missionItems.forEach { carried["item_$it"] = 1 }
        applyPriorEnding(s, ending, carried, prev.relations)
        s.inheritPolitics(prev)
        s.metNpcs.addAll(prev.metNpcs.filter { n -> content.npcs.any { it.id == n } })
        s.npcMemories.addAll(prev.npcMemories.filter { m ->
            veterans.any { it.id == m.hero } && content.npcs.any { it.id == m.npc }
        }.map { it.copy(topics = emptyList()) })
        s.passDeviceScreen = all.map { it.playerName.trim().lowercase() }.distinct().size > 1
        prev.sequelId = s.id
        val ev = mutableListOf<GameEvent>()
        val from = content.priorEndings.firstOrNull { it.id == ending }?.title ?: ending
        log(s, LogKind.SISTEMA, "Capítulo ${content.chapter} de \"${prev.name}\" (final anterior: $from), com ${all.joinToString { "${it.name} (${it.playerName})" }}.")
        return start(s, ev)
    }

    private fun copyOf(c: Character): Character = GameJson.decodeFromString(Character.serializer(), GameJson.encodeToString(Character.serializer(), c))

    /** Marcas do capítulo anterior: "antes_<final>", "antes_<marca>", relações, e o marco "antes_<final>" se existir. */
    private fun applyPriorEnding(s: CampaignState, endingId: String, flags: Map<String, Int>, relations: Map<String, Int>) {
        s.priorEndingId = endingId
        s.flags["antes_$endingId"] = 1
        for ((k, v) in flags) s.flags["antes_$k"] = v
        for ((k, v) in relations) s.relations[k] = v.coerceIn(-3, 3)
        if (content.milestones.any { it.id == "antes_$endingId" }) {
            s.milestones += "antes_$endingId"
            s.record(MemoryKind.MILESTONE, "antes_$endingId")
        }
    }

    /** Leva uma ficha até [xp] de uma vez, sem anunciar cada nível (a ficha é nova nesta mesa). Começa descansada. */
    private fun raiseToXp(s: CampaignState, c: Character, xp: Int) {
        if (c.xp < xp) Progression.gainXp(c, xp - c.xp, isSolo(s), content.maxLevel)
        Progression.longRest(c)
    }

    private fun start(s: CampaignState, ev: MutableList<GameEvent>): Pair<CampaignState, List<GameEvent>> {
        if (content.prologue.isNotEmpty()) {
            // Primeiro o prefácio; a primeira cena só começa quando o grupo pedir (beginJourney).
            s.sceneId = content.startScene
            s.prologuePending = true
            log(s, LogKind.NARRACAO, prologueText(s), Source.ROTEIRO, PROLOGUE_SPEAKER)
        } else enterScene(s, content.startScene, ev)
        return s to ev
    }

    /** Texto do prefácio. Títulos começam com "## " (a voz descarta o símbolo e faz uma pausa). */
    fun prologueText(s: CampaignState): String = content.prologue.filter { it.cond?.eval(s) ?: true }.joinToString("\n\n") { sec ->
        val party = if (!sec.party) "" else "\n\n" + partyLine(s)
        "## ${sec.heading}\n\n${sec.text.trimIndent().trim()}$party"
    }

    /** Só os nomes: as classes têm forma dupla ("Guerreiro(a)"), que ficaria estranha lida em voz alta. */
    private fun partyLine(s: CampaignState): String {
        val names = s.characters.map { it.name }
        val list = if (names.size == 1) names[0] else names.dropLast(1).joinToString(", ") + " e " + names.last()
        return if (names.size == 1) "Nesta história, você é $list." else "Nesta história, vocês são $list."
    }

    /** Fim do prefácio: o grupo entra na primeira cena. */
    fun beginJourney(s: CampaignState): List<GameEvent> {
        if (!s.prologuePending) throw RuleViolation("A jornada já começou.")
        s.prologuePending = false
        val ev = mutableListOf<GameEvent>()
        enterScene(s, content.startScene, ev)
        return ev
    }

    private fun requireStarted(s: CampaignState) {
        if (s.prologuePending) throw RuleViolation("Leia o prefácio e toque em \"Começar a jornada\".")
    }

    fun scene(s: CampaignState): Scene = content.scene(s.sceneId)
    val isSolo: (CampaignState) -> Boolean = { it.characters.size == 1 }

    // ------------------------------------------------------------------ log
    fun log(s: CampaignState, kind: LogKind, text: String, source: Source = Source.MOTOR, speaker: String? = null, manual: Boolean = false, illustration: String? = null, reaction: Expression? = null, commentary: String? = null) {
        s.logSeq += 1
        s.log.add(LogEntry(s.logSeq, kind, text, source, speaker, s.sceneId, manual, illustration, reaction?.name, commentary))
        while (s.log.size > 600) s.log.removeAt(0)
    }

    // ------------------------------------------------------------------ jogador ativo
    fun setActive(s: CampaignState, index: Int) {
        if (s.phase == Phase.COMBATE) throw RuleViolation("Em combate, a vez segue a ordem de iniciativa.")
        if (index !in s.characters.indices) throw RuleViolation("Personagem inválido.")
        s.activeIndex = index
    }

    fun rotateActive(s: CampaignState) {
        if (s.characters.size < 2) return
        for (i in 1..s.characters.size) {
            val idx = (s.activeIndex + i) % s.characters.size
            if (!s.characters[idx].isDown) { s.activeIndex = idx; return }
        }
    }

    /** Nome da relação com um grupo, de −3 a +3. */
    fun relationWord(v: Int) = when {
        v <= -3 -> "inimiga"; v == -2 -> "hostil"; v == -1 -> "desconfiada"; v == 0 -> "neutra"
        v == 1 -> "simpática"; v == 2 -> "amiga"; else -> "aliada"
    }

    // ------------------------------------------------------------------ cenas
    fun enterScene(s: CampaignState, id: String, ev: MutableList<GameEvent>) {
        val sc = content.scene(id)
        val first = (s.sceneVisits[id] ?: 0) == 0
        if (s.storyMinutes == null && s.sceneId.isNotBlank()) s.storyMinutes = s.storyTime
        if (s.sceneId != id) s.leaveRoad()
        s.reentry = !first && s.sceneId == id
        s.sceneId = id
        s.sceneVisits[id] = (s.sceneVisits[id] ?: 0) + 1
        s.phase = Phase.CENA
        alignClock(s, first)
        if (first && !sc.ending) s.record(MemoryKind.ARRIVAL, id)
        applyEffects(s, sc.onEnter, "enter:$id", ev)
        if (first) {
            s.openRoadEvent(sc)
            allyArrival(s)
        }
        if (!sc.ending && !s.reentry) politicalArrival(s)
        ev += GameEvent.SceneEntered(id, first)
        if (!sc.ending) vision(s, first)?.let { ev += it }
        if (sc.ending) {
            s.endingId = id
            s.record(MemoryKind.ENDING, id)
            s.phase = Phase.FIM
            s.closeDispatch()
            log(s, LogKind.SISTEMA, "Final alcançado: ${content.ending(id).title}.")
            ev += GameEvent.Ending(id)
        }
    }

    /**
     * Alucinações (só na aventura de terror): ao entrar numa cena nova, quem está Delirante percebe algo que não está lá;
     * quem está Abalado, uma vez em cada três. Voltando a uma cena já vista, só quem delira, e só metade das vezes.
     * Entre duas visões passa pelo menos uma cena. Só a pior mente do grupo tem a visão, e as frases não se repetem até
     * acabarem. A escolha não usa o dado da campanha (não muda nenhum resultado) e fica gravada no diário.
     */
    private fun vision(s: CampaignState, firstVisit: Boolean): GameEvent.Vision? {
        val lines = content.hallucinations
        if (!content.lucidez || lines.isEmpty() || s.combat != null) return null
        val c = s.characters.filter { it.has(Condition.DELIRANTE) || it.has(Condition.ABALADO) }.minByOrNull { it.lucidez } ?: return null
        val lastVision = s.log.indexOfLast { it.kind == LogKind.VISAO }
        if (lastVision >= 0 && s.log.subList(lastVision, s.log.size).count { it.kind == LogKind.NARRACAO } < 2) return null
        val h = (s.log.size * 7919 + s.sceneVisits.values.sum() * 104729 + c.id.hashCode()).let { if (it < 0) -it else it }
        val delirante = c.has(Condition.DELIRANTE)
        val chance = when { firstVisit && delirante -> 1; firstVisit -> 3; delirante -> 2; else -> 0 }
        if (chance == 0 || (h / 7) % chance != 0) return null
        var free = lines.indices.filter { "visao:$it" !in s.usedChoices }
        if (free.isEmpty()) { s.usedChoices.removeAll { it.startsWith("visao:") }; free = lines.indices.toList() }
        val i = free[h % free.size]
        s.usedChoices += "visao:$i"
        return GameEvent.Vision(c.name, lines[i].replace("{nome}", c.name))
    }

    /** Texto do roteiro para a cena (usado pelo mestre guiado e como base factual para a IA). */
    fun sceneText(s: CampaignState, sc: Scene = scene(s), full: Boolean = describeFull): String {
        val returning = !full && sc.revisit.isNotBlank() && (s.sceneVisits[sc.id] ?: 0) > 1
        val base = sc.instead.firstOrNull { it.first.eval(s) }?.second
            ?: if (returning) sc.revisit else sc.narration
        // Na volta a um lugar já descrito, a imagem fixa do delírio não se repete: as visões cuidam disso.
        val extra = sc.variants.filter { it.first.eval(s) && !(returning && it.first is Cond.LucidezAtMost) }.joinToString("\n\n") { it.second }
        return if (extra.isBlank()) base else base + "\n\n" + extra
    }

    /**
     * Texto para narrar ao entrar na cena. Se o grupo não saiu dela (a cena reabre depois de uma luta ali mesmo),
     * diz só o que mudou, em vez de apresentar o lugar de novo como se tivessem acabado de chegar. Se nada mudou,
     * devolve texto vazio: o resultado da luta já contou o que aconteceu.
     */
    fun entryText(s: CampaignState, sc: Scene = scene(s)): String {
        if (!describeFull && s.reentry) {
            val parts = listOfNotNull(sc.instead.firstOrNull { it.first.eval(s) }?.second) +
                sc.variants.filter { it.first.eval(s) }.map { it.second }
            return parts.joinToString("\n\n")
        }
        return sceneText(s, sc)
    }

    /** Ligado só enquanto o jogador pede para descrever a cena de novo: aí vale a descrição inteira. */
    @Volatile var describeFull = false

    fun choiceViews(s: CampaignState): List<ChoiceView> {
        if (s.prologuePending) return emptyList()
        val sc = scene(s)
        return sc.choices.mapNotNull { ch ->
            if (ch.once && "${sc.id}/${ch.id}" in s.usedChoices) return@mapNotNull null
            val ok = ch.requires?.eval(s) ?: true
            if (!ok && !ch.showLocked) return@mapNotNull null
            val required = ch.requiredFunds()
            if (ok && required > 0 && s.characters.sumOf { it.gold } < required)
                return@mapNotNull ChoiceView(ch, false, "Saldo insuficiente. O grupo precisa de $required ${content.currency}.", null)
            ChoiceView(ch, ok, if (ok) null else "Requer: " + ch.requires!!.describe(content), ch.check?.let { checkLabel(s, it) })
        }
    }

    fun checkLabel(s: CampaignState, c: Check): String {
        val what = c.skill?.nome ?: "teste de ${c.attr.nome}"
        val dc = if (c.hidden) "CD oculta" else "CD ${c.dc} (${Rules.Dificuldade.forDc(c.dc).nome})"
        val adv = if (c.advantageIf?.eval(s) == true) " · vantagem: ${c.whyFor(s)}" else ""
        return "$what · $dc$adv"
    }

    fun choose(s: CampaignState, choiceId: String): List<GameEvent> {
        requireStarted(s)
        if (s.phase != Phase.CENA) throw RuleViolation("Agora não é hora de escolher uma opção (${s.phase}).")
        val sc = scene(s)
        val view = choiceViews(s).firstOrNull { it.choice.id == choiceId } ?: throw RuleViolation("Opção indisponível.")
        if (!view.available) throw RuleViolation(view.lockedReason ?: "Opção bloqueada.")
        val ch = view.choice
        val ev = mutableListOf<GameEvent>()
        val actor = s.activeCharacter
        if (ch.check == null) advanceClock(s, ch.costMinutes())
        if (ch.kind != ChoiceKind.MOVER) log(s, LogKind.JOGADOR, "${actor.name}: ${ch.label}", Source.JOGADOR, actor.playerName)
        s.decisions++
        if (ch.kind == ChoiceKind.DECIDIR && ch.check == null)
            s.record(MemoryKind.DECISION, ch.id, actor = actor.id)
        when {
            ch.check != null -> {
                val pc = PendingCheck(
                    id = UUID.randomUUID().toString(), origin = CheckOrigin.OPCAO, sceneId = sc.id, choiceId = ch.id,
                    skill = ch.check.skill, attr = ch.check.attr, dc = ch.check.dc, dcRevealed = !ch.check.hidden,
                    characterId = defaultRoller(s, ch.check.skill, ch.check.attr).id, reason = ch.label,
                )
                s.pendingCheck = pc
                s.phase = Phase.TESTE_PENDENTE
                ev += GameEvent.CheckRequested(pc)
            }
            ch.combat != null -> {
                markUsed(s, sc, ch)
                ch.success.textFor(s).let { if (it.isNotBlank()) ev += GameEvent.OutcomeFacts(ch.label, null, it) }
                applyEffects(s, ch.success.effects, "${sc.id}/${ch.id}/ok", ev, actor.id)
                combat.start(s, ch.combat, ev)
            }
            else -> {
                markUsed(s, sc, ch)
                ch.success.textFor(s).let { if (it.isNotBlank()) ev += GameEvent.OutcomeFacts(ch.label, null, it) }
                applyOutcome(s, ch.success, "${sc.id}/${ch.id}/ok", ev, actor.id)
                if (ch.kind != ChoiceKind.MOVER && s.autoRotate) rotateActive(s)
            }
        }
        return ev
    }

    private fun markUsed(s: CampaignState, sc: Scene, ch: Choice) {
        if (ch.once) s.usedChoices.add("${sc.id}/${ch.id}")
    }

    /** Quem rola por padrão: o personagem ativo, se puder agir. */
    fun defaultRoller(s: CampaignState, skill: Skill?, attr: Attr): Character =
        s.activeCharacter.takeIf { !it.isDown } ?: s.characters.firstOrNull { !it.isDown } ?: s.activeCharacter

    /** Quantos d20 físicos o jogador precisa informar para o teste pendente (2 com vantagem ou desvantagem). */
    fun pendingD20Count(s: CampaignState, rollerId: String? = null): Int {
        val pc = s.pendingCheck ?: return 0
        val c = s.char(rollerId ?: pc.characterId)
        val (adv, dis) = checkModifiers(s, pc, c).let { it.first.isNotEmpty() to it.second.isNotEmpty() }
        return if (adv != dis) 2 else 1
    }

    /** Vantagens e desvantagens do teste pendente, com motivo em texto. */
    fun checkModifiers(s: CampaignState, pc: PendingCheck, c: Character): Pair<List<String>, List<String>> {
        val adv = mutableListOf<String>()
        val dis = mutableListOf<String>()
        if (pc.origin == CheckOrigin.OPCAO && pc.choiceId != null) {
            val ch = content.scene(pc.sceneId).choices.first { it.id == pc.choiceId }
            if (ch.check?.advantageIf?.eval(s) == true) adv += ch.check.whyFor(s).ifBlank { "circunstância favorável" }
        }
        if (pc.skill != null) {
            val helper = s.characters.firstOrNull { it.id != c.id && !it.isDown && pc.skill in it.skills }
            if (helper != null) adv += "ajuda de ${helper.name}"
        }
        if (content.pursued(s) && pc.skill in listOf(Skill.FURTIVIDADE, Skill.PERSUASAO)) dis += "perseguição regional"
        if (c.has(Condition.AJUDADO)) adv += "ajudado"
        if (c.has(Condition.ENVENENADO)) dis += "envenenado"
        if (c.has(Condition.EXAUSTO)) dis += "exausto"
        if (c.has(Condition.ABALADO) && pc.attr in setOf(Attr.DES, Attr.PRE)) dis += "abalado"
        if (c.has(Condition.DELIRANTE) && pc.skill in setOf(Skill.PERCEPCAO, Skill.INVESTIGACAO)) dis += "delirante"
        return adv to dis
    }

    fun rollPending(s: CampaignState, manual: List<Int>? = null, rollerId: String? = null): List<GameEvent> {
        requireStarted(s)
        val pc = s.pendingCheck ?: throw RuleViolation("Não há teste pendente.")
        if (s.phase != Phase.TESTE_PENDENTE) throw RuleViolation("Não há teste pendente.")
        val roller = s.char(rollerId ?: pc.characterId)
        if (roller.isDown) throw RuleViolation("${roller.name} está fora de ação e não pode fazer o teste.")
        pc.characterId = roller.id
        val ev = mutableListOf<GameEvent>()
        val (advL, disL) = checkModifiers(s, pc, roller)
        val adv = advL.isNotEmpty() && disL.isEmpty()
        val dis = disL.isNotEmpty() && advL.isEmpty()
        val src = D20Source(rng, manual)
        val r1 = src.next()
        val r2 = if (adv || dis) src.next() else null
        val rolls = listOfNotNull(r1.first, r2?.first)
        val kept = when { adv -> rolls.max(); dis -> rolls.min(); else -> rolls.first() }
        val parts = mutableListOf<String>()
        var bonus = Rules.mod(roller.attrs[pc.attr] ?: 10)
        parts += "${pc.attr.sigla} ${Text.signed(bonus)}"
        if (pc.skill != null && pc.skill in roller.skills) { bonus += Calc.prof(roller); parts += "proficiência ${Text.signed(Calc.prof(roller))}" }
        val gear = roller.relicBonus(pc.skill)
        if (gear > 0) { bonus += gear; parts += "relíquias +$gear" }
        if (roller.has(Condition.ABENCOADO)) { val b = rng.roll(4); bonus += b; parts += "bênção +$b" }
        roller.remove(Condition.AJUDADO)
        val total = kept + bonus
        val manualUsed = r1.second
        val label = pc.skill?.nome ?: "Teste de ${pc.attr.nome}"
        val result = CheckResult(pc.id, roller.name, label, rolls, kept, bonus, parts, total, pc.dc, pc.dcRevealed, total >= pc.dc, manualUsed, adv, dis)
        s.lastCheck = result
        s.recordDice { DiceEvent(it, roller.name, label, rolls, kept, total, if (pc.dcRevealed) pc.dc else null, result.success, DiceKind.TESTE, manualUsed) }
        s.pendingCheck = null
        s.phase = Phase.CENA
        val extras = (advL.map { "vantagem: $it" } + disL.map { "desvantagem: $it" }).joinToString("; ")
        log(s, LogKind.ROLAGEM, result.explain() + if (extras.isNotBlank()) " ($extras)" else "", Source.MOTOR, roller.playerName, manualUsed)
        ev += GameEvent.Rolled(result)
        val sc = content.scene(pc.sceneId)
        when (pc.origin) {
            CheckOrigin.OPCAO -> {
                val ch = sc.choices.first { it.id == pc.choiceId }
                advanceClock(s, ch.costMinutes())
                markUsed(s, sc, ch)
                if (ch.kind != ChoiceKind.MOVER && ch.kind != ChoiceKind.DESCANSAR)
                    s.record(MemoryKind.DECISION, ch.id, if (result.success) "ok" else "fail", roller.id)
                val out = if (result.success) ch.success else (ch.failure ?: Outcome("Não deu certo."))
                ev += GameEvent.OutcomeFacts(ch.label, result.success, out.textFor(s))
                applyOutcome(s, out, "${sc.id}/${ch.id}/${if (result.success) "ok" else "falha"}", ev, roller.id)
            }
            CheckOrigin.ACAO_LIVRE -> {
                advanceClock(s, 10)
                s.resolvedActions.add(pc.id)
                val fx = if (result.success) sc.improv.successEffects else sc.improv.failureEffects
                ev += GameEvent.OutcomeFacts(pc.reason, result.success, if (result.success) "A ação funciona." else "A ação não funciona.", freeAction = true, playerText = pc.playerText)
                applyEffects(s, fx, "improv:${sc.id}:${if (result.success) "ok" else "falha"}", ev, roller.id)
            }
        }
        if (s.phase == Phase.CENA && s.autoRotate) rotateActive(s)
        return ev
    }

    // ------------------------------------------------------------------ ações livres (propostas do mestre)
    /**
     * O mestre (IA ou guiado) PROPÕE um teste para uma ação livre. O motor valida a perícia e converte
     * a faixa de dificuldade em CD antes de qualquer rolagem. A CD não pode mudar depois.
     */
    fun proposeFreeCheck(s: CampaignState, skill: Skill?, attr: Attr?, tier: Rules.Dificuldade, playerText: String, reason: String): List<GameEvent> {
        if (s.phase != Phase.CENA) throw RuleViolation("Só é possível propor testes durante a cena.")
        val a = skill?.attr ?: attr ?: throw RuleViolation("O teste precisa de uma perícia ou atributo.")
        val dc = tier.cd.coerceIn(Rules.Dificuldade.TRIVIAL.cd, Rules.Dificuldade.MUITO_DIFICIL.cd)
        val actor = s.activeCharacter
        val pc = PendingCheck(UUID.randomUUID().toString(), CheckOrigin.ACAO_LIVRE, s.sceneId, null, skill, a, dc, true,
            defaultRoller(s, skill, a).id, reason.take(120).ifBlank { "Ação livre" }, playerText.take(300), tier.nome)
        log(s, LogKind.JOGADOR, "${actor.name}: $playerText", Source.JOGADOR, actor.playerName)
        s.pendingCheck = pc
        s.phase = Phase.TESTE_PENDENTE
        s.decisions++
        return listOf(GameEvent.CheckRequested(pc))
    }

    fun logFreeAction(s: CampaignState, text: String) {
        val a = s.activeCharacter
        log(s, LogKind.JOGADOR, "${a.name}: $text", Source.JOGADOR, a.playerName)
        s.decisions++
    }

    // ------------------------------------------------------------------ conversa com NPCs
    /** Retrato de quem fala numa entrada do diário (falas de personagens), ou null. */
    fun speakerPortrait(e: LogEntry): String? =
        if (e.kind == LogKind.NPC) content.npcs.firstOrNull { it.name == e.speaker }?.portraitFor(e.expression()) else null

    /**
     * Adversários já enfrentados, para o diário. Saves anteriores à 1.6.3 não guardavam a lista.
     * Nesse caso ela é reconstruída a partir das entradas "Combate: <título>" do registro.
     */
    fun facedEnemies(s: CampaignState): List<EnemyDef> {
        val ids = LinkedHashSet(s.facedEnemies)
        for (e in s.log) if (e.kind == LogKind.COMBATE && e.text.startsWith("Combate: ")) {
            val enc = content.encounters.firstOrNull { e.text.startsWith("Combate: ${it.title}.") } ?: continue
            enc.spawns.filter { it.minParty <= s.characters.size }.forEach { ids += it.enemyId }
        }
        return ids.mapNotNull { id -> content.enemies.firstOrNull { it.id == id } }
    }

    fun npcsHere(s: CampaignState): List<Npc> = if (s.prologuePending || s.emptyReef()) emptyList() else scene(s).npcs.map { content.npc(it) }.filter { n ->
        if (n.presentIf != null) return@filter n.presentIf.eval(s)
        // Ilda só aparece depois de resgatada; Rosa só depois de identificada ou aliada
        when (n.id) {
            "ilda" -> s.flag("ilda_resgatada") > 0
            "rosa" -> s.flag("rosa_alerta") == 0 || s.flag("rosa_aliada") > 0
            "taren", "salua" -> s.flag("recife_inimigo") == 0
            "quina" -> s.flag("quina_fugiu") == 0
            else -> true
        }
    }

    fun availableTopics(s: CampaignState, npc: Npc): List<Topic> = npc.topics.filter { it.requires?.eval(s) ?: true }

    fun talk(s: CampaignState, npcId: String, topicId: String, narratedByAi: Boolean = false): List<GameEvent> {
        requireStarted(s)
        if (s.phase != Phase.CENA) throw RuleViolation("Agora não é hora de conversar.")
        val npc = npcsHere(s).firstOrNull { it.id == npcId } ?: throw RuleViolation("Este personagem não está aqui.")
        val t = availableTopics(s, npc).firstOrNull { it.id == topicId } ?: throw RuleViolation("Assunto indisponível.")
        val ev = mutableListOf<GameEvent>()

        if ("$npcId/$topicId" !in s.askedTopics) s.askedTopics.add("$npcId/$topicId")
        if (!narratedByAi) {
            log(s, LogKind.JOGADOR, "${s.activeCharacter.name}: ${t.question}", Source.JOGADOR, s.activeCharacter.playerName)
            log(s, LogKind.NPC, npc.recall(s, topicId, t.answer), Source.ROTEIRO, npc.name, reaction = npc.reaction(s, topicId))
        }
        advanceClock(s, 5)
        s.contact(npcId, topicId)
        ev += GameEvent.NpcAnswer(npcId, topicId, t.answer)
        val fx = buildList {
            t.clue?.let { add(Effect.AddClue(it)) }
            if (t.relationDelta != 0) add(Effect.Relation(npc.faction ?: npc.id, t.relationDelta))
            addAll(t.effects)
        }
        applyEffects(s, fx, "topic:$npcId/$topicId", ev, s.activeCharacter.id)
        return ev
    }

    // ------------------------------------------------------------------ efeitos (único lugar que altera o estado oficial)
    fun applyOutcome(s: CampaignState, out: Outcome, sourceKey: String, ev: MutableList<GameEvent>, actorId: String? = null) {
        applyEffects(s, out.effects, sourceKey, ev, actorId)
        when {
            out.combat != null -> combat.start(s, out.combat, ev)
            out.next != null -> enterScene(s, out.next, ev)
        }
    }

    /** Registra a recompensa no livro-razão; devolve false se ela já tinha sido concedida. */
    private fun once(s: CampaignState, key: String): Boolean {
        if (key in s.rewardLedger) return false
        s.rewardLedger.add(key)
        return true
    }

    fun applyEffects(s: CampaignState, effects: List<Effect>, sourceKey: String, ev: MutableList<GameEvent>, actorId: String? = null) {
        val resultIndex = ev.lastIndex
        val result = ev.lastOrNull() as? GameEvent.OutcomeFacts
        val before = if (result != null && content.hasScene(s.sceneId)) content.storyImage(s) else null
        effects.forEachIndexed { i, e -> applyEffect(s, e, "$sourceKey#$i", ev, actorId) }
        s.retireStoryItems()
        content.settleObjectives(s, sourceKey == "enter:${s.sceneId}" && content.scene(s.sceneId).ending) {
            log(s, LogKind.RECOMPENSA, it)
            ev += GameEvent.Reward(it)
        }
        if (s.companionBond != null) allyReaction(s, "trust")
        // Capture the consequence before applyOutcome moves the group to its next scene.
        if (result != null && before != null) {
            val after = content.storyImage(s)
            if (after != before) ev[resultIndex] = result.copy(illustration = after)
        }
    }

    private fun targets(s: CampaignState, t: Alvo): List<Character> =
        if (t == Alvo.TODOS) s.characters else listOf(s.activeCharacter)

    private fun applyEffect(s: CampaignState, e: Effect, key: String, ev: MutableList<GameEvent>, actorId: String? = null) {
        fun reward(text: String) { log(s, LogKind.RECOMPENSA, text); ev += GameEvent.Reward(text) }
        when (e) {
            is Effect.AddClue -> if (e.id !in s.clues) {
                s.clues.add(e.id)
                s.record(MemoryKind.CLUE, e.id)
                reward("Nova pista: ${content.clue(e.id).nome}")
            }
            is Effect.SetFlag -> {
                val event = personalEvents[e.name]
                if (actorId != null && event != null && e.value > 0 && s.flag(e.name) == 0 &&
                    content.npcs.any { it.id == event.first }) {
                    s.deed(event.first, actorId, event.second, 1)
                }
                val newFact = e.value > 0 && s.flag(e.name) == 0
                s.flags[e.name] = e.value
                if (newFact) {
                    s.resolvePromises(content, e.name, ::reward)
                    allyReaction(s, e.name)
                    politicalFlag(s, e.name)
                }
            }
            is Effect.Relation -> if (once(s, "rel:$key")) {
                if (actorId != null && e.delta != 0) {
                    val target = if (key.startsWith("topic:")) key.substringAfter(':').substringBefore('/') else null
                    val witnesses = npcsHere(s).map { it.id }
                    for (npc in content.npcs) {
                        if (target != null && npc.id != target) continue
                        if (npc.id != e.id && !(npc.faction == e.id && npc.id in witnesses)) continue
                        val action = if (e.delta > 0) "Ajudou" else "Prejudicou"
                        s.deed(npc.id, actorId, "$action · ${content.factionName(e.id)} · ${scene(s).title}", e.delta)
                    }
                }
                val old = s.relation(e.id)
                s.relations[e.id] = (old + e.delta).coerceIn(-3, 3)
                val now = s.relations[e.id]!!
                if (now != old) {
                    val choice = scene(s).choices.find { key.startsWith("${s.sceneId}/${it.id}/") }
                    val cause = choice?.label ?: when {
                        key.startsWith("topic:") -> "Conversa em ${scene(s).title}"
                        key.startsWith("enc:") -> "Confronto em ${scene(s).title}"
                        else -> scene(s).title
                    }
                    politicalChange(s, e.id, now - old, cause, scripted = true)
                }
                if (now != old) s.record(MemoryKind.RELATION, e.id, if (now > old) "+" else "-")
                if (now != old) reward("Relação com ${content.factionName(e.id)} ${if (now > old) "melhorou" else "piorou"}: agora ${relationWord(now)} (${Text.signed(now)})")
            }
            is Effect.Xp -> if (once(s, "xp:$key")) grantXp(s, e.amount, ev)
            is Effect.GiveItem -> if (e.repeatable || once(s, "item:$key")) {
                val c = s.activeCharacter
                val st = c.inventory.firstOrNull { it.itemId == e.id }
                if (st != null) st.qty += e.qty else c.inventory.add(ItemStack(e.id, e.qty))
                reward("${c.name} recebeu: ${Rules.item(e.id).nome}")
            }
            is Effect.TakeItem -> if (once(s, "take:$key")) {
                val holder = s.characters.firstOrNull { it.itemCount(e.id) > 0 }
                if (holder != null) {
                    val st = holder.inventory.first { it.itemId == e.id }
                    st.qty -= e.qty
                    if (st.qty <= 0) holder.inventory.remove(st)
                    reward("${holder.name} perdeu: ${Rules.item(e.id).nome}")
                }
            }
            is Effect.Gold -> if (e.repeatable || once(s, "gold:$key")) {
                if (e.amount >= 0) {
                    s.activeCharacter.gold += e.amount; reward("${s.activeCharacter.name} recebeu ${e.amount} ${content.currency}.")
                } else {
                    var left = -e.amount
                    for (c in s.characters.sortedByDescending { it.gold }) { val p = minOf(left, c.gold); c.gold -= p; left -= p }
                    reward("O grupo perdeu ${-e.amount - left} ${content.currency}.")
                }
            }
            is Effect.Damage -> for (c in targets(s, e.target)) {
                if (c.isDown) continue
                val r = Dice.roll(rng, e.dice)
                c.hp = (c.hp - r.total).coerceAtLeast(1) // fora de combate, ferimentos não derrubam ninguém
                log(s, LogKind.SISTEMA, "${c.name} sofre ${r.total} de dano (${r.describe()}). PV: ${c.hp}/${c.maxHp}")
                ev += GameEvent.Info("${c.name} sofre ${r.total} de dano.")
            }
            is Effect.Heal -> for (c in targets(s, e.target)) {
                val r = Dice.roll(rng, e.dice)
                c.hp = (c.hp + r.total).coerceAtMost(c.maxHp)
                ev += GameEvent.Info("${c.name} recupera ${r.total} PV.")
            }
            is Effect.AddCondition -> for (c in targets(s, e.target)) { c.add(e.condition); ev += GameEvent.Info("${c.name}: ${e.condition.nome}") }
            is Effect.Quest -> {
                val isNew = e.id !in s.quests
                val q = s.quests.getOrPut(e.id) { QuestState() }
                if (isNew) s.record(MemoryKind.QUEST, e.id, QuestStatus.ATIVA.name)
                if (isNew) reward("Nova missão: ${content.quest(e.id).nome}")
                if (e.stage > q.stage) q.stage = e.stage
                if (e.status != QuestStatus.ATIVA && q.status == QuestStatus.ATIVA) {
                    q.status = e.status
                    s.resolvePromises(content, e.id, ::reward)
                    s.record(MemoryKind.QUEST, e.id, e.status.name)
                    reward("Missão ${if (e.status == QuestStatus.CONCLUIDA) "concluída" else "falhou"}: ${content.quest(e.id).nome}")
                }
            }
            is Effect.Reveal -> if (e.locationId !in s.discovered) { s.discovered.add(e.locationId); reward("Mapa: ${content.location(e.locationId).nome}") }
            is Effect.Milestone -> if (e.id !in s.milestones) {
                s.milestones.add(e.id)
                s.record(MemoryKind.MILESTONE, e.id)
            }
            is Effect.Rest -> {
                // In these two scenes the scripted jump already accounts for the sleep.
                if (!(e.long && key.startsWith("enter:") && s.sceneId in setOf("c1_sonho", "b3_vespera")))
                    advanceClock(s, when {
                        !e.long -> 60
                        s.sceneId == "a1_conselho" -> (720 - s.storyTime % 1440).coerceIn(0,480)
                        else -> 480
                    })
                for (c in s.characters) if (e.long) Progression.longRest(c) else Progression.shortRest(c)
                reward(if (e.long) "Descanso longo: PV e recursos restaurados." else "Descanso curto: PV e habilidades de descanso curto recuperados.")
                if (once(s, "rest_lucidez:$key")) for (c in s.characters.filter { it.maxLucidez > 0 }) {
                    // o sono (ou um minuto de silêncio) devolve só um pouco da mente; quem estava Perdido volta a si
                    changeLucidez(s, c, if (e.long) Dice.roll(rng, "1d4").total + 1 else 1, ev)
                }
                s.characters.forEach { Lucidity.sync(it) }
            }
            is Effect.Horror -> if (once(s, "horror:$key")) {
                for (c in targets(s, e.target)) {
                    if (c.maxLucidez <= 0 || c.isDown) continue
                    // sozinho, sem ninguém para dividir o medo, a mente se agarra ao que sabe: vantagem no teste
                    val solo = s.characters.size == 1
                    val rolls = if (solo) listOf(rng.roll(20), rng.roll(20)) else listOf(rng.roll(20))
                    val nat = rolls.max()
                    var bonus = Calc.mod(c, Attr.INU)
                    if (c.has(Condition.ABENCOADO)) bonus += rng.roll(4)
                    val ok = nat + bonus >= e.dc
                    s.recordDice { DiceEvent(it, c.name, "Lucidez" + if (e.what.isNotBlank()) " — ${e.what}" else "", rolls, nat, nat + bonus, e.dc, ok, DiceKind.RESISTENCIA) }
                    log(s, LogKind.ROLAGEM, "${c.name} — teste de Lucidez${if (e.what.isNotBlank()) " (${e.what})" else ""}${if (solo) " com vantagem (sozinho)" else ""}: d20 ${if (solo) rolls.joinToString("/") + " → " else ""}$nat ${Text.signed(bonus)} = ${nat + bonus} contra CD ${e.dc} → ${if (ok) "SUCESSO" else "FALHA"}", Source.MOTOR, c.playerName)
                    val loss = Dice.roll(rng, if (ok) e.onSuccess else e.onFail).total
                    if (loss > 0) changeLucidez(s, c, -loss, ev)
                    else log(s, LogKind.SISTEMA, "${c.name} se mantém firme.")
                }
            }
            is Effect.Lucidez -> if (once(s, "lucidez:$key")) {
                for (c in targets(s, e.target)) {
                    if (c.maxLucidez <= 0) continue
                    val n = Dice.roll(rng, e.dice).total
                    changeLucidez(s, c, if (e.loss) -n else n, ev)
                }
            }
            is Effect.Meet -> if (e.npcId !in s.metNpcs) s.metNpcs.add(e.npcId)
            is Effect.Pressure -> if (once(s, "pressure:$key")) {
                // Relógio de pressão: avança uma vez por origem, avisa quanto falta e
                // dispara os marcos do antagonista cruzados. Nunca bloqueia escolha:
                // passar do total só mantém o último marco valendo.
                val def = content.pressureClock(e.clockId)
                if (def != null && e.amount > 0) {
                    val before = s.pressureOf(def.id)
                    val now = before + e.amount
                    s.pressure[def.id] = now
                    val left = s.pressureLeft(def)
                    val aviso = when {
                        left > 1 -> "${def.title}: faltam $left ${def.unit}s."
                        left == 1 -> "${def.title}: falta 1 ${def.unit}."
                        else -> "${def.title}: chegou a hora."
                    }
                    log(s, LogKind.SISTEMA, aviso)
                    ev += GameEvent.Info(aviso)
                    for (mark in def.marks.filter { before < it.at && now >= it.at }) {
                        if (s.flag(mark.flag) == 0) {
                            s.flags[mark.flag] = 1
                            log(s, LogKind.SISTEMA, mark.notice)
                            ev += GameEvent.Info(mark.notice)
                        }
                    }
                }
            }
            is Effect.If -> {
                val branch = if (e.cond.eval(s)) e.then else e.otherwise
                branch.forEachIndexed { i, b -> applyEffect(s, b, "$key/${if (branch === e.then) "t" else "f"}$i", ev, actorId) }
            }
        }
    }

    /** Único caminho para mudar a Lucidez fora das contas do combate. */
    fun changeLucidez(s: CampaignState, c: Character, delta: Int, ev: MutableList<GameEvent>) {
        if (c.maxLucidez <= 0 || delta == 0) return
        val text = Lucidity.change(c, delta, inCombat = s.combat?.outcome == null && s.combat != null)
        if (text.isBlank()) return
        log(s, if (delta < 0) LogKind.SISTEMA else LogKind.RECOMPENSA, text)
        ev += GameEvent.LucidezChanged(c.name, delta, c.lucidez, c.maxLucidez)
    }

    fun grantXp(s: CampaignState, amount: Int, ev: MutableList<GameEvent>) {
        if (amount <= 0) return
        val txt = "+$amount XP para cada personagem."
        log(s, LogKind.RECOMPENSA, txt)
        ev += GameEvent.Reward(txt)
        for (c in s.characters) {
            for (r in Progression.gainXp(c, amount, isSolo(s), content.maxLevel)) {
                log(s, LogKind.RECOMPENSA, "${r.characterName} subiu para o nível ${r.newLevel}! " + r.benefits.joinToString(" "))
                ev += GameEvent.LevelUp(r)
            }
        }
    }

    /** Recompensa extra que o mestre IA pode propor (criatividade), limitada a uma vez por cena. */
    fun grantImprovBonus(s: CampaignState, ev: MutableList<GameEvent>): Boolean {
        if (!once(s, "xp:bonus:${s.sceneId}")) return false
        grantXp(s, 10, ev)
        return true
    }

    // ------------------------------------------------------------------ epílogo
    fun epilogue(s: CampaignState): String {
        val id = s.endingId ?: return ""
        val end = content.ending(id)
        val frags = content.epilogue.filter { it.cond.eval(s) }.map { it.text }
        val party = s.characters.joinToString("\n") { "• ${it.name} (${Rules.clazz(it.clazz).nome}, nível ${it.level}, ${it.xp} XP)" }
        return buildString {
            append(end.text)
            if (frags.isNotEmpty()) { append("\n\n"); append(frags.joinToString("\n\n")) }
            append("\n\n${content.heroesLabel}:\n"); append(party)
        }
    }

    /** Resumo factual da campanha, construído só a partir de dados oficiais (nunca inventado). */
    fun summary(s: CampaignState): String {
        val ms = s.milestones.map { content.milestone(it).resumo }
        return ms.joinToString(" ")
    }
}
