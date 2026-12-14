package cronicas.app

import android.media.audiofx.Visualizer
import android.util.Log
import java.io.DataOutputStream
import java.io.File

/**
 * Grava o que o aparelho está tocando (a mistura final de música e efeitos), pelo Visualizer do Android na sessão 0.
 * Cada captura vira um registro no arquivo: hora (ms), pico e RMS medidos (mB), a forma de onda (1024 amostras de
 * 8 bits) e a FFT (1024 bytes: pares real/imag de 512 faixas). A análise é feita depois, no computador.
 * O emulador sem áudio de saída não grava o som em arquivo; o Visualizer lê a mistura antes da saída, então funciona.
 */
class OutputSpectrumRecorder(private val file: File) {
    private var vis: Visualizer? = null
    private var out: DataOutputStream? = null
    var captures = 0; private set
    var samplingRateMilliHz = 0; private set
    private var wave: ByteArray? = null

    fun start() {
        file.parentFile?.mkdirs()
        val o = DataOutputStream(file.outputStream().buffered(1 shl 16))
        out = o
        val v = Visualizer(0)
        v.enabled = false
        v.captureSize = Visualizer.getCaptureSizeRange()[1]
        v.scalingMode = Visualizer.SCALING_MODE_AS_PLAYED
        v.measurementMode = Visualizer.MEASUREMENT_MODE_PEAK_RMS
        samplingRateMilliHz = v.samplingRate
        o.writeInt(0x43524F4E) // "CRON"
        o.writeInt(samplingRateMilliHz)
        o.writeInt(v.captureSize)
        val m = Visualizer.MeasurementPeakRms()
        v.setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
            override fun onWaveFormDataCapture(vz: Visualizer, w: ByteArray, rate: Int) { wave = w.copyOf() }
            override fun onFftDataCapture(vz: Visualizer, fft: ByteArray, rate: Int) {
                val w = wave ?: return
                runCatching { vz.getMeasurementPeakRms(m) }
                synchronized(this@OutputSpectrumRecorder) {
                    val os = out ?: return
                    os.writeLong(System.currentTimeMillis())
                    os.writeInt(m.mPeak); os.writeInt(m.mRms)
                    os.write(w); os.write(fft)
                    captures++
                }
            }
        }, Visualizer.getMaxCaptureRate(), true, true)
        v.enabled = true
        vis = v
        Log.i("CronicasTeste", "gravação do som: ${samplingRateMilliHz / 1000} Hz, ${v.captureSize} amostras, ${Visualizer.getMaxCaptureRate() / 1000} capturas/s")
    }

    fun stop() {
        vis?.let { runCatching { it.enabled = false; it.release() } }
        vis = null
        synchronized(this) { out?.close(); out = null }
        Log.i("CronicasTeste", "gravação do som encerrada: $captures capturas em ${file.name}")
    }
}
