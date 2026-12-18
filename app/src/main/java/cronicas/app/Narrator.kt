package cronicas.app

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cronicas.engine.SpeechPart
import cronicas.engine.SpeechScript
import cronicas.engine.VoiceCasting
import cronicas.engine.VoiceGender
import cronicas.engine.voice.PiperVoiceConfig
import cronicas.engine.voice.PtPhonemizer
import cronicas.engine.voice.PtText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.Executors

/** Uma voz pt-BR instalada no aparelho, como aparece na tela de ajustes. */
data class VoiceOption(val name: String, val label: String, val quality: Int, val country: String)

/** Um mecanismo de voz (TTS) instalado no aparelho. */
data class TtsEngineOption(val pkg: String, val label: String)

/**
 * Narração em voz, sempre offline. Duas fontes, e a tela diz qual está falando:
 * - a voz neural do próprio app (modelos Piper baixados uma vez, rodando no aparelho; ver [NeuralVoiceSpec]);
 * - o TTS do Android, com as vozes instaladas no aparelho (também a reserva se a voz neural não estiver instalada
 *   ou falhar).
 *
 * Sobre o TTS do Android:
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
    /** Situação do TTS do Android quando ele não está pronto. */
    private var androidStatus = "Preparando voz…"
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

    private var last: List<SpeechPart> = emptyList()
    private var tts: TextToSpeech? = null
    private var narratorVoice: Voice? = null
    private var dialogueVoice: Voice? = null
    private var femaleVoice: Voice? = null
    private var maleVoice: Voice? = null
    private var counter = 0L

    // ------------------------------------------------------------------ voz neural
    private val mainScope: CoroutineScope = MainScope()
    val neuralFiles = NeuralVoiceFiles(app, mainScope).also { it.onChange = { neuralFailed = null; statusText = describe() } }
    /** Preferência: usar a voz neural quando instalada. */
    var preferNeural by mutableStateOf(prefs.getBoolean("neural", true)); private set
    /** Motivo da falha da voz neural neste aparelho (então usa o TTS do Android). */
    var neuralFailed by mutableStateOf<String?>(null); private set
    val neuralActive get() = preferNeural && neuralFailed == null && neuralFiles.states[NeuralVoiceSpec.FABER.id]?.installed == true
    /** Pode falar agora (voz neural ou do Android). */
    val ready get() = neuralActive || available
    private val synthThread = Executors.newSingleThreadExecutor { r -> Thread(r, "voz-neural").apply { priority = Thread.NORM_PRIORITY + 1 } }
    private val synthDispatcher = synthThread.asCoroutineDispatcher()
    private val phonemizer by lazy { PtPhonemizer() }
    private val synths = mutableMapOf<String, PiperSynth>()
    private var player: PcmPlayer? = null
    private val LOG = "CronicasVoz"
    private var neuralJob: Job? = null
    private var neuralGen = 0

    /** Medidas da última fala neural (para a tela de ajustes e para os testes). */
    data class NeuralStats(val firstAudioMs: Long, val audioSec: Float, val synthSec: Float, val sentences: Int) {
        val realTimeFactor get() = if (audioSec > 0) synthSec / audioSec else 0f
    }
    var neuralStats by mutableStateOf<NeuralStats?>(null); private set
    /** Só para testes: grava o áudio da próxima fala neural neste arquivo WAV. */
    @Volatile var recordTo: java.io.File? = null

    init {
        start()
        if (neuralActive) mainScope.launch(synthDispatcher) { runCatching { synthFor(NeuralVoiceSpec.FABER).synth(longArrayOf(1, 0, 2), 1f) } }
    }

    /** Carrega (uma vez) o modelo da voz; roda na linha da voz neural. */
    private fun synthFor(v: NeuralVoiceSpec.Spec): PiperSynth = synths.getOrPut(v.id) {
        val t = System.nanoTime()
        val cfg = PiperVoiceConfig.parse(app.assets.open(v.asset).bufferedReader().use { it.readText() })
        PiperSynth(neuralFiles.file(v), cfg).also {
            android.util.Log.i(LOG, "voz ${v.name} carregada em ${(System.nanoTime() - t) / 1_000_000} ms")
        }
    }

    /** Taxa de amostragem da voz, lida só da configuração (sem carregar o modelo). Faber e Cadu usam a mesma. */
    private fun sampleRateOf(v: NeuralVoiceSpec.Spec): Int =
        PiperVoiceConfig.parse(app.assets.open(v.asset).bufferedReader().use { it.readText() }).audio.sampleRate

    private fun dialogueVoiceInstalled() = neuralFiles.states[NeuralVoiceSpec.CADU.id]?.installed == true

    private fun speakNeural(parts: List<SpeechPart>) {
        stopNeural()
        tts?.stop() // uma fonte de cada vez: nada de TTS por baixo da voz neural
        // teto curto por trecho: síntese bloqueante não pode virar minutos de áudio numa frase só
        val segs = SpeechScript.build(parts, maxChars = 220)
        if (segs.isEmpty()) { speaking = false; return }
        speaking = true // duck/ambiente já reagem enquanto a primeira frase sintetiza
        val gen = ++neuralGen
        val withCharacters = characterVoices
        val cadu = dialogueVoiceInstalled()
        val rateNow = effRate(); val pitchNow = effPitch()
        val t0 = System.nanoTime()
        var synthNs = 0L; var audioSamples = 0L; var sentences = 0; var firstAudioMs = -1L; var sampleRate = 22050
        val rec = recordTo?.let { recordTo = null; it }
        val recBuf = if (rec != null) java.io.ByteArrayOutputStream() else null
        neuralJob = mainScope.launch {
            val ch = Channel<FloatArray>(2)
            val producer = launch(synthDispatcher) {
                try {
                    for (s in segs) {
                        val asChar = withCharacters && s.dialogue
                        val synth = if (asChar && cadu) synthFor(NeuralVoiceSpec.CADU) else synthFor(NeuralVoiceSpec.FABER)
                        // prosódia do trecho (SpeechScript): a voz neural não aceita marcação, então a
                        // pontuação vira ritmo (length_scale) e tom (repitch) por trecho.
                        // Gênero: não há voz neural feminina em pt-BR no Piper (Faber e Cadu são
                        // masculinas); a personagem feminina fala com a voz de personagem e o tom
                        // subido (VoiceCasting), que desloca também os formantes. Sem o Cadu, a
                        // base é o Faber e o mesmo fator se aplica sobre ele.
                        val segRate = (rateNow * s.rateFactor).coerceIn(0.5f, 1.6f)
                        // "voz própria" aqui é voz já do gênero: o Cadu é masculino, então só o
                        // personagem masculino tem voz própria na neural; a feminina compensa no tom
                        val genderPitch = if (asChar) VoiceCasting.pitchFor(s.voice,
                            hasOwnVoice = cadu && s.voice == VoiceGender.MASCULINO) else 1f
                        val p = (pitchNow * genderPitch * s.pitchFactor).coerceIn(0.5f, 1.5f)
                        val sr = synth.config.audio.sampleRate
                        sampleRate = sr
                        for (sent in phonemizer.phonemize(PtText.normalize(s.text))) {
                            val ts = System.nanoTime()
                            val raw = synth.synth(synth.config.toIds(sent), (1f / segRate) * p)
                            val audio = PiperSynth.repitch(PiperSynth.normalize(raw), p)
                            synthNs += System.nanoTime() - ts; audioSamples += audio.size; sentences++
                            android.util.Log.i(LOG, "frase ${sentences}: ${sent.size} fonemas, síntese ${(System.nanoTime() - ts) / 1_000_000} ms, " +
                                "áudio ${audio.size * 1000L / sr} ms (${synth.config.dataset})")
                            ch.send(audio)
                            ch.send(FloatArray(sr * 12 / 100))
                        }
                        if (s.pauseAfterMs > 0) ch.send(FloatArray((sr.toLong() * s.pauseAfterMs / 1000).toInt()))
                    }
                } catch (e: CancellationException) { throw e
                } catch (e: Throwable) {
                    withContext(Dispatchers.Main) { neuralBroke(e, if (gen == neuralGen) parts else null) }
                } finally { ch.close() }
            }
            // a saída de áudio não pode esperar a linha da síntese (que já está gerando a frase seguinte)
            val out = player ?: withContext(Dispatchers.IO) { PcmPlayer(sampleRateOf(NeuralVoiceSpec.FABER)) }.also { player = it }
            if (!out.usable) { // AudioTrack não inicializou: narração muda não pode passar em silêncio
                producer.cancel()
                if (gen == neuralGen) neuralBroke(IllegalStateException("saída de áudio indisponível"), parts)
                return@launch
            }
            var started = false
            withContext(Dispatchers.IO) {
                for (buf in ch) {
                    if (!started) {
                        out.begin(); started = true; firstAudioMs = (System.nanoTime() - t0) / 1_000_000
                        withContext(Dispatchers.Main) { if (gen == neuralGen) speaking = true }
                    }
                    recBuf?.let { b -> for (x in buf) { val v = (x.coerceIn(-1f, 1f) * 32767).toInt(); b.write(v and 0xff); b.write((v shr 8) and 0xff) } }
                    if (!out.write(buf)) break
                }
                out.drain()
            }
            producer.cancel()
            if (started) {
                neuralStats = NeuralStats(firstAudioMs, audioSamples / sampleRate.toFloat(), synthNs / 1e9f, sentences)
                statusText = describe()
            }
            if (rec != null && recBuf != null) withContext(Dispatchers.IO) { writeWav(rec, recBuf.toByteArray(), sampleRate) }
            if (gen == neuralGen) speaking = false
        }
    }

    private fun writeWav(f: java.io.File, pcm: ByteArray, rate: Int) {
        f.parentFile?.mkdirs()
        val h = java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        h.put("RIFF".toByteArray()); h.putInt(36 + pcm.size); h.put("WAVEfmt ".toByteArray()); h.putInt(16)
        h.putShort(1); h.putShort(1); h.putInt(rate); h.putInt(rate * 2); h.putShort(2); h.putShort(16)
        h.put("data".toByteArray()); h.putInt(pcm.size)
        f.outputStream().use { it.write(h.array()); it.write(pcm) }
    }

    private fun neuralBroke(e: Throwable, parts: List<SpeechPart>?) {
        android.util.Log.e(LOG, "voz neural falhou", e)
        neuralFailed = (e.message ?: e.javaClass.simpleName).take(160)
        // fechar sessão ONNX só na linha da síntese, nunca com um run() em andamento em outra linha
        synthThread.execute { synths.values.forEach { runCatching { it.close() } }; synths.clear() }
        statusText = describe()
        speaking = false
        player?.stopNow() // o fallback não fala por cima do áudio neural já enfileirado
        if (parts != null && available && enabled) speakAndroid(parts)
    }

    private fun stopNeural() {
        neuralGen++
        neuralJob?.cancel(); neuralJob = null
        player?.stopNow()
        speaking = false // senão o duck da música fica preso quando a fala é interrompida
    }

    fun setNeural(on: Boolean) {
        preferNeural = on; prefs.edit().putBoolean("neural", on).apply()
        neuralFailed = null
        if (!on) skip()
        statusText = describe()
    }

    private fun start() {
        available = false
        androidStatus = "Preparando voz…"; statusText = describe()
        val listener = TextToSpeech.OnInitListener { status -> onInit(status) }
        tts = enginePkg?.let { TextToSpeech(app, listener, it) } ?: TextToSpeech(app, listener)
    }

    private fun onInit(status: Int) {
        val t = tts
        if (status != TextToSpeech.SUCCESS || t == null) {
            androidStatus = "Narração em voz do Android indisponível neste aparelho. O jogo segue em texto."; statusText = describe()
            return
        }
        engines = runCatching { t.engines.map { TtsEngineOption(it.name, it.label) } }.getOrDefault(emptyList())
        val r = t.setLanguage(Locale("pt", "BR"))
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            androidStatus = "Sem voz em português instalada neste mecanismo. Use \"Instalar vozes\" abaixo ou escolha outro mecanismo. O jogo segue em texto."; statusText = describe()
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
            @Deprecated("Deprecated in Java") override fun onError(id: String?) { if (id?.startsWith("fim") == true) speaking = false }
            override fun onError(id: String?, errorCode: Int) { if (id?.startsWith("fim") == true) speaking = false }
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
        // vozes por gênero, quando o mecanismo as identifica no nome (female/male);
        // sem voz do gênero, o tom compensa (VoiceCasting.pitchFor)
        val sameCountry = sorted.filter { it.locale.country == narratorVoice?.locale?.country }
        femaleVoice = VoiceCasting.pickVoiceName(sameCountry.map { it.name }, VoiceGender.FEMININO)
            ?.let { name -> sameCountry.first { it.name == name } }
        maleVoice = VoiceCasting.pickVoiceName(sameCountry.map { it.name }, VoiceGender.MASCULINO)
            ?.let { name -> sameCountry.first { it.name == name } }
    }

    private fun describe(): String {
        if (neuralActive) {
            val slow = neuralStats?.let { it.sentences >= 2 && it.realTimeFactor > 1f } == true
            return "Voz neural do app: ${NeuralVoiceSpec.FABER.name} · no aparelho, offline" +
                (if (!characterVoices) "" else if (dialogueVoiceInstalled()) " · personagens: ${NeuralVoiceSpec.CADU.name} (femininas com tom mais alto)" else " · personagens com outro tom, femininas mais altas") +
                if (slow) ". Este aparelho gera a voz neural mais devagar do que ela fala, então pode haver pausas entre as frases; a voz do Android é mais leve." else ""
        }
        val prefix = when {
            preferNeural && neuralFailed != null -> "A voz neural falhou neste aparelho ($neuralFailed). Usando a voz do Android. "
            preferNeural -> "Voz neural não instalada; usando a voz do Android. "
            else -> ""
        }
        return prefix + describeAndroid()
    }

    private fun describeAndroid(): String {
        if (!available) return androidStatus
        val v = voices.firstOrNull { it.name == voiceName }
        val n = voices.size
        return (v?.label ?: "Voz pt-BR padrão") + " · offline" +
            (if (n > 1) " · $n vozes instaladas" else " · só 1 voz instalada; instale mais vozes para melhorar") +
            (if (characterVoices) (if (femaleVoice != null || maleVoice != null) " · personagens com voz feminina/masculina" else if (dialogueVoice != null) " · personagens com outra voz" else " · personagens com outro tom") else "")
    }

    // ------------------------------------------------------------------ fala

    /** Fala uma sequência de trechos; `true` = o trecho inteiro é fala de um personagem. */
    @JvmName("speakPartsPairs")
    fun speakParts(parts: List<Pair<String, Boolean>>) =
        speakParts(parts.map { SpeechPart(it.first, it.second) })

    /** Fala trechos com o gênero de quem fala, para casar a voz (feminina/masculina) com o personagem. */
    fun speakParts(parts: List<SpeechPart>) {
        if (parts.all { it.text.isBlank() }) return
        last = parts
        if (!enabled) return
        if (neuralActive) speakNeural(parts) else if (available) speakAndroid(parts)
    }

    private fun speakAndroid(parts: List<SpeechPart>) {
        stopNeural() // uma fonte de cada vez
        val t = tts ?: return
        val segs = SpeechScript.build(parts, TextToSpeech.getMaxSpeechInputLength() - 1)
        if (segs.isEmpty()) return
        t.stop()
        for ((i, s) in segs.withIndex()) {
            val asChar = characterVoices && s.dialogue
            // voz do gênero de quem fala, quando o aparelho tem uma; senão a voz de personagem
            // (ou a do narrador) com o tom compensando — nunca personagem feminina com voz masculina seca
            val genderVoice = if (!asChar) null else when (s.voice) {
                VoiceGender.FEMININO -> femaleVoice
                VoiceGender.MASCULINO -> maleVoice
                VoiceGender.NEUTRO -> null
            }
            val voice = genderVoice ?: if (asChar && dialogueVoice != null) dialogueVoice else narratorVoice
            voice?.let { t.voice = it }
            // prosódia do trecho (SpeechScript): pergunta sobe o tom, exclamação aperta o ritmo,
            // hesitação arrasta — nos dois mecanismos, com os mesmos fatores
            t.setSpeechRate((effRate() * s.rateFactor).coerceIn(0.5f, 1.6f))
            val genderPitch = if (asChar) VoiceCasting.pitchFor(s.voice, hasOwnVoice = genderVoice != null) else 1f
            t.setPitch((effPitch() * genderPitch * s.pitchFactor).coerceIn(0.5f, 1.5f))
            val isLast = i == segs.lastIndex
            t.speak(s.text, if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD, null, (if (isLast) "fim" else "s") + (counter++))
            if (s.pauseAfterMs > 0) t.playSilentUtterance(s.pauseAfterMs.toLong(), TextToSpeech.QUEUE_ADD, "p" + (counter++))
        }
        narratorVoice?.let { t.voice = it }
        t.setSpeechRate(effRate())
        t.setPitch(effPitch())
    }

    fun speak(text: String) = speakParts(listOf(text to false))

    /** Pula a fala atual. */
    fun skip() { stopNeural(); tts?.stop(); speaking = false }

    /** Repete a última narração. */
    fun repeat() { if (ready) { val e = enabled; enabled = true; speakParts(last); enabled = e } }

    fun preview() {
        val e = enabled; enabled = true
        speakParts(listOf(
            SpeechPart("A chuva bate nas janelas da estalagem. Lá dentro, o fogo crepita, e um bardo desafina no canto.", false),
            SpeechPart("Bem-vindos ao Javali Dourado, viajantes! Sentem-se perto do fogo... e contem: o que traz vocês aqui numa noite dessas?", true, VoiceGender.FEMININO),
            SpeechPart("E não reparem no bardo. Ele desafina, mas paga a conta em dia.", true, VoiceGender.MASCULINO),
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
        skip()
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
    fun reload() { skip(); shutdown(); start() }

    fun shutdown() { tts?.stop(); tts?.shutdown(); tts = null; available = false }

    /** Ao fechar o app: solta também a voz neural. */
    fun release() {
        shutdown(); stopNeural()
        val p = player; player = null
        synthThread.execute { synths.values.forEach { runCatching { it.close() } }; synths.clear(); p?.release() }
        synthThread.shutdown()
        mainScope.cancel()
    }
}
