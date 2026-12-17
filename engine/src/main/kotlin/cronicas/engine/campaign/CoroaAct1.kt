package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

object CoroaAct1 {
    val scenes = listOf(
        Scene(
            "c1_javali", 1, "O Javali Dourado", "pedravau", "cena_javali",
            """
            "Levaram minha filha! Alguém me ajude!"

            O bardo para de cantar. Um homem coberto de farinha está à porta, encharcado de chuva. Berta, a dona da taverna, corre até ele. "Hugo, onde está a Elinor?"

            Hugo trabalha no moinho da vila. Ele aponta para a floresta. "Os goblins levaram a menina pra lá." Dois lenhadores riem no fundo da sala. Hugo olha para a mesa de vocês e espera uma resposta.
            """.trimIndent(),
            revisit = "Vocês voltam ao Javali Dourado. O bardo voltou a tocar, baixinho, e Berta enxuga canecas atrás do balcão.",
            aiBrief = "Início clássico na estalagem Javali Dourado, em noite de chuva. O moleiro Hugo entra desesperado: goblins levaram sua filha Elinor, de 12 anos. A estalajadeira Berta Cerveira está no balcão. Os heróis acabaram de se conhecer.",
            npcs = listOf("hugo", "berta"),
            onEnter = listOf(revela("pedravau"), conhece("hugo"), conhece("berta"), marco("chegada")),
            choices = listOf(
                opcaoCompra("comprar_pocao_cura", "Comprar poção de cura (25 coroas)", "Berta vende. O grupo pode carregar até 3.", "Berta entrega poção de cura e guarda as moedas sem cerimônia.", "pocao_cura", 25, 3, palavras = listOf("comprar", "cura", "loja")),
                opcaoCompra("comprar_kit_curandeiro", "Comprar kit de curandeiro (10 coroas)", "Berta vende. O grupo pode carregar até 2.", "Berta entrega kit de curandeiro e guarda as moedas sem cerimônia.", "kit_curandeiro", 10, 2, palavras = listOf("comprar", "curandeiro", "loja")),
                opcao("aceitar", "Ajudar Hugo a encontrar Elinor", CONVERSAR, "Hugo explica o que aconteceu e aceita qualquer ajuda.",
                    sucesso = out("""
                        Hugo aperta as mãos de vocês, ainda tremendo.
                        """, marca("aceitou"), missao("q_elinor", 0), missao("q_coroa", 0), revela("moinho"), revela("estrada"), relacao("vila", 1), next = "c1_praca",
                        conforme = listOf(
                            not(perguntou("hugo", "elinor")) to "\"Ontem à noite, os goblins atacaram meu moinho e levaram Elinor pela estrada da floresta.\"",
                            not(perguntou("hugo", "recompensa")) to "\"Pago quarenta coroas se trouxerem minha filha de volta.\"",
                            Cond.Always to "Berta aponta pela janela. \"Comecem pelo moinho. Procurem as pegadas na lama. Elas devem levar à Toca Funda, onde os goblins vivem.\"",
                        )),
                    palavras = listOf("ajudar", "aceitar", "levantar", "moleiro", "sim", "vamos")),
                opcao("berta", "Perguntar a Berta o que está acontecendo no vale", CONVERSAR, "Teste de Persuasão para saber o que os moradores andam dizendo.",
                    requer = not(any(perguntou("berta", "boatos"), perguntou("berta", "monte"))),
                    teste = teste(Skill.PERSUASAO, 10, vantagemSe = origem("estalajadeiro"), porque = "Você sabe falar a língua de quem vive atrás de um balcão"),
                    sucesso = out("""
                        Berta baixa a voz. "O barão morreu de repente, faz um mês. Depois disso, o Monte Fendido começou a soltar fumaça. Os goblins desceram das colinas e tem gente que viu mortos andando no cemitério."

                        "Dizem que um dragão dorme debaixo da montanha. É a coroa do barão que mantém o bicho dormindo."
                        """, pista("tremores"), xp(10)),
                    falha = out("\"Goblins, lobos, fumaça na montanha, o de sempre, meu bem\", diz Berta, ocupada com os pedidos. \"E o barão morreu. Mas isso todo mundo sabe.\"", pista("tremores")),
                    palavras = listOf("berta", "boatos", "vale", "notícias", "estalajadeira")),
                opcao("briga", "Confrontar os lenhadores que riram de Hugo", LUTAR, "Uma briga de taverna, sem intenção de matar.",
                    combate = "e_briga_javali", sucesso = out("Você bate a caneca na mesa dos lenhadores. \"Acham graça, é?\""),
                    palavras = listOf("briga", "lenhadores", "socar", "lutar", "riem")),
                opcao("bardo", "Pedir ao bardo uma canção sobre a Coroa de Brasa", INVESTIGAR, "Teste de História para separar a lenda dos exageros.",
                    teste = teste(Skill.HISTORIA, 12, vantagemSe = any(origem("aprendiz"), origem("acolito")), porque = "Você já leu essa história nos livros"),
                    sucesso = out("""
                        Na canção, o Rei-Ferreiro usa fogo de dragão para fazer a coroa. Você se lembra de um detalhe que o bardo deixou de fora. O rei tirou uma brasa do peito do dragão enquanto ele dormia e a colocou na coroa.
                        """, marca("lenda_brasa"), pista("verdade_coroa"), xp(10)),
                    falha = out("O bardo canta doze estrofes sobre um rei, uma coroa e uma donzela que ninguém lembra quem era. Você só aprende que ele não sabe rimar."),
                    palavras = listOf("bardo", "canção", "lenda", "coroa", "história")),
                ir("sair", "Sair para a praça", "c1_praca", requer = any(used("c1_javali", "aceitar"), visited("c1_praca")), palavras = listOf("sair", "praça", "rua")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Ações criativas na estalagem podem render boatos sobre o vale."),
        ),
        Scene(
            "c1_praca", 1, "A praça de Pedravau", "pedravau", "cena_pedravau",
            """
            Na praça de Pedravau, vocês veem o moinho perto do riacho. Ainda sai fumaça de lá. Do outro lado da praça começa a estrada que leva à floresta.

            Bento, o regedor, como é chamado o chefe da aldeia, está junto ao poço. Ele observa uma coluna de fumaça vermelha que sobe do Monte Fendido, ao norte.
            """.trimIndent(),
            revisit = "Vocês voltam à praça de Pedravau. Bento continua junto ao poço, de olho na fumaça do Monte Fendido.",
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
                        Bento olha para vocês de cima a baixo e, pela primeira vez, sorri. "Vocês têm jeito de quem cumpre a palavra."
                        """, pista("tremores"), relacao("vila", 1), xp(15),
                        conforme = listOf(
                            not(perguntou("bento", "coroa")) to "\"Quando eu era guarda, via o barão levar a coroa até os túmulos sob o castelo. Todo inverno ele repetia as mesmas palavras, e a montanha ficava quieta por mais um ano. Desta vez ele morreu antes de fazer o ritual.\"",
                            not(perguntou("bento", "goblins")) to "Bento aponta para a fumaça. \"Os goblins moravam nas minas. Alguma coisa os expulsou de lá.\"",
                            all(perguntou("bento", "coroa"), perguntou("bento", "goblins")) to "\"Se forem ao castelo, digam à capitã Brunilda que o velho Bento mandou. Ela vai ouvir vocês.\"",
                        )),
                    falha = out("Bento responde o básico e mais nada. \"Forasteiros. Tragam a menina de volta e aí a gente conversa de verdade.\""),
                    palavras = listOf("bento", "regedor", "velho", "conversar")),
                opcao("descanso_curto", "Descansar uma hora perto da lareira do Javali", DESCANSAR, "Descanso curto: recupera PV e habilidades de descanso curto. Só uma vez.",
                    sucesso = out("Berta serve ensopado quente e não cobra nada. Lá fora, a chuva para de vez.", descanso(false))),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c1_moinho", 1, "O moinho saqueado", "moinho", "cena_moinho",
            """
            A porta do moinho de Hugo foi arrombada. Há flechas de penas negras na madeira e farinha espalhada pelo chão.

            No quintal, a lama guardou as marcas das botas de Hugo. Entre elas, vocês veem pequenas pegadas de pés descalços.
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
                    sucesso = out("Você limpa um corte feio no braço de Hugo. Mais calmo, ele lembra: \"Os goblins gritavam uma palavra... ossudos! Ossudos! Como se estivessem com mais medo do que eu.\" Ele entrega uma poção de cura que guardava para emergências.", ganha("pocao_cura"), relacao("vila", 1), xp(10)),
                    falha = out("Hugo puxa o braço. \"Estou bem! Vão atrás da minha filha!\""),
                    palavras = listOf("hugo", "ajudar", "consolar", "ferido", "curar")),
                ir("voltar", "Voltar à praça", "c1_praca", palavras = listOf("voltar", "praça", "aldeia")),
                ir("estrada", "Seguir os rastros pela estrada da floresta", "c1_estrada", palavras = listOf("estrada", "floresta", "seguir")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c1_estrada", 1, "A estrada da floresta", "estrada", "cena_estrada_floresta",
            """
            A estrada para a Toca Funda passa por uma mata fechada. A luz da lua mal chega ao chão.

            Há marcas de patas na terra molhada.
            """.trimIndent(),
            variants = listOf(not(Cond.Used("c1_estrada", "lobos")) to "Um lobo uiva ao longe. Outro responde bem perto da estrada.", Cond.Used("c1_estrada", "lobos") to "Pelos cantos da estrada, tufos de pelo cinza lembram o encontro com os lobos."),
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
            Dois goblins cochilam na entrada da Toca Funda. A fogueira dos guardas está quase apagada.

            Uma placa pendurada entre panelas velhas avisa em letras tortas. "SÓ GOBLIN. GENTE GRANDE NÃO ENTRA."
            """.trimIndent(),
            aiBrief = "Entrada da caverna dos goblins nas colinas, com decoração tosca e uma placa. Sentinelas goblins cochilam. Dá para lutar, se esgueirar, enganar ou anunciar-se.",
            onEnter = listOf(revela("toca_funda")),
            choices = listOf(
                opcao("esgueirar", "Passar pelas sentinelas sem ser visto", FURTIVO, "Teste de Furtividade.",
                    teste = teste(Skill.FURTIVIDADE, 12, vantagemSe = any(classe("ladino"), origem("andarilho")), porque = "Andar sem ser visto é o seu ofício"),
                    sucesso = out("Vocês passam na ponta dos pés entre os dois goblins roncando e descem pelo túnel até o salão.", marca("entrada_furtiva"), xp(15), next = "c1_toca_salao"),
                    falha = out("Alguém chuta uma panela. As sentinelas acordam aos berros!", combate = "e_goblins_entrada"),
                    palavras = listOf("esgueirar", "passar", "furtivo", "escondido", "silêncio")),
                opcao("blefar", "Anunciar-se como \"embaixadores da gente grande\"", CONVERSAR, "Teste de Enganação ou de Persuasão (o maior). Goblins adoram pompa.",
                    teste = teste(Skill.ENGANACAO, 12, vantagemSe = classe("feiticeiro"), porque = "Seu carisma brilha como fogo"),
                    sucesso = out("Os goblins arregalam os olhos. \"Embaixadores! Com chapéu e tudo!\" Eles escoltam vocês, com muita cerimônia, até o chefe.", relacao("goblins", 1), xp(15), next = "c1_toca_salao"),
                    falha = out("\"Embaixador é coisa que se come?\", pergunta um goblin. O outro já está gritando por reforços.", combate = "e_goblins_entrada"),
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
            No fim do túnel, vocês encontram cerca de trinta goblins. Eles se apertam entre sacos de farinha e cestos de galinhas. A luz azul dos cogumelos revela uma jaula atrás de uma pilha de barris.

            Gorgolho, o chefe dos goblins, está sentado nos barris com uma panela na cabeça. Ele bate na madeira com um porrete para pedir silêncio.
            """.trimIndent(),
            variants = listOf(
                noFlag("elinor_resgatada") to "Uma menina de tranças ruivas segura as grades da jaula. É Elinor, a filha de Hugo.",
                flag("elinor_resgatada") to "A jaula está aberta. Elinor segura a mão de vocês e não larga de jeito nenhum.",
                flag("entrada_furtiva") to "Ninguém viu vocês chegarem. Os goblins estão de costas, discutindo sobre galinhas.",
            ),
            aiBrief = "Salão da caverna goblin, iluminado por cogumelos azuis. Gorgolho, chefe fanfarrão de panela na cabeça, num trono de barris. A jaula fica atrás dele. Siga a descrição atual para saber se Elinor ainda está presa. Os goblins estão com medo dos \"ossudos\" (mortos-vivos) que os expulsaram das minas.",
            npcs = listOf("gorgolho"),
            onEnter = listOf(conhece("gorgolho")),
            choices = listOf(
                opcao("ouvir", "Perguntar por que Gorgolho levou Elinor", CONVERSAR, "Gorgolho adora falar de si mesmo.",
                    requer = all(noFlag("elinor_resgatada"), not(perguntou("gorgolho", "elinor"))),
                    sucesso = out("""
                        O chefe aponta para a jaula. "Gorgolho trouxe a menina pra vocês ouvirem. Um homem de preto veio com um monte de esqueletos e expulsou a gente das minas. Se vocês enfrentarem os esqueletos, eu solto a menina."
                        """, pista("ossudos")),
                    palavras = listOf("explicar", "conversar", "gorgolho", "por quê", "exigir")),
                opcao("negociar", "Prometer ajuda contra os ossudos em troca de Elinor", CONVERSAR, "Teste de Persuasão. Uma promessa feita a goblins ainda é uma promessa.",
                    requer = all(clue("ossudos"), noFlag("elinor_resgatada")),
                    teste = teste(Skill.PERSUASAO, 12, vantagemSe = any(rel("goblins", 1), origem("estalajadeiro")), porque = "Os goblins já simpatizam com vocês"),
                    sucesso = out("""
                        "Trato feito!" Gorgolho manda abrir a jaula. Elinor corre até vocês.

                        O chefe entrega um amuleto de osso. "Tirei de um esqueleto. Quando tem outro por perto, isso aqui esquenta."
                        """, marca("elinor_resgatada"), marca("pacto_goblin"), relacao("goblins", 2), ganha("amuleto_osso"), missao("q_elinor", 1), marco("elinor"), xp(40)),
                    falha = out("Gorgolho cruza os braços. \"Gente grande mente. Gorgolho quer prova! Gorgolho quer... luta!\"", combate = "e_gorgolho"),
                    palavras = listOf("prometer", "trato", "ajuda", "negociar", "acordo")),
                opcao("libertar", "Abrir a jaula de Elinor às escondidas", FURTIVO, "Teste de Ladinagem. Se falhar, a luta começa.",
                    requer = noFlag("elinor_resgatada"),
                    teste = teste(Skill.LADINAGEM, 13, vantagemSe = flag("entrada_furtiva"), porque = "Ninguém sabe que vocês estão aqui"),
                    sucesso = out("O cadeado é um nó de corda e um prego torto. Você o abre em segundos, e Elinor sai na ponta dos pés. No caminho, você ainda pega um amuleto de osso pendurado no trono como troféu.", marca("elinor_resgatada"), ganha("amuleto_osso"), missao("q_elinor", 1), marco("elinor"), xp(30)),
                    falha = out("A jaula range alto. Trinta cabeças verdes se viram para você. \"LADRÃO!\"", combate = "e_gorgolho"),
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
            Os sinos de Pedravau dão o alarme. Esqueletos de armadura marcham do cemitério em direção à praça. A cada passo, vocês ouvem o barulho dos ossos batendo no metal.

            Os moradores se juntam perto do poço com as ferramentas que conseguiram pegar.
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
                    sucesso = out("\"Carroças no meio da rua! Forcados para a frente!\" Os aldeões obedecem, e a barricada segura os mortos tempo suficiente para vocês escolherem onde lutar.", relacao("vila", 1), xp(15), combate = "e_ossudos_vila"),
                    falha = out("Ninguém escuta no meio do pânico. Os mortos chegam à praça.", combate = "e_ossudos_vila"),
                    palavras = listOf("barricada", "aldeões", "organizar", "carroças")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c1_convocacao", 1, "O corvo de Corvalto", "pedravau", "cena_pedravau",
            """
            Uma patrulha chega à praça depois da luta. A capitã desce do cavalo, olha os ossos espalhados pelo chão e entrega uma carta a vocês.

            "Sou Brunilda Ferraz, da guarda de Corvalto. Dona Isolda, a herdeira do castelo, quer saber como vocês enfrentaram os mortos. Vim chamar vocês para uma conversa."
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
                        Brunilda baixa a voz. "O barão morreu logo depois de beber vinho. Disseram que foi o coração. Desde então, Dom Rodrigo, o mordomo, manda no castelo. Reparem no anel dele. Sempre que mente, ele gira o anel."
                        """, marca("desconfia_rodrigo"), relacao("castelo", 1), xp(15)),
                    falha = out("\"Perguntem à Dona Isolda. Eu só levo recados e corto cabeças.\""),
                    palavras = listOf("capitã", "castelo", "perguntar", "brunilda")),
                opcao("partir", "Descansar e partir para o castelo ao amanhecer (fim do Ato I)", DECIDIR, "Descanso longo. Começa o Ato II.",
                    sucesso = out("""
                        Vocês passam a noite no Javali Dourado. Ao amanhecer, Berta entrega pão e queijo para a viagem. Na subida para o castelo, vocês avistam a fumaça vermelha atrás das torres.
                        """, se(flag("elinor_resgatada"), ouro(40)), marca("convocados"), marco("ato1"), xp(60), descanso(true),
                        missao("q_coroa", 0), next = "c2_encruzilhada"),
                    palavras = listOf("partir", "descansar", "castelo", "amanhecer", "dormir")),
            ),
        ),
    )
}
