package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class GameplayTest {

    @Test fun alternarJogadorAtivoERodizio() {
        val s = TestKit.newSession(3)
        assertEquals(0, s.state.activeIndex)
        s.choose("observar") // teste pendente: não troca ainda
        assertEquals(Phase.TESTE_PENDENTE, s.state.phase)
        s.roll(listOf(15))
        assertEquals("depois da decisão, passa para o próximo jogador", 1, s.state.activeIndex)
        s.setActive(2)
        assertEquals("Teodora Lume", s.state.activeCharacter.name)
    }

    @Test fun dadoFisicoRegistradoComoManualEResultadoExplicado() {
        val s = TestKit.newSession(1)
        s.choose("observar")
        val pc = s.state.pendingCheck!!
        assertEquals(13, pc.dc); assertFalse(pc.dcRevealed)
        s.roll(listOf(12))
        val r = s.state.lastCheck!!
        assertTrue(r.manual)
        assertEquals(12, r.kept)
        assertEquals(r.kept + r.bonus, r.total)
        val entry = s.state.log.last { it.kind == LogKind.ROLAGEM }
        assertTrue(entry.manual)
        assertTrue(entry.text, entry.text.contains("dado físico"))
        assertTrue("CD oculta continua secreta no diário", entry.text.contains("CD secreta") && !entry.text.contains("CD 13"))
    }

    @Test fun dadoFisicoInvalidoRejeitadoSemAlterarEstado() {
        val s = TestKit.newSession(1)
        s.choose("observar")
        try { s.roll(listOf(21)); fail() } catch (e: RuleViolation) { }
        assertEquals(Phase.TESTE_PENDENTE, s.state.phase)
        assertNotNull(s.state.pendingCheck)
    }

    @Test fun cdFixadaAntesDaRolagemPersisteAoRecarregar() {
        val dir = TestKit.tempDir()
        val store = SaveStore(dir, TestKit.content)
        val s = TestKit.newSession(2, store = store)
        s.choose("observar")
        val before = s.state.pendingCheck!!
        // simula fechar e reabrir o app com o teste pendente
        val loaded = store.load(s.state.id)
        assertEquals(Phase.TESTE_PENDENTE, loaded.phase)
        assertEquals(before.id, loaded.pendingCheck!!.id)
        assertEquals(before.dc, loaded.pendingCheck!!.dc)
    }

    @Test fun recompensaNaoDuplicaAoRepetirOuRecarregar() {
        val dir = TestKit.tempDir()
        val store = SaveStore(dir, TestKit.content)
        val s = TestKit.newSession(1, store = store)
        s.choose("observar"); s.roll(listOf(20)) // sucesso: +10 XP
        val xp = s.state.characters[0].xp
        assertEquals(10, xp)
        // Reaplicar o MESMO resultado (ex.: resposta repetida) não pode conceder de novo
        val ev = mutableListOf<GameEvent>()
        val out = TestKit.content.scene("a1_chegada").choices.first { it.id == "observar" }.success
        s.engine.applyEffects(s.state, out.effects, "a1_chegada/observar/ok", ev)
        assertEquals(xp, s.state.characters[0].xp)
        // Recarregar o save e reaplicar também não
        val reloaded = store.load(s.state.id)
        s.engine.applyEffects(reloaded, out.effects, "a1_chegada/observar/ok", ev)
        assertEquals(xp, reloaded.characters[0].xp)
        // Pedir nova descrição ao mestre não muda nada no estado oficial
        val ledger = s.state.rewardLedger.toList()
        s.redescribeScene()
        assertEquals(ledger, s.state.rewardLedger)
        assertEquals(xp, s.state.characters[0].xp)
        // Bônus de criatividade: no máximo uma vez por cena
        assertTrue(s.engine.grantImprovBonus(s.state, ev))
        assertFalse(s.engine.grantImprovBonus(s.state, ev))
    }

    @Test fun opcaoUnicaSomeDepoisDeUsada() {
        val s = TestKit.newSession(1)
        s.choose("observar"); s.roll(listOf(2))
        assertTrue(s.engine.choiceViews(s.state).none { it.choice.id == "observar" })
        try { s.choose("observar"); fail() } catch (e: RuleViolation) { }
    }

    @Test fun acaoLivreGuiadaViraTesteComCdDefinidaAntes() {
        val s = TestKit.newSession(1)
        s.choose("aceitar")
        assertEquals("a1_vila", s.state.sceneId)
        val msg = s.freeAction("Quero escalar o muro do cemitério")
        assertNull(msg)
        assertEquals(Phase.TESTE_PENDENTE, s.state.phase)
        val pc = s.state.pendingCheck!!
        assertEquals(Skill.ATLETISMO, pc.skill)
        assertEquals(13, pc.dc)
        s.roll(listOf(20))
        assertEquals(Phase.CENA, s.state.phase)
    }

    @Test fun conversaComNpcRegistraPistaUmaVez() {
        val s = TestKit.newSession(1)
        s.choose("aceitar"); s.choose("ir_taverna")
        s.talkTopic("joca", "forasteiros")
        assertTrue("casacos_pardos" in s.state.clues)
        val n = s.state.clues.size
        s.talkTopic("joca", "forasteiros")
        assertEquals(n, s.state.clues.size)
        try { s.talkTopic("salua", "lenda"); fail() } catch (e: RuleViolation) { }
    }

    @Test fun mapaSoMostraOQueFoiDescoberto() {
        val s = TestKit.newSession(1)
        assertEquals(listOf("vila"), s.state.discovered)
        s.choose("aceitar")
        assertFalse("salinas" in s.state.discovered)
        assertTrue("docas" in s.state.discovered)
    }
}
