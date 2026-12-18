package cronicas.engine

import cronicas.engine.campaign.FarolCampaign
import kotlinx.serialization.encodeToString
import org.junit.Assert.*
import org.junit.Test

/**
 * Investigações da Brisaleira I + relógio de pressão (2.1.0).
 * Bifurcações determinísticas: cada investigação muda algo depois, o relógio
 * cobra preço sem travar a campanha e save antigo carrega sem o campo novo.
 */
class InvestigacoesTest {

    private fun sessao(seed: Long = 3): GameSession = TestKit.newSession(2, seed = seed)

    private fun GameSession.irPara(cena: String) { state.sceneId = cena }

    private fun GameSession.rolar(valor: Int) {
        if (state.pendingCheck != null) roll(List(engine.pendingD20Count(state)) { valor })
    }

    // ---------------------------------------------------------------- relógio
    @Test fun relogioAvancaUmaVezPorOrigemEAvisaMarcos() {
        val g = sessao(); val s = g.state
        assertEquals("Maré grande: faltam 6 marés", g.engine.pressureLabel(s))
        g.choose("aceitar"); g.choose("ir_docas")
        s.clues += "selo_docas"
        g.choose("ir_estivador")
        assertEquals(1, s.pressureOf("mare_grande"))
        assertEquals("Maré grande: faltam 5 marés", g.engine.pressureLabel(s))
        // Revisitar a mesma investigação não avança de novo (livro-razão).
        g.irPara("a1_docas"); g.choose("ir_estivador")
        assertEquals(1, s.pressureOf("mare_grande"))
        // Marcos do antagonista disparam e ficam gravados.
        val ev = mutableListOf<GameEvent>()
        g.engine.applyEffects(s, listOf(Effect.Pressure("mare_grande", 2)), "teste:marco3", ev)
        assertEquals(3, s.pressureOf("mare_grande"))
        assertTrue(s.flag("mare_ronda") > 0)
        assertTrue(s.log.any { it.text.contains("dobrou a ronda") })
        g.engine.applyEffects(s, listOf(Effect.Pressure("mare_grande", 3)), "teste:marco6", ev)
        assertEquals(6, s.pressureOf("mare_grande"))
        assertTrue(s.flag("mare_cofre") > 0)
        assertTrue(s.flag("mare_quina_primeiro") > 0)
        assertEquals("Maré grande: chegou a hora", g.engine.pressureLabel(s))
    }

    @Test fun relogioEsgotadoNaoTravaACampanha() {
        val g = sessao(); val s = g.state
        g.choose("aceitar")
        val ev = mutableListOf<GameEvent>()
        g.engine.applyEffects(s, listOf(Effect.Pressure("mare_grande", 99)), "teste:excesso", ev)
        // Passar do total não cria dívida nem fecha as escolhas do hub.
        assertEquals("Maré grande: chegou a hora", g.engine.pressureLabel(s))
        val views = g.engine.choiceViews(s).filter { it.available }
        assertTrue(views.any { it.choice.id == "ir_passadico" })
        assertTrue(views.any { it.choice.id == "ir_docas" })
    }

    @Test fun saveAntigoSemRelogioCarrega() {
        val g = sessao(); val s = g.state
        g.choose("aceitar")
        val json = GameJson.encodeToString(CampaignState.serializer(), s)
        // Simula save da 2.0.11: sem o campo pressure.
        val antigo = json.replace(Regex(",?\"pressure\":\\{[^}]*\\}"), "")
        assertFalse(antigo.contains("\"pressure\""))
        val lido = GameJson.decodeFromString(CampaignState.serializer(), antigo)
        assertEquals(0, lido.pressureOf("mare_grande"))
        assertEquals(s.sceneId, lido.sceneId)
        assertEquals(s.characters.size, lido.characters.size)
    }

    // ---------------------------------------------------------------- 1.1 Gaivota
    @Test fun pagarEstivadorRevelaIscaEFechaVendaLimpa() {
        val g = sessao(); val s = g.state
        g.choose("aceitar"); g.choose("ir_docas")
        s.clues += "selo_docas"; s.characters.forEach { it.gold = 20 }
        g.choose("ir_estivador"); g.choose("pagar_estivador")
        assertTrue("isca_do_consorcio" in s.clues)
        assertTrue(s.flag("nilo_nome") > 0)
        // Confrontar Quina com a prova expõe o crime e fecha o acordo limpo.
        g.irPara("a2_salinas"); g.choose("ouvir_quina"); g.choose("confrontar_isca"); g.rolar(20)
        assertTrue(s.flag("quina_exposto") > 0)
        assertFalse(g.engine.choiceViews(s).any { it.choice.id == "aceitar_acordo" && it.available })
        // Vender continua possível, mas como suborno: metade do preço e rancor.
        g.irPara("a3_decisao")
        s.activeCharacter.inventory.add(ItemStack("pedra_aurora"))
        s.relations["consorcio"] = 1
        val antes = s.characters.sumOf { it.gold }
        g.choose("vender")
        assertEquals("fim_vendida", s.endingId)
        assertEquals(antes + 75, s.characters.sumOf { it.gold })
        assertTrue(s.flag("venda_suborno") > 0)
        assertTrue(s.relation("vila") < 0)
    }

    @Test fun ameacarEstivadorAvisaQuinaEMudaRosa() {
        val g = sessao(); val s = g.state
        g.choose("aceitar"); g.choose("ir_docas")
        s.clues += "selo_docas"
        g.choose("ir_estivador"); g.choose("ameacar_estivador")
        assertTrue(s.flag("estivador_ameacado") > 0)
        assertTrue(s.flag("quina_alerta") > 0)
        assertTrue(s.flag("rosa_desconfia_quina") > 0)
        assertFalse("isca_do_consorcio" in s.clues)
        // Rosa fica mais fácil de convencer: vantagem registrada na escolha.
        g.irPara("a2_salinas")
        s.clues += "insignia_rosa"
        val convencer = g.engine.scene(s).choices.first { it.id == "convencer_rosa" }
        assertTrue(convencer.check!!.advantageIf!!.eval(s))
    }

    @Test fun ignorarGaivotaFechaVantagemDeNilo() {
        val g = sessao(); val s = g.state
        g.choose("aceitar"); g.choose("ir_docas")
        s.clues += "selo_docas"
        g.irPara("a1_conselho"); g.choose("fim_ato1")
        assertTrue(s.flag("nilo_fecha") > 0)
        assertEquals(1, s.pressureOf("mare_grande")) // só a espinha avançou
        g.irPara("a2_noite_bruma")
        s.clues += "cancao_ilda"
        val cantar = g.engine.scene(s).choices.first { it.id == "cantar" }
        assertFalse(cantar.check!!.advantageIf!!.eval(s))
    }

    // ---------------------------------------------------------------- 1.2 dívida
    @Test fun cobrancaDuplaExpoeFraudeEDivideConselho() {
        val g = sessao(); val s = g.state
        g.choose("aceitar"); g.choose("ir_livros")
        assertEquals(1, s.pressureOf("mare_grande"))
        g.choose("conferir_livros"); g.rolar(20)
        assertTrue("cobranca_dupla" in s.clues)
        g.choose("expor_fraude")
        assertTrue(s.flag("contrato_fraude") > 0)
        assertTrue(s.flag("acordo_anulado") > 0)
        assertTrue(s.flag("conselho_dividido") > 0)
        // Revelar a verdade com o conselho dividido não rende relação com a vila.
        g.irPara("a2_benedita"); s.clues += "lanternas_falsas"
        val relAntes = s.relation("vila")
        g.choose("revelar"); g.rolar(20)
        assertTrue(s.flag("verdade_revelada") > 0)
        assertEquals(relAntes, s.relation("vila"))
    }

    @Test fun protegerBeneditaMantemVilaUnidaMasDeixaGancho() {
        val g = sessao(); val s = g.state
        g.choose("aceitar"); g.choose("ir_livros")
        g.choose("perguntar_pescadores"); g.rolar(20)
        assertTrue("cobranca_dupla" in s.clues)
        g.choose("proteger_benedita")
        assertTrue(s.flag("divida_silencio") > 0)
        assertTrue(s.flag("consorcio_gancho_legal") > 0)
        assertTrue(s.relation("vila") > 0)
        assertEquals(0, s.flag("conselho_dividido"))
    }

    // ---------------------------------------------------------------- 1.3 noite
    @Test fun provarOrdemDeRosaRecrutaSemTesteECobraEmboscada() {
        val g = sessao(); val s = g.state
        g.choose("aceitar"); g.choose("ir_casa"); g.choose("ir_noite")
        g.choose("ouvir_tome_noite"); g.rolar(20)
        assertTrue("ordem_rosa" in s.clues)
        g.irPara("a1_taverna"); g.choose("mostrar_prova_rosa")
        assertNull(s.pendingCheck) // sem persuasão: a prova fala
        assertTrue(s.flag("rosa_aliada") > 0)
        assertTrue(s.flag("mercenario_ressentido") > 0)
        // O ressentido embosca na descida pelo alçapão.
        g.irPara("a3_descida")
        s.activeCharacter.inventory.add(ItemStack("chave_farol"))
        val ids = g.engine.choiceViews(s).filter { it.available }.map { it.choice.id }
        assertTrue("alcapao_emboscada" in ids)
        assertFalse("alcapao" in ids)
    }

    @Test fun acusarRosaSemProvaFechaRecrutamentoAteFavor() {
        val g = sessao(); val s = g.state
        g.choose("aceitar"); g.choose("ir_taverna")
        s.clues += "insignia_rosa"
        g.choose("acusar_rosa")
        assertTrue(s.flag("rosa_fechada") > 0)
        assertTrue(s.flag("tome_desconfia") > 0)
        g.irPara("a2_salinas")
        assertFalse(g.engine.choiceViews(s).any { it.choice.id == "convencer_rosa" && it.available })
        s.characters.forEach { it.gold = 30 }
        g.choose("favor_rosa")
        assertTrue(s.flag("rosa_favor") > 0)
        assertTrue(g.engine.choiceViews(s).any { it.choice.id == "convencer_rosa" && it.available })
    }

    // ---------------------------------------------------------------- 1.4 nomes
    @Test fun nomesAcalmamBrumaSemTesteEDispensamIntuicao() {
        val g = sessao(); val s = g.state
        g.choose("aceitar")
        g.irPara("a2_arquivo"); s.clues += "estrela_ondral"
        g.choose("ir_nomes")
        assertEquals(1, s.pressureOf("mare_grande"))
        g.choose("nome_capitao"); g.rolar(20)
        s.relations["recife"] = 2
        g.choose("nome_cantora")
        g.choose("nome_crianca"); g.rolar(20)
        assertTrue("nomes_afogados" in s.clues)
        // Na Bruma, chamar pelo nome dispensa teste.
        g.irPara("a2_noite_bruma"); g.choose("chamar_nomes")
        assertNull(s.pendingCheck)
        assertEquals("a2_revelacao", s.sceneId)
        assertTrue("local_pedra" in s.clues)
        // No final, libertar com nomes dispensa Intuição (mas demora uma maré).
        g.irPara("a3_decisao")
        s.activeCharacter.inventory.add(ItemStack("pedra_aurora"))
        s.flags["canto_passagem"] = 1
        val antes = s.pressureOf("mare_grande")
        g.choose("libertar_nomes")
        assertNull(s.pendingCheck)
        assertEquals("fim_passagem", s.endingId)
        assertEquals(antes + 1, s.pressureOf("mare_grande"))
    }

    // ---------------------------------------------------------------- estrutural
    @Test fun pactoCustaMemorialAssinaturaESalinas() {
        val g = sessao(); val s = g.state
        g.irPara("a3_decisao")
        s.activeCharacter.inventory.add(ItemStack("pedra_aurora"))
        s.flags["verdade_revelada"] = 1; s.flags["canto_passagem"] = 1
        s.relations["recife"] = 2; s.clues += "nomes_afogados"
        val relVila = s.relation("vila")
        g.choose("pacto"); g.rolar(20)
        assertEquals("fim_pacto", s.endingId)
        assertTrue(s.flag("pacto_assinado_publico") > 0)
        assertTrue(s.flag("pacto_memorial") > 0)
        assertTrue(s.flag("pacto_salinas") > 0)
        assertEquals(relVila - 1, s.relation("vila")) // memorial fere famílias fundadoras
        assertTrue(g.engine.epilogue(s).contains("Salim"))
    }

    @Test fun quemGuardouSegredoSoConseguePactoFragil() {
        val g = sessao(); val s = g.state
        g.irPara("a3_decisao")
        s.activeCharacter.inventory.add(ItemStack("pedra_aurora"))
        s.flags["segredo_guardado"] = 1; s.flags["canto_passagem"] = 1
        s.relations["recife"] = 2
        assertFalse(g.engine.choiceViews(s).any { it.choice.id == "pacto" && it.available })
        g.choose("pacto_fragil"); g.rolar(20)
        assertEquals("fim_pacto", s.endingId)
        assertTrue(s.flag("pacto_fragil") > 0)
        assertTrue(g.engine.epilogue(s).contains("frágil"))
    }

    @Test fun semIldaCantoOuNomesDesceGuiadoPelaBruma() {
        val g = sessao(); val s = g.state
        g.irPara("a2_revelacao")
        g.choose("fim_ato2")
        assertEquals("a3_descida", s.sceneId)
        assertTrue(s.flag("guiado_bruma") > 0)
        assertTrue(s.flag("quina_primeiro") > 0)
        assertFalse("local_pedra" in s.clues)
        // O custo aparece mesmo depois do descanso longo e da subida de nível: ninguém chega inteiro.
        assertTrue(s.characters.all { it.hp < it.maxHp })
        // Com preparo, o local é conhecido e não há custo.
        val g2 = sessao(4); val s2 = g2.state
        s2.clues += "cancao_ilda"
        g2.irPara("a2_revelacao"); g2.choose("fim_ato2")
        assertTrue("local_pedra" in s2.clues)
        assertEquals(0, s2.flag("guiado_bruma"))
    }

    @Test fun pistasNovasTemTermoSecreto() {
        val termos = FarolCampaign.content.secretTerms
        for (pista in listOf("isca_do_consorcio", "cobranca_dupla", "ordem_rosa", "nomes_afogados")) {
            assertTrue("$pista sem termo secreto", termos[pista]?.isNotEmpty() == true)
            FarolCampaign.content.clue(pista)
        }
    }
}
