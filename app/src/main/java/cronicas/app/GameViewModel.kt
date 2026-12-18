package cronicas.app

import android.app.Application
import android.app.DownloadManager
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cronicas.ai.LlamaNative
import cronicas.engine.*
import cronicas.engine.campaign.Campaigns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

import java.io.File
import java.util.concurrent.Executors

sealed interface Screen {
    data object Home : Screen
    data object Model : Screen
    data object NewCampaign : Screen
    data object Game : Screen
}

sealed interface AiStatus {
    val text: String
    data object NotInstalled : AiStatus { override val text = "Modelo não instalado" }
    data object Unsupported : AiStatus { override val text = "Aparelho incompatível com o Mestre IA" }
    data object Installed : AiStatus { override val text = "Modelo instalado (carrega ao usar)" }
    data object Loading : AiStatus { override val text = "Carregando o modelo…" }
    data class Ready(val name: String, val loadMs: Long, val tokensPerSec: Double?) : AiStatus {
        override val text = "Mestre IA pronto · ${name}" + (tokensPerSec?.let { " · ${speedText(it)}" } ?: "")
    }
    data class Failed(val reason: String) : AiStatus { override val text = "Mestre IA falhou: $reason" }
}

class GameViewModel(app: Application) : AndroidViewModel(app) {
    /** Aventuras disponíveis no app. */
    val adventures: List<CampaignContent> = buildList {
        val byParent = Campaigns.all.groupBy { it.continues }
        fun appendStory(adv: CampaignContent) {
            add(adv)
            byParent[adv.id].orEmpty().sortedBy { it.chapter }.forEach { appendStory(it) }
        }
        byParent[null].orEmpty().forEach { appendStory(it) }
        check(size == Campaigns.all.size) { "Há capítulos sem uma aventura inicial." }
    }
    /** Aventura escolhida na tela de nova campanha ou a da campanha aberta. */
    var content by mutableStateOf(adventures.first()); private set
    val store = SaveStore(File(app.filesDir, "campanhas"), adventures)
    val models = ModelManager(app)
    val narrator = Narrator(app)
    val audio = AudioDirector(app)
    /** Rolagens do grupo que a tela ainda vai mostrar no dado animado (valores já decididos pelo motor). */
    val diceQueue = androidx.compose.runtime.mutableStateListOf<DiceEvent>()
    private val worker = Executors.newSingleThreadExecutor { r -> Thread(r, "motor").apply { priority = Thread.NORM_PRIORITY } }.asCoroutineDispatcher()
    private val engines = mutableMapOf<String, GameEngine>()
    val engine: GameEngine get() = synchronized(engines) { engines.getOrPut(content.id) { GameEngine(content) } }

    private val progress = app.getSharedPreferences("capitulos", android.content.Context.MODE_PRIVATE)
    private var completed by mutableStateOf(progress.getStringSet("concluidos", null).orEmpty().toSet())

    // Executado na fila do motor, inclusive ao recuperar campanhas de versões anteriores.
    private fun rememberEndings(ids: Collection<String>) {
        val updated = completed + ids
        if (updated == completed) return
        progress.edit().putStringSet("concluidos", updated).apply()
        completed = updated
    }

    private fun listAndUnlock(): List<CampaignSummary> = store.list().also { saves ->
        rememberEndings(saves.filter { it.ended }.map { it.contentId })
    }

    fun finished(id: String) = id in completed

    fun unlocked(adv: CampaignContent): Boolean = adv.continues?.let { it in completed } ?: true

    fun selectAdventure(id: String) {
        val adv = Campaigns.byId(id) ?: return
        if (!unlocked(adv)) return
        content = adv
        continuing = null
    }

    /** História terminada que a tela de nova campanha vai continuar (capítulo seguinte), ou null. */
    var continuing by mutableStateOf<CampaignState?>(null); private set

    /** Tela de nova campanha a partir do menu (sem história para continuar). */
    fun startNewCampaign() {
        continuing = null
        if (content.continues != null) content = adventures.first { it.continues == null }
        screen = Screen.NewCampaign
    }

    /** A aventura que continua a história desta, se existir (ex.: o capítulo 2). */
    fun sequelOf(contentId: String): CampaignContent? = adventures.firstOrNull { it.continues == contentId }

    var screen by mutableStateOf<Screen>(Screen.Home)
    var campaigns by mutableStateOf(listOf<CampaignSummary>()); private set
    /** Cópia do estado oficial para desenhar a tela (o motor trabalha no original, em outra thread). */
    var view by mutableStateOf<CampaignState?>(null); private set
    var busy by mutableStateOf<String?>(null); private set
    var streaming by mutableStateOf(""); private set
    var message by mutableStateOf<String?>(null)
    val levelUps = mutableStateListOf<LevelUpReport>()
    var passTo by mutableStateOf<Character?>(null)
    var ai by mutableStateOf<AiStatus>(AiStatus.NotInstalled); private set
    /** Modo efetivamente em uso pela sessão aberta (nunca "finge" IA). */
    var activeMode by mutableStateOf(DmMode.GUIADO); private set
    var modeNotice by mutableStateOf<String?>(null); private set
    var lastFallback by mutableStateOf<String?>(null); private set
    var download by mutableStateOf<DownloadProgress?>(null); private set
    var modelWork by mutableStateOf<Pair<String, Float>?>(null); private set
    var modelTest by mutableStateOf<String?>(null); private set
    var uiTick by mutableStateOf(0); private set

    private var session: GameSession? = null
    private var llm: LlamaNative? = null
    private var pollJob: Job? = null
    /** Estado que a tela já mostrou nesta ação (para não animar o mesmo dado duas vezes). Só durante uma ação. */
    @Volatile private var shownState: CampaignState? = null

    init {
        refreshAi()
        refreshCampaigns()
        if (models.downloadId >= 0) watchDownload()
        ambience()
    }

    /**
     * Ambiente de terror: de tempos em tempos (entre 35 s e 1 min e meio, sem hora certa), um som baixinho de um lado só
     * — alguém respirando, um rangido, uma gota, um sino longe. Só durante uma cena (não no combate nem no final),
     * com os efeitos ligados e o app na tela. É só som: não muda nada no jogo nem no diário.
     */
    private fun ambience() = viewModelScope.launch {
        val rnd = kotlin.random.Random(System.nanoTime())
        var last: String? = null
        while (isActive) {
            delay(rnd.nextLong(35_000, 95_000))
            if (!audio.ambientOn || !audio.effectsOn || !audio.isForeground || narrator.speaking) continue
            if (screen == Screen.Home || screen == Screen.NewCampaign) {
                val sound = if (screen == Screen.Home) "lareira" else "chuva"
                audio.sfx(sound, 0.42f, pan = if (screen == Screen.Home) -0.22f else 0.22f)
                continue
            }
            if (screen != Screen.Game) continue
            val v = view ?: continue
            if (v.prologuePending || !audio.effectsOn || narrator.speaking) continue
            val scene = content.scene(v.sceneId)
            val local = when {
                "taverna" in scene.image || scene.location == "acampamento" -> listOf("lareira", "rangido")
                scene.location in setOf("cais", "praia", "travessia", "passadico") -> listOf("ondas", "rangido")
                scene.location in setOf("toca_funda", "monte", "gruta_eco") -> listOf("gotejar", "rangido")
                else -> emptyList()
            }
            val cycle = when {
                content.lucidez && v.dark -> listOf("sussurro", "respiracao")
                scene.location in setOf("vila", "praia", "cais", "passadico", "leito") -> if (v.dark) listOf("rangido", "ondas") else listOf("ondas")
                scene.location in setOf("pedravau", "estrada", "encruzilhada", "bosque") -> if (v.dark) listOf("rangido") else listOf("chuva")
                else -> emptyList()
            }
            val candidates = ((content.sceneAmbience[v.sceneId].orEmpty() + local).ifEmpty { content.ambientSfx.toList() } + cycle).distinct()
            val pool = candidates.filter { it != last }.ifEmpty { candidates }
            if (pool.isEmpty() || v.phase != Phase.CENA || busy != null || !audio.isForeground) continue
            val name = pool[rnd.nextInt(pool.size)]
            last = name
            audio.sfx(name, (if (v.dark) rnd.nextDouble(0.21, 0.40) else rnd.nextDouble(0.3, 0.55)).toFloat(), pan = (if (rnd.nextBoolean()) 1 else -1) * rnd.nextDouble(0.5, 1.0).toFloat())
        }
    }

    // ------------------------------------------------------------------ campanhas
    fun refreshCampaigns() {
        viewModelScope.launch { campaigns = withContext(worker) { listAndUnlock() } }
    }

    var recap by mutableStateOf<SessionRecap?>(null)
        private set

    fun dismissRecap() { recap = null }

    fun resumeCampaign(id: String) = launchWork("Abrindo campanha…") {
        val state = store.load(id)
        val adventure = Campaigns.byId(state.contentId)
        if (adventure != null && !state.prologuePending && state.phase != Phase.FIM &&
            System.currentTimeMillis() - state.updatedAt >= 30 * 60_000L) {
            recap = adventure.sessionRecap(state)
        } else openCampaignNow(id)
    }

    fun openCampaign(id: String) = launchWork("Abrindo campanha…") { openCampaignNow(id) }

    private fun openCampaignNow(id: String) {
        val st = store.load(id)
        // trocar de aventura com a tela ainda mostrando a campanha anterior procuraria a cena antiga na aventura nova
        if (view != null && view?.contentId != st.contentId) { session = null; view = null }
        content = Campaigns.byId(st.contentId) ?: adventures.first()
        val s = GameSession(engine, st, masterFor(st), ::persist)
        session = s
        attach(s)
        if (st.log.none { it.kind == LogKind.NARRACAO }) s.redescribeScene()
        screen = Screen.Game
    }

    fun createCampaign(name: String, drafts: List<CharacterDraft>, dm: DmMode, priorEnding: String? = null) = launchWork("Preparando a aventura…") {
        if (!unlocked(content)) throw RuleViolation("Termine o capítulo anterior para começar esta aventura.")
        val solo = drafts.size == 1
        val chars = drafts.map { it.build(solo) }
        val (st, events) = engine.newCampaign(name.ifBlank { content.title }, chars, dm, priorEnding = priorEnding)
        val s = GameSession(engine, st, masterFor(st), ::persist)
        session = s
        attach(s)
        screen = Screen.Game
        s.start(events)
    }

    /**
     * Botão do epílogo: abre o capítulo seguinte se ele já foi começado; senão, prepara a tela
     * de continuação com os heróis desta história.
     */
    fun continueStory(prevId: String) = launchWork("Abrindo o próximo capítulo…") {
        val prev = store.load(prevId)
        val sequel = sequelOf(prev.contentId) ?: throw RuleViolation("Esta história não tem continuação nesta versão do app.")
        requireFinished(prev)
        val next = prev.sequelId
        if (next != null && store.exists(next)) { openCampaignNow(next); return@launchWork }
        if (next != null) { prev.sequelId = null; store.save(prev) } // o save do capítulo seguinte foi apagado: pode começar de novo
        narrator.skip(); audio.cancelScheduledSfx(); diceQueue.clear()
        session = null; view = null
        content = sequel
        continuing = prev
        screen = Screen.NewCampaign
    }

    /** Começa o capítulo seguinte com os heróis da história anterior (menos os deixados para trás) e os recém-chegados. */
    fun continueCampaign(name: String, newcomers: List<CharacterDraft>, dm: DmMode, drop: Set<String>) = launchWork("Preparando o novo capítulo…") {
        val prev = store.load(continuing?.id ?: throw RuleViolation("Nenhuma história para continuar."))
        requireFinished(prev)
        val total = prev.characters.count { it.id !in drop } + newcomers.size
        val chars = newcomers.map { it.build(total == 1) }
        val (st, events) = engine.continueFrom(prev, name.ifBlank { content.title }, chars, dm, drop = drop)
        // o capítulo novo é gravado antes do vínculo na história anterior: se o app cair no meio,
        // o botão do epílogo vê que o save não existe e deixa começar de novo
        store.save(st)
        store.save(prev)
        continuing = null
        val s = GameSession(engine, st, masterFor(st), ::persist)
        session = s
        attach(s)
        screen = Screen.Game
        s.start(events)
    }

    fun deleteCampaign(id: String) = launchWork("Excluindo…") { store.delete(id); campaigns = listAndUnlock() }

    fun closeCampaign() {
        narrator.skip(); diceQueue.clear()
        session = null; view = null
        screen = Screen.Home
        refreshCampaigns()
    }

    private fun requireFinished(prev: CampaignState) {
        if (!prev.hasValidEnding()) throw RuleViolation("A história ainda não terminou.")
        rememberEndings(listOf(prev.contentId))
    }

    private fun persist(s: CampaignState) {
        store.save(s)
        if (s.hasValidEnding()) rememberEndings(listOf(s.contentId))
    }

    private fun attach(s: GameSession) {
        s.onPartial = { txt -> streaming = txt }
        s.beforeNarration = { revealDice(s) }
        activeMode = s.mode
    }

    /** Escolhe o mestre. Se a campanha prefere IA mas o modelo não está disponível, usa o guiado E AVISA. */
    private fun masterFor(st: CampaignState): GameMaster {
        modeNotice = null
        if (st.dmPreference != DmMode.IA) return GuidedMaster()
        val err = ensureAiLoaded()
        return if (err == null) AiMaster(llm!!) else {
            modeNotice = "Mestre IA indisponível ($err). Esta sessão usa o MESTRE GUIADO, com textos prontos."
            GuidedMaster()
        }
    }

    fun setDmPreference(mode: DmMode) = launchWork(if (mode == DmMode.IA) "Carregando o Mestre IA…" else "Trocando de mestre…") {
        val s = session ?: return@launchWork
        s.state.dmPreference = mode
        val m = masterFor(s.state)
        s.switchMaster(m)
        activeMode = m.mode
    }

    fun setPassDevice(on: Boolean) = launchWork(null) { session?.let { it.state.passDeviceScreen = on; it.save() } }
    fun setAutoRotate(on: Boolean) = launchWork(null) { session?.let { it.state.autoRotate = on; it.save() } }

    // ------------------------------------------------------------------ ações de jogo
    fun choose(id: String) = act("O mestre está narrando…") { it.choose(id) }
    /** Fim do prefácio: para a leitura em voz (se ainda estiver lendo) e começa a primeira cena. */
    fun beginJourney() { narrator.skip(); act("O mestre está narrando…") { it.beginJourney() } }
    fun roll(manual: List<Int>?, rollerId: String?) = act("Rolando…") { it.roll(manual, rollerId) }
    fun freeAction(text: String) = act("O mestre está pensando…") { s -> s.freeAction(text)?.let { message = it } }
    fun respondRoad(id: String, accept: Boolean) = act("Resolvendo o encontro…") { it.respondRoad(id, accept) }
    fun observeWatch(scene: String) = act("Observando…") { it.observeWatch(scene) }
    fun waitHalfHour() = act("Esperando…") { it.waitHalfHour() }
    fun civic(action: CivicAction, scene: String) = act("Atualizando a região…") { it.civic(action, scene) }
    fun timedTask() = act("Resolvendo entrega…") { it.timedTask() }
    fun acquireRelic(id: String) = act("Obtendo relíquia…") { it.acquireRelic(id) }
    fun changeRelic(hero: String, id: String, recipient: String? = null) = act("Atualizando ficha…") { it.changeRelic(hero, id, recipient) }
    fun inviteAlly(npc: String) = act("Convidando…") { it.inviteAlly(npc) }
    fun dismissAlly() = act("Despedindo-se…") { it.dismissAlly() }
    fun askFavor(npc: String, favor: Favor) = act("Conversando…") { it.askFavor(npc, favor) }
    fun talkTopic(npc: String, topic: String) = act("Conversando…") { it.talkTopic(npc, topic) }
    fun talkFree(npc: String, text: String) = act("Conversando…") { it.talkFree(npc, text) }
    fun combat(action: CombatAction, manual: List<Int>? = null) = act("Resolvendo…") { it.combatAct(action, manual) }
    fun finishCombat() = act("O mestre está narrando…") { it.finishCombat() }
    fun setActive(index: Int) = act(null) { it.setActive(index) }
    fun spendPoint(charId: String, a: Attr) = act(null) { s -> if (!s.spendAttrPoint(charId, a)) message = "Não foi possível aumentar (máximo 20)." }
    fun redescribe() = act("O mestre está narrando…") { it.redescribeScene() }

    fun d20Needed(action: CombatAction): Int = view?.let { runCatching { engine.combat.d20Needed(it.deepCopy(), action) }.getOrDefault(0) } ?: 0

    private fun act(label: String?, block: (GameSession) -> Unit) {
        val s = session ?: return
        if (busy != null) return
        launchWork(label, feedback = true) { block(s) }
    }

    private fun launchWork(label: String?, feedback: Boolean = false, block: suspend () -> Unit) {
        if (busy != null && label != null) return
        busy = label ?: ""
        val prev = view
        val prevActive = view?.activeCharacter?.playerName
        val prevSeq = view?.logSeq ?: 0
        shownState = prev
        viewModelScope.launch {
            val err = withContext(worker) {
                try { block(); null }
                catch (e: RuleViolation) { e.message }
                catch (e: BackupException) { e.message }
                catch (e: IllegalArgumentException) { e.message }
                catch (t: Throwable) { "Erro inesperado: ${t.message ?: t.javaClass.simpleName}" }
            }
            val s = session
            val snap = if (s != null) withContext(worker) { s.state.deepCopy() } else null
            if (s != null && snap != null) {
                view = snap
                lastFallback = s.lastFallback
                activeMode = s.mode
                val newLevels = withContext(worker) { s.pendingLevelUps.toList().also { s.pendingLevelUps.clear() } }
                levelUps.addAll(newLevels)
                val base = shownState ?: prev
                if (feedback && base != null && base.id == snap.id) runCatching { feedback(base, snap, newLevels.isNotEmpty()) }
                val newActive = snap.activeCharacter
                // "passe o aparelho" só quando a vez muda dentro da mesma campanha (não ao abrir outra)
                if (snap.passDeviceScreen && prev?.id == snap.id && prevActive != null && newActive.playerName != prevActive && snap.phase != Phase.FIM) passTo = newActive
                val spoken = snap.log.filter { it.id > prevSeq && (it.commentary != null || it.kind == LogKind.NARRACAO || it.kind == LogKind.NPC || it.kind == LogKind.VISAO) }.map { entry ->
                    when (entry.kind) {
                        LogKind.VISAO -> SpeechPart("Só ${entry.speaker ?: "uma pessoa do grupo"} percebe isso. ${entry.text}", false)
                        // fala de NPC leva o gênero de quem fala, para a voz casar com o personagem
                        LogKind.NPC -> SpeechPart(entry.commentary ?: entry.text, true,
                            content.npcs.firstOrNull { it.name == entry.speaker }?.voice ?: VoiceGender.NEUTRO)
                        else -> SpeechPart(entry.commentary ?: entry.text, false)
                    }
                }
                if (spoken.isNotEmpty()) narrator.speakParts(spoken)
            }
            streaming = ""
            shownState = null
            busy = null
            uiTick++
            if (err != null) message = err
        }
    }

    /**
     * Dado primeiro, mestre depois. A sessão chama isto (na linha do motor) quando o motor já decidiu a rolagem e
     * ANTES de pedir o texto ao mestre: a tela mostra o resultado, o dado gira e para no valor, e só então o mestre
     * (IA ou roteiro) começa a escrever. Assim ninguém vê a narração do resultado com o dado ainda girando.
     * Não muda nada no jogo: o valor já está decidido e é o que a IA vai receber.
     */
    private fun revealDice(s: GameSession) {
        val base = shownState ?: return
        if (base.id != s.state.id) return
        val mid = s.state.deepCopy()
        if (mid.diceFeed.none { it.seq > base.diceSeq && !it.byEnemy }) return
        runBlocking {
            withContext(Dispatchers.Main) {
                view = mid
                shownState = mid
                runCatching { feedback(base, mid, false) }
                busy = "O mestre está narrando…"
                // espera a animação acabar (ou o toque para pular). Sem prazo de relógio: com o app em segundo plano o
                // dado espera a volta. A fila é esvaziada ao fechar a campanha e ao encerrar o app, o que solta a espera.
                while (diceQueue.isNotEmpty()) delay(50)
            }
        }
    }

    // ------------------------------------------------------------------ dado, sons e vibração (só apresentação)
    /**
     * Compara o estado antes e depois de uma ação e toca o que aconteceu: início de combate, as rolagens do grupo
     * (no dado animado, ou só o som do resultado se a animação estiver desligada), golpes recebidos, fim do combate,
     * recompensas e subida de nível. Nada aqui muda o jogo.
     */
    private fun feedback(prev: CampaignState, snap: CampaignState, leveled: Boolean) {
        val combatStarted = prev.combat == null && snap.combat != null
        if (combatStarted) audio.sfx("inicio_combate")
        var t = if (combatStarted) 900L else 0L
        val dice = snap.diceFeed.filter { it.seq > prev.diceSeq }
        val mine = dice.filter { !it.byEnemy }
        if (audio.diceAnimation && mine.isNotEmpty()) {
            val shown = mine.take(4)
            diceQueue.addAll(shown)
            t += shown.sumOf { if (it.manual) DICE_MANUAL_MS else DICE_MS }
            mine.drop(4).forEach { e -> audio.sfxAt(t, resultSound(e)); t += 300 }
        } else mine.forEach { e -> audio.sfxAt(t, resultSound(e)); t += 350 }
        for (e in dice.filter { it.byEnemy && it.kind == DiceKind.ATAQUE }) {
            if (e.success) { audio.sfxAt(t, if (e.ranged) "flecha" else "golpe", 0.8f); audio.sfxAt(t + 120, "dano"); t += 450 }
        }
        if (dice.any { it.byEnemy && it.kind == DiceKind.ATAQUE && it.success }) audio.vibrate(longArrayOf(0, 60, 40, 60))
        val newLog = snap.log.filter { it.id > prev.logSeq }
        if (newLog.any { it.text.contains(" recupera ") && it.text.contains("PV") }) { audio.sfxAt(t, "cura"); t += 400 }
        val outcome = snap.combat?.outcome
        if (outcome != null && prev.combat?.outcome == null) {
            audio.sfxAt(t, when (outcome) { CombatOutcome.VITORIA, CombatOutcome.NEGOCIACAO -> "vitoria"; CombatOutcome.DERROTA -> "derrota"; else -> "pagina" }); t += 900
        }
        val rewards = newLog.filter { it.kind == LogKind.RECOMPENSA }
        if (rewards.any { it.text.contains(" recebeu") }) { audio.sfxAt(t, "moeda"); t += 300 }
        if (rewards.any { it.text.startsWith("Nova pista") || it.text.startsWith("Mapa:") || it.text.startsWith("Nova missão") }) { audio.sfxAt(t, "pagina"); t += 300 }
        if (leveled) { audio.sfxAt(t + 200, "nivel"); audio.vibrate(longArrayOf(0, 40, 60, 40, 60, 120)) }
        // ambiente da cena nova (sino, rangido, ondas...): só na entrada, nunca na volta a uma cena igual
        if (snap.sceneId != prev.sceneId && snap.combat == null) content.sceneSfx[snap.sceneId]?.let { audio.sfxAt(250, it, 0.8f) }
        // alucinação: um sussurro ao lado, depois da narração da cena começar
        if (newLog.any { it.kind == LogKind.VISAO }) { audio.sfxAt(t + 1600, "sussurro", 0.7f); audio.vibrate(longArrayOf(0, 25, 220, 25)) }
        lucidityFeedback(prev, snap, t)
    }

    /**
     * Lucidez (aventura de terror): perder é um sussurro e o coração batendo na mão; enlouquecer de vez é um grito.
     * Só lê o estado que o motor já decidiu.
     */
    private fun lucidityFeedback(prev: CampaignState, snap: CampaignState, at: Long) {
        if (!content.lucidez) return
        val before = prev.characters.associate { it.id to it }
        var lost = false; var broke = false; var calmed = false
        for (c in snap.characters) {
            val b = before[c.id] ?: continue
            if (c.lucidez < b.lucidez || c.scars > b.scars) lost = true
            if (c.lucidez > b.lucidez && c.scars == b.scars) calmed = true
            if ((c.has(Condition.PERDIDO) && !b.has(Condition.PERDIDO)) || c.scars > b.scars) broke = true
        }
        val t = at + 300
        when {
            broke -> { audio.sfxAt(t, "susto", 0.9f); audio.sfxAt(t + 1400, "grito", 0.6f); audio.sfxAt(t + 900, "batimento"); audio.vibrate(longArrayOf(0, 70, 110, 50, 380, 70, 110, 50, 380, 70, 110, 50)) }
            lost -> { audio.sfxAt(t, "sussurro", 0.9f); audio.sfxAt(t + 200, "batimento", 0.7f); audio.vibrate(longArrayOf(0, 60, 120, 40, 420, 60, 120, 40)) }
            calmed -> audio.sfxAt(t, "pagina", 0.5f)
        }
    }

    /** Som do resultado de uma rolagem já decidida. */
    fun resultSound(e: DiceEvent): String = when {
        e.critical || (e.kind == DiceKind.TESTE && e.kept == 20 && e.success) -> "critico"
        e.fumble || (e.kind == DiceKind.TESTE && e.kept == 1 && !e.success) -> "desastre"
        e.kind == DiceKind.ATAQUE && e.success -> if (e.ranged) "flecha" else "golpe"
        e.kind == DiceKind.MAGIA && e.success -> "magia"
        e.success -> "sucesso"
        else -> "falha"
    }

    /** O dado parou: toca o resultado e vibra (pancada curta; mais forte nos extremos). */
    fun onDiceLanded(e: DiceEvent) {
        audio.sfx(resultSound(e))
        audio.vibrate(when {
            e.critical || e.kept == 20 -> longArrayOf(0, 50, 50, 50, 50, 160)
            e.fumble || e.kept == 1 -> longArrayOf(0, 220)
            else -> longArrayOf(0, 45)
        })
    }

    /** O dado começou a rolar: o "chacoalhar" na mão enquanto ele quica. */
    fun onDiceThrown() {
        audio.sfx("dado")
        audio.vibrate(longArrayOf(0, 18, 90, 14, 110, 14, 150, 12, 210, 10))
    }

    fun diceDone(e: DiceEvent) { diceQueue.remove(e) }

    // ------------------------------------------------------------------ backup
    fun exportBackup(id: String, uri: Uri) = launchWork("Exportando backup…") {
        val text = store.exportBackup(id)
        val cr = getApplication<Application>().contentResolver
        cr.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray()) } ?: throw BackupException("Não foi possível gravar o arquivo.")
        // Teste de restauração: relê o arquivo gravado e confere soma e conteúdo, sem importar.
        val back = cr.openInputStream(uri)?.use { String(it.readBytes()) } ?: throw BackupException("Não foi possível reler o backup.")
        val st = store.inspectBackup(back)
        message = "Backup salvo e conferido: \"${st.name}\" (${back.length / 1024} KB, SHA-256 ok)."
    }

    fun importBackup(uri: Uri) = launchWork("Restaurando backup…") {
        val cr = getApplication<Application>().contentResolver
        // teto generoso: backup é um JSON de campanha; arquivo gigante não pode derrubar o app por OOM
        val bytes = cr.openInputStream(uri)?.use { input ->
            val out = java.io.ByteArrayOutputStream(); val buf = ByteArray(1 shl 16)
            while (true) { val n = input.read(buf); if (n <= 0) break
                if (out.size() + n > 16 * 1024 * 1024) throw BackupException("Arquivo grande demais para ser um backup do jogo.")
                out.write(buf, 0, n) }
            out.toByteArray()
        } ?: throw BackupException("Não foi possível ler o arquivo.")
        val text = String(bytes)
        val st = store.importBackup(text)
        campaigns = listAndUnlock()
        message = "Campanha restaurada: \"${st.name}\"."
    }

    // ------------------------------------------------------------------ Mestre IA
    fun refreshAi() {
        ai = when {
            llm != null -> ai
            !models.cpuSupportsModel() -> AiStatus.Unsupported
            models.installed -> AiStatus.Installed
            else -> AiStatus.NotInstalled
        }
    }

    /** Carrega o modelo (na thread do motor). Devolve o motivo se não for possível. */
    private fun ensureAiLoaded(): String? {
        if (llm != null) return null
        if (!models.cpuSupportsModel()) return "processador incompatível".also { ai = AiStatus.Unsupported }
        if (!models.installed) return "modelo não instalado".also { ai = AiStatus.NotInstalled }
        ai = AiStatus.Loading
        val t0 = System.currentTimeMillis()
        return try {
            val threads = Runtime.getRuntime().availableProcessors().let { (it - 2).coerceIn(2, 4) }
            llm = LlamaNative.open(models.file.absolutePath, threads, 4096, "Qwen2.5 1.5B")
            ai = AiStatus.Ready("Qwen2.5 1.5B", System.currentTimeMillis() - t0, null)
            null
        } catch (t: Throwable) {
            val r = t.message ?: t.javaClass.simpleName
            ai = AiStatus.Failed(r)
            r
        }
    }

    /** Teste do modelo: gera uma frase curta e mede a velocidade. Mostra o texto REAL gerado. */
    fun testModel() = launchWork("Testando o Mestre IA…") {
        modelTest = null
        val err = ensureAiLoaded()
        if (err != null) { modelTest = "Falhou: $err"; return@launchWork }
        val t0 = System.nanoTime()
        var pieces = 0
        val out = llm!!.generate("Você é o mestre de um RPG de fantasia. Responda em português do Brasil.",
            "Descreva em duas frases curtas um farol apagado numa vila de pescadores.", null, 80, 0.7f) { pieces++; true }
        val secs = (System.nanoTime() - t0) / 1e9
        val tps = pieces / secs
        ai = (ai as? AiStatus.Ready)?.copy(tokensPerSec = tps) ?: ai
        modelTest = out.trim() + String.format(java.util.Locale("pt", "BR"), "\n\n(%.1f s · ~%s, gerado no aparelho)", secs, speedText(tps)) +
            if (tps < 1.0) "\nEste aparelho é lento demais para o Mestre IA (cada resposta levaria minutos). Prefira o mestre guiado." else ""
    }

    fun startDownload(allowMobile: Boolean) {
        runCatching { models.startDownload(allowMobile) }.onFailure { message = "Não foi possível iniciar o download: ${it.message}"; return }
        watchDownload()
    }

    fun cancelDownload() { models.cancelDownload(); pollJob?.cancel(); download = null }

    private fun watchDownload() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (isActive) {
                val p = withContext(Dispatchers.IO) { models.progress() }
                download = p
                if (p == null) break
                if (p.status == DownloadManager.STATUS_SUCCESSFUL) {
                    download = null
                    verifyDownloaded(); break
                }
                if (p.status == DownloadManager.STATUS_FAILED) {
                    message = "O download falhou (código ${p.reason}). Verifique a conexão e o espaço livre e tente de novo."
                    models.cancelDownload(); download = null; break
                }
                delay(1000)
            }
        }
    }

    private fun verifyDownloaded() = launchWork("Conferindo o arquivo (SHA-256)…") {
        modelWork = "Conferindo integridade" to 0f
        val err = models.finishDownload { modelWork = "Conferindo integridade" to it }
        modelWork = null
        refreshAi()
        message = err ?: "Modelo instalado e conferido. O Mestre IA agora funciona sem internet."
    }

    fun importModel(uri: Uri) = launchWork("Importando o modelo…") {
        modelWork = "Copiando e conferindo" to 0f
        val err = models.importFrom(uri) { modelWork = "Copiando e conferindo" to it }
        modelWork = null
        refreshAi()
        message = err ?: "Modelo importado e conferido."
    }

    fun deleteModel() = launchWork("Removendo o modelo…") {
        llm?.close(); llm = null
        session?.let { s -> if (s.mode == DmMode.IA) { s.switchMaster(GuidedMaster()); activeMode = DmMode.GUIADO } }
        models.delete()
        modelTest = null
        refreshAi()
        message = "Modelo removido. As campanhas continuam no mestre guiado."
    }

    override fun onCleared() {
        diceQueue.clear()   // solta uma ação que esteja esperando o dado sair da tela
        narrator.release()
        audio.release()
        llm?.close()
        worker.close()
    }
}

/** Velocidade legível também em aparelhos muito lentos (ex.: "0,02 tokens/s"). */
/** Duração do dado animado (rolar + mostrar o resultado) e do dado físico (só mostrar). */
const val DICE_MS = 2700L
const val DICE_MANUAL_MS = 1100L

fun speedText(tps: Double): String = String.format(java.util.Locale("pt", "BR"), if (tps < 1.0) "%.2f tokens/s" else "%.1f tokens/s", tps)
