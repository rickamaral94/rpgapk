package cronicas.engine

import cronicas.engine.campaign.*

enum class JewelSlot(val label: String) { BROOCH("Broche"), CHARM("Amuleto") }
enum class RelicGrade(val label: String) { UNCOMMON("Incomum"), RARE("Raro"), LEGENDARY("Lendário") }
enum class PairBonus(val label: String) { GUARD("+1 Defesa"), SWIFT("+2 Iniciativa") }

data class RelicSet(
    val id: String, val campaign: String, val name: String, val merchant: String,
    val brooch: String, val first: Skill, val charm: String, val second: Skill,
    val bonus: PairBonus, val scene: String, val clue: String, val search: String, val hint: String
)

val relicSets = listOf(
    RelicSet("vigilia", FarolCampaign.ID, "Vigília", "joca",
        "Gaivota de estanho", Skill.PERCEPCAO, "Olho da lanterna", Skill.INVESTIGACAO, PairBonus.GUARD,
        "a1_taverna", "casacos_pardos", "Examinar a marca circular sob a caneca dos forasteiros", "Ouça os boatos da Âncora Torta e examine o balcão."),
    RelicSet("espuma", FarolCampaign.ID, "Espuma das Falésias", "joca",
        "Nó de espuma", Skill.SOBREVIVENCIA, "Gota de madrepérola", Skill.PERSUASAO, PairBonus.SWIFT,
        "a2_ilda", "local_pedra", "Abrir o fecho de concha que Ilda aponta", "Quando encontrar Ilda, procure uma concha junto dela."),
    RelicSet("vazante", Brisa2Campaign.ID, "Vazante", "joca",
        "Âncora de latão", Skill.PERSPICACIA, "Pérola da baixa-mar", Skill.PERCEPCAO, PairBonus.GUARD,
        "b1_taverna", "mergulhadores", "Seguir o rastro de areia sob a mesa dos mergulhadores", "Descubra quem veste lona na taverna. Procure areia sob a mesa."),
    RelicSet("estrela", Brisa2Campaign.ID, "Estrela de Ondral", "joca",
        "Rosa dos ventos", Skill.INVESTIGACAO, "Astrolábio de sal", Skill.HISTORIA, PairBonus.SWIFT,
        "b2_cabine", "carta_sal", "Investigar o fundo falso da escrivaninha", "Investigue a carta na cabine do capitão e volte à escrivaninha."),
    RelicSet("pedravau", CoroaCampaign.ID, "Pedravau", "berta",
        "Javali de cobre", Skill.PERSUASAO, "Coração da colina", Skill.SOBREVIVENCIA, PairBonus.GUARD,
        "c1_javali", "tremores", "Examinar a tábua que vibra ao lado da lareira", "Pergunte a Berta sobre a montanha e observe o chão da estalagem."),
    RelicSet("corvalto", CoroaCampaign.ID, "Corvalto", "berta",
        "Corvo da corte", Skill.PERSPICACIA, "Brasão de vidro negro", Skill.ARCANISMO, PairBonus.SWIFT,
        "c2_castelo", "barao_envenenado", "Procurar o selo escondido sob o assento do barão", "Investigue a morte do barão e examine seu assento no salão."),
    RelicSet("campanario", TerrorCampaign.ID, "Campanário", "iracema",
        "Andorinha de prata", Skill.PERCEPCAO, "Badalo de porcelana", Skill.PERSUASAO, PairBonus.GUARD,
        "c1_igreja", "sino_sozinho", "Abrir a caixa que vibra ao som do sino", "Pergunte pelo sino na igreja. Escute a madeira vibrar."),
    RelicSet("arquivo", TerrorCampaign.ID, "Memória do Breu", "iracema",
        "Relógio parado", Skill.INVESTIGACAO, "Medalhão sem retrato", Skill.FURTIVIDADE, PairBonus.SWIFT,
        "c2_arquivo", "fichas", "Procurar no vão atrás das fichas", "Quando localizar as fichas no arquivo, examine o fundo da gaveta.")
)

data class Relic(val family: RelicSet, val slot: JewelSlot) {
    val brooch = slot == JewelSlot.BROOCH
    val id = "relic_${family.id}_${slot.name.lowercase()}"
    val name = if (brooch) family.brooch else family.charm
    val skill = if (brooch) family.first else family.second
    val bonus = if (brooch) 1 else 2
    val grade = when {
        brooch -> RelicGrade.UNCOMMON
        family.bonus == PairBonus.GUARD -> RelicGrade.RARE
        else -> RelicGrade.LEGENDARY
    }
    val info = "${grade.label} · ${slot.label} · +$bonus ${skill.nome}"
    val description = "$info. ${family.name} (2 peças) · ${family.bonus.label}"
    val basePrice = if (family.bonus == PairBonus.GUARD) 6 else 8
    fun item() = ItemDef(id, name, description, ItemType.FERRAMENTA, valor = if (brooch) basePrice else 0)
}

val relics = relicSets.flatMap { set -> JewelSlot.entries.map { Relic(set, it) } }.associateBy { it.id }

fun Character.worn(slot: JewelSlot): Relic? = wornRelics[slot]?.let { id ->
    relics[id]?.takeIf { it.slot == slot && itemCount(id) > 0 }
}

fun Character.completeSet(): RelicSet? = worn(JewelSlot.BROOCH)?.family?.takeIf { it == worn(JewelSlot.CHARM)?.family }
fun Character.relicBonus(skill: Skill?) = if (skill == null) 0 else
    JewelSlot.entries.sumOf { slot -> worn(slot)?.takeIf { it.skill == skill }?.bonus ?: 0 }

fun CampaignState.canDress() = phase == Phase.CENA && !prologuePending && combat == null && pendingCheck == null
private fun CampaignState.obtainable(r: Relic) = r.family.campaign == contentId && "treasure/${r.id}" !in rewardLedger &&
    characters.none { it.itemCount(r.id) > 0 }

fun CampaignState.cacheHere(): Relic? = if (!canDress() || activeCharacter.isDown) null else relics.values.find {
    !it.brooch && it.family.scene == sceneId && it.family.clue in clues && obtainable(it)
}

data class RelicOffer(val relic: Relic, val price: Int)
fun GameEngine.relicOffers(s: CampaignState, seller: String): List<RelicOffer> {
    if (!s.canDress() || s.activeCharacter.isDown || npcsHere(s).none { it.id == seller }) return emptyList()
    val trust = s.bond(seller)?.trust ?: 0
    if (trust < 0) return emptyList()
    return relics.values.filter { it.brooch && it.family.merchant == seller && s.obtainable(it) }
        .map { RelicOffer(it, it.basePrice - trust.coerceAtMost(2) + content.marketShift(s)) }
}

fun GameSession.acquireRelic(id: String) {
    val s = state
    val r = relics[id] ?: throw RuleViolation("Peça desconhecida.")
    val hero = s.activeCharacter
    val cost = if (r.brooch) {
        val offer = engine.relicOffers(s, r.family.merchant).find { it.relic.id == id }
            ?: throw RuleViolation("Oferta indisponível.")
        if (hero.gold < offer.price) throw RuleViolation("Saldo insuficiente.")
        offer.price
    } else {
        if (s.cacheHere()?.id != id) throw RuleViolation("Este tesouro não está disponível.")
        0
    }
    engine.advanceClock(s, if (r.brooch) 5 else 10)
    hero.gold -= cost
    hero.inventory.add(ItemStack(id, 1))
    s.rewardLedger.add("treasure/$id")
    if (hero.worn(r.slot) == null) hero.wornRelics[r.slot] = id
    val verb = if (r.brooch) "comprou ${r.name} por $cost ${engine.content.currency}" else "descobriu ${r.name}"
    val status = if (hero.worn(r.slot) == r) "Em uso" else "Na mochila"
    engine.log(s, LogKind.RECOMPENSA, "${hero.name} $verb. $status · ${r.description}.")
    s.record(MemoryKind.RELIC, id, actor = hero.id)
    save()
}

fun GameSession.changeRelic(heroId: String, id: String, recipient: String? = null) {
    val s = state
    if (!s.canDress()) throw RuleViolation("Aguarde o fim do teste ou combate.")
    val hero = s.characters.firstOrNull { it.id == heroId } ?: throw RuleViolation("Herói ausente.")
    val r = relics[id] ?: throw RuleViolation("Peça desconhecida.")
    if (hero.itemCount(id) != 1) throw RuleViolation("Peça indisponível.")
    val text = when {
        recipient != null -> {
            val target = s.characters.firstOrNull { it.id == recipient && it !== hero && it.itemCount(id) == 0 }
                ?: throw RuleViolation("Destino inválido.")
            if (hero.worn(r.slot) == r) hero.wornRelics.remove(r.slot)
            hero.inventory.removeAll { it.itemId == id }
            target.inventory.add(ItemStack(id, 1))
            "entregou ${r.name} a ${target.name}. Equipe a peça na ficha de destino"
        }
        hero.worn(r.slot) == r -> {
            hero.wornRelics.remove(r.slot)
            "guardou ${r.name}"
        }
        else -> {
            hero.wornRelics[r.slot] = id
            "equipou ${r.name}"
        }
    }
    engine.log(s, LogKind.SISTEMA, "${hero.name} $text.")
    save()
}
