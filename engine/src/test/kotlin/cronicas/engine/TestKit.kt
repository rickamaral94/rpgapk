package cronicas.engine

import cronicas.engine.campaign.Campaigns
import cronicas.engine.campaign.FarolCampaign
import java.io.File
import java.nio.file.Files

object TestKit {
    val content = FarolCampaign.content
    val all = Campaigns.all

    fun party(n: Int, content: CampaignContent = this.content): List<Character> = (0 until n).map { i ->
        CharacterDraft.pregen(i, "Jogador ${i + 1}", content).build(solo = n == 1, id = "pc$i")
    }

    fun tempDir(): File = Files.createTempDirectory("cronicas").toFile()

    /** Sessão nova. Com [prologo] = false (o padrão nos testes de regras), o prefácio é lido e a jornada já começa. */
    fun newSession(n: Int = 2, seed: Long = 1, master: GameMaster = GuidedMaster(), store: SaveStore? = null, content: CampaignContent = this.content, prologo: Boolean = false): GameSession {
        val engine = GameEngine(content, DefaultRng(seed))
        val (state, ev) = engine.newCampaign("Teste", party(n, content), master.mode, id = "camp-$seed-$n")
        val session = GameSession(engine, state, master) { st -> store?.save(st) }
        session.start(ev)
        if (!prologo && state.prologuePending) session.beginJourney()
        return session
    }
}

/**
 * Jogador automático usado nos testes de campanha completa.
 * @param prefs preferências de escolha por cena (ids em ordem). Sem preferência: primeira opção útil.
 * @param dice valor de dado físico a informar (null = rolar no app).
 */
class Bot(
    private val session: GameSession,
    private val prefs: Map<String, List<String>> = emptyMap(),
    private val dice: Int? = null,
    private val random: kotlin.random.Random? = null,
    private val freeActions: Map<String, String> = emptyMap(),
    private val log: (String) -> Unit = {},
    /** Conversas (npc, tópico) a ter uma vez ao entrar em cada cena. */
    private val talks: Map<String, List<Pair<String, String>>> = emptyMap(),
) {
    private val talked = mutableSetOf<String>()
    private val moveCount = mutableMapOf<String, Int>()
    private val freeDone = mutableSetOf<String>()
    var steps = 0
        private set
    val scenesSeen = mutableListOf<String>()

    private val s get() = session.state
    private val e get() = session.engine

    private fun manual(n: Int): List<Int>? = dice?.let { d -> List(n) { d } }

    fun play(maxSteps: Int = 3000): String? {
        while (s.phase != Phase.FIM && steps < maxSteps) {
            steps++
            when (s.phase) {
                Phase.TESTE_PENDENTE -> session.roll(manual(e.pendingD20Count(s)))
                Phase.COMBATE -> combatStep()
                Phase.CENA -> sceneStep()
                Phase.FIM -> {}
            }
        }
        return s.endingId
    }

    private fun sceneStep() {
        val sc = s.sceneId
        if (scenesSeen.lastOrNull() != sc) { scenesSeen += sc; log("[cena] $sc") }
        talks[sc]?.firstOrNull { (n, t) -> "$n/$t" !in talked }?.let { (n, t) ->
            talked += "$n/$t"; log("[conversa] $n/$t"); session.talkTopic(n, t); return
        }
        freeActions[sc]?.let { text ->
            if (sc !in freeDone) { freeDone += sc; log("[ação livre] $text"); session.freeAction(text)?.let { log("  -> $it") }; return }
        }
        val views = e.choiceViews(s).filter { it.available }
        check(views.isNotEmpty()) { "Beco sem saída na cena $sc" }
        val pick = choosePick(sc, views)
        if (pick.choice.kind == ChoiceKind.MOVER) moveCount["$sc/${pick.choice.id}"] = (moveCount["$sc/${pick.choice.id}"] ?: 0) + 1
        log("  escolhe ${pick.choice.id}")
        session.choose(pick.choice.id)
    }

    private fun usable(sc: String, v: ChoiceView): Boolean =
        v.choice.kind != ChoiceKind.MOVER || (moveCount["$sc/${v.choice.id}"] ?: 0) < 2

    private fun choosePick(sc: String, views: List<ChoiceView>): ChoiceView {
        val ok = views.filter { usable(sc, it) }.ifEmpty { views }
        if (random != null) return ok[random.nextInt(ok.size)]
        prefs[sc]?.forEach { id -> ok.firstOrNull { it.choice.id == id }?.let { return it } }
        // sem preferência: ações (não movimento) primeiro, depois movimentos novos, por último "voltar"
        return ok.firstOrNull { it.choice.kind != ChoiceKind.MOVER && it.choice.kind != ChoiceKind.LUTAR && it.choice.kind != ChoiceKind.DECIDIR }
            ?: ok.firstOrNull { it.choice.kind == ChoiceKind.DECIDIR }
            ?: ok.firstOrNull { it.choice.kind == ChoiceKind.MOVER && it.choice.id != "voltar" && (moveCount["$sc/${it.choice.id}"] ?: 0) == 0 }
            ?: ok.firstOrNull { it.choice.kind == ChoiceKind.LUTAR }
            ?: ok.first()
    }

    private var combatActions = 0

    private fun combatStep() {
        val cs = s.combat!!
        if (cs.outcome != null) { log("  combate: ${cs.outcome}"); combatActions = 0; session.finishCombat(); return }
        val c = e.combat.currentCharacter(s) ?: error("sem personagem na vez")
        combatActions++
        if (combatActions > 400) { act(CombatAction.Flee); if (s.combat?.outcome == null) act(CombatAction.Surrender); return }
        val enemy = cs.enemies.firstOrNull { it.active } ?: return
        val down = s.characters.firstOrNull { it.isDown }
        val abil = Calc.abilities(c).map { it.id }.toSet()
        try {
            when {
                down != null && "toque_restaurador" in abil && (c.resources[Resource.GRACA] ?: 0) > 0 && !cs.acted ->
                    act(CombatAction.UseAbility("toque_restaurador", listOf(down.id)))
                (c.clazz == "arcanista" || c.clazz == "mago") && !cs.acted -> act(CombatAction.UseAbility("dardo_arcano", listOf(enemy.uid)))
                c.clazz == "feiticeiro" && !cs.acted -> act(CombatAction.UseAbility("raio_de_fogo", listOf(enemy.uid)))
                else -> {
                    val w = Rules.item(c.weapon)
                    if (w.arma == WeaponKind.CORPO && !cs.moved && (e.combat.zoneOf(cs, c) != Zone.PERTO || cs.enemies.none { it.active && it.zone == Zone.PERTO }))
                        act(CombatAction.Move(Zone.PERTO, enemy.uid))
                    if (s.combat?.outcome == null && !cs.acted) {
                        val target = cs.enemies.firstOrNull { it.active && e.combat.planWeaponAttack(s, c, it.uid, null).error == null }
                        if (target != null) act(CombatAction.Attack(target.uid))
                    }
                }
            }
        } catch (ex: RuleViolation) { log("  (regra: ${ex.message})") }
        if (s.combat != null && s.combat!!.outcome == null && e.combat.currentCharacter(s)?.id == c.id) act(CombatAction.EndTurn)
    }

    private fun act(a: CombatAction) {
        val n = e.combat.d20Needed(s, a)
        session.combatAct(a, if (n > 0) manual(n) else null)
    }
}
