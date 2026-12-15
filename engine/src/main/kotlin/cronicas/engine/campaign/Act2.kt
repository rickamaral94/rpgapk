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
                ir("ir_armazem", "Ir resgatar Ilda no armazém de sal", "a2_armazem", requer = all(clue("paradeiro_ilda"), noFlag("ilda_resgatada")), dica = "Vocês sabem onde ela está.", palavras = listOf("resgatar", "ilda", "armazém")),
                ir("ir_benedita", "Confrontar Benedita", "a2_benedita", requer = all(any(clue("lanternas_falsas"), clue("benedita_acordo")), Cond.NotVisited("a2_benedita")), dica = "Vocês têm perguntas difíceis para ela.", palavras = listOf("benedita", "alcaide", "confrontar")),
                opcao("descanso_curto", "Fazer um descanso curto à beira da estrada", DESCANSAR, "Recupera PV e habilidades de descanso curto. Só uma vez neste ato.",
                    sucesso = out("Vocês comem pão de algas e cochilam ao abrigo de uma rocha.", descanso(false))),
                opcao("preparar", "Voltar à vila e se preparar para a maré grande", DECIDIR, "Leva à Noite da Bruma. Exige ter investigado pelo menos dois caminhos.",
                    requer = visitasSuficientes, mostrarBloqueada = true,
                    sucesso = out("Vocês voltam a Brisaleira ao entardecer. Os sinos do templo começam a tocar: a bruma está subindo.", next = "a2_noite_bruma"),
                    palavras = listOf("preparar", "vila", "maré", "noite")),
            ),
        ),
        Scene(
            "a2_salinas", 2, "As salinas do Consórcio", "salinas", "cena_salinas",
            """
            Vocês chegam às salinas do Consórcio. Atrás das pilhas de sal há um armazém de madeira com uma corrente na porta.
            """.trimIndent(),
            variants = listOf(
                noFlag("quina_fugiu") to "Guardas circulam entre as barracas. O inspetor Quina toma chá sob um toldo. Ao ver vocês, ele sorri. \"Os famosos investigadores. Por favor, sentem-se.\"",
                all(flag("quina_alerta"), noFlag("quina_fugiu")) to "Os guardas estão de mãos nas armas: Quina foi avisado sobre vocês.",
                flag("rosa_aliada") to "Rosa Vidal pisca para vocês de longe, encostada numa barraca.",
                flag("quina_fugiu") to "O toldo está vazio: Quina fugiu. Só restam guardas feridos e barracas reviradas.",
            ),
            aiBrief = "Acampamento do Consórcio nas salinas: tanques, montes de sal, guardas de uniforme branco, um armazém acorrentado. Só inclua os personagens presentes na descrição atual.",
            npcs = listOf("quina", "rosa"),
            onEnter = listOf(revela("salinas"), conhece("quina")),
            choices = listOf(
                opcao("ouvir_quina", "Sentar e ouvir a proposta de Quina", CONVERSAR, "Quina explica o lado do Consórcio.",
                    requer = noFlag("quina_fugiu"),
                    sucesso = out("""
                        Quina mostra um contrato. "Benedita vendeu o farol ao Consórcio para pagar as dívidas da vila. A pedra também é nossa. Vamos usá-la em Porto Aurífero."

                        "Ilda escondeu a pedra. Tragam a pedra para mim e eu solto Ilda ainda hoje. Pago duzentas moedas de sal."
                        """, pista("benedita_acordo"), pista("plano_quina"), pista("nome_quina"), pista("paradeiro_ilda"), missao("q_faccoes", 0)),
                    palavras = listOf("ouvir", "proposta", "sentar", "chá", "conversar")),
                opcao("aceitar_acordo", "Aceitar o acordo do Consórcio", DECIDIR, "Aliança com o Consórcio: dinheiro e apoio, mas o Recife verá vocês como inimigos.",
                    requer = all(used("a2_salinas", "ouvir_quina"), noFlag("quina_fugiu")),
                    sucesso = out("""
                        Quina sorri e estende a mão enluvada. "Excelente. Metade agora, metade na entrega." Ele assina uma ordem de soltura para Ilda... datada para depois da maré grande.
                        """, marca("acordo_consorcio"), relacao("consorcio", 2), relacao("recife", -1), ouro(50), marco("aliado_consorcio"), missao("q_faccoes", 1)),
                    palavras = listOf("aceitar", "acordo", "trabalhar", "consórcio")),
                opcao("convencer_rosa", "Chamar Rosa Vidal para uma conversa particular", CONVERSAR, "Teste de Persuasão. Ela pode mudar de lado.",
                    requer = all(any(rel("rosa", 1), clue("insignia_rosa")), noFlag("rosa_aliada")),
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = rel("rosa", 1), porque = "Rosa já simpatiza com vocês"),
                    sucesso = out("""
                        Rosa chama vocês para trás de uma pilha de sal. "Ilda está no armazém. Tem poucos guardas lá. Quina quer obrigar Ilda a cantar para tirar a pedra do esconderijo. Podem contar comigo e com os Lanternas Pardas."
                        """, marca("rosa_aliada"), relacao("rosa", 2), pista("paradeiro_ilda"), pista("plano_quina"), xp(30)),
                    falha = out("Rosa balança a cabeça. 'Contrato é contrato.' E, pelo olhar que ela troca com Quina, ele agora sabe que vocês tentaram.", relacao("rosa", -1), marca("quina_alerta")),
                    palavras = listOf("rosa", "conversa", "convencer", "mercenária")),
                opcao("infiltrar", "Chegar ao armazém sem que os guardas vejam", FURTIVO, "Teste de Furtividade. Falhar chama os guardas.",
                    requer = noFlag("ilda_resgatada"),
                    teste = teste(Skill.FURTIVIDADE, 14, vantagemSe = any(origem("contrabandista"), flag("rosa_aliada")), porque = "Você conhece rotas escondidas / Rosa distrai os guardas"),
                    sucesso = out("Agachados entre os montes de sal, vocês contornam as barracas até a porta dos fundos do armazém.", marca("infiltrado"), xp(15), next = "a2_armazem"),
                    falha = out("Um guarda escorrega no sal e grita ao ver vocês: 'Intrusos!'", combate = "e_salinas_guardas"),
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
            """.trimIndent(),
            variants = listOf(
                noFlag("ilda_resgatada") to "Dois guardas jogam dados perto da porta. Estão de costas para vocês.",
                flag("ilda_resgatada") to "Ilda já está livre. Não há mais ninguém no depósito.",
            ),
            aiBrief = "Interior do armazém de sal. Uma porta reforçada com cadeado ao fundo (Ilda está presa lá). Carcereiros jogando dados.",
            onEnter = listOf(missao("q_ilda", 1)),
            choices = listOf(
                opcao("arrombar", "Abrir o cadeado em silêncio", FURTIVO, "Teste de Ladinagem.",
                    requer = noFlag("ilda_resgatada"),
                    teste = teste(Skill.LADINAGEM, 13, vantagemSe = item("ferramentas_ladrao"), porque = "Você tem ferramentas de ladrão"),
                    sucesso = out("O cadeado cede com um clique. Lá dentro, amarrada a uma cadeira, Ilda Maresia ergue o queixo: 'Demoraram.' Vocês saem pelos fundos antes que os carcereiros terminem a partida.",
                        marca("ilda_resgatada"), conhece("ilda"), missao("q_ilda", 2, QuestStatus.CONCLUIDA), pista("local_pedra"), pista("rachadura"), marco("ilda_livre"), xp(50), next = "a2_ilda"),
                    falha = out("O cadeado estala alto demais. Os carcereiros se viram, derrubando os dados.", combate = "e_armazem"),
                    palavras = listOf("cadeado", "abrir", "arrombar", "fechadura")),
                opcao("invadir", "Render os carcereiros", LUTAR, "Combate.",
                    requer = noFlag("ilda_resgatada"),
                    combate = "e_armazem", sucesso = out("Vocês saem de trás dos sacos de sal com as armas em punho."), umaVez = false,
                    palavras = listOf("render", "atacar", "lutar", "carcereiros")),
                opcao("troca", "Exigir a soltura de Ilda como parte do acordo", CONVERSAR, "Teste de Persuasão. Só para aliados do Consórcio.",
                    requer = all(flag("acordo_consorcio"), noFlag("ilda_resgatada")),
                    teste = teste(Skill.PERSUASAO, 15),
                    sucesso = out("Quina hesita, mas cede: 'Um gesto de boa-fé.' Ilda sai do depósito e cospe nos sapatos dele.", marca("ilda_resgatada"), conhece("ilda"), missao("q_ilda", 2, QuestStatus.CONCLUIDA), pista("local_pedra"), pista("rachadura"), marco("ilda_livre"), xp(40), next = "a2_ilda"),
                    falha = out("'Depois da entrega', responde Quina, e manda reforçar a guarda."),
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
                    sucesso = out("'Três notas para a maré, duas para a lua, uma para quem se foi.' Ilda canta baixinho até vocês acertarem.", pista("cancao_ilda")),
                    palavras = listOf("canção", "cantar", "ensinar", "música")),
                ir("seguir", "Seguir caminho com Ilda", "a2_encruzilhada", palavras = listOf("seguir", "continuar", "estrada")),
            ),
        ),
        Scene(
            "a2_gruta", 2, "A Gruta das Conchas", "gruta_conchas", "cena_gruta_conchas",
            """
            Vocês chegam à Gruta das Conchas, onde vivem os Filhos do Recife. O vento faz as conchas penduradas nas paredes baterem umas nas outras.
            """.trimIndent(),
            variants = listOf(
                noFlag("recife_inimigo") to "À luz das fogueiras, famílias remendam redes de pesca.\n\nSaluá, uma senhora de tranças brancas, canta baixinho. Ao lado dela, um jovem chamado Taren se levanta com um arpão na mão. \"Gente da vila. O que vieram roubar agora?\"",
                flag("recife_inimigo") to "Não há mais ninguém aqui. As fogueiras estão frias.",
                all(flag("taren_respeita"), noFlag("recife_inimigo")) to "Taren acena para vocês com o queixo — quase um cumprimento.",
            ),
            aiBrief = "Gruta marinha coberta de conchas, lar dos Filhos do Recife. Se a gruta estiver vazia, não inclua moradores. A anciã é Saluá e o jovem é Taren.",
            npcs = listOf("salua", "taren"),
            onEnter = listOf(revela("gruta_conchas"), conhece("salua"), conhece("taren")),
            choices = listOf(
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
                    falha = out("A correnteza puxa você para o fundo. Taren mergulha e o arrasta de volta, tossindo. 'Pelo menos tentou, gente da vila.'", dano("1d6"), relacao("recife", 1)),
                    palavras = listOf("prova", "nadar", "sino", "desafio")),
                opcao("persuadir", "Pedir a Saluá que confie em vocês", CONVERSAR, "Teste de Persuasão.",
                    requer = noFlag("recife_inimigo"),
                    teste = teste(Skill.PERSUASAO, 15, vantagemSe = clue("coracao_recife"), porque = "Vocês já entendem o que a pedra significa"),
                    sucesso = out("Saluá ouve, de olhos fechados. Depois toca a testa de cada um com a ponta dos dedos molhados. 'O mar ouviu vocês.'", relacao("recife", 1), xp(15)),
                    falha = out("'Palavras', diz Saluá, sem raiva. 'Gente da vila sempre teve muitas.'"),
                    palavras = listOf("confiar", "persuadir", "convencer", "saluá")),
                opcao("aprender_canto", "Pedir a Saluá que ensine o Canto da Passagem", CONVERSAR, "Só para quem tem a confiança do Recife.",
                    requer = all(rel("recife", 2), noFlag("recife_inimigo")), mostrarBloqueada = true,
                    sucesso = out("""
                        Saluá canta, e a gruta inteira responde em eco. "O Canto da Passagem não abre portas: ele as fecha com carinho. Na maré grande, a pedra precisa ser devolvida e cantada assim — ou se partirá, e a bruma virá com fúria."
                        """, marca("canto_passagem"), pista("rachadura"), marco("aliado_recife"), missao("q_faccoes", 1), xp(30)),
                    palavras = listOf("canto", "passagem", "ensinar", "cantar")),
                opcao("duelo", "Aceitar o desafio de Taren", LUTAR, "Duelo ritual, não letal.",
                    requer = all(noFlag("taren_respeita"), noFlag("recife_inimigo")),
                    combate = "e_duelo_taren", sucesso = out("Taren aponta o arpão: 'Até alguém cair.'"),
                    palavras = listOf("duelo", "desafio", "taren", "lutar")),
                opcao("atacar", "Atacar os Filhos do Recife", LUTAR, "Isso fará do Recife um inimigo.",
                    requer = noFlag("recife_inimigo"),
                    combate = "e_gruta", sucesso = out("Vocês sacam as armas. Saluá grita: 'Não!'"),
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
                    falha = out("'Há coisas que é melhor deixar no fundo do mar', murmura Anselmo, e apaga a vela.", relacao("vila", -1)),
                    palavras = listOf("convencer", "anselmo", "frei", "monge", "contar")),
                opcao("simbolos", "Estudar os símbolos no mapa antigo do farol", INVESTIGAR, "Teste de História.",
                    requer = any(origem("erudito"), classe("arcanista"), classe("vigia")),
                    teste = teste(Skill.HISTORIA, 12),
                    sucesso = out("As runas em volta do desenho do suporte do farol não são de Brisaleira: são do Recife. Dizem: 'coração emprestado, a ser devolvido quando a dívida for paga'.", pista("coracao_recife"), xp(15)),
                    falha = out("As runas são de uma escrita que você não reconhece."),
                    palavras = listOf("runas", "símbolos", "mapa", "estudar")),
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
            aiBrief = "Benedita, encurralada, sabe que o grupo descobriu segredos (o acordo com o Consórcio e/ou o crime dos fundadores). Lá fora, a vila se prepara para a maré grande.",
            npcs = listOf("benedita"),
            choices = listOf(
                opcao("revelar", "Convocar a vila e revelar a verdade sobre as Lanternas Falsas", DECIDIR, "Teste de Persuasão para que a vila aceite a verdade.",
                    requer = clue("lanternas_falsas"),
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = item("diario_primeiro"), porque = "Vocês têm o diário como prova"),
                    sucesso = out("No largo do templo, vocês leem a confissão de Aurélio Brisa. Há gritos, depois choro, depois um silêncio pesado. Um velho pescador tira o chapéu e diz: 'Então devemos isso a eles.' A vila inteira concorda.",
                        marca("verdade_revelada"), relacao("vila", 1), relacao("recife", 1), marco("verdade"), missao("q_verdade", 1, QuestStatus.CONCLUIDA), xp(40)),
                    falha = out("A verdade cai como uma pedra num poço. Uns chamam vocês de mentirosos, outros choram, outros vão embora calados. A vila fica dividida — mas agora todos sabem.",
                        marca("verdade_revelada"), relacao("vila", -1), relacao("recife", 1), marco("verdade"), missao("q_verdade", 1, QuestStatus.CONCLUIDA), xp(20)),
                    palavras = listOf("revelar", "verdade", "vila", "convocar", "contar")),
                opcao("silencio", "Guardar o segredo em troca da ajuda dela", DECIDIR, "A vila não saberá. Benedita paga pelo silêncio.",
                    requer = clue("lanternas_falsas"),
                    sucesso = out("Benedita fecha os olhos, aliviada e envergonhada. Coloca uma bolsa de moedas na mesa.", marca("segredo_guardado"), ouro(50), missao("q_verdade", 1, QuestStatus.CONCLUIDA)),
                    palavras = listOf("segredo", "silêncio", "guardar", "esconder")),
                opcao("anular", "Exigir que Benedita anule a venda do farol", CONVERSAR, "Teste de Intimidação.",
                    requer = clue("benedita_acordo"),
                    teste = teste(Skill.INTIMIDACAO, 12),
                    sucesso = out("Benedita rasga a cópia do contrato diante de vocês. 'O Consórcio vai nos esmagar. Mas pelo menos não vai ser com a minha assinatura.'", marca("acordo_anulado"), relacao("consorcio", -1), relacao("vila", 1), xp(20)),
                    falha = out("'Vocês não entendem de dívidas', ela responde, e chama os guardas da vila para acompanhá-los até a porta."),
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
                any(rel("recife", 2), flag("rosa_aliada"), rel("consorcio", 2)) to "Seus aliados chegam correndo para ajudar a defender a praça.",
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
                opcao("cantar", "Cantar para acalmar os afogados", ARRISCAR, "Teste de Intuição. Só para quem aprendeu um canto antigo.",
                    requer = any(flag("canto_passagem"), flag("ilda_resgatada"), clue("cancao_ilda")), mostrarBloqueada = true,
                    teste = testeAtributo(Attr.INU, 13, vantagemSe = any(flag("canto_passagem"), flag("ilda_resgatada")), porque = "Você aprendeu o canto com quem sabe"),
                    sucesso = out("""
                        Quando você começa a cantar, os espíritos param. O Capitão Afogado aponta para o farol. "A guardiã escondeu nosso coração na Gruta do Eco. Devolvam a pedra antes da maré grande." A névoa recua.
                        """, pista("local_pedra"), relacao("recife", 1), relacao("vila", 1), xp(50), next = "a2_revelacao"),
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
            Ao amanhecer, a névoa se afasta. A vila resistiu ao ataque.

            Vocês descobriram onde está a Pedra-Aurora. Ela fica na Gruta do Eco, bem debaixo do farol. A maré grande chega hoje à noite.
            """.trimIndent(),
            aiBrief = "Manhã após a noite da bruma. A vila está ferida mas sobreviveu. O grupo sabe que a pedra está na Gruta do Eco, sob o farol, e que a maré grande chega esta noite.",
            onEnter = listOf(pista("local_pedra"), revela("gruta_eco"), marco("noite_bruma"), missao("q_farol", 1)),
            choices = listOf(
                opcao("fim_ato2", "Descansar e descer à Gruta do Eco (fim do Ato II)", DECIDIR, "Descanso longo e início do Ato III.",
                    sucesso = out("Vocês dormem algumas horas no templo. À tarde, com a maré já subindo, partem para o farol.", marco("ato2"), xp(100), descanso(true), next = "a3_descida"),
                    palavras = listOf("descansar", "gruta", "seguir", "continuar")),
            ),
        ),
    )
}
