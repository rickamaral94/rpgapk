package cronicas.ai

import cronicas.engine.LlmBackend

/** Recebe pedaços de texto gerados pelo código nativo. */
fun interface ByteCallback { fun onBytes(bytes: ByteArray): Boolean }

/**
 * Ponte JNI para o llama.cpp (biblioteca librpgllama). Roda 100% no aparelho, sem rede.
 * Uma instância = um modelo carregado. Não é thread-safe: use uma geração por vez.
 */
class LlamaNative private constructor(private var handle: Long, override val modelName: String) : LlmBackend {

    val contextSize: Int get() = nativeContextSize(handle)

    @Synchronized
    override fun generate(system: String, user: String, grammar: String?, maxTokens: Int, temperature: Float, onText: ((String) -> Boolean)?): String {
        check(handle != 0L) { "Modelo já foi liberado." }
        val cb = onText?.let { f -> ByteCallback { b -> f(String(b, Charsets.UTF_8)) } }
        val out = nativeGenerate(handle, system.toByteArray(), user.toByteArray(), (grammar ?: "").toByteArray(),
            maxTokens, temperature, (System.nanoTime() and 0x7fffffff).toInt(), cb)
            ?: throw IllegalStateException("o modelo não conseguiu gerar texto")
        return String(out, Charsets.UTF_8)
    }

    @Synchronized
    fun close() { if (handle != 0L) { nativeFree(handle); handle = 0L } }

    companion object {
        @Volatile private var loaded = false

        /** No Android: System.loadLibrary("rpgllama"). No teste de host: caminho absoluto do .so. */
        @Synchronized
        fun loadLibrary(path: String? = null) {
            if (loaded) return
            if (path != null) System.load(path) else System.loadLibrary("rpgllama")
            loaded = true
        }

        fun open(modelPath: String, threads: Int, contextSize: Int = 4096, name: String = "modelo local"): LlamaNative {
            loadLibrary()
            val h = nativeLoad(modelPath, threads, contextSize)
            if (h == 0L) throw IllegalStateException("Não foi possível carregar o modelo (arquivo inválido ou memória insuficiente).")
            return LlamaNative(h, name)
        }

        @JvmStatic private external fun nativeLoad(path: String, threads: Int, nCtx: Int): Long
        @JvmStatic private external fun nativeFree(handle: Long)
        @JvmStatic private external fun nativeContextSize(handle: Long): Int
        @JvmStatic private external fun nativeGenerate(handle: Long, system: ByteArray, user: ByteArray, grammar: ByteArray, maxTokens: Int, temperature: Float, seed: Int, callback: ByteCallback?): ByteArray?
    }
}
