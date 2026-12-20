package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*
import cronicas.engine.campaign.Brisa2World.anselmoVivo
import cronicas.engine.campaign.Brisa2World.jocaAlcaide
import cronicas.engine.campaign.Brisa2World.recifeAmigo

object Brisa2Act2 {
    /** Os mortos da Estrela ainda guardam o navio (ninguém cantou a passagem deles no ano passado). */
    private val mortosNaEstrela = all(noFlag("antes_fim_passagem"), noFlag("antes_fim_pacto"))
    /** O caminho até a cabine já foi aberto (pelos mortos, pela luta ou contra os mergulhadores). */
    private val caminhoAberto = any(flag("estrela_em_paz"), flag("estrela_vencida"), flag("casco_livre"))
    private val sabeDasLanternas = any(flag("antes_pista_lanternas_falsas"), flag("antes_verdade_revelada"), flag("antes_item_diario_primeiro"))

    val scenes = listOf(
        Scene(
            "b2_amanhecer", 2, "Duas noites", "vila", "cena_b2_amanhecer",
            """
            Amanhece sobre a baía seca. Faltam duas noites para a maré grande.

            Lá longe, depois do recife, a linha escura do mar parece mais alta do que ontem, como uma parede que alguém está levantando devagar.

            O casco da Estrela espera na lama. O navio do Consórcio continua ancorado. No templo, o Arquivo de Sal guarda os papéis dos fundadores. E a vila ainda não sabe o que vem por aí.
            """.trimIndent(),
            revisit = "Vocês voltam à praça. A parede escura do mar, lá longe, parece um pouco mais alta a cada hora.",
            variants = listOf(
                all(flag("aina_livre"), noFlag("aina_em_casa")) to "Ainá está sentada na escada do templo, de olhos fechados, cantarolando baixinho para não esquecer as notas.",
                item("carta_sal") to "A Carta do Sal pesa na mochila de vocês, dentro do cofre de chumbo.",
                flag("evacuacao") to "Carroças sobem a estrada das falésias, cheias de redes, panelas e crianças.",
            ),
            aiBrief = "Ato II, de dia, na vila. Faltam duas noites para a maré grande. O grupo pode ir ao casco da Estrela, tentar chegar ao navio do Consórcio (onde Ainá está presa), pesquisar no arquivo do templo, falar com o conselho da vila ou com os Filhos do Recife. Quando quiser, espera a noite da maré grande (Ato III).",
            onEnter = listOf(missao("q2_vila", 0)),
            choices = listOf(
                ir("ir_estrela", "Atravessar a lama até o casco da Estrela", "b2_estrela", dica = "O navio afundado há cento e vinte anos.", palavras = listOf("estrela", "casco", "navio", "naufrágio")),
                ir("ir_garca", "Tentar chegar à Garça Branca", "b2_garca", dica = "O navio do Consórcio, além do recife.", palavras = listOf("garça", "navio", "consórcio", "ainá")),
                ir("ir_arquivo", "Procurar no Arquivo de Sal do templo", "b2_arquivo", dica = "Os papéis dos fundadores.", palavras = listOf("arquivo", "templo", "livro", "anselmo")),
                ir("ir_conselho", "Falar com o conselho da vila", "b2_conselho", dica = "Avisar os moradores do perigo.", palavras = listOf("conselho", "vila", "avisar", "moradores", "alcaide")),
                ir("ir_recife", "Ir à Gruta das Conchas", "b2_recife", dica = "Os Filhos do Recife conhecem os cantos.", palavras = listOf("gruta", "recife", "saluá", "canto")),
                ir("ir_engenharia", "Investigar a engenharia do sino", "b2_sino_engenharia", dica = "Demora uma vigília. A corrente de bronze tem dono e desenho.", palavras = listOf("engenharia", "corrente", "sino", "roldanas")),
                opcao("dormir", "Dormir algumas horas antes da noite", DESCANSAR, "Descanso longo: recupera tudo. Só uma vez.",
                    sucesso = out("Vocês dormem na casa amarela de Ilda até a tarde. O sino toca em sonho.", descanso(true))),
                ir("esperar", "Esperar a noite da maré grande", "b3_vespera", dica = "Começa o Ato III. Não haverá volta.", palavras = listOf("esperar", "noite", "maré grande", "partir")),
            ),
        ),
        Scene(
            "b2_estrela", 2, "O casco da Estrela", "estrela", "cena_b2_estrela",
            """
            O casco da Estrela de Ondral é maior do que parecia de longe. Está deitado de lado na lama, coberto de cracas e algas secas, com o mastro principal partido ao meio. Cento e vinte anos debaixo d'água transformaram a madeira em algo parecido com pedra.

            Cordas e bombas de água do Consórcio cercam a popa, a parte de trás do navio. Ali ficava a cabine do capitão.
            """.trimIndent(),
            revisit = "Vocês voltam ao casco da Estrela. A lama em volta dele já começou a secar e rachar.",
            instead = listOf(caminhoAberto to "O casco da Estrela está quieto. O caminho até a popa, onde fica a cabine do capitão, está aberto."),
            variants = listOf(
                mortosNaEstrela to "Quando vocês tocam o casco, a lama em volta começa a borbulhar. Os mergulhadores do Consórcio não chegam perto: preferem trabalhar de longe, com ganchos compridos.",
                nao(mortosNaEstrela) to "O casco está em silêncio. Os mortos desta tripulação partiram no ano passado. Só os mergulhadores do Consórcio trabalham ali, cavando em volta da popa.",
            ),
            aiBrief = "O casco da Estrela de Ondral, exposto na lama além do recife. A cabine do capitão fica na popa. Se os afogados não partiram no capítulo anterior, a tripulação morta ainda guarda o navio; se partiram, só mergulhadores do Consórcio estão ali.",
            onEnter = listOf(revela("estrela"), marco("estrela"), missao("q2_estrela", 0), pista("estrela_exposta")),
            choices = listOf(
                opcao("pedir_passagem", "Pedir passagem aos mortos da Estrela", CONVERSAR, "Teste de História. Saber o que aconteceu naquela noite ajuda.",
                    requer = all(mortosNaEstrela, nao(caminhoAberto)),
                    teste = teste(Skill.HISTORIA, 14, vantagemSe = sabeDasLanternas, porque = "Vocês sabem da Noite das Lanternas Falsas"),
                    sucesso = out("Da lama sobe um vulto coroado de corais negros: o Capitão da Estrela. Vocês contam o que sabem da noite das lanternas falsas. O capitão escuta, imóvel. \"Então alguém lembrou.\" Os mortos se afastam do caminho da cabine.", marca("estrela_em_paz"), relacao("recife", 1), xp(40), next = "b2_cabine"),
                    falha = out("As palavras de vocês soam como desculpas de quem acendeu as lanternas. A lama ferve.", combate = "e2_estrela"),
                    palavras = listOf("mortos", "passagem", "pedir", "capitão", "falar")),
                opcao("forcar_mortos", "Abrir caminho entre os mortos à força", LUTAR, "Combate contra os guardiões da Estrela.",
                    requer = all(mortosNaEstrela, nao(caminhoAberto)),
                    combate = "e2_estrela", sucesso = out("Vocês sobem no casco de armas na mão."), umaVez = false,
                    palavras = listOf("lutar", "forçar", "atacar", "mortos")),
                opcao("entrar_escondido", "Entrar na popa sem ser visto pelos mergulhadores", FURTIVO, "Teste de Furtividade.",
                    requer = all(nao(mortosNaEstrela), nao(caminhoAberto)),
                    teste = teste(Skill.FURTIVIDADE, 13),
                    sucesso = out("Vocês esperam a troca de turno dos mergulhadores e se enfiam por um rombo no casco, direto na popa.", marca("casco_livre"), xp(15), next = "b2_cabine"),
                    falha = out("Um mergulhador vê vocês e sopra um apito. Os outros largam as pás e pegam os arpões.", combate = "e2_casco"),
                    palavras = listOf("entrar", "esconder", "popa", "escondido")),
                opcao("expulsar_mergulhadores", "Expulsar os mergulhadores do casco", LUTAR, "Combate.",
                    requer = all(nao(mortosNaEstrela), nao(caminhoAberto)),
                    combate = "e2_casco", sucesso = out("Vocês avançam pela lama contra os mergulhadores."), umaVez = false,
                    palavras = listOf("expulsar", "mergulhadores", "lutar", "atacar")),
                ir("ir_cabine", "Entrar na cabine do capitão", "b2_cabine", requer = caminhoAberto, palavras = listOf("cabine", "entrar", "popa", "capitão")),
                ir("voltar", "Voltar à vila", "b2_amanhecer", palavras = listOf("voltar", "vila")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b2_cabine", 2, "A cabine do capitão", "estrela", "cena_b2_cabine",
            """
            A cabine do capitão está inclinada e escura. A luz entra por um rombo no teto. Há uma mesa presa ao chão, um armário de mapas apodrecido e, embaixo de uma viga caída, um cofre pequeno de chumbo, do tamanho de um pão.

            O chumbo não enferruja nem deixa a água entrar. Quem guardou alguma coisa ali queria que ela durasse.
            """.trimIndent(),
            revisit = "Vocês voltam à cabine inclinada do capitão. A água escorre devagar pelas paredes.",
            instead = listOf(item("carta_sal") to "A cabine do capitão está como vocês deixaram: a viga afastada, o lugar vazio onde estava o cofre de chumbo."),
            aiBrief = "Cabine do capitão da Estrela, inclinada e escura. Um cofre de chumbo, preso sob uma viga caída, guarda a Carta do Sal: o documento do rei que dava as salinas ao povo do Recife. O diário de bordo também está aqui.",
            choices = listOf(
                opcao("erguer_viga", "Erguer a viga e tirar o cofre de chumbo", ARRISCAR, "Teste de Atletismo.",
                    requer = nao(item("carta_sal")),
                    teste = teste(Skill.ATLETISMO, 14),
                    sucesso = out("""
                        A viga range e cede. Dentro do cofre de chumbo, embrulhado em pano encerado, há um pergaminho com o lacre vermelho do rei de cento e vinte anos atrás.

                        Vocês leem: "Concedemos ao povo do Recife as salinas da Costa de Ondral, para sempre, a eles e a seus filhos." Embaixo, a assinatura do rei e um selo de cera em forma de onda.
                        """, ganha("carta_sal"), pista("carta_sal"), marco("carta"), missao("q2_estrela", 1), xp(40)),
                    falha = out("A viga escorrega e prende a mão de alguém contra a parede. Ainda assim, ela se mexeu um pouco.", dano("1d8")),
                    umaVez = false, palavras = listOf("erguer", "viga", "cofre", "chumbo", "pegar")),
                opcao("diario_bordo", "Ler o diário de bordo do capitão", INVESTIGAR, "Teste de História.",
                    teste = teste(Skill.HISTORIA, 12, vantagemSe = origem("erudito"), porque = "Você lê letra antiga com facilidade"),
                    sucesso = out("""
                        A tinta resistiu dentro de uma caixa de couro. O capitão escreveu: "Levamos a Carta do Rei a Porto Aurífero, para registrar as salinas em nome do Recife. A Casa Sal Branco ofereceu comprá-las. Recusamos."

                        A última página, de letra tremida: "Luzes na costa, onde nunca houve luzes. Viramos o leme."
                        """, pista("carta_sal"), marca("diario_estrela"), xp(20)),
                    falha = out("As páginas grudaram umas nas outras. Vocês só conseguem ler a última linha: \"Viramos o leme.\""),
                    palavras = listOf("diário", "bordo", "ler", "capitão", "livro")),
                ir("ir_ossos", "Procurar os ossos prometidos a Ainá", "b2_ossos", dica = "Demora uma vigília. Abaixo da cabine, onde a água é mais escura.", palavras = listOf("ossos", "ainá", "promessa", "tripulação")),
                ir("voltar", "Sair do casco e voltar à vila", "b2_amanhecer", palavras = listOf("voltar", "sair", "vila")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b2_garca", 2, "Além do recife", "garca", "cena_b2_garca",
            """
            A Garça Branca está ancorada onde a lama termina e a água funda começa, depois do recife. É um navio de três mastros, pintado de branco, com o símbolo do Consórcio na proa: uma balança sobre ondas.

            A corrente de bronze sai de uma escotilha, uma abertura redonda no casco, e mergulha na lama em direção ao sino. Guardas com bestas vigiam o convés, o andar de cima do navio.
            """.trimIndent(),
            revisit = "Vocês voltam à beira da água funda. A Garça Branca balança devagar, com os guardas no convés.",
            aiBrief = "A Garça Branca, navio do Consórcio, ancorada na água funda além do recife. Ainá está presa no porão. Guardas vigiam o convés. O grupo pode chegar num barco do Recife, disfarçado de mergulhador contratado ou a nado.",
            onEnter = listOf(revela("garca")),
            choices = listOf(
                opcao("barco_recife", "Ir no barco estreito de Taren, pela água escura", MOVER, "Os Filhos do Recife conhecem a corrente.",
                    requer = any(recifeAmigo, flag("tregua_taren")), mostrarBloqueada = true,
                    sucesso = out("Taren rema sem fazer barulho, colado à sombra do casco. Vocês sobem pela corrente da âncora e descem para o porão pela escotilha.", next = "b2_porao"),
                    palavras = listOf("barco", "taren", "recife", "remar")),
                opcao("disfarce", "Embarcar disfarçados de mergulhadores contratados", CONVERSAR, "Teste de Enganação. O Consórcio está contratando gente nas docas.",
                    requer = any(flag("vaga_mergulhador"), clue("mergulhadores")), mostrarBloqueada = true,
                    teste = teste(Skill.ENGANACAO, 13, vantagemSe = flag("vaga_mergulhador"), porque = "Vocês sabem que estão contratando"),
                    sucesso = out("O contramestre mal olha para vocês. \"Mais carne para o casco assombrado. Desçam ao porão e esperem.\"", marca("disfarce"), se(flag("nome_morto"), marca("reconhecido"), relacao("consorcio", -1)), next = "b2_porao",
                        conforme = listOf(flag("nome_morto") to "Um mergulhador velho para no meio do convés: \"Esse nome era do meu parceiro. Ele não voltou do casco.\" O contramestre anota alguma coisa no livro dele.")),
                    falha = out("\"Nunca vi vocês nas docas.\" O contramestre sopra um apito.", combate = "e2_garca"),
                    palavras = listOf("disfarce", "mergulhador", "contratado", "enganar")),
                opcao("nadar", "Nadar até o navio e subir pela corrente da âncora", ARRISCAR, "Teste de Atletismo.",
                    teste = teste(Skill.ATLETISMO, 14, vantagemSe = origem("pescador"), porque = "Você nada nestas águas desde criança"),
                    sucesso = out("A água funda está gelada. Vocês sobem pela corrente da âncora, encharcados, e entram no porão por uma escotilha aberta.", next = "b2_porao"),
                    falha = out("Um guarda vê as cabeças de vocês na água e grita. Vocês sobem a bordo, mas os guardas já esperam no porão.", dano("1d4", Alvo.TODOS), combate = "e2_garca"),
                    umaVez = false, palavras = listOf("nadar", "água", "âncora", "subir")),
                ir("voltar", "Voltar à vila", "b2_amanhecer", palavras = listOf("voltar", "vila")),
            ),
        ),
        Scene(
            "b2_porao", 2, "O porão da Garça", "garca", "cena_b2_porao",
            """
            O porão cheira a sal, piche e vela queimada. Entre caixotes e barris, uma moça de tranças está sentada no chão, com os pulsos presos em grilhões, que são argolas de ferro ligadas a uma corrente. Ela canta baixinho dentro de um tubo de latão que sobe pelo casco.

            É Ainá. Quando vê vocês, para de cantar por um instante, e lá longe o sino desafina.

            Numa mesinha perto da escada, Lázaro Quina conta caixotes com uma pena atrás da orelha. A porta da cabine da Superintendente fica no alto da escada.
            """.trimIndent(),
            revisit = "Vocês voltam ao porão da Garça. A vela da mesinha de Quina está quase no fim.",
            instead = listOf(flag("aina_livre") to "O porão da Garça está vazio. Os grilhões de Ainá estão abertos no chão, ao lado do tubo de latão. Quina continua na mesinha, fingindo que não vê vocês."),
            aiBrief = "Porão da Garça Branca. Ainá, 16 anos, está acorrentada e canta num tubo de latão ligado ao sino. Lázaro Quina conta caixotes na mesinha dele. A cabine de Otília fica no alto da escada.",
            npcs = listOf("quina"),
            onEnter = listOf(conhece("quina")),
            choices = listOf(
                opcao("libertar", "Abrir os grilhões de Ainá", ARRISCAR, "Teste de Ladinagem.",
                    requer = noFlag("aina_livre"),
                    teste = teste(Skill.LADINAGEM, 13, vantagemSe = any(flag("quina_virou"), item("ferramentas_ladrao")), porque = "Quina deu a chave / Suas gazuas dão conta"),
                    sucesso = out("""
                        A fechadura cede com um estalo. Ainá esfrega os pulsos e segura a mão de vocês com força.

                        "Eu cantei dentro do sino, e o bronze guarda o canto. Agora o sino segura o mar sozinho até a maré grande. Se ninguém cantar o Retorno lá, na hora certa, o mar volta de uma vez."
                        """, marca("aina_livre"), conhece("aina"), pista("sino_canto"), pista("canto_vazante"), missao("q2_aina", 1, QuestStatus.CONCLUIDA), marco("aina"), relacao("recife", 2), xp(50)),
                    falha = out("A gazua quebra dentro da fechadura com um estalo alto. Passos descem a escada.", combate = "e2_garca"),
                    umaVez = false, palavras = listOf("libertar", "grilhões", "ainá", "soltar", "abrir")),
                opcao("quina_acordo", "Propor um acordo a Lázaro Quina", CONVERSAR, "Teste de Persuasão. Ele odeia vocês, mas odeia mais a chefe.",
                    requer = noFlag("quina_virou"),
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = rel("consorcio", 1), porque = "Vocês já fizeram negócio com o Consórcio"),
                    sucesso = out("""
                        Quina mexe o chá devagar. "Se a Superintendente cair, o Consórcio vai precisar de alguém que conheça esta costa." Ele empurra uma chave pequena pela mesa.

                        "Ela quer que a onda venha. A água enterra o casco, o arquivo do templo e qualquer testemunha. Depois ela zarpa. Eu sou só o secretário, claro."
                        """, marca("quina_virou"), pista("plano_otilia"), relacao("consorcio", -1), xp(30)),
                    falha = out("Quina sorri. \"Da última vez que confiei em vocês, perdi o emprego.\" Ele toca uma sineta.", combate = "e2_garca"),
                    palavras = listOf("quina", "acordo", "proposta", "trair")),
                opcao("cabine", "Subir e revistar a cabine de Otília", INVESTIGAR, "Teste de Furtividade.",
                    requer = noFlag("ordens_roubadas"),
                    teste = teste(Skill.FURTIVIDADE, 14, vantagemSe = flag("disfarce"), porque = "Ninguém estranha um mergulhador na escada"),
                    sucesso = out("""
                        A cabine está arrumada como um escritório. Na mesa, uma carta de Porto Aurífero: "O rei assina a carta régia do sal no fim do mês. Até lá, nenhum papel antigo pode aparecer."

                        Embaixo, na letra precisa de Otília: "A maré grande resolve o resto: casco, arquivo, testemunhas. Danos aceitáveis."
                        """, pista("plano_otilia"), marca("ordens_roubadas"), xp(25)),
                    falha = out("A porta da cabine range. Uma voz de mulher pergunta, lá de dentro: \"Quina?\" Vocês descem a escada às pressas."),
                    palavras = listOf("cabine", "revistar", "otília", "papéis", "ordens")),
                opcao("trocar_ossos", "Trocar os ossos pela liberdade de Ainá", DECIDIR, "Otília paga. O Recife nunca vai perdoar.",
                    requer = all(flag("ossos_moeda"), noFlag("aina_livre")),
                    sucesso = out("Quina leva o recado e volta com a chave dos grilhões e um recibo assinado. Ainá sai do porão sem olhar para vocês: ela sabe o que foi trocado. Na Gruta das Conchas, a notícia chega antes de vocês.", marca("aina_livre"), marca("recife_rompeu"), conhece("aina"), pista("sino_canto"), pista("canto_vazante"), missao("q2_aina", 1, QuestStatus.CONCLUIDA), marco("aina"), relacao("recife", -3), relacao("consorcio", 1), xp(30)),
                    palavras = listOf("trocar", "ossos", "ainá", "liberdade", "acordo")),
                ir("sair", "Sair do navio e voltar à vila", "b2_amanhecer", palavras = listOf("sair", "voltar", "vila", "fugir")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b2_arquivo", 2, "O Arquivo de Sal", "templo", "cena_b2_arquivo",
            """
            O Arquivo de Sal fica no porão do Templo das Marés: prateleiras de pedra cheias de crônicas, mapas de correntes e livros de nascimento. O ar é seco e cheira a papel velho.
            """.trimIndent(),
            revisit = "Vocês voltam ao Arquivo de Sal. A poeira ainda guarda as marcas dos dedos de vocês.",
            variants = listOf(
                anselmoVivo to "Frei Anselmo levanta os olhos de um livro. \"De novo vocês. O mar foi embora e as visitas voltaram.\"",
                nao(anselmoVivo) to "A cadeira de Frei Anselmo está vazia. O velho monge morreu no inverno. Ninguém arrumou a mesa dele.",
            ),
            aiBrief = "Arquivo de Sal, no porão do Templo das Marés. O livro de contas dos fundadores, na prateleira mais alta, mostra que a Casa Sal Branco (que deu origem ao Consórcio) pagou aos fundadores \"pelo serviço das lanternas\" e depois comprou deles as salinas.",
            npcs = listOf("anselmo"),
            onEnter = listOf(revela("templo")),
            choices = listOf(
                opcao("procurar", "Procurar os registros de dinheiro dos fundadores", INVESTIGAR, "Teste de Investigação.",
                    requer = nao(item("livro_contas")),
                    teste = teste(Skill.INVESTIGACAO, 12, vantagemSe = any(clue("livro_fundadores"), origem("erudito")), porque = "Frei Anselmo disse onde está / Você conhece arquivos"),
                    sucesso = out("""
                        Na prateleira mais alta, atrás das crônicas de pesca, há um livro de capa de couro rachada: as contas dos fundadores.

                        Na terceira página: "Recebidas da Casa Sal Branco três mil moedas, pelo serviço das lanternas." Um ano depois: "Vendidas à Casa Sal Branco as salinas, que eram do Recife."
                        """, ganha("livro_contas"), pista("livro_fundadores"), pista("pagamento"), xp(30)),
                    falha = out("Vocês passam horas entre crônicas de pesca e listas de batizados. O livro certo deve estar aqui, em algum lugar."),
                    umaVez = false, palavras = listOf("procurar", "livro", "contas", "registros", "fundadores")),
                opcao("copias", "Copiar as provas e decidir quem leva a Porto Aurífero", DECIDIR, "Tomé quer ir. O cavaleiro de Joca também pode.",
                    requer = all(any(item("livro_contas"), item("carta_sal")), noFlag("copias_enviadas")), mostrarBloqueada = true,
                    sucesso = out("Vocês copiam as páginas à luz de velas. Tomé aparece na porta com a mochila nas costas, antes mesmo de chamarem.", xp(10), next = "b2_carta_regia"),
                    palavras = listOf("copiar", "cópias", "mandar", "porto aurífero", "cavaleiro")),
                ir("ir_carta_regia", "Estudar a estrada e a carta régia", "b2_carta_regia", dica = "Demora uma vigília. Dá para atrasar a assinatura, não só provar depois.", palavras = listOf("estrada", "carta régia", "tomé", "porto aurífero")),
                ir("voltar", "Voltar à praça", "b2_amanhecer", palavras = listOf("voltar", "praça")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b2_conselho", 2, "O conselho da vila", "vila", "cena_b2_conselho",
            """
            O conselho de Brisaleira se reúne no largo do templo: pescadores, salgadeiras, o padeiro e meia dúzia de velhos que se lembram de tudo. Ninguém sabe o que fazer sem o mar.
            """.trimIndent(),
            revisit = "Vocês voltam ao largo do templo. O conselho continua discutindo.",
            variants = listOf(
                jocaAlcaide to "Joca Ferrugem, o alcaide, preside a reunião sem tirar o avental. Benedita Coralina está sentada na primeira fila, calada.",
                nao(jocaAlcaide) to "Benedita Coralina, a alcaide, preside a reunião de pé, com o xale verde apertado nos ombros.",
                flag("antes_rosa_aliada") to "Rosa Vidal, agora chefe da guarda da vila, encosta na parede com os braços cruzados.",
            ),
            aiBrief = "Reunião do conselho da vila no largo do templo. O grupo pode convencer os moradores a sair do caminho da onda antes da maré grande e contar o que descobriu sobre os fundadores e as salinas.",
            npcs = listOf("benedita", "joca", "rosa"),
            choices = listOf(
                opcao("avisar", "Convencer a vila a subir as falésias antes da maré grande", CONVERSAR, "Teste de Persuasão.",
                    requer = all(noFlag("evacuacao"), noFlag("evacuacao_parcial")),
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = any(flag("antes_rosa_aliada"), rel("vila", 2)), porque = "Rosa e a guarda apoiam vocês / A vila confia em vocês"),
                    sucesso = out("A discussão dura uma hora. No fim, a velha pescadora mais teimosa da vila se levanta: \"Se eles dizem que o mar volta, o mar volta.\" Até a noite, todos vão subir com o que puderem carregar.", marca("evacuacao"), missao("q2_vila", 1), relacao("vila", 1), xp(30)),
                    falha = out("Metade da vila concorda. A outra metade diz que nunca saiu de casa por causa do mar e não vai começar agora.", marca("evacuacao_parcial"), missao("q2_vila", 1)),
                    palavras = listOf("convencer", "avisar", "subir", "sair", "fugir", "evacuar")),
                opcao("verdade", "Contar à vila o que os fundadores fizeram com as salinas", CONVERSAR, "A verdade dói, mas protege.",
                    requer = all(any(item("livro_contas"), item("carta_sal")), noFlag("vila_sabe"), any(noFlag("grupo_comprado"), flag("nome_limpo"))), mostrarBloqueada = true,
                    sucesso = out("Vocês leem as provas em voz alta. O largo fica em silêncio. Depois, um pescador velho tira o chapéu: \"Meu avô dizia que a vila tinha uma dívida com o mar. Eu achava que era jeito de falar.\"", marca("vila_sabe"), relacao("recife", 1), xp(30)),
                    palavras = listOf("verdade", "contar", "salinas", "fundadores", "provas")),
                ir("ir_divida", "Investigar a dívida e o sal da vila", "b2_divida_sal", dica = "Demora uma vigília. Quem deve e quem lucra com o Consórcio.", palavras = listOf("dívida", "sal", "salgadeiras", "consórcio")),
                ir("voltar", "Voltar à praça", "b2_amanhecer", palavras = listOf("voltar", "praça")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b2_recife", 2, "O canto que chama o mar", "gruta_conchas", "cena_b2_recife",
            """
            Na Gruta das Conchas, os Filhos do Recife acenderam tochas em volta de uma poça funda, a última água do mar que sobrou na gruta. Saluá está ajoelhada na beira da poça.
            """.trimIndent(),
            revisit = "Vocês voltam à Gruta das Conchas. As tochas continuam acesas em volta da poça.",
            instead = listOf(all(flag("antes_recife_inimigo"), noFlag("tregua_taren"), noFlag("aina_livre")) to "A Gruta das Conchas está vazia e escura. Não há ninguém para ensinar canto nenhum."),
            variants = listOf(
                all(flag("aina_livre"), noFlag("aina_em_casa")) to "Quando Ainá entra na gruta, Saluá se levanta mais depressa do que uma velha deveria conseguir.",
                flag("tregua_taren") to "Taren trouxe de volta algumas famílias do Recife. Elas olham para vocês de longe.",
            ),
            aiBrief = "Gruta das Conchas, com tochas em volta da última poça de mar. Saluá pode ensinar o Canto do Retorno, o único que traz o mar de volta devagar, a quem o Recife confia. Ainá, se foi libertada, pode voltar para casa aqui.",
            npcs = listOf("salua", "taren", "aina"),
            onEnter = listOf(revela("gruta_conchas")),
            choices = listOf(
                opcaoCompra("comprar_pocao_cura", "Comprar poção de cura (25 moedas)", "Saluá vende. O grupo pode carregar até 3.", "Saluá entrega poção de cura e guarda as moedas sem cerimônia.", "pocao_cura", 25, 3, requer = any(noFlag("antes_recife_inimigo"), flag("tregua_taren"), flag("aina_livre")), palavras = listOf("comprar", "cura", "loja")),
                opcaoCompra("comprar_kit_curandeiro", "Comprar kit de curandeiro (10 moedas)", "Saluá vende. O grupo pode carregar até 2.", "Saluá entrega kit de curandeiro e guarda as moedas sem cerimônia.", "kit_curandeiro", 10, 2, requer = any(noFlag("antes_recife_inimigo"), flag("tregua_taren"), flag("aina_livre")), palavras = listOf("comprar", "curandeiro", "loja")),
                opcao("levar_aina", "Devolver Ainá à família", CONVERSAR, "Ela está livre. Que volte para casa.",
                    requer = all(flag("aina_livre"), noFlag("aina_em_casa")),
                    sucesso = out("Saluá abraça a neta sem dizer nada. Taren se vira para a parede para ninguém ver o rosto dele. Depois, ele bate o arpão no chão três vezes, diante de vocês: no Recife, é o jeito de dizer \"irmão\".", marca("aina_em_casa"), relacao("recife", 1), xp(30)),
                    palavras = listOf("devolver", "ainá", "família", "casa", "neta")),
                opcao("aprender", "Pedir a Saluá que ensine o Canto do Retorno", DECIDIR, "Teste de Intuição para guardar as notas.",
                    requer = all(noFlag("canto_retorno"), any(recifeAmigo, flag("aina_livre"), flag("tregua_taren"))), mostrarBloqueada = true,
                    teste = testeAtributo(Attr.INU, 12, vantagemSe = flag("aina_livre"), porque = "Ainá canta com vocês"),
                    sucesso = out("Saluá canta as notas uma por uma, e a gruta repete. São sete notas que sobem devagar, como quem chama alguém de muito longe. Quando vocês as cantam de volta, a água da poça se mexe sozinha.", marca("canto_retorno"), xp(30)),
                    falha = out("As notas escorregam da memória como peixe da mão. Saluá não desiste: \"De novo.\""),
                    umaVez = false, palavras = listOf("aprender", "canto", "retorno", "notas", "ensinar")),
                opcao("coro", "Pedir aos Filhos do Recife que cantem junto na maré grande", CONVERSAR, "Com o Recife cantando, o Retorno fica mais forte.",
                    requer = all(rel("recife", 2), noFlag("recife_canta")), mostrarBloqueada = true,
                    sucesso = out("Saluá olha para o povo dela. Ninguém diz nada, mas um por um eles pegam as tochas. \"Na maré grande, estaremos na praia sul. Cantem, e nós respondemos.\"", marca("recife_canta"), xp(20)),
                    palavras = listOf("coro", "cantar", "juntos", "ajuda", "recife")),
                ir("voltar", "Voltar à vila", "b2_amanhecer", palavras = listOf("voltar", "vila")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
    )
}
