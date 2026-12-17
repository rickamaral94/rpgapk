package cronicas.engine

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.security.MessageDigest
import java.util.UUID

fun CampaignState.hasValidEnding(): Boolean = phase == Phase.FIM && endingId != null &&
    cronicas.engine.campaign.Campaigns.byId(contentId)?.endings?.any { it.id == endingId } == true

val GameJson = Json { ignoreUnknownKeys = true; encodeDefaults = true; allowStructuredMapKeys = true }

@Serializable
data class CampaignSummary(
    val id: String, val name: String, val updatedAt: Long, val sceneTitle: String, val act: Int,
    val characters: List<String>, val ended: Boolean, val dm: DmMode,
    val contentId: String = "", val adventure: String = "",
)

@Serializable
data class BackupFile(
    val formato: String = FORMAT,
    val versao: Int = VERSION,
    val exportadoEm: Long,
    val sha256: String,
    val campanha: String,
) {
    companion object {
        const val FORMAT = "cronicas-da-mare-backup"
        const val VERSION = 1
    }
}

class BackupException(msg: String) : Exception(msg)

/**
 * Armazenamento das campanhas em arquivos JSON (um por campanha), com gravação atômica e cópia de segurança.
 * Puro Kotlin/JVM: usado pelo app Android e pelos testes.
 */
class SaveStore(private val dir: File, private val contents: List<CampaignContent>) {
    constructor(dir: File, content: CampaignContent) : this(dir, listOf(content))
    init { dir.mkdirs() }

    private fun contentOf(s: CampaignState): CampaignContent =
        contents.firstOrNull { it.id == s.contentId } ?: throw BackupException("Este save é de uma aventura que esta versão do app não conhece (${s.contentId}).")

    private fun file(id: String) = File(dir, "campanha_$id.json")
    private fun bak(id: String) = File(dir, "campanha_$id.json.bak")

    fun save(s: CampaignState, now: Long = System.currentTimeMillis()) {
        s.updatedAt = now
        val json = GameJson.encodeToString(s)
        val f = file(s.id)
        val tmp = File(dir, "campanha_${s.id}.json.tmp")
        java.io.FileOutputStream(tmp).use { out -> out.write(json.toByteArray()); out.fd.sync() }
        if (f.exists()) f.copyTo(bak(s.id), overwrite = true)
        if (!tmp.renameTo(f)) { f.delete(); if (!tmp.renameTo(f)) throw IllegalStateException("Falha ao gravar o save.") }
    }

    fun load(id: String): CampaignState {
        val f = file(id)
        return try {
            GameJson.decodeFromString<CampaignState>(f.readText()).also { validate(it) }
        } catch (t: Throwable) {
            // Recupera da cópia anterior se o arquivo principal estiver corrompido
            val b = bak(id)
            if (b.exists()) GameJson.decodeFromString<CampaignState>(b.readText()).also { validate(it) } else throw t
        }
    }

    fun delete(id: String) { file(id).delete(); bak(id).delete(); File(dir, "campanha_$id.json.tmp").delete() }

    fun exists(id: String): Boolean = file(id).exists() || bak(id).exists()

    fun list(): List<CampaignSummary> = dir.listFiles { f -> f.name.startsWith("campanha_") && f.name.endsWith(".json") }
        .orEmpty().mapNotNull { f ->
            runCatching {
                // principal corrompido mas .bak íntegro: a campanha continua listada (load já recupera)
                val s = runCatching { GameJson.decodeFromString<CampaignState>(f.readText()) }
                    .getOrElse { GameJson.decodeFromString<CampaignState>(File(dir, f.name + ".bak").readText()) }
                val c = contentOf(s)
                val sc = c.scene(s.sceneId)
                CampaignSummary(s.id, s.name, s.updatedAt, sc.title, sc.act, s.characters.map { it.name }, s.hasValidEnding(), s.dmPreference, c.id, c.title)
            }.getOrNull()
        }.sortedByDescending { it.updatedAt }

    private fun validate(s: CampaignState) {
        val content = contentOf(s)
        if (!content.hasScene(s.sceneId)) throw BackupException("Save inválido: cena desconhecida ${s.sceneId}.")
        if (s.characters.isEmpty()) throw BackupException("Save inválido: sem personagens.")
        s.closeDispatch()
        s.retireStoryItems()
        content.restoreChronicle(s)
        content.settleObjectives(s, s.phase == Phase.FIM) {}
    }

    // ------------------------------------------------------------------ backup
    fun exportBackup(id: String, now: Long = System.currentTimeMillis()): String {
        val s = load(id)
        val campaign = GameJson.encodeToString(s)
        return GameJson.encodeToString(BackupFile(exportadoEm = now, sha256 = sha256(campaign), campanha = campaign))
    }

    /** Restaura um backup. Se já existir uma campanha com o mesmo id, cria uma cópia com novo id (nunca sobrescreve sem querer). */
    fun importBackup(text: String, replaceExisting: Boolean = false): CampaignState {
        val s = inspectBackup(text)
        val target = if (!replaceExisting && file(s.id).exists()) {
            val copy = GameJson.decodeFromString<CampaignState>(GameJson.encodeToString(s).replace("\"id\":\"${s.id}\"", "\"id\":\"${UUID.randomUUID()}\""))
            copy.name = s.name + " (restaurada)"
            copy
        } else s
        save(target, target.updatedAt)
        return target
    }

    /** Lê e confere um backup (formato, versão, soma SHA-256 e consistência) sem gravar nada. */
    fun inspectBackup(text: String): CampaignState {
        val b = try { GameJson.decodeFromString<BackupFile>(text) } catch (t: Throwable) { throw BackupException("Arquivo de backup ilegível.") }
        if (b.formato != BackupFile.FORMAT) throw BackupException("Este arquivo não é um backup do Crônicas da Maré.")
        if (b.versao > BackupFile.VERSION) throw BackupException("Backup feito por uma versão mais nova do app.")
        if (sha256(b.campanha) != b.sha256) throw BackupException("Backup corrompido (soma de verificação não confere).")
        val s = try { GameJson.decodeFromString<CampaignState>(b.campanha) } catch (t: Throwable) { throw BackupException("Dados da campanha inválidos.") }
        validate(s)
        return s
    }

    companion object {
        fun sha256(t: String): String = MessageDigest.getInstance("SHA-256").digest(t.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}

/** Cópia profunda (via JSON) — a interface desenha a partir de cópias, nunca do estado que o motor está alterando. */
fun CampaignState.deepCopy(): CampaignState = GameJson.decodeFromString(CampaignState.serializer(), GameJson.encodeToString(CampaignState.serializer(), this))
