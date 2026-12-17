package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.CombatOutcome.*

/*
 * "A Coroa de Brasa" — aventura medieval clássica e original em três atos.
 * Mundo: o Vale de Corvalto, no reino de Aldária.
 * Monstros de folclore (goblins, orcs, lobos, esqueletos, carniçais, aranhas gigantes, troll, armaduras animadas
 * e um dragão vermelho); nomes, lugares e história são próprios desta aventura.
 */
object CoroaWorld {

    const val WORLD_BRIEF = """Mundo: o Vale de Corvalto, no reino de Aldária, uma terra medieval de florestas escuras, colinas de pedra e aldeias de telhado de palha. Pedravau é a aldeia do vale, com um moinho, um poço na praça e a estalagem Javali Dourado, onde viajantes e aventureiros se encontram. Acima dela, no rochedo, ergue-se o Castelo de Corvalto, dos barões do vale. A oeste fica a Torre de Vidro-Negro, do velho mago Aldemar. Ao norte, o Monte Fendido solta fumaça: diz a lenda que, sob ele, dorme Vharzul, a Fauce Rubra, um dragão vermelho posto para dormir há trezentos anos pela Coroa de Brasa, guardada na cripta do castelo. Há goblins nas colinas, lobos no Bosque Velho, orcs vindos do norte e mortos que não descansam. A magia existe: magos estudam grimórios, feiticeiros nascem com fogo no sangue, clérigos do Templo da Aurora curam e espantam mortos-vivos. Moeda: coroas de prata. Tom: aventura clássica de fantasia, heroica e com humor, perigo real e escolhas morais; conversar, enganar ou fugir são sempre caminhos válidos."""

    val factions = listOf(
        Faction("vila", "Aldeia de Pedravau", "Lavradores, lenhadores e moleiros do vale, liderados pelo velho regedor Bento."),
        Faction("castelo", "Casa de Corvalto", "Os barões do vale. Desde a morte do velho Barão Aldric, quem governa é a jovem Dona Isolda."),
        Faction("goblins", "Goblins da Toca Funda", "Clã goblin das minas de Monte Fendido, chefiado pelo barulhento Gorgolho."),
        Faction("orcs", "Horda do Dente-Partido", "Orcs vindos das terras do norte, liderados por Ugra Dente-Partido."),
        Faction("aldemar", "Mestre Aldemar", "O velho mago da Torre de Vidro-Negro."),
    )

    val npcs = listOf(
        Npc("berta", "Berta Cerveira", "Estalajadeira do Javali Dourado",
            "Mulher larga e risonha, braços de quem carrega barris, avental bordado com javalis. Sabe o nome de todo mundo no vale.",
            "Quer a aldeia segura e a estalagem cheia.", "npc_berta", "vila",
            "Calorosa, prática, fala alto e chama todo mundo de \"meu bem\". Fica séria quando falam de mortos.",
            listOf(
                Topic("boatos", "Que histórias andam correndo pelo vale?", "Ah, meu bem, escolha: goblins roubando galinhas, lobos na estrada da floresta, fumaça no Monte Fendido... e o velho barão que morreu do nada, há um mês. Dizem que foi o coração. Eu digo que barão não morre de coração sem ajuda.", requires = not(used("c1_javali", "berta"))),
                Topic("monte", "O que é essa fumaça no Monte Fendido?", "A montanha começou a fumegar na lua passada. Os velhos dizem que lá embaixo dorme um dragão, a Fauce Rubra, e que a Coroa de Brasa dos barões é que mantém o bicho dormindo. Histórias de avó... espero.", clue = "tremores", requires = not(used("c1_javali", "berta"))),
                Topic("orcs", "E os orcs de que todo mundo fala?", "Um bando acampou no Bosque Velho faz duas semanas. Ninguém viu orc nenhum atacar ninguém, mas o povo já culpa eles por tudo, até pelo leite azedo."),
                Topic("isolda", "Quem governa o castelo agora?", "A Dona Isolda, filha do barão. Moça boa, mas tem dezenove anos e um castelo inteiro nas costas. Quem manda de verdade, dizem, é o mordomo, Dom Rodrigo."),
            )),
        Npc("bento", "Velho Bento", "Regedor de Pedravau",
            "Ancião magro de barba comprida e bengala de freixo, que já foi soldado do barão.",
            "Quer proteger a aldeia e não confia em ninguém de fora.", "npc_bento", "vila",
            "Desconfiado, rabugento, mas justo. Conta histórias de guerra antigas a qualquer pretexto.",
            listOf(
                Topic("ataques", "O que tem atacado a aldeia?", "Goblins, à noite. Levam comida, ferramentas... e agora a filha do Hugo. Uns dizem que viram mortos andando junto, mas isso eu só acredito vendo."),
                Topic("coroa", "O que o senhor sabe da Coroa de Brasa?", "Quando eu era guarda do castelo, todo inverno o barão descia à cripta com a coroa e dizia umas palavras antigas. A montanha ficava quieta o ano todo. Este inverno, o barão morreu antes de descer.", clue = "tremores"),
                Topic("goblins", "Os goblins sempre foram um problema?", "Nunca! Viviam nas minas velhas de Monte Fendido e só desciam para trocar cogumelos por sal. Alguma coisa os expulsou das minas."),
            )),
        Npc("hugo", "Hugo Moleiro", "Moleiro de Pedravau",
            "Homem enorme coberto de farinha, com os olhos vermelhos de chorar e um forcado na mão.",
            "Quer a filha Elinor de volta, custe o que custar.", "npc_hugo", "vila",
            "Desesperado, impulsivo, bondoso. Fala aos soluços e oferece tudo o que tem.",
            listOf(
                Topic("elinor", "Como levaram Elinor?", "Ontem à noite, uns vinte goblins invadiram o moinho atrás da farinha. Elinor tentou segurar a porta do depósito, e eles a levaram junto, para o lado da floresta. Ela tem doze anos!"),
                Topic("recompensa", "O que o senhor pode oferecer?", "Tenho quarenta coroas guardadas, a égua e farinha para um ano. É tudo de vocês. Só tragam a minha menina."),
            )),
        Npc("gorgolho", "Gorgolho", "Chefe dos goblins da Toca Funda",
            "Goblin barrigudo de nariz comprido, com uma panela na cabeça como elmo e um manto feito de saco de farinha.",
            "Salvar seu clã dos \"ossudos\" que tomaram as minas.", "npc_gorgolho", "goblins",
            "Fanfarrão, medroso, ganancioso e esperto. Fala de si mesmo na terceira pessoa e exagera tudo.",
            listOf(
                Topic("ossudos", "Por que vocês saíram das minas?", "Ossudos! Mortos andando, cheios de ossos, muitos, MUITOS! Vieram das profundezas com um homem de manto preto e olhos de vela. Gorgolho lutou com cem! Bom... com dois. Depois correu.", clue = "ossudos"),
                Topic("elinor", "Por que levaram a menina?", "A menina é... é refém! Gorgolho quer que a gente grande da aldeia lute contra os ossudos. Ninguém escuta goblin, então Gorgolho pegou alguém que vocês escutam!", requires = all(noFlag("elinor_resgatada"), not(used("c1_toca_salao", "ouvir"))), clue = "ossudos"),
                Topic("tuneis", "Existem outros caminhos para dentro da montanha?", "Gorgolho conhece todos os túneis! Tem um que vai até o fundo, até o salão quente onde dorme o bicho grande. Gorgolho desenha, se vocês forem amigos.", requires = rel("goblins", 1), clue = "passagem_minas", effects = listOf(ganha("mapa_minas"))),
            )),
        Npc("isolda", "Dona Isolda de Corvalto", "Herdeira do Castelo de Corvalto",
            "Jovem de dezenove anos, de cabelos escuros presos numa trança e vestido de luto, com a espada do pai na cintura, grande demais para ela.",
            "Provar que pode governar o vale e descobrir a verdade sobre a morte do pai.", "npc_isolda", "castelo",
            "Orgulhosa, inteligente, insegura. Fala com formalidade, mas se emociona ao falar do pai.",
            listOf(
                Topic("pai", "Como morreu o Barão Aldric?", "Disseram que foi o coração. Ele caiu à mesa do jantar, depois de um cálice de vinho. Estava forte como um touro na véspera... Eu não acredito nessa história."),
                Topic("coroa", "Onde está a Coroa de Brasa?", "Na cripta, sobre o túmulo do Rei-Ferreiro, como há trezentos anos. Só o barão e o mordomo têm as chaves. (Ela tira uma chave de ferro do cinto.) Agora vocês também.", effects = listOf(se(not(item("chave_cripta")), ganha("chave_cripta")))),
                Topic("rodrigo", "A senhora confia em Dom Rodrigo?", "Ele serviu meu pai por vinte anos. Cuida de tudo desde que meu pai morreu... às vezes cuida até demais.", requires = flag("desconfia_rodrigo")),
            )),
        Npc("rodrigo", "Dom Rodrigo", "Mordomo do Castelo de Corvalto",
            "Homem alto e magro, de gibão negro impecável, barba aparada em ponta e um anel de sinete que não para de girar.",
            "Ser senhor do vale. Prometeram-lhe isso em troca da coroa.", "npc_rodrigo", "castelo",
            "Cortês, frio, sempre um pouco solícito demais. Mente bem, mas gira o anel quando está nervoso.",
            listOf(
                Topic("barao", "Como foi a morte do barão?", "Uma tragédia. O coração dele, coitado. Eu mesmo servi o vinho naquela noite... quero dizer, eu estava presente.", effects = listOf(marca("desconfia_rodrigo"))),
                Topic("cripta", "Alguém entrou na cripta?", "Impossível. As chaves nunca saem de perto de mim. E da senhora, claro."),
            ), presentIf = all(noFlag("rodrigo_preso"), noFlag("rodrigo_fugiu"))),
        Npc("brunilda", "Capitã Brunilda Ferraz", "Capitã da guarda de Corvalto",
            "Mulher de quarenta anos, alta, de cabelo grisalho curto, cota de malha amassada e um machado de batalha nas costas.",
            "Proteger Dona Isolda e o vale; acha que a guarda está pequena demais para o que vem aí.", "npc_brunilda", "castelo",
            "Direta, seca, de poucas palavras e humor ácido. Respeita quem luta bem e quem fala a verdade.",
            listOf(
                Topic("guarda", "Quantos soldados o castelo tem?", "Trinta soldados de lança, metade deles recrutas que nunca viram sangue. Contra goblins, dá. Contra mortos e dragões... aí é outra conversa."),
                Topic("rodrigo", "O que a senhora acha do mordomo?", "Ele mandou metade da guarda patrulhar o sul, para longe da montanha, uma semana antes da morte do barão. Nunca entendi por quê.", requires = flag("desconfia_rodrigo"), effects = listOf(marca("desconfia_rodrigo", 2))),
            )),
        Npc("aldemar", "Mestre Aldemar", "Mago da Torre de Vidro-Negro",
            "Velho de barba branca até a cintura, chapéu pontudo remendado e óculos de cristal. No ombro, um corvo falante chamado Bico.",
            "Consertar o erro de ter ensinado magia a Morvan.", "npc_aldemar", "aldemar",
            "Distraído, sábio, irritadiço, com culpa antiga. Responde perguntas com outras perguntas. Bico, o corvo, completa as frases dele com grosserias.",
            listOf(
                Topic("coroa", "O que é de verdade a Coroa de Brasa?", "A pedra da coroa não é pedra, meu jovem: é uma brasa arrancada do peito do próprio dragão, há trezentos anos, pelo Rei-Ferreiro. Com ela e com a Palavra de Sono, Vharzul dorme. Sem ela... bem. Por isso ele sempre a quis de volta.", clue = "verdade_coroa", requires = not(used("c2_torre_topo", "segredo"))),
                Topic("morvan", "Quem é o homem de manto negro?", "Hm. Um amuleto de crânio com olhos de vidro verde? Isso é obra de Morvan, meu antigo aprendiz. Brilhante e faminto. Eu o expulsei quando o peguei conversando com cadáveres.", requires = all(not(used("c2_torre_topo", "amuleto")), any(item("amuleto_osso"), clue("ossudos"))), clue = "nome_morvan"),
                Topic("plano", "O que Morvan quer com a coroa?", "A coroa faz dormir, mas também prende. Se Morvan a colocar na cabeça do dragão no instante em que ele acordar, Vharzul será seu escravo. Um necromante com um dragão... é o fim de Aldária.", requires = all(not(used("c2_torre_topo", "plano")), all(clue("nome_morvan"), clue("coroa_sumiu"))), clue = "plano_morvan"),
            )),
        Npc("ugra", "Ugra Dente-Partido", "Chefe da Horda do Dente-Partido",
            "Orc enorme de pele verde-acinzentada, com uma presa quebrada, tranças com anéis de ferro e um machado de duas lâminas.",
            "Encontrar terra segura para o seu povo, que fugiu do norte por causa das cinzas da montanha.", "npc_ugra", "orcs",
            "Orgulhosa, honrada, desconfiada de humanos. Respeita coragem e palavra dada; despreza mentirosos.",
            listOf(
                Topic("norte", "Por que vocês vieram para o sul?", "A montanha cospe cinza sobre os nossos pastos. Os mortos andam nas passagens do norte. Ugra trouxe as crianças e os velhos para cá. Ugra não veio guerrear.", requires = not(used("c2_orcs", "ouvir")), clue = "orcs_inocentes"),
                Topic("montanha", "Vocês conhecem o caminho do Monte Fendido?", "O Portão Velho dos anões fica na encosta leste. Ugra viu luzes verdes lá, à noite, e um homem de preto entrando com mortos atrás. Cuidado com o troll da ponte: ele cobra pedágio.", requires = all(rel("orcs", 1), not(used("c2_orcs", "caminho"))), effects = listOf(revela("ponte"), revela("monte"))),
            )),
        Npc("morvan", "Morvan, o Necromante", "Antigo aprendiz de Aldemar",
            "Homem pálido de quarenta anos, cabelos negros compridos, manto de penas de corvo e um cajado de osso com uma vela verde na ponta.",
            "Dominar o dragão com a Coroa de Brasa e governar Aldária pelo medo.", "npc_morvan", null,
            "Educado, teatral e cruel; despreza Aldemar e fala com os mortos como se fossem criados.",
            listOf(
                Topic("porque", "Por que você está fazendo isso?", "Porque eu posso. Aldemar tinha medo do poder; eu não. Com o dragão, nenhum rei vai me expulsar de lugar nenhum de novo.", requires = noFlag("chegada_secreta")),
            )),
        Npc("vharzul", "Vharzul, a Fauce Rubra", "Dragão vermelho de Monte Fendido",
            "Um dragão do tamanho de uma igreja, de escamas cor de ferrugem e olhos de ouro derretido. Uma cicatriz escura marca seu peito, onde falta uma brasa.",
            "Recuperar a brasa roubada do seu peito e voar livre.", "npc_vharzul", null,
            "Antiquíssimo, orgulhoso, sarcástico e vaidoso. Fala devagar, adora ser bajulado e odeia ladrões.",
            listOf(
                Topic("brasa", "O que você quer?", "O que é MEU. A brasa que o ferreirinho arrancou do meu peito enquanto eu dormia. Devolvam-na e talvez eu esqueça o nome deste vale."),
            )),
    )

    val enemies = listOf(
        EnemyDef("valentao", "Lenhador brigão", "Lenhador bêbado de braços grossos, que acha que todo forasteiro é culpado de alguma coisa.", 9, 11, 3, "1d4+1", false, 0, 10, "inimigo_valentao"),
        EnemyDef("lobo", "Lobo cinzento", "Lobo magro e faminto, de pelo cinza e olhos amarelos.", 9, 12, 4, "1d6+1", false, 2, 15, "inimigo_lobo"),
        EnemyDef("lobo_alfa", "Lobo-alfa", "Lobo enorme, de focinho cheio de cicatrizes, que comanda a matilha.", 18, 13, 4, "1d8+2", false, 2, 40, "inimigo_lobo_alfa",
            special = EnemySpecial("Mordida derrubadora", 2, Condition.CAIDO, 1, Attr.FOR, 12, description = "morde a perna e puxa com força")),
        EnemyDef("goblin", "Goblin da Toca Funda", "Goblin miúdo com uma lança torta e um escudo feito de tampa de barril.", 7, 13, 4, "1d6+1", false, 3, 10, "inimigo_goblin"),
        EnemyDef("goblin_arqueiro", "Goblin arqueiro", "Goblin magrelo com um arco curto e flechas de penas negras.", 6, 12, 4, "1d6+1", true, 3, 10, "inimigo_goblin_arqueiro"),
        EnemyDef("gorgolho_inimigo", "Gorgolho", "O chefe goblin, com sua panela na cabeça e uma clava cravejada de pregos.", 24, 14, 5, "1d8+2", false, 2, 60, "npc_gorgolho",
            special = EnemySpecial("Punhado de pimenta", 3, Condition.ATORDOADO, 1, Attr.DES, 12, description = "joga um punhado de pimenta moída na cara")),
        EnemyDef("esqueleto", "Esqueleto", "Ossos amarelados presos por magia, com uma espada enferrujada e um escudo rachado.", 13, 13, 4, "1d6+2", false, 1, 25, "inimigo_esqueleto", morale = false),
        EnemyDef("esqueleto_arqueiro", "Esqueleto arqueiro", "Esqueleto de antigo soldado, com um arco de osso e flechas que assobiam.", 11, 12, 4, "1d8+1", true, 1, 25, "inimigo_esqueleto_arqueiro", morale = false),
        EnemyDef("carnical", "Carniçal", "Morto faminto de pele cinzenta e garras compridas; seu toque paralisa.", 18, 12, 4, "1d6+2", false, 2, 40, "inimigo_carnical", morale = false,
            special = EnemySpecial("Garras paralisantes", 2, Condition.CONTIDO, 1, Attr.VIG, 12, description = "crava as garras e um frio paralisante sobe pelo braço")),
        EnemyDef("aranha", "Aranha gigante", "Aranha do tamanho de um pônei, peluda e negra, com oito olhos que brilham.", 18, 13, 5, "1d8+2", false, 3, 40, "inimigo_aranha",
            special = EnemySpecial("Jato de teia", 3, Condition.CONTIDO, 1, Attr.DES, 12, description = "lança um jato de teia pegajosa")),
        EnemyDef("aranha_filhote", "Aranha caçadora", "Aranha do tamanho de um cão, rápida e venenosa.", 7, 12, 4, "1d4+2", false, 3, 10, "inimigo_aranha_filhote"),
        EnemyDef("orc", "Guerreiro orc", "Orc de armadura de couro cravejado e machado pesado.", 15, 13, 5, "1d10+2", false, 1, 30, "inimigo_orc"),
        EnemyDef("ugra_inimigo", "Ugra Dente-Partido", "A chefe orc, com seu machado de duas lâminas e um grito que faz tremer as árvores.", 40, 15, 6, "2d6+3", false, 2, 120, "npc_ugra",
            special = EnemySpecial("Brado de guerra", 3, Condition.AMEDRONTADO, 1, Attr.INU, 13, description = "solta um brado de guerra ensurdecedor")),
        EnemyDef("troll", "Troll da ponte", "Troll de três metros, de pele verde e verruguenta, com uma tora de árvore como clava.", 42, 13, 6, "2d6+4", false, 0, 120, "inimigo_troll",
            special = EnemySpecial("Agarrão", 2, Condition.CAIDO, 1, Attr.FOR, 13, description = "agarra e arremessa contra as pedras")),
        EnemyDef("troll_jovem", "Troll jovem", "O filho do troll, ainda com \"só\" dois metros e muita vontade de ajudar o pai.", 20, 12, 5, "1d10+3", false, 0, 50, "inimigo_troll"),
        EnemyDef("armadura", "Armadura animada", "Armadura completa e vazia, movida por runas azuis, que range a cada passo.", 22, 16, 4, "1d8+2", false, 0, 40, "inimigo_armadura", morale = false),
        EnemyDef("guarda_castelo", "Guarda de Corvalto", "Soldado de tabardo negro e prata com o corvo dos barões, lança e escudo.", 14, 15, 4, "1d8+2", false, 0, 30, "inimigo_guarda_castelo"),
        EnemyDef("rodrigo_inimigo", "Dom Rodrigo", "O mordomo luta com um florete fino e lâminas escondidas nas mangas.", 28, 14, 5, "1d6+3", false, 3, 80, "npc_rodrigo",
            special = EnemySpecial("Lâmina envenenada", 2, Condition.ENVENENADO, 2, Attr.VIG, 12, description = "acerta um corte com uma lâmina escondida e envenenada")),
        EnemyDef("morvan_inimigo", "Morvan, o Necromante", "O necromante ergue o cajado de osso; a vela verde arde como um olho.", 48, 14, 6, "2d8+2", true, 2, 200, "npc_morvan", morale = false,
            special = EnemySpecial("Onda de sepultura", 3, Condition.AMEDRONTADO, 1, Attr.INU, 13, areaDamage = "2d6", description = "ergue o cajado e um frio de sepultura varre o salão")),
        EnemyDef("dragao", "Vharzul, a Fauce Rubra", "O dragão vermelho, desperto e furioso, enche o salão com seu corpo de escamas cor de ferrugem.", 95, 17, 8, "2d10+4", false, 1, 450, "npc_vharzul", morale = false,
            special = EnemySpecial("Sopro de fogo", 3, null, 1, Attr.DES, 15, areaDamage = "4d6", description = "respira fundo e solta um rio de fogo")),
        EnemyDef("dragao_ferido", "Vharzul, a Fauce Rubra (ferido e sonolento)", "Ainda meio dormindo e ferido pelas balistas e pelos aliados, o dragão luta com fúria cega.", 60, 16, 7, "2d8+4", false, 0, 450, "npc_vharzul", morale = false,
            special = EnemySpecial("Sopro de fogo", 3, null, 1, Attr.DES, 14, areaDamage = "3d6", description = "solta um sopro de fogo ainda fraco")),
    )

    private fun spawns(vararg s: Pair<String, Int>) = s.map { Spawn(it.first, it.second) }

    val encounters = listOf(
        Encounter("e_briga_javali", "Briga no Javali Dourado", "cena_javali",
            "Os lenhadores derrubam os bancos. \"Forasteiro bom é forasteiro com o nariz torto!\"",
            "Mesas viradas dão cobertura; a lareira fica Longe da confusão.",
            spawns("valentao" to 1, "valentao" to 2, "valentao" to 4), enemiesStartNear = true,
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.INTIMIDACAO), 11, "Acalmar os lenhadores ou mostrar que não vale a pena"),
            fleeDc = 10,
            outcomes = mapOf(
                VITORIA to out("Os lenhadores gemem no chão. Berta bate palmas: \"Finalmente alguém pôs esses dois no lugar!\" Um deles, com o olho roxo, resmunga que viu luzes verdes no cemitério velho, perto do Monte Fendido.", pista("luzes_verdes"), relacao("vila", 1)),
                NEGOCIACAO to out("Os lenhadores resmungam e voltam às canecas. Envergonhado, um deles conta que viu luzes verdes no cemitério velho, perto do Monte Fendido.", pista("luzes_verdes")),
                FUGA to out("Vocês saem pela porta da cozinha debaixo de uma chuva de canecas.", next = "c1_praca"),
                RENDICAO to out("Vocês erguem as mãos. Os lenhadores riem, pegam algumas coroas \"pela cerveja derramada\" e voltam a beber.", ouro(-5)),
                DERROTA to out("Vocês acordam numa cama de palha do Javali, com galos na cabeça e os bolsos mais leves. Berta põe um pano frio na testa de vocês.", ouro(-5), next = "c1_praca"),
            ),
            aiBrief = "Briga de taverna sem intenção de matar: lenhadores bêbados e assustados com os ataques."),
        Encounter("e_lobos", "Lobos na estrada", "cena_estrada_floresta",
            "Olhos amarelos se acendem entre as árvores. Os lobos cercam a estrada, rosnando baixo.",
            "Árvores grossas dão cobertura; a estrada é estreita e os lobos chegam Perto rápido.",
            spawns("lobo" to 1, "lobo" to 1, "lobo" to 2, "lobo" to 3, "lobo_alfa" to 4),
            negotiation = Negotiation(listOf(Skill.SOBREVIVENCIA, Skill.INTIMIDACAO), 12, "Espantar os lobos com fogo, gritos e postura firme"),
            fleeDc = 12,
            outcomes = mapOf(
                VITORIA to out("O último lobo foge ganindo para dentro da mata. No chão, entre as pegadas, há rastros de pés pequenos e descalços: goblins, muitos, indo para as colinas.", pista("rastros_goblin"), next = "c1_estrada"),
                NEGOCIACAO to out("Diante do fogo e dos gritos, a matilha recua e some entre as árvores. Vocês notam que eles fugiam de alguma coisa, não caçavam: há rastros de goblins por todo lado.", pista("rastros_goblin"), xp(20), next = "c1_estrada"),
                FUGA to out("Vocês correm pela estrada até as colinas, com os uivos ficando para trás.", next = "c1_toca_entrada"),
                RENDICAO to out("Vocês jogam a carne-seca para os lobos e recuam devagar. A matilha come e deixa vocês passarem.", perde("racao"), next = "c1_estrada"),
                DERROTA to out("Tudo escurece. Vocês acordam com o focinho de uma égua no rosto: Hugo veio atrás de vocês e espantou os lobos com o forcado. \"A trilha dos goblins vai para as colinas\", ele aponta.", pista("rastros_goblin"), next = "c1_estrada"),
            ),
            aiBrief = "Matilha de lobos famintos na estrada da floresta. Estão assustados com o que acontece nas colinas."),
        Encounter("e_goblins_entrada", "Sentinelas da Toca Funda", "cena_toca_entrada",
            "Um goblin solta um guincho agudo: \"Gente grande! Gente grande!\" Lanças tortas e flechas de penas negras apontam para vocês.",
            "Rochas e um carrinho de mina virado dão cobertura; a boca da caverna fica Longe.",
            spawns("goblin" to 1, "goblin_arqueiro" to 1, "goblin" to 2, "goblin_arqueiro" to 3, "goblin" to 4),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.ENGANACAO, Skill.INTIMIDACAO), 12, "Convencer os goblins de que vocês vieram conversar com o chefe"),
            fleeDc = 11,
            outcomes = mapOf(
                VITORIA to out("Os goblins que sobram largam as lanças e correm caverna adentro, gritando por \"Chefe Gorgolho!\".", next = "c1_toca_salao"),
                NEGOCIACAO to out("Os goblins cochicham entre si e baixam as lanças. \"Chefe Gorgolho decide. Venham. Sem truques!\"", relacao("goblins", 1), next = "c1_toca_salao"),
                FUGA to out("Vocês se jogam atrás das rochas e entram correndo na caverna escura, deixando as sentinelas para trás.", next = "c1_toca_salao"),
                RENDICAO to out("Vocês largam as armas. Os goblins amarram vocês, muito orgulhosos, e levam vocês até o chefe.", next = "c1_toca_salao"),
                DERROTA to out("Vocês acordam amarrados como salsichas, sendo arrastados para o fundo da caverna por goblins que cantam vitória.", next = "c1_toca_salao"),
            ),
            aiBrief = "Sentinelas goblins assustados na entrada da caverna. Não são cruéis, estão com medo e famintos."),
        Encounter("e_gorgolho", "O salão de Gorgolho", "cena_toca_salao",
            "Gorgolho sobe na mesa e bate a clava na panela da cabeça: \"Ninguém leva a refém de Gorgolho! Ataquem!\"",
            "Pilhas de sacos roubados dão cobertura; a jaula de Elinor fica Longe, no fundo do salão.",
            spawns("gorgolho_inimigo" to 1, "goblin" to 1, "goblin_arqueiro" to 2, "goblin" to 3, "goblin_arqueiro" to 4),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.INTIMIDACAO), 13, "Prometer ajuda contra os \"ossudos\" em troca da menina"),
            fleeDc = 12,
            outcomes = mapOf(
                VITORIA to out("""
                    Gorgolho cai sentado, a panela torta na cabeça. "Chega, chega! Gorgolho se rende!" Os goblins abrem a jaula de Elinor. Enquanto vocês desamarram a menina, o chefe choraminga: "Foram os ossudos! Mortos que andam, com um homem de manto preto! Tomaram as minas! Gorgolho só queria que a gente grande lutasse com eles!"
                    Ele joga para vocês um amuleto de osso entalhado: "Tirado de um ossudo. Fede a cripta."
                    """, marca("elinor_resgatada"), pista("ossudos"), ganha("amuleto_osso"), missao("q_elinor", 1), next = "c1_toca_salao"),
                NEGOCIACAO to out("""
                    Gorgolho coça o nariz comprido. "Gente grande promete lutar com os ossudos? Promete mesmo?" Ele cospe na mão e estende para vocês. Os goblins abrem a jaula, e Elinor corre para vocês.
                    "Os ossudos vieram das profundezas", conta o chefe, "com um homem de manto preto. Tomaram as minas." E entrega um amuleto de osso entalhado: "Tirado de um ossudo. Fede a cripta."
                    """, marca("elinor_resgatada"), marca("pacto_goblin"), relacao("goblins", 2), pista("ossudos"), ganha("amuleto_osso"), missao("q_elinor", 1), xp(30), next = "c1_toca_salao"),
                FUGA to out("Vocês recuam pelos túneis até a saída, com flechas de penas negras zunindo atrás. Elinor continua presa.", next = "c1_toca_entrada"),
                RENDICAO to out("Vocês largam as armas. Gorgolho, encantado, faz um discurso de vitória de meia hora e depois expulsa vocês da caverna. Elinor continua na jaula.", ouro(-10), next = "c1_toca_entrada"),
                DERROTA to out("Vocês acordam na beira da floresta, ao anoitecer, sem algumas coroas. Gorgolho deixou um bilhete torto: \"GENTE GRANDE FRACA. MENINA FICA ATÉ OSSUDOS SUMIREM.\"", ouro(-10), marca("elinor_presa"), next = "c1_noite"),
            ),
            aiBrief = "Gorgolho, chefe goblin fanfarrão e medroso, defende a refém. Os goblins querem ajuda contra mortos-vivos, não matar ninguém."),
        Encounter("e_ossudos_vila", "Os ossudos atacam Pedravau", "cena_vila_noite",
            "Os sinos tocam. Do cemitério velho surgem esqueletos de armadura enferrujada, com olhos de chama verde, marchando para o poço da praça.",
            "Carroças e o poço dão cobertura; os esqueletos chegam pela rua principal.",
            spawns("esqueleto" to 1, "esqueleto" to 1, "esqueleto_arqueiro" to 2, "esqueleto" to 3, "carnical" to 4),
            negotiation = Negotiation(listOf(Skill.ARCANISMO, Skill.HISTORIA, Skill.INTIMIDACAO), 14, "Quebrar o comando que move os mortos com uma prece, uma runa ou um grito de ordem"),
            fleeDc = 12, canSurrender = false,
            outcomes = mapOf(
                VITORIA to out("O último esqueleto desmonta numa pilha de ossos. As chamas verdes dos olhos se apagam, e todas apontam, por um instante, para o norte: para o Monte Fendido.", pista("luzes_verdes"), relacao("vila", 1), next = "c1_convocacao"),
                NEGOCIACAO to out("O comando que move os mortos estala como uma corda partida. Os esqueletos desabam todos ao mesmo tempo, e as chamas verdes fogem para o norte, para o Monte Fendido.", pista("luzes_verdes"), relacao("vila", 1), xp(30), next = "c1_convocacao"),
                FUGA to out("Vocês levam os aldeões para dentro do Javali e trancam as portas. Os mortos arranham a madeira até o primeiro galo cantar, e então voltam para o norte.", next = "c1_convocacao"),
                DERROTA to out("Vocês caem na lama da praça. Quando tudo parece perdido, cavaleiros de tabardo negro entram galopando na aldeia, com tochas e machados, e espalham os ossos pela rua.", next = "c1_convocacao"),
            ),
            aiBrief = "Ataque noturno de esqueletos à aldeia. São mortos sem vontade própria, movidos por magia que vem do norte."),
        Encounter("e_guardas_castelo", "Alarme no castelo", "cena_castelo",
            "\"Intrusos!\" Guardas de tabardo negro e prata cruzam as lanças à frente de vocês.",
            "Pilares do pátio dão cobertura; a escadaria fica Longe.",
            spawns("guarda_castelo" to 1, "guarda_castelo" to 2, "guarda_castelo" to 4),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.ENGANACAO), 13, "Convencer os guardas de que foi um mal-entendido"),
            fleeDc = 13,
            outcomes = mapOf(
                VITORIA to out("Os guardas caem gemendo, desacordados, mas vivos. Capitã Brunilda aparece na escada, machado em punho... e depois de ouvir vocês, suspira: \"Melhor que explicar para a Dona Isolda.\"", relacao("castelo", -1), next = "c2_castelo"),
                NEGOCIACAO to out("Os guardas abaixam as lanças, desconfiados, e chamam a capitã, que leva vocês até o salão.", next = "c2_castelo"),
                FUGA to out("Vocês escapam pela porta da cozinha e saem no pátio. Ninguém sabe direito quem eram os intrusos.", next = "c2_encruzilhada"),
                RENDICAO to out("Os guardas levam vocês ao salão, presos, para explicar-se diante de Dona Isolda.", relacao("castelo", -1), next = "c2_castelo"),
                DERROTA to out("Vocês acordam no salão do castelo, amarrados, diante de uma Dona Isolda muito séria.", relacao("castelo", -1), next = "c2_castelo"),
            ),
            aiBrief = "Guardas leais do castelo surpreendem o grupo. Não querem matar ninguém."),
        Encounter("e_rodrigo", "O mordomo desmascarado", "cena_salao_castelo",
            "Dom Rodrigo puxa um florete de dentro da bengala. \"Vocês não sabem com quem estão se metendo. Guardas! Quero dizer... meus homens!\" Dois capangas surgem das cortinas.",
            "A mesa comprida do salão dá cobertura; a lareira fica Perto.",
            spawns("rodrigo_inimigo" to 1, "valentao" to 2, "valentao" to 3),
            negotiation = Negotiation(listOf(Skill.INTIMIDACAO, Skill.PERSUASAO), 14, "Fazer Rodrigo confessar diante de todos", requires = item("cartas_rodrigo")),
            fleeDc = 12,
            outcomes = mapOf(
                VITORIA to out("""
                    Rodrigo cai de joelhos, o florete partido. Diante de Brunilda e de Isolda, ele confessa tudo: pôs erva-moura no vinho do barão e entregou a Coroa de Brasa a "M.", que lhe prometeu o vale. "Ele está na montanha! Vai acordar o dragão na próxima lua nova! Vocês não podem pará-lo!"
                    """, marca("rodrigo_preso"), pista("rodrigo_traidor"), pista("barao_envenenado"), relacao("castelo", 2), marco("traidor"), missao("q_traidor", 1, QuestStatus.CONCLUIDA), next = "c2_castelo"),
                NEGOCIACAO to out("""
                    Rodrigo olha as cartas, olha a capitã, e larga o florete. "Está bem. Eu pus erva-moura no vinho do barão. Entreguei a coroa a 'M.'. Ele me prometeu o vale." A voz dele treme. "Ele vai acordar o dragão na próxima lua nova, na montanha."
                    """, marca("rodrigo_preso"), pista("rodrigo_traidor"), pista("barao_envenenado"), relacao("castelo", 2), marco("traidor"), missao("q_traidor", 1, QuestStatus.CONCLUIDA), xp(40), next = "c2_castelo"),
                FUGA to out("Vocês se jogam pela janela para o pátio. Lá dentro, Rodrigo grita que vocês tentaram matá-lo... e foge pela passagem secreta no meio da confusão.", marca("rodrigo_fugiu"), relacao("castelo", -1), next = "c2_encruzilhada"),
                RENDICAO to out("Vocês largam as armas. Rodrigo sorri, joga as cartas na lareira e desaparece pela passagem secreta antes que alguém o detenha.", perde("cartas_rodrigo"), marca("rodrigo_fugiu"), next = "c2_castelo"),
                DERROTA to out("Vocês caem sobre o tapete do salão. Quando acordam, Brunilda está cuidando dos seus ferimentos: Rodrigo fugiu pela passagem secreta, rumo à montanha.", marca("rodrigo_fugiu"), next = "c2_castelo"),
            ),
            aiBrief = "Dom Rodrigo, mordomo traidor, luta com florete e lâminas envenenadas, apoiado por dois capangas."),
        Encounter("e_armaduras", "As armaduras da torre", "cena_torre",
            "As duas armaduras que ladeiam a porta giram a cabeça com um rangido. Runas azuis acendem nos elmos vazios: \"SENHA.\"",
            "A escada em espiral dá cobertura; o patamar é estreito e tudo fica Perto.",
            spawns("armadura" to 1, "armadura" to 3),
            negotiation = Negotiation(listOf(Skill.ARCANISMO, Skill.HISTORIA), 13, "Decifrar as runas e dar a senha certa"),
            fleeDc = 11,
            outcomes = mapOf(
                VITORIA to out("As armaduras desabam numa chuva de peças de ferro. Lá de cima, uma voz rabugenta grita: \"Quem vai montar isso de novo? EU?\"", next = "c2_torre_topo"),
                NEGOCIACAO to out("As runas piscam e as armaduras se afastam com uma reverência metálica. Lá de cima, um corvo grita: \"Acertaram! Que milagre!\"", xp(25), next = "c2_torre_topo"),
                FUGA to out("Vocês sobem a escada correndo, com as armaduras rangendo atrás, e batem a porta do laboratório.", next = "c2_torre_topo"),
                RENDICAO to out("Vocês erguem as mãos. As armaduras seguram vocês pelos colarinhos e os levam escada acima, até o mago.", next = "c2_torre_topo"),
                DERROTA to out("Uma voz cansada diz uma palavra e as armaduras param. Vocês acordam numa poltrona cheia de livros, com um corvo bicando a orelha de vocês.", next = "c2_torre_topo"),
            ),
            aiBrief = "Armaduras animadas guardam a porta da torre do mago. Não falam; só pedem a senha."),
        Encounter("e_aranhas", "A teia do Bosque Velho", "cena_bosque",
            "Os fios da teia vibram. Do alto das árvores descem aranhas do tamanho de pôneis, com oito olhos brilhando.",
            "Troncos caídos dão cobertura; as teias deixam o chão pegajoso Perto das árvores.",
            spawns("aranha" to 1, "aranha_filhote" to 1, "aranha_filhote" to 2, "aranha" to 3, "aranha_filhote" to 4),
            negotiation = Negotiation(listOf(Skill.SOBREVIVENCIA, Skill.INTIMIDACAO), 14, "Afastar as aranhas com fogo e fumaça"),
            fleeDc = 12, canSurrender = false,
            outcomes = mapOf(
                VITORIA to out("As aranhas se encolhem e morrem, ou fogem para o alto das árvores. A trilha fica livre.", marca("aranhas_vencidas"), next = "c2_bosque"),
                NEGOCIACAO to out("Com tochas e fumaça, vocês fazem as aranhas recuarem para o alto das árvores. Presa na teia, uma figura enorme e verde se debate: um batedor orc.", marca("aranhas_vencidas"), xp(25), next = "c2_bosque"),
                FUGA to out("Vocês cortam os fios e correm para fora do bosque.", next = "c2_encruzilhada"),
                DERROTA to out("Vocês acordam pendurados na teia como embrulhos... até que machados cortam os fios. Orcs! Eles levam vocês, meio tontos, para o acampamento.", marca("salvos_pelos_orcs"), next = "c2_orcs"),
            ),
            aiBrief = "Aranhas gigantes caçam no Bosque Velho. Um batedor orc está preso na teia."),
        Encounter("e_ugra", "O desafio de Ugra", "cena_acampamento_orc",
            "Ugra crava o machado no chão e o arranca de novo. \"Humanos falam muito. Ugra escuta o aço.\" Os orcs batem os escudos em roda.",
            "O círculo de escudos dos orcs deixa todos Perto; não há onde se esconder.",
            spawns("ugra_inimigo" to 1, "orc" to 3),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.INTIMIDACAO), 14, "Provar com palavras que vocês têm honra e coragem"),
            fleeDc = 14,
            outcomes = mapOf(
                VITORIA to out("Ugra cai de joelhos, sangrando, e ri. \"Bom aço! Ugra respeita.\" Ela bate no peito. \"Quando forem à montanha, a Horda do Dente-Partido vai junto.\"", marca("orcs_aliados"), relacao("orcs", 2), marco("aliado_orcs"), missao("q_aliados", 0), next = "c2_orcs"),
                NEGOCIACAO to out("Ugra puxa o machado do chão e o pendura nas costas. \"Palavra de humano que olha nos olhos. Ugra aceita. A Horda vai com vocês à montanha.\"", marca("orcs_aliados"), relacao("orcs", 2), marco("aliado_orcs"), missao("q_aliados", 0), xp(40), next = "c2_orcs"),
                FUGA to out("Vocês rompem o círculo de escudos e fogem para a floresta. Atrás, os orcs riem alto.", relacao("orcs", -1), next = "c2_encruzilhada"),
                RENDICAO to out("Vocês baixam as armas. Ugra grunhe, decepcionada, e manda vocês embora. \"Volta quando tiver coragem.\"", relacao("orcs", -1), next = "c2_encruzilhada"),
                DERROTA to out("Vocês caem na terra batida. Ugra estende a mão enorme e os ajuda a levantar. \"Perderam, mas não fugiram. Já é alguma coisa.\"", relacao("orcs", 1), next = "c2_orcs"),
            ),
            aiBrief = "Duelo de honra com Ugra Dente-Partido, chefe orc. Ela não quer matar ninguém; quer medir a coragem do grupo."),
        Encounter("e_troll", "O troll da ponte", "cena_ponte",
            "O troll se levanta da água do riacho, enorme, com a clava de tronco no ombro. \"Ninguém passa sem pagar! E Grumbo está com fome!\"",
            "A ponte de pedra é estreita: lá, todos ficam Perto. As margens dão alguma cobertura.",
            spawns("troll" to 1, "troll_jovem" to 3),
            negotiation = Negotiation(listOf(Skill.ENGANACAO, Skill.PERSUASAO, Skill.INTIMIDACAO), 14, "Enganar, bajular ou assustar o troll"),
            fleeDc = 12,
            outcomes = mapOf(
                VITORIA to out("O troll despenca no riacho com um estrondo e sai correndo rio abaixo, chorando. A ponte está livre.", next = "c3_ossario"),
                NEGOCIACAO to out("Grumbo coça a cabeça, confuso, e acaba saindo da frente. \"Tá bom, tá bom. Mas paga na volta!\"", xp(30), next = "c3_ossario"),
                FUGA to out("Vocês descem pela margem, cruzam o riacho com a água na cintura e sobem do outro lado, com o troll gritando ofensas.", dano("1d4", Alvo.TODOS), next = "c3_ossario"),
                RENDICAO to out("Vocês pagam o pedágio: tudo o que o troll consegue enfiar nos bolsos. Ele deixa vocês passarem, muito satisfeito.", ouro(-30), next = "c3_ossario"),
                DERROTA to out("O troll joga vocês do outro lado do riacho, como sacos de batata, e volta a dormir. Doloridos, vocês se arrastam até a entrada da montanha.", next = "c3_ossario"),
            ),
            aiBrief = "Grumbo, um troll guloso e bobo, cobra pedágio na ponte de pedra a caminho do Monte Fendido."),
        Encounter("e_ossario", "O Ossário", "cena_ossario",
            "Nos nichos das paredes, milhares de crânios viram para vocês ao mesmo tempo. Esqueletos e carniçais se desprendem da parede.",
            "Colunas de ossos dão cobertura; o corredor estreito deixa os mortos Perto depressa.",
            spawns("esqueleto" to 1, "carnical" to 1, "esqueleto_arqueiro" to 2, "esqueleto" to 3, "carnical" to 4),
            negotiation = Negotiation(listOf(Skill.ARCANISMO, Skill.HISTORIA), 15, "Quebrar o comando de Morvan sobre os mortos"),
            fleeDc = 13, canSurrender = false,
            outcomes = mapOf(
                VITORIA to out("Os mortos voltam a ser ossos. No fim do ossário, uma escadaria desce, e lá de baixo vem calor, cheiro de enxofre e uma voz recitando.", next = "c3_salao"),
                NEGOCIACAO to out("O comando de Morvan estala e se parte: os mortos tombam, enfim em paz. Uma escadaria desce para o calor e o cheiro de enxofre.", xp(40), next = "c3_salao"),
                FUGA to out("Vocês correm entre os nichos e se jogam escada abaixo, com os mortos tropeçando atrás.", next = "c3_salao"),
                DERROTA to out("Mãos ossudas arrastam vocês, meio desacordados, escada abaixo, e os jogam aos pés do necromante.", marca("capturados"), next = "c3_salao"),
            ),
            aiBrief = "Ossário sob a montanha, guardado por esqueletos e carniçais de Morvan."),
        Encounter("e_morvan", "Morvan, o Necromante", "cena_salao_dragao",
            "Morvan ergue o cajado e a vela verde arde. \"Aldemar mandou crianças para me deter? Que insulto.\" Os mortos se levantam ao redor dele.",
            "Pedras derretidas e o corpo do dragão adormecido dão cobertura; o altar com a coroa fica Longe.",
            spawns("morvan_inimigo" to 1, "esqueleto" to 1, "esqueleto_arqueiro" to 2, "carnical" to 3, "esqueleto" to 4),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.ARCANISMO, Skill.INTIMIDACAO), 16, "Mostrar a Morvan que o dragão vai devorá-lo assim que acordar", requires = clue("plano_morvan")),
            fleeDc = 14,
            outcomes = mapOf(
                VITORIA to out("Morvan cai sobre as pedras quentes, e a vela verde se apaga com um chiado. A Coroa de Brasa rola até os pés de vocês, ardendo... mas o ritual já fez seu estrago: o chão treme, e o dragão abre um olho.", ganha("coroa_brasa"), marca("morvan_derrotado"), marco("coroa"), missao("q_coroa", 1), next = "c3_despertar"),
                NEGOCIACAO to out("Morvan olha para o dragão, que se mexe, e pela primeira vez parece ter medo. Ele larga a coroa e foge pelas sombras. \"Fiquem com ele, então!\" A terra treme: o dragão está acordando.", ganha("coroa_brasa"), marca("morvan_fugiu"), marco("coroa"), missao("q_coroa", 1), xp(60), next = "c3_despertar"),
                FUGA to out("Vocês recuam para trás das pedras. Morvan ri e levanta a coroa sobre a cabeça do dragão...", next = "c3_ritual"),
                RENDICAO to out("Vocês largam as armas. Morvan sorri. \"Testemunhas. Ótimo. Toda coroação precisa de plateia.\"", next = "fim_sombrio"),
                DERROTA to out("Vocês caem. A última coisa que veem é Morvan pousando a Coroa de Brasa entre os chifres do dragão.", next = "fim_sombrio"),
            ),
            aiBrief = "Confronto com Morvan, o necromante, no salão do dragão, durante o ritual para dominar Vharzul."),
        Encounter("e_morvan_aliados", "Morvan, o Necromante (com aliados)", "cena_salao_dragao",
            "Seus aliados entram no salão gritando, e os mortos de Morvan se viram para eles. \"Traidores e vermes!\", berra o necromante.",
            "Os aliados seguram os mortos nas bordas; Morvan está Longe, perto do altar.",
            spawns("morvan_inimigo" to 1, "esqueleto" to 2, "esqueleto_arqueiro" to 4),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.ARCANISMO, Skill.INTIMIDACAO), 15, "Mostrar a Morvan que ele está cercado e que o dragão vai devorá-lo", requires = clue("plano_morvan")),
            fleeDc = 12,
            outcomes = mapOf(
                VITORIA to out("Morvan cai, a vela verde se apaga, e a Coroa de Brasa rola até os pés de vocês. Mas o ritual já foi longe demais: o dragão abre um olho dourado.", ganha("coroa_brasa"), marca("morvan_derrotado"), marco("coroa"), missao("q_coroa", 1), next = "c3_despertar"),
                NEGOCIACAO to out("Cercado, Morvan larga a coroa e some numa nuvem de penas de corvo. O chão treme: o dragão está acordando.", ganha("coroa_brasa"), marca("morvan_fugiu"), marco("coroa"), missao("q_coroa", 1), xp(60), next = "c3_despertar"),
                FUGA to out("Vocês recuam com os aliados. Morvan ergue a coroa sobre a cabeça do dragão...", next = "c3_ritual"),
                RENDICAO to out("Vocês e seus aliados baixam as armas. Morvan ri.", next = "fim_sombrio"),
                DERROTA to out("Vocês e seus aliados caem um a um. Morvan pousa a coroa entre os chifres do dragão.", next = "fim_sombrio"),
            ),
            aiBrief = "Confronto com Morvan com a ajuda dos aliados reunidos no Ato II."),
        Encounter("e_dragao", "A Fauce Rubra", "cena_furia",
            "Vharzul se ergue, e o salão fica pequeno. \"LADRÕES.\" O calor das escamas faz o ar tremer.",
            "Colunas de pedra derretida dão cobertura; o dragão ocupa metade do salão e alcança tudo que está Perto.",
            spawns("dragao" to 1),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.HISTORIA), 16, "Oferecer a brasa de volta em troca de paz", requires = all(item("coroa_brasa"), clue("verdade_coroa"))),
            fleeDc = 15, canSurrender = false,
            outcomes = mapOf(
                VITORIA to out("Com um último rugido, a Fauce Rubra desaba, e o salão inteiro estremece. O fogo dos olhos dela se apaga devagar.", marca("dragao_morto"), next = "fim_dragao"),
                NEGOCIACAO to out("O dragão para, a boca ainda cheia de fogo. \"Vocês... devolveriam?\" A voz dele é quase um sussurro.", next = "fim_pacto_fogo"),
                FUGA to out("Vocês correm pelos túneis enquanto o fogo lambe as paredes. Atrás, a montanha inteira ruge.", next = "fim_chamas"),
                DERROTA to out("O fogo engole o salão. Quando vocês acordam, arrastados por mãos amigas até a encosta, o céu do vale está vermelho.", next = "fim_chamas"),
            ),
            aiBrief = "Combate contra Vharzul, a Fauce Rubra, totalmente desperto. Extremamente perigoso."),
        Encounter("e_dragao_aliados", "A Fauce Rubra (com aliados)", "cena_furia",
            "Balistas do castelo, machados orcs e flechas goblins acertam o dragão ainda sonolento. \"LADRÕES!\" Mas ele já sangra.",
            "Os aliados distraem o dragão pelos flancos; colunas de pedra dão cobertura.",
            spawns("dragao_ferido" to 1),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.HISTORIA), 15, "Oferecer a brasa de volta em troca de paz", requires = all(item("coroa_brasa"), clue("verdade_coroa"))),
            fleeDc = 13, canSurrender = false,
            outcomes = mapOf(
                VITORIA to out("Atingido por todos os lados, a Fauce Rubra desaba com um rugido que se ouve em todo o vale.", marca("dragao_morto"), next = "fim_dragao"),
                NEGOCIACAO to out("O dragão baixa a cabeça imensa. \"Vocês... devolveriam?\"", next = "fim_pacto_fogo"),
                FUGA to out("Vocês e os aliados fogem pelos túneis, com a montanha rugindo atrás.", next = "fim_chamas"),
                DERROTA to out("O fogo varre o salão e os aliados. Vocês são arrastados para fora enquanto o dragão sobe para o céu.", next = "fim_chamas"),
            ),
            aiBrief = "Combate contra o dragão ainda sonolento, com ajuda dos aliados."),
    )

    val clues = listOf(
        ClueDef("tremores", "Fumaça no Monte Fendido", "A montanha fumega desde a lua passada. Dizem que sob ela dorme o dragão Vharzul, e que a Coroa de Brasa dos barões o mantém dormindo."),
        ClueDef("flechas_negras", "Flechas de penas negras", "Os atacantes do moinho usavam flechas toscas de goblin, com ponta de osso e cheiro de cripta."),
        ClueDef("rastros_goblin", "Rastros de goblin", "Rastros de pés pequenos e descalços levam do moinho, pela estrada da floresta, até as colinas da Toca Funda."),
        ClueDef("luzes_verdes", "Luzes verdes ao norte", "Luzes verdes foram vistas no cemitério velho, perto do Monte Fendido; os mortos que atacaram a aldeia vieram de lá."),
        ClueDef("ossudos", "Os \"ossudos\"", "Os goblins foram expulsos das minas de Monte Fendido por mortos-vivos, comandados por um homem de manto preto."),
        ClueDef("passagem_minas", "Os túneis dos goblins", "Os goblins conhecem um túnel que vai das minas velhas até o salão onde dorme o dragão."),
        ClueDef("coroa_sumiu", "A coroa sumiu", "A Coroa de Brasa não está mais na cripta do castelo. Quem a levou tinha a chave."),
        ClueDef("verdade_coroa", "O segredo da Coroa de Brasa", "A pedra da coroa é uma brasa arrancada do peito do próprio dragão. Com ela e com a Palavra de Sono, Vharzul dorme; devolvida a ele, o dragão fica livre."),
        ClueDef("barao_envenenado", "O barão foi envenenado", "O Barão Aldric não morreu do coração: foi envenenado com erva-moura, servida no vinho."),
        ClueDef("rodrigo_traidor", "O traidor do castelo", "Dom Rodrigo, o mordomo, envenenou o barão e entregou a Coroa de Brasa a alguém que assina \"M.\", em troca do governo do vale."),
        ClueDef("nome_morvan", "Morvan, o Necromante", "O homem de manto negro é Morvan, antigo aprendiz de Aldemar, expulso da torre por praticar necromancia."),
        ClueDef("plano_morvan", "O plano de Morvan", "Morvan quer pousar a Coroa de Brasa na cabeça do dragão no instante em que ele acordar, para torná-lo seu escravo."),
        ClueDef("orcs_inocentes", "Os orcs não são os vilões", "A Horda do Dente-Partido fugiu do norte por causa das cinzas e dos mortos; não atacou a aldeia."),
    )

    val quests = listOf(
        QuestDef("q_coroa", "A Coroa de Brasa", listOf("Descobrir o que ameaça o Vale de Corvalto", "Recuperar a Coroa de Brasa", "Decidir o destino do dragão")),
        QuestDef("q_elinor", "A filha do moleiro", listOf("Encontrar Elinor, levada pelos goblins", "Trazê-la de volta para casa")),
        QuestDef("q_traidor", "Veneno no castelo", listOf("Descobrir como morreu o Barão Aldric", "Desmascarar o traidor")),
        QuestDef("q_aliados", "Aliados para a montanha", listOf("Conquistar pelo menos dois aliados contra o necromante")),
    )

    val locations = listOf(
        LocationDef("pedravau", "Aldeia de Pedravau", 0.30f, 0.74f, "Casas de palha, um poço na praça e a estalagem Javali Dourado.", listOf("moinho", "estrada", "castelo")),
        LocationDef("moinho", "Moinho do Hugo", 0.15f, 0.84f, "Moinho de água à beira do riacho.", listOf("pedravau")),
        LocationDef("estrada", "Estrada da Floresta", 0.46f, 0.66f, "Estrada estreita entre carvalhos, onde os lobos caçam.", listOf("pedravau", "toca_funda", "bosque")),
        LocationDef("toca_funda", "Toca Funda", 0.55f, 0.48f, "Caverna dos goblins nas colinas.", listOf("estrada")),
        LocationDef("castelo", "Castelo de Corvalto", 0.32f, 0.46f, "Castelo de pedra cinzenta sobre o rochedo, com a cripta dos barões.", listOf("pedravau", "encruzilhada")),
        LocationDef("encruzilhada", "Cruz dos Três Caminhos", 0.40f, 0.34f, "Encruzilhada com uma cruz de pedra antiga.", listOf("castelo", "torre", "bosque", "ponte")),
        LocationDef("torre", "Torre de Vidro-Negro", 0.13f, 0.30f, "Torre do mago Aldemar, de pedra escura e vidraças negras.", listOf("encruzilhada")),
        LocationDef("bosque", "Bosque Velho", 0.70f, 0.60f, "Floresta antiga de árvores retorcidas e teias.", listOf("estrada", "acampamento", "encruzilhada")),
        LocationDef("acampamento", "Acampamento orc", 0.84f, 0.44f, "Tendas de couro e fogueiras da Horda do Dente-Partido.", listOf("bosque")),
        LocationDef("ponte", "Ponte do Troll", 0.56f, 0.24f, "Ponte de pedra sobre um riacho de águas escuras.", listOf("encruzilhada", "monte")),
        LocationDef("monte", "Monte Fendido", 0.72f, 0.12f, "Montanha rachada que solta fumaça, com o Portão Velho dos anões.", listOf("ponte", "covil")),
        LocationDef("covil", "Salão da Fauce Rubra", 0.80f, 0.20f, "Caverna imensa e quente no coração da montanha.", listOf("monte")),
    )

    val milestones = listOf(
        MilestoneDef("chegada", "O grupo se encontrou no Javali Dourado, em Pedravau, e aceitou ajudar o moleiro Hugo."),
        MilestoneDef("elinor", "Elinor, a filha do moleiro, foi resgatada da Toca Funda."),
        MilestoneDef("ato1", "Fim do Ato I: mortos-vivos atacaram Pedravau, e Dona Isolda convocou o grupo ao castelo."),
        MilestoneDef("traidor", "Dom Rodrigo foi desmascarado como o envenenador do barão."),
        MilestoneDef("aliado_orcs", "A Horda do Dente-Partido se aliou ao grupo."),
        MilestoneDef("aldemar", "Mestre Aldemar ensinou o segredo da coroa e decidiu ajudar."),
        MilestoneDef("ato2", "Fim do Ato II: o grupo partiu para o Monte Fendido, onde Morvan prepara o ritual."),
        MilestoneDef("coroa", "O grupo recuperou a Coroa de Brasa no salão do dragão."),
        MilestoneDef("final", "O destino do dragão e do vale foi decidido."),
    )

    /** Prefácio: lido antes da primeira cena, para situar o grupo. */
    val prologue = listOf(
        PrologueSection("O Vale de Corvalto", """
            No reino de Aldária, entre florestas escuras e colinas de pedra, fica o Vale de Corvalto. Lá embaixo, a aldeia de Pedravau vive do trigo e do moinho. No alto do rochedo, o Castelo de Corvalto guarda o vale há gerações.

            Ao norte se ergue o Monte Fendido. Diz a lenda que debaixo dele dorme um dragão vermelho, Vharzul, a Fauce Rubra, posto para dormir há trezentos anos por uma coroa mágica: a Coroa de Brasa.
        """),
        PrologueSection("O que anda acontecendo", """
            Faz um mês que o velho barão de Corvalto morreu, de repente. Desde então, a fumaça voltou a subir do Monte Fendido, e as histórias que correm pelas estradas do vale ficaram mais estranhas a cada semana.
        """),
        PrologueSection("Quem são vocês", """
            Vocês são aventureiros de passagem: gente de espada, de arco, de magia ou de fé. Cada um chegou a Pedravau por um caminho diferente, atrás de trabalho, de uma lenda ou só de um teto para a noite. Até hoje, vocês nunca tinham se visto.
        """, party = true),
        PrologueSection("Onde vocês estão", """
            É noite e chove forte. A chuva empurrou todos para a única estalagem da aldeia, uma hospedaria com comida e cama para viajantes chamada Javali Dourado, e para a mesma mesa, perto da lareira. Berta, a dona, serve ensopado e cerveja. Um bardo canta num canto, e dois lenhadores bebem no fundo da sala.
        """),
        PrologueSection("O que está em jogo", """
            Por enquanto, só uma noite seca e um prato quente. Mas esta é a última noite tranquila do vale. Daqui a pouco, a porta da estalagem vai se abrir.
        """),
    )

    val endings = listOf(
        EndingDef("fim_sono", "O Sono do Dragão", "fim_sono",
            "A Palavra de Sono ecoa pelo salão. A Coroa de Brasa se ilumina e Vharzul adormece sobre a pedra quente. A fumaça deixa de sair da montanha. De volta a Corvalto, a coroa é guardada na cripta. Todo inverno, uma pessoa de confiança desce até lá para repetir a Palavra."),
        EndingDef("fim_dragao", "A Queda da Fauce Rubra", "fim_dragao",
            "Vharzul está morto. Depois de séculos de medo, o vale vê o Monte Fendido esfriar. Os ferreiros usam as escamas do dragão para fazer escudos que resistem ao fogo. Os bardos contam a história da batalha. A cada versão, o dragão fica um pouco maior."),
        EndingDef("fim_pacto_fogo", "O Pacto do Fogo", "fim_pacto_fogo",
            "Um clarão ilumina a caverna quando a brasa volta ao peito de Vharzul. O dragão respira fundo e olha para vocês com respeito. \"Um ladrão que devolve o que roubou. Que coisa rara.\" Ao amanhecer, Vharzul voa para o norte. Nunca mais volta a Aldária."),
        EndingDef("fim_chamas", "O Vale em Chamas", "fim_chamas",
            "Vharzul deixa a montanha. Numa só noite, o fogo destrói os campos de trigo, o moinho e metade de Pedravau. Os moradores se abrigam em Corvalto. Do alto do Monte Fendido, o dragão agora exige tributos de todo o vale."),
        EndingDef("fim_sombrio", "O Senhor do Dragão", "fim_sombrio",
            "A Coroa de Brasa se encaixa entre os chifres de Vharzul. Os olhos do dragão ficam verdes como a chama da vela de Morvan. Na manhã seguinte, o mago chega ao castelo nas costas do dragão. Agora Morvan governa Aldária. Nas tavernas, ainda se fala em voz baixa do grupo que quase o impediu."),
    )

    val epilogue = listOf(
        EpilogueFragment(flag("elinor_resgatada"), "Elinor voltou para casa nos ombros do pai. Hoje ela conta a quem quiser ouvir que foi refém de goblins e que, no fim, eles até que eram engraçados."),
        EpilogueFragment(all(noFlag("elinor_resgatada"), flag("elinor_presa")), "Gorgolho soltou Elinor por conta própria quando os ossudos sumiram das minas. Ela voltou para casa com um chapéu de panela de presente."),
        EpilogueFragment(flag("pacto_goblin"), "Os goblins da Toca Funda voltaram para as minas velhas e retomaram as trocas com a aldeia: cogumelos por sal, como antigamente. Gorgolho jura que derrotou cem ossudos sozinho."),
        EpilogueFragment(all(flag("orcs_aliados"), nao(final("fim_chamas", "fim_sombrio"))), "A Horda do Dente-Partido recebeu terras na encosta leste do vale. Ugra visita a estalagem nos dias de festa, e ninguém mais tem coragem de desafiá-la no braço de ferro."),
        EpilogueFragment(all(flag("orcs_aliados"), final("fim_chamas")), "Na noite do fogo, a Horda do Dente-Partido ajudou a tirar as famílias de Pedravau das casas em chamas. Desde então, ninguém no vale chama Ugra de monstro."),
        EpilogueFragment(all(flag("orcs_aliados"), final("fim_sombrio")), "A Horda do Dente-Partido deixou o vale antes de Morvan chegar ao castelo. Na despedida, Ugra prometeu voltar com mais guerreiros."),
        EpilogueFragment(all(noFlag("orcs_aliados"), clue("orcs_inocentes")), "Os orcs seguiram para o sul sem nunca terem atacado ninguém. Pedravau demorou anos para admitir que tinha culpado as pessoas erradas."),
        EpilogueFragment(all(flag("rodrigo_preso"), nao(final("fim_sombrio"))), "Dom Rodrigo foi julgado no salão de Corvalto e passou o resto da vida na torre mais fria do castelo, escrevendo cartas que ninguém responde."),
        EpilogueFragment(all(flag("rodrigo_preso"), final("fim_sombrio")), "Dom Rodrigo saiu da cela no dia em que Morvan chegou ao castelo. Hoje ele é o mordomo do novo senhor de Aldária."),
        EpilogueFragment(flag("rodrigo_fugiu"), "Dom Rodrigo nunca foi encontrado. Às vezes chegam notícias de um mordomo muito educado servindo algum lorde, longe dali."),
        EpilogueFragment(all(flag("aldemar_aliado"), nao(final("fim_sombrio"))), "Mestre Aldemar abriu as portas da Torre de Vidro-Negro para aprendizes do vale. Bico, o corvo, continua insultando todos eles."),
        EpilogueFragment(all(flag("aldemar_aliado"), final("fim_sombrio")), "Mestre Aldemar fechou a Torre de Vidro-Negro e trabalha em segredo contra Morvan. Bico, o corvo, leva recados entre os poucos que ainda resistem."),
        EpilogueFragment(flag("morvan_fugiu"), "Morvan escapou nas sombras. Em noites de lua nova, os aldeões ainda acendem velas brancas nas janelas, por precaução."),
        EpilogueFragment(flag("morvan_derrotado"), "O cajado de osso de Morvan foi quebrado e enterrado sob o altar do Templo da Aurora, e os mortos do cemitério velho, enfim, descansam."),
        EpilogueFragment(all(rel("castelo", 2), nao(final("fim_chamas", "fim_sombrio"))), "Dona Isolda foi aclamada baronesa de Corvalto na primavera. Na cerimônia, ela chamou vocês pelo nome e lhes deu o título de Protetores do Vale."),
        EpilogueFragment(all(rel("castelo", 2), final("fim_chamas")), "Dona Isolda abriu os portões de Corvalto para as famílias que perderam tudo no fogo. Todo mês ela manda o tributo ao Monte Fendido, e diz que um dia o vale vai parar de pagar."),
        EpilogueFragment(all(rel("castelo", 2), final("fim_sombrio")), "Dona Isolda fugiu de Corvalto antes de Morvan chegar. Dizem que ela reúne, no sul, quem ainda não se curvou ao mago."),
        EpilogueFragment(all(rel("vila", 1), nao(final("fim_chamas", "fim_sombrio"))), "No Javali Dourado, Berta pendurou um quadro torto de vocês acima da lareira, e a cerveja de vocês é de graça para sempre (ela jura)."),
        EpilogueFragment(all(rel("vila", 1), final("fim_chamas")), "O Javali Dourado queimou junto com metade de Pedravau. Berta agora serve cerveja num barracão em Corvalto e guarda uma caneca para cada um de vocês."),
        EpilogueFragment(all(rel("vila", 1), final("fim_sombrio")), "No Javali Dourado, Berta ainda guarda as canecas de vocês atrás do balcão. Ela só fala de vocês de janelas fechadas, porque os corvos de Morvan escutam tudo."),
    )

    val flagNames = mapOf(
        "elinor_resgatada" to "Elinor resgatada", "elinor_presa" to "Elinor ainda refém", "pacto_goblin" to "pacto com os goblins",
        "orcs_aliados" to "orcs como aliados", "aldemar_aliado" to "Aldemar como aliado", "rodrigo_preso" to "Rodrigo preso",
        "rodrigo_fugiu" to "Rodrigo fugiu", "desconfia_rodrigo" to "desconfiar do mordomo", "palavra_sono" to "saber a Palavra de Sono",
        "castelo_aliado" to "guarda do castelo como aliada", "chegada_secreta" to "entrada secreta na montanha", "capturados" to "capturados no ossário",
        "morvan_derrotado" to "Morvan derrotado", "morvan_fugiu" to "Morvan fugiu", "dragao_morto" to "dragão morto",
        "aranhas_vencidas" to "aranhas do bosque vencidas", "batedor_salvo" to "batedor orc salvo", "convocados" to "convocação do castelo",
        "salvos_pelos_orcs" to "salvos pelos orcs", "ritual_interrompido" to "ritual interrompido",
    )

    val actTitles = mapOf(1 to "Ato I — Fumaça sobre Pedravau", 2 to "Ato II — O Corvo e a Coroa", 3 to "Ato III — O Coração da Montanha")

    /** Quantos aliados o grupo reuniu para a batalha final. */
    val aliados = Cond.CountAtLeast(2, listOf(flag("orcs_aliados"), flag("aldemar_aliado"), flag("pacto_goblin"), flag("castelo_aliado")))
}
