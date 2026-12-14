package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

/**
 * O registro de rolagens que a interface usa para animar o dado e tocar sons.
 * Ele é escrito pelo motor DEPOIS de decidir o resultado e precisa bater com o que o motor decidiu.
 */
class DiceFeedTest {
    private fun toTaverna(n: Int = 1, seed: Long = 3): GameSession {
        val s = TestKit.newSession(n, seed)
        s.choose("aceitar"); s.choose("ir_taverna")
        return s
    }

    @Test fun testeDeCenaRegistraOMesmoValorDoMotor() {
        val s = toTaverna(1)
        s.choose("observar_rosa")
        assertEquals(Phase.TESTE_PENDENTE, s.state.phase)
        val before = s.state.diceSeq
        s.roll(listOf(17, 4))
        val r = s.state.lastCheck!!
        val e = s.state.diceFeed.last()
        assertEquals(before + 1, e.seq)
        assertEquals(DiceKind.TESTE, e.kind)
        assertEquals(r.rolls, e.rolls)
        assertEquals(r.kept, e.kept)
        assertEquals(r.total, e.total)
        assertEquals(r.success, e.success)
        assertTrue(e.manual)
        assertFalse(e.byEnemy)
        // CD secreta continua secreta para a tela
        if (!r.dcRevealed) assertNull(e.target) else assertEquals(r.dc, e.target)
    }

    @Test fun ataqueCriticoEFalhaCriticaDoJogador() {
        val s = toTaverna(1)
        s.choose("briga")
        val cs = s.state.combat!!
        var crit: DiceEvent? = null
        var fumble: DiceEvent? = null
        var guard = 0
        while (s.state.combat?.outcome == null && guard++ < 60 && (crit == null || fumble == null)) {
            val c = s.engine.combat.currentCharacter(s.state)!!
            val t = cs.enemies.first { it.active }
            if (s.engine.combat.zoneOf(cs, c) != Zone.PERTO && !cs.moved) s.combatAct(CombatAction.Move(Zone.PERTO))
            val die = if (fumble == null) 1 else 20   // primeiro a falha (não derruba ninguém), depois o crítico
            val n = s.engine.combat.d20Needed(s.state.deepCopy(), CombatAction.Attack(t.uid))
            s.combatAct(CombatAction.Attack(t.uid), List(n) { die })
            val mine = s.state.diceFeed.filter { !it.byEnemy && it.kind == DiceKind.ATAQUE }
            if (die == 20) crit = mine.lastOrNull { it.kept == 20 } else fumble = mine.lastOrNull { it.kept == 1 }
            if (s.state.combat?.outcome != null) break
            if (s.state.combat?.outcome == null) s.combatAct(CombatAction.EndTurn)
        }
        assertNotNull(crit); assertNotNull(fumble)
        crit!!; fumble!!
        assertTrue(crit.critical && crit.success && (crit.damage ?: 0) > 0 && crit.manual)
        assertTrue(fumble.fumble && !fumble.success && fumble.damage == null)
        // o texto do diário diz a mesma coisa
        assertTrue(s.state.log.any { it.text.contains("CRÍTICO") })
        assertTrue(s.state.log.any { it.text.contains("falha crítica") })
    }

    @Test fun ataquesDosInimigosEntramComoDoInimigoEOFeedEhLimitado() {
        val s = toTaverna(1, seed = 11)
        s.choose("briga")
        var guard = 0
        while (s.state.combat?.outcome == null && guard++ < 40) {
            if (s.engine.combat.currentCharacter(s.state) == null) break
            s.combatAct(CombatAction.Dodge)
            if (s.state.combat?.outcome == null) s.combatAct(CombatAction.EndTurn)
        }
        val enemy = s.state.diceFeed.filter { it.byEnemy && it.kind == DiceKind.ATAQUE }
        assertTrue("inimigos atacaram", enemy.isNotEmpty())
        for (e in enemy) {
            if (e.success) assertNotNull(e.damage) else assertNull(e.damage)
            assertTrue(e.kept in 1..20)
        }
        assertTrue(s.state.diceFeed.size <= 16)
        val seqs = s.state.diceFeed.map { it.seq }
        assertEquals(seqs.sorted(), seqs)
        assertEquals(seqs.toSet().size, seqs.size)
    }

    @Test fun feedSobreviveAoSaveEAoBackup() {
        val s = toTaverna(1)
        s.choose("observar_rosa"); s.roll(listOf(12))
        val copy = s.state.deepCopy()
        assertEquals(s.state.diceFeed, copy.diceFeed)
        assertEquals(s.state.diceSeq, copy.diceSeq)
    }

    /** Mestre que anota quando foi chamado (para conferir a ordem dado → narração). */
    private class OrderMaster(val calls: MutableList<String>) : GameMaster by GuidedMaster() {
        override fun outcomeNarration(e: GameEngine, s: CampaignState, facts: GameEvent.OutcomeFacts, roll: CheckResult?, onPartial: ((String) -> Unit)?): Narration {
            calls += "mestre: resultado (dado ${s.diceFeed.lastOrNull()?.seq})"
            return GuidedMaster().outcomeNarration(e, s, facts, roll, onPartial)
        }
        override fun sceneNarration(e: GameEngine, s: CampaignState, onPartial: ((String) -> Unit)?): Narration {
            calls += "mestre: cena"
            return GuidedMaster().sceneNarration(e, s, onPartial)
        }
    }

    @Test fun oDadoEhDecididoEAvisadoAntesDoMestreNarrar() {
        val calls = mutableListOf<String>()
        val s = TestKit.newSession(1, 3, master = OrderMaster(calls))
        s.choose("aceitar"); s.choose("ir_taverna")
        s.choose("observar_rosa")
        assertEquals(Phase.TESTE_PENDENTE, s.state.phase)
        val before = s.state.diceSeq
        val logBefore = s.state.logSeq
        calls.clear()
        s.beforeNarration = {
            // o motor já decidiu: o dado está no registro e o resultado no diário, e o mestre ainda não escreveu nada
            val e = s.state.diceFeed.last()
            calls += "aviso (dado ${e.seq}, ${e.kept})"
            assertEquals(before + 1, e.seq)
            assertEquals(s.state.lastCheck!!.kept, e.kept)
            assertTrue(s.state.log.none { it.id > logBefore && it.kind == LogKind.NARRACAO })
        }
        s.roll(listOf(6))
        assertEquals("aviso (dado ${before + 1}, 6)", calls.first())
        assertEquals(1, calls.count { it.startsWith("aviso") })
        assertTrue("o mestre narrou depois do aviso: $calls", calls.size > 1 && calls.drop(1).all { it.startsWith("mestre") })
        assertTrue(calls.any { it == "mestre: resultado (dado ${before + 1})" })
    }

    @Test fun semNarracaoNaoHaAviso() {
        val s = toTaverna(1)
        s.choose("briga")
        var avisos = 0
        s.beforeNarration = { avisos++ }
        s.combatAct(CombatAction.Dodge)
        assertEquals(0, avisos)
    }
}
