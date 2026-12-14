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
            O barco de Mestre Arrais corta a água preta com um barulho de motor velho que parece alto demais. A vila fica para trás, com as pessoas ainda paradas dentro do mar, cada vez menores. Não há lua. Não há estrelas. Só a lanterna da proa, iluminando três braças de água e mais nada.

            No meio do canal, o motor engasga. O barco para. E alguma coisa muito grande passa embaixo dele, devagar, sem pressa, levantando o casco um palmo e baixando de novo, como um peito que respira.

            Arrais não se mexe. "Não olhem pra baixo", ele diz.
            """.trimIndent(),
            variants = listOf(
                delirio(4) to "Debaixo do barco, a coisa que passa tem janelas. Janelas acesas, de igreja.",
            ),
            aiBrief = "A travessia de barco pelo canal escuro até a ilha, sem lua. No meio do caminho o motor engasga e algo imenso passa por baixo do casco. Mestre Arrais pede que ninguém olhe para baixo e pode contar o que lembra de 1919.",
            npcs = listOf("arrais"),
            onEnter = listOf(revela("travessia"), revela("asilo")),
            choices = listOf(
                opcao("ouvir", "Perguntar a Arrais o que aconteceu em 1919", CONVERSAR, "Sem teste; ele quer contar.",
                    sucesso = out("""
                        Arrais acende o cachimbo de novo, com as mãos tremendo. "Junho de 1919. O doutor me pagou para levar uns pacientes novos. Vocês. Todos. Mais moços, mas eram vocês. E uma noviça de branco, que segurava a mão de cada um. Eu levei vocês até a ilha. Uma semana depois, o padre registrou trinta e um mortos." Ele olha para vocês com o olho bom. "Eu nunca trouxe ninguém de volta. Por isso eu cobro a volta adiantada, desde então."
                        """, pista("arrais_1919"), xp(15)),
                    palavras = listOf("1919", "perguntar", "arrais", "história", "lembra")),
                opcao("olhar_agua", "Olhar para baixo, pela borda do barco", INVESTIGAR, "Teste de Percepção. Arrais pediu para não olhar.",
                    teste = teste(Skill.PERCEPCAO, 13),
                    sucesso = out("""
                        A lanterna afunda na água preta e encontra pedra: a ponta de uma torre de igreja, de telhado quebrado, a dez braças, coberta de algas que se mexem contra a corrente. Dentro do campanário há uma luz verde. E na beira da luz, uma coisa se afasta, imensa e lenta, levando a luz com ela.
                        """, pista("igreja_afundada"), horror(12, "0", "1d3", "a coisa embaixo do barco"), xp(20)),
                    falha = out("""
                        Na água, logo abaixo da superfície, vocês veem rostos. Os seus rostos. De olhos fechados, de camisola de hospital, flutuando de pé, como quem dorme. Um deles abre os olhos.
                        """, horror(13, "1", "1d4", "os próprios rostos na água")),
                    palavras = listOf("olhar", "baixo", "água", "agua", "borda")),
                opcao("pular", "Pular na água para encontrar quem está chamando você", ARRISCAR, "Só quem delira ouve o chamado. Custa Lucidez.",
                    requer = delirio(4),
                    sucesso = out("""
                        Você está na água antes de pensar. Está morna. Lá embaixo, uma escada de pedra desce da ilha para o fundo, começando sob uma capela. Você vê tudo, muito nítido, por um segundo inteiro. Depois a mão enorme de Arrais te puxa pelos cabelos de volta para o barco, e você vomita água salgada no fundo do casco.
                        """, pista("escada_capela"), abala("1d2"), dano("1d4"), xp(20)),
                    palavras = listOf("pular", "água", "agua", "chamado", "mergulhar")),
                ir("chegar", "Esperar o motor pegar e seguir até a ilha", "c2_portao", palavras = listOf("seguir", "chegar", "ilha", "asilo", "motor")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Arrais conta o que sabe se perguntado com respeito."),
        ),
        Scene(
            "c2_portao", 2, "Santa Clara do Mar", "asilo", "cena_asilo",
            """
            O barco encosta num cais de pedra. Uma escadaria sobe pela rocha negra até um portão de ferro, e atrás do portão, o asilo: um casarão de três andares, de janelas gradeadas, com as paredes manchadas de sal como lágrimas secas. Na fachada, em letras de ferro: ASILO DE ALIENADOS SANTA CLARA DO MAR, 1898.

            O portão se abre antes de vocês tocarem. Um homem alto de terno cinza, pincenê de ouro e cabelos grisalhos penteados com brilhantina espera vocês no alto da escada, com as mãos nas costas, como um anfitrião.

            "Sejam bem-vindos de volta", diz o Dr. Otaviano Ferraz. "Eu sabia que vocês viriam. A Turma de 1919 sempre volta."

            Atrás dele, encostada no batente, uma freira jovem de hábito cinza olha para vocês com os olhos arregalados e balança a cabeça, devagar, dizendo "não" sem som. O doutor não se vira para ela. Nem uma vez.
            """.trimIndent(),
            aiBrief = "Chegada ao Asilo Santa Clara do Mar, casarão gradeado na ilha. O Dr. Otaviano Ferraz recebe o grupo como 'a Turma de 1919', gentil e seguro. Irmã Celeste, a freira das cartas, está atrás dele balançando a cabeça; o doutor nunca olha para ela (ela está morta e só os investigadores a veem).",
            npcs = listOf("ferraz", "celeste"),
            onEnter = listOf(revela("asilo"), conhece("ferraz"), conhece("celeste"), marco("ferraz"), pista("turma_1919")),
            choices = listOf(
                opcao("ler_ferraz", "Estudar o rosto do doutor enquanto ele fala", INVESTIGAR, "Teste de Perspicácia.",
                    teste = teste(Skill.PERSPICACIA, 13, vantagemSe = origem("policial"), porque = "Você já interrogou muita gente que sorri demais"),
                    sucesso = out("""
                        Ele não pisca. Quase nunca. E toda vez que fala da Irmã Celeste, os olhos dele vão, por um instante, para o chão, para baixo, para algum lugar sob o asilo, como quem confere se uma porta continua fechada. Ele não está mentindo sobre vocês. Ele está mentindo sobre ela.
                        """, xp(15)),
                    falha = out("O doutor é exatamente o que parece: um médico paciente e educado. É isso que dá medo."),
                    palavras = listOf("rosto", "estudar", "doutor", "mentira", "perspicácia")),
                opcao("entrar", "Aceitar os quartos que o doutor oferece", MOVER, "Descanso curto. Os quartos são os mesmos de 1919.",
                    sucesso = out("""
                        Os quartos são no térreo, com camas de ferro pintadas de branco e janelas com grade. Na cabeceira de cada cama, uma plaquinha de latão com o nome de cada um de vocês, igual à da pensão. "Descansem", diz o doutor, e fecha a porta. Não tranca. Vocês verificam três vezes. Não tranca.
                        """, descanso(false), next = "c2_patio")),
            ),
        ),
        Scene(
            "c2_patio", 2, "O pátio interno", "asilo", "cena_patio",
            """
            O asilo é construído em volta de um pátio quadrado, com uma fonte seca no meio e galerias de arcos nos três andares. Lâmpadas elétricas fracas zumbem nos corredores. De algum lugar vem um cantarolar de muitas vozes, de boca fechada: a mesma melodia da vila.

            À esquerda, a enfermaria geral. À direita, a escada para o arquivo e o gabinete do diretor. No fundo, a porta de vidro fosco da hidroterapia, de onde sai vapor. Na ponta do pátio, a capela. E um corredor que termina numa porta de ferro com uma corrente: a Ala Leste.
            """.trimIndent(),
            variants = listOf(
                flag("celeste_encontrada") to "Agora vocês sabem. Toda vez que passam pela porta da hidroterapia, ouvem, lá dentro, uma freira cantarolando a cantiga do Breu.",
                all(noFlag("celeste_encontrada"), visited("c2_enfermaria")) to "Irmã Celeste está sempre um corredor à frente de vocês. Os enfermeiros passam por ela sem desviar. Ninguém pede licença.",
                delirio(4) to "A fonte seca do pátio está cheia de água agora. Na superfície, refletido, o pátio está de cabeça para baixo, e há gente andando nele.",
            ),
            aiBrief = "Pátio central do asilo, com galerias de arcos, lâmpadas fracas e o cantarolar dos internos. Daqui se vai à enfermaria, ao arquivo, ao gabinete do diretor, à hidroterapia, à capela e à Ala Leste (trancada desde 1919).",
            npcs = listOf("celeste", "ferraz"),
            onEnter = listOf(missao("q_carta", 1)),
            choices = listOf(
                ir("ir_enfermaria", "Entrar na enfermaria geral", "c2_enfermaria", palavras = listOf("enfermaria", "internos", "pacientes", "lúcio", "lucio")),
                ir("ir_arquivo", "Subir para o arquivo", "c2_arquivo", palavras = listOf("arquivo", "fichas", "documentos")),
                ir("ir_diretor", "Ir ao gabinete do diretor", "c2_diretor", palavras = listOf("gabinete", "diretor", "doutor", "escritório")),
                ir("ir_hidro", "Abrir a porta de vidro fosco da hidroterapia", "c2_hidroterapia", palavras = listOf("hidroterapia", "banheiras", "vapor", "água")),
                ir("ir_capela", "Ir até a capela", "c2_capela", palavras = listOf("capela", "altar", "rezar")),
                ir("ir_ala_leste", "Abrir a porta de ferro da Ala Leste", "c2_ala_leste", requer = item("chave_ala_leste"),
                    dica = "Precisa da chave.", palavras = listOf("ala leste", "leste", "porta de ferro", "corrente")),
                opcao("noite", "Ficar no pátio e observar a rotina da noite", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12),
                    sucesso = out("""
                        À meia-noite, os enfermeiros passam com bandejas de copinhos: o remédio da noite. Mas não são todos os enfermeiros. Os de olhos vermelhos, os que não dormem, usam um terço de contas pretas no pulso e, quando passam pela capela, não se benzem: põem a mão aberta no chão. Eles rezam para baixo.
                        """, xp(15)),
                    falha = out("Enfermeiros passam com bandejas. Internos cantarolam. A noite se arrasta como um corpo molhado."),
                    palavras = listOf("observar", "rotina", "pátio", "patio", "noite", "vigiar")),
                opcao("sessao", "Esperar a meia-noite da lua nova", DECIDIR, "Quando vocês tiverem visto o bastante, a Grande Sessão começa.",
                    requer = investigouOAsilo, mostrarBloqueada = true,
                    sucesso = out("As luzes do asilo piscam e se apagam todas ao mesmo tempo. O cantarolar dos internos para. No silêncio, vocês ouvem passos descalços, muitos, indo na direção da capela.", next = "c2_sessao"),
                    palavras = listOf("esperar", "meia-noite", "sessão", "sessao")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "O asilo de noite: enfermeiros da Irmandade vigiam; internos cantarolam dormindo."),
        ),
        Scene(
            "c2_enfermaria", 2, "A enfermaria geral", "asilo", "cena_enfermaria",
            """
            Duas fileiras de camas de ferro, trinta de cada lado, sob janelas altas com grades. Em cada cama, um interno de camisola branca, de barriga para cima, de olhos fechados, cantarolando a mesma melodia de boca fechada. Todos ao mesmo tempo. Todos no mesmo tom. Quando um respira, todos respiram.

            Na última cama, perto da janela, um menino de cabelo raspado está acordado, sentado, desenhando com um toco de carvão num caderno. Ele não levanta a cabeça. "Vocês demoraram", diz Lúcio.
            """.trimIndent(),
            variants = listOf(
                flag("lucio_salvo") to "A última cama está vazia. Só o caderno de desenhos ficou, aberto numa folha em branco.",
                delirio(4) to "Os internos não estão cantarolando. Você percebe agora: estão dizendo o seu nome, devagar, sílaba por sílaba, cada um uma sílaba.",
            ),
            aiBrief = "A enfermaria geral: sessenta internos sedados que cantarolam dormindo, todos ao mesmo tempo, respirando juntos. Lúcio, menino de nove anos, está acordado e desenha a porta no fundo do mar. Ele sabe coisas pelos sonhos.",
            npcs = listOf("lucio"),
            onEnter = listOf(conhece("lucio"), missao("q_lucio", 0)),
            choices = listOf(
                opcao("examinar", "Examinar um dos internos adormecidos", INVESTIGAR, "Teste de Medicina.",
                    teste = teste(Skill.MEDICINA, 12, vantagemSe = any(classe("medica"), origem("estudante")), porque = "Você conhece esse tipo de sedação"),
                    sucesso = out("""
                        Pupilas mínimas, pulso lento, cheiro de barbitúrico no hálito: doses de cavalo, todas as noites. Mas há outra coisa. Debaixo das pálpebras, os olhos de todos se movem juntos, para a esquerda, para a direita, como se assistissem à mesma cena. Você levanta a pálpebra de uma mulher. O olho dela está olhando para você. Do fundo do sono, ela está olhando para você.
                        """, horror(12, "0", "1d3", "o olho que olha do fundo do sono"), xp(20)),
                    falha = out("Os internos estão sedados, muito sedados. Você não sabe com o quê. Você não sabe como alguém consegue cantar dormindo assim."),
                    palavras = listOf("examinar", "interno", "paciente", "medicina", "dormindo")),
                opcao("esconder_lucio", "Esconder Lúcio e levá-lo até o barco de Arrais", FURTIVO, "Teste de Furtividade. O menino confia em vocês?",
                    requer = flag("lucio_amigo"), mostrarBloqueada = true,
                    teste = teste(Skill.FURTIVIDADE, 13),
                    sucesso = out("""
                        Vocês enrolam Lúcio num cobertor e descem pela escada de serviço até o cais. Arrais, que esperava fumando, pega o menino no colo sem perguntar nada. "Esse eu levo de volta", ele diz. "Esse eu levo." Lúcio acena para vocês do barco. "Lembrem do sino", ele grita.
                        """, marca("lucio_salvo"), missao("q_lucio", 0, QuestStatus.CONCLUIDA), relacao("vila", 1), acalma("1d2"), xp(40)),
                    falha = out("""
                        No meio da escada de serviço, um enfermeiro de olhos vermelhos aparece no patamar. Ele olha para o menino, olha para vocês, e sorri. "Ele tem sessão hoje", diz, e leva Lúcio de volta para a cama pela mão. O menino não chora. Só olha para vocês.
                        """, abala("1")),
                    palavras = listOf("esconder", "levar", "lúcio", "lucio", "salvar", "barco")),
                ir("voltar", "Voltar ao pátio", "c2_patio", palavras = listOf("voltar", "pátio", "patio", "sair")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Lúcio responde a perguntas simples, como uma criança, mas com coisas que ouviu em sonho."),
        ),
        Scene(
            "c2_arquivo", 2, "O arquivo", "asilo", "cena_arquivo_asilo",
            """
            O arquivo fica no sótão, sob o telhado, onde a chuva bate como dedos. Estantes de madeira até o teto, pastas amarradas com barbante, cheiro de papel úmido e de rato. Uma lâmpada nua balança sozinha, embora não haja vento.

            Numa gaveta separada, com uma etiqueta escrita à mão: "SONO PROFUNDO — TURMA DE 1919 — NÃO DESCARTAR".
            """.trimIndent(),
            variants = listOf(
                delirio(4) to "Nas fotos das pastas abertas, os rostos se viram devagar para acompanhar você pela sala.",
            ),
            aiBrief = "O arquivo no sótão do asilo, cheio de pastas úmidas. Uma gaveta guarda as fichas da 'Turma de 1919', com fotos dos investigadores mais jovens, registros do Sono Profundo e a nota de que a morte deles foi registrada 'para fins administrativos'.",
            choices = listOf(
                opcao("fichas", "Abrir a gaveta da Turma de 1919", INVESTIGAR, "Teste de Investigação. Rápido, antes que alguém suba.",
                    teste = teste(Skill.INVESTIGACAO, 12),
                    sucesso = out("""
                        As fichas têm as fotos de vocês. Mais jovens, de cabeça raspada, com olhos de quem não está mais ali. Cada ficha tem o mesmo carimbo: "SONO PROFUNDO — SESSÕES 1 A 47". E, na última página, a letra fina do Dr. Ferraz: "Sessão 47: os pacientes atravessaram e voltaram. Fecharam a fresta sozinhos. Indicada supressão completa da memória. Óbito registrado para fins administrativos. Liberar em agosto, separados, com identidades novas."

                        Vocês nunca morreram. Vocês foram apagados e soltos no mundo, cada um para um lado. E, mesmo assim, voltaram.
                        """, ganha("ficha_paciente"), pista("fichas"), missao("q_1919", 0),
                        horror(13, "1", "1d6", "as próprias fotos de 1919"), xp(30)),
                    falha = out("""
                        Vocês acham as fichas: as fotos de vocês, mais jovens, de cabeça raspada, e o carimbo "SONO PROFUNDO — SESSÕES 1 A 47". Mas demoraram demais. A escada range. "Achei vocês", diz uma voz grossa na porta. É Damião, o enfermeiro-chefe, e ele não veio sozinho.
                        """, ganha("ficha_paciente"), pista("fichas"), missao("q_1919", 0), horror(13, "1", "1d6", "as próprias fotos de 1919"),
                        combate = "e_enfermeiros"),
                    palavras = listOf("gaveta", "fichas", "1919", "turma", "abrir", "pastas")),
                opcao("ler_tudo", "Ler as anotações das sessões, uma por uma", INVESTIGAR, "Teste de Intuição (resistir ao que está escrito).",
                    requer = clue("fichas"),
                    teste = testeAtributo(Attr.INU, 12),
                    sucesso = out("""
                        Sessão 12: "Os pacientes relatam o mesmo sonho." Sessão 23: "Os pacientes desenham a mesma porta." Sessão 31: "Os pacientes falam, dormindo, uma língua que não existe." Sessão 40: "Um dos pacientes pede para ficar do lado de lá. Os outros o puxam de volta." Sessão 46: "A noviça Celeste se recusa a continuar. Transferida." Vocês terminam de ler com as mãos firmes. Vocês entendem: vocês já fecharam essa porta uma vez.
                        """, acalma("1"), xp(20)),
                    falha = out("A letra do doutor fica cada vez menor, cada vez mais apertada, até que nas últimas páginas não é mais letra: são ondas, desenhadas uma em cima da outra, até o papel rasgar.", abala("1d3")),
                    palavras = listOf("ler", "anotações", "sessões")),
                ir("voltar", "Descer de volta ao pátio", "c2_patio", palavras = listOf("voltar", "descer", "pátio", "patio")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Os papéis do arquivo contam a história do Sono Profundo, se lidos com calma."),
        ),
        Scene(
            "c2_diretor", 2, "O gabinete do diretor", "asilo", "cena_diretor",
            """
            O gabinete do Dr. Ferraz é limpo, quente e arrumado demais. Diplomas de Paris e de Viena na parede, um divã de couro, um aquário enorme e vazio, sem água, com areia e conchas no fundo. Sobre a mesa, um metrônomo marcando um compasso lento. Ninguém o pôs para funcionar.

            Atrás da mesa, uma estante com livros de capa sem título, e uma gaveta com fechadura de latão.
            """.trimIndent(),
            variants = listOf(
                flag("ferraz_desconfia") to "Na cadeira do diretor, um bilhete com a letra fina dele: 'Por favor, não mexam nas minhas coisas. Com carinho, O. F.'",
                delirio(4) to "O aquário vazio não está vazio. Há algo se mexendo na areia, devagar, do tamanho de uma mão.",
            ),
            aiBrief = "Gabinete elegante do Dr. Ferraz: diplomas, divã, um aquário seco, um metrônomo que marca sozinho. Na gaveta trancada, o diário clínico de sete anos, com o plano da Grande Sessão e o nome verdadeiro da entidade. Na estante, livros proibidos.",
            choices = listOf(
                opcao("gaveta", "Abrir a gaveta trancada da mesa", FURTIVO, "Teste de Ladinagem.",
                    teste = teste(Skill.LADINAGEM, 13, vantagemSe = item("ferramentas_ladrao"), porque = "Você tem gazuas"),
                    sucesso = out("""
                        Dentro, um caderno de capa de couro: o diário clínico do doutor, de 1919 a 1926. As primeiras páginas são de um médico. As últimas, de outra coisa. "A Turma de 1919 abriu uma fresta e a fechou por medo. Eu vou abrir de vez. Na lua nova de junho, maré de sizígia, todos os internos sedados ao mesmo tempo diante da Porta. Sessenta mentes sonhando o mesmo sonho. E a Turma, se voltar, como a Celeste me garantiu que voltaria. Eles conhecem o caminho." Numa página inteira, letra por letra, com a pena rasgando o papel: THAL-NHUUN.
                        """, ganha("diario_ferraz"), pista("diario_ferraz"), pista("plano_ferraz"), pista("nome_verdadeiro"),
                        horror(12, "1", "1d4", "o diário do doutor"), xp(35)),
                    falha = out("""
                        A gazua quebra dentro da fechadura com um estalo. No mesmo instante, o metrônomo para. "Procurando alguma coisa?", diz o Dr. Ferraz, da porta, com um sorriso paciente. Ele não chama ninguém. Não precisa. "Amanhã eu mostro tudo a vocês. Prometo." Ele espera vocês saírem.
                        """, marca("ferraz_desconfia"), next = "c2_patio"),
                    palavras = listOf("gaveta", "abrir", "fechadura", "diário", "diario")),
                opcao("forcar", "Arrombar a gaveta com o que estiver à mão", ARRISCAR, "Teste de Atletismo. Vai fazer barulho.",
                    requer = all(Cond.Used("c2_diretor", "gaveta"), not(clue("diario_ferraz"))),
                    teste = teste(Skill.ATLETISMO, 12),
                    sucesso = out("""
                        A madeira estala, a gaveta cede, e o barulho ecoa pelo asilo inteiro. Vocês pegam o diário clínico do doutor: sete anos de anotações, o plano da Grande Sessão na lua nova e, numa página inteira, letra por letra: THAL-NHUUN. Passos pesados sobem a escada correndo.
                        """, ganha("diario_ferraz"), pista("diario_ferraz"), pista("plano_ferraz"), pista("nome_verdadeiro"),
                        horror(12, "1", "1d4", "o diário do doutor"), combate = "e_enfermeiros"),
                    falha = out("A gaveta não cede, mas a mesa inteira tomba, e o barulho atravessa o asilo. Passos pesados sobem a escada correndo.", combate = "e_enfermeiros"),
                    palavras = listOf("arrombar", "forçar", "quebrar")),
                opcao("estante", "Examinar os livros sem título da estante", INVESTIGAR, "Teste de Arcanismo.",
                    teste = teste(Skill.ARCANISMO, 12, vantagemSe = any(origem("bibliofilo"), classe("ocultista")), porque = "Você já viu livros como esses"),
                    sucesso = out("""
                        São livros que não deviam existir: um tratado em latim sobre 'os que sonham sob as águas', um caderno de marinheiro holandês de 1749 descrevendo uma igreja que afundou 'puxada de baixo', e uma conferência do próprio Ferraz, em Viena, com a palavra 'inconsciente' riscada e trocada por 'Ele'. Uma frase sublinhada várias vezes: "O nome, dito ao contrário, faz o sonhador virar de lado e dormir mais fundo."
                        """, pista("igreja_afundada"), xp(20)),
                    falha = out("As letras dos livros não ficam paradas. Você fecha o primeiro antes de entender por quê.", abala("1")),
                    palavras = listOf("estante", "livros", "ler", "arcanismo")),
                ir("voltar", "Voltar ao pátio", "c2_patio", palavras = listOf("voltar", "sair", "pátio", "patio")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "O gabinete guarda os segredos do doutor; ser pego aqui é perigoso."),
        ),
        Scene(
            "c2_hidroterapia", 2, "A hidroterapia", "asilo", "cena_hidroterapia",
            """
            Uma sala comprida de azulejos brancos, quente e cheia de vapor. Doze banheiras de louça em fileira, cada uma coberta com uma lona presa por fivelas de couro, com um buraco só para a cabeça. Em cada buraco, a cabeça de um interno adormecido, com os olhos se mexendo sob as pálpebras.

            No fundo da sala, um alçapão de ferro aberto dá para a cisterna: água escura e morna, que sobe e desce devagar, como se respirasse junto com o mar.

            Ninguém está cantarolando aqui. Só se ouve a água.
            """.trimIndent(),
            variants = listOf(
                flag("celeste_encontrada") to "A cisterna está quieta agora. Na beira, alguém deixou um terço de contas pretas.",
                all(celesteViva, clue("celeste_hidro")) to "Irmã Celeste disse que 'fica' aqui. Mas ela não está em lugar nenhum da sala.",
            ),
            aiBrief = "Sala de hidroterapia: banheiras de louça com internos presos sob lonas, vapor, azulejos brancos. No fundo, a cisterna de água morna que sobe e desce com a maré. Lá estão uma coisa que já foi um interno e o corpo de Irmã Celeste, morta há três semanas.",
            choices = listOf(
                opcao("cisterna", "Iluminar a cisterna no fundo da sala", INVESTIGAR, "Algo se mexe lá embaixo.",
                    combate = "e_banheira", sucesso = out("A luz da lanterna desce pela água morna e encontra o fundo. E o fundo se mexe."),
                    palavras = listOf("cisterna", "iluminar", "fundo", "alçapão", "água")),
                opcao("corpo", "Puxar o que flutua no fundo da cisterna", INVESTIGAR, "O que quer que seja, vai custar caro.",
                    requer = all(Cond.Used("c2_hidroterapia", "cisterna"), celesteViva),
                    sucesso = out("""
                        Vocês puxam com uma vara de ferro e com as próprias mãos. O hábito cinza sobe primeiro, pesado de água. Depois o resto. É Irmã Celeste. A pele branca e enrugada de três semanas debaixo d'água, os olhos abertos, um sorriso calmo. No punho fechado, uma folha de papel encharcada com uma lista de nomes. Os nomes de vocês, riscados um por um, e embaixo: "Chamei todos. Agora eu posso dormir."

                        Vocês conversaram com ela hoje. Ela entregou uma chave a vocês. A chave ainda está molhada.
                        """, pista("celeste_morta"), marca("celeste_encontrada"), marco("celeste"), missao("q_celeste", 0),
                        horror(15, "1d3", "1d8", "o corpo de Irmã Celeste"), xp(50)),
                    palavras = listOf("puxar", "corpo", "flutua", "hábito", "celeste")),
                opcao("rezar", "Fechar os olhos de Irmã Celeste e rezar por ela", CONVERSAR, "Teste de Perspicácia.",
                    requer = all(flag("celeste_encontrada"), noFlag("celeste_sepultada")),
                    teste = teste(Skill.PERSPICACIA, 11, vantagemSe = any(classe("religioso"), origem("seminarista")), porque = "Você sabe encomendar uma alma"),
                    sucesso = out("""
                        Vocês fecham os olhos dela, cruzam as mãos dela sobre o peito e rezam, cada um do seu jeito. Enrolam o corpo num lençol branco para levá-lo à vila, se houver volta. Por um momento, o vapor da sala toma a forma de uma moça de véu, que inclina a cabeça para vocês, agradecida, e se desfaz.
                        """, marca("celeste_sepultada"), missao("q_celeste", 1, QuestStatus.CONCLUIDA), acalma("1d4"), xp(30)),
                    falha = out("As palavras não vêm. Vocês cobrem o rosto dela com um lençol e ficam em silêncio. Já é alguma coisa.", marca("celeste_sepultada"), missao("q_celeste", 1, QuestStatus.CONCLUIDA), acalma("1")),
                    palavras = listOf("rezar", "olhos", "celeste", "encomendar", "lençol")),
                opcao("soltar", "Soltar as fivelas de um interno e tirá-lo da banheira", CONVERSAR, "Teste de Medicina.",
                    teste = teste(Skill.MEDICINA, 12),
                    sucesso = out("O homem acorda tossindo e se agarra em vocês como um náufrago. 'Ele está acordando', ele repete, 'ele está virando de lado', até desmaiar de novo, mas de um sono normal, de gente.", relacao("asilo", 1), xp(15)),
                    falha = out("Vocês soltam as fivelas e o interno não acorda. Ele afunda na banheira, de olhos fechados, sorrindo, e vocês precisam segurar a cabeça dele fora d'água até prender as fivelas de novo.", abala("1")),
                    palavras = listOf("soltar", "fivelas", "interno", "banheira", "tirar")),
                ir("voltar", "Voltar ao pátio", "c2_patio", palavras = listOf("voltar", "sair", "pátio", "patio")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "A hidroterapia é úmida, quente e silenciosa demais."),
        ),
        Scene(
            "c2_ala_leste", 2, "A Ala Leste", "ala_leste", "cena_ala_leste",
            """
            A corrente cai, a porta de ferro geme, e o cheiro que sai é de quarto fechado há sete anos: poeira, mofo, mar. Um corredor estreito com seis portas de cada lado, sem luz. A lanterna mostra camas de ferro sem colchão, cadeiras com fivelas de couro, um penico enferrujado.

            E as paredes. As paredes de todos os quartos estão cobertas de escrita, de cima a baixo, a lápis, a carvão, a unha. A mesma frase, centenas de vezes: "NÃO ESQUEÇA". E outras, maiores, sublinhadas: "A PORTA É O SINO". "ALGUÉM TEM QUE FICAR".

            Vocês reconhecem a letra. Cada um de vocês reconhece a própria letra.
            """.trimIndent(),
            variants = listOf(
                delirio(4) to "Numa das camas sem colchão, alguém está deitado de costas para você, de camisola, com a cabeça raspada. Você conhece essa nuca. É a sua.",
            ),
            aiBrief = "A Ala Leste, fechada desde 1919: quartos onde a Turma de 1919 dormiu durante o Sono Profundo. As paredes estão cobertas de frases na letra dos próprios investigadores: 'NÃO ESQUEÇA', 'A PORTA É O SINO', 'ALGUÉM TEM QUE FICAR'.",
            onEnter = listOf(revela("ala_leste"), pista("paredes"), horror(14, "1", "1d6", "a própria letra nas paredes")),
            choices = listOf(
                opcao("cama", "Deitar na cama do seu antigo quarto e fechar os olhos", ARRISCAR, "Teste de Intuição. Talvez uma lembrança volte.",
                    teste = testeAtributo(Attr.INU, 13),
                    sucesso = out("""
                        O ferro da cama é frio nas costas. Você fecha os olhos e, por um instante, lembra: o cheiro de éter, a mão de uma noviça segurando a sua, a voz dela cantando a cantiga do Breu, e você dizendo para ela, com a boca dormente: "Promete. Quando a porta abrir de novo, chama a gente pelo nome." Ela prometeu.
                        """, pista("promessa"), acalma("1d2"), xp(30)),
                    falha = out("Você fecha os olhos e cai. Cai por muito tempo, dentro de água morna, até bater em alguma coisa de bronze. Você acorda no chão do quarto, com a boca cheia de gosto de sal.", abala("1d3")),
                    palavras = listOf("deitar", "cama", "quarto", "lembrar", "fechar os olhos")),
                opcao("paredes", "Ler tudo o que está escrito nas paredes", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 11),
                    sucesso = out("""
                        No meio do "NÃO ESQUEÇA" repetido, vocês acham frases diferentes, mais apertadas, escritas de cabeça para baixo, como se quem escreveu estivesse deitado. "O sino de lá não tem badalo." "O badalo caiu no chão da igreja velha." "Quando o sino de lá tocar, todos acordam." "Não deixe ser a criança." E, num canto, mais nova, de outra letra: "Eu vou chamar vocês. — C."
                        """, pista("sino_acorda"), xp(25)),
                    falha = out("As frases se repetem até perder o sentido. NÃO ESQUEÇA NÃO ESQUEÇA NÃO ESQUEÇA. Você esquece o que estava procurando.", abala("1")),
                    palavras = listOf("ler", "paredes", "escrito", "frases")),
                opcao("conversar_eu", "Sentar ao lado de quem está deitado na sua antiga cama", CONVERSAR, "Só quem delira vê alguém ali. Custa Lucidez.",
                    requer = delirio(4),
                    sucesso = out("""
                        Você senta na beira da cama. O você de 1919 não se vira. Ele fala com a voz rouca de quem não usa a voz há meses: "Em 1919, um de nós quis ficar do lado de lá, pra segurar a porta. A gente não deixou. Por isso ela não fechou direito." Uma pausa. "Dessa vez, alguém vai ter que ficar. Só não deixa ser a criança." Quando você toca o ombro dele, é só um lençol velho, molhado.
                        """, pista("promessa"), pista("sino_acorda"), abala("1d2"), xp(25)),
                    palavras = listOf("sentar", "conversar", "deitado", "eu mesmo")),
                ir("voltar", "Voltar ao pátio", "c2_patio", palavras = listOf("voltar", "sair", "pátio", "patio")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Os quartos da Ala Leste guardam o que a Turma de 1919 quis lembrar."),
        ),
        Scene(
            "c2_capela", 2, "A capela do asilo", "asilo", "cena_capela",
            """
            A capela é pequena, de bancos escuros, com um Cristo de madeira de braços abertos sobre o altar. Na maré cheia, a água do mar entra por baixo da porta e cobre o chão até o tornozelo, fria, cheirando a alga. As velas estão acesas, embora ninguém venha rezar aqui há anos.

            Debaixo do altar, a água faz um redemoinho pequeno, constante, como se escoasse por um ralo.
            """.trimIndent(),
            variants = listOf(
                clue("escada_capela") to "Vocês sabem o que tem embaixo do altar: uma escada de pedra que desce até a igreja afundada.",
                delirio(4) to "O Cristo de madeira abriu os olhos. Os olhos dele são de vidro verde, como os de um peixe.",
            ),
            aiBrief = "Capela do asilo, alagada até o tornozelo na maré cheia, com um Cristo de madeira e velas acesas sozinhas. Debaixo do altar, um redemoinho: ali começa a escada de pedra que desce até a igreja afundada de 1749.",
            choices = listOf(
                opcao("altar", "Procurar a passagem debaixo do altar", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 12, vantagemSe = clue("escada_capela"), porque = "Vocês já sabem que ela existe"),
                    sucesso = out("Vocês empurram a pedra do altar e ela gira, pesada, sobre um eixo de ferro. Embaixo, degraus de pedra descem em espiral para o escuro, molhados, cobertos de cracas. Do fundo sobe um ar morno e um som de água. E muito longe, quase inaudível, um sino sem badalo balançando.", pista("escada_capela"), xp(20)),
                    falha = out("A pedra do altar não se move. Mas o redemoinho debaixo dela fica mais forte por um instante, como se alguém lá embaixo tivesse respirado fundo.", pista("escada_capela")),
                    palavras = listOf("altar", "passagem", "procurar", "escada", "redemoinho")),
                opcao("rezar", "Rezar de joelhos na água fria", DESCANSAR, "Descanso curto e um pouco de paz, uma vez.",
                    sucesso = out("A água fria nos joelhos ajuda a ficar acordado. As velas tremem e não apagam. Por alguns minutos, o asilo fica em silêncio, e é um silêncio bom.", descanso(false), acalma("1d2"))),
                ir("voltar", "Voltar ao pátio", "c2_patio", palavras = listOf("voltar", "sair", "pátio", "patio")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "A capela alagada esconde a passagem para o fundo."),
        ),
        Scene(
            "c2_contencao", 2, "Contenção", "asilo", "cena_contencao",
            """
            Vocês acordam com a boca seca e a cabeça pesada como chumbo, em camisas de força, amarrados a cadeiras de ferro numa sala de azulejos brancos. Um dos enfermeiros está sentado na porta, lendo uma revista, de costas.

            O Dr. Ferraz entra, puxa uma cadeira e senta diante de vocês, com as pernas cruzadas. "Ninguém vai machucar vocês", ele diz, com sinceridade. "Eu preciso de vocês. Vocês são os únicos que já atravessaram e voltaram. Hoje à noite, na Grande Sessão, vocês vão mostrar o caminho para os outros. Como em 1919." Ele ajeita o pincenê. "Só que, desta vez, ninguém fecha a porta."
            """.trimIndent(),
            variants = listOf(
                celesteViva to "No canto da sala, sem que o enfermeiro veja, Irmã Celeste leva o dedo aos lábios.",
            ),
            aiBrief = "Capturados pela Irmandade do Sono: os investigadores estão em camisas de força numa sala de azulejos. O Dr. Ferraz explica, gentil, que precisa deles vivos para a Grande Sessão. Há como escapar, ou esperar.",
            onEnter = listOf(marca("capturados"), marca("ferraz_desconfia")),
            choices = listOf(
                opcao("soltar", "Se contorcer até soltar a camisa de força", ARRISCAR, "Teste de Acrobacia.",
                    teste = teste(Skill.ACROBACIA, 13),
                    sucesso = out("Você desloca o ombro com um estalo surdo, morde o grito e solta a primeira fivela. Depois as dos outros. Quando o enfermeiro levanta os olhos da revista, a sala está vazia e a janela aberta.", dano("1d4"), xp(25), next = "c2_patio"),
                    falha = out("As fivelas não cedem. O couro aperta mais a cada movimento. O enfermeiro ri sem tirar os olhos da revista.", abala("1")),
                    palavras = listOf("soltar", "camisa", "fivelas", "contorcer", "escapar")),
                opcao("enganar", "Fingir uma convulsão para o enfermeiro se aproximar", ARRISCAR, "Teste de Enganação.",
                    teste = teste(Skill.ENGANACAO, 12),
                    sucesso = out("O enfermeiro se aproxima, assustado, e afrouxa as fivelas para você não se machucar. É tudo o que vocês precisam. Um minuto depois, ele está amarrado na sua cadeira, e vocês, no corredor.", xp(25), next = "c2_patio"),
                    falha = out("'Boa tentativa', diz o enfermeiro, e aperta as fivelas mais um furo.", abala("1")),
                    palavras = listOf("fingir", "convulsão", "enganar", "enfermeiro")),
                opcao("celeste", "Olhar para Irmã Celeste e esperar", CONVERSAR, "Ela ainda pode ajudar.",
                    requer = celesteViva,
                    sucesso = out("Irmã Celeste se ajoelha atrás das cadeiras. Os dedos dela são gelados e molhados, e as fivelas se abrem uma a uma, sem som. Quando vocês se viram para agradecer, só há uma poça de água no chão de azulejo.", next = "c2_patio"),
                    palavras = listOf("celeste", "irmã", "esperar", "freira")),
                opcao("esperar", "Esperar a Grande Sessão", DECIDIR, "Eles vão levar vocês até a Porta de qualquer jeito.",
                    sucesso = out("Vocês esperam. À meia-noite, as luzes se apagam. Mãos firmes desamarram as cadeiras e conduzem vocês, ainda de camisa de força, na direção da capela.", next = "c2_sessao"),
                    palavras = listOf("esperar", "sessão", "sessao", "aguardar")),
            ),
        ),
        Scene(
            "c2_sessao", 2, "A Grande Sessão", "asilo", "cena_sessao",
            """
            Meia-noite da lua nova. Todas as luzes do asilo se apagam ao mesmo tempo. Nos corredores, os internos saem dos quartos em fila, de camisola branca, de olhos fechados, cada um com uma vela acesa na mão, e caminham para a capela. Os enfermeiros da Irmandade vão ao lado, de terço no pulso, rezando para baixo.

            No fim da fila vem o Dr. Ferraz, de avental branco sobre o terno, com um bisturi de prata no bolso do colete. A pedra do altar já está girada. A procissão desce, vela por vela, pela escada de pedra, para dentro da ilha.

            No meio da fila, segurando a vela com as duas mãos, vai Lúcio.
            """.trimIndent(),
            variants = listOf(
                flag("lucio_salvo") to "Lúcio não está na fila. Ele está com Arrais, no barco. Pelo menos ele.",
            ),
            aiBrief = "A Grande Sessão começa: à meia-noite os internos, sonâmbulos e com velas, descem em procissão pela escada sob o altar da capela, guiados pelos enfermeiros da Irmandade e pelo Dr. Ferraz. Lúcio está na fila, a menos que já tenha sido salvo. Fim do Ato II.",
            onEnter = listOf(marco("ato2"), revela("fundo"), missao("q_carta", 2), pista("escada_capela")),
            choices = listOf(
                opcao("lucio", "Puxar Lúcio para fora da fila sem ninguém ver", FURTIVO, "Teste de Furtividade.",
                    requer = all(noFlag("lucio_salvo"), flag("lucio_amigo")), mostrarBloqueada = true,
                    teste = teste(Skill.FURTIVIDADE, 13),
                    sucesso = out("Vocês puxam Lúcio para trás de uma coluna e apagam a vela dele com os dedos. Ele acorda de repente, assustado, e reconhece vocês. 'O sino', ele sussurra. 'Não esqueçam do sino.' Vocês o escondem num confessionário, enrolado no casaco de alguém.", marca("lucio_salvo"), missao("q_lucio", 0, QuestStatus.CONCLUIDA), acalma("1d2"), xp(40)),
                    falha = out("Um enfermeiro segura o braço de vocês com força de ferro e balança a cabeça, devagar. Lúcio continua descendo, vela na mão, de olhos fechados.", abala("1")),
                    palavras = listOf("lúcio", "lucio", "puxar", "fila", "salvar", "menino")),
                opcao("descer", "Descer atrás da procissão", MOVER, "A escada de pedra leva para baixo da ilha.",
                    sucesso = out("Vocês descem atrás das velas. A cada volta da escada, a água fica mais alta, mais morna, e o cantarolar dos internos fica mais grave, até parecer vir das paredes.", next = "c3_descida"),
                    umaVez = false, palavras = listOf("descer", "seguir", "escada", "procissão")),
            ),
        ),
    )
}
