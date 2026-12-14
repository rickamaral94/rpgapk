package cronicas.app

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cronicas.engine.SpeechScript
import java.util.Locale

/** Uma voz pt-BR instalada no aparelho, como aparece na tela de ajustes. */
data class VoiceOption(val name: String, val label: String, val quality: Int, val country: String)

/** Um mecanismo de voz (TTS) instalado no aparelho. */
data class TtsEngineOption(val pkg: String, val label: String)

/**
 * Narração em voz com o TTS do próprio Android, sempre com vozes instaladas no aparelho (offline).
 *
 * Para soar menos robótico: escolhe automaticamente a voz pt-BR de maior qualidade que não precisa de internet,
 * fala frase por frase com pausas curtas (e mais longas entre parágrafos), lê "PV", "CD" e "2d6" por extenso,
 * e dá às falas dos personagens outra voz ou outro tom. Velocidade, tom, voz e mecanismo ficam salvos.
 * Se não houver voz, o jogo continua apenas com texto.
 */
class Narrator(ctx: Context) {
    private val app = ctx.applicationContext
    private val prefs = app.getSharedPreferences("voz", Context.MODE_PRIVATE)

    var available by mutableStateOf(false); private set
    var statusText by mutableStateOf("Preparando voz…"); private set
    var speaking by mutableStateOf(false); private set
    var enabled by mutableStateOf(prefs.getBoolean("ligada", true))
    var rate by mutableStateOf(prefs.getFloat("velocidade", 0.92f)); private set
    var pitch by mutableStateOf(prefs.getFloat("tom", 1.0f)); private set
    /** Aventura de terror: a mesma voz, um pouco mais lenta e mais grave. O texto falado não muda. */
    var horror = false
    private fun effRate() = if (horror) (rate * 0.88f).coerceAtLeast(0.5f) else rate
    private fun effPitch() = if (horror) (pitch * 0.9f).coerceAtLeast(0.5f) else pitch
    var characterVoices by mutableStateOf(prefs.getBoolean("vozes_personagens", true)); private set
    var voices by mutableStateOf(listOf<VoiceOption>()); private set
    var engines by mutableStateOf(listOf<TtsEngineOption>()); private set
    var voiceName by mutableStateOf<String?>(null); private set
    var enginePkg by mutableStateOf<String?>(prefs.getString("mecanismo", null)); private set

    private var last: List<Pair<String, Boolean>> = emptyList()
    private var tts: TextToSpeech? = null
    private var narratorVoice: Voice? = null
    private var dialogueVoice: Voice? = null
    private var counter = 0L

    init { start() }

    private fun start() {
        available = false
        statusText = "Preparando voz…"
        val listener = TextToSpeech.OnInitListener { status -> onInit(status) }
        tts = enginePkg?.let { TextToSpeech(app, listener, it) } ?: TextToSpeech(app, listener)
    }

    private fun onInit(status: Int) {
        val t = tts
        if (status != TextToSpeech.SUCCESS || t == null) {
            statusText = "Narração em voz indisponível neste aparelho. O jogo segue em texto."
            return
        }
        engines = runCatching { t.engines.map { TtsEngineOption(it.name, it.label) } }.getOrDefault(emptyList())
        val r = t.setLanguage(Locale("pt", "BR"))
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            statusText = "Sem voz em português instalada neste mecanismo. Use \"Instalar vozes\" abaixo ou escolha outro mecanismo. O jogo segue em texto."
            return
        }
        val offline = runCatching { t.voices.orEmpty() }.getOrDefault(emptySet()).filter { v ->
            v.locale.language == "pt" && !v.isNetworkConnectionRequired &&
                TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in v.features.orEmpty()
        }
        // melhor primeiro: Brasil antes de Portugal, maior qualidade, menor latência
        val sorted = offline.sortedWith(compareBy<Voice>({ if (it.locale.country.equals("BR", true)) 0 else 1 }, { -it.quality }, { it.latency }, { it.name }))
        voices = sorted.mapIndexed { i, v -> VoiceOption(v.name, labelFor(v, i), v.quality, v.locale.country) }
        val saved = prefs.getString("voz", null)
        narratorVoice = sorted.firstOrNull { it.name == saved } ?: sorted.firstOrNull()
        pickDialogueVoice(sorted)
        narratorVoice?.let { t.voice = it }
        voiceName = narratorVoice?.name
        t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) { speaking = true }
            override fun onDone(id: String?) { if (id?.startsWith("fim") == true) speaking = false }
            @Deprecated("Deprecated in Java") override fun onError(id: String?) { speaking = false }
            override fun onError(id: String?, errorCode: Int) { speaking = false }
        })
        available = true
        statusText = describe()
    }

    private fun labelFor(v: Voice, i: Int): String {
        val q = when {
            v.quality >= Voice.QUALITY_VERY_HIGH -> "qualidade muito alta"
            v.quality >= Voice.QUALITY_HIGH -> "qualidade alta"
            v.quality >= Voice.QUALITY_NORMAL -> "qualidade normal"
            else -> "qualidade baixa"
        }
        val region = if (v.locale.country.equals("BR", true)) "Brasil" else v.locale.country.ifBlank { "português" }
        return "Voz ${i + 1} · $region · $q"
    }

    private fun pickDialogueVoice(sorted: List<Voice>) {
        // outra voz do Brasil, de qualidade parecida; se não houver, a mesma voz com tom diferente
        dialogueVoice = sorted.filter { it.name != narratorVoice?.name && it.locale.country == narratorVoice?.locale?.country }
            .maxByOrNull { it.quality }
    }

    private fun describe(): String {
        if (!available) return statusText
        val v = voices.firstOrNull { it.name == voiceName }
        val n = voices.size
        return (v?.label ?: "Voz pt-BR padrão") + " · offline" +
            (if (n > 1) " · $n vozes instaladas" else " · só 1 voz instalada; instale mais vozes para melhorar") +
            (if (characterVoices) (if (dialogueVoice != null) " · personagens com outra voz" else " · personagens com outro tom") else "")
    }

    // ------------------------------------------------------------------ fala

    /** Fala uma sequência de trechos; `true` = o trecho inteiro é fala de um personagem. */
    fun speakParts(parts: List<Pair<String, Boolean>>) {
        if (parts.all { it.first.isBlank() }) return
        last = parts
        if (!available || !enabled) return
        val t = tts ?: return
        val segs = SpeechScript.build(parts, TextToSpeech.getMaxSpeechInputLength() - 1)
        if (segs.isEmpty()) return
        t.stop()
        for ((i, s) in segs.withIndex()) {
            val asChar = characterVoices && s.dialogue
            val voice = if (asChar && dialogueVoice != null) dialogueVoice else narratorVoice
            voice?.let { t.voice = it }
            t.setSpeechRate(effRate())
            t.setPitch(if (asChar && dialogueVoice == null) (effPitch() * 0.86f).coerceAtLeast(0.5f) else effPitch())
            val isLast = i == segs.lastIndex
            t.speak(s.text, if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD, null, (if (isLast) "fim" else "s") + (counter++))
            if (s.pauseAfterMs > 0) t.playSilentUtterance(s.pauseAfterMs.toLong(), TextToSpeech.QUEUE_ADD, "p" + (counter++))
        }
        narratorVoice?.let { t.voice = it }
        t.setPitch(effPitch())
    }

    fun speak(text: String) = speakParts(listOf(text to false))

    /** Pula a fala atual. */
    fun skip() { tts?.stop(); speaking = false }

    /** Repete a última narração. */
    fun repeat() { if (available) { val e = enabled; enabled = true; speakParts(last); enabled = e } }

    fun preview() {
        val e = enabled; enabled = true
        speakParts(listOf(
            "A chuva bate nas janelas da estalagem. Lá dentro, o fogo crepita, e um bardo desafina no canto." to false,
            "Bem-vindos ao Javali Dourado, viajantes! Sentem-se perto do fogo." to true,
        ))
        enabled = e
    }

    // ------------------------------------------------------------------ ajustes (salvos)

    fun setOn(on: Boolean) { enabled = on; prefs.edit().putBoolean("ligada", on).apply(); if (!on) skip() }

    fun selectVoice(name: String) {
        val t = tts ?: return
        val v = runCatching { t.voices.orEmpty() }.getOrDefault(emptySet()).firstOrNull { it.name == name } ?: return
        narratorVoice = v; voiceName = name
        t.voice = v
        pickDialogueVoice(runCatching { t.voices.orEmpty() }.getOrDefault(emptySet())
            .filter { it.locale.language == "pt" && !it.isNetworkConnectionRequired && TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features.orEmpty() })
        prefs.edit().putString("voz", name).apply()
        statusText = describe()
    }

    fun updateRate(v: Float) { rate = v.coerceIn(0.5f, 1.6f); prefs.edit().putFloat("velocidade", rate).apply() }
    fun updatePitch(v: Float) { pitch = v.coerceIn(0.6f, 1.5f); prefs.edit().putFloat("tom", pitch).apply() }
    fun updateCharacterVoices(on: Boolean) { characterVoices = on; prefs.edit().putBoolean("vozes_personagens", on).apply(); statusText = describe() }

    fun selectEngine(pkg: String) {
        if (pkg == enginePkg) return
        enginePkg = pkg
        prefs.edit().putString("mecanismo", pkg).remove("voz").apply()
        shutdown()
        start()
    }

    /** Abre o instalador de vozes do mecanismo atual (vozes de alta qualidade são baixadas uma vez e funcionam offline). */
    fun installVoicesIntent(): Intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
        (enginePkg ?: tts?.defaultEngine)?.let { setPackage(it) }
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    /** Abre as configurações de "texto para fala" do Android. */
    fun ttsSettingsIntent(): Intent = Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /** Recarrega a lista de vozes (ex.: depois de instalar vozes novas). */
    fun reload() { shutdown(); start() }

    fun shutdown() { tts?.stop(); tts?.shutdown(); tts = null; available = false }
}
