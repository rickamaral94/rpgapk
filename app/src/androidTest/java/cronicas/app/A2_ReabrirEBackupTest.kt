package cronicas.app

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.regex.Pattern

/**
 * Roda num processo NOVO depois do A1 (o script encerra o app com "am force-stop" entre os dois):
 * confere que nada se perdeu ao fechar e reabrir, que reabrir não reaplica recompensas,
 * e exporta + restaura um backup pelo seletor de arquivos do Android.
 */
@RunWith(AndroidJUnit4::class)
class A2_ReabrirEBackupTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    // estes testes de aceite não testam o som: música e efeitos desligados (o emulador sem aceleração decodifica
    // o áudio em software e fica lento demais); o som é testado em E_DadoMusicaSomTest
    @Test fun reabrirSemPerderProgressoEExportarRestaurarBackup() = rule.withoutMusic { reabrirSemPerderProgressoEExportarRestaurarBackupCorpo() }

    private fun reabrirSemPerderProgressoEExportarRestaurarBackupCorpo() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val exp = File(ctx.filesDir, "esperado_teste.txt").readLines()
        val (id, scene, logSeq, ledger) = exp
        val chars = exp[4].split(";").map { it.split(":") }

        // ---------- reabrir
        rule.idle()
        rule.waitUntil(60_000) { rule.vm.campaigns.any { it.id == id } }
        rule.click("continuar")
        rule.waitTag("tela_jogo", 300_000); rule.idle()
        rule.startJourney()
        val v = rule.vm.view!!
        assertEquals(id, v.id)
        assertEquals(scene, v.sceneId)
        assertEquals("reabrir não acrescenta eventos nem recompensas", logSeq.toLong(), v.logSeq)
        assertEquals(ledger.toInt(), v.rewardLedger.size)
        for ((cid, xp, lvl, hp) in chars) {
            val c = v.char(cid)
            assertEquals(xp.toInt(), c.xp); assertEquals(lvl.toInt(), c.level); assertEquals(hp.toInt(), c.hp)
        }
        say("reaberto sem perdas: cena $scene, ${chars.size} personagens, log $logSeq")
        rule.runOnUiThread { rule.vm.closeCampaign() }
        rule.idle()

        // ---------- exportar pelo seletor de arquivos (SAF)
        val dev = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        // o cartão da campanha pode ficar só em parte na tela (o botão "Exportar" abaixo da borda): rola até o botão antes de tocar
        val nome = rule.vm.campaigns.first { it.id == id }.name
        rule.clickInList("home", "exportar_$nome")
        val save = dev.findPastAnr(By.text(Pattern.compile("(?i)(save|salvar)")), 180_000)
        assertNotNull("seletor de arquivos abriu", save)
        save!!.click()
        // enquanto o seletor estiver na frente, a árvore do Compose pode não estar disponível: espera com tolerância,
        // fecha avisos de ANR do emulador e toca de novo em "Save" se o toque anterior se perdeu
        val saveSel = By.text(Pattern.compile("(?i)(save|salvar)"))
        val fim = System.currentTimeMillis() + 240_000
        var ok = false
        while (!ok && System.currentTimeMillis() < fim) {
            dev.findPastAnr(By.text("§nunca§"), 2_000)
            dev.findObject(saveSel)?.let { say("seletor ainda aberto: tocando em Save de novo"); runCatching { it.click() } }
            ok = runCatching { rule.hasText("conferido") }.getOrDefault(false)
        }
        assertTrue("backup exportado e conferido", ok)
        say("backup exportado e conferido pelo app")

        // ---------- restaurar
        // a mensagem "Backup salvo e conferido" fica alguns segundos no rodapé, por cima dos botões: espera sumir
        rule.waitUntil(60_000) { runCatching { !rule.hasText("conferido") }.getOrDefault(false) }
        rule.clickInList("home", "importar")
        var file = dev.findPastAnr(By.textStartsWith("cronicas-teste-de-aceite"), 60_000)
        if (file == null) {
            // o seletor pode abrir em "Recentes" sem o arquivo: vai até a pasta Downloads pelo menu lateral
            say("arquivo não visível; abrindo Downloads no seletor")
            dev.findPastAnr(By.desc(Pattern.compile("(?i)(show roots|mostrar raízes|menu.*)")), 20_000)?.click()
            dev.findPastAnr(By.text(Pattern.compile("(?i)(downloads|transferências|downloads)")), 20_000)?.click()
            file = dev.findPastAnr(By.textStartsWith("cronicas-teste-de-aceite"), 120_000)
        }
        if (file == null) {
            val out = java.io.ByteArrayOutputStream(); dev.dumpWindowHierarchy(out)
            Regex("text=\"([^\"]+)\"").findAll(out.toString()).map { it.groupValues[1] }.toList().let { say("textos na tela: $it") }
        }
        assertNotNull("arquivo de backup aparece no seletor", file)
        file!!.click()
        val fim2 = System.currentTimeMillis() + 240_000
        while (System.currentTimeMillis() < fim2 && runCatching { rule.vm.campaigns.none { it.name.endsWith("(restaurada)") } }.getOrDefault(true)) {
            dev.findPastAnr(By.text("§nunca§"), 2_000)
            dev.findObject(By.textStartsWith("cronicas-teste-de-aceite"))?.let { say("seletor ainda aberto: tocando no arquivo de novo"); runCatching { it.click() } }
        }
        rule.idle()
        val restored = rule.vm.campaigns.first { it.name.endsWith("(restaurada)") }
        assertNotEquals(id, restored.id)
        val st = rule.vm.store.load(restored.id)
        assertEquals(scene, st.sceneId)
        for ((cid, xp, lvl, _) in chars) { assertEquals(xp.toInt(), st.char(cid).xp); assertEquals(lvl.toInt(), st.char(cid).level) }
        say("backup restaurado como \"${restored.name}\" com o mesmo progresso")

        // abrir a restaurada e jogar um passo para provar que funciona
        // a lista já mostra a restaurada antes de o app terminar "Restaurando backup…"; com o app ocupado, abrir é ignorado
        rule.waitUntil(120_000) { rule.vm.busy == null }
        rule.runOnUiThread { rule.vm.openCampaign(restored.id) }
        rule.waitTag("tela_jogo", 300_000); rule.idle()
        rule.startJourney()
        assertEquals(restored.id, rule.vm.view!!.id)
    }
}

/** O emulador sem aceleração mostra às vezes "System UI isn't responding" por cima do seletor de arquivos.
 *  Isso não é do app: o teste toca em "Wait"/"Aguardar" e continua procurando. */
private fun UiDevice.findPastAnr(sel: androidx.test.uiautomator.BySelector, timeoutMs: Long): androidx.test.uiautomator.UiObject2? {
    val end = System.currentTimeMillis() + timeoutMs
    while (System.currentTimeMillis() < end) {
        findObject(By.text(Pattern.compile("(?i)(wait|aguardar)")))?.let { w ->
            if (findObject(By.textContains("isn't responding")) != null || findObject(By.textContains("não está respondendo")) != null) {
                say("aviso de ANR do sistema no emulador: tocando em Wait"); w.click(); Thread.sleep(1500)
            }
        }
        findObject(sel)?.let { return it }
        Thread.sleep(1000)
    }
    return null
}
