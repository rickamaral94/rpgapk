package cronicas.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cronicas.engine.*
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runners.MethodSorters
import org.junit.runner.RunWith
import java.io.File

/**
 * Mestre IA DENTRO do app no emulador (rede desligada pelo script antes de rodar).
 * Pré-requisito: o arquivo do modelo enviado com `adb push` para /data/local/tmp. O teste o copia para a
 * pasta do app como ".part" e passa pelo mesmo caminho de instalação do download (tamanho + SHA-256).
 */
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class C_MestreIaEmuladorTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun c1_modeloInstaladoGeraTextoNoAparelhoSemRede() {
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
        // prova pelo próprio app (que tem permissão de internet, usada só no download): nenhuma conexão sai
        val semRede = runCatching {
            java.net.Socket().use { it.connect(java.net.InetSocketAddress("huggingface.co", 443), 5_000) }
        }.exceptionOrNull()
        say("tentativa de conexão a huggingface.co: ${semRede?.javaClass?.simpleName ?: "CONECTOU"} ${semRede?.message ?: ""}")
        assertNotNull("o aparelho deveria estar sem rede durante o teste da IA", semRede)

        // teste curto do modelo (mesmo botão da tela "Mestre IA local")
        rule.runOnUiThread { vm.testModel() }
        rule.idle(3_600_000)
        say("teste do modelo: ${vm.modelTest} | ${vm.ai.text}")
        assertTrue(vm.ai is AiStatus.Ready)
        assertFalse(vm.modelTest!!.startsWith("Falhou"))

        val tps = (vm.ai as AiStatus.Ready).tokensPerSec ?: 0.0
        File(rule.activity.filesDir, "velocidade_ia.txt").writeText(tps.toString())
    }

    /** Campanha no modo IA: a primeira cena deve ser narrada pelo modelo. Num aparelho lento demais (o emulador sem
     *  aceleração faz ~0,02 tokens/s: uma cena levaria horas) o teste é PULADO — não conta como aprovado. */
    @Test fun c2_campanhaNoModoIaNarradaPeloModelo() {
        val vm = rule.vm
        assumeTrue("modelo não instalado", vm.models.installed)
        val tps = File(rule.activity.filesDir, "velocidade_ia.txt").takeIf { it.exists() }?.readText()?.toDoubleOrNull() ?: 0.0
        if (tps < 0.5) say("C2 PULADO (não aprovado): aparelho lento demais para narrar uma cena (${speedText(tps)}); rode num celular real")
        assumeTrue("aparelho lento demais para narrar uma cena no teste (${speedText(tps)}); rode num celular real", tps >= 0.5)

        // campanha no modo IA: a primeira cena deve ser narrada pela IA (fonte IA no diário)
        rule.runOnUiThread { vm.createCampaign("IA no emulador", listOf(CharacterDraft.pregen(0, "Ana")), DmMode.IA) }
        rule.waitTag("tela_jogo", 3_600_000)
        rule.idle(3_600_000)
        rule.startJourney()
        val v = vm.view!!
        assertEquals(DmMode.IA, vm.activeMode)
        assertTrue(rule.has("modo_ia"))
        val narr = v.log.last { it.kind == LogKind.NARRACAO }
        say("narração: [${narr.source}] ${narr.text}")
        assertEquals("a narração veio do modelo, não do roteiro", Source.IA, narr.source)
    }
}
