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
            Na encruzilhada, vocês avistam o Castelo de Corvalto ao sul e a torre do mago Aldemar a oeste. Para chegar ao acampamento dos orcs, é preciso atravessar o Bosque Velho, a leste.

            Ao norte, uma faixa de fumaça vermelha marca a direção do Monte Fendido.
            """.trimIndent(),
            revisit = "Vocês voltam à Cruz dos Três Caminhos. Ao sul fica o castelo; a oeste, a torre do mago; a leste, o Bosque Velho. Ao norte, a fumaça do Monte Fendido continua subindo.",
            variants = listOf(
                pronto to "Lá no alto, a fumaça da montanha está mais grossa a cada hora. A lua nova está perto.",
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
            No salão do castelo, Dona Isolda ocupa o lugar do pai, o barão que morreu há um mês. Ela segura uma espada sobre os joelhos.

            A capitã Brunilda está de pé junto a uma coluna, de olho em quem entra.
            """.trimIndent(),
            revisit = "Vocês voltam ao salão do castelo. Isolda continua na cadeira do pai, e Brunilda acompanha cada passo de vocês da coluna.",
            variants = listOf(
                rodrigoLivre to "Dom Rodrigo, o mordomo do castelo, está ao lado de Isolda. Ele gira um anel no dedo.",
                flag("rodrigo_preso") to "A cadeira ao lado de Isolda está vazia. Dom Rodrigo está acorrentado na torre fria.",
                flag("rodrigo_fugiu") to "Dom Rodrigo sumiu. Os guardas reviram cada canto do castelo, em vão.",
                flag("mensageiro_morto") to "Isolda olha para vocês por cima da espada. \"O mensageiro das cartas sumiu. Alguém aqui sabe por quê?\" Ninguém responde.",
                flag("cripta_fechada") to "A porta da cripta está selada por ordem de Isolda, com dois guardas na frente. Sem prova nova, ninguém desce.",
            ),
            aiBrief = "Salão frio do castelo. Dona Isolda (19 anos, de luto, orgulhosa e insegura) na cadeira do barão; Dom Rodrigo (mordomo cortês e frio, gira o anel quando mente) ao lado dela; a capitã Brunilda (seca e leal) numa coluna. O barão morreu envenenado há um mês, mas oficialmente \"foi o coração\".",
            npcs = listOf("isolda", "rodrigo", "brunilda"),
            onEnter = listOf(revela("castelo"), conhece("isolda"), conhece("rodrigo"), conhece("brunilda")),
            choices = listOf(
                opcaoCompra("comprar_pocao_cura", "Comprar poção de cura (25 coroas)", "A intendência do castelo vende. O grupo pode carregar até 3.", "A intendência do castelo entrega poção de cura e guarda as moedas sem cerimônia.", "pocao_cura", 25, 3, palavras = listOf("comprar", "cura", "loja")),
                opcaoCompra("comprar_kit_curandeiro", "Comprar kit de curandeiro (10 coroas)", "A intendência do castelo vende. O grupo pode carregar até 2.", "A intendência do castelo entrega kit de curandeiro e guarda as moedas sem cerimônia.", "kit_curandeiro", 10, 2, palavras = listOf("comprar", "curandeiro", "loja")),
                opcao("isolda", "Ouvir Dona Isolda", CONVERSAR, "A herdeira explica por que chamou vocês.",
                    sucesso = out("""
                        Isolda se levanta para falar com vocês.
                        """, se(not(item("chave_cripta")), ganha("chave_cripta")), missao("q_coroa", 0), missao("q_traidor", 0),
                        conforme = listOf(
                            not(perguntou("isolda", "pai")) to "\"Meu pai morreu logo depois de beber vinho. Disseram que foi o coração. Desde então, os mortos começaram a andar e a montanha voltou a soltar fumaça.\"",
                            Cond.Always to "\"Ele dizia que a Coroa de Brasa protegia o vale. Desçam à cripta, onde enterramos os barões, e vejam se a coroa ainda está lá.\"",
                            not(perguntou("isolda", "coroa")) to "Ela entrega a vocês uma chave de ferro.",
                            all(noFlag("rodrigo_preso"), noFlag("rodrigo_fugiu")) to "Dom Rodrigo tenta protestar, mas Isolda ergue a mão e ele se cala.",
                        )),
                    palavras = listOf("isolda", "ouvir", "herdeira", "conversar", "senhora")),
                opcao("observar", "Observar Dom Rodrigo enquanto Isolda fala", INVESTIGAR, "Teste de Perspicácia.",
                    requer = rodrigoLivre,
                    teste = teste(Skill.PERSPICACIA, 12, oculta = true, vantagemSe = flag("desconfia_rodrigo"), porque = "Brunilda já avisou sobre o anel"),
                    sucesso = out("Quando Isolda fala da cripta, Rodrigo gira o anel três vezes, depressa, e olha para a porta da ala leste, onde ficam os aposentos dele. Ele está com medo de alguma coisa lá dentro.", marca("desconfia_rodrigo", 2), xp(10)),
                    falha = out("Rodrigo parece apenas um criado dedicado, talvez dedicado até demais."),
                    palavras = listOf("observar", "rodrigo", "mordomo", "anel", "desconfiar")),
                ir("ir_cripta", "Descer à cripta dos barões", "c2_cripta", requer = all(item("chave_cripta"), noFlag("cripta_fechada")), dica = "Onde a coroa deveria estar.", palavras = listOf("cripta", "descer", "coroa", "túmulo")),
                ir("ir_passagem", "Entrar na cripta pela passagem secreta", "c2_cripta",
                    requer = all(flag("cripta_fechada"), any(flag("passagem_secreta"), flag("seguiu_mensageiro"), flag("mensageiro_capturado"))),
                    dica = "O caminho que o mensageiro usava, sem passar pelos guardas.", palavras = listOf("passagem", "secreta", "cripta", "mensageiro")),
                ir("ir_mensageiro", "Rastrear o mensageiro das cartas de \"M.\"", "c2_mensageiro",
                    requer = all(any(flag("seguiu_mensageiro"), used("c2_cripta", "rastros"), item("cartas_rodrigo"), flag("cripta_fechada"), clue("mensageiro_m")), noFlag("mensageiro_resolvido")),
                    dica = "Investigação: como a coroa saiu do castelo? Demora uma noite.", palavras = listOf("mensageiro", "cartas", "rastrear", "cera", "corvo")),
                ir("ir_guarda_sul", "Perguntar pela guarda que foi patrulhar o sul", "c2_guarda_sul",
                    requer = all(flag("desconfia_rodrigo", 2), noFlag("guarda_sul_resolvido")),
                    dica = "Investigação: a guarda obedeceu por lealdade, medo ou pagamento? Demora uma noite.", palavras = listOf("guarda", "sul", "patrulha", "ordem", "soldados")),
                ir("ir_promessa", "Levar a promessa feita aos orcs a Dona Isolda", "c2_promessa",
                    requer = all(flag("orcs_aliados"), noFlag("promessa_resolvida")),
                    dica = "Investigação: quem paga pela aliança com a Horda? Demora uma noite.", palavras = listOf("promessa", "orcs", "encosta", "isolda", "ratificar")),
                ir("ir_aposentos", "Revistar os aposentos do mordomo, na ala leste", "c2_aposentos",
                    requer = all(any(flag("desconfia_rodrigo", 2), clue("barao_envenenado")), rodrigoLivre), dica = "Se forem pegos, vai dar confusão.", palavras = listOf("aposentos", "quarto", "rodrigo", "revistar", "ala leste")),
                opcao("expor", "Mostrar as provas a Isolda e Brunilda", CONVERSAR, "Teste de Persuasão. Se falhar, Rodrigo reage.",
                    requer = all(any(item("cartas_rodrigo"), flag("mensageiro_capturado")), rodrigoLivre), mostrarBloqueada = true,
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = any(clue("barao_envenenado"), flag("mensageiro_capturado")), porque = "Vocês também têm a prova do veneno / O mensageiro capturado confirma tudo"),
                    sucesso = out("""
                        Isolda lê as cartas. Brunilda prende Rodrigo antes que ele consiga fugir.

                        O mordomo confessa que envenenou o vinho do barão com erva-moura. Entregou a coroa a um homem que assina as cartas com a letra M. Em troca, Rodrigo governaria o vale.

                        "Ele está na montanha. Vai acordar o dragão na lua nova."
                        """, marca("rodrigo_preso"), pista("rodrigo_traidor"), pista("barao_envenenado"), relacao("castelo", 2), marco("traidor"), missao("q_traidor", 1, QuestStatus.CONCLUIDA), xp(50)),
                    falha = out("Rodrigo ri, nervoso. \"Falsificações!\" E puxa um florete de dentro da bengala.", combate = "e_rodrigo"),
                    palavras = listOf("cartas", "mostrar", "expor", "acusar", "provas")),
                opcao("acusar", "Acusar Dom Rodrigo de frente, sem provas", LUTAR, "Teste de Persuasão diante de Isolda. Sem prova na mão, a acusação pode custar caro.",
                    requer = all(clue("barao_envenenado"), rodrigoLivre, not(item("cartas_rodrigo")), noFlag("mensageiro_capturado")),
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = clue("barao_envenenado"), porque = "Vocês sabem do veneno, mesmo sem poder provar quem serviu"),
                    sucesso = out("""
                        "O senhor envenenou o barão!" O salão inteiro prende a respiração. Rodrigo gira o anel, olha para Isolda — e corre. Ele some por uma porta estreita atrás da tapeçaria, que ninguém ali conhecia.

                        Isolda está de pé, pálida. "Vocês tinham razão. E mesmo assim, acusar sem prova quase custou a cabeça de vocês."
                        """, marca("rodrigo_fugiu"), marca("passagem_secreta"), marca("acusacao_sem_prova"), relacao("castelo", -1), xp(20)),
                    falha = out("""
                        "O senhor envenenou o barão!" Rodrigo leva a mão ao peito, ofendido. Isolda se levanta devagar.

                        "Vocês entram na minha casa, recebem a minha chave e acusam o homem que serviu meu pai por vinte anos — sem uma única prova?" Ela tira a chave da cripta da mão de vocês. "A cripta fica selada até aparecer prova de verdade."
                        """, marca("acusacao_sem_prova"), marca("cripta_fechada"), relacao("castelo", -2), xp(5)),
                    palavras = listOf("acusar", "rodrigo", "assassino", "confrontar")),
                opcao("guarda", "Pedir a Brunilda que a guarda do castelo marche com vocês", CONVERSAR, "Com o traidor preso — ou com a guarda do sul de volta — a capitã confia em vocês.",
                    requer = all(any(flag("rodrigo_preso"), flag("guarda_sul_voltou")), noFlag("castelo_aliado")),
                    sucesso = out("Brunilda bate o punho no peito. \"Trinta soldados e duas balistas. Não é um exército, mas é o que temos. Vamos com vocês até a montanha.\"", marca("castelo_aliado"), missao("q_aliados", 0), relacao("castelo", 1), xp(20),
                        conforme = listOf(
                            all(flag("guarda_sul_voltou"), noFlag("rodrigo_preso")) to "Os soldados que voltaram do sul ocupam o pátio em silêncio. Rodrigo, da janela, conta as lanças uma a uma.",
                        )),
                    palavras = listOf("guarda", "soldados", "brunilda", "aliados", "balistas")),
                ir("voltar", "Voltar à Cruz dos Três Caminhos", "c2_encruzilhada", palavras = listOf("voltar", "sair", "encruzilhada")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Isolda quer ser levada a sério; Rodrigo se trai quando pressionado; Brunilda respeita franqueza."),
        ),
        Scene(
            "c2_cripta", 2, "A cripta dos barões", "castelo", "cena_cripta",
            """
            A Coroa de Brasa desapareceu. Na cripta do castelo, vocês encontram a almofada onde ela ficava, sobre o túmulo do Rei-Ferreiro. O peso da coroa deixou uma marca no veludo.

            Ao lado está o caixão do barão Aldric. Ainda não colocaram a lápide.
            """.trimIndent(),
            aiBrief = "Cripta gelada do castelo, com estátuas de barões. A almofada onde ficava a Coroa de Brasa está vazia. Há uma inscrição antiga no túmulo do Rei-Ferreiro e o caixão recente do Barão Aldric num nicho.",
            onEnter = listOf(pista("coroa_sumiu"), missao("q_coroa", 1)),
            choices = listOf(
                opcao("inscricao", "Ler a inscrição antiga do túmulo do Rei-Ferreiro", INVESTIGAR, "Teste de História.",
                    teste = teste(Skill.HISTORIA, 13, vantagemSe = any(flag("lenda_brasa"), origem("aprendiz"), origem("acolito")), porque = "Vocês já conhecem a versão antiga da lenda"),
                    sucesso = out("""
                        A inscrição conta como Galdino, o Rei-Ferreiro, prendeu na coroa uma brasa tirada do peito do dragão. Para manter o dragão adormecido, a brasa precisa ficar na coroa e alguém deve dizer a Palavra de Sono. Devolver a brasa ao dragão vai libertá-lo.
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
            Vocês entram no quarto de Dom Rodrigo. Um cheiro amargo se mistura ao perfume das flores secas sobre a escrivaninha. Os livros estão em ordem e as roupas, bem dobradas.

            Passos se aproximam pelo corredor. Os guardas estão fazendo a ronda.
            """.trimIndent(),
            aiBrief = "Quarto impecável do mordomo Rodrigo, na ala leste. Há uma escrivaninha com gaveta trancada e um cheiro amargo de veneno escondido. Guardas patrulham o corredor.",
            choices = listOf(
                opcao("gaveta", "Abrir a gaveta trancada da escrivaninha", INVESTIGAR, "Teste de Ladinagem. Se falhar, os guardas ouvem.",
                    teste = teste(Skill.LADINAGEM, 13, vantagemSe = any(classe("ladino"), origem("andarilho")), porque = "Fechaduras são suas velhas amigas"),
                    sucesso = out("""
                        A fechadura cede com um clique. Dentro, um maço de cartas amarradas com fita preta, todas assinadas apenas com "M.": "...a coroa em troca do vale, como combinado... na lua nova, o dragão será meu, e você será barão..."
                        """, ganha("cartas_rodrigo"), pista("rodrigo_traidor"), xp(25)),
                    falha = out("A gaveta range alto. \"Quem está aí?\" A porta se abre e os guardas entram, de lanças em riste.", combate = "e_guardas_castelo"),
                    palavras = listOf("gaveta", "abrir", "escrivaninha", "fechadura", "trancada")),
                opcao("estantes", "Procurar a origem do cheiro amargo", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12),
                    sucesso = out("Atrás dos livros de etiqueta há um frasco azul quase vazio. O cheiro é inconfundível: erva-moura. E sob o frasco, um bilhete: \"Uma gota por cálice. M.\"", pista("barao_envenenado"), marca("desconfia_rodrigo", 2), xp(15)),
                    falha = out("Você revira os livros e espirra com a poeira. Passos param do lado de fora da porta... e seguem adiante."),
                    palavras = listOf("cheiro", "procurar", "livros", "estante", "frasco")),
                ir("voltar", "Sair antes que os guardas voltem", "c2_castelo", palavras = listOf("sair", "voltar", "salão")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c2_torre", 2, "A porta da Torre de Vidro-Negro", "torre", "cena_torre",
            """
            Duas armaduras imóveis bloqueiam a entrada da torre de Aldemar. Há símbolos gravados nos capacetes.

            Um corvo empoleirado acima da porta olha para vocês e fala. "Vieram vender alguma coisa? A gente não quer!"
            """.trimIndent(),
            instead = listOf(visited("c2_torre_topo") to "Vocês voltam à Torre de Vidro-Negro. As armaduras se afastam da porta, rangendo, e Bico resmunga lá de cima: \"Vocês de novo.\""),
            aiBrief = "Base da torre do mago Aldemar, na colina oeste. Duas armaduras animadas guardam a porta e pedem senha. Bico, o corvo falante e grosseiro, vigia de cima.",
            onEnter = listOf(revela("torre")),
            choices = listOf(
                ir("subir", "Subir ao laboratório de Aldemar", "c2_torre_topo", requer = visited("c2_torre_topo"), palavras = listOf("subir", "laboratório", "aldemar", "mago")),
                opcao("runas", "Ler os símbolos nos capacetes e descobrir a senha", INVESTIGAR, "Teste de Arcanismo.",
                    requer = not(visited("c2_torre_topo")),
                    teste = teste(Skill.ARCANISMO, 13, vantagemSe = any(classe("mago"), origem("aprendiz")), porque = "Você já viu guardiões assim nos livros"),
                    sucesso = out("Você decifra a charada escrita nas runas. \"Nasço do fogo, subo pelo ar e me desfaço ao vento. Quem sou?\" Você responde \"fumaça\". As armaduras se curvam e abrem passagem.", xp(20), next = "c2_torre_topo"),
                    falha = out("Você diz uma palavra qualquer. As runas acendem em vermelho: \"ERRADO.\"", combate = "e_armaduras"),
                    palavras = listOf("runas", "senha", "decifrar", "charada")),
                opcao("bico", "Convencer o corvo a chamar o mago", CONVERSAR, "Teste de Persuasão. O corvo é muito, muito mal-educado.",
                    requer = not(visited("c2_torre_topo")),
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = item("amuleto_osso"), porque = "Bico reconhece o amuleto e fica curioso"),
                    sucesso = out("\"Hum. Gente educada. Que raro.\" Bico voa para dentro por uma janela. Um minuto depois, as armaduras saem da frente, rangendo.", xp(15), next = "c2_torre_topo"),
                    falha = out("\"Vão embora, cabeças de nabo!\", grasna Bico, e as armaduras avançam.", combate = "e_armaduras"),
                    palavras = listOf("corvo", "bico", "chamar", "convencer", "mago")),
                opcao("forcar", "Passar à força pelas armaduras", LUTAR, "Combate contra as armaduras animadas.",
                    requer = not(visited("c2_torre_topo")),
                    combate = "e_armaduras", sucesso = out("Vocês sacam as armas. As runas dos elmos acendem em azul."),
                    palavras = listOf("forçar", "lutar", "armaduras", "atacar")),
                ir("voltar", "Voltar à Cruz dos Três Caminhos", "c2_encruzilhada", palavras = listOf("voltar", "encruzilhada")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c2_torre_topo", 2, "O laboratório de Aldemar", "torre", "cena_torre_topo",
            """
            Vocês encontram o mago Aldemar no alto da torre, cercado de livros e frascos que borbulham. Ele levanta os olhos do livro quando o corvo pousa no seu ombro.

            "Bico, sirva o chá às visitas." O corvo ergue uma asa. "Ah, é. Eu mesmo sirvo."
            """.trimIndent(),
            revisit = "Vocês sobem de novo ao laboratório. Aldemar levanta os olhos do livro, e Bico finge que não viu ninguém.",
            variants = listOf(flag("aldemar_aliado") to "Aldemar já está enfiando livros e frascos numa mochila velha, resmungando sobre a idade."),
            aiBrief = "Laboratório bagunçado do mago Aldemar, velho sábio, distraído e culpado (foi mestre do necromante Morvan). O corvo Bico completa as frases dele com grosserias. Aldemar sabe o segredo da Coroa de Brasa e a Palavra de Sono.",
            npcs = listOf("aldemar"),
            onEnter = listOf(conhece("aldemar"), revela("torre")),
            choices = listOf(
                opcao("segredo", "Perguntar como a Coroa de Brasa funciona", CONVERSAR, "Aldemar adora explicar coisas.",
                    requer = not(perguntou("aldemar", "coroa")),
                    sucesso = out("""
                        Aldemar tira os óculos. "Aquilo que parece uma pedra na coroa é uma brasa. Há trezentos anos, o Rei-Ferreiro tirou essa brasa do peito de Vharzul. Enquanto ela estiver na coroa, a Palavra de Sono mantém o dragão dormindo. Se devolverem a brasa, ele fica livre."
                        """, pista("verdade_coroa"), pista("tremores")),
                    palavras = listOf("coroa", "segredo", "brasa", "verdade", "dragão")),
                opcao("amuleto", "Mostrar o amuleto de osso ao mago", CONVERSAR, "Aldemar pode reconhecer de onde ele vem.",
                    requer = all(any(item("amuleto_osso"), clue("ossudos")), not(perguntou("aldemar", "morvan"))), mostrarBloqueada = true,
                    sucesso = out("""
                        Aldemar empalidece. "Morvan", sussurra. "Meu antigo aprendiz. Brilhante e faminto. Eu o expulsei desta torre quando o peguei conversando com cadáveres no porão." Ele tira os óculos. "Isso é culpa minha."
                        """, pista("nome_morvan"), xp(15)),
                    palavras = listOf("amuleto", "osso", "mostrar", "manto", "necromante")),
                opcao("plano", "Contar que a coroa sumiu", CONVERSAR, "O mago vai entender o que isso significa.",
                    requer = all(clue("nome_morvan"), clue("coroa_sumiu"), not(perguntou("aldemar", "plano"))), mostrarBloqueada = true,
                    sucesso = out("""
                        "Sumiu?" Aldemar senta pesadamente. "A coroa faz dormir, mas também prende. Se Morvan a pousar na cabeça do dragão no instante em que ele acordar, Vharzul será escravo dele. E há só uma noite em que isso é possível: a lua nova." Ele olha pela janela. "E ela está perto."
                        """, pista("plano_morvan"), xp(20)),
                    palavras = listOf("coroa", "sumiu", "roubada", "contar", "plano")),
                opcao("palavra", "Pedir que Aldemar ensine a Palavra de Sono", CONVERSAR, "Teste de Arcanismo para aprender as sílabas de verdade.",
                    requer = clue("verdade_coroa"), mostrarBloqueada = true,
                    teste = teste(Skill.ARCANISMO, 13, vantagemSe = any(classe("mago"), classe("feiticeiro"), origem("aprendiz")), porque = "Você tem a mente treinada para a magia"),
                    sucesso = out("Aldemar escreve as sílabas antigas num pergaminho e faz vocês repetirem até a língua doer. No fim, ele sorri pela primeira vez. \"Não é perfeito, mas o dragão não vai reclamar da pronúncia.\"", ganha("pergaminho_sono"), marca("palavra_sono"), marco("aldemar"), xp(30)),
                    falha = out("As sílabas embaralham na boca de vocês. Aldemar suspira e entrega o pergaminho. \"Leiam daqui, então. Devagar. E rezem.\"", ganha("pergaminho_sono"), marco("aldemar")),
                    palavras = listOf("palavra", "sono", "ensinar", "aprender", "sílabas")),
                opcao("convencer", "Convencer Aldemar a ir com vocês à montanha", CONVERSAR, "Teste de Persuasão. Ele é velho, medroso e culpado.",
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = clue("nome_morvan"), porque = "Ele sabe que deve isso ao vale"),
                    sucesso = out("Aldemar fica em silêncio um longo tempo. \"Eu ensinei a Morvan tudo o que ele sabe. É justo que eu esteja lá para desfazer.\" Ele pega o cajado. Bico grasna: \"Vamos morrer!\"", marca("aldemar_aliado"), relacao("aldemar", 2), missao("q_aliados", 0), xp(25)),
                    falha = out("\"Sou velho demais para montanhas\", resmunga o mago. Mas entrega a vocês duas poções de cura \"para não morrerem por falta de educação\".", ganha("pocao_cura", 2)),
                    palavras = listOf("convencer", "ir junto", "montanha", "ajudar", "aliado")),
                ir("voltar", "Descer e voltar à Cruz dos Três Caminhos", "c2_encruzilhada", palavras = listOf("voltar", "descer", "encruzilhada")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Aldemar responde perguntas com perguntas; Bico, o corvo, insulta todo mundo."),
        ),
        Scene(
            "c2_bosque", 2, "O Bosque Velho", "bosque", "cena_bosque",
            """
            A trilha para o acampamento dos orcs atravessa o Bosque Velho. Teias grossas ligam as árvores. Há ossos de animais presos nos fios.
            """.trimIndent(),
            variants = listOf(
                noFlag("aranhas_vencidas") to "Algo pesado se move nos galhos acima de vocês.",
                noFlag("batedor_salvo") to "Um orc está preso numa teia no meio da trilha. Ele se debate e pede ajuda.",
                flag("aranhas_vencidas") to "As aranhas fugiram para o alto das árvores.",
                flag("batedor_salvo") to "O batedor orc espera por vocês na beira da trilha, esfregando os pulsos.",
            ),
            revisit = "Vocês voltam ao Bosque Velho. As teias balançam entre as árvores.",
            aiBrief = "Floresta antiga e escura, com teias enormes. Aranhas gigantes caçam nos galhos. Um batedor orc está preso numa teia no meio da trilha. Além do bosque fica o acampamento orc.",
            onEnter = listOf(revela("bosque")),
            choices = listOf(
                opcao("aranhas", "Enfrentar as aranhas para soltar o prisioneiro", LUTAR, "Combate. Fogo e fumaça também espantam as aranhas.",
                    requer = noFlag("aranhas_vencidas"),
                    combate = "e_aranhas", sucesso = out("Vocês avançam entre as teias. Lá em cima, oito olhos se acendem."),
                    palavras = listOf("aranhas", "lutar", "teia", "soltar")),
                opcao("soltar", "Cortar a teia e libertar o batedor orc", CONVERSAR, "Ele parece muito agradecido... e muito pesado.",
                    requer = all(flag("aranhas_vencidas"), noFlag("batedor_salvo")),
                    sucesso = out("O orc cai no chão com um baque, se levanta e bate no peito. \"Grak deve a vida a vocês. Grak leva vocês até Ugra.\"", marca("batedor_salvo"), relacao("orcs", 1), xp(15), next = "c2_orcs"),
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
            Na clareira depois do bosque fica o acampamento dos orcs. Crianças correm entre as tendas atrás de um porco que escapou.

            Perto da fogueira, uma orc de tranças e uma presa quebrada observa a chegada de vocês. É Ugra Dente-Partido, a líder do grupo.
            """.trimIndent(),
            revisit = "Vocês voltam ao acampamento da Horda. As crianças orcs correm para ver quem chegou, e Ugra levanta os olhos da fogueira.",
            variants = listOf(
                flag("orcs_aliados") to "Os orcs saúdam vocês batendo nos escudos. Ugra ergue a caneca na sua direção.",
                flag("salvos_pelos_orcs") to "Vocês ainda têm pedaços de teia grudados no cabelo. Os orcs acham isso muito engraçado.",
            ),
            aiBrief = "Acampamento orc com famílias, velhos e crianças: é um povo refugiado, não um bando de guerra. Ugra Dente-Partido, chefe orgulhosa e honrada, desconfia de humanos e respeita coragem e palavra dada.",
            npcs = listOf("ugra"),
            onEnter = listOf(revela("acampamento"), conhece("ugra")),
            choices = listOf(
                opcao("ouvir", "Perguntar a Ugra por que a Horda veio ao vale", CONVERSAR, "Ela fala pouco, mas fala a verdade.",
                    requer = not(perguntou("ugra", "norte")),
                    sucesso = out("""
                        "A montanha cospe cinza sobre os nossos pastos no norte. Mortos andam nas passagens. Ugra trouxe os velhos e as crianças para o sul." Ela cospe no fogo. "Os humanos da aldeia nos chamam de ladrões. Ugra nunca roubou uma galinha. Os goblins, sim. E os mortos que vêm da montanha."
                        """, pista("orcs_inocentes")),
                    palavras = listOf("perguntar", "ouvir", "horda", "por quê", "norte")),
                opcao("duelo", "Aceitar o desafio de Ugra: provar a coragem no aço", LUTAR, "Um duelo de honra. Ugra não quer matar ninguém.",
                    requer = noFlag("orcs_aliados"),
                    combate = "e_ugra", sucesso = out("\"Assim que se fala!\" Os orcs formam um círculo de escudos em volta de vocês."),
                    palavras = listOf("duelo", "desafio", "lutar", "aço", "honra")),
                opcao("alianca", "Pedir ajuda aos orcs para enfrentar o necromante", CONVERSAR, "Teste de Persuasão. Os orcs respeitam quem ajuda o seu povo.",
                    requer = noFlag("orcs_aliados"),
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = any(flag("batedor_salvo"), flag("salvos_pelos_orcs"), clue("orcs_inocentes")), porque = "Vocês já mostraram que não são inimigos dos orcs"),
                    sucesso = out("""
                        Ugra olha vocês por muito tempo. "Se ajudarmos, os humanos dão terra para a Horda? A encosta leste do vale. Ugra quer palavra de honra." Vocês dão. Ela cospe na mão e a estende. "Então a Horda vai à montanha."
                        """, marca("orcs_aliados"), pista("promessa_encosta"), relacao("orcs", 2), marco("aliado_orcs"), missao("q_aliados", 0), xp(40)),
                    falha = out("\"Humanos falam bonito\", diz Ugra. \"Ugra quer ver aço, não palavras.\""),
                    palavras = listOf("aliança", "propor", "necromante", "juntos", "ajuda")),
                opcao("caminho", "Perguntar sobre o caminho para o Monte Fendido", CONVERSAR, "Os orcs viram coisas na montanha.",
                    requer = all(any(rel("orcs", 1), flag("orcs_aliados")), not(perguntou("ugra", "montanha"))),
                    sucesso = out("Ugra aponta para o leste. \"Vi um homem de preto entrar pelo Portão Velho dos anões. Os mortos foram atrás dele. À noite, dá pra ver luzes verdes lá. Cuidado com o troll na ponte. Ele cobra pedágio.\"", revela("ponte"), revela("monte"), xp(10)),
                    palavras = listOf("caminho", "montanha", "portão", "monte")),
                ir("voltar", "Voltar à Cruz dos Três Caminhos", "c2_encruzilhada", palavras = listOf("voltar", "encruzilhada")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Ugra despreza mentirosos e respeita coragem; as crianças orcs são curiosas."),
        ),
        Scene(
            "c2_conselho", 2, "O conselho de guerra", "castelo", "cena_conselho_guerra",
            """
            Isolda abre o mapa do vale na mesa do conselho e aponta para o Monte Fendido. "A lua nova está perto. Temos até lá para chegar à montanha."

            Ainda falta decidir por onde entrar e quem vai com vocês.
            """.trimIndent(),
            variants = listOf(
                flag("castelo_aliado") to "Brunilda e trinta soldados esperam no pátio, com duas balistas sobre carroças.",
                flag("orcs_aliados") to "Ugra e seus guerreiros estão encostados nas paredes do salão, para horror dos criados.",
                flag("aldemar_aliado") to "Aldemar cochila numa cadeira perto da lareira, com Bico no chapéu.",
                flag("pacto_goblin") to "Pela janela, um goblin de panela na cabeça acena freneticamente do pátio: Gorgolho veio cumprir o trato.",
                rodrigoLivre to "Dom Rodrigo não está no salão. Ninguém o vê desde a tarde.",
                flag("promessa_ratificada") to "Ugra mostra o documento da encosta leste para quem quiser ver, com o selo de Isolda bem no meio.",
                flag("promessa_escondida") to "Ugra olha para Isolda, depois para vocês, e não diz nada. A promessa da encosta continua sem dono.",
                flag("promessa_recusada") to "Não há orcs no salão. Ugra desfez o trato e voltou para o acampamento, mas deixou o caminho do Portão Velho desenhado num couro.",
                flag("guarda_sul_voltou") to "Os soldados que voltaram do sul guardam as portas do salão, de tabardo limpo e olhar cansado.",
            ),
            aiBrief = "Conselho de guerra no salão do castelo, na véspera da lua nova. Os aliados que o grupo conquistou estão presentes. Hora de planejar a subida ao Monte Fendido. Fim do Ato II.",
            npcs = listOf("isolda", "brunilda"),
            choices = listOf(
                opcao("planejar", "Estudar o mapa e planejar a subida", INVESTIGAR, "Teste de História: os túneis anões são antigos e confusos.",
                    teste = teste(Skill.HISTORIA, 13, vantagemSe = any(item("mapa_minas"), flag("aldemar_aliado")), porque = "Vocês têm o mapa dos túneis / Aldemar se lembra do caminho"),
                    sucesso = out("Vocês traçam o caminho: a ponte do troll, o Portão Velho dos anões, o ossário dos mineiros mortos e, lá no fundo, o salão onde o dragão dorme. Cada um sabe o seu lugar.", marca("plano_bom"), xp(20)),
                    falha = out("O mapa é velho, as estradas mudaram, e ninguém concorda com nada. Vão ter que improvisar."),
                    palavras = listOf("planejar", "mapa", "estudar", "plano")),
                ir("ir_promessa", "Levar a promessa feita aos orcs a Dona Isolda, antes de partir", "c2_promessa",
                    requer = all(flag("orcs_aliados"), noFlag("promessa_resolvida")),
                    dica = "Investigação: quem paga pela aliança com a Horda? Demora uma noite.", palavras = listOf("promessa", "orcs", "encosta", "isolda")),
                opcao("partir", "Partir para o Monte Fendido (fim do Ato II)", DECIDIR, "Descanso longo. Começa o Ato III.",
                    sucesso = out("""
                        Antes do amanhecer, Isolda entrega a cada um de vocês uma fita preta com o corvo de prata do castelo. "Voltem vivos."

                        Vocês seguem para o norte. O ar esquenta e começa a cheirar a enxofre.
                        """, seSenao(all(flag("carta_falsa"), rodrigoLivre),
                            listOf(marca("blefe_descoberto"), marca("morvan_alerta")),
                            listOf(se(flag("carta_falsa"), marca("ritual_atrasado")))),
                        se(rodrigoLivre, marca("rodrigo_fugiu"), marca("morvan_alerta")),
                        se(all(flag("orcs_aliados"), noFlag("promessa_resolvida")), marca("promessa_escondida"), marca("promessa_resolvida")),
                        marco("ato2"), xp(80), descanso(true), lua(),
                        missao("q_coroa", 1), next = "c3_sope"),
                    palavras = listOf("partir", "montanha", "ir", "dormir", "descansar")),
            ),
        ),

        Scene(
            "c2_mensageiro", 2, "O mensageiro das cartas", "encruzilhada", "cena_encruzilhada_medieval",
            """
            Na estrada abaixo do castelo, um vulto de capa espera junto à cruz de pedra, com uma pena de corvo no chapéu e luvas manchadas de cera verde. É ele quem leva e traz as cartas assinadas com uma única letra.

            Ele ainda não viu vocês. O cavalo dele pasta a poucos passos, já selado.
            """.trimIndent(),
            revisit = "Vocês voltam à cruz de pedra abaixo do castelo. O mensageiro continua esperando, de pena de corvo no chapéu.",
            variants = listOf(
                flag("rodrigo_preso") to "Ele espera uma carta que não vem: o mordomo está acorrentado na torre fria, e o mensageiro começa a desconfiar.",
                flag("seguiu_mensageiro") to "Vocês conhecem o caminho dele desde o cemitério velho. Ele não faz ideia.",
            ),
            aiBrief = "Estrada abaixo do castelo, junto à cruz de pedra. O mensageiro das cartas de \"M.\" espera com pena de corvo no chapéu e cera verde nas luvas. Ele sabe como a coroa saiu da cripta.",
            onEnter = listOf(lua()),
            choices = listOf(
                opcao("capturar", "Capturar o mensageiro antes que ele monte no cavalo", FURTIVO, "Teste de Furtividade. Vivo e falando, ele é uma prova que prende Rodrigo sem combate.",
                    requer = noFlag("mensageiro_resolvido"),
                    teste = teste(Skill.FURTIVIDADE, 13, vantagemSe = any(flag("seguiu_mensageiro"), classe("ladino")), porque = "Vocês conhecem o caminho dele / Mãos rápidas são o seu ofício"),
                    sucesso = out("""
                        Vocês o derrubam na lama antes que ele alcance o cavalo. Amarrado, ele fala depressa: é o mensageiro de "M.", levava as cartas ao castelo e foi ele quem tirou a coroa da cripta pela passagem secreta, com a chave que Rodrigo emprestou.

                        "Ele espera a coroa no salão da montanha", ele cospe. "Quando o dragão acordar, quer a coroa na mão, não no caminho."
                        """, pista("mensageiro_m"), marca("mensageiro_capturado"), marca("mensageiro_resolvido"), marca("passagem_secreta"), xp(35)),
                    falha = out("O mensageiro ouve o passo de vocês, salta no cavalo e some pela estrada do norte, largando uma pena de corvo na lama. Alguém vai ficar sabendo que o grupo está no encalço das cartas.", marca("mensageiro_fugiu"), marca("mensageiro_resolvido"), marca("morvan_alerta"), xp(5)),
                    palavras = listOf("capturar", "prender", "mensageiro", "cavalo", "amarrar")),
                opcao("carta_falsa", "Deixá-lo ir com uma carta falsa para o homem de manto negro", CONVERSAR, "Teste de Enganação. Uma carta falsa atrasa o ritual — se ninguém desmentir o blefe.",
                    requer = all(noFlag("mensageiro_resolvido"), luaAntes(6)),
                    teste = teste(Skill.ENGANACAO, 13, vantagemSe = item("cartas_rodrigo"), porque = "Vocês conhecem a caligrafia das cartas verdadeiras"),
                    sucesso = out("""
                        Vocês trocam a carta na bolsa dele por outra, com a mesma letra e o mesmo selo de cera verde: a coroa atrasou, o castelo desconfia, é melhor esperar mais uma noite antes de começar.

                        O mensageiro monta e parte para o norte, levando a mentira com ele.
                        """, pista("mensageiro_m"), marca("carta_falsa"), marca("mensageiro_resolvido"), xp(30)),
                    falha = out("O mensageiro lê a primeira linha, franze a testa e rasga a carta falsa em quatro. Depois monta e parte a galope, direto para o norte. O blefe foi descoberto antes de sair da estrada.", marca("blefe_descoberto"), marca("mensageiro_resolvido"), marca("morvan_alerta"), xp(5)),
                    palavras = listOf("carta", "falsa", "enganar", "blefe", "trocar")),
                opcao("matar", "Matar o mensageiro e fechar a fonte das cartas", DECIDIR, "Sem mensageiro, não há cartas. Isolda vai querer saber o que aconteceu com ele.",
                    requer = noFlag("mensageiro_resolvido"),
                    sucesso = out("""
                        É rápido e feio, como essas coisas costumam ser. As cartas param de chegar ao castelo naquela noite.

                        Quando Isolda perguntar pelo mensageiro, ninguém no salão vai olhar para vocês — e é exatamente assim que ela vai saber.
                        """, marca("mensageiro_morto"), marca("mensageiro_resolvido"), relacao("castelo", -1), xp(10)),
                    palavras = listOf("matar", "mensageiro", "fechar", "fonte")),
                opcao("seguir_passagem", "Seguir o mensageiro até a passagem secreta da cripta", FURTIVO, "Teste de Furtividade. Com a cripta selada, é a única entrada que resta.",
                    requer = all(flag("cripta_fechada"), noFlag("passagem_secreta")),
                    teste = teste(Skill.FURTIVIDADE, 12, vantagemSe = any(flag("seguiu_mensageiro"), classe("ladino")), porque = "Vocês conhecem o caminho dele / Andar sem ser visto é o seu ofício"),
                    sucesso = out("Vocês o seguem até a base da muralha, onde uma porta estreita se esconde atrás da hera: a passagem secreta que liga a estrada à cripta dos barões. Ele entra; vocês esperam, e entram atrás.", marca("passagem_secreta"), xp(20), next = "c2_cripta"),
                    falha = out("O mensageiro some entre as pedras da muralha. A passagem existe — vocês viram a hera se mexer — mas não acham a porta no escuro.", xp(5)),
                    palavras = listOf("passagem", "secreta", "cripta", "seguir", "muralha")),
                ir("voltar", "Voltar ao salão do castelo", "c2_castelo", palavras = listOf("voltar", "castelo", "salão")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "O mensageiro é um profissional pago, não um fanático: medo, ouro e uma saída honrosa pesam mais que lealdade."),
        ),
        Scene(
            "c2_guarda_sul", 2, "A guarda que foi para o sul", "castelo", "cena_castelo",
            """
            Uma semana antes da morte do barão, metade da guarda de Corvalto foi mandada patrulhar o sul, para longe da montanha. A ordem escrita ainda está no arquivo da capitã, com o selo do barão.

            Brunilda cruza os braços. "Sempre achei essa ordem estranha. Mas ordem com selo é ordem."
            """.trimIndent(),
            revisit = "Vocês voltam ao arquivo da capitã. A ordem que mandou a guarda para o sul continua sobre a mesa.",
            aiBrief = "Arquivo da capitã Brunilda no castelo. A ordem escrita que afastou metade da guarda para o sul, uma semana antes da morte do barão, está sobre a mesa com o selo dele.",
            npcs = listOf("brunilda"),
            onEnter = listOf(lua()),
            choices = listOf(
                opcao("buscar_ordem", "Examinar a ordem escrita e o selo do barão", INVESTIGAR, "Teste de Investigação. Papel e cera contam histórias.",
                    requer = noFlag("guarda_sul_resolvido"),
                    teste = teste(Skill.INVESTIGACAO, 12, vantagemSe = flag("desconfia_rodrigo", 2), porque = "Vocês já desconfiam de quem manda no castelo"),
                    sucesso = out("""
                        O selo foi raspado e refeito: por baixo da cera nova aparece a marca da lâmina, e a letra da ordem não é a do escrivão do barão. É a ordem falsa da guarda — alguém afastou os soldados do castelo uma semana antes do veneno, com um papel que o barão nunca assinou.
                        """, pista("ordem_falsa_sul"), marca("ordem_vista"), xp(25)),
                    falha = out("O selo parece verdadeiro e a letra, comum. Se há algo errado nessa ordem, não é o papel que vai contar.", xp(5)),
                    palavras = listOf("ordem", "examinar", "selo", "papel", "arquivo")),
                opcao("falar_soldados", "Cavalgar até os soldados do sul e mostrar o que descobriram", CONVERSAR, "Teste de Persuasão. Com a prova da ordem falsa, a guarda volta — e o sul fica sem ninguém.",
                    requer = all(clue("ordem_falsa_sul"), noFlag("guarda_sul_resolvido")),
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = rel("castelo", 1), porque = "O castelo já confia em vocês"),
                    sucesso = out("""
                        O sargento lê a ordem duas vezes, cospe no chão e manda selar os cavalos. "Obedecemos a um papel falso enquanto o barão morria. Isso não fica assim."

                        A guarda volta para Corvalto naquela noite. A estrada do sul, atrás deles, fica vazia — sem patrulha nenhuma.
                        """, marca("guarda_sul_voltou"), marca("sul_desprotegido"), marca("guarda_sul_resolvido"), relacao("castelo", 1), missao("q_aliados", 0), xp(35)),
                    falha = out("O sargento ouve, balança a cabeça e mostra a ordem com o selo. \"Sem uma ordem nova da Dona Isolda, a gente não sai daqui.\" Os soldados ficam no sul.", marca("guarda_sul_resolvido"), xp(5)),
                    palavras = listOf("soldados", "sul", "cavalgar", "mostrar", "guarda")),
                opcao("levar_isolda", "Levar a ordem falsa a Isolda e pedir uma ordem verdadeira", CONVERSAR, "A herdeira pode chamar a guarda de volta com a própria assinatura.",
                    requer = all(clue("ordem_falsa_sul"), noFlag("guarda_sul_resolvido"), rel("castelo", 1)),
                    sucesso = out("""
                        Isolda lê a ordem, passa o dedo no selo raspado e fica em silêncio um longo tempo. Depois pega a pena e escreve, com a própria letra: a guarda do sul volta para Corvalto hoje.

                        "E quem assinou a outra", ela diz, "vai me explicar pessoalmente."
                        """, marca("guarda_sul_voltou"), marca("sul_desprotegido"), marca("guarda_sul_resolvido"), relacao("castelo", 1), missao("q_aliados", 0), xp(30)),
                    palavras = listOf("isolda", "ordem", "assinatura", "chamar", "guarda")),
                ir("voltar", "Voltar ao salão do castelo", "c2_castelo", palavras = listOf("voltar", "castelo", "salão")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Brunilda respeita prova e franqueza; os soldados do sul obedecem a papel assinado, não a boato."),
        ),
        Scene(
            "c2_promessa", 2, "A promessa aos orcs", "castelo", "cena_conselho_guerra",
            """
            Ugra pediu a encosta leste do vale para a Horda, e o grupo deu a palavra de honra — sem Dona Isolda presente, sem documento, sem os fazendeiros que pastam o gado naquela encosta saberem de nada.

            Isolda espera na mesa do conselho. Ugra espera na porta. Alguém tem que contar a verdade para uma das duas.
            """.trimIndent(),
            revisit = "A mesa do conselho continua posta, e a promessa feita aos orcs continua esperando uma decisão.",
            aiBrief = "Conselho no castelo: a promessa da encosta leste feita à Horda orc sem Isolda presente precisa ser ratificada, escondida ou desfeita diante dela e de Ugra.",
            npcs = listOf("isolda", "ugra"),
            onEnter = listOf(lua()),
            choices = listOf(
                opcao("ratificar", "Contar tudo a Isolda e pedir que ela ratifique a promessa", DECIDIR, "Orcs firmes e castelo do lado de vocês — mas os fazendeiros da encosta viram oposição.",
                    requer = all(flag("orcs_aliados"), noFlag("promessa_resolvida")),
                    sucesso = out("""
                        Isolda ouve, olha para Ugra, olha para o mapa. "A encosta leste é do vale, e o vale precisa da Horda. Que seja." Ela assina o documento diante de todos.

                        Ugra bate no peito, satisfeita. Na aldeia, os fazendeiros da encosta recebem a notícia como um soco: pasto prometido a orcs, sem ninguém perguntar a eles.
                        """, marca("promessa_ratificada"), marca("promessa_resolvida"), marca("orcs_firmes"), relacao("castelo", 1), relacao("vila", -1), xp(30)),
                    palavras = listOf("ratificar", "contar", "isolda", "assinar", "promessa")),
                opcao("esconder", "Não contar nada a Isolda por enquanto", DECIDIR, "Tudo fica como está — até a promessa ser cobrada.",
                    requer = all(flag("orcs_aliados"), noFlag("promessa_resolvida")),
                    sucesso = out("Vocês falam do mapa, da montanha e do troll da ponte. Da encosta leste, ninguém fala nada. Ugra percebe, e não diz uma palavra — o que, vindo dela, é pior que um grito.", marca("promessa_escondida"), marca("promessa_resolvida"), xp(10)),
                    palavras = listOf("esconder", "silêncio", "depois", "nada")),
                opcao("recusar", "Desfazer a promessa olhando Ugra nos olhos", CONVERSAR, "Perde os orcs. Ugra respeita quem fala a verdade de frente.",
                    requer = all(flag("orcs_aliados"), noFlag("promessa_resolvida")),
                    sucesso = out("""
                        "A encosta não é nossa para dar", vocês dizem. O salão inteiro prende a respiração.

                        Ugra olha vocês por muito tempo. Depois cospe no chão, sem raiva. "Humano que desfaz promessa olhando nos olhos vale mais que humano que promete bonito. A Horda não vai à montanha. Mas escuta: o Portão Velho dos anões fica na encosta leste da montanha, e o troll da ponte cobra pedágio. Não morre lá, humano honesto."
                        """, marca("promessa_recusada"), marca("promessa_resolvida"), marca("orcs_aliados", 0), marca("portao_velho_indicado"), revela("ponte"), revela("monte"), xp(20)),
                    palavras = listOf("recusar", "desfazer", "ugra", "verdade", "promessa")),
                ir("voltar_castelo", "Voltar ao salão do castelo", "c2_castelo", requer = not(visited("c2_conselho")), palavras = listOf("voltar", "castelo", "salão")),
                ir("voltar_conselho", "Voltar ao conselho de guerra", "c2_conselho", requer = visited("c2_conselho"), palavras = listOf("voltar", "conselho", "guerra")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Isolda quer governar de verdade; Ugra despreza mentira e respeita palavra dada ou desfeita de frente."),
        ),
    )
}
