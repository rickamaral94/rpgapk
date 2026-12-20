package cronicas.engine

import cronicas.engine.campaign.Brisa2Campaign
import cronicas.engine.campaign.FarolCampaign
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

/** Capítulo 2 da Luz de Brisaleira: continuação de uma campanha terminada, começo do zero e partidas completas. */
class Brisa2CampaignTest {
    private val content = Brisa2Campaign.content

    /** Capítulo 1 jogado até o fim (modo guiado), pronto para continuar. */
    private fun chapterOne(n: Int, seed: Long): GameSession {
        val s = TestKit.newSession(n, seed = seed, content = FarolCampaign.content)
        assertNotNull(Bot(s, dice = 20).play())
        return s
    }

    private fun continued(prev: GameSession, newcomers: List<Character> = emptyList(), seed: Long = 7): GameSession {
        val engine = GameEngine(content, DefaultRng(seed))
        val (state, ev) = engine.continueFrom(prev.state, "Capítulo 2", newcomers, id = "cap2-$seed")
        val g = GameSession(engine, state, GuidedMaster()) {}
        g.start(ev)
        if (state.prologuePending) g.beginJourney()
        return g
    }

    private fun fresh(n: Int, seed: Long, prior: String? = null, prologo: Boolean = false): GameSession {
        val engine = GameEngine(content, DefaultRng(seed))
        val (state, ev) = engine.newCampaign("Novo", TestKit.party(n, content), DmMode.GUIADO, id = "novo-$seed-$n", priorEnding = prior)
        val g = GameSession(engine, state, GuidedMaster()) {}
        g.start(ev)
        if (!prologo && state.prologuePending) g.beginJourney()
        return g
    }

    @Test fun continuarLevaOsHeroisAsRelacoesEAsMarcas() {
        val one = chapterOne(2, 31)
        val prev = one.state
        val before = prev.characters.map { Triple(it.name, it.xp, it.gold) }
        val two = continued(one)
        val s = two.state
        assertEquals(before.map { it.first }, s.characters.map { it.name })
        // um ano depois: cada um mantém o XP, mas começa pelo menos no nível do capítulo
        assertEquals(before.map { maxOf(it.second, content.startingXp) }, s.characters.map { it.xp })
        assertTrue(s.characters.all { it.level >= Rules.levelForXp(content.startingXp) })
        assertEquals(before.map { it.third }, s.characters.map { it.gold })
        assertTrue(s.characters.all { it.hp == it.maxHp && it.conditions.isEmpty() })
        // Itens de missão do capítulo 1 viram marcas; não ficam na mochila.
        assertTrue(s.characters.all { c -> c.inventory.none { Rules.items[it.itemId]?.missao == true } })
        assertEquals(1, s.flag("antes_${prev.endingId}"))
        for ((k, v) in prev.flags) if (v > 0) assertEquals(k, v, s.flag("antes_$k"))
        for (c in prev.clues) assertEquals(1, s.flag("antes_pista_$c"))
        assertEquals(prev.relations.filterValues { it != 0 }, s.relations.filterValues { it != 0 })
        assertEquals(prev.endingId, s.priorEndingId)
        assertEquals(prev.id, s.prequelId)
        assertEquals(s.id, prev.sequelId)
        assertTrue(s.milestones.contains("antes_${prev.endingId}"))
        assertTrue(two.engine.summary(s).startsWith("No ano passado"))
        // A campanha anterior não muda (a não ser pelo vínculo) e não continua duas vezes.
        assertEquals(before.map { it.second }, prev.characters.map { it.xp })
        assertThrows(RuleViolation::class.java) { GameEngine(content).continueFrom(prev, "De novo") }
    }

    @Test fun naoContinuaHistoriaSemFimNemDeOutraAventura() {
        val unfinished = TestKit.newSession(2, seed = 32, content = FarolCampaign.content)
        assertThrows(RuleViolation::class.java) { GameEngine(content).continueFrom(unfinished.state, "x") }
        val other = TestKit.newSession(2, seed = 33, content = cronicas.engine.campaign.CoroaCampaign.content)
        other.state.endingId = "fim_sono"
        assertThrows(RuleViolation::class.java) { GameEngine(content).continueFrom(other.state, "x") }
    }

    @Test fun recemChegadoEntraComAMediaDoGrupo() {
        val one = chapterOne(2, 34)
        val avg = one.state.characters.sumOf { maxOf(it.xp, content.startingXp) } / 2
        val novo = CharacterDraft.pregen(2, "Jogador 3", content).build(solo = false, id = "novo")
        val two = continued(one, listOf(novo))
        val c = two.state.characters.last()
        assertEquals("novo", c.id)
        assertEquals(maxOf(avg, content.startingXp), c.xp)
        assertEquals(Rules.levelForXp(c.xp).coerceAtMost(content.maxLevel), c.level)
        assertEquals(c.maxHp, c.hp)
        assertEquals(3, two.state.characters.size)
    }

    @Test fun comecarDoZeroEscolhendoOFinalAnterior() {
        for (p in content.priorEndings) {
            val g = fresh(2, 40, p.id, prologo = true)
            val s = g.state
            assertEquals(1, s.flag("antes_${p.id}"))
            for (f in p.flags) assertEquals(1, s.flag("antes_$f"))
            assertTrue(s.characters.all { it.level == 5 && it.xp == 1000 && it.hp == it.maxHp })
            assertTrue(s.characters.all { it.pendingAttrPoints == 2 })
            // O prefácio mostra só o trecho do final escolhido.
            val pro = g.engine.prologueText(s)
            assertEquals(1, Regex("## O que ficou daquela noite").findAll(pro).count())
        }
        assertEquals("fim_luz", fresh(1, 41).state.priorEndingId)
        assertThrows(RuleViolation::class.java) { fresh(1, 42, "fim_inventado") }
    }

    @Test fun niveisSeisESeteSoNoCapituloDois() {
        val g = fresh(1, 50)
        val c = g.state.characters.first()
        val ev = mutableListOf<GameEvent>()
        g.engine.grantXp(g.state, 1300, ev)
        assertEquals(7, c.level)
        assertTrue(Calc.abilities(c).any { it.nivelMinimo == 6 })
        assertEquals(4, c.pendingAttrPoints) // níveis 4 e 6
        // No capítulo 1 o teto continua 5.
        val one = TestKit.newSession(1, seed = 51, content = FarolCampaign.content)
        one.engine.grantXp(one.state, 5000, ev)
        assertEquals(5, one.state.characters.first().level)
    }

    /** Caminho completo: Ainá livre, Carta encontrada, provas espalhadas, Otília desmascarada, Carta aos magistrados. */
    private val cartaPrefs = mapOf(
        "b1_chegada" to listOf("olhar_baia", "ouvir_tome"),
        "b1_vila" to listOf("ir_taverna", "ir_farol", "ir_leito", "ir_gruta", "ir_sino"),
        "b1_taverna" to listOf("ouvir_mergulhadores", "rodada", "voltar"),
        "b1_farol" to listOf("luneta", "caderno", "cantar_pedra", "voltar"),
        "b1_leito" to listOf("salvar_peixes", "seguir_estacas", "voltar"),
        "b1_gruta" to listOf("prometer", "tregua", "voltar"),
        "b1_sino" to listOf("esgueirar", "conversar", "lutar"),
        "b1_otilia" to listOf("ler_otilia", "recusar"),
        "b2_amanhecer" to listOf("ir_estrela", "ir_arquivo", "ir_garca", "ir_recife", "ir_conselho", "dormir", "esperar"),
        "b2_estrela" to listOf("pedir_passagem", "forcar_mortos", "entrar_escondido", "expulsar_mergulhadores", "ir_cabine"),
        "b2_cabine" to listOf("diario_bordo", "erguer_viga", "voltar"),
        "b2_arquivo" to listOf("procurar", "copias", "voltar"),
        "b2_carta_regia" to listOf("mandar_tome", "mandar_cavaleiro", "voltar"),
        "b2_garca" to listOf("barco_recife", "disfarce", "nadar"),
        "b2_porao" to listOf("quina_acordo", "libertar", "cabine", "sair"),
        "b2_recife" to listOf("levar_aina", "aprender", "coro", "voltar"),
        "b2_conselho" to listOf("avisar", "verdade", "voltar"),
        "b3_vespera" to listOf("ir_sino"),
        "b3_sino" to listOf("desmascarar", "lutar"),
        "b3_canto" to listOf("cantar", "corrente"),
        "b3_contrato" to listOf("recife", "porto", "voltar_vila"),
    )

    @Test fun campanhaCompleta_aCartaDoSal() {
        val g = fresh(2, 60, "fim_pacto")
        val end = Bot(g, cartaPrefs, dice = 20).play()
        assertEquals("fim2_carta", end)
        val s = g.state
        for (f in listOf("aina_livre", "canto_retorno", "evacuacao", "vila_sabe", "copias_enviadas", "otilia_recuou", "quina_virou"))
            assertTrue("faltou $f", s.flag(f) > 0)
        assertTrue(s.characters.all { it.level >= 6 })
        val ep = g.engine.epilogue(s)
        assertTrue(ep, ep.contains("Ainá voltou à Gruta das Conchas"))
        assertTrue(ep.contains("Heróis de Brisaleira"))
        assertTrue(s.log.none { it.source == Source.IA })
    }

    @Test fun campanhaCompleta_continuandoDoCapituloUm() {
        val two = continued(chapterOne(3, 61), seed = 62)
        val end = Bot(two, cartaPrefs + mapOf("b3_contrato" to listOf("fundo", "voltar_vila")), dice = 20).play()
        assertEquals("fim2_mare_mansa", end)
    }

    @Test fun venderACartaNoRochedo() {
        val prefs = cartaPrefs + mapOf("b3_sino" to listOf("vender", "lutar"), "b3_contrato" to listOf("ver_partir"))
        assertEquals("fim2_silencio", Bot(fresh(2, 63, "fim_vendida"), prefs, dice = 20).play())
    }

    @Test fun semCantoOMarVoltaDeUmaVez() {
        val prefs = cartaPrefs + mapOf(
            "b2_amanhecer" to listOf("esperar"),
            "b3_vespera" to listOf("ir_sino"),
            "b3_sino" to listOf("lutar"),
        )
        assertEquals("fim2_onda", Bot(fresh(1, 64, "fim_bruma"), prefs, dice = 20).play())
    }

    @Test fun perderParaOtiliaQueimaACarta() {
        val prefs = cartaPrefs + mapOf("b2_amanhecer" to listOf("esperar"), "b3_sino" to listOf("lutar"))
        // Dado 1 em tudo: o grupo perde a luta final.
        val g = fresh(1, 65, "fim_luz")
        val end = Bot(g, prefs, dice = 1).play()
        assertTrue(end, end in setOf("fim2_queimada", "fim2_onda"))
    }

    @Test fun jogadasAleatoriasSempreTerminam() {
        val endings = mutableMapOf<String, Int>()
        val priors = content.priorEndings.map { it.id }
        for (seed in 1..40L) {
            for (n in listOf(1, 2, 4)) {
                val g = fresh(n, seed * 10 + n, priors[(seed % priors.size).toInt()])
                val bot = Bot(g, random = Random(seed))
                val end = bot.play(4000)
                assertNotNull("seed $seed, $n jogadores: não terminou em ${bot.steps} passos (cena ${g.state.sceneId}, fase ${g.state.phase})", end)
                endings[end!!] = (endings[end] ?: 0) + 1
                for (c in g.state.characters) {
                    assertTrue(c.hp in 1..c.maxHp)
                    assertEquals(Rules.levelForXp(c.xp).coerceAtMost(content.maxLevel), c.level)
                }
                assertEquals(g.state.rewardLedger.size, g.state.rewardLedger.toSet().size)
            }
        }
        println("Brisaleira II — finais em 120 jogos aleatórios: $endings")
        assertTrue(endings.size >= 3)
    }

    @Test fun saveGuardaOVinculoEntreOsCapitulos() {
        val dir = TestKit.tempDir()
        val store = SaveStore(dir, TestKit.all)
        val one = chapterOne(2, 70)
        val two = continued(one, seed = 71)
        store.save(one.state); store.save(two.state)
        val a = store.load(one.state.id); val b = store.load(two.state.id)
        assertEquals(b.id, a.sequelId)
        assertEquals(a.id, b.prequelId)
        assertEquals(one.state.endingId, b.priorEndingId)
        assertTrue(store.list().any { it.contentId == Brisa2Campaign.ID && it.adventure == content.title })
        // Save antigo, sem os campos novos, abre com os valores padrão.
        val old = GameJson.encodeToString(CampaignState.serializer(), a).replace(Regex(",\"(sequelId|prequelId|priorEndingId)\":(null|\"[^\"]*\")"), "")
        val back = GameJson.decodeFromString(CampaignState.serializer(), old)
        assertNull(back.sequelId); assertNull(back.prequelId)
    }
}
