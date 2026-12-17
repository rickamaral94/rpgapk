package cronicas.app

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.app.DownloadManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cronicas.engine.voice.PiperVoiceConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.FloatBuffer
import java.nio.LongBuffer
import kotlin.math.abs
import kotlin.math.max

/**
 * Vozes neurais do narrador: modelos Piper (VITS) em português do Brasil, rodando no aparelho com o ONNX Runtime.
 * Os modelos são baixados uma vez (com SHA-256 conferido) e depois funcionam sem internet. A configuração de cada
 * voz (.onnx.json) vai dentro do app, em assets/vozes. A pronúncia é feita pelo fonetizador do próprio jogo
 * (cronicas.engine.voice.PtPhonemizer), sem eSpeak.
 */
object NeuralVoiceSpec {
    data class Spec(val id: String, val name: String, val role: String, val file: String, val url: String,
                    val size: Long, val sha256: String) {
        val asset get() = "vozes/$file.json"
        val sizeText get() = String.format(java.util.Locale("pt", "BR"), "%.0f MB", size / 1e6)
    }

    // revisão fixa do repositório das vozes: o arquivo baixado é sempre o mesmo que foi testado
    private const val BASE = "https://huggingface.co/rhasspy/piper-voices/resolve/8906ee338f2b6ae9049217f711d93875525f4eb6/pt/pt_BR"

    val FABER = Spec("faber", "Faber", "narrador", "pt_BR-faber-medium.onnx", "$BASE/faber/medium/pt_BR-faber-medium.onnx",
        63_221_984L, "75e913eb463db0b6ac7ddf68d3e4c9ac19ace36dc3b710a81039b448352b8ffc")
    val CADU = Spec("cadu", "Cadu", "personagens", "pt_BR-cadu-medium.onnx", "$BASE/cadu/medium/pt_BR-cadu-medium.onnx",
        63_221_984L, "d5a662e3f606d5a49dd29ba9ce90c304ae45dd9543f8b0c773bcb0de282499de")
    val all = listOf(FABER, CADU)
    const val LICENSE = "Piper (rhasspy/piper-voices), vozes treinadas em dados CC0"
}

/** Estado de uma voz para a tela: instalada, baixando, conferindo, erro. */
data class NeuralVoiceState(val installed: Boolean, val downloaded: Long = 0, val total: Long = 0,
                            val working: String? = null, val error: String? = null, val paused: Boolean = false) {
    val downloading get() = total > 0 && working == null
}

/** Arquivos das vozes neurais: download pelo DownloadManager, conferência e importação manual. */
class NeuralVoiceFiles(private val ctx: Context, private val scope: CoroutineScope) {
    private val prefs = ctx.getSharedPreferences("vozes_neurais", Context.MODE_PRIVATE)
    private val dir: File = (ctx.getExternalFilesDir("vozes") ?: File(ctx.filesDir, "vozes")).also { it.mkdirs() }
    private val dm = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    val states = mutableStateMapOf<String, NeuralVoiceState>()
    private val polls = mutableMapOf<String, Job>()
    var onChange: () -> Unit = {}

    init {
        for (v in NeuralVoiceSpec.all) {
            states[v.id] = NeuralVoiceState(installed(v))
            if (prefs.getLong("dl_${v.id}", -1) >= 0) watch(v)
        }
    }

    fun file(v: NeuralVoiceSpec.Spec) = File(dir, v.file)
    private fun part(v: NeuralVoiceSpec.Spec) = File(dir, v.file + ".part")

    fun installed(v: NeuralVoiceSpec.Spec): Boolean {
        val f = file(v)
        return f.exists() && f.length() == v.size && prefs.getString("ok_${v.id}", null) == "${f.length()}:${f.lastModified()}"
    }

    fun download(v: NeuralVoiceSpec.Spec, allowMobile: Boolean) {
        cancel(v)
        part(v).delete()
        val req = DownloadManager.Request(Uri.parse(v.url))
            .setTitle("Crônicas da Maré — voz ${v.name}")
            .setDescription("Voz neural do ${v.role} · ${v.sizeText}")
            .setDestinationUri(Uri.fromFile(part(v)))
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(allowMobile)
            .setAllowedOverRoaming(false)
        val id = runCatching { dm.enqueue(req) }.getOrElse {
            states[v.id] = NeuralVoiceState(false, error = "Não foi possível iniciar o download: ${it.message}"); return
        }
        prefs.edit().putLong("dl_${v.id}", id).apply()
        states[v.id] = NeuralVoiceState(false, 0, v.size)
        watch(v)
    }

    fun cancel(v: NeuralVoiceSpec.Spec) {
        val id = prefs.getLong("dl_${v.id}", -1)
        if (id >= 0) { runCatching { dm.remove(id) }; prefs.edit().remove("dl_${v.id}").apply() }
        polls.remove(v.id)?.cancel()
        states[v.id] = NeuralVoiceState(installed(v))
    }

    fun delete(v: NeuralVoiceSpec.Spec) {
        cancel(v)
        file(v).delete(); part(v).delete()
        prefs.edit().remove("ok_${v.id}").apply()
        states[v.id] = NeuralVoiceState(false)
        onChange()
    }

    private fun watch(v: NeuralVoiceSpec.Spec) {
        polls.remove(v.id)?.cancel()
        polls[v.id] = scope.launch {
            while (isActive) {
                val id = prefs.getLong("dl_${v.id}", -1)
                if (id < 0) break
                val q = withContext(Dispatchers.IO) {
                    dm.query(DownloadManager.Query().setFilterById(id)).use { c ->
                        if (!c.moveToFirst()) null else Triple(
                            c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
                            c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
                            c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON)))
                    }
                }
                if (q == null) { prefs.edit().remove("dl_${v.id}").apply(); states[v.id] = NeuralVoiceState(installed(v)); break }
                val (status, bytes, reason) = q
                when (status) {
                    DownloadManager.STATUS_SUCCESSFUL -> {
                        prefs.edit().remove("dl_${v.id}").apply()
                        install(v, part(v)); break
                    }
                    DownloadManager.STATUS_FAILED -> {
                        prefs.edit().remove("dl_${v.id}").apply(); runCatching { dm.remove(id) }
                        states[v.id] = NeuralVoiceState(false, error = "O download falhou (código $reason). Verifique a conexão e tente de novo.")
                        break
                    }
                    else -> states[v.id] = NeuralVoiceState(false, bytes, v.size, paused = status == DownloadManager.STATUS_PAUSED)
                }
                delay(700)
            }
        }
    }

    /** Importa o .onnx escolhido pelo usuário (para quem baixou no computador). */
    fun import(v: NeuralVoiceSpec.Spec, uri: Uri) {
        states[v.id] = NeuralVoiceState(false, working = "Copiando…")   // já, para a tela não mostrar o erro anterior
        scope.launch {
            val err = withContext(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openInputStream(uri)?.use { input ->
                        part(v).outputStream().use { out ->
                            val buf = ByteArray(1 shl 20); var total = 0L
                            while (true) {
                                val n = input.read(buf); if (n <= 0) break
                                total += n
                                if (total > v.size) { part(v).delete(); return@runCatching "Arquivo maior que a voz esperada; descartado sem copiar tudo." }
                                out.write(buf, 0, n)
                            }
                        }
                    } ?: return@runCatching "Não foi possível abrir o arquivo."
                    null
                }.getOrElse { "Falha ao copiar: ${it.message}" }
            }
            if (err != null) { states[v.id] = NeuralVoiceState(false, error = err); return@launch }
            install(v, part(v))
        }
    }

    private suspend fun install(v: NeuralVoiceSpec.Spec, src: File) {
        states[v.id] = NeuralVoiceState(false, working = "Conferindo integridade (SHA-256)…")
        val err = withContext(Dispatchers.IO) {
            when {
                !src.exists() -> "Arquivo baixado não encontrado."
                src.length() != v.size -> { val got = src.length(); src.delete(); "Tamanho inesperado ($got bytes; esperado ${v.size}). O arquivo foi descartado." }
                ModelManager.sha256(src) != v.sha256 -> { src.delete(); "Soma SHA-256 não confere: arquivo corrompido ou diferente. Foi descartado." }
                else -> {
                    val f = file(v); f.delete()
                    if (!src.renameTo(f)) "Não foi possível mover o arquivo da voz."
                    else { prefs.edit().putString("ok_${v.id}", "${f.length()}:${f.lastModified()}").apply(); null }
                }
            }
        }
        states[v.id] = NeuralVoiceState(err == null, error = err)
        onChange()
    }
}

/** Um modelo Piper carregado no ONNX Runtime. */
class PiperSynth(file: File, val config: PiperVoiceConfig) : AutoCloseable {
    private val env = OrtEnvironment.getEnvironment()
    private val session: OrtSession = OrtSession.SessionOptions().use { opts ->
        opts.setIntraOpNumThreads(Runtime.getRuntime().availableProcessors().coerceIn(1, 4))
        // otimização básica: carrega na metade do tempo da completa, com a mesma velocidade de síntese (medido no computador)
        opts.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.BASIC_OPT)
        env.createSession(file.absolutePath, opts)
    }
    private val needsSid = "sid" in session.inputNames

    /** Uma frase (números de entrada) -> áudio mono em float, na taxa da voz. */
    fun synth(ids: LongArray, lengthScale: Float): FloatArray {
        val inf = config.inference
        val tensors = mutableListOf<OnnxTensor>()
        try {
            val inputs = mutableMapOf<String, OnnxTensor>()
            fun put(name: String, t: OnnxTensor) { tensors += t; inputs[name] = t }
            put("input", OnnxTensor.createTensor(env, LongBuffer.wrap(ids), longArrayOf(1, ids.size.toLong())))
            put("input_lengths", OnnxTensor.createTensor(env, LongBuffer.wrap(longArrayOf(ids.size.toLong())), longArrayOf(1)))
            put("scales", OnnxTensor.createTensor(env, FloatBuffer.wrap(floatArrayOf(inf.noiseScale, lengthScale, inf.noiseW)), longArrayOf(3)))
            if (needsSid) put("sid", OnnxTensor.createTensor(env, LongBuffer.wrap(longArrayOf(0)), longArrayOf(1)))
            session.run(inputs).use { r ->
                val fb = (r[0] as OnnxTensor).floatBuffer
                return FloatArray(fb.remaining()).also { fb.get(it) }
            }
        } finally { tensors.forEach { it.close() } }
    }

    override fun close() = session.close()

    companion object {
        /** Mesmo ajuste de volume do Piper: cada frase com pico perto do máximo. */
        fun normalize(a: FloatArray, peak: Float = 0.92f): FloatArray {
            var m = 1e-4f
            for (x in a) m = max(m, abs(x))
            val g = peak / m
            for (i in a.indices) a[i] *= g
            return a
        }

        /**
         * Muda o tom reamostrando: p < 1 deixa mais grave (e mais longo). Quem chama sintetiza com a duração
         * multiplicada por p, para o ritmo final continuar o pedido.
         */
        fun repitch(a: FloatArray, p: Float): FloatArray {
            if (abs(p - 1f) < 0.01f) return a
            val n = (a.size / p).toInt()
            val out = FloatArray(n)
            for (i in 0 until n) {
                val x = i * p; val k = x.toInt(); val f = x - k
                val s0 = a.getOrElse(k) { 0f }; val s1 = a.getOrElse(k + 1) { s0 }
                out[i] = s0 + (s1 - s0) * f
            }
            return out
        }
    }
}

/** Saída de áudio em fluxo (uma trilha só para as duas vozes, que têm a mesma taxa). */
class PcmPlayer(val sampleRate: Int) {
    private val track: AudioTrack = AudioTrack.Builder()
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
        .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
            .setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
        .setTransferMode(AudioTrack.MODE_STREAM)
        .setBufferSizeInBytes(max(AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_FLOAT), sampleRate * 4 / 2))
        .build()
    @Volatile private var written = 0L
    @Volatile private var stopped = false

    /** A trilha nasceu utilizável? Se não, quem chama cai para a voz do Android. */
    val usable: Boolean get() = track.state == AudioTrack.STATE_INITIALIZED

    fun begin() { stopped = false; track.flush(); written = 0; track.play() }

    /** Escreve e espera haver espaço (bloqueia). Devolve false se a fala foi interrompida. */
    fun write(a: FloatArray): Boolean {
        var off = 0
        while (off < a.size) {
            if (stopped) return false
            val n = track.write(a, off, a.size - off, AudioTrack.WRITE_BLOCKING)
            if (n <= 0) return false
            off += n; written += n
        }
        return !stopped
    }

    /** Espera tocar tudo o que foi escrito, com prazo: trilha pausada por fora não pode prender a fala. */
    suspend fun drain() {
        val deadline = System.currentTimeMillis() + written * 1000L / sampleRate + 3000
        while (!stopped && (track.playbackHeadPosition.toLong() and 0xffffffffL) < written &&
            System.currentTimeMillis() < deadline) delay(40)
    }

    fun stopNow() { stopped = true; runCatching { track.pause(); track.flush() } }
    fun release() { stopNow(); track.release() }
}
