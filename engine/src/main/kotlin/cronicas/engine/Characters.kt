package cronicas.engine

import java.util.UUID

/** Cálculos derivados da ficha. Nunca guardados: sempre recalculados a partir das regras. */
object Calc {
    fun mod(c: Character, a: Attr) = Rules.mod(c.attrs[a] ?: 10)
    fun prof(c: Character) = Rules.proficiency(c.level)
    fun clazz(c: Character) = Rules.clazz(c.clazz)

    fun defense(c: Character): Int {
        val des = mod(c, Attr.DES)
        val armor = c.armor?.let { Rules.item(it) }
        var d = if (armor != null) armor.defesaBase + minOf(des, armor.desMax) else 10 + des
        if (c.shield) d += 2
        if (c.has(Condition.PROTEGIDO)) d += 2
        if (c.has(Condition.ESCUDO_ARCANO)) d += 5
        if (c.completeSet()?.bonus == PairBonus.GUARD) d++
        return d
    }

    fun skillBonus(c: Character, s: Skill): Int = mod(c, s.attr) + (if (s in c.skills) prof(c) else 0) + c.relicBonus(s)

    fun weapon(c: Character): ItemDef = Rules.item(c.weapon)

    fun weaponAttr(c: Character, w: ItemDef = weapon(c)): Attr =
        if (w.acuidade) (if (mod(c, Attr.DES) >= mod(c, Attr.FOR)) Attr.DES else Attr.FOR) else (w.attr ?: Attr.FOR)

    fun attackBonus(c: Character, w: ItemDef = weapon(c)) = mod(c, weaponAttr(c, w)) + prof(c)

    fun spellAttr(c: Character): Attr = clazz(c).atributoMagia ?: Attr.INT
    fun spellDc(c: Character) = 8 + prof(c) + mod(c, spellAttr(c))
    fun spellAttack(c: Character, a: Attr) = prof(c) + mod(c, a)

    fun abilities(c: Character): List<Ability> {
        val cd = clazz(c)
        val ids = cd.habilidadesPorNivel.filterKeys { it <= c.level }.values.flatten() + c.spells
        return ids.distinct().map { Rules.ability(it) }
    }

    fun maxResource(c: Character, r: Resource): Int {
        if (r == Resource.KIT) return 3
        val list = clazz(c).recursosPorNivel[r] ?: return 0
        return list.getOrElse(c.level - 1) { list.last() }
    }

    /** Itens que estabilizam um aliado caído sem teste (gastam usos de KIT). */
    val KIT_ITEMS = setOf("kit_curandeiro", "maleta_medica")
    fun kitItem(c: Character): String? = KIT_ITEMS.firstOrNull { c.itemCount(it) > 0 }

    fun resourceList(c: Character): List<Resource> =
        clazz(c).recursosPorNivel.keys.toList() + (if (kitItem(c) != null) listOf(Resource.KIT) else emptyList())

    fun hpForLevel(cd: ClassDef, vig: Int, level: Int, solo: Boolean): Int {
        val m = Rules.mod(vig)
        var hp = cd.dadoVida + m
        for (l in 2..level) hp += maxOf(1, cd.dadoVida / 2 + 1 + m)
        if (solo) hp += 4 + level
        return maxOf(1, hp)
    }

    fun sneakDice(c: Character) = when { c.level >= 7 -> "4d6"; c.level >= 3 -> "3d6"; else -> "2d6" }

    /** Mecânicas especiais ligadas a habilidades (não a nomes de classe), para valerem em qualquer aventura. */
    val EXTRA_ATTACK = setOf("furia_ondas", "ataque_extra", "disparo_duplo", "laminas_gemeas")
    val HIDE = setOf("passo_sombrio", "camuflagem")
    fun hasSneakAttack(c: Character) = abilities(c).any { it.id == "ataque_furtivo" }
    fun hasExtraAttack(c: Character) = abilities(c).any { it.id in EXTRA_ATTACK }
}

/** Escolhas feitas na criação de personagem (modo guiado ou livre). */
data class CharacterDraft(
    var playerName: String = "",
    var name: String = "",
    var portrait: String = Rules.portraits.first().first,
    var origin: String = "pescador",
    var clazz: String = "guardiao",
    var baseAttrs: MutableMap<Attr, Int> = Rules.clazz("guardiao").arranjoRecomendado.toMutableMap(),
    var skills: MutableList<Skill> = Rules.clazz("guardiao").periciasRecomendadas.toMutableList(),
    var spells: MutableList<String> = mutableListOf(),
    var attrMethod: AttrMethod = AttrMethod.RECOMENDADO,
) {
    enum class AttrMethod(val nome: String) {
        RECOMENDADO("Recomendado para a classe"), ARRANJO("Arranjo padrão (15,14,13,12,10,8)"), PONTOS("Compra de pontos (27)")
    }

    /** Aplica as recomendações da classe (usado no modo guiado e ao trocar de classe). */
    fun applyClassDefaults() {
        val cd = Rules.clazz(clazz)
        baseAttrs = cd.arranjoRecomendado.toMutableMap()
        val originSkills = Rules.origin(origin).pericias
        skills = cd.periciasRecomendadas.filter { it !in originSkills }.toMutableList()
        // completa caso a origem tenha "roubado" uma perícia recomendada
        for (s in cd.periciasOpcoes) if (skills.size < cd.periciasEscolhas && s !in skills && s !in originSkills) skills.add(s)
        spells = cd.magiasRecomendadas.toMutableList()
    }

    fun selectClass(content: CampaignContent, next: String) {
        if (next == clazz) return
        val current = content.classPortraits[clazz]
        val pair = content.classPortraits[next]
        if (pair != null && current != null) {
            portrait = when (portrait) {
                current.female -> pair.female
                current.male -> pair.male
                else -> portrait // Escolha livre da galeria.
            }
        }
        clazz = next
        applyClassDefaults()
    }

    fun finalAttrs(): Map<Attr, Int> {
        val bonus = Rules.origin(origin).bonusAtributos
        return Attr.entries.associateWith { (baseAttrs[it] ?: 8) + (bonus[it] ?: 0) }
    }

    fun validate(): List<String> {
        val errors = mutableListOf<String>()
        if (name.isBlank()) errors += "Dê um nome ao personagem."
        if (playerName.isBlank()) errors += "Informe o nome de quem vai jogar."
        val cd = Rules.classes[clazz] ?: return errors + "Classe inválida."
        val od = Rules.origins[origin] ?: return errors + "Origem inválida."
        when (attrMethod) {
            AttrMethod.PONTOS -> {
                if (Attr.entries.any { (baseAttrs[it] ?: 0) !in 8..15 }) errors += "Na compra de pontos, cada atributo vai de 8 a 15."
                else if (Rules.pointBuyCost(baseAttrs) > Rules.POINT_BUY_TOTAL) errors += "Você gastou ${Rules.pointBuyCost(baseAttrs)} de ${Rules.POINT_BUY_TOTAL} pontos."
            }
            else -> {
                if (Attr.entries.map { baseAttrs[it] ?: 0 }.sorted() != Rules.STANDARD_ARRAY.sorted())
                    errors += "Use cada valor do arranjo (15, 14, 13, 12, 10, 8) exatamente uma vez."
            }
        }
        val classSkills = skills.filter { it !in od.pericias }
        if (classSkills.size != cd.periciasEscolhas) errors += "Escolha ${cd.periciasEscolhas} perícias da classe (escolhidas: ${classSkills.size})."
        if (classSkills.any { it !in cd.periciasOpcoes }) errors += "Há perícias que a classe ${cd.nome} não oferece."
        if (cd.magiasEscolhas > 0) {
            if (spells.size != cd.magiasEscolhas) errors += "Escolha ${cd.magiasEscolhas} magia(s) (escolhidas: ${spells.size})."
            if (spells.any { it !in cd.magiasOpcoes }) errors += "Magia não disponível para a classe."
        }
        return errors
    }

    fun build(solo: Boolean, id: String = UUID.randomUUID().toString()): Character {
        val errs = validate()
        require(errs.isEmpty()) { errs.joinToString(" ") }
        val cd = Rules.clazz(clazz)
        val od = Rules.origin(origin)
        val attrs = finalAttrs().toMutableMap()
        val hp = Calc.hpForLevel(cd, attrs[Attr.VIG]!!, 1, solo)
        val inv = mutableListOf<ItemStack>()
        fun give(i: String) { val s = inv.firstOrNull { it.itemId == i }; if (s != null) s.qty++ else inv.add(ItemStack(i)) }
        give(cd.armaInicial); cd.equipamento.forEach { give(it) }; give(od.item)
        cd.armaduraInicial?.let { give(it) }
        if (cd.escudoInicial) give("escudo")
        val c = Character(
            id = id, playerName = playerName.trim(), name = name.trim(), portrait = portrait, origin = origin, clazz = clazz,
            attrs = attrs, skills = (od.pericias + skills.filter { it !in od.pericias }).distinct().toMutableList(),
            spells = if (cd.magiasEscolhas > 0) spells.toMutableList() else mutableListOf(),
            level = 1, xp = 0, maxHp = hp, hp = hp, inventory = inv,
            weapon = cd.armaInicial, armor = cd.armaduraInicial, shield = cd.escudoInicial, gold = 15,
        )
        for (r in Calc.resourceList(c)) c.resources[r] = Calc.maxResource(c, r)
        return c
    }

    companion object {
        /** Personagem pronto da aventura, para quem quer começar rápido. */
        fun pregen(index: Int, playerName: String, content: CampaignContent = cronicas.engine.campaign.Campaigns.all.first()): CharacterDraft {
            val p = content.pregens[index % content.pregens.size]
            return CharacterDraft(playerName = playerName, name = p.name, portrait = p.portrait, origin = p.origin, clazz = p.clazz).also { it.applyClassDefaults() }
        }

        /** Ficha em branco com a primeira classe/origem/retrato da aventura. */
        fun blank(content: CampaignContent, playerName: String = ""): CharacterDraft =
            CharacterDraft(playerName = playerName, portrait = content.classPortraits[content.classIds.first()]?.female
                ?: content.portraits.firstOrNull()?.first ?: Rules.portraits.first().first,
                origin = content.originIds.first(), clazz = content.classIds.first()).also { it.applyClassDefaults() }
    }
}

/** Resultado de subir de nível, para mostrar ao jogador em linguagem clara. */
data class LevelUpReport(val characterName: String, val newLevel: Int, val hpGain: Int, val benefits: List<String>)

object Progression {
    /**
     * Aplica XP (já validado pelo livro-razão) e sobe de nível quantas vezes for preciso, até o nível máximo da
     * aventura ([maxLevel]: 5 nas aventuras comuns, 7 no capítulo 2 da Luz de Brisaleira).
     */
    fun gainXp(c: Character, amount: Int, solo: Boolean, maxLevel: Int = Rules.MAX_LEVEL): List<LevelUpReport> {
        c.xp += amount
        val reports = mutableListOf<LevelUpReport>()
        val cap = maxLevel.coerceIn(1, Rules.LEVEL_CAP)
        while (c.level < cap && c.xp >= Rules.XP_FOR_LEVEL[c.level]) {
            reports += levelUp(c, solo)
        }
        return reports
    }

    private fun levelUp(c: Character, solo: Boolean): LevelUpReport {
        val cd = Rules.clazz(c.clazz)
        val oldProf = Calc.prof(c)
        val oldMax = c.maxHp
        val oldRes = Calc.resourceList(c).associateWith { Calc.maxResource(c, it) }
        c.level += 1
        c.maxHp = Calc.hpForLevel(cd, c.attrs[Attr.VIG]!!, c.level, solo)
        val gain = c.maxHp - oldMax
        c.hp = (c.hp + gain).coerceAtMost(c.maxHp)
        val benefits = mutableListOf("+$gain Pontos de Vida máximos (agora ${c.maxHp}).")
        for (r in Calc.resourceList(c)) {
            val nm = Calc.maxResource(c, r)
            val old = oldRes[r] ?: 0
            if (nm > old) { benefits += "${r.nome}: máximo sobe de $old para $nm."; c.resources[r] = (c.resources[r] ?: 0) + (nm - old) }
        }
        cd.habilidadesPorNivel[c.level]?.forEach {
            val a = Rules.ability(it)
            benefits += "Nova habilidade — ${a.nome}: ${a.oQueFaz} (${a.uso.nome}; ${a.custoTexto()})"
        }
        if (Calc.hasSneakAttack(c) && c.level == 3) benefits += "Ataque Furtivo agora causa 3d6."
        if (Calc.hasSneakAttack(c) && c.level == 7) benefits += "Ataque Furtivo agora causa 4d6."
        if (Calc.prof(c) > oldProf) benefits += "Bônus de proficiência sobe para ${Text.signed(Calc.prof(c))}."
        if (c.level == 4 || c.level == 6) { c.pendingAttrPoints += 2; benefits += "Você ganha 2 pontos para distribuir nos atributos (máximo 18)." }
        return LevelUpReport(c.name, c.level, gain, benefits)
    }

    fun spendAttrPoint(c: Character, a: Attr): Boolean {
        if (c.pendingAttrPoints <= 0 || (c.attrs[a] ?: 10) >= 18) return false
        val oldVig = c.attrs[Attr.VIG]!!
        c.attrs[a] = (c.attrs[a] ?: 10) + 1
        c.pendingAttrPoints--
        if (a == Attr.VIG && Rules.mod(c.attrs[a]!!) != Rules.mod(oldVig)) {
            val cd = Rules.clazz(c.clazz)
            val before = c.maxHp
            // recalcula preservando o bônus solo já incluído
            val soloBonus = before - Calc.hpForLevel(cd, oldVig, c.level, false)
            c.maxHp = Calc.hpForLevel(cd, c.attrs[a]!!, c.level, false) + soloBonus
            c.hp += c.maxHp - before
        }
        return true
    }

    fun shortRest(c: Character) {
        if (c.isDown) { c.hp = 1; c.remove(Condition.INCONSCIENTE) }
        val cd = Rules.clazz(c.clazz)
        c.hp = (c.hp + cd.dadoVida / 2 + 1 + Rules.mod(c.attrs[Attr.VIG]!!) + c.level).coerceAtMost(c.maxHp)
        for (r in Calc.resourceList(c)) if (r.recarga == Rest.CURTO) c.resources[r] = Calc.maxResource(c, r)
        c.conditions.removeAll { it.rounds >= 0 || it.condition in listOf(Condition.CAIDO, Condition.AMEDRONTADO, Condition.ESCONDIDO, Condition.AJUDADO) }
    }

    fun longRest(c: Character) {
        c.hp = c.maxHp
        for (r in Calc.resourceList(c)) if (r != Resource.KIT) c.resources[r] = Calc.maxResource(c, r)
        c.conditions.clear()
    }
}
