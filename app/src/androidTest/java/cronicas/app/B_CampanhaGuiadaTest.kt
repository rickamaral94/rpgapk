package cronicas.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import cronicas.engine.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Campanhas COMPLETAS no modo guiado, sem modelo instalado, dentro do app no emulador
 * (mesmas chamadas que os botões fazem no ViewModel; rolagens pelo motor, salvando a cada passo).
 * Duas rotas com finais diferentes.
 */
@RunWith(AndroidJUnit4::class)
class B_CampanhaGuiadaTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun play(name: String, players: Int, prefs: Map<String, List<String>>, dice: Int?): CampaignState {
        var end: CampaignState? = null
        rule.withoutDiceAnimation { end = playInner(name, players, prefs, dice) }
        return end!!
    }

    private fun playInner(name: String, players: Int, prefs: Map<String, List<String>>, dice: Int?): CampaignState {
        rule.idle()
        assertFalse("estes testes rodam SEM o modelo", rule.vm.models.installed)
        val drafts = (0 until players).map { CharacterDraft.pregen(it, "Jogador ${it + 1}") }
        rule.runOnUiThread { rule.vm.createCampaign(name, drafts, DmMode.GUIADO) }
        rule.waitTag("tela_jogo", 300_000); rule.idle()
        rule.startJourney()
        assertTrue(rule.has("modo_guiado"))
        val moves = mutableMapOf<String, Int>()
        var steps = 0
        while (rule.vm.view!!.phase != Phase.FIM && steps++ < 3000) {
            rule.idle()
            rule.runOnUiThread { rule.vm.passTo = null; rule.vm.levelUps.clear() }
            val v = rule.vm.view!!
            val vm = rule.vm
            rule.runOnUiThread {
                when (v.phase) {
                    Phase.TESTE_PENDENTE -> vm.roll(dice?.let { d -> List(vm.engine.pendingD20Count(v)) { d } }, null)
                    Phase.COMBATE -> combat(vm, v, dice)
                    Phase.CENA -> {
                        val views = vm.engine.choiceViews(v).filter { it.available }
                        val sc = v.sceneId
                        val ok = views.filter { it.choice.kind != ChoiceKind.MOVER || (moves["$sc/${it.choice.id}"] ?: 0) < 2 }.ifEmpty { views }
                        val pick = prefs[sc]?.firstNotNullOfOrNull { id -> ok.firstOrNull { it.choice.id == id } }
                            ?: ok.firstOrNull { it.choice.kind !in setOf(ChoiceKind.MOVER, ChoiceKind.LUTAR, ChoiceKind.DECIDIR) }
                            ?: ok.firstOrNull { it.choice.kind == ChoiceKind.DECIDIR }
                            ?: ok.firstOrNull { it.choice.kind == ChoiceKind.MOVER && it.choice.id != "voltar" && (moves["$sc/${it.choice.id}"] ?: 0) == 0 }
                            ?: ok.firstOrNull { it.choice.kind == ChoiceKind.LUTAR } ?: ok.first()
                        if (pick.choice.kind == ChoiceKind.MOVER) moves["$sc/${pick.choice.id}"] = (moves["$sc/${pick.choice.id}"] ?: 0) + 1
                        vm.choose(pick.choice.id)
                    }
                    Phase.FIM -> {}
                }
            }
        }
        rule.idle()
        val end = rule.vm.view!!
        say("[$name] final ${end.endingId} em $steps passos; níveis ${end.characters.map { it.level }}")
        assertEquals(Phase.FIM, end.phase)
        assertTrue("narração toda do roteiro (nenhuma IA simulada)", end.log.none { it.source == Source.IA })
        // o save em disco tem o mesmo final
        assertEquals(end.endingId, rule.vm.store.load(end.id).endingId)
        rule.waitInScene("epilogo")
        say("[$name] epílogo visível na tela")
        return end
    }

    private fun combat(vm: GameViewModel, v: CampaignState, dice: Int?) {
        val cs = v.combat!!
        if (cs.outcome != null) { vm.finishCombat(); return }
        val c = vm.engine.combat.currentCharacter(v) ?: return
        val target = cs.enemies.firstOrNull { it.active && vm.engine.combat.planWeaponAttack(v, c, it.uid, null).error == null }
        val a: CombatAction = when {
            !cs.acted && target != null -> CombatAction.Attack(target.uid)
            !cs.acted && !cs.moved -> CombatAction.Move(Zone.PERTO, cs.enemies.first { it.active }.uid)
            else -> CombatAction.EndTurn
        }
        val n = vm.d20Needed(a)
        vm.combat(a, if (dice != null && n > 0) List(n) { dice } else null)
    }

    @Test fun finalDaLuz_solo() {
        val end = play("Guiada Luz", 1, mapOf("a3_decisao" to listOf("reacender"), "a3_confronto" to listOf("lutar_quina", "escapar")), dice = 18)
        assertEquals("fim_luz", end.endingId)
    }

    @Test fun finalVendido_tresJogadores() {
        val prefs = mapOf(
            "a1_chegada" to listOf("aceitar"),
            "a1_vila" to listOf("ir_casa", "ir_passadico"),
            "a1_casa" to listOf("acalmar", "voltar"),
            "a1_farol" to listOf("lutar"),
            "a1_farol_topo" to listOf("descer"),
            "a1_conselho" to listOf("fim_ato1"),
            "a2_encruzilhada" to listOf("ir_salinas", "ir_arquivo", "preparar"),
            "a2_salinas" to listOf("ouvir_quina", "aceitar_acordo", "voltar"),
            "a2_arquivo" to listOf("voltar"),
            "a2_noite_bruma" to listOf("defender_aliados", "defender"),
            "a3_descida" to listOf("alcapao", "nadar"),
            "a3_porta" to listOf("cantar", "forcar"),
            "a3_confronto" to listOf("lutar_taren"),
            "a3_decisao" to listOf("vender"),
        )
        val end = play("Guiada Venda", 3, prefs, dice = 20)
        assertEquals("fim_vendida", end.endingId)
    }

    @Test fun falhandoTudo_naoTrava() {
        val end = play("Guiada Falhas", 2, emptyMap(), dice = 1)
        assertNotNull(end.endingId)
    }
}
