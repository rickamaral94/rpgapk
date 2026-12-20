package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

/**
 * Investigações da Brisaleira II (2.3.0): cinco perguntas ligadas ao problema
 * central, cada uma com bifurcação e consequência persistente. Entrar numa
 * investigação demora uma vigília do relógio das duas noites.
 */
object Brisa2Investigacoes {
    val scenes = listOf(
        Scene(
            "b1_mergulhadores", 1, "Os dois que não voltaram", "vila", "cena_b1_taverna",
            """
            Joca vira o livro de contas da taverna para vocês. Dois nomes estão riscados com um traço só: os mergulhadores que o Consórcio perdeu no casco da Estrela.

            "A conta deles foi paga pelo navio. Os corpos, ninguém viu. A chefe mandou dizer que o mar ficou com eles, mas o mar não estava lá."
            """.trimIndent(),
            revisit = "Os dois nomes riscados continuam no livro de contas de Joca.",
            aiBrief = "Investigação na taverna: dois mergulhadores do Consórcio morreram no casco da Estrela. Examinar a conta e os relatos pode provar negligência de Otília, provar que os mortos atacaram, ou usar o nome de um morto como disfarce.",
            npcs = listOf("joca"),
            onEnter = listOf(vazante()),
            choices = listOf(
                opcao("examinar_conta", "Examinar a conta e os turnos dos mergulhadores", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 12, vantagemSe = origem("erudito"), porque = "Você lê livro de contas como quem lê mapa"),
                    sucesso = out("Os dois entraram no casco sem corda de segurança e com a bomba de ar pela metade. A ordem de mergulho tem a assinatura de Otília e uma anotação: \"não atrasar por equipamento\".", pista("mergulhadores_sem_seguranca"), marca("prova_mergulhadores"), xp(25), next = "b1_taverna"),
                    falha = out("Os riscos no balcão não contam a história inteira. Joca fecha o livro: \"Alguém do navio passou aqui e conferiu cada página.\"", marca("conta_apagada"), next = "b1_taverna"),
                    palavras = listOf("conta", "examinar", "turnos", "livro", "negligência")),
                opcao("ouvir_mortos", "Perguntar o que os mortos da Estrela fizeram", CONVERSAR, "Teste de História.",
                    teste = teste(Skill.HISTORIA, 13),
                    sucesso = out("Um pescador velho conta que ouviu gritos vindos do casco e viu mãos de lama segurando as cordas dos mergulhadores. A história corre pela taverna antes de vocês saírem: agora a vila tem medo do casco, e vender a Carta parece, para muita gente, o jeito de fazer os mortos dormirem.", pista("mortos_atacaram"), marca("medo_do_casco"), relacao("vila", -1), xp(25), next = "b1_taverna"),
                    falha = out("Ninguém quer falar dos mortos com a baía seca lá fora. As canecas descem e o assunto morre.", next = "b1_taverna"),
                    palavras = listOf("mortos", "atacaram", "gritos", "casco", "afogados")),
                opcao("assumir_nome", "Guardar o nome de um dos mortos para usar como disfarce", DECIDIR, "O Consórcio está contratando substitutos nas docas.",
                    sucesso = out("Joca aponta o nome riscado e baixa a voz: \"Ele tinha uma irmã em Porto Aurífero e devia três canecas. Se usarem o nome dele, usem com respeito.\" Vocês sabem agora quem estariam substituindo.", pista("nome_mergulhador"), marca("nome_morto"), marca("vaga_mergulhador"), xp(15), next = "b1_taverna"),
                    palavras = listOf("nome", "disfarce", "substituto", "vaga", "morto")),
                ir("voltar", "Voltar à taverna", "b1_taverna", palavras = listOf("voltar", "taverna")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b2_sino_engenharia", 2, "A engenharia do sino", "sino", "cena_b1_sino",
            """
            De dia, o rochedo parece menor. A corrente de bronze sai da boca do sino, desce por roldanas novas e some na lama em direção à Garça Branca. A armação de madeira preta tem parafusos brilhantes e marcas de giz.

            Um engenheiro do Consórcio mede a tensão da corrente com um instrumento de latão e finge não ver vocês.
            """.trimIndent(),
            revisit = "A corrente de bronze continua tensa sobre a lama, zumbindo baixinho.",
            aiBrief = "Investigação da engenharia do sino: seguir a corrente e falar com o engenheiro pode ensinar a soltar a corrente aos poucos, criando uma terceira via no clímax. Sabotar cedo faz o sino gritar e dobra a guarda.",
            onEnter = listOf(vazante()),
            choices = listOf(
                opcao("seguir_corrente", "Seguir a corrente e estudar as roldanas", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 13, vantagemSe = origem("erudito"), porque = "Você entende de máquinas e de alavancas"),
                    sucesso = out("A corrente não precisa ser arrancada: soltando os contrapesos um a um, o sino perde o canto devagar e o mar volta em duas marés, sem onda. Mas a água cobre o casco da Estrela antes de a vila acordar — o que ainda estiver lá dentro fica lá.", pista("engenharia_sino"), marca("corrente_lenta"), xp(30), next = "b2_amanhecer"),
                    falha = out("As roldanas são novas demais e o giz não diz nada. O engenheiro tosse, alto, até vocês irem embora.", next = "b2_amanhecer"),
                    palavras = listOf("corrente", "roldanas", "seguir", "engenharia", "contrapesos")),
                opcao("falar_engenheiro", "Conversar com o engenheiro do Consórcio", CONVERSAR, "Teste de Persuasão.",
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = rel("consorcio", 1), porque = "Vocês já fizeram negócio com o Consórcio"),
                    sucesso = out("O engenheiro olha para o navio antes de responder. \"Eu instalei a armação, não o canto. Se soltarem os contrapesos na ordem certa, o bronze cala devagar. Arrancar é coisa de quem quer morrer afogado.\" Ele desenha a ordem na lama com a ponta da bota.", pista("engenharia_sino"), marca("corrente_lenta"), xp(30), next = "b2_amanhecer"),
                    falha = out("\"Não falo com gente da vila.\" O engenheiro guarda o instrumento e chama um guarda com dois dedos.", marca("engenheiro_alertado"), next = "b2_amanhecer"),
                    palavras = listOf("engenheiro", "conversar", "instalar", "soltar")),
                opcao("sabotar_corrente", "Sabotar a corrente agora", ARRISCAR, "O sino pode gritar.",
                    sucesso = out("Vocês afrouxam um contrapeso e cortam meia dúzia de fios da corrente. O sino solta um grito curto, de bronze ferido, que atravessa a baía. Quando o som morre, lanternas já se movem na Garça Branca: a guarda do rochedo vai dobrar.", marca("sino_gritou"), marca("guarda_dobrada"), relacao("consorcio", -1), xp(20), next = "b2_amanhecer"),
                    palavras = listOf("sabotar", "cortar", "corrente", "quebrar")),
                ir("voltar", "Voltar à vila", "b2_amanhecer", palavras = listOf("voltar", "vila")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b2_ossos", 2, "Os ossos prometidos", "estrela", "cena_b2_cabine",
            """
            Abaixo da cabine, onde o casco guarda a água mais escura, há redes de pesca antiga cheias de ossos humanos, amarradas com nós do Recife. Alguém juntou a tripulação da Estrela e deixou tudo pronto para ser levado.

            Eram os ossos que Otília prometeu a Ainá. Ela nunca teve intenção de entregar.
            """.trimIndent(),
            revisit = "As redes de ossos continuam no escuro do casco, esperando uma decisão.",
            aiBrief = "Investigação no casco da Estrela: os ossos da tripulação, prometidos a Ainá por Otília. Devolver ao Recife fortalece o coro e Ainá; guardar como moeda de troca com Otília destrói a confiança do Recife.",
            onEnter = listOf(vazante()),
            choices = listOf(
                opcao("recolher_ossos", "Recolher os ossos com cuidado", ARRISCAR, "Teste de Sobrevivência.",
                    requer = noFlag("ossos_recolhidos"),
                    teste = teste(Skill.SOBREVIVENCIA, 12, vantagemSe = origem("pescador"), porque = "Você sabe tratar rede e osso sem quebrar nenhum dos dois"),
                    sucesso = out("Vocês sobem as redes uma a uma, sem deixar cair um osso sequer. São pesados de um jeito que não é só peso.", pista("ossos_estrela"), marca("ossos_recolhidos"), xp(30)),
                    falha = out("Uma rede se rompe e os ossos se espalham na lama escura. Vocês recolhem o que conseguem, com as mãos tremendo.", pista("ossos_estrela"), marca("ossos_recolhidos"), dano("1d4")),
                    umaVez = false, palavras = listOf("recolher", "ossos", "redes", "pegar")),
                opcao("devolver_ossos", "Levar os ossos de volta ao Recife", DECIDIR, "O coro canta por quem voltou para casa.",
                    requer = all(flag("ossos_recolhidos"), noFlag("ossos_devolvidos"), noFlag("ossos_moeda")),
                    sucesso = out("Na Gruta das Conchas, Saluá recebe as redes sem dizer nada. Depois canta uma nota só, e todas as famílias respondem. Na maré grande, o Recife cantará junto — sem precisar pedir. E, de onde estiver, Ainá vai ouvir.", marca("ossos_devolvidos"), marca("recife_canta"), relacao("recife", 2), xp(50), next = "b2_recife"),
                    palavras = listOf("devolver", "recife", "ossos", "casa", "saluá")),
                opcao("guardar_moeda", "Guardar os ossos como moeda de troca", DECIDIR, "Otília pode pagar por eles. O Recife nunca vai perdoar.",
                    requer = all(flag("ossos_recolhidos"), noFlag("ossos_devolvidos"), noFlag("ossos_moeda")),
                    sucesso = out("Vocês escondem as redes num barco tombado, longe dos olhos da gruta. Quina, que farejou o negócio, já deixou um adiantamento de 10 moedas. É uma moeda forte. Também é uma moeda suja, e todo mundo na mesa sabe disso.", marca("ossos_moeda"), ouro(10), relacao("consorcio", 1), xp(20), next = "b2_amanhecer"),
                    palavras = listOf("guardar", "moeda", "troca", "otília", "esconder")),
                ir("voltar", "Sair do casco e voltar à vila", "b2_amanhecer", palavras = listOf("voltar", "sair", "vila")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b2_carta_regia", 2, "A carta régia e a estrada", "templo", "cena_b2_arquivo",
            """
            No arquivo, entre mapas de correntes, está o caminho da estrada da costa até Porto Aurífero, com as paradas de cavalo marcadas a tinta.

            Tomé aparece na porta com a mochila nas costas. "Eu conheço a estrada. E sei montar. Deixem eu levar as cópias. Eu não sou mais criança."
            """.trimIndent(),
            revisit = "O mapa da estrada da costa continua aberto sobre a mesa do arquivo.",
            aiBrief = "Investigação da carta régia: mandar Tomé com as cópias tira ele da vila na noite da onda e pode trazê-lo de volta com um oficial se a prova for forte; mandar só o cavaleiro é seguro e lento.",
            npcs = listOf("tome"),
            onEnter = listOf(vazante()),
            choices = listOf(
                opcao("mandar_tome", "Mandar Tomé com as cópias pela estrada", DECIDIR, "Ele fica seguro longe da onda — e a vila perde quem conhece o farol.",
                    requer = all(any(item("livro_contas"), item("carta_sal")), noFlag("copias_enviadas"), noFlag("tome_estrada")),
                    sucesso = out("Tomé guarda as cópias no peito, por baixo da camisa, e parte antes do meio-dia no cavalo emprestado de Joca, sem olhar para trás. A estrada da costa leva um dia e uma noite. Se os magistrados acreditarem, alguém volta com ele.", marca("copias_enviadas"), marca("tome_estrada"),
                        se(any(all(item("livro_contas"), item("carta_sal")), all(flag("prova_mergulhadores"), any(item("livro_contas"), item("carta_sal")))), marca("oficial_chega")), xp(25), next = "b2_amanhecer",
                        conforme = listOf(any(all(item("livro_contas"), item("carta_sal")), all(flag("prova_mergulhadores"), any(item("livro_contas"), item("carta_sal")))) to "Com prova forte nas mãos, um magistrado não tem como ignorar.")),
                    palavras = listOf("tomé", "estrada", "cópias", "mandar", "cavalo")),
                opcao("mandar_cavaleiro", "Mandar só o cavaleiro, como sempre", DECIDIR, "Seguro e lento. Custa 10 moedas.",
                    requer = all(any(item("livro_contas"), item("carta_sal")), noFlag("copias_enviadas")),
                    sucesso = out("O cavaleiro de Joca leva as cópias ao meio-dia. Tomé assiste da porta do arquivo, de mochila nas costas, e não diz nada.", ouro(-10), marca("copias_enviadas"), marca("tome_ficou"), xp(15), next = "b2_amanhecer"),
                    palavras = listOf("cavaleiro", "cópias", "mandar", "porto aurífero")),
                opcao("nao_enviar", "Não enviar nada e resolver no rochedo", DECIDIR, "Tudo fica entre vocês e Otília.",
                    requer = noFlag("copias_enviadas"),
                    sucesso = out("Vocês fecham o mapa da estrada. Tomé tira a mochila das costas devagar. O que acontecer na maré grande, acontece aqui.", marca("sem_copias"), next = "b2_amanhecer"),
                    palavras = listOf("não enviar", "rochedo", "resolver", "ficar")),
                ir("voltar", "Voltar à praça", "b2_amanhecer", palavras = listOf("voltar", "praça")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b2_divida_sal", 2, "A dívida e o sal", "vila", "cena_b2_conselho",
            """
            Atrás do largo do templo, as salgadeiras trabalham o pouco sal que sobrou. O preço do peixe e o preço do sal são ditados pelo mesmo livro: o do Consórcio.

            Nem todo mundo na vila perde com isso. Quem deve ao Consórcio tem medo de perder o comprador. Quem lucra com ele tem medo de perder o lucro.
            """.trimIndent(),
            revisit = "As salgadeiras continuam trabalhando atrás do largo, contando cada pedra de sal.",
            aiBrief = "Investigação da dívida e do sal: mapear quem deve e quem lucra com o Consórcio. Convencer as salgadeiras com um plano de sal do Recife evacua a vila sem teste; quem aceitou o dinheiro de Otília é exposto como comprado.",
            onEnter = listOf(vazante()),
            choices = listOf(
                opcao("mapear_divida", "Mapear quem deve e quem lucra com o Consórcio", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 12),
                    sucesso = out("O mapa fica claro: três famílias devem tanto que não podem dizer não ao Consórcio, e duas ganham com o preço do sal. As salgadeiras, que não devem nada a ninguém, só precisam de um plano para quando o Consórcio for embora.", pista("divida_sal"), marca("mapa_divida"), se(flag("aceitou_otilia"), marca("grupo_comprado")), xp(25),
                        conforme = listOf(flag("aceitou_otilia") to "No meio da conversa, uma salgadeira olha para vocês: \"E vocês? Também já foram pagos, não foram?\" O largo inteiro ouve. Aceitar o dinheiro de Otília agora tem nome: comprados.")),
                    falha = out("Todo mundo deve a alguém e ninguém admite nada em voz alta. O mapa sai borrado.", next = "b2_conselho"),
                    palavras = listOf("mapear", "dívida", "sal", "quem deve", "lucra")),
                opcao("convencer_salgadeiras", "Convencer as salgadeiras com um plano de sal do Recife", CONVERSAR, "Teste de Persuasão. Precisa do mapa da dívida.",
                    requer = all(flag("mapa_divida"), noFlag("salgadeiras_aliadas")),
                    teste = teste(Skill.PERSUASAO, 12, vantagemSe = rel("recife", 2), porque = "O Recife confia em vocês, e as salgadeiras sabem disso"),
                    sucesso = out("Vocês mostram as salinas que a Carta devolve e o sal que o Recife pode trazer sem o Consórcio no meio. A salgadeira mais velha cospe na lama: \"Então a gente sobe as falésias e volta para trabalhar para nós.\" A vila inteira vai com elas.", marca("salgadeiras_aliadas"), marca("evacuacao"), missao("q2_vila", 1), relacao("vila", 1), xp(30), next = "b2_conselho"),
                    falha = out("\"Plano bonito. Quem garante o sal no mês que vem?\" As salgadeiras voltam ao trabalho. Sem garantia, ninguém sobe falésia nenhuma.", next = "b2_conselho"),
                    palavras = listOf("salgadeiras", "convencer", "plano", "sal", "recife")),
                opcao("expor_comprados", "Assumir diante da vila que aceitaram o dinheiro de Otília", CONVERSAR, "A verdade cobra, mas limpa o nome.",
                    requer = all(flag("aceitou_otilia"), flag("mapa_divida"), flag("grupo_comprado"), noFlag("nome_limpo")),
                    sucesso = out("Vocês contam, na frente de todo mundo, quanto Otília pagou e por quê. O silêncio é feio. Depois a salgadeira mais velha diz: \"Pelo menos contaram.\" O nome de vocês volta a valer alguma coisa na vila.", marca("nome_limpo"), relacao("vila", 1), xp(20), next = "b2_conselho"),
                    palavras = listOf("assumir", "dinheiro", "otília", "verdade", "comprados")),
                ir("voltar", "Voltar ao conselho", "b2_conselho", palavras = listOf("voltar", "conselho")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
    )
}
