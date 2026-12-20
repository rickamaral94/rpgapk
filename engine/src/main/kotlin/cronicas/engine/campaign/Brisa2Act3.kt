package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*
import cronicas.engine.campaign.Brisa2World.cantoraLivre
import cronicas.engine.campaign.Brisa2World.pedraNoFarol
import cronicas.engine.campaign.Brisa2World.recifeAmigo

object Brisa2Act3 {
    /** Missões que terminam com cada final: com o mar de volta devagar, a do mar já foi concluída no sino. */
    private fun fim(id: String, titulo: String, local: String, narracao: String, brief: String, vararg extra: Effect) = Scene(
        id, 3, titulo, local, Brisa2World.endings.first { it.id == id }.image, narracao.trimIndent(), aiBrief = brief,
        onEnter = listOf(marco("final"), xp(150)) + extra,
        choices = emptyList(), ending = true,
    )

    val scenes = listOf(
        Scene(
            "b3_vespera", 3, "A noite da maré grande", "vila", "cena_b3_vespera",
            """
            Vocês dormiram algumas horas, até o fim da tarde. O sol se põe vermelho. Pela primeira vez em três noites, o sino não espera a meia-noite: começa a tocar assim que escurece e não para mais.

            Lá longe, depois do recife, o mar virou uma parede escura que cresce devagar. Os velhos da vila olham para ela em silêncio. Ninguém precisa explicar o que é.
            """.trimIndent(),
            variants = listOf(
                flag("evacuacao") to "Pela estrada das falésias sobe uma fila de lanternas: os moradores, com trouxas, panelas e crianças no colo.",
                flag("evacuacao_parcial") to "Metade das casas apagou as luzes e subiu as falésias. Na outra metade, as janelas continuam acesas.",
                all(noFlag("evacuacao"), noFlag("evacuacao_parcial")) to "Nas casas, as lamparinas continuam acesas. Ninguém avisou a vila.",
                flag("aina_livre") to "Ainá caminha ao lado de vocês com as mãos fechadas, repetindo as notas do Retorno sem voz.",
                flag("recife_canta") to "Na praia sul, as tochas do Recife se acendem uma a uma.",
                flag("tome_estrada") to "Tomé não está na vila: está na estrada da costa, com as cópias no peito. Ninguém conhece o farol como ele, e isso faz falta esta noite.",
                flag("oficial_chega") to "Ao entardecer, um cavalo cansado chegou pela estrada: Tomé voltou, e trouxe um oficial dos magistrados de Porto Aurífero, de casaco cinzento e pasta de couro.",
            ),
            aiBrief = "Início do Ato III, ao anoitecer da maré grande. O sino toca sem parar e o mar é uma parede escura que cresce além do recife. Daqui o grupo vai ao rochedo do sino, onde Otília espera.",
            onEnter = listOf(marco("ato2"), missao("q2_mar", 2), vazante(), descanso(true)),
            choices = listOf(
                ir("ir_sino", "Atravessar a lama até o rochedo do sino", "b3_sino", dica = "O canto precisa ser desfeito onde foi cantado.", palavras = listOf("sino", "rochedo", "ir", "lama")),
                opcao("alarme", "Tocar o sino do templo e mandar todo mundo subir", CONVERSAR, "Teste de Intimidação. Última chance de tirar a vila do caminho.",
                    requer = noFlag("evacuacao"),
                    teste = teste(Skill.INTIMIDACAO, 14, vantagemSe = flag("evacuacao_parcial"), porque = "Metade da vila já está lá em cima chamando os outros"),
                    sucesso = out("O sino do templo toca por cima do Sino Afogado. Portas se abrem, gente sai de camisola, e a fila de lanternas sobe as falésias.", marca("evacuacao"), relacao("vila", 1), xp(20)),
                    falha = out("Alguns moradores saem. Outros fecham as janelas e rezam.", marca("evacuacao_parcial")),
                    palavras = listOf("alarme", "sino", "templo", "avisar", "subir")),
            ),
        ),
        Scene(
            "b3_sino", 3, "A Superintendente no rochedo", "sino", "cena_b3_sino",
            """
            O rochedo do sino está cercado de lanternas. A corrente de bronze treme como uma corda de violão. Atrás do rochedo, um bote rápido do Consórcio espera, com dois remadores.

            Otília Brandão está de pé ao lado do sino, de casaca abotoada, com o livro de contas debaixo do braço. Seis guardas formam uma linha na frente dela.

            "Eu sabia que vinham. Heróis sempre vêm." Ela olha para a parede escura do mar. "Daqui a pouco, a maré grande. A água leva o casco, o arquivo e as perguntas. Eu já terei ido embora."
            """.trimIndent(),
            variants = listOf(
                item("carta_sal") to "Ela estende a mão enluvada. \"Antes, a Carta do Sal. Pago bem por ela.\"",
                nao(item("carta_sal")) to "Aos pés dela, aberto, está o cofre de chumbo da Estrela. Os mergulhadores o tiraram da cabine ao entardecer. Ela segura a Carta do Sal numa mão e uma pequena lanterna de vidro na outra.",
                flag("quina_virou") to "Lázaro Quina está no bote, com a pena atrás da orelha. Quando vê vocês, ergue a sobrancelha de leve.",
                flag("prova_mergulhadores") to "Metade dos guardas evita olhar para vocês. A história dos mergulhadores sem corda de segurança já correu o convés inteiro.",
                flag("guarda_dobrada") to "Há lanternas demais no rochedo: a guarda de Otília dobrou.",
                flag("oficial_chega") to "Atrás de vocês, o oficial dos magistrados espera com a pasta de couro fechada. Otília olha para ele e, pela primeira vez, perde o fio da conta.",
            ),
            aiBrief = "Rochedo do Sino Afogado, na noite da maré grande. Otília Brandão quer que a onda venha (para enterrar o casco da Estrela, o arquivo e as testemunhas) e quer queimar a Carta do Sal. Seis guardas a protegem. O grupo pode lutar, desmascará-la (se mandou cópias, contou à vila ou ganhou Quina) ou vender a Carta.",
            npcs = listOf("otilia", "quina"),
            onEnter = listOf(se(nao(item("carta_sal")), marca("otilia_tem_carta"))),
            choices = listOf(
                opcao("desmascarar", "Avisar Otília de que a verdade já saiu de Brisaleira", CONVERSAR, "Teste de Intimidação. Funciona se vocês espalharam as provas.",
                    requer = any(flag("copias_enviadas"), flag("vila_sabe"), flag("quina_virou"), flag("prova_mergulhadores"), flag("oficial_chega")), mostrarBloqueada = true,
                    teste = teste(Skill.INTIMIDACAO, 15, vantagemSe = any(flag("quina_virou"), flag("oficial_chega"), flag("prova_mergulhadores")), porque = "Quina confirma cada palavra / O oficial dos magistrados está ouvindo / Os guardas sabem dos mergulhadores"),
                    sucesso = out("Otília fecha o livro de contas devagar. \"Uma conta que não fecha se abandona.\" Ela desce para o bote, e os guardas vão atrás dela.", se(flag("otilia_tem_carta"), ganha("carta_sal"), pista("carta_sal")), marca("otilia_recuou"), relacao("consorcio", -1), xp(60), next = "b3_canto",
                        conforme = listOf(
                            flag("copias_enviadas") to "Vocês contam que um cavaleiro já levou as cópias aos magistrados de Porto Aurífero.",
                            flag("vila_sabe") to "Vocês contam que a vila inteira já sabe o que os fundadores fizeram com as salinas.",
                            flag("quina_virou") to "Do bote, Quina diz, educado: \"Eles têm razão, senhora. Eu mesmo escrevi a carta para a diretoria.\"",
                            flag("otilia_tem_carta") to "No chão do rochedo ficou o cofre de chumbo, com a Carta do Sal dentro.",
                            flag("prova_mergulhadores") to "Vocês leem a ordem de mergulho em voz alta. Três guardas baixam as lanças sem esperar ordem de ninguém.",
                            flag("oficial_chega") to "O oficial abre a pasta: \"A carta régia não será assinada até isto ser apurado.\"",
                        )),
                    falha = out("\"Blefe\", diz Otília, sem levantar a voz. \"Guardas.\"", combate = "e2_final_otilia"),
                    palavras = listOf("avisar", "verdade", "cópias", "desmascarar", "ameaçar")),
                opcao("vender", "Vender a Carta do Sal a Otília", DECIDIR, "Dinheiro para a vila; o Consórcio fica com as salinas. Ela deixa vocês cantarem.",
                    requer = item("carta_sal"), mostrarBloqueada = true,
                    sucesso = out("Otília examina o lacre do rei com uma lupa, guarda a Carta no bolso de dentro da casaca e põe um saco pesado de moedas nas mãos de vocês. \"Façam o que quiserem com o sino. Agora, para mim, tanto faz.\" Ela desce para o bote.", perde("carta_sal"), marca("vendeu_carta"), ouro(200), relacao("consorcio", 2), next = "b3_canto"),
                    palavras = listOf("vender", "carta", "dinheiro", "acordo")),
                opcao("lutar", "Enfrentar Otília e os guardas", LUTAR, "Combate final.",
                    combate = "e2_final_otilia", sucesso = out("Vocês sobem o rochedo, e o sino grita."), umaVez = false,
                    palavras = listOf("lutar", "enfrentar", "atacar", "otília")),
            ),
        ),
        Scene(
            "b3_canto", 3, "O Canto do Retorno", "sino", "cena_b3_canto",
            """
            O rochedo é de vocês. A parede escura do mar já passou do recife e avança pela lama, mais alta do que o farol. O vento cheira a sal e a trovão.

            O sino toca sozinho, cada vez mais rápido. Agora é cantar o Retorno, no lugar onde a Vazante foi cantada, ou não sobra nada.
            """.trimIndent(),
            variants = listOf(
                flag("aina_livre") to "Ainá encosta a testa no bronze e respira fundo.",
                all(noFlag("aina_livre"), flag("canto_retorno")) to "Vocês repassam as sete notas que Saluá ensinou. A voz está seca, mas está lá.",
                nao(cantoraLivre) to "Ninguém aqui sabe o Canto do Retorno. Resta a força dos braços.",
            ),
            aiBrief = "Clímax no rochedo do sino: a Grande Onda avança pela baía. Se alguém sabe o Canto do Retorno (Ainá livre ou o grupo aprendeu com Saluá), pode cantá-lo no sino. Sem canto, só resta arrancar a corrente e enfrentar a onda.",
            choices = listOf(
                opcao("cantar", "Cantar o Retorno dentro do sino", DECIDIR, "Teste de Intuição. Mais vozes ajudam.",
                    requer = cantoraLivre, mostrarBloqueada = true,
                    teste = testeAtributo(Attr.INU, 13, vantagemSe = any(flag("recife_canta"), pedraNoFarol, flag("ossos_devolvidos"), all(flag("aina_livre"), flag("canto_retorno"))),
                        porque = "Vocês não cantam sozinhos"),
                    sucesso = out("""
                        A primeira nota entra no bronze e o sino para de tocar. Na segunda, a parede de água hesita. Na sétima, ela se deita, como um bicho cansado, e o mar vem pela lama devagar, uma onda mansa depois da outra, até encostar nas docas.
                        """, marco("mar_de_volta"), missao("q2_mar", 2, QuestStatus.CONCLUIDA), xp(80), next = "b3_contrato",
                        conforme = listOf(
                            flag("aina_livre") to "Ainá canta primeiro, e a voz dela não treme.",
                            flag("recife_canta") to "Da praia sul, as vozes do Recife respondem a cada nota.",
                            pedraNoFarol to "Lá no penedo, a Pedra-Aurora acende sozinha, e a luz dela corre pela água que volta.",
                            flag("ossos_devolvidos") to "Da praia sul vem o coro inteiro do Recife, cantando por quem voltou para casa.",
                            all(noFlag("aina_livre"), flag("ossos_devolvidos")) to "De dentro do bronze, fraca e firme, a voz de Ainá responde à primeira nota.",
                        )),
                    falha = out("A voz falha na quinta nota. O sino solta um grito de bronze e se parte ao meio. O mar não espera mais.", marca("onda_menor"), next = "b3_onda"),
                    palavras = listOf("cantar", "retorno", "canto", "sino", "notas")),
                opcao("soltar_devagar", "Soltar a corrente aos poucos, na ordem dos contrapesos", ARRISCAR, "Teste de Atletismo. O mar volta em duas marés, sem canto e sem onda — mas cobre o casco da Estrela.",
                    requer = flag("corrente_lenta"), mostrarBloqueada = true,
                    teste = teste(Skill.ATLETISMO, 12),
                    sucesso = out("Contrapeso por contrapeso, o sino perde a voz. A parede de água se deita devagar e o mar entra na baía em duas marés mansas, cobrindo o casco da Estrela sem pressa e sem perdão.", marco("mar_de_volta"), missao("q2_mar", 2, QuestStatus.CONCLUIDA), se(nao(item("carta_sal")), marca("carta_perdida_mar")), xp(60), next = "b3_contrato",
                        conforme = listOf(nao(item("carta_sal")) to "A Carta do Sal, se ainda estava no casco, desceu com ele. A vila está salva; a prova, não.")),
                    falha = out("Um contrapeso escapa da mão de vocês e a corrente chicoteia. O sino grita uma última vez, e o mar não espera mais.", marca("onda_menor"), next = "b3_onda"),
                    palavras = listOf("soltar", "devagar", "contrapesos", "corrente", "engenharia")),
                opcao("corrente", "Arrancar a corrente de bronze do sino", ARRISCAR, "Teste de Atletismo. O sino se cala, mas o mar já vem.",
                    teste = teste(Skill.ATLETISMO, 15, vantagemSe = flag("corrente_lenta"), porque = "Vocês sabem onde a corrente é fraca"),
                    sucesso = out("A corrente se solta com um estalo que ecoa pela baía. O sino se cala de repente. Por um instante, tudo para. Depois, a água começa a correr.", marca("onda_menor"), next = "b3_onda"),
                    falha = out("A corrente não cede. O sino toca mais alto, e a parede de água chega ao recife.", next = "b3_onda"),
                    palavras = listOf("corrente", "arrancar", "quebrar", "puxar")),
            ),
        ),
        Scene(
            "b3_onda", 3, "A Grande Onda", "sino", "cena_b3_onda",
            """
            O mar volta de uma vez. A água passa por cima do recife com um rugido, engole o casco da Estrela e corre pela lama na direção da vila.
            """.trimIndent(),
            variants = listOf(
                flag("onda_menor") to "Sem o sino, a onda chega menor do que diziam os velhos. Ainda assim, é mais alta do que uma casa.",
                flag("evacuacao") to "Lá em cima, nas falésias, as lanternas dos moradores não se mexem. Todo mundo está longe da água.",
                nao(flag("evacuacao")) to "Na vila, algumas janelas continuam acesas.",
            ),
            aiBrief = "A Grande Onda atinge a baía. O grupo está no rochedo do sino e precisa sobreviver; a vila sofre mais ou menos conforme a retirada foi feita.",
            choices = listOf(
                opcao("segurar", "Agarrar-se à armação do sino e esperar a água passar", ARRISCAR, "Teste de Atletismo.",
                    teste = teste(Skill.ATLETISMO, 12),
                    sucesso = out("A água passa por cima de vocês, fria e pesada, mas a armação de madeira aguenta. Quando ela baixa, vocês ainda estão lá.", next = "fim2_onda"),
                    falha = out("A água arranca vocês do rochedo e os arrasta pela baía. Vocês acordam na lama da praia, machucados, mas vivos.", dano("2d6", Alvo.TODOS), next = "fim2_onda"),
                    palavras = listOf("segurar", "agarrar", "sino", "esperar")),
            ),
        ),
        Scene(
            "b3_contrato", 3, "O amanhecer", "vila", "cena_b3_contrato",
            """
            Amanhece. O mar está de volta onde sempre esteve. Os barcos de Brisaleira flutuam nas docas, balançando como se nada tivesse acontecido. Na praia, as crianças correm atrás das ondas.

            Falta decidir o que fazer com o passado.
            """.trimIndent(),
            variants = listOf(
                item("carta_sal") to "A Carta do Sal está nas mãos de vocês. Com ela, as salinas voltam ao Recife e o Consórcio perde o sal da costa. Sem ela, nada muda.",
                flag("vendeu_carta") to "Lá longe, a Garça Branca solta as velas e vai embora, levando a Carta do Sal no bolso de Otília.",
                flag("otilia_presa") to "Otília Brandão está amarrada no cais, com a casaca molhada. Não diz uma palavra.",
            ),
            aiBrief = "Amanhecer depois da maré grande, com o mar de volta. O grupo decide o destino da Carta do Sal: levá-la aos magistrados de Porto Aurífero, entregá-la ao Recife para que o próprio Recife a leve, devolvê-la ao fundo do mar com a Estrela ou vendê-la ao Consórcio.",
            npcs = listOf("tome", "salua"),
            choices = listOf(
                opcao("porto", "Levar a Carta do Sal aos magistrados de Porto Aurífero", DECIDIR, "As salinas voltam ao Recife. O crime dos fundadores vira assunto público.",
                    requer = item("carta_sal"), mostrarBloqueada = true,
                    sucesso = out("Vocês partem para Porto Aurífero com a Carta embrulhada em pano encerado, dentro do cofre de chumbo.", next = "fim2_carta"),
                    palavras = listOf("porto aurífero", "magistrados", "levar", "justiça")),
                opcao("recife", "Entregar a Carta aos Filhos do Recife", DECIDIR, "A Carta é deles. Que decidam.",
                    requer = all(item("carta_sal"), any(recifeAmigo, flag("aina_livre"), flag("tregua_taren"))), mostrarBloqueada = true,
                    sucesso = out("Saluá recebe a Carta com as duas mãos. \"Cento e vinte anos.\" Ela não chora. \"Nós mesmos vamos levá-la. Quero ver a cara deles.\"", relacao("recife", 2), next = "fim2_carta"),
                    palavras = listOf("recife", "entregar", "saluá", "devolver")),
                opcao("fundo", "Devolver a Carta ao fundo do mar, com a Estrela", DECIDIR, "O passado fica onde estava. A vila não paga, o Consórcio não cai.",
                    requer = item("carta_sal"),
                    sucesso = out("Vocês remam até onde a Estrela afundou de novo e soltam o cofre de chumbo na água escura. Ele desce devagar, brilhando um pouco, até sumir.", perde("carta_sal"), next = "fim2_mare_mansa"),
                    palavras = listOf("fundo", "mar", "devolver", "esquecer", "estrela")),
                opcao("vender_depois", "Vender a Carta ao Consórcio", DECIDIR, "Um mensageiro do Consórcio espera na praça com um baú de moedas.",
                    requer = item("carta_sal"),
                    sucesso = out("O mensageiro do Consórcio confere o lacre do rei e entrega o baú sem pechinchar.", perde("carta_sal"), marca("vendeu_carta"), ouro(250), relacao("consorcio", 2), next = "fim2_silencio"),
                    palavras = listOf("vender", "consórcio", "dinheiro", "baú")),
                opcao("ver_partir", "Ver a Garça Branca partir", DECIDIR, "A Carta já foi vendida.",
                    requer = flag("vendeu_carta"),
                    sucesso = out("Vocês ficam na praia até a Garça Branca virar um ponto branco no horizonte.", next = "fim2_silencio"),
                    palavras = listOf("ver", "partir", "garça", "navio")),
                opcao("voltar_vila", "Voltar para a vila e ajudar a pôr os barcos no mar", DECIDIR, "Sem a Carta, o passado continua no fundo.",
                    requer = all(nao(item("carta_sal")), noFlag("vendeu_carta")),
                    sucesso = out("Vocês descem às docas e empurram o primeiro barco para a água.", next = "fim2_mare_mansa"),
                    palavras = listOf("voltar", "vila", "barcos", "ajudar")),
            ),
        ),
        fim("fim2_carta", "A Carta do Sal", "vila", "As salinas voltam ao povo do Recife.", "Final: a Carta do Sal chegou aos magistrados; o Consórcio perde o sal da costa e Brisaleira assume a dívida com o Recife.", missao("q2_estrela", 2, QuestStatus.CONCLUIDA)),
        fim("fim2_mare_mansa", "A Maré Mansa", "vila", "O mar volta devagar, e o passado continua no fundo.", "Final: o mar voltou sem a Grande Onda; a Carta não chegou a Porto Aurífero e o Consórcio vai embora sem castigo.", se(visited("b2_estrela"), missao("q2_estrela", 2, QuestStatus.CONCLUIDA))),
        fim("fim2_silencio", "O Preço do Silêncio", "vila", "A Carta do Sal vai para o cofre do Consórcio.", "Final: a Carta foi vendida ao Consórcio; a vila ficou rica e o Recife, sem as salinas.", missao("q2_estrela", 2, QuestStatus.CONCLUIDA)),
        fim("fim2_onda", "A Grande Onda", "vila", "O mar volta de uma vez sobre Brisaleira.", "Final: a Grande Onda atingiu a vila; a retirada decide quantos se salvaram.", missao("q2_mar", 2, QuestStatus.FALHOU)),
        fim("fim2_queimada", "A Carta Queimada", "sino", "Otília vence, e a Carta vira cinza.", "Final: Otília derrotou o grupo e queimou a Carta do Sal; o Consórcio fica com o sal da costa.", missao("q2_mar", 2, QuestStatus.FALHOU), se(visited("b2_estrela"), missao("q2_estrela", 2, QuestStatus.FALHOU))),
    )
}
