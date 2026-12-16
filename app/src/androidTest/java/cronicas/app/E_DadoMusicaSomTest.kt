package cronicas.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.test.ext.junit.runners.AndroidJUnit4
import cronicas.engine.*
import cronicas.app.ui.DieMesh
import cronicas.app.ui.bounceHeight
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Dado animado, música por cena e efeitos sonoros, pela interface:
 * o dado aparece e para EXATAMENTE no valor que o motor sorteou; a música segue o lugar (taverna) e o combate;
 * os efeitos certos são pedidos; um 20 físico aparece como "20 natural!". Nada disso muda o jogo.
 */
@RunWith(AndroidJUnit4::class)
class E_DadoMusicaSomTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    // o painel do dado é clicável (toque para pular), então junta a semântica dos filhos:
    // as peças dele só aparecem na árvore sem fusão
    private fun has(tag: String) = rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun textOf(tag: String): String {
        fun collect(n: SemanticsNode): List<String> =
            n.config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { it.text } + n.children.flatMap { collect(it) }
        return collect(rule.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()).joinToString(" ")
    }

    /** Guarda uma captura da tela em files/ do app (tools/emulator-tests.sh copia para a pasta de saída). */
    private fun shot(name: String) {
        val inst = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
        val bmp = inst.uiAutomation.takeScreenshot() ?: return
        val dir = java.io.File(inst.targetContext.getExternalFilesDir(null), "capturas").apply { mkdirs() }
        java.io.File(dir, "$name.png").outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun d20Tridimensional() {
        assertEquals((1..20).toSet(), DieMesh.faces.map { it.number }.toSet())
        assertEquals(20, DieMesh.faces.size)
        for (value in 1..20) {
            val points = DieMesh.resting(value)
            val ordered = DieMesh.faces.sortedBy { points[it.a].z + points[it.b].z + points[it.c].z }
            assertEquals(value, ordered.last().number)
            assertEquals(21 - value, ordered.first().number)
            val front = ordered.last()
            assertTrue(points[front.a].y < points[front.b].y)
            assertTrue(points[front.b].x > points[front.c].x)
        }
        assertEquals(0f, bounceHeight(1f), .001f)
        assertTrue((0..100).all { bounceHeight(it / 100f) >= 0f })
        rule.idle()
        val vm = rule.vm
        rule.runOnUiThread {
            vm.createCampaign("Dados", listOf(CharacterDraft.pregen(0, "Teste")), DmMode.GUIADO)
        }
        rule.waitTag("tela_jogo")
        rule.idle()
        rule.mainClock.autoAdvance = false
        try {
            val pair = DiceEvent(1L, "Lia", "Teste", listOf(4, 19), 19, 21, 15, true, DiceKind.TESTE)
            rule.runOnUiThread { vm.diceQueue.add(pair) }
            rule.mainClock.advanceTimeBy(300)
            assertTrue(has("dado_girando"))
            rule.mainClock.advanceTimeBy(1100)
            assertEquals("19", textOf("dado_valor"))
            assertEquals("4", textOf("dado_descartado"))
            assertTrue(textOf("dado_resultado").contains("21"))
            rule.mainClock.advanceTimeBy(1600)
            assertTrue(vm.diceQueue.isEmpty())
            rule.runOnUiThread {
                vm.diceQueue.add(pair.copy(seq = 2L, kept = 4, total = 6, success = false, manual = true))
            }
            rule.mainClock.advanceTimeBy(200)
            assertFalse(has("dado_girando"))
            assertEquals("4", textOf("dado_valor"))
            assertEquals("19", textOf("dado_descartado"))
            rule.mainClock.advanceTimeBy(1300)
            assertTrue(vm.diceQueue.isEmpty())
        } finally {
            rule.mainClock.autoAdvance = true
        }
    }

    @Test fun dadoAnimadoMusicaEEfeitos() {
        rule.idle()
        rule.runOnUiThread {
            rule.vm.audio.updateDiceAnimation(true); rule.vm.audio.updateEffectsOn(true); rule.vm.audio.updateMusicOn(true); rule.vm.audio.updateVibration(true); rule.vm.audio.updatePhysicalDice(false)
        }
        // tela inicial: tema principal
        rule.waitUntil(30_000) { rule.vm.audio.currentTrack == "final" }
        say("tela inicial: trilha ${rule.vm.audio.currentTrack}, tocando ${rule.vm.audio.playingTrack}")

        // aventura medieval com um personagem pronto
        rule.click("nova_campanha")
        rule.click("aventura_coroa_de_brasa")
        rule.type("nome_campanha", "Dado e Som")
        rule.type("jogador_pronto", "Lia")
        rule.click("usar_pronto")
        rule.click("mestre_guiado")
        rule.click("comecar")
        rule.waitTag("tela_jogo", 300_000); rule.idle()
        rule.startJourney()
        assertEquals("c1_javali", rule.vm.view!!.sceneId)
        rule.waitUntil(30_000) { rule.vm.audio.currentTrack == "taverna" }
        say("estalagem: trilha ${rule.vm.audio.currentTrack}, tocando ${rule.vm.audio.playingTrack}")

        // ---------- teste rolado no app: o dado gira e para no valor do motor
        rule.vm.audio.played.clear()
        rule.clickInScene("opcao_berta")
        rule.vm.busy.let { rule.waitUntil(120_000) { rule.vm.busy == null } }
        rule.waitTag("painel_teste")
        assertFalse("o dado físico só aparece se for ligado nos ajustes", rule.has("usar_dado_fisico"))
        rule.onNodeWithTag("lista_cena").performScrollToNode(androidx.compose.ui.test.hasTestTag("rolar_app"))
        rule.waitForIdle()
        shot("painel_dado")
        val vib0 = rule.vm.audio.vibrationRequests
        // o teste controla o relógio das animações: sem isso o dado gira, para e some num piscar de tempo virtual
        rule.mainClock.autoAdvance = false
        val logAntes = rule.vm.view!!.logSeq
        rule.clickInScene("dado_tocar")   // toca no próprio d20 do painel
        // dado primeiro, mestre depois: o dado aparece com a ação ainda em andamento e o mestre não escreveu nada
        rule.waitUntil(120_000) { rule.vm.diceQueue.isNotEmpty() }
        rule.mainClock.advanceTimeByFrame()
        rule.waitUntil(30_000) { has("dado_animado") }
        assertTrue("o dado começa girando", has("dado_girando"))
        assertFalse(has("dado_valor"))
        fun mestreJaNarrou() = rule.vm.view!!.log.any { it.id > logAntes && it.kind == LogKind.NARRACAO }
        assertNotNull("a ação ainda não terminou", rule.vm.busy)
        assertTrue("o mestre espera o dado parar", rule.vm.streaming.isEmpty() && !mestreJaNarrou())
        rule.mainClock.advanceTimeBy(400)
        rule.waitForIdle()
        shot("dado_girando")
        rule.mainClock.advanceTimeBy(900)
        rule.waitUntil(30_000) { has("dado_valor") }
        rule.mainClock.advanceTimeBy(400)
        rule.waitForIdle()
        shot("dado_parado")
        val r = rule.vm.view!!.lastCheck!!
        val ev = rule.vm.view!!.diceFeed.last()
        assertEquals(r.kept, ev.kept)
        assertEquals("${r.kept}", textOf("dado_valor").trim())
        assertTrue("com o dado parado na tela, o mestre ainda não narrou", rule.vm.streaming.isEmpty() && !mestreJaNarrou())
        val line = textOf("dado_resultado")
        assertTrue("explicação mostra o total ($line)", line.contains("${r.total}"))
        assertTrue(line.contains(if (r.success) "SUCESSO" else "FALHA"))
        say("dado animado parou em ${r.kept} (motor: ${r.explain()}); tela: $line")
        // fecha sozinho
        rule.mainClock.advanceTimeBy(1_500)
        rule.mainClock.autoAdvance = true
        rule.waitUntil(30_000) { rule.vm.diceQueue.isEmpty() }
        // só agora o mestre narra o resultado
        rule.waitUntil(300_000) { rule.vm.busy == null }
        rule.waitForIdle()
        assertFalse(has("dado_animado"))
        val rolagem = rule.vm.view!!.log.last { it.id > logAntes && it.kind == LogKind.ROLAGEM }
        val narracao = rule.vm.view!!.log.firstOrNull { it.id > logAntes && it.kind == LogKind.NARRACAO }
        assertTrue("o mestre narrou depois do dado", narracao != null && narracao.id > rolagem.id)
        say("ordem: dado parou e só depois o mestre narrou (rolagem #${rolagem.id}, narração #${narracao!!.id})")
        assertTrue("som do dado", "dado" in rule.vm.audio.played)
        // rolar pede duas vibrações: o chacoalhar enquanto o dado quica e a pancada quando ele para
        assertTrue("vibração ao rolar e ao parar", rule.vm.audio.vibrationRequests - vib0 >= 2)
        assertTrue("som do resultado", rule.vm.audio.played.any { it in setOf("sucesso", "falha", "critico", "desastre") })
        say("efeitos pedidos: ${rule.vm.audio.played.toList()}")
        rule.dismissPass()

        // ---------- dado físico 20: sem giro, aparece "20 natural!"
        rule.vm.audio.played.clear()
        rule.clickInScene("opcao_bardo")
        rule.waitUntil(120_000) { rule.vm.busy == null }
        rule.waitTag("painel_teste")
        rule.runOnUiThread { rule.vm.audio.updatePhysicalDice(true) }
        rule.clickInScene("usar_dado_fisico")
        rule.type("dado_fisico_0", "20")
        if (rule.has("dado_fisico_1")) rule.type("dado_fisico_1", "20")
        rule.mainClock.autoAdvance = false
        rule.clickInScene("confirmar_dado")
        rule.waitUntil(120_000) { rule.vm.diceQueue.isNotEmpty() }
        rule.mainClock.advanceTimeBy(200)
        rule.waitUntil(30_000) { has("dado_valor") }
        assertFalse("dado físico não gira", has("dado_girando"))
        assertEquals("20", textOf("dado_valor").trim())
        assertTrue(rule.hasText("20 natural!"))
        assertTrue(rule.hasText("dado físico"))
        rule.mainClock.advanceTimeBy(300); rule.waitForIdle()
        shot("dado_fisico_20")
        rule.mainClock.autoAdvance = true
        rule.waitUntil(30_000) { rule.vm.diceQueue.isEmpty() }
        rule.waitUntil(300_000) { rule.vm.busy == null }
        assertTrue("critico" in rule.vm.audio.played)
        assertFalse("dado físico não toca o som de rolar", "dado" in rule.vm.audio.played)
        rule.runOnUiThread { rule.vm.audio.updatePhysicalDice(false) }
        say("dado físico 20 mostrado como 20 natural; efeitos ${rule.vm.audio.played.toList()}")
        rule.dismissPass()

        // ---------- combate: música de combate e som de início
        rule.vm.audio.played.clear()
        rule.clickInScene("opcao_briga"); rule.idle(); rule.dismissPass()
        assertEquals(Phase.COMBATE, rule.vm.view!!.phase)
        rule.waitUntil(30_000) { rule.vm.audio.currentTrack == "combate" }
        assertTrue("inicio_combate" in rule.vm.audio.played)
        say("combate: trilha ${rule.vm.audio.currentTrack}, tocando ${rule.vm.audio.playingTrack}")
        // um ataque pelo botão: o dado mostra o ataque com a Defesa do alvo
        rule.playByUi(80) { rule.vm.view!!.diceFeed.any { !it.byEnemy && it.kind == DiceKind.ATAQUE } || rule.vm.view!!.phase != Phase.COMBATE }
        val atk = rule.vm.view!!.diceFeed.lastOrNull { !it.byEnemy && it.kind == DiceKind.ATAQUE }
        if (atk != null) say("ataque no dado: ${atk.who} ${atk.label}: ${atk.kept} → total ${atk.total} contra Defesa ${atk.target}, ${if (atk.success) "acertou" else "errou"}")
        rule.playByUi(300) { rule.vm.view!!.phase != Phase.COMBATE }
        rule.idle()
        assertTrue("som de vitória ou derrota", rule.vm.audio.played.any { it == "vitoria" || it == "derrota" || it == "pagina" })
        rule.waitUntil(30_000) { rule.vm.audio.currentTrack != "combate" }
        say("depois do combate: trilha ${rule.vm.audio.currentTrack}; efeitos ${rule.vm.audio.played.toList()}")

        // ---------- ajustes de som abrem e desligar a música para a trilha
        rule.click("ajustes")
        rule.click("abrir_som")
        rule.waitTag("ajustes_som")
        rule.click("som_musica")
        rule.waitUntil(10_000) { !rule.vm.audio.musicOn && rule.vm.audio.playingTrack == null }
        rule.click("som_musica")
        rule.waitUntil(10_000) { rule.vm.audio.musicOn }
        rule.click("fechar_som")
        rule.click("fechar_ajustes")
        say("música desligada e religada pelos ajustes")
    }
}
