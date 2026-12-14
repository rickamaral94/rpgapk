package cronicas.engine.voice

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Configuração de uma voz Piper (o .onnx.json que acompanha o modelo) e a conversão de fonemas em números de entrada.
 * Segue o formato do Piper 1.5: "^", "_", e depois cada fonema seguido de "_", e "$" no fim; os ditongos listados em
 * vowel_clusters viram um símbolo só.
 */
@Serializable
data class PiperVoiceConfig(
    val audio: Audio,
    val inference: Inference = Inference(),
    @SerialName("num_speakers") val numSpeakers: Int = 1,
    @SerialName("phoneme_id_map") val phonemeIdMap: Map<String, List<Int>>,
    @SerialName("vowel_clusters") val vowelClusters: List<List<String>> = emptyList(),
    @SerialName("phoneme_counts") val phonemeCounts: Map<String, Int> = emptyMap(),
    @SerialName("piper_version") val piperVersion: String = "",
    val dataset: String = "",
) {
    @Serializable data class Audio(@SerialName("sample_rate") val sampleRate: Int)
    @Serializable data class Inference(
        @SerialName("noise_scale") val noiseScale: Float = 0.667f,
        @SerialName("length_scale") val lengthScale: Float = 1f,
        @SerialName("noise_w") val noiseW: Float = 0.8f,
    )

    /** Junta os ditongos conhecidos ("a","ɪ" -> "aɪ"), como o Piper faz antes de converter. */
    fun mergeClusters(phones: List<String>): List<String> {
        if (vowelClusters.isEmpty()) return phones
        val maxLen = vowelClusters.maxOf { it.size }
        val set = vowelClusters.toSet()
        val out = ArrayList<String>(phones.size)
        var i = 0
        while (i < phones.size) {
            var matched = 0
            for (n in minOf(maxLen, phones.size - i) downTo 2) {
                if (phones.subList(i, i + n) in set) { matched = n; break }
            }
            if (matched > 0) { out += phones.subList(i, i + matched).joinToString(""); i += matched }
            else { out += phones[i]; i++ }
        }
        return out
    }

    /** Uma frase de fonemas (saída de [PtPhonemizer]) -> números de entrada do modelo. Fonemas desconhecidos são pulados. */
    fun toIds(sentence: List<String>, unknown: MutableList<String>? = null): LongArray {
        val pad = phonemeIdMap.getValue(PAD)
        val ids = ArrayList<Int>(sentence.size * 2 + 4)
        ids += phonemeIdMap.getValue(BOS); ids += pad
        for (p in mergeClusters(sentence)) {
            val id = phonemeIdMap[p]
            if (id == null) { unknown?.add(p); continue }
            ids += id; ids += pad
        }
        ids += phonemeIdMap.getValue(EOS)
        return LongArray(ids.size) { ids[it].toLong() }
    }

    companion object {
        const val PAD = "_"
        const val BOS = "^"
        const val EOS = "$"
        private val json = Json { ignoreUnknownKeys = true }
        fun parse(text: String): PiperVoiceConfig = json.decodeFromString(serializer(), text)
    }
}
