package cronicas.engine

import cronicas.engine.campaign.*
import kotlinx.serialization.Serializable

@Serializable
data class Dispatch(val from: String, val faction: String, val change: Int, val at: Int, val news: String)

@Serializable
class Politics(
    val regional: MutableMap<String, Int> = mutableMapOf(),
    val standing: MutableMap<String, Int> = mutableMapOf(),
    val strength: MutableMap<String, Int> = mutableMapOf(),
    val rulers: MutableMap<String, String> = mutableMapOf(),
    val treaties: MutableMap<String, Boolean> = mutableMapOf(),
    val history: MutableList<String> = mutableListOf(),
    val mail: MutableList<Dispatch> = mutableListOf(),
    val gossip: MutableMap<String, String> = mutableMapOf(),
    var mission: String? = null,
    var destination: String? = null,
    var lastTick: Int = -1
)

data class Region(val id: String, val name: String, val crest: String, val aim: String,
    val rival: String, val service: String, val mission: String, val locations: Set<String>)

private val coast = listOf(
    Region("vila", "Porto de Brisaleira", "⚓", "Manter a vila abastecida", "consorcio",
        "Organizar a distribuição de peixe", "Levar as contas dos pescadores", setOf("vila","docas","farol","casa_ilda","templo","passadico")),
    Region("consorcio", "Rota do sal", "⚖", "Controlar o comércio da costa", "recife",
        "Conferir as cargas do entreposto", "Entregar o manifesto de sal", setOf("salinas","estrada","sino","garca")),
    Region("recife", "Costa das Conchas", "≈", "Preservar os caminhos do mar", "consorcio",
        "Marcar passagens seguras no recife", "Transmitir o aviso das marés", setOf("gruta_conchas","gruta_eco","leito","estrela"))
)
private val valley = listOf(
    Region("vila","Pedravau","✿","Garantir alimento ao vale","goblins","Reparar as carroças do moinho","Levar sementes aos povoados", setOf("pedravau","moinho","estrada","cemiterio")),
    Region("goblins","Toca Funda","◆","Proteger as galerias","vila","Sinalizar galerias instáveis","Transportar o mapa das galerias", setOf("toca_funda","monte")),
    Region("castelo","Corvalto","♜","Manter abertas as estradas","orcs","Acompanhar os mensageiros do castelo","Levar o salvo-conduto da Casa",setOf("castelo","torre","encruzilhada","ponte","covil")),
    Region("orcs","Bosque Velho","☾","Assegurar a passagem da Horda","castelo","Reconstruir as marcas de trilha","Entregar a proposta da Horda",setOf("bosque","acampamento"))
)
private val breu = listOf(
    Region("vila","Sant’Ana do Breu","✧","Proteger os moradores","asilo","Organizar uma vigília no bairro","Levar a lista dos desaparecidos",setOf("estacao","pensao","igreja","cemiterio","largo","cais","praia")),
    Region("asilo","Ilha da Vigília","✚","Manter o controle da ilha","vila","Separar os registros de admissão","Transportar uma cópia dos prontuários",setOf("travessia","asilo")),
    Region("irmandade","Domínio do Sono","◉","Espalhar o culto do sono","asilo","Decifrar os símbolos dos devotos","Levar o cântico da Irmandade",setOf("ala_leste","fundo","porta"))
)

fun CampaignState.regions(): List<Region> = when (contentId) {
    FarolCampaign.ID -> coast
    Brisa2Campaign.ID -> coast
    CoroaCampaign.ID -> valley
    TerrorCampaign.ID -> breu
    else -> emptyList()
}
fun CampaignContent.region(s: CampaignState): Region? {
    if (!hasScene(s.sceneId)) return null
    val location = scene(s.sceneId).location
    return s.regions().firstOrNull { location in it.locations }
}
fun rankName(score: Int) = listOf("Inimigo declarado","Hostil","Desconfiado","Neutro","Respeitado","Aliado","Lendário")[score.coerceIn(-3,3)+3]
fun CampaignState.localRank(id: String) = politics.regional[id] ?: 0
fun CampaignState.factionRank(id: String): Int {
    val story = relation(id)
    val rank = (story + (politics.standing[id] ?: 0)).coerceIn(-3,3)
    return when {
        id == "recife" && (flag("recife_inimigo") > 0 || (flag("antes_recife_inimigo") > 0 && flag("tregua_taren") == 0 && flag("aina_livre") == 0)) -> minOf(-1,rank)
        id == "goblins" && flag("pacto_goblin") > 0 -> maxOf(1,rank)
        id == "orcs" && flag("orcs_aliados") > 0 -> maxOf(1,rank)
        id == "castelo" && flag("castelo_aliado") > 0 -> maxOf(1,rank)
        id == "consorcio" && flag("acordo_consorcio") > 0 && flag("quina_derrotado") == 0 -> maxOf(1,rank)
        story >= 2 -> maxOf(1,rank)
        story <= -2 -> minOf(-1,rank)
        else -> rank
    }
}
fun CampaignState.power(id: String) = politics.strength[id] ?: 50
fun CampaignState.ruler(id: String) = politics.rulers[id] ?: id
private fun pact(a: String,b: String) = listOf(a,b).sorted().joinToString("/")
fun CampaignState.friends(a: String,b: String) = a == b || politics.treaties[pact(a,b)] == true
private fun CampaignState.shiftPower(id: String, d: Int) { politics.strength[id] = (power(id)+d).coerceIn(10,90) }
private fun CampaignState.note(line: String, at: Int = storyTime) {
    politics.history.add("${calendarLabel(at)} · $line")
    if (politics.history.size > 80) politics.history.removeAt(0)
}

internal fun GameEngine.politicalChange(s: CampaignState, id: String, delta: Int, reason: String, scripted: Boolean = false) {
    val home = s.regions().find { it.id == id } ?: return
    val place = content.region(s) ?: home
    if (delta == 0) return
    val p = s.politics
    if (!scripted) p.standing[id] = (s.factionRank(id) + delta).coerceIn(-3,3) - s.relation(id)
    p.regional[place.id] = (s.localRank(place.id) + delta).coerceIn(-3,3)
    s.shiftPower(id, delta * 7)
    val line = "$reason · ${content.factionName(id)} ${Text.signed(delta)} em ${place.name}"
    s.note(line)
    p.mail.add(Dispatch(place.id, id, delta, s.storyTime + 120, line))
    if (p.mail.size > 24) p.mail.removeAt(0)
    if (delta > 0 && !s.friends(id,home.rival)) {
        s.shiftPower(home.rival, -3)
        if (s.factionRank(id) >= 2) {
            val opponent = home.rival
            p.standing[opponent] = (s.factionRank(opponent)-1).coerceAtLeast(-3) - s.relation(opponent)
            s.note("${content.factionName(opponent)} reage ao apoio a ${content.factionName(id)} · ${rankName(s.factionRank(opponent))}")
        }
    }
}

internal fun GameEngine.worldTick(s: CampaignState, old: Int) {
    val p = s.politics
    val regions = s.regions()
    if (regions.isEmpty() || s.storyTime <= old) return
    // Resolve only calendar boundaries crossed by this action, never real-world time.
    val start = maxOf(old / 360 + 1, p.lastTick + 1)
    for (tick in start..s.storyTime / 360) {
        p.lastTick = tick
        val at = tick * 360
        deliverRumors(s, at)
        for ((index, r) in regions.withIndex()) {
            val drift = ((tick + index * 3 + s.contentId.length) % 7) - 3
            val backing = s.factionRank(r.id).coerceIn(-1,1)
            s.shiftPower(r.id, drift + backing)
        }
        val visited = mutableSetOf<String>()
        for (r in regions) {
            val enemy = r.rival
            val key = pact(r.id,enemy)
            if (visited.add(key)) {
                val was = s.friends(r.id,enemy)
                val peace = s.factionRank(r.id) >= 1 && s.factionRank(enemy) >= 1 &&
                    kotlin.math.abs(s.power(r.id)-s.power(enemy)) <= 20
                p.treaties[key] = peace
                if (peace != was) s.note("${content.factionName(r.id)} e ${content.factionName(enemy)} " +
                    if (peace) "firmaram um acordo." else "romperam o acordo.", at)
            }
            val current = s.ruler(r.id)
            val challenger = if (current == r.id) enemy else r.id
            val gap = s.power(challenger) - s.power(current)
            if (!s.friends(current, challenger) && gap >= 12) {
                p.rulers[r.id] = challenger
                s.note("${content.factionName(challenger)} assumiu a influência em ${r.name}.", at)
                s.shiftPower(challenger, -6)
                s.shiftPower(current, 3)
            }
        }
    }
    deliverRumors(s, s.storyTime)
}

private fun deliverRumors(s: CampaignState, through: Int) {
    val regions = s.regions()
    val p = s.politics
    for (news in p.mail.filter { it.at <= through }) {
        for (r in regions.filter { it.id != news.from }) {
            val change = when {
                s.friends(r.id, news.faction) -> news.change.compareTo(0)
                r.rival == news.faction || regions.any { it.id == news.faction && it.rival == r.id } -> -news.change.compareTo(0)
                else -> 0
            }
            p.regional[r.id] = (s.localRank(r.id) + change).coerceIn(-3,3)
            p.gossip[r.id] = "Corre a notícia: ${news.news}. Em ${r.name}, o grupo é visto como ${rankName(s.localRank(r.id)).lowercase()}."
        }
        s.note("O rumor chegou às outras regiões. ${news.news}",news.at)
    }
    p.mail.removeAll { it.at <= through }
}

fun CampaignContent.localScore(s: CampaignState): Int {
    val r = region(s) ?: return 0
    val owner = s.ruler(r.id)
    val local = s.localRank(r.id)
    return if (owner == r.id) local else (local + s.factionRank(owner).compareTo(0)).coerceIn(-3,3)
}
fun CampaignContent.marketShift(s: CampaignState) = when (localScore(s)) {
    -3,-2 -> 2
    1,2,3 -> -1
    else -> 0
}

fun CampaignContent.politicalContext(s: CampaignState): String {
    val r = region(s) ?: return ""
    val owner = s.ruler(r.id)
    return "${r.name} · ${rankName(s.localRank(r.id))}. Influência de ${factionName(owner)} (${rankName(s.factionRank(owner))}). " +
        s.politics.gossip[r.id].orEmpty()
}

// Exploration hubs, grouped by journey. The initiating location must still have a route out.
internal val civicHubs = setOf(
    "a1_vila","a1_docas","a1_taverna","a2_encruzilhada","a2_salinas","a2_gruta","a2_benedita","a2_arquivo",
    "b1_vila","b1_taverna","b1_gruta","b1_leito","b2_amanhecer","b2_conselho","b2_arquivo","b2_recife","b2_estrela",
    "c1_javali","c1_praca","c1_moinho","c1_toca_salao","c2_encruzilhada","c2_castelo","c2_orcs","c2_bosque",
    "c1_largo","c1_pensao","c1_igreja","c1_cais","c2_patio","c2_enfermaria","c2_capela","c2_ala_leste"
)
private val deliveryOnly = setOf("b2_garca","c1_toca_entrada","c2_portao","b3_vespera","a2_revelacao","c2_conselho")
fun CampaignState.inCivicHub() = !emptyReef() && (sceneId in civicHubs || sceneId in deliveryOnly)

enum class CivicAction { HELP, OPPOSE, CONTRACT, DELIVER, HONOR, EVADE }
data class CivicOption(val action: CivicAction, val label: String)
fun CampaignContent.civicOptions(s: CampaignState): List<CivicOption> {
    val r = region(s) ?: return emptyList()
    if (!s.canDress() || s.activeCharacter.isDown) return emptyList()
    val id = s.ruler(r.id)
    val group = s.regions().first { it.id == id }
    val rank = s.factionRank(id)
    val p = s.politics
    val act = scene(s.sceneId).act
    return buildList {
        if (pursued(s) && "escape/${r.id}/$act" !in s.rewardLedger)
            add(CivicOption(CivicAction.EVADE,"Despistar a perseguição · 20 min"))
        if (!s.inCivicHub()) return@buildList
        if (p.mission != null && p.destination != r.id)
            add(CivicOption(CivicAction.DELIVER,"Concluir missão de ${factionName(p.mission!!)} · +4 ${currency} · 10 min"))
        if (s.sceneId in deliveryOnly) return@buildList
        if ("civic/${r.id}/$act" !in s.rewardLedger) {
            add(CivicOption(CivicAction.HELP, "${group.service} · +1 · 30 min"))
            add(CivicOption(CivicAction.OPPOSE,"Contestar a influência de ${factionName(id)} · −1 · 15 min"))
        }
        val canSend = s.sceneId !in setOf("c2_ala_leste","c2_patio","c2_enfermaria","c2_capela") || r.id == "irmandade" || s.characters.any { it.itemCount("chave_ala_leste") > 0 }
        if (canSend && rank >= 2 && p.mission == null && "contract/$id" !in s.rewardLedger)
            add(CivicOption(CivicAction.CONTRACT,"Missão de aliado · ${group.mission} a outra região"))
        if (rank == 3 && "honor/$id" !in s.rewardLedger)
            add(CivicOption(CivicAction.HONOR,"Receber a insígnia de ${factionName(id)} e uma poção de cura"))
    }
}

fun GameSession.civic(action: CivicAction, expectedScene: String) {
    val s = state
    val c = engine.content
    val opt = c.civicOptions(s).firstOrNull { it.action == action && expectedScene == s.sceneId }
        ?: throw RuleViolation("Essa oportunidade já passou.")
    val p = s.politics
    val r = c.region(s)!!
    val id = s.ruler(r.id)
    val act = c.scene(s.sceneId).act
    val hero = s.activeCharacter
    val line = "${hero.name} · ${opt.label}"
    when (action) {
        CivicAction.HELP, CivicAction.OPPOSE -> {
            val help = action == CivicAction.HELP
            s.rewardLedger.add("civic/${r.id}/$act")
            engine.politicalChange(s,id,if (help) 1 else -1,hero.name + if (help) " prestou serviço" else " contestou a liderança")
            engine.advanceClock(s, if (help) 30 else 15)
        }
        CivicAction.CONTRACT -> {
            p.mission = id
            p.destination = r.id
            s.rewardLedger.add("contract/$id")
            s.note(line)
        }
        CivicAction.DELIVER -> {
            val source = p.mission!!
            p.mission = null
            p.destination = null
            hero.gold += 4
            engine.politicalChange(s,source,1,"${hero.name} concluiu a missão")
            engine.advanceClock(s,10)
        }
        CivicAction.HONOR -> {
            s.rewardLedger.add("honor/$id")
            engine.applyEffects(s,listOf(Effect.GiveItem("pocao_cura")),"honor/$id",mutableListOf())
            s.note(line)
        }
        CivicAction.EVADE -> {
            s.rewardLedger.add("escape/${r.id}/$act")
            s.note(line)
            engine.advanceClock(s,20)
        }
    }
    engine.log(s, LogKind.SISTEMA,line)
    save()
}

fun CampaignContent.pursued(s: CampaignState): Boolean {
    if (!s.inCivicHub()) return false
    val r = region(s) ?: return false
    return localScore(s) <= -3 && "escape/${r.id}/${scene(s.sceneId).act}" !in s.rewardLedger
}

internal fun GameEngine.politicalArrival(s: CampaignState) {
    val r = content.region(s) ?: return
    if (!s.inCivicHub()) return
    val owner = content.factionName(s.ruler(r.id))
    val rumor = s.politics.gossip[r.id]
    if (rumor != null && s.rewardLedger.none { it == "heard/${r.id}/$rumor" }) {
        s.rewardLedger.add("heard/${r.id}/$rumor")
        log(s, LogKind.NARRACAO, rumor, Source.ROTEIRO)
    }
    if (content.pursued(s)) log(s, LogKind.NARRACAO,
        "Uma emboscada fecha a passagem. Agentes de $owner seguem o grupo. Até despistá-los, vocês têm desvantagem em Furtividade e Persuasão.", Source.ROTEIRO)
}

internal fun GameEngine.politicalFlag(s: CampaignState, flag: String) {
    when (flag) {
        "ferraz_desconfia" -> politicalChange(s,"asilo",-2,"Ferraz reforçou a vigilância")
        "lucio_salvo" -> politicalChange(s,"irmandade",-1,"Lúcio escapou da procissão")
        "sino_tocado" -> politicalChange(s,"irmandade",-2,"O sino interrompeu o silêncio")
        "pacto_goblin" -> politicalChange(s,"goblins",1,"Pacto na Toca Funda")
        "orcs_aliados" -> politicalChange(s,"orcs",1,"Acordo com a Horda")
        "evacuacao" -> politicalChange(s,"vila",1,"Retirada dos moradores")
        "segredo_guardado" -> politicalChange(s,"vila",-1,"Silêncio sobre o passado da vila")
    }
}
