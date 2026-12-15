package cronicas.app

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cronicas.engine.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Critérios de aceite, pela interface (cliques reais nos botões):
 * criar ficha, trocar o jogador ativo, rolar no app, informar dado físico, terminar um encontro, ganhar XP e subir de nível.
 * O estado esperado é gravado para o teste A2 conferir depois que o processo do app for encerrado.
 */
@RunWith(AndroidJUnit4::class)
class A1_CriacaoEJogoTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    // estes testes de aceite não testam o som: música e efeitos desligados (o emulador sem aceleração decodifica
    // o áudio em software e fica lento demais); o som é testado em E_DadoMusicaSomTest
    @Test fun criarFichaTrocarJogadorRolarCombaterEsubirDeNivel() = rule.withoutMusic { criarFichaTrocarJogadorRolarCombaterEsubirDeNivelCorpo() }

    private fun criarFichaTrocarJogadorRolarCombaterEsubirDeNivelCorpo() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        // começa do zero
        File(ctx.filesDir, "campanhas").listFiles()?.forEach { it.delete() }
        rule.runOnUiThread { rule.vm.refreshCampaigns() }
        rule.idle()

        // ---------- criação guiada de ficha
        rule.click("nova_campanha")
        rule.type("nome_campanha", "Teste de Aceite")
        rule.click("criar_guiado")
        rule.type("campo_jogador", "Ana")
        rule.type("campo_personagem", "Lia Maré")
        rule.click("proximo")                    // -> Classe
        rule.click("classe_batedor")
        rule.click("proximo")                    // -> Origem
        rule.click("origem_pescador")
        rule.click("proximo")                    // -> Atributos (recomendados)
        rule.click("proximo")                    // -> Perícias (recomendadas)
        rule.click("proximo")                    // -> Retrato
        rule.click("retrato_retrato_07")
        rule.click("proximo")                    // -> Resumo
        assertTrue("o resumo mostra a ficha calculada", rule.hasText("Defesa"))
        rule.click("confirmar_ficha")
        // segundo jogador com personagem pronto
        rule.type("jogador_pronto", "Bruno")
        rule.click("usar_pronto")
        rule.click("mestre_guiado")
        rule.click("comecar")
        rule.waitTag("tela_jogo", 300_000)
        rule.idle()
        assertTrue("prefácio antes da primeira cena", rule.vm.view!!.prologuePending)
        rule.startJourney()

        val v0 = rule.vm.view!!
        assertEquals("personagens: ${v0.characters.map { it.name + " (" + it.playerName + ")" }}", 2, v0.characters.size)
        val lia = v0.characters.first { it.name == "Lia Maré" }
        assertEquals("batedor", lia.clazz); assertEquals("pescador", lia.origin); assertEquals("retrato_07", lia.portrait)
        assertTrue("modo guiado indicado na tela", rule.has("modo_guiado"))
        assertFalse("nunca mostrar IA no modo guiado", rule.has("modo_ia"))
        say("ficha criada: ${lia.name} PV ${lia.hp} Defesa ${Calc.defense(lia)}")

        // ---------- trocar jogador ativo (tela de passar o aparelho)
        rule.click("trocar_jogador")
        rule.click("escolher_Bruno")
        rule.waitTag("passar_aparelho")
        rule.click("continuar_vez")
        assertEquals("Bruno", rule.vm.view!!.activeCharacter.playerName)
        say("jogador ativo trocado para Bruno")

        // ---------- teste rolado no app
        rule.clickInScene("opcao_observar"); rule.idle()
        rule.waitTag("painel_teste")
        rule.clickInScene("rolar_app"); rule.idle()
        val r1 = rule.vm.view!!.lastCheck!!
        assertFalse(r1.manual)
        // o cartão do dado (valor, bônus, total, CD e explicação) aparece no diário da cena
        rule.onNodeWithTag("lista_cena").performScrollToNode(hasTestTag("resultado_dado"))
        assertTrue(rule.has("resultado_dado"))
        say("rolagem no app: ${r1.explain()}")
        rule.dismissPass()

        // ---------- teste com dado físico (vantagem por ser pescadora -> 2 valores)
        rule.clickInScene("opcao_aceitar"); rule.idle(); rule.dismissPass()
        rule.clickInScene("opcao_ir_taverna"); rule.idle(); rule.dismissPass()
        rule.vm.view!!.characters.indexOfFirst { it.playerName == "Ana" }.let { i -> if (rule.vm.view!!.activeIndex != i) { rule.runOnUiThread { rule.vm.setActive(i) }; rule.idle(); rule.dismissPass() } }
        rule.clickInScene("opcao_boatos"); rule.idle()
        rule.waitTag("painel_teste")
        // o dado físico fica escondido até ser ligado em "Música, efeitos e dado"
        assertFalse("sem a opção ligada, só o app rola", rule.has("usar_dado_fisico"))
        rule.runOnUiThread { rule.vm.audio.updatePhysicalDice(true) }
        rule.clickInScene("usar_dado_fisico")
        rule.type("dado_fisico_0", "17")
        if (rule.has("dado_fisico_1")) rule.type("dado_fisico_1", "4")
        rule.clickInScene("confirmar_dado"); rule.idle()
        rule.runOnUiThread { rule.vm.audio.updatePhysicalDice(false) }
        val r2 = rule.vm.view!!.lastCheck!!
        assertTrue("valor físico registrado como manual", r2.manual)
        assertEquals(17, r2.kept)
        assertTrue(rule.vm.view!!.log.any { it.kind == LogKind.ROLAGEM && it.manual })
        say("dado físico: ${r2.explain()}")
        rule.dismissPass()

        // ---------- encontro completo (briga na taverna)
        val xpBefore = rule.vm.view!!.characters.map { it.xp }
        rule.clickInScene("opcao_briga"); rule.idle()
        assertEquals(Phase.COMBATE, rule.vm.view!!.phase)
        rule.playByUi(200) { rule.vm.view!!.phase != Phase.COMBATE }
        val v1 = rule.vm.view!!
        assertNull(v1.combat)
        assertTrue(v1.log.any { it.text.startsWith("Fim do combate") })
        say("encontro terminado; XP antes $xpBefore depois ${v1.characters.map { it.xp }}")

        // ---------- jogar até alguém subir de nível
        var leveled = false
        rule.playByUi(400) {
            if (rule.vm.levelUps.isNotEmpty()) leveled = true
            leveled || rule.vm.view!!.characters.any { it.level >= 2 }
        }
        rule.dismissLevelUps()
        val v2 = rule.vm.view!!
        assertTrue("alguém chegou ao nível 2", v2.characters.any { it.level >= 2 })
        assertTrue(v2.log.any { it.kind == LogKind.RECOMPENSA && it.text.contains("subiu para o nível") })
        say("nível: ${v2.characters.map { "${it.name} n${it.level} ${it.xp}xp PV ${it.maxHp}" }}")
        rule.idle()

        // grava o esperado para o teste de reabertura
        val v3 = rule.vm.view!!
        File(ctx.filesDir, "esperado_teste.txt").writeText(listOf(v3.id, v3.sceneId, v3.logSeq.toString(), v3.rewardLedger.size.toString(),
            v3.characters.joinToString(";") { "${it.id}:${it.xp}:${it.level}:${it.hp}" }).joinToString("\n"))
        say("esperado gravado: cena ${v3.sceneId}, log ${v3.logSeq}")
    }
}
