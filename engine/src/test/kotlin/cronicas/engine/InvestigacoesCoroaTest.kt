package cronicas.engine

import cronicas.engine.campaign.CoroaCampaign
import kotlinx.serialization.encodeToString
import org.junit.Assert.*
import org.junit.Test

/**
 * Investigações da Coroa de Brasa + relógio da lua nova (2.2.0).
 * Bifurcações determinísticas: cada investigação muda algo depois, o relógio
 * cobra preço sem travar a campanha e save antigo carrega sem o campo novo.
 */
class InvestigacoesCoroaTest {

    private fun sessao(seed: Long = 3): GameSession =
        TestKit.newSession(2, seed = seed, content = CoroaCampaign.content)

    private fun GameSession.irPara(cena: String) { state.sceneId = cena }

    private fun GameSession.rolar(valor: Int) {
        if (state.pendingCheck != null) roll(List(engine.pendingD20Count(state)) { valor })
    }

    private fun GameSession.epilogo(): String {
        state.endingId = "fim_sono"
        return engine.epilogue(state)
    }

    private fun GameSession.disponivel(id: String) =
        engine.choiceViews(state).any { it.choice.id == id && it.available }

    // ---------------------------------------------------------------- relógio
    @Test fun relogioDaLuaNovaAvancaUmaVezPorOrigemEAvisaMarcos() {
        val g = sessao(); val s = g.state
        assertEquals("Lua nova: faltam 6 noites", g.engine.pressureLabel(s))
        g.choose("berta"); g.rolar(20); g.choose("aceitar"); g.choose("ir_cemiterio")
        assertEquals(1, s.pressureOf("lua_nova"))
        assertEquals("Lua nova: faltam 5 noites", g.engine.pressureLabel(s))
        // Revisitar a mesma investigação não avança de novo (livro-razão).
        g.irPara("c1_praca"); g.choose("ir_cemiterio")
        assertEquals(1, s.pressureOf("lua_nova"))
        // Marcos do antagonista disparam e ficam gravados.
        val ev = mutableListOf<GameEvent>()
        g.engine.applyEffects(s, listOf(Effect.Pressure("lua_nova", 2)), "teste:marco3", ev)
        assertEquals(3, s.pressureOf("lua_nova"))
        assertTrue(s.flag("lua_corvos") > 0)
        assertTrue(s.log.any { it.text.contains("Corvos de olhos verdes") })
        g.engine.applyEffects(s, listOf(Effect.Pressure("lua_nova", 3)), "teste:marco6", ev)
        assertEquals(6, s.pressureOf("lua_nova"))
        assertTrue(s.flag("lua_velas_portao") > 0)
        assertTrue(s.flag("lua_ritual_pronto") > 0)
        assertEquals("Lua nova: chegou a hora", g.engine.pressureLabel(s))
        // Com o ritual já começado, pegar a coroa é a versão difícil.
        g.irPara("c3_salao")
        assertFalse(g.disponivel("roubar"))
        assertTrue(g.disponivel("roubar_tarde"))
    }

    @Test fun relogioEsgotadoNaoTravaACampanha() {
        val g = sessao(); val s = g.state
        g.choose("aceitar")
        val ev = mutableListOf<GameEvent>()
        g.engine.applyEffects(s, listOf(Effect.Pressure("lua_nova", 99)), "teste:excesso", ev)
        assertEquals("Lua nova: chegou a hora", g.engine.pressureLabel(s))
        assertTrue(g.disponivel("ir_moinho"))
        assertTrue(g.disponivel("ir_estrada"))
    }

    @Test fun saveAntigoSemRelogioCarregaNaCoroa() {
        val g = sessao(); val s = g.state
        g.choose("aceitar")
        val json = GameJson.encodeToString(CampaignState.serializer(), s)
        val antigo = json.replace(Regex(",?\"pressure\":\\{[^}]*\\}"), "")
        assertFalse(antigo.contains("\"pressure\""))
        val lido = GameJson.decodeFromString(CampaignState.serializer(), antigo)
        assertEquals(0, lido.pressureOf("lua_nova"))
        assertEquals(s.sceneId, lido.sceneId)
        assertEquals("coroa_de_brasa", lido.contentId)
    }

    // ---------------------------------------------------------------- bardo
    @Test fun bardoCantaDuasVersoesSemEntregarAVerdade() {
        val g = sessao(); val s = g.state
        g.choose("bardo"); g.rolar(20)
        assertTrue("lenda_duas_versoes" in s.clues)
        assertFalse("verdade_coroa" in s.clues)
        // Só a cripta (ou Aldemar) confirma qual versão é a verdadeira.
        g.irPara("c2_cripta"); g.choose("inscricao"); g.rolar(20)
        assertTrue("verdade_coroa" in s.clues)
    }

    // ---------------------------------------------------------------- 2.1 cemitério
    @Test fun exporAldeaoFechaFonteEnfraqueceAtaque() {
        val g = sessao(); val s = g.state
        g.choose("berta"); g.rolar(20); g.choose("aceitar"); g.choose("ir_cemiterio")
        g.choose("examinar_circulo"); g.rolar(20)
        assertTrue("circulo_cera_verde" in s.clues)
        g.choose("expor_aldeao"); g.rolar(20)
        assertTrue(s.flag("aldeao_exposto") > 0)
        assertTrue("mensageiro_m" in s.clues)
        g.irPara("c1_noite")
        assertTrue(g.disponivel("defender_fraco"))
        assertFalse(g.disponivel("defender"))
        assertFalse(g.disponivel("defender_forte"))
        assertTrue(g.epilogo().contains("cemitério velho"))
    }

    @Test fun seguirAldeaoRevelaMensageiro() {
        val g = sessao(); val s = g.state
        g.choose("berta"); g.rolar(20); g.choose("aceitar"); g.choose("ir_cemiterio")
        g.choose("examinar_circulo"); g.rolar(20)
        g.choose("seguir_aldeao"); g.rolar(20)
        assertTrue(s.flag("seguiu_mensageiro") > 0)
        assertTrue("mensageiro_m" in s.clues)
        // E abre a investigação do mensageiro no castelo.
        g.irPara("c2_castelo")
        assertTrue(g.disponivel("ir_mensageiro"))
    }

    @Test fun destruirCirculoFortaleceAtaqueEMudaRelacao() {
        val g = sessao(); val s = g.state
        g.choose("berta"); g.rolar(20); g.choose("aceitar"); g.choose("ir_cemiterio")
        val relAntes = s.relation("vila")
        g.choose("destruir_circulo")
        assertTrue(s.flag("circulo_destruido") > 0)
        assertEquals(relAntes + 1, s.relation("vila"))
        g.irPara("c1_noite")
        assertTrue(g.disponivel("defender_forte"))
        assertTrue(g.disponivel("barricada_forte"))
        assertFalse(g.disponivel("defender"))
    }

    // ---------------------------------------------------------------- 2.5 Elinor
    @Test fun elinorAntecipaNomeSemAldemarEHugoDefendeAVila() {
        val g = sessao(); val s = g.state
        s.flags["elinor_resgatada"] = 1
        g.irPara("c1_toca_salao"); g.choose("ir_elinor")
        assertEquals(1, s.pressureOf("lua_nova"))
        g.choose("ouvir_elinor"); g.rolar(20)
        assertTrue("elinor_testemunha" in s.clues)
        assertTrue("nome_morvan" in s.clues)
        g.choose("contar_hugo"); g.rolar(20)
        assertTrue(s.flag("hugo_defensor") > 0)
        // Hugo defensor dá vantagem na barricada da noite do ataque.
        g.irPara("c1_noite")
        val barricada = g.engine.scene(s).choices.first { it.id == "barricada" }
        assertTrue(barricada.check!!.advantageIf!!.eval(s))
    }

    @Test fun contarAHugoSemConvencerGeraVinganca() {
        val g = sessao(); val s = g.state
        s.flags["elinor_presa"] = 1
        g.irPara("c1_convocacao"); g.choose("ir_elinor")
        g.choose("ouvir_hugo"); g.rolar(20)
        assertTrue("nome_morvan" in s.clues)
        g.choose("contar_hugo"); g.rolar(1)
        assertTrue(s.flag("hugo_vinganca") > 0)
        assertEquals(0, s.flag("hugo_defensor"))
        assertTrue(g.epilogo().contains("forcado"))
    }

    // ---------------------------------------------------------------- 2.2 mensageiro
    @Test fun capturarMensageiroPrendeRodrigoSemCombateEDaVantagem() {
        val g = sessao(); val s = g.state
        s.flags["seguiu_mensageiro"] = 1
        g.irPara("c2_castelo"); g.choose("ir_mensageiro")
        assertEquals(1, s.pressureOf("lua_nova"))
        g.choose("capturar"); g.rolar(20)
        assertTrue(s.flag("mensageiro_capturado") > 0)
        assertTrue(s.flag("passagem_secreta") > 0)
        // Prova que prende Rodrigo sem precisar das cartas.
        g.irPara("c2_castelo")
        assertTrue(g.disponivel("expor"))
        g.choose("expor"); g.rolar(20)
        assertTrue(s.flag("rodrigo_preso") > 0)
        // E vantagem para pegar a coroa no salão.
        g.irPara("c3_salao")
        val roubar = g.engine.scene(s).choices.first { it.id == "roubar" }
        assertTrue(roubar.check!!.advantageIf!!.eval(s))
    }

    @Test fun cartaFalsaAtrasaRitualMasBlefeCaiComRodrigoLivre() {
        // Rodrigo preso: o blefe segura e o ritual atrasa.
        val g = sessao(); val s = g.state
        s.flags["seguiu_mensageiro"] = 1; s.flags["rodrigo_preso"] = 1
        g.irPara("c2_castelo"); g.choose("ir_mensageiro")
        g.choose("carta_falsa"); g.rolar(20)
        assertTrue(s.flag("carta_falsa") > 0)
        g.irPara("c2_conselho"); g.choose("partir")
        assertTrue(s.flag("ritual_atrasado") > 0)
        assertEquals(0, s.flag("blefe_descoberto"))
        // Rodrigo livre: ele desmente a carta e Morvan fica em alerta.
        val g2 = sessao(4); val s2 = g2.state
        s2.flags["seguiu_mensageiro"] = 1
        g2.irPara("c2_castelo"); g2.choose("ir_mensageiro")
        g2.choose("carta_falsa"); g2.rolar(20)
        g2.irPara("c2_conselho"); g2.choose("partir")
        assertTrue(s2.flag("blefe_descoberto") > 0)
        assertTrue(s2.flag("morvan_alerta") > 0)
        assertEquals(0, s2.flag("ritual_atrasado"))
    }

    @Test fun matarMensageiroFechaFonteECustaRelacao() {
        val g = sessao(); val s = g.state
        s.flags["seguiu_mensageiro"] = 1
        g.irPara("c2_castelo"); g.choose("ir_mensageiro")
        val relAntes = s.relation("castelo")
        g.choose("matar")
        assertTrue(s.flag("mensageiro_morto") > 0)
        assertEquals(relAntes - 1, s.relation("castelo"))
        assertTrue(g.epilogo().contains("mensageiro"))
    }

    // ---------------------------------------------------------------- 2.3 guarda do sul
    @Test fun provarOrdemFalsaTrazGuardaMesmoSemPrenderRodrigo() {
        val g = sessao(); val s = g.state
        s.flags["desconfia_rodrigo"] = 2
        g.irPara("c2_castelo"); g.choose("ir_guarda_sul")
        assertEquals(1, s.pressureOf("lua_nova"))
        g.choose("buscar_ordem"); g.rolar(20)
        assertTrue("ordem_falsa_sul" in s.clues)
        g.choose("falar_soldados"); g.rolar(20)
        assertTrue(s.flag("guarda_sul_voltou") > 0)
        assertTrue(s.flag("sul_desprotegido") > 0)
        assertEquals(0, s.flag("rodrigo_preso"))
        // A guarda marcha mesmo com Rodrigo livre, e segura o ossário no Ato III.
        g.irPara("c2_castelo")
        assertTrue(g.disponivel("guarda"))
        g.choose("guarda")
        assertTrue(s.flag("castelo_aliado") > 0)
        g.irPara("c3_ossario")
        assertTrue(g.disponivel("guarda_segura"))
        assertTrue(g.epilogo().contains("saqueadores"))
    }

    // ---------------------------------------------------------------- 2.4 promessa
    @Test fun ratificarPromessaFirmaOrcsECustaVila() {
        val g = sessao(); val s = g.state
        s.flags["orcs_aliados"] = 1; s.clues += "promessa_encosta"
        g.irPara("c2_castelo"); g.choose("ir_promessa")
        assertEquals(1, s.pressureOf("lua_nova"))
        val relCastelo = s.relation("castelo"); val relVila = s.relation("vila")
        g.choose("ratificar")
        assertTrue(s.flag("promessa_ratificada") > 0)
        assertTrue(s.flag("orcs_aliados") > 0)
        assertEquals(relCastelo + 1, s.relation("castelo"))
        assertEquals(relVila - 1, s.relation("vila"))
    }

    @Test fun esconderPromessaViraConflitoNoEpilogo() {
        val g = sessao(); val s = g.state
        s.flags["orcs_aliados"] = 1
        g.irPara("c2_conselho"); g.choose("partir")
        // Não levar a promessa a Isolda é escondê-la por omissão.
        assertTrue(s.flag("promessa_escondida") > 0)
        assertTrue(g.epilogo().contains("promessa feita aos orcs"))
    }

    @Test fun recusarPromessaPerdeOrcsMasUgraIndicaPortaoVelho() {
        val g = sessao(); val s = g.state
        s.flags["orcs_aliados"] = 1; s.clues += "promessa_encosta"
        g.irPara("c2_castelo"); g.choose("ir_promessa")
        g.choose("recusar")
        assertTrue(s.flag("promessa_recusada") > 0)
        assertEquals(0, s.flag("orcs_aliados"))
        assertTrue(s.flag("portao_velho_indicado") > 0)
        assertTrue("ponte" in s.discovered)
        // Sem orcs, o assalto ao portão fecha; a charada do troll ganha vantagem.
        g.irPara("c3_sope")
        assertFalse(g.disponivel("assalto"))
        g.irPara("c3_ponte")
        val charada = g.engine.scene(s).choices.first { it.id == "charada" }
        assertTrue(charada.check!!.advantageIf!!.eval(s))
    }

    // ---------------------------------------------------------------- estrutural
    @Test fun acusarSemProvaCustaRelacaoEPodeFecharACripta() {
        val g = sessao(); val s = g.state
        s.clues += "barao_envenenado"
        s.activeCharacter.inventory.add(ItemStack("chave_cripta"))
        g.irPara("c2_castelo")
        val relAntes = s.relation("castelo")
        g.choose("acusar"); g.rolar(1)
        assertTrue(s.flag("acusacao_sem_prova") > 0)
        assertTrue(s.flag("cripta_fechada") > 0)
        assertEquals(relAntes - 2, s.relation("castelo"))
        assertEquals(0, s.flag("rodrigo_preso"))
        // Cripta selada: só entra pela passagem secreta descoberta no mensageiro.
        assertFalse(g.disponivel("ir_cripta"))
        assertFalse(g.disponivel("ir_passagem"))
        assertTrue(g.disponivel("ir_mensageiro"))
        g.choose("ir_mensageiro"); g.choose("seguir_passagem"); g.rolar(20)
        assertEquals("c2_cripta", s.sceneId)
        assertTrue(s.flag("passagem_secreta") > 0)
    }

    @Test fun acusarSemProvaComSucessoFazRodrigoFugirPelaPassagem() {
        val g = sessao(); val s = g.state
        s.clues += "barao_envenenado"
        g.irPara("c2_castelo")
        g.choose("acusar"); g.rolar(20)
        assertTrue(s.flag("rodrigo_fugiu") > 0)
        assertTrue(s.flag("passagem_secreta") > 0)
        assertEquals(0, s.flag("cripta_fechada"))
    }

    @Test fun identidadeDoAliadoImportaNoAtoIII() {
        val g = sessao(); val s = g.state
        // Guarda segura o ossário; orcs assaltam o portão; goblins abrem túneis.
        s.flags["castelo_aliado"] = 1
        g.irPara("c3_ossario")
        assertTrue(g.disponivel("guarda_segura"))
        g.choose("guarda_segura")
        assertEquals("c3_salao", s.sceneId)
        val g2 = sessao(5); val s2 = g2.state
        s2.flags["orcs_aliados"] = 1; s2.flags["pacto_goblin"] = 1
        g2.irPara("c3_sope")
        assertTrue(g2.disponivel("assalto"))
        assertTrue(g2.disponivel("minas"))
        // Aldemar duela com o aprendiz no salão.
        s2.flags["aldemar_aliado"] = 1; s2.clues += "plano_morvan"
        g2.irPara("c3_salao")
        assertTrue(g2.disponivel("aldemar"))
    }

    @Test fun pistasNovasTemTermoSecreto() {
        val termos = CoroaCampaign.content.secretTerms
        for (pista in listOf("circulo_cera_verde", "mensageiro_m", "ordem_falsa_sul",
            "promessa_encosta", "elinor_testemunha", "lenda_duas_versoes")) {
            assertTrue("$pista sem termo secreto", termos[pista]?.isNotEmpty() == true)
            CoroaCampaign.content.clue(pista)
        }
        assertEquals("lua_nova", CoroaCampaign.content.pressureClocks.single().id)
    }
}
