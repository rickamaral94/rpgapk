package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

/** Ato II — Santa Clara do Mar: o asilo na Ilha da Vigília, na noite da lua nova. */
object TerrorAct2 {
    private val salas = listOf("c2_enfermaria", "c2_arquivo", "c2_hidroterapia", "c2_diretor", "c2_ala_leste", "c2_capela")
    private val investigouOAsilo = Cond.CountAtLeast(3, salas.map { visited(it) })
    private val celesteViva = noFlag("celeste_encontrada")

    val scenes = listOf(
        Scene(
            "c2_travessia", 2, "A travessia", "travessia", "cena_travessia",
            """
            Mestre Arrais conduz o barco em direção à ilha do asilo. No meio do canal, o motor falha.

            Algo passa por baixo do casco e levanta o barco por alguns segundos. Arrais aperta a borda com as duas mãos. "Não olhem pra baixo."
            """.trimIndent(),
            variants = listOf(
                delirio(4) to "Por um instante, você vê janelas acesas na sombra que passa sob o barco. Parecem as janelas de uma igreja.",
            ),
            aiBrief = "A travessia de barco pelo canal escuro até a ilha, sem lua. No meio do caminho o motor engasga e algo imenso passa por baixo do casco. Mestre Arrais pede que ninguém olhe para baixo e pode contar o que lembra de 1919.",
            npcs = listOf("arrais"),
            onEnter = listOf(revela("travessia"), revela("asilo")),
            choices = listOf(
                opcao("ouvir", "Perguntar a Arrais o que aconteceu em 1919", CONVERSAR, "Sem teste; ele quer contar.",
                    sucesso = out("""
                        As mãos de Arrais tremem. "Em junho de 1919, o doutor me pagou pra levar vocês até a ilha. Uma noviça de branco veio junto. Uma semana depois, o padre registrou trinta e uma mortes."

                        "Eu não trouxe ninguém de volta. Desde então, cobro a volta adiantado."
                        """, pista("arrais_1919"), xp(15)),
                    palavras = listOf("1919", "perguntar", "arrais", "história", "lembra")),
                opcao("olhar_agua", "Olhar para baixo, pela borda do barco", INVESTIGAR, "Teste de Percepção. Arrais pediu para não olhar.",
                    teste = teste(Skill.PERCEPCAO, 13),
                    sucesso = out("""
                        A lanterna ilumina o alto de uma torre de igreja a uns vinte metros de profundidade. Uma luz verde brilha onde deveria estar o sino. Quando uma criatura enorme se afasta da torre, a luz vai com ela.
                        """, pista("igreja_afundada"), horror(12, "0", "1d3", "a coisa embaixo do barco"), xp(20)),
                    falha = out("""
                        Logo abaixo da superfície, vocês veem pessoas de olhos fechados, usando roupas de hospital. Cada uma tem o rosto de alguém do grupo. Uma delas abre os olhos.
                        """, horror(13, "1", "1d4", "os próprios rostos na água")),
                    palavras = listOf("olhar", "baixo", "água", "agua", "borda")),
                opcao("pular", "Mergulhar para descobrir de onde vem a voz", ARRISCAR, "Só quem delira ouve o chamado. Custa Lucidez.",
                    requer = delirio(4),
                    sucesso = out("""
                        Você mergulha e vê uma escada de pedra que desce da capela até o fundo do mar. Antes que consiga ver onde termina, Arrais puxa você para o barco.
                        """, pista("escada_capela"), abala("1d2"), dano("1d4"), xp(20)),
                    palavras = listOf("pular", "água", "agua", "chamado", "mergulhar")),
                ir("chegar", "Esperar o motor pegar e seguir até a ilha", "c2_portao", palavras = listOf("seguir", "chegar", "ilha", "asilo", "motor")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Arrais conta o que sabe se perguntado com respeito."),
        ),
        Scene(
            "c2_portao", 2, "Santa Clara do Mar", "asilo", "cena_asilo",
            """
            Ao desembarcar na ilha, vocês sobem até o portão do Asilo Santa Clara do Mar. O diretor, Dr. Otaviano Ferraz, está esperando.

            "Bem-vindos de volta. Vocês foram meus pacientes em 1919. Eu sabia que um dia voltariam."

            Atrás dele, uma freira faz sinal para vocês tomarem cuidado. Ferraz não percebe.
            """.trimIndent(),
            aiBrief = "Chegada ao Asilo Santa Clara do Mar, casarão gradeado na ilha. O Dr. Otaviano Ferraz recebe o grupo como \"a Turma de 1919\", gentil e seguro. Irmã Celeste, a freira das cartas, está atrás dele balançando a cabeça; o doutor nunca olha para ela (ela está morta e só os investigadores a veem).",
            npcs = listOf("ferraz", "celeste"),
            onEnter = listOf(revela("asilo"), conhece("ferraz"), conhece("celeste"), marco("ferraz"), pista("turma_1919")),
            choices = listOf(
                opcao("ler_ferraz", "Estudar o rosto do doutor enquanto ele fala", INVESTIGAR, "Teste de Perspicácia.",
                    teste = teste(Skill.PERSPICACIA, 13, vantagemSe = origem("policial"), porque = "Você já interrogou muita gente que sorri demais"),
                    sucesso = out("""
                        Quando vocês perguntam por Celeste, Ferraz olha para o chão, como se ouvisse alguém no andar de baixo. Você fica com a impressão de que ele sabe onde ela está.
                        """, xp(15)),
                    falha = out("Ferraz responde com calma. Você não consegue saber se ele está escondendo algo."),
                    palavras = listOf("rosto", "estudar", "doutor", "mentira", "perspicácia")),
                opcao("entrar", "Aceitar a hospedagem e entrar no asilo", MOVER, "Descanso curto. Os quartos são os mesmos de 1919.",
                    sucesso = out("""
                        Ferraz leva vocês a um quarto com camas de ferro. Cada cama tem uma placa com um dos nomes do grupo, igual às chaves da pensão.

                        "Descansem. Hoje à noite vamos nos reunir na capela." Ele sai sem trancar a porta. Vocês esperam os passos dele sumirem e saem para o pátio.
                        """, descanso(false), next = "c2_patio")),
            ),
        ),
        Scene(
            "c2_patio", 2, "O pátio interno", "asilo", "cena_patio",
            """
            No pátio do asilo, vocês ouvem os pacientes cantando a mesma música que os moradores cantavam a caminho do mar.

            À esquerda fica a enfermaria. A escada à direita leva ao arquivo de pacientes e à sala do diretor. No fundo do pátio ficam a sala de banhos e a capela. A passagem para a Ala Leste fica depois da capela.
            """.trimIndent(),
            revisit = "Vocês voltam ao pátio. Os internos continuam cantarolando. Daqui se vai à enfermaria, à hidroterapia e à capela; a escada sobe para o arquivo e para o gabinete do diretor; a porta de ferro da Ala Leste fica depois da capela.",
            variants = listOf(
                all(flag("celeste_encontrada"), noFlag("celeste_sepultada")) to "Ao passar pela sala de banhos, vocês ouvem a voz de Celeste cantando. Vocês já encontraram o corpo dela. Quem poderia estar cantando lá dentro?",
                flag("celeste_sepultada") to "Desde que vocês rezaram por Irmã Celeste, a porta da hidroterapia fica em silêncio.",
                all(noFlag("celeste_encontrada"), visited("c2_enfermaria")) to "Celeste aparece no fim do corredor. Dois enfermeiros passam ao lado dela sem dar sinal de que a viram.",
                delirio(4) to "Você vê a fonte do pátio cheia de água. No reflexo, pessoas caminham de cabeça para baixo. Você olha de novo. A fonte está seca.",
            ),
            aiBrief = "Pátio central do asilo, com galerias de arcos, lâmpadas fracas e o cantarolar dos internos. Daqui se vai à enfermaria, ao arquivo, ao gabinete do diretor, à hidroterapia, à capela e à Ala Leste (trancada desde 1919).",
            npcs = listOf("celeste", "ferraz"),
            onEnter = listOf(missao("q_carta", 1)),
            choices = listOf(
                ir("ir_enfermaria", "Entrar na enfermaria geral", "c2_enfermaria", palavras = listOf("enfermaria", "internos", "pacientes", "lúcio", "lucio")),
                ir("ir_arquivo", "Procurar os registros dos pacientes no arquivo", "c2_arquivo", palavras = listOf("arquivo", "fichas", "documentos")),
                ir("ir_diretor", "Investigar a sala do Dr. Ferraz", "c2_diretor", palavras = listOf("gabinete", "diretor", "doutor", "escritório")),
                ir("ir_hidro", "Entrar na sala de banhos do asilo", "c2_hidroterapia", palavras = listOf("hidroterapia", "banheiras", "vapor", "água")),
                ir("ir_capela", "Ir até a capela", "c2_capela", palavras = listOf("capela", "altar", "rezar")),
                ir("ir_ala_leste", "Abrir a porta de ferro da Ala Leste", "c2_ala_leste", requer = item("chave_ala_leste"),
                    dica = "A porta está trancada. Procurem a chave da Ala Leste.", palavras = listOf("ala leste", "leste", "porta de ferro", "corrente")),
                opcao("noite", "Observar o que os enfermeiros fazem antes da reunião", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12),
                    sucesso = out("""
                        Antes da meia-noite, os enfermeiros distribuem remédios aos pacientes. Alguns usam um terço de contas pretas no pulso. Na entrada da capela, eles param, se ajoelham e rezam com a mão no chão.
                        """, xp(15)),
                    falha = out("Vocês veem os enfermeiros levarem bandejas para os quartos. Daqui não dá para ver o que há nelas."),
                    palavras = listOf("observar", "rotina", "pátio", "patio", "noite", "vigiar")),
                opcao("sessao", "Encerrar a investigação e esperar a reunião da meia-noite", DECIDIR, "Visitem pelo menos três áreas do asilo antes de prosseguir. Depois da reunião, não será possível voltar ao pátio.",
                    requer = investigouOAsilo, mostrarBloqueada = true,
                    sucesso = out("Vocês esperam no pátio. Pouco antes da meia-noite, um enfermeiro abre as portas da capela.", next = "c2_sessao"),
                    palavras = listOf("esperar", "meia-noite", "sessão", "sessao")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "O asilo de noite: enfermeiros da Irmandade vigiam; internos cantarolam dormindo."),
        ),
        Scene(
            "c2_enfermaria", 2, "A enfermaria geral", "asilo", "cena_enfermaria",
            """
            Há sessenta camas na enfermaria. De olhos fechados, os pacientes cantam a mesma melodia. Todos param para respirar no mesmo instante.

            Na última cama, um menino de cabelo raspado desenha com carvão num caderno. Sem levantar os olhos, ele diz: "Vocês demoraram." O nome dele, escrito na cabeceira, é Lúcio.
            """.trimIndent(),
            revisit = "Vocês voltam à enfermaria. Os pacientes continuam cantando durante o sono. Na última cama, Lúcio continua desenhando e levanta os olhos quando vocês entram.",
            instead = listOf(
                flag("lucio_salvo") to "Vocês voltam à enfermaria. Os internos continuam cantarolando dormindo. A última cama está vazia: Lúcio está a salvo. Só o caderno de desenhos ficou, aberto numa folha em branco.",
            ),
            variants = listOf(
                delirio(4) to "Por alguns segundos, você ouve seu nome no meio do canto. Cada paciente pronuncia uma sílaba.",
            ),
            aiBrief = "A enfermaria geral: sessenta internos sedados que cantarolam dormindo, todos ao mesmo tempo, respirando juntos. Consulte a descrição da última cama antes de mencionar Lúcio.",
            npcs = listOf("lucio"),
            onEnter = listOf(conhece("lucio"), missao("q_lucio", 0)),
            choices = listOf(
                opcaoCompra("comprar_kit_curandeiro", "Comprar kit de curandeiro (10 mil-réis)", "O enfermeiro de plantão vende. O grupo pode carregar até 2.", "O enfermeiro de plantão entrega kit de curandeiro e guarda as moedas sem cerimônia.", "kit_curandeiro", 10, 2, palavras = listOf("comprar", "curandeiro", "loja")),
                opcaoCompra("comprar_maleta_medica", "Comprar maleta médica (40 mil-réis)", "O enfermeiro de plantão vende. O grupo pode carregar até 1.", "O enfermeiro de plantão entrega maleta médica e guarda as moedas sem cerimônia.", "maleta_medica", 40, 1, palavras = listOf("comprar", "médica", "loja")),
                opcao("examinar", "Examinar um dos internos adormecidos", INVESTIGAR, "Teste de Medicina.",
                    teste = teste(Skill.MEDICINA, 12, vantagemSe = any(classe("medica"), origem("estudante")), porque = "Você conhece esse tipo de sedação"),
                    sucesso = out("""
                        O pulso lento e as pupilas pequenas indicam que os pacientes receberam doses fortes de calmante. Mesmo dormindo, todos movem os olhos juntos, de um lado para o outro.

                        Você levanta a pálpebra de uma paciente. Ela olha direto para você.
                        """, horror(12, "0", "1d3", "a paciente que olha para você enquanto dorme"), xp(20)),
                    falha = out("Os pacientes receberam um calmante. Você não consegue identificar o remédio nem explicar por que continuam cantando durante o sono."),
                    palavras = listOf("examinar", "interno", "paciente", "medicina", "dormindo")),
                opcao("esconder_lucio", "Esconder Lúcio e levá-lo até o barco de Arrais", FURTIVO, "Conversem com Lúcio sobre o desenho antes de tentar tirá-lo daqui.",
                    requer = all(flag("lucio_amigo"), noFlag("lucio_salvo")), mostrarBloqueada = true,
                    teste = teste(Skill.FURTIVIDADE, 13),
                    sucesso = out("""
                        Vocês enrolam Lúcio num cobertor e o levam até o cais pela escada de serviço. Arrais pega o menino no colo. "Esse eu levo de volta."

                        Já no barco, Lúcio acena e grita. "Lembrem do sino!"
                        """, marca("lucio_salvo"), missao("q_lucio", 0, QuestStatus.CONCLUIDA), relacao("vila", 1), acalma("1d2"), xp(40)),
                    falha = out("""
                        Um enfermeiro bloqueia a escada. "Hoje o menino participa da sessão." Ele pega Lúcio pela mão e o leva de volta à enfermaria. Vocês ainda podem tentar ajudá-lo mais tarde.
                        """, abala("1")),
                    palavras = listOf("esconder", "levar", "lúcio", "lucio", "salvar", "barco")),
                ir("voltar", "Voltar ao pátio", "c2_patio", palavras = listOf("voltar", "pátio", "patio", "sair")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Lúcio responde a perguntas simples, como uma criança, mas com coisas que ouviu em sonho."),
        ),
        Scene(
            "c2_arquivo", 2, "O arquivo", "asilo", "cena_arquivo_asilo",
            """
            No arquivo, pastas com os nomes dos pacientes ocupam as estantes até o teto. Uma etiqueta na gaveta do fundo chama a atenção de vocês.

            "Tratamento Sono Profundo. Pacientes de 1919. Não descartar."
            """.trimIndent(),
            variants = listOf(
                delirio(4) to "Nas fotos das pastas abertas, os rostos se viram devagar para acompanhar você pela sala.",
            ),
            aiBrief = "O arquivo no sótão do asilo, cheio de pastas úmidas. Uma gaveta guarda as fichas da \"Turma de 1919\", com fotos dos investigadores mais jovens, registros do Sono Profundo e a nota de que a morte deles foi registrada \"para fins administrativos\".",
            choices = listOf(
                opcao("fichas", "Examinar as fichas dos pacientes de 1919", INVESTIGAR, "Teste de Investigação. Rápido, antes que alguém suba.",
                    teste = teste(Skill.INVESTIGACAO, 12),
                    sucesso = out("""
                        As fichas trazem fotos de vocês sete anos mais jovens. Todos participaram de 47 sessões de um tratamento chamado Sono Profundo.

                        Na última ficha, Ferraz escreveu que vocês atravessaram uma porta durante o tratamento e voltaram. Depois, mandou apagar as lembranças do grupo e registrar a morte de todos.

                        Vocês saíram vivos do asilo em agosto de 1919. Cada um recebeu outra identidade.
                        """, ganha("ficha_paciente"), pista("fichas"), missao("q_1919", 0),
                        horror(13, "1", "1d6", "as próprias fotos de 1919"), xp(30)),
                    falha = out("""
                        Vocês reconhecem suas fotos nas fichas. Todos participaram de 47 sessões do Sono Profundo em 1919.

                        Antes que consigam ler o restante, alguém abre a porta. "Achei vocês." É Damião, o enfermeiro-chefe. Há outros enfermeiros atrás dele.
                        """, ganha("ficha_paciente"), pista("fichas"), missao("q_1919", 0), horror(13, "1", "1d6", "as próprias fotos de 1919"),
                        combate = "e_enfermeiros"),
                    palavras = listOf("gaveta", "fichas", "1919", "turma", "abrir", "pastas")),
                opcao("ler_tudo", "Ler as anotações das sessões, uma por uma", INVESTIGAR, "Teste de Intuição (resistir ao que está escrito).",
                    requer = clue("fichas"),
                    teste = testeAtributo(Attr.INU, 12),
                    sucesso = out("""
                        Segundo os registros, vocês começaram a ter o mesmo sonho e a desenhar a mesma porta. Mais tarde, passaram a falar durante o sono numa língua que Ferraz não conhecia.

                        Na sessão 40, um paciente tentou ficar do outro lado. Os demais o puxaram de volta. Na sessão 46, Celeste se recusou a continuar e foi afastada das sessões.
                        """, acalma("1"), xp(20)),
                    falha = out("A letra de Ferraz fica cada vez menor. No fim do caderno, só há desenhos de ondas. Você não consegue descobrir o que aconteceu nas últimas sessões.", abala("1d3")),
                    palavras = listOf("ler", "anotações", "sessões")),
                ir("voltar", "Descer de volta ao pátio", "c2_patio", palavras = listOf("voltar", "descer", "pátio", "patio")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Os papéis do arquivo contam a história do Sono Profundo, se lidos com calma."),
        ),
        Scene(
            "c2_diretor", 2, "A sala do Dr. Ferraz", "asilo", "cena_diretor",
            """
            Na sala de Ferraz, um metrônomo marca o ritmo com batidas lentas e regulares. É o mesmo ritmo da música que vem da enfermaria.

            A mesa tem uma gaveta trancada. Atrás dela há uma estante de livros sem título e um aquário cheio de areia.
            """.trimIndent(),
            revisit = "Vocês voltam ao gabinete do Dr. Ferraz. O metrônomo continua batendo devagar sobre a mesa.",
            variants = listOf(
                flag("ferraz_desconfia") to "Há um bilhete de Ferraz na cadeira. \"Por favor, deixem minhas coisas onde estão.\"",
                delirio(4) to "Você vê algo do tamanho de uma mão se mover sob a areia do aquário.",
            ),
            aiBrief = "Gabinete elegante do Dr. Ferraz: diplomas, divã, um aquário seco, um metrônomo que marca sozinho. Na gaveta trancada, o diário clínico de sete anos, com o plano da Grande Sessão e o nome verdadeiro da entidade. Na estante, livros proibidos.",
            choices = listOf(
                opcao("gaveta", "Abrir a gaveta trancada da mesa", FURTIVO, "Teste de Ladinagem.",
                    teste = teste(Skill.LADINAGEM, 13, vantagemSe = item("ferramentas_ladrao"), porque = "Você tem gazuas"),
                    sucesso = out("""
                        Vocês encontram o diário de Ferraz. Na anotação mais recente, ele explica o que pretende fazer à meia-noite. É o plano da Grande Sessão.

                        "Vou sedar os sessenta pacientes diante da Porta. Todos terão o mesmo sonho. A turma de 1919 vai voltar. Eles sempre voltam, e conhecem o caminho. Desta vez, vou abrir a Porta por completo."

                        Na página seguinte, Ferraz escreveu o nome do ser que dorme atrás da Porta. Thal-Nhuun.
                        """, ganha("diario_ferraz"), pista("diario_ferraz"), pista("plano_ferraz"), pista("nome_verdadeiro"),
                        horror(12, "1", "1d4", "o diário do doutor"), xp(35)),
                    falha = out("""
                        A ferramenta quebra na fechadura. As batidas do metrônomo param.

                        "Procurando alguma coisa?" O Dr. Ferraz está na porta. "Amanhã mostro tudo a vocês." Ele espera até vocês saírem.
                        """, marca("ferraz_desconfia"), next = "c2_patio"),
                    palavras = listOf("gaveta", "abrir", "fechadura", "diário", "diario")),
                opcao("forcar", "Arrombar a gaveta com o que estiver à mão", ARRISCAR, "Teste de Atletismo. Vai fazer barulho.",
                    requer = all(Cond.Used("c2_diretor", "gaveta"), not(clue("diario_ferraz"))),
                    teste = teste(Skill.ATLETISMO, 12),
                    sucesso = out("""
                        A gaveta se abre com um estalo. No diário, Ferraz explica o plano da Grande Sessão. À meia-noite, vai sedar sessenta pacientes e fazer todos sonharem juntos para abrir a Porta. Ele chama o ser que dorme atrás dela de Thal-Nhuun.

                        Vocês ouvem passos pesados subindo a escada.
                        """, ganha("diario_ferraz"), pista("diario_ferraz"), pista("plano_ferraz"), pista("nome_verdadeiro"),
                        horror(12, "1", "1d4", "o diário do doutor"), combate = "e_enfermeiros"),
                    falha = out("A gaveta continua fechada. A mesa tomba e o barulho atrai os enfermeiros. Vocês ouvem passos na escada.", combate = "e_enfermeiros"),
                    palavras = listOf("arrombar", "forçar", "quebrar")),
                opcao("estante", "Examinar os livros sem título da estante", INVESTIGAR, "Teste de Arcanismo.",
                    teste = teste(Skill.ARCANISMO, 12, vantagemSe = any(origem("bibliofilo"), classe("ocultista")), porque = "Você já viu livros como esses"),
                    sucesso = out("""
                        Um diário de 1749 descreve o dia em que a igreja da ilha afundou. Em outro livro, Ferraz sublinhou uma instrução. Para que a criatura continue dormindo, é preciso dizer o nome dela de trás para a frente.

                        O livro não traz o nome da criatura.
                        """, pista("igreja_afundada"), xp(20)),
                    falha = out("As letras parecem se mover na página. Você não consegue ler o texto.", abala("1")),
                    palavras = listOf("estante", "livros", "ler", "arcanismo")),
                ir("voltar", "Voltar ao pátio", "c2_patio", palavras = listOf("voltar", "sair", "pátio", "patio")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "O gabinete guarda os segredos do doutor; ser pego aqui é perigoso."),
        ),
        Scene(
            "c2_hidroterapia", 2, "A hidroterapia", "asilo", "cena_hidroterapia",
            """
            Aqui os pacientes recebem um tratamento com banhos de água morna. Doze deles dormem em banheiras, presos por tiras de couro. Só a cabeça de cada um fica de fora.

            No fundo da sala, um alçapão aberto dá acesso à cisterna, o reservatório de água dos banhos. A água sobe e desce com a maré.
            """.trimIndent(),
            revisit = "Vocês voltam à sala de banhos. O vapor continua, e os doze internos dormem nas banheiras, presos pelas lonas.",
            variants = listOf(
                flag("celeste_encontrada") to "A cisterna está quieta agora. Na beira, alguém deixou um terço de contas pretas.",
                all(celesteViva, clue("celeste_hidro"), nao(used("c2_hidroterapia", "cisterna"))) to "Irmã Celeste disse que dorme nesta sala, perto da cisterna. Mas ela não está em lugar nenhum.",
                all(celesteViva, used("c2_hidroterapia", "cisterna")) to "No fundo da cisterna, o pano cinza continua boiando, atrás da última banheira.",
            ),
            aiBrief = "Sala de hidroterapia: banheiras de louça com internos presos sob lonas, vapor, azulejos brancos. No fundo, a cisterna de água morna que sobe e desce com a maré. Lá estão uma coisa que já foi um interno e o corpo de Irmã Celeste, morta há três semanas.",
            choices = listOf(
                opcao("cisterna", "Examinar a água da cisterna com a lanterna", INVESTIGAR, "Algo se mexe lá embaixo.",
                    combate = "e_banheira", sucesso = out("A luz da lanterna revela uma figura humana no fundo da cisterna. De repente, ela se mexe."),
                    palavras = listOf("cisterna", "iluminar", "fundo", "alçapão", "água")),
                opcao("corpo", "Trazer à superfície o que vocês viram na cisterna", INVESTIGAR, "A descoberta pode causar perda de Lucidez.",
                    requer = all(Cond.Used("c2_hidroterapia", "cisterna"), celesteViva),
                    sucesso = out("""
                        Vocês retiram da cisterna o corpo da Irmã Celeste. Pelo estado da pele, ela está na água há semanas.

                        Na mão dela há uma folha com os nomes de vocês riscados um por um. Embaixo da lista, Celeste escreveu "Chamei todos. Agora posso dormir."
                        """, pista("celeste_morta"), marca("celeste_encontrada"), marco("celeste"), missao("q_celeste", 0),
                        horror(15, "1d3", "1d8", "o corpo de Irmã Celeste"), xp(50)),
                    palavras = listOf("puxar", "corpo", "flutua", "hábito", "celeste")),
                opcao("rezar", "Fechar os olhos de Irmã Celeste e rezar por ela", CONVERSAR, "Teste de Perspicácia.",
                    requer = all(flag("celeste_encontrada"), noFlag("celeste_sepultada")),
                    teste = teste(Skill.PERSPICACIA, 11, vantagemSe = any(classe("religioso"), origem("seminarista")), porque = "Você sabe encomendar uma alma"),
                    sucesso = out("""
                        Vocês fecham os olhos de Celeste, rezam e envolvem o corpo num lençol para levá-lo à vila. Por um instante, o vapor forma a imagem de uma jovem de véu. Ela inclina a cabeça e desaparece.
                        """, marca("celeste_sepultada"), missao("q_celeste", 1, QuestStatus.CONCLUIDA), acalma("1d4"), xp(30)),
                    falha = out("Vocês tentam rezar, mas ninguém consegue falar. Cobrem o rosto de Celeste com um lençol e ficam em silêncio.", marca("celeste_sepultada"), missao("q_celeste", 1, QuestStatus.CONCLUIDA), acalma("1")),
                    palavras = listOf("rezar", "olhos", "celeste", "encomendar", "lençol")),
                opcao("soltar", "Soltar as fivelas de um interno e tirá-lo da banheira", CONVERSAR, "Teste de Medicina.",
                    teste = teste(Skill.MEDICINA, 12),
                    sucesso = out("Assim que vocês soltam as fivelas, o paciente se agarra ao braço de um de vocês. \"A coisa que dorme debaixo da ilha está acordando.\" Ele repete o aviso até adormecer de novo.", relacao("asilo", 1), xp(15)),
                    falha = out("Vocês soltam as fivelas e o interno não acorda. Ele afunda na banheira, de olhos fechados, sorrindo, e vocês precisam segurar a cabeça dele fora d'água até prender as fivelas de novo.", abala("1")),
                    palavras = listOf("soltar", "fivelas", "interno", "banheira", "tirar")),
                ir("voltar", "Voltar ao pátio", "c2_patio", palavras = listOf("voltar", "sair", "pátio", "patio")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "A hidroterapia é úmida, quente e silenciosa demais."),
        ),
        Scene(
            "c2_ala_leste", 2, "A Ala Leste", "ala_leste", "cena_ala_leste",
            """
            Vocês abrem a Ala Leste. Os quartos estão vazios, mas as paredes estão cobertas de recados. Cada um de vocês reconhece a própria letra em pelo menos um deles.

            "Não esqueçam. O sino da igreja que afundou pode nos acordar. Em 1919, quase tivemos de deixar alguém do outro lado da Porta para mantê-la fechada."
            """.trimIndent(),
            revisit = "Vocês voltam à Ala Leste. As frases continuam nas paredes, na letra de vocês.",
            variants = listOf(
                delirio(4) to "Você vê uma pessoa de cabeça raspada deitada na sua antiga cama, de costas para você.",
            ),
            aiBrief = "A Ala Leste, fechada desde 1919: quartos onde a Turma de 1919 dormiu durante o Sono Profundo. As paredes estão cobertas de frases na letra dos próprios investigadores: \"NÃO ESQUEÇA\", \"A PORTA É O SINO\", \"ALGUÉM TEM QUE FICAR\".",
            onEnter = listOf(revela("ala_leste"), pista("paredes"), horror(14, "1", "1d6", "a própria letra nas paredes")),
            choices = listOf(
                opcao("cama", "Deitar na cama do seu antigo quarto e fechar os olhos", ARRISCAR, "Teste de Intuição. Talvez uma lembrança volte.",
                    teste = testeAtributo(Attr.INU, 13),
                    sucesso = out("""
                        Ao se deitar, você se lembra de uma noite em 1919. Celeste segurava sua mão. Você pediu a ela que chamasse o grupo de volta se a Porta se abrisse novamente. Celeste prometeu que chamaria cada um pelo nome.
                        """, pista("promessa"), acalma("1d2"), xp(30)),
                    falha = out("Assim que você fecha os olhos, sente que está afundando em água morna. Sua mão esbarra em algo de metal. Você abre os olhos e percebe que está segurando a grade da cama.", abala("1d3")),
                    palavras = listOf("deitar", "cama", "quarto", "lembrar", "fechar os olhos")),
                opcao("paredes", "Ler tudo o que está escrito nas paredes", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 11),
                    sucesso = out("""
                        Um aviso na parede explica como acordar os pacientes. "O badalo caiu no chão da igreja que afundou. Encaixem a peça no sino e façam o sino tocar."

                        Mais abaixo, vocês leem outro recado. "Se alguém tiver de ficar atrás da Porta, não escolham a criança."
                        """, pista("sino_acorda"), xp(25)),
                    falha = out("As palavras na parede parecem todas iguais. Você só consegue ler o aviso que se repete em cada quarto. \"Não esqueça.\"", abala("1")),
                    palavras = listOf("ler", "paredes", "escrito", "frases")),
                opcao("conversar_eu", "Sentar ao lado de quem está deitado na sua antiga cama", CONVERSAR, "Só quem delira vê alguém ali. Custa Lucidez.",
                    requer = delirio(4),
                    sucesso = out("""
                        Quando a pessoa na cama se vira, você reconhece seu próprio rosto de sete anos atrás.

                        "Em 1919, um de nós tentou segurar a Porta pelo outro lado. Nós puxamos essa pessoa de volta. A Porta ficou entreaberta. Se alguém precisar ficar desta vez, poupe o menino."

                        Você tenta tocar a figura. Só encontra um lençol molhado.
                        """, pista("promessa"), pista("sino_acorda"), abala("1d2"), xp(25)),
                    palavras = listOf("sentar", "conversar", "deitado", "eu mesmo")),
                ir("voltar", "Voltar ao pátio", "c2_patio", palavras = listOf("voltar", "sair", "pátio", "patio")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Os quartos da Ala Leste guardam o que a Turma de 1919 quis lembrar."),
        ),
        Scene(
            "c2_capela", 2, "A capela do asilo", "asilo", "cena_capela",
            """
            A água do mar entra por baixo da porta da capela e cobre os tornozelos de vocês. Ninguém está rezando, mas as velas do altar estão acesas.

            Na base do altar, a água gira antes de desaparecer por uma fresta. Parece haver espaço debaixo da pedra.
            """.trimIndent(),
            revisit = "Vocês voltam à capela alagada. As velas continuam acesas, e a água continua girando debaixo do altar.",
            variants = listOf(
                clue("escada_capela") to "Vocês sabem o que tem embaixo do altar: uma escada de pedra que desce até a igreja afundada.",
                delirio(4) to "Por um instante, você vê a estátua de Cristo abrir os olhos. Eles são verdes, da cor da luz que apareceu no sonho.",
            ),
            aiBrief = "Capela do asilo, alagada até o tornozelo na maré cheia, com um Cristo de madeira e velas acesas sozinhas. Debaixo do altar, um redemoinho: ali começa a escada de pedra que desce até a igreja afundada de 1749.",
            choices = listOf(
                opcao("altar", "Procurar a passagem debaixo do altar", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 12, vantagemSe = clue("escada_capela"), porque = "Vocês já sabem que ela existe"),
                    sucesso = out("Vocês empurram a pedra do altar. Ela gira e revela uma escada que desce pela rocha. Um vento morno sobe pelos degraus molhados. Lá embaixo, vocês ouvem água correndo.", pista("escada_capela"), xp(20)),
                    falha = out("A pedra está presa. Vocês não conseguem movê-la, mas veem a água escoar por baixo do altar. Há uma abertura ali.", pista("escada_capela")),
                    palavras = listOf("altar", "passagem", "procurar", "escada", "redemoinho")),
                opcao("rezar", "Rezar de joelhos na água fria", DESCANSAR, "Descanso curto e um pouco de paz, uma vez.",
                    sucesso = out("Vocês se ajoelham na água fria e rezam. Por alguns minutos, conseguem se concentrar sem ouvir o canto dos pacientes.", descanso(false), acalma("1d2"))),
                ir("voltar", "Voltar ao pátio", "c2_patio", palavras = listOf("voltar", "sair", "pátio", "patio")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "A capela alagada esconde a passagem para o fundo."),
        ),
        Scene(
            "c2_contencao", 2, "Contenção", "asilo", "cena_contencao",
            """
            Vocês recobram a consciência numa sala do asilo. Estão presos a cadeiras de ferro, com os braços imobilizados. Um enfermeiro vigia a porta.

            Ferraz entra. "Em 1919, vocês atravessaram a Porta e conseguiram voltar. À meia-noite, na Grande Sessão, quero que mostrem o caminho aos outros pacientes. Desta vez, deixem a Porta aberta."

            Ferraz sai. O enfermeiro abre uma revista.
            """.trimIndent(),
            variants = listOf(
                celesteViva to "No canto da sala, sem que o enfermeiro veja, Irmã Celeste leva o dedo aos lábios.",
            ),
            aiBrief = "Capturados pela Irmandade do Sono: os investigadores estão em camisas de força numa sala de azulejos. O Dr. Ferraz explica, gentil, que precisa deles vivos para a Grande Sessão. Há como escapar, ou esperar.",
            onEnter = listOf(marca("capturados"), marca("ferraz_desconfia")),
            choices = listOf(
                opcao("soltar", "Tentar soltar as fivelas da camisa de força", ARRISCAR, "Teste de Acrobacia.",
                    teste = teste(Skill.ACROBACIA, 13),
                    sucesso = out("Você machuca o ombro ao soltar a primeira fivela. Mesmo com dor, consegue libertar o grupo. Vocês escapam pela janela e voltam ao pátio.", dano("1d4"), xp(25), next = "c2_patio"),
                    falha = out("As tiras apertam cada vez mais. Vocês continuam presos e o enfermeiro segue lendo a revista.", abala("1")),
                    palavras = listOf("soltar", "camisa", "fivelas", "contorcer", "escapar")),
                opcao("enganar", "Fingir uma convulsão para o enfermeiro se aproximar", ARRISCAR, "Teste de Enganação.",
                    teste = teste(Skill.ENGANACAO, 12),
                    sucesso = out("O enfermeiro solta as fivelas para evitar que você se machuque. Você se livra das tiras e solta os outros. O grupo prende o enfermeiro à cadeira e foge para o pátio.", xp(25), next = "c2_patio"),
                    falha = out("\"Boa tentativa\", diz o enfermeiro, e aperta as fivelas mais um furo.", abala("1")),
                    palavras = listOf("fingir", "convulsão", "enganar", "enfermeiro")),
                opcao("celeste", "Olhar para Irmã Celeste e esperar", CONVERSAR, "Ela ainda pode ajudar.",
                    requer = celesteViva,
                    sucesso = out("Celeste se ajoelha atrás das cadeiras e solta cada fivela. O enfermeiro não reage. Vocês saem pela janela e voltam ao pátio.", next = "c2_patio"),
                    palavras = listOf("celeste", "irmã", "esperar", "freira")),
                opcao("esperar", "Esperar a Grande Sessão", DECIDIR, "Eles vão levar vocês até a Porta de qualquer jeito.",
                    sucesso = out("Vocês esperam. À meia-noite, as luzes se apagam. Mãos firmes desamarram as cadeiras e conduzem vocês, ainda de camisa de força, na direção da capela.", marca("levados_sessao"), next = "c2_sessao"),
                    palavras = listOf("esperar", "sessão", "sessao", "aguardar")),
            ),
        ),
        Scene(
            "c2_sessao", 2, "A Grande Sessão", "asilo", "cena_sessao",
            """
            É meia-noite de lua nova. Começa a Grande Sessão, a reunião que Ferraz preparou para os pacientes do asilo.

            Os pacientes caminham de olhos fechados até a capela, cada um com uma vela acesa. Os enfermeiros acompanham a fila. A pedra do altar foi movida e agora dá para ver uma escada.

            Os pacientes descem os degraus. Ferraz vai atrás deles.
            """.trimIndent(),
            variants = listOf(
                noFlag("lucio_salvo") to "No meio da fila, Lúcio segura uma vela com as duas mãos.",
                flag("lucio_salvo") to "Vocês procuram Lúcio na fila. O menino está a salvo, longe da procissão.",
                flag("levados_sessao") to "Vocês vão no fim da fila, ainda de camisa de força. Um enfermeiro segura cada um pelo ombro.",
            ),
            aiBrief = "A Grande Sessão começa: à meia-noite os internos, sonâmbulos e com velas, descem em procissão pela escada sob o altar da capela, guiados pelos enfermeiros da Irmandade e pelo Dr. Ferraz. A descrição da cena indica se Lúcio está na fila. Fim do Ato II.",
            onEnter = listOf(marco("ato2"), revela("fundo"), missao("q_carta", 2), pista("escada_capela")),
            choices = listOf(
                opcao("lucio", "Puxar Lúcio para fora da fila sem ninguém ver", FURTIVO, "Teste de Furtividade.",
                    requer = all(noFlag("lucio_salvo"), flag("lucio_amigo"), noFlag("levados_sessao")), mostrarBloqueada = true,
                    teste = teste(Skill.FURTIVIDADE, 13),
                    sucesso = out("Vocês escondem Lúcio atrás de uma coluna e apagam a vela dele. O menino acorda. \"Lembrem de tocar o sino da igreja que afundou.\" Vocês o deixam escondido no confessionário, fora da fila.", marca("lucio_salvo"), missao("q_lucio", 0, QuestStatus.CONCLUIDA), acalma("1d2"), xp(40)),
                    falha = out("Um enfermeiro segura seu braço antes que você alcance Lúcio. O menino continua na fila.", abala("1")),
                    palavras = listOf("lúcio", "lucio", "puxar", "fila", "salvar", "menino")),
                opcao("descer", "Seguir os pacientes pela escada sob o altar", MOVER, "A escada de pedra leva para baixo da ilha.",
                    sucesso = out("Vocês descem atrás das velas. A cada volta da escada, a água fica mais alta, mais morna, e o cantarolar dos internos fica mais grave, até parecer vir das paredes.", next = "c3_descida"),
                    umaVez = false, palavras = listOf("descer", "seguir", "escada", "procissão")),
            ),
        ),
    )
}
