package cronicas.engine

/** Ações possíveis do jogador no próprio turno. */
sealed class CombatAction {
    data class Move(val zone: Zone, val targetUid: String? = null) : CombatAction()
    data class Attack(val targetUid: String, val weaponId: String? = null) : CombatAction()
    data class UseAbility(val abilityId: String, val targets: List<String> = emptyList()) : CombatAction()
    data class UseItem(val itemId: String, val targetId: String? = null) : CombatAction()
    object Dodge : CombatAction()
    object Hide : CombatAction()
    data class Help(val allyId: String) : CombatAction()
    data class Stabilize(val allyId: String) : CombatAction()
    data class Negotiate(val skill: Skill) : CombatAction()
    object Flee : CombatAction()
    object Surrender : CombatAction()
    object EndTurn : CombatAction()
}

class CombatEngine(private val g: GameEngine) {
    companion object {
        /**
         * Escala de PV por tamanho do grupo (2.0.8.6), só para adversários grandes
         * (chefes e encontros solo de 35+ PV): os pequenos já escalam pela quantidade
         * de spawns com minParty. Base é o grupo de 3; solo enfrenta 70% dos PV
         * (desafiador, mas viável) e grupo de 4, 120%. O dano não escala: mais
         * jogadores já significam mais alvos e mais ações inimigas por rodada.
         */
        fun scaledHp(baseHp: Int, partySize: Int): Int {
            if (baseHp < 35) return baseHp
            val factor = when (partySize.coerceIn(1, 4)) { 1 -> 0.70; 2 -> 0.85; 4 -> 1.20; else -> 1.0 }
            return maxOf(1, Math.round(baseHp * factor).toInt())
        }
    }

    private val rng get() = g.rng
    private val content get() = g.content

    // ------------------------------------------------------------------ início
    fun start(s: CampaignState, encounterId: String, ev: MutableList<GameEvent>) {
        val enc = content.encounter(encounterId)
        val party = s.characters.size
        val cs = CombatState(encounterId, actionStart = s.logSeq)
        val counts = mutableMapOf<String, Int>()
        for (sp in enc.spawns.filter { it.minParty <= party }) {
            val d = content.enemy(sp.enemyId)
            val n = (counts[d.id] ?: 0) + 1; counts[d.id] = n
            val total = enc.spawns.count { it.enemyId == d.id && it.minParty <= party }
            val name = if (total > 1) "${d.name} ${n}" else d.name
            val zone = if (enc.enemiesStartNear && !d.ranged) Zone.PERTO else Zone.LONGE
            val hp = scaledHp(d.hp, party)
            cs.enemies += EnemyState("${d.id}#$n", d.id, name, hp, hp, zone)
        }
        for (c in s.characters) cs.zones[c.id] = if (enc.enemiesStartNear) Zone.PERTO else Zone.LONGE
        for (e in cs.enemies) if (e.defId !in s.facedEnemies) s.facedEnemies += e.defId
        // Iniciativa
        val init = mutableListOf<Combatant>()
        val lines = mutableListOf<String>()
        for (c in s.characters.filter { !it.isDown }) {
            val r = rng.roll(20); val m = Calc.mod(c, Attr.DES) + (if (c.completeSet()?.bonus == PairBonus.SWIFT) 2 else 0)
            init += Combatant(c.id, true, r + m)
            lines += "${c.name}: d20 $r ${Text.signed(m)} = ${r + m}" + if (c.completeSet()?.bonus == PairBonus.SWIFT) " (inclui +2 do conjunto)" else ""
        }
        for (e in cs.enemies) {
            val d = content.enemy(e.defId); val r = rng.roll(20)
            init += Combatant(e.uid, false, r + d.initiative)
            lines += "${e.name}: d20 $r ${Text.signed(d.initiative)} = ${r + d.initiative}"
        }
        cs.order += init.sortedWith(compareByDescending<Combatant> { it.initiative }.thenByDescending { it.isPlayer })
        s.combat = cs
        s.phase = Phase.COMBATE
        g.log(s, LogKind.COMBATE, "Combate: ${enc.title}. ${enc.intro}", illustration = enc.image, commentary = enc.intro)
        say(s, cs, ev, "Iniciativa — " + lines.joinToString("; "))
        val region = content.region(s)
        if (region != null && supportsEncounter(encounterId, s.ruler(region.id)) && s.factionRank(s.ruler(region.id)) >= 2 && content.localScore(s) >= 0) {
            val hero = s.characters.firstOrNull { !it.isDown && !it.has(Condition.AJUDADO) }
            if (hero != null) {
                hero.add(Condition.AJUDADO)
                say(s, cs, ev, "Reforços de ${content.factionName(s.ruler(region.id))} ajudam ${hero.name}. Vantagem no próximo ataque.")
            }
        }
        ev += GameEvent.CombatStarted(encounterId)
        beginTurnLoop(s, ev, firstTurn = true)
    }

    private fun say(s: CampaignState, cs: CombatState, ev: MutableList<GameEvent>, text: String, manual: Boolean = false, commentary: String? = null) {
        cs.log += text
        while (cs.log.size > 200) cs.log.removeAt(0)
        g.log(s, LogKind.COMBATE, text, Source.MOTOR, manual = manual, commentary = commentary)
        ev += GameEvent.CombatLine(text)
    }

    fun current(s: CampaignState): Combatant? = s.combat?.let { it.order.getOrNull(it.turn) }
    fun currentCharacter(s: CampaignState): Character? = current(s)?.takeIf { it.isPlayer }?.let { s.char(it.id) }
    fun enemy(cs: CombatState, uid: String) = cs.enemies.firstOrNull { it.uid == uid } ?: throw RuleViolation("Alvo inválido.")
    fun zoneOf(cs: CombatState, c: Character) = cs.zones[c.id] ?: Zone.LONGE

    // ------------------------------------------------------------------ ciclo de turnos
    private fun checkEnd(s: CampaignState, cs: CombatState, ev: MutableList<GameEvent>): Boolean {
        if (cs.outcome != null) return true
        val outcome = when {
            cs.enemies.none { it.active } -> CombatOutcome.VITORIA
            s.characters.all { it.isDown } -> CombatOutcome.DERROTA
            else -> null
        } ?: return false
        end(s, cs, outcome, ev)
        return true
    }

    private fun end(s: CampaignState, cs: CombatState, outcome: CombatOutcome, ev: MutableList<GameEvent>) {
        cs.outcome = outcome
        s.record(MemoryKind.BATTLE, cs.encounterId, outcome.name)
        say(s, cs, ev, "Fim do combate: ${outcome.nome}.", commentary = outcome.closingLine())
        ev += GameEvent.CombatEnded(outcome)
    }

    private fun tick(conds: MutableList<ActiveCondition>) {
        val it = conds.iterator()
        while (it.hasNext()) { val c = it.next(); if (c.rounds > 0) { c.rounds--; if (c.rounds == 0) it.remove() } }
    }

    private fun nextTurn(cs: CombatState) {
        cs.turn++
        if (cs.turn >= cs.order.size) { cs.turn = 0; cs.round++ }
    }

    /** Avança pelos turnos dos inimigos até chegar a vez de um personagem que possa agir (ou o combate acabar). */
    private fun beginTurnLoop(s: CampaignState, ev: MutableList<GameEvent>, firstTurn: Boolean = false) {
        val cs = s.combat ?: return
        var guard = 0
        var advanceFirst = !firstTurn
        while (guard++ < 500) {
            if (checkEnd(s, cs, ev)) return
            if (advanceFirst) nextTurn(cs)
            advanceFirst = true
            val cur = cs.order[cs.turn]
            if (cur.isPlayer) {
                val c = s.char(cur.id)
                if (c.isDown) continue
                if (c.has(Condition.ATORDOADO) || c.has(Condition.ADORMECIDO)) {
                    say(s, cs, ev, "${c.name} perde o turno ${if (c.has(Condition.ATORDOADO)) "por causa do atordoamento" else "porque está dormindo"}.")
                    tick(c.conditions); continue
                }
                tick(c.conditions)
                cs.moved = false; cs.acted = false; cs.bonusUsed = false; cs.sneakUsed = false
                s.activeIndex = s.characters.indexOf(c)
                if (!cs.allyActed) g.allySupport(s)?.let { say(s, cs, ev, it, commentary = it) }
                say(s, cs, ev, "Rodada ${cs.round} — vez de ${c.name} (${c.playerName}).")
                return
            } else {
                val e = cs.enemies.first { it.uid == cur.id }
                if (!e.active) continue
                enemyTurn(s, cs, e, ev)
            }
        }
    }

    // ------------------------------------------------------------------ IA simples dos inimigos (regras fixas, sem rolar escondido)
    private fun enemyTurn(s: CampaignState, cs: CombatState, e: EnemyState, ev: MutableList<GameEvent>) {
        val d = content.enemy(e.defId)
        if (e.has(Condition.ATORDOADO) || e.has(Condition.ADORMECIDO)) {
            say(s, cs, ev, "${e.name} perde o turno ${if (e.has(Condition.ATORDOADO)) "por causa do atordoamento" else "porque está dormindo"}.")
            tick(e.conditions); return
        }
        tick(e.conditions)
        if (d.morale && e.hp <= e.maxHp / 3) {
            e.fled = true
            say(s, cs, ev, "${e.name} foge da luta por causa dos ferimentos!", commentary = "${e.name} abandona a luta para salvar a própria pele.")
            return
        }
        val alive = s.characters.filter { !it.isDown }
        if (alive.isEmpty()) return
        if (d.special != null && cs.round % d.special.everyRounds == 0 && e.cooldown != cs.round) {
            e.cooldown = cs.round
            useSpecial(s, cs, e, d, d.special, alive, ev)
            return
        }
        if (!d.ranged) {
            if (e.has(Condition.AMEDRONTADO) && e.zone != Zone.PERTO) { say(s, cs, ev, "${e.name} hesita e não avança por medo.", commentary = "${e.name} hesita. O medo impede o avanço."); return }
            if (e.zone != Zone.PERTO) { e.zone = Zone.PERTO }
            var near = alive.filter { zoneOf(cs, it) == Zone.PERTO }
            if (near.isEmpty()) {
                val t = alive.minBy { it.hp }
                if (e.has(Condition.CONTIDO)) { say(s, cs, ev, "${e.name} não consegue se mover para alcançar o grupo."); return }
                cs.zones[t.id] = Zone.PERTO
                say(s, cs, ev, "${e.name} avança até ${t.name} e fica ao alcance de um ataque corpo a corpo.", commentary = "${e.name} avança na direção de ${t.name}.")
                near = listOf(t)
            }
            enemyAttack(s, cs, e, d, near.minBy { it.hp }, ev)
        } else {
            // Atirador engajado (Perto de alguém) ataca quem está Perto, com desvantagem; senão escolhe quem estiver exposto.
            val engaged = e.zone == Zone.PERTO && alive.any { zoneOf(cs, it) == Zone.PERTO }
            val target = if (engaged) alive.filter { zoneOf(cs, it) == Zone.PERTO }.minBy { it.hp }
                else alive.sortedWith(compareBy<Character> { zoneOf(cs, it) == Zone.COBERTURA }.thenBy { it.hp }).first()
            enemyAttack(s, cs, e, d, target, ev)
        }
    }

    private fun useSpecial(s: CampaignState, cs: CombatState, e: EnemyState, d: EnemyDef, sp: EnemySpecial, alive: List<Character>, ev: MutableList<GameEvent>) {
        val targets = if (sp.areaDamage.isNotBlank() || sp.condition == Condition.AMEDRONTADO) alive else listOf(alive.minBy { it.hp })
        say(s, cs, ev, "${e.name} usa ${sp.nome}: ${sp.description}! (teste de ${sp.save.nome} CD ${sp.dc})", commentary = "${e.name} usa ${sp.nome}! ${sp.description}")
        for (t in targets) {
            val r = rng.roll(20); val m = Calc.mod(t, sp.save)
            val ok = r + m >= sp.dc
            s.recordDice { DiceEvent(it, t.name, "resiste a ${sp.nome}", listOf(r), r, r + m, sp.dc, ok, DiceKind.RESISTENCIA) }
            var line = "${t.name}: d20 $r ${Text.signed(m)} = ${r + m} → ${if (ok) "resiste" else "falha"}"
            if (sp.areaDamage.isNotBlank()) {
                val dmg = Dice.roll(rng, sp.areaDamage).total.let { if (ok) it / 2 else it }
                line += ", sofre $dmg de dano"
                damagePc(t, dmg)
                if (t.isDown) line += " e cai inconsciente"
            }
            if (!ok && sp.condition != null) {
                t.add(sp.condition, sp.conditionRounds)
                line += ", fica ${sp.condition.nome}"
            }
            say(s, cs, ev, line, commentary = when {
                t.isDown -> "${t.name} cai diante de ${sp.nome}."
                ok -> "${t.name} resiste a ${sp.nome}."
                else -> "${t.name} não consegue resistir a ${sp.nome}."
            })
            if (!ok && sp.lucidezLoss.isNotBlank() && t.maxLucidez > 0 && !t.isDown) {
                g.changeLucidez(s, t, -Dice.roll(rng, sp.lucidezLoss).total, ev)
            }
        }
    }

    private fun damagePc(c: Character, dmg: Int) {
        c.hp = (c.hp - dmg).coerceAtLeast(0)
        if (c.has(Condition.ADORMECIDO)) c.remove(Condition.ADORMECIDO)
        if (c.hp == 0) { c.add(Condition.INCONSCIENTE); c.conditions.removeAll { it.condition in listOf(Condition.ESCONDIDO, Condition.AJUDADO) } }
    }

    private fun enemyAttack(s: CampaignState, cs: CombatState, e: EnemyState, d: EnemyDef, t: Character, ev: MutableList<GameEvent>) {
        val melee = !d.ranged
        val tz = zoneOf(cs, t)
        var adv = false; var dis = false
        val notes = mutableListOf<String>()
        if (t.has(Condition.ADORMECIDO) || t.has(Condition.ATORDOADO)) { adv = true; notes += "alvo indefeso" }
        if (t.has(Condition.CAIDO)) { if (melee) { adv = true; notes += "alvo caído" } else { dis = true; notes += "alvo caído" } }
        if (t.has(Condition.ESQUIVANDO)) { dis = true; notes += "alvo esquivando" }
        if (e.has(Condition.AMEDRONTADO) || e.has(Condition.ENVENENADO) || e.has(Condition.CONTIDO)) { dis = true; notes += "atacante prejudicado" }
        if (t.has(Condition.ESCONDIDO) && !melee) { dis = true; notes += "alvo escondido" }
        if (!melee && e.zone == Zone.PERTO && s.characters.any { !it.isDown && zoneOf(cs, it) == Zone.PERTO }) { dis = true; notes += "atirador engajado" }
        val a = rng.roll(20); val b = rng.roll(20)
        val roll = when { adv && !dis -> maxOf(a, b); dis && !adv -> minOf(a, b); else -> a }
        var def = Calc.defense(t)
        if (!melee && tz == Zone.COBERTURA) { def += 3; notes += "cobertura +3" }
        val total = roll + d.attackBonus
        val crit = roll == 20
        val hit = crit || (roll != 1 && total >= def)
        val rollText = if (adv != dis) "d20 $a/$b→$roll" else "d20 $roll"
        val hpBefore = t.hp
        var line = "${e.name} ataca ${t.name}: $rollText ${Text.signed(d.attackBonus)} = $total contra Defesa $def"
        if (notes.isNotEmpty()) line += " (${notes.joinToString()})"
        if (hit) {
            var dmg = Dice.roll(rng, d.damage, critical = crit).total
            if ((t.resources[Resource.ESQUIVA] ?: 0) > 0 && Calc.abilities(t).any { it.id == "esquiva_instintiva" }) {
                t.resources[Resource.ESQUIVA] = t.resources[Resource.ESQUIVA]!! - 1
                dmg /= 2; line += " — Esquiva Instintiva reduz o dano pela metade"
            }
            damagePc(t, dmg)
            line += if (crit) " → CRÍTICO! $dmg de dano." else " → acerta, $dmg de dano."
            line += " ${t.name}: ${t.hp}/${t.maxHp} PV."
            if (t.isDown) line += " ${t.name} cai inconsciente!"
        } else line += if (roll == 1) " → falha crítica." else " → erra."
        s.recordDice { DiceEvent(it, e.name, "ataca ${t.name}", if (adv != dis) listOf(a, b) else listOf(a), roll, total, def, hit, DiceKind.ATAQUE,
            byEnemy = true, critical = crit, fumble = roll == 1, damage = if (hit) hpBefore - t.hp else null, ranged = !melee) }
        say(s, cs, ev, line, commentary = s.diceFeed.last().describeStrike(t.name, null, t.isDown))
    }

    // ------------------------------------------------------------------ ações do jogador
    data class AttackPlan(val melee: Boolean, val advantage: List<String>, val disadvantage: List<String>, val attacks: Int, val error: String?)

    fun planWeaponAttack(s: CampaignState, c: Character, enemyUid: String, weaponId: String?, attacks: Int = 1): AttackPlan {
        val cs = s.combat!!
        val e = enemy(cs, enemyUid)
        val w = Rules.item(weaponId ?: c.weapon)
        if (w.tipo != ItemType.ARMA) return AttackPlan(false, emptyList(), emptyList(), 0, "Isso não é uma arma.")
        if (c.itemCount(w.id) <= 0 && c.weapon != w.id) return AttackPlan(false, emptyList(), emptyList(), 0, "Você não tem essa arma.")
        val pz = zoneOf(cs, c)
        val melee = w.arma == WeaponKind.CORPO || (w.arma == WeaponKind.ARREMESSO && pz == Zone.PERTO && e.zone == Zone.PERTO)
        if (melee && (pz != Zone.PERTO || e.zone != Zone.PERTO)) return AttackPlan(true, emptyList(), emptyList(), 0, "Para atacar corpo a corpo, você e o alvo precisam estar na zona Perto.")
        return planCommon(s, c, e, melee, attacks)
    }

    private fun planCommon(s: CampaignState, c: Character, e: EnemyState, melee: Boolean, attacks: Int): AttackPlan {
        val cs = s.combat!!
        val adv = mutableListOf<String>(); val dis = mutableListOf<String>()
        if (c.has(Condition.ESCONDIDO)) adv += "escondido"
        if (c.has(Condition.AJUDADO)) adv += "ajudado"
        if (e.has(Condition.ADORMECIDO) || e.has(Condition.ATORDOADO)) adv += "alvo indefeso"
        if (e.has(Condition.CAIDO)) { if (melee) adv += "alvo caído" else dis += "alvo caído" }
        if (c.has(Condition.ENVENENADO)) dis += "envenenado"
        if (c.has(Condition.AMEDRONTADO)) dis += "amedrontado"
        if (c.has(Condition.CONTIDO)) dis += "contido"
        if (c.has(Condition.CAIDO)) dis += "caído"
        if (!melee && zoneOf(cs, c) == Zone.PERTO && cs.enemies.any { it.active && it.zone == Zone.PERTO }) dis += "à distância com inimigo Perto"
        return AttackPlan(melee, adv, dis, attacks, null)
    }

    /** Quantos d20 o jogador deve rolar fisicamente para esta ação (0 se a ação não usa d20 do jogador). */
    fun d20Needed(s: CampaignState, action: CombatAction): Int {
        val c = currentCharacter(s) ?: return 0
        fun per(p: AttackPlan) = if (p.advantage.isNotEmpty() != p.disadvantage.isNotEmpty()) 2 else 1
        return when (action) {
            is CombatAction.Attack -> planWeaponAttack(s, c, action.targetUid, action.weaponId).let { if (it.error != null) 0 else per(it) * attacksPerAction(c) }
            is CombatAction.UseAbility -> {
                val a = Rules.abilities[action.abilityId] ?: return 0
                if (a.id in Calc.HIDE) return skillD20(c, Skill.FURTIVIDADE)
                val t = action.targets.firstOrNull() ?: return 0
                when (a.efeitos.firstOrNull()) {
                    is AbilityEffect.WeaponAttack -> planWeaponAttack(s, c, t, null).let { if (it.error != null) 0 else per(it) }
                    is AbilityEffect.SpellAttack -> per(planCommon(s, c, enemy(s.combat!!, t), false, 1))
                    else -> 0
                }
            }
            CombatAction.Hide, is CombatAction.Stabilize, is CombatAction.Negotiate, CombatAction.Flee -> skillD20(c, null)
            else -> 0
        }
    }

    private fun skillD20(c: Character, @Suppress("UNUSED_PARAMETER") skill: Skill?): Int =
        if (c.has(Condition.ENVENENADO) || c.has(Condition.EXAUSTO)) 2 else 1

    private fun attacksPerAction(c: Character) = if (Calc.hasExtraAttack(c)) 2 else 1

    fun act(s: CampaignState, action: CombatAction, manual: List<Int>? = null): List<GameEvent> {
        val cs = s.combat ?: throw RuleViolation("Não há combate em andamento.")
        if (cs.outcome != null) throw RuleViolation("O combate já terminou.")
        val c = currentCharacter(s) ?: throw RuleViolation("Não é a vez de um jogador.")
        val ev = mutableListOf<GameEvent>()
        val d20 = D20Source(rng, manual)
        when (action) {
            is CombatAction.Move -> {
                if (cs.moved) throw RuleViolation("Você já se moveu neste turno.")
                if (c.has(Condition.CONTIDO)) throw RuleViolation("${c.name} não pode se mover enquanto durar a imobilização.")
                if (c.has(Condition.CAIDO)) { c.remove(Condition.CAIDO); cs.moved = true; say(s, cs, ev, "${c.name} se levanta (gasta o movimento).", commentary = "${c.name} se põe de pé."); return ev }
                if (action.zone == Zone.PERTO && c.has(Condition.AMEDRONTADO)) throw RuleViolation("Amedrontado, ${c.name} não consegue se aproximar.")
                cs.moved = true
                if (action.zone == Zone.PERTO) {
                    // Avançar engaja um inimigo: o alvo escolhido, ou o primeiro disponível se ninguém estiver Perto.
                    val target = action.targetUid?.let { enemy(cs, it) }?.takeIf { it.active }
                        ?: cs.enemies.firstOrNull { it.active && it.zone == Zone.PERTO }
                        ?: cs.enemies.firstOrNull { it.active }
                    if (zoneOf(cs, c) == Zone.PERTO && (target == null || target.zone == Zone.PERTO)) { cs.moved = false; throw RuleViolation("Você já está Perto.") }
                    cs.zones[c.id] = Zone.PERTO
                    if (target != null && target.zone != Zone.PERTO) {
                        target.zone = Zone.PERTO
                        say(s, cs, ev, "${c.name} se aproxima de ${target.name}. Agora é possível atacar corpo a corpo.", commentary = "${c.name} encurta a distância até ${target.name}.")
                    } else say(s, cs, ev, "${c.name} avança até a zona de combate corpo a corpo.", commentary = "${c.name} avança para a linha de frente.")
                } else {
                    if (zoneOf(cs, c) == action.zone) { cs.moved = false; throw RuleViolation("Você já está nessa posição.") }
                    cs.zones[c.id] = action.zone
                    say(s, cs, ev, "${c.name} ${if (action.zone == Zone.COBERTURA) "se abriga atrás da cobertura" else "se afasta do combate corpo a corpo"}.", commentary = "${c.name} ${if (action.zone == Zone.COBERTURA) "procura abrigo" else "recua para longe da luta"}.")
                }
            }
            is CombatAction.Attack -> {
                needAction(cs)
                val n = attacksPerAction(c)
                var targetUid = action.targetUid
                for (i in 1..n) {
                    val target = cs.enemies.firstOrNull { it.uid == targetUid && it.active }
                        ?: cs.enemies.firstOrNull { it.active && planWeaponAttack(s, c, it.uid, action.weaponId).error == null }
                        ?: break
                    targetUid = target.uid
                    val plan = planWeaponAttack(s, c, target.uid, action.weaponId)
                    if (plan.error != null) { if (i == 1) throw RuleViolation(plan.error) else break }
                    weaponAttack(s, cs, c, target, Rules.item(action.weaponId ?: c.weapon), plan, "", d20, ev)
                    if (checkEndAfterAction(s, cs, ev)) return ev
                }
                cs.acted = true
            }
            is CombatAction.UseAbility -> useAbility(s, cs, c, action, d20, ev)
            is CombatAction.UseItem -> {
                needAction(cs)
                val it = Rules.item(action.itemId)
                if (c.itemCount(it.id) <= 0) throw RuleViolation("Você não tem ${it.nome}.")
                val target = action.targetId?.let { s.char(it) } ?: c
                when (it.id) {
                    "pocao_cura" -> {
                        val r = Dice.roll(rng, it.cura)
                        heal(target, r.total)
                        consume(c, it.id)
                        say(s, cs, ev, "${c.name} usa ${it.nome} em ${target.name}: recupera ${r.total} PV (${r.describe()}). ${target.name}: ${target.hp}/${target.maxHp}.", commentary = "${c.name} usa ${it.nome}. ${target.name} recupera forças.")
                    }
                    in Calc.KIT_ITEMS -> {
                        if (target.hp > 0 && !target.has(Condition.INCONSCIENTE)) throw RuleViolation("O kit só serve para estabilizar quem está caído.")
                        val uses = c.resources[Resource.KIT] ?: 0
                        if (uses <= 0) throw RuleViolation("O kit de curandeiro acabou.")
                        c.resources[Resource.KIT] = uses - 1
                        heal(target, 1)
                        say(s, cs, ev, "${c.name} usa ${it.nome}: ${target.name} volta a si com 1 PV.", commentary = "${c.name} traz ${target.name} de volta à consciência.")
                    }
                    else -> throw RuleViolation("${it.nome} não pode ser usado em combate.")
                }
                cs.acted = true
            }
            CombatAction.Dodge -> { needAction(cs); c.add(Condition.ESQUIVANDO, 1); cs.acted = true; say(s, cs, ev, "${c.name} prepara uma esquiva. Até o próximo turno, quem atacar ${c.name} terá desvantagem.", commentary = "${c.name} observa o próximo golpe, pronto para se esquivar.") }
            CombatAction.Hide -> { needAction(cs); hide(s, cs, c, d20, ev); cs.acted = true }
            is CombatAction.Help -> {
                needAction(cs)
                val ally = s.char(action.allyId)
                if (ally.id == c.id || ally.isDown) throw RuleViolation("Escolha um aliado consciente.")
                ally.add(Condition.AJUDADO, -1); cs.acted = true
                say(s, cs, ev, "${c.name} ajuda ${ally.name}, que terá vantagem no próximo ataque ou teste.", commentary = "${c.name} abre espaço para ${ally.name} agir.")
            }
            is CombatAction.Stabilize -> {
                needAction(cs)
                val ally = s.char(action.allyId)
                if (!ally.isDown) throw RuleViolation("${ally.name} não precisa de estabilização.")
                val (r, line) = skillRoll(s, c, Skill.MEDICINA, 10, d20)
                val wounded = ally.hp <= 0 || ally.has(Condition.INCONSCIENTE)
                if (r && wounded) heal(ally, 1)
                say(s, cs, ev, "Estabilizar ${ally.name} — $line" + if (r && wounded) " ${ally.name} volta com 1 PV." else if (r) " ${c.name} chama ${ally.name} pelo nome até receber uma resposta." else "", manual = manualFlag(manual), commentary = if (r) "${c.name} consegue estabilizar ${ally.name}." else "${ally.name} ainda precisa de ajuda.")
                if (r && ally.has(Condition.PERDIDO)) g.changeLucidez(s, ally, 1, ev)
                cs.acted = true
            }
            is CombatAction.Negotiate -> {
                needAction(cs)
                val enc = content.encounter(cs.encounterId)
                val n = enc.negotiation ?: throw RuleViolation("Estes inimigos não negociam.")
                if (n.requires?.eval(s) == false) throw RuleViolation("Vocês não têm argumentos para negociar: " + n.requires.describe(content))
                if (cs.negotiationTried) throw RuleViolation("A negociação já foi tentada neste combate.")
                if (action.skill !in n.skills) throw RuleViolation("Use: ${n.skills.joinToString { it.nome }}.")
                val down = cs.enemies.count { !it.active }
                val dc = if (down * 2 >= cs.enemies.size) n.dc - 2 else n.dc
                cs.negotiationTried = true
                val (ok, line) = skillRoll(s, c, action.skill, dc, d20)
                say(s, cs, ev, "Negociar (${n.pitch}) — $line" + if (dc < n.dc) " [CD reduzida: metade dos inimigos fora de combate]" else "", manual = manualFlag(manual), commentary = if (ok) null else "A proposta de ${c.name} é recusada. A luta continua.")
                cs.acted = true
                if (ok) { end(s, cs, CombatOutcome.NEGOCIACAO, ev); return ev }
            }
            CombatAction.Flee -> {
                needAction(cs)
                val enc = content.encounter(cs.encounterId)
                if (!enc.canFlee) throw RuleViolation("Não há como fugir daqui.")
                val skill = if (Calc.skillBonus(c, Skill.ACROBACIA) > Calc.skillBonus(c, Skill.ATLETISMO)) Skill.ACROBACIA else Skill.ATLETISMO
                val (ok, line) = skillRoll(s, c, skill, enc.fleeDc, d20)
                say(s, cs, ev, "Fuga do grupo — $line", manual = manualFlag(manual))
                cs.acted = true
                if (ok) { end(s, cs, CombatOutcome.FUGA, ev); return ev }
                say(s, cs, ev, "A fuga falha! Os inimigos aproveitam a brecha.", commentary = "O caminho se fecha! Os inimigos aproveitam a brecha.")
                for (e in cs.enemies.filter { it.active }) {
                    val alive = s.characters.filter { !it.isDown }
                    if (alive.isEmpty()) break
                    enemyAttack(s, cs, e, content.enemy(e.defId), if (!c.isDown) c else alive.first(), ev)
                }
                if (checkEndAfterAction(s, cs, ev)) return ev
            }
            CombatAction.Surrender -> {
                val enc = content.encounter(cs.encounterId)
                if (!enc.canSurrender) throw RuleViolation("Estes inimigos não aceitam rendição.")
                end(s, cs, CombatOutcome.RENDICAO, ev); return ev
            }
            CombatAction.EndTurn -> {
                say(s, cs, ev, "${c.name} encerra o turno.")
                beginTurnLoop(s, ev)
                return ev
            }
        }
        checkEndAfterAction(s, cs, ev)
        return ev
    }

    private fun manualFlag(manual: List<Int>?) = !manual.isNullOrEmpty()

    private fun checkEndAfterAction(s: CampaignState, cs: CombatState, ev: MutableList<GameEvent>): Boolean = checkEnd(s, cs, ev)

    private fun needAction(cs: CombatState) { if (cs.acted) throw RuleViolation("Você já usou sua ação neste turno.") }

    private fun consume(c: Character, itemId: String) {
        val st = c.inventory.first { it.itemId == itemId }
        st.qty--; if (st.qty <= 0) c.inventory.remove(st)
    }

    private fun heal(t: Character, amount: Int) {
        if (t.hp <= 0 || t.has(Condition.INCONSCIENTE)) { t.hp = 0; t.remove(Condition.INCONSCIENTE) }
        t.hp = (t.hp + amount).coerceAtMost(t.maxHp)
    }

    private fun skillRoll(s: CampaignState, c: Character, skill: Skill, dc: Int, d20: D20Source): Pair<Boolean, String> {
        val dis = c.has(Condition.ENVENENADO) || c.has(Condition.EXAUSTO)
        val r1 = d20.next(); val r2 = if (dis) d20.next() else null
        val kept = if (r2 != null) minOf(r1.first, r2.first) else r1.first
        var bonus = Calc.skillBonus(c, skill)
        var extra = ""
        if (c.has(Condition.ABENCOADO)) { val b = rng.roll(4); bonus += b; extra = " (bênção +$b)" }
        val total = kept + bonus
        val ok = total >= dc
        val dice = if (r2 != null) "d20 ${r1.first}/${r2.first}→$kept (desvantagem)" else "d20 $kept"
        s.recordDice { DiceEvent(it, c.name, skill.nome, listOfNotNull(r1.first, r2?.first), kept, total, dc, ok, DiceKind.TESTE, r1.second) }
        return ok to "${c.name}, ${skill.nome}: $dice ${Text.signed(bonus)}$extra = $total contra CD $dc → ${if (ok) "sucesso" else "falha"}${if (r1.second) " [dado físico]" else ""}."
    }

    private fun hide(s: CampaignState, cs: CombatState, c: Character, d20: D20Source, ev: MutableList<GameEvent>) {
        if (zoneOf(cs, c) == Zone.PERTO) throw RuleViolation("Para se esconder, fique Longe ou atrás de cobertura.")
        val (ok, line) = skillRoll(s, c, Skill.FURTIVIDADE, 12, d20)
        if (ok) c.add(Condition.ESCONDIDO, -1)
        say(s, cs, ev, "Esconder-se — $line" + if (ok) " ${c.name} consegue se esconder." else "", commentary = if (ok) "${c.name} desaparece de vista." else "Os inimigos continuam de olho em ${c.name}.")
    }

    private data class AttackRoll(val kept: Int, val text: String, val manual: Boolean, val rolls: List<Int>)

    private fun rollAttackD20(plan: AttackPlan, d20: D20Source): AttackRoll {
        val adv = plan.advantage.isNotEmpty() && plan.disadvantage.isEmpty()
        val dis = plan.disadvantage.isNotEmpty() && plan.advantage.isEmpty()
        val a = d20.next()
        if (!adv && !dis) return AttackRoll(a.first, "d20 ${a.first}", a.second, listOf(a.first))
        val b = d20.next()
        val k = if (adv) maxOf(a.first, b.first) else minOf(a.first, b.first)
        return AttackRoll(k, "d20 ${a.first}/${b.first}→$k (${if (adv) "vantagem" else "desvantagem"})", a.second, listOf(a.first, b.first))
    }

    private fun weaponAttack(s: CampaignState, cs: CombatState, c: Character, e: EnemyState, w: ItemDef, plan: AttackPlan, extraDice: String, d20: D20Source, ev: MutableList<GameEvent>) {
        val d = content.enemy(e.defId)
        val ar = rollAttackD20(plan, d20)
        val (roll, rollText, manual) = Triple(ar.kept, ar.text, ar.manual)
        var bonus = Calc.attackBonus(c, w)
        var blessTxt = ""
        if (c.has(Condition.ABENCOADO)) { val b = rng.roll(4); bonus += b; blessTxt = " (bênção +$b)" }
        var def = d.defense
        val notes = (plan.advantage.map { "vantagem: $it" } + plan.disadvantage.map { "desvantagem: $it" }).toMutableList()
        if (!plan.melee && e.zone == Zone.COBERTURA) { def += 3; notes += "alvo em cobertura +3" }
        val wasHidden = c.has(Condition.ESCONDIDO)
        c.remove(Condition.ESCONDIDO); c.remove(Condition.AJUDADO)
        val total = roll + bonus
        val crit = roll == 20
        val hit = crit || (roll != 1 && total >= def)
        var line = "${c.name} ataca ${e.name} com ${w.nome}: $rollText ${Text.signed(bonus)}$blessTxt = $total contra Defesa $def"
        if (notes.isNotEmpty()) line += " [${notes.joinToString()}]"
        if (hit) {
            val attrMod = Calc.mod(c, Calc.weaponAttr(c, w))
            val base = Dice.roll(rng, w.dano, attrMod, crit)
            var dmg = base.total
            var detail = "${w.dano}${Text.signed(attrMod)}: ${base.describe()}"
            if (extraDice.isNotBlank()) { val x = Dice.roll(rng, extraDice, critical = crit); dmg += x.total; detail += " + $extraDice: ${x.total}" }
            if (Calc.hasSneakAttack(c) && !cs.sneakUsed) {
                val allyNear = s.characters.any { it.id != c.id && !it.isDown && zoneOf(cs, it) == Zone.PERTO } && e.zone == Zone.PERTO
                val advantage = plan.advantage.isNotEmpty() && plan.disadvantage.isEmpty()
                if (advantage || wasHidden || allyNear) {
                    val sn = Dice.roll(rng, Calc.sneakDice(c), critical = crit)
                    dmg += sn.total; cs.sneakUsed = true
                    detail += " + Ataque Furtivo ${Calc.sneakDice(c)}: ${sn.total}"
                }
            }
            line += if (crit) " → CRÍTICO! " else " → acerta! "
            line += "$dmg de dano ($detail)."
            damageEnemy(e, dmg)
            line += enemyStatus(e)
            s.recordDice { DiceEvent(it, c.name, "${w.nome} contra ${e.name}", ar.rolls, roll, total, def, true, DiceKind.ATAQUE, manual, critical = crit, damage = dmg, ranged = !plan.melee) }
        } else {
            line += if (roll == 1) " → falha crítica." else " → erra."
            s.recordDice { DiceEvent(it, c.name, "${w.nome} contra ${e.name}", ar.rolls, roll, total, def, false, DiceKind.ATAQUE, manual, fumble = roll == 1, ranged = !plan.melee) }
        }
        say(s, cs, ev, line, manual, s.diceFeed.last().describeStrike(e.name, w.nome, e.hp <= 0))
    }

    private fun damageEnemy(e: EnemyState, dmg: Int) {
        e.hp = (e.hp - dmg).coerceAtLeast(0)
        e.remove(Condition.ADORMECIDO)
    }

    private fun enemyStatus(e: EnemyState): String = when {
        e.hp <= 0 -> " ${e.name} cai!"
        e.hp <= e.maxHp / 3 -> " ${e.name} tem ferimentos graves."
        e.hp <= e.maxHp / 2 -> " ${e.name} está sangrando."
        else -> ""
    }

    private fun useAbility(s: CampaignState, cs: CombatState, c: Character, action: CombatAction.UseAbility, d20: D20Source, ev: MutableList<GameEvent>) {
        val a = Calc.abilities(c).firstOrNull { it.id == action.abilityId } ?: throw RuleViolation("${c.name} não conhece essa habilidade.")
        when (a.uso) {
            AbilityUse.ACAO -> needAction(cs)
            AbilityUse.ACAO_BONUS -> if (cs.bonusUsed) throw RuleViolation("Você já usou sua ação bônus neste turno.")
            else -> throw RuleViolation("${a.nome} não é usada assim em combate.")
        }
        a.custo?.let { (res, n) -> if ((c.resources[res] ?: 0) < n) throw RuleViolation("Sem ${res.nome} suficiente (precisa de $n).") }
        if (a.custoLucidez > 0 && c.maxLucidez > 0 && c.lucidez <= 0) throw RuleViolation("${c.name} não tem mais Lucidez para pagar ${a.nome}.")
        // validações antes de gastar o recurso
        val enemies = action.targets.mapNotNull { uid -> cs.enemies.firstOrNull { it.uid == uid && it.active } }
        val allies = action.targets.mapNotNull { id -> s.characters.firstOrNull { it.id == id } }
        val eff = a.efeitos.firstOrNull()
        when (eff) {
            is AbilityEffect.WeaponAttack -> {
                val t = enemies.firstOrNull() ?: throw RuleViolation("Escolha um inimigo.")
                planWeaponAttack(s, c, t.uid, null).error?.let { throw RuleViolation(it) }
            }
            is AbilityEffect.SpellAttack, is AbilityEffect.SaveDamage -> if (a.alvo == TargetType.ENEMY && enemies.isEmpty()) throw RuleViolation("Escolha um inimigo.")
            is AbilityEffect.SaveCondition -> if (enemies.isEmpty()) throw RuleViolation("Escolha ao menos um inimigo.")
            is AbilityEffect.Heal -> if (a.alvo == TargetType.ALLY && allies.isEmpty()) throw RuleViolation("Escolha um aliado.")
            is AbilityEffect.Calm -> {
                val t = allies.firstOrNull() ?: throw RuleViolation("Escolha um aliado.")
                if (t.maxLucidez <= 0) throw RuleViolation("Nesta aventura não há Lucidez a recuperar.")
                if (t.lucidez >= t.maxLucidez) throw RuleViolation("${t.name} já está com a Lucidez cheia.")
            }
            else -> {}
        }
        if (a.id in Calc.HIDE) {
            if (zoneOf(cs, c) == Zone.PERTO) throw RuleViolation("Para se esconder, fique Longe ou atrás de cobertura.")
        }
        a.custo?.let { (res, n) -> c.resources[res] = (c.resources[res] ?: 0) - n }
        if (a.uso == AbilityUse.ACAO) cs.acted = true else cs.bonusUsed = true
        val costTxt = a.custo?.let { " (gasta ${it.second} ${it.first.nome}; restam ${c.resources[it.first]})" } ?: ""
        say(s, cs, ev, "${c.name} usa ${a.nome}$costTxt.", commentary = if (eff is AbilityEffect.SpellAttack) null else "${c.name} usa ${a.nome}.")
        if (a.custoLucidez > 0 && c.maxLucidez > 0) g.changeLucidez(s, c, -a.custoLucidez, ev)
        if (a.id in Calc.HIDE) { hide(s, cs, c, d20, ev); return }
        val dc = Calc.spellDc(c)
        when (eff) {
            is AbilityEffect.WeaponAttack -> {
                val t = enemies.first()
                weaponAttack(s, cs, c, t, Calc.weapon(c), planWeaponAttack(s, c, t.uid, null), eff.extraDice, d20, ev)
            }
            is AbilityEffect.SpellAttack -> {
                val t = enemies.first()
                val plan = planCommon(s, c, t, false, 1)
                val ar = rollAttackD20(plan, d20)
                val (roll, rollText, manual) = Triple(ar.kept, ar.text, ar.manual)
                val bonus = Calc.spellAttack(c, eff.attr)
                var def = content.enemy(t.defId).defense
                if (t.zone == Zone.COBERTURA) def += 3
                c.remove(Condition.ESCONDIDO)
                val crit = roll == 20
                val hit = crit || (roll != 1 && roll + bonus >= def)
                var line = "${a.nome} contra ${t.name}: $rollText ${Text.signed(bonus)} = ${roll + bonus} contra Defesa $def"
                var dealt: Int? = null
                if (hit) { val r = Dice.roll(rng, eff.dice, critical = crit); damageEnemy(t, r.total); dealt = r.total; line += " → acerta: ${r.total} de dano (${r.describe()}).${enemyStatus(t)}" }
                else line += " → erra."
                s.recordDice { DiceEvent(it, c.name, "${a.nome} contra ${t.name}", ar.rolls, roll, roll + bonus, def, hit, DiceKind.MAGIA, manual, critical = crit, fumble = roll == 1, damage = dealt) }
                say(s, cs, ev, line, manual, s.diceFeed.last().describeStrike(t.name, a.nome, t.hp <= 0))
            }
            is AbilityEffect.SaveDamage -> {
                val ts = when (a.alvo) {
                    TargetType.ALL_ENEMIES_NEAR -> cs.enemies.filter { it.active && it.zone == Zone.PERTO }
                    TargetType.ENEMY_GROUP -> enemies.take(eff.maxTargets)
                    else -> enemies.take(1)
                }
                if (ts.isEmpty()) say(s, cs, ev, "Nenhum inimigo ao alcance.")
                val dmgRoll = Dice.roll(rng, eff.dice)
                for (t in ts) {
                    val ed = content.enemy(t.defId)
                    val nat = rng.roll(20); val sv = nat + (ed.saves[eff.save] ?: 1)
                    val saved = sv >= dc
                    s.recordDice { DiceEvent(it, t.name, "resiste a ${a.nome}", listOf(nat), nat, sv, dc, saved, DiceKind.RESISTENCIA, byEnemy = true) }
                    val dmg = if (saved) (if (eff.halfOnSave) dmgRoll.total / 2 else 0) else dmgRoll.total
                    damageEnemy(t, dmg)
                    var line = "${t.name} — teste de ${eff.save.nome}: $sv contra CD $dc → ${if (saved) "resiste" else "falha"}; sofre $dmg de dano (${dmgRoll.describe()})."
                    if (!saved && eff.pushAway && t.active) { t.zone = Zone.LONGE; line += " O impacto empurra o alvo para longe." }
                    say(s, cs, ev, line + enemyStatus(t), commentary = when {
                        !t.active -> "${t.name} cai sob o efeito de ${a.nome}."
                        saved -> "${t.name} resiste a ${a.nome}."
                        else -> "${a.nome} atinge ${t.name} em cheio."
                    })
                }
            }
            is AbilityEffect.SaveCondition -> {
                for (t in enemies.take(eff.maxTargets)) {
                    val ed = content.enemy(t.defId)
                    val nat = rng.roll(20); val sv = nat + (ed.saves[eff.save] ?: 1)
                    val saved = sv >= dc
                    s.recordDice { DiceEvent(it, t.name, "resiste a ${a.nome}", listOf(nat), nat, sv, dc, saved, DiceKind.RESISTENCIA, byEnemy = true) }
                    if (!saved) t.add(eff.condition, eff.rounds)
                    say(s, cs, ev, "${t.name} — teste de ${eff.save.nome}: $sv contra CD $dc → ${if (saved) "resiste" else "fica ${eff.condition.nome}"}.")
                }
            }
            is AbilityEffect.Heal -> {
                val ts = when (a.alvo) { TargetType.ALL_ALLIES -> s.characters; TargetType.SELF -> listOf(c); else -> allies.take(1) }
                for (t in ts) {
                    var amount = Dice.roll(rng, eff.dice).total
                    if (eff.attr != null) amount += Calc.mod(c, eff.attr)
                    if (eff.plusLevel) amount += c.level
                    amount = amount.coerceAtLeast(1)
                    heal(t, amount)
                    say(s, cs, ev, "${t.name} recupera $amount PV (${t.hp}/${t.maxHp}).", commentary = "${t.name} recupera forças.")
                }
            }
            is AbilityEffect.GiveCondition -> {
                val ts = when (a.alvo) {
                    TargetType.SELF -> listOf(c)
                    TargetType.ALL_ALLIES -> (if (allies.isNotEmpty()) allies else s.characters).filter { !it.isDown }.take(eff.maxTargets)
                    else -> allies.take(eff.maxTargets)
                }
                for (t in ts) { t.add(eff.condition, eff.rounds); say(s, cs, ev, "${t.name} fica ${eff.condition.nome}: ${eff.condition.efeito}") }
            }
            is AbilityEffect.Calm -> {
                val t = allies.first()
                var amount = Dice.roll(rng, eff.dice).total
                if (eff.attr != null) amount += Calc.mod(c, eff.attr)
                g.changeLucidez(s, t, amount.coerceAtLeast(1), ev)
                say(s, cs, ev, "${t.name}: Lucidez ${t.lucidez}/${t.maxLucidez}.")
            }
            null -> {}
        }
    }

    // ------------------------------------------------------------------ encerramento
    /** Aplica o resultado do combate. Chamado quando os jogadores confirmam o fim do combate. */
    fun finish(s: CampaignState): List<GameEvent> {
        val cs = s.combat ?: throw RuleViolation("Não há combate.")
        val outcome = cs.outcome ?: throw RuleViolation("O combate ainda não terminou.")
        val enc = content.encounter(cs.encounterId)
        val ev = mutableListOf<GameEvent>()
        val returnScene = s.sceneId
        // limpeza pós-combate
        for (c in s.characters) {
            c.conditions.removeAll { it.rounds >= 0 || it.condition in COMBAT_ONLY }
            if (c.hp <= 0 || c.has(Condition.INCONSCIENTE)) {
                c.remove(Condition.INCONSCIENTE); c.hp = 1; c.add(Condition.EXAUSTO)
                ev += GameEvent.Info("${c.name} volta com 1 PV. A exaustão causa desvantagem em testes de perícia até o próximo descanso longo.")
            }
        }
        s.combat = null
        for (c in s.characters.filter { it.maxLucidez > 0 && it.lucidez <= 0 }) {
            g.changeLucidez(s, c, 1, ev)
            ev += GameEvent.Info("${c.name} volta a si, tremendo, com 1 de Lucidez.")
        }
        s.phase = Phase.CENA
        cs.outcomeApplied = true
        g.advanceClock(s, cs.round.coerceAtLeast(1))
        val out = enc.outcomes[outcome] ?: Outcome("O confronto termina.")
        ev += GameEvent.OutcomeFacts(enc.title + " — " + outcome.nome, outcome == CombatOutcome.VITORIA || outcome == CombatOutcome.NEGOCIACAO, out.textFor(s))
        if (outcome == CombatOutcome.VITORIA || outcome == CombatOutcome.NEGOCIACAO) {
            val xp = cs.enemies.sumOf { content.enemy(it.defId).xp }
            if ("xp:enc:${enc.id}" !in s.rewardLedger) {
                s.rewardLedger.add("xp:enc:${enc.id}")
                g.grantXp(s, xp, ev)
            }
        }
        g.applyOutcome(s, out, "enc:${enc.id}:${outcome.name}", ev)
        if (s.sceneId == returnScene && s.phase == Phase.CENA) ev += GameEvent.Info("De volta à cena: ${content.scene(returnScene).title}.")
        if (s.phase == Phase.CENA && s.autoRotate) g.rotateActive(s)
        return ev
    }

    companion object {
        val COMBAT_ONLY = setOf(Condition.CAIDO, Condition.ESCONDIDO, Condition.AJUDADO, Condition.ESQUIVANDO, Condition.PROTEGIDO,
            Condition.ESCUDO_ARCANO, Condition.ABENCOADO, Condition.ATORDOADO, Condition.ADORMECIDO, Condition.AMEDRONTADO, Condition.CONTIDO, Condition.ENVENENADO)
    }
}
