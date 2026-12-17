package cronicas.engine

enum class Favor { SEGREDO, APOIO, KIT }
data class Offer(val favor: Favor, val label: String, val price: Int = 0, val enabled: Boolean = true)

private data class Confidence(val npc: String, val choice: String, val request: String, val reply: String)

private val confidences = mapOf(
    "a1_taverna" to Confidence("joca", "observar_rosa", "Pedir a Joca que distraia a viajante",
        "Olhe no espelho atrás do balcão enquanto sirvo o vinho. Viu a balança sobre as ondas, presa na capa? Insígnia do Consórcio. Agora olhe pra sua caneca."),
    "b1_taverna" to Confidence("joca", "ouvir_mergulhadores", "Pedir a Joca que conte o que ouviu ao fechar a taverna",
        "Um deles ficou até eu virar a última cadeira. Duas noites pra achar o cofre de chumbo, ele disse. Mas o que me tirou o sono foi o outro falando da moça que canta no sino."),
    "c1_javali" to Confidence("berta", "bardo", "Ouvir a estrofe que o bardo deixou de fora",
        "Minha mãe cantava um verso a mais. O Rei-Ferreiro tirou a brasa do peito do dragão enquanto ele dormia. É essa brasa que mora na coroa."),
    "c1_igreja" to Confidence("elias", "livro", "Pedir ao padre que abra o livro em particular · há risco de perda de Lucidez",
        "Feche a porta. Aqui estão os trinta e um mortos de junho de 1919. Reconhece os nomes de vocês? Assinei sem ver um corpo sequer. Leve a página. Eu já carreguei esse peso tempo demais.")
)

fun NpcMemory?.standing(): String = when {
    this == null -> "Primeiro encontro"
    resentment >= 2 -> "Rancor"
    fear >= 2 -> "Temor"
    trust < 0 -> "Desconfiança"
    trust >= 2 -> "Aliança"
    trust == 1 -> "Confiança"
    topics.size >= 2 -> "Familiaridade"
    else -> "Contato"
}

private fun CampaignState.stock(npc: String) = "bazar/$npc/${activeCharacter.id}"
private fun CampaignState.advice(npc: String) = "apoio/$npc/${activeCharacter.id}"

fun GameEngine.offers(s: CampaignState, npc: String): List<Offer> {
    if (s.phase != Phase.CENA || s.activeCharacter.isDown || npcsHere(s).none { it.id == npc }) return emptyList()
    val hero = s.activeCharacter
    val bond = s.bond(npc)
    val trust = bond?.trust ?: 0
    val local = content.localScore(s)
    val familiar = local >= 0 && (bond?.resentment ?: 0) < 2 && (trust > 0 || (trust == 0 && (local >= 1 || (bond?.topics?.size ?: 0) >= 2)))
    val secret = confidences[s.sceneId]?.takeIf { it.npc == npc }
    return buildList {
        if (secret != null && choiceViews(s).any { it.available && it.choice.id == secret.choice }) {
            add(Offer(Favor.SEGREDO, when {
                local < 0 -> "A reputação na região impede confidências."
                trust < 0 -> "Recusa conversar em particular por desconfiança."
                !familiar -> "Conversa particular · requer confiança ou dois assuntos diferentes."
                else -> secret.request + " · sem teste da opção e sem XP"
            }, enabled = familiar))
        }
        if ((trust > 0 || (bond?.gratitude ?: 0) >= 2) && (bond?.resentment ?: 0) < 2 && local > -2 && s.advice(npc) !in s.rewardLedger && !hero.has(Condition.AJUDADO)) {
            add(Offer(Favor.APOIO, "Pedir conselho · vantagem no próximo teste ou ataque · uma vez por herói"))
        }
        if (npc in setOf("joca", "berta", "iracema") && s.stock(npc) !in s.rewardLedger) {
            val price = ((when { trust >= 2 -> 3; trust > 0 || (bond?.topics?.size ?: 0) >= 2 -> 4; else -> 5 }) + content.marketShift(s) + if ((bond?.resentment ?: 0) >= 2) 1 else 0).coerceAtLeast(2)
            val kit = Calc.kitItem(hero)
            val full = kit != null && (hero.resources[Resource.KIT] ?: 0) >= 3
            val title = if (kit == null) "Kit de curandeiro" else "Repor o kit"
            val cost = if (price != 5) "$price em vez de 5" else "5"
            val label = when {
                trust < 0 -> "Recusa vender suprimentos por desconfiança."
                full -> "Kit completo · 3 usos"
                else -> "$title · completar 3 usos por $cost ${content.currency}" + if (hero.gold < price) " · saldo insuficiente" else ""
            }
            add(Offer(Favor.KIT, label, price, trust >= 0 && !full && hero.gold >= price))
        }
    }
}

fun GameSession.askFavor(npcId: String, favor: Favor) {
    val s = state
    val offer = engine.offers(s, npcId).firstOrNull { it.favor == favor && it.enabled }
        ?: throw RuleViolation("Este favor não está disponível.")
    val hero = s.activeCharacter
    val npc = engine.content.npc(npcId)
    val events = mutableListOf<GameEvent>()
    engine.advanceClock(s, 5)
    s.contact(npcId)
    fun say(line: String) = engine.log(s, LogKind.NPC, line, Source.ROTEIRO, npc.name, reaction = npc.reaction(s))
    when (favor) {
        Favor.SEGREDO -> {
            val secret = confidences.getValue(s.sceneId)
            val choice = engine.scene(s).choices.first { it.id == secret.choice }
            val key = "${s.sceneId}/${choice.id}"
            s.usedChoices.add(key)
            s.decisions++
            say(secret.reply)
            engine.applyEffects(s, choice.success.effects.filterNot { it is Effect.Xp }, "$key/ok", events, hero.id)
            s.rememberNpc(npcId, hero.id) { it.copy(confidences = it.confidences + secret.reply) }
        }
        Favor.APOIO -> {
            s.rewardLedger.add(s.advice(npcId))
            hero.add(Condition.AJUDADO)
            say("Antes de agir, ${hero.name}, repare no que mudou desde que chegou. É aí que eu começaria.")
            engine.log(s, LogKind.RECOMPENSA, "${hero.name} recebeu ajuda de ${npc.name}.")
        }
        Favor.KIT -> {
            s.rewardLedger.add(s.stock(npcId))
            hero.gold -= offer.price
            if (Calc.kitItem(hero) == null) hero.inventory.add(ItemStack("kit_curandeiro", 1))
            hero.resources[Resource.KIT] = 3
            say(if (offer.price < 5) "Pra você faço por ${offer.price}. Guarde as ataduras num lugar seco." else if (offer.price > 5) "Por aqui, o grupo de vocês paga mais." else "Aqui estão as ataduras e as ervas. Cuide bem dos seus.")
            engine.log(s, LogKind.RECOMPENSA, "${hero.name} pagou ${offer.price} ${engine.content.currency}. Kit com 3 usos.")
        }
    }
    save()
}
