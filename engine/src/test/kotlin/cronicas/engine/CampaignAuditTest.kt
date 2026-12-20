package cronicas.engine

import cronicas.engine.campaign.*
import org.junit.Assert.*
import org.junit.Test

class CampaignAuditTest {
    @Test fun paidChoicesCheckPartyBalanceBeforeActing() {
        val cases = listOf(
            Triple(FarolCampaign.content, "a1_taverna", "boatos"),
            Triple(Brisa2Campaign.content, "b1_taverna", "rodada"),
            Triple(Brisa2Campaign.content, "b2_carta_regia", "mandar_cavaleiro"),
            Triple(TerrorCampaign.content, "c1_cais", "pagar"),
            Triple(CoroaCampaign.content, "c3_ponte", "pagar")
        )
        for ((c,scene,id) in cases) {
            val g = TestKit.newSession(content = c)
            val s = g.state
            s.sceneId = scene
            if (scene == "b2_carta_regia") s.activeCharacter.inventory.add(ItemStack("livro_contas"))
            s.characters.forEach { it.gold = 0 }
            val time = s.storyTime
            val view = g.engine.choiceViews(s).first { it.choice.id == id }
            assertTrue(view.lockedReason.orEmpty().contains("Saldo insuficiente"))
            assertTrue(runCatching { g.choose(id) }.exceptionOrNull() is RuleViolation)
            assertEquals(time,s.storyTime)
            assertNull(s.pendingCheck)
            s.characters.last().gold = view.choice.requiredFunds()
            g.choose(id)
            if (s.pendingCheck != null) g.roll(List(g.engine.pendingD20Count(s)) { 1 })
            assertEquals(scene,0,s.characters.sumOf { it.gold })
        }
    }

    @Test fun quinaPaysOnlyRemainingBalance() {
        val g = TestKit.newSession()
        val s = g.state
        val initial = s.characters.sumOf { it.gold }
        s.sceneId = "a2_salinas"
        g.choose("ouvir_quina")
        g.choose("aceitar_acordo")
        assertEquals(QuestStatus.CONCLUIDA,s.quests["q_faccoes"]?.status)
        s.sceneId = "a3_decisao"
        s.activeCharacter.inventory.add(ItemStack("pedra_aurora"))
        g.choose("vender")
        assertEquals("fim_vendida",s.endingId)
        assertEquals(initial+100,s.characters.sumOf { it.gold })
    }

    @Test fun beneditaPaysBalanceOnceOnlyWhenLightReturns() {
        for (end in FarolCampaign.content.endings) {
            val g = TestKit.newSession()
            val s = g.state
            val initial = s.characters.sumOf { it.gold }
            g.choose("aceitar")
            s.sceneId = "a1_conselho"
            g.choose("fim_ato1")
            assertEquals(initial+25,s.characters.sumOf { it.gold })
            repeat(2) { g.engine.enterScene(s,end.id,mutableListOf()) }
            val total = if (end.id in listOf("fim_luz","fim_pacto")) 50 else 25
            assertEquals(end.id,initial+total,s.characters.sumOf { it.gold })
        }
    }

    @Test fun evacuationOutcomesAreExclusive() {
        for (ending in listOf("fim2_onda","fim2_queimada")) for (level in 0..2) {
            val g = TestKit.newSession(content = Brisa2Campaign.content)
            val s = g.state
            s.quests["q2_vila"] = QuestState()
            if (level > 0) s.flags["evacuacao_parcial"] = 1
            if (level == 2) s.flags["evacuacao"] = 1
            g.engine.enterScene(s,ending,mutableListOf())
            val text = g.engine.epilogue(s)
            assertEquals(level == 0,text.contains("Sem aviso, muitos moradores"))
            assertEquals(level == 1,text.contains("Parte da vila alcançou"))
            assertEquals(level == 2,text.contains("Graças à retirada"))
            assertEquals(level == 2,s.quests["q2_vila"]?.status == QuestStatus.CONCLUIDA)
        }
    }

    @Test fun twoAlliesAndLateRescue() {
        val g = TestKit.newSession(content = CoroaCampaign.content)
        val s = g.state
        s.quests["q_aliados"] = QuestState()
        g.engine.applyEffects(s,listOf(Effect.SetFlag("pacto_goblin")),"pacto",mutableListOf())
        assertEquals(QuestStatus.ATIVA,s.quests["q_aliados"]?.status)
        g.engine.applyEffects(s,listOf(Effect.SetFlag("orcs_aliados")),"orcs",mutableListOf())
        assertEquals(QuestStatus.CONCLUIDA,s.quests["q_aliados"]?.status)
        val t = TestKit.newSession(content = TerrorCampaign.content)
        t.state.sceneId = "c3_silencio"
        t.state.flags["lucio_amigo"] = 1
        t.state.quests["q_lucio"] = QuestState()
        t.choose("ficar")
        assertEquals(QuestStatus.CONCLUIDA,t.state.quests["q_lucio"]?.status)
    }

    @Test fun oldSavesAreReconciledWithoutNewPayments() {
        for ((c,q,f) in listOf(
            Triple(FarolCampaign.content,"q_faccoes","acordo_consorcio"),
            Triple(Brisa2Campaign.content,"q2_vila","evacuacao"),
            Triple(CoroaCampaign.content,"q_aliados","castelo_aliado"),
            Triple(TerrorCampaign.content,"q_lucio","lucio_salvo")
        )) {
            val store = SaveStore(TestKit.tempDir(),c)
            val s = TestKit.newSession(content = c).state
            s.quests[q] = QuestState()
            s.flags[f] = 1
            if (q == "q_aliados") s.flags["aldemar_aliado"] = 1
            store.save(s)
            val restored = store.load(s.id)
            assertEquals(QuestStatus.CONCLUIDA,restored.quests[q]?.status)
            val copy = store.importBackup(store.exportBackup(s.id))
            assertEquals(s.characters.map { it.gold },copy.characters.map { it.gold })
            assertEquals(restored.chronicle,copy.chronicle)
        }
    }

    @Test fun allTwentyEndingsSettleOpenObjectives() {
        var count = 0
        for (c in TestKit.all) for (end in c.endings) {
            val g = TestKit.newSession(content = c)
            val s = g.state
            c.quests.forEach { s.quests[it.id] = QuestState() }
            g.engine.enterScene(s,end.id,mutableListOf())
            assertEquals(Phase.FIM,s.phase)
            assertTrue(end.id,s.quests.values.none { it.status == QuestStatus.ATIVA })
            assertTrue(g.engine.epilogue(s).isNotBlank())
            count++
        }
        assertEquals(20,count)
    }

    @Test fun tarenRevelaLanternasFalsasComAPista() {
        val taren = FarolCampaign.content.npc("taren")
        assertEquals("lanternas_falsas", taren.topics.first { it.id == "raiva" }.clue)
    }

    @Test fun beneditaPodeSerRevisitadaParaDecidirAVerdade() {
        val g = TestKit.newSession()
        val s = g.state
        s.sceneId = "a2_encruzilhada"
        s.clues += "benedita_acordo"
        s.sceneVisits["a2_benedita"] = 1
        assertFalse(g.engine.choiceViews(s).any { it.choice.id == "ir_benedita" && it.available })
        s.clues += "lanternas_falsas"
        assertTrue(g.engine.choiceViews(s).first { it.choice.id == "ir_benedita" }.available)
        s.flags["verdade_revelada"] = 1
        assertFalse(g.engine.choiceViews(s).any { it.choice.id == "ir_benedita" && it.available })
    }

    @Test fun rotuloDosOrcsNaoEntregaONomeDoVilao() {
        val c = CoroaCampaign.content
        val rotulos = c.scenes.flatMap { it.choices }.map { it.label }
        assertTrue(rotulos.none { it.contains("Morvan") && it.contains("orcs", ignoreCase = true) })
    }

    @Test fun quinaEBeneditaNaoAssumemDerrotaNoCapitulo2() {
        val c = Brisa2Campaign.content
        assertFalse(c.npc("benedita").role.contains("Antiga"))
        val quina = c.npc("quina")
        assertFalse(quina.role.contains("Secretário"))
        assertFalse(quina.motivation.contains("perdeu"))
        val g = TestKit.newSession(content = c)
        val s = g.state
        val posto = quina.topics.first { it.id == "posto" }
        val vitoria = quina.topics.first { it.id == "posto_vitoria" }
        assertTrue(posto.requires!!.eval(s))
        assertFalse(vitoria.requires!!.eval(s))
        s.flags["antes_fim_bruma"] = 1
        assertFalse(posto.requires!!.eval(s))
        assertTrue(vitoria.requires!!.eval(s))
    }

    @Test fun tomeTrancadoMudaACenaEAbreCaminho() {
        val g = TestKit.newSession()
        val s = g.state
        s.sceneId = "a1_casa"
        s.flags["tome_fechado"] = 1
        val views = g.engine.choiceViews(s)
        assertFalse(views.any { it.choice.id == "acalmar" && it.available })
        assertTrue(views.first { it.choice.id == "bater_porta" }.available)
        val cena = FarolCampaign.content.scenes.first { it.id == "a1_casa" }
        assertTrue(cena.variants.any { it.first.eval(s) && it.second.contains("porta do quarto") })
    }

    @Test fun otiliaReageAQuemAceitouODinheiro() {
        val c = Brisa2Campaign.content
        val topico = c.npc("otilia").topics.first { it.id == "negocio" }
        val g = TestKit.newSession(content = c)
        assertFalse(topico.requires!!.eval(g.state))
        g.state.flags["aceitou_otilia"] = 1
        assertTrue(topico.requires!!.eval(g.state))
    }

    @Test fun epilogoDaAinaNaoSomeComOCantoDoRetorno() {
        val g = TestKit.newSession(content = Brisa2Campaign.content)
        val s = g.state
        s.flags["canto_retorno"] = 1
        g.engine.enterScene(s, "fim2_mare_mansa", mutableListOf())
        assertTrue(g.engine.epilogue(s).contains("Ainá nunca voltou"))
    }

    @Test fun ferrazSomeDepoisDaContencao() {
        val c = TerrorCampaign.content
        val g = TestKit.newSession(content = c)
        assertTrue(c.npc("ferraz").presentIf!!.eval(g.state))
        g.state.flags["capturados"] = 1
        assertFalse(c.npc("ferraz").presentIf!!.eval(g.state))
    }
}
