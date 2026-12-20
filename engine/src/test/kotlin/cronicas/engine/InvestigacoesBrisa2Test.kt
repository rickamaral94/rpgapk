package cronicas.engine

import cronicas.engine.campaign.Brisa2Campaign
import org.junit.Assert.*
import org.junit.Test

/**
 * Investigações da Brisaleira II + relógio das duas noites (2.3.0).
 * Cada investigação muda algo depois; o relógio cobra preço sem travar.
 */
class InvestigacoesBrisa2Test {

    private fun sessao(seed: Long = 3): GameSession =
        TestKit.newSession(2, seed = seed, content = Brisa2Campaign.content)

    private fun GameSession.irPara(cena: String) { state.sceneId = cena }

    private fun GameSession.rolar(valor: Int) {
        if (state.pendingCheck != null) roll(List(engine.pendingD20Count(state)) { valor })
    }

    private fun GameSession.epilogo(): String {
        state.endingId = "fim2_carta"
        return engine.epilogue(state)
    }

    private fun GameSession.disponivel(id: String) =
        engine.choiceViews(state).any { it.choice.id == id && it.available }

    @Test fun relogioDasDuasNoitesAvancaUmaVezPorOrigemEAvisaMarcos() {
        val g = sessao(); val s = g.state
        assertEquals("Maré grande: faltam 6 vigílias", g.engine.pressureLabel(s))
        s.clues += "mergulhadores"
        g.irPara("b1_taverna"); g.choose("ir_mergulhadores")
        assertEquals(1, s.pressureOf("duas_noites"))
        g.irPara("b1_taverna"); g.choose("ir_mergulhadores")
        assertEquals(1, s.pressureOf("duas_noites"))
        val ev = mutableListOf<GameEvent>()
        g.engine.applyEffects(s, listOf(Effect.Pressure("duas_noites", 2)), "teste:marco3", ev)
        assertEquals(3, s.pressureOf("duas_noites"))
        assertTrue(s.flag("casco_reforcado") > 0)
        assertTrue(s.log.any { it.text.contains("reforçaram o casco") })
        g.engine.applyEffects(s, listOf(Effect.Pressure("duas_noites", 3)), "teste:marco6", ev)
        assertEquals(6, s.pressureOf("duas_noites"))
        assertTrue(s.flag("guarda_dobrada") > 0)
        assertTrue(s.flag("queima_preparada") > 0)
        assertEquals("Maré grande: chegou a hora", g.engine.pressureLabel(s))
    }

    @Test fun provaDosMergulhadoresAbreDesmascarar() {
        val g = sessao(); val s = g.state
        s.clues += "mergulhadores"
        g.irPara("b1_taverna"); g.choose("ir_mergulhadores")
        g.choose("examinar_conta"); g.rolar(20)
        assertTrue("mergulhadores_sem_seguranca" in s.clues)
        assertTrue(s.flag("prova_mergulhadores") > 0)
        g.irPara("b3_sino")
        assertTrue(g.disponivel("desmascarar"))
        assertTrue(g.epilogo().contains("corda de segurança"))
    }

    @Test fun mortosAtacaramAssustaAVila() {
        val g = sessao(); val s = g.state
        val antes = s.relation("vila")
        g.irPara("b1_mergulhadores"); g.choose("ouvir_mortos"); g.rolar(20)
        assertTrue("mortos_atacaram" in s.clues)
        assertTrue(s.flag("medo_do_casco") > 0)
        assertTrue(s.relation("vila") < antes)
        assertTrue(g.epilogo().contains("conto que as avós"))
    }

    @Test fun nomeDoMortoEhReconhecidoNoDisfarce() {
        val g = sessao(); val s = g.state
        g.irPara("b1_mergulhadores"); g.choose("assumir_nome")
        assertTrue(s.flag("nome_morto") > 0)
        assertTrue(s.flag("vaga_mergulhador") > 0)
        g.irPara("b2_garca"); g.choose("disfarce"); g.rolar(20)
        assertTrue(s.flag("disfarce") > 0)
        assertTrue(s.flag("reconhecido") > 0)
    }

    @Test fun engenhariaAbreTerceiraViaECobraACarta() {
        val g = sessao(); val s = g.state
        g.irPara("b2_sino_engenharia"); g.choose("seguir_corrente"); g.rolar(20)
        assertTrue("engenharia_sino" in s.clues)
        assertTrue(s.flag("corrente_lenta") > 0)
        g.irPara("b3_canto")
        assertTrue(g.disponivel("soltar_devagar"))
        g.choose("soltar_devagar"); g.rolar(20)
        assertEquals("b3_contrato", s.sceneId)
        assertTrue(s.flag("carta_perdida_mar") > 0)
        assertTrue(g.epilogo().contains("desceu com o casco"))
    }

    @Test fun sabotarCedoDobraAGuarda() {
        val g = sessao(); val s = g.state
        g.irPara("b2_sino_engenharia"); g.choose("sabotar_corrente")
        assertTrue(s.flag("sino_gritou") > 0)
        assertTrue(s.flag("guarda_dobrada") > 0)
    }

    @Test fun ossosDevolvidosFortalecemORecife() {
        val g = sessao(); val s = g.state
        val antes = s.relation("recife")
        g.irPara("b2_ossos"); g.choose("recolher_ossos"); g.rolar(20)
        assertTrue("ossos_estrela" in s.clues)
        g.choose("devolver_ossos")
        assertTrue(s.flag("ossos_devolvidos") > 0)
        assertTrue(s.flag("recife_canta") > 0)
        assertTrue(s.relation("recife") > antes)
        assertTrue(g.epilogo().contains("enterrados na Gruta"))
    }

    @Test fun ossosComoMoedaLibertamAinaERompemComRecife() {
        val g = sessao(); val s = g.state
        g.irPara("b2_ossos"); g.choose("recolher_ossos"); g.rolar(20)
        g.choose("guardar_moeda")
        assertTrue(s.flag("ossos_moeda") > 0)
        g.irPara("b2_porao")
        assertTrue(g.disponivel("trocar_ossos"))
        g.choose("trocar_ossos")
        assertTrue(s.flag("aina_livre") > 0)
        assertTrue(s.flag("recife_rompeu") > 0)
        assertTrue(g.epilogo().contains("não esqueceu a troca"))
    }

    @Test fun tomeComProvaForteTrazOOficial() {
        val g = sessao(); val s = g.state
        s.characters.first().inventory += ItemStack("livro_contas", 1)
        s.characters.first().inventory += ItemStack("carta_sal", 1)
        s.characters.first().gold += 50
        g.irPara("b2_carta_regia"); g.choose("mandar_tome")
        assertTrue(s.flag("tome_estrada") > 0)
        assertTrue(s.flag("copias_enviadas") > 0)
        assertTrue(s.flag("oficial_chega") > 0)
        g.irPara("b3_sino")
        assertTrue(g.disponivel("desmascarar"))
        assertTrue(g.epilogo().contains("rapaz que salvou"))
    }

    @Test fun tomeComProvaFracaNaoTrazOficial() {
        val g = sessao(); val s = g.state
        s.characters.first().inventory += ItemStack("livro_contas", 1)
        s.characters.first().gold += 50
        g.irPara("b2_carta_regia"); g.choose("mandar_tome")
        assertTrue(s.flag("tome_estrada") > 0)
        assertEquals(0, s.flag("oficial_chega"))
        assertTrue(g.epilogo().contains("seguro longe da onda"))
    }

    @Test fun salgadeirasEvacuamSemTeste() {
        val g = sessao(); val s = g.state
        g.irPara("b2_divida_sal"); g.choose("mapear_divida"); g.rolar(20)
        assertTrue("divida_sal" in s.clues)
        assertTrue(s.flag("mapa_divida") > 0)
        g.choose("convencer_salgadeiras"); g.rolar(20)
        assertTrue(s.flag("salgadeiras_aliadas") > 0)
        assertTrue(s.flag("evacuacao") > 0)
        assertTrue(g.epilogo().contains("comprar sal do Recife"))
    }

    @Test fun aceitarODinheiroExpoeOgrupoComoComprado() {
        val g = sessao(); val s = g.state
        s.flags["aceitou_otilia"] = 1
        s.characters.first().inventory += ItemStack("livro_contas", 1)
        g.irPara("b2_divida_sal"); g.choose("mapear_divida"); g.rolar(20)
        assertTrue(s.flag("grupo_comprado") > 0)
        g.irPara("b2_conselho")
        assertFalse(g.disponivel("verdade"))
        g.irPara("b2_divida_sal"); g.choose("expor_comprados")
        assertTrue(s.flag("nome_limpo") > 0)
        g.irPara("b2_conselho")
        assertTrue(g.disponivel("verdade"))
    }
}
