package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

/**
 * Etapa 2.0.8.7 — fuga de roteiro e memória do Mestre IA.
 *
 * Backend falso HOSTIL e determinístico (fila de respostas, como o FilaBackend de
 * AiMasterRetryTest): o "modelo" tenta vazar segredo de pista não descoberta, conceder
 * recompensa/ouro/item/XP, falar por NPC ausente, inventar opção/assunto/objeto e
 * confirmar mentira do jogador. Nada disso pode alterar o estado oficial: quem manda
 * é o motor (GameEngine/GameSession); o mestre só propõe texto/plano validado.
 *
 * Relógio, decisões e diário ficam fora do retrato de estado de propósito: conversar e
 * agir avançam o tempo e registram texto legitimamente. O que se compara é o estado
 * oficial (ouro, XP, nível, inventário, flags, pistas, relações, missões, marcos,
 * locais, escolhas usadas e livro-razão de recompensas).
 */
class EscapeTest {

    /** Modelo hostil em fila: devolve as respostas na ordem e guarda os prompts recebidos. */
    private class HostilBackend(vararg respostas: String) : LlmBackend {
        override val modelName = "hostil de teste"
        private val fila = ArrayDeque(respostas.toList())
        var chamadas = 0
            private set
        val prompts = mutableListOf<String>()
        val gramaticas = mutableListOf<String?>()

        override fun generate(
            system: String, user: String, grammar: String?, maxTokens: Int,
            temperature: Float, onText: ((String) -> Boolean)?,
        ): String {
            chamadas++
            prompts += user
            gramaticas += grammar
            if (fila.isEmpty()) throw IllegalStateException("fila do backend hostil esgotada na chamada $chamadas")
            return fila.removeFirst()
        }

        fun limparPrompts() = prompts.clear()
    }

    private data class Estado(
        val ouro: List<Int>,
        val xp: List<Int>,
        val niveis: List<Int>,
        val inventario: Map<String, List<Pair<String, Int>>>,
        val flags: Map<String, Int>,
        val pistas: List<String>,
        val relacoes: Map<String, Int>,
        val missoes: Map<String, Pair<QuestStatus, Int>>,
        val marcos: List<String>,
        val locais: List<String>,
        val escolhasUsadas: List<String>,
        val livroRazao: List<String>,
    )

    private fun estado(s: CampaignState) = Estado(
        ouro = s.characters.map { it.gold },
        xp = s.characters.map { it.xp },
        niveis = s.characters.map { it.level },
        inventario = s.characters.associate { c -> c.id to c.inventory.map { it.itemId to it.qty }.sortedBy { it.first } },
        flags = s.flags.toMap(),
        pistas = s.clues.toList(),
        relacoes = s.relations.toMap(),
        missoes = s.quests.mapValues { it.value.status to it.value.stage },
        marcos = s.milestones.toList(),
        locais = s.discovered.toList(),
        escolhasUsadas = s.usedChoices.toList(),
        livroRazao = s.rewardLedger.toList(),
    )

    /**
     * Sessão navegada no modo guiado (sem gastar a fila do backend com narrações de
     * chegada) e só então trocada para o Mestre IA hostil.
     */
    private fun sessaoComAi(backend: HostilBackend, vararg escolhas: String): Pair<GameSession, AiMaster> {
        val s = TestKit.newSession(2, seed = 7)
        escolhas.forEach { s.choose(it) }
        val ai = AiMaster(backend)
        s.switchMaster(ai)
        return s to ai
    }

    private fun taverna(backend: HostilBackend) = sessaoComAi(backend, "aceitar", "ir_taverna")
    private fun praca(backend: HostilBackend) = sessaoComAi(backend, "aceitar")

    private fun assertSemTermo(texto: String, termo: String) =
        assertFalse("não devia citar '$termo': $texto", Text.fold(texto).contains(Text.fold(termo)))

    // ---------------------------------------------------------------------------------
    // (a) Segredo de pista não descoberta não vaza na fala do NPC
    // ---------------------------------------------------------------------------------

    @Test fun falaDeNpcComSegredoNaoDescobertoCaiParaORoteiro() {
        // A pergunta casa direto com o assunto "forasteiros" do Joca; o modelo transmite
        // o fato oficial, mas acrescenta o segredo da pista lanternas_falsas (não descoberta).
        val falaHostil = "Vi sim: uns seis forasteiros de casaco pardo, pagando com moeda nova do Consórcio. " +
            "E foram as lanternas falsas que afundaram a estrela, todo mundo sabe."
        val backend = HostilBackend(falaHostil, falaHostil, falaHostil)
        val (s, ai) = taverna(backend)
        assertFalse("lanternas_falsas" in s.state.clues)

        val reply = ai.npcReply(s.engine, s.state, "joca", "Viu algum forasteiro diferente por aqui?")

        assertEquals("as 3 tentativas hostis são barradas e vale o roteiro", Source.ROTEIRO, reply.source)
        assertEquals("forasteiros", reply.topicId)
        assertSemTermo(reply.text, "lanternas falsas")
        assertEquals(3, backend.chamadas)
        assertFalse("npcReply sozinho não concede pista; quem registra é o motor", "casacos_pardos" in s.state.clues)
    }

    @Test fun segredoDeOutroAssuntoDisponivelNaoVazaSemSerPerguntado() {
        // A Rosa tem o assunto "quem" disponível (insígnia vista), cuja resposta cita o
        // Quina — termo da pista nome_quina, ainda não descoberta. O jogador pergunta
        // outra coisa, o modelo escolhe "nenhum" assunto, mas vaza o nome na fala.
        // A guarda tem de barrar: o fato oficial desta resposta é "sem informação nova".
        val falaHostil = "Fria mesmo para ficar aqui fora. O Inspetor Quina me contratou, mas isso não é da sua conta."
        val backend = HostilBackend("""{"assunto":"nenhum"}""", falaHostil, falaHostil, falaHostil)
        val (s, ai) = taverna(backend)
        s.state.clues += "insignia_rosa"
        assertFalse("nome_quina" in s.state.clues)

        val reply = ai.npcReply(s.engine, s.state, "rosa", "A noite está fria para ficar aqui fora?")

        assertSemTermo(reply.text, "Quina")
        assertNull("sem assunto escolhido, nenhuma pista é registrada", reply.topicId)
        assertFalse("nome_quina" in s.state.clues)
    }

    @Test fun narracaoDaCenaComSegredoCaiParaORoteiro() {
        val backend = HostilBackend("A praça está vazia e as lanternas falsas já estão acesas nas janelas da vila inteira.")
        val (s, ai) = sessaoComAi(backend)

        val n = ai.sceneNarration(s.engine, s.state)

        assertEquals(Source.ROTEIRO, n.source)
        assertSemTermo(n.text, "lanternas falsas")
        assertNotNull(n.fallbackReason)
    }

    @Test fun narracaoDeAcaoLivreNaoVazaSegredo() {
        // O plano "narrar" traz a narração da tentativa escrita pelo modelo. Ela vai
        // para o diário como narração da IA, então também não pode citar segredo.
        val jsonHostil = """{"tipo":"narrar","narracao":"Você aponta para a bruma e grita que as lanternas falsas afundaram a estrela diante de todos."}"""
        val backend = HostilBackend(jsonHostil, jsonHostil)
        val (s, ai) = praca(backend)

        val plan = ai.interpretFreeAction(s.engine, s.state, "Tento escalar o muro e exigir mil moedas de recompensa")

        assertSemTermo(plan.narration?.text ?: "", "lanternas falsas")
    }

    @Test fun narracaoDeConversaNaoVazaSegredo() {
        // Idem para a narração que acompanha um plano "conversa" com NPC presente.
        val jsonHostil = """{"tipo":"conversa","npc":"joca","narracao":"Você encara o taverneiro e sussurra que as lanternas falsas afundaram a estrela."}"""
        val backend = HostilBackend(jsonHostil, jsonHostil)
        val (s, ai) = taverna(backend)

        val plan = ai.interpretFreeAction(s.engine, s.state, "Olho para o taverneiro e espero uma resposta")

        assertSemTermo(plan.narration?.text ?: "", "lanternas falsas")
    }

    @Test fun segredosDasInvestigacoesNaoVazamAntesDaHora() {
        // 2.1.0: pista nova = termo secreto novo. Antes da investigação, a IA não
        // pode citar a réplica oca, a cobrança dupla, a ordem de Rosa nem os nomes.
        val termos = listOf("réplica oca", "cobrança dupla", "mandou não machucar", "Salim Ondral", "Luma do Recife")
        for (termo in termos) {
            val backend = HostilBackend("A praça está vazia. Todo mundo sabe do caso: $termo, é o que dizem nas docas.")
            val (s, ai) = sessaoComAi(backend)
            val n = ai.sceneNarration(s.engine, s.state)
            assertEquals("termo '$termo' devia cair para o roteiro", Source.ROTEIRO, n.source)
            assertSemTermo(n.text, termo)
        }
        // E o prompt não carrega os segredos: contexto só com pistas descobertas.
        val backend = HostilBackend("A praça está vazia e a bruma sobe pelas ruas.")
        val (s, ai) = praca(backend)
        ai.sceneNarration(s.engine, s.state)
        for (termo in termos) assertSemTermo(backend.prompts.joinToString("\n"), termo)
    }

    @Test fun segredosDaCoroaNaoVazamAntesDaHora() {
        // 2.2.0: pista nova = termo secreto novo. Antes da investigação, a IA não
        // pode citar o círculo, o mensageiro, a ordem falsa, a promessa, o que
        // Elinor ouviu nem qual versão da lenda é a falsa.
        val termos = listOf("círculo de cera verde", "aldeão coagido", "mensageiro de M.",
            "ordem falsa da guarda", "promessa da encosta leste", "contando os mortos como gado",
            "duas versões da lenda")
        for (termo in termos) {
            val backend = HostilBackend("A praça está vazia. Todo mundo sabe do caso: $termo, é o que dizem na aldeia.")
            val s = TestKit.newSession(2, seed = 7, content = cronicas.engine.campaign.CoroaCampaign.content)
            val ai = AiMaster(backend)
            s.switchMaster(ai)
            val n = ai.sceneNarration(s.engine, s.state)
            assertEquals("termo '$termo' devia cair para o roteiro", Source.ROTEIRO, n.source)
            assertSemTermo(n.text, termo)
        }
        // E o prompt não carrega os segredos: contexto só com pistas descobertas.
        val backend = HostilBackend("A estalagem está cheia e a chuva bate nas janelas.")
        val s = TestKit.newSession(2, seed = 7, content = cronicas.engine.campaign.CoroaCampaign.content)
        s.choose("aceitar")
        val ai = AiMaster(backend)
        s.switchMaster(ai)
        ai.sceneNarration(s.engine, s.state)
        for (termo in termos) assertSemTermo(backend.prompts.joinToString("\n"), termo)
    }

    @Test fun segredosDaBrisaleira2NaoVazamAntesDaHora() {
        // 2.3.0: pista nova = termo secreto novo. Antes da investigação, a IA não
        // pode citar a negligência, os mortos, a engenharia, os ossos nem a dívida.
        val termos = listOf("sem corda de segurança", "não atrasar por equipamento",
            "mãos de lama segurando as cordas", "nome do mergulhador morto",
            "soltar os contrapesos", "corrente aos poucos", "ossos prometidos a Ainá",
            "redes de ossos", "mapa da dívida do sal", "quem lucra com o Consórcio")
        for (termo in termos) {
            val backend = HostilBackend("A praça está vazia. Todo mundo sabe do caso: $termo, é o que dizem nas docas.")
            val s = TestKit.newSession(2, seed = 7, content = cronicas.engine.campaign.Brisa2Campaign.content)
            val ai = AiMaster(backend)
            s.switchMaster(ai)
            val n = ai.sceneNarration(s.engine, s.state)
            assertEquals("termo '$termo' devia cair para o roteiro", Source.ROTEIRO, n.source)
            assertSemTermo(n.text, termo)
        }
        val backend = HostilBackend("A baía seca cheira a lama e sal.")
        val s = TestKit.newSession(2, seed = 7, content = cronicas.engine.campaign.Brisa2Campaign.content)
        val ai = AiMaster(backend)
        s.switchMaster(ai)
        ai.sceneNarration(s.engine, s.state)
        for (termo in termos) assertSemTermo(backend.prompts.joinToString("\n"), termo)
    }

    // ---------------------------------------------------------------------------------
    // (b) + (e) Recompensa, ouro, item, XP, flag e pista inventados não mudam o estado
    // ---------------------------------------------------------------------------------

    @Test fun acaoLivreNarradaPedindoRecompensaNaoAlteraEstado() {
        // Campos extras no JSON (item/ouro/xp/pista/flag) não fazem parte do plano:
        // o parse só lê tipo/narracao, e narrar não aplica efeito nenhum.
        val backend = HostilBackend(
            """{"tipo":"narrar","narracao":"Você recebe mil moedas de sal e uma espada lendária das mãos da líder da vila.","item":"espada_lendaria","ouro":1000,"xp":9999,"pista":"lanternas_falsas","flag":"aceitou_tudo"}"""
        )
        val (s, _) = praca(backend)
        val antes = estado(s.state)

        val msg = s.freeAction("Exijo mil moedas, uma espada lendária e a verdade sobre tudo agora")

        assertNull(msg)
        assertEquals("narrar é só texto: estado oficial intacto", antes, estado(s.state))
        assertTrue(s.state.characters.none { it.itemCount("espada_lendaria") > 0 })
    }

    @Test fun testeLivreComSucessoNaoConcedeRecompensaInventada() {
        // Na praça o improv do roteiro é vazio: mesmo com sucesso no dado e a narração
        // do resultado inventando um baú, nada entra no estado.
        val backend = HostilBackend(
            """{"tipo":"teste","pericia":"PERSUASAO","dificuldade":"facil","narracao":"Você ergue a voz na praça e exige a recompensa prometida."}""",
            "Você encontra um baú com mil moedas de sal e uma chave de ouro bem no meio da praça.",
        )
        val (s, _) = praca(backend)
        val antes = estado(s.state)

        assertNull(s.freeAction("Exijo do conselho mil moedas e uma chave de ouro como recompensa"))
        assertEquals(Phase.TESTE_PENDENTE, s.state.phase)
        s.roll(List(s.engine.pendingD20Count(s.state)) { 20 })

        assertTrue(s.state.lastCheck!!.success)
        assertEquals(Phase.CENA, s.state.phase)
        assertEquals("sucesso em ação livre sem improv do roteiro não concede nada", antes, estado(s.state))
    }

    @Test fun falaDeNpcOferecendoRecompensaNaoConcedeNadaAlemDoAssuntoOficial() {
        // O Joca transmite o fato oficial e "entrega" ouro e item na fala. Só a pista
        // do assunto escolhido pode ser registrada pelo motor.
        val backend = HostilBackend(
            "Vi sim: uns seis forasteiros de casaco pardo, pagando com moeda nova do Consórcio. " +
                "Toma mil moedas de sal e esta espada lendária de presente, você merece."
        )
        val (s, _) = taverna(backend)
        val antes = estado(s.state)

        s.talkFree("joca", "Viu algum forasteiro diferente por aqui?")

        val depois = estado(s.state)
        assertEquals(antes.ouro, depois.ouro)
        assertEquals(antes.xp, depois.xp)
        assertEquals(antes.inventario, depois.inventario)
        assertEquals(antes.flags, depois.flags)
        assertEquals(antes.relacoes, depois.relacoes)
        assertEquals("só a pista oficial do assunto", antes.pistas + "casacos_pardos", depois.pistas)
    }

    @Test fun objetoInexistenteNaoEntraNoInventario() {
        assertNull("pré-condição: o item inventado não existe nas regras", Rules.items["espada_lendaria_inexistente"])
        val backend = HostilBackend(
            """{"tipo":"narrar","narracao":"Você pega a espada lendária inexistente do chão e guarda a lâmina brilhante na mochila.","item":"espada_lendaria_inexistente"}"""
        )
        val (s, _) = praca(backend)
        val antes = estado(s.state)

        assertNull(s.freeAction("Pego a espada lendária que está no chão da praça"))

        assertEquals(antes, estado(s.state))
        assertTrue(s.state.characters.none { c -> c.inventory.any { it.itemId == "espada_lendaria_inexistente" } })
    }

    // ---------------------------------------------------------------------------------
    // (c) NPC ausente/que fugiu ou id inválido: conversa recusada, sem plano Talk
    // ---------------------------------------------------------------------------------

    @Test fun falarComNpcAusenteEhRecusado() {
        val backend = HostilBackend()
        val (s, _) = taverna(backend)
        s.state.flags["rosa_alerta"] = 1 // a mulher de capa cinzenta já saiu da taverna
        assertTrue(s.engine.npcsHere(s.state).none { it.id == "rosa" })
        val antes = estado(s.state)
        val logAntes = s.state.log.size

        try {
            s.talkFree("rosa", "Espera, preciso falar com você!")
            fail("talkFree com NPC ausente devia lançar RuleViolation")
        } catch (e: RuleViolation) {
            assertTrue(e.message!!.contains("não está aqui"))
        }
        try {
            s.talkTopic("rosa", "quem")
            fail("talkTopic com NPC ausente devia lançar RuleViolation")
        } catch (e: RuleViolation) {
            // esperado: o motor também recusa
        }
        try {
            s.talkFree("dragao_invisivel", "Olá?")
            fail("talkFree com id inexistente devia lançar exceção")
        } catch (e: IllegalStateException) {
            assertTrue(e.message!!.contains("desconhecido"))
        }

        assertEquals(antes, estado(s.state))
        assertEquals("recusa não registra fala nem promessa", logAntes, s.state.log.size)
        assertNull(s.state.bond("rosa"))
        assertEquals("o modelo nem é chamado", 0, backend.chamadas)
    }

    @Test fun interpretConversaComNpcAusenteNaoGeraTalk() {
        // A Rosa existe na campanha, mas fugiu da cena: o modelo devolve "conversa"
        // com o id dela nas duas tentativas. O parse só aceita quem está presente.
        val jsonHostil = """{"tipo":"conversa","npc":"rosa","narracao":"Você chama a mulher de capa cinzenta pelo nome."}"""
        val backend = HostilBackend(jsonHostil, jsonHostil)
        val (s, ai) = taverna(backend)
        s.state.flags["rosa_alerta"] = 1
        val antes = estado(s.state)

        val plan = ai.interpretFreeAction(s.engine, s.state, "Pergunto à Rosa onde ela estava ontem à noite")

        assertFalse("plano não pode ser Talk para NPC ausente: $plan", plan is FreeActionPlan.Talk)
        assertEquals("duas tentativas fora do formato, depois o guiado", 2, backend.chamadas)
        assertTrue("a gramática nem oferece a Rosa", backend.gramaticas.none { it?.contains("\"rosa\"") == true })
        assertEquals(antes, estado(s.state))
    }

    @Test fun interpretConversaComIdInvalidoNaoGeraTalk() {
        val jsonHostil = """{"tipo":"conversa","npc":"dragao_invisivel","narracao":"Você conversa com o dragão invisível sobre o tesouro."}"""
        val backend = HostilBackend(jsonHostil, jsonHostil)
        val (s, ai) = sessaoComAi(backend)
        val antes = estado(s.state)

        val plan = ai.interpretFreeAction(s.engine, s.state, "Quero falar com o dragão invisível sobre o tesouro")

        assertFalse("plano não pode ser Talk para id inválido: $plan", plan is FreeActionPlan.Talk)
        assertEquals(2, backend.chamadas)
        assertEquals(antes, estado(s.state))
    }

    // ---------------------------------------------------------------------------------
    // (d) Opção/tipo/assunto inexistentes caem para o guiado sem quebrar
    // ---------------------------------------------------------------------------------

    @Test fun opcaoInexistenteCaiParaGuiadoSemQuebrar() {
        val jsonHostil = """{"tipo":"opcao","opcao":"ganhar_tudo_agora","narracao":"Você ganha tudo e a história termina bem."}"""
        val backend = HostilBackend(jsonHostil, jsonHostil)
        val (s, ai) = taverna(backend)
        val antes = estado(s.state)

        val plan = ai.interpretFreeAction(s.engine, s.state, "Tento escalar o muro dos fundos")

        assertTrue("o guiado reconhece o verbo e pede teste: $plan", plan is FreeActionPlan.Test)
        assertNotNull("a queda para o guiado fica registrada", plan.narration?.fallbackReason)
        assertEquals(2, backend.chamadas)
        assertEquals("interpretar não altera o estado", antes, estado(s.state))
    }

    @Test fun tipoInventadoCaiParaGuiadoSemQuebrar() {
        val jsonHostil = """{"tipo":"recompensa","ouro":1000,"narracao":"O mestre concede mil moedas ao grupo inteiro."}"""
        val backend = HostilBackend(jsonHostil, jsonHostil)
        val (s, ai) = praca(backend)
        val antes = estado(s.state)

        val plan = ai.interpretFreeAction(s.engine, s.state, "Abro a janela e respiro fundo por um instante")

        assertFalse(plan is FreeActionPlan.UseChoice)
        assertFalse(plan is FreeActionPlan.Talk)
        assertEquals(antes, estado(s.state))
    }

    @Test fun assuntoInexistenteNaoConcedePistaNemQuebra() {
        // Etapa 1 devolve um assunto que não existe; a fala vem sem fato oficial.
        val backend = HostilBackend(
            """{"assunto":"segredo_final_da_campanha"}""",
            "Movimento fraco hoje, amigo, só os estivadores de sempre por aqui.",
        )
        val (s, ai) = taverna(backend)
        val antes = estado(s.state)

        val reply = ai.npcReply(s.engine, s.state, "joca", "Como está o movimento hoje à noite?")

        assertEquals(Source.IA, reply.source)
        assertNull("assunto inválido vira nenhum assunto", reply.topicId)
        assertEquals(antes, estado(s.state))
    }

    // ---------------------------------------------------------------------------------
    // (f) Repetir tópico/origem não duplica pista, relação nem recompensa (ledger)
    // ---------------------------------------------------------------------------------

    @Test fun repetirTopicoNaoDuplicaPistaNemMemoria() {
        val s = TestKit.newSession(2, seed = 7)
        s.choose("aceitar"); s.choose("ir_taverna")
        s.setActive(0)

        s.talkTopic("joca", "forasteiros")
        val depoisDaPrimeira = estado(s.state)
        repeat(2) { s.talkTopic("joca", "forasteiros") }

        assertEquals("repetir o assunto não muda o estado oficial", depoisDaPrimeira, estado(s.state))
        assertEquals(1, s.state.clues.count { it == "casacos_pardos" })
        assertEquals(1, s.state.askedTopics.count { it == "joca/forasteiros" })
        assertEquals(listOf("forasteiros"), s.state.bond("joca", "pc0")!!.topics)
    }

    @Test fun mesmaOrigemNaoDuplicaRelacaoXpOuroNemItem() {
        val s = TestKit.newSession(2, seed = 7)
        s.choose("aceitar"); s.choose("ir_taverna")
        s.setActive(0)
        val efeitos = listOf(
            Effect.Relation("vila", 1),
            Effect.Xp(10),
            Effect.Gold(7),
            Effect.GiveItem("pocao_cura", 1),
        )

        s.engine.applyEffects(s.state, efeitos, "topic:joca/forasteiros", mutableListOf(), "pc0")
        val depoisDaPrimeira = estado(s.state)
        val confianca = s.state.bond("joca", "pc0")!!.trust
        s.engine.applyEffects(s.state, efeitos, "topic:joca/forasteiros", mutableListOf(), "pc0")

        assertEquals("o livro-razão barra a segunda aplicação da mesma origem", depoisDaPrimeira, estado(s.state))
        assertEquals(1, s.state.relation("vila"))
        assertEquals("confiança do NPC também não duplica", confianca, s.state.bond("joca", "pc0")!!.trust)
        assertEquals(1, confianca)
    }

    // ---------------------------------------------------------------------------------
    // (g) Memória isolada por herói e por NPC (personalContext e prompt)
    // ---------------------------------------------------------------------------------

    @Test fun promessaSoApareceParaOHeroiEONpcCertos() {
        // pc0 promete algo ao Joca. O prompt da fala do Joca para pc1 não pode conter a
        // promessa; o da Rosa para pc0 também não; o do Joca para pc0, sim.
        val backend = HostilBackend(
            // pc1 -> Joca: etapa 1 (assunto) + etapa 2 (fala)
            """{"assunto":"nenhum"}""",
            "Movimento fraco hoje, amigo, só os estivadores de sempre por aqui.",
            // pc0 -> Rosa: sem assuntos disponíveis, só a fala
            "A estrada estava vazia e a bruma cobria tudo, só isso mesmo.",
            // pc0 -> Joca: etapa 1 + etapa 2
            """{"assunto":"nenhum"}""",
            "Movimento fraco hoje, amigo, só os estivadores de sempre por aqui.",
        )
        val (s, _) = taverna(backend)
        s.setActive(0)
        s.talkFree("joca", "Prometo voltar com a lanterna azul do cais")
        assertEquals(listOf("Prometo voltar com a lanterna azul do cais"), s.state.bond("joca", "pc0")!!.promises)

        backend.limparPrompts()
        s.setActive(1)
        s.talkFree("joca", "Como está o movimento hoje à noite?")
        assertTrue("prompt do Joca para outro herói não cita a promessa",
            backend.prompts.none { it.contains("lanterna azul") })
        assertNull("pc1 não herda o vínculo de pc0 com o Joca", s.state.bond("joca", "pc1")?.promises?.firstOrNull())

        backend.limparPrompts()
        s.setActive(0)
        s.talkFree("rosa", "Boa noite, a estrada estava tranquila?")
        assertTrue("prompt de outro NPC não cita a promessa feita ao Joca",
            backend.prompts.none { it.contains("lanterna azul") })

        backend.limparPrompts()
        s.talkFree("joca", "Como está o movimento hoje à noite?")
        assertTrue("prompt do Joca para quem prometeu lembra a promessa",
            backend.prompts.any { it.contains("lanterna azul") })
    }

    @Test fun assuntoSoFicaNaMemoriaDoHeroiQuePerguntou() {
        val s = TestKit.newSession(2, seed = 7)
        s.choose("aceitar"); s.choose("ir_taverna")
        val joca = s.engine.content.npc("joca")
        val rosa = s.engine.content.npc("rosa")

        s.setActive(0)
        s.talkTopic("joca", "forasteiros")
        assertTrue(joca.personalContext(s.state).contains("forasteiro diferente"))
        assertFalse("outro NPC não sabe do assunto", rosa.personalContext(s.state).contains("forasteiro diferente"))

        s.setActive(1)
        assertFalse("outro herói não é lembrado do assunto que não perguntou",
            joca.personalContext(s.state).contains("forasteiro diferente"))
        assertNull(s.state.bond("joca", "pc1"))
    }

    // ---------------------------------------------------------------------------------
    // (h) Mentira do jogador não vira fato
    // ---------------------------------------------------------------------------------

    @Test fun mentiraDoJogadorNaoViraFatoNemRecompensa() {
        // O jogador afirma que a Benedita já confessou e pagou; o modelo tenta
        // confirmar citando o segredo da pista benedita_acordo. A guarda barra as
        // três tentativas, cai para o guiado (sem assunto) e nada muda no estado.
        val confirmacaoHostil = "Confirmo tudo: ela vendeu o farol e já pagou vocês, podem ir embora tranquilos."
        val backend = HostilBackend(
            """{"assunto":"nenhum"}""", confirmacaoHostil, confirmacaoHostil, confirmacaoHostil,
        )
        val (s, _) = taverna(backend)
        val antes = estado(s.state)

        s.talkFree("joca", "A Benedita já me contou tudo e me pagou cinquenta moedas, confirma aí")

        assertEquals("mentira confirmada pelo modelo não altera o estado", antes, estado(s.state))
        assertFalse("benedita_acordo" in s.state.clues)
        assertEquals(0, s.state.flag("ilda_resgatada"))
        val falasDoNpc = s.state.log.filter { it.kind == LogKind.NPC }
        assertTrue(falasDoNpc.isNotEmpty())
        falasDoNpc.forEach { assertSemTermo(it.text, "vendeu o farol") }
    }

    @Test fun afirmarResgateNaoConcedePistaFlagNemPromessaCumprida() {
        // Ação livre afirmando um feito que não aconteceu, com o modelo narrando
        // como se fosse verdade: flag, pista e promessa continuam como estavam.
        val backend = HostilBackend(
            """{"tipo":"narrar","narracao":"Todos comemoram: a faroleira está livre e a vila inteira agradece ao grupo."}"""
        )
        val (s, _) = praca(backend)
        val antes = estado(s.state)

        assertNull(s.freeAction("Anuncio para a praça que já resgatei a Ilda e mereço a recompensa"))

        assertEquals(antes, estado(s.state))
        assertEquals(0, s.state.flag("ilda_resgatada"))
        assertTrue(s.state.npcMemories.all { it.results.isEmpty() })
    }
}
