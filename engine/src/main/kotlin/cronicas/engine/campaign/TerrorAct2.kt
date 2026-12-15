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
            No meio do canal, o motor falha. O barco para no escuro.

            Algo grande passa por baixo do casco. O barco sobe e desce devagar. Mestre Arrais segura a borda com as duas mãos. "Não olhem pra baixo."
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
                        Na água, logo abaixo da superfície, vocês veem rostos. Os seus rostos. De olhos fechados, de camisola de hospital, flutuando de pé, como quem dorme. Um deles abre os olhos.
                        """, horror(13, "1", "1d4", "os próprios rostos na água")),
                    palavras = listOf("olhar", "baixo", "água", "agua", "borda")),
                opcao("pular", "Pular na água para encontrar quem está chamando você", ARRISCAR, "Só quem delira ouve o chamado. Custa Lucidez.",
                    requer = delirio(4),
                    sucesso = out("""
                        Ao cair na água morna, você vê uma escada de pedra. Ela começa sob a capela da ilha e desce até o fundo do mar. Arrais puxa você de volta para o barco.
                        """, pista("escada_capela"), abala("1d2"), dano("1d4"), xp(20)),
                    palavras = listOf("pular", "água", "agua", "chamado", "mergulhar")),
                ir("chegar", "Esperar o motor pegar e seguir até a ilha", "c2_portao", palavras = listOf("seguir", "chegar", "ilha", "asilo", "motor")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Arrais conta o que sabe se perguntado com respeito."),
        ),
        Scene(
            "c2_portao", 2, "Santa Clara do Mar", "asilo", "cena_asilo",
            """
            O portão do Asilo Santa Clara do Mar se abre antes que vocês toquem nele. O diretor do asilo, Dr. Otaviano Ferraz, espera no alto da escada.

            "Bem-vindos de volta. A turma de 1919 sempre volta."

            Atrás do médico, uma jovem freira olha para vocês e balança a cabeça em sinal de aviso. Ferraz não percebe.
            """.trimIndent(),
            aiBrief = "Chegada ao Asilo Santa Clara do Mar, casarão gradeado na ilha. O Dr. Otaviano Ferraz recebe o grupo como 'a Turma de 1919', gentil e seguro. Irmã Celeste, a freira das cartas, está atrás dele balançando a cabeça; o doutor nunca olha para ela (ela está morta e só os investigadores a veem).",
            npcs = listOf("ferraz", "celeste"),
            onEnter = listOf(revela("asilo"), conhece("ferraz"), conhece("celeste"), marco("ferraz"), pista("turma_1919")),
            choices = listOf(
                opcao("ler_ferraz", "Estudar o rosto do doutor enquanto ele fala", INVESTIGAR, "Teste de Perspicácia.",
                    teste = teste(Skill.PERSPICACIA, 13, vantagemSe = origem("policial"), porque = "Você já interrogou muita gente que sorri demais"),
                    sucesso = out("""
                        O doutor quase não pisca. Sempre que menciona a Irmã Celeste, olha para o chão, como se tentasse ouvir algo sob o asilo. Ele disse a verdade sobre vocês, mas mentiu sobre ela.
                        """, xp(15)),
                    falha = out("O doutor é exatamente o que parece: um médico paciente e educado. É isso que dá medo."),
                    palavras = listOf("rosto", "estudar", "doutor", "mentira", "perspicácia")),
                opcao("entrar", "Aceitar os quartos que o doutor oferece", MOVER, "Descanso curto. Os quartos são os mesmos de 1919.",
                    sucesso = out("""
                        Nos quartos do térreo, cada cama tem uma placa com o nome de alguém do grupo. As placas são iguais às das chaves da pensão.

                        "Descansem." O doutor sai e fecha a porta. Vocês testam a maçaneta. A porta está destrancada.
                        """, descanso(false), next = "c2_patio")),
            ),
        ),
        Scene(
            "c2_patio", 2, "O pátio interno", "asilo", "cena_patio",
            """
            Do pátio do asilo, vocês ouvem a mesma música que os moradores cantavam a caminho do mar.

            À esquerda fica a enfermaria. A escada à direita leva ao arquivo e à sala do diretor. Ao fundo, sai vapor da sala de banhos, onde fazem a hidroterapia. Depois da capela fica a entrada da Ala Leste.
            """.trimIndent(),
            revisit = "Vocês voltam ao pátio. Os internos continuam cantarolando. Daqui se vai à enfermaria, à hidroterapia e à capela; a escada sobe para o arquivo e para o gabinete do diretor; a porta de ferro da Ala Leste fica depois da capela.",
            variants = listOf(
                all(flag("celeste_encontrada"), noFlag("celeste_sepultada")) to "Agora vocês sabem. Toda vez que passam pela porta da hidroterapia, ouvem, lá dentro, uma freira cantarolando a cantiga do Breu.",
                flag("celeste_sepultada") to "Desde que vocês rezaram por Irmã Celeste, a porta da hidroterapia fica em silêncio.",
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
                        À meia-noite, os enfermeiros distribuem o remédio em copinhos. Os que nunca dormem têm olhos vermelhos e usam um terço de contas pretas no pulso. Ao passar pela capela, eles se ajoelham e põem a palma da mão no chão. É assim que rezam.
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
            A enfermaria tem duas fileiras de trinta camas. Os pacientes estão dormindo, mas todos cantarolam a mesma música. Até as pausas para respirar acontecem ao mesmo tempo.

            Na última cama, um menino de cabelo raspado desenha com carvão num caderno. Sem levantar os olhos, ele diz: "Vocês demoraram." O nome dele, escrito na cabeceira, é Lúcio.
            """.trimIndent(),
            revisit = "Vocês voltam à enfermaria. Os sessenta internos continuam cantarolando dormindo, todos ao mesmo tempo. Na última cama, Lúcio continua desenhando e levanta os olhos quando vocês entram.",
            instead = listOf(
                flag("lucio_salvo") to "Vocês voltam à enfermaria. Os internos continuam cantarolando dormindo. A última cama está vazia: Lúcio está a salvo. Só o caderno de desenhos ficou, aberto numa folha em branco.",
            ),
            variants = listOf(
                delirio(4) to "Os internos não estão cantarolando. Você percebe agora: estão dizendo o seu nome, devagar, sílaba por sílaba, cada um uma sílaba.",
            ),
            aiBrief = "A enfermaria geral: sessenta internos sedados que cantarolam dormindo, todos ao mesmo tempo, respirando juntos. Consulte a descrição da última cama antes de mencionar Lúcio.",
            npcs = listOf("lucio"),
            onEnter = listOf(conhece("lucio"), missao("q_lucio", 0)),
            choices = listOf(
                opcao("examinar", "Examinar um dos internos adormecidos", INVESTIGAR, "Teste de Medicina.",
                    teste = teste(Skill.MEDICINA, 12, vantagemSe = any(classe("medica"), origem("estudante")), porque = "Você conhece esse tipo de sedação"),
                    sucesso = out("""
                        O pulso lento e as pupilas pequenas indicam que os pacientes receberam doses fortes de calmante. Mesmo dormindo, todos movem os olhos juntos, de um lado para o outro.

                        Você levanta a pálpebra de uma paciente. Ela olha direto para você.
                        """, horror(12, "0", "1d3", "o olho que olha do fundo do sono"), xp(20)),
                    falha = out("Os internos estão sedados, muito sedados. Você não sabe com o quê. Você não sabe como alguém consegue cantar dormindo assim."),
                    palavras = listOf("examinar", "interno", "paciente", "medicina", "dormindo")),
                opcao("esconder_lucio", "Esconder Lúcio e levá-lo até o barco de Arrais", FURTIVO, "Teste de Furtividade. O menino confia em vocês?",
                    requer = all(flag("lucio_amigo"), noFlag("lucio_salvo")), mostrarBloqueada = true,
                    teste = teste(Skill.FURTIVIDADE, 13),
                    sucesso = out("""
                        Vocês enrolam Lúcio num cobertor e o levam até o cais pela escada de serviço. Arrais pega o menino no colo. "Esse eu levo de volta."

                        Já no barco, Lúcio acena e grita. "Lembrem do sino!"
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
            No sótão, a chuva bate no telhado. Vocês passam pelas estantes cheias de pastas até encontrar uma gaveta com uma etiqueta escrita à mão.

            "Sono Profundo. Turma de 1919. Não descartar."
            """.trimIndent(),
            variants = listOf(
                delirio(4) to "Nas fotos das pastas abertas, os rostos se viram devagar para acompanhar você pela sala.",
            ),
            aiBrief = "O arquivo no sótão do asilo, cheio de pastas úmidas. Uma gaveta guarda as fichas da 'Turma de 1919', com fotos dos investigadores mais jovens, registros do Sono Profundo e a nota de que a morte deles foi registrada 'para fins administrativos'.",
            choices = listOf(
                opcao("fichas", "Abrir a gaveta da Turma de 1919", INVESTIGAR, "Teste de Investigação. Rápido, antes que alguém suba.",
                    teste = teste(Skill.INVESTIGACAO, 12),
                    sucesso = out("""
                        Nas fichas do asilo aparecem fotos de vocês sete anos mais jovens, com a cabeça raspada. Todos participaram de 47 sessões do tratamento chamado Sono Profundo.

                        Na última sessão, Ferraz registrou que vocês atravessaram a Porta e voltaram. Depois ordenou que apagassem as memórias de vocês e registrassem mortes falsas. Em agosto, cada um saiu do asilo com uma nova identidade.
                        """, ganha("ficha_paciente"), pista("fichas"), missao("q_1919", 0),
                        horror(13, "1", "1d6", "as próprias fotos de 1919"), xp(30)),
                    falha = out("""
                        Vocês encontram suas fotos nas fichas do asilo. O carimbo confirma que todos passaram por 47 sessões de Sono Profundo.

                        "Achei vocês." Damião, o enfermeiro-chefe, está na porta com outros enfermeiros.
                        """, ganha("ficha_paciente"), pista("fichas"), missao("q_1919", 0), horror(13, "1", "1d6", "as próprias fotos de 1919"),
                        combate = "e_enfermeiros"),
                    palavras = listOf("gaveta", "fichas", "1919", "turma", "abrir", "pastas")),
                opcao("ler_tudo", "Ler as anotações das sessões, uma por uma", INVESTIGAR, "Teste de Intuição (resistir ao que está escrito).",
                    requer = clue("fichas"),
                    teste = testeAtributo(Attr.INU, 12),
                    sucesso = out("""
                        As anotações mostram que os pacientes começaram a ter o mesmo sonho. Depois, todos desenharam a mesma porta e passaram a falar uma língua desconhecida durante o sono.

                        Na sessão 40, um paciente tentou ficar do outro lado. Os demais o puxaram de volta. Na sessão 46, Celeste se recusou a continuar e foi afastada das sessões.
                        """, acalma("1"), xp(20)),
                    falha = out("A letra do doutor vai encolhendo. Nas últimas páginas, ele só desenhou ondas. Em alguns pontos, passou a caneta tantas vezes que rasgou o papel.", abala("1d3")),
                    palavras = listOf("ler", "anotações", "sessões")),
                ir("voltar", "Descer de volta ao pátio", "c2_patio", palavras = listOf("voltar", "descer", "pátio", "patio")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Os papéis do arquivo contam a história do Sono Profundo, se lidos com calma."),
        ),
        Scene(
            "c2_diretor", 2, "O gabinete do diretor", "asilo", "cena_diretor",
            """
            Na sala do Dr. Ferraz, vocês encontram uma gaveta trancada na mesa e uma estante de livros sem título logo atrás.

            Sobre a mesa, um pequeno aparelho marca o ritmo com batidas lentas. É um metrônomo. O aquário ao lado só tem areia e conchas.
            """.trimIndent(),
            revisit = "Vocês voltam ao gabinete do Dr. Ferraz. O metrônomo continua batendo devagar sobre a mesa.",
            variants = listOf(
                flag("ferraz_desconfia") to "Na cadeira do diretor, um bilhete com a letra fina dele: 'Por favor, não mexam nas minhas coisas. Com carinho, O. F.'",
                delirio(4) to "O aquário vazio não está vazio. Há algo se mexendo na areia, devagar, do tamanho de uma mão.",
            ),
            aiBrief = "Gabinete elegante do Dr. Ferraz: diplomas, divã, um aquário seco, um metrônomo que marca sozinho. Na gaveta trancada, o diário clínico de sete anos, com o plano da Grande Sessão e o nome verdadeiro da entidade. Na estante, livros proibidos.",
            choices = listOf(
                opcao("gaveta", "Abrir a gaveta trancada da mesa", FURTIVO, "Teste de Ladinagem.",
                    teste = teste(Skill.LADINAGEM, 13, vantagemSe = item("ferramentas_ladrao"), porque = "Você tem gazuas"),
                    sucesso = out("""
                        O diário de Ferraz cobre sete anos, de 1919 a 1926. Na última página, ele descreve o plano para a noite de lua nova.

                        "Vou sedar os sessenta pacientes diante da Porta. Todos terão o mesmo sonho. A turma de 1919 vai voltar. Eles sempre voltam, e conhecem o caminho. Desta vez, vou abrir a Porta por completo."

                        Na página seguinte, há um único nome escrito em letras grandes. THAL-NHUUN.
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
                        A gaveta se abre com um estalo. Vocês pegam o diário de Ferraz. Na lua nova, ele pretende sedar sessenta pacientes para que sonhem juntos e abram a Porta. Há um nome escrito numa página inteira. THAL-NHUUN.

                        Passos pesados sobem a escada.
                        """, ganha("diario_ferraz"), pista("diario_ferraz"), pista("plano_ferraz"), pista("nome_verdadeiro"),
                        horror(12, "1", "1d4", "o diário do doutor"), combate = "e_enfermeiros"),
                    falha = out("A gaveta não cede, mas a mesa inteira tomba, e o barulho atravessa o asilo. Passos pesados sobem a escada correndo.", combate = "e_enfermeiros"),
                    palavras = listOf("arrombar", "forçar", "quebrar")),
                opcao("estante", "Examinar os livros sem título da estante", INVESTIGAR, "Teste de Arcanismo.",
                    teste = teste(Skill.ARCANISMO, 12, vantagemSe = any(origem("bibliofilo"), classe("ocultista")), porque = "Você já viu livros como esses"),
                    sucesso = out("""
                        Um diário de 1749 descreve algo puxando uma igreja para o fundo do mar. Num texto sobre pessoas que sonham sob a água, vocês encontram uma frase sublinhada por Ferraz.

                        "Diga o nome ao contrário e o sonhador voltará a dormir."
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
            Na sala de banhos, doze pacientes dormem em banheiras. Lonas presas com fivelas cobrem os corpos até o pescoço. Aqui ninguém canta.

            No fundo da sala, um alçapão aberto dá acesso a um reservatório de água. É a cisterna. Vocês ouvem a água subir e descer.
            """.trimIndent(),
            revisit = "Vocês voltam à sala de banhos. O vapor continua, e os doze internos dormem nas banheiras, presos pelas lonas.",
            variants = listOf(
                flag("celeste_encontrada") to "A cisterna está quieta agora. Na beira, alguém deixou um terço de contas pretas.",
                all(celesteViva, clue("celeste_hidro"), nao(used("c2_hidroterapia", "cisterna"))) to "Irmã Celeste disse que 'fica' aqui. Mas ela não está em lugar nenhum da sala.",
                all(celesteViva, used("c2_hidroterapia", "cisterna")) to "No fundo da cisterna, o pano cinza continua boiando, atrás da última banheira.",
            ),
            aiBrief = "Sala de hidroterapia: banheiras de louça com internos presos sob lonas, vapor, azulejos brancos. No fundo, a cisterna de água morna que sobe e desce com a maré. Lá estão uma coisa que já foi um interno e o corpo de Irmã Celeste, morta há três semanas.",
            choices = listOf(
                opcao("cisterna", "Iluminar a cisterna no fundo da sala", INVESTIGAR, "Algo se mexe lá embaixo.",
                    combate = "e_banheira", sucesso = out("A luz da lanterna desce pela água morna e encontra o fundo. E o fundo se mexe."),
                    palavras = listOf("cisterna", "iluminar", "fundo", "alçapão", "água")),
                opcao("corpo", "Puxar o que flutua no fundo da cisterna", INVESTIGAR, "O que quer que seja, vai custar caro.",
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
            A porta da Ala Leste se abre. A lanterna ilumina camas sem colchão e paredes cobertas de recados. Alguém escreveu "Não esqueça" centenas de vezes.

            Duas frases estão sublinhadas. "A porta é o sino." "Alguém tem que ficar."

            Ao olhar de perto, cada um de vocês reconhece a própria letra na parede.
            """.trimIndent(),
            revisit = "Vocês voltam à Ala Leste. As frases continuam nas paredes, na letra de vocês.",
            variants = listOf(
                delirio(4) to "Numa das camas sem colchão, alguém está deitado de costas para você, de camisola, com a cabeça raspada. Você conhece essa nuca. É a sua.",
            ),
            aiBrief = "A Ala Leste, fechada desde 1919: quartos onde a Turma de 1919 dormiu durante o Sono Profundo. As paredes estão cobertas de frases na letra dos próprios investigadores: 'NÃO ESQUEÇA', 'A PORTA É O SINO', 'ALGUÉM TEM QUE FICAR'.",
            onEnter = listOf(revela("ala_leste"), pista("paredes"), horror(14, "1", "1d6", "a própria letra nas paredes")),
            choices = listOf(
                opcao("cama", "Deitar na cama do seu antigo quarto e fechar os olhos", ARRISCAR, "Teste de Intuição. Talvez uma lembrança volte.",
                    teste = testeAtributo(Attr.INU, 13),
                    sucesso = out("""
                        Ao deitar na cama, você se lembra do cheiro de éter. Celeste segurava sua mão e cantava a cantiga do Breu. Você pediu a ela uma promessa. "Quando a Porta abrir de novo, chama a gente pelo nome." Celeste prometeu.
                        """, pista("promessa"), acalma("1d2"), xp(30)),
                    falha = out("Você fecha os olhos e cai. Cai por muito tempo, dentro de água morna, até bater em alguma coisa de bronze. Você acorda no chão do quarto, com a boca cheia de gosto de sal.", abala("1d3")),
                    palavras = listOf("deitar", "cama", "quarto", "lembrar", "fechar os olhos")),
                opcao("paredes", "Ler tudo o que está escrito nas paredes", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 11),
                    sucesso = out("""
                        Entre os recados na parede, vocês encontram um aviso. "O badalo caiu no chão da igreja velha. Quando o sino tocar, todos vão acordar. Não deixem que seja a criança."

                        Alguém assinou com a letra C um recado mais recente. "Eu vou chamar vocês."
                        """, pista("sino_acorda"), xp(25)),
                    falha = out("As frases se repetem até perder o sentido. NÃO ESQUEÇA NÃO ESQUEÇA NÃO ESQUEÇA. Você esquece o que estava procurando.", abala("1")),
                    palavras = listOf("ler", "paredes", "escrito", "frases")),
                opcao("conversar_eu", "Sentar ao lado de quem está deitado na sua antiga cama", CONVERSAR, "Só quem delira vê alguém ali. Custa Lucidez.",
                    requer = delirio(4),
                    sucesso = out("""
                        Na cama, você encontra uma versão de si de sete anos atrás. A voz é rouca.

                        "Um de nós quis ficar do outro lado para segurar a Porta. A gente puxou de volta e ficou uma fresta aberta. Desta vez alguém vai ter que ficar. Só não deixa ser a criança."

                        Ao estender a mão, você toca apenas um lençol molhado.
                        """, pista("promessa"), pista("sino_acorda"), abala("1d2"), xp(25)),
                    palavras = listOf("sentar", "conversar", "deitado", "eu mesmo")),
                ir("voltar", "Voltar ao pátio", "c2_patio", palavras = listOf("voltar", "sair", "pátio", "patio")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Os quartos da Ala Leste guardam o que a Turma de 1919 quis lembrar."),
        ),
        Scene(
            "c2_capela", 2, "A capela do asilo", "asilo", "cena_capela",
            """
            A água do mar entra pela porta da capela e cobre os tornozelos de vocês. As velas do altar estão acesas, apesar de a capela estar abandonada há anos.

            Debaixo do altar, a água gira e escoa por uma abertura no chão.
            """.trimIndent(),
            revisit = "Vocês voltam à capela alagada. As velas continuam acesas, e a água continua girando debaixo do altar.",
            variants = listOf(
                clue("escada_capela") to "Vocês sabem o que tem embaixo do altar: uma escada de pedra que desce até a igreja afundada.",
                delirio(4) to "O Cristo de madeira abriu os olhos. Os olhos dele são de vidro verde, como os de um peixe.",
            ),
            aiBrief = "Capela do asilo, alagada até o tornozelo na maré cheia, com um Cristo de madeira e velas acesas sozinhas. Debaixo do altar, um redemoinho: ali começa a escada de pedra que desce até a igreja afundada de 1749.",
            choices = listOf(
                opcao("altar", "Procurar a passagem debaixo do altar", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 12, vantagemSe = clue("escada_capela"), porque = "Vocês já sabem que ela existe"),
                    sucesso = out("Vocês empurram a pedra do altar. Ela gira e revela uma escada que desce pela rocha. Um vento morno sobe pelos degraus molhados. Lá embaixo, vocês ouvem água correndo.", pista("escada_capela"), xp(20)),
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
            Vocês acordam presos a cadeiras de ferro, com os braços imobilizados por camisas de força. Um enfermeiro lê uma revista junto à porta.

            O Dr. Ferraz se senta diante de vocês. "Em 1919, só vocês atravessaram a Porta e conseguiram voltar. Hoje à noite, na Grande Sessão, vocês vão mostrar o caminho aos outros. Desta vez, a Porta vai ficar aberta."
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
                    sucesso = out("Vocês esperam. À meia-noite, as luzes se apagam. Mãos firmes desamarram as cadeiras e conduzem vocês, ainda de camisa de força, na direção da capela.", marca("levados_sessao"), next = "c2_sessao"),
                    palavras = listOf("esperar", "sessão", "sessao", "aguardar")),
            ),
        ),
        Scene(
            "c2_sessao", 2, "A Grande Sessão", "asilo", "cena_sessao",
            """
            À meia-noite, as luzes do asilo se apagam. Os pacientes caminham de olhos fechados até a capela. Cada um leva uma vela acesa. Os enfermeiros da Irmandade seguem ao lado deles.

            Alguém moveu a pedra do altar e deixou uma escada à vista. Os pacientes descem em fila. O Dr. Ferraz vai por último.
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
