package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

object Act2 {
    private val visitasSuficientes = Cond.CountAtLeast(2, listOf(visited("a2_salinas"), visited("a2_gruta"), visited("a2_arquivo"), flag("ilda_resgatada")))

    val scenes = listOf(
        Scene(
            "a2_encruzilhada", 2, "A Estrada das Falésias", "estrada", "cena_encruzilhada",
            """
            A estrada das falésias se divide em três: ao sul, os tanques brancos das salinas, onde o Consórcio montou acampamento; a oeste, uma trilha desce até a praia e à Gruta das Conchas, lar dos Filhos do Recife; atrás de vocês, a vila e seu Templo das Marés, onde fica o Arquivo de Sal. No horizonte, nuvens pesadas anunciam a maré grande: falta pouco mais de um dia.
            """.trimIndent(),
            revisit = "De volta à encruzilhada das falésias: ao sul, as salinas do Consórcio; a oeste, a trilha da Gruta das Conchas; atrás, a vila e o Templo das Marés. O céu sobre o mar está mais pesado a cada hora.",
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
                ir("ir_benedita", "Confrontar a alcaide Benedita", "a2_benedita", requer = all(any(clue("lanternas_falsas"), clue("benedita_acordo")), Cond.NotVisited("a2_benedita")), dica = "Vocês têm perguntas difíceis para ela.", palavras = listOf("benedita", "alcaide", "confrontar")),
                opcao("descanso_curto", "Fazer um descanso curto à beira da estrada", DESCANSAR, "Recupera PV e habilidades de descanso curto. Só uma vez neste ato.",
                    sucesso = out("Vocês comem pão de algas e cochilam ao abrigo de uma rocha.", descanso(false))),
                opcao("preparar", "Voltar à vila antes do anoitecer", DECIDIR, "Leva à Noite da Bruma. Exige ter investigado pelo menos dois caminhos.",
                    requer = visitasSuficientes, mostrarBloqueada = true,
                    sucesso = out("Vocês voltam a Brisaleira ao entardecer. Mal cruzam o largo, os sinos do templo começam a tocar: a bruma está subindo do mar, uma noite antes da maré grande.", next = "a2_noite_bruma"),
                    palavras = listOf("preparar", "vila", "maré", "noite")),
            ),
        ),
        Scene(
            "a2_salinas", 2, "As salinas do Consórcio", "salinas", "cena_salinas",
            """
            Os tanques de evaporação brilham como espelhos sob o céu nublado. Montes de sal branco se erguem como dunas, e entre eles há barracas de lona, guardas de uniforme branco e um armazém de madeira com a porta acorrentada. Sob um toldo, um homem esguio de casaca cinza e luvas brancas toma chá numa xícara de porcelana. Ele ergue os olhos e sorri. "Os famosos investigadores. Por favor, sentem-se."
            """.trimIndent(),
            revisit = "Os tanques de sal brilham sob o céu nublado. Sob o toldo, Lázaro Quina serve outra xícara de chá e indica as cadeiras vazias. \"De volta tão cedo? Sentem-se.\"",
            instead = listOf(
                flag("quina_fugiu") to "O acampamento do Consórcio está em ruínas depois da luta: barracas reviradas, sal pisoteado, guardas feridos gemendo à sombra dos montes brancos. O toldo está vazio. Lázaro Quina fugiu numa carroça rumo às falésias.",
            ),
            variants = listOf(
                all(flag("quina_alerta"), noFlag("quina_fugiu")) to "Os guardas estão de mãos nas armas: Quina foi avisado sobre vocês.",
                all(flag("ilda_resgatada"), noFlag("quina_fugiu")) to "Quina não comenta a fuga de Ilda, mas agora há o dobro de guardas em volta do toldo.",
                all(flag("rosa_aliada"), noFlag("quina_fugiu")) to "Rosa Vidal pisca para vocês de longe, encostada numa barraca.",
            ),
            aiBrief = "Acampamento do Consórcio nas salinas: tanques, montes de sal, guardas de uniforme branco, um armazém acorrentado. Lázaro Quina, inspetor cortês e frio, recebe o grupo para um chá. Rosa Vidal pode estar por perto.",
            npcs = listOf("quina", "rosa"),
            onEnter = listOf(revela("salinas"), conhece("quina")),
            choices = listOf(
                opcao("ouvir_quina", "Sentar e ouvir a proposta de Quina", CONVERSAR, "Quina explica o lado do Consórcio.",
                    requer = noFlag("quina_fugiu"),
                    sucesso = out("""
                        "Sejamos adultos", diz Quina. "Meu nome é Lázaro Quina, inspetor do Consórcio do Sal Branco. A alcaide de vocês vendeu o farol ao Consórcio para pagar as dívidas da vila; tenho o contrato assinado. A pedra é nossa por direito. Em Porto Aurífero, ela guiaria cem navios."
                        """, se(noFlag("ilda_resgatada"), pista("paradeiro_ilda")), pista("benedita_acordo"), pista("plano_quina"), pista("nome_quina"), missao("q_faccoes", 0),
                        conforme = listOf(
                            noFlag("ilda_resgatada") to "\"A senhora Maresia escondeu nossa propriedade e se recusa a dizer onde. Por isso está hospedada no nosso armazém.\" Ele pousa a xícara. \"Tragam-me a pedra, e ela volta para casa hoje mesmo. E vocês levam cem moedas de sal.\"",
                            flag("ilda_resgatada") to "\"A senhora Maresia, que vocês tão gentilmente tiraram do meu armazém, escondeu nossa propriedade.\" Ele pousa a xícara. \"Tragam-me a pedra e eu esqueço o incidente. E vocês levam cem moedas de sal.\"",
                        )),
                    palavras = listOf("ouvir", "proposta", "sentar", "chá", "conversar")),
                opcao("aceitar_acordo", "Aceitar o acordo do Consórcio", DECIDIR, "Aliança com o Consórcio: dinheiro e apoio, mas o Recife vai desconfiar de vocês.",
                    requer = all(used("a2_salinas", "ouvir_quina"), noFlag("quina_fugiu")),
                    sucesso = out("""
                        Quina sorri e estende a mão enluvada. "Excelente. Metade agora, metade quando a pedra estiver no meu cofre." Ele empurra cinquenta moedas pela mesa.
                        """, marca("acordo_consorcio"), relacao("consorcio", 2), relacao("recife", -1), ouro(50), marco("aliado_consorcio"), missao("q_faccoes", 1),
                        conforme = listOf(noFlag("ilda_resgatada") to "Depois assina uma ordem de soltura para Ilda... com data para depois da maré grande.")),
                    palavras = listOf("aceitar", "acordo", "trabalhar", "consórcio")),
                opcao("convencer_rosa", "Chamar Rosa Vidal para uma conversa particular", CONVERSAR, "Teste de Persuasão. Ela pode mudar de lado.",
                    requer = all(any(rel("rosa", 1), clue("insignia_rosa")), noFlag("rosa_aliada")),
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = rel("rosa", 1), porque = "Rosa já simpatiza com vocês"),
                    sucesso = out("""
                        Atrás de um monte de sal, Rosa cospe no chão. "Chega. Não fui paga para isso."
                        """, marca("rosa_aliada"), relacao("rosa", 2), se(noFlag("ilda_resgatada"), pista("paradeiro_ilda")), pista("plano_quina"), xp(30),
                        conforme = listOf(
                            noFlag("ilda_resgatada") to "Ela conta que Ilda está presa no armazém, vigiada por poucos homens, e que Quina quer obrigá-la a cantar a pedra para fora do esconderijo. \"Quando chegar a hora, os Lanternas Pardas vão estar do lado certo.\"",
                            flag("ilda_resgatada") to "\"Vocês tiraram a velha do armazém, e eu fingi que não vi. Quina ainda quer a pedra e vai atrás dela na maré grande. Quando chegar a hora, os Lanternas Pardas vão estar do lado certo.\"",
                        )),
                    falha = out("Rosa balança a cabeça. 'Contrato é contrato.' E, pelo olhar que ela troca com Quina, ele agora sabe que vocês tentaram.", relacao("rosa", -1), marca("quina_alerta")),
                    palavras = listOf("rosa", "conversa", "convencer", "mercenária")),
                ir("ir_armazem", "Entrar no armazém", "a2_armazem", requer = all(flag("quina_fugiu"), noFlag("ilda_resgatada")),
                    dica = "Sem Quina, ninguém guarda o portão.", palavras = listOf("armazém", "entrar", "ilda")),
                opcao("infiltrar", "Esgueirar-se até o armazém acorrentado", FURTIVO, "Teste de Furtividade. Falhar chama os guardas.",
                    requer = all(noFlag("ilda_resgatada"), noFlag("quina_fugiu")),
                    teste = teste(Skill.FURTIVIDADE, 14, vantagemSe = any(origem("contrabandista"), flag("rosa_aliada")), porque = "Vocês têm um jeito de passar sem ser vistos"),
                    sucesso = out("Agachados entre os montes de sal, vocês contornam as barracas até a porta dos fundos do armazém.", marca("infiltrado"), xp(15), next = "a2_armazem"),
                    falha = out("Um guarda escorrega no sal e grita ao ver vocês: 'Intrusos!'", combate = "e_salinas_guardas"),
                    palavras = listOf("esgueirar", "infiltrar", "armazém", "escondido", "furtivo")),
                opcao("atacar", "Atacar o acampamento", LUTAR, "Combate contra o Consórcio. Relação com eles vai despencar.",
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
            O armazém cheira a madeira úmida e salmoura. Sacos de sal se empilham até o teto. Ao fundo, uma porta reforçada com um cadeado novo; dois homens jogam dados à luz de uma lanterna, de costas para vocês.
            """.trimIndent(),
            revisit = "De volta ao armazém de sal. Os carcereiros estão diante da porta reforçada, agora de olhos abertos e armas à mão.",
            instead = listOf(
                flag("ilda_resgatada") to "O armazém está quieto. A porta do depósito ficou escancarada, a cadeira onde Ilda esteve presa está tombada e as cordas cortadas continuam no chão. Não há mais nada para vocês aqui.",
                flag("quina_fugiu") to "Lá fora, o acampamento ainda fumega depois da luta. Aqui dentro, entre pilhas de sacos de sal, dois carcereiros assustados se plantam diante de uma porta reforçada com cadeado novo, as armas tremendo nas mãos. Atrás da porta, alguém bate o pé no chão, impaciente: Ilda.",
            ),
            aiBrief = "Interior do armazém de sal. Uma porta reforçada com cadeado ao fundo (Ilda está presa lá). Carcereiros jogando dados.",
            onEnter = listOf(missao("q_ilda", 1)),
            choices = listOf(
                opcao("render_assustados", "Mandar os carcereiros largarem as armas", CONVERSAR, "Teste de Intimidação. Sem Quina, eles não têm por que lutar.",
                    requer = all(flag("quina_fugiu"), noFlag("ilda_resgatada")),
                    teste = teste(Skill.INTIMIDACAO, 10),
                    sucesso = out("As armas caem no chão de tábuas. Um dos carcereiros joga a chave do cadeado para vocês e os dois saem correndo pela porta dos fundos. Lá dentro, amarrada a uma cadeira, Ilda Maresia ergue o queixo: 'Demoraram.'",
                        marca("ilda_resgatada"), conhece("ilda"), missao("q_ilda", 2, QuestStatus.CONCLUIDA), pista("local_pedra"), pista("rachadura"), marco("ilda_livre"), xp(40), next = "a2_ilda"),
                    falha = out("O mais nervoso dos dois grita e ataca, e o outro vai atrás.", combate = "e_armazem"),
                    palavras = listOf("largar", "armas", "intimidar", "render", "ameaçar")),
                opcao("arrombar", "Abrir o cadeado em silêncio", FURTIVO, "Teste de Ladinagem.",
                    requer = all(noFlag("ilda_resgatada"), noFlag("quina_fugiu")),
                    teste = teste(Skill.LADINAGEM, 13, vantagemSe = item("ferramentas_ladrao"), porque = "Você tem ferramentas de ladrão"),
                    sucesso = out("O cadeado cede com um clique. Lá dentro, amarrada a uma cadeira, Ilda Maresia ergue o queixo: 'Demoraram.' Vocês saem pelos fundos antes que os carcereiros terminem a partida.",
                        marca("ilda_resgatada"), conhece("ilda"), missao("q_ilda", 2, QuestStatus.CONCLUIDA), pista("local_pedra"), pista("rachadura"), marco("ilda_livre"), xp(50), next = "a2_ilda"),
                    falha = out("O cadeado estala alto demais. Os carcereiros se viram, derrubando os dados.", combate = "e_armazem"),
                    palavras = listOf("cadeado", "abrir", "arrombar", "fechadura")),
                opcao("invadir", "Render os carcereiros", LUTAR, "Combate.",
                    requer = noFlag("ilda_resgatada"),
                    combate = "e_armazem", sucesso = out("Vocês saem de trás dos sacos de sal com as armas em punho."), umaVez = false,
                    palavras = listOf("render", "atacar", "lutar", "carcereiros")),
                opcao("troca", "Mandar pedir a Quina a soltura de Ilda, como parte do acordo", CONVERSAR, "Teste de Persuasão. Só para aliados do Consórcio.",
                    requer = all(flag("acordo_consorcio"), noFlag("ilda_resgatada")),
                    teste = teste(Skill.PERSUASAO, 15),
                    sucesso = out("Um carcereiro corre até o toldo e volta com um bilhete de Quina: 'Um gesto de boa-fé.' A porta do depósito se abre, e Ilda sai esfregando os pulsos. Antes de ir, cospe nas botas do carcereiro.", marca("ilda_resgatada"), conhece("ilda"), missao("q_ilda", 2, QuestStatus.CONCLUIDA), pista("local_pedra"), pista("rachadura"), marco("ilda_livre"), xp(40), next = "a2_ilda"),
                    falha = out("O carcereiro volta do toldo com a resposta de Quina, 'Depois da entrega', e com mais dois guardas para vigiar a porta."),
                    palavras = listOf("exigir", "soltura", "acordo", "libertar")),
                ir("voltar", "Sair do armazém", "a2_encruzilhada", palavras = listOf("sair", "voltar")),
            ),
        ),
        Scene(
            "a2_ilda", 2, "A faroleira livre", "estrada", "cena_encruzilhada",
            """
            Longe das salinas, Ilda Maresia bebe água de um cantil e encara vocês com olhos cinzentos e afiados. "Agora escutem, porque não vou repetir. Fui eu que apaguei a luz. E fui eu que escondi a pedra."
            """.trimIndent(),
            aiBrief = "Ilda Maresia, recém-libertada, explica que ela mesma apagou o farol e escondeu a pedra. Ela pode contar a verdade sobre a pedra e ensinar a canção dos faroleiros.",
            npcs = listOf("ilda"),
            choices = listOf(
                opcao("ouvir_ilda", "Pedir que Ilda conte tudo", CONVERSAR, "Ilda revela o que descobriu.",
                    sucesso = out("""
                        "Li o diário de Aurélio Brisa, o primeiro faroleiro. Há cento e vinte anos, os fundadores desta vila acenderam lanternas falsas e afundaram a Estrela de Ondral, um navio do povo do Recife. Saquearam tudo — inclusive o coração deles, a pedra que hoje chamamos de Aurora. Enquanto ela brilha no farol, os mortos ficam presos na bruma. E ela está rachando. Escondi a pedra na Gruta do Eco, atrás da parede de madrepérola, e fui combinar com Saluá como devolvê-la. Na volta, os homens de Quina me pegaram no passadiço."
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
            A gruta se abre para o mar como uma boca de pedra. Lá dentro, milhares de conchas cobrem as paredes e tilintam com a corrente de ar, como sinos minúsculos. Fogueiras de alga iluminam famílias remendando redes. No centro, uma anciã de tranças brancas canta baixinho; ao lado dela, um rapaz tatuado com um arpão de osso se levanta ao ver vocês. "Gente da vila", ele cospe. "O que vieram roubar agora?"
            """.trimIndent(),
            revisit = "As conchas das paredes tilintam com o vento quando vocês voltam à gruta. As famílias erguem os olhos das redes; Saluá continua cantando baixinho, e Taren não larga o arpão.",
            instead = listOf(
                flag("recife_inimigo") to "A Gruta das Conchas está vazia. As fogueiras de alga estão frias, as redes foram deixadas para trás e as conchas tilintam sozinhas nas paredes. Os Filhos do Recife foram embora.",
            ),
            variants = listOf(
                all(flag("taren_respeita"), noFlag("recife_inimigo")) to "Taren acena para vocês com o queixo — quase um cumprimento.",
            ),
            aiBrief = "Gruta marinha coberta de conchas, lar dos Filhos do Recife. A anciã Saluá (Cantora das Marés) e o jovem guerreiro Taren, hostil à gente da vila. O grupo ainda precisa conquistar a confiança deles.",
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
                        O silêncio toma a gruta. "Estrela de Ondral", repete Saluá, "o navio que levava nosso povo e nosso coração para a nova terra. Luzes mentiram na costa. O navio se partiu. Os de Brisaleira levaram tudo." Taren aperta o arpão, mas não diz nada.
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
            Sob o Templo das Marés, o Arquivo de Sal é um labirinto de estantes de madeira escura, mapas de correntes enrolados e livros de capa de couro de peixe. Frei Anselmo, curvado e de óculos grossos, ergue uma vela trêmula. "Poucos descem até aqui. O que procuram?"
            """.trimIndent(),
            revisit = "O Arquivo de Sal continua frio e silencioso. Frei Anselmo ergue a vela ao ouvir os passos de vocês na escada.",
            variants = listOf(flag("diario_obtido") to "O fundo falso da estante está aberto e vazio: o diário do primeiro faroleiro agora está com vocês."),
            aiBrief = "Arquivo subterrâneo do Templo das Marés, com livros antigos e mapas. Frei Anselmo, monge idoso, gentil e visivelmente culpado por algo.",
            npcs = listOf("anselmo"),
            onEnter = listOf(revela("templo"), conhece("anselmo"), missao("q_verdade", 0)),
            choices = listOf(
                opcao("pesquisar", "Pesquisar as crônicas da fundação da vila", INVESTIGAR, "Teste de Investigação.",
                    requer = noFlag("diario_obtido"),
                    teste = teste(Skill.INVESTIGACAO, 14, vantagemSe = origem("erudito"), porque = "Você conhece este arquivo como a palma da mão"),
                    sucesso = out("""
                        Num fundo falso de estante, embrulhado em lona encerada, está o Diário do Primeiro Faroleiro. A letra de Aurélio Brisa treme: "Acendemos as lanternas falsas. A Estrela de Ondral se partiu. Ouvi os gritos até o amanhecer. Tomamos tudo, até o coração deles, que hoje brilha na torre como castigo e penitência."
                        """, ganha("diario_primeiro"), pista("lanternas_falsas"), pista("estrela_ondral"), marca("diario_obtido"), xp(30)),
                    falha = out("Horas de poeira e nada. Frei Anselmo observa vocês o tempo todo, com as mãos tremendo."),
                    palavras = listOf("pesquisar", "crônicas", "livros", "procurar", "fundação")),
                opcao("convencer_anselmo", "Convencer Frei Anselmo a contar o que sabe", CONVERSAR, "Teste de Persuasão.",
                    requer = noFlag("diario_obtido"),
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = clue("estrela_ondral"), porque = "Vocês já sabem o nome do navio"),
                    sucesso = out("""
                        O monge tira os óculos e chora em silêncio. Depois busca, de um fundo falso, um diário embrulhado em lona. "Os fundadores afundaram a Estrela de Ondral com lanternas falsas. Todo frei deste templo jura guardar o segredo. Estou cansado de jurar."
                        """, ganha("diario_primeiro"), pista("lanternas_falsas"), pista("estrela_ondral"), marca("diario_obtido"), xp(30)),
                    falha = out("'Há coisas que é melhor deixar no fundo do mar', murmura Anselmo, e apaga a vela.", relacao("vila", -1)),
                    palavras = listOf("convencer", "anselmo", "frei", "monge", "contar")),
                opcao("simbolos", "Estudar as runas de um mapa antigo do farol", INVESTIGAR, "Teste de História.",
                    requer = any(origem("erudito"), classe("arcanista"), classe("vigia")),
                    teste = teste(Skill.HISTORIA, 12),
                    sucesso = out("As runas em volta do desenho do berço do farol não são de Brisaleira: são do Recife. Dizem: 'coração emprestado, a ser devolvido quando a dívida for paga'.", pista("coracao_recife"), xp(15)),
                    falha = out("As runas são de uma escrita que você não reconhece."),
                    palavras = listOf("runas", "símbolos", "mapa", "estudar")),
                ir("voltar", "Voltar à encruzilhada", "a2_encruzilhada", palavras = listOf("voltar", "sair")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "a2_benedita", 2, "A alcaide encurralada", "vila", "cena_conselho",
            """
            Benedita recebe vocês na sala vazia da casa de câmara. Pela janela, pescadores reforçam portas com tábuas, preparando-se para a maré grande. "Então", diz ela, sem se virar. "Vocês descobriram."
            """.trimIndent(),
            variants = listOf(
                clue("benedita_acordo") to "Sobre a mesa, um contrato com o selo do Consórcio está aberto. A assinatura no pé da página é a dela.",
                clue("lanternas_falsas") to "Ela também já sabe o que vocês descobriram sobre a Noite das Lanternas Falsas. Numa vila pequena, segredo corre mais do que maré.",
            ),
            aiBrief = "A alcaide Benedita, encurralada, sabe que o grupo descobriu segredos (o acordo com o Consórcio e/ou o crime dos fundadores). Lá fora, a vila se prepara para a maré grande.",
            npcs = listOf("benedita"),
            choices = listOf(
                opcao("revelar", "Convocar a vila e revelar a verdade sobre as Lanternas Falsas", DECIDIR, "Teste de Persuasão para que a vila aceite a verdade. Não dá para voltar atrás.",
                    requer = all(clue("lanternas_falsas"), noFlag("segredo_guardado")),
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = item("diario_primeiro"), porque = "Vocês têm o diário como prova"),
                    sucesso = out("No largo do templo, vocês leem a confissão de Aurélio Brisa. Há gritos, depois choro, depois um silêncio pesado. Um velho pescador tira o chapéu e diz: 'Então devemos isso a eles.' A vila inteira concorda.",
                        marca("verdade_revelada"), relacao("vila", 1), relacao("recife", 1), marco("verdade"), missao("q_verdade", 1, QuestStatus.CONCLUIDA), xp(40)),
                    falha = out("A verdade cai como uma pedra num poço. Uns chamam vocês de mentirosos, outros choram, outros vão embora calados. A vila fica dividida — mas agora todos sabem.",
                        marca("verdade_revelada"), relacao("vila", -1), relacao("recife", 1), marco("verdade"), missao("q_verdade", 1, QuestStatus.CONCLUIDA), xp(20)),
                    palavras = listOf("revelar", "verdade", "vila", "convocar", "contar")),
                opcao("silencio", "Prometer guardar o segredo dos fundadores", DECIDIR, "A vila não saberá. Benedita paga pelo silêncio. Não dá para voltar atrás.",
                    requer = all(clue("lanternas_falsas"), noFlag("verdade_revelada")),
                    sucesso = out("Benedita fecha os olhos, aliviada e envergonhada. Tira da gaveta uma bolsa de moedas e a empurra pela mesa. 'Pela vila', diz, sem olhar para vocês.", marca("segredo_guardado"), ouro(50), missao("q_verdade", 1, QuestStatus.CONCLUIDA)),
                    palavras = listOf("segredo", "silêncio", "guardar", "esconder")),
                opcao("anular", "Exigir que Benedita anule a venda do farol", CONVERSAR, "Teste de Intimidação.",
                    requer = clue("benedita_acordo"),
                    teste = teste(Skill.INTIMIDACAO, 12),
                    sucesso = out("Benedita rasga a cópia do contrato diante de vocês. 'O Consórcio vai nos esmagar. Mas pelo menos não vai ser com a minha assinatura.'", marca("acordo_anulado"), relacao("consorcio", -1), relacao("vila", 1), xp(20)),
                    falha = out("'Vocês não entendem de dívidas', ela responde, seca. 'Sem esse dinheiro, a vila não passa do inverno.' O contrato volta para a gaveta."),
                    palavras = listOf("anular", "venda", "contrato", "exigir")),
                ir("voltar", "Sair", "a2_encruzilhada", palavras = listOf("sair", "voltar")),
            ),
        ),
        Scene(
            "a2_noite_bruma", 2, "A Noite da Bruma", "vila", "cena_bruma",
            """
            Os sinos do templo tocam sem parar. A bruma sobe da enseada como uma maré branca e engole as docas, depois as primeiras casas. Dentro dela, centenas de vultos pálidos avançam em silêncio. À frente deles, um espírito coroado de corais negros ergue a mão — e a bruma rosna.
            """.trimIndent(),
            variants = listOf(
                rel("recife", 2) to "Pela praia chegam os Filhos do Recife, com arpões e tochas. Taren grita que esta noite os mortos não levam ninguém.",
                flag("rosa_aliada") to "Rosa Vidal e seus Lanternas Pardas descem a rua do templo de espadas na mão.",
                rel("consorcio", 2) to "Guardas de uniforme branco do Consórcio chegam marchando: Quina não quer perder o investimento.",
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
                        Sua voz treme no começo, depois firma. Os vultos param. O Capitão Afogado inclina a coroa de corais e fala com voz de onda quebrando: "Até a maré grande, cantor. Devolvam o coração — ele está na Gruta do Eco, onde a guardiã o escondeu." A bruma recua para o mar.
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
            "a2_revelacao", 2, "Depois da bruma", "vila", "cena_conselho",
            """
            O amanhecer encontra Brisaleira ferida, mas de pé. A bruma recuou para o mar, e todos sabem que ela volta hoje à noite, com a maré grande.
            """.trimIndent(),
            variants = listOf(
                flag("ilda_resgatada") to "Ilda não perde tempo: \"A pedra está na Gruta do Eco, debaixo do farol, atrás da parede de madrepérola. Fui eu que a escondi lá. Vamos buscá-la antes que se parta.\"",
                all(noFlag("ilda_resgatada"), flag("capitao_revelou")) to "As palavras do Capitão Afogado ainda ecoam na cabeça de vocês: o coração está na Gruta do Eco, debaixo do farol, onde a guardiã o escondeu.",
                all(noFlag("ilda_resgatada"), noFlag("capitao_revelou"), clue("cancao_ilda")) to "Vocês juntam as peças: Tomé contou que a avó falava da Gruta do Eco, debaixo do farol, e dizia que o coração só abre com a canção. É lá que a pedra está.",
                all(noFlag("ilda_resgatada"), noFlag("capitao_revelou"), not(clue("cancao_ilda"))) to "Um pescador chega correndo: viu homens de Quina descendo as falésias com cordas e lanternas, rumo à Gruta do Eco, debaixo do farol. Se o Consórcio procura lá, a pedra só pode estar lá.",
            ),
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
