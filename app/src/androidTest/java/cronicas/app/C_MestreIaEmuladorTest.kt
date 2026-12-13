package cronicas.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cronicas.engine.*
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Mestre IA DENTRO do app no emulador (rede desligada pelo script antes de rodar).
 * Pré-requisito: o arquivo do modelo enviado com `adb push` para /data/local/tmp. O teste o copia para a
 * pasta do app como ".part" e passa pelo mesmo caminho de instalação do download (tamanho + SHA-256).
 */
@RunWith(AndroidJUnit4::class)
class C_MestreIaEmuladorTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun mestreIaNarraNoAparelhoSemRede() {
        val vm = rule.vm
        val part = File(vm.models.dir, ModelSpec.FILE + ".part")
        if (!vm.models.installed && !part.exists()) {
            // o shell do adb não enxerga Android/data no Android 11: o conteúdo passa pelo shell da instrumentação
            val ua = InstrumentationRegistry.getInstrumentation().uiAutomation
            val pfd = ua.executeShellCommand("cat /data/local/tmp/${ModelSpec.FILE}")
            ParcelFileDescriptor.AutoCloseInputStream(pfd).use { inp -> part.outputStream().use { inp.copyTo(it, 1 shl 20) } }
            say("modelo copiado de /data/local/tmp: ${part.length()} bytes")
            if (part.length() == 0L) part.delete()
        }
        if (!vm.models.installed && part.exists()) {
            say("instalando o modelo copiado (conferindo SHA-256)…")
            val err = vm.models.finishDownload { }
            assertNull(err, err)
            rule.runOnUiThread { vm.refreshAi() }
        }
        assumeTrue("modelo não foi copiado para o emulador", vm.models.installed)

        // a partir daqui, sem rede (o script desliga Wi-Fi e dados e liga o modo avião)
        val cm = rule.activity.getSystemService(android.net.ConnectivityManager::class.java)
        say("rede ativa: ${cm.activeNetwork}")
        assertNull("o aparelho deveria estar sem rede durante o teste da IA", cm.activeNetwork)

        // teste curto do modelo (mesmo botão da tela "Mestre IA local")
        rule.runOnUiThread { vm.testModel() }
        rule.idle(3_600_000)
        say("teste do modelo: ${vm.modelTest} | ${vm.ai.text}")
        assertTrue(vm.ai is AiStatus.Ready)
        assertFalse(vm.modelTest!!.startsWith("Falhou"))

        // campanha no modo IA: a primeira cena deve ser narrada pela IA (fonte IA no diário)
        rule.runOnUiThread { vm.createCampaign("IA no emulador", listOf(CharacterDraft.pregen(0, "Ana")), DmMode.IA) }
        rule.waitTag("tela_jogo", 3_600_000)
        rule.idle(3_600_000)
        val v = vm.view!!
        assertEquals(DmMode.IA, vm.activeMode)
        assertTrue(rule.has("modo_ia"))
        val narr = v.log.last { it.kind == LogKind.NARRACAO }
        say("narração: [${narr.source}] ${narr.text}")
        assertEquals("a narração veio do modelo, não do roteiro", Source.IA, narr.source)
    }
}
