package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

object CoroaAct1 {
    val scenes = listOf(
        Scene(
            "c1_javali", 1, "O Javali Dourado", "pedravau", "cena_javali",
            """
            Lá fora, a chuva bate nas janelas do Javali Dourado, a estalagem de Pedravau. Vocês chegaram de lugares diferentes e dividem uma mesa perto da lareira. Há cheiro de ensopado no ar. Alguns lenhadores jogam dados enquanto um bardo canta fora do tom.

            A porta se abre de repente. Um homem grande, coberto de farinha e lama, entra com um forcado na mão. "Os goblins levaram minha filha, Elinor! Pelo amor da Aurora, alguém me ajude!"

            O bardo para de cantar. Ninguém se levanta. Até os lenhadores olham para a mesa de vocês.
            """.trimIndent(),
            aiBrief = "Início clássico na estalagem Javali Dourado, em noite de chuva. O moleiro Hugo entra desesperado: goblins levaram sua filha Elinor, de 12 anos. A estalajadeira Berta Cerveira está no balcão. Os heróis acabaram de se conhecer.",
            npcs = listOf("hugo", "berta"),
            onEnter = listOf(revela("pedravau"), conhece("hugo"), conhece("berta"), marco("chegada")),
            choices = listOf(
                opcao("aceitar", "Levantar-se e oferecer ajuda ao moleiro", CONVERSAR, "Hugo explica o que aconteceu e aceita qualquer ajuda.",
                    sucesso = out("""
                        Com as mãos cobertas de farinha, Hugo aperta a mão de quem se ofereceu para ajudar. "Os goblins vieram ontem à noite, pelo moinho. Eram muitos, com flechas pretas. Fugiram com a minha filha em direção à floresta." Ele engole o choro. "Tenho quarenta coroas guardadas. São de vocês."
                        Berta, do balcão, completa: "A estrada da floresta passa pelas colinas da Toca Funda, meu bem. É onde os goblins moram. Mas vão pelo moinho primeiro, que é onde ficaram os rastros."
                        """, marca("aceitou"), missao("q_elinor", 0), missao("q_coroa", 0), revela("moinho"), revela("estrada"), relacao("vila", 1), next = "c1_praca"),
                    palavras = listOf("ajudar", "aceitar", "levantar", "moleiro", "sim", "vamos")),
                opcao("berta", "Perguntar a Berta o que está acontecendo no vale", CONVERSAR, "Teste de Persuasão para conseguir os boatos de verdade.",
                    teste = teste(Skill.PERSUASAO, 10, vantagemSe = origem("estalajadeiro"), porque = "Você sabe falar a língua de quem vive atrás de um balcão"),
                    sucesso = out("""
                        Berta se debruça no balcão e baixa a voz. "O velho barão morreu de repente, há um mês. Logo depois, o Monte Fendido começou a soltar fumaça, e os goblins desceram das colinas. E tem gente jurando que viu mortos andando perto do cemitério velho." Ela se benze. "Os velhos dizem que a montanha guarda um dragão, e que a coroa do barão mantém o dragão adormecido."
                        """, pista("tremores"), xp(10)),
                    falha = out("'Goblins, lobos, fumaça na montanha, o de sempre, meu bem', diz Berta, ocupada com os pedidos. 'E o barão morreu. Mas isso todo mundo sabe.'", pista("tremores")),
                    palavras = listOf("berta", "boatos", "vale", "notícias", "estalajadeira")),
                opcao("briga", "Encarar os lenhadores que riem do desespero do moleiro", LUTAR, "Uma briga de taverna, sem intenção de matar.",
                    combate = "e_briga_javali", sucesso = out("Você bate a caneca na mesa dos lenhadores. 'Acham graça, é?'"),
                    palavras = listOf("briga", "lenhadores", "socar", "lutar", "riem")),
                opcao("bardo", "Pedir ao bardo uma canção sobre a Coroa de Brasa", INVESTIGAR, "Teste de História para separar a lenda dos exageros.",
                    teste = teste(Skill.HISTORIA, 12, vantagemSe = any(origem("aprendiz"), origem("acolito")), porque = "Você já leu essa história nos livros"),
                    sucesso = out("""
                        O bardo canta, desafinado, sobre o Rei-Ferreiro que forjou uma coroa com fogo de dragão. Você reconhece a versão antiga da lenda: a coroa não foi forjada com fogo de dragão, mas com uma brasa arrancada do peito do dragão, enquanto ele dormia. Um detalhe que os bardos sempre esquecem.
                        """, marca("lenda_brasa"), xp(10)),
                    falha = out("O bardo canta doze estrofes sobre um rei, uma coroa e uma donzela que ninguém lembra quem era. Você só aprende que ele não sabe rimar."),
                    palavras = listOf("bardo", "canção", "lenda", "coroa", "história")),
                ir("sair", "Sair para a praça", "c1_praca", requer = any(used("c1_javali", "aceitar"), visited("c1_praca")), palavras = listOf("sair", "praça", "rua")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Ações criativas na estalagem podem render boatos sobre o vale."),
        ),
        Scene(
            "c1_praca", 1, "A praça de Pedravau", "pedravau", "cena_pedravau",
            """
            A chuva diminuiu, mas a praça de Pedravau está cheia de lama. Perto do poço de pedra, Bento, o homem que governa a vila, se apoia na bengala e olha para o norte. Uma coluna fina de fumaça vermelha sobe do Monte Fendido.

            À beira do riacho, ainda sai fumaça dos sacos queimados no moinho. A leste, a estrada entra na floresta de carvalhos.
            """.trimIndent(),
            variants = listOf(
                flag("elinor_resgatada") to "Hugo não sai do lado da filha, que dorme no colo dele perto do poço.",
                clue("rastros_goblin") to "Vocês já sabem: os rastros dos goblins levam às colinas da Toca Funda.",
            ),
            aiBrief = "Praça enlameada da aldeia, ao anoitecer, depois da chuva. O regedor Bento está junto ao poço. Daqui se vai ao moinho do Hugo, à estrada da floresta (rumo à Toca Funda dos goblins) ou de volta à estalagem.",
            npcs = listOf("bento"),
            onEnter = listOf(conhece("bento"), revela("moinho"), revela("estrada")),
            choices = listOf(
                ir("ir_moinho", "Ir ao moinho do Hugo", "c1_moinho", dica = "Onde os goblins atacaram.", palavras = listOf("moinho", "hugo", "rastros")),
                ir("ir_estrada", "Seguir pela estrada da floresta", "c1_estrada", dica = "Rumo às colinas da Toca Funda.", palavras = listOf("estrada", "floresta", "colinas", "toca", "goblins")),
                ir("ir_javali", "Voltar ao Javali Dourado", "c1_javali", palavras = listOf("estalagem", "javali", "taverna", "berta")),
                opcao("bento", "Conversar com o velho Bento", CONVERSAR, "O regedor serviu no castelo. Teste de Perspicácia para ganhar a confiança dele.",
                    teste = teste(Skill.PERSPICACIA, 11, vantagemSe = origem("escudeiro"), porque = "Você também serviu a um senhor"),
                    sucesso = out("""
                        Bento estuda vocês por um bom tempo e por fim fala: "Quando eu era guarda do castelo, todo inverno o barão descia à cripta com a Coroa de Brasa e dizia umas palavras antigas. A montanha ficava quieta o ano todo. Este inverno, o barão morreu antes de descer." Ele aponta a fumaça com a bengala. "E olhem lá."
                        Antes de vocês saírem, ele acrescenta: "Os goblins nunca foram problema. Viviam nas minas da montanha. Alguma coisa expulsou eles de lá."
                        """, pista("tremores"), relacao("vila", 1), xp(15)),
                    falha = out("'Forasteiros', resmunga Bento. 'Tragam a menina de volta e aí a gente conversa.'"),
                    palavras = listOf("bento", "regedor", "velho", "conversar")),
                opcao("descanso_curto", "Descansar uma hora perto da lareira do Javali", DESCANSAR, "Descanso curto: recupera PV e habilidades de descanso curto. Só uma vez.",
                    sucesso = out("Berta serve ensopado quente e não cobra nada. Lá fora, a chuva para de vez.", descanso(false))),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c1_moinho", 1, "O moinho saqueado", "moinho", "cena_moinho",
            """
            A roda do moinho de Hugo ainda gira devagar. Alguém arrombou a porta. Há flechas de penas negras cravadas na madeira, sacos de farinha rasgados no chão e marcas de fogo na parede.

            Na lama do quintal, pequenas pegadas de pés descalços se misturam às marcas das botas de Hugo.
            """.trimIndent(),
            aiBrief = "Moinho saqueado pelos goblins: farinha espalhada, porta arrombada, flechas de penas negras cravadas na porta e pegadas pequenas na lama.",
            onEnter = listOf(revela("moinho")),
            choices = listOf(
                opcao("flechas", "Examinar as flechas de penas negras", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 11),
                    sucesso = out("São flechas de goblin, toscas, com ponta de osso. Mas o osso é estranho: amarelado, velho, e tem um cheiro de terra úmida e de cripta. Esses goblins andaram mexendo com coisa morta.", ganha("flecha_negra"), pista("flechas_negras"), xp(10)),
                    falha = out("Flechas de goblin. Tortas, mal feitas, com ponta de osso. Você arranca uma para mostrar a alguém que entenda mais.", ganha("flecha_negra"), pista("flechas_negras")),
                    palavras = listOf("flechas", "examinar", "penas", "porta")),
                opcao("rastrear", "Seguir as pegadas na lama", INVESTIGAR, "Teste de Sobrevivência.",
                    teste = teste(Skill.SOBREVIVENCIA, 12, vantagemSe = any(origem("cacador"), classe("arqueiro")), porque = "Você rastreia caça desde criança"),
                    sucesso = out("Umas vinte criaturas pequenas, carregando sacos pesados... e uma pessoa sendo arrastada, que tentou fincar os calcanhares no chão: Elinor. Os rastros seguem pela estrada da floresta, rumo às colinas da Toca Funda.", pista("rastros_goblin"), revela("toca_funda"), xp(15)),
                    falha = out("A chuva estragou quase tudo. Você só tem certeza de que os rastros saem pela estrada da floresta.", revela("toca_funda")),
                    palavras = listOf("pegadas", "rastros", "seguir", "rastrear", "lama")),
                opcao("consolar", "Ajudar Hugo a arrumar o moinho e ouvir o que ele viu", CONVERSAR, "Teste de Medicina: Hugo está ferido e nem percebeu.",
                    teste = teste(Skill.MEDICINA, 10, vantagemSe = classe("clerigo"), porque = "Cuidar dos aflitos é a sua vocação"),
                    sucesso = out("Você limpa um corte feio no braço de Hugo. Mais calmo, ele lembra: 'Os goblins gritavam uma palavra... ossudos! Ossudos! Como se estivessem com mais medo do que eu.' Ele entrega uma poção de cura que guardava para emergências.", ganha("pocao_cura"), relacao("vila", 1), xp(10)),
                    falha = out("Hugo puxa o braço. 'Estou bem! Vão atrás da minha filha!'"),
                    palavras = listOf("hugo", "ajudar", "consolar", "ferido", "curar")),
                ir("voltar", "Voltar à praça", "c1_praca", palavras = listOf("voltar", "praça", "aldeia")),
                ir("estrada", "Seguir os rastros pela estrada da floresta", "c1_estrada", palavras = listOf("estrada", "floresta", "seguir")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c1_estrada", 1, "A estrada da floresta", "estrada", "cena_estrada_floresta",
            """
            Os galhos dos carvalhos se cruzam sobre a estrada estreita e bloqueiam quase toda a luz da lua. Um lobo uiva ao longe. Outro responde, bem mais perto de vocês.
            """.trimIndent(),
            variants = listOf(Cond.Used("c1_estrada", "lobos") to "Pelos cantos da estrada, tufos de pelo cinza lembram o encontro com os lobos."),
            aiBrief = "Estrada estreita e escura na floresta de carvalhos, à noite. Uma matilha de lobos assustados ronda. A estrada leva às colinas da Toca Funda.",
            onEnter = listOf(revela("estrada")),
            choices = listOf(
                opcao("lobos", "Enfrentar os lobos que cercam a estrada", LUTAR, "Combate. Fogo e coragem também podem espantar a matilha.",
                    combate = "e_lobos", sucesso = out("Vocês formam um círculo no meio da estrada, armas em punho."),
                    palavras = listOf("lobos", "lutar", "enfrentar", "matilha")),
                opcao("evitar", "Sair da estrada e contornar a matilha", FURTIVO, "Teste de Sobrevivência. Se falhar, os lobos pegam vocês.",
                    requer = Cond.NotVisited("c1_toca_entrada"),
                    teste = teste(Skill.SOBREVIVENCIA, 12, vantagemSe = any(origem("cacador"), classe("arqueiro")), porque = "Você sabe ficar contra o vento"),
                    sucesso = out("Vocês ficam contra o vento e contornam a matilha por um riacho. Na margem, rastros de goblins sobem para as colinas.", pista("rastros_goblin"), xp(15), next = "c1_toca_entrada"),
                    falha = out("Um galho estala. Os olhos amarelos se viram para vocês.", combate = "e_lobos"),
                    palavras = listOf("contornar", "evitar", "esconder", "silêncio")),
                ir("toca", "Subir às colinas da Toca Funda", "c1_toca_entrada", dica = "A caverna dos goblins.", palavras = listOf("toca", "colinas", "caverna", "goblins", "subir")),
                ir("voltar", "Voltar à aldeia", "c1_praca", palavras = listOf("voltar", "aldeia", "praça")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c1_toca_entrada", 1, "A boca da Toca Funda", "toca_funda", "cena_toca_entrada",
            """
            A entrada da Toca Funda fica entre as rochas da colina. Crânios de cabra e panelas velhas pendem sobre uma placa escrita a carvão. "GOBLIN SÓ. GENTE GRANDE NÃO."

            Dois goblins de guarda cochilam apoiados nas lanças. A fogueira ao lado deles está quase apagada. Da caverna vem um cheiro forte de fumaça e cogumelos.
            """.trimIndent(),
            aiBrief = "Entrada da caverna dos goblins nas colinas, com decoração tosca e uma placa. Sentinelas goblins cochilam. Dá para lutar, se esgueirar, enganar ou anunciar-se.",
            onEnter = listOf(revela("toca_funda")),
            choices = listOf(
                opcao("esgueirar", "Passar pelas sentinelas sem ser visto", FURTIVO, "Teste de Furtividade.",
                    teste = teste(Skill.FURTIVIDADE, 12, vantagemSe = any(classe("ladino"), origem("andarilho")), porque = "Andar sem ser visto é o seu ofício"),
                    sucesso = out("Vocês passam na ponta dos pés entre os dois goblins roncando e descem pelo túnel até o salão.", marca("entrada_furtiva"), xp(15), next = "c1_toca_salao"),
                    falha = out("Alguém chuta uma panela. As sentinelas acordam aos berros!", combate = "e_goblins_entrada"),
                    palavras = listOf("esgueirar", "passar", "furtivo", "escondido", "silêncio")),
                opcao("blefar", "Anunciar-se como 'embaixadores da gente grande'", CONVERSAR, "Teste de Enganação ou de Persuasão (o maior). Goblins adoram pompa.",
                    teste = teste(Skill.ENGANACAO, 12, vantagemSe = classe("feiticeiro"), porque = "Seu carisma brilha como fogo"),
                    sucesso = out("Os goblins arregalam os olhos. 'Embaixadores! Com chapéu e tudo!' Eles escoltam vocês, com muita cerimônia, até o chefe.", relacao("goblins", 1), xp(15), next = "c1_toca_salao"),
                    falha = out("'Embaixador é coisa que se come?', pergunta um goblin. O outro já está gritando por reforços.", combate = "e_goblins_entrada"),
                    palavras = listOf("anunciar", "embaixador", "conversar", "blefar", "enganar")),
                opcao("atacar", "Atacar as sentinelas", LUTAR, "Combate contra os goblins da entrada.",
                    combate = "e_goblins_entrada", sucesso = out("Vocês avançam sobre a fogueira com as armas em punho."),
                    palavras = listOf("atacar", "lutar", "sentinelas", "goblins")),
                ir("voltar", "Voltar para a estrada", "c1_estrada", palavras = listOf("voltar", "estrada")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Os goblins são medrosos e gananciosos: comida e objetos brilhantes os distraem."),
        ),
        Scene(
            "c1_toca_salao", 1, "O salão de Gorgolho", "toca_funda", "cena_toca_salao",
            """
            O túnel termina numa caverna iluminada pelo brilho azul dos cogumelos. Uns trinta goblins se apertam entre sacos de farinha roubados e cestos cheios de galinhas. Parecem assustados.

            Um goblin barrigudo usa uma panela como capacete. Sentado num trono de barris, ele bate a clava na madeira. Atrás do trono há uma jaula.
            """.trimIndent(),
            variants = listOf(
                noFlag("elinor_resgatada") to "Uma menina de tranças ruivas segura as grades da jaula. É Elinor, a filha de Hugo.",
                flag("elinor_resgatada") to "A jaula está aberta. Elinor segura a mão de vocês e não larga de jeito nenhum.",
                flag("entrada_furtiva") to "Ninguém viu vocês chegarem. Os goblins estão de costas, discutindo sobre galinhas.",
            ),
            aiBrief = "Salão da caverna goblin, iluminado por cogumelos azuis. Gorgolho, chefe fanfarrão de panela na cabeça, num trono de barris. A jaula fica atrás dele. Siga a descrição atual para saber se Elinor ainda está presa. Os goblins estão com medo dos 'ossudos' (mortos-vivos) que os expulsaram das minas.",
            npcs = listOf("gorgolho"),
            onEnter = listOf(conhece("gorgolho")),
            choices = listOf(
                opcao("ouvir", "Exigir explicações de Gorgolho", CONVERSAR, "Gorgolho adora falar de si mesmo.",
                    requer = noFlag("elinor_resgatada"),
                    sucesso = out("""
                        "Gorgolho é o maior chefe goblin de todos os tempos!", ele anuncia. "Mas... ossudos. Mortos que andam. Vieram das profundezas com um homem de manto preto e expulsaram o clã das minas." Ele aponta a jaula. "Ninguém escuta goblin. Gorgolho pegou a menina para a gente grande escutar. Lutem com os ossudos, e a menina volta."
                        """, pista("ossudos")),
                    palavras = listOf("explicar", "conversar", "gorgolho", "por quê", "exigir")),
                opcao("negociar", "Prometer ajuda contra os ossudos em troca de Elinor", CONVERSAR, "Teste de Persuasão. Uma promessa feita a goblins ainda é uma promessa.",
                    requer = all(clue("ossudos"), noFlag("elinor_resgatada")),
                    teste = teste(Skill.PERSUASAO, 12, vantagemSe = any(rel("goblins", 1), origem("estalajadeiro")), porque = "Os goblins já simpatizam com vocês"),
                    sucesso = out("""
                        Gorgolho cospe na mão e a estende para vocês. "Trato feito, gente grande!" Os goblins abrem a jaula, e Elinor corre para vocês. Gorgolho entrega também um amuleto de osso entalhado, um crânio pequeno com olhos de vidro verde: "Tirado de um ossudo. Fede a cripta. E esquenta quando eles chegam perto."
                        """, marca("elinor_resgatada"), marca("pacto_goblin"), relacao("goblins", 2), ganha("amuleto_osso"), missao("q_elinor", 1), marco("elinor"), xp(40)),
                    falha = out("Gorgolho cruza os braços. 'Gente grande mente. Gorgolho quer prova! Gorgolho quer... luta!'", combate = "e_gorgolho"),
                    palavras = listOf("prometer", "trato", "ajuda", "negociar", "acordo")),
                opcao("libertar", "Abrir a jaula de Elinor às escondidas", FURTIVO, "Teste de Ladinagem. Se falhar, a luta começa.",
                    requer = noFlag("elinor_resgatada"),
                    teste = teste(Skill.LADINAGEM, 13, vantagemSe = flag("entrada_furtiva"), porque = "Ninguém sabe que vocês estão aqui"),
                    sucesso = out("O cadeado é um nó de corda e um prego torto. Você o abre em segundos, e Elinor sai na ponta dos pés. No caminho, você ainda pega um amuleto de osso pendurado no trono como troféu.", marca("elinor_resgatada"), ganha("amuleto_osso"), missao("q_elinor", 1), marco("elinor"), xp(30)),
                    falha = out("A jaula range alto. Trinta cabeças verdes se viram para você. 'LADRÃO!'", combate = "e_gorgolho"),
                    palavras = listOf("jaula", "abrir", "libertar", "soltar", "escondido")),
                opcao("lutar", "Atacar Gorgolho e libertar Elinor à força", LUTAR, "Combate contra o chefe goblin e seus guarda-costas.",
                    requer = noFlag("elinor_resgatada"),
                    combate = "e_gorgolho", sucesso = out("Vocês avançam para o trono de barris."),
                    palavras = listOf("atacar", "lutar", "gorgolho", "força")),
                opcao("voltar_aldeia", "Levar Elinor de volta a Pedravau", MOVER, "Encerra a aventura na Toca Funda.",
                    requer = flag("elinor_resgatada"),
                    sucesso = out("Vocês descem as colinas com Elinor nas costas, sob o céu da noite. Mas, quando avistam Pedravau, os sinos da aldeia estão tocando sem parar.", marco("elinor"), missao("q_elinor", 1, QuestStatus.CONCLUIDA), next = "c1_noite"),
                    umaVez = false, palavras = listOf("voltar", "aldeia", "levar", "casa")),
                opcao("desistir", "Sair da caverna e voltar à aldeia sem a menina", MOVER, "Elinor fica com os goblins por enquanto.",
                    requer = noFlag("elinor_resgatada"),
                    sucesso = out("Vocês deixam a Toca Funda de mãos vazias. Mas, quando avistam Pedravau, os sinos da aldeia estão tocando sem parar.", marca("elinor_presa"), next = "c1_noite"),
                    umaVez = false, palavras = listOf("desistir", "sair", "ir embora")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Gorgolho pode ser bajulado, enganado ou assustado; os goblins trocam qualquer coisa por comida."),
        ),
        Scene(
            "c1_noite", 1, "Os mortos marcham", "pedravau", "cena_vila_noite",
            """
            Os sinos de Pedravau tocam sem parar. Na praça, os moradores se reúnem à luz das tochas, com forcados e machados nas mãos.

            Da estrada do cemitério vem um barulho de ossos batendo uns nos outros. Uma fila de esqueletos em armaduras enferrujadas marcha em direção ao poço. Chamas verdes ardem onde deveriam estar os olhos.
            """.trimIndent(),
            variants = listOf(
                item("amuleto_osso") to "O amuleto de osso esquenta tanto que queima através da roupa.",
                flag("elinor_resgatada") to "Hugo puxa Elinor para dentro do Javali, e Berta tranca a porta atrás deles.",
            ),
            aiBrief = "Ataque noturno de esqueletos à aldeia de Pedravau. Os aldeões estão apavorados na praça. Os mortos-vivos vêm do norte, do cemitério velho perto do Monte Fendido.",
            npcs = listOf("bento", "berta"),
            choices = listOf(
                opcao("defender", "Defender a praça contra os mortos", LUTAR, "Combate. Uma prece, uma runa ou um grito de comando podem quebrar o feitiço.",
                    combate = "e_ossudos_vila", sucesso = out("Vocês se colocam entre os mortos e os aldeões."),
                    palavras = listOf("defender", "lutar", "esqueletos", "mortos", "praça")),
                opcao("barricada", "Organizar os aldeões numa barricada de carroças", DECIDIR, "Teste de Persuasão ou de Intimidação. Se der certo, os mortos chegam enfraquecidos.",
                    teste = teste(Skill.PERSUASAO, 12, vantagemSe = any(origem("escudeiro"), classe("guerreiro")), porque = "Você sabe dar ordens em batalha"),
                    sucesso = out("'Carroças no meio da rua! Forcados para a frente!' Os aldeões obedecem, e a barricada segura os mortos tempo suficiente para vocês escolherem onde lutar.", relacao("vila", 1), xp(15), combate = "e_ossudos_vila"),
                    falha = out("Ninguém escuta no meio do pânico. Os mortos chegam à praça.", combate = "e_ossudos_vila"),
                    palavras = listOf("barricada", "aldeões", "organizar", "carroças")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c1_convocacao", 1, "O corvo de Corvalto", "pedravau", "cena_pedravau",
            """
            Quando a luta termina, cavaleiros entram na praça. Sobre as armaduras, usam capas negras com um corvo prateado. Uma mulher grisalha, de armadura amassada e machado nas costas, desce do cavalo e examina os ossos no chão.

            "Sou a capitã Brunilda Ferraz, da guarda de Corvalto." Ela entrega a vocês um pergaminho selado com cera preta. "Dona Isolda, a herdeira do castelo, quer falar com quem enfrentou os mortos e sobreviveu. Parece que encontrei as pessoas certas."
            """.trimIndent(),
            variants = listOf(
                flag("elinor_resgatada") to "Hugo abraça vocês um por um, deixando todos brancos de farinha, e enfia na mão de vocês uma bolsinha de moedas.",
                flag("elinor_presa") to "Hugo, sentado na beira do poço, não diz nada. A filha dele ainda está com os goblins.",
            ),
            aiBrief = "Depois do ataque dos mortos, a capitã Brunilda Ferraz chega com cavaleiros do castelo de Corvalto e entrega uma convocação de Dona Isolda, a herdeira. Fim do Ato I.",
            npcs = listOf("brunilda"),
            onEnter = listOf(conhece("brunilda"), revela("castelo")),
            choices = listOf(
                opcao("perguntar", "Perguntar à capitã o que está acontecendo no castelo", CONVERSAR, "Teste de Perspicácia.",
                    teste = teste(Skill.PERSPICACIA, 12),
                    sucesso = out("""
                        Brunilda hesita, depois fala baixo: "O barão morreu à mesa, depois de um cálice de vinho. Disseram que foi o coração. E desde então o mordomo, Dom Rodrigo, manda e desmanda no castelo." Ela cospe de lado. "Não confio em homem que gira o anel quando mente."
                        """, marca("desconfia_rodrigo"), relacao("castelo", 1), xp(15)),
                    falha = out("'Perguntem à Dona Isolda. Eu só levo recados e corto cabeças.'"),
                    palavras = listOf("capitã", "castelo", "perguntar", "brunilda")),
                opcao("partir", "Descansar e partir para o castelo ao amanhecer (fim do Ato I)", DECIDIR, "Descanso longo. Começa o Ato II.",
                    sucesso = out("""
                        Vocês dormem no Javali Dourado, em camas de verdade pela primeira vez em dias. Ao amanhecer, Berta embrulha pão e queijo para a viagem, e a estrada sobe para o rochedo onde o Castelo de Corvalto espera, cinzento contra o céu, com a fumaça do Monte Fendido ao fundo.
                        """, se(flag("elinor_resgatada"), ouro(40)), marca("convocados"), marco("ato1"), xp(60), descanso(true),
                        missao("q_coroa", 0), next = "c2_encruzilhada"),
                    palavras = listOf("partir", "descansar", "castelo", "amanhecer", "dormir")),
            ),
        ),
    )
}
