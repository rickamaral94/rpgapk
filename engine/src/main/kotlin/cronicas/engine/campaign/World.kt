package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.CombatOutcome.*

/*
 * "A Luz de Brisaleira" — aventura original em três atos.
 * Mundo: a Costa de Ondral, à beira do Mar Cinzento.
 */
object World {

    const val WORLD_BRIEF = """Mundo: a Costa de Ondral, litoral frio e rochoso à beira do Mar Cinzento. Brisaleira é uma vila de pescadores no alto das falésias, com casas de pedra caiada, redes estendidas e um templo dedicado às marés. Na ilhota do Penedo do Vigia fica o Farol da Vigília, ligado à vila por um passadiço de pedra que só aparece na maré baixa. A luz do farol vem da Pedra-Aurora, um cristal que brilha quando a faroleira canta para ele. À noite, do mar sobe a Bruma, uma névoa espessa onde se ouvem vozes e onde vagam os Afogados, espíritos pálidos de marinheiros mortos. Há magia discreta: preces que curam, estudiosos que conjuram luz e fogo azul. Moeda: moedas de sal (ms). Tom: mistério costeiro, melancolia e coragem; violência possível, mas negociação e investigação são sempre caminhos válidos."""

    val factions = listOf(
        Faction("vila", "Vila de Brisaleira", "Pescadores teimosos e hospitaleiros, liderados por Benedita Coralina."),
        Faction("consorcio", "Consórcio do Sal Branco", "Companhia mercante de Porto Aurífero que controla o comércio de sal e as rotas da costa."),
        Faction("recife", "Filhos do Recife", "Povo do mar que vive nas grutas da costa sul, guardião de cantos antigos."),
        Faction("rosa", "Rosa Vidal", "Capitã dos mercenários Lanternas Pardas."),
        Faction("tome", "Tomé Maresia", "Neto da faroleira."),
    )

    val npcs = listOf(
        Npc("benedita", "Benedita Coralina", "Líder de Brisaleira",
            "Mulher de cinquenta anos, xale de lã verde, mãos calejadas de quem já puxou rede. Fala rápido e olha muito para o mar.",
            "Quer o farol aceso e a vila protegida, mas também precisa pagar as dívidas da vila.", "npc_benedita", "vila",
            "Prática, cansada, defensiva quando o assunto é o passado da vila ou o Consórcio. Trata os heróis com educação apressada.",
            listOf(
                Topic("farol", "O que aconteceu com o farol?", "Há três noites a luz simplesmente sumiu. Na manhã seguinte, a porta do farol estava aberta e a Ilda tinha desaparecido. Ontem a Gaivota Rubra bateu nas pedras por causa da escuridão.", requires = not(aqui("a2_benedita"))),
                Topic("ilda", "Quem é a faroleira?", "Ilda Maresia. Setenta anos, teimosa como uma craca. Ninguém mais sabe cantar para a Pedra-Aurora. O neto dela, o Tomé, mora na casa amarela do alto.", requires = not(aqui("a2_benedita"))),
                Topic("consorcio", "Que forasteiros de casaco pardo são esses?", "Gente de passagem... comerciantes. O Consórcio do Sal Branco, a companhia que controla o comércio de sal, tem negócios em toda a costa. Isso não tem nada a ver com o farol.", requires = all(clue("casacos_pardos"), not(clue("benedita_acordo"))), effects = listOf(marca("desconfia_benedita"))),
                Topic("venda", "Por que a senhora vendeu o farol ao Consórcio?", "(Ela fecha os olhos.) Porque a vila deve mais do que pesca num ano inteiro. O Consórcio prometeu quitar tudo e manter a luz acesa. Eu não sabia que iam levar a Ilda. Juro que não sabia.", requires = clue("benedita_acordo")),
                Topic("passado", "O que a senhora sabe sobre a Estrela de Ondral?", "Foi um naufrágio, muito antes de construírem o farol. Coisa de velhos. Não perca tempo com isso.", requires = all(clue("estrela_ondral"), not(clue("lanternas_falsas"))), effects = listOf(marca("desconfia_benedita"))),
                Topic("lanternas", "A senhora sabia das lanternas falsas?", "(Ela demora a responder.) Toda alcaide, que é como chamamos quem governa a vila, recebe a chave do arquivo e uma frase: \"O que está no fundo fica no fundo.\" Eu nunca abri aquele diário. Achei que não abrir me deixava inocente.", requires = clue("lanternas_falsas")),
            )),
        Npc("joca", "Joca Ferrugem", "Taverneiro da Âncora Torta",
            "Homem redondo de barba ruiva desbotada, avental manchado de vinho de algas. Sabe de tudo que acontece na vila.",
            "Quer a vila calma e os clientes pagando.", "npc_joca", "vila",
            "Fofoqueiro simpático, fala com gírias de marinheiro, adora uma moeda e uma boa história.",
            listOf(
                Topic("forasteiros", "Algum forasteiro diferente por aqui?", "Uns seis, de casaco pardo, chegaram há uma semana. Pagam com moeda nova do Consórcio e bebem pouco — mau sinal. Ficam rondando o passadiço.", clue = "casacos_pardos"),
                Topic("ilda", "Como andava a Ilda?", "Estranha. Comprou velas demais, andava com um caderno velho debaixo do braço e foi duas vezes para os lados da Gruta das Conchas, onde vive o povo do Recife."),
                Topic("rosa", "Quem é a mulher de capa cinzenta?", "Diz que é viajante. Viajante não senta de costas para a parede e de olho na porta, né?", requires = Cond.Visited("a1_taverna")),
            )),
        Npc("rosa", "Rosa Vidal", "Capitã dos Lanternas Pardas",
            "Mulher alta de cabelo curto grisalho, uma cicatriz atravessando o queixo, capa cinzenta sobre um gibão de couro.",
            "Foi contratada para \"recuperar propriedade\", mas não gosta de sequestrar velhas.", "npc_rosa", "rosa",
            "Seca, direta, irônica. Respeita coragem e honestidade; despreza bajulação.",
            listOf(
                Topic("quem", "Para quem você trabalha?", "Para quem paga. Desta vez, o Inspetor Lázaro Quina, do Consórcio. Ele diz que a pedra do farol é propriedade do Consórcio.", requires = clue("insignia_rosa"), clue = "nome_quina"),
                Topic("duvidas", "Você concorda com o que estão fazendo?", "Me contrataram para escoltar carga, não para prender uma avó num armazém de sal. Quina quer que ela cante a pedra para fora do esconderijo. Ela se recusa.", requires = all(rel("rosa", 1), noFlag("ilda_resgatada")), clue = "plano_quina"),
            )),
        Npc("tome", "Tomé Maresia", "Neto da faroleira",
            "Menino de catorze anos, magro, olhos vermelhos de não dormir, segurando um molho de chaves.",
            "Quer a avó de volta e tem medo de que ninguém acredite nele.", "npc_tome", "tome",
            "Assustado, desconfiado de adultos, mas se abre com quem é gentil. Fala pouco e baixo.",
            listOf(
                Topic("avo", "O que sua avó fazia nos últimos dias?", "Ela cantava uma canção que eu nunca tinha ouvido, de noite, para a pedra. Dizia: \"o coração só abre com a canção\". E falava da Gruta do Eco, embaixo do farol.", requires = rel("tome", 1), clue = "cancao_ilda"),
                Topic("noite", "O que você viu na noite em que a luz apagou?", "Acordei e a luz já estava apagada. Vi lanternas no passadiço... muitas. E ouvi alguém gritando o nome da vovó."),
            )),
        Npc("nilo", "Nilo das Redes", "Marinheiro sobrevivente da Gaivota Rubra",
            "Pescador jovem com o braço numa tipoia, ainda tremendo de frio.",
            "Quer entender o que viu na bruma e chorar os companheiros.", "npc_nilo", "vila",
            "Abalado, supersticioso, fala aos pedaços.",
            listOf(
                Topic("naufragio", "O que aconteceu com a Gaivota Rubra?", "Não tinha luz no farol. Aí apareceu uma luz verde na bruma e vozes chamando a gente pelo nome. O capitão virou o leme para elas... e as pedras vieram.", clue = "vozes_bruma"),
            )),
        Npc("quina", "Lázaro Quina", "Inspetor do Consórcio do Sal Branco",
            "Homem esguio de casaca cinza impecável, luvas brancas mesmo na lama das salinas, bengala de prata.",
            "Levar a Pedra-Aurora para Porto Aurífero: a Academia das Luzes pagará uma fortuna e o Consórcio controlará as rotas.", "npc_quina", "consorcio",
            "Cortês, frio, sempre razoável na superfície. Acredita sinceramente que lucro e ordem são a mesma coisa. Nunca levanta a voz.",
            listOf(
                Topic("pedra", "Por que o Consórcio quer a pedra?", "Uma pedra que acende sozinha vale mais nas mãos de quem pode protegê-la. Em Porto Aurífero ela iluminaria cem navios, não meia dúzia de barcos de pesca.", clue = "plano_quina"),
                Topic("direito", "Com que direito?", "Com o direito de quem pagou. Benedita assinou a venda do farol para quitar as dívidas da vila. Está tudo em papel.", clue = "benedita_acordo"),
                Topic("ilda", "Onde está Ilda Maresia?", "A senhora Maresia é nossa hóspede, no armazém. Está bem tratada. Sairá assim que colaborar.", requires = all(clue("nome_quina"), noFlag("ilda_resgatada")), clue = "paradeiro_ilda"),
                Topic("ilda_solta", "E agora que Ilda está livre?", "(Ele limpa uma mancha invisível da luva.) A senhora Maresia era uma garantia, não um objetivo. A pedra continua escondida, e o contrato continua assinado. Sou um homem paciente.", requires = flag("ilda_resgatada")),
            )),
        Npc("salua", "Saluá", "Cantora das Marés dos Filhos do Recife",
            "Anciã de pele curtida pelo sal, tranças brancas enfeitadas com conchas, voz grave que ecoa na gruta.",
            "Libertar os espíritos de seu povo, presos na bruma há cento e vinte anos.", "npc_salua", "recife",
            "Calma, enigmática, fala por imagens do mar. Testa a sinceridade de quem chega antes de confiar.",
            listOf(
                Topic("lenda", "O que é a Pedra-Aurora para vocês?", "Para nós, ela é o Coração do Recife. Foi arrancada de nós na noite em que a Estrela de Ondral se partiu nas pedras. Enquanto ela brilha naquele farol, nossos mortos não descansam.", requires = rel("recife", 1), clue = "coracao_recife"),
                Topic("ilda", "Vocês conhecem Ilda Maresia?", "A guardiã da luz veio a nós com um diário velho e lágrimas nos olhos. Eu dei a ela minha concha-canto como promessa. Ela ia devolver o coração... antes que ele se partisse.", requires = any(item("concha_canto"), rel("recife", 1))),
                Topic("rachadura", "O que acontece se a pedra se partir?", "A pedra está rachando. Na maré grande, se ninguém cantar a passagem, a bruma inteira se levanta com fúria. Nem vila, nem barco, nem farol.", requires = rel("recife", 1), clue = "rachadura"),
            )),
        Npc("taren", "Taren", "Guerreiro dos Filhos do Recife",
            "Rapaz de vinte anos, tatuagens de ondas nos braços, arpão de osso de baleia sempre à mão.",
            "Vingar seu povo e recuperar o Coração, nem que seja à força.", "npc_taren", "recife",
            "Impetuoso, orgulhoso, sarcástico com os \"da vila\". Respeita quem enfrenta a Prova da Maré ou o vence de forma justa.",
            listOf(
                Topic("raiva", "Por que tanto ódio da vila?", "Seus avós acenderam lanternas falsas para afundar um navio cheio do meu povo. Depois roubaram nosso coração e o puseram numa torre para enfeitar a vergonha.", clue = "lanternas_falsas"),
                Topic("caminho", "Existe outra entrada para a Gruta do Eco?", "Pelo mar, num barco do Recife, por baixo do farol. Só mostro a quem merece.", requires = flag("taren_respeita"), effects = listOf(marca("barco_recife"))),
            )),
        Npc("anselmo", "Frei Anselmo", "Guardião do Arquivo do Templo das Marés",
            "Monge muito velho, curvado, de hábito azul desbotado e óculos de vidro grosso.",
            "Carrega há décadas um segredo que o envergonha.", "npc_anselmo", "vila",
            "Gentil, culpado, fala em sussurros e cita provérbios do mar.",
            listOf(
                Topic("arquivo", "O que guarda o arquivo?", "Crônicas, mapas de correntes, registros de nascimentos... e alguns livros que talvez fosse melhor queimar."),
                Topic("estrela", "O que sabe da Estrela de Ondral?", "(Ele tira os óculos.) Sei que os fundadores desta vila pediram perdão ao mar a vida inteira. Procure o diário do primeiro faroleiro.", requires = all(clue("estrela_ondral"), noFlag("diario_obtido"))),
                Topic("diario", "O que fazemos com o diário?", "Agora ele é de vocês, e o peso também. Carreguei esse segredo por quarenta anos. Façam com ele o que eu não tive coragem de fazer.", requires = flag("diario_obtido")),
            )),
        Npc("estivador_docas", "Bento das Cordas", "Estivador das docas",
            "Homem forte de mãos rachadas pelo sal, que carrega caixotes no cais desde menino. Não olha nos olhos de quem pergunta demais.",
            "Quer o pagamento que o Consórcio prometeu e sumir da vila antes da maré grande.", "inimigo_estivador", "vila",
            "Nervoso, evasivo, fala baixo e depressa quando está com medo. Não é mau: está comprado e arrependido.",
            listOf(
                Topic("caixote", "Quem mandou embarcar o caixote lacrado?", "Eu só carrego, moço. Quem manda é quem paga. E quem paga não gosta de pergunta.", requires = noFlag("estivador_falou")),
                Topic("confissao", "Conta de novo o que você carregou na Gaivota Rubra.", "Era oca, a pedra. Oca por dentro, com sininhos de bronze. O inspetor queria ouvir como os mortos reagiam. Eu não sabia que o barco ia pras pedras, juro.", requires = flag("estivador_falou"), clue = "isca_do_consorcio"),
            )),
        Npc("ilda", "Ilda Maresia", "Faroleira da Vigília",
            "Senhora pequena e rija de setenta anos, cabelo branco preso em coque, voz afinada de quem canta há meio século.",
            "Devolver o Coração do Recife antes que ele se parta, e reparar o crime dos antepassados.", "npc_ilda", "vila",
            "Firme, mordaz, carinhosa com o neto. Não tem medo de ninguém e detesta ser tratada como frágil.",
            listOf(
                Topic("tome", "Quer notícias do Tomé?", "(A voz dela falha pela primeira vez.) Ele está bem? Aquele menino tem a teimosia da avó. Quando isto acabar, eu mesma subo a ladeira da casa amarela para puxar a orelha dele.", requires = aqui("a2_ilda")),
                Topic("quina", "O que Quina queria da senhora?", "Que eu cantasse a pedra para fora da parede. Ele tem contrato, tem guardas, tem chá em xícara de porcelana. Só não tem a voz. E a minha ele não levou.", requires = aqui("a2_ilda"), clue = "plano_quina"),
                Topic("escolha", "O que a senhora faria no nosso lugar?", "Acendi essa luz por quarenta anos sem saber o que ela custava. Agora sei. A vila precisa de luz, mas não ao preço de prender os mortos de outro povo. A escolha é de vocês. Só peço que escolham olhando para o mar.", requires = aqui("a3_decisao")),
            )),
    )

    val enemies = listOf(
        EnemyDef("estivador", "Estivador brigão", "Homem forte e bêbado, de punhos enormes.", 9, 11, 3, "1d4+1", false, 0, 10, "inimigo_estivador"),
        EnemyDef("mercenario", "Lanterna Parda (espadachim)", "Mercenário de casaco pardo com espada curta e lanterna no cinto.", 13, 14, 4, "1d8+2", false, 1, 25, "inimigo_mercenario"),
        EnemyDef("besteiro", "Lanterna Parda (besteiro)", "Mercenário com besta leve, prefere ficar à distância.", 10, 13, 4, "1d8+1", true, 2, 25, "inimigo_besteiro"),
        EnemyDef("guarda", "Guarda do Consórcio", "Soldado de uniforme branco e couraça polida.", 15, 15, 4, "1d8+2", false, 0, 30, "inimigo_guarda"),
        EnemyDef("afogado_menor", "Afogado errante", "Vulto pálido e gotejante, de olhos vazios.", 7, 10, 3, "1d6", false, 0, 10, "inimigo_afogado_errante", morale = false),
        EnemyDef("afogado", "Afogado da bruma", "Espírito de marinheiro com algas no lugar dos cabelos; seu toque gela os ossos.", 14, 11, 4, "1d6+2", false, 0, 25, "inimigo_afogado", morale = false),
        EnemyDef("capitao_afogado", "Capitão Afogado", "O espírito do capitão da Estrela de Ondral, coroado de corais negros.", 30, 12, 5, "1d10+3", false, 1, 80, "inimigo_capitao", morale = false,
            special = EnemySpecial("Lamento das Profundezas", 3, Condition.AMEDRONTADO, 1, Attr.INU, 12, description = "solta um lamento que gela a alma")),
        EnemyDef("guerreiro_recife", "Guerreiro do Recife", "Lutador ágil que arremessa dardos de osso.", 12, 13, 4, "1d6+2", true, 2, 25, "inimigo_recife"),
        EnemyDef("taren_inimigo", "Taren", "O jovem guerreiro do Recife, rápido e furioso com seu arpão.", 30, 14, 5, "1d8+3", false, 3, 90, "inimigo_taren", morale = false,
            special = EnemySpecial("Arpão Puxador", 2, Condition.CAIDO, 1, Attr.FOR, 13, description = "arremessa o arpão e puxa a corda")),
        EnemyDef("quina_inimigo", "Lázaro Quina", "O inspetor luta com uma bengala-espada e truques sujos.", 38, 15, 6, "2d6+3", false, 3, 120, "inimigo_quina", morale = false,
            special = EnemySpecial("Sal nos Olhos", 3, Condition.ATORDOADO, 1, Attr.DES, 13, description = "atira um punhado de sal grosso nos olhos")),
    )

    private fun spawns(vararg s: Pair<String, Int>) = s.map { Spawn(it.first, it.second) }

    val encounters = listOf(
        Encounter("e_briga", "Briga na Âncora Torta", "cena_taverna",
            "Os estivadores largam as canecas e arregaçam as mangas. Mesas são empurradas para o lado.",
            "Mesas viradas servem de cobertura; o balcão fica Longe da confusão.",
            spawns("estivador" to 1, "estivador" to 2, "estivador" to 4), enemiesStartNear = true,
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.INTIMIDACAO), 11, "Acalmar os ânimos ou mostrar que não vale a pena"),
            fleeDc = 10,
            outcomes = mapOf(
                VITORIA to out("Os estivadores ficam gemendo no chão. Joca serve uma rodada por conta da casa e cochicha: \"Desde que os casacos pardos chegaram, todo mundo anda com o pavio curto. Ficam rondando o passadiço toda noite.\"", pista("casacos_pardos")),
                NEGOCIACAO to out("Os estivadores resmungam, mas voltam às canecas. Um deles, envergonhado, conta que uns forasteiros de casaco pardo pagaram bebida para falarem mal da faroleira.", pista("casacos_pardos")),
                FUGA to out("Vocês saem pela porta dos fundos sob uma chuva de canecas.", next = "a1_vila"),
                RENDICAO to out("Vocês erguem as mãos. Os estivadores riem, levam algumas moedas e mandam vocês embora.", ouro(-5), next = "a1_vila"),
                DERROTA to out("Vocês acordam na rua, doloridos, com os bolsos mais leves.", ouro(-5), next = "a1_vila"),
            ),
            aiBrief = "Briga de taverna sem intenção de matar: os estivadores estão bêbados e nervosos."),
        Encounter("e_afogados_docas", "Vultos na Bruma", "cena_docas",
            "A bruma engole as docas. Formas pálidas emergem da água, gotejando, murmurando nomes.",
            "Pilhas de caixotes oferecem cobertura; o cais estreito deixa todos Perto.",
            spawns("afogado_menor" to 1, "afogado_menor" to 1, "afogado_menor" to 2, "afogado_menor" to 3, "afogado" to 4),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.HISTORIA, Skill.ARCANISMO), 13, "Falar com os mortos e prometer ouvi-los"),
            fleeDc = 11, canSurrender = false,
            outcomes = mapOf(
                VITORIA to out("Os vultos se desfazem em gotas. O último sussurra, quase com doçura: \"devolvam... o coração...\"", pista("vozes_bruma")),
                NEGOCIACAO to out("Os afogados param. Um deles inclina a cabeça e diz, com voz de água: \"A luz nos prende. Devolvam o coração.\" E afundam em silêncio.", pista("vozes_bruma"), marca("ouviu_afogados"), xp(15)),
                FUGA to out("Vocês correm pelas vielas até a praça, com o frio da bruma nas costas.", next = "a1_vila"),
                DERROTA to out("Vocês acordam ao amanhecer nas tábuas molhadas, tremendo. Nilo cuidou de vocês durante a noite.", next = "a1_vila"),
            ),
            aiBrief = "Espíritos de afogados atacam nas docas; não são malignos, estão presos e confusos."),
        Encounter("e_farol", "Lanternas no Farol", "cena_farol",
            "Mercenários de casaco pardo reviram o farol à luz de lanternas. Um grita: \"Peguem eles!\"",
            "A escada em espiral dá cobertura; o salão de entrada é estreito.",
            spawns("mercenario" to 1, "besteiro" to 1, "mercenario" to 2, "besteiro" to 3, "mercenario" to 4),
            negotiation = Negotiation(listOf(Skill.INTIMIDACAO, Skill.PERSUASAO), 14, "Convencer os mercenários de que não vale a pena morrer pelo Consórcio"),
            fleeDc = 12,
            outcomes = mapOf(
                VITORIA to out("O último mercenário de pé larga a espada. Interrogado, ele cospe: \"O Inspetor Quina paga a gente. A velha tá presa no armazém das salinas e não quer cantar. A pedra sumiu antes de a gente chegar!\"", pista("nome_quina"), pista("paradeiro_ilda"), next = "a1_farol_topo"),
                NEGOCIACAO to out("Os mercenários se entreolham e abaixam as armas. \"Quina não paga o suficiente pra isso.\" Antes de sair, um deles resmunga que a pedra já tinha sumido quando chegaram.", pista("nome_quina"), next = "a1_farol_topo"),
                FUGA to out("Vocês sobem a escada e trancam o alçapão. Depois de muito praguejar, os mercenários desistem e vão embora pelo passadiço.", next = "a1_farol_topo"),
                RENDICAO to out("Os mercenários amarram vocês e levam suas moedas. Ao amanhecer, Tomé corta as cordas com uma faca de peixe.", ouro(-10), marca("humilhados"), next = "a1_conselho"),
                DERROTA to out("Tudo escurece. Vocês acordam ao amanhecer, amarrados, e Tomé corta as cordas. Os mercenários foram embora.", marca("humilhados"), next = "a1_conselho"),
            ),
            aiBrief = "Mercenários do Consórcio revistando o farol atrás da pedra; são profissionais, não fanáticos."),
        Encounter("e_salinas_guardas", "Alarme nas Salinas", "cena_salinas",
            "\"Intrusos!\" Os guardas do Consórcio cercam vocês entre montes de sal branco.",
            "Montes de sal servem de cobertura; os tanques de salmoura atrapalham a passagem.",
            spawns("guarda" to 1, "besteiro" to 1, "guarda" to 2, "besteiro" to 3, "guarda" to 4), enemiesStartNear = true,
            negotiation = Negotiation(listOf(Skill.ENGANACAO, Skill.PERSUASAO), 14, "Convencer os guardas de que foi um engano"),
            outcomes = mapOf(
                VITORIA to out("Os guardas caem ou fogem. O caminho até o armazém está livre.", relacao("consorcio", -2), marca("infiltrado"), next = "a2_armazem"),
                NEGOCIACAO to out("Os guardas, desconfiados, escoltam vocês de volta ao portão. Quina saberá disso.", marca("quina_alerta"), next = "a2_salinas"),
                FUGA to out("Vocês escapam pelos tanques de salmoura, encharcados.", next = "a2_encruzilhada"),
                RENDICAO to out("Os guardas tomam suas moedas e os jogam na estrada.", ouro(-15), relacao("consorcio", -1), next = "a2_encruzilhada"),
                DERROTA to out("Vocês acordam na estrada, sem algumas moedas.", ouro(-15), relacao("consorcio", -1), next = "a2_encruzilhada"),
            ),
            aiBrief = "Guardas do Consórcio protegendo as salinas."),
        Encounter("e_salinas", "Ataque às Salinas", "cena_salinas",
            "Vocês avançam contra o acampamento. Quina recua para trás dos guardas, ajeitando as luvas.",
            "Montes de sal dão cobertura; o armazém de madeira fica ao fundo, Longe.",
            spawns("guarda" to 1, "guarda" to 1, "besteiro" to 1, "mercenario" to 2, "besteiro" to 3, "guarda" to 4),
            negotiation = Negotiation(listOf(Skill.INTIMIDACAO, Skill.PERSUASAO), 15, "Exigir trégua"),
            outcomes = mapOf(
                VITORIA to out("Os guardas caem ou fogem. Quina escapa numa carroça rumo às falésias. Agora nada separa vocês do armazém.", relacao("consorcio", -3), marca("quina_fugiu"), marca("infiltrado"), pista("paradeiro_ilda"), next = "a2_armazem"),
                NEGOCIACAO to out("Quina ergue a mão: \"Basta. Conversemos como gente civilizada.\"", relacao("consorcio", -1), next = "a2_salinas"),
                FUGA to out("Vocês recuam para a estrada.", next = "a2_encruzilhada"),
                RENDICAO to out("Quina manda soltá-los na estrada, \"com os cumprimentos do Consórcio\".", ouro(-15), next = "a2_encruzilhada"),
                DERROTA to out("Vocês acordam numa vala à beira da estrada.", ouro(-15), next = "a2_encruzilhada"),
            ),
            aiBrief = "Ataque frontal ao acampamento do Consórcio."),
        Encounter("e_armazem", "O Armazém de Sal", "cena_armazem",
            "Entre sacos de sal, os carcereiros de Ilda sacam as armas.",
            "Pilhas de sacos dão cobertura por toda parte.",
            spawns("guarda" to 1, "mercenario" to 1, "besteiro" to 2, "guarda" to 3, "mercenario" to 4),
            negotiation = Negotiation(listOf(Skill.INTIMIDACAO, Skill.ENGANACAO), 14, "Convencer os carcereiros a entregar a prisioneira"),
            outcomes = mapOf(
                VITORIA to out("Vocês arrombam a porta do depósito. Ilda Maresia está lá, amarrada a uma cadeira, e ergue o queixo: \"Demoraram.\"", marca("ilda_resgatada"), conhece("ilda"), missao("q_ilda", 2, QuestStatus.CONCLUIDA), pista("local_pedra"), pista("rachadura"), xp(40), next = "a2_ilda"),
                NEGOCIACAO to out("Os carcereiros jogam as chaves no chão e somem. Ilda sai do depósito esfregando os pulsos: \"Demoraram.\"", marca("ilda_resgatada"), conhece("ilda"), missao("q_ilda", 2, QuestStatus.CONCLUIDA), pista("local_pedra"), pista("rachadura"), xp(40), next = "a2_ilda"),
                FUGA to out("Vocês recuam. Ilda continua presa — por enquanto.", next = "a2_encruzilhada"),
                RENDICAO to out("Os guardas expulsam vocês das salinas.", ouro(-10), next = "a2_encruzilhada"),
                DERROTA to out("Vocês acordam do lado de fora da cerca.", next = "a2_encruzilhada"),
            ),
            aiBrief = "Resgate de Ilda Maresia no armazém do Consórcio."),
        Encounter("e_duelo_taren", "A Prova do Arpão", "cena_gruta_conchas",
            "Taren gira o arpão e sorri: \"Até alguém cair. Ninguém morre hoje — a não ser de vergonha.\"",
            "O chão de conchas é escorregadio; pilares de pedra dão cobertura.",
            spawns("taren_inimigo" to 1, "guerreiro_recife" to 3),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.HISTORIA), 15, "Mostrar que vocês não são inimigos do Recife"),
            canSurrender = true,
            outcomes = mapOf(
                VITORIA to out("Taren cai de joelhos, rindo e ofegante. \"Vocês lutam como gente do mar.\" Os Filhos do Recife batem os pés em aprovação.", relacao("recife", 1), marca("taren_respeita"), xp(20)),
                NEGOCIACAO to out("Taren abaixa o arpão. \"Palavras bonitas... mas sinceras, acho.\"", relacao("recife", 1), marca("taren_respeita")),
                FUGA to out("Vocês recuam para fora da gruta, sob vaias.", next = "a2_encruzilhada"),
                RENDICAO to out("Vocês reconhecem a derrota. Taren dá de ombros: \"Pelo menos tentaram.\""),
                DERROTA to out("Vocês acordam com água salgada no rosto. Taren já está contando a história para todo mundo."),
            ),
            aiBrief = "Duelo ritual e não letal contra Taren, para ganhar respeito."),
        Encounter("e_gruta", "Ataque à Gruta das Conchas", "cena_gruta_conchas",
            "Os Filhos do Recife erguem arpões e dardos. Saluá grita para que parem, em vão.",
            "Pilares de pedra e poças fundas.",
            spawns("guerreiro_recife" to 1, "taren_inimigo" to 1, "guerreiro_recife" to 2, "guerreiro_recife" to 4),
            negotiation = Negotiation(listOf(Skill.PERSUASAO), 16, "Pedir trégua"),
            outcomes = mapOf(
                VITORIA to out("Os Filhos do Recife recuam para o fundo do mar. Saluá olha para vocês com uma tristeza antiga.", relacao("recife", -3), marca("recife_inimigo"), next = "a2_encruzilhada"),
                NEGOCIACAO to out("Saluá impõe trégua. Vocês podem sair vivos, mas não são bem-vindos.", relacao("recife", -1), next = "a2_encruzilhada"),
                FUGA to out("Vocês fogem pela trilha da praia.", relacao("recife", -1), next = "a2_encruzilhada"),
                RENDICAO to out("Os guerreiros os levam até a praia e os soltam com um aviso.", relacao("recife", -1), next = "a2_encruzilhada"),
                DERROTA to out("Vocês acordam na praia, longe da gruta.", relacao("recife", -2), next = "a2_encruzilhada"),
            ),
            aiBrief = "Ataque aos Filhos do Recife em sua própria casa."),
        Encounter("e_bruma_vila", "A Noite da Bruma", "cena_bruma",
            "A bruma invade as ruas. Os afogados saem do mar aos montes, liderados por um vulto coroado de corais negros.",
            "Barricadas de barcos virados servem de cobertura; a praça é aberta.",
            spawns("afogado" to 1, "afogado" to 1, "capitao_afogado" to 1, "afogado_menor" to 2, "afogado" to 3, "afogado_menor" to 4),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.HISTORIA, Skill.ARCANISMO), 15, "Falar ao Capitão Afogado e prometer devolver o coração"),
            canSurrender = false,
            outcomes = mapOf(
                VITORIA to out("O Capitão Afogado se desfaz em espuma. A bruma recua, por ora. A vila aplaude da janela do templo.", relacao("vila", 1), next = "a2_revelacao"),
                NEGOCIACAO to out("O Capitão Afogado inclina a coroa de corais: \"Até a maré grande, então.\" A bruma recua para o mar.", relacao("recife", 1), xp(20), next = "a2_revelacao"),
                FUGA to out("Vocês se refugiam no templo com os moradores. De manhã, há casas destruídas.", relacao("vila", -1), next = "a2_revelacao"),
                DERROTA to out("Vocês caem na lama gelada. Quando acordam, a bruma recuou sozinha, deixando estragos.", relacao("vila", -1), next = "a2_revelacao"),
            ),
            aiBrief = "Os afogados atacam a vila na noite da bruma."),
        Encounter("e_bruma_vila_aliados", "A Noite da Bruma (com aliados)", "cena_bruma",
            "A bruma invade as ruas, mas vocês não estão sozinhos: seus aliados seguram uma das ruas.",
            "Barricadas de barcos virados servem de cobertura.",
            spawns("afogado" to 1, "capitao_afogado" to 1, "afogado_menor" to 2, "afogado" to 3, "afogado_menor" to 4),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.HISTORIA, Skill.ARCANISMO), 14, "Falar ao Capitão Afogado"),
            canSurrender = false,
            outcomes = mapOf(
                VITORIA to out("O Capitão Afogado se desfaz em espuma. Com os aliados, a vila resistiu sem grandes perdas.", relacao("vila", 1), next = "a2_revelacao"),
                NEGOCIACAO to out("O Capitão Afogado recua: \"Até a maré grande.\"", relacao("recife", 1), xp(20), next = "a2_revelacao"),
                FUGA to out("Vocês recuam para o templo; os aliados cobrem a retirada.", next = "a2_revelacao"),
                DERROTA to out("Vocês caem; os aliados os arrastam para o templo.", next = "a2_revelacao"),
            ),
            aiBrief = "Ataque dos afogados à vila, com aliados ajudando."),
        Encounter("e_emboscada_eco", "Emboscada no Alçapão", "cena_gruta_eco",
            "A escada de ferro range — e uma besta dispara da escuridão. Um dos Lanternas Pardas esperava vocês: é o homem que Rosa mandou recuar na noite do desaparecimento, e ele não esqueceu a humilhação.",
            "A cisterna é estreita; os degraus molhados servem de cobertura.",
            spawns("mercenario" to 1, "besteiro" to 2, "mercenario" to 4),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.INTIMIDACAO), 13, "Convencer o mercenário de que Rosa não vai pagar pelo rancor dele"),
            fleeDc = 12,
            outcomes = mapOf(
                VITORIA to out("O mercenário cai na água da cisterna e foge pelo túnel, largando a besta. O caminho para a parede de madrepérola está livre.", next = "a3_porta"),
                NEGOCIACAO to out("Ele abaixa a besta, cuspindo no chão. \"Digam à Rosa que estamos quites.\" E some na escuridão.", next = "a3_porta"),
                FUGA to out("Vocês escorregam pelos degraus e caem na gruta, longe das flechas.", next = "a3_porta"),
                RENDICAO to out("Vocês erguem as mãos; ele leva suas moedas e some. A gruta continua à frente.", ouro(-10), next = "a3_porta"),
                DERROTA to out("Vocês acordam na água rasa da cisterna. O mercenário foi embora, e a parede de madrepérola brilha ao fundo.", next = "a3_porta"),
            ),
            aiBrief = "Emboscada de um mercenário ressentido na descida da Gruta do Eco, pelo alçapão."),
        Encounter("e_final_quina", "O Inspetor na Gruta", "cena_confronto",
            "Lázaro Quina desembainha a bengala-espada. \"Eu ofereci um acordo. Lembrem-se disso.\"",
            "Estalagmites dão cobertura; Perto da parede de madrepérola, a água chega aos joelhos.",
            spawns("quina_inimigo" to 1, "mercenario" to 1, "besteiro" to 1, "guarda" to 2, "mercenario" to 3, "besteiro" to 4),
            negotiation = Negotiation(listOf(Skill.INTIMIDACAO, Skill.PERSUASAO), 16, "Mostrar a Quina que o plano dele já fracassou", requires = any(clue("plano_quina"), flag("rosa_aliada"))),
            outcomes = mapOf(
                VITORIA to out("Quina cai de joelhos na água, a bengala partida. \"Vocês não fazem ideia do que estão jogando fora.\" Ele é amarrado.", marca("quina_derrotado"), next = "a3_decisao"),
                NEGOCIACAO to out("Quina guarda a lâmina com cuidado. \"Muito bem. O Consórcio sabe reconhecer um mau investimento.\" Ele parte com seus homens.", marca("quina_recuou"), next = "a3_decisao"),
                FUGA to out("Vocês mergulham no túnel submerso com a pedra e emergem sob o farol, deixando Quina para trás.", next = "a3_decisao"),
                RENDICAO to out("Quina recolhe a Pedra-Aurora com as luvas brancas. \"Sábia decisão.\" Os homens dele partem para o barco.", perde("pedra_aurora"), marca("pedra_perdida"), next = "a3_perseguicao"),
                DERROTA to out("Vocês caem na água gelada. Quando conseguem se levantar, Quina já levou a pedra para o barco.", perde("pedra_aurora"), marca("pedra_perdida"), next = "a3_perseguicao"),
            ),
            aiBrief = "Confronto final com Lázaro Quina e seus homens na Gruta do Eco."),
        Encounter("e_final_taren", "A Fúria de Taren", "cena_confronto",
            "Taren salta das pedras com o arpão: \"O coração volta para casa hoje, com ou sem vocês!\"",
            "Estalagmites dão cobertura; a água chega aos joelhos.",
            spawns("taren_inimigo" to 1, "guerreiro_recife" to 1, "guerreiro_recife" to 2, "guerreiro_recife" to 3, "afogado" to 4),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.HISTORIA), 15, "Lembrar Taren do que Saluá quer"),
            outcomes = mapOf(
                VITORIA to out("Taren cai sobre as conchas, mais ferido no orgulho que no corpo. Os guerreiros recuam com ele.", marca("taren_derrotado"), relacao("recife", -1), next = "a3_decisao"),
                NEGOCIACAO to out("Taren crava o arpão na areia. \"Então provem. Façam a coisa certa.\"", relacao("recife", 1), next = "a3_decisao"),
                FUGA to out("Vocês escapam pelo túnel com a pedra.", next = "a3_decisao"),
                RENDICAO to out("Taren toma a pedra com delicadeza inesperada e parte para cantar com seu povo.", perde("pedra_aurora"), marca("sem_herois"), next = "fim_passagem"),
                DERROTA to out("Quando vocês acordam, Taren já levou a pedra para Saluá.", perde("pedra_aurora"), marca("sem_herois"), next = "fim_passagem"),
            ),
            aiBrief = "Confronto final com Taren, que quer levar o coração à força."),
    )

    val clues = listOf(
        ClueDef("casacos_pardos", "Forasteiros de casaco pardo", "Seis mercenários chegaram há uma semana, pagam com moeda do Consórcio e rondam o passadiço."),
        ClueDef("insignia_rosa", "A insígnia escondida", "A mulher de capa cinzenta na taverna usa por baixo a insígnia do Consórcio do Sal Branco."),
        ClueDef("cancao_ilda", "A canção da faroleira", "Ilda cantava uma canção antiga para a pedra e dizia: \"o coração só abre com a canção\". Falava da Gruta do Eco."),
        ClueDef("estrela_ondral", "O navio Estrela de Ondral", "Uma página rasgada menciona o navio Estrela de Ondral e \"as luzes que mentiram\"."),
        ClueDef("vozes_bruma", "Vozes na bruma", "Os afogados repetem: \"devolvam o coração\". Antes do naufrágio da Gaivota Rubra, uma luz verde atraiu o barco."),
        ClueDef("selo_docas", "Caixote do Consórcio", "Um caixote do naufrágio tem o selo do Consórcio e um manifesto: \"destino Porto Aurífero — carga: pedra luminosa\"."),
        ClueDef("botas_farol", "Pegadas de botas", "Botas cravejadas de vários homens arrastaram alguém do farol até o atracadouro."),
        ClueDef("concha_farol", "Uma concha-canto no farol", "Uma flauta de concha dos Filhos do Recife estava caída na sala da lâmpada."),
        ClueDef("nome_quina", "Inspetor Lázaro Quina", "Os mercenários trabalham para o Inspetor Lázaro Quina, do Consórcio do Sal Branco."),
        ClueDef("paradeiro_ilda", "Onde está Ilda", "Ilda Maresia está presa no armazém de sal do Consórcio, nas salinas."),
        ClueDef("lanternas_falsas", "A Noite das Lanternas Falsas", "Há 120 anos, os fundadores de Brisaleira acenderam lanternas falsas para afundar a Estrela de Ondral, um navio do povo do Recife, e saquearam a carga."),
        ClueDef("coracao_recife", "O Coração do Recife", "A Pedra-Aurora é o coração sagrado do povo do Recife, roubado do naufrágio. Enquanto brilha no farol, prende os mortos na bruma."),
        ClueDef("rachadura", "A pedra está rachando", "A Pedra-Aurora está se partindo. Na maré grande, se ninguém cantar a passagem, a bruma se levantará com fúria."),
        ClueDef("local_pedra", "A Gruta do Eco", "Ilda escondeu a Pedra-Aurora na Gruta do Eco, sob o farol, atrás de uma parede de madrepérola que só abre com canto."),
        ClueDef("plano_quina", "O plano de Quina", "Quina quer forçar Ilda a cantar a pedra para fora do esconderijo e levá-la para Porto Aurífero."),
        ClueDef("isca_do_consorcio", "A isca do Consórcio", "Quina mandou embarcar na Gaivota Rubra uma réplica oca da Pedra-Aurora, com sinos de bronze, para medir a reação dos Afogados. O naufrágio foi um teste — e deu errado."),
        ClueDef("cobranca_dupla", "A cobrança dupla", "Nos livros da vila, três anos de impostos e de sal foram cobrados duas vezes. A dívida que forçou a venda do farol foi inflada pelo Consórcio."),
        ClueDef("ordem_rosa", "A ordem de Rosa", "Na noite do desaparecimento, Rosa Vidal mandou os Lanternas Pardas não machucarem Ilda. Ela protegeu a faroleira sem o Consórcio saber."),
        ClueDef("nomes_afogados", "Os nomes dos Afogados", "Três mortos da Estrela de Ondral têm nome outra vez: o capitão Salim Ondral, a cantora Luma do Recife e o grumete Pingo. Chamá-los pelo nome é chamá-los de volta a si."),
        ClueDef("benedita_acordo", "O acordo de Benedita", "Benedita assinou a venda do farol ao Consórcio para quitar as dívidas da vila."),
    )

    val quests = listOf(
        QuestDef("q_farol", "O destino do Farol da Vigília", listOf("Descobrir por que o farol apagou", "Encontrar a Pedra-Aurora", "Decidir o destino do farol")),
        QuestDef("q_ilda", "Encontrar Ilda Maresia", listOf("Procurar pistas da faroleira", "Descobrir onde ela está", "Resgatá-la")),
        QuestDef("q_faccoes", "Duas Marés", listOf("Ouvir o Consórcio e os Filhos do Recife", "Conquistar a confiança de um dos lados")),
        QuestDef("q_verdade", "Os segredos de Brisaleira", listOf("Investigar o passado da vila", "Decidir o que fazer com a verdade")),
    )

    val locations = listOf(
        LocationDef("vila", "Vila de Brisaleira", 0.53f, 0.37f, "Casas de pedra caiada no alto das falésias.", listOf("docas", "casa_ilda", "templo", "passadico", "estrada")),
        LocationDef("docas", "Docas", 0.44f, 0.42f, "Cais de madeira e o casco partido da Gaivota Rubra.", listOf("vila")),
        LocationDef("casa_ilda", "Casa da Faroleira", 0.7f, 0.28f, "Casinha amarela no ponto mais alto da vila.", listOf("vila")),
        LocationDef("templo", "Templo das Marés", 0.76f, 0.49f, "Templo de pedra azulada com o Arquivo de Sal.", listOf("vila")),
        LocationDef("passadico", "Passadiço", 0.34f, 0.32f, "Caminho de pedra que só aparece na maré baixa.", listOf("vila", "farol")),
        LocationDef("farol", "Farol da Vigília", 0.195f, 0.245f, "Torre branca no Penedo do Vigia.", listOf("passadico", "gruta_eco")),
        LocationDef("gruta_eco", "Gruta do Eco", 0.135f, 0.29f, "Caverna marinha sob o farol.", listOf("farol")),
        LocationDef("estrada", "Estrada das Falésias", 0.63f, 0.625f, "Encruzilhada entre a vila, as salinas e a praia sul.", listOf("vila", "salinas", "gruta_conchas")),
        LocationDef("salinas", "Salinas do Sal Branco", 0.8f, 0.76f, "Tanques de sal e o acampamento do Consórcio.", listOf("estrada")),
        LocationDef("gruta_conchas", "Gruta das Conchas", 0.37f, 0.79f, "Lar dos Filhos do Recife.", listOf("estrada")),
    )

    val milestones = listOf(
        MilestoneDef("chegada", "O grupo chegou a Brisaleira na noite em que o farol completava três dias apagado e aceitou investigar."),
        MilestoneDef("farol_visitado", "O grupo entrou no Farol da Vigília e encontrou o suporte da Pedra-Aurora vazio."),
        MilestoneDef("ato1", "Fim do Ato I: o grupo sabe que o Consórcio está por trás do sumiço de Ilda e que a pedra desapareceu."),
        MilestoneDef("ilda_livre", "Ilda Maresia foi resgatada do armazém do Consórcio."),
        MilestoneDef("aliado_consorcio", "O grupo aceitou trabalhar para o Consórcio do Sal Branco."),
        MilestoneDef("aliado_recife", "Os Filhos do Recife passaram a confiar no grupo."),
        MilestoneDef("verdade", "A verdade sobre a Noite das Lanternas Falsas foi revelada à vila."),
        MilestoneDef("noite_bruma", "A vila sobreviveu à Noite da Bruma."),
        MilestoneDef("ato2", "Fim do Ato II: o grupo sabe que a Pedra-Aurora está na Gruta do Eco."),
        MilestoneDef("pedra", "O grupo recuperou a Pedra-Aurora na Gruta do Eco."),
        MilestoneDef("final", "O destino do farol foi decidido."),
    )

    /** Prefácio: lido antes da primeira cena, para situar o grupo. */
    val prologue = listOf(
        PrologueSection("A Costa de Ondral", """
            No alto das falésias da Costa de Ondral, à beira do Mar Cinzento, fica Brisaleira, uma vila de pescadores de casas de pedra caiada e redes estendidas ao vento.

            Todas as noites, sobe do mar uma névoa espessa que o povo chama de Bruma. Os pescadores dizem que, lá dentro, cantam os afogados. Há cento e vinte anos, o Farol da Vigília, numa ilhota em frente à vila, guia os barcos através dela. A luz do farol vem de um cristal, a Pedra-Aurora, que só brilha quando a faroleira canta para ele.
        """),
        PrologueSection("O que aconteceu", """
            Há três noites, o farol se apagou. Ontem, sem a luz, o barco Gaivota Rubra bateu nas pedras.

            E Ilda Maresia, a velha faroleira que canta para a pedra há quarenta anos, desapareceu sem deixar recado. Sem saber a quem recorrer, a vila mandou pedir ajuda a quem passasse pela estrada da costa.
        """),
        PrologueSection("Quem são vocês", """
            Vocês são viajantes que ouviram o pedido e resolveram atender. Cada um tem o seu motivo: a recompensa, a curiosidade ou uma dívida antiga com o mar. Vocês se conheceram hoje à tarde, na estrada, e decidiram seguir juntos.
        """, party = true),
        PrologueSection("Onde vocês estão", """
            O sol está se pondo. A estrada termina na praça de Brisaleira. Do outro lado da baía, o farol é só uma sombra escura contra o céu, e a Bruma já começa a subir do mar.
        """),
        PrologueSection("O que está em jogo", """
            Sem a luz, nenhum barco sai para pescar, e cada noite de névoa pode afundar mais um. Encontrem Ilda, descubram quem apagou o farol e decidam o que fazer com a luz. Talvez nem todos em Brisaleira queiram que ela volte.
        """),
    )

    val endings = listOf(
        EndingDef("fim_luz", "A Luz Renovada", "fim_luz",
            "A Pedra-Aurora volta ao suporte de bronze. Quando a canção termina, a luz do farol atravessa a névoa. Ao amanhecer, os barcos voltam a sair. Sob a água, os mortos continuam chamando. Na vila, só se ouve o vento."),
        EndingDef("fim_passagem", "A Passagem dos Afogados", "fim_passagem",
            "Ao som do Canto da Passagem, o Coração do Recife volta ao mar. A névoa se ilumina e centenas de figuras sobem até desaparecer no céu. Na manhã seguinte, uma chama de óleo comum ilumina o Farol da Vigília. A luz é mais fraca, mas o mar está calmo."),
        EndingDef("fim_vendida", "A Luz Vendida", "fim_vendida",
            "O Consórcio leva a Pedra-Aurora para Porto Aurífero. Com o dinheiro da venda, Brisaleira ganha um farol a óleo. A nova luz mal atravessa a névoa. A cada ano, a névoa avança mais sobre a vila e menos barcos saem para pescar."),
        EndingDef("fim_pacto", "O Pacto das Duas Marés", "fim_pacto",
            "Saluá canta de um lado da Pedra-Aurora; do outro, a gente de Brisaleira responde. Agora a luz guia os barcos até o porto e mostra aos mortos o caminho para o descanso. Pela primeira vez em cento e vinte anos, Brisaleira e o Recife dividem as chaves do farol."),
        EndingDef("fim_bruma", "A Bruma Vence", "fim_bruma",
            "O barco de Quina desaparece na névoa com a Pedra-Aurora. Na maré grande, a névoa cobre o passadiço, as docas e metade de Brisaleira. Os moradores se refugiam no interior. O farol continua de pé, vazio e apagado."),
    )

    val epilogue = listOf(
        EpilogueFragment(all(flag("ilda_resgatada"), nao(final("fim_bruma"))), "Ilda Maresia voltou para casa nos braços do neto e, enquanto as pernas deixaram, subiu os 212 degraus do farol todas as noites."),
        EpilogueFragment(all(flag("ilda_resgatada"), final("fim_bruma")), "Ilda Maresia voltou para casa nos braços do neto. Na noite da maré grande, foi a última a deixar Brisaleira e trancou o farol apagado com a própria chave."),
        EpilogueFragment(all(noFlag("ilda_resgatada"), flag("quina_derrotado")), "Ilda Maresia foi encontrada no porão do barco de Quina, magra e furiosa, mas viva."),
        EpilogueFragment(all(noFlag("ilda_resgatada"), noFlag("quina_derrotado")), "Ilda Maresia nunca voltou a Brisaleira. Dizem que canta para os navios do Consórcio em Porto Aurífero; outros dizem que fugiu para o mar."),
        EpilogueFragment(all(rel("tome", 1), nao(final("fim_bruma"))), "Tomé virou aprendiz de faroleiro e guarda a chave do farol num cordão no pescoço."),
        EpilogueFragment(all(rel("tome", 1), final("fim_bruma")), "Tomé guarda a chave do farol apagado num cordão no pescoço. Diz que um dia volta para acendê-lo."),
        EpilogueFragment(all(flag("rosa_aliada"), nao(final("fim_bruma"))), "Rosa Vidal largou o Consórcio e hoje comanda a pequena guarda da vila, reclamando do frio e sorrindo escondido."),
        EpilogueFragment(all(flag("rosa_aliada"), final("fim_bruma")), "Rosa Vidal largou o Consórcio. Na noite da maré grande, foi ela quem guiou os moradores pela estrada do interior."),
        EpilogueFragment(flag("verdade_revelada"), "No largo do templo, uma pedra com os nomes dos mortos da Estrela de Ondral lembra a Noite das Lanternas Falsas. Os pescadores deixam conchas sobre ela."),
        EpilogueFragment(flag("segredo_guardado"), "O segredo dos fundadores continua enterrado no arquivo. Frei Anselmo morreu no inverno seguinte, levando o peso consigo."),
        EpilogueFragment(all(rel("recife", 2), noFlag("recife_inimigo"), nao(final("fim_bruma"))), "Os Filhos do Recife voltaram a trocar peixe e cantos com a vila. Taren aparece de vez em quando na taverna, só para perder no braço de ferro."),
        EpilogueFragment(flag("recife_inimigo"), "Os Filhos do Recife abandonaram a Gruta das Conchas. Ninguém sabe para onde foram."),
        EpilogueFragment(all(flag("acordo_anulado"), nao(final("fim_vendida"))), "Benedita anulou a venda do farol e renunciou ao cargo no ano seguinte; a vila elegeu Joca Ferrugem, para espanto geral."),
        EpilogueFragment(all(flag("acordo_anulado"), final("fim_vendida")), "Benedita tinha rasgado o contrato com o Consórcio, mas a pedra foi vendida mesmo assim. Ela renunciou ao cargo no ano seguinte e nunca mais falou com vocês."),
        EpilogueFragment(all(flag("acordo_consorcio"), noFlag("vendeu_pedra")), "O Consórcio do Sal Branco jamais perdoou a quebra do acordo: o nome de vocês está na lista de proibidos de todos os portos do Consórcio."),
        EpilogueFragment(flag("quina_derrotado"), "Lázaro Quina foi entregue aos magistrados de Porto Aurífero, que o soltaram em uma semana — mas ele nunca mais pisou na Costa de Ondral."),
        EpilogueFragment(flag("pedra_rachada"), "A rachadura da pedra nunca fechou de todo. Talvez, numa geração, alguém precise escolher de novo."),
        EpilogueFragment(flag("luz_fraca"), "Sem a voz certa, a luz do farol bruxuleia nas noites de vento. Os pescadores aprenderam a contar as piscadas."),
        EpilogueFragment(flag("passagem_dolorosa"), "Nem todos os afogados partiram em paz: alguns ainda caminham pela praia em noites sem lua."),
        EpilogueFragment(flag("quina_exposto"), "A história da réplica oca correu a costa inteira. Nenhum porto do Consórcio quis mais saber do inspetor que testou a pedra com um barco cheio de gente."),
        EpilogueFragment(all(flag("estivador_ameacado"), noFlag("quina_exposto")), "Bento das Cordas sumiu da vila antes da maré grande. Nas docas, dizem que ele ainda carrega caixotes em algum porto onde ninguém pergunta nada."),
        EpilogueFragment(flag("contrato_fraude"), "Com a cobrança dupla exposta, o contrato do farol foi anulado por fraude. Mas o conselho da vila ficou dividido por anos: metade nunca perdoou Benedita, metade nunca perdoou quem a expôs."),
        EpilogueFragment(flag("consorcio_gancho_legal"), "A vila ficou unida — e o Consórcio ficou com o papel. Todo ano, um escrivão de luvas brancas aparece para lembrar que o farol, no papel, ainda tem dono."),
        EpilogueFragment(all(flag("rosa_aliada"), flag("rosa_protegeu_ilda")), "Rosa Vidal nunca contou à vila que protegeu Ilda naquela noite. Ilda sabia. As duas tomavam chá em silêncio, uma vez por mês, sem precisar dizer nada."),
        EpilogueFragment(flag("mercenario_ressentido"), "O mercenário da emboscada nunca mais apareceu na Costa de Ondral. Rosa diz que rancor é carga pesada demais para um bote só."),
        EpilogueFragment(all(clue("nomes_afogados"), final("fim_pacto")), "No memorial do largo, três nomes foram gravados primeiro: Salim, Luma e Pingo. As famílias fundadoras demoraram a deixar conchas sobre a pedra — mas deixaram."),
        EpilogueFragment(flag("pacto_fragil"), "O pacto nasceu frágil, sem verdade dita em voz alta. Todo ano, na maré grande, vila e Recife renovam o acordo olhando um para o outro — e para o que ficou por dizer."),
        EpilogueFragment(all(flag("pacto_assinado_publico"), noFlag("pacto_fragil")), "O pacto foi assinado diante de toda a vila, com devolução das salinas em prazo e memorial público. Papel assinado à vista de todos não se desassina no escuro."),
        EpilogueFragment(flag("guiado_bruma"), "Quem desceu à gruta guiado pela bruma carrega até hoje o frio daquele caminho nos ossos, nas noites de névoa."),
        EpilogueFragment(flag("sem_herois"), "Os Filhos do Recife cantaram a passagem sem a ajuda de vocês. A vila nunca soube direito quem salvou quem."),
    )

    val flagNames = mapOf(
        "ilda_resgatada" to "Ilda resgatada", "canto_passagem" to "conhecer o Canto da Passagem", "acordo_consorcio" to "acordo com o Consórcio",
        "verdade_revelada" to "verdade revelada à vila", "rosa_aliada" to "Rosa Vidal como aliada", "taren_respeita" to "respeito de Taren",
        "recife_inimigo" to "inimizade com o Recife", "pedra_rachada" to "pedra rachada", "chegou_furtivo" to "chegada silenciosa",
        "desconfia_benedita" to "desconfiar de Benedita", "infiltrado" to "infiltração nas salinas", "barco_recife" to "barco do Recife",
        "paz_mediada" to "paz mediada", "prova_mare" to "Prova da Maré", "ouviu_afogados" to "ter ouvido os afogados",
        "acordo_anulado" to "venda do farol anulada", "segredo_guardado" to "segredo guardado", "quina_alerta" to "Quina alertado",
        "quina_exposto" to "Quina exposto pela isca", "estivador_ameacado" to "estivador ameaçado",
        "contrato_fraude" to "contrato anulado por fraude", "conselho_dividido" to "conselho dividido",
        "divida_silencio" to "dívida negociada em silêncio", "consorcio_gancho_legal" to "gancho legal do Consórcio",
        "rosa_protegeu_ilda" to "Rosa protegeu Ilda", "rosa_fechada" to "Rosa fechada para o grupo",
        "mercenario_ressentido" to "mercenário ressentido", "pacto_fragil" to "pacto frágil",
        "pacto_assinado_publico" to "pacto assinado em público", "guiado_bruma" to "descida guiada pela bruma",
        "quina_primeiro" to "Quina chegou primeiro", "mare_ronda" to "ronda dobrada nas salinas",
        "mare_cofre" to "cofre do Consórcio preparado", "mare_quina_primeiro" to "Quina desceu às falésias",
    )

    val actTitles = mapOf(1 to "Ato I — A Noite Sem Luz", 2 to "Ato II — Duas Marés", 3 to "Ato III — O Destino do Farol")
}
