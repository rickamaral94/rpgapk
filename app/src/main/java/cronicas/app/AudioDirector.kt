package cronicas.app

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Música ambiente por cena (loops em assets/audio/musica, troca com fade) e efeitos curtos (SoundPool,
 * assets/audio/sfx). Também vibra o aparelho em momentos fortes. Tudo é só apresentação: nenhum som decide nada.
 * Os ajustes ficam guardados no aparelho.
 */
class AudioDirector(private val ctx: Context) {
    private val prefs = ctx.getSharedPreferences("audio", Context.MODE_PRIVATE)
    private val main = Handler(Looper.getMainLooper())

    var musicOn by mutableStateOf(prefs.getBoolean("musica", true)); private set
    var animatedScenes by mutableStateOf(prefs.getBoolean("cenarios_animados", true)); private set
    var ambientOn by mutableStateOf(prefs.getBoolean("sons_ambiente", true)); private set
    fun updateAnimatedScenes(on: Boolean) {
        animatedScenes = on
        prefs.edit().putBoolean("cenarios_animados", on).apply()
    }
    fun updateAmbientOn(on: Boolean) {
        ambientOn = on
        prefs.edit().putBoolean("sons_ambiente", on).apply()
    }
    var effectsOn by mutableStateOf(prefs.getBoolean("efeitos", true)); private set
    var musicVolume by mutableStateOf(prefs.getFloat("vol_musica", 0.45f)); private set
    var effectsVolume by mutableStateOf(prefs.getFloat("vol_efeitos", 0.9f)); private set
    var diceAnimation by mutableStateOf(prefs.getBoolean("dado_animado", true)); private set
    var vibration by mutableStateOf(prefs.getBoolean("vibrar", true)); private set
    /** Mostrar a opção de digitar um dado físico (desligado: o app sempre rola o d20 na tela). */
    var physicalDice by mutableStateOf(prefs.getBoolean("dado_fisico", false)); private set
    /** Trilha pedida agora (mesmo com a música desligada, para retomar ao ligar). */
    var currentTrack by mutableStateOf<String?>(null); private set
    /** Trilha que está de fato tocando (para a tela de ajustes e os testes). */
    var playingTrack by mutableStateOf<String?>(null); private set

    private var player: MediaPlayer? = null
    private var fading: MediaPlayer? = null
    private var ducked = false
    private var foreground = true
    private var fadeStep: Runnable? = null
    private var fadeOutStep: Runnable? = null
    /** Volume de fato aplicado ao player atual (o fade-out parte dele, não do alvo). */
    private var appliedVolume = 0f
    /** Geração dos efeitos agendados: fechar campanha/segundo plano invalida os pendentes. */
    private var sfxGen = 0

    private val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private val pool: SoundPool = SoundPool.Builder().setMaxStreams(6)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
        .build()
    private val sounds = mutableMapOf<String, Int>()
    /** Efeitos já tocados (para os testes conferirem que o som certo foi pedido). */
    val played = java.util.Collections.synchronizedList(mutableListOf<String>())

    init {
        runCatching {
            ctx.assets.list("audio/sfx").orEmpty().filter { it.endsWith(".ogg") }.forEach { f ->
                ctx.assets.openFd("audio/sfx/$f").use { fd -> sounds[f.removeSuffix(".ogg")] = pool.load(fd, 1) }
            }
        }.onFailure { Log.w(TAG, "efeitos indisponíveis: ${it.message}") }
    }

    // ------------------------------------------------------------------ música
    /** Pede uma trilha; se já for a atual, não faz nada. */
    fun music(track: String?) {
        if (track == currentTrack) return
        currentTrack = track
        if (musicOn && foreground) startTrack(track)
    }

    private fun targetVolume() = musicVolume * (if (ducked) 0.35f else 1f)

    private fun startTrack(track: String?) {
        val old = player
        player = null
        playingTrack = null
        if (old != null) fadeOut(old)
        if (track == null) return
        // prepareAsync: abrir e decodificar o começo do OGG não trava a tela (no aparelho lento isso levava centenas de ms)
        val mp = MediaPlayer()
        runCatching {
            ctx.assets.openFd("audio/musica/$track.ogg").use { fd -> mp.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length) }
            mp.setAudioAttributes(attrs)
            mp.isLooping = true
            mp.setVolume(0f, 0f)
        }.onFailure { Log.w(TAG, "música $track: ${it.message}"); mp.release(); if (currentTrack == track) currentTrack = null; return }
        player = mp
        mp.setOnPreparedListener {
            if (player === it && musicOn && foreground) {
                runCatching { it.start() }
                Log.i(TAG, "musica $track")
                playingTrack = track
                fadeIn(it)
            }
        }
        mp.setOnErrorListener { p, what, extra ->
            Log.w(TAG, "música $track: erro $what/$extra")
            if (player === p) { player = null; playingTrack = null; if (currentTrack == track) currentTrack = null }
            runCatching { p.release() }
            true
        }
        mp.prepareAsync()
    }

    private fun fadeIn(mp: MediaPlayer) {
        fadeStep?.let { main.removeCallbacks(it) }
        var k = 0
        val steps = 20
        val r = object : Runnable {
            override fun run() {
                if (player !== mp) return
                k++
                val v = targetVolume() * k / steps
                appliedVolume = v
                runCatching { mp.setVolume(v, v) }
                if (k < steps) main.postDelayed(this, 75)
            }
        }
        fadeStep = r
        main.post(r)
    }

    private fun fadeOut(mp: MediaPlayer) {
        fadeOutStep?.let { main.removeCallbacks(it) }
        fading?.let { if (it !== mp) runCatching { it.release() } }
        fading = mp
        var k = 20
        val start = appliedVolume
        val r = object : Runnable {
            override fun run() {
                k--
                val v = start * k / 20
                runCatching { mp.setVolume(v, v) }
                if (k > 0) main.postDelayed(this, 60)
                else { runCatching { mp.stop(); mp.release() }; if (fading === mp) fading = null }
            }
        }
        fadeOutStep = r
        main.post(r)
    }

    private fun applyVolume() {
        val v = targetVolume()
        appliedVolume = v
        player?.let { runCatching { it.setVolume(v, v) } }
    }

    /** Abaixa a música enquanto o narrador fala. */
    fun duck(on: Boolean) { if (ducked != on) { ducked = on; applyVolume() } }

    /** O app foi para segundo plano (ou voltou): a música para e retoma. */
    fun setForeground(on: Boolean) {
        if (foreground == on) return
        foreground = on
        if (!on) { sfxGen++; player?.let { runCatching { it.pause() } } }
        else if (musicOn) {
            val p = player
            if (p != null && playingTrack == currentTrack) runCatching { p.start() } else startTrack(currentTrack)
        }
    }

    // ------------------------------------------------------------------ efeitos
    /** [pan] de -1 (só esquerda) a 1 (só direita); em efeitos estéreo, desloca o som inteiro para um lado. */
    fun sfx(name: String, volume: Float = 1f, rate: Float = 1f, pan: Float = 0f) {
        // registro só para testes: mantém os últimos 200, senão a sessão longa retém milhares de strings
        synchronized(played) { played += name; while (played.size > 200) played.removeAt(0) }
        if (!effectsOn || !foreground) return
        val id = sounds[name] ?: return
        Log.i(TAG, "efeito $name")
        val v = (effectsVolume * volume).coerceIn(0f, 1f)
        val p = pan.coerceIn(-1f, 1f)
        pool.play(id, v * minOf(1f, 1f - p), v * minOf(1f, 1f + p), 1, 0, rate)
    }

    val isForeground: Boolean get() = foreground

    /** Toca vários efeitos em sequência, com atraso em milissegundos desde agora. */
    fun sfxAt(delayMs: Long, name: String, volume: Float = 1f) {
        val gen = sfxGen
        if (delayMs <= 0) sfx(name, volume)
        else main.postDelayed({ if (gen == sfxGen) sfx(name, volume) }, delayMs)
    }

    /** Cancela efeitos agendados ainda não tocados (ex.: fechar a campanha no meio da sequência). */
    fun cancelScheduledSfx() { sfxGen++ }

    /** Quantas vibrações o app pediu (para os testes: o emulador não vibra). */
    var vibrationRequests = 0; private set

    fun vibrate(pattern: LongArray) {
        if (!vibration) return
        vibrationRequests++
        Log.i(TAG, "vibrar ${pattern.size / 2}")
        runCatching {
            val v: Vibrator = if (Build.VERSION.SDK_INT >= 31) (ctx.getSystemService(VibratorManager::class.java)).defaultVibrator
            else @Suppress("DEPRECATION") (ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator)
            if (!v.hasVibrator()) return
            v.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }

    // ------------------------------------------------------------------ ajustes
    fun updateMusicOn(on: Boolean) {
        val was = musicOn
        musicOn = on; prefs.edit().putBoolean("musica", on).apply()
        if (on) { if (!was && foreground) startTrack(currentTrack) }
        else { player?.let { fadeOut(it) }; player = null; playingTrack = null; Log.i(TAG, "musica desligada") }
    }
    fun updateEffectsOn(on: Boolean) { effectsOn = on; prefs.edit().putBoolean("efeitos", on).apply() }
    fun updateMusicVolume(v: Float) { musicVolume = v; prefs.edit().putFloat("vol_musica", v).apply(); applyVolume() }
    fun updateEffectsVolume(v: Float) { effectsVolume = v; prefs.edit().putFloat("vol_efeitos", v).apply() }
    fun updateDiceAnimation(on: Boolean) { diceAnimation = on; prefs.edit().putBoolean("dado_animado", on).apply() }
    fun updateVibration(on: Boolean) { vibration = on; prefs.edit().putBoolean("vibrar", on).apply() }
    fun updatePhysicalDice(on: Boolean) { physicalDice = on; prefs.edit().putBoolean("dado_fisico", on).apply() }

    fun release() {
        main.removeCallbacksAndMessages(null)
        player?.let { runCatching { it.release() } }; player = null
        fading?.let { runCatching { it.release() } }; fading = null
        pool.release()
    }

    companion object { const val TAG = "CronicasAudio" }
}
