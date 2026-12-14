package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

/** Ato III — O Que Sonha Sob o Sal: a igreja afogada, a lembrança de 1919 e a Porta. */
object TerrorAct3 {
    private val sabeONome = clue("nome_verdadeiro")
    private val alguemTemQueFicar = any(clue("paredes"), clue("lembranca"), clue("promessa"))
    private val salvaLucio = se(flag("lucio_amigo"), marca("lucio_salvo"))

    private fun fim(id: String, titulo: String, local: String, narracao: String, brief: String) = Scene(
        id, 3, titulo, local, TerrorWorld.endings.first { it.id == id }.image, narracao.trimIndent(), aiBrief = brief,
        onEnter = listOf(marco("final"), xp(150), missao("q_carta", 2, if (id == "fim_despertar" || id == "fim_vigilia") QuestStatus.CONCLUIDA else QuestStatus.FALHOU)),
        choices = emptyList(), ending = true,
    )

    val scenes = listOf(
        Scene(
            "c3_descida", 3, "A escada sob o altar", "fundo", "cena_descida",
            """
            A escada desce em espiral por dentro da rocha. Água morna e salgada escorre pelas paredes. A cada curva, a água fica mais funda. Primeiro cobre os tornozelos, depois os joelhos.

            Há marcas de mãos nas paredes, algumas pequenas como as de uma criança. Todas têm os dedos voltados para baixo. Lá embaixo, a luz das velas se reflete na água preta.

            No último degrau, vocês veem o interior de uma igreja. Entre os bancos, a água chega à cintura.
            """.trimIndent(),
            variants = listOf(
                flag("capturados") to "Alguém tirou as camisas de força de vocês na escada, com pressa. As mãos tinham cheiro de éter.",
                delirio(4) to "As marcas de mãos nas paredes se mexem quando a lanterna passa, como mãos de verdade se abrindo e fechando.",
            ),
            aiBrief = "A escada em espiral sob o altar da capela desce para dentro da rocha. A água sobe a cada volta, as paredes estão marcadas de mãos, e lá embaixo a escada se abre na igreja colonial afundada, alagada até a cintura, onde os afogados esperam nos bancos.",
            onEnter = listOf(revela("fundo")),
            choices = listOf(
                opcao("esgueirar", "Atravessar a nave pela lateral, sem chamar atenção", FURTIVO, "Teste de Furtividade.",
                    teste = teste(Skill.FURTIVIDADE, 13),
                    sucesso = out("Vocês avançam colados às colunas, com a água pelo peito, sem respirar. Nos bancos, cabeças imóveis viradas para o altar. Nenhuma se vira. Ainda.", xp(25), next = "c3_igreja_afogada"),
                    falha = out("A lanterna escorrega da mão e bate na água com um estalo que ecoa pela nave inteira. Todas as cabeças dos bancos se viram ao mesmo tempo.", combate = "e_afogados"),
                    palavras = listOf("esgueirar", "lateral", "escondido", "furtividade", "atravessar")),
                opcao("entrar", "Entrar pelo meio da nave, direto para o altar", LUTAR, "Os fiéis da igreja afogada vão se levantar.",
                    combate = "e_afogados", sucesso = out("Vocês descem o último degrau e entram na água, pelo corredor central, entre os bancos."),
                    palavras = listOf("entrar", "meio", "altar", "nave", "direto")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "A descida é lenta e úmida; cada passo faz eco."),
        ),
        Scene(
            "c3_igreja_afogada", 3, "A igreja afogada", "fundo", "cena_igreja_afogada",
            """
            É a primeira igreja do Breu, construída em 1702. Ainda há ar sob o teto, com cheiro de lodo e incenso. Cracas cobrem os altares dourados. Algas pendem da cabeça dos santos.

            A torre desabou para dentro da igreja. O sino de bronze está tombado à beira de uma abertura no chão. Falta o badalo, a peça que bate por dentro do sino para fazê-lo tocar.

            A procissão segue por uma rampa de pedra que desce até uma luz verde. Lá embaixo, o Dr. Ferraz conta devagar. "Um... dois... três..."
            """.trimIndent(),
            variants = listOf(
                not(item("badalo")) to "No chão da igreja, entre ossos e moedas, algo de bronze brilha sob a água.",
                item("badalo") to "Vocês já recuperaram o badalo de bronze.",
                flag("missa_rezada") to "Os bancos agora estão vazios. Os afogados descansam no fundo, em paz.",
                delirio(4) to "Há um padre no púlpito. Ele está aqui desde 1749, rezando a mesma missa, e a boca dele está cheia de areia.",
            ),
            aiBrief = "A igreja colonial de 1702, afundada em 1749, num bolsão de ar sob a ilha: talha dourada com cracas, santos com algas, o sino caído na beira de um buraco de onde vem luz verde. A descrição atual indica onde está o badalo. A procissão desce pelo buraco até a Porta; Ferraz conta lá embaixo.",
            onEnter = listOf(revela("fundo")),
            choices = listOf(
                opcao("badalo", "Mergulhar e pegar a peça de bronze no chão da igreja", ARRISCAR, "Teste de Atletismo. Aconteça o que acontecer, você volta com ela.",
                    requer = not(item("badalo")),
                    teste = teste(Skill.ATLETISMO, 13, vantagemSe = origem("marinheiro"), porque = "Você nadou em mar pior"),
                    sucesso = out("""
                        Você mergulha na água preta e tateia entre ossos e moedas até achar: um badalo de bronze, pesado como uma criança, verde de séculos. Ele vibra na sua mão. Vibra sozinho, com uma nota grave que você sente nos dentes. O badalo do sino afogado. Ele quer voltar para o lugar dele.
                        """, ganha("badalo"), xp(30)),
                    falha = out("""
                        Você mergulha e encontra o badalo. E encontra mãos. Dedos frios se fecham no seu tornozelo, no seu pulso, no seu cabelo, e puxam para baixo, com carinho. Você volta à superfície com o badalo nos braços e marcas de dedos roxas na pele, e não consegue parar de tremer.
                        """, ganha("badalo"), dano("1d6"), abala("1d3")),
                    palavras = listOf("badalo", "mergulhar", "bronze", "pegar", "chão")),
                opcao("missa", "Sentar num banco e assistir à missa do padre de 1749", ARRISCAR, "Só quem delira vê o padre no púlpito. Custa Lucidez.",
                    requer = delirio(4),
                    sucesso = out("""
                        Você senta. O padre afogado reza a missa em latim, com a voz cheia de areia. No sermão, ele olha direto para você e diz um nome, de trás para frente, devagar, sílaba por sílaba: "Nuuhn-lahT." Depois volta à missa como se nada tivesse acontecido. Você sabe o que ouviu. É o nome do que sonha lá embaixo, ao contrário. É assim que se diz para ele dormir.
                        """, pista("nome_verdadeiro"), abala("1d2"), xp(30)),
                    palavras = listOf("missa", "banco", "padre", "sentar", "púlpito")),
                opcao("descansar", "Recuperar o fôlego nos degraus do altar, fora d'água", DESCANSAR, "Descanso curto, uma vez.",
                    sucesso = out("Vocês sentam nos degraus de mármore, encharcados, e dividem o que sobrou no cantil. Lá embaixo, a contagem do doutor continua. Ainda dá tempo. Por pouco.", descanso(false))),
                opcao("rampa", "Descer a rampa de pedra até a luz verde", MOVER, "A Porta está lá embaixo.",
                    sucesso = out("Vocês descem pela rampa atrás da última vela. A luz verde fica mais forte, mais quente. E de repente vocês não estão mais descendo. Estão deitados. Estão em 1919.", next = "c3_1919"),
                    palavras = listOf("descer", "rampa", "luz", "porta", "buraco")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "A igreja afogada guarda o badalo do sino e muitos mortos."),
        ),
        Scene(
            "c3_1919", 3, "Sessão 47", "fundo", "cena_1919",
            """
            O cheiro de éter toma conta da sala de azulejos brancos. Vocês estão deitados em macas, lado a lado, com a cabeça raspada. Não conseguem mover os braços. As pulseiras de pano nos pulsos têm a mesma inscrição. "Sessão 47."

            Vocês estão em 1919, sete anos mais jovens. O Dr. Ferraz ainda tem o cabelo todo preto. De caderno na mão, ele diz ao grupo. "Hoje vocês vão voltar à Porta. E desta vez vão abrir."

            Uma jovem noviça de branco segura a mão de um de vocês. Os olhos dela estão vermelhos de tanto chorar. É Celeste.

            Vocês já viveram esta cena. Agora precisam lembrar como ela termina.
            """.trimIndent(),
            variants = listOf(
                flag("celeste_encontrada") to "Celeste aperta a sua mão. A mão dela, aqui, ainda está quente.",
            ),
            aiBrief = "Uma lembrança que é também um sonho: os investigadores revivem a Sessão 47, em 1919, deitados em macas, jovens, com o Dr. Ferraz mais novo e a noviça Celeste. Eles precisam lembrar o que fizeram: desceram até a Porta e a fecharam, e um deles quase ficou do lado de lá.",
            onEnter = listOf(horror(13, "1", "1d4", "estar de volta a 1919")),
            choices = listOf(
                opcao("lembrar", "Lembrar o que aconteceu na Sessão 47", ARRISCAR, "Teste de Intuição. Lembrar dói, mas devolve alguma coisa.",
                    teste = testeAtributo(Attr.INU, 13, vantagemSe = any(clue("fichas"), clue("promessa"), clue("paredes")), porque = "Vocês já leram e viram o bastante para encaixar as peças"),
                    sucesso = out("""
                        Vocês lembram. Na Sessão 47, em vez de abrir a Porta, vocês deram as mãos lá embaixo e empurraram. Um de vocês se ofereceu para ficar do lado de lá, segurando, e os outros não deixaram: puxaram de volta, e a Porta ficou uma fresta aberta. Depois, o doutor apagou tudo. E antes de apagar, vocês fizeram Celeste prometer: chame a gente pelo nome. Ela chamou. Vocês vieram. Vocês sabem quem são.
                        """, pista("lembranca"), marca("lembraram"), marco("lembranca"), missao("q_1919", 1, QuestStatus.CONCLUIDA), acalma("1d4"), xp(50), next = "c3_porta"),
                    falha = out("""
                        A lembrança vem em pedaços que cortam: mãos dadas no escuro, uma porta empurrada, alguém gritando "eu fico!", alguém puxando de volta, éter, escuridão. Vocês sabem o que aconteceu. Só não conseguem sentir que foi com vocês.
                        """, pista("lembranca"), marco("lembranca"), missao("q_1919", 1, QuestStatus.CONCLUIDA), abala("1d3"), next = "c3_porta"),
                    palavras = listOf("lembrar", "sessão", "1919", "memória", "lembrança")),
                opcao("ficar", "Ficar em 1919, onde ainda dá tempo de não ter acontecido nada", DECIDIR, "Só quem está quase perdido aceita. É um final.",
                    requer = delirio(2),
                    sucesso = out("Vocês fecham os olhos e deixam o éter fazer o trabalho. É mais fácil aqui. Sempre foi.", next = "fim_sonho"),
                    palavras = listOf("ficar", "1919", "desistir", "dormir")),
            ),
        ),
        Scene(
            "c3_porta", 3, "A Porta", "porta", "cena_porta",
            """
            Vocês voltam a si em pé, com água morna até os joelhos. A caverna sob o mar é do tamanho de uma catedral. Uma luz verde ilumina as paredes de sal. Dezenas de internos dormem em círculo na água rasa. Mesmo dormindo, eles cantam, cada um com uma vela apagada sobre o peito.

            No centro do círculo está a Porta de bronze do sonho. As letras gravadas nela se movem. Pela abertura de um palmo vem um som de água escorrendo. Aos poucos, vocês distinguem um nome nesse som.

            O Dr. Ferraz ergue as mãos e rege o canto. Diante dele, uma onda começa a tomar forma. Rostos, braços, cabelos e redes de pesca se erguem juntos, unidos pela água.

            Da beira da rampa, vocês ainda alcançam o sino da igreja.
            """.trimIndent(),
            variants = listOf(
                flag("lucio_salvo") to "Lúcio não está no círculo. Ele está seguro, longe daqui. Isso dá coragem.",
                all(noFlag("lucio_salvo"), flag("lucio_amigo")) to "No círculo, bem perto da Porta, Lúcio dorme com a vela apagada no peito.",
                delirio(4) to "A Porta conhece você. Você sente o bronze sorrir.",
            ),
            aiBrief = "O clímax: a caverna de sal sob o mar, os sessenta internos dormindo em círculo, a Porta de bronze entreaberta e o Dr. Ferraz regendo a Grande Sessão. O Arauto do Fundo, feito dos afogados, está se formando. O sino afogado, sem badalo, está tombado ali perto. Opções: tocar o sino (com o badalo), dizer o nome ao contrário (se souberem), acordar os internos, lutar, alguém ficar do lado de lá, fugir, ou se deixar afundar.",
            onEnter = listOf(revela("porta"), marca("ferraz_revelado")),
            choices = listOf(
                opcao("sino", "Encaixar o badalo no sino afogado e tocar", ARRISCAR, "Teste de Atletismo. O sino é enorme.",
                    requer = item("badalo"), mostrarBloqueada = true,
                    teste = teste(Skill.ATLETISMO, 13, vantagemSe = any(flag("lembraram"), flag("missa_rezada")), porque = "Vocês sabem exatamente o que estão fazendo"),
                    sucesso = out("""
                        Vocês encaixam o badalo com as mãos sangrando e puxam o sino juntos, todos, com o peso do corpo. O bronze bate. O som não é alto: é fundo. Atravessa a água, a pedra, o sono. Os internos param de cantar de uma vez. O Arauto grita com mil bocas e começa a se desmanchar. E o Dr. Ferraz se vira para vocês, branco, com o bisturi de prata na mão.
                        """, marca("sino_tocado"), acalma("1d2"), xp(50), combate = "e_ferraz"),
                    falha = out("""
                        O badalo escorrega, bate torto, e o sino solta um som rachado, feio, que não acorda ninguém. O Arauto vira para vocês os seus mil rostos. O doutor sorri. "Quase", ele diz.
                        """, combate = "e_arauto"),
                    palavras = listOf("sino", "badalo", "tocar", "encaixar", "badalar")),
                opcao("nome", "Dizer o nome verdadeiro, ao contrário, para a Porta", ARRISCAR, "Teste de Arcanismo. A boca não foi feita para esse som.",
                    requer = sabeONome, mostrarBloqueada = true,
                    teste = teste(Skill.ARCANISMO, 15, vantagemSe = any(classe("ocultista"), origem("bibliofilo"), origem("seminarista")), porque = "Você estudou como se diz o que não se diz"),
                    sucesso = out("""
                        "Nuuhn-lahT." A palavra sai da sua boca com gosto de sal e de sangue. Do outro lado da fresta, algo imenso suspira e vira de lado, como quem dorme e se ajeita. O Arauto perde metade da forma e desaba em água. O Dr. Ferraz grita "NÃO!", a primeira vez que alguém o ouve gritar, e avança sobre vocês com o bisturi de prata.
                        """, marca("nome_dito"), xp(50), combate = "e_ferraz"),
                    falha = out("""
                        O nome sai errado, ao contrário do contrário: um chamado. A Porta abre mais um palmo. Um som de ralo enche a caverna, e o Arauto, inteiro agora, se vira para vocês.
                        """, horror(14, "1d2", "1d6", "o nome dito errado"), combate = "e_arauto"),
                    palavras = listOf("nome", "dizer", "contrário", "thal", "nhuun")),
                opcao("acordar", "Correr pelo círculo acordando os internos, um por um", CONVERSAR, "Teste de Medicina. Sem o canto deles, o Arauto enfraquece.",
                    teste = teste(Skill.MEDICINA, 14, vantagemSe = flag("cantiga"), porque = "Vocês cantam a cantiga do Breu no ouvido de cada um"),
                    sucesso = out("""
                        Vocês correm pela água rasa, de interno em interno, sacudindo, chamando, cantando a cantiga do Breu de frente para trás. Um acorda. Dez. Trinta. O canto se desfaz, e o Arauto, sem as vozes que o seguram, encolhe e se desmancha pela metade. O doutor larga a regência e tira do colete o bisturi de prata.
                        """, relacao("asilo", 2), salvaLucio, acalma("1d2"), xp(40), combate = "e_ferraz"),
                    falha = out("Vocês sacodem, gritam, esbofeteiam. Os internos sorriem dormindo e cantam mais alto. O Arauto termina de se levantar, inteiro, e olha para vocês com todos os seus rostos.", combate = "e_arauto"),
                    palavras = listOf("acordar", "internos", "círculo", "pacientes", "despertar")),
                opcao("lutar", "Atacar o Dr. Ferraz antes que ele termine", LUTAR, "O Arauto vai defender quem o chama.",
                    combate = "e_arauto", sucesso = out("Vocês avançam pela água na direção do doutor. Atrás dele, a coisa feita de afogados termina de se erguer."),
                    palavras = listOf("atacar", "lutar", "ferraz", "doutor", "matar")),
                opcao("ficar", "Deitar diante da Porta e descer para o lado de lá, no lugar de todos", DECIDIR, "Alguém tem que ficar. Foi o que vocês mesmos escreveram. É um final.",
                    requer = alguemTemQueFicar, mostrarBloqueada = true,
                    sucesso = out("Um de vocês solta a mão dos outros, anda até a Porta, deita na água morna e fecha os olhos. 'Dessa vez vocês não me puxam de volta', diz. E desce.", salvaLucio, next = "fim_vigilia"),
                    palavras = listOf("ficar", "sacrifício", "deitar", "descer", "lado de lá")),
                opcao("afundar", "Deixar a água morna entrar", DECIDIR, "Só quem está quase perdido sente essa vontade. É um final.",
                    requer = delirio(2),
                    sucesso = out("É morno. É tão fácil. Vocês fecham os olhos e param de lutar contra o sono.", next = "fim_sonho"),
                    palavras = listOf("afundar", "água", "dormir", "desistir")),
                opcao("fugir", "Fugir pela rampa e pela escada, sem olhar para trás", DECIDIR, "Vocês vivem. O Breu, talvez não. É um final.",
                    sucesso = out("Vocês correm. Rampa acima, nave afora, escada acima, com a água subindo atrás, morna, cantando.", next = "fim_mare"),
                    palavras = listOf("fugir", "correr", "escada", "sair", "voltar")),
            ),
        ),
        Scene(
            "c3_silencio", 3, "A Porta entreaberta", "porta", "cena_porta_aberta",
            """
            O canto para. O que resta do Arauto escorre pela fresta da Porta. O Dr. Ferraz cai de joelhos na água rasa, rindo e chorando ao mesmo tempo. Os óculos dele estão quebrados. Os internos continuam dormindo.

            A Porta ainda está aberta um palmo. A luz verde pulsa no ritmo de uma respiração profunda. Algo está acordando do outro lado. Vocês têm pouco tempo para fechar a passagem.
            """.trimIndent(),
            aiBrief = "Depois de vencer o Arauto à força, a Porta continua entreaberta e o que dorme do outro lado começa a acordar. É preciso fechá-la: com o sino (se tiverem o badalo), com o nome ao contrário (se souberem), com alguém ficando do lado de lá, empurrando com o corpo ou fugindo.",
            choices = listOf(
                opcao("sino", "Encaixar o badalo no sino afogado e tocar", ARRISCAR, "Sem o Arauto, só falta força.",
                    requer = item("badalo"), mostrarBloqueada = true,
                    sucesso = out("O badalo entra no lugar como se nunca tivesse saído. Vocês puxam juntos. O sino toca uma vez, fundo, e o sono do mundo inteiro estremece.", marca("sino_tocado"), salvaLucio, next = "fim_despertar"),
                    palavras = listOf("sino", "badalo", "tocar")),
                opcao("nome", "Dizer o nome verdadeiro, ao contrário", ARRISCAR, "Teste de Arcanismo.",
                    requer = sabeONome, mostrarBloqueada = true,
                    teste = teste(Skill.ARCANISMO, 13, vantagemSe = any(classe("ocultista"), origem("bibliofilo"), origem("seminarista")), porque = "Você estudou como se diz o que não se diz"),
                    sucesso = out("'Nuuhn-lahT.' Do outro lado, a coisa imensa suspira, vira de lado e afunda de novo no sono. A Porta range e se fecha devagar, com o peso de uma montanha.", marca("nome_dito"), salvaLucio, next = "fim_despertar"),
                    falha = out("A palavra sai torta e a Porta estremece, mas não fecha. A luz verde pulsa mais rápido.", abala("1d3", Alvo.ATIVO)),
                    palavras = listOf("nome", "dizer", "contrário")),
                opcao("empurrar", "Empurrar a Porta com o corpo, todos juntos", ARRISCAR, "Teste de Atletismo, muito difícil.",
                    teste = teste(Skill.ATLETISMO, 16, vantagemSe = flag("lembraram"), porque = "Vocês já fizeram isso uma vez, em 1919"),
                    sucesso = out("Vocês encostam os ombros no bronze morno, como em 1919, e empurram. A Porta pesa como o mar inteiro. Ela se move um dedo. Dois. E fecha, com um som que vocês vão ouvir em todos os silêncios pelo resto da vida.", salvaLucio, next = "fim_despertar"),
                    falha = out("A Porta não se move. O bronze é morno e pulsa contra o rosto de vocês, como um peito. Do outro lado, algo ri.", abala("1d3", Alvo.TODOS)),
                    palavras = listOf("empurrar", "fechar", "porta", "força")),
                opcao("ficar", "Um de vocês desce para o lado de lá e segura a Porta", DECIDIR, "Alguém tem que ficar. É um final.",
                    sucesso = out("Um de vocês solta a mão dos outros, sorri, e entra pela fresta, para o lado de lá. A Porta se fecha atrás, devagar, sem pressa, como quem encosta a porta de um quarto de criança.", salvaLucio, next = "fim_vigilia"),
                    palavras = listOf("ficar", "sacrifício", "descer", "lado de lá")),
                opcao("fugir", "Fugir enquanto ainda dá", DECIDIR, "É um final.",
                    sucesso = out("Vocês correm, deixando a Porta aberta e o doutor rindo na água.", next = "fim_mare"),
                    palavras = listOf("fugir", "correr", "sair")),
            ),
        ),
        fim("fim_despertar", "O Sino que Acorda", "porta", "O sino tocou e todos acordaram.", "Final: o sino afogado tocou (ou a Porta foi fechada pelo nome ou à força); a vila e os internos acordam, a Porta se fecha, e os investigadores lembram de tudo."),
        fim("fim_vigilia", "A Vigília", "porta", "Alguém ficou do lado de lá.", "Final: um dos investigadores desceu para o lado de lá e segura a Porta para sempre."),
        fim("fim_mare", "Maré Alta", "travessia", "Vocês fugiram, e o Breu entrou no mar.", "Final: os investigadores fugiram; a Porta ficou aberta e a vila entrou no mar."),
        fim("fim_sonho", "Bom Dia, Turma de 1919", "asilo", "Era tudo um sonho, em 1919.", "Final de loucura: os investigadores acordam em 1919, pacientes do Dr. Ferraz, e tudo recomeça."),
        fim("fim_internados", "A Turma de 1926", "ala_leste", "Vocês foram internados.", "Final: capturados na Grande Sessão, os investigadores viram internos da Ala Leste, e a Porta abre um pouco mais a cada lua nova."),
    )
}
