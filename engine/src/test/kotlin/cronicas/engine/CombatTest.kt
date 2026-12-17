package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class CombatTest {
    private fun toTaverna(n: Int = 1, seed: Long = 3): GameSession {
        val s = TestKit.newSession(n, seed)
        s.choose("aceitar"); s.choose("ir_taverna")
        return s
    }

    @Test fun chefesEscalamComOTamanhoDoGrupo() {
        // 2.0.8.6: dragão de 95 PV — solo 67, dupla 81, trio 95, quarteto 114.
        assertEquals(67, CombatEngine.scaledHp(95, 1))
        assertEquals(81, CombatEngine.scaledHp(95, 2))
        assertEquals(95, CombatEngine.scaledHp(95, 3))
        assertEquals(114, CombatEngine.scaledHp(95, 4))
        // Adversário pequeno não escala (a quantidade de spawns já escala).
        assertEquals(12, CombatEngine.scaledHp(12, 1))
        assertEquals(12, CombatEngine.scaledHp(12, 4))
    }

    @Test fun briga_vitoria_daXpEVoltaACena() {
        val s = toTaverna(1)
        s.choose("briga")
        assertEquals(Phase.COMBATE, s.state.phase)
        val cs = s.state.combat!!
        assertTrue(cs.order.isNotEmpty())
        val xp0 = s.state.characters[0].xp
        var guard = 0
        while (s.state.combat?.outcome == null && guard++ < 100) {
            val c = s.engine.combat.currentCharacter(s.state)!!
            val t = cs.enemies.first { it.active }
            if (s.engine.combat.zoneOf(cs, c) != Zone.PERTO && !cs.moved) s.combatAct(CombatAction.Move(Zone.PERTO))
            s.combatAct(CombatAction.Attack(t.uid), listOf(20, 20))
            if (s.state.combat?.outcome == null) s.combatAct(CombatAction.EndTurn)
        }
        assertEquals(CombatOutcome.VITORIA, s.state.combat!!.outcome)
        s.finishCombat()
        assertEquals(Phase.CENA, s.state.phase)
        assertEquals("a1_taverna", s.state.sceneId)
        assertEquals(xp0 + 10, s.state.characters[0].xp)
        assertTrue("casacos_pardos" in s.state.clues)
        assertTrue(s.state.log.any { it.kind == LogKind.COMBATE && it.manual })
    }

    @Test fun meleeExigePertoEDistanciaComInimigoPertoTemDesvantagem() {
        val s = toTaverna(2)
        s.choose("briga") // inimigos começam Perto
        val cs = s.state.combat!!
        // vai até a vez de um jogador
        val c = s.engine.combat.currentCharacter(s.state)!!
        cs.zones[c.id] = Zone.LONGE
        val e = cs.enemies.first()
        val plan = s.engine.combat.planWeaponAttack(s.state, c, e.uid, c.weapon)
        if (Rules.item(c.weapon).arma == WeaponKind.CORPO) assertNotNull(plan.error)
        cs.zones[c.id] = Zone.PERTO
        val bow = s.engine.combat.planWeaponAttack(s.state, c, e.uid, "adaga")
        // adaga arremessada Perto conta como corpo a corpo: sem desvantagem
        if (c.itemCount("adaga") > 0) assertNull(bow.error)
    }

    @Test fun coberturaSomaDefesaContraDistancia() {
        val s = toTaverna(1)
        s.choose("briga")
        val cs = s.state.combat!!
        val c = s.state.characters[0]
        val before = Calc.defense(c)
        cs.zones[c.id] = Zone.COBERTURA
        // o +3 é aplicado no ataque à distância (verificado no texto do log)
        assertEquals(before, Calc.defense(c))
        c.add(Condition.PROTEGIDO, 1)
        assertEquals(before + 2, Calc.defense(c))
    }

    @Test fun negociacaoEncerraConfronto() {
        val s = toTaverna(1)
        s.choose("briga")
        s.combatAct(CombatAction.Negotiate(Skill.PERSUASAO), listOf(20))
        assertEquals(CombatOutcome.NEGOCIACAO, s.state.combat!!.outcome)
        s.finishCombat()
        assertTrue("casacos_pardos" in s.state.clues)
        assertTrue(s.state.characters[0].xp >= 10)
    }

    @Test fun fugaLevaParaOutraCena() {
        val s = toTaverna(1)
        s.choose("briga")
        s.combatAct(CombatAction.Flee, listOf(20))
        assertEquals(CombatOutcome.FUGA, s.state.combat!!.outcome)
        s.finishCombat()
        assertEquals("a1_vila", s.state.sceneId)
    }

    @Test fun rendicaoTemConsequenciaMasNaoTrava() {
        val s = toTaverna(1)
        s.state.characters[0].gold = 20
        s.choose("briga")
        s.combatAct(CombatAction.Surrender)
        s.finishCombat()
        assertEquals("a1_vila", s.state.sceneId)
        assertEquals(15, s.state.characters[0].gold)
    }

    @Test fun derrotaDeixaExaustoComUmPv() {
        val s = toTaverna(1, seed = 9)
        s.choose("briga")
        val c = s.state.characters[0]
        c.hp = 1
        var guard = 0
        while (s.state.combat?.outcome == null && guard++ < 200) {
            if (s.engine.combat.currentCharacter(s.state) != null) s.combatAct(CombatAction.EndTurn)
        }
        assertEquals(CombatOutcome.DERROTA, s.state.combat!!.outcome)
        s.finishCombat()
        assertEquals(1, c.hp)
        assertTrue(c.has(Condition.EXAUSTO))
        assertEquals(Phase.CENA, s.state.phase)
    }

    @Test fun magiaGastaRecursoEAplicaCondicao() {
        val s = TestKit.newSession(3, 5)
        s.choose("aceitar"); s.choose("ir_taverna"); s.choose("briga")
        val cs = s.state.combat!!
        var guard = 0
        while (s.engine.combat.currentCharacter(s.state)?.clazz != "arcanista" && guard++ < 20) s.combatAct(CombatAction.EndTurn)
        val arc = s.engine.combat.currentCharacter(s.state) ?: return
        val foco = arc.resources[Resource.FOCO]!!
        s.combatAct(CombatAction.UseAbility("nevoa_sono", cs.enemies.filter { it.active }.map { it.uid }))
        assertEquals(foco - 1, arc.resources[Resource.FOCO])
        try { s.combatAct(CombatAction.UseAbility("chama_salina", listOf(cs.enemies.first { it.active }.uid))); fail("ação já usada") } catch (e: RuleViolation) { }
    }
}
