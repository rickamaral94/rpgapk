package cronicas.engine

import cronicas.engine.campaign.*
import kotlinx.serialization.Serializable

@Serializable
data class CompanionBond(val npc: String, val hero: String, val objections: Int = 0)

data class TravelAlly(
    val npc: String, val invite: String, val support: String, val battle: String,
    val warning: String, val farewell: String, val likes: Map<String, String>,
    val dislikes: Map<String, String>, val comments: Map<String, String>
)

private val allies = mapOf(
    FarolCampaign.ID to TravelAlly("joca",
        "A Âncora fica por conta do rapaz da cozinha. Quero ver esse farol aceso de novo.",
        "Distrai os adversários e dá vantagem a um herói no próximo ataque.",
        "Ei, olha aqui! Aposto um barril que ninguém pega esse avental!",
        "Já vi muito negócio ruim começar assim, por baixo da mesa.",
        "A vila confiou em mim. Vou voltar pra ela enquanto ainda posso.",
        mapOf("ilda_resgatada" to "Quando a Ilda sentar no meu balcão de novo, a primeira caneca é por minha conta.",
              "verdade_revelada" to "Vai doer ouvir isso. Mas pelo menos ninguém vai precisar cochichar na minha taverna."),
        mapOf("segredo_guardado" to "Aceitar dinheiro pelo silêncio? Como é que eu olho pros pescadores amanhã?",
              "vendeu_pedra" to "A luz da vila não era nossa pra vender."),
        mapOf("a1_passadico" to "Já perdi duas botas nessas pedras. Hoje eu vim com as velhas.",
              "a2_encruzilhada" to "O sal que chega no meu balcão passa por aqui. Nunca vi tanta gente vigiando a estrada.",
              "a3_descida" to "Engraçado. Lá de cima o mar parece menor.")),
    Brisa2Campaign.ID to TravelAlly("salua",
        "Vou com vocês. Se ouvirmos a voz de Ainá, saberei distinguir o canto do eco.",
        "O canto recupera até 3 PV de um herói ferido ou dá vantagem no próximo ataque.",
        "Ouça minha voz. Uma onda de cada vez.",
        "Não me peçam para cantar por uma escolha dessas.",
        "O Recife precisa de mim. Daqui em diante vocês seguem sem meu canto.",
        mapOf("aina_livre" to "Minha neta pode escolher quando cantar outra vez. Esse silêncio vale mais que ouro.",
              "copias_enviadas" to "Agora, se uma boca se calar, outras ainda poderão contar."),
        mapOf("aceitou_otilia" to "Duas noites para ela são moedas. Para minha neta são duas noites a mais.",
              "vendeu_carta" to "Essa carta guardava a palavra de um povo inteiro. Quem deu a vocês o direito de vendê-la?"),
        mapOf("b1_sino" to "A última nota não termina. Alguém está prendendo a respiração.",
              "b2_amanhecer" to "Aprendi a contar as horas pelas ondas. Hoje precisei esperar pelo sol.",
              "b3_vespera" to "Até as conchas se calaram. Fiquem perto.")),
    CoroaCampaign.ID to TravelAlly("berta",
        "O Javali aguenta uns dias sem mim, meu bem. Pedravau talvez não aguente.",
        "Reparte provisões para recuperar até 4 PV de um herói ferido ou dá vantagem no próximo ataque.",
        "Respira, meu bem. Ainda quero todo mundo na minha mesa amanhã!",
        "Na minha mesa ninguém fica pra trás. Na estrada também não.",
        "Não posso pedir que Hugo espere mais. Vou cuidar da minha gente.",
        mapOf("elinor_resgatada" to "Ah, menina! O seu pai não vai largar você nem pra tirar o pão do forno.",
              "batedor_salvo" to "Ainda bem que a gente parou. Amanhã pode ser um dos nossos."),
        mapOf("elinor_presa" to "Vamos voltar sem Elinor? Quem vai contar ao Hugo?"),
        mapOf("c1_estrada" to "O padeiro vinha por aqui cantando. Hoje até os passarinhos estão quietos.",
              "c2_encruzilhada" to "Três caminhos e nenhum cheiro de pão. Que saudade de casa.",
              "c3_sope" to "A cinza já chegou até aqui. Quanto tempo até cair nos telhados do vale?")),
    TerrorCampaign.ID to TravelAlly("elias",
        "Passei sete anos rezando por gente que talvez estivesse viva. Desta vez eu vou junto.",
        "Uma oração dá vantagem a um herói no próximo ataque.",
        "Prestai atenção à minha voz. Não à que vem do fundo.",
        "Foi assim que eu comecei. Primeiro desviei o olhar. Depois assinei.",
        "Já me calei uma vez. Não vou seguir vocês por esse caminho.",
        mapOf("lucio_salvo" to "Um nome a menos naquele livro. Obrigado.",
              "celeste_sepultada" to "Descanse, Celeste. Agora cabe a mim terminar a vigília."),
        mapOf("celeste_sem_descanso" to "Encontramos Celeste e nem paramos para nos despedir dela.",
              "lucio_na_fila" to "Lúcio ficou na fila. Não consigo tirar aquela vela da cabeça."),
        mapOf("c1_cais" to "O sino ainda soa nos meus ouvidos, mesmo tão longe da torre.",
              "c2_travessia" to "Há sete anos ensaio o que vou dizer quando chegar à ilha.",
              "c3_descida" to "Se eu começar a recitar nomes, me interrompam. Por favor."))
)

fun CampaignState.allyProfile() = allies[contentId]
fun CampaignState.travelAlly() = allyProfile()?.takeIf { it.npc == companionBond?.npc }

fun CampaignState.inviteBlocked(npc: String): String? {
    if (phase != Phase.CENA || prologuePending || activeCharacter.isDown || companionBond != null ||
        allyProfile()?.npc != npc) return "Convite indisponível."
    if (companionLeft) return "Já deixou o grupo nesta aventura."
    val m = bond(npc)
    if (m != null && m.trust < 0) return "Recupere a confiança deste personagem."
    if (m != null && (m.trust > 0 || m.confidences.isNotEmpty())) return null
    if (npc == "salua" && (m?.topics?.size ?: 0) >= 2 && "q2_aina" in quests) return null
    return if (npc == "salua") "Conquiste sua confiança ou converse sobre dois assuntos e assuma a missão de encontrar Ainá."
        else "Conquiste a confiança ou ouça uma confidência em Favores."
}

private fun GameEngine.allyLine(s: CampaignState, line: String, face: Expression? = null) {
    val ally = s.travelAlly() ?: return
    log(s, LogKind.NPC, line, Source.ROTEIRO, content.npc(ally.npc).name, reaction = face)
}

fun GameSession.inviteAlly(npc: String) {
    val s = state
    if (engine.npcsHere(s).none { it.id == npc }) throw RuleViolation("Este personagem não está aqui.")
    s.inviteBlocked(npc)?.let { throw RuleViolation(it) }
    s.contact(npc)
    s.companionBond = CompanionBond(npc, s.activeCharacter.id)
    s.record(MemoryKind.ALLY, npc, "join", s.activeCharacter.id)
    engine.allyLine(s, s.travelAlly()!!.invite, Expression.ALEGRIA)
    save()
}

fun GameSession.dismissAlly() {
    val s = state
    val bond = s.companionBond ?: throw RuleViolation("Sem companhia.")
    if (s.phase != Phase.CENA) throw RuleViolation("Aguarde o fim da cena atual.")
    s.record(MemoryKind.ALLY, bond.npc, "dismiss", s.activeCharacter.id)
    engine.log(s, LogKind.SISTEMA, "${engine.content.npc(bond.npc).name} se despede do grupo.")
    s.companionBond = null
    s.companionLeft = true
    save()
}

internal fun GameEngine.allyArrival(s: CampaignState) {
    val ally = s.travelAlly() ?: return
    if (ally.npc == "elias" && s.sceneId == "c3_descida") {
        if (s.flag("celeste_encontrada") > 0 && s.flag("celeste_sepultada") == 0) allyReaction(s, "celeste_sem_descanso")
        if (s.flag("lucio_amigo") > 0 && s.flag("lucio_salvo") == 0 && s.flag("levados_sessao") == 0)
            allyReaction(s, "lucio_na_fila")
    }
    ally.comments[s.sceneId]?.let { allyLine(s, it) }
}

internal fun GameEngine.allyReaction(s: CampaignState, event: String, objection: Boolean = false) {
    val ally = s.travelAlly() ?: return
    val bond = s.companionBond ?: return
    val lostTrust = (s.bond(bond.npc, bond.hero)?.trust ?: 0) < 0
    val protests = objection || event in ally.dislikes
    if (!lostTrust && !protests && event !in ally.likes) return
    if (!s.rewardLedger.addIfNew("ally/$event")) return
    if (!lostTrust && !protests) {
        allyLine(s, ally.likes.getValue(event), Expression.ALEGRIA)
        return
    }
    val message = ally.dislikes[event] ?: ally.warning
    allyLine(s, message, Expression.DESCONFIANCA)
    if (lostTrust || bond.objections >= 1 || event in setOf("elinor_presa", "vendeu_pedra", "vendeu_carta")) {
        allyLine(s, ally.farewell, Expression.RAIVA)
        s.record(MemoryKind.ALLY, bond.npc, "left", bond.hero)
        s.companionLeft = true
        s.companionBond = null
        log(s, LogKind.SISTEMA, "${content.npc(bond.npc).name} deixou a jornada.")
    } else {
        s.companionBond = bond.copy(objections = bond.objections + 1)
        s.record(MemoryKind.ALLY, bond.npc, "warning", bond.hero)
    }
}

private fun MutableList<String>.addIfNew(key: String) = key !in this && add(key)

internal fun GameEngine.allySupport(s: CampaignState): String? {
    val cs = s.combat ?: return null
    val ally = s.travelAlly() ?: return null
    if (cs.allyActed || cs.outcome != null) return null
    val ready = s.characters.filterNot { it.isDown }
    val wounded = ready.filter { it.hp < it.maxHp }.minByOrNull { it.hp }
    val heal = when (ally.npc) { "berta" -> 4; "salua" -> 3; else -> 0 }
    val result = if (heal > 0 && wounded != null) {
        val amount = minOf(heal, wounded.maxHp - wounded.hp)
        wounded.hp += amount
        "${wounded.name} recupera $amount PV."
    } else {
        val target = ready.firstOrNull { it.id == s.companionBond?.hero && !it.has(Condition.AJUDADO) }
            ?: ready.firstOrNull { !it.has(Condition.AJUDADO) } ?: return null
        target.add(Condition.AJUDADO)
        "${target.name} recebe vantagem no próximo ataque."
    }
    cs.allyActed = true
    return "${content.npc(ally.npc).name} — «${ally.battle}» $result"
}
