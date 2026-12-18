package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

object Act2 {
    private val visitasSuficientes = Cond.CountAtLeast(2, listOf(visited("a2_salinas"), visited("a2_gruta"), visited("a2_arquivo"), flag("ilda_resgatada")))

    val scenes = listOf(
        Scene(
            "a2_encruzilhada", 2, "A Estrada das Falésias", "estrada", "cena_encruzilhada",
            """
            Falta pouco mais de um dia para a maré grande. Do alto do penhasco, vocês veem o acampamento do Consórcio nas salinas, ao sul.

            A trilha a oeste desce para a Gruta das Conchas, onde vivem os Filhos do Recife. A estrada de volta à vila leva ao templo. Lá, o Arquivo de Sal guarda os registros antigos de Brisaleira.
            """.trimIndent(),
            revisit = "Vocês voltam à encruzilhada das falésias. Ao sul ficam as salinas; a oeste, a trilha da Gruta das Conchas; atrás, a estrada da vila e do templo.",
            variants = listOf(
                flag("ilda_resgatada") to "Ilda caminha com vocês, apoiada num cajado, resmungando do frio.",
                visitasSuficientes to "O vento muda. Os pescadores dizem que a bruma desta noite será a pior em cem anos.",
            ),
            aiBrief = "Encruzilhada na estrada das falésias. Caminhos: salinas do Consórcio (sul), Gruta das Conchas dos Filhos do Recife (oeste), templo e arquivo na vila. A maré grande chega em pouco mais de um dia.",
            onEnter = listOf(revela("estrada"), revela("salinas"), revela("gruta_conchas"), revela("templo"), missao("q_faccoes", 0)),
            choices = listOf(
                ir("ir_salinas", "Ir às salinas do Consórcio", "a2_salinas", dica = "Lázaro Quina e os mercenários.", palavras = listOf("salinas", "consórcio", "quina", "sul")),
                ir("ir_gruta", "Descer à Gruta das Conchas", "a2_gruta", dica = "Os Filhos do Recife.", palavras = listOf("gruta", "conchas", "recife", "praia")),
                ir("ir_arquivo", "Pesquisar no Arquivo do Templo das Marés", "a2_arquivo", dica = "O passado da vila.", palavras = listOf("arquivo", "templo", "pesquisar", "biblioteca")),
                ir("ir_livros", "Examinar os livros da dívida da vila", "a1_livros", dica = "Investigação: a dívida com o Consórcio foi inflada? Demora uma maré.", palavras = listOf("livros", "dívida", "contas")),
                ir("ir_armazem", "Ir resgatar Ilda no armazém de sal", "a2_armazem", requer = all(clue("paradeiro_ilda"), noFlag("ilda_resgatada")), dica = "Vocês sabem onde ela está.", palavras = listOf("resgatar", "ilda", "armazém")),
                ir("ir_benedita", "Confrontar Benedita", "a2_benedita", requer = all(any(clue("lanternas_falsas"), clue("benedita_acordo")), any(Cond.NotVisited("a2_benedita"), all(clue("lanternas_falsas"), noFlag("verdade_revelada"), noFlag("segredo_guardado")))), dica = "Vocês têm perguntas difíceis para ela.", palavras = listOf("benedita", "alcaide", "confrontar")),
                opcao("descanso_curto", "Fazer um descanso curto à beira da estrada", DESCANSAR, "Recupera PV e habilidades de descanso curto. Só uma vez neste ato.",
                    sucesso = out("Vocês comem pão de algas e cochilam ao abrigo de uma rocha.", descanso(false))),
                opcao("preparar", "Voltar à vila antes do anoitecer", DECIDIR, "Leva à Noite da Bruma. Exige ter investigado pelo menos dois caminhos.",
                    requer = visitasSuficientes, mostrarBloqueada = true,
                    sucesso = out("Vocês voltam a Brisaleira ao entardecer. Mal chegam à praça, os sinos do templo começam a tocar: a névoa está subindo do mar, uma noite antes da maré grande.", mare(), next = "a2_noite_bruma"),
                    palavras = listOf("preparar", "vila", "maré", "noite")),
            ),
        ),
        Scene(
            "a2_salinas", 2, "As salinas do Consórcio", "salinas", "cena_salinas",
            """
            Vocês chegam às salinas do Consórcio. Atrás das pilhas de sal há um armazém de madeira com uma corrente na porta.

            Guardas circulam entre as barracas. Sob um toldo, um homem de casaca cinza e luvas brancas toma chá. É o inspetor Lázaro Quina. Ao ver vocês, ele sorri. "Os famosos investigadores. Por favor, sentem-se."
            """.trimIndent(),
            revisit = "Vocês voltam às salinas. Quina continua sob o toldo, com outra xícara de chá. \"De volta tão cedo? Sentem-se.\"",
            instead = listOf(
                flag("quina_fugiu") to "O acampamento do Consórcio ficou em ruínas depois da luta. Há barracas reviradas, sal pisoteado e guardas feridos encostados nas pilhas. O toldo está vazio: Quina fugiu numa carroça rumo às falésias.",
            ),
            variants = listOf(
                all(flag("quina_alerta"), noFlag("quina_fugiu")) to "Os guardas estão com a mão nas armas: Quina foi avisado sobre vocês.",
                all(flag("ilda_resgatada"), noFlag("quina_fugiu")) to "Quina não comenta a fuga de Ilda, mas agora há o dobro de guardas em volta do toldo.",
                all(flag("rosa_aliada"), noFlag("quina_fugiu")) to "Rosa Vidal pisca para vocês de longe, encostada numa barraca.",
            ),
            aiBrief = "Acampamento do Consórcio nas salinas: tanques, montes de sal, guardas de uniforme branco, um armazém acorrentado. Só inclua os personagens presentes na descrição atual.",
            npcs = listOf("quina", "rosa"),
            onEnter = listOf(revela("salinas"), conhece("quina")),
            choices = listOf(
                opcao("ouvir_quina", "Sentar e ouvir a proposta de Quina", CONVERSAR, "Quina explica o lado do Consórcio.",
                    requer = noFlag("quina_fugiu"),
                    sucesso = out("""
                        Quina mostra um contrato. "Benedita vendeu o farol ao Consórcio para pagar as dívidas da vila. A pedra também é nossa. Vamos usá-la em Porto Aurífero."
                        """, se(noFlag("ilda_resgatada"), pista("paradeiro_ilda")), pista("benedita_acordo"), pista("plano_quina"), pista("nome_quina"), missao("q_faccoes", 0),
                        conforme = listOf(
                            noFlag("ilda_resgatada") to "\"Ilda escondeu a pedra e não quer dizer onde. Por isso está aqui, no nosso armazém. Tragam a pedra para mim e eu solto Ilda ainda hoje. E pago cem moedas de sal a vocês.\"",
                            flag("ilda_resgatada") to "\"Ilda, que vocês tiraram do meu armazém, escondeu a pedra. Tragam a pedra para mim e eu esqueço o incidente. E pago cem moedas de sal a vocês.\"",
                        )),
                    palavras = listOf("ouvir", "proposta", "sentar", "chá", "conversar")),
                opcao("aceitar_acordo", "Aceitar o acordo do Consórcio", DECIDIR, "Aliança com o Consórcio: dinheiro e apoio, mas o Recife vai desconfiar de vocês.",
                    requer = all(used("a2_salinas", "ouvir_quina"), noFlag("quina_fugiu"), noFlag("quina_exposto")),
                    sucesso = out("""
                        Quina sorri e estende a mão enluvada. "Excelente. Metade agora, metade quando a pedra estiver no meu cofre." Ele empurra cinquenta moedas pela mesa.
                        """, marca("acordo_consorcio"), relacao("consorcio", 2), relacao("recife", -1), ouro(50), marco("aliado_consorcio"), missao("q_faccoes", 1),
                        conforme = listOf(noFlag("ilda_resgatada") to "Depois assina uma ordem de soltura para Ilda, com data para depois da maré grande.")),
                    palavras = listOf("aceitar", "acordo", "trabalhar", "consórcio")),
                opcao("confrontar_isca", "Confrontar Quina com a prova da réplica oca", CONVERSAR, "Teste de Persuasão. Com prova de crime, a pose de comprador legítimo cai.",
                    requer = all(clue("isca_do_consorcio"), noFlag("quina_fugiu"), noFlag("quina_exposto")),
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = flag("rosa_desconfia_quina"), porque = "Rosa já desconfia do chefe"),
                    sucesso = out("""
                        Vocês contam, diante dos guardas, o que Bento carregou na Gaivota Rubra. O sorriso de Quina não some — mas as luvas brancas param de se mover. "Uma acusação grave", ele diz, baixo. "E sem testemunhas, imagino."

                        Os guardas se entreolham. Rosa, encostada numa barraca, não esconde o sorriso. A venda "limpa" da pedra acabou: daqui em diante, qualquer entrega será suborno, à vista de todos.
                        """, marca("quina_exposto"), relacao("consorcio", -1), relacao("rosa", 1), xp(30)),
                    falha = out("Quina ouve até o fim, cortês. \"Um estivador assustado e um barco afundado. O Consórcio lamenta a tragédia — e não reconhece a história.\" Os guardas fecham o círculo em volta do toldo.", marca("quina_alerta")),
                    palavras = listOf("confrontar", "réplica", "isca", "prova", "quina")),
                opcao("mostrar_prova_rosa", "Mostrar a Rosa a prova de que ela protegeu Ilda", CONVERSAR, "Sem teste: a prova fala. Ela vira aliada — e alguém guarda rancor.",
                    requer = all(clue("ordem_rosa"), noFlag("rosa_aliada"), noFlag("quina_fugiu")),
                    sucesso = out("""
                        Atrás de uma pilha de sal, Rosa ouve em silêncio. "Eu mandei não encostarem nela. Um dos meus não gostou — e não esqueceu." Ela aperta a mão de vocês. "Contem comigo e com os Lanternas Pardas. E fiquem de olho nas costas."
                        """, marca("rosa_aliada"), marca("rosa_protegeu_ilda"), marca("mercenario_ressentido"), relacao("rosa", 2), se(noFlag("ilda_resgatada"), pista("paradeiro_ilda")), pista("plano_quina"), xp(30)),
                    palavras = listOf("prova", "rosa", "proteger", "ilda")),
                opcao("favor_rosa", "Pagar a dívida de jogo de um Lanterna Parda por Rosa (20 moedas)", DECIDIR, "Quem acusou sem prova precisa de um favor para reabrir a porta.",
                    requer = all(flag("rosa_fechada"), noFlag("rosa_favor"), noFlag("rosa_aliada")),
                    sucesso = out("O Lanterna Parda conta as moedas e rasga a promissória. Rosa fica sabendo antes do anoitecer. \"Não apaga a acusação\", ela manda dizer. \"Mas agora eu escuto.\"", ouro(-20), marca("rosa_favor"), relacao("rosa", 1), xp(10)),
                    palavras = listOf("favor", "dívida", "rosa", "pagar")),
                opcao("convencer_rosa", "Chamar Rosa Vidal para uma conversa particular", CONVERSAR, "Teste de Persuasão. Ela pode mudar de lado.",
                    requer = all(any(rel("rosa", 1), clue("insignia_rosa")), noFlag("rosa_aliada"), any(noFlag("rosa_fechada"), flag("rosa_favor"))),
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = any(rel("rosa", 1), flag("rosa_desconfia_quina")), porque = "Rosa já simpatiza com vocês / Rosa desconfia de Quina desde a fuga do estivador"),
                    sucesso = out("""
                        Rosa chama vocês para trás de uma pilha de sal.
                        """, marca("rosa_aliada"), relacao("rosa", 2), se(noFlag("ilda_resgatada"), pista("paradeiro_ilda")), pista("plano_quina"), xp(30),
                        conforme = listOf(
                            noFlag("ilda_resgatada") to "\"Ilda está no armazém. Tem poucos guardas lá. Quina quer obrigar Ilda a cantar para tirar a pedra do esconderijo. Podem contar comigo e com os Lanternas Pardas.\"",
                            flag("ilda_resgatada") to "\"Vocês tiraram Ilda do armazém, e eu fingi que não vi. Quina ainda quer a pedra e vai atrás dela na maré grande. Podem contar comigo e com os Lanternas Pardas.\"",
                        )),
                    falha = out("Rosa balança a cabeça. \"Contrato é contrato.\" E, pelo olhar que ela troca com Quina, ele agora sabe que vocês tentaram.", relacao("rosa", -1), marca("quina_alerta")),
                    palavras = listOf("rosa", "conversa", "convencer", "mercenária")),
                ir("ir_armazem", "Entrar no armazém", "a2_armazem", requer = all(flag("quina_fugiu"), noFlag("ilda_resgatada")),
                    dica = "Sem Quina, ninguém guarda o portão.", palavras = listOf("armazém", "entrar", "ilda")),
                opcao("infiltrar", "Chegar ao armazém sem que os guardas vejam", FURTIVO, "Teste de Furtividade. Falhar chama os guardas.",
                    requer = all(noFlag("ilda_resgatada"), noFlag("quina_fugiu")),
                    teste = teste(Skill.FURTIVIDADE, 14, vantagemSe = any(origem("contrabandista"), flag("rosa_aliada")), porque = "Você conhece rotas escondidas / Rosa distrai os guardas"),
                    sucesso = out("Agachados entre os montes de sal, vocês contornam as barracas até a porta dos fundos do armazém.", marca("infiltrado"), xp(15), next = "a2_armazem"),
                    falha = out("Um guarda escorrega no sal e grita ao ver vocês: \"Intrusos!\"", combate = "e_salinas_guardas"),
                    palavras = listOf("esgueirar", "infiltrar", "armazém", "escondido", "furtivo")),
                opcao("atacar", "Atacar o acampamento", LUTAR, "Se atacarem, o Consórcio vai perder a confiança em vocês.",
                    requer = noFlag("quina_fugiu"),
                    combate = "e_salinas", sucesso = out("Vocês sacam as armas no meio do acampamento."),
                    palavras = listOf("atacar", "lutar", "invadir", "combate")),
                ir("voltar", "Voltar à encruzilhada", "a2_encruzilhada", palavras = listOf("voltar", "sair", "estrada")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), failureEffects = listOf(marca("quina_alerta"))),
        ),
        Scene(
            "a2_armazem", 2, "O armazém de sal", "salinas", "cena_armazem",
            """
            Dentro do armazém, sacos de sal empilhados até o teto formam um corredor. No fim dele há uma porta reforçada com um cadeado novo.

            Dois guardas jogam dados perto da porta. Estão de costas para vocês.
            """.trimIndent(),
            revisit = "Vocês voltam ao armazém. Os dois guardas estão de pé diante da porta reforçada, agora atentos e de armas na mão.",
            instead = listOf(
                flag("ilda_resgatada") to "O armazém está quieto. A porta do depósito ficou aberta, a cadeira onde Ilda esteve presa está caída e as cordas cortadas continuam no chão. Não há mais nada para vocês aqui.",
                flag("quina_fugiu") to "Lá fora, o acampamento ainda fumega depois da luta. Aqui dentro, entre os sacos de sal, dois guardas assustados se plantam diante de uma porta com cadeado novo. As armas tremem nas mãos deles. Atrás da porta, alguém bate o pé no chão: é Ilda.",
            ),
            aiBrief = "Interior do armazém de sal. Uma porta reforçada com cadeado ao fundo (Ilda está presa lá). Carcereiros jogando dados.",
            onEnter = listOf(missao("q_ilda", 1)),
            choices = listOf(
                opcao("render_assustados", "Mandar os guardas largarem as armas", CONVERSAR, "Teste de Intimidação. Sem Quina, eles não têm por que lutar.",
                    requer = all(flag("quina_fugiu"), noFlag("ilda_resgatada")),
                    teste = teste(Skill.INTIMIDACAO, 10),
                    sucesso = out("As armas caem no chão. Um dos guardas joga a chave do cadeado para vocês, e os dois fogem pela porta dos fundos. Lá dentro, amarrada a uma cadeira, Ilda Maresia ergue o queixo: \"Demoraram.\"",
                        marca("ilda_resgatada"), conhece("ilda"), missao("q_ilda", 2, QuestStatus.CONCLUIDA), pista("local_pedra"), pista("rachadura"), marco("ilda_livre"), xp(40), next = "a2_ilda"),
                    falha = out("O mais nervoso dos dois grita e ataca. O outro vai atrás.", combate = "e_armazem"),
                    palavras = listOf("largar", "armas", "intimidar", "render", "ameaçar")),
                opcao("arrombar", "Abrir o cadeado em silêncio", FURTIVO, "Teste de Ladinagem.",
                    requer = all(noFlag("ilda_resgatada"), noFlag("quina_fugiu")),
                    teste = teste(Skill.LADINAGEM, 13, vantagemSe = item("ferramentas_ladrao"), porque = "Você tem ferramentas de ladrão"),
                    sucesso = out("O cadeado cede com um clique. Lá dentro, amarrada a uma cadeira, Ilda Maresia ergue o queixo: \"Demoraram.\" Vocês saem pelos fundos antes que os carcereiros terminem a partida.",
                        marca("ilda_resgatada"), conhece("ilda"), missao("q_ilda", 2, QuestStatus.CONCLUIDA), pista("local_pedra"), pista("rachadura"), marco("ilda_livre"), xp(50), next = "a2_ilda"),
                    falha = out("O cadeado estala alto demais. Os carcereiros se viram, derrubando os dados.", combate = "e_armazem"),
                    palavras = listOf("cadeado", "abrir", "arrombar", "fechadura")),
                opcao("invadir", "Dominar os carcereiros", LUTAR, "Combate.",
                    requer = noFlag("ilda_resgatada"),
                    combate = "e_armazem", sucesso = out("Vocês saem de trás dos sacos de sal com as armas em punho."), umaVez = false,
                    palavras = listOf("render", "atacar", "lutar", "carcereiros")),
                opcao("troca", "Mandar pedir a Quina a soltura de Ilda, como parte do acordo", CONVERSAR, "Teste de Persuasão. Só para aliados do Consórcio.",
                    requer = all(flag("acordo_consorcio"), noFlag("ilda_resgatada")),
                    teste = teste(Skill.PERSUASAO, 15),
                    sucesso = out("Um guarda corre até o toldo e volta com um bilhete de Quina: \"Um gesto de boa-fé.\" A porta do depósito se abre, e Ilda sai esfregando os pulsos. Antes de ir, cospe nas botas do guarda.", marca("ilda_resgatada"), conhece("ilda"), missao("q_ilda", 2, QuestStatus.CONCLUIDA), pista("local_pedra"), pista("rachadura"), marco("ilda_livre"), xp(40), next = "a2_ilda"),
                    falha = out("O guarda volta do toldo com a resposta de Quina, \"Depois da entrega\", e com mais dois homens para vigiar a porta."),
                    palavras = listOf("exigir", "soltura", "acordo", "libertar")),
                ir("voltar", "Sair do armazém", "a2_encruzilhada", palavras = listOf("sair", "voltar")),
            ),
        ),
        Scene(
            "a2_ilda", 2, "A faroleira livre", "estrada", "cena_ilda_livre",
            """
            Quando vocês já estão longe das salinas, Ilda para e toma um gole de água. Depois olha para vocês.

            "Fui eu que apaguei o farol. Também escondi a Pedra-Aurora."
            """.trimIndent(),
            aiBrief = "Ilda Maresia, recém-libertada, explica que ela mesma apagou o farol e escondeu a pedra. Ela pode contar a verdade sobre a pedra e ensinar a canção dos faroleiros.",
            npcs = listOf("ilda"),
            choices = listOf(
                opcao("ouvir_ilda", "Pedir que Ilda conte tudo", CONVERSAR, "Ilda revela o que descobriu.",
                    sucesso = out("""
                        Ilda conta o que leu no diário do primeiro faroleiro. "Há cento e vinte anos, os fundadores da vila usaram lanternas para atrair um navio do Recife para as pedras. O navio se chamava Estrela de Ondral."

                        "Eles roubaram a Pedra-Aurora dos passageiros. Enquanto a pedra ilumina o farol, as almas dos mortos ficam presas na névoa. E a pedra está rachando."

                        "Escondi a pedra na Gruta do Eco, atrás da parede de concha. Fui falar com Saluá, mas os homens de Quina me pegaram no caminho do farol."
                        """, pista("lanternas_falsas"), pista("coracao_recife"), pista("local_pedra"), pista("rachadura"), missao("q_verdade", 0), xp(20)),
                    palavras = listOf("contar", "explicar", "por que", "tudo", "verdade")),
                opcao("aprender_cancao", "Pedir que Ilda ensine a canção dos faroleiros", CONVERSAR, "Ilda ensina a canção que abre a parede de madrepérola.",
                    sucesso = out("\"Três notas para a maré, duas para a lua, uma para quem se foi.\" Ilda canta baixinho até vocês acertarem.", pista("cancao_ilda")),
                    palavras = listOf("canção", "cantar", "ensinar", "música")),
                ir("seguir", "Seguir caminho com Ilda", "a2_encruzilhada", palavras = listOf("seguir", "continuar", "estrada")),
            ),
        ),
        Scene(
            "a2_gruta", 2, "A Gruta das Conchas", "gruta_conchas", "cena_gruta_conchas",
            """
            Vocês chegam à Gruta das Conchas, onde vivem os Filhos do Recife. O vento faz as conchas penduradas nas paredes baterem umas nas outras.

            À luz das fogueiras, famílias remendam redes de pesca. Saluá, uma senhora de tranças brancas, canta baixinho. Ao lado dela, um jovem chamado Taren se levanta com um arpão na mão. "Gente da vila. O que vieram roubar agora?"
            """.trimIndent(),
            revisit = "Vocês voltam à Gruta das Conchas. As famílias erguem os olhos das redes. Saluá continua cantando baixinho, e Taren não larga o arpão.",
            instead = listOf(
                flag("recife_inimigo") to "A Gruta das Conchas está vazia. As fogueiras estão frias, as redes ficaram para trás e as conchas batem sozinhas nas paredes. Os Filhos do Recife foram embora.",
            ),
            variants = listOf(
                all(flag("taren_respeita"), noFlag("recife_inimigo")) to "Taren acena para vocês com o queixo. É quase um cumprimento.",
            ),
            aiBrief = "Gruta marinha coberta de conchas, lar dos Filhos do Recife. Se a gruta estiver vazia, não inclua moradores. A anciã é Saluá e o jovem é Taren.",
            npcs = listOf("salua", "taren"),
            onEnter = listOf(revela("gruta_conchas"), conhece("salua"), conhece("taren")),
            choices = listOf(
                opcaoCompra("comprar_pocao_cura", "Comprar poção de cura (25 moedas)", "Saluá vende. O grupo pode carregar até 3.", "Saluá entrega poção de cura e guarda as moedas sem cerimônia.", "pocao_cura", 25, 3, requer = noFlag("recife_inimigo"), palavras = listOf("comprar", "cura", "loja")),
                opcaoCompra("comprar_kit_curandeiro", "Comprar kit de curandeiro (10 moedas)", "Saluá vende. O grupo pode carregar até 2.", "Saluá entrega kit de curandeiro e guarda as moedas sem cerimônia.", "kit_curandeiro", 10, 2, requer = noFlag("recife_inimigo"), palavras = listOf("comprar", "curandeiro", "loja")),
                opcao("devolver_concha", "Devolver a concha-canto encontrada no farol", CONVERSAR, "Um gesto de boa-fé.",
                    requer = all(item("concha_canto"), noFlag("recife_inimigo")),
                    sucesso = out("""
                        Saluá recebe a flauta com as duas mãos. "Eu a dei à guardiã da luz, como promessa. Ela queria devolver nosso coração." A anciã olha para vocês com outros olhos. "Talvez vocês não sejam como os outros."
                        """, perde("concha_canto"), relacao("recife", 1), pista("coracao_recife"), xp(15)),
                    palavras = listOf("concha", "devolver", "flauta", "presente")),
                opcao("mostrar_pagina", "Falar da Estrela de Ondral", CONVERSAR, "Mostrar que vocês conhecem parte da história.",
                    requer = all(clue("estrela_ondral"), noFlag("recife_inimigo")),
                    sucesso = out("""
                        Saluá para de cantar. "A Estrela de Ondral levava nosso povo para uma nova terra. Seguimos as luzes na costa e batemos nas pedras. Os moradores de Brisaleira roubaram tudo, até a pedra que chamamos de coração."
                        """, relacao("recife", 1), pista("coracao_recife"), xp(15)),
                    palavras = listOf("estrela", "ondral", "navio", "página", "naufrágio")),
                opcao("prova", "Aceitar a Prova da Maré: nadar até o Sino Afogado", ARRISCAR, "Teste de Atletismo. Quem tenta ganha respeito; quem consegue, mais ainda.",
                    requer = noFlag("recife_inimigo"),
                    teste = teste(Skill.ATLETISMO, 13, vantagemSe = origem("pescador"), porque = "Você nada desde que aprendeu a andar"),
                    sucesso = out("Você mergulha na água gelada, atravessa a correnteza e toca o velho sino de bronze cravado no recife. Quando volta, toda a gruta bate os pés no chão em sua honra.", relacao("recife", 2), marca("prova_mare"), xp(30)),
                    falha = out("A correnteza puxa você para o fundo. Taren mergulha e o arrasta de volta, tossindo. \"Pelo menos tentou, gente da vila.\"", dano("1d6"), relacao("recife", 1)),
                    palavras = listOf("prova", "nadar", "sino", "desafio")),
                opcao("persuadir", "Pedir a Saluá que confie em vocês", CONVERSAR, "Teste de Persuasão.",
                    requer = noFlag("recife_inimigo"),
                    teste = teste(Skill.PERSUASAO, 15, vantagemSe = clue("coracao_recife"), porque = "Vocês já entendem o que a pedra significa"),
                    sucesso = out("Saluá ouve, de olhos fechados. Depois toca a testa de cada um com a ponta dos dedos molhados. \"O mar ouviu vocês.\"", relacao("recife", 1), xp(15)),
                    falha = out("\"Palavras\", diz Saluá, sem raiva. \"Gente da vila sempre teve muitas.\""),
                    palavras = listOf("confiar", "persuadir", "convencer", "saluá")),
                opcao("aprender_canto", "Pedir a Saluá que ensine o Canto da Passagem", CONVERSAR, "Só para quem tem a confiança do Recife.",
                    requer = all(rel("recife", 2), noFlag("recife_inimigo")), mostrarBloqueada = true,
                    sucesso = out("""
                        Saluá canta, e a gruta inteira responde em eco. "O Canto da Passagem não abre portas: ele as fecha com carinho. Na maré grande, a pedra precisa ser devolvida e cantada assim — ou se partirá, e a bruma virá com fúria."
                        """, marca("canto_passagem"), pista("rachadura"), marco("aliado_recife"), missao("q_faccoes", 1), xp(30)),
                    palavras = listOf("canto", "passagem", "ensinar", "cantar")),
                ir("ir_nomes", "Perguntar a Saluá pelos nomes dos mortos da Estrela", "a2_nomes", requer = any(rel("recife", 1), clue("coracao_recife")), dica = "Investigação: quem eram os Afogados? Demora uma maré.", palavras = listOf("nomes", "mortos", "afogados", "estrela")),
                opcao("duelo", "Aceitar o desafio de Taren", LUTAR, "Duelo ritual, não letal.",
                    requer = all(noFlag("taren_respeita"), noFlag("recife_inimigo")),
                    combate = "e_duelo_taren", sucesso = out("Taren aponta o arpão: \"Até alguém cair.\""),
                    palavras = listOf("duelo", "desafio", "taren", "lutar")),
                opcao("atacar", "Atacar os Filhos do Recife", LUTAR, "Isso fará do Recife um inimigo.",
                    requer = noFlag("recife_inimigo"),
                    combate = "e_gruta", sucesso = out("Vocês sacam as armas. Saluá grita: \"Não!\""),
                    palavras = listOf("atacar", "matar", "invadir")),
                ir("voltar", "Voltar à encruzilhada", "a2_encruzilhada", palavras = listOf("voltar", "sair")),
            ),
            improv = Improv(successEffects = listOf(relacao("recife", 1)), failureEffects = listOf(relacao("recife", -1)), note = "Gestos de respeito podem melhorar a relação com o Recife; desrespeito piora."),
        ),
        Scene(
            "a2_arquivo", 2, "O Arquivo de Sal", "templo", "cena_arquivo",
            """
            Debaixo do Templo das Marés fica o Arquivo de Sal. As estantes guardam mapas e livros antigos sobre a vila.

            Frei Anselmo aproxima uma vela para enxergar vocês. "Quase ninguém vem aqui. O que vocês querem consultar?"
            """.trimIndent(),
            revisit = "Vocês descem de novo ao Arquivo de Sal. Frei Anselmo ergue a vela ao ouvir os passos na escada.",
            variants = listOf(flag("diario_obtido") to "O esconderijo atrás da tábua solta está vazio: o diário do primeiro faroleiro agora está com vocês."),
            aiBrief = "Arquivo subterrâneo do Templo das Marés, com livros antigos e mapas. Frei Anselmo, monge idoso, gentil e visivelmente culpado por algo.",
            npcs = listOf("anselmo"),
            onEnter = listOf(revela("templo"), conhece("anselmo"), missao("q_verdade", 0)),
            choices = listOf(
                opcao("pesquisar", "Pesquisar as crônicas da fundação da vila", INVESTIGAR, "Teste de Investigação.",
                    requer = noFlag("diario_obtido"),
                    teste = teste(Skill.INVESTIGACAO, 14, vantagemSe = origem("erudito"), porque = "Você conhece este arquivo como a palma da mão"),
                    sucesso = out("""
                        Atrás de uma tábua solta na estante, vocês encontram o diário do primeiro faroleiro, Aurélio Brisa. Ele escreveu sobre o naufrágio.

                        "Acendemos as lanternas para enganar a tripulação. A Estrela de Ondral bateu nas pedras. Roubamos até a pedra que eles chamavam de coração. Hoje ela ilumina o farol."
                        """, ganha("diario_primeiro"), pista("lanternas_falsas"), pista("estrela_ondral"), marca("diario_obtido"), xp(30)),
                    falha = out("Horas de poeira e nada. Frei Anselmo observa vocês o tempo todo, com as mãos tremendo."),
                    palavras = listOf("pesquisar", "crônicas", "livros", "procurar", "fundação")),
                opcao("convencer_anselmo", "Convencer Frei Anselmo a contar o que sabe", CONVERSAR, "Teste de Persuasão.",
                    requer = noFlag("diario_obtido"),
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = clue("estrela_ondral"), porque = "Vocês já sabem o nome do navio"),
                    sucesso = out("""
                        Frei Anselmo tira um diário do esconderijo. "Os fundadores da vila enganaram os marinheiros com luzes falsas e provocaram o naufrágio da Estrela de Ondral. Todos aqui no templo juramos guardar segredo. Não quero mais esconder isso."
                        """, ganha("diario_primeiro"), pista("lanternas_falsas"), pista("estrela_ondral"), marca("diario_obtido"), xp(30)),
                    falha = out("\"Há coisas que é melhor deixar no fundo do mar\", murmura Anselmo, e apaga a vela.", relacao("vila", -1)),
                    palavras = listOf("convencer", "anselmo", "frei", "monge", "contar")),
                opcao("simbolos", "Estudar os símbolos no mapa antigo do farol", INVESTIGAR, "Teste de História.",
                    requer = any(origem("erudito"), classe("arcanista"), classe("vigia")),
                    teste = teste(Skill.HISTORIA, 12),
                    sucesso = out("As runas em volta do desenho do suporte do farol não são de Brisaleira: são do Recife. Dizem: \"coração emprestado, a ser devolvido quando a dívida for paga\".", pista("coracao_recife"), xp(15)),
                    falha = out("As runas são de uma escrita que você não reconhece."),
                    palavras = listOf("runas", "símbolos", "mapa", "estudar")),
                ir("ir_nomes", "Procurar os nomes dos mortos da Estrela nos registros", "a2_nomes", requer = any(clue("estrela_ondral"), clue("lanternas_falsas")), dica = "Investigação: quem eram os Afogados? Demora uma maré.", palavras = listOf("nomes", "mortos", "afogados", "registros")),
                ir("voltar", "Voltar à encruzilhada", "a2_encruzilhada", palavras = listOf("voltar", "sair")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "a2_benedita", 2, "Benedita sob pressão", "vila", "cena_benedita",
            """
            Vocês encontram Benedita sozinha na sala do conselho. Pela janela, ela vê os pescadores reforçando as portas das casas para a maré grande.

            "Pelo jeito, vocês já descobriram o que aconteceu." Ela continua de costas para vocês.
            """.trimIndent(),
            variants = listOf(
                clue("benedita_acordo") to "Sobre a mesa está aberto o contrato com o selo do Consórcio. A assinatura no pé da página é a dela.",
                clue("lanternas_falsas") to "Ela também já sabe o que vocês descobriram sobre as lanternas falsas. Numa vila pequena, segredo corre mais do que maré.",
            ),
            aiBrief = "Benedita, encurralada, sabe que o grupo descobriu segredos (o acordo com o Consórcio e/ou o crime dos fundadores). Lá fora, a vila se prepara para a maré grande.",
            npcs = listOf("benedita"),
            choices = listOf(
                opcao("revelar", "Convocar a vila e revelar a verdade sobre as Lanternas Falsas", DECIDIR, "Teste de Persuasão para que a vila aceite a verdade. Não dá para voltar atrás.",
                    requer = all(clue("lanternas_falsas"), noFlag("segredo_guardado")),
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = item("diario_primeiro"), porque = "Vocês têm o diário como prova"),
                    sucesso = out("No largo do templo, vocês contam a história do naufrágio da Estrela de Ondral. Há gritos, depois choro, depois um silêncio pesado. Um velho pescador tira o chapéu e diz: \"Então devemos isso a eles.\"",
                        marca("verdade_revelada"), seSenao(flag("conselho_dividido"), listOf(relacao("vila", 0)), listOf(relacao("vila", 1))), relacao("recife", 1), marco("verdade"), missao("q_verdade", 1, QuestStatus.CONCLUIDA), xp(40),
                        conforme = listOf(
                            flag("conselho_dividido") to "Mas o conselho dividido não se junta nem para chorar: metade da vila ouve de braços cruzados, pensando no sal que o Consórcio comprava.",
                            noFlag("conselho_dividido") to "A vila inteira concorda.",
                        )),
                    falha = out("A verdade cai como uma pedra num poço. Uns chamam vocês de mentirosos, outros choram, outros vão embora calados. A vila fica dividida — mas agora todos sabem.",
                        marca("verdade_revelada"), relacao("vila", -1), relacao("recife", 1), marco("verdade"), missao("q_verdade", 1, QuestStatus.CONCLUIDA), xp(20)),
                    palavras = listOf("revelar", "verdade", "vila", "convocar", "contar")),
                opcao("silencio", "Prometer guardar o segredo dos fundadores", DECIDIR, "A vila não saberá. Benedita paga pelo silêncio. Não dá para voltar atrás.",
                    requer = all(clue("lanternas_falsas"), noFlag("verdade_revelada")),
                    sucesso = out("Benedita fecha os olhos, aliviada e envergonhada. Tira uma bolsa de moedas da gaveta e a empurra pela mesa. \"Pela vila\", diz, sem olhar para vocês.", marca("segredo_guardado"), ouro(50), missao("q_verdade", 1, QuestStatus.CONCLUIDA)),
                    palavras = listOf("segredo", "silêncio", "guardar", "esconder")),
                opcao("anular", "Exigir que Benedita anule a venda do farol", CONVERSAR, "Teste de Intimidação.",
                    requer = clue("benedita_acordo"),
                    teste = teste(Skill.INTIMIDACAO, 12, vantagemSe = clue("cobranca_dupla"), porque = "A dívida foi inflada: o contrato nasceu de fraude"),
                    sucesso = out("Benedita rasga a cópia do contrato diante de vocês. \"O Consórcio vai nos esmagar. Mas pelo menos não vai ser com a minha assinatura.\"", marca("acordo_anulado"), relacao("consorcio", -1), relacao("vila", 1), xp(20)),
                    falha = out("\"Vocês não entendem de dívidas\", ela responde, seca. \"Sem esse dinheiro, a vila não passa do inverno.\" O contrato volta para a gaveta."),
                    palavras = listOf("anular", "venda", "contrato", "exigir")),
                ir("voltar", "Sair", "a2_encruzilhada", palavras = listOf("sair", "voltar")),
            ),
        ),
        Scene(
            "a2_noite_bruma", 2, "A Noite da Bruma", "vila", "cena_bruma",
            """
            Os sinos dão o alarme. Centenas de figuras pálidas saem da névoa e avançam das docas para as casas da vila.

            O espírito que vai à frente usa uma coroa de coral negro. Ele levanta a mão. Vocês ouvem um rosnado na névoa.
            """.trimIndent(),
            variants = listOf(
                rel("recife", 2) to "Pela praia chegam os Filhos do Recife, com arpões e tochas. Taren grita que esta noite os mortos não levam ninguém.",
                flag("rosa_aliada") to "Rosa Vidal e os Lanternas Pardas descem a rua do templo de espada na mão.",
                rel("consorcio", 2) to "Guardas de uniforme branco do Consórcio chegam marchando. Quina não quer perder o investimento.",
            ),
            aiBrief = "Noite da bruma: os afogados invadem a vila liderados pelo Capitão Afogado (espírito do capitão da Estrela de Ondral). Os moradores se refugiam no templo. O grupo precisa defender, acalmar os espíritos ou evacuar a vila.",
            onEnter = listOf(missao("q_farol", 1)),
            choices = listOf(
                opcao("defender", "Defender a praça", LUTAR, "Combate contra os afogados.",
                    requer = not(any(rel("recife", 2), flag("rosa_aliada"), rel("consorcio", 2))),
                    combate = "e_bruma_vila", sucesso = out("Vocês fincam pé na praça, entre barcos virados."),
                    umaVez = false, palavras = listOf("defender", "lutar", "praça", "combate")),
                opcao("defender_aliados", "Defender a praça com seus aliados", LUTAR, "Combate, com aliados segurando parte dos afogados.",
                    requer = any(rel("recife", 2), flag("rosa_aliada"), rel("consorcio", 2)),
                    combate = "e_bruma_vila_aliados", sucesso = out("Vocês e seus aliados formam uma linha na praça."),
                    umaVez = false, palavras = listOf("defender", "lutar", "aliados")),
                opcao("chamar_nomes", "Chamar os Afogados pelo nome", DECIDIR, "Quem tem nome não é só bruma. Sem teste.",
                    requer = clue("nomes_afogados"), mostrarBloqueada = true,
                    sucesso = out("""
                        "Salim Ondral! Luma do Recife! Pingo!" Os nomes cortam a névoa como sinos. O Capitão Afogado para, e pela primeira vez a coroa de corais parece só um chapéu molhado. "A guardiã escondeu nosso coração na Gruta do Eco", ele diz, quase humano. "Devolvam a pedra antes da maré grande." A bruma recua em silêncio.
                        """, pista("local_pedra"), marca("capitao_revelou"), relacao("recife", 1), relacao("vila", 1), xp(50), next = "a2_revelacao"),
                    palavras = listOf("nomes", "chamar", "salim", "luma", "pingo")),
                opcao("cantar", "Cantar para acalmar os afogados", ARRISCAR, "Teste de Intuição. Só para quem aprendeu um canto antigo.",
                    requer = any(flag("canto_passagem"), flag("ilda_resgatada"), clue("cancao_ilda")), mostrarBloqueada = true,
                    teste = testeAtributo(Attr.INU, 13, vantagemSe = any(flag("canto_passagem"), flag("ilda_resgatada"), flag("nilo_nome")), porque = "Você aprendeu o canto com quem sabe / Nilo contou o nome que as vozes chamavam"),
                    sucesso = out("""
                        Quando você começa a cantar, os espíritos param. O Capitão Afogado aponta para o farol. "A guardiã escondeu nosso coração na Gruta do Eco. Devolvam a pedra antes da maré grande." A névoa recua.
                        """, pista("local_pedra"), marca("capitao_revelou"), relacao("recife", 1), relacao("vila", 1), xp(50), next = "a2_revelacao"),
                    falha = out("Sua voz falha na terceira nota. O Capitão Afogado ruge, e a bruma avança.", combate = "e_bruma_vila"),
                    palavras = listOf("cantar", "canto", "acalmar", "canção")),
                opcao("evacuar", "Guiar os moradores até o templo", ARRISCAR, "Teste de Sobrevivência. Protege a vila, mas não detém a bruma.",
                    teste = teste(Skill.SOBREVIVENCIA, 12),
                    sucesso = out("Vocês conduzem famílias inteiras pelos becos menos enevoados até o templo. Ninguém fica para trás. Ao amanhecer, a bruma recua sozinha, deixando casas vazias mas gente viva.", relacao("vila", 2), xp(30), next = "a2_revelacao"),
                    falha = out("Vocês salvam quase todos, mas a bruma alcança o grupo nos becos e o frio morde a carne.", dano("1d6", Alvo.TODOS), relacao("vila", 1), next = "a2_revelacao"),
                    palavras = listOf("evacuar", "moradores", "templo", "fugir", "salvar")),
            ),
        ),
        Scene(
            "a2_revelacao", 2, "Depois da bruma", "vila", "cena_depois_bruma",
            """
            Ao amanhecer, a névoa se afasta. A vila resistiu ao ataque, mas a maré grande chega hoje à noite.
            """.trimIndent(),
            variants = listOf(
                flag("ilda_resgatada") to "Ilda não perde tempo. \"A pedra está na Gruta do Eco, debaixo do farol, atrás da parede de concha. Fui eu que a escondi lá. Vamos buscá-la antes que se parta.\"",
                all(noFlag("ilda_resgatada"), flag("capitao_revelou")) to "Vocês lembram as palavras do Capitão Afogado: a pedra está na Gruta do Eco, bem debaixo do farol.",
                all(noFlag("ilda_resgatada"), noFlag("capitao_revelou"), clue("cancao_ilda")) to "Vocês lembram o que Tomé contou: a avó falava de uma gruta debaixo do farol, a Gruta do Eco. É lá que a pedra está.",
                all(noFlag("ilda_resgatada"), noFlag("capitao_revelou"), not(clue("cancao_ilda")), not(clue("nomes_afogados"))) to "Ninguém sabe ao certo onde a pedra está. Só a bruma parece saber: ela desce pelas falésias num fio contínuo, como quem aponta um caminho — e cobra caro de quem o segue.",
            ),
            aiBrief = "Manhã após a noite da bruma. A vila está ferida mas sobreviveu. O grupo sabe que a pedra está na Gruta do Eco, sob o farol, e que a maré grande chega esta noite.",
            onEnter = listOf(revela("gruta_eco"), marco("noite_bruma"), missao("q_farol", 1)),
            choices = listOf(
                opcao("fim_ato2", "Descansar e descer à Gruta do Eco (fim do Ato II)", DECIDIR, "Descanso longo e início do Ato III.",
                    sucesso = out("Vocês dormem algumas horas no templo. À tarde, com a maré já subindo, partem para o farol.",
                        se(any(flag("ilda_resgatada"), flag("capitao_revelou"), clue("cancao_ilda"), clue("nomes_afogados"), clue("local_pedra")), pista("local_pedra")),
                        marco("ato2"), xp(100), descanso(true),
                        se(all(noFlag("ilda_resgatada"), noFlag("capitao_revelou"), not(clue("cancao_ilda")), not(clue("nomes_afogados")), not(clue("local_pedra"))),
                            marca("guiado_bruma"), marca("quina_primeiro"), dano("1d4", Alvo.TODOS)),
                        next = "a3_descida",
                        conforme = listOf(all(noFlag("ilda_resgatada"), noFlag("capitao_revelou"), not(clue("cancao_ilda")), not(clue("nomes_afogados")), not(clue("local_pedra"))) to "Sem Ilda, sem canto e sem nomes, vocês descem guiados pela bruma, tropeçando nas pedras molhadas. O frio morde fundo — e, lá embaixo, tochas do Consórcio já se movem: Quina chegou primeiro." )),
                    palavras = listOf("descansar", "gruta", "seguir", "continuar")),
            ),
        ),
        // ---- Investigação 1.4 (2.1.0): os nomes dos Afogados. Entrar custa uma maré.
        Scene(
            "a2_nomes", 2, "Os nomes dos Afogados", "templo", "cena_arquivo",
            """
            Entre o diário do primeiro faroleiro, os registros do templo e o que a concha-canto repete quando encostada no ouvido, três mortos da Estrela de Ondral ainda podem ter o nome de volta.

            Frei Anselmo segura a vela com as duas mãos. "Nome é coisa que a bruma não consegue segurar. Se vocês devolverem os nomes, talvez eles escutem."
            """.trimIndent(),
            revisit = "Os registros continuam abertos. Três nomes esperam para ser devolvidos.",
            variants = listOf(
                clue("nomes_afogados") to "Salim, Luma e Pingo. Três nomes devolvidos aos mortos da Estrela.",
            ),
            aiBrief = "Arquivo do templo, registros antigos e a concha-canto. O grupo identifica três mortos do navio Estrela de Ondral pelo nome. Não invente outros nomes de mortos.",
            npcs = listOf("anselmo", "salua"),
            onEnter = listOf(mare()),
            choices = listOf(
                opcao("nome_capitao", "Identificar o capitão da Estrela nos registros", INVESTIGAR, "Teste de História.",
                    requer = noFlag("nome_capitao"),
                    teste = teste(Skill.HISTORIA, 12, vantagemSe = any(item("diario_primeiro"), flag("nilo_nome")), porque = "O diário cita o capitão / Nilo ouviu o nome na bruma"),
                    sucesso = out("Na lista de passageiros, a primeira linha: Salim Ondral, capitão, dono do navio e do coração que ele guardava. O nome que as vozes chamam na bruma é o dele.",
                        marca("nome_capitao"), se(all(flag("nome_cantora"), flag("nome_crianca")), pista("nomes_afogados")), xp(15)),
                    falha = out("A tinta da lista de passageiros borrou há um século. O capitão continua sendo só uma coroa de corais."),
                    palavras = listOf("capitão", "registros", "passageiros", "nome")),
                opcao("nome_cantora", "Ouvir na concha-canto quem cantava para o coração", CONVERSAR, "Precisa da concha ou da confiança do Recife.",
                    requer = all(noFlag("nome_cantora"), any(item("concha_canto"), rel("recife", 2))),
                    sucesso = out("Encostada no ouvido, a concha repete uma cantiga de ninar em língua do Recife. Saluá reconhece na hora: \"Luma. Era ela quem cantava para o coração dormir. Minha avó aprendeu com a mãe dela.\"",
                        marca("nome_cantora"), se(all(flag("nome_capitao"), flag("nome_crianca")), pista("nomes_afogados")), xp(15)),
                    palavras = listOf("concha", "cantora", "canto", "nome")),
                opcao("nome_crianca", "Procurar o grumete nas margens do diário", INVESTIGAR, "Teste de Investigação.",
                    requer = noFlag("nome_crianca"),
                    teste = teste(Skill.INVESTIGACAO, 13, vantagemSe = clue("vozes_bruma"), porque = "Vocês já ouviram as vozes chamando"),
                    sucesso = out("Na margem de uma página, com letra de criança: \"Pingo, 9 anos, não sabe nadar.\" Alguém riscou o nome depois, como quem apaga uma dívida. Vocês o escrevem de volta.",
                        marca("nome_crianca"), se(all(flag("nome_capitao"), flag("nome_cantora")), pista("nomes_afogados")), xp(15)),
                    falha = out("As margens do diário estão cheias de contas e desenhos de barcos. Nenhum nome de criança sobreviveu."),
                    palavras = listOf("grumete", "criança", "margens", "diário", "nome")),
                ir("voltar_arquivo", "Voltar ao Arquivo de Sal", "a2_arquivo", palavras = listOf("voltar", "arquivo")),
                ir("voltar_gruta", "Voltar à Gruta das Conchas", "a2_gruta", palavras = listOf("voltar", "gruta", "conchas")),
                ir("voltar", "Voltar à encruzilhada", "a2_encruzilhada", palavras = listOf("voltar", "encruzilhada", "estrada")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),

    )
}
