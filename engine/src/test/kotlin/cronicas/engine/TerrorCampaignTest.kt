package cronicas.engine

import cronicas.engine.campaign.TerrorCampaign
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

/** Campanhas completas da aventura de terror "O Que Sonha Sob o Sal" no modo guiado, e a mecânica de Lucidez. */
class TerrorCampaignTest {
    private val content = TerrorCampaign.content

    private fun session(n: Int, seed: Long) = TestKit.newSession(n, seed = seed, content = content)

    /** Investigação completa: a cantiga, o desenho de Lúcio, o diário do doutor, o badalo e a lembrança de 1919. */
    private val investigacao = mapOf(
        "c1_chegada" to listOf("carta", "motorista", "ir_pensao"),
        "c1_pensao" to listOf("jantar", "chaves", "ir_largo", "dormir"),
        "c1_largo" to listOf("beata", "coreto", "ir_igreja", "ir_cemiterio", "ir_cais", "ir_pensao"),
        "c1_igreja" to listOf("livro", "sacristia", "torre", "ir_largo"),
        "c1_cemiterio" to listOf("cruz", "covas", "ir_largo"),
        "c1_cais" to listOf("convencer", "ir_largo"),
        "c1_pensao_noite" to listOf("cantar", "dormir"),
        "c1_praia" to listOf("acordar_gente", "embarcar"),
        "c2_travessia" to listOf("ouvir", "olhar_agua", "chegar"),
        "c2_portao" to listOf("ler_ferraz", "entrar"),
        "c2_patio" to listOf("ir_enfermaria", "ir_arquivo", "ir_diretor", "ir_capela", "ir_ala_leste", "ir_hidro", "sessao"),
        "c2_enfermaria" to listOf("examinar", "esconder_lucio", "voltar"),
        "c2_arquivo" to listOf("fichas", "ler_tudo", "voltar"),
        "c2_diretor" to listOf("gaveta", "forcar", "estante", "voltar"),
        "c2_hidroterapia" to listOf("cisterna", "voltar"),
        "c2_ala_leste" to listOf("cama", "paredes", "voltar"),
        "c2_capela" to listOf("altar", "rezar", "voltar"),
        "c2_sessao" to listOf("descer"),
        "c3_descida" to listOf("esgueirar"),
        "c3_igreja_afogada" to listOf("badalo", "descansar", "rampa"),
        "c3_1919" to listOf("lembrar"),
        "c3_porta" to listOf("sino"),
        "c3_silencio" to listOf("sino"),
    )
    private val conversas = mapOf(
        "c1_pensao" to listOf("iracema" to "cantiga"),
        "c2_enfermaria" to listOf("lucio" to "desenho", "lucio" to "sino"),
    )

    private fun bot(s: GameSession, prefs: Map<String, List<String>>, dice: Int?, trace: MutableList<String>? = null) =
        Bot(s, prefs, dice = dice, talks = conversas, log = { trace?.add(it) })

    @Test fun campanhaCompleta_oSinoQueAcorda() {
        val s = session(2, 3000)
        val trace = mutableListOf<String>()
        val end = bot(s, investigacao, 20, trace).play()
        assertEquals(trace.takeLast(40).joinToString("\n"), "fim_despertar", end)
        val st = s.state
        for (f in listOf("cantiga", "lucio_amigo", "lucio_salvo", "lembraram", "sino_tocado", "ferraz_revelado"))
            assertTrue("faltou $f", f in st.flags)
        assertTrue(st.characters.none { it.itemCount("badalo") > 0 }) // reinstalado no sino
        val ep = s.engine.epilogue(st)
        assertTrue(ep, ep.contains("Investigadores do Breu"))
        assertTrue(st.log.none { it.source == Source.IA })
        // a Lucidez está no estado e sempre dentro dos limites
        for (c in st.characters) {
            assertTrue(c.maxLucidez >= Lucidity.MIN_MAX)
            assertTrue(c.lucidez in 0..c.maxLucidez)
        }
    }

    @Test fun lucidezAoLongoDeUmaPartidaMedia() {
        // dado médio (10): mostra quanto de Lucidez sobra em cada ato numa partida comum
        for (n in listOf(1, 2, 4)) {
            val s = session(n, 3900L + n)
            val b = Bot(s, investigacao, dice = 10, talks = conversas)
            val marks = mutableMapOf<String, List<String>>()
            while (s.state.phase != Phase.FIM && b.steps < 4000) {
                b.play(b.steps + 1)
                val sc = s.state.sceneId
                if (sc in setOf("c1_praia", "c2_sessao", "c3_porta") && sc !in marks)
                    marks[sc] = s.state.characters.map { "${it.lucidez}/${it.maxLucidez}" }
            }
            val vis = s.state.log.filter { it.kind == LogKind.VISAO }
            println("Terror, dado 10, $n jogadores: $marks; final ${s.state.endingId}; cicatrizes ${s.state.characters.map { it.scars }}; ${vis.size} visões")
            vis.take(3).forEach { println("   visão de ${it.speaker}: ${it.text}") }
            assertNotNull(s.state.endingId)
        }
    }

    @Test fun sondaDeEquilibrioDaLucidez() {
        for (n in listOf(1, 2, 4)) {
            val scars = mutableListOf<Int>(); val atPorta = mutableListOf<Int>(); val ends = mutableMapOf<String, Int>()
            for (seed in 1..30L) {
                val s = session(n, 5000L + seed * 7 + n)
                val tr = mutableListOf<String>()
                val b = Bot(s, investigacao, talks = conversas, log = { tr += it })
                var seen = false
                while (s.state.phase != Phase.FIM && b.steps < 4000) {
                    b.play(b.steps + 1)
                    if (!seen && s.state.sceneId == "c3_porta") { seen = true; atPorta += s.state.characters.map { it.lucidez } }
                }
                scars += s.state.characters.map { it.scars }
                if (seed <= 3) println("  $n/$seed: " + tr.filter { it.startsWith("[cena]") || it.contains("combate:") }.joinToString(" ") { it.removePrefix("[cena] ").removePrefix("  combate: ") } + " | sino=" + ("sino_tocado" in s.state.flags) + " lv=" + s.state.characters.map { "${it.clazz}${it.level} ${it.hp}/${it.maxHp}" })
                ends[s.state.endingId ?: "-"] = (ends[s.state.endingId ?: "-"] ?: 0) + 1
            }
            println("Equilíbrio $n jog.: cicatrizes média %.2f máx %d; Lucidez na Porta média %.1f; finais %s".format(scars.average(), scars.max(), atPorta.average(), ends))
        }
    }

    @Test fun ficarDoLadoDeLaEhAVigilia() {
        val s = session(3, 3100)
        assertEquals("fim_vigilia", bot(s, investigacao + mapOf("c3_porta" to listOf("ficar")), 20).play())
    }

    @Test fun fugirDaPortaEhAMareAlta() {
        val s = session(1, 3200)
        assertEquals("fim_mare", bot(s, investigacao + mapOf("c3_porta" to listOf("fugir")), 20).play())
    }

    @Test fun serVencidoNaGrandeSessaoEhSerInternado() {
        val s = session(2, 3300)
        val prefs = investigacao + mapOf("c3_porta" to listOf("lutar"))
        val b = Bot(s, prefs, dice = 20, talks = conversas)
        // joga até a Porta com dados bons e luta com dados péssimos
        while (s.state.sceneId != "c3_porta" && s.state.phase != Phase.FIM && b.steps < 3000) b.play(b.steps + 1)
        assertEquals("c3_porta", s.state.sceneId)
        val end = Bot(s, prefs, dice = 1, talks = conversas).play()
        assertTrue("final $end", end == "fim_internados" || end == "fim_mare")
    }

    @Test fun quemDeliraPodeFicarEm1919() {
        // força a Lucidez de todos para o delírio antes da lembrança
        val s = session(2, 3400)
        val b = Bot(s, investigacao, dice = 20, talks = conversas)
        while (s.state.sceneId != "c3_1919" && s.state.phase != Phase.FIM && b.steps < 3000) b.play(b.steps + 1)
        assertEquals("c3_1919", s.state.sceneId)
        if (s.state.phase == Phase.TESTE_PENDENTE) s.roll(listOf(20))
        assertTrue(s.engine.choiceViews(s.state).none { it.choice.id == "ficar" && it.available })
        for (c in s.state.characters) { c.lucidez = 2; Lucidity.sync(c) }
        assertTrue(s.engine.choiceViews(s.state).first { it.choice.id == "ficar" }.available)
        s.choose("ficar")
        assertEquals("fim_sonho", s.state.endingId)
    }

    @Test fun falharTodasAsRolagensNaoTravaACampanha() {
        for (n in listOf(1, 2, 4)) {
            val s = session(n, 3500L + n)
            val bot = Bot(s, dice = 1, talks = conversas)
            val end = bot.play(5000)
            assertNotNull("a campanha deve terminar mesmo falhando tudo (passos: ${bot.steps}, cena ${s.state.sceneId})", end)
            println("Terror, falhando tudo com $n: final = $end em ${bot.steps} passos; cicatrizes ${s.state.characters.map { it.scars }}")
        }
    }

    @Test fun jogadasAleatoriasSempreTerminam() {
        val endings = mutableMapOf<String, Int>()
        for (seed in 1..40L) {
            for (n in listOf(1, 2, 4)) {
                val s = session(n, seed * 10 + n)
                val bot = Bot(s, random = Random(seed))
                val end = bot.play(5000)
                assertNotNull("seed $seed, $n jogadores: não terminou em ${bot.steps} passos (cena ${s.state.sceneId}, fase ${s.state.phase})", end)
                endings[end!!] = (endings[end] ?: 0) + 1
                for (c in s.state.characters) {
                    assertTrue(c.hp in 1..c.maxHp)
                    assertTrue(c.lucidez in 1..c.maxLucidez)
                    assertTrue(c.maxLucidez >= Lucidity.MIN_MAX)
                    assertEquals(Rules.levelForXp(c.xp).coerceAtMost(Rules.MAX_LEVEL), c.level)
                }
                assertEquals(s.state.rewardLedger.size, s.state.rewardLedger.toSet().size)
            }
        }
        println("Terror — finais em 120 jogos aleatórios: $endings")
        assertTrue(endings.size >= 3)
    }

    // ---------- Lucidez ----------

    private fun investigador(inu: Int = 12, pre: Int = 12): Character {
        val c = TestKit.party(1, content).first()
        c.attrs[Attr.INU] = inu; c.attrs[Attr.PRE] = pre
        Lucidity.init(c)
        return c
    }

    @Test fun lucidezMaximaVemDeIntuicaoEPresenca() {
        assertEquals(10 + 1 + 1, investigador(12, 12).maxLucidez)
        assertEquals(10 + 3 + 2, investigador(16, 14).maxLucidez)
        assertEquals(6, investigador(4, 4).maxLucidez) // nunca menos que 6 no começo
    }

    @Test fun limiaresDeAbaladoDeliranteEPerdido() {
        val c = investigador(12, 12) // 12
        Lucidity.change(c, -5, inCombat = false)
        assertEquals(7, c.lucidez); assertFalse(c.has(Condition.ABALADO))
        Lucidity.change(c, -1, inCombat = false)
        assertTrue(c.has(Condition.ABALADO)); assertFalse(c.has(Condition.DELIRANTE))
        Lucidity.change(c, -3, inCombat = false)
        assertEquals(3, c.lucidez); assertTrue(c.has(Condition.DELIRANTE)); assertFalse(c.has(Condition.ABALADO))
        Lucidity.change(c, -9, inCombat = true)
        assertEquals(0, c.lucidez); assertTrue(c.has(Condition.PERDIDO)); assertTrue(c.isDown)
        Lucidity.change(c, 4, inCombat = true)
        assertEquals(4, c.lucidez); assertFalse(c.isDown); assertTrue(c.has(Condition.ABALADO))
    }

    @Test fun quebrarForaDeCombateDeixaCicatriz() {
        val c = investigador(12, 12)
        val txt = Lucidity.change(c, -50, inCombat = false)
        assertEquals(1, c.lucidez); assertEquals(1, c.scars); assertEquals(11, c.maxLucidez)
        assertFalse(c.has(Condition.PERDIDO)); assertTrue(c.has(Condition.DELIRANTE))
        assertTrue(txt, txt.contains("para sempre"))
        repeat(20) { Lucidity.change(c, -50, inCombat = false) }
        assertEquals(Lucidity.MIN_MAX, c.maxLucidez) // nunca abaixo do mínimo
        Lucidity.init(c) // um novo começo respeita as cicatrizes
        assertEquals(Lucidity.MIN_MAX, c.maxLucidez)
    }

    private fun pc(s: GameSession, c: Character, sk: Skill) =
        PendingCheck("t", CheckOrigin.ACAO_LIVRE, s.state.sceneId, skill = sk, attr = sk.attr, dc = 10, dcRevealed = true, characterId = c.id, reason = "teste")

    @Test fun abaladoDaDesvantagemEmDestrezaEDeliranteEmPercepcao() {
        val s = session(1, 3600)
        val c = s.state.characters.first()
        c.lucidez = c.maxLucidez / 2; Lucidity.sync(c)
        assertTrue(c.has(Condition.ABALADO))
        assertTrue(s.engine.checkModifiers(s.state, pc(s, c, Skill.FURTIVIDADE), c).second.isNotEmpty())
        assertFalse(s.engine.checkModifiers(s.state, pc(s, c, Skill.PERCEPCAO), c).second.isNotEmpty())
        c.lucidez = 2; Lucidity.sync(c)
        assertTrue(s.engine.checkModifiers(s.state, pc(s, c, Skill.PERCEPCAO), c).second.isNotEmpty())
    }

    @Test fun oHorrorDeUmaCenaSoCustaUmaVez() {
        // c1_sonho tem horror na entrada; repetir a cena (ou reabrir o save) não cobra de novo
        val s = session(1, 3700)
        val c = s.state.characters.first()
        val fx = Effect.Horror(30, "2", "2", Alvo.TODOS, "teste")
        val before = c.lucidez
        s.engine.applyEffects(s.state, listOf(fx), "chave", mutableListOf())
        val after = c.lucidez
        assertEquals(before - 2, after)
        s.engine.applyEffects(s.state, listOf(fx), "chave", mutableListOf())
        assertEquals(after, c.lucidez)
    }

    @Test fun saveGuardaLucidezECicatrizes() {
        val dir = TestKit.tempDir()
        val store = SaveStore(dir, TestKit.all)
        val a = session(2, 3800)
        val c = a.state.characters.first()
        Lucidity.change(c, -50, inCombat = false)
        store.save(a.state)
        val back = store.load(a.state.id).characters.first()
        assertEquals(c.lucidez, back.lucidez); assertEquals(c.maxLucidez, back.maxLucidez); assertEquals(1, back.scars)
        assertEquals(TerrorCampaign.ID, store.load(a.state.id).contentId)
    }

    @Test fun quemDeliraVeOQueNaoEstaLa() {
        val s = session(2, 3900)
        val (a, b) = s.state.characters
        assertTrue("Lucidez cheia não tem visão", s.state.log.none { it.kind == LogKind.VISAO })
        a.lucidez = 2; Lucidity.sync(a)
        s.choose("ir_pensao")
        val log = s.state.log
        val i = log.indexOfLast { it.kind == LogKind.VISAO }
        assertTrue("a delirante vê algo ao entrar na pensão", i >= 0)
        val v = log[i]
        assertEquals(a.name, v.speaker); assertEquals(Source.ROTEIRO, v.source)
        assertTrue(v.text, v.text.contains(a.name) && "{nome}" !in v.text)
        assertTrue("a visão vem depois da narração da cena", log.subList(0, i).any { it.kind == LogKind.NARRACAO })
        assertFalse(b.name in v.text)
    }

    /** Entra numa cena (nova ou repetida) como se fosse a narração do mestre, e devolve as visões. */
    private fun novaCena(s: GameSession, primeira: Boolean = true): List<GameEvent.Vision> {
        if (primeira) s.state.sceneVisits.clear()
        val ev = mutableListOf<GameEvent>()
        s.engine.enterScene(s.state, "c1_largo", ev)
        val vis = ev.filterIsInstance<GameEvent.Vision>()
        vis.forEach { s.engine.log(s.state, LogKind.VISAO, it.text, Source.ROTEIRO, it.characterName) }
        repeat(2) { s.engine.log(s.state, LogKind.NARRACAO, "a cena segue", Source.ROTEIRO) }
        return vis
    }

    @Test fun visoesNaoSeRepetemAteAcabar() {
        val s = session(1, 4000)
        val c = s.state.characters.first()
        c.lucidez = 1; Lucidity.sync(c)
        val n = content.hallucinations.size
        assertTrue(n >= 20)
        val seen = (1..n).map { novaCena(s).single().text }
        assertEquals("todas as $n frases, sem repetir", n, seen.toSet().size)
        assertEquals("depois de todas, recomeça", 1, novaCena(s).size)
        // logo depois de uma visão (só a narração daquela cena no meio), a cena seguinte não tem outra
        s.state.sceneVisits.clear()
        val ev = mutableListOf<GameEvent>()
        s.engine.enterScene(s.state, "c1_largo", ev)
        val v = ev.filterIsInstance<GameEvent.Vision>().single()
        s.engine.log(s.state, LogKind.NARRACAO, "a cena", Source.ROTEIRO)
        s.engine.log(s.state, LogKind.VISAO, v.text, Source.ROTEIRO, v.characterName)
        s.state.sceneVisits.clear()
        val ev2 = mutableListOf<GameEvent>()
        s.engine.enterScene(s.state, "c1_largo", ev2)
        assertTrue(ev2.none { it is GameEvent.Vision })
        s.engine.log(s.state, LogKind.NARRACAO, "a cena seguinte", Source.ROTEIRO)
        // voltando a uma cena já vista, quem delira vê só às vezes
        val back = (1..30).count { novaCena(s, primeira = false).isNotEmpty() }
        assertTrue("cena repetida: $back de 30", back in 6..24)
    }

    @Test fun abaladoVeAsVezesEQuemEstaBemNunca() {
        val s = session(1, 4100)
        val c = s.state.characters.first()
        fun visions(times: Int) = (1..times).count { novaCena(s).isNotEmpty() }
        assertEquals(0, visions(30))
        c.lucidez = c.maxLucidez / 2; Lucidity.sync(c)
        assertTrue(c.has(Condition.ABALADO))
        val k = visions(30)
        assertTrue("abalado: $k de 30", k in 4..20)
        // finais e combate não têm visão
        c.lucidez = 1; Lucidity.sync(c)
        val ev = mutableListOf<GameEvent>()
        s.engine.enterScene(s.state, "fim_mare", ev)
        assertTrue(ev.none { it is GameEvent.Vision })
        // as outras aventuras não têm alucinações
        assertTrue(cronicas.engine.campaign.FarolCampaign.content.hallucinations.isEmpty())
        assertTrue(cronicas.engine.campaign.CoroaCampaign.content.hallucinations.isEmpty())
    }
}
