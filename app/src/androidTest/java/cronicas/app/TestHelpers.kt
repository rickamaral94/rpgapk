package cronicas.app

import android.util.Log
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.rules.ActivityScenarioRule
import cronicas.engine.*

typealias Rule = AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>

const val TAG = "CronicasTeste"
fun say(msg: String) { Log.i(TAG, msg); println(msg) }

val Rule.vm: GameViewModel get() = ViewModelProvider(activity)[GameViewModel::class.java]

/** Espera o motor terminar (o emulador sem aceleração é lento). */
fun Rule.idle(timeout: Long = 300_000) {
    waitUntil(timeout) { vm.busy == null }
    // o dado animado se fecha sozinho em ~2 s; os testes esperam ele sumir antes do próximo toque
    waitUntil(timeout) { vm.diceQueue.isEmpty() }
    waitForIdle()
}

/**
 * Campanhas inteiras jogadas pelo ViewModel: desliga o dado animado, a música e os efeitos durante [block] e religa no fim.
 * O emulador sem aceleração faz tudo em software (até a mixagem de áudio); com música tocando por toda uma campanha
 * a tela às vezes não fica ociosa dentro do prazo do teste. O som é testado à parte em E_DadoMusicaSomTest.
 */
fun Rule.withoutDiceAnimation(block: () -> Unit) {
    val a = vm.audio
    val was = a.diceAnimation
    runOnUiThread { a.updateDiceAnimation(false) }
    try { withoutMusic(block) } finally { runOnUiThread { a.updateDiceAnimation(was) } }
}

/** Desliga música e efeitos durante [block] e religa no fim (o dado animado continua como estava). */
fun Rule.withoutMusic(block: () -> Unit) {
    val a = vm.audio
    val was = a.musicOn to a.effectsOn
    runOnUiThread { a.updateMusicOn(false); a.updateEffectsOn(false) }
    try { block() } finally { runOnUiThread { a.updateMusicOn(was.first); a.updateEffectsOn(was.second) } }
}

/**
 * O elemento está na tela? Se o Compose não fica ocioso dentro do prazo do Espresso (emulador lento, tela ocupada),
 * responde "ainda não" e deixa o waitUntil de quem chamou decidir quanto esperar: um travamento de verdade
 * ainda falha no fim desse prazo.
 */
fun Rule.has(tag: String) = try {
    onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
} catch (e: androidx.compose.ui.test.junit4.android.ComposeNotIdleException) {
    Log.i("CronicasTeste", "tela ainda ocupada esperando '$tag'")
    false
}
fun Rule.hasText(t: String) = onAllNodes(androidx.compose.ui.test.hasText(t, substring = true)).fetchSemanticsNodes().isNotEmpty()

fun Rule.waitTag(tag: String, timeout: Long = 120_000) = waitUntil(timeout) { has(tag) }

fun Rule.click(tag: String) {
    waitTag(tag)
    // rola até o elemento quando ele está numa coluna rolável (um clique fora da tela se perde)
    runCatching { onNodeWithTag(tag).performScrollTo() }
    waitForIdle()
    onNodeWithTag(tag).performClick()
    waitForIdle()
}

/** Clica num elemento que pode estar fora da tela na lista da cena. */
fun Rule.clickInScene(tag: String) = clickInList("lista_cena", tag)

/** Espera um elemento aparecer na lista da cena (rolando até ele: a LazyColumn só compõe o que está perto da tela). */
fun Rule.waitInScene(tag: String, timeout: Long = 60_000) {
    waitTag("lista_cena")
    waitUntil(timeout) { runCatching { onNodeWithTag("lista_cena").performScrollToNode(hasTestTag(tag)) }.isSuccess }
    onNodeWithTag(tag).assertExists()
}

/** Clica num elemento de uma LazyColumn (que só compõe o que está perto da tela). */
fun Rule.clickInList(list: String, tag: String) {
    waitTag(list)
    onNodeWithTag(list).performScrollToNode(hasTestTag(tag))
    waitForIdle()
    // o painel de ações é um item alto: garante que o próprio botão esteja visível antes de clicar
    runCatching { onNodeWithTag(tag).performScrollTo() }
    waitForIdle()
    onNodeWithTag(tag).performClick()
    waitForIdle()
}

fun Rule.type(tag: String, text: String) {
    waitTag(tag)
    runCatching { onNodeWithTag(tag).performScrollTo() }
    onNodeWithTag(tag).performTextClearance()
    onNodeWithTag(tag).performTextInput(text)
    waitForIdle()
    hideKeyboard()
}

/** Fecha o teclado e tira o foco do campo: com o teclado aberto o emulador lento às vezes não fica ocioso a tempo. */
fun Rule.hideKeyboard() {
    runOnUiThread {
        val w = activity.window
        activity.getSystemService(android.view.inputmethod.InputMethodManager::class.java)
            .hideSoftInputFromWindow(w.decorView.windowToken, 0)
        w.currentFocus?.clearFocus()
    }
    waitForIdle()
}

/** Fecha a tela "passe o aparelho" se ela estiver aberta. */
fun Rule.dismissPass() {
    if (vm.passTo != null && has("continuar_vez")) { say("passa o aparelho para ${vm.passTo?.playerName}"); click("continuar_vez") }
}

fun Rule.dismissLevelUps(): Int {
    var n = 0
    while (vm.levelUps.isNotEmpty() && has("ok_nivel")) { say("subiu de nível: ${vm.levelUps.first()}"); click("ok_nivel"); n++ }
    return n
}

/**
 * Joga pela interface: escolhe opções, rola dados e luta clicando nos botões.
 * Para quando [stop] for verdadeiro ou após [maxSteps] passos.
 */
fun Rule.playByUi(maxSteps: Int, stop: () -> Boolean) {
    val moves = mutableMapOf<String, Int>()
    var steps = 0
    while (!stop() && steps++ < maxSteps) {
        idle(); dismissPass(); dismissLevelUps()
        if (stop()) { say("playByUi: condição de parada atingida (passo $steps)"); return }
        val v = vm.view ?: return
        say("passo $steps: fase ${v.phase}, cena ${v.sceneId}, combate=${v.combat?.let { "r${it.round} vez=${vm.engine.combat.current(v)?.id} fim=${it.outcome}" }}")
        when (v.phase) {
            Phase.TESTE_PENDENTE -> { clickInScene("rolar_app"); idle() }
            Phase.COMBATE -> combatStepUi(v)
            Phase.CENA -> {
                val views = vm.engine.choiceViews(v).filter { it.available }
                val sc = v.sceneId
                val ok = views.filter { it.choice.kind != ChoiceKind.MOVER || (moves["$sc/${it.choice.id}"] ?: 0) < 2 }.ifEmpty { views }
                val pick = ok.firstOrNull { it.choice.kind !in setOf(ChoiceKind.MOVER, ChoiceKind.LUTAR, ChoiceKind.DECIDIR) }
                    ?: ok.firstOrNull { it.choice.kind == ChoiceKind.DECIDIR }
                    ?: ok.firstOrNull { it.choice.kind == ChoiceKind.MOVER && it.choice.id != "voltar" && (moves["$sc/${it.choice.id}"] ?: 0) == 0 }
                    ?: ok.firstOrNull { it.choice.kind == ChoiceKind.LUTAR } ?: ok.first()
                if (pick.choice.kind == ChoiceKind.MOVER) moves["$sc/${pick.choice.id}"] = (moves["$sc/${pick.choice.id}"] ?: 0) + 1
                say("[$sc] escolhe ${pick.choice.id}")
                clickInScene("opcao_${pick.choice.id}"); idle()
            }
            Phase.FIM -> return
        }
    }
    say("playByUi: saiu após $steps passos (stop=${stop()})")
}

fun Rule.combatStepUi(v: CampaignState) {
    val cs = v.combat ?: return
    if (cs.outcome != null) { say("combate terminou: ${cs.outcome}"); clickInScene("encerrar_combate"); idle(); return }
    val c = vm.engine.combat.currentCharacter(v) ?: return
    val target = cs.enemies.firstOrNull { it.active && vm.engine.combat.planWeaponAttack(v, c, it.uid, c.weapon).error == null }
    when {
        !cs.acted && target != null -> { say("${c.name} ataca ${target.name}"); clickInScene("atacar_${target.uid}"); idle() }
        !cs.acted && !cs.moved && cs.enemies.any { it.active } -> {
            val e = cs.enemies.first { it.active }
            say("${c.name} avança até ${e.name}")
            clickInScene("mover_perto"); click("escolha_${e.uid}"); idle()
        }
        else -> { say("${c.name} encerra o turno"); clickInScene("encerrar_turno"); idle() }
    }
}

/**
 * Campanha nova começa pelo prefácio: confere o cartão e toca em "Começar a jornada".
 * Numa campanha reaberta (ou já começada) não faz nada.
 */
fun Rule.startJourney() {
    if (vm.view?.prologuePending != true) return
    waitInScene("prefacio")
    clickInScene("comecar_jornada")
    idle()
    waitUntil(120_000) { vm.view?.prologuePending == false }
}

/**
 * Toca numa palavra sublinhada do glossário que esteja na tela e devolve o termo tocado,
 * ou null se nenhuma abriu a explicação. O toque cai no meio da primeira letra da palavra.
 */
fun Rule.tapGlossaryWord(): String? {
    val withTerms = SemanticsMatcher("texto com glossário") { it.config.contains(cronicas.app.ui.GlossaryTermsKey) }
    val nodes = onAllNodes(withTerms).fetchSemanticsNodes()
    for (i in nodes.indices) {
        val node = onAllNodes(withTerms)[i]
        val sn = node.fetchSemanticsNode()
        val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        sn.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        val layout = layouts.firstOrNull() ?: continue
        val hit = Glossary.find(layout.layoutInput.text.text, vm.content.glossary).firstOrNull() ?: continue
        val box = layout.getBoundingBox(hit.start)
        // só toca se a letra estiver dentro da parte visível do texto
        val visible = sn.boundsInWindow
        val p = androidx.compose.ui.geometry.Offset(box.center.x, box.center.y)
        if (sn.positionInWindow.y + p.y !in visible.top..visible.bottom) continue
        runCatching { node.performTouchInput { click(p) } }
        waitForIdle()
        if (has("glossario_dialogo")) return hit.term.term
    }
    return null
}
