package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.CombatOutcome.*

/*
 * "A Luz de Brisaleira II: O Mar que Recua" — capítulo 2, em três atos.
 * Um ano depois do primeiro capítulo. As marcas do capítulo anterior chegam com o prefixo "antes_"
 * (ex.: antes_fim_luz, antes_ilda_resgatada, antes_pista_lanternas_falsas).
 */
object Brisa2World {

    const val WORLD_BRIEF = """Mundo: a Costa de Ondral, à beira do Mar Cinzento, um ano depois da noite em que o grupo decidiu o destino do Farol da Vigília. Brisaleira é uma vila de pescadores no alto das falésias, com casas de pedra caiada e um templo dedicado às marés. Há três dias o mar recuou para além do recife, a fileira de pedras submersas que protege a baía: os barcos estão deitados na lama e o fundo da baía ficou à mostra. No rochedo do Sino Afogado, um sino de bronze dos fundadores toca sozinho à noite. Além do recife está ancorada a Garça Branca, navio do Consórcio do Sal Branco, a companhia de Porto Aurífero que controla o sal da costa. A Superintendente Otília Brandão comanda o navio e mergulhadores de escafandro cavam o casco da Estrela de Ondral, o navio do povo do Recife que os fundadores de Brisaleira afundaram com lanternas falsas há cento e vinte anos. Os Filhos do Recife vivem nas grutas da costa sul e guardam cantos antigos; um deles, o Canto da Vazante, manda o mar embora. Moeda: moedas de sal. Tom: mistério costeiro, culpa antiga e coragem; negociação e investigação são sempre caminhos válidos."""

    /** Ilda voltou para casa no capítulo anterior (resgatada, ou achada no barco de Quina). */
    val ildaVolta = any(flag("antes_ilda_resgatada"), flag("antes_quina_derrotado"))
    /** Os Filhos do Recife confiam no grupo. */
    val recifeAmigo = all(rel("recife", 1), noFlag("antes_recife_inimigo"))
    /** Frei Anselmo morreu no inverno se o segredo dos fundadores ficou guardado. */
    val anselmoVivo = noFlag("antes_segredo_guardado")
    /** Joca virou alcaide quando Benedita renunciou (ela tinha anulado a venda do farol). */
    val jocaAlcaide = flag("antes_acordo_anulado")
    /** A Pedra-Aurora ainda brilha no farol. */
    val pedraNoFarol = any(flag("antes_fim_luz"), flag("antes_fim_pacto"))
    /** Quem pode cantar o Canto do Retorno no sino. */
    val cantoraLivre = any(flag("aina_livre"), flag("canto_retorno"))

    val factions = listOf(
        Faction("vila", "Vila de Brisaleira", "Pescadores teimosos e hospitaleiros, que há três dias não pescam."),
        Faction("consorcio", "Consórcio do Sal Branco", "Companhia mercante de Porto Aurífero que controla o sal e os portos da costa."),
        Faction("recife", "Filhos do Recife", "Povo do mar que vive nas grutas da costa sul, guardião de cantos antigos."),
        Faction("rosa", "Rosa Vidal", "Antiga capitã dos Lanternas Pardas."),
        Faction("tome", "Tomé Maresia", "Neto da faroleira, agora com quinze anos."),
    )

    val npcs = listOf(
        Npc("tome", "Tomé Maresia", "Aprendiz de faroleiro",
            "Rapaz de quinze anos, mais alto do que no ano passado, com a chave do farol num cordão no pescoço.",
            "Quer o mar de volta e quer provar que já é adulto.", "npc_tome", "tome",
            "Fala depressa quando está nervoso. Confia no grupo e tem vergonha de admitir que estava com medo.",
            listOf(
                Topic("carta", "Por que você nos chamou?", "Porque vocês já salvaram esta vila uma vez. O mar foi embora há três dias, de uma hora para outra. Os velhos dizem que, quando o mar recua assim, ele volta de uma vez só, numa onda maior do que o farol."),
                Topic("sino", "O que é esse sino que toca sozinho?", "O Sino Afogado. Os fundadores penduraram ele no rochedo, perto do passadiço, para avisar dos naufrágios. Está mudo há cem anos. Há três noites ele toca à meia-noite, e ninguém encosta nele."),
                Topic("garca", "Que navio branco é aquele, além do recife?", "A Garça Branca, do Consórcio. Chegou um dia antes de o mar recuar. Coincidência, né? A vovó diz que não existe coincidência no mar.", requires = clue("garca_branca")),
            )),
        Npc("ilda", "Ilda Maresia", "Faroleira da Vigília",
            "Senhora pequena e rija de setenta e um anos, cabelo branco preso em coque e um xale de lã sobre os ombros.",
            "Proteger a vila sem repetir o crime dos antepassados.", "npc_ilda", "vila",
            "Firme, mordaz, carinhosa com o neto. Detesta ser tratada como frágil e não tem paciência para rodeios.",
            listOf(
                Topic("vazante", "O que está fazendo o mar recuar?", "Um canto. Os Filhos do Recife têm um canto que manda o mar embora: o Canto da Vazante. Saluá me falou dele uma vez, baixinho, como quem fala de um veneno. Serve para buscar os afogados no fundo. Ninguém canta por mais de uma noite.", requires = aqui("b1_farol"), clue = "canto_vazante"),
                Topic("onda", "O que acontece se o canto não parar?", "O mar não some. Ele espera. Quanto mais tempo longe, mais força junta. Na maré grande, ele volta de uma vez. Só o Canto do Retorno o traz de volta devagar, e ele tem que ser cantado no mesmo lugar onde a Vazante foi cantada.", requires = clue("canto_vazante")),
                Topic("estrela", "A senhora sabia que a Estrela de Ondral ainda está lá embaixo?", "Todo faroleiro sabe. Quando a maré está muito baixa, aparece a ponta do mastro. Nunca contei a ninguém. Achei que o fundo do mar era um bom lugar para um crime ficar.", requires = clue("estrela_exposta")),
            ),
            presentIf = ildaVolta),
        Npc("joca", "Joca Ferrugem", "Taverneiro da Âncora Torta",
            "Homem redondo de barba ruiva desbotada e avental manchado de vinho de algas.",
            "Quer os barcos de volta à água e os clientes pagando.", "npc_joca", "vila",
            "Fofoqueiro simpático, com gírias de marinheiro. Se for alcaide, finge que não gosta do cargo.",
            listOf(
                Topic("mergulhadores", "Quem são os forasteiros de roupa de lona?", "Mergulhadores do Consórcio. Usam um tal de escafandro: um capacete de latão com janelinha de vidro e uma mangueira que manda ar lá de cima. Bebem calados e pagam bem. Um deles, de porre, falou em \"cofre de chumbo\".", clue = "mergulhadores"),
                Topic("conta", "Os mergulhadores pagam a própria conta?", "Nem uma moeda sai do bolso deles. No fim da noite, um sujeito do Consórcio confere os riscos no balcão e paga até a última caneca."),
                Topic("alcaide", "Como você virou alcaide?", "A Benedita renunciou e ninguém mais quis. Agora eu governo a vila de manhã e sirvo vinho de algas à noite. É o mesmo trabalho: ouvir reclamação.", requires = jocaAlcaide),
            )),
        Npc("benedita", "Benedita Coralina", "Matriarca de Brisaleira",
            "Mulher de cinquenta e um anos, xale de lã verde, mãos calejadas e o olhar sempre no mar.",
            "Pagar pelo que a vila fez, ou pelo menos não piorar as coisas.", "npc_benedita", "vila",
            "Prática e cansada. Depois do ano passado, fala menos e escuta mais.",
            listOf(
                Topic("divida", "A vila ainda deve ao Consórcio?", "Deve. Sempre deve. O Consórcio compra nosso peixe pelo preço que quer e vende o sal pelo preço que quer. Uma vila de pescadores sem sal é uma vila de peixe podre."),
                Topic("salinas", "As salinas sempre foram do Consórcio?", "Não. Os fundadores tiveram as salinas por uns anos, logo depois da fundação, e venderam para uma tal Casa Sal Branco. Dessa casa nasceu o Consórcio. É o que diz a história oficial.", requires = clue("carta_sal")),
            )),
        Npc("rosa", "Rosa Vidal", "Chefe da guarda de Brisaleira",
            "Mulher alta de cabelo curto grisalho, cicatriz no queixo e capa cinzenta de lã grossa.",
            "Manter a vila de pé. Odeia o Consórcio desde que largou o emprego.", "npc_rosa", "rosa",
            "Seca, direta, irônica. Respeita coragem e honestidade.",
            listOf(
                Topic("otilia", "Você conhece Otília Brandão?", "Conheço a fama. Superintendente é um posto acima de inspetor: ela manda no Quina. Nunca levanta a voz e nunca perde uma conta. Se ela veio pessoalmente, tem muito dinheiro em jogo."),
                Topic("guarda", "Quantos guardas a vila tem?", "Seis, contando eu. Dois são pescadores com lança e coragem demais. Para tirar a vila daqui antes de uma onda, dá. Para enfrentar o Consórcio, não."),
            ),
            presentIf = flag("antes_rosa_aliada")),
        Npc("salua", "Saluá", "Cantora das Marés dos Filhos do Recife",
            "Anciã de pele curtida pelo sal, tranças brancas enfeitadas com conchas e voz grave que ecoa na gruta.",
            "Trazer Ainá de volta e impedir que um canto sagrado destrua a costa.", "npc_salua", "recife",
            "Calma, fala por imagens do mar. Desta vez, a voz treme quando fala da neta.",
            listOf(
                Topic("vazante", "O que é o Canto da Vazante?", "Um canto de luto. Quando um barco nosso afundava, cantávamos a Vazante por uma noite: o mar se afastava e podíamos buscar nossos mortos. Uma noite só. Três noites é uma ferida aberta no mar.", clue = "canto_vazante"),
                Topic("aina", "Quem é Ainá?", "Minha neta e irmã de Taren. Tem dezesseis anos e a voz mais bonita que o Recife ouviu em cem anos. Há três dias foi ouvir o sino tocar e não voltou.", clue = "aina_sumida"),
                Topic("retorno", "Como se desfaz a Vazante?", "Com o Canto do Retorno, cantado no mesmo lugar e na mesma hora em que o mar vira, na maré grande. É um canto para chamar o mar como quem chama um filho para casa: devagar.", requires = all(rel("recife", 1), clue("canto_vazante"))),
            ),
            presentIf = any(noFlag("antes_recife_inimigo"), flag("tregua_taren"), flag("aina_livre"))),
        Npc("taren", "Taren", "Guerreiro dos Filhos do Recife",
            "Rapaz de vinte e um anos, tatuagens de ondas nos braços e arpão de osso de baleia.",
            "Encontrar a irmã, nem que tenha de afundar o navio do Consórcio sozinho.", "npc_taren", "recife",
            "Impetuoso e orgulhoso. Desta vez o sarcasmo some quando fala da irmã.",
            listOf(
                Topic("irma", "O que aconteceu com sua irmã?", "Ainá foi até o rochedo do sino na primeira noite em que ele tocou. Eu achei que era bobagem de menina. Na manhã seguinte o mar tinha sumido e ela também.", clue = "aina_sumida"),
                Topic("navio", "Você já tentou chegar ao navio?", "Duas vezes, a nado, pela parte funda além do recife. Os homens do navio atiram em qualquer coisa que se mexe na água. Sozinho eu não passo.", requires = clue("garca_branca")),
            )),
        Npc("aina", "Ainá", "Cantora do Recife",
            "Moça de dezesseis anos, tranças com contas de concha, os pulsos marcados por grilhões, que são argolas de ferro presas a correntes.",
            "Desfazer o mal que cantou e voltar para casa.", "retrato_01", "recife",
            "Corajosa e envergonhada ao mesmo tempo. Fala baixo para poupar a voz.",
            listOf(
                Topic("porque", "Por que você cantou a Vazante?", "A Superintendente disse que no casco da Estrela estavam os ossos do meu povo e uma carta que devolveria as salinas ao Recife. Disse que, se eu trouxesse o mar para longe, ela entregaria tudo à minha avó. Eu acreditei.", requires = flag("aina_livre"), clue = "carta_sal"),
                Topic("sino", "O sino ainda canta sem você?", "Canta. Cantei dentro do bronze, e o bronze guarda. Agora o sino segura o mar sozinho até a maré grande. Se ninguém cantar o Retorno lá na hora certa, o mar volta de uma vez.", requires = flag("aina_livre"), clue = "sino_canto"),
            ),
            presentIf = flag("aina_livre")),
        Npc("otilia", "Otília Brandão", "Superintendente do Consórcio do Sal Branco",
            "Mulher de quarenta e poucos anos, cabelo negro preso, casaca azul-escura e um livro de contas sempre debaixo do braço.",
            "Destruir a Carta do Sal antes que o rei assine a carta régia que dá ao Consórcio o sal de toda a costa.", "npc_isolda", "consorcio",
            "Educada, precisa, nunca levanta a voz. Fala de pessoas como se fossem números num livro de contas e acredita que isso é ser justa.",
            listOf(
                Topic("objetivo", "O que a senhora procura no casco da Estrela?", "Carga abandonada há cento e vinte anos pertence a quem a recupera. O Consórcio tem os mergulhadores, o navio e a licença. Vocês têm curiosidade.", clue = "mergulhadores"),
                Topic("onda", "A senhora sabe que o mar vai voltar de uma vez?", "Sei que a maré grande é daqui a duas noites e que meu navio estará longe. Uma vila de pescadores pode ser reconstruída. Um papel enterrado no fundo do mar não volta. Faço as contas, como sempre.", requires = clue("canto_vazante"), clue = "plano_otilia"),
                Topic("negocio", "E o nosso acordo?", "Vocês aceitaram o dinheiro e ficaram longe do casco por duas noites. Cumpriram a parte de vocês; o Consórcio cumpre a dele. Os barcos serão consertados — está no livro. Não confunda isso com amizade: é uma conta paga.",
                    requires = flag("aceitou_otilia")),
                Topic("carta", "A Carta do Sal é o que a senhora teme?", "(Ela fecha o livro de contas.) Um pergaminho velho não muda o que é de quem. Mas um rei pode mudar de ideia. E reis mudam de ideia com facilidade.", requires = clue("carta_sal")),
            )),
        Npc("quina", "Lázaro Quina", "Homem de confiança da Superintendente",
            "Homem esguio de casaca cinza, luvas brancas e uma pena de escrever atrás da orelha.",
            "Provar o próprio valor a Otília — ou ver a chefe cair e ficar com o lugar dela.", "npc_quina", "consorcio",
            "Cortês e amargo. Sorri para Otília com um sorriso que não chega aos olhos.",
            listOf(
                Topic("posto", "O que aconteceu com o inspetor?", "Foi rebaixado a secretário. Carrego a pena e o chá da Superintendente. Ela me trouxe para lembrar a todos o preço de um fracasso. Eu sou o exemplo.",
                    requires = nao(any(flag("antes_fim_bruma"), flag("antes_fim_vendida")))),
                Topic("posto_vitoria", "O senhor continua no Consórcio?", "Continuo. A Superintendente me trouxe porque conheço esta costa — e conheço vocês. Da última vez, o Consórcio saiu daqui com o que queria. Não pretendo estragar esse histórico.",
                    requires = any(flag("antes_fim_bruma"), flag("antes_fim_vendida"))),
                Topic("trair", "E se Otília caísse?", "(Ele olha para a escada da cabine e baixa a voz.) O Consórcio precisaria de alguém que conhece a costa. Alguém paciente. Se vocês tiverem uma proposta, façam logo. Eu não repito a oferta.", requires = all(aqui("b2_porao"), noFlag("quina_virou"))),
            )),
        Npc("anselmo", "Frei Anselmo", "Guardião do Arquivo do Templo das Marés",
            "Monge muito velho, curvado, de hábito azul desbotado e óculos de vidro grosso.",
            "Que a verdade, desta vez, sirva para alguma coisa.", "npc_anselmo", "vila",
            "Gentil, fala em sussurros e cita provérbios do mar.",
            listOf(
                Topic("contas", "Os fundadores deixaram registros de dinheiro?", "Um livro de contas, sim. Nunca o li inteiro: as primeiras páginas bastavam para tirar o sono de um homem. Está na prateleira mais alta, atrás das crônicas de pesca.", clue = "livro_fundadores"),
            ),
            presentIf = anselmoVivo),
    )

    val enemies = listOf(
        EnemyDef("mergulhador", "Mergulhador do Consórcio", "Homem de roupa de lona e capacete de latão, com faca de mergulho e arpão curto.", 18, 14, 5, "1d8+3", false, 0, 30, "inimigo_mercenario"),
        EnemyDef("guarda2", "Guarda veterano do Consórcio", "Soldado de uniforme branco, couraça polida e lança de ponta larga.", 24, 16, 6, "1d10+3", false, 1, 45, "inimigo_guarda"),
        EnemyDef("atirador", "Atirador do Consórcio", "Soldado com besta pesada, que mira do alto das pedras ou do convés.", 18, 14, 6, "1d10+2", true, 2, 40, "inimigo_besteiro"),
        EnemyDef("tripulante", "Tripulante da Estrela", "Afogado de cento e vinte anos, coberto de cracas, que ainda guarda o navio onde morreu.", 22, 12, 6, "1d8+3", false, 0, 35, "inimigo_afogado", morale = false),
        EnemyDef("capitao_estrela", "Capitão da Estrela", "O capitão da Estrela de Ondral, com a coroa de corais negros e a espada roída pelo sal.", 42, 13, 6, "2d6+2", false, 1, 120, "inimigo_capitao", morale = false,
            special = EnemySpecial("Lamento das Profundezas", 3, Condition.AMEDRONTADO, 1, Attr.INU, 14, description = "solta um lamento que gela a alma")),
        EnemyDef("otilia_inimiga", "Otília Brandão", "A Superintendente luta com um florete fino e um apito de prata que faz o sino gritar.", 50, 15, 6, "2d6+2", false, 3, 200, "npc_isolda", morale = false,
            special = EnemySpecial("Apito do Sino", 3, Condition.ATORDOADO, 1, Attr.VIG, 13, description = "sopra o apito de prata, e o sino responde com um grito de bronze")),
    )

    private fun spawns(vararg s: Pair<String, Int>) = s.map { Spawn(it.first, it.second) }

    val encounters = listOf(
        Encounter("e2_patrulha", "Patrulha no Leito", "cena_e2_patrulha",
            "Dois homens de escafandro e um guarda do Consórcio largam as estacas e avançam pela lama.",
            "A lama funda atrasa quem corre; barcos tombados servem de cobertura.",
            spawns("mergulhador" to 1, "guarda2" to 2, "mergulhador" to 3, "atirador" to 4),
            negotiation = Negotiation(listOf(Skill.INTIMIDACAO, Skill.ENGANACAO), 14, "Convencer a patrulha de que o fundo da baía é da vila"),
            fleeDc = 12,
            outcomes = mapOf(
                VITORIA to out("O último mergulhador cai sentado na lama. Ofegante dentro do capacete, ele aponta para longe: \"A trilha de estacas leva ao casco. A chefe quer o cofre antes da maré grande.\"", pista("estrela_exposta"), relacao("consorcio", -1), marca("patrulha_vencida")),
                NEGOCIACAO to out("Os homens recolhem as estacas e voltam para o navio, resmungando. Um deles deixa cair um mapa da trilha até o casco.", pista("estrela_exposta"), marca("patrulha_vencida")),
                FUGA to out("Vocês recuam pela lama até as docas, com virotes passando por cima da cabeça.", next = "b1_vila"),
                RENDICAO to out("Os homens do Consórcio tiram as moedas de vocês e os mandam de volta para a vila.", ouro(-15), next = "b1_vila"),
                DERROTA to out("Vocês acordam nas docas, cobertos de lama até os cabelos. Alguém da vila arrastou vocês até ali.", ouro(-10), next = "b1_vila"),
            ),
            aiBrief = "Patrulha do Consórcio no fundo exposto da baía, marcando com estacas o caminho até o casco da Estrela."),
        Encounter("e2_sino", "Guardas do Sino", "cena_e2_sino",
            "Os guardas do rochedo erguem as lanternas. \"Ninguém chega perto do sino. Ordens da Superintendente.\"",
            "O rochedo é estreito e escorregadio; a corrente de bronze atravessa o caminho.",
            spawns("guarda2" to 1, "atirador" to 2, "mergulhador" to 3, "guarda2" to 4), enemiesStartNear = true,
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.INTIMIDACAO), 15, "Mostrar que vocês só querem ver o sino"),
            outcomes = mapOf(
                VITORIA to out("Os guardas recuam para a lama, deixando as lanternas. O sino continua tocando sozinho, mais alto agora.", relacao("consorcio", -1), xp(20), next = "b1_otilia"),
                NEGOCIACAO to out("Os guardas trocam olhares e abrem caminho. \"Olhem e vão embora. A Superintendente já vem aí.\"", next = "b1_otilia"),
                FUGA to out("Vocês saltam do rochedo para a lama e voltam à vila no escuro.", next = "b1_vila"),
                RENDICAO to out("Os guardas amarram as mãos de vocês e os deixam sentados ao lado do sino.", next = "b1_otilia"),
                DERROTA to out("Quando vocês abrem os olhos, estão deitados no rochedo, ao lado do sino. Alguém os observa de cima, com um livro de contas debaixo do braço.", next = "b1_otilia"),
            ),
            aiBrief = "Guardas do Consórcio protegem o rochedo do Sino Afogado à meia-noite."),
        Encounter("e2_estrela", "Os Guardiões da Estrela", "cena_e2_estrela",
            "A lama ferve em volta do casco. Os tripulantes afogados da Estrela se levantam, cobertos de cracas, e erguem espadas roídas pelo sal.",
            "O casco inclinado dá cobertura; o convés podre pode ceder.",
            spawns("capitao_estrela" to 1, "tripulante" to 2, "tripulante" to 3, "tripulante" to 4),
            negotiation = Negotiation(listOf(Skill.PERSUASAO, Skill.HISTORIA, Skill.ARCANISMO), 15, "Contar aos mortos que a vila sabe o que fez e quer reparar"),
            canSurrender = false,
            outcomes = mapOf(
                VITORIA to out("O Capitão da Estrela se desfaz em água escura. Os outros afundam na lama, devagar, como quem volta a dormir.", marca("estrela_vencida"), next = "b2_cabine"),
                NEGOCIACAO to out("O Capitão da Estrela abaixa a espada. \"Então alguém lembrou.\" Os afogados abrem caminho até a cabine.", marca("estrela_em_paz"), relacao("recife", 1), xp(40), next = "b2_cabine"),
                FUGA to out("Vocês correm pela lama de volta à vila, com o frio dos mortos nas costas.", next = "b2_amanhecer"),
                DERROTA to out("Vocês acordam na lama, longe do casco, sem saber quem os arrastou até ali.", next = "b2_amanhecer"),
            ),
            aiBrief = "Os afogados da tripulação da Estrela de Ondral defendem o navio onde morreram. Não são maus: guardam o que é deles."),
        Encounter("e2_casco", "Mergulhadores no Casco", "cena_e2_casco",
            "Os mergulhadores largam as pás e pegam os arpões. O guarda que os vigia saca a espada.",
            "O casco inclinado dá cobertura; a lama em volta prende os pés.",
            spawns("mergulhador" to 1, "mergulhador" to 2, "guarda2" to 3, "atirador" to 4),
            negotiation = Negotiation(listOf(Skill.INTIMIDACAO, Skill.PERSUASAO), 14, "Convencer os mergulhadores de que o casco não vale a vida deles"),
            outcomes = mapOf(
                VITORIA to out("Os mergulhadores fogem pela lama, deixando as pás para trás. O caminho até a popa está livre.", relacao("consorcio", -1), marca("casco_livre"), next = "b2_cabine"),
                NEGOCIACAO to out("Os mergulhadores se entreolham dentro dos capacetes. \"A gente ganha por dia, não por briga.\" Eles se afastam e deixam vocês passarem.", marca("casco_livre"), next = "b2_cabine"),
                FUGA to out("Vocês voltam correndo pela lama até a vila.", next = "b2_amanhecer"),
                RENDICAO to out("Os mergulhadores tomam as moedas de vocês e os mandam embora.", ouro(-15), next = "b2_amanhecer"),
                DERROTA to out("Vocês acordam na lama, longe do casco. As pás continuam cavando.", next = "b2_amanhecer"),
            ),
            aiBrief = "Mergulhadores do Consórcio e um guarda defendem o casco da Estrela, onde cavam atrás do cofre de chumbo."),
        Encounter("e2_garca", "Alarme na Garça Branca", "cena_e2_garca",
            "Um apito corta o porão. Guardas e mergulhadores descem a escada com lanternas e lâminas.",
            "Pilhas de caixotes e barris dão cobertura; o porão é baixo e escuro.",
            spawns("guarda2" to 1, "mergulhador" to 2, "atirador" to 3, "guarda2" to 4), enemiesStartNear = true,
            negotiation = Negotiation(listOf(Skill.INTIMIDACAO, Skill.ENGANACAO), 15, "Convencer os guardas de que a Superintendente os mandou"),
            outcomes = mapOf(
                VITORIA to out("Os guardas caem entre os barris. Por um instante, o navio inteiro fica em silêncio.", relacao("consorcio", -2), marca("garca_tomada"), next = "b2_porao"),
                NEGOCIACAO to out("Os guardas hesitam o tempo suficiente para vocês sumirem entre os caixotes.", next = "b2_porao"),
                FUGA to out("Vocês pulam pela escotilha, a abertura no casco, e caem na água fria. Nadam até a lama da baía.", next = "b2_amanhecer"),
                RENDICAO to out("Os guardas tomam as moedas de vocês e os jogam num bote, de volta para a lama.", ouro(-20), next = "b2_amanhecer"),
                DERROTA to out("Vocês acordam num bote encalhado na lama da baía. O navio parece mais longe do que antes.", next = "b2_amanhecer"),
            ),
            aiBrief = "Combate no porão da Garça Branca contra guardas e mergulhadores do Consórcio."),
        Encounter("e2_final_otilia", "A Superintendente no Sino", "cena_e2_final_otilia",
            "Otília Brandão fecha o livro de contas, entrega-o a um guarda e desembainha um florete fino. \"Eu ofereci números. Vocês preferiram heroísmo.\"",
            "O rochedo é estreito; a corrente de bronze atravessa o caminho; ao longe, a parede escura do mar se aproxima.",
            spawns("otilia_inimiga" to 1, "guarda2" to 2, "atirador" to 2, "mergulhador" to 3, "guarda2" to 4, "atirador" to 4),
            negotiation = Negotiation(listOf(Skill.INTIMIDACAO, Skill.PERSUASAO), 17, "Mostrar a Otília que as contas dela já não fecham", requires = any(flag("copias_enviadas"), flag("quina_virou"), flag("vila_sabe"))),
            outcomes = mapOf(
                VITORIA to out("Otília cai de joelhos na pedra molhada, o florete partido. \"O rei vai assinar de qualquer jeito.\" Os guardas dela fogem para a lama.", marca("otilia_presa"), se(flag("otilia_tem_carta"), ganha("carta_sal"), pista("carta_sal")), next = "b3_canto",
                    conforme = listOf(flag("otilia_tem_carta") to "Vocês tiram a Carta do Sal da mão dela antes que chegue perto da lanterna.")),
                NEGOCIACAO to out("Otília guarda o florete devagar. \"Uma conta que não fecha se abandona.\" Ela manda os homens para o bote e desce atrás deles.", marca("otilia_recuou"), se(flag("otilia_tem_carta"), ganha("carta_sal"), pista("carta_sal")), next = "b3_canto",
                    conforme = listOf(flag("otilia_tem_carta") to "No chão do rochedo ficou o cofre de chumbo, com a Carta do Sal dentro.")),
                FUGA to out("Vocês saltam do rochedo e correm pela lama. Atrás de vocês, o sino grita.", next = "b3_onda"),
                RENDICAO to out("Vocês baixam as armas. Otília sorri pela primeira vez. \"Finalmente, uma decisão sensata.\"", marca("otilia_venceu"), se(item("carta_sal"), perde("carta_sal")), next = "fim2_queimada"),
                DERROTA to out("Vocês caem na pedra molhada. A última coisa que veem é Otília abrindo uma pequena lanterna de vidro.", marca("otilia_venceu"), se(item("carta_sal"), perde("carta_sal")), next = "fim2_queimada"),
            ),
            aiBrief = "Confronto final com Otília Brandão e seus homens no rochedo do Sino Afogado, com a Grande Onda a caminho."),
    )

    val clues = listOf(
        ClueDef("garca_branca", "A Garça Branca", "Um navio branco do Consórcio está ancorado além do recife. Uma corrente de bronze vai dele até o rochedo do Sino Afogado."),
        ClueDef("mergulhadores", "Mergulhadores de escafandro", "O Consórcio trouxe mergulhadores com capacetes de latão para cavar o casco da Estrela. A chefe deles quer um cofre de chumbo."),
        ClueDef("canto_vazante", "O Canto da Vazante", "Um canto do Recife que manda o mar embora. Só pode ser desfeito pelo Canto do Retorno, cantado no mesmo lugar na maré grande. Se não, o mar volta de uma vez: a Grande Onda."),
        ClueDef("sino_canto", "O sino guarda o canto", "Ainá cantou a Vazante dentro do sino. Agora o bronze segura o mar sozinho até a maré grande."),
        ClueDef("aina_sumida", "Ainá desapareceu", "Ainá, neta de Saluá e irmã de Taren, sumiu há três dias, na primeira noite em que o sino tocou."),
        ClueDef("estrela_exposta", "O casco da Estrela", "O casco da Estrela de Ondral apareceu na lama além do recife. Estacas do Consórcio marcam o caminho até ele."),
        ClueDef("carta_sal", "A Carta do Sal", "Um documento do rei de cento e vinte anos atrás dava as salinas da Costa de Ondral ao povo do Recife. Viajava na Estrela quando ela afundou."),
        ClueDef("livro_fundadores", "O livro de contas dos fundadores", "Os fundadores de Brisaleira guardaram as contas da vila num livro, no arquivo do templo."),
        ClueDef("pagamento", "O pagamento da Casa Sal Branco", "O livro dos fundadores registra três mil moedas da Casa Sal Branco \"pelo serviço das lanternas\" e, um ano depois, a venda das salinas à mesma casa. Da Casa Sal Branco nasceu o Consórcio."),
        ClueDef("mergulhadores_sem_seguranca", "Mergulho sem segurança", "Otília mandou os mergulhadores entrarem no casco sem corda de segurança e com a bomba de ar pela metade. A ordem assinada dizia: não atrasar por equipamento."),
        ClueDef("mortos_atacaram", "Os mortos atacaram", "Mãos de lama seguraram as cordas dos mergulhadores no casco da Estrela. A vila agora tem medo dos mortos — e vender a Carta parece um jeito de fazê-los dormir."),
        ClueDef("nome_mergulhador", "O nome de um morto", "Um dos mergulhadores mortos tinha nome, irmã em Porto Aurífero e três canecas de dívida na Âncora Torta. Usar o nome dele como disfarce pode ser reconhecido."),
        ClueDef("engenharia_sino", "A engenharia do sino", "Soltando os contrapesos da corrente na ordem certa, o sino perde o canto devagar e o mar volta em duas marés, sem onda — mas cobre o casco da Estrela e o que estiver dentro dele."),
        ClueDef("ossos_estrela", "Os ossos da Estrela", "Os ossos da tripulação da Estrela estavam juntados em redes no casco: a promessa que Otília fez a Ainá e nunca quis cumprir."),
        ClueDef("divida_sal", "A dívida e o sal", "Três famílias devem tanto ao Consórcio que não podem dizer não; duas lucram com o preço do sal. As salgadeiras só precisam de um plano de sal sem o Consórcio no meio."),
        ClueDef("plano_otilia", "O plano de Otília", "Otília quer queimar a Carta do Sal antes que o rei assine a carta régia do sal. Ela quer que a Grande Onda venha: a água enterra o casco da Estrela, o arquivo do templo e as testemunhas. Depois ela zarpa."),
    )

    val quests = listOf(
        QuestDef("q2_mar", "O mar que recua", listOf("Descobrir por que o mar foi embora", "Encontrar quem canta no sino", "Trazer o mar de volta sem a Grande Onda")),
        QuestDef("q2_aina", "Encontrar Ainá", listOf("Descobrir onde Ainá está", "Libertá-la")),
        QuestDef("q2_estrela", "O casco da Estrela", listOf("Chegar ao casco", "Descobrir o que o Consórcio procura", "Decidir o destino da Carta do Sal")),
        QuestDef("q2_vila", "Proteger Brisaleira", listOf("Avisar a vila do perigo", "Tirar os moradores do caminho da onda")),
    )

    val locations = listOf(
        LocationDef("vila", "Vila de Brisaleira", 0.53f, 0.37f, "Casas de pedra caiada no alto das falésias.", listOf("docas", "farol", "templo", "estrada", "sino", "leito")),
        LocationDef("docas", "Docas", 0.44f, 0.42f, "Cais de madeira sobre a lama, com os barcos deitados de lado.", listOf("vila", "leito")),
        LocationDef("templo", "Templo das Marés", 0.76f, 0.49f, "Templo de pedra azulada com o Arquivo de Sal.", listOf("vila")),
        LocationDef("farol", "Farol da Vigília", 0.195f, 0.245f, "Torre branca no Penedo do Vigia, agora cercado de lama.", listOf("vila", "sino")),
        LocationDef("sino", "Rochedo do Sino Afogado", 0.33f, 0.31f, "Rochedo perto do passadiço, com o sino de bronze dos fundadores.", listOf("farol", "vila", "leito")),
        LocationDef("leito", "Fundo da baía", 0.36f, 0.5f, "Lama, pedras e peixes morrendo onde antes era mar.", listOf("docas", "sino", "estrela")),
        LocationDef("estrela", "Casco da Estrela", 0.24f, 0.56f, "O navio afundado há cento e vinte anos, deitado na lama além do recife.", listOf("leito", "garca")),
        LocationDef("garca", "Garça Branca", 0.1f, 0.67f, "Navio branco do Consórcio, ancorado na água funda além do recife.", listOf("estrela")),
        LocationDef("estrada", "Estrada das Falésias", 0.63f, 0.625f, "Caminho entre a vila e a praia sul.", listOf("vila", "gruta_conchas")),
        LocationDef("gruta_conchas", "Gruta das Conchas", 0.37f, 0.79f, "Lar dos Filhos do Recife.", listOf("estrada")),
    )

    val milestones = listOf(
        MilestoneDef("antes_fim_luz", "No ano passado, o grupo reacendeu o Farol da Vigília com a Pedra-Aurora. Os barcos voltaram a pescar, mas os mortos da Estrela continuaram presos na bruma."),
        MilestoneDef("antes_fim_passagem", "No ano passado, o grupo devolveu o Coração do Recife ao mar e os afogados partiram em paz. O farol passou a arder com óleo comum."),
        MilestoneDef("antes_fim_vendida", "No ano passado, a Pedra-Aurora foi vendida ao Consórcio e levada para Porto Aurífero. Desde então, a bruma avança sobre a vila."),
        MilestoneDef("antes_fim_pacto", "No ano passado, o grupo selou o Pacto das Duas Marés: Brisaleira e os Filhos do Recife dividem as chaves do farol."),
        MilestoneDef("antes_fim_bruma", "No ano passado, Lázaro Quina levou a Pedra-Aurora e a bruma tomou metade da vila. O farol ficou apagado."),
        MilestoneDef("chegada", "Um ano depois, o grupo voltou a Brisaleira, chamado por Tomé: o mar tinha recuado para além do recife e o Sino Afogado tocava sozinho."),
        MilestoneDef("ato1", "Fim do Ato I: o grupo conheceu Otília Brandão no rochedo do sino e sabe que a Grande Onda vem na maré grande."),
        MilestoneDef("estrela", "O grupo entrou no casco da Estrela de Ondral."),
        MilestoneDef("carta", "O grupo encontrou a Carta do Sal no cofre de chumbo da Estrela."),
        MilestoneDef("aina", "O grupo libertou Ainá do porão da Garça Branca."),
        MilestoneDef("ato2", "Fim do Ato II: chegou a noite da maré grande."),
        MilestoneDef("mar_de_volta", "O mar voltou a Brisaleira."),
        MilestoneDef("final", "O destino da Carta do Sal e da vila foi decidido."),
    )

    /** Finais do capítulo 1, para quem começa este capítulo sem o save dele (marcas típicas de cada final). */
    val priorEndings = listOf(
        PriorEnding("fim_luz", "A Luz Renovada", "O farol foi reaceso com a Pedra-Aurora. Ilda voltou para casa e Quina foi preso.",
            listOf("ilda_resgatada", "quina_derrotado"), mapOf("vila" to 2, "tome" to 1)),
        PriorEnding("fim_passagem", "A Passagem dos Afogados", "O Coração do Recife voltou ao mar e os mortos partiram. O farol arde com óleo.",
            listOf("ilda_resgatada", "canto_passagem", "verdade_revelada", "quina_recuou"), mapOf("recife" to 2, "vila" to 1, "tome" to 1)),
        PriorEnding("fim_pacto", "O Pacto das Duas Marés", "Vila e Recife dividem o farol. A verdade sobre as Lanternas Falsas foi contada.",
            listOf("ilda_resgatada", "verdade_revelada", "paz_mediada", "rosa_aliada", "quina_recuou", "acordo_anulado"), mapOf("recife" to 3, "vila" to 2, "tome" to 1, "rosa" to 1)),
        PriorEnding("fim_vendida", "A Luz Vendida", "A Pedra-Aurora foi vendida ao Consórcio. A vila recebeu um farol a óleo e a bruma avança.",
            listOf("acordo_consorcio", "vendeu_pedra", "segredo_guardado"), mapOf("consorcio" to 2, "recife" to -1)),
        PriorEnding("fim_bruma", "A Bruma Vence", "Quina levou a Pedra-Aurora e a bruma tomou metade da vila.",
            listOf("pedra_perdida"), mapOf("vila" to -1)),
    )

    /** Prefácio: os trechos com condição dependem de como terminou o capítulo anterior. */
    val prologue = listOf(
        PrologueSection("Um ano depois", """
            Um ano se passou desde a noite da maré grande em que vocês decidiram o destino do Farol da Vigília. Brisaleira, a vila de pescadores no alto das falésias da Costa de Ondral, tentou voltar à vida de sempre.
        """),
        PrologueSection("O que ficou daquela noite", """
            A Pedra-Aurora voltou a brilhar no farol. Os barcos pescam de novo, mas nas noites de bruma ainda se ouvem os afogados cantando.
        """, cond = flag("antes_fim_luz")),
        PrologueSection("O que ficou daquela noite", """
            O Coração do Recife voltou ao mar e os afogados partiram. O farol arde com óleo comum, e a bruma ficou mansa como um cachorro velho.
        """, cond = flag("antes_fim_passagem")),
        PrologueSection("O que ficou daquela noite", """
            Brisaleira e os Filhos do Recife dividem as chaves do farol. Pela primeira vez em cento e vinte anos, as duas gentes se sentam à mesma mesa.
        """, cond = flag("antes_fim_pacto")),
        PrologueSection("O que ficou daquela noite", """
            A Pedra-Aurora foi para Porto Aurífero. O farol a óleo mal atravessa a névoa, e a cada mês menos barcos saem para pescar.
        """, cond = flag("antes_fim_vendida")),
        PrologueSection("O que ficou daquela noite", """
            Lázaro Quina levou a Pedra-Aurora, e a bruma tomou metade da vila. Aos poucos, os moradores voltaram para as casas que sobraram. O farol continua apagado.
        """, cond = flag("antes_fim_bruma")),
        PrologueSection("A carta", """
            Há dois dias, uma carta chegou até vocês, escrita às pressas por Tomé, o neto da faroleira: "Voltem, por favor. O mar foi embora. Recuou para além do recife numa noite só, e os barcos estão deitados na lama. O Sino Afogado, que estava mudo há cem anos, toca sozinho à meia-noite. Os velhos dizem que o mar, quando foge assim, volta de uma vez."
        """),
        PrologueSection("Quem são vocês", """
            Vocês são os viajantes que, no ano passado, atenderam ao pedido de Brisaleira. Quem chegou ao grupo depois já ouviu essa história tantas vezes que sente que estava lá.
        """, party = true),
        PrologueSection("O que está em jogo", """
            Se o mar voltar de uma vez, Brisaleira some. Descubram quem mandou o mar embora, o que ele deixou à mostra no fundo da baía e como trazê-lo de volta devagar. Talvez, desta vez, o passado da vila cobre o que ainda falta pagar.
        """),
    )

    val endings = listOf(
        EndingDef("fim2_carta", "A Carta do Sal", "cena_fim2_carta",
            "O mar volta devagar, como quem volta para casa. Um mês depois, a Carta do Sal é lida em voz alta diante dos magistrados de Porto Aurífero. O rei não assina a carta régia. As salinas da Costa de Ondral voltam ao povo do Recife, e Brisaleira paga em público uma dívida de cento e vinte anos."),
        EndingDef("fim2_mare_mansa", "A Maré Mansa", "cena_fim2_mare_mansa",
            "O mar volta devagar e, ao amanhecer, os barcos de Brisaleira flutuam de novo. A Estrela de Ondral afunda outra vez na lama, agora em paz, com o seu segredo. O Consórcio recolhe os mergulhadores e vai embora da costa, sem pressa e sem castigo."),
        EndingDef("fim2_silencio", "O Preço do Silêncio", "cena_fim2_silencio",
            "O mar volta devagar. A Carta do Sal desaparece num cofre do Consórcio, e um baú de moedas chega a Brisaleira: dívidas quitadas, telhados novos, sal barato por dez anos. O rei assina a carta régia. Na Gruta das Conchas, ninguém canta mais para os forasteiros."),
        EndingDef("fim2_onda", "A Grande Onda", "cena_fim2_onda",
            "O mar volta de uma vez. A onda passa por cima do recife, engole as docas e sobe as ruas de Brisaleira até o largo do templo. Quando a água baixa, a vila está ferida, mas não morta. Os pescadores começam a juntar as tábuas no dia seguinte."),
        EndingDef("fim2_queimada", "A Carta Queimada", "cena_fim2_queimada",
            "A Carta do Sal arde numa lanterna de vidro, e as cinzas caem no mar. Os engenheiros do Consórcio soltam a corrente do sino aos poucos, e o mar volta inchado e furioso, mas não de uma vez. O rei assina a carta régia. Na primavera, o Consórcio compra as docas destruídas por um punhado de moedas."),
    )

    val epilogue = listOf(
        EpilogueFragment(flag("aina_livre"), "Ainá voltou à Gruta das Conchas. Durante um ano inteiro, não cantou. Depois, numa noite de lua, cantou o Retorno sozinha na praia, só para lembrar que sabia."),
        EpilogueFragment(noFlag("aina_livre"), "Ainá nunca voltou para casa. Dizem que canta nos portos do Consórcio, por um salário, canções que não são do Recife."),
        EpilogueFragment(flag("evacuacao"), "Graças à retirada organizada a tempo, nenhum morador de Brisaleira morreu naquela noite."),
        EpilogueFragment(all(flag("evacuacao_parcial"), noFlag("evacuacao"), final("fim2_onda", "fim2_queimada")), "Parte da vila alcançou as falésias a tempo. Quando a água baixou, os que haviam subido voltaram para procurar os vizinhos entre os escombros."),
        EpilogueFragment(all(noFlag("evacuacao"), noFlag("evacuacao_parcial"), final("fim2_onda", "fim2_queimada")), "Sem aviso, muitos moradores dormiam quando a água chegou. O templo enterrou sete pescadores naquela semana."),
        EpilogueFragment(flag("otilia_presa"), "Otília Brandão foi entregue aos magistrados de Porto Aurífero. Desta vez, o Consórcio não pagou a fiança: uma conta que não fecha se abandona."),
        EpilogueFragment(flag("otilia_recuou"), "Otília Brandão zarpou com a Garça Branca antes do amanhecer. Dizem que fez as contas no caminho e não gostou do resultado."),
        EpilogueFragment(all(flag("quina_virou"), any(flag("otilia_presa"), flag("otilia_recuou"))), "Lázaro Quina foi nomeado inspetor, agora no lugar de Otília. Manda a vocês, todo ano, um bilhete educado e nada mais."),
        EpilogueFragment(all(rel("tome", 1), nao(final("fim2_onda", "fim2_queimada"))), "Tomé subiu os 212 degraus do farol naquela madrugada e ficou lá em cima até ver o primeiro barco sair para pescar."),
        EpilogueFragment(all(flag("antes_fim_luz"), nao(final("fim2_onda", "fim2_queimada"))), "A Pedra-Aurora brilhou a noite inteira enquanto o mar voltava, como se também cantasse."),
        EpilogueFragment(flag("estrela_em_paz"), "Os tripulantes da Estrela de Ondral não voltaram a sair da lama. O Capitão da Estrela fez as pazes com a vila que o afundou."),
        EpilogueFragment(all(clue("pagamento"), noFlag("copias_enviadas"), noFlag("vila_sabe"), nao(final("fim2_carta"))), "O livro de contas dos fundadores voltou para a prateleira mais alta do arquivo. Quem sabe ler, sabe onde está."),
        EpilogueFragment(all(flag("copias_enviadas"), nao(final("fim2_carta"))), "As cópias do livro dos fundadores chegaram a Porto Aurífero. Os magistrados abriram um processo que, dizem, vai durar mais do que todos vocês."),
        EpilogueFragment(flag("prova_mergulhadores"), "A ordem de mergulho assinada por Otília chegou aos magistrados junto com as cópias. Os mergulhadores do Consórcio passaram a usar corda de segurança em toda a costa — e a contar, nos portos, quem mandou não atrasar por equipamento."),
        EpilogueFragment(flag("medo_do_casco"), "Durante anos, nenhum pescador de Brisaleira ancorou perto do recife. Os mortos da Estrela viraram o conto que as avós usam para tirar criança da água."),
        EpilogueFragment(flag("ossos_devolvidos"), "Os ossos da tripulação da Estrela foram enterrados na Gruta das Conchas, com os nomes que ainda se sabia. O coro do Recife canta por eles uma vez por ano."),
        EpilogueFragment(flag("recife_rompeu"), "O Recife não esqueceu a troca dos ossos. Ainá voltou para casa, mas nenhum Filho do Recife voltou a sentar à mesa de Brisaleira."),
        EpilogueFragment(flag("oficial_chega"), "O oficial dos magistrados ficou um mês na vila, ouvindo todo mundo. Tomé, que o trouxe pela estrada, virou o rapaz que salvou Brisaleira duas vezes — e nunca mais deixou ninguém chamá-lo de criança."),
        EpilogueFragment(all(flag("tome_estrada"), noFlag("oficial_chega")), "Tomé voltou pela estrada três dias depois da maré grande, com as cópias entregues e os pés em carne viva. Estava seguro longe da onda; a vila sentiu a falta dele no farol."),
        EpilogueFragment(flag("salgadeiras_aliadas"), "As salgadeiras de Brisaleira passaram a comprar sal do Recife, sem livro do Consórcio no meio. O preço do peixe, pela primeira vez em gerações, é dito por quem pesca."),
        EpilogueFragment(flag("carta_perdida_mar"), "A Carta do Sal desceu com o casco quando o mar voltou devagar. A vila se salvou; as salinas continuaram do Consórcio, e todo mundo sabe o preço da escolha."),
        EpilogueFragment(all(item("carta_sal"), final("fim2_onda")), "A Carta do Sal sobreviveu à onda, embrulhada em oleado. Um mês depois, chegou aos magistrados de Porto Aurífero, e o rei não assinou a carta régia."),
    )

    val flagNames = mapOf(
        "aina_livre" to "Ainá livre", "canto_retorno" to "conhecer o Canto do Retorno", "evacuacao" to "retirada da vila",
        "vila_sabe" to "a vila sabe a verdade sobre as salinas", "quina_virou" to "Quina do lado de vocês", "copias_enviadas" to "cópias enviadas a Porto Aurífero",
        "disfarce" to "disfarce de mergulhador", "estrela_em_paz" to "a paz com os mortos da Estrela", "garca_tomada" to "porão da Garça tomado",
        "otilia_presa" to "Otília presa", "otilia_recuou" to "Otília recuou",
        "prova_mergulhadores" to "a prova da negligência de Otília", "corrente_lenta" to "saber soltar a corrente aos poucos",
        "ossos_devolvidos" to "os ossos devolvidos ao Recife", "ossos_moeda" to "os ossos guardados como moeda",
        "tome_estrada" to "Tomé na estrada com as cópias", "oficial_chega" to "o oficial dos magistrados na vila",
        "salgadeiras_aliadas" to "as salgadeiras do lado da vila", "aceitou_otilia" to "o dinheiro de Otília aceito",
        "antes_fim_luz" to "o farol aceso com a Pedra-Aurora", "antes_fim_passagem" to "a passagem dos afogados", "antes_fim_vendida" to "a venda da Pedra-Aurora",
        "antes_fim_pacto" to "o Pacto das Duas Marés", "antes_fim_bruma" to "a bruma ter vencido", "antes_rosa_aliada" to "Rosa Vidal como aliada",
        "antes_recife_inimigo" to "inimizade com o Recife", "antes_ilda_resgatada" to "Ilda resgatada no ano passado",
        "antes_verdade_revelada" to "a verdade revelada no ano passado", "antes_canto_passagem" to "conhecer o Canto da Passagem",
    )

    val actTitles = mapOf(1 to "Ato I — O Mar que Recua", 2 to "Ato II — O Casco da Estrela", 3 to "Ato III — A Grande Onda")
}
