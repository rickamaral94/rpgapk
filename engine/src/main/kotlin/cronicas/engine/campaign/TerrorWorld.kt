package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.CombatOutcome.*

/*
 * "O Que Sonha Sob o Sal" — terror cósmico e psicológico, original, em três atos.
 * Brasil, junho de 1926: a vila pesqueira de Sant'Ana do Breu e o Asilo Santa Clara do Mar, numa ilha em frente.
 * A entidade, os lugares, as pessoas e a história são próprios desta aventura (inspirados no horror cósmico
 * da literatura do começo do século XX, sem copiar nenhuma obra ou jogo).
 */
object TerrorWorld {

    const val WORLD_BRIEF = """Mundo: Brasil, junho de 1926. Sant'Ana do Breu é uma vila de pescadores no litoral sul. Na ilha em frente fica o Asilo Santa Clara do Mar, dirigido pelo psiquiatra Otaviano Ferraz. A enfermeira Celeste pediu aos investigadores que voltassem antes da lua nova. Eles não se lembram dela nem do ano de 1919. Moeda: mil-réis. Tom: terror psicológico. Descreva fatos observáveis. Só revele o que a cena e as pistas já confirmaram."""

    val factions = listOf(
        Faction("vila", "Gente do Breu", "Pescadores, rendeiras e beatas da vila, que não dormem direito há meses."),
        Faction("asilo", "Asilo Santa Clara do Mar", "Médicos, enfermeiros e internos da ilha, sob o comando do Dr. Ferraz."),
        Faction("irmandade", "Irmandade do Sono", "Enfermeiros e pescadores que rezam para o que sonha no fundo."),
    )

    val npcs = listOf(
        Npc("iracema", "Dona Iracema", "Dona da Pensão Iracema",
            "Senhora miúda de coque branco e xale preto, que cantarola sem parar uma cantiga antiga. Tem os olhos fundos de quem não dorme.",
            "Proteger o filho Tião, que voltou do mar diferente, e manter os sonhos longe da pensão.", "npc_iracema", "vila",
            "Doce, maternal, assustada; fala baixinho, chama todos de 'meu filho' e muda de assunto quando falam do mar.",
            listOf(
                Topic("quartos", "A senhora estava nos esperando?", "Sim. A Irmã Celeste pediu que eu reservasse os quartos. Ela me deu o nome de cada um de vocês.", relationDelta = 0),
                Topic("cantiga", "Que cantiga é essa que a senhora canta?", "Minha avó cantava essa música pra acalmar quem sonhava com o mar. Ela começa assim. \"Dorme, dorme, meu amor. Se o mar chamar, não vá.\" Se alguém começar a andar dormindo, cantem baixinho perto dessa pessoa.", effects = listOf(marca("cantiga"))),
                Topic("tiao", "Quem está no quarto dos fundos?", "É o Tião, meu filho. Na lua nova do ano passado, ele entrou no mar dormindo. Três dias depois, apareceu na praia. Não fala desde então. Por mais que eu troque a roupa dele, ela fica molhada.", clue = "tiao_voltou"),
                Topic("ilha", "O que a senhora sabe do asilo na ilha?", "O Dr. Ferraz criou um tratamento que chama de Sono Profundo. Desde então, os sonhos dos pacientes parecem chegar até a vila. Em 1919, ele disse que muita gente tinha morrido de febre no asilo.", requires = Cond.Visited("c1_igreja"), clue = "febre_1919"),
            )),
        Npc("elias", "Padre Elias Montenegro", "Vigário de Sant'Ana do Breu",
            "Padre magro e desalinhado, de batina manchada, barba por fazer e um hálito de cachaça que nenhum incenso disfarça.",
            "Descobrir por que o sino toca sozinho e se perdoar pelo que assinou em 1919.", "npc_elias", "vila",
            "Culpado, irônico, bêbado e lúcido demais. Cita a Bíblia e ri de nervoso.",
            listOf(
                Topic("sino", "Por que o sino toca às três e trinta e três?", "Toda madrugada, às 3h33, o sino daqui toca sem ninguém puxar a corda. Logo depois, os moradores saem de casa dormindo e caminham até o mar. Eu mesmo subi à torre. Não tinha ninguém lá.", clue = "sino_sozinho"),
                Topic("1919", "O que aconteceu em 1919?", "Em uma semana, registrei trinta e uma mortes. Ferraz disse que os pacientes tiveram febre. Mandou os caixões fechados e me proibiu de abrir. Até hoje não sei quem estava lá dentro.", requires = Cond.Visited("c1_igreja"), clue = "febre_1919"),
                Topic("igreja_velha", "Existe outra igreja no Breu?", "A igreja antiga ficava na ilha. Um terremoto fez a igreja afundar em 1749. Recuperaram parte do bronze e fizeram o sino da vila. Meu avô dizia que às vezes ouvia um sino responder ao outro.", clue = "igreja_afundada"),
                Topic("confissao", "O senhor quer se confessar, padre?", "Tenho medo do que vi. Ferraz levou uma caixa de livros para a ilha. Na volta, olhou direto para mim e perguntou meu nome. A gente se conhecia havia anos.", requires = rel("vila", 1), effects = listOf(xp(15))),
            )),
        Npc("arrais", "Mestre Joaquim Arrais", "Barqueiro do Breu",
            "Velho pescador de pele de couro curtido, um olho leitoso e mãos enormes. Fuma cachimbo de barro com o fornilho virado para baixo, 'pra chuva não entrar'.",
            "Pagar uma dívida antiga: ele levou para a ilha gente que nunca trouxe de volta.", "npc_arrais", "vila",
            "Lacônico, supersticioso, fala por provérbios do mar. Não olha a água de frente.",
            listOf(
                Topic("travessia", "O senhor nos leva até a ilha?", "Levo vocês na maré cheia. É quando dá pra passar por cima das pedras. São dez mil-réis pela volta, pagos antes de embarcar."),
                Topic("reconhece", "O senhor nos conhece de algum lugar?", "Em 1919, levei vocês até o asilo. Uma freira de branco foi junto. Esperei no cais, mas nenhum de vocês voltou no meu barco. Como conseguiram sair da ilha?", clue = "arrais_1919"),
                Topic("mar", "O que tem na água, mestre?", "Tem uma igreja no fundo do mar. Debaixo dela, uma porta de bronze. Meu avô dizia que se a gente batesse na porta, acordava uma criatura do outro lado. Nunca quis descobrir se era verdade.", clue = "igreja_afundada"),
            )),
        Npc("ferraz", "Dr. Otaviano Ferraz", "Diretor do Asilo Santa Clara do Mar",
            "Homem alto e elegante de cinquenta anos, terno cinza impecável, pincenê de ouro e uma voz macia que nunca se altera. As unhas estão sempre úmidas.",
            "Realizar a Grande Sessão: pôr todos para sonhar o mesmo sonho e abrir a Porta, que ele chama de 'o inconsciente do mundo'.", "npc_ferraz", "asilo",
            "Gentil, paciente, paternal e absolutamente seguro. Trata todos como pacientes. Nunca levanta a voz; sorri quando mentem para ele.",
            listOf(
                Topic("boasvindas", "O senhor sabe quem nós somos?", "Vocês participaram do meu tratamento em 1919. Eu mesmo fiz vocês esquecerem o que aconteceu aqui. Na época, achei que seria melhor assim.", clue = "turma_1919"),
                Topic("sono", "O que é o Sono Profundo?", "Dou um calmante aos pacientes e peço que escutem minha voz enquanto adormecem. Quando funciona, todos entram no mesmo sonho. É isso que chamo de Sono Profundo."),
                Topic("celeste", "Onde está a Irmã Celeste?", "Celeste está de licença. Precisava descansar. Por que estão perguntando? Algum de vocês a viu na ilha?", effects = listOf(marca("ferraz_desconfia"))),
                Topic("porta", "O que existe embaixo da ilha, doutor?", "Há uma porta de bronze sob a igreja que afundou. Do outro lado dorme um ser muito antigo. Quero saber o que ele vê quando sonha.", requires = clue("diario_ferraz"), clue = "plano_ferraz"),
            ),
            presentIf = noFlag("ferraz_revelado")),
        Npc("celeste", "Irmã Celeste", "Enfermeira do asilo",
            "Freira jovem de hábito cinza, sempre úmido na barra, com um véu que pinga no chão sem fazer barulho. Tem a pele muito branca e cheira a mar.",
            "Que vocês fechem a Porta, como prometeram em 1919.", "npc_celeste", "asilo",
            "Urgente, sussurrante, aflita; responde a perguntas com perguntas e nunca encosta em ninguém.",
            listOf(
                Topic("carta", "Foi a senhora que nos escreveu?", "Fui eu. Em 1919, vocês me pediram que os chamasse de volta se a Porta começasse a se abrir de novo. Prometi chamar cada um pelo nome. A abertura aumentou. Por isso mandei as cartas.", clue = "promessa"),
                Topic("chave", "Como entramos na Ala Leste?", "Levem esta chave. Ela abre a Ala Leste, onde vocês ficaram em 1919. Escondam a chave de Damião, o enfermeiro-chefe.", effects = listOf(ganha("chave_ala_leste"))),
                Topic("onde", "Onde podemos encontrar a senhora?", "Procurem na sala de banhos, depois da última banheira. Lá tem uma cisterna de água morna. É onde eu fico. Mesmo assim, sinto tanto frio.", clue = "celeste_hidro"),
            ),
            presentIf = noFlag("celeste_encontrada")),
        Npc("lucio", "Lúcio", "Interno de nove anos",
            "Menino magro de cabelo raspado e camisola de interno, que desenha com carvão a mesma imagem, de novo e de novo.",
            "Voltar para o pai, um pescador que entrou no mar e não voltou.", "npc_lucio", "asilo",
            "Calmo demais para uma criança. Fala devagar, como quem repete o que ouviu num sonho.",
            listOf(
                Topic("desenho", "O que você está desenhando, Lúcio?", "Esta é a porta de bronze que eu vejo nos sonhos. Ela fica embaixo da igreja que afundou. Essas pessoas de mãos dadas são vocês. Podem levar o desenho.", effects = listOf(ganha("desenho_lucio"), marca("lucio_amigo")), clue = "desenho_porta"),
                Topic("sino", "Como a gente acorda os pacientes?", "Tem dois sinos. Quando o da vila toca, as pessoas vão pro mar dormindo. O da igreja que afundou faz elas acordarem. Só que a peça que bate dentro dele caiu no chão. É o badalo. Vocês precisam pôr a peça de volta.", clue = "sino_acorda"),
                Topic("nome", "Quem fala com você nos sonhos?", "Tem uma coisa dormindo atrás da porta. Quando ela sonha, eu vejo o sonho dela. Às vezes ouço meu nome no barulho da água.", effects = listOf(abala("1"))),
            ), presentIf = noFlag("lucio_salvo")),
    )

    val enemies = listOf(
        EnemyDef("sonambulo", "Sonâmbulo do Breu", "Morador da vila de olhos abertos e vazios, andando para o mar de camisola, cantarolando de boca fechada. Agarra e não solta.", 8, 10, 3, "1d4", false, 0, 10, "inimigo_sonambulo", morale = false),
        EnemyDef("tiao", "Tião, o que voltou", "O filho de Dona Iracema: a pele inchada e azulada, os olhos brancos, a boca cheia de areia. Ele pinga sem parar.", 20, 11, 4, "1d6+2", false, 0, 50, "inimigo_tiao", morale = false,
            special = EnemySpecial("Abraço Afogado", 2, Condition.CONTIDO, 1, Attr.FOR, 12, description = "Ele abraça você e o peito dele é água gelada", lucidezLoss = "1")),
        EnemyDef("afogado", "Afogado", "Um dos que entraram no mar dormindo e voltaram. A carne parece cera molhada e se move com a maré, não com os músculos.", 14, 11, 4, "1d6+2", false, 1, 30, "inimigo_afogado_breu", morale = false),
        EnemyDef("coisa_banheira", "A coisa da banheira", "Algo que já foi um interno: pele branca de anos debaixo d'água, membros compridos demais, uma boca no lugar errado.", 24, 12, 5, "1d8+2", false, 2, 70, "inimigo_banheira", morale = false,
            special = EnemySpecial("Puxar para a água", 2, Condition.CONTIDO, 1, Attr.FOR, 13, "1d6", "Os braços compridos arrastam você para dentro da banheira", lucidezLoss = "1d2")),
        EnemyDef("enfermeiro", "Enfermeiro da Irmandade", "Enfermeiro de avental branco e olhos vermelhos de quem não dorme, com uma seringa numa mão e um cassetete na outra.", 13, 12, 4, "1d6+1", false, 1, 25, "inimigo_enfermeiro",
            special = EnemySpecial("Seringa de barbitúrico", 3, Condition.ADORMECIDO, 1, Attr.VIG, 12, description = "A agulha entra no seu pescoço e o mundo fica macio")),
        EnemyDef("damiao", "Damião, o enfermeiro-chefe", "Homem imenso de avental manchado e cabeça raspada, com uma cicatriz de mordida no pescoço. Reza baixinho para o que sonha no fundo.", 30, 13, 5, "1d8+3", false, 1, 90, "inimigo_damiao", morale = false,
            special = EnemySpecial("Camisa de força", 3, Condition.CONTIDO, 2, Attr.FOR, 13, description = "Ele prende seus braços com as fivelas de couro")),
        EnemyDef("ferraz_inimigo", "Dr. Otaviano Ferraz", "O doutor não luta com as mãos: fala. A voz macia entra pelos ouvidos e encontra as portas que ele mesmo abriu em vocês em 1919.", 32, 13, 5, "1d6+2", true, 2, 150, "inimigo_ferraz", morale = false,
            special = EnemySpecial("Voz do Médico", 3, Condition.AMEDRONTADO, 1, Attr.INU, 13, description = "'Durmam', ele diz, e a palavra pesa como um lençol molhado", lucidezLoss = "1d2")),
        EnemyDef("arauto", "O Rei Afogado, Arauto do Fundo", "Uma forma do tamanho de uma igreja, feita de todos os que entraram no mar: braços, rostos, cabelos, redes, tudo costurado pela água. Onde deveria haver uma cabeça, há uma porta aberta.", 60, 14, 7, "2d8+3", false, 0, 400, "inimigo_arauto", morale = false,
            special = EnemySpecial("Canto do Fundo", 2, Condition.AMEDRONTADO, 1, Attr.INU, 14, "2d6", "Mil bocas afogadas cantam a cantiga do Breu de trás para frente", lucidezLoss = "1d4"),
            saves = mapOf(Attr.INU to 4, Attr.VIG to 5)),
        EnemyDef("arauto_fraco", "O Rei Afogado (desfazendo-se)", "O sino rachou o sonho: o Arauto se desmancha em água e rostos, mas ainda luta para não acordar.", 30, 12, 6, "2d6", false, 0, 250, "inimigo_arauto_fraco", morale = false,
            special = EnemySpecial("Canto Quebrado", 3, Condition.AMEDRONTADO, 1, Attr.INU, 12, "1d6", "O canto sai rachado, como um disco riscado", lucidezLoss = "1")),
    )

    private fun spawns(vararg s: Pair<String, Int>) = s.map { Spawn(it.first, it.second) }

    val encounters = listOf(
        Encounter("e_tiao", "O quarto dos fundos", "cena_quarto_fundos",
            "Tião está de pé no quarto. A água pinga das roupas dele. Quando vocês chegam perto, ele abre os olhos. Estão completamente brancos.",
            "Um quarto estreito: a cama e o armário dão cobertura; a porta para o corredor fica Longe.",
            spawns("tiao" to 1), enemiesStartNear = true,
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.PERSPICACIA), 11, "Cantar a cantiga do Breu até ele se acalmar", requires = flag("cantiga")),
            fleeDc = 10,
            outcomes = mapOf(
                VITORIA to out("Tião cai de joelhos e se desfaz diante de vocês. No chão, ficam apenas água salgada, areia e algas.", pista("escada_capela"), relacao("vila", -2), horror(12, "1", "1d4", "o que restou de Tião"), marca("tiao_desfeito")),
                NEGOCIACAO to out("Vocês cantam a música de Dona Iracema. Ao ouvir \"Dorme, dorme, meu amor\", Tião abaixa os braços e se deita. Pela primeira vez, as roupas dele começam a secar.", pista("escada_capela"), relacao("vila", 1), marca("tiao_dorme"), xp(40)),
                FUGA to out("Vocês saem e fecham a porta. Tião bate na madeira do outro lado, mas não consegue passar.", next = "c1_pensao_noite"),
                RENDICAO to out("Tião abraça uma pessoa do grupo. Por um instante, todos sentem o corpo afundar. Quando recobram os sentidos, estão no corredor.", abala("1d4", Alvo.ATIVO), next = "c1_pensao_noite"),
                DERROTA to out("Vocês acordam no corredor, com as roupas molhadas. Dona Iracema está ajoelhada ao lado de vocês.", abala("1d3", Alvo.TODOS), next = "c1_pensao_noite"),
            ),
            aiBrief = "Tião, filho de Dona Iracema, que entrou no mar dormindo e voltou errado: inchado, pingando, de olhos brancos. Não é mau; é triste e faminto de calor humano. A cantiga do Breu o acalma."),
        Encounter("e_sonambulos", "A procissão das 3h33", "cena_sonambulos",
            "Os moradores seguem cantando de olhos abertos. Quando vocês tentam impedir que entrem no mar, alguns agarram seus braços e puxam vocês para a água.",
            "Areia fofa e barcos virados na praia dão cobertura; a água fica Longe, por enquanto.",
            spawns("sonambulo" to 1, "sonambulo" to 1, "sonambulo" to 2, "sonambulo" to 3, "sonambulo" to 4), enemiesStartNear = true,
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.MEDICINA, Skill.PERSPICACIA), 12, "Acordar os sonâmbulos chamando cada um pelo nome, com calma"),
            fleeDc = 11,
            outcomes = mapOf(
                VITORIA to out("Os moradores caem na areia. Alguns se machucaram na luta. Outros continuam andando em direção ao mar.", relacao("vila", -2), horror(10, "0", "1d3", "o que vocês fizeram"), next = "c1_praia"),
                NEGOCIACAO to out("Vocês chamam os moradores pelo nome. Aos poucos, eles acordam e se sentam na areia. Alguns olham para as próprias roupas molhadas e perguntam o que aconteceu.", relacao("vila", 2), xp(50), acalma("1"), next = "c1_praia"),
                FUGA to out("Vocês se soltam e correm até o cais. Os moradores continuam andando para o mar.", next = "c1_praia"),
                RENDICAO to out("Os moradores puxam vocês para a água. Por alguns instantes, vocês também começam a cantar. Uma onda quebra sobre o grupo e vocês conseguem voltar à praia.", abala("1d4", Alvo.TODOS), marca("puxados_mar"), next = "c1_praia"),
                DERROTA to out("Vocês acordam na areia, tossindo água salgada. Os moradores ainda estão no mar.", abala("1d3", Alvo.TODOS), marca("puxados_mar"), next = "c1_praia"),
            ),
            aiBrief = "Os moradores do Breu, sonâmbulos, caminham para o mar às 3h33 de olhos abertos, cantarolando. São vítimas inocentes; machucá-los tem consequências. Chamar pelo nome e acordar com calma funciona."),
        Encounter("e_banheira", "A coisa da banheira", "cena_hidroterapia",
            "A água da última banheira começa a borbulhar. Uma mão pálida agarra a borda. A criatura se levanta e bloqueia o caminho até a cisterna.",
            "Banheiras de louça e colunas dão cobertura; o corredor fica Longe, depois de um chão escorregadio.",
            spawns("coisa_banheira" to 1, "afogado" to 3), enemiesStartNear = false,
            fleeDc = 12, canSurrender = false,
            outcomes = mapOf(
                VITORIA to out("A criatura afunda na banheira. A água para de borbulhar. Agora vocês conseguem examinar a cisterna.", xp(30), next = "c2_hidroterapia"),
                FUGA to out("Vocês correm para o corredor e fecham a porta da sala de banhos. Algo pesado bate na porta pelo lado de dentro.", next = "c2_patio"),
                DERROTA to out("Os enfermeiros encontram vocês sem sentidos na sala de banhos e levam o grupo para outra sala.", next = "c2_contencao"),
            ),
            aiBrief = "Um interno que passou anos no fundo da cisterna de hidroterapia e virou outra coisa. Puxa as pessoas para a água. Pode-se fugir."),
        Encounter("e_enfermeiros", "A Irmandade do Sono", "cena_corredor",
            "Damião, o enfermeiro-chefe, bloqueia a passagem. \"Pacientes fora da cama. Hora do remédio.\" Outros enfermeiros aparecem e cercam vocês.",
            "Corredor comprido: macas e carrinhos de remédio dão cobertura; a escada fica Longe.",
            spawns("enfermeiro" to 1, "damiao" to 1, "enfermeiro" to 2, "enfermeiro" to 3, "enfermeiro" to 4),
            negotiation = Negotiation(listOf(Skill.ENGANACAO, Skill.INTIMIDACAO), 14, "Convencer os enfermeiros de que o doutor mandou chamar vocês"),
            fleeDc = 12,
            outcomes = mapOf(
                VITORIA to out("Damião cai sobre o carrinho de remédios, e os frascos se espalham pelo chão. No bolso do avental dele, entre terços e seringas, há uma chave de ferro molhada, com uma etiqueta: 'Ala Leste'.", ganha("chave_ala_leste"), marca("damiao_vencido"), relacao("asilo", -1), next = "c2_patio"),
                NEGOCIACAO to out("Os enfermeiros se entreolham. Damião cospe no chão. 'Se o doutor mandou, o doutor que explique.' Eles deixam vocês passar, mas um deles segue vocês com os olhos até a porta.", xp(30), next = "c2_patio"),
                FUGA to out("Vocês viram o carrinho de remédios no corredor e correm escada abaixo, com o barulho de vidro quebrado atrás.", next = "c2_patio"),
                RENDICAO to out("Vocês se rendem. Os enfermeiros aplicam um calmante e vocês perdem a consciência.", next = "c2_contencao"),
                DERROTA to out("Os enfermeiros imobilizam o grupo e aplicam um calmante. Vocês desmaiam.", next = "c2_contencao"),
            ),
            aiBrief = "Enfermeiros da Irmandade do Sono, cultistas que servem ao Dr. Ferraz, e o enorme enfermeiro-chefe Damião. Querem vocês sedados, não mortos: o doutor precisa de vocês para a Grande Sessão."),
        Encounter("e_afogados", "Os fiéis da igreja afogada", "cena_igreja_afogada",
            "Os afogados se levantam dos bancos e entram no corredor central da igreja. Eles tentam empurrar vocês para debaixo da água.",
            "Bancos podres e colunas caídas dão cobertura; o altar fica Longe, sobre degraus fora d'água.",
            spawns("afogado" to 1, "afogado" to 1, "afogado" to 2, "afogado" to 3, "afogado" to 4),
            negotiation = Negotiation(listOf(Skill.HISTORIA, Skill.PERSUASAO), 13, "Rezar a missa dos mortos em latim, como o padre de 1749 rezaria", requires = clue("igreja_afundada")),
            fleeDc = 13,
            outcomes = mapOf(
                VITORIA to out("Os afogados voltam a ser água. Nos bancos, só ficam redes podres, conchas e roupas de domingo de outro século.", xp(20), next = "c3_igreja_afogada"),
                NEGOCIACAO to out("'Requiem aeternam dona eis, Domine...' Um a um, os afogados se sentam de novo, baixam a cabeça e afundam no escuro como gente que, enfim, pode descansar.", xp(60), acalma("1d3"), marca("missa_rezada"), next = "c3_igreja_afogada"),
                FUGA to out("Vocês nadam por cima dos bancos até os degraus do altar, com mãos frias raspando nos tornozelos.", next = "c3_igreja_afogada"),
                RENDICAO to out("Vocês param. Os afogados cercam vocês, e cada um encosta a testa fria na testa de vocês, um por um, como num beijo de paz. Depois voltam para os bancos.", abala("1d3", Alvo.TODOS), next = "c3_igreja_afogada"),
                DERROTA to out("Vocês acordam nos degraus do altar, tossindo água. Os afogados estão de volta aos bancos, olhando para frente. Esperando a missa.", abala("1d2", Alvo.TODOS), next = "c3_igreja_afogada"),
            ),
            aiBrief = "A igreja colonial afundada em 1749, com água pela cintura; os afogados de séculos sentam nos bancos como numa missa eterna. Rezar por eles os acalma."),
        Encounter("e_arauto", "O Arauto da Porta", "cena_porta",
            "O Arauto, que os afogados chamam de Rei Afogado, avança para proteger Ferraz. Enquanto os pacientes continuarem cantando, a criatura pode recuperar a força.",
            "A caverna é um anfiteatro de pedra molhada: pilares de sal dão cobertura; a Porta e o Arauto ficam Perto do altar, e os internos adormecidos, Longe, em círculo.",
            spawns("arauto" to 1, "ferraz_inimigo" to 2, "enfermeiro" to 3, "afogado" to 4), enemiesStartNear = false,
            fleeDc = 14, canSurrender = true,
            outcomes = mapOf(
                VITORIA to out("O Arauto se desfaz. Ferraz cai de joelhos e solta o bisturi. A luta terminou, mas a Porta continua aberta.", marca("arauto_vencido"), marca("ferraz_derrotado"), next = "c3_silencio"),
                FUGA to out("Vocês fogem pela rampa e sobem as escadas até a capela. O canto continua atrás de vocês.", next = "fim_mare"),
                RENDICAO to out("Vocês param de lutar. Ferraz se aproxima. \"Deitem e fechem os olhos.\" O sono toma conta do grupo.", next = "fim_internados"),
                DERROTA to out("A última coisa que vocês ouvem é a voz do médico. \"Já vai passar. Daqui a pouco, vocês não vão se lembrar de nada.\"", next = "fim_internados"),
            ),
            aiBrief = "O clímax: o Arauto do Fundo, feito de todos os afogados, e o Dr. Ferraz regendo a Grande Sessão diante da Porta de bronze. O canto do Arauto ataca a mente."),
        Encounter("e_ferraz", "Ferraz e o Arauto enfraquecido", "cena_porta",
            "O canto perde força. Parte do corpo do Arauto se desfaz. Ferraz segura o bisturi e tenta impedir que vocês cheguem à Porta.",
            "A caverna treme: pilares de sal dão cobertura; o doutor fica Perto do altar.",
            spawns("ferraz_inimigo" to 1, "arauto_fraco" to 2, "enfermeiro" to 3, "enfermeiro" to 4), enemiesStartNear = false,
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.MEDICINA), 15, "Mostrar ao doutor o diário dele e o que ele virou", requires = item("diario_ferraz")),
            fleeDc = 12, canSurrender = true,
            outcomes = mapOf(
                VITORIA to out("Ferraz cai sentado junto ao altar. \"Eu só queria descobrir o que havia do outro lado.\" O Arauto se desfaz e a Porta começa a fechar.", marca("ferraz_derrotado"), marca("arauto_vencido"), next = "fim_despertar"),
                NEGOCIACAO to out("Ao ouvir as próprias anotações de 1919, Ferraz começa a tremer. \"Eu prometi cuidar de vocês.\" Ele solta o bisturi e interrompe a sessão.", marca("ferraz_rendido"), marca("arauto_vencido"), xp(100), next = "fim_despertar"),
                FUGA to out("Vocês voltam pela rampa e sobem a escada. O médico fica na caverna.", next = "fim_mare"),
                RENDICAO to out("Vocês param. O doutor guarda o bisturi no bolso do colete e estende a mão, gentil. 'Vamos voltar para a cama.'", next = "fim_internados"),
                DERROTA to out("O bisturi de prata brilha, e o doutor diz, muito calmo: 'Só uma picadinha.'", next = "fim_internados"),
            ),
            aiBrief = "Depois que o canto se quebra (sino, nome ou internos acordados): o Arauto se desfaz e o Dr. Ferraz, desesperado, tenta terminar a Grande Sessão com as próprias mãos."),
    )

    val clues = listOf(
        ClueDef("carta", "A carta de Irmã Celeste", "Celeste pediu que vocês voltassem ao Breu antes da lua nova. A carta diz que vocês já a ajudaram uma vez, mas ninguém lembra quando."),
        ClueDef("carimbo", "O carimbo do correio", "As cartas foram enviadas há três semanas, às 3h33 da madrugada. O correio estava fechado nesse horário."),
        ClueDef("sino_sozinho", "O sino das 3h33", "O sino da igreja da vila toca sozinho às 3h33. Nesse horário os moradores saem de casa dormindo e caminham até o mar."),
        ClueDef("febre_1919", "A febre de 1919", "Ferraz atribuiu 31 mortes à febre do asilo em 1919. O padre registrou as mortes sem ver os corpos."),
        ClueDef("obitos", "Os nomes no livro de óbitos", "O registro da igreja inclui os nomes de vocês entre os pacientes que teriam morrido em junho de 1919."),
        ClueDef("tumulo_celeste", "A cruz de Celeste", "A data de morte na cruz é a mesma do carimbo das cartas. O coveiro registrou que não recebeu o corpo de Celeste."),
        ClueDef("arrais_1919", "O que o barqueiro lembra", "Arrais levou vocês para a ilha em 1919 com uma jovem freira. Nenhum de vocês voltou no barco dele."),
        ClueDef("igreja_afundada", "A igreja afundada", "A igreja da ilha afundou em 1749. Sob as ruínas há uma porta de bronze. A igreja de Sant’Ana, na vila, é outra."),
        ClueDef("tiao_voltou", "Os que voltam do mar", "Alguns moradores que entram no mar durante o sono reaparecem dias depois. Voltam com os olhos brancos e não falam."),
        ClueDef("sonho_comum", "O mesmo sonho", "Na pensão, todos sonharam com a mesma igreja no fundo do mar. Uma voz chamou cada um pelo nome por trás de uma porta de bronze."),
        ClueDef("turma_1919", "A Turma de 1919", "Ferraz reconheceu vocês no portão. Segundo o médico, todos foram pacientes do asilo sete anos atrás."),
        ClueDef("fichas", "As fichas de 1919", "As fichas têm fotos de vocês em 1919. O tratamento Sono Profundo durou 47 sessões."),
        ClueDef("desenho_porta", "O desenho de Lúcio", "O menino Lúcio desenha sempre a mesma coisa: uma porta no fundo do mar, e vocês de mãos dadas diante dela."),
        ClueDef("sino_acorda", "Como acordar os pacientes", "O sino da igreja submersa pode acordar os pacientes. Procurem o badalo no chão da igreja e encaixem a peça no sino."),
        ClueDef("celeste_hidro", "Onde Irmã Celeste dorme", "Celeste indicou a cisterna da sala de banhos. Os enfermeiros parecem não perceber a presença dela."),
        ClueDef("celeste_morta", "A verdade sobre Irmã Celeste", "Vocês retiraram o corpo de Celeste da cisterna. Ela já estava morta havia semanas quando apareceu para vocês."),
        ClueDef("promessa", "A promessa de 1919", "Em 1919, Celeste prometeu chamar vocês de volta se a Porta começasse a abrir novamente."),
        ClueDef("diario_ferraz", "O diário do Dr. Ferraz", "Ferraz descobriu que os pacientes podiam compartilhar o mesmo sonho. Ele quer usar esse tratamento para abrir a Porta sob a ilha."),
        ClueDef("plano_ferraz", "A Grande Sessão", "À meia-noite da lua nova, Ferraz pretende fazer sessenta pacientes sonharem juntos para abrir a Porta."),
        ClueDef("nome_verdadeiro", "O nome da criatura", "O ser que dorme atrás da Porta se chama Thal-Nhuun. Dizer o nome de trás para a frente pode mantê-lo adormecido."),
        ClueDef("paredes", "O que vocês escreveram nas paredes", "Na parede da Ala Leste, vocês deixaram um aviso sobre o sino da igreja submersa. Em 1919, quase foi preciso deixar alguém do outro lado da Porta para segurá-la."),
        ClueDef("escada_capela", "A escada da capela", "Sob o altar da capela do asilo, uma escada de pedra desce até a igreja afundada."),
        ClueDef("lembranca", "A lembrança de 1919", "Na última sessão, o grupo tentou fechar a Porta. Vocês puxaram de volta a pessoa que tentou ficar do outro lado e sobrou uma fresta."),
    )

    val quests = listOf(
        QuestDef("q_carta", "O pedido de Celeste", listOf("Descobrir por que Celeste pediu que vocês voltassem ao Breu", "Investigar o tratamento de Ferraz no asilo da ilha", "Impedir que a Porta se abra por completo")),
        QuestDef("q_1919", "O ano que vocês esqueceram", listOf("Descobrir o que aconteceu com vocês em 1919", "Lembrar como terminou a sessão 47")),
        QuestDef("q_celeste", "Onde está Irmã Celeste?", listOf("Encontrar Irmã Celeste", "Dar descanso a ela")),
        QuestDef("q_lucio", "O menino que desenha portas", listOf("Tirar Lúcio da Grande Sessão")),
    )

    val locations = listOf(
        LocationDef("estacao", "Ponto de ônibus", 0.155f, 0.28f, "O último ônibus deixa os passageiros na entrada da vila.", listOf("pensao")),
        LocationDef("pensao", "Pensão Iracema", 0.19f, 0.485f, "Sobrado azul descascado, com cheiro de peixe frito e alfazema.", listOf("estacao", "largo")),
        LocationDef("largo", "Largo da Matriz", 0.35f, 0.385f, "Praça de areia diante da igreja, com um coreto torto.", listOf("pensao", "igreja", "cemiterio", "cais")),
        LocationDef("igreja", "Igreja de Sant'Ana", 0.385f, 0.265f, "Igreja caiada de 1751, com um sino que toca sozinho.", listOf("largo")),
        LocationDef("cemiterio", "Cemitério da Encosta", 0.18f, 0.135f, "Cruzes tortas no morro, de frente para o mar.", listOf("largo")),
        LocationDef("cais", "Cais dos Pescadores", 0.46f, 0.55f, "Trapiche de madeira podre e canoas viradas na areia.", listOf("largo", "praia", "travessia")),
        LocationDef("praia", "Praia do Breu", 0.295f, 0.66f, "Areia escura onde os sonâmbulos entram no mar.", listOf("cais")),
        LocationDef("travessia", "O canal", 0.65f, 0.59f, "Meia légua de água escura entre a vila e a ilha.", listOf("cais", "asilo")),
        LocationDef("asilo", "Asilo Santa Clara do Mar", 0.81f, 0.4f, "Casarão de três andares na Ilha da Vigília, de janelas gradeadas.", listOf("travessia", "ala_leste", "fundo")),
        LocationDef("ala_leste", "Ala Leste", 0.91f, 0.33f, "A ala fechada desde 1919.", listOf("asilo")),
        LocationDef("fundo", "Igreja submersa", 0.78f, 0.74f, "As ruínas da antiga igreja da ilha ficam sob a capela do asilo.", listOf("asilo", "porta")),
        LocationDef("porta", "A Porta", 0.84f, 0.88f, "Uma caverna sob o mar e uma porta de bronze maior que uma igreja.", listOf("fundo")),
    )

    val milestones = listOf(
        MilestoneDef("chegada", "O grupo chegou a Sant'Ana do Breu na véspera da lua nova, com cartas de Irmã Celeste."),
        MilestoneDef("obitos", "O grupo descobriu os próprios nomes no livro de óbitos de 1919."),
        MilestoneDef("sonho", "O grupo sonhou o mesmo sonho: uma porta de bronze no fundo do mar."),
        MilestoneDef("ato1", "Fim do Ato I: às 3h33, a vila inteira caminhou dormindo para o mar, e o grupo atravessou para a ilha com Mestre Arrais."),
        MilestoneDef("ferraz", "O Dr. Ferraz recebeu o grupo como 'a Turma de 1919'."),
        MilestoneDef("celeste", "O grupo encontrou o corpo de Irmã Celeste na cisterna da hidroterapia."),
        MilestoneDef("ato2", "Fim do Ato II: a Grande Sessão começou, e o grupo desceu sob a ilha."),
        MilestoneDef("lembranca", "O grupo lembrou o que fez em 1919."),
        MilestoneDef("final", "O destino da Porta foi decidido."),
    )

    /** Prefácio: lido antes da primeira cena, para situar o grupo. */
    val prologue = listOf(
        PrologueSection("Brasil, 1926", """
            É junho de 1926, inverno. No litoral sul, no fim de uma estrada de terra, fica Sant'Ana do Breu, uma vila de pescadores de casas caiadas e ruas de areia.

            Em frente à vila, numa ilha de pedra negra, funciona o Asilo Santa Clara do Mar, um hospital psiquiátrico dirigido por um médico famoso, o Dr. Otaviano Ferraz.
        """),
        PrologueSection("A carta", """
            Há três semanas, alguém enviou uma carta a cada um de vocês. Todas traziam a mesma mensagem escrita à mão. Quem assinava era a Irmã Celeste, enfermeira do asilo.

            "Venham ao Breu antes da lua nova. Preciso da ajuda de vocês outra vez. Sei que talvez não se lembrem de mim."

            Ninguém se lembra de Celeste. Quando foi que vocês a ajudaram pela primeira vez?
        """),
        PrologueSection("Quem são vocês", """
            Vocês têm profissões e histórias diferentes. Mas todos têm uma falha na memória. Conseguem se lembrar de 1918 e de 1920. De 1919, ninguém se lembra de um dia sequer.
        """, party = true),
        PrologueSection("Onde vocês estão", """
            É noite e chove fino. Vocês viajam no último ônibus da estrada de terra, sacolejando há horas, sem saber que os outros passageiros vão para o mesmo lugar. Pela janela, já aparece o mar. A lua nova começa amanhã.
        """),
        PrologueSection("Como o medo funciona aqui", """
            Cada personagem tem Lucidez. O que vocês virem pode desgastá-la, e quem perde demais começa a ver coisas que não estão lá. Conversar, se esconder e fugir são sempre caminhos válidos. Lutar quase nunca resolve.
        """),
    )

    val endings = listOf(
        EndingDef("fim_despertar", "O despertar", "fim_despertar",
            "A Porta se fecha. Os pacientes acordam e vocês os ajudam a subir a escada até a capela.\n\nAo amanhecer, os moradores do Breu abrem as portas de casa. Pela primeira vez em meses, ninguém acordou dentro do mar."),
        EndingDef("fim_vigilia", "A Vigília", "fim_vigilia",
            "A Porta permanece fechada porque uma pessoa do grupo a segura pelo outro lado. Os pacientes conseguem voltar à superfície. Na vila, os moradores param de andar durante o sono.\n\nToda madrugada, às 3h33, eles ouvem a mesma voz em sonho. \"Estou bem. Ainda estou segurando a Porta.\""),
        EndingDef("fim_mare", "Maré Alta", "fim_mare",
            "Mestre Arrais leva vocês de volta à vila. Da praia, os moradores continuam andando para o mar. A Porta ficou aberta.\n\nAnos depois, mesmo morando longe do litoral, vocês ainda acordam às 3h33 de cada lua nova com os pés molhados."),
        EndingDef("fim_sonho", "Bom Dia, Turma de 1919", "fim_sonho",
            "Vocês abrem os olhos em camas de ferro no asilo. O calendário marca junho de 1919. Ferraz ainda tem o cabelo preto.\n\n\"Bom dia. Sonharam de novo que voltavam aqui sete anos depois?\"\n\nEle abre o caderno e escreve \"Sessão 47\"."),
        EndingDef("fim_internados", "A Turma de 1926", "fim_internados",
            "Quando vocês acordam, estão presos na Ala Leste. É junho de 1926. Ferraz voltou a tratar vocês como pacientes.\n\nNa parede, alguém escreveu \"Não esqueça\". Vocês reconhecem a letra, mas já não lembram o que deveriam guardar na memória. A cada lua nova, a Porta se abre um pouco mais."),
    )

    val epilogue = listOf(
        EpilogueFragment(all(flag("lucio_salvo"), nao(final("fim_mare", "fim_sonho", "fim_internados"))), "Lúcio deixou a ilha pela mão de vocês. Hoje ele mora na pensão com Dona Iracema e desenha outras coisas: barcos, sol, um homem de cachimbo que diz ser o avô dele. Nunca mais uma porta."),
        EpilogueFragment(all(flag("lucio_salvo"), final("fim_mare")), "Lúcio deixou a ilha com vocês no barco de Mestre Arrais. Hoje mora com vocês, longe do mar. Desenha barcos, sol, um homem de cachimbo. Nunca mais uma porta."),
        EpilogueFragment(all(flag("lucio_amigo"), final("fim_sonho", "fim_internados")), "Na cama ao lado, um menino desenha sem parar: barcos, sol, um homem de cachimbo. Diz que se chama Lúcio e que conhece vocês de algum lugar."),
        EpilogueFragment(all(noFlag("lucio_salvo"), flag("lucio_amigo"), nao(final("fim_sonho", "fim_internados"))), "De Lúcio, ninguém soube mais. Na parede do quarto dele, no asilo, ficou o último desenho: vocês de mãos dadas, e a porta, desta vez, fechada."),
        EpilogueFragment(all(flag("celeste_sepultada"), nao(final("fim_mare", "fim_sonho", "fim_internados"))), "O corpo de Irmã Celeste foi enterrado de verdade no cemitério da encosta, de frente para o mar, com Padre Elias rezando sóbrio pela primeira vez em anos. A cruz dela nunca mais amanhece molhada."),
        EpilogueFragment(all(flag("celeste_encontrada"), noFlag("celeste_sepultada"), nao(final("fim_mare", "fim_sonho", "fim_internados"))), "A cisterna da hidroterapia foi esvaziada e lacrada. Às vezes, os novos enfermeiros juram ouvir uma freira cantarolando no fundo seco, contente, como quem enfim pode dormir."),
        EpilogueFragment(all(flag("tiao_dorme"), nao(final("fim_mare", "fim_sonho", "fim_internados"))), "Tião dormiu três dias e três noites e acordou seco, magro, chorando, com fome. Disse uma única frase: 'Mãe, eu sonhei com o fundo.' Dona Iracema nunca mais cantou a cantiga do Breu."),
        EpilogueFragment(all(flag("tiao_desfeito"), nao(final("fim_sonho", "fim_internados"))), "Dona Iracema fechou a pensão. Dizem que ela passa as noites na praia, cantando para o mar, esperando que ele devolva o filho mais uma vez."),
        EpilogueFragment(all(flag("ferraz_rendido"), nao(final("fim_mare", "fim_sonho", "fim_internados"))), "O Dr. Otaviano Ferraz foi internado no próprio asilo, a pedido dele mesmo. Passa os dias anotando sonhos que não tem mais."),
        EpilogueFragment(all(flag("ferraz_derrotado"), noFlag("ferraz_rendido"), nao(final("fim_sonho", "fim_internados"))), "Do Dr. Ferraz, sobrou um pincenê de ouro quebrado nos degraus da igreja afogada. O resto, o mar levou."),
        EpilogueFragment(all(rel("vila", 2), nao(final("fim_mare", "fim_sonho", "fim_internados"))), "No Breu, o povo chama vocês de 'os que acordaram a vila'. Na festa de Sant'Ana, o sino toca ao meio-dia em honra de vocês, por alguém que segura a corda."),
        EpilogueFragment(all(Cond.RelationBelow("vila", 0), nao(final("fim_mare", "fim_sonho", "fim_internados"))), "No Breu, ninguém fala o nome de vocês. Quando perguntam, os velhos dizem que vieram uns forasteiros na lua nova e bateram em gente dormindo, e cospem no chão."),
        EpilogueFragment(all(flag("lembraram"), nao(final("fim_sonho", "fim_internados"))), "E vocês lembram de 1919: das sessões, da água morna, da Porta, da promessa. Lembrar dói. Mas é de vocês."),
        EpilogueFragment(Cond.LucidezAtMost(3), "Pelo menos um de vocês nunca mais voltou inteiro. Fala sozinho às vezes, olha muito para a água, e acorda todas as noites, sem falta, às 3h33."),
    )

    val flagNames = mapOf(
        "cantiga" to "saber a cantiga do Breu", "tiao_dorme" to "Tião acalmado", "tiao_desfeito" to "Tião desfeito",
        "arrais_aceita" to "o barqueiro aceita levar vocês", "arrais_pago" to "a volta paga ao barqueiro", "puxados_mar" to "puxados para o mar",
        "obitos_vistos" to "ter visto os próprios nomes nos óbitos", "ferraz_desconfia" to "o doutor desconfia", "celeste_encontrada" to "o corpo de Celeste encontrado",
        "celeste_sepultada" to "Celeste sepultada", "lucio_amigo" to "Lúcio confia em vocês", "lucio_salvo" to "Lúcio salvo",
        "damiao_vencido" to "Damião derrotado", "capturados" to "capturados pela Irmandade", "levados_sessao" to "levados à Grande Sessão de camisa de força", "lembraram" to "lembrar de 1919",
        "missa_rezada" to "missa rezada pelos afogados", "sino_tocado" to "sino afogado tocado", "arauto_vencido" to "Arauto vencido",
        "ferraz_derrotado" to "Ferraz derrotado", "ferraz_rendido" to "Ferraz rendido", "ferraz_revelado" to "Ferraz mostrou quem é",
        "badalo_preso" to "badalo preso no sino afogado", "nome_dito" to "nome dito ao contrário",
    )

    val actTitles = mapOf(1 to "Ato I — A Vila que Não Dorme", 2 to "Ato II — Santa Clara do Mar", 3 to "Ato III — O Que Sonha Sob o Sal")
}
