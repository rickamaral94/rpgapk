package cronicas.engine

import kotlin.random.Random

enum class RoadReward { APOIO, MOEDAS, FOLEGO }

data class RoadEvent(
    val id: String, val scene: String, val title: String, val intro: String,
    val action: String, val outcome: String, val reward: RoadReward,
    val requires: String? = null
) {
    fun benefit(s: CampaignState, currency: String): String = when (reward) {
        RoadReward.APOIO -> if (s.activeCharacter.has(Condition.AJUDADO)) "Já tem ajuda · não acumula" else "Vantagem no próximo teste ou ataque"
        RoadReward.MOEDAS -> "+2 $currency"
        RoadReward.FOLEGO -> "Até +2 PV para cada herói de pé"
    }
}

internal val roadEvents = listOf(
    RoadEvent("rede", "a1_vila", "A rede na ladeira",
        "Uma rendeira pede socorro. A rede do marido prendeu a roda de uma carroça e o cavalo recua para a escadaria.",
        "Segurar as rédeas", "A rendeira solta a roda. Antes de partir, mostra onde a névoa esconde os degraus quebrados.", RoadReward.APOIO),
    RoadEvent("lampioes", "a1_vila", "O último acendedor",
        "O vento apaga três lampiões de uma vez. Um velho no alto da escada pede que alguém proteja a chama.",
        "Fazer abrigo para o pavio", "As luzes voltam uma a uma. O velho divide a paga da noite.", RoadReward.MOEDAS),
    RoadEvent("chocalho", "a2_encruzilhada", "Sinos de barro",
        "Um tropeiro perdeu a mula na neblina. O chocalho soa em dois lugares ao mesmo tempo.",
        "Procurar a trilha de cascos", "Uma das vozes era o eco da falésia. O tropeiro recupera a mula e reparte o almoço.", RoadReward.FOLEGO),
    RoadEvent("espera", "a2_encruzilhada", "A falsa barreira",
        "Caixotes fecham a estrada. Atrás deles, um vulto faz sinal para outros dois. É uma emboscada.",
        "Avisar os viajantes pelo caminho alto", "A caravana muda de rumo. Uma guia ensina a reconhecer o assobio dos vigias.", RoadReward.APOIO),
    RoadEvent("cordao", "a2_encruzilhada", "Um nó conhecido",
        "A rendeira da praça reconhece vocês na estrada. Traz um cordão com um nó para cada curva perigosa.",
        "Aprender a ler os nós", "Com o cordão na mão, é possível contar as curvas até de olhos fechados.", RoadReward.APOIO, "rede"),
    RoadEvent("sopro", "a3_descida", "O farol respira",
        "O alçapão estremece a cada onda. No intervalo, um fio de ar frio escapa pelas frestas.",
        "Contar os intervalos", "A pausa mais longa anuncia a vazante. Vocês acertam o passo com o mar.", RoadReward.APOIO),
    RoadEvent("manta", "a3_descida", "O baú de vigília",
        "Na parede do porão há um baú com a inscrição «Para a noite mais fria». Dentro, mantas e chá em garrafa de barro.",
        "Repartir o chá", "Por um instante, as mãos param de tremer. O cheiro de erva-doce fica nas mantas.", RoadReward.FOLEGO),

    RoadEvent("bacia", "b1_vila", "Uma poça de mar",
        "Uma menina corre pela praça com um cavalo-marinho numa caneca. A água está quente demais.",
        "Buscar uma bacia à sombra", "A menina acomoda o bicho em água salgada fresca. A mãe deixa duas moedas na sua mão.", RoadReward.MOEDAS),
    RoadEvent("poeira", "b1_vila", "Sal nos olhos",
        "Uma rajada traz sal do leito seco. Uma ambulante tenta baixar a lona antes que o vento leve a barraca.",
        "Prender a lona aos bancos", "A lona vira abrigo. A ambulante reparte laranjas com todos que ficaram ali.", RoadReward.FOLEGO),
    RoadEvent("barril", "b2_amanhecer", "Um barril à deriva",
        "Um barril rola pela rua seca, ladeado por dois homens que espreitam as portas. Uma armadilha para quem sair primeiro.",
        "Alertar a rua pelas janelas", "As janelas batem em sequência e os dois fogem. Um vigia oferece ajuda.", RoadReward.APOIO),
    RoadEvent("carteiro", "b2_amanhecer", "Cartas sem barco",
        "Um carteiro recém-chegado espalhou as cartas pelo chão. As ruas mudaram de nome desde a última visita.",
        "Separar as cartas por família", "O carteiro reconhece as casas pelos apelidos e paga pela ajuda.", RoadReward.MOEDAS),
    RoadEvent("caneca", "b2_amanhecer", "A caneca azul",
        "A menina do cavalo-marinho traz de volta a caneca. Desta vez há caldo de peixe para dividir. «Ele passou a noite bem!»",
        "Sentar com a família", "O caldo quente e a boa notícia devolvem o ânimo ao grupo.", RoadReward.FOLEGO, "bacia"),
    RoadEvent("varal", "b3_vespera", "O varal vermelho",
        "Panos vermelhos atravessam a rua. Uma pescadora quer marcar um caminho visível no escuro.",
        "Estender o varal até a subida", "Um puxão no pano basta para transmitir um sinal até a esquina.", RoadReward.APOIO),
    RoadEvent("forno", "b3_vespera", "A última fornada",
        "O padeiro vai apagar o fogo, mas ainda há pão quente nas formas. Ele pede mãos para tirar tudo antes de partir.",
        "Esvaziar o forno", "Cada pessoa sai com um pão embrulhado em folha de bananeira.", RoadReward.FOLEGO),

    RoadEvent("roda", "c1_praca", "O carro da tintureira",
        "Uma viajante de dedos azuis tenta erguer a roda do carro. A praça está ficando da cor do céu.",
        "Levantar o eixo", "A tintureira salva dois tonéis e oferece parte do frete.", RoadReward.MOEDAS),
    RoadEvent("granizo", "c1_praca", "Pedras de gelo",
        "O granizo martela as telhas de Pedravau. Um menino tenta recolher as galinhas do mercado.",
        "Levar as aves para o alpendre", "A última galinha protesta, mas entra. O feirante serve caldo de cebola.", RoadReward.FOLEGO),
    RoadEvent("eco", "c2_encruzilhada", "O coche vazio",
        "Um coche sem cavalos bloqueia a estrada. Por baixo das rodas aparecem botas demais para um único cocheiro.",
        "Desviar a comitiva pela campina", "Os salteadores abandonam a espera. A batedora da comitiva indica uma passagem segura.", RoadReward.APOIO),
    RoadEvent("mapas", "c2_encruzilhada", "O mapa invertido",
        "Um aprendiz de cartógrafo segura o mapa ao contrário e jura que a torre mudou de lugar.",
        "Orientar o mapa pela montanha", "O aprendiz corrige a rosa dos ventos e paga pela revisão.", RoadReward.MOEDAS),
    RoadEvent("azul", "c2_encruzilhada", "Pegadas azuis",
        "Um fio de tinta azul cruza a estrada. A tintureira de Pedravau deixou fitas nos galhos para guiar vocês.",
        "Ler as marcas da viajante", "As fitas levam a um mirante de onde se veem os três caminhos.", RoadReward.APOIO, "roda"),
    RoadEvent("cinzas", "c3_sope", "Neve cinzenta",
        "A cinza cai tão espessa que apaga as pegadas. Entre duas rajadas, a encosta fica em silêncio.",
        "Esperar a mudança do vento", "A fumaça se abre e revela onde o terreno ainda é firme.", RoadReward.APOIO),
    RoadEvent("abrigo", "c3_sope", "O abrigo dos mineiros",
        "Um sino de cobre toca sob um telhado de pedra. Há água fresca num cântaro coberto.",
        "Dividir a água e encher o cântaro na fonte", "O gosto de enxofre desaparece da boca. O abrigo fica pronto para o próximo viajante.", RoadReward.FOLEGO),

    RoadEvent("retrato", "c1_largo", "A fotografia molhada",
        "Um fotógrafo pede ajuda para recolher retratos na chuva. Em todos eles a praça está vazia, até nos que ele acabou de tirar.",
        "Proteger os retratos da chuva", "Ele paga em silêncio. Antes de guardar a última foto, vira o rosto para o papel.", RoadReward.MOEDAS),
    RoadEvent("bonde", "c1_largo", "Passageira da madrugada",
        "Uma senhora de mala espera um bonde onde não há trilhos. Ela pede companhia até o relógio dar a hora.",
        "Ouvir a história da passageira", "Ela ensina a distinguir as badaladas da igreja das que vêm debaixo da praça.", RoadReward.APOIO),
    RoadEvent("nevoa", "c2_travessia", "A cortina branca",
        "A neblina engole a proa. Do lado errado do barco, uma voz idêntica à de Arrais chama pelo seu nome.",
        "Manter os olhos no barqueiro", "O verdadeiro Arrais acompanha o ritmo da sua respiração. A outra voz perde o compasso.", RoadReward.APOIO),
    RoadEvent("garrafa", "c2_travessia", "A garrafa térmica",
        "Uma garrafa bate debaixo do banco. Arrais diz que trouxe café para a volta, mas ninguém sabe quanto tempo falta.",
        "Servir uma tampa para cada um", "O café é forte o bastante para manter os olhos abertos. Arrais segura a tampa com as duas mãos.", RoadReward.FOLEGO),
    RoadEvent("negativo", "c2_travessia", "O negativo",
        "O fotógrafo deixou um envelope com Arrais. Contra a luz, o negativo mostra a praça cheia de gente apontando para o canal.",
        "Examinar a margem da foto", "No canto da imagem, um risco branco desenha a correnteza. Vocês reconhecem a curva na água.", RoadReward.APOIO, "retrato"),
    RoadEvent("corrimao", "c3_descida", "A mão no corrimão",
        "Uma pessoa da fila perde o equilíbrio. De olhos fechados, pede que alguém a ajude a descer.",
        "Oferecer o braço", "A mão aperta seu pulso antes de cada degrau partido. Agora é ela quem guia você.", RoadReward.APOIO),
    RoadEvent("bolso", "c3_descida", "Balas de hortelã",
        "Um pacote seco surge no bolso de uma roupa encharcada. A letra no papel é sua. «Para quando faltar o ar.»",
        "Repartir as balas", "O frescor da hortelã traz de volta a lembrança de respirar fora d’água.", RoadReward.FOLEGO)
)

// A separate seed keeps the dice stream intact and survives imports that change the save ID.
internal fun CampaignState.openRoadEvent(scene: Scene) {
    if (scene.ending || prologuePending || combat != null) return
    val pool = roadEvents.filter { it.scene == scene.id }
    if (pool.isEmpty() || chronicle.any { it.kind == MemoryKind.ROAD && it.scene == scene.id }) return
    val followUp = pool.firstOrNull { event ->
        event.requires != null && chronicle.any { it.kind == MemoryKind.ROAD && it.subject == event.requires && it.result == "accepted" }
    }
    val selected = followUp ?: pool.filter { it.requires == null }.random(Random(createdAt xor scene.id.hashCode().toLong()))
    pendingRoad = selected.id
}

fun CampaignState.roadEvent(): RoadEvent? {
    if (phase != Phase.CENA || prologuePending || combat != null) return null
    val id = pendingRoad ?: return null
    return roadEvents.firstOrNull { it.id == id && it.scene == sceneId &&
        chronicle.none { m -> m.kind == MemoryKind.ROAD && m.scene == sceneId } }
}

internal fun CampaignState.leaveRoad() {
    val id = pendingRoad ?: return
    if (roadEvents.any { it.id == id && it.scene == sceneId } && chronicle.none { it.kind == MemoryKind.ROAD && it.scene == sceneId })
        record(MemoryKind.ROAD, id, "left")
    pendingRoad = null
}

fun GameSession.respondRoad(id: String, accept: Boolean) {
    val s = state
    val event = s.roadEvent()?.takeIf { it.id == id } ?: throw RuleViolation("Este encontro já passou.")
    val hero = s.activeCharacter
    if (accept && hero.isDown) throw RuleViolation("Escolha um herói de pé.")
    s.pendingRoad = null
    s.record(MemoryKind.ROAD, id, if (accept) "accepted" else "declined", hero.id)
    engine.log(s, LogKind.NARRACAO, "${event.title} · ${event.intro}", Source.ROTEIRO)
    engine.log(s, LogKind.JOGADOR, "${hero.name} · ${if (accept) event.action else "Seguir adiante"}", Source.JOGADOR, hero.playerName)
    if (!accept && event.id in setOf("rede", "granizo", "corrimao", "bacia", "varal", "poeira"))
        engine.allyReaction(s, "road/$id", objection = true)
    if (accept) {
        engine.advanceClock(s, 10)
        engine.log(s, LogKind.NARRACAO, event.outcome, Source.ROTEIRO)
        val benefit = event.benefit(s, engine.content.currency)
        val result = when (event.reward) {
            RoadReward.APOIO -> {
                if (!hero.has(Condition.AJUDADO)) hero.add(Condition.AJUDADO)
                "${hero.name} · $benefit"
            }
            RoadReward.MOEDAS -> {
                hero.gold += 2
                "${hero.name} · $benefit"
            }
            RoadReward.FOLEGO -> {
                val healed = s.characters.filter { !it.isDown && it.hp < it.maxHp }.map {
                    val gain = minOf(2, it.maxHp - it.hp)
                    it.hp += gain
                    "${it.name} +$gain PV"
                }
                healed.joinToString(" · ").ifEmpty { "Ninguém precisava recuperar PV." }
            }
        }
        engine.log(s, LogKind.RECOMPENSA, result)
    }
    save()
}

internal fun CampaignState.describeRoad(m: Memory): String? {
    val event = roadEvents.find { it.id == m.subject && it.scene == m.scene } ?: return null
    val who = characters.find { it.id == m.actor }?.name ?: "O grupo"
    return when (m.result) {
        "accepted" -> "${event.title} · $who escolheu “${event.action}”. ${event.outcome}"
        "declined" -> "${event.title} · $who decidiu seguir adiante."
        "left" -> "${event.title} · O grupo saiu sem intervir."
        else -> null
    }
}
