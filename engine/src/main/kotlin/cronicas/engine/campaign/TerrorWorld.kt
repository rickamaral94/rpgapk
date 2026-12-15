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

    const val WORLD_BRIEF = """Mundo: Brasil, junho de 1926, inverno, lua nova. Sant'Ana do Breu é uma vila de pescadores no litoral sul, de casas caiadas descascando, ruas de areia, uma igreja colonial com um sino que toca sozinho às 3h33 e um cemitério na encosta. Em frente, numa ilha de pedra negra, fica o Asilo de Alienados Santa Clara do Mar, dirigido pelo psiquiatra Dr. Otaviano Ferraz, famoso pelo tratamento do 'Sono Profundo'. Os investigadores receberam cartas de uma enfermeira do asilo, Irmã Celeste, dizendo que 'ele sabe o nome de vocês'. Eles não se lembram, mas em 1919 todos foram pacientes do asilo, e a memória daquele ano foi apagada. Sob a ilha há uma igreja afundada num terremoto de 1749 e, mais fundo ainda, uma Porta: lá dorme e sonha uma entidade antiga, Aquele que Sonha Sob o Sal, cujo sonho vaza para quem dorme perto do mar. Na vila, os moradores andam dormindo até a praia; alguns entram no mar e voltam errados. Não há magia de fantasia: há ciência, fé, livros proibidos e coisas que a mente não aguenta. Moeda: mil-réis. Tom: terror psicológico e cósmico, lento, sensorial, ambíguo; o medo vem do que não se vê, de lembranças que não batem e da dúvida sobre o que é real. Sem gore gratuito. Conversar, fugir e esconder-se são sempre caminhos válidos; lutar quase nunca resolve."""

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
                Topic("quartos", "A senhora estava nos esperando?", "Os quartos estão prontos desde terça, meu filho. A Irmã Celeste avisou que vocês vinham. Achei que chegariam na semana passada. Enfim, o importante é que chegaram.", relationDelta = 0),
                Topic("cantiga", "Que cantiga é essa que a senhora canta?", "É a cantiga do Breu. Minha avó cantava pra gente não sonhar com o mar. Começa assim. 'Dorme, dorme, sem descer...' Enquanto alguém canta, ele não entra. Aprendam, meus filhos. Vocês vão precisar.", effects = listOf(marca("cantiga"))),
                Topic("tiao", "Quem está no quarto dos fundos?", "É o meu Tião. Na lua nova do ano passado, ele entrou no mar dormindo. Três dias depois, voltou andando pela areia. Desde então, não fala e a roupa dele nunca seca. Mas ainda é meu filho. Por favor, não abram aquela porta.", clue = "tiao_voltou"),
                Topic("ilha", "O que a senhora sabe do asilo na ilha?", "É da ilha que vêm os sonhos, meu filho. Desde que o doutor começou o tal do Sono Profundo, ninguém aqui descansa. Em 1919, muita gente morreu no asilo. Disseram que era febre. Eu lavava a roupa dos internos. Ainda lembro de alguns rostos.", requires = Cond.Visited("c1_igreja"), clue = "febre_1919"),
            )),
        Npc("elias", "Padre Elias Montenegro", "Vigário de Sant'Ana do Breu",
            "Padre magro e desalinhado, de batina manchada, barba por fazer e um hálito de cachaça que nenhum incenso disfarça.",
            "Descobrir por que o sino toca sozinho e se perdoar pelo que assinou em 1919.", "npc_elias", "vila",
            "Culpado, irônico, bêbado e lúcido demais. Cita a Bíblia e ri de nervoso.",
            listOf(
                Topic("sino", "Por que o sino toca às três e trinta e três?", "O sino toca sozinho. A corda nem se mexe, mas o badalo bate no bronze. Desde a Quaresma, acontece toda madrugada, às três e trinta e três. Uma noite subi à torre. O sino estava molhado de água salgada. Como a água foi parar lá em cima?", clue = "sino_sozinho"),
                Topic("1919", "O que aconteceu em 1919?", "Em 1919, trinta e um internos morreram numa semana. O doutor disse que era febre. Mandou os caixões lacrados e proibiu que fossem abertos. Eu assinei os registros sem ver os corpos. Engraçado... Tenho a impressão de que já vi vocês antes.", requires = Cond.Visited("c1_igreja"), clue = "febre_1919"),
                Topic("igreja_velha", "Existe outra igreja no Breu?", "A primeira igreja do Breu ficava na ilha. Foi construída em 1702 e afundou no terremoto de 1749, com o padre lá dentro. Usaram o bronze que recuperaram para fazer o sino daqui. Dizem que o sino antigo ainda está lá embaixo e que um chama o outro.", clue = "igreja_afundada"),
                Topic("confissao", "O senhor quer se confessar, padre?", "Já pensaram? Um padre se confessando aos fiéis. Eu vi o doutor partir para a ilha com um caixote de livros. Quando voltou, os olhos eram os mesmos, mas parecia que outra pessoa olhava por eles.", requires = rel("vila", 1), effects = listOf(xp(15))),
            )),
        Npc("arrais", "Mestre Joaquim Arrais", "Barqueiro do Breu",
            "Velho pescador de pele de couro curtido, um olho leitoso e mãos enormes. Fuma cachimbo de barro com o fornilho virado para baixo, 'pra chuva não entrar'.",
            "Pagar uma dívida antiga: ele levou para a ilha gente que nunca trouxe de volta.", "npc_arrais", "vila",
            "Lacônico, supersticioso, fala por provérbios do mar. Não olha a água de frente.",
            listOf(
                Topic("travessia", "O senhor nos leva até a ilha?", "Levo. Só de noite e na maré cheia, quando dá pra passar pelas pedras. Cobro a volta adiantada. Quem paga a volta, volta."),
                Topic("reconhece", "O senhor nos conhece de algum lugar?", "Conheço. Em 1919 levei todos vocês pra ilha. Uma noviça de branco foi junto. Nunca trouxe nenhum de vocês de volta. Agora me digam uma coisa. Como é que vocês estão aqui?", clue = "arrais_1919"),
                Topic("mar", "O que tem na água, mestre?", "Debaixo da água fica a igreja velha. Debaixo da igreja tem uma porta de bronze. Meu avô dizia que quem bate nela deste lado acorda o que dorme do outro. Eu prefiro deixar quieto.", clue = "igreja_afundada"),
            )),
        Npc("ferraz", "Dr. Otaviano Ferraz", "Diretor do Asilo Santa Clara do Mar",
            "Homem alto e elegante de cinquenta anos, terno cinza impecável, pincenê de ouro e uma voz macia que nunca se altera. As unhas estão sempre úmidas.",
            "Realizar a Grande Sessão: pôr todos para sonhar o mesmo sonho e abrir a Porta, que ele chama de 'o inconsciente do mundo'.", "npc_ferraz", "asilo",
            "Gentil, paciente, paternal e absolutamente seguro. Trata todos como pacientes. Nunca levanta a voz; sorri quando mentem para ele.",
            listOf(
                Topic("boasvindas", "O senhor sabe quem nós somos?", "Claro que sei. Vocês foram meus melhores pacientes, a Turma de 1919. Não se preocupem com o que esqueceram. Fui eu que cuidei das lembranças de vocês. Fiquem à vontade. Os quartos continuam os mesmos.", clue = "turma_1919"),
                Topic("sono", "O que é o Sono Profundo?", "É um tratamento que combina um sedativo, água morna e a voz do médico. Quando o sono se aprofunda, os pacientes se encontram no mesmo sonho. Imaginem o que podemos descobrir lá dentro. E o que podemos curar."),
                Topic("celeste", "Onde está a Irmã Celeste?", "A Irmã Celeste está de licença por esgotamento nervoso. Ela se apegava demais aos internos. Por que a pergunta? Alguém disse que a viu?", effects = listOf(marca("ferraz_desconfia"))),
                Topic("porta", "O que existe embaixo da ilha, doutor?", "Há um lugar escuro onde algo muito antigo sonha. Esse lugar também existe dentro de cada um de vocês. Aqui na ilha, eu sei exatamente onde fica.", requires = clue("diario_ferraz"), clue = "plano_ferraz"),
            ),
            presentIf = noFlag("ferraz_revelado")),
        Npc("celeste", "Irmã Celeste", "Enfermeira do asilo",
            "Freira jovem de hábito cinza, sempre úmido na barra, com um véu que pinga no chão sem fazer barulho. Tem a pele muito branca e cheira a mar.",
            "Que vocês fechem a Porta, como prometeram em 1919.", "npc_celeste", "asilo",
            "Urgente, sussurrante, aflita; responde a perguntas com perguntas e nunca encosta em ninguém.",
            listOf(
                Topic("carta", "Foi a senhora que nos escreveu?", "Sim. Em 1919, antes que o doutor apagasse as lembranças de vocês, eu fiz uma promessa. Quando a Porta voltasse a se abrir, eu chamaria cada um pelo nome. Foi por isso que escrevi. Será que demorei demais?", clue = "promessa"),
                Topic("chave", "Como entramos na Ala Leste?", "Tomem a chave da Ala Leste. Foi lá que vocês dormiram durante sete meses. Não deixem Damião ver a chave.", effects = listOf(ganha("chave_ala_leste"))),
                Topic("onde", "Onde a senhora dorme, irmã?", "Na água morna, na sala de hidroterapia. É lá que eu fico. Vocês também estão sentindo esse frio?", clue = "celeste_hidro"),
            ),
            presentIf = noFlag("celeste_encontrada")),
        Npc("lucio", "Lúcio", "Interno de nove anos",
            "Menino magro de cabelo raspado e camisola de interno, que desenha com carvão a mesma imagem, de novo e de novo.",
            "Voltar para o pai, um pescador que entrou no mar e não voltou.", "npc_lucio", "asilo",
            "Calmo demais para uma criança. Fala devagar, como quem repete o que ouviu num sonho.",
            listOf(
                Topic("desenho", "O que você está desenhando, Lúcio?", "É a Porta. Fica no fundo do mar, debaixo da igreja que afundou. Olha, aqui estão vocês de mãos dadas. Sempre desenho vocês na frente da Porta. Podem ficar com a folha. Eu faço outra.", effects = listOf(ganha("desenho_lucio"), marca("lucio_amigo")), clue = "desenho_porta"),
                Topic("sino", "Você sabe como fechar a porta?", "Quando o sino toca do lado de lá, todo mundo acorda do lado de cá. Só que o sino de lá perdeu o badalo. Tá no chão da igreja velha.", clue = "sino_acorda"),
                Topic("nome", "Quem fala com você nos sonhos?", "Ele não fala. Ele sonha e a gente ouve. Sabe o barulho que a água faz quando desce pelo ralo? O nome dele parece esse barulho.", effects = listOf(abala("1"))),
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
            "A porta se abre sozinha. Tião está de pé no meio do quarto, pingando. Ele levanta os braços como quem pede colo.",
            "Um quarto estreito: a cama e o armário dão cobertura; a porta para o corredor fica Longe.",
            spawns("tiao" to 1), enemiesStartNear = true,
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.PERSPICACIA), 11, "Cantar a cantiga do Breu até ele se acalmar", requires = flag("cantiga")),
            fleeDc = 10,
            outcomes = mapOf(
                VITORIA to out("Tião cai de joelhos e se desfaz numa poça de água do mar, areia e algas. Do corredor, Dona Iracema grita um grito que vocês vão ouvir por muitos anos. No meio da poça, há um papel dobrado, seco: o mapa de uma escada que desce da capela do asilo.", pista("escada_capela"), relacao("vila", -2), horror(12, "1", "1d4", "o que restou de Tião"), marca("tiao_desfeito")),
                NEGOCIACAO to out("Vocês cantam, a voz tremendo: 'Dorme, dorme, sem descer...' Tião abaixa os braços, deita na cama encharcada e fecha os olhos brancos. Da boca dele sai, junto com a areia, um papel dobrado e seco: o mapa de uma escada que desce da capela do asilo. Dona Iracema, na porta, chora e agradece.", pista("escada_capela"), relacao("vila", 1), marca("tiao_dorme"), xp(40)),
                FUGA to out("Vocês saem do quarto e seguram a porta com o corpo. Do outro lado, algo arranha a madeira, devagar, até amanhecer.", next = "c1_pensao_noite"),
                RENDICAO to out("Vocês param de lutar. Tião abraça um de vocês, e o abraço é o fundo do mar: frio, escuro, sem ar. Quando ele solta, vocês estão no corredor, encharcados, e a porta está fechada.", abala("1d4", Alvo.ATIVO), next = "c1_pensao_noite"),
                DERROTA to out("Vocês acordam no corredor, encharcados de água salgada, com Dona Iracema cantando baixinho ao lado. Ela não diz nada. Só canta.", abala("1d3", Alvo.TODOS), next = "c1_pensao_noite"),
            ),
            aiBrief = "Tião, filho de Dona Iracema, que entrou no mar dormindo e voltou errado: inchado, pingando, de olhos brancos. Não é mau; é triste e faminto de calor humano. A cantiga do Breu o acalma."),
        Encounter("e_sonambulos", "A procissão das 3h33", "cena_sonambulos",
            "Dezenas de moradores descem a rua de camisola, de olhos abertos, cantarolando de boca fechada. Quando vocês ficam no caminho, mãos frias agarram seus braços e puxam, com força, para o mar.",
            "Areia fofa e barcos virados na praia dão cobertura; a água fica Longe, por enquanto.",
            spawns("sonambulo" to 1, "sonambulo" to 1, "sonambulo" to 2, "sonambulo" to 3, "sonambulo" to 4), enemiesStartNear = true,
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.MEDICINA, Skill.PERSPICACIA), 12, "Acordar os sonâmbulos chamando cada um pelo nome, com calma"),
            fleeDc = 11,
            outcomes = mapOf(
                VITORIA to out("Os moradores caem na areia, desacordados, alguns sangrando. Um deles acorda, olha para vocês e grita: 'Assassinos!' Quando o sol nascer, o Breu inteiro vai saber quem bateu em velhos de camisola na beira do mar.", relacao("vila", -2), horror(10, "0", "1d3", "o que vocês fizeram"), next = "c1_praia"),
                NEGOCIACAO to out("Um a um, vocês seguram rostos e dizem nomes: 'Dona Zefa, acorda. Seu Bené, acorda.' Os olhos voltam a ver. As pessoas choram, sem saber onde estão, com os pés na água gelada. Elas olham para vocês como se olha para um milagre.", relacao("vila", 2), xp(50), acalma("1"), next = "c1_praia"),
                FUGA to out("Vocês se soltam e correm pela areia até as pedras do cais. Atrás de vocês, a procissão continua, sem pressa, até a água.", next = "c1_praia"),
                RENDICAO to out("Vocês deixam as mãos frias levarem vocês. A água sobe até a cintura, até o peito. Lá no fundo, algo sonha com vocês. É Mestre Arrais quem puxa vocês para dentro do barco pelos cabelos.", abala("1d4", Alvo.TODOS), marca("puxados_mar"), next = "c1_praia"),
                DERROTA to out("Vocês acordam na areia, de madrugada, com água salgada nos pulmões e Mestre Arrais batendo nas costas de vocês. 'Mais um pouco e vocês iam junto', ele diz.", abala("1d3", Alvo.TODOS), marca("puxados_mar"), next = "c1_praia"),
            ),
            aiBrief = "Os moradores do Breu, sonâmbulos, caminham para o mar às 3h33 de olhos abertos, cantarolando. São vítimas inocentes; machucá-los tem consequências. Chamar pelo nome e acordar com calma funciona."),
        Encounter("e_banheira", "A coisa da banheira", "cena_hidroterapia",
            "A água da banheira mais funda borbulha. Uma mão branca, comprida demais, se agarra na borda de louça. Depois outra. Depois uma terceira.",
            "Banheiras de louça e colunas dão cobertura; o corredor fica Longe, depois de um chão escorregadio.",
            spawns("coisa_banheira" to 1, "afogado" to 3), enemiesStartNear = false,
            fleeDc = 12, canSurrender = false,
            outcomes = mapOf(
                VITORIA to out("A coisa afunda de volta na banheira e não sobe mais. A água fica parada. No fundo da cisterna, atrás da última banheira, algo cinza flutua: um hábito de freira.", xp(30), next = "c2_hidroterapia"),
                FUGA to out("Vocês correm pelo chão molhado e trancam a porta da hidroterapia. Algo bate do outro lado, molhado, uma vez, duas, e depois desiste.", next = "c2_patio"),
                DERROTA to out("Vocês acordam amarrados em camisas de força, numa sala de azulejos brancos. Alguém tirou vocês da água. Alguém que não quer vocês mortos. Ainda.", next = "c2_contencao"),
            ),
            aiBrief = "Um interno que passou anos no fundo da cisterna de hidroterapia e virou outra coisa. Puxa as pessoas para a água. Pode-se fugir."),
        Encounter("e_enfermeiros", "A Irmandade do Sono", "cena_corredor",
            "'Pacientes fora do leito', diz Damião, estalando os dedos. Enfermeiros de olhos vermelhos saem das portas com seringas e cassetetes. 'Hora do remédio.'",
            "Corredor comprido: macas e carrinhos de remédio dão cobertura; a escada fica Longe.",
            spawns("enfermeiro" to 1, "damiao" to 1, "enfermeiro" to 2, "enfermeiro" to 3, "enfermeiro" to 4),
            negotiation = Negotiation(listOf(Skill.ENGANACAO, Skill.INTIMIDACAO), 14, "Convencer os enfermeiros de que o doutor mandou chamar vocês"),
            fleeDc = 12,
            outcomes = mapOf(
                VITORIA to out("Damião cai sobre o carrinho de remédios, e os frascos se espalham pelo chão. No bolso do avental dele, entre terços e seringas, há uma chave de ferro molhada, com uma etiqueta: 'Ala Leste'.", ganha("chave_ala_leste"), marca("damiao_vencido"), relacao("asilo", -1), next = "c2_patio"),
                NEGOCIACAO to out("Os enfermeiros se entreolham. Damião cospe no chão. 'Se o doutor mandou, o doutor que explique.' Eles deixam vocês passar, mas um deles segue vocês com os olhos até a porta.", xp(30), next = "c2_patio"),
                FUGA to out("Vocês viram o carrinho de remédios no corredor e correm escada abaixo, com o barulho de vidro quebrado atrás.", next = "c2_patio"),
                RENDICAO to out("Vocês erguem as mãos. Damião sorri. A agulha entra, e o teto fica muito longe.", next = "c2_contencao"),
                DERROTA to out("Os cassetetes e as agulhas fazem o trabalho. O mundo fica macio, depois escuro.", next = "c2_contencao"),
            ),
            aiBrief = "Enfermeiros da Irmandade do Sono, cultistas que servem ao Dr. Ferraz, e o enorme enfermeiro-chefe Damião. Querem vocês sedados, não mortos: o doutor precisa de vocês para a Grande Sessão."),
        Encounter("e_afogados", "Os fiéis da igreja afogada", "cena_igreja_afogada",
            "Nos bancos da igreja afundada, com água pela cintura, os afogados estão sentados como numa missa. Quando a lanterna passa por eles, todos se levantam ao mesmo tempo.",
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
        Encounter("e_arauto", "O Rei Afogado", "cena_porta",
            "A Porta de bronze se abre um palmo, e por ele sai o Rei Afogado: braços, rostos, cabelos, redes, tudo costurado pela água. Ao lado dele, o Dr. Ferraz ergue as mãos como um regente. 'Sejam bem-vindos à Grande Sessão.'",
            "A caverna é um anfiteatro de pedra molhada: pilares de sal dão cobertura; a Porta e o Arauto ficam Perto do altar, e os internos adormecidos, Longe, em círculo.",
            spawns("arauto" to 1, "ferraz_inimigo" to 2, "enfermeiro" to 3, "afogado" to 4), enemiesStartNear = false,
            fleeDc = 14, canSurrender = true,
            outcomes = mapOf(
                VITORIA to out("O Rei Afogado desaba em água, e a água escorre de volta pela fresta da Porta como pelo ralo de uma banheira. O Dr. Ferraz está de joelhos, rindo e chorando, com o pincenê quebrado. A Porta continua entreaberta. Do outro lado, algo vira de lado no sono.", marca("arauto_vencido"), marca("ferraz_derrotado"), next = "c3_silencio"),
                FUGA to out("Vocês correm pela escada de pedra, com o canto de mil bocas atrás, e não olham para trás. Nem quando a água começa a subir.", next = "fim_mare"),
                RENDICAO to out("Vocês largam tudo. O doutor sorri, aliviado como um pai. 'Isso. Deitem. Deixem a água morna fazer o resto.'", next = "fim_internados"),
                DERROTA to out("A última coisa que vocês veem é o rosto do Dr. Ferraz, muito perto, ajeitando o pincenê. 'Calma. Já, já vocês não vão lembrar de nada disso.'", next = "fim_internados"),
            ),
            aiBrief = "O clímax: o Arauto do Fundo, feito de todos os afogados, e o Dr. Ferraz regendo a Grande Sessão diante da Porta de bronze. O canto do Arauto ataca a mente."),
        Encounter("e_ferraz", "O doutor, sozinho", "cena_porta",
            "O canto se quebrou. O Rei Afogado se desmancha, gritando com mil bocas, e o Dr. Ferraz pega do chão o bisturi de prata do ritual. 'Vocês não sabem o que estão desfazendo. Eu vou ter que operar.'",
            "A caverna treme: pilares de sal dão cobertura; o doutor fica Perto do altar.",
            spawns("ferraz_inimigo" to 1, "arauto_fraco" to 2, "enfermeiro" to 3, "enfermeiro" to 4), enemiesStartNear = false,
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.MEDICINA), 15, "Mostrar ao doutor o diário dele e o que ele virou", requires = item("diario_ferraz")),
            fleeDc = 12, canSurrender = true,
            outcomes = mapOf(
                VITORIA to out("O Dr. Ferraz cai sentado no altar, olhando as próprias mãos molhadas como se fossem de outra pessoa. 'Eu só queria ver o fundo', ele diz. O que resta do Arauto escorre de volta pela fresta, e a Porta range, pesada, até se fechar.", marca("ferraz_derrotado"), marca("arauto_vencido"), next = "fim_despertar"),
                NEGOCIACAO to out("Vocês leem em voz alta as anotações dele de 1919. O doutor escuta a própria voz de sete anos atrás e começa a tremer. 'Eu prometi curar vocês', ele sussurra. Ele larga o bisturi e senta no chão, como um interno.", marca("ferraz_rendido"), marca("arauto_vencido"), xp(100), next = "fim_despertar"),
                FUGA to out("Vocês deixam o doutor com o seu sonho e sobem a escada correndo. Atrás de vocês, ele volta a contar.", next = "fim_mare"),
                RENDICAO to out("Vocês param. O doutor guarda o bisturi no bolso do colete e estende a mão, gentil. 'Vamos voltar para a cama.'", next = "fim_internados"),
                DERROTA to out("O bisturi de prata brilha, e o doutor diz, muito calmo: 'Só uma picadinha.'", next = "fim_internados"),
            ),
            aiBrief = "Depois que o canto se quebra (sino, nome ou internos acordados): o Arauto se desfaz e o Dr. Ferraz, desesperado, tenta terminar a Grande Sessão com as próprias mãos."),
    )

    val clues = listOf(
        ClueDef("carta", "A carta de Irmã Celeste", "Todos vocês receberam a mesma carta, de uma enfermeira do Asilo Santa Clara do Mar: 'Venham ao Breu antes da lua nova. Ele sabe o nome de vocês. Vocês prometeram.'"),
        ClueDef("carimbo", "O carimbo do correio", "As cartas foram postadas em Sant'Ana do Breu há três semanas, todas no mesmo dia, às 3h33 da madrugada, com o correio fechado."),
        ClueDef("sino_sozinho", "O sino das 3h33", "O sino da igreja toca sozinho às 3h33 desde a quaresma. O bronze amanhece molhado de água salgada."),
        ClueDef("febre_1919", "A febre de 1919", "Em 1919, trinta e um internos do asilo morreram de uma 'febre' em uma semana. Os caixões vieram lacrados."),
        ClueDef("obitos", "Os nomes no livro de óbitos", "No livro de óbitos da paróquia de 1919, entre os mortos da febre do asilo, estão os nomes de todos vocês."),
        ClueDef("tumulo_celeste", "O túmulo fresco", "No cemitério há uma cruz nova: 'Irmã Celeste do Mar, 1901–1926'. Foi enterrada sem corpo, há três semanas. A carta de vocês foi escrita depois."),
        ClueDef("arrais_1919", "O que o barqueiro lembra", "Mestre Arrais levou vocês para a ilha em 1919, com uma noviça de branco, e nunca trouxe ninguém de volta."),
        ClueDef("igreja_afundada", "A igreja afundada", "A primeira matriz do Breu, de 1702, ficava na ilha e afundou no terremoto de 1749. O sino da vila foi fundido com o bronze dela; dizem que um sino chama o outro. Sob a igreja, uma porta de bronze."),
        ClueDef("tiao_voltou", "Os que voltam do mar", "Quem entra no mar dormindo às vezes volta dias depois, inchado, pingando, de olhos brancos, sem falar."),
        ClueDef("sonho_comum", "O mesmo sonho", "Na primeira noite no Breu, vocês sonharam o mesmo sonho: andar debaixo d'água até uma porta de bronze que diz o nome de vocês."),
        ClueDef("turma_1919", "A Turma de 1919", "O Dr. Ferraz afirma que vocês foram pacientes dele em 1919, e que ele mesmo apagou a memória daquele ano."),
        ClueDef("fichas", "As fichas de 1919", "No arquivo, fichas com fotos de vocês mais jovens: 'Sono Profundo, sessões 1 a 47. Pacientes reagiram bem à supressão de memória. Óbito registrado para fins administrativos.'"),
        ClueDef("desenho_porta", "O desenho de Lúcio", "O menino Lúcio desenha sempre a mesma coisa: uma porta no fundo do mar, e vocês de mãos dadas diante dela."),
        ClueDef("sino_acorda", "O sino que acorda", "Segundo Lúcio, quando o sino da igreja afundada toca, todo mundo acorda do sonho. Mas o sino de lá perdeu o badalo, que caiu no chão da igreja velha."),
        ClueDef("celeste_hidro", "Onde Irmã Celeste dorme", "Irmã Celeste diz que 'fica' na hidroterapia, na água morna. Ninguém mais no asilo fala com ela, nem olha para ela."),
        ClueDef("celeste_morta", "A verdade sobre Irmã Celeste", "O corpo de Irmã Celeste está no fundo da cisterna da hidroterapia, há três semanas. Quem falou com vocês todo esse tempo não estava viva."),
        ClueDef("promessa", "A promessa de 1919", "Em 1919, antes de terem a memória apagada, vocês fizeram Celeste prometer que os chamaria de volta quando a Porta abrisse de novo."),
        ClueDef("diario_ferraz", "O diário do Dr. Ferraz", "Sete anos de anotações: o Sono Profundo é uma ponte para o sonho da entidade sob a ilha. A Turma de 1919 abriu uma fresta na Porta; o doutor quer abri-la de vez."),
        ClueDef("plano_ferraz", "A Grande Sessão", "Nesta lua nova, na maré mais alta do ano, o Dr. Ferraz vai sedar todos os internos (e vocês) ao mesmo tempo, diante da Porta, para que o sonho atravesse."),
        ClueDef("nome_verdadeiro", "O nome que soa como um ralo", "O nome da entidade, anotado pelo doutor letra por letra: Thal-Nhuun, Aquele que Sonha Sob o Sal. Dito ao contrário, dizem os livros, faz o sonhador virar de lado e dormir mais fundo."),
        ClueDef("paredes", "O que vocês escreveram nas paredes", "Nas paredes da Ala Leste, na letra de vocês mesmos: 'NÃO ESQUEÇA'. 'A PORTA É O SINO'. 'ALGUÉM TEM QUE FICAR'."),
        ClueDef("escada_capela", "A escada da capela", "Sob o altar da capela do asilo, uma escada de pedra desce até a igreja afundada."),
        ClueDef("lembranca", "A lembrança de 1919", "Vocês lembram: em 1919, a Turma inteira desceu até a Porta durante o Sono Profundo. Vocês a fecharam por pouco, e um de vocês quase ficou do lado de lá."),
    )

    val quests = listOf(
        QuestDef("q_carta", "Ele sabe o nome de vocês", listOf("Descobrir quem mandou as cartas e por quê", "Atravessar até o Asilo Santa Clara do Mar", "Fechar a Porta")),
        QuestDef("q_1919", "O ano que vocês esqueceram", listOf("Descobrir o que aconteceu com vocês em 1919", "Lembrar")),
        QuestDef("q_celeste", "Onde está Irmã Celeste?", listOf("Encontrar Irmã Celeste", "Dar descanso a ela")),
        QuestDef("q_lucio", "O menino que desenha portas", listOf("Tirar Lúcio da Grande Sessão")),
    )

    val locations = listOf(
        LocationDef("estacao", "Ponto da jardineira", 0.155f, 0.28f, "Onde o ônibus da estrada de terra deixa os viajantes, e vai embora depressa.", listOf("pensao")),
        LocationDef("pensao", "Pensão Iracema", 0.19f, 0.485f, "Sobrado azul descascado, com cheiro de peixe frito e alfazema.", listOf("estacao", "largo")),
        LocationDef("largo", "Largo da Matriz", 0.35f, 0.385f, "Praça de areia diante da igreja, com um coreto torto.", listOf("pensao", "igreja", "cemiterio", "cais")),
        LocationDef("igreja", "Igreja de Sant'Ana", 0.385f, 0.265f, "Igreja caiada de 1751, com um sino que toca sozinho.", listOf("largo")),
        LocationDef("cemiterio", "Cemitério da Encosta", 0.18f, 0.135f, "Cruzes tortas no morro, de frente para o mar.", listOf("largo")),
        LocationDef("cais", "Cais dos Pescadores", 0.46f, 0.55f, "Trapiche de madeira podre e canoas viradas na areia.", listOf("largo", "praia", "travessia")),
        LocationDef("praia", "Praia do Breu", 0.295f, 0.66f, "Areia escura onde os sonâmbulos entram no mar.", listOf("cais")),
        LocationDef("travessia", "O canal", 0.65f, 0.59f, "Meia légua de água escura entre a vila e a ilha.", listOf("cais", "asilo")),
        LocationDef("asilo", "Asilo Santa Clara do Mar", 0.81f, 0.4f, "Casarão de três andares na Ilha da Vigília, de janelas gradeadas.", listOf("travessia", "ala_leste", "fundo")),
        LocationDef("ala_leste", "Ala Leste", 0.91f, 0.33f, "A ala fechada desde 1919.", listOf("asilo")),
        LocationDef("fundo", "Igreja afogada", 0.78f, 0.74f, "A matriz de 1702, no fundo da ilha, e o que existe embaixo dela.", listOf("asilo", "porta")),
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

            Em frente à vila, numa ilha de pedra negra, funciona o Asilo Santa Clara do Mar, um hospital para doentes mentais dirigido por um médico famoso, o Dr. Otaviano Ferraz.
        """),
        PrologueSection("A carta", """
            Há três semanas, cada um de vocês recebeu, em cidades diferentes, a mesma carta escrita à mão. Quem assinava era a Irmã Celeste, enfermeira do asilo.

            "Venham ao Breu antes da lua nova. Ele sabe o nome de vocês. Vocês prometeram."

            Nenhum de vocês conhece Irmã Celeste. Nenhum de vocês se lembra de ter prometido nada. Mesmo assim, ninguém conseguiu jogar a carta fora.
        """),
        PrologueSection("Quem são vocês", """
            Vocês são gente da cidade, com profissões e passados diferentes. Há uma coisa em comum, que ninguém comenta: um ano inteiro da vida de vocês, 1919, ficou apagado na memória, como uma fotografia que pegou chuva.
        """, party = true),
        PrologueSection("Onde vocês estão", """
            É noite e chove fino. Vocês viajam no último ônibus da estrada de terra, sacolejando há horas, sem saber que os outros passageiros vão para o mesmo lugar. Pela janela, já aparece o mar. A lua nova começa amanhã.
        """),
        PrologueSection("Como o medo funciona aqui", """
            Cada personagem tem Lucidez. O que vocês virem pode desgastá-la, e quem perde demais começa a ver coisas que não estão lá. Conversar, se esconder e fugir são sempre caminhos válidos. Lutar quase nunca resolve.
        """),
    )

    val endings = listOf(
        EndingDef("fim_despertar", "O Sino que Acorda", "fim_despertar",
            "A Porta se fecha com um estrondo de bronze que atravessa a rocha. Lá em cima, às 3h33, o sino de Sant'Ana toca pela última vez, e desta vez acorda a vila. Os moradores do Breu abrem os olhos em suas camas. Muitos choram sem saber por quê. Vocês ajudam os internos a subir a escada. Lá fora, o dia amanhece. Agora vocês se lembram de tudo."),
        EndingDef("fim_vigilia", "A Vigília", "fim_vigilia",
            "Uma pessoa do grupo fica do outro lado da Porta para mantê-la fechada. Os demais conduzem os internos até a superfície. No Breu, ninguém mais entra no mar enquanto dorme. Mas, toda noite, às 3h33, os moradores sonham com um rosto conhecido no fundo da água. A voz diz baixinho. 'Está tudo bem. Ainda estou segurando.'"),
        EndingDef("fim_mare", "Maré Alta", "fim_mare",
            "Vocês deixam a ilha no barco de Mestre Arrais. As luzes do asilo se apagam uma a uma. A maré continua a subir. Na praia, os moradores entram no mar de olhos abertos, cantando. Vocês sobrevivem e vão morar longe do litoral. Mesmo assim, a cada lua nova, acordam às 3h33 com os pés molhados."),
        EndingDef("fim_sonho", "Bom Dia, Turma de 1919", "fim_sonho",
            "Vocês acordam em camas de ferro. Pelas grades da janela, dá para ver o mar e a vila. O calendário marca junho de 1919. O Dr. Ferraz ainda tem o cabelo todo preto. Ele ajeita os óculos e sorri. 'Bom dia. Tiveram aquele sonho de novo? O da vila, da pensão e da carta?' Ele anota algo no caderno. 'Vamos começar a sessão de hoje.'"),
        EndingDef("fim_internados", "A Turma de 1926", "fim_internados",
            "Vocês acordam na Ala Leste, nos mesmos quartos de 1919. O Dr. Ferraz é gentil e a comida é boa. Quase todas as noites, o Sono Profundo traz um descanso sem sonhos. Às vezes vocês encontram um aviso na parede. 'Não esqueça.' A letra é de vocês, mas ninguém se lembra de ter escrito. A cada lua nova, a Porta se abre mais um palmo."),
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
