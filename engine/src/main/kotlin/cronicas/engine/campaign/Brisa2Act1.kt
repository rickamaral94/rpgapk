package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*
import cronicas.engine.campaign.Brisa2World.ildaVolta
import cronicas.engine.campaign.Brisa2World.jocaAlcaide
import cronicas.engine.campaign.Brisa2World.pedraNoFarol
import cronicas.engine.campaign.Brisa2World.recifeAmigo

object Brisa2Act1 {
    val scenes = listOf(
        Scene(
            "b1_chegada", 1, "A baía vazia", "vila", "cena_b1_chegada",
            """
            Vocês chegam pela estrada das falésias ao amanhecer. Lá de cima, a baía de Brisaleira parece uma ferida aberta. Onde antes havia mar, agora há lama cinzenta, pedras cobertas de algas e barcos deitados de lado.

            A água começa muito longe, depois do recife, a fileira de pedras que normalmente fica embaixo d'água e protege a baía.

            Tomé espera no começo da ladeira, com a chave do farol pendurada num cordão no pescoço. "Vocês vieram. Eu sabia que vinham."
            """.trimIndent(),
            variants = listOf(
                flag("antes_fim_luz") to "No alto do penedo, o farol ainda brilha, pálido contra o céu da manhã.",
                flag("antes_fim_passagem") to "No farol arde uma chama de óleo comum. Desde o ano passado, ninguém ouve mais os afogados.",
                flag("antes_fim_pacto") to "No alto do farol, uma bandeira de conchas do Recife tremula ao lado da bandeira da vila.",
                flag("antes_fim_vendida") to "O farol a óleo pisca fraco, e a bruma da noite ainda não foi embora de todo.",
                flag("antes_fim_bruma") to "Metade das casas de baixo continua vazia, com as portas arrancadas pela bruma do ano passado. O farol está apagado.",
            ),
            aiBrief = "Começo do capítulo 2, um ano depois. O grupo chega ao amanhecer e vê a baía sem água: o mar recuou para além do recife há três dias. Tomé Maresia, 15 anos, que escreveu a carta pedindo ajuda, recebe o grupo.",
            npcs = listOf("tome"),
            onEnter = listOf(revela("vila"), conhece("tome"), marco("chegada"), missao("q2_mar", 0)),
            choices = listOf(
                opcao("ouvir_tome", "Ouvir o que Tomé tem a contar", CONVERSAR, "Tomé conta o que aconteceu e por onde começar.",
                    sucesso = out("""
                        "Foi de uma noite para a outra. Ninguém ouviu nada, só o sino. De manhã o mar tinha ido embora, e os peixes ficaram pulando na lama."

                        "A vovó diz que vocês deviam ver a baía do alto do farol. Na taverna, os forasteiros do Consórcio bebem e falam demais. E os Filhos do Recife estão procurando alguém, lá na Gruta das Conchas. À meia-noite, o sino toca."
                        """, marca("aceitou"), revela("farol"), revela("docas"), revela("leito"), revela("sino"), revela("estrada"), revela("templo"), next = "b1_vila",
                        conforme = listOf(nao(ildaVolta) to "Ele engole em seco. \"A vovó... quer dizer, o caderno dela. Ela nunca voltou, vocês sabem. Agora quem cuida da luz sou eu.\"")),
                    palavras = listOf("ouvir", "tomé", "contar", "aceitar", "ajudar")),
                opcao("olhar_baia", "Olhar a baía com atenção, do alto da estrada", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12, vantagemSe = origem("pescador"), porque = "Você conhece cada pedra desta baía"),
                    sucesso = out("Além do recife, onde a água começa, está ancorado um navio branco de três mastros. Uma linha fina, que brilha como bronze, sai do navio, atravessa a lama e termina no rochedo do Sino Afogado, perto do passadiço.", pista("garca_branca"), xp(10)),
                    falha = out("Só lama e névoa até onde a vista alcança."),
                    palavras = listOf("olhar", "baía", "navio", "observar", "lama")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b1_vila", 1, "A praça sem festa", "vila", "cena_b1_vila",
            """
            A praça de Brisaleira está cheia de redes que ninguém usa. As bandeirolas da Festa das Redes, a festa de outono dos pescadores, continuam penduradas, desbotando ao sol. Sem mar, ninguém tem o que festejar.

            Daqui dá para ir à taverna Âncora Torta, descer ao fundo da baía, atravessar a lama até o farol ou pegar a estrada para a Gruta das Conchas.
            """.trimIndent(),
            revisit = "Vocês voltam à praça. O cheiro de peixe podre sobe da baía. Daqui dá para ir à taverna, ao fundo da baía, ao farol, à Gruta das Conchas ou, à noite, ao rochedo do sino.",
            variants = listOf(
                jocaAlcaide to "Na porta da taverna, uma placa nova: \"O alcaide Joca Ferrugem atende aqui. Traga moedas.\"",
                all(visited("b1_farol"), visited("b1_taverna"), visited("b1_leito"), visited("b1_gruta")) to "Vocês já percorreram a vila inteira. Só falta ver o sino tocar à meia-noite.",
            ),
            aiBrief = "Praça central da vila, de dia, com redes paradas e bandeirolas de uma festa cancelada. Daqui o grupo vai à taverna, ao fundo da baía, ao farol, à Gruta das Conchas ou, à noite, ao rochedo do Sino Afogado (fim do Ato I).",
            choices = listOf(
                ir("ir_taverna", "Ir à taverna Âncora Torta", "b1_taverna", dica = "Os mergulhadores do Consórcio bebem lá.", palavras = listOf("taverna", "âncora", "joca", "bebida")),
                ir("ir_farol", "Atravessar a lama até o farol", "b1_farol", dica = "Do alto da torre se vê a baía inteira.", palavras = listOf("farol", "torre", "ilda", "luneta")),
                ir("ir_leito", "Descer ao fundo da baía", "b1_leito", dica = "Onde antes era mar.", palavras = listOf("baía", "lama", "fundo", "docas", "estacas")),
                ir("ir_gruta", "Pegar a estrada para a Gruta das Conchas", "b1_gruta", dica = "Os Filhos do Recife procuram alguém.", palavras = listOf("gruta", "recife", "conchas", "saluá", "taren")),
                ir("ir_sino", "Esperar a meia-noite no rochedo do sino", "b1_sino", requer = any(visited("b1_farol"), visited("b1_leito"), visited("b1_gruta")),
                    dica = "O Ato I termina no rochedo.", palavras = listOf("sino", "meia-noite", "rochedo", "noite")),
                opcao("descanso_curto", "Descansar um pouco na sombra do templo", DESCANSAR, "Descanso curto: recupera PV e habilidades de descanso curto. Só uma vez.",
                    sucesso = out("Vocês descansam uma hora no banco de pedra do templo. O sino está quieto, por enquanto.", descanso(false))),
            ),
        ),
        Scene(
            "b1_taverna", 1, "A Âncora Torta", "vila", "cena_b1_taverna",
            """
            A taverna Âncora Torta está mais cheia do que a praça. Sem mar, os pescadores não têm o que fazer além de beber e reclamar.

            Numa mesa perto da janela, quatro forasteiros de roupa de lona encerada bebem calados. Ao lado deles, no chão, há um capacete redondo de latão, com uma janelinha de vidro na frente.

            Joca Ferrugem seca canecas atrás do balcão.
            """.trimIndent(),
            revisit = "Vocês voltam à Âncora Torta. Joca acena com o pano de prato. Os forasteiros de lona continuam na mesa da janela.",
            aiBrief = "Taverna cheia de pescadores sem trabalho. Mergulhadores do Consórcio, com um escafandro (capacete de latão) no chão, bebem calados perto da janela. Joca Ferrugem atrás do balcão.",
            npcs = listOf("joca"),
            onEnter = listOf(conhece("joca")),
            choices = listOf(
                opcaoCompra("comprar_pocao_cura", "Comprar poção de cura (25 moedas)", "Joca vende. O grupo pode carregar até 3.", "Joca entrega poção de cura e guarda as moedas sem cerimônia.", "pocao_cura", 25, 3, palavras = listOf("comprar", "cura", "loja")),
                opcaoCompra("comprar_kit_curandeiro", "Comprar kit de curandeiro (10 moedas)", "Joca vende. O grupo pode carregar até 2.", "Joca entrega kit de curandeiro e guarda as moedas sem cerimônia.", "kit_curandeiro", 10, 2, palavras = listOf("comprar", "curandeiro", "loja")),
                opcao("ouvir_mergulhadores", "Sentar perto dos forasteiros e ouvir a conversa", INVESTIGAR, "Teste de Perspicácia.",
                    teste = teste(Skill.PERSPICACIA, 13, vantagemSe = origem("contrabandista"), porque = "Você reconhece conversa de quem faz serviço escondido"),
                    sucesso = out("""
                        "Mais duas noites de lama e a gente acha o cofre de chumbo", diz um deles. "A chefe não dorme enquanto não achar."

                        Outro ri baixo: "E a moça do sino? Canta melhor que sereia. Dá até pena."
                        """, pista("mergulhadores"), marca("ouviu_moca"), xp(15)),
                    falha = out("Os forasteiros percebem que estão sendo ouvidos. Pagam a conta, pegam o capacete de latão e saem sem uma palavra."),
                    palavras = listOf("ouvir", "forasteiros", "mergulhadores", "conversa", "espionar")),
                opcao("rodada", "Pagar uma rodada para os forasteiros", CONVERSAR, "Teste de Persuasão. Custa 3 moedas.",
                    teste = teste(Skill.PERSUASAO, 12, vantagemSe = origem("pescador"), porque = "Gente do mar conversa com gente do mar"),
                    sucesso = out("""
                        Depois da segunda caneca, o mais novo se solta. "O serviço é bom, mas o casco é assombrado. Já perdemos dois homens. Amanhã a chefe contrata mais gente nas docas, quem souber nadar e não tiver medo de defunto."
                        """, ouro(-3), pista("mergulhadores"), marca("vaga_mergulhador"), xp(10)),
                    falha = out("Os forasteiros bebem a rodada, agradecem com a cabeça e não dizem nada que preste.", ouro(-3)),
                    palavras = listOf("rodada", "pagar", "beber", "conversar")),
                ir("ir_mergulhadores", "Investigar os dois mergulhadores que não voltaram", "b1_mergulhadores", requer = any(clue("mergulhadores"), flag("vaga_mergulhador")), dica = "Demora uma vigília. A conta deles está no balcão.", palavras = listOf("mortos", "mergulhadores", "conta", "investigar")),
                ir("voltar", "Voltar à praça", "b1_vila", palavras = listOf("voltar", "sair", "praça")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Ações criativas podem render informações sobre os mergulhadores e o navio."),
        ),
        Scene(
            "b1_farol", 1, "O farol cercado de lama", "farol", "cena_b1_farol",
            """
            Pela primeira vez em cento e vinte anos, dá para chegar ao farol a pé sem esperar a maré baixa. O passadiço e tudo em volta dele virou lama seca.

            Do alto da torre, a baía inteira aparece lá embaixo: os barcos tombados, o rochedo do sino e, longe, a linha escura do mar.
            """.trimIndent(),
            revisit = "Vocês sobem de novo os 212 degraus do farol. Lá embaixo, a lama brilha ao sol.",
            variants = listOf(
                ildaVolta to "Ilda Maresia está na janela da lanterna, com uma luneta, um tubo com lentes para ver de longe, apontada para o navio branco. \"Até que enfim. Venham ver isto.\"",
                nao(ildaVolta) to "Tomé sobe na frente. Na mesa da sala da lâmpada, o caderno de Ilda está aberto numa página sobre os cantos do Recife.",
                pedraNoFarol to "No suporte de bronze, a Pedra-Aurora pulsa devagar, como se estivesse inquieta.",
            ),
            aiBrief = "Topo do Farol da Vigília, de dia, cercado de lama. Daqui se vê a baía sem água, o rochedo do Sino Afogado e o navio branco do Consórcio além do recife. Ilda Maresia está aqui se voltou para casa no capítulo anterior; senão, Tomé e o caderno dela.",
            npcs = listOf("ilda", "tome"),
            onEnter = listOf(revela("farol")),
            choices = listOf(
                opcao("luneta", "Olhar a baía pela luneta", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 11),
                    sucesso = out("""
                        A luneta aproxima tudo. No navio branco, um nome pintado em letras douradas: Garça Branca. Uma corrente de bronze sai do navio e termina no Sino Afogado.

                        Mais perto do recife, saindo da lama, aparece a ponta de um mastro torto, coberto de cracas. Homens de capacete de latão cavam em volta dele.
                        """, pista("garca_branca"), pista("estrela_exposta"), xp(15)),
                    falha = out("A lente está suja de sal. Você só vê manchas brancas e cinzentas."),
                    palavras = listOf("luneta", "olhar", "navio", "baía", "observar")),
                opcao("caderno", "Ler o caderno de Ilda", INVESTIGAR, "Teste de Investigação.",
                    requer = nao(ildaVolta),
                    teste = teste(Skill.INVESTIGACAO, 12, vantagemSe = origem("erudito"), porque = "Você lê letra apressada com facilidade"),
                    sucesso = out("Numa página marcada com uma concha, Ilda escreveu: \"Canto da Vazante: o Recife canta para o mar ir embora e buscar seus mortos. Uma noite só. Se cantar mais, o mar junta força e volta de uma vez. Só o Canto do Retorno o traz devagar.\"", pista("canto_vazante"), xp(15)),
                    falha = out("A letra de Ilda é miúda e borrada de sal. Vocês só entendem a palavra \"vazante\", sublinhada três vezes."),
                    palavras = listOf("caderno", "ler", "anotações", "ilda")),
                opcao("cantar_pedra", "Cantar para a Pedra-Aurora e iluminar a baía", DECIDIR, "Teste de Intuição. A luz pode mostrar o que a lama esconde.",
                    requer = pedraNoFarol,
                    teste = testeAtributo(Attr.INU, 12, vantagemSe = ildaVolta, porque = "Ilda canta com vocês"),
                    sucesso = out("A luz da pedra corre pela baía como água. No rochedo do sino, por um instante, a lama brilha verde, e vocês ouvem uma voz de moça cantando lá dentro do bronze.", marca("luz_na_baia"), pista("sino_canto"), xp(15)),
                    falha = out("A pedra acende e apaga, como quem tosse. Hoje ela não quer cantar."),
                    palavras = listOf("cantar", "pedra", "luz", "iluminar")),
                ir("ir_sino", "Descer e esperar a meia-noite no rochedo do sino", "b1_sino", dica = "O Ato I termina no rochedo.", palavras = listOf("sino", "rochedo", "noite")),
                ir("voltar", "Voltar à praça", "b1_vila", palavras = listOf("voltar", "praça", "vila")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b1_leito", 1, "O fundo da baía", "leito", "cena_b1_leito",
            """
            Vocês descem pela escada das docas e pisam onde antes era mar. A lama afunda até o tornozelo. Peixes morrem em poças rasas, e caranguejos fogem de lado entre os barcos tombados.

            Moradores com cestos tentam salvar o que podem. Mais adiante, uma fileira de estacas com fitas brancas vai da beira das docas até o recife.

            Perto das estacas, dois homens de escafandro e um guarda de uniforme branco medem o chão com uma corda.
            """.trimIndent(),
            revisit = "Vocês voltam ao fundo da baía. As poças diminuíram. A fileira de estacas continua lá, em direção ao recife.",
            variants = listOf(flag("patrulha_vencida") to "Da patrulha do Consórcio só sobraram as estacas e uma corda abandonada na lama."),
            aiBrief = "O fundo da baía, exposto: lama, peixes morrendo, moradores com cestos, barcos tombados. Uma trilha de estacas do Consórcio leva ao recife, onde está o casco da Estrela. Uma patrulha (dois mergulhadores de escafandro e um guarda) mede o caminho.",
            onEnter = listOf(revela("leito")),
            choices = listOf(
                opcao("salvar_peixes", "Ajudar os moradores a levar os peixes para as poças fundas", ARRISCAR, "Teste de Sobrevivência.",
                    teste = teste(Skill.SOBREVIVENCIA, 12, vantagemSe = origem("pescador"), porque = "Você já fez isso mil vezes"),
                    sucesso = out("Vocês cavam valas até as poças mais fundas e salvam centenas de peixes. Uma velha pescadora aperta a mão de vocês com força: \"Pelo menos alguém pensa no amanhã.\"", relacao("vila", 1), xp(15)),
                    falha = out("Vocês cavam até as mãos sangrarem, mas a lama fecha as valas mais depressa do que vocês as abrem."),
                    palavras = listOf("peixes", "ajudar", "moradores", "poças", "salvar")),
                opcao("seguir_estacas", "Seguir as estacas escondido até o recife", FURTIVO, "Teste de Furtividade.",
                    teste = teste(Skill.FURTIVIDADE, 13, vantagemSe = origem("contrabandista"), porque = "Você já se escondeu em lugares piores"),
                    sucesso = out("Agachados atrás dos barcos tombados, vocês seguem as estacas até o recife. Ali, meio enterrado na lama, está o casco enorme de um navio antigo, coberto de cracas. No que sobrou da proa, letras de bronze verde: ESTRELA DE ONDRAL.", pista("estrela_exposta"), pista("mergulhadores"), xp(20)),
                    falha = out("Um mergulhador vira o capacete de latão na direção de vocês e aponta. O guarda grita.", combate = "e2_patrulha"),
                    palavras = listOf("estacas", "seguir", "esconder", "recife", "trilha")),
                opcao("expulsar", "Expulsar a patrulha do Consórcio", LUTAR, "Combate. A baía é da vila.",
                    requer = noFlag("patrulha_vencida"),
                    combate = "e2_patrulha", sucesso = out("Vocês atravessam a lama direto para cima da patrulha."), umaVez = false,
                    palavras = listOf("expulsar", "patrulha", "lutar", "atacar", "guarda")),
                ir("voltar", "Voltar à praça", "b1_vila", palavras = listOf("voltar", "praça", "vila")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b1_gruta", 1, "A Gruta das Conchas", "gruta_conchas", "cena_b1_gruta",
            """
            A Gruta das Conchas está em silêncio. Sem o barulho das ondas, a gruta parece maior e mais vazia. Algumas famílias do Recife remendam redes sem vontade.

            Saluá, a velha Cantora das Marés, está sentada perto da entrada, olhando para a baía seca. Taren anda de um lado para o outro, com o arpão na mão.
            """.trimIndent(),
            revisit = "Vocês voltam à Gruta das Conchas. Saluá não tirou os olhos da baía.",
            instead = listOf(flag("antes_fim_vendida") to """
                A Gruta das Conchas está quase vazia: depois que a Pedra-Aurora foi vendida, metade dos Filhos do Recife foi embora da costa. Os que ficaram remendam redes sem vontade.

                Saluá, a velha Cantora das Marés, está sentada perto da entrada, olhando para a baía seca. Taren anda de um lado para o outro, com o arpão na mão.
                """.trimIndent(),
                flag("antes_recife_inimigo") to """
                A Gruta das Conchas está vazia. Os Filhos do Recife foram embora depois do ano passado, e só ficaram as redes velhas e as conchas no chão.

                Taren está sozinho, sentado na água rasa do fundo, afiando o arpão. Quando vê vocês, ele se levanta devagar. "Vocês têm coragem de vir aqui. Ou falta de juízo."
                """.trimIndent()),
            aiBrief = "Gruta das Conchas, lar dos Filhos do Recife. Ainá, neta de Saluá e irmã de Taren, sumiu há três dias depois de ir ouvir o sino. Se o grupo ficou inimigo do Recife no capítulo anterior, a gruta está vazia e só Taren está lá.",
            npcs = listOf("salua", "taren"),
            onEnter = listOf(revela("gruta_conchas"), revela("estrada"), conhece("taren")),
            choices = listOf(
                opcao("prometer", "Prometer encontrar Ainá", CONVERSAR, "Teste de Persuasão.",
                    requer = noFlag("antes_recife_inimigo"),
                    teste = teste(Skill.PERSUASAO, 12, vantagemSe = recifeAmigo, porque = "O Recife confia em vocês"),
                    sucesso = out("Saluá segura as mãos de vocês entre as dela. \"Ainá foi ouvir o sino na primeira noite e não voltou. Tragam minha neta para casa.\" Taren bate o arpão no chão uma vez, em sinal de acordo.", relacao("recife", 1), pista("aina_sumida"), missao("q2_aina", 0), xp(15)),
                    falha = out("Taren ri sem vontade. \"Promessa de gente da vila.\" Mesmo assim, Saluá conta que a neta, Ainá, sumiu na primeira noite em que o sino tocou.", pista("aina_sumida"), missao("q2_aina", 0)),
                    palavras = listOf("prometer", "ainá", "neta", "encontrar", "ajudar")),
                opcao("tregua", "Pedir trégua a Taren e oferecer ajuda", CONVERSAR, "Teste de Persuasão. Ele não esqueceu o ano passado.",
                    requer = flag("antes_recife_inimigo"),
                    teste = teste(Skill.PERSUASAO, 15, vantagemSe = flag("antes_verdade_revelada"), porque = "Vocês contaram a verdade sobre as Lanternas Falsas"),
                    sucesso = out("Taren olha para vocês por muito tempo. \"Minha irmã, Ainá, sumiu há três dias. Foi ouvir o sino e não voltou. Me ajudem a achá-la, e eu esqueço o ano passado. Só até lá.\"", relacao("recife", 1), marca("tregua_taren"), pista("aina_sumida"), missao("q2_aina", 0), xp(20)),
                    falha = out("\"Saiam da minha gruta.\" Taren não ergue o arpão, mas também não o abaixa. Lá fora, um menino do Recife conta que Ainá, a irmã de Taren, sumiu há três dias.", pista("aina_sumida"), missao("q2_aina", 0)),
                    palavras = listOf("trégua", "paz", "ajuda", "taren")),
                ir("voltar", "Voltar à vila pela estrada", "b1_vila", palavras = listOf("voltar", "vila", "estrada")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "b1_sino", 1, "O sino da meia-noite", "sino", "cena_b1_sino",
            """
            À meia-noite, vocês atravessam a lama até o rochedo do Sino Afogado. A lua cheia ilumina a baía vazia.

            O sino é grande como um barril, verde de tão velho, preso numa armação de madeira preta. Ninguém encosta nele, mas ele balança sozinho e toca. A cada badalada, a lama em volta treme.

            Uma corrente de bronze sai da boca do sino e some na escuridão, na direção do navio branco. Junto com o sino, de muito longe, vem uma voz de moça cantando.

            Quatro guardas do Consórcio vigiam o rochedo com lanternas.
            """.trimIndent(),
            variants = listOf(
                flag("luz_na_baia") to "A luz do farol, lá atrás, deixa a lama em volta do rochedo com um brilho verde fraco.",
                clue("aina_sumida") to "A voz é jovem e cansada. Pode ser a voz de Ainá.",
            ),
            aiBrief = "Meia-noite no rochedo do Sino Afogado. O sino toca sozinho, ligado ao navio do Consórcio por uma corrente de bronze. Uma voz de moça canta de longe (é Ainá, presa no navio). Quatro guardas do Consórcio vigiam. O grupo pode se esgueirar, conversar ou lutar; em qualquer caso, Otília Brandão chega em seguida.",
            onEnter = listOf(revela("sino")),
            choices = listOf(
                opcao("esgueirar", "Chegar perto do sino sem ser visto", FURTIVO, "Teste de Furtividade.",
                    teste = teste(Skill.FURTIVIDADE, 14, vantagemSe = flag("luz_na_baia"), porque = "A luz do farol mostra onde pisar"),
                    sucesso = out("Vocês sobem pelo lado escuro do rochedo e encostam a mão no bronze. O sino está gelado e vibra como uma garganta. A voz da moça não vem só do navio: ela está dentro do bronze, presa nele.", pista("sino_canto"), xp(20), next = "b1_otilia"),
                    falha = out("Uma pedra rola sob o pé de alguém. Quatro lanternas se viram ao mesmo tempo.", combate = "e2_sino"),
                    palavras = listOf("esgueirar", "esconder", "sino", "chegar", "silêncio")),
                opcao("conversar", "Pedir aos guardas para ver o sino", CONVERSAR, "Teste de Persuasão.",
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = rel("consorcio", 1), porque = "O Consórcio conhece vocês"),
                    sucesso = out("O guarda mais velho dá de ombros. \"Olhem à vontade. A Superintendente vem aí e vai querer falar com vocês.\"", next = "b1_otilia"),
                    falha = out("\"Ninguém chega perto do sino.\" Os guardas baixam as lanças.", combate = "e2_sino"),
                    palavras = listOf("conversar", "pedir", "guardas", "ver")),
                opcao("lutar", "Tirar os guardas do rochedo", LUTAR, "Combate.",
                    combate = "e2_sino", sucesso = out("Vocês sobem o rochedo de armas na mão."), umaVez = false,
                    palavras = listOf("lutar", "atacar", "guardas", "tirar")),
            ),
        ),
        Scene(
            "b1_otilia", 1, "A Superintendente", "sino", "cena_b1_otilia",
            """
            Um bote desliza pela lama sobre trilhos de madeira, puxado por quatro homens. Na proa vem uma mulher de casaca azul-escura com um livro de contas debaixo do braço. Atrás dela, segurando uma lanterna, vem um homem esguio de luvas brancas remendadas.

            "Otília Brandão, Superintendente do Consórcio do Sal Branco." Ela não estende a mão. "Vocês devem ser os heróis do ano passado. O senhor Quina fala muito de vocês."

            "Serei breve. Fiquem longe do casco por duas noites, e o Consórcio paga o conserto de cada barco desta vila. Daqui a duas noites é a maré grande. Até lá, meu navio terá ido embora."
            """.trimIndent(),
            variants = listOf(
                flag("antes_quina_derrotado") to "Lázaro Quina olha para vocês com um ódio educado. Da última vez que se viram, ele estava amarrado.",
                flag("antes_fim_bruma") to "Lázaro Quina sorri de leve. Foi ele quem levou a Pedra-Aurora no ano passado. Agora segura a lanterna para outra pessoa.",
                flag("antes_fim_vendida") to "\"Aliás, obrigada pela Pedra-Aurora\", diz Otília. \"Ilumina o porto de Porto Aurífero todas as noites.\"",
            ),
            aiBrief = "Otília Brandão, Superintendente do Consórcio, chega ao rochedo num bote sobre trilhos, com Lázaro Quina segurando a lanterna. Ela oferece consertar os barcos da vila se o grupo ficar longe do casco por duas noites, até a maré grande. Fim do Ato I.",
            npcs = listOf("otilia", "quina"),
            onEnter = listOf(conhece("otilia"), conhece("quina"), revela("estrela"), revela("garca"), missao("q2_mar", 1)),
            choices = listOf(
                opcao("aceitar", "Aceitar o dinheiro (por enquanto)", DECIDIR, "O Consórcio paga. Vocês não prometem nada além de duas noites.",
                    sucesso = out("Otília conta as moedas sem olhar para elas. \"Um prazer fazer negócios.\" O bote volta pela lama. O sino toca mais uma vez e se cala até a noite seguinte.", ouro(40), relacao("consorcio", 1), marca("aceitou_otilia"), vazante(), marco("ato1"), next = "b2_amanhecer"),
                    palavras = listOf("aceitar", "dinheiro", "acordo", "negócio")),
                opcao("recusar", "Recusar e exigir que ela pare o sino", DECIDIR, "Vocês deixam claro de que lado estão.",
                    sucesso = out("\"O sino não é meu\", diz Otília, abrindo o livro de contas. \"Mas anotei a recusa de vocês.\" O bote volta pela lama. O sino toca mais uma vez e se cala até a noite seguinte.", relacao("consorcio", -1), vazante(), marco("ato1"), next = "b2_amanhecer"),
                    palavras = listOf("recusar", "exigir", "parar", "não")),
                opcao("ler_otilia", "Observar Otília enquanto ela fala", INVESTIGAR, "Teste de Perspicácia.",
                    teste = teste(Skill.PERSPICACIA, 14, oculta = true),
                    sucesso = out("Quando fala em dinheiro, Otília olha para o navio. Quando fala em pressa, olha para o casco da Estrela. O que ela quer está no casco, e ela tem medo de não achar a tempo.", pista("mergulhadores"), marca("leu_otilia"), xp(15)),
                    falha = out("O rosto de Otília é uma página em branco."),
                    palavras = listOf("observar", "perceber", "otília", "mentira")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
    )
}
