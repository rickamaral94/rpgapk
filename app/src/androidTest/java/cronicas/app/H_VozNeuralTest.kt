package cronicas.app

import android.net.Uri
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Voz neural do narrador, no aparelho (rede desligada): importa os modelos copiados pelo adb (o mesmo caminho do
 * botão "Importar .onnx"), confere o SHA-256, recusa um arquivo errado, fala narração + fala de personagem com as
 * duas vozes e grava o áudio gerado (tools/emulator-tests.sh copia os WAV para transcrever no computador).
 * Precisa de files/teste-vozes/pt_BR-faber-medium.onnx e pt_BR-cadu-medium.onnx no armazenamento do app.
 */
@RunWith(AndroidJUnit4::class)
@org.junit.FixMethodOrder(org.junit.runners.MethodSorters.NAME_ASCENDING)
class H_VozNeuralTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private val ctx get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val src get() = File(ctx.getExternalFilesDir(null), "teste-vozes")
    private val out get() = File(ctx.getExternalFilesDir(null), "voz-gravada").apply { mkdirs() }

    private fun onMain(block: () -> Unit) = InstrumentationRegistry.getInstrumentation().runOnMainSync(block)

    @Test fun a_importarEFalar() {
        val n = rule.vm.narrator
        val files = n.neuralFiles
        val faber = NeuralVoiceSpec.FABER; val cadu = NeuralVoiceSpec.CADU
        assumeTrue("copie os modelos para ${src.absolutePath}", File(src, faber.file).exists())

        // 1) arquivo errado é recusado e não instala nada
        val wrong = File(src, "errado.onnx").apply { writeBytes(ByteArray(1000) { it.toByte() }) }
        onMain { files.delete(faber); files.import(faber, Uri.fromFile(wrong)) }
        rule.waitUntil(60_000) { files.states[faber.id]?.error != null }
        say("arquivo errado: ${files.states[faber.id]?.error}")
        assertFalse(files.states[faber.id]!!.installed)
        assertTrue(files.states[faber.id]!!.error!!.contains("Tamanho inesperado"))
        assertFalse(n.neuralActive)

        // 2) as duas vozes importadas e conferidas
        for (v in listOf(faber, cadu)) {
            val t0 = System.currentTimeMillis()
            onMain { files.import(v, Uri.fromFile(File(src, v.file))) }
            rule.waitUntil(600_000) { files.states[v.id]?.installed == true || files.states[v.id]?.error != null }
            assertEquals("${v.name}: ${files.states[v.id]?.error}", true, files.states[v.id]?.installed)
            say("${v.name} importada e conferida (SHA-256) em ${(System.currentTimeMillis() - t0) / 1000} s")
        }
        onMain { n.setNeural(true); n.setOn(true); n.updateCharacterVoices(true) }
        assertTrue(n.neuralActive)
        say("situação: ${n.statusText}")
        assertTrue(n.statusText.startsWith("Voz neural do app: Faber"))
        assertTrue(n.statusText.contains("personagens: Cadu"))

        // 3) narração + fala de personagem, gravando o áudio que foi para a saída
        val wav = File(out, "narracao.wav").apply { delete() }
        val t0 = System.currentTimeMillis()
        onMain {
            n.recordTo = wav
            n.speakParts(listOf(
                "A maré sobe devagar sobre o cais." to false,
                "Quem vem lá?" to true,
            ))
        }
        // no emulador sem aceleração a CPU é centenas de vezes mais lenta que num celular: prazos longos
        rule.waitUntil(1_800_000) { n.speaking }
        say("primeiro som em ${System.currentTimeMillis() - t0} ms")
        rule.waitUntil(1_800_000) { !n.speaking && n.neuralStats != null && wav.exists() }
        val st = n.neuralStats!!
        say("fala neural: ${st.sentences} frases, ${"%.1f".format(st.audioSec)} s de áudio, síntese ${"%.1f".format(st.synthSec)} s " +
            "(fator ${"%.2f".format(st.realTimeFactor)}), primeiro som em ${st.firstAudioMs} ms")
        assertEquals(2, st.sentences)
        assertTrue(st.audioSec in 1.5f..10f)

        // o áudio gravado não é silêncio: pico e energia de fala
        val pcm = wav.readBytes().drop(44).chunked(2).map { (it[0].toInt() and 0xff or (it[1].toInt() shl 8)).toShort() / 32768f }
        val peak = pcm.maxOf { kotlin.math.abs(it) }
        val rms = kotlin.math.sqrt(pcm.map { it * it }.average())
        say("áudio gravado: ${pcm.size} amostras, pico ${"%.2f".format(peak)}, RMS ${"%.3f".format(rms)}")
        assertTrue(peak > 0.5f && rms > 0.03)
        say("ok a")
    }

    /** Usa as vozes que o teste anterior instalou (ficam no aparelho). */
    @Test fun b_pularEDesligar() {
        val n = rule.vm.narrator
        assumeTrue("rode antes a_importarEFalar", n.neuralFiles.states[NeuralVoiceSpec.FABER.id]?.installed == true)
        onMain { n.setNeural(true); n.setOn(true) }
        assertTrue(n.neuralActive)

        // 4) pular corta a fala na hora (a primeira frase é curta para o som começar logo; a segunda é longa)
        onMain { n.speakParts(listOf("Silêncio. Uma frase longa o bastante para ser interrompida no meio, enquanto a névoa cobre o porto inteiro." to false)) }
        rule.waitUntil(1_800_000) { n.speaking }
        say("falando; pulando")
        val t = System.currentTimeMillis()
        onMain { n.skip() }
        rule.waitUntil(5_000) { !n.speaking }
        say("parou em ${System.currentTimeMillis() - t} ms")
        Thread.sleep(3_000)
        assertFalse("a fala não pode voltar depois de pular", n.speaking)

        // 5) com a voz neural desligada, a situação diz que é a voz do Android
        onMain { n.setNeural(false) }
        assertFalse(n.neuralActive)
        assertFalse(n.statusText.startsWith("Voz neural do app"))
        onMain { n.setNeural(true) }
        say("ok")
    }
}
