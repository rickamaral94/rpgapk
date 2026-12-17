package cronicas.engine

/**
 * Orquestra uma partida: chama o motor (estado oficial), pede ao mestre o texto e salva após cada decisão.
 * Todos os métodos são bloqueantes; o app os chama numa thread de fundo.
 */
class GameSession(
    val engine: GameEngine,
    var state: CampaignState,
    master: GameMaster,
    private val persist: (CampaignState) -> Unit,
) {
    var master: GameMaster = master
        private set
    /** Motivo da última falha da IA (null se a última resposta veio normalmente). */
    var lastFallback: String? = null
        private set
    var onPartial: ((String) -> Unit)? = null
    /**
     * Chamado uma vez por ação, depois que o motor já decidiu tudo (dados, efeitos, recompensas) e ANTES de pedir o
     * texto ao mestre. O app usa para mostrar o dado parando no valor e só então deixar o mestre narrar. Não pode mudar
     * o estado: o resultado já está decidido.
     */
    var beforeNarration: (() -> Unit)? = null
    val pendingLevelUps = mutableListOf<LevelUpReport>()

    val mode: DmMode get() = master.mode

    fun switchMaster(m: GameMaster) {
        master = m
        engine.log(state, LogKind.SISTEMA, "Modo do mestre: ${m.label}.")
        save()
    }

    fun save() = persist(state)

    private fun narrate(n: Narration, speaker: String? = null, kind: LogKind = LogKind.NARRACAO, illustration: String? = null) {
        lastFallback = n.fallbackReason
        if (n.fallbackReason != null) engine.log(state, LogKind.SISTEMA, "A IA não conseguiu responder (${n.fallbackReason}). Usando o texto do roteiro guiado.")
        engine.log(state, kind, n.text, n.source, speaker, illustration = illustration)
    }

    /** Converte eventos do motor em narração (IA ou roteiro) e salva. */
    private fun process(events: List<GameEvent>) {
        var lastRoll: CheckResult? = null
        var announced = false
        fun ready() { if (!announced) { announced = true; beforeNarration?.invoke() } }
        for (e in events) when (e) {
            is GameEvent.Rolled -> lastRoll = e.result
            is GameEvent.OutcomeFacts -> if (e.text.isNotBlank()) { ready(); narrate(master.outcomeNarration(engine, state, e, lastRoll, onPartial), illustration = e.illustration) }
            is GameEvent.SceneEntered -> {
                val sc = engine.content.scene(e.sceneId)
                if (sc.ending) {
                    engine.log(state, LogKind.NARRACAO, engine.epilogue(state), Source.ROTEIRO, illustration = engine.content.storyImage(state))
                } else if (state.reentry && engine.entryText(state).isBlank()) {
                    // Voltou ao mesmo lugar depois de uma luta ali e nada mudou: não reapresenta a cena.
                } else {
                    ready()
                    narrate(master.sceneNarration(engine, state, onPartial), illustration = engine.content.storyImage(state))
                }
            }
            is GameEvent.Vision -> engine.log(state, LogKind.VISAO, e.text, Source.ROTEIRO, e.characterName)
            is GameEvent.LevelUp -> pendingLevelUps += e.report
            else -> {}
        }
        save()
    }

    /** Narra a cena atual (ao abrir a campanha pela primeira vez). */
    fun start(events: List<GameEvent>) = process(events)

    fun choose(choiceId: String) = process(engine.choose(state, choiceId))

    /** Depois do prefácio: começa a primeira cena. */
    fun beginJourney() = process(engine.beginJourney(state))

    fun roll(manual: List<Int>? = null, rollerId: String? = null) = process(engine.rollPending(state, manual, rollerId))

    fun talkTopic(npcId: String, topicId: String) = process(engine.talk(state, npcId, topicId))

    /** Fala livre com um NPC. O mestre responde; se usar uma informação oficial, o motor a registra. */
    fun talkFree(npcId: String, text: String) {
        if (state.phase != Phase.CENA) throw RuleViolation("Agora não é hora de conversar.")
        val npc = engine.content.npc(npcId)
        if (engine.npcsHere(state).none { it.id == npcId }) throw RuleViolation("${npc.name} não está aqui.")
        val line = text.trim().replace(Regex("\\s+"), " ")
        val promising = (line.startsWith("Prometo ", ignoreCase = true) && !line.endsWith("?"))
        if (promising && line.length > 180) throw RuleViolation("Escreva sua promessa em até 180 caracteres.")
        val tracked = promising && state.registerPromise(engine.content, npcId, line)
        engine.log(state, LogKind.JOGADOR, "${state.activeCharacter.name} → ${npc.name}: $text", Source.JOGADOR, state.activeCharacter.playerName)
        if (promising) {
            engine.advanceClock(state, 5)
            lastFallback = null
            engine.log(state, LogKind.NPC, "Vou guardar sua palavra, ${state.activeCharacter.name}.",
                Source.ROTEIRO, npc.name, reaction = npc.reaction(state))
            engine.log(state, LogKind.SISTEMA, if (tracked) "O desfecho do grupo decide esta promessa. A confiança muda para quem deu a palavra."
                else "Promessa livre registrada no Grimório, sem verificação automática.")
            save()
            return
        }
        val r = master.npcReply(engine, state, npcId, text, onPartial)
        lastFallback = r.fallbackReason
        if (r.fallbackReason != null) engine.log(state, LogKind.SISTEMA, "A IA não conseguiu responder (${r.fallbackReason}). Usando o roteiro guiado.")
        val answer = if (r.source == Source.IA) r.text else npc.recall(state, r.topicId, r.text)
        if (r.topicId == null) { state.contact(npcId); engine.advanceClock(state, 5) }
        engine.log(state, LogKind.NPC, answer, r.source, npc.name, reaction = npc.reaction(state, r.topicId))
        val ev = if (r.topicId != null) engine.talk(state, npcId, r.topicId, narratedByAi = true) else emptyList()
        process(ev)
    }

    /** Ação livre digitada pelo jogador. Devolve uma mensagem se o mestre não entendeu. */
    fun freeAction(text: String): String? {
        if (state.prologuePending) return "Leia o prefácio e toque em \"Começar a jornada\"."
        if (text.isBlank()) return "Descreva o que seu personagem faz."
        return when (val plan = master.interpretFreeAction(engine, state, text)) {
            is FreeActionPlan.UseChoice -> {
                plan.narration?.let { lastFallback = it.fallbackReason; engine.logFreeAction(state, text); narrate(it) }
                process(engine.choose(state, plan.choiceId)); null
            }
            is FreeActionPlan.Test -> {
                val ev = engine.proposeFreeCheck(state, plan.skill, plan.attr, plan.tier, text, plan.reason)
                plan.narration?.let { narrate(it) }
                process(ev); null
            }
            is FreeActionPlan.Talk -> {
                plan.narration?.let { narrate(it) }
                talkFree(plan.npcId, text); null
            }
            is FreeActionPlan.Narrate -> {
                engine.advanceClock(state, 5)
                engine.logFreeAction(state, text)
                narrate(plan.narration)
                save(); null
            }
            is FreeActionPlan.NotUnderstood -> plan.message
        }
    }

    fun combatAct(action: CombatAction, manual: List<Int>? = null) {
        val previous = state.logSeq
        val events = engine.combat.act(state, action, manual)
        state.combat?.actionStart = previous
        process(events)
    }

    fun finishCombat() = process(engine.combat.finish(state))

    fun setActive(index: Int) { engine.setActive(state, index); save() }

    fun spendAttrPoint(characterId: String, a: Attr): Boolean = Progression.spendAttrPoint(state.char(characterId), a).also { if (it) save() }

    /**
     * Pede ao mestre uma nova descrição da cena atual (útil se o texto ficou confuso).
     * Só acrescenta TEXTO ao diário: o motor não é chamado, então nenhuma recompensa ou efeito é reaplicado.
     */
    fun redescribeScene(): Boolean {
        if (state.phase != Phase.CENA || state.prologuePending) return false
        engine.describeFull = true
        try { narrate(master.sceneNarration(engine, state, onPartial)) } finally { engine.describeFull = false }
        save()
        return true
    }
}
