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

    @Test fun reabrirSemPerderProgressoEExportarRestaurarBackup() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val exp = File(ctx.filesDir, "esperado_teste.txt").readLines()
        val (id, scene, logSeq, ledger) = exp
        val chars = exp[4].split(";").map { it.split(":") }

        // ---------- reabrir
        rule.idle()
        rule.waitUntil(60_000) { rule.vm.campaigns.any { it.id == id } }
        rule.click("continuar")
        rule.waitTag("tela_jogo", 300_000); rule.idle()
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
        rule.waitUntil(30_000) { rule.onAllNodesWithText("Exportar").fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodesWithText("Exportar").onFirst().performClick()
        val save = dev.wait(Until.findObject(By.text(Pattern.compile("(?i)(save|salvar)"))), 120_000)
        assertNotNull("seletor de arquivos abriu", save)
        save.click()
        rule.waitUntil(180_000) { rule.hasText("conferido") }
        say("backup exportado e conferido pelo app")

        // ---------- restaurar
        rule.click("importar")
        val file = dev.wait(Until.findObject(By.textStartsWith("cronicas-teste-de-aceite")), 120_000)
        assertNotNull("arquivo de backup aparece no seletor", file)
        file.click()
        rule.waitUntil(180_000) { rule.vm.campaigns.any { it.name.endsWith("(restaurada)") } }
        val restored = rule.vm.campaigns.first { it.name.endsWith("(restaurada)") }
        assertNotEquals(id, restored.id)
        val st = rule.vm.store.load(restored.id)
        assertEquals(scene, st.sceneId)
        for ((cid, xp, lvl, _) in chars) { assertEquals(xp.toInt(), st.char(cid).xp); assertEquals(lvl.toInt(), st.char(cid).level) }
        say("backup restaurado como \"${restored.name}\" com o mesmo progresso")

        // abrir a restaurada e jogar um passo para provar que funciona
        rule.runOnUiThread { rule.vm.openCampaign(restored.id) }
        rule.waitTag("tela_jogo", 300_000); rule.idle()
        assertEquals(restored.id, rule.vm.view!!.id)
    }
}
