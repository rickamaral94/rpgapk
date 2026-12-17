package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

object Act1 {
    val scenes = listOf(
        Scene(
            "a1_chegada", 1, "Chegada a Brisaleira", "vila", "cena_brisaleira_chegada",
            """
            A praça está quase vazia. As lamparinas já estão acesas nas janelas, e no porto nenhum barco se prepara para sair.

            Uma mulher de xale verde atravessa a praça ao encontro de vocês. É Benedita, a líder da vila. "Vocês vieram pelo nosso pedido? Graças às marés. Ilda sumiu, e cada noite sem farol é um barco a menos. Vocês podem procurar por ela?"
            """.trimIndent(),
            aiBrief = "Os heróis chegam ao entardecer à praça de Brisaleira. Benedita Coralina pede ajuda: o farol está apagado há três noites, a faroleira Ilda Maresia desapareceu e o barco Gaivota Rubra naufragou ontem. Ela oferece 50 moedas de sal.",
            npcs = listOf("benedita"),
            onEnter = listOf(revela("vila"), conhece("benedita"), marco("chegada")),
            choices = listOf(
                opcao("aceitar", "Aceitar a missão e pedir detalhes", CONVERSAR, "Benedita explica o que sabe e indica por onde começar.",
                    sucesso = out("""
                        "Obrigada. Comecem pelas docas, onde está o único sobrevivente do naufrágio, ou pela casa amarela no alto da vila. É lá que mora Tomé, o neto de Ilda. Na taverna Âncora Torta também podem ter notícias dela."

                        "Perto da meia-noite, a maré baixa e dá para ir a pé até o farol. Pago cinquenta moedas de sal quando a luz voltar."
                        """, marca("aceitou"), missao("q_farol", 0), missao("q_ilda", 0),
                        revela("docas"), revela("casa_ilda"), revela("passadico"), next = "a1_vila"),
                    palavras = listOf("aceitar", "ajudar", "missão", "detalhes", "sim")),
                opcao("observar", "Observar Benedita enquanto ela fala", INVESTIGAR, "Teste de Perspicácia para notar algo que ela não diz.",
                    teste = teste(Skill.PERSPICACIA, 13, oculta = true),
                    sucesso = out("Benedita desvia o olhar sempre que fala do farol. Quando um homem de casaco pardo cruza a praça, ela aperta o xale. Ela sabe mais do que diz.", marca("desconfia_benedita"), xp(10)),
                    falha = out("Benedita parece exausta. Você não consegue saber se ela esconde algo."),
                    palavras = listOf("observar", "perceber", "mentira", "olhar", "desconfiar")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "a1_vila", 1, "A praça de Brisaleira", "vila", "cena_vila",
            """
            Da praça, vocês veem a casa amarela de Ilda no alto da ladeira. A taverna Âncora Torta fica perto dali. Lá embaixo, a névoa começa a cobrir as docas.

            O passadiço é o caminho de pedras que leva ao farol. Por enquanto está debaixo d’água. É preciso esperar a maré baixar para atravessar.
            """.trimIndent(),
            revisit = "Vocês voltam à praça. A névoa já sobe pelas ruas. Daqui dá para ir à taverna, à casa amarela de Ilda, às docas ou ao passadiço do farol.",
            variants = listOf(
                all(visited("a1_taverna"), visited("a1_casa"), visited("a1_docas")) to "Vocês já percorreram a vila inteira. Só falta o farol.",
                Cond.Clue("casacos_pardos") to "De vez em quando, um vulto de casaco pardo cruza a praça em direção ao passadiço.",
            ),
            aiBrief = "Praça central da vila, à noite, com bruma subindo. Daqui o grupo pode ir à taverna, à casa da faroleira, às docas ou ao passadiço que leva ao farol.",
            choices = listOf(
                ir("ir_taverna", "Ir à taverna Âncora Torta", "a1_taverna", dica = "Boatos, bebida e gente desconfiada.", palavras = listOf("taverna", "âncora", "bebida", "boatos")),
                ir("ir_casa", "Subir até a casa da faroleira", "a1_casa", dica = "Tomé, o neto de Ilda, mora lá.", palavras = listOf("casa", "faroleira", "tomé", "neto")),
                ir("ir_docas", "Descer às docas", "a1_docas", dica = "O naufrágio da Gaivota Rubra e um sobrevivente.", palavras = listOf("docas", "cais", "naufrágio", "barco", "nilo")),
                ir("ir_passadico", "Seguir para o passadiço do farol", "a1_passadico", dica = "O caminho para o farol. O Ato I termina depois do farol.", palavras = listOf("farol", "passadiço", "torre")),
                opcao("descanso_curto", "Descansar um pouco perto da lareira da taverna", DESCANSAR, "Descanso curto: recupera PV e habilidades de descanso curto. Só uma vez.",
                    sucesso = out("Vocês esquentam os ossos perto do fogo por uma hora. A bruma continua subindo lá fora.", descanso(false))),
            ),
        ),
        Scene(
            "a1_taverna", 1, "Taverna Âncora Torta", "vila", "cena_taverna",
            """
            Na taverna Âncora Torta, alguns trabalhadores das docas fazem piadas sobre o desaparecimento de Ilda. O barulho das conversas dificulta ouvir o que dizem.

            Joca Ferrugem, o dono da taverna, está atrás do balcão, secando as canecas.
            """.trimIndent(),
            revisit = "Vocês voltam à Âncora Torta. Joca acena do balcão, com um pano no ombro.",
            variants = listOf(
                noFlag("rosa_alerta") to "Num canto escuro, uma mulher de capa cinza bebe sozinha. Está de costas para a parede, de olho na porta.",
                flag("rosa_alerta") to "A mulher de capa cinzenta já não está mais no canto."),
            aiBrief = "Taverna movimentada. Joca Ferrugem (taverneiro fofoqueiro) atrás do balcão; estivadores bêbados zombando da faroleira; só mencione a mulher de capa cinza se ela ainda estiver no canto. Não revele a identidade dela.",
            npcs = listOf("joca", "rosa"),
            onEnter = listOf(conhece("joca")),
            choices = listOf(
                opcaoCompra("comprar_pocao_cura", "Comprar poção de cura (25 moedas)", "Joca vende. O grupo pode carregar até 3.", "Joca entrega poção de cura e guarda as moedas sem cerimônia.", "pocao_cura", 25, 3, palavras = listOf("comprar", "cura", "loja")),
                opcaoCompra("comprar_kit_curandeiro", "Comprar kit de curandeiro (10 moedas)", "Joca vende. O grupo pode carregar até 2.", "Joca entrega kit de curandeiro e guarda as moedas sem cerimônia.", "kit_curandeiro", 10, 2, palavras = listOf("comprar", "curandeiro", "loja")),
                opcao("boatos", "Pagar uma rodada e ouvir os boatos", CONVERSAR, "Teste de Persuasão. Reserve 4 moedas. Se passar, paga só 2.",
                    teste = teste(Skill.PERSUASAO, 10, vantagemSe = origem("pescador"), porque = "Pescadores locais confiam em você"),
                    sucesso = out("Depois da primeira rodada, os clientes contam o que viram. Seis forasteiros de casaco pardo chegaram há uma semana. Pagam com moedas novas do Consórcio e rondam o passadiço à noite.", ouro(-2), pista("casacos_pardos"), xp(10)),
                    falha = out("Os pescadores bebem a rodada e desconversam. Só Joca, ao recolher o dinheiro, resmunga: \"Pergunte aos casacos pardos que rondam o passadiço...\"", ouro(-4), pista("casacos_pardos")),
                    palavras = listOf("boatos", "rodada", "beber", "perguntar", "fofoca")),
                opcao("observar_rosa", "Observar a mulher de capa cinzenta", INVESTIGAR, "Teste de Perspicácia.",
                    requer = noFlag("rosa_alerta"),
                    teste = teste(Skill.PERSPICACIA, 13, vantagemSe = origem("ex_guarda"), porque = "Você conhece o jeito de um guarda do Consórcio"),
                    sucesso = out("Quando ela ajeita a capa, você vê o brilho de uma insígnia: uma balança sobre ondas — o símbolo do Consórcio do Sal Branco. Ela percebe seu olhar e ergue a caneca num brinde irônico.", pista("insignia_rosa"), conhece("rosa"), xp(10)),
                    falha = out("Ela percebe que está sendo observada, deixa uma moeda na mesa e sai para a bruma.", marca("rosa_alerta")),
                    palavras = listOf("mulher", "capa", "canto", "observar", "estranha")),
                opcao("confrontar_rosa", "Confrontar a mulher sobre a insígnia", CONVERSAR, "Teste de Persuasão. Ela pode virar uma aliada... ou uma inimiga.",
                    requer = all(clue("insignia_rosa"), noFlag("rosa_alerta")),
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = origem("ex_guarda"), porque = "Vocês falam a mesma língua de caserna"),
                    sucesso = out("""
                        "Sou Rosa Vidal, capitã dos Lanternas Pardas. O inspetor Lázaro Quina nos contratou para recuperar uma coisa que, segundo ele, pertence ao Consórcio. Já estou desconfiando desse serviço. Se precisarem de mim, voltem aqui."
                        """, pista("nome_quina"), relacao("rosa", 1), conhece("rosa"), xp(15)),
                    falha = out("\"Cuide da sua vida, forasteiro.\" Ela se levanta devagar, deixando bem à vista a espada curta no cinto, e sai.", relacao("rosa", -1), marca("rosa_alerta")),
                    palavras = listOf("insígnia", "confrontar", "consórcio", "rosa")),
                opcao("briga", "Confrontar os homens que zombam de Ilda", LUTAR, "Uma briga de taverna, sem intenção de matar.",
                    combate = "e_briga", sucesso = out("Você bate na mesa dos estivadores e exige respeito pela faroleira."),
                    palavras = listOf("briga", "estivadores", "socar", "lutar", "zombam")),
                ir("voltar", "Voltar à praça", "a1_vila", palavras = listOf("voltar", "sair", "praça")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Ações criativas podem render informações sobre os forasteiros."),
        ),
        Scene(
            "a1_casa", 1, "A casa da faroleira", "casa_ilda", "cena_casa",
            """
            Tomé, o neto de Ilda, recebe vocês na casa amarela. O garoto está com os olhos vermelhos e segura um molho de chaves junto ao peito.

            A casa está arrumada. Só a mesa de trabalho de Ilda está coberta de papéis e restos de velas.
            """.trimIndent(),
            revisit = "Vocês sobem de novo até a casa amarela. Tomé abre a porta antes que alguém bata.",
            variants = listOf(
                flag("tome_fechado") to "A porta do quarto de Tomé continua fechada. Do outro lado, só se ouve o garoto respirando, tentando não chorar alto.",
            ),
            aiBrief = "Casa simples da faroleira. Tomé, o neto de 14 anos, está sozinho, assustado e desconfiado. A escrivaninha de Ilda está bagunçada, com velas derretidas e papéis.",
            npcs = listOf("tome"),
            onEnter = listOf(revela("casa_ilda"), conhece("tome")),
            choices = listOf(
                opcao("acalmar", "Acalmar Tomé e prometer encontrar a avó dele", CONVERSAR, "Teste de Persuasão.",
                    requer = noFlag("tome_fechado"),
                    teste = teste(Skill.PERSUASAO, 12, vantagemSe = any(origem("pescador"), origem("novico")), porque = "Você cresceu entre pescadores / Você sabe consolar quem sofre"),
                    sucesso = out("""
                        Tomé entrega a chave do farol. "Toda noite a vovó cantava para a pedra. Ela dizia que só a canção abria o coração. Também falava de uma gruta debaixo do farol, a Gruta do Eco." O garoto canta três notas para vocês.
                        """, ganha("chave_farol"), pista("cancao_ilda"), relacao("tome", 1), xp(15)),
                    falha = out("Tomé se encolhe. Entrega a chave do farol sem dizer palavra — \"é pra devolver a luz\" — e se tranca no quarto.", ganha("chave_farol"), marca("tome_fechado")),
                    palavras = listOf("acalmar", "tomé", "prometer", "consolar", "menino")),
                opcao("bater_porta", "Bater na porta do quarto de Tomé", CONVERSAR, "Teste de Persuasão. Ele está assustado, não zangado.",
                    requer = flag("tome_fechado"),
                    teste = teste(Skill.PERSUASAO, 11, vantagemSe = any(origem("pescador"), origem("novico")), porque = "Você cresceu entre pescadores / Você sabe consolar quem sofre"),
                    sucesso = out("A fechadura gira devagar. Tomé aparece com os olhos vermelhos e canta, baixinho, as três notas que a avó cantava para a pedra. \"Só a canção abria o coração dela.\"", marca("tome_fechado", 0), pista("cancao_ilda"), relacao("tome", 1), xp(15)),
                    falha = out("Do outro lado da porta, Tomé funga. \"Vão embora.\" A fechadura não gira."),
                    palavras = listOf("bater", "porta", "quarto", "tomé", "conversar")),
                opcao("vasculhar", "Examinar a escrivaninha de Ilda", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 12, vantagemSe = origem("erudito"), porque = "Você lê letra antiga com facilidade"),
                    sucesso = out("Entre papéis queimados, você encontra uma página rasgada de um diário muito antigo: \"...a Estrela de Ondral, as luzes que mentiram, e o coração que tomamos do mar...\". O resto está ilegível.", ganha("pagina_diario"), pista("estrela_ondral"), xp(15)),
                    falha = out("Só restam cinzas na lareira e contas de velas. Tomé, da porta, olha feio para você mexendo nas coisas da avó.", relacao("tome", -1)),
                    palavras = listOf("escrivaninha", "papéis", "examinar", "procurar", "diário", "mesa")),
                opcao("curar_tome", "Reparar no curativo malfeito na mão de Tomé", INVESTIGAR, "Teste de Medicina.",
                    teste = teste(Skill.MEDICINA, 10),
                    sucesso = out("Você limpa e enfaixa o corte. Tomé conta, baixinho: \"Cortei no vidro da janela, quando vi as lanternas no passadiço. Eram muitas... e gritaram o nome da vovó.\"", relacao("tome", 1), pista("botas_farol"), xp(10)),
                    falha = out("Você aperta demais a atadura e Tomé puxa a mão, emburrado."),
                    palavras = listOf("mão", "curativo", "ferida", "medicina", "tratar")),
                ir("voltar", "Voltar à praça", "a1_vila", palavras = listOf("voltar", "sair", "praça")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "a1_docas", 1, "As docas", "docas", "cena_docas",
            """
            Nas docas, vocês veem os destroços do barco Gaivota Rubra. O casco se partiu ao meio nas pedras. Entre uma onda e outra, vocês ouvem o que parecem ser vozes.

            Nilo das Redes, o único sobrevivente do naufrágio, está sentado num caixote. Com um braço na tipoia, ele olha fixamente para o mar.
            """.trimIndent(),
            revisit = "Vocês voltam às docas. O casco da Gaivota Rubra range contra as pedras, e Nilo continua no caixote, olhando a névoa.",
            aiBrief = "Docas enevoadas, destroços do barco Gaivota Rubra, o marinheiro Nilo (sobrevivente) em choque. Da bruma vêm murmúrios estranhos.",
            npcs = listOf("nilo"),
            onEnter = listOf(revela("docas"), conhece("nilo")),
            choices = listOf(
                opcao("nilo", "Conversar com Nilo sobre o naufrágio", CONVERSAR, "Teste de Perspicácia para entender o que ele realmente viu.",
                    teste = teste(Skill.PERSPICACIA, 10),
                    sucesso = out("\"Não tinha luz no farol\", diz Nilo. \"Aí apareceu uma luz verde na bruma, e vozes chamando a gente pelo nome. O capitão virou o leme pra elas... e as pedras vieram.\" Ele treme. \"Diziam: devolvam o coração.\"", pista("vozes_bruma"), xp(10)),
                    falha = out("Nilo só repete \"as vozes, as vozes\" e começa a chorar. Você não consegue tirar mais nada dele esta noite."),
                    palavras = listOf("nilo", "marinheiro", "sobrevivente", "conversar", "naufrágio")),
                opcao("destrocos", "Revirar os destroços da Gaivota Rubra", INVESTIGAR, "Teste de Investigação. As tábuas estão escorregadias.",
                    teste = teste(Skill.INVESTIGACAO, 13),
                    sucesso = out("Entre cordas e redes, um caixote lacrado chama atenção: o selo é uma balança sobre ondas. Dentro, correntes novas e um manifesto: \"Destino: Porto Aurífero. Carga: pedra luminosa (1). Responsável: Insp. L. Q.\"", ganha("selo_consorcio"), pista("selo_docas"), xp(15)),
                    falha = out("Você escorrega numa tábua coberta de limo e bate as costelas no cais.", dano("1d4")),
                    palavras = listOf("destroços", "revirar", "caixote", "barco", "procurar")),
                opcao("bruma", "Ir até a beira do cais e responder às vozes", ARRISCAR, "Algo está na bruma. Pode virar luta — ou conversa.",
                    combate = "e_afogados_docas", sucesso = out("Você se aproxima da água. As vozes se calam... e formas pálidas começam a subir."),
                    palavras = listOf("vozes", "bruma", "água", "responder", "espíritos")),
                ir("voltar", "Voltar à praça", "a1_vila", palavras = listOf("voltar", "sair", "praça")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "a1_passadico", 1, "O passadiço", "passadico", "cena_passadico",
            """
            Perto da meia-noite, a maré baixa e revela o caminho de pedras até o farol. As pedras estão escorregadias. A névoa mal deixa vocês verem onde pisam.

            Na entrada do farol, luzes de lanternas se movem. Alguém chegou antes de vocês.
            """.trimIndent(),
            aiBrief = "Passadiço de pedras molhadas na maré baixa, à meia-noite, sob bruma densa. Há lanternas de outras pessoas lá na frente, no farol.",
            onEnter = listOf(revela("passadico")),
            choices = listOf(
                opcao("atravessar", "Atravessar lendo a maré, pedra por pedra", ARRISCAR, "Teste de Sobrevivência. Sucesso: chegam sem ser notados.",
                    teste = teste(Skill.SOBREVIVENCIA, 12, vantagemSe = origem("pescador"), porque = "Você conhece essa maré desde criança"),
                    sucesso = out("Vocês saltam de pedra em pedra no ritmo das ondas e chegam à base do farol em silêncio, escondidos pela bruma.", marca("chegou_furtivo"), revela("farol"), xp(10), next = "a1_farol"),
                    falha = out("Uma onda inesperada derruba todos na água gelada. Vocês chegam ao farol encharcados, tossindo e fazendo barulho.", dano("1d4", Alvo.TODOS), revela("farol"), next = "a1_farol"),
                    palavras = listOf("atravessar", "maré", "pedras", "seguir", "farol")),
                ir("voltar", "Voltar à praça", "a1_vila", palavras = listOf("voltar", "praça")),
            ),
        ),
        Scene(
            "a1_farol", 1, "O Farol da Vigília", "farol", "cena_farol",
            """
            A porta do farol está aberta. Lá dentro, homens de casaco pardo reviram os baús. Um deles arranca uma tábua do chão e grita para os outros.

            "Também não está aqui! O que vamos dizer ao Quina?"
            """.trimIndent(),
            variants = listOf(
                flag("chegou_furtivo") to "Eles ainda não perceberam vocês, escondidos na névoa junto à porta.",
                noFlag("chegou_furtivo") to "Encharcados e tossindo, vocês param na porta. Um dos homens ergue a lanterna na direção de vocês: \"Quem vem lá?\"",
            ),
            aiBrief = "Térreo do farol, porta arrombada. Mercenários de casaco pardo procuram algo freneticamente e não encontram. Mencionam um chefe chamado Quina.",
            onEnter = listOf(revela("farol"), marco("farol_visitado"), missao("q_farol", 0)),
            choices = listOf(
                opcao("escutar", "Ficar na bruma e escutar a conversa", FURTIVO, "Teste de Furtividade. Se falhar, a luta começa com eles em cima de vocês.",
                    requer = flag("chegou_furtivo"),
                    teste = teste(Skill.FURTIVIDADE, 12),
                    sucesso = out("""
                        "Ilda está presa no armazém das salinas. Ela não quer cantar, e Quina quer a pedra antes da maré grande."

                        Outro homem responde. "E se o povo da gruta estiver com a pedra? Achei uma flauta deles lá em cima." Os homens saem pelo caminho de pedras.
                        """, pista("nome_quina"), pista("paradeiro_ilda"), xp(25), next = "a1_farol_topo"),
                    falha = out("Uma pedra rola sob seu pé. \"Quem está aí?!\" As lanternas se viram para vocês.", combate = "e_farol"),
                    palavras = listOf("escutar", "ouvir", "esconder", "espiar")),
                opcao("blefar", "Fingir ser enviados do Consórcio", CONVERSAR, "Teste de Enganação.",
                    teste = teste(Skill.ENGANACAO, 14, vantagemSe = any(item("selo_consorcio"), origem("ex_guarda")), porque = "Você tem um selo do Consórcio / Você foi guarda e sabe dar ordens"),
                    sucesso = out("""
                        "O Inspetor Quina mandou checar o serviço", você diz. Os mercenários endireitam a postura. "A pedra não está aqui, senhor. A velha continua no armazém das salinas, sem cantar." Eles juntam as coisas e vão embora.
                        """, pista("nome_quina"), pista("paradeiro_ilda"), xp(25), next = "a1_farol_topo"),
                    falha = out("\"Quina não manda ninguém com essa cara.\" Espadas saem das bainhas.", combate = "e_farol"),
                    palavras = listOf("fingir", "blefar", "mentir", "consórcio", "enviados")),
                opcao("lutar", "Atacar os mercenários", LUTAR, "Combate. Eles são profissionais, mas talvez aceitem negociar.",
                    combate = "e_farol", sucesso = out("Vocês avançam para dentro do farol."),
                    umaVez = false, palavras = listOf("atacar", "lutar", "mercenários", "combate")),
            ),
            improv = Improv(note = "Os mercenários estão nervosos; uma boa ideia pode evitar a luta."),
        ),
        Scene(
            "a1_farol_topo", 1, "A sala da lâmpada", "farol", "cena_farol_topo",
            """
            No alto da escada, vocês encontram a lâmpada do farol. As lentes estão inteiras, mas falta a pedra que produz a luz, a Pedra-Aurora.

            Só o suporte de bronze ficou no lugar.
            """.trimIndent(),
            aiBrief = "Topo do farol: lentes intactas, suporte de bronze vazio onde ficava a pedra luminosa. Sinais de que alguém esteve ali. Bruma pressionando as janelas.",
            onEnter = listOf(missao("q_farol", 1)),
            choices = listOf(
                opcao("examinar", "Examinar a sala com cuidado", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 11),
                    sucesso = out("Marcas de botas sobem e descem a escada: vários homens reviraram a sala depois que a pedra já tinha sumido. Sob o suporte há uma flauta de concha com espirais, típica do povo do Recife. E o suporte não foi forçado: quem tirou a pedra sabia o que estava fazendo.", pista("botas_farol"), pista("concha_farol"), ganha("concha_canto"), xp(15)),
                    falha = out("A bagunça é grande demais para entender o que aconteceu. Só uma coisa chama a atenção: uma flauta de concha caída sob o suporte.", pista("concha_farol"), ganha("concha_canto")),
                    palavras = listOf("examinar", "procurar", "suporte", "berço", "sala", "pistas")),
                opcao("arcanismo", "Estudar o suporte de bronze", INVESTIGAR, "Teste de Arcanismo.",
                    teste = teste(Skill.ARCANISMO, 12, vantagemSe = classe("arcanista"), porque = "Sua formação arcana ajuda"),
                    sucesso = out("O bronze ainda vibra, como um sino depois da última nota. Alguém usou um canto para soltar a pedra do suporte. E o eco aponta para baixo — muito abaixo do farol.", marca("berco_cantado"), xp(15)),
                    falha = out("O bronze está frio e mudo para você."),
                    palavras = listOf("suporte", "berço", "bronze", "magia", "arcanismo", "estudar")),
                opcao("descer", "Descer e voltar à vila ao amanhecer", MOVER, "Encerra a investigação desta noite.",
                    sucesso = out("O céu clareia quando vocês cruzam o passadiço de volta. A maré começa a subir atrás de vocês.", next = "a1_conselho"), umaVez = false,
                    palavras = listOf("descer", "voltar", "vila", "amanhecer")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "a1_conselho", 1, "Conselho ao amanhecer", "vila", "cena_conselho",
            """
            Ao amanhecer, vocês voltam à casa de Benedita para contar o que encontraram no farol. Ela escuta sem interromper, girando uma xícara de café nas mãos.
            """.trimIndent(),
            variants = listOf(
                flag("humilhados") to "Vocês ainda têm as marcas das cordas nos pulsos.",
                clue("nome_quina") to "Quando vocês dizem o nome \"Quina\", a xícara de Benedita para no ar.",
            ),
            aiBrief = "Manhã cinzenta na casa de Benedita. O grupo relata o que descobriu. Benedita fica nervosa com qualquer menção ao Consórcio.",
            npcs = listOf("benedita"),
            choices = listOf(
                opcao("pressionar", "Pressionar Benedita sobre o Consórcio", CONVERSAR, "Teste de Intimidação.",
                    teste = teste(Skill.INTIMIDACAO, 13, vantagemSe = flag("desconfia_benedita"), porque = "Vocês já notaram as contradições dela"),
                    sucesso = out("""
                        Benedita desaba. "A vila deve três anos de impostos ao Consórcio. Quina me ofereceu perdoar tudo... se eu assinasse a venda do farol. Eu assinei. Eu não sabia que iam levar a Ilda!"
                        """, pista("benedita_acordo"), missao("q_verdade", 0), xp(15)),
                    falha = out("\"Como ousam?\" Benedita se levanta, ofendida. \"Façam o trabalho pelo qual estou pagando.\" Mas as mãos dela tremem.", marca("desconfia_benedita")),
                    palavras = listOf("pressionar", "consórcio", "benedita", "verdade", "acordo")),
                opcao("fim_ato1", "Descansar e seguir as pistas (fim do Ato I)", DECIDIR, "Descanso longo. As pistas apontam para as salinas do Consórcio e para a Gruta das Conchas.",
                    sucesso = out("""
                        Benedita adianta metade do pagamento. "Os homens de casaco pardo estão nas salinas do Consórcio, ao sul. Ilda costumava visitar o povo do Recife na Gruta das Conchas, na praia." Vocês descansam até o meio-dia.
                        """, se(flag("aceitou"), ouro(25)), marco("ato1"), xp(60), descanso(true), missao("q_ilda", 1), next = "a2_encruzilhada"),
                    palavras = listOf("descansar", "dormir", "seguir", "continuar")),
            ),
        ),
    )
}
