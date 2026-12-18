package cronicas.engine

/*
 * O MESTRE só produz texto e propostas. Ele nunca altera o CampaignState:
 * quem valida e aplica qualquer coisa é o GameEngine.
 */

/** Interface do modelo de linguagem local (implementada via JNI/llama.cpp no Android e no teste de host). */
interface LlmBackend {
    val modelName: String
    /** Gera texto. Lança exceção em caso de falha. `onText` recebe pedaços; devolver false interrompe. */
    fun generate(system: String, user: String, grammar: String?, maxTokens: Int, temperature: Float, onText: ((String) -> Boolean)? = null): String
}

data class Narration(val text: String, val source: Source, val fallbackReason: String? = null)

sealed class FreeActionPlan {
    abstract val narration: Narration?
    data class UseChoice(val choiceId: String, override val narration: Narration?) : FreeActionPlan()
    data class Test(val skill: Skill?, val attr: Attr?, val tier: Rules.Dificuldade, val reason: String, override val narration: Narration?) : FreeActionPlan()
    data class Talk(val npcId: String, override val narration: Narration?) : FreeActionPlan()
    data class Narrate(override val narration: Narration) : FreeActionPlan()
    data class NotUnderstood(val message: String) : FreeActionPlan() { override val narration: Narration? = null }
}

data class NpcReply(val text: String, val topicId: String?, val source: Source, val fallbackReason: String? = null)

interface GameMaster {
    val mode: DmMode
    val label: String
    fun sceneNarration(e: GameEngine, s: CampaignState, onPartial: ((String) -> Unit)? = null): Narration
    fun outcomeNarration(e: GameEngine, s: CampaignState, facts: GameEvent.OutcomeFacts, roll: CheckResult?, onPartial: ((String) -> Unit)? = null): Narration
    fun interpretFreeAction(e: GameEngine, s: CampaignState, text: String): FreeActionPlan
    fun npcReply(e: GameEngine, s: CampaignState, npcId: String, playerText: String, onPartial: ((String) -> Unit)? = null): NpcReply
}

// =====================================================================================
// Mestre guiado: roteiro pronto + interpretação simples por palavras-chave. Sem IA.
// =====================================================================================
class GuidedMaster : GameMaster {
    override val mode = DmMode.GUIADO
    override val label = "Mestre guiado (roteiro pronto)"

    override fun sceneNarration(e: GameEngine, s: CampaignState, onPartial: ((String) -> Unit)?) =
        Narration(buildString {
            if (!e.describeFull) e.content.returnMemory(s)?.let {
                append("Vocês já estiveram aqui. $it\n\n")
            }
            val entry = e.entryText(s)
            if (entry.isNotBlank() && !e.describeFull) append("${s.clockLabel}\n\n")
            append(entry)
        }, Source.ROTEIRO)

    override fun outcomeNarration(e: GameEngine, s: CampaignState, facts: GameEvent.OutcomeFacts, roll: CheckResult?, onPartial: ((String) -> Unit)?): Narration {
        if (facts.freeAction) {
            val t = if (facts.success == true) "Sua tentativa dá certo: ${facts.actionLabel.lowercase()} funciona como você queria, ainda que sem mudar o rumo da história."
            else "Sua tentativa não dá certo desta vez. A situação continua como estava."
            return Narration(t, Source.ROTEIRO)
        }
        return Narration(facts.text, Source.ROTEIRO)
    }

    private val verbSkills = listOf(
        Skill.ATLETISMO to listOf("escalar", "nadar", "empurrar", "saltar", "pular", "carregar", "forcar", "arrombar porta", "subir"),
        Skill.ACROBACIA to listOf("equilibr", "pirueta", "rolar", "esquivar", "acrobacia"),
        Skill.FURTIVIDADE to listOf("esconder", "escondid", "furtiv", "sorrateir", "esgueir", "silencio"),
        Skill.LADINAGEM to listOf("fechadura", "cadeado", "gazua", "armadilha", "roubar", "bater carteira"),
        Skill.INVESTIGACAO to listOf("investig", "examinar", "procurar", "vasculh", "revistar", "analisar", "ler"),
        Skill.ARCANISMO to listOf("magia", "arcan", "runa", "feitico", "encanto", "sobrenatural"),
        Skill.HISTORIA to listOf("lembrar", "historia", "lenda", "antig"),
        Skill.PERCEPCAO to listOf("olhar", "observar", "escutar", "ouvir", "vigiar", "notar", "perceber"),
        Skill.SOBREVIVENCIA to listOf("rastre", "pegada", "mare", "clima", "orientar", "caçar", "cacar"),
        Skill.MEDICINA to listOf("curar", "ferid", "tratar", "enfaixar", "medic"),
        Skill.PERSPICACIA to listOf("mentindo", "intenc", "confia", "sincer", "desconfi"),
        Skill.PERSUASAO to listOf("convenc", "persuad", "pedir", "negociar", "acalmar", "argument"),
        Skill.ENGANACAO to listOf("mentir", "enganar", "blefar", "disfarc", "fingir"),
        Skill.INTIMIDACAO to listOf("ameac", "intimid", "assustar", "gritar"),
    )

    private fun words(t: String) = Text.fold(t).split(Regex("[^a-z0-9çãõáéíóú]+")).filter { it.length > 2 }

    override fun interpretFreeAction(e: GameEngine, s: CampaignState, text: String): FreeActionPlan {
        val f = Text.fold(text)
        val w = words(text).toSet()
        // 1) bate com alguma opção disponível?
        val best = e.choiceViews(s).filter { it.available }.map { v ->
            val kws = (v.choice.keywords + words(v.choice.label)).map { Text.fold(it) }
            v to kws.count { k -> if (k.contains(' ')) f.contains(k) else w.any { it.startsWith(k) || k.startsWith(it) && it.length >= 4 } }
        }.filter { it.second > 0 }.maxByOrNull { it.second }
        if (best != null) return FreeActionPlan.UseChoice(best.first.choice.id,
            Narration("O mestre guiado entende isso como: \"${best.first.choice.label}\".", Source.ROTEIRO))
        // 2) fala com alguém presente?
        e.npcsHere(s).firstOrNull { n -> Text.fold(n.name).split(" ").any { it.length > 2 && f.contains(it) } }?.let {
            return FreeActionPlan.Talk(it.id, Narration("Você se dirige a ${it.name}.", Source.ROTEIRO))
        }
        // 3) verbo que sugere uma perícia
        verbSkills.firstOrNull { (_, ks) -> ks.any { f.contains(it) } }?.let { (sk, _) ->
            return FreeActionPlan.Test(sk, null, Rules.Dificuldade.MEDIA, text.take(80),
                Narration("O mestre guiado pede um teste de ${sk.nome} (dificuldade média). Uma ação livre pode render pequenas vantagens, mas não substitui as opções da cena.", Source.ROTEIRO))
        }
        return FreeActionPlan.NotUnderstood("O mestre guiado não reconheceu essa ação. Tente usar verbos como investigar, convencer, esconder, escalar — ou escolha uma das sugestões.")
    }

    override fun npcReply(e: GameEngine, s: CampaignState, npcId: String, playerText: String, onPartial: ((String) -> Unit)?): NpcReply {
        val npc = e.content.npc(npcId)
        // Mesmo casamento do Mestre IA: pelo menos duas palavras de conteúdo, sem empate.
        // Com uma palavra só, um "para" solto ("a noite está fria para ficar aqui fora")
        // casava com "Para quem você trabalha?" e a Rosa revelava o Quina sem ser perguntada.
        val topic = Prompts.matchTopic(e.availableTopics(s, npc), playerText)
        return if (topic != null) NpcReply(topic.answer, topic.id, Source.ROTEIRO)
        else NpcReply("(${npc.name} não entende bem a pergunta. No modo guiado, escolha um dos assuntos da lista.)", null, Source.ROTEIRO)
    }
}

// =====================================================================================
// Mestre IA local
// =====================================================================================
class AiMaster(private val llm: LlmBackend, private val fallback: GuidedMaster = GuidedMaster()) : GameMaster {
    override val mode = DmMode.IA
    override val label get() = "Mestre IA local (${llm.modelName})"
    var lastError: String? = null
        private set

    private fun safe(reason: String, block: () -> Narration, fb: () -> Narration): Narration = try {
        block().also { lastError = null }
    } catch (t: Throwable) {
        lastError = "$reason: ${t.message ?: t.javaClass.simpleName}"
        fb().copy(fallbackReason = lastError)
    }

    override fun sceneNarration(e: GameEngine, s: CampaignState, onPartial: ((String) -> Unit)?): Narration = safe("narração da cena", {
        val facts = e.entryText(s)
        val user = Prompts.context(e, s) + "\nCENA ATUAL: ${e.scene(s).title}\nFATOS DA CENA (use apenas isto, sem inventar pistas):\n$facts\n\n" +
            "TAREFA: Conte a cena em até quatro frases, com ritmo: uma frase curta que fisga, depois o detalhe concreto (som, cheiro, gesto). Comece pelo acontecimento principal e diga onde o grupo está. Identifique quem fala, preserve o pedido ou aviso e deixe a fala de quem está presente soar como gente, com a pontuação dela. " +
            "Se uma memória do grupo esclarecer o retorno ao local, mencione-a brevemente como lembrança. Respeite quem está presente agora. Não revele caminhos alternativos nem liste opções."
        val out = gen(e, user, null, 220, 0.55f, onPartial)
        Narration(SpoilerGuard.check(e, s, Prompts.polish(out, Prompts.recentNarration(s), Prompts.speakerNames(e, s), Prompts.playerLines(s) + e.scene(s).title), facts), Source.IA)
    }, { fallback.sceneNarration(e, s) })

    override fun outcomeNarration(e: GameEngine, s: CampaignState, facts: GameEvent.OutcomeFacts, roll: CheckResult?, onPartial: ((String) -> Unit)?): Narration = safe("narração do resultado", {
        val result = when (facts.success) { true -> "SUCESSO"; false -> "FALHA"; null -> "sem teste" }
        val rollTxt = roll?.let { "O dado já foi rolado: ${it.characterName} tirou ${it.total} contra CD ${it.dc}. Resultado: $result. Este resultado é definitivo." } ?: ""
        val user = Prompts.context(e, s) + "\nCENA ATUAL: ${e.scene(s).title}\n" +
            (if (facts.freeAction) "AÇÃO LIVRE DO JOGADOR: \"${facts.playerText}\"\n" else "AÇÃO: ${facts.actionLabel}\n") +
            "$rollTxt\n" +
            (if (facts.freeAction) "FATOS: a tentativa ${if (facts.success == true) "funciona" else "não funciona"}. Ela não revela pistas novas nem dá itens.\n"
            else "FATOS DO RESULTADO (obrigatórios, não contradiga):\n${facts.text}\n") +
            "\nTAREFA: Na primeira frase, diga o que o personagem conseguiu ou o que impediu a ação, com o peso do momento (frase curta se foi por pouco ou se doeu). Em seguida, explique a consequência concreta e preserve as pistas. Respeite os fatos. Não invente pistas, itens, nomes novos ou recompensas. Não mencione números."
        val out = gen(e, user, null, 160, 0.5f, onPartial)
        Narration(SpoilerGuard.check(e, s, Prompts.polish(out, Prompts.recentNarration(s), Prompts.speakerNames(e, s), Prompts.playerLines(s) + e.scene(s).title), facts.text + " " + e.sceneText(s)), Source.IA)
    }, { fallback.outcomeNarration(e, s, facts, roll) })

    override fun interpretFreeAction(e: GameEngine, s: CampaignState, text: String): FreeActionPlan = try {
        val choices = e.choiceViews(s).filter { it.available }
        val npcs = e.npcsHere(s)
        // Fala dirigida a alguém presente vai direto para a conversa (a IA escreve a resposta do personagem).
        Prompts.addressedNpc(npcs, text)?.let { return FreeActionPlan.Talk(it.id, null) }
        val user = Prompts.context(e, s) + "\nCENA ATUAL: ${e.scene(s).title}\nFATOS DA CENA: ${e.sceneText(s)}\n" +
            "OPÇÕES DA CENA (id: descrição):\n" + choices.joinToString("\n") { "${it.choice.id}: ${it.choice.label}" } +
            (if (npcs.isNotEmpty()) "\nPERSONAGENS PRESENTES (id: nome, papel): " + npcs.joinToString("; ") { "${it.id}: ${it.name}, ${it.role}" } else "") +
            "\nPERÍCIAS: " + Skill.entries.joinToString(", ") { it.name } +
            "\n\nO JOGADOR ${s.activeCharacter.name} QUER FAZER: \"${text.take(300)}\"\n\n" +
            "TAREFA: Decida como o mestre trata essa ação e responda só com JSON.\n" +
            "- Se for praticamente uma das OPÇÕES, use tipo \"opcao\" com o id.\n" +
            "- Se for falar com um personagem presente, use tipo \"conversa\" com o id dele.\n" +
            "- Se for arriscada ou incerta, use tipo \"teste\" com a perícia adequada e a dificuldade (facil, media, dificil, muito_dificil).\n" +
            "- Se for só descrição ou interpretação sem risco, use tipo \"narrar\".\n" +
            "Exemplos: \"pergunto ao guarda onde fica o porto\" → conversa com o guarda; \"tento pular o muro\" → teste ATLETISMO media; " +
            "\"procuro marcas no chão\" → teste INVESTIGACAO; \"abraço meu amigo\" → narrar; uma frase igual a uma opção → opcao.\n" +
            "Em \"narracao\", escreva 1 ou 2 frases descrevendo a TENTATIVA, sem dizer se deu certo."
        // O modelo pequeno às vezes devolve JSON fora do formato ou narração que a limpeza apaga.
        // Uma segunda tentativa, mais fria, resolve a maior parte sem afrouxar nenhuma guarda:
        // o plano continua precisando passar pelo parse e pela limpeza antes de valer.
        var lastFailure: Throwable? = null
        var polished: FreeActionPlan? = null
        for (temp in listOf(0.2f, 0.05f)) {
            try {
                val raw = gen(e, user, Prompts.actionGrammar(choices.map { it.choice.id }, npcs.map { it.id }), 220, temp, null)
                val plan = Prompts.parseAction(raw, choices.map { it.choice.id }.toSet(), npcs.map { it.id }.toSet())
                    ?: throw IllegalStateException("resposta fora do formato")
                polished = polishPlan(e, s, plan, text)
                lastError = null
                break
            } catch (t: Throwable) {
                lastFailure = t
            }
        }
        polished ?: throw lastFailure ?: IllegalStateException("resposta fora do formato")
    } catch (t: Throwable) {
        lastError = "interpretação da ação: ${t.message ?: t.javaClass.simpleName}"
        when (val p = fallback.interpretFreeAction(e, s, text)) {
            is FreeActionPlan.UseChoice -> p.copy(narration = p.narration?.copy(fallbackReason = lastError))
            is FreeActionPlan.Test -> p.copy(narration = p.narration?.copy(fallbackReason = lastError))
            is FreeActionPlan.Talk -> p.copy(narration = p.narration?.copy(fallbackReason = lastError))
            else -> p
        }
    }

    /**
     * A narração da tentativa passa pela mesma limpeza das outras: sem eco da fala do jogador, sem "Nome:" solto,
     * sem frase cortada. Se não sobrar nada, a ação segue sem essa frase (ou, numa ação só de descrição, cai no roteiro).
     */
    private fun polishPlan(e: GameEngine, s: CampaignState, plan: FreeActionPlan, text: String): FreeActionPlan {
        fun p(n: Narration?): Narration? = n?.let {
            runCatching {
                // A narração da tentativa também passa pelo SpoilerGuard, como cena/resultado/fala:
                // sem isso o modelo podia anunciar um segredo não descoberto na frase da ação livre.
                // Barrada, a frase some (o plano segue); numa ação só de descrição, cai no roteiro.
                val polished = Prompts.polish(it.text, Prompts.recentNarration(s), Prompts.speakerNames(e, s), listOf(text) + Prompts.playerLines(s))
                it.copy(text = SpoilerGuard.check(e, s, polished, e.sceneText(s)))
            }.getOrNull()
        }
        return when (plan) {
            is FreeActionPlan.UseChoice -> plan.copy(narration = p(plan.narration))
            is FreeActionPlan.Test -> plan.copy(narration = p(plan.narration))
            is FreeActionPlan.Talk -> plan.copy(narration = p(plan.narration))
            is FreeActionPlan.Narrate -> FreeActionPlan.Narrate(p(plan.narration) ?: throw IllegalStateException("narração vazia após a limpeza"))
            is FreeActionPlan.NotUnderstood -> plan
        }
    }

    override fun npcReply(e: GameEngine, s: CampaignState, npcId: String, playerText: String, onPartial: ((String) -> Unit)?): NpcReply = try {
        val npc = e.content.npc(npcId)
        val topics = e.availableTopics(s, npc)
        val who = "VOCÊ INTERPRETA: ${npc.name}, ${npc.role}. ${npc.description}\nPERSONALIDADE: ${npc.persona}\n" + Prompts.publicMotivation(e, s, npc)
        val said = "${s.activeCharacter.name} DIZ A ${npc.name.uppercase()}: \"${playerText.take(300)}\"\n"
        // Etapa 1: escolher qual informação oficial a pergunta toca, se alguma. Pergunta que
        // repete as palavras do assunto ("algum forasteiro diferente?") casa direto, sem gastar
        // o modelo pequeno numa escolha que o motor já sabe fazer; o modelo só decide o ambíguo.
        var topic: Topic? = Prompts.matchTopic(topics, playerText)
        if (topic == null && topics.isNotEmpty()) {
            val user1 = Prompts.context(e, s, dialogue = true) + "\n" + who + "ASSUNTOS QUE ${npc.name.uppercase()} CONHECE:\n" +
                topics.joinToString("\n") { "- ${it.id}: ${it.question}" } + "\n\n" + said +
                "\nTAREFA: A fala do jogador pergunta ou toca em algum desses assuntos? Responda só com JSON: o id do assunto mais próximo, ou \"nenhum\" se não tiver relação."
            val raw1 = gen(e, user1, Prompts.topicGrammar(topics.map { it.id }), 24, 0.1f, null)
            topic = Prompts.field(raw1, "assunto")?.let { id -> topics.firstOrNull { it.id == id } }
        }
        // Etapa 2: a fala, baseada apenas no fato oficial escolhido.
        val fact = topic?.let { "O QUE ${npc.name.uppercase()} RESPONDE (fato oficial, diga com suas palavras, sem acrescentar segredos): ${it.answer}\n" }
            ?: "${npc.name.uppercase()} NÃO TEM INFORMAÇÃO NOVA sobre isso: responda no personagem, de forma breve, sem inventar fatos sobre o mistério.\n"
        val user2 = Prompts.context(e, s, dialogue = true) + "\n" + who + npc.personalContext(s) + said + fact +
            "\nTAREFA: Escreva só a fala de ${npc.name}, em primeira pessoa, 1 a 3 frases, no jeito do personagem. Comece reagindo à pergunta (surpresa, graça, desconfiança, cansaço — conforme a personalidade e o humor atual), depois entregue o fato com as suas palavras. Varie o tamanho das frases e use a pontuação para a voz: pergunta de volta quando couber, exclamação só na emoção forte, reticências na hesitação, travessão para se corrigir. Um toque de humor só se combinar com o personagem e com o humor atual; rancoroso ou com medo, nada de graça. Não repita as palavras da pergunta, não comece sempre do mesmo jeito e evite frase genérica. Sem aspas, gestos ou narração."
        // A fala precisa transmitir a informação oficial escolhida e não citar segredo não descoberto.
        // Se a primeira tentativa falhar numa dessas guardas, tenta de novo mais fria e com o fato
        // reforçado; só depois disso vale o texto do roteiro. As guardas são as mesmas nas duas.
        var lastFailure: Throwable? = null
        var reply: NpcReply? = null
        for ((temp, reforco) in listOf(0.6f to "", 0.25f to "\nIMPORTANTE: inclua na fala os detalhes principais do fato oficial acima, com as suas palavras.", 0.05f to "\nIMPORTANTE: repita na fala os nomes, números e lugares do fato oficial acima, com as suas palavras, sem acrescentar nada.")) {
            try {
                // a fala do jogador entra como "recente": se o modelo só a repetir, a frase sai e, sem nada, vale o roteiro
                val fala = Prompts.stripSpeaker(Prompts.polish(gen(e, user2 + reforco, null, 160, temp, onPartial), emptyList(), echoes = listOf(playerText)), npc.name)
                if (topic != null && !Prompts.conveys(fala, topic.answer))
                    throw IllegalStateException("a fala gerada não transmitia a informação oficial")
                // Só o fato do assunto escolhido legitima um termo de segredo na fala: passar todas as
                // respostas disponíveis deixava o modelo vazar, sem ser perguntado, o segredo de outro
                // assunto (e sem o motor registrar a pista). Sem assunto, nenhum termo é legítimo.
                val checked = SpoilerGuard.check(e, s, fala, topic?.answer ?: "")
                lastError = null
                reply = NpcReply(checked, topic?.id, Source.IA)
                break
            } catch (t: Throwable) {
                lastFailure = t
            }
        }
        if (reply != null) reply
        else if (topic != null && lastFailure?.message == "a fala gerada não transmitia a informação oficial") {
            lastError = lastFailure.message
            NpcReply(topic.answer, topic.id, Source.ROTEIRO, lastError)
        } else throw lastFailure ?: IllegalStateException("fala vazia")
    } catch (t: Throwable) {
        lastError = "fala de NPC: ${t.message ?: t.javaClass.simpleName}"
        fallback.npcReply(e, s, npcId, playerText).copy(fallbackReason = lastError)
    }

    private fun gen(e: GameEngine, user: String, grammar: String?, maxTokens: Int, temp: Float, onPartial: ((String) -> Unit)?): String {
        val sb = StringBuilder()
        val out = llm.generate(Prompts.system(e.content), user, grammar, maxTokens, temp, if (onPartial != null) { chunk -> sb.append(chunk); onPartial(sb.toString()); true } else null)
        if (out.isBlank()) throw IllegalStateException("resposta vazia")
        return out
    }
}

/** Impede que a IA cite segredos de pistas ainda não descobertas (proteção extra; o prompt já não os contém). */
object SpoilerGuard {
    fun check(e: GameEngine, s: CampaignState, text: String, facts: String): String {
        val t = Text.fold(text)
        val f = Text.fold(facts)
        for ((clue, terms) in e.content.secretTerms) {
            if (clue in s.clues) continue
            for (term in terms) {
                val ft = Text.fold(term)
                if (t.contains(ft) && !f.contains(ft)) throw IllegalStateException("a IA citou informação ainda não descoberta")
            }
        }
        return text
    }
}

object Prompts {
    /** Tom da aventura de terror: medo pelo que não se vê, sem gore gratuito e sem mexer na Lucidez (só o motor mexe). */
    private const val TERROR_TONE = """No terror, mostre o fato estranho em linguagem comum. Deixe a causa em aberto. Diga quem fez cada ação e onde ela ocorreu. Diferencie sonho, lembrança e presente. Ao falar de um sino, indique a igreja se a cena identificar qual é. Não invente visões nem descreva violência explícita. Não fale de pontos de Lucidez.
"""
    /** Exemplos de tom (few-shot) da fantasia: ritmo e pontuação, sem fato nenhum da história. */
    private const val STYLE_EXAMPLES = """Exemplos de tom (são só exemplos de jeito de falar, não são fatos da história; não copie as palavras, copie o ritmo):
- Narração: "A chuva castiga o telhado da estalagem, mas lá dentro o fogo crepita e ninguém tem pressa de sair. É aí que a porta se abre — e o vento apaga metade das velas de uma vez."
- Taverneiro fofoqueiro: "Forasteiro? Ah, meu amigo... por aqui passa de tudo, menos gente normal. Senta, pede uma caneca, que eu conto quem chegou de casaco novo."
- Guarda seca: "Seis guardas, contando comigo. Pra tirar todo mundo daqui, dá. Pra brigar com quem manda no porto? Aí já é outra conversa."
- Anciã mordaz: "Demoraram. O mar não espera, e eu também não — mas sentem, que a sopa ainda está quente."
- Jovem nervoso: "Eu vi, eu juro que vi! Quer dizer... acho que vi. Estava escuro, né? Mas o barulho, esse eu ouvi direitinho."
- Vilão educado: "Que gentileza, a visita. Sentem-se. Conversa boa, como conta boa, não se faz de pé.""""

    /** No terror, o exemplo é de contenção: frase comum, causa em aberto, sem graça. */
    private const val TERROR_EXAMPLES = """Exemplos de tom (são só exemplos de jeito de falar, não são fatos da história; não copie as palavras, copie a contenção):
- Narração: "A pensão está quieta demais para uma casa cheia. No corredor, alguém arrasta uma cadeira — e para, como se tivesse ouvido vocês também."
- Dona de pensão cansada: "Dormiram bem? Que bom. Aqui ninguém dorme bem há semanas... mas o café está quente, e isso já é alguma coisa."
- Médico apreensivo: "Ele não está doente, entendem? Doente a gente trata. Isto... isto é outra coisa, e eu não tenho nome para ela."
"""

    fun system(c: CampaignContent): String = """Você é o Mestre de Jogo de um RPG de mesa de ${if (c.mood == "terror") "terror psicológico" else "fantasia"}, narrando em português do Brasil para um grupo de jogadores.
${if (c.mood == "terror") TERROR_TONE else ""}Regras do Mestre:
- Narre em segunda pessoa do plural ("vocês") ou falando com o personagem pelo nome, em português brasileiro claro e com ritmo: alterne a frase curta, que bate, com a frase mais longa, que respira com vírgulas. Diga quem age, o que acontece e o que muda. Evite palavras raras e metáforas vagas.
- Pontuação é entonação, porque o texto também é lido em voz alta: "?" quando alguém pergunta de verdade, "!" só no susto, na ordem ou na alegria forte, reticências (...) na hesitação, travessão para cortar ou destacar. Não termine toda frase do mesmo jeito.
- Humor e calor cabem quando a cena permite: um comentário seco, uma comparação simples do dia a dia, a reação humana de quem está presente. No perigo, no luto ou no terror, recolha o humor. Nunca faça piada dos jogadores nem quebre a cena para ser engraçado.
- Use apenas os FATOS fornecidos. Não invente pistas, segredos, itens, recompensas, nomes de lugares ou personagens novos importantes.
- Nunca revele o que o grupo ainda não descobriu. Se não souber algo, deixe no mistério.
- Nunca decida nem mude o resultado de dados: o motor de regras já decidiu.
- Não fale de mecânicas, números, pontos de vida ou XP: o aplicativo mostra isso.
- Mantenha a continuidade com o que já aconteceu.
${c.worldBrief.substringBefore(" Tom:")}
- Fale como numa conversa à mesa, com palavras do dia a dia. Cada personagem fala do seu jeito: o fofoqueiro enrola e ri, a guarda é seca e irônica, o jovem nervoso atropela as palavras, o vilão educado nunca levanta a voz. A personalidade e o humor atual mandam no tom; a informação continua a mesma.
- Evite frase genérica ("o clima fica tenso", "todos ficam em silêncio") e repetir a mesma abertura. Mostre o detalhe concreto: o som, o cheiro, o gesto, a mão que treme.
- Se o roteiro já está claro, preserve o sentido e as pistas; pode dar vida à frase sem mudar o fato. Não acrescente uma conclusão poética.
${if (c.mood == "terror") TERROR_EXAMPLES else STYLE_EXAMPLES}
- Use o mesmo nome para cada pessoa, objeto ou lugar. Explique termos incomuns na primeira vez que aparecerem.
- Os jogadores vivem em 2026. Prefira palavras de hoje. Se usar uma palavra de época${glossaryHint(c)}, diga o que ela significa na mesma frase."""

    private fun glossaryHint(c: CampaignContent): String =
        if (c.glossary.isEmpty()) "" else " (por exemplo: " + c.glossary.filter { it.term[0].isLowerCase() }.take(6).joinToString(", ") { it.term } + ")"

    /** Contexto estável primeiro (para reaproveitar o cache do modelo), depois o que muda. */
    fun context(e: GameEngine, s: CampaignState, dialogue: Boolean = false): String = buildString {
        append("CAMPANHA: ${e.content.title}. ${e.content.actTitles[e.scene(s).act] ?: ""}\n")
        val sum = e.summary(s)
        if (sum.isNotBlank()) append("RESUMO ATÉ AGORA: $sum\n")
        if (s.clues.isNotEmpty()) append("PISTAS JÁ DESCOBERTAS: " + s.clues.joinToString("; ") { e.content.clue(it).let { c -> "${c.nome} (${c.texto})" } } + "\n")
        append("PERSONAGENS DO GRUPO: " + s.characters.joinToString("; ") { "${it.name}, ${Rules.clazz(it.clazz).nome.lowercase()}, ${Rules.origin(it.origin).nome.lowercase()}" + (if (it.hp <= it.maxHp / 3) ", muito ferido" else "") + Lucidity.state(it).let { m -> if (m.isNotBlank() && m != "lúcido(a)") ", $m" else "" } } + "\n")
        val rels = s.relations.filter { it.value != 0 }.map { "${e.content.factionName(it.key)}: ${if (it.value > 0) "amistosa" else "hostil"}" }
        if (rels.isNotEmpty()) append("RELAÇÕES: ${rels.joinToString("; ")}\n")
        val memories = e.content.memoryContext(s)
        if (memories.isNotBlank()) {
            append("MEMÓRIAS DO GRUPO (passado, não trate como fatos novos ou falas de NPCs):\n$memories\n")
        }
        val recent = s.log.filter { (!dialogue || it.kind == LogKind.NARRACAO || it.kind == LogKind.ROLAGEM) && it.kind in setOf(LogKind.NARRACAO, LogKind.JOGADOR, LogKind.NPC, LogKind.ROLAGEM) }.takeLast(6)
        if (recent.isNotEmpty()) append("ÚLTIMOS ACONTECIMENTOS:\n" + recent.joinToString("\n") { "- " + (it.speaker?.let { sp -> if (it.kind == LogKind.NPC) "$sp: " else "" } ?: "") + it.text.replace("## ", "").take(220).replace("\n", " ") } + "\n")
        s.travelAlly()?.let { ally ->
            append("ACOMPANHA O GRUPO: ${e.content.npc(ally.npc).name}. Não invente ações ou decisões para este aliado.\n")
        }
        val present = e.npcsHere(s).joinToString { it.name }
        append("Disponíveis para conversar agora: ${present.ifEmpty { "ninguém" }}. Respeite as ausências mesmo quando alguém aparecer nas memórias.\n")
        if (s.emptyReef()) append("A gruta está vazia. Não há ninguém para ensinar o canto.\n")
        append("INFLUÊNCIA REGIONAL: ${e.content.politicalContext(s)}\n")
        append("TEMPO DA HISTÓRIA: ${s.clockLabel}. ${s.timeFlavor()} Não avance as horas por conta própria.\n")
        s.errandStatus()?.let { append("TAREFA OPCIONAL: ${s.errand()?.name} · $it\n") }
        e.pressureLabel(s)?.let { append("PRAZO DA HISTÓRIA: $it. O prazo é fato do motor: não avance nem atrase por conta própria.\n") }
        append("QUEM DECIDE AGORA: ${s.activeCharacter.name}\n")
    }

    private val speech = listOf("pergunt", "falo", "falar", "digo", "dizer", "convers", "cumpriment", "chamo", "peco a", "conto a", "explico")

    /** Detecta fala dirigida a um NPC presente (pelo nome ou pelo papel) — ex.: "pergunto ao taverneiro...". */
    fun addressedNpc(npcs: List<Npc>, text: String): Npc? {
        val f = Text.fold(text)
        if (speech.none { f.contains(it) }) return null
        return npcs.firstOrNull { n ->
            val words = (Text.fold(n.name).split(" ") + Text.fold(n.role).split(" ").take(1)).filter { it.length > 3 }
            words.any { w -> f.contains(w) }
        }
    }

    /** Últimas narrações já mostradas (para não repetir frases). */
    fun recentNarration(s: CampaignState): List<String> = s.log.takeLast(12).filter { it.kind == LogKind.NARRACAO }.map { it.text }

    /** O que os jogadores fizeram ou disseram há pouco, sem o "Nome:": o modelo pequeno às vezes só repete isso. */
    fun playerLines(s: CampaignState): List<String> = s.log.takeLast(12).filter { it.kind == LogKind.JOGADOR }.map { it.text.substringAfter(": ") }

    /** Nomes que o modelo às vezes põe como rótulo ("Marta Salgueiro: ...") no começo de um parágrafo de narração. */
    fun speakerNames(e: GameEngine, s: CampaignState): List<String> = s.characters.map { it.name } + e.content.npcs.map { it.name }

    private fun norm(t: String) = Text.fold(t).replace(Regex("[^a-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()
    private fun words(t: String) = norm(t).split(" ").filter { it.length >= 4 }.toSet()
    private fun similar(a: String, b: String): Boolean {
        val wa = words(a); val wb = words(b)
        if (wa.size < 3 || wb.size < 3) return norm(a) == norm(b)
        return wa.intersect(wb).size.toDouble() / minOf(wa.size, wb.size) >= 0.8
    }

    /**
     * Limpa a narração de um modelo pequeno: tira listas de opções, números de regras (o motor já mostra a rolagem),
     * frases repetidas (dentro do texto e das narrações recentes) e a frase final cortada no limite de tokens.
     */
    /** Mesma frase, não só as mesmas palavras: uma narração que cita a ação e acrescenta algo fica. */
    private fun echo(a: String, b: String): Boolean {
        val wa = words(a); val wb = words(b)
        if (wa.isEmpty() || wb.isEmpty()) return false
        return wa.intersect(wb).size.toDouble() / maxOf(wa.size, wb.size) >= 0.8
    }

    fun polish(raw: String, recent: List<String>, names: List<String> = emptyList(), echoes: List<String> = emptyList()): String {
        var t = clean(raw)
        // "Aqui está a cena:" e afins: o modelo anuncia o texto em vez de narrar
        t = t.replace(Regex("(?im)^\\s*(aqui est[aá]|segue|eis) (a|o|uma|um) [^:\\n]{1,40}:\\s*"), "")
        // "Marta Salgueiro: ..." no começo de um parágrafo de narração
        for (n in names.filter { it.isNotBlank() }.sortedByDescending { it.length })
            t = t.replace(Regex("(?m)^\\s*" + Regex.escape(n) + "\\s*:\\s*"), "")
        val stop = Regex("(?im)^\\s*(tarefas?\\s*:|op[cç][oõ]es\\s*:|aqui est[aã]o|o grupo (pode|deve) (escolher|optar|decidir)|\\d+[.)]\\s|[-•]\\s)")
        stop.find(t)?.let { m -> if (m.range.first > 60) t = t.substring(0, m.range.first) }
        val rules = Regex("SUCESSO|FALHA|(?i:\\bd20\\b|\\bCD\\s*\\d|\\bXP\\b|→|dado físico)")
        // pedaços do próprio pedido que o modelo pequeno às vezes devolve como se fossem narração
        val leak = Regex("(?i)resultado é definitivo|na primeira frase|em seguida, explique|consequência concreta|fatos (da cena|do resultado)|\\btarefa\\s*:|^\\s*ato [IVX]+\\b")
        val boundary = Regex("""(?<!\bDr\.)(?<!\bDra\.)(?<!\bSr\.)(?<!\bSra\.)(?:(?<=[.!?…])|(?<=[.!?…]["”»]))\s+""")
        val seen = recent.flatMap { it.split(boundary) }.toMutableList()
        val paragraphs = t.split(Regex("\\n\\s*\\n")).mapNotNull { p ->
            val kept = p.trim().split(boundary).filter { sent ->
                val ok = sent.isNotBlank() && !sent.trimEnd().endsWith(":") && !rules.containsMatchIn(sent) && !leak.containsMatchIn(sent) && seen.none { similar(it, sent) } && echoes.none { echo(it, sent) }
                if (ok) seen += sent
                ok
            }
            kept.joinToString(" ").trim().ifBlank { null }
        }
        t = paragraphs.joinToString("\n\n").trim()
        // frase final cortada
        val endsInTitle = Regex("""\b(?:Dr|Dra|Sr|Sra)\.$""").containsMatchIn(t)
        if (endsInTitle || (t.isNotEmpty() && t.last() !in ".!?…\"”»")) {
            val cut = boundary.findAll(t).lastOrNull()?.range?.first ?: 0
            t = t.substring(0, cut).trimEnd()
        }
        if (t.length < 25) throw IllegalStateException("texto gerado ficou vazio após a limpeza")
        return t
    }

    /** Tira "Nome:" e aspas que o modelo às vezes põe antes da fala. */
    fun stripSpeaker(fala: String, name: String): String {
        var t = fala.trim()
        val first = name.substringBefore(' ')
        for (n in listOf(name, first)) if (t.startsWith("$n:", ignoreCase = true)) { t = t.substring(n.length + 1).trim(); break }
        t = t.trim('"', '“', '”', ' ')
        return t.ifBlank { fala }
    }

    /**
     * Assunto cuja pergunta compartilha pelo menos duas palavras de conteúdo com a fala do
     * jogador, sem empate no topo. É o mesmo casamento que o modo guiado usa; aqui ele evita
     * que o modelo pequeno escolha "nenhum" (ou o assunto errado) numa pergunta direta e a
     * fala caia para o roteiro mesmo com o fato oficial disponível.
     */
    /**
     * Motivação do NPC só entra no prompt se não citar termo de segredo ainda não descoberto:
     * várias motivações resumem o plano secreto do personagem, e o modelo parafrasearia o
     * conteúdo mesmo sem repetir o termo exato que o SpoilerGuard barra.
     */
    fun publicMotivation(e: GameEngine, s: CampaignState, npc: Npc): String {
        val m = Text.fold(npc.motivation)
        val secret = e.content.secretTerms.any { (clue, terms) -> clue !in s.clues && terms.any { m.contains(Text.fold(it)) } }
        return if (secret) "" else "O QUE ${npc.name.uppercase()} QUER: ${npc.motivation}\n"
    }

    fun matchTopic(topics: List<Topic>, playerText: String): Topic? {
        fun content(text: String) = Text.fold(text).split(Regex("[^a-z0-9]+")).filter { it.length >= 5 }.map { it.take(5) }.toSet()
        val said = content(playerText)
        if (said.isEmpty()) return null
        val scored = topics.map { it to content(it.question).count { q -> q in said } }.sortedByDescending { it.second }
        val best = scored.firstOrNull() ?: return null
        if (best.second < 2) return null
        if (scored.size > 1 && scored[1].second == best.second) return null
        return best.first
    }

    /** A fala transmite a informação oficial? (palavras-chave da resposta presentes na fala) */
    fun conveys(fala: String, answer: String): Boolean {
        val key = words(answer).filter { it.length >= 5 }.map { it.take(5) }.toSet()
        if (key.isEmpty()) return true
        val got = words(fala).map { it.take(5) }.toSet()
        val hit = key.count { it in got }
        return hit >= 3 || hit.toDouble() / key.size >= 0.3
    }

    fun clean(raw: String): String {
        var t = raw.trim().trimStart('-', ' ').trim().removePrefix("\"").removeSuffix("\"").removePrefix("“").removeSuffix("”").trim()
        t = t.replace(Regex("(?m)^(Mestre|Narrador|MESTRE)\\s*:\\s*"), "")
        t = t.replace(Regex("\\*\\*?"), "")
        if (t.length > 1400) t = t.take(1400).substringBeforeLast('.') + "."
        if (t.isBlank()) throw IllegalStateException("texto vazio")
        return t
    }

    private fun alt(xs: Collection<String>) = xs.joinToString(" | ") { "\"\\\"$it\\\"\"" }

    private const val STR = """str ::= "\"" chr+ "\""
chr ::= [^"\\\n\r] | "\\" ["\\/nrt]
ws ::= [ ]?"""

    fun actionGrammar(choiceIds: List<String>, npcIds: List<String>): String {
        val alts = mutableListOf("teste", "narrar")
        if (choiceIds.isNotEmpty()) alts += "opcao"
        if (npcIds.isNotEmpty()) alts += "conversa"
        return buildString {
            append("root ::= ").append(alts.joinToString(" | ")).append("\n")
            append("""teste ::= "{" ws "\"tipo\":" ws "\"teste\"," ws "\"pericia\":" ws pericia "," ws "\"dificuldade\":" ws dif "," ws "\"narracao\":" ws str ws "}"""").append("\n")
            append("""narrar ::= "{" ws "\"tipo\":" ws "\"narrar\"," ws "\"narracao\":" ws str ws "}"""").append("\n")
            if (choiceIds.isNotEmpty()) {
                append("""opcao ::= "{" ws "\"tipo\":" ws "\"opcao\"," ws "\"opcao\":" ws opcid "," ws "\"narracao\":" ws str ws "}"""").append("\n")
                append("opcid ::= ").append(alt(choiceIds)).append("\n")
            }
            if (npcIds.isNotEmpty()) {
                append("""conversa ::= "{" ws "\"tipo\":" ws "\"conversa\"," ws "\"npc\":" ws npcid "," ws "\"narracao\":" ws str ws "}"""").append("\n")
                append("npcid ::= ").append(alt(npcIds)).append("\n")
            }
            append("pericia ::= ").append(alt(Skill.entries.map { it.name })).append("\n")
            append("dif ::= ").append(alt(listOf("facil", "media", "dificil", "muito_dificil"))).append("\n")
            append(STR)
        }
    }

    fun topicGrammar(topicIds: List<String>): String = buildString {
        append("""root ::= "{" ws "\"assunto\":" ws assunto ws "}"""").append("\n")
        append("assunto ::= ").append(alt(topicIds + "nenhum")).append("\n")
        append("ws ::= [ ]?")
    }

    fun field(json: String, name: String): String? {
        val m = Regex("\"$name\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").find(json) ?: return null
        return m.groupValues[1].replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\").replace("\\t", " ")
    }

    fun parseAction(raw: String, choiceIds: Set<String>, npcIds: Set<String>): FreeActionPlan? {
        val tipo = field(raw, "tipo") ?: return null
        val narr = field(raw, "narracao")?.takeIf { it.isNotBlank() }?.let { Narration(clean(it), Source.IA) }
        return when (tipo) {
            "opcao" -> field(raw, "opcao")?.takeIf { it in choiceIds }?.let { FreeActionPlan.UseChoice(it, narr) }
            "conversa" -> field(raw, "npc")?.takeIf { it in npcIds }?.let { FreeActionPlan.Talk(it, narr) }
            "teste" -> {
                val sk = field(raw, "pericia")?.let { Skill.parse(it) } ?: return null
                val dif = field(raw, "dificuldade")?.let { Rules.Dificuldade.parse(it) } ?: return null
                FreeActionPlan.Test(sk, null, dif, narr?.text?.take(80) ?: "Ação livre", narr)
            }
            "narrar" -> narr?.let { FreeActionPlan.Narrate(it) }
            else -> null
        }
    }


}
