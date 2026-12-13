package cronicas.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import cronicas.engine.*
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Mestre IA DENTRO do app no emulador (rede desligada pelo script antes de rodar).
 * Pré-requisito: o arquivo do modelo copiado com adb para a pasta do app como ".part";
 * o teste passa pelo mesmo caminho de instalação do download (tamanho + SHA-256).
 */
@RunWith(AndroidJUnit4::class)
class C_MestreIaEmuladorTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun mestreIaNarraNoAparelhoSemRede() {
        val vm = rule.vm
        val part = File(vm.models.dir, ModelSpec.FILE + ".part")
        if (!vm.models.installed && part.exists()) {
            say("instalando o modelo copiado (conferindo SHA-256)…")
            val err = vm.models.finishDownload { }
            assertNull(err, err)
            rule.runOnUiThread { vm.refreshAi() }
        }
        assumeTrue("modelo não foi copiado para o emulador", vm.models.installed)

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
