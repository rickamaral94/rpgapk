package cronicas.app

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import cronicas.engine.*
import cronicas.engine.campaign.Brisa2Campaign
import cronicas.engine.campaign.FarolCampaign
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Capítulo 2 da Luz de Brisaleira no app, modo guiado, sem modelo:
 * termina o capítulo 1, toca em "Continuar a história", leva os heróis e um recém-chegado,
 * reabre o capítulo 2 pelo epílogo do 1 sem duplicar nada, e joga o capítulo 2 até o fim.
 * Também começa o capítulo 2 do zero escolhendo o final do capítulo 1.
 */
@RunWith(AndroidJUnit4::class)
class J_ContinuacaoTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    /** Joga a campanha aberta até o fim, pelo ViewModel (as mesmas chamadas dos botões). */
    private fun playToEnd(prefs: Map<String, List<String>>, dice: Int?): CampaignState {
        rule.idle() // um toque com o app ocupado ("Abrindo…") é ignorado, como na tela de verdade
        rule.startJourney()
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
                    Phase.COMBATE -> {
                        val cs = v.combat!!
                        if (cs.outcome != null) vm.finishCombat() else vm.engine.combat.currentCharacter(v)?.let { c ->
                            val target = cs.enemies.firstOrNull { it.active && vm.engine.combat.planWeaponAttack(v, c, it.uid, null).error == null }
                            val a: CombatAction = when {
                                !cs.acted && target != null -> CombatAction.Attack(target.uid)
                                !cs.acted && !cs.moved -> CombatAction.Move(Zone.PERTO, cs.enemies.first { it.active }.uid)
                                else -> CombatAction.EndTurn
                            }
                            val n = vm.d20Needed(a)
                            vm.combat(a, if (dice != null && n > 0) List(n) { dice } else null)
                        }
                    }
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
        assertEquals(Phase.FIM, end.phase)
        assertTrue("narração toda do roteiro (nenhuma IA simulada)", end.log.none { it.source == Source.IA })
        return end
    }

    @Test fun combateVisual() = rule.withoutDiceAnimation {
        val vm = rule.vm
        rule.idle()
        rule.runOnUiThread {
            vm.selectAdventure(FarolCampaign.ID)
            vm.createCampaign("Combate", listOf(CharacterDraft.pregen(0, "Teste")), DmMode.GUIADO)
        }
        rule.waitTag("tela_jogo"); rule.idle()
        rule.startJourney(); rule.idle()
        for (choice in listOf("aceitar", "ir_taverna", "briga")) {
            rule.runOnUiThread { vm.choose(choice) }
            rule.idle()
        }
        rule.waitInScene("cena_combate")
        val seq = vm.view!!.logSeq
        rule.clickInScene("alternar_mesa")
        rule.waitInScene("mesa_tatica")
        assertEquals(seq, vm.view!!.logSeq)
        rule.clickInScene("alternar_mesa")
        rule.waitInScene("cena_combate")
        rule.runOnUiThread { vm.combat(CombatAction.Dodge) }
        rule.idle()
        rule.waitInScene("narracao_combate")
        assertTrue(rule.hasText("observa o próximo golpe"))
    }

    @Test fun retomada() = rule.withoutMusic {
        val vm = rule.vm
        rule.idle()
        rule.runOnUiThread {
            vm.selectAdventure(FarolCampaign.ID)
            vm.createCampaign("Retomada", listOf(CharacterDraft.pregen(0, "Teste")), DmMode.GUIADO)
        }
        rule.waitTag("tela_jogo"); rule.idle()
        rule.startJourney(); rule.idle()
        val saved = vm.view!!.deepCopy()
        rule.runOnUiThread { vm.closeCampaign() }
        rule.waitTag("home")
        vm.store.save(saved, System.currentTimeMillis() - 31 * 60_000L)
        rule.runOnUiThread { vm.resumeCampaign(saved.id) }
        rule.waitTag("voltar_cena")
        assertTrue(rule.hasText("Na última sessão"))
        rule.click("voltar_cena")
        rule.waitTag("tela_jogo"); rule.idle()
        assertEquals(saved.id, vm.view!!.id)
        assertEquals(saved.sceneId, vm.view!!.sceneId)
        assertEquals(saved.logSeq, vm.view!!.logSeq)
        val here = vm.content.scene(saved.sceneId).location
        rule.click("aba_Diário")
        rule.click("abrir_cronicas")
        rule.waitTag("cronicas_mundo")
        rule.click("cronicas_local")
        assertTrue(rule.hasText("Chegada"))
        rule.click("diario_Resumo")
        rule.click("diario_Pistas")
        assertTrue(rule.hasText("Pistas encontradas"))
        rule.click("diario_Resumo")
        rule.click("abrir_bestiario")
        assertTrue(rule.hasText("Bestiário ·"))
        rule.click("aba_Mapa")
        rule.click("ampliar_mapa")
        rule.click("local_$here")
        rule.waitTag("detalhe_$here")
        rule.click("fechar_local")
        rule.click("reduzir_mapa")
        rule.click("ponto_$here")
        rule.waitTag("detalhe_$here")
        rule.click("fechar_local")
        rule.click("aba_Cena")
        assertEquals(saved.sceneId, vm.view!!.sceneId)
        assertEquals(saved.logSeq, vm.view!!.logSeq)
    }

    @Test fun jornadas() = rule.withoutMusic {
        val root = "jornada_${FarolCampaign.ID}"
        val sequel = "aventura_${Brisa2Campaign.ID}"
        rule.waitTag("home")
        rule.click("configuracoes")
        rule.waitTag("abrir_modelo")
        rule.click("abrir_som_home")
        val audio = rule.vm.audio
        val animated = audio.animatedScenes
        val ambient = audio.ambientOn
        rule.click("cenarios_animados")
        assertEquals(!animated, audio.animatedScenes)
        rule.click("sons_ambiente")
        assertEquals(!ambient, audio.ambientOn)
        rule.click("sons_ambiente")
        rule.click("cenarios_animados")
        rule.click("fechar_som")
        rule.waitTag(root)
        assertFalse(rule.has(sequel))
        rule.click(root)
        rule.onNodeWithTag(sequel).assertIsNotEnabled()
        rule.click(root)
        assertFalse(rule.has(sequel))
        rule.click("nova_campanha")
        rule.waitTag(root)
        assertFalse(rule.has(sequel))
        rule.click("usar_pronto")
        rule.click(root)
        rule.onNodeWithTag(sequel).assertIsNotEnabled()
        rule.click(root)
        assertTrue(rule.hasText("Personagens (1/4)"))
        assertFalse(rule.has(sequel))
    }

    @Test fun capitulo1ContinuaNoCapitulo2() = rule.withoutDiceAnimation {
        rule.idle()
        assertFalse("estes testes rodam SEM o modelo", rule.vm.models.installed)
        val catalog = rule.vm.adventures
        assertEquals(FarolCampaign.ID, catalog.first().id)
        assertEquals(Brisa2Campaign.ID, catalog[1].id)
        assertTrue(catalog.filter { it.continues == null }.all { rule.vm.unlocked(it) })
        if (!rule.vm.unlocked(Brisa2Campaign.content)) {
            say("Conferindo bloqueio inicial de Brisaleira II")
            rule.runOnUiThread { rule.vm.startNewCampaign() }
            rule.click("jornada_${FarolCampaign.ID}")
            rule.waitTag("aventura_${Brisa2Campaign.ID}")
            assertTrue(rule.hasText("Bloqueado · Conclua"))
            rule.onNodeWithTag("aventura_${Brisa2Campaign.ID}").assertIsNotEnabled()
            rule.runOnUiThread { rule.vm.selectAdventure(Brisa2Campaign.ID) }
            assertEquals(FarolCampaign.ID, rule.vm.content.id)
        }
        // capítulo 1 até o fim, com dois heróis
        val drafts = (0 until 2).map { CharacterDraft.pregen(it, "Jogador ${it + 1}") }
        rule.runOnUiThread { rule.vm.selectAdventure(FarolCampaign.ID); rule.vm.createCampaign("Brisaleira cap 1", drafts, DmMode.GUIADO) }
        rule.waitTag("tela_jogo", 300_000); rule.idle()
        val ch1 = playToEnd(mapOf("a3_decisao" to listOf("reacender"), "a3_confronto" to listOf("lutar_quina", "escapar")), dice = 18)
        say("[cap1] final ${ch1.endingId}; níveis ${ch1.characters.map { it.level }}")

        assertTrue(rule.vm.unlocked(Brisa2Campaign.content))
        // epílogo: botão de continuar
        rule.waitInScene("continuar_historia")
        assertTrue(rule.hasText("Continuar a história: capítulo 2"))
        rule.clickInScene("continuar_historia")
        rule.waitTag("continuacao"); rule.idle()
        assertEquals(Brisa2Campaign.ID, rule.vm.content.id)
        for (c in ch1.characters) assertTrue("veterano ${c.name} listado", rule.has("veterano_${c.id}"))
        say("[continuação] tela com ${ch1.characters.size} veteranos")
        // um recém-chegado
        rule.type("jogador_pronto", "Nina")
        rule.click("usar_pronto")
        rule.click("comecar")
        rule.waitTag("tela_jogo", 300_000); rule.idle()

        rule.clickInScene("arte_capa_mar_recua")
        rule.waitTag("fechar_arte")
        rule.click("fechar_arte")
        val ch2 = rule.vm.view!!
        assertEquals(Brisa2Campaign.ID, ch2.contentId)
        assertEquals(ch1.id, ch2.prequelId)
        assertEquals(3, ch2.characters.size)
        val vetXp = ch2.characters.take(2).map { it.xp }
        val start = Brisa2Campaign.content.startingXp
        assertEquals("veteranos mantêm o XP, no mínimo o do capítulo", ch1.characters.map { maxOf(it.xp, start) }, vetXp)
        assertTrue("todos começam pelo menos no nível 5", ch2.characters.all { it.level >= 5 })
        assertTrue("recém-chegado no nível do grupo", ch2.characters[2].xp >= Brisa2Campaign.content.startingXp)
        assertTrue(ch2.flag("antes_${ch1.endingId}") > 0)
        val saved1 = rule.vm.store.load(ch1.id)
        assertEquals("capítulo 1 aponta para o 2", ch2.id, saved1.sequelId)
        say("[cap2] começou: XP ${ch2.characters.map { it.xp }}, níveis ${ch2.characters.map { it.level }}")

        // voltar ao capítulo 1: o botão agora abre o mesmo capítulo 2 (nada é criado de novo)
        rule.runOnUiThread { rule.vm.closeCampaign() }; rule.idle()
        val before = rule.vm.store.list().size
        rule.runOnUiThread { rule.vm.openCampaign(ch1.id) }
        rule.waitTag("tela_jogo", 120_000); rule.idle()
        rule.waitInScene("continuar_historia")
        assertTrue(rule.hasText("Abrir o capítulo 2"))
        rule.clickInScene("continuar_historia")
        rule.waitUntil(120_000) { rule.vm.view?.id == ch2.id }
        rule.idle()
        assertEquals("nenhum save novo", before, rule.vm.store.list().size)
        assertEquals(ch2.characters.map { it.xp }, rule.vm.view!!.characters.map { it.xp })

        // capítulo 2 até o fim
        val end = playToEnd(emptyMap(), dice = 18)
        say("[cap2] final ${end.endingId}; níveis ${end.characters.map { it.level }}")
        assertNotNull(end.endingId)
        assertTrue(end.characters.all { it.level <= 7 })
        assertEquals(end.endingId, rule.vm.store.load(end.id).endingId)
        rule.waitInScene("epilogo")
        assertFalse("o capítulo 2 é o último por enquanto", rule.has("continuar_historia"))

        rule.runOnUiThread { rule.vm.closeCampaign() }
        rule.waitTag("home")
        rule.idle()
        rule.runOnUiThread { rule.vm.startNewCampaign() }
        rule.click("jornada_${FarolCampaign.ID}")
        rule.click("aventura_${Brisa2Campaign.ID}")
        rule.waitTag("continuar_save_${ch1.id}")
        rule.click("final_anterior_fim_bruma")
        rule.type("jogador_pronto", "Rui")
        rule.click("usar_pronto")
        rule.click("comecar")
        rule.waitTag("tela_jogo", 300_000); rule.idle()
        val s = rule.vm.view!!
        assertEquals(Brisa2Campaign.ID, s.contentId)
        assertEquals("fim_bruma", s.priorEndingId)
        assertTrue(s.flag("antes_fim_bruma") > 0)
        assertTrue("começa no nível 5", s.characters.all { it.level == 5 })
        say("[cap2 do zero] ${s.characters.map { "${it.name} nível ${it.level}, ${it.pendingAttrPoints} pontos" }}")
    }
}
