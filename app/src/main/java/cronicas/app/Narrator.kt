package cronicas.app

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Narração em voz com o TTS do próprio Android (offline quando o aparelho tem a voz pt-BR instalada).
 * Se não houver voz, o jogo continua apenas com texto.
 */
class Narrator(ctx: Context) {
    var available by mutableStateOf(false); private set
    var statusText by mutableStateOf("Preparando voz…"); private set
    var speaking by mutableStateOf(false); private set
    var enabled by mutableStateOf(true)
    private var last: String = ""
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(ctx.applicationContext) { status ->
            val t = tts
            if (status != TextToSpeech.SUCCESS || t == null) {
                statusText = "Narração em voz indisponível neste aparelho. O jogo segue em texto."
                return@TextToSpeech
            }
            val r = t.setLanguage(Locale("pt", "BR"))
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                statusText = "Sem voz em português instalada (Configurações › Acessibilidade › Saída de texto para fala). O jogo segue em texto."
                return@TextToSpeech
            }
            t.setSpeechRate(1.0f)
            t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) { speaking = true }
                override fun onDone(id: String?) { speaking = false }
                @Deprecated("Deprecated in Java") override fun onError(id: String?) { speaking = false }
            })
            available = true
            statusText = "Voz pt-BR pronta"
        }
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        last = text
        if (!available || !enabled) return
        val clean = text.replace(Regex("[*_#>\\[\\]]"), "")
        tts?.speak(clean.take(TextToSpeech.getMaxSpeechInputLength() - 1), TextToSpeech.QUEUE_FLUSH, null, "n${System.nanoTime()}")
    }

    /** Pula a fala atual. */
    fun skip() { tts?.stop(); speaking = false }

    /** Repete a última narração. */
    fun repeat() { if (available) { val e = enabled; enabled = true; speak(last); enabled = e } }

    fun shutdown() { tts?.stop(); tts?.shutdown(); tts = null }
}
