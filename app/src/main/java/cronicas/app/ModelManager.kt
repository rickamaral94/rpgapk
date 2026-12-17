package cronicas.app

import android.app.ActivityManager
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.StatFs
import java.io.File
import java.security.MessageDigest

/** O modelo de linguagem usado pelo Mestre IA. Baixado uma única vez; depois o jogo roda sem internet. */
object ModelSpec {
    const val NAME = "Qwen2.5 1.5B Instruct (Q4_K_M)"
    const val FILE = "qwen2.5-1.5b-instruct-q4_k_m.gguf"
    const val URL = "https://huggingface.co/Qwen/Qwen2.5-1.5B-Instruct-GGUF/resolve/main/qwen2.5-1.5b-instruct-q4_k_m.gguf"
    const val SIZE = 1_117_320_736L
    const val SHA256 = "6a1a2eb6d15622bf3c96857206351ba97e1af16c30d7a74ee38970e434e9407e"
    const val LICENSE = "Apache 2.0 (Alibaba Cloud / equipe Qwen)"
    /** RAM total mínima recomendada: o modelo ocupa ~1,2 GB + contexto + o próprio jogo. */
    const val MIN_RAM = 3L * 1024 * 1024 * 1024
    /** Espaço livre exigido: arquivo + margem. */
    const val MIN_FREE = SIZE + 300L * 1024 * 1024

    fun sizeText(bytes: Long = SIZE) = String.format(java.util.Locale("pt", "BR"), "%.2f GB", bytes / 1e9)
}

data class Requirement(val label: String, val ok: Boolean, val detail: String)

data class DownloadProgress(val bytes: Long, val total: Long, val status: Int, val reason: Int) {
    val running get() = status == DownloadManager.STATUS_RUNNING || status == DownloadManager.STATUS_PENDING || status == DownloadManager.STATUS_PAUSED
    val fraction get() = if (total > 0) bytes.toFloat() / total else 0f
}

class ModelManager(private val ctx: Context) {
    private val prefs = ctx.getSharedPreferences("modelo", Context.MODE_PRIVATE)
    val dir: File = (ctx.getExternalFilesDir("modelos") ?: File(ctx.filesDir, "modelos")).also { it.mkdirs() }
    val file = File(dir, ModelSpec.FILE)
    private val part = File(dir, ModelSpec.FILE + ".part")
    private val dm = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    /** Instalado = arquivo presente, do tamanho certo e com SHA-256 conferido. */
    val installed: Boolean
        get() = file.exists() && file.length() == ModelSpec.SIZE && prefs.getString("verificado", null) == "${file.length()}:${file.lastModified()}"

    val downloadId: Long get() = prefs.getLong("download", -1)

    fun cpuSupportsModel(): Boolean {
        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: ""
        if (abi == "x86_64") return true
        if (abi != "arm64-v8a") return false
        // A biblioteca foi compilada para ARMv8.2 com "dotprod" (quase todos os celulares de 2018 em diante).
        val features = runCatching { File("/proc/cpuinfo").readText() }.getOrDefault("")
        return features.contains("asimddp")
    }

    fun requirements(): List<Requirement> {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
        val free = runCatching { StatFs(dir.absolutePath).availableBytes }.getOrDefault(0L)
        val abi = Build.SUPPORTED_ABIS.joinToString()
        val needFree = if (installed) 0L else ModelSpec.MIN_FREE - (if (part.exists()) part.length() else 0L)
        val cpuOk = cpuSupportsModel() // lê /proc/cpuinfo uma vez só
        return listOf(
            Requirement("Processador compatível", cpuOk,
                if (cpuOk) "ABI $abi" else "ABI $abi — é preciso ARM64 com instruções dotprod (ARMv8.2) ou x86_64"),
            Requirement("Memória RAM (mínimo 3 GB)", mi.totalMem >= ModelSpec.MIN_RAM, "Este aparelho: ${ModelSpec.sizeText(mi.totalMem)}"),
            Requirement("Espaço livre (${ModelSpec.sizeText(ModelSpec.MIN_FREE)})", free >= needFree, "Disponível: ${ModelSpec.sizeText(free)}"),
        )
    }

    fun startDownload(allowMobileData: Boolean): Long {
        cancelDownload()
        part.delete()
        val req = DownloadManager.Request(Uri.parse(ModelSpec.URL))
            .setTitle("Crônicas da Maré — modelo do Mestre IA")
            .setDescription("${ModelSpec.NAME} · ${ModelSpec.sizeText()}")
            .setDestinationUri(Uri.fromFile(part))
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(allowMobileData)
            .setAllowedOverRoaming(false)
        val id = dm.enqueue(req)
        prefs.edit().putLong("download", id).apply()
        return id
    }

    fun cancelDownload() {
        val id = downloadId
        if (id >= 0) { dm.remove(id); prefs.edit().remove("download").apply() }
    }

    fun progress(): DownloadProgress? {
        val id = downloadId
        if (id < 0) return null
        dm.query(DownloadManager.Query().setFilterById(id)).use { c ->
            if (!c.moveToFirst()) return null
            return DownloadProgress(
                c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
                c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)),
                c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
                c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON)),
            )
        }
    }

    /** Depois do download: confere tamanho e SHA-256 e só então instala o arquivo. */
    fun finishDownload(onProgress: (Float) -> Unit): String? {
        val src = if (part.exists()) part else return "Arquivo baixado não encontrado."
        prefs.edit().remove("download").apply()
        return install(src, onProgress)
    }

    /** Importa um .gguf escolhido pelo usuário (para quem baixou no computador). */
    fun importFrom(uri: Uri, onProgress: (Float) -> Unit): String? {
        part.delete()
        ctx.contentResolver.openInputStream(uri)?.use { input ->
            part.outputStream().use { out ->
                val buf = ByteArray(1 shl 20); var n: Int; var total = 0L
                while (input.read(buf).also { n = it } > 0) {
                    total += n
                    // teto: arquivo maior que o modelo não enche o aparelho antes de ser descartado
                    if (total > ModelSpec.SIZE) { part.delete(); return "Arquivo maior que o modelo esperado; descartado sem copiar tudo." }
                    out.write(buf, 0, n)
                    onProgress((total.toFloat() / ModelSpec.SIZE).coerceAtMost(1f) * 0.5f)
                }
            }
        } ?: return "Não foi possível abrir o arquivo."
        return install(part) { onProgress(0.5f + it * 0.5f) }
    }

    private fun install(src: File, onProgress: (Float) -> Unit): String? {
        if (src.length() != ModelSpec.SIZE) {
            val got = src.length(); src.delete()
            return "Tamanho inesperado (${got} bytes; esperado ${ModelSpec.SIZE}). O arquivo foi descartado."
        }
        val sha = sha256(src, onProgress)
        if (sha != ModelSpec.SHA256) { src.delete(); return "Soma SHA-256 não confere: arquivo corrompido ou diferente. Foi descartado." }
        file.delete()
        if (!src.renameTo(file)) return "Não foi possível mover o arquivo do modelo."
        prefs.edit().putString("verificado", "${file.length()}:${file.lastModified()}").apply()
        return null
    }

    fun delete() {
        cancelDownload()
        file.delete(); part.delete()
        prefs.edit().remove("verificado").apply()
    }

    companion object {
        fun sha256(f: File, onProgress: (Float) -> Unit = {}): String {
            val md = MessageDigest.getInstance("SHA-256")
            val len = f.length().coerceAtLeast(1)
            f.inputStream().use { input ->
                val buf = ByteArray(1 shl 20); var n: Int; var done = 0L; var last = 0
                while (input.read(buf).also { n = it } > 0) {
                    md.update(buf, 0, n); done += n
                    val pct = (done * 100 / len).toInt()
                    if (pct != last) { last = pct; onProgress(done.toFloat() / len) }
                }
            }
            return md.digest().joinToString("") { "%02x".format(it) }
        }
    }
}
