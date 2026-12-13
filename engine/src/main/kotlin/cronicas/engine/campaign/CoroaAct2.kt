package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

object CoroaAct2 {
    private val pronto = Cond.CountAtLeast(2, listOf(visited("c2_cripta"), visited("c2_torre_topo"), visited("c2_orcs")))
    private val rodrigoLivre = all(noFlag("rodrigo_preso"), noFlag("rodrigo_fugiu"))

    val scenes = listOf(
        Scene(
            "c2_encruzilhada", 2, "A Cruz dos Três Caminhos", "encruzilhada", "cena_encruzilhada_medieval",
            """
            Na Cruz dos Três Caminhos, uma cruz de pedra coberta de musgo marca o encontro das estradas do vale. Ao sul, o caminho sobe até o rochedo do Castelo de Corvalto, com suas bandeiras negras com o corvo prateado. A oeste, no alto de uma colina pelada, a Torre de Vidro-Negro do mago Aldemar reflete as nuvens. A leste, o Bosque Velho se estende escuro até as tendas dos orcs. E ao norte, sempre ao norte, o Monte Fendido solta sua fumaça vermelha.
            """.trimIndent(),
            variants = listOf(
                pronto to "Lá no alto, a fumaça da montanha está mais grossa a cada hora. A lua nova é amanhã à noite.",
                flag("orcs_aliados") to "Um batedor orc acompanha vocês de longe, por ordem de Ugra.",
                flag("aldemar_aliado") to "Bico, o corvo de Aldemar, voa em círculos sobre vocês e reclama do tempo.",
            ),
            aiBrief = "Encruzilhada central do vale. Caminhos: Castelo de Corvalto (sul), Torre de Vidro-Negro do mago Aldemar (oeste), Bosque Velho e acampamento orc (leste), Monte Fendido fumegando ao norte. A lua nova, quando algo terrível pode acontecer, está próxima.",
            onEnter = listOf(revela("encruzilhada"), revela("torre"), revela("bosque"), revela("castelo")),
            choices = listOf(
                ir("ir_castelo", "Subir ao Castelo de Corvalto", "c2_castelo", dica = "Dona Isolda, a cripta e a Coroa de Brasa.", palavras = listOf("castelo", "corvalto", "isolda", "cripta")),
                ir("ir_torre", "Ir à Torre de Vidro-Negro", "c2_torre", dica = "O mago Aldemar.", palavras = listOf("torre", "mago", "aldemar", "vidro")),
                ir("ir_bosque", "Entrar no Bosque Velho", "c2_bosque", dica = "Aranhas e, além delas, o acampamento dos orcs.", palavras = listOf("bosque", "floresta", "orcs", "aranhas")),
                ir("ir_orcs", "Voltar ao acampamento orc", "c2_orcs", requer = visited("c2_orcs"), palavras = listOf("acampamento", "orcs", "ugra")),
                opcao("descanso_curto", "Fazer um descanso curto à sombra da cruz de pedra", DESCANSAR, "Recupera PV e habilidades de descanso curto. Só uma vez neste ato.",
                    sucesso = out("Vocês comem o pão e o queijo de Berta encostados na cruz antiga. Um corvo observa de cima, como se esperasse migalhas.", descanso(false))),
                opcao("conselho", "Reunir todos no castelo para o conselho de guerra", DECIDIR, "Leva ao fim do Ato II. Exige ter investigado pelo menos dois destes: a cripta, a torre do mago e o acampamento orc.",
                    requer = pronto, mostrarBloqueada = true,
                    sucesso = out("Ao entardecer, vocês voltam ao castelo. Brunilda manda acender as tochas do salão grande.", next = "c2_conselho"),
                    palavras = listOf("conselho", "guerra", "reunir", "montanha", "partir")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c2_castelo", 2, "O salão de Corvalto", "castelo", "cena_salao_castelo",
            """
            O salão do Castelo de Corvalto é comprido e frio, com estandartes negros pendurados nas vigas e uma lareira onde caberia um boi. Na cadeira alta do barão senta-se uma jovem de vestido de luto, com uma espada grande demais apoiada nos joelhos: Dona Isolda. À direita dela, um homem alto de gibão negro impecável gira um anel de sinete no dedo: o mordomo, Dom Rodrigo. Encostada numa coluna, a capitã Brunilda observa tudo de braços cruzados.
            """.trimIndent(),
            variants = listOf(
                flag("rodrigo_preso") to "A cadeira ao lado de Isolda está vazia. Dom Rodrigo está acorrentado na torre fria.",
                flag("rodrigo_fugiu") to "Dom Rodrigo sumiu. Os guardas reviram cada canto do castelo, em vão.",
            ),
            aiBrief = "Salão frio do castelo. Dona Isolda (19 anos, de luto, orgulhosa e insegura) na cadeira do barão; Dom Rodrigo (mordomo cortês e frio, gira o anel quando mente) ao lado dela; a capitã Brunilda (seca e leal) numa coluna. O barão morreu envenenado há um mês, mas oficialmente 'foi o coração'.",
            npcs = listOf("isolda", "rodrigo", "brunilda"),
            onEnter = listOf(revela("castelo"), conhece("isolda"), conhece("rodrigo"), conhece("brunilda")),
            choices = listOf(
                opcao("isolda", "Ouvir Dona Isolda", CONVERSAR, "A herdeira explica por que chamou vocês.",
                    sucesso = out("""
                        "Meu pai morreu à mesa, depois de um cálice de vinho. Disseram que foi o coração." Isolda aperta o punho da espada. "Desde então a montanha fumega, os goblins descem, os mortos andam. Meu pai dizia que, enquanto a Coroa de Brasa estiver na cripta, o vale está seguro." Ela estende uma chave de ferro preto com um corvo no anel. "Quero que vocês desçam à cripta e me digam que ela ainda está lá."
                        Dom Rodrigo dá um passo à frente. "Senhora, a cripta é sagrada, esses forasteiros..." Isolda o interrompe com um gesto.
                        """, ganha("chave_cripta"), missao("q_coroa", 0), missao("q_traidor", 0)),
                    palavras = listOf("isolda", "ouvir", "herdeira", "conversar", "senhora")),
                opcao("observar", "Observar Dom Rodrigo enquanto Isolda fala", INVESTIGAR, "Teste de Perspicácia.",
                    requer = rodrigoLivre,
                    teste = teste(Skill.PERSPICACIA, 12, oculta = true, vantagemSe = flag("desconfia_rodrigo"), porque = "Brunilda já avisou sobre o anel"),
                    sucesso = out("Quando Isolda fala da cripta, Rodrigo gira o anel três vezes, depressa, e olha para a porta da ala leste, onde ficam os aposentos dele. Ele está com medo de alguma coisa lá dentro.", marca("desconfia_rodrigo", 2), xp(10)),
                    falha = out("Rodrigo parece apenas um criado dedicado, talvez dedicado até demais."),
                    palavras = listOf("observar", "rodrigo", "mordomo", "anel", "desconfiar")),
                ir("ir_cripta", "Descer à cripta dos barões", "c2_cripta", requer = item("chave_cripta"), dica = "Onde a coroa deveria estar.", palavras = listOf("cripta", "descer", "coroa", "túmulo")),
                ir("ir_aposentos", "Revistar os aposentos do mordomo, na ala leste", "c2_aposentos",
                    requer = all(any(flag("desconfia_rodrigo", 2), clue("barao_envenenado")), rodrigoLivre), dica = "Se forem pegos, vai dar confusão.", palavras = listOf("aposentos", "quarto", "rodrigo", "revistar", "ala leste")),
                opcao("expor", "Mostrar as cartas de 'M.' a Isolda e Brunilda", CONVERSAR, "Teste de Persuasão. Se falhar, Rodrigo reage.",
                    requer = all(item("cartas_rodrigo"), rodrigoLivre), mostrarBloqueada = true,
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = clue("barao_envenenado"), porque = "Vocês também têm a prova do veneno"),
                    sucesso = out("""
                        Isolda lê as cartas em silêncio, e as mãos dela tremem. Brunilda já está atrás de Rodrigo antes que ele dê um passo. O mordomo cai de joelhos e confessa: pôs erva-moura no vinho do barão e entregou a Coroa de Brasa a 'M.', que lhe prometeu o vale. "Ele está na montanha", soluça. "Vai acordar o dragão na lua nova."
                        """, marca("rodrigo_preso"), pista("rodrigo_traidor"), pista("barao_envenenado"), relacao("castelo", 2), marco("traidor"), missao("q_traidor", 1, QuestStatus.CONCLUIDA), xp(50)),
                    falha = out("Rodrigo ri, nervoso. 'Falsificações!' E puxa um florete de dentro da bengala.", combate = "e_rodrigo"),
                    palavras = listOf("cartas", "mostrar", "expor", "acusar", "provas")),
                opcao("acusar", "Acusar Dom Rodrigo de frente, sem provas", LUTAR, "Rodrigo não vai aceitar calado.",
                    requer = all(any(flag("desconfia_rodrigo", 2), clue("barao_envenenado")), rodrigoLivre, not(item("cartas_rodrigo"))),
                    combate = "e_rodrigo", sucesso = out("'O senhor envenenou o barão!' O salão inteiro prende a respiração."),
                    palavras = listOf("acusar", "rodrigo", "assassino", "confrontar")),
                opcao("guarda", "Pedir a Brunilda que a guarda do castelo marche com vocês", CONVERSAR, "Com o traidor preso, a capitã confia em vocês.",
                    requer = flag("rodrigo_preso"),
                    sucesso = out("Brunilda bate o punho no peito. 'Trinta lanças e duas balistas. Não é um exército, mas é o que temos. Vamos com vocês até a montanha.'", marca("castelo_aliado"), missao("q_aliados", 0), relacao("castelo", 1), xp(20)),
                    palavras = listOf("guarda", "soldados", "brunilda", "aliados", "balistas")),
                ir("voltar", "Voltar à Cruz dos Três Caminhos", "c2_encruzilhada", palavras = listOf("voltar", "sair", "encruzilhada")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Isolda quer ser levada a sério; Rodrigo se trai quando pressionado; Brunilda respeita franqueza."),
        ),
        Scene(
            "c2_cripta", 2, "A cripta dos barões", "castelo", "cena_cripta",
            """
            A escada desce em espiral até a cripta, gelada e silenciosa. Estátuas de barões de pedra dormem sobre seus túmulos, com espadas no peito. No centro, sobre o túmulo do Rei-Ferreiro, há uma almofada de veludo vermelho com a marca de uma coroa... e mais nada. A Coroa de Brasa sumiu. Num nicho ao lado, ainda sem lápide, está o caixão do Barão Aldric.
            """.trimIndent(),
            aiBrief = "Cripta gelada do castelo, com estátuas de barões. A almofada onde ficava a Coroa de Brasa está vazia. Há uma inscrição antiga no túmulo do Rei-Ferreiro e o caixão recente do Barão Aldric num nicho.",
            onEnter = listOf(pista("coroa_sumiu"), missao("q_coroa", 1)),
            choices = listOf(
                opcao("inscricao", "Ler a inscrição antiga do túmulo do Rei-Ferreiro", INVESTIGAR, "Teste de História.",
                    teste = teste(Skill.HISTORIA, 13, vantagemSe = any(flag("lenda_brasa"), origem("aprendiz"), origem("acolito")), porque = "Vocês já conhecem a versão antiga da lenda"),
                    sucesso = out("""
                        As letras estão gastas, mas você lê: "Aqui jaz Galdino, o Rei-Ferreiro, que arrancou a brasa do peito da Fauce Rubra enquanto ela dormia e a prendeu no ferro. Enquanto a brasa estiver presa e a Palavra for dita, a fera dormirá. Se a brasa voltar ao peito, a fera será livre." A coroa não é só uma coroa: é um pedaço do próprio dragão.
                        """, pista("verdade_coroa"), xp(20)),
                    falha = out("A inscrição fala de um rei, de um ferro e de uma fera. O resto está gasto demais."),
                    palavras = listOf("inscrição", "ler", "túmulo", "rei", "ferreiro")),
                opcao("caixao", "Examinar o corpo do Barão Aldric", INVESTIGAR, "Teste de Medicina.",
                    teste = teste(Skill.MEDICINA, 12, vantagemSe = classe("clerigo"), porque = "Você já preparou muitos mortos para o enterro"),
                    sucesso = out("Com respeito, você abre o caixão. As unhas do barão estão azuladas e há manchas escuras nos lábios: erva-moura. O barão não morreu do coração. Foi envenenado.", pista("barao_envenenado"), marca("desconfia_rodrigo"), xp(20)),
                    falha = out("O corpo está bem preservado pelo frio, mas você não sabe dizer do que ele morreu."),
                    palavras = listOf("barão", "corpo", "caixão", "examinar", "veneno")),
                opcao("rastros", "Procurar sinais de quem levou a coroa", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 12),
                    sucesso = out("A fechadura da cripta não foi forçada: quem entrou tinha a chave. E no chão, perto do túmulo, há gotas de cera verde, de uma vela que não se vende em lugar nenhum do vale. Na poeira, um único fio negro: pena de corvo.", marca("desconfia_rodrigo"), xp(15)),
                    falha = out("Só poeira e silêncio. Quem esteve aqui sabia o que estava fazendo."),
                    palavras = listOf("rastros", "procurar", "sinais", "fechadura", "pistas")),
                ir("voltar", "Subir de volta ao salão", "c2_castelo", palavras = listOf("voltar", "subir", "salão")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c2_aposentos", 2, "Os aposentos do mordomo", "castelo", "cena_aposentos",
            """
            Os aposentos de Dom Rodrigo são arrumados como um altar: livros alinhados pela cor, roupas dobradas em ângulos perfeitos, um tinteiro de prata sobre a escrivaninha. Há um cheiro doce no ar, de flores secas e de algo mais amargo por baixo. Passos de guardas soam no corredor, indo e voltando.
            """.trimIndent(),
            aiBrief = "Quarto impecável do mordomo Rodrigo, na ala leste. Há uma escrivaninha com gaveta trancada e um cheiro amargo de veneno escondido. Guardas patrulham o corredor.",
            choices = listOf(
                opcao("gaveta", "Abrir a gaveta trancada da escrivaninha", INVESTIGAR, "Teste de Ladinagem. Se falhar, os guardas ouvem.",
                    teste = teste(Skill.LADINAGEM, 13, vantagemSe = any(classe("ladino"), origem("andarilho")), porque = "Fechaduras são suas velhas amigas"),
                    sucesso = out("""
                        A fechadura cede com um clique. Dentro, um maço de cartas amarradas com fita preta, todas assinadas apenas com 'M.': "...a coroa em troca do vale, como combinado... na lua nova, o dragão será meu, e você será barão..."
                        """, ganha("cartas_rodrigo"), pista("rodrigo_traidor"), xp(25)),
                    falha = out("A gaveta range alto. 'Quem está aí?' A porta se abre e os guardas entram, de lanças em riste.", combate = "e_guardas_castelo"),
                    palavras = listOf("gaveta", "abrir", "escrivaninha", "fechadura", "trancada")),
                opcao("estantes", "Procurar a origem do cheiro amargo", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12),
                    sucesso = out("Atrás dos livros de etiqueta há um frasco azul quase vazio. O cheiro é inconfundível: erva-moura. E sob o frasco, um bilhete: 'Uma gota por cálice. M.'", pista("barao_envenenado"), marca("desconfia_rodrigo", 2), xp(15)),
                    falha = out("Você revira os livros e espirra com a poeira. Passos param do lado de fora da porta... e seguem adiante."),
                    palavras = listOf("cheiro", "procurar", "livros", "estante", "frasco")),
                ir("voltar", "Sair antes que os guardas voltem", "c2_castelo", palavras = listOf("sair", "voltar", "salão")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c2_torre", 2, "A porta da Torre de Vidro-Negro", "torre", "cena_torre",
            """
            A Torre de Vidro-Negro é estreita e alta, feita de pedra escura com janelas de vidro fumê que refletem o céu como olhos fechados. A porta é guardada por duas armaduras completas, de pé como estátuas, com runas apagadas nos elmos. Sobre a porta, um corvo grande e despenteado olha para vocês e grasna: "Vendedores? Não queremos!"
            """.trimIndent(),
            aiBrief = "Base da torre do mago Aldemar, na colina oeste. Duas armaduras animadas guardam a porta e pedem senha. Bico, o corvo falante e grosseiro, vigia de cima.",
            onEnter = listOf(revela("torre")),
            choices = listOf(
                opcao("runas", "Decifrar as runas dos elmos e dar a senha", INVESTIGAR, "Teste de Arcanismo.",
                    teste = teste(Skill.ARCANISMO, 13, vantagemSe = any(classe("mago"), origem("aprendiz")), porque = "Você já viu guardiões assim nos livros"),
                    sucesso = out("As runas formam uma charada simples para quem lê o alfabeto dos magos: 'O que sobe e nunca desce?' Você responde 'fumaça', e as armaduras se afastam com uma reverência metálica.", xp(20), next = "c2_torre_topo"),
                    falha = out("Você diz uma palavra qualquer. As runas acendem em vermelho: 'ERRADO.'", combate = "e_armaduras"),
                    palavras = listOf("runas", "senha", "decifrar", "charada")),
                opcao("bico", "Convencer o corvo a chamar o mago", CONVERSAR, "Teste de Persuasão. O corvo é muito, muito mal-educado.",
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = item("amuleto_osso"), porque = "Bico reconhece o amuleto e fica curioso"),
                    sucesso = out("'Hum. Gente educada. Que raro.' Bico voa para dentro por uma janela. Um minuto depois, as armaduras saem da frente, rangendo.", xp(15), next = "c2_torre_topo"),
                    falha = out("'Vão embora, cabeças de nabo!', grasna Bico, e as armaduras avançam.", combate = "e_armaduras"),
                    palavras = listOf("corvo", "bico", "chamar", "convencer", "mago")),
                opcao("forcar", "Passar à força pelas armaduras", LUTAR, "Combate contra as armaduras animadas.",
                    combate = "e_armaduras", sucesso = out("Vocês sacam as armas. As runas dos elmos acendem em azul."),
                    palavras = listOf("forçar", "lutar", "armaduras", "atacar")),
                ir("voltar", "Voltar à Cruz dos Três Caminhos", "c2_encruzilhada", palavras = listOf("voltar", "encruzilhada")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c2_torre_topo", 2, "O laboratório de Aldemar", "torre", "cena_torre_topo",
            """
            O alto da torre é uma sala redonda entulhada de livros, frascos borbulhantes, mapas das estrelas e um crocodilo empalhado pendurado no teto. Um velho de barba branca até a cintura e chapéu pontudo remendado olha para vocês por cima de óculos de cristal. Bico pousa no ombro dele. "Visitas", diz o mago, sem entusiasmo. "Bico, prepare o chá. Bico? Ah, é verdade, você é um corvo."
            """.trimIndent(),
            variants = listOf(flag("aldemar_aliado") to "Aldemar já está enfiando livros e frascos numa mochila velha, resmungando sobre a idade."),
            aiBrief = "Laboratório bagunçado do mago Aldemar, velho sábio, distraído e culpado (foi mestre do necromante Morvan). O corvo Bico completa as frases dele com grosserias. Aldemar sabe o segredo da Coroa de Brasa e a Palavra de Sono.",
            npcs = listOf("aldemar"),
            onEnter = listOf(conhece("aldemar"), revela("torre")),
            choices = listOf(
                opcao("segredo", "Perguntar o que é, de verdade, a Coroa de Brasa", CONVERSAR, "Aldemar adora explicar coisas.",
                    sucesso = out("""
                        "A pedra da coroa", diz Aldemar, limpando os óculos, "não é pedra. É uma brasa arrancada do peito do próprio dragão, há trezentos anos, pelo Rei-Ferreiro. Com ela presa no ferro e com a Palavra de Sono, Vharzul dorme. Se a brasa voltar ao peito dele, ele fica livre." Bico completa: "E furioso!"
                        """, pista("verdade_coroa"), pista("tremores")),
                    palavras = listOf("coroa", "segredo", "brasa", "verdade", "dragão")),
                opcao("amuleto", "Mostrar o amuleto de osso ao mago", CONVERSAR, "Aldemar pode reconhecer de onde ele vem.",
                    requer = any(item("amuleto_osso"), clue("ossudos")), mostrarBloqueada = true,
                    sucesso = out("""
                        Aldemar fica pálido ao ver o crânio de olhos verdes, ou ao ouvir falar do homem de manto preto. "Morvan", sussurra. "Meu antigo aprendiz. Brilhante e faminto. Eu o expulsei desta torre quando o peguei conversando com cadáveres no porão." Ele tira os óculos. "Isso é culpa minha."
                        """, pista("nome_morvan"), xp(15)),
                    palavras = listOf("amuleto", "osso", "mostrar", "manto", "necromante")),
                opcao("plano", "Contar que a coroa sumiu", CONVERSAR, "O mago vai entender o que isso significa.",
                    requer = all(clue("nome_morvan"), clue("coroa_sumiu")), mostrarBloqueada = true,
                    sucesso = out("""
                        "Sumiu?" Aldemar senta pesadamente. "A coroa faz dormir, mas também prende. Se Morvan a pousar na cabeça do dragão no instante em que ele acordar, Vharzul será escravo dele. E há só uma noite em que isso é possível: a lua nova." Ele olha pela janela. "Que é amanhã."
                        """, pista("plano_morvan"), xp(20)),
                    palavras = listOf("coroa", "sumiu", "roubada", "contar", "plano")),
                opcao("palavra", "Pedir que Aldemar ensine a Palavra de Sono", CONVERSAR, "Teste de Arcanismo para aprender as sílabas de verdade.",
                    requer = clue("verdade_coroa"), mostrarBloqueada = true,
                    teste = teste(Skill.ARCANISMO, 13, vantagemSe = any(classe("mago"), classe("feiticeiro"), origem("aprendiz")), porque = "Você tem a mente treinada para a magia"),
                    sucesso = out("Aldemar escreve as sílabas antigas num pergaminho e faz vocês repetirem até a língua doer. No fim, ele sorri pela primeira vez. 'Não é perfeito, mas o dragão não vai reclamar da pronúncia.'", ganha("pergaminho_sono"), marca("palavra_sono"), marco("aldemar"), xp(30)),
                    falha = out("As sílabas embaralham na boca de vocês. Aldemar suspira e entrega o pergaminho. 'Leiam daqui, então. Devagar. E rezem.'", ganha("pergaminho_sono"), marco("aldemar")),
                    palavras = listOf("palavra", "sono", "ensinar", "aprender", "sílabas")),
                opcao("convencer", "Convencer Aldemar a ir com vocês à montanha", CONVERSAR, "Teste de Persuasão. Ele é velho, medroso e culpado.",
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = clue("nome_morvan"), porque = "Ele sabe que deve isso ao vale"),
                    sucesso = out("Aldemar fica em silêncio um longo tempo. 'Eu ensinei a Morvan tudo o que ele sabe. É justo que eu esteja lá para desfazer.' Ele pega o cajado. Bico grasna: 'Vamos morrer!'", marca("aldemar_aliado"), relacao("aldemar", 2), missao("q_aliados", 0), xp(25)),
                    falha = out("'Sou velho demais para montanhas', resmunga o mago. Mas entrega a vocês duas poções de cura 'para não morrerem por falta de educação'.", ganha("pocao_cura", 2)),
                    palavras = listOf("convencer", "ir junto", "montanha", "ajudar", "aliado")),
                ir("voltar", "Descer e voltar à Cruz dos Três Caminhos", "c2_encruzilhada", palavras = listOf("voltar", "descer", "encruzilhada")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Aldemar responde perguntas com perguntas; Bico, o corvo, insulta todo mundo."),
        ),
        Scene(
            "c2_bosque", 2, "O Bosque Velho", "bosque", "cena_bosque",
            """
            O Bosque Velho é escuro mesmo ao meio-dia. As árvores são tortas e cobertas de musgo, e entre elas pendem teias grossas como cordas de navio, cheias de ossos de animais. Algo grande se mexe lá em cima, nos galhos. No meio da trilha, preso numa teia, um vulto enorme e verde se debate e solta palavrões numa língua gutural.
            """.trimIndent(),
            variants = listOf(
                flag("aranhas_vencidas") to "As teias estão rasgadas e silenciosas. As aranhas que sobraram fugiram para o alto.",
                flag("batedor_salvo") to "O batedor orc espera por vocês na beira da trilha, esfregando os pulsos.",
            ),
            aiBrief = "Floresta antiga e escura, com teias enormes. Aranhas gigantes caçam nos galhos. Um batedor orc está preso numa teia no meio da trilha. Além do bosque fica o acampamento orc.",
            onEnter = listOf(revela("bosque")),
            choices = listOf(
                opcao("aranhas", "Enfrentar as aranhas para soltar o prisioneiro", LUTAR, "Combate. Fogo e fumaça também espantam as aranhas.",
                    requer = noFlag("aranhas_vencidas"),
                    combate = "e_aranhas", sucesso = out("Vocês avançam entre as teias. Lá em cima, oito olhos se acendem."),
                    palavras = listOf("aranhas", "lutar", "teia", "soltar")),
                opcao("soltar", "Cortar a teia e libertar o batedor orc", CONVERSAR, "Ele parece muito agradecido... e muito pesado.",
                    requer = all(flag("aranhas_vencidas"), noFlag("batedor_salvo")),
                    sucesso = out("O orc cai no chão com um baque, se levanta e bate no peito. 'Grak deve a vida a vocês. Grak leva vocês até Ugra.'", marca("batedor_salvo"), relacao("orcs", 1), xp(15), next = "c2_orcs"),
                    palavras = listOf("soltar", "cortar", "orc", "libertar", "batedor")),
                opcao("rastros", "Estudar os rastros dos orcs no bosque", INVESTIGAR, "Teste de Sobrevivência.",
                    teste = teste(Skill.SOBREVIVENCIA, 12, vantagemSe = any(origem("cacador"), classe("arqueiro")), porque = "Você lê rastros como quem lê um livro"),
                    sucesso = out("Os rastros dos orcs vão do bosque ao rio e voltam: buscam água e lenha, mais nada. Nenhum deles chegou perto de Pedravau. E há pegadas pequenas, de crianças orcs. Isso não é um bando de guerra: é um povo fugindo.", pista("orcs_inocentes"), xp(15)),
                    falha = out("Rastros por todo lado, de orcs, de aranhas, de lobos. Impossível tirar conclusões."),
                    palavras = listOf("rastros", "estudar", "pegadas", "orcs")),
                opcao("contornar", "Contornar as teias em silêncio até o acampamento orc", FURTIVO, "Teste de Furtividade. Se falhar, as aranhas descem.",
                    requer = noFlag("aranhas_vencidas"),
                    teste = teste(Skill.FURTIVIDADE, 13),
                    sucesso = out("Vocês passam entre as teias sem tocar em nenhum fio. Atrás de vocês, o orc preso continua xingando.", xp(10), next = "c2_orcs"),
                    falha = out("Um fio de teia gruda no ombro. Lá em cima, algo enorme se mexe e desce.", combate = "e_aranhas"),
                    palavras = listOf("contornar", "silêncio", "furtivo", "passar")),
                ir("acampamento", "Seguir até o acampamento orc", "c2_orcs", requer = any(flag("aranhas_vencidas"), visited("c2_orcs")), palavras = listOf("acampamento", "orcs", "seguir")),
                ir("voltar", "Voltar à Cruz dos Três Caminhos", "c2_encruzilhada", palavras = listOf("voltar", "encruzilhada")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c2_orcs", 2, "O acampamento da Horda", "acampamento", "cena_acampamento_orc",
            """
            Numa clareira além do Bosque Velho, dezenas de tendas de couro cercam uma grande fogueira. Há orcs afiando machados, sim, mas também velhos orcs remendando redes e crianças orcs correndo atrás de um porco fugido. No centro, sentada num toco como num trono, uma orc enorme de presa quebrada e tranças com anéis de ferro observa vocês chegarem: Ugra Dente-Partido.
            """.trimIndent(),
            variants = listOf(
                flag("orcs_aliados") to "Os orcs saúdam vocês batendo nos escudos. Ugra ergue a caneca na sua direção.",
                flag("salvos_pelos_orcs") to "Vocês ainda têm pedaços de teia grudados no cabelo. Os orcs acham isso muito engraçado.",
            ),
            aiBrief = "Acampamento orc com famílias, velhos e crianças: é um povo refugiado, não um bando de guerra. Ugra Dente-Partido, chefe orgulhosa e honrada, desconfia de humanos e respeita coragem e palavra dada.",
            npcs = listOf("ugra"),
            onEnter = listOf(revela("acampamento"), conhece("ugra")),
            choices = listOf(
                opcao("ouvir", "Perguntar a Ugra por que a Horda veio ao vale", CONVERSAR, "Ela fala pouco, mas fala a verdade.",
                    sucesso = out("""
                        "A montanha cospe cinza sobre os nossos pastos no norte. Mortos andam nas passagens. Ugra trouxe os velhos e as crianças para o sul." Ela cospe no fogo. "Os humanos da aldeia nos chamam de ladrões. Ugra nunca roubou uma galinha. Os goblins, sim. E os mortos que vêm da montanha."
                        """, pista("orcs_inocentes")),
                    palavras = listOf("perguntar", "ouvir", "horda", "por quê", "norte")),
                opcao("duelo", "Aceitar o desafio de Ugra: provar a coragem no aço", LUTAR, "Um duelo de honra. Ugra não quer matar ninguém.",
                    requer = noFlag("orcs_aliados"),
                    combate = "e_ugra", sucesso = out("'Assim que se fala!' Os orcs formam um círculo de escudos em volta de vocês."),
                    palavras = listOf("duelo", "desafio", "lutar", "aço", "honra")),
                opcao("alianca", "Propor uma aliança contra o necromante", CONVERSAR, "Teste de Persuasão. Os orcs respeitam quem ajuda o seu povo.",
                    requer = noFlag("orcs_aliados"),
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = any(flag("batedor_salvo"), flag("salvos_pelos_orcs"), clue("orcs_inocentes")), porque = "Vocês já mostraram que não são inimigos dos orcs"),
                    sucesso = out("""
                        Ugra olha vocês por muito tempo. "Se ajudarmos, os humanos dão terra para a Horda? A encosta leste do vale. Ugra quer palavra de honra." Vocês dão. Ela cospe na mão e a estende. "Então a Horda vai à montanha."
                        """, marca("orcs_aliados"), relacao("orcs", 2), marco("aliado_orcs"), missao("q_aliados", 0), xp(40)),
                    falha = out("'Humanos falam bonito', diz Ugra. 'Ugra quer ver aço, não palavras.'"),
                    palavras = listOf("aliança", "propor", "necromante", "juntos", "ajuda")),
                opcao("caminho", "Perguntar sobre o caminho para o Monte Fendido", CONVERSAR, "Os orcs viram coisas na montanha.",
                    requer = any(rel("orcs", 1), flag("orcs_aliados")),
                    sucesso = out("'O Portão Velho dos anões fica na encosta leste', diz Ugra. 'Ugra viu luzes verdes lá, à noite, e um homem de preto entrando com mortos atrás. E na ponte de pedra, no caminho, mora um troll que cobra pedágio. Muito burro. Muito forte.'", revela("ponte"), revela("monte"), xp(10)),
                    palavras = listOf("caminho", "montanha", "portão", "monte")),
                ir("voltar", "Voltar à Cruz dos Três Caminhos", "c2_encruzilhada", palavras = listOf("voltar", "encruzilhada")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Ugra despreza mentirosos e respeita coragem; as crianças orcs são curiosas."),
        ),
        Scene(
            "c2_conselho", 2, "O conselho de guerra", "castelo", "cena_conselho_guerra",
            """
            O salão de Corvalto está cheio de tochas e de gente nervosa. Sobre a mesa comprida, um mapa do vale com o Monte Fendido marcado em vermelho. Dona Isolda está de pé à cabeceira, com a espada do pai na cintura. A lua nova é amanhã à noite. Seja lá o que for acontecer na montanha, vai acontecer então.
            """.trimIndent(),
            variants = listOf(
                flag("castelo_aliado") to "Brunilda e trinta lanças esperam no pátio, com duas balistas sobre carroças.",
                flag("orcs_aliados") to "Ugra e seus guerreiros estão encostados nas paredes do salão, para horror dos criados.",
                flag("aldemar_aliado") to "Aldemar cochila numa cadeira perto da lareira, com Bico no chapéu.",
                flag("pacto_goblin") to "Pela janela, um goblin de panela na cabeça acena freneticamente do pátio: Gorgolho veio cumprir o trato.",
                rodrigoLivre to "Dom Rodrigo não está no salão. Ninguém o vê desde a tarde.",
            ),
            aiBrief = "Conselho de guerra no salão do castelo, na véspera da lua nova. Os aliados que o grupo conquistou estão presentes. Hora de planejar a subida ao Monte Fendido. Fim do Ato II.",
            npcs = listOf("isolda", "brunilda"),
            choices = listOf(
                opcao("planejar", "Estudar o mapa e planejar a subida", INVESTIGAR, "Teste de História: os túneis anões são antigos e confusos.",
                    teste = teste(Skill.HISTORIA, 13, vantagemSe = any(item("mapa_minas"), flag("aldemar_aliado")), porque = "Vocês têm o mapa dos túneis / a memória de Aldemar"),
                    sucesso = out("Vocês traçam o caminho: a ponte do troll, o Portão Velho dos anões, o ossário dos mineiros mortos e, lá no fundo, o salão onde o dragão dorme. Cada um sabe o seu lugar.", marca("plano_bom"), xp(20)),
                    falha = out("O mapa é velho, as estradas mudaram, e ninguém concorda com nada. Vão ter que improvisar."),
                    palavras = listOf("planejar", "mapa", "estudar", "plano")),
                opcao("partir", "Partir para o Monte Fendido (fim do Ato II)", DECIDIR, "Descanso longo. Começa o Ato III.",
                    sucesso = out("""
                        Vocês dormem poucas horas e partem antes do amanhecer. Isolda, no portão, entrega a cada um uma fita negra com o corvo de prata. "Voltem", é tudo o que ela diz. A estrada sobe para o norte, e o ar vai ficando quente e cheirando a enxofre.
                        """, se(rodrigoLivre, marca("rodrigo_fugiu"), marca("morvan_alerta")), marco("ato2"), xp(80), descanso(true),
                        missao("q_coroa", 1), next = "c3_sope"),
                    palavras = listOf("partir", "montanha", "ir", "dormir", "descansar")),
            ),
        ),
    )
}
