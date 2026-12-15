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
            Vocês seguem a fila pela escada sob a capela. A água salgada cobre primeiro os pés, depois os joelhos.

            Ao fim da escada, vocês reconhecem a igreja do sonho. Há pessoas sentadas nos bancos, imóveis, com água até a cintura. Mais adiante, as velas dos pacientes iluminam o altar.
            """.trimIndent(),
            variants = listOf(
                flag("levados_sessao") to "No caminho até a escada, alguém soltou as últimas tiras das camisas de força. Vocês não viram o rosto de quem ajudou.",
                delirio(4) to "Quando a luz passa pelas marcas de mãos, você vê os dedos se mexerem. Ao iluminar o mesmo lugar outra vez, só encontra marcas na pedra.",
            ),
            aiBrief = "A escada em espiral sob o altar da capela desce para dentro da rocha. A água sobe a cada volta, as paredes estão marcadas de mãos, e lá embaixo a escada se abre na igreja colonial afundada, alagada até a cintura, onde os afogados esperam nos bancos.",
            onEnter = listOf(revela("fundo")),
            choices = listOf(
                opcao("esgueirar", "Passar pela lateral da igreja sem chamar atenção", FURTIVO, "Teste de Furtividade.",
                    teste = teste(Skill.FURTIVIDADE, 13),
                    sucesso = out("Vocês passam pelas colunas, com água até o peito. Os afogados continuam sentados, de frente para o altar. Nenhum deles percebe a passagem do grupo.", xp(25), next = "c3_igreja_afogada"),
                    falha = out("A lanterna escapa da sua mão e cai na água. Ao ouvir o barulho, os afogados se levantam dos bancos e vêm na direção de vocês.", combate = "e_afogados"),
                    palavras = listOf("esgueirar", "lateral", "escondido", "furtividade", "atravessar")),
                opcao("entrar", "Seguir pelo corredor central até o altar", LUTAR, "Os fiéis da igreja afogada vão se levantar.",
                    combate = "e_afogados", sucesso = out("Vocês descem o último degrau e entram na água, pelo corredor central, entre os bancos."),
                    palavras = listOf("entrar", "meio", "altar", "nave", "direto")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "A descida é lenta e úmida; cada passo faz eco."),
        ),
        Scene(
            "c3_igreja_afogada", 3, "A igreja que afundou", "fundo", "cena_igreja_afogada",
            """
            Vocês estão dentro da antiga igreja da ilha, que afundou em 1749. Ainda há ar sob o teto. Perto do altar, o sino da torre caída está tombado na água. Falta o badalo, a peça que bate no bronze para produzir o som.

            Os pacientes descem por uma rampa atrás do altar. Lá embaixo, Ferraz conta as pessoas que passam por ele.
            """.trimIndent(),
            variants = listOf(
                not(item("badalo")) to "Algo de bronze brilha no chão, entre os bancos. Pode ser a peça que falta no sino.",
                item("badalo") to "Vocês já encontraram o badalo. Agora podem recolocá-lo no sino.",
                flag("missa_rezada") to "Os afogados deixaram de se mover. O caminho até o altar está livre.",
                delirio(4) to "Você vê um padre diante do altar. Ele reza em latim. A cada palavra, grãos de areia caem da boca dele.",
            ),
            aiBrief = "A igreja colonial de 1702, afundada em 1749, num bolsão de ar sob a ilha: talha dourada com cracas, santos com algas, o sino caído na beira de um buraco de onde vem luz verde. A descrição atual indica onde está o badalo. A procissão desce pelo buraco até a Porta; Ferraz conta lá embaixo.",
            onEnter = listOf(revela("fundo")),
            choices = listOf(
                opcao("badalo", "Mergulhar e pegar a peça de bronze no chão da igreja", ARRISCAR, "Teste de Atletismo. Aconteça o que acontecer, você volta com ela.",
                    requer = not(item("badalo")),
                    teste = teste(Skill.ATLETISMO, 13, vantagemSe = origem("marinheiro"), porque = "Você nadou em mar pior"),
                    sucesso = out("""
                        Você mergulha e encontra o badalo de bronze entre ossos e moedas. Mesmo solto, ele vibra na sua mão. Agora vocês podem colocá-lo de volta no sino.
                        """, ganha("badalo"), xp(30)),
                    falha = out("""
                        Você encontra o badalo no fundo da água. Mãos frias agarram seu pulso e seu tornozelo. Você consegue voltar à superfície com o badalo, mas ainda treme. Há marcas roxas de dedos na sua pele.
                        """, ganha("badalo"), dano("1d6"), abala("1d3")),
                    palavras = listOf("badalo", "mergulhar", "bronze", "pegar", "chão")),
                opcao("missa", "Ouvir a missa do padre que aparece no altar", ARRISCAR, "Só quem delira vê o padre no púlpito. Custa Lucidez.",
                    requer = delirio(4),
                    sucesso = out("""
                        Durante a missa, o padre olha para você e pronuncia devagar o nome do ser que dorme atrás da Porta. Ele inverte os sons do nome para que a criatura continue dormindo. Você grava a pronúncia na memória.
                        """, pista("nome_verdadeiro"), abala("1d2"), xp(30)),
                    palavras = listOf("missa", "banco", "padre", "sentar", "púlpito")),
                opcao("descansar", "Recuperar o fôlego nos degraus do altar, fora d'água", DESCANSAR, "Descanso curto, uma vez.",
                    sucesso = out("Vocês descansam nos degraus secos do altar e dividem a água do cantil. A voz de Ferraz ainda vem da rampa. Ele continua contando.", descanso(false))),
                opcao("rampa", "Seguir os pacientes pela rampa até a caverna", MOVER, "A Porta está lá embaixo.",
                    sucesso = out("Vocês seguem a luz verde pela rampa. De repente, o cheiro de éter fica tão forte que a igreja desaparece de vista. Uma lembrança começa a voltar.", next = "c3_1919"),
                    palavras = listOf("descer", "rampa", "luz", "porta", "buraco")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "A igreja afogada guarda o badalo do sino e muitos mortos."),
        ),
        Scene(
            "c3_1919", 3, "Sessão 47", "fundo", "cena_1919",
            """
            Vocês estão revivendo a última sessão do tratamento, em junho de 1919. Naquela época, Ferraz ainda tinha o cabelo preto. Vocês estavam presos a macas, com pulseiras onde se lia "Sessão 47".

            Ferraz abriu o caderno. "Hoje vocês vão voltar à Porta. Quero que abram a passagem."

            Uma jovem freira segurou a mão de um de vocês. Era Celeste. O que vocês fizeram depois que o tratamento começou?
            """.trimIndent(),
            variants = listOf(
                flag("celeste_encontrada") to "Nessa lembrança, Celeste ainda está viva. Você sente o calor da mão dela.",
            ),
            aiBrief = "Uma lembrança que é também um sonho: os investigadores revivem a Sessão 47, em 1919, deitados em macas, jovens, com o Dr. Ferraz mais novo e a noviça Celeste. Eles precisam lembrar o que fizeram: desceram até a Porta e a fecharam, e um deles quase ficou do lado de lá.",
            onEnter = listOf(horror(13, "1", "1d4", "estar de volta a 1919")),
            choices = listOf(
                opcao("lembrar", "Tentar lembrar como terminou a sessão de 1919", ARRISCAR, "Teste de Intuição. Lembrar dói, mas devolve alguma coisa.",
                    teste = testeAtributo(Attr.INU, 13, vantagemSe = any(clue("fichas"), clue("promessa"), clue("paredes")), porque = "Vocês já leram e viram o bastante para encaixar as peças"),
                    sucesso = out("""
                        Na sessão 47, vocês desobedeceram a Ferraz. Em vez de abrir a Porta, tentaram fechá-la. Uma pessoa do grupo se ofereceu para segurá-la pelo outro lado. Os demais a puxaram de volta e ficou uma pequena abertura.

                        Antes que Ferraz apagasse as lembranças de vocês, Celeste prometeu chamar o grupo se a abertura aumentasse. Foi por isso que ela mandou as cartas.
                        """, pista("lembranca"), marca("lembraram"), marco("lembranca"), missao("q_1919", 1, QuestStatus.CONCLUIDA), acalma("1d4"), xp(50), next = "c3_porta"),
                    falha = out("""
                        Vocês se lembram de ter empurrado a Porta. Alguém gritou "Eu fico aqui!" e o grupo puxou essa pessoa de volta. A Porta ficou entreaberta. Vocês não conseguem lembrar quem se ofereceu para ficar.
                        """, pista("lembranca"), marco("lembranca"), missao("q_1919", 1, QuestStatus.CONCLUIDA), abala("1d3"), next = "c3_porta"),
                    palavras = listOf("lembrar", "sessão", "1919", "memória", "lembrança")),
                opcao("ficar", "Permanecer na lembrança de 1919 e desistir de voltar", DECIDIR, "Essa escolha encerra a campanha.",
                    requer = delirio(2),
                    sucesso = out("Vocês fecham os olhos. O som da água desaparece. Quando vocês os abrem de novo, ainda estão no asilo.", next = "fim_sonho"),
                    palavras = listOf("ficar", "1919", "desistir", "dormir")),
            ),
        ),
        Scene(
            "c3_porta", 3, "A Porta", "porta", "cena_porta",
            """
            A lembrança termina. É 1926 de novo. Vocês estão na caverna sob a igreja, diante da porta de bronze do sonho. Ela ainda está entreaberta.

            Ferraz conduz o canto dos pacientes adormecidos, como um maestro. A cada voz que se junta ao coro, a Porta se abre um pouco mais. Pela fresta, vocês ouvem a respiração de algo enorme.

            A água se ergue entre vocês e Ferraz. Rostos aparecem na onda. É o Arauto, uma criatura que protege o médico. Da rampa ainda dá para alcançar o sino da igreja.
            """.trimIndent(),
            variants = listOf(
                flag("lucio_salvo") to "Lúcio não está no círculo. Ele está seguro, longe daqui. Isso dá coragem.",
                all(noFlag("lucio_salvo"), flag("lucio_amigo")) to "No círculo, bem perto da Porta, Lúcio dorme com a vela apagada no peito.",
                delirio(4) to "Você sente que o ser atrás da Porta percebeu sua presença. Por um instante, ouve seu nome vindo da fresta.",
            ),
            aiBrief = "O clímax: a caverna de sal sob o mar, os sessenta internos dormindo em círculo, a Porta de bronze entreaberta e o Dr. Ferraz regendo a Grande Sessão. O Arauto do Fundo, feito dos afogados, está se formando. O sino afogado, sem badalo, está tombado ali perto. Opções: tocar o sino (com o badalo), dizer o nome ao contrário (se souberem), acordar os internos, lutar, alguém ficar do lado de lá, fugir, ou se deixar afundar.",
            onEnter = listOf(revela("porta"), marca("ferraz_revelado")),
            choices = listOf(
                opcao("sino", "Recolocar o badalo e tocar o sino da igreja", ARRISCAR, "Teste de Atletismo. O sino é enorme.",
                    requer = item("badalo"), mostrarBloqueada = true,
                    teste = teste(Skill.ATLETISMO, 13, vantagemSe = any(flag("lembraram"), flag("missa_rezada")), porque = "Vocês se lembram de como usar o sino"),
                    sucesso = out("""
                        Vocês encaixam o badalo e puxam o sino juntos. Assim que ele toca, os pacientes param de cantar. O corpo do Arauto começa a se desfazer.

                        O Dr. Ferraz se vira para vocês com um bisturi na mão.
                        """, marca("sino_tocado"), acalma("1d2"), xp(50), combate = "e_ferraz"),
                    falha = out("""
                        O badalo bate de raspão. O som sai fraco e os pacientes continuam dormindo. Sem perder a força, o Arauto se volta contra vocês.
                        """, combate = "e_arauto"),
                    palavras = listOf("sino", "badalo", "tocar", "encaixar", "badalar")),
                opcao("nome", "Dizer o nome da criatura de trás para a frente", ARRISCAR, "Teste de Arcanismo. Se acertar a pronúncia, você enfraquece o Arauto.",
                    requer = sabeONome, mostrarBloqueada = true,
                    teste = teste(Skill.ARCANISMO, 15, vantagemSe = any(classe("ocultista"), origem("bibliofilo"), origem("seminarista")), porque = "Você já estudou a pronúncia de nomes antigos"),
                    sucesso = out("""
                        Você diz o nome de trás para a frente. A respiração atrás da Porta fica lenta. A criatura voltou a dormir.

                        O Arauto perde parte do corpo e a água cai no chão. Ferraz interrompe o canto e avança com o bisturi.
                        """, marca("nome_dito"), xp(50), combate = "e_ferraz"),
                    falha = out("""
                        Você troca duas sílabas. Em vez de acalmar a criatura, o som chama a atenção dela. A Porta se abre mais um palmo. O Arauto ganha força e avança.
                        """, horror(14, "1d2", "1d6", "o nome dito errado"), combate = "e_arauto"),
                    palavras = listOf("nome", "dizer", "contrário", "thal", "nhuun")),
                opcao("acordar", "Acordar os pacientes para interromper o canto", CONVERSAR, "Teste de Medicina. Sem o canto deles, o Arauto enfraquece.",
                    teste = teste(Skill.MEDICINA, 14, vantagemSe = flag("cantiga"), porque = "Vocês cantam a cantiga do Breu no ouvido de cada um"),
                    sucesso = out("""
                        Vocês chamam os pacientes pelo nome e os ajudam a levantar. A cada pessoa que acorda, o canto fica mais fraco. O Arauto perde metade do corpo. Ferraz para de reger e tira o bisturi do bolso.
                        """, relacao("asilo", 2), salvaLucio, acalma("1d2"), xp(40), combate = "e_ferraz"),
                    falha = out("Mesmo quando vocês os sacodem, os pacientes não acordam. O canto aumenta e o Arauto se ergue com força total.", combate = "e_arauto"),
                    palavras = listOf("acordar", "internos", "círculo", "pacientes", "despertar")),
                opcao("lutar", "Atacar Ferraz antes que ele termine a sessão", LUTAR, "O Arauto vai defender quem o chama.",
                    combate = "e_arauto", sucesso = out("Vocês avançam na direção do médico. O Arauto se coloca entre vocês e Ferraz."),
                    palavras = listOf("atacar", "lutar", "ferraz", "doutor", "matar")),
                opcao("ficar", "Uma pessoa atravessa a Porta e a segura pelo outro lado", DECIDIR, "A pessoa que atravessar não poderá voltar. Essa escolha encerra a campanha.",
                    requer = alguemTemQueFicar, mostrarBloqueada = true,
                    sucesso = out("Uma pessoa do grupo decide atravessar a Porta. Antes de passar, ela pede aos demais que não a puxem de volta. Assim que segura a Porta pelo outro lado, a abertura se fecha.", salvaLucio, next = "fim_vigilia"),
                    palavras = listOf("ficar", "sacrifício", "deitar", "descer", "lado de lá")),
                opcao("afundar", "Ceder ao sono e abandonar a tentativa de fechar a Porta", DECIDIR, "Essa escolha encerra a campanha.",
                    requer = delirio(2),
                    sucesso = out("Vocês cedem ao sono. O barulho do mar dá lugar à voz de Ferraz, como na sessão de 1919.", next = "fim_sonho"),
                    palavras = listOf("afundar", "água", "dormir", "desistir")),
                opcao("fugir", "Fugir da ilha e deixar a Porta aberta", DECIDIR, "Vocês vivem. O Breu, talvez não. É um final.",
                    sucesso = out("Vocês sobem a rampa, atravessam a igreja e correm escada acima. A água sobe atrás de vocês.", next = "fim_mare"),
                    palavras = listOf("fugir", "correr", "escada", "sair", "voltar")),
            ),
        ),
        Scene(
            "c3_silencio", 3, "A Porta entreaberta", "porta", "cena_porta_aberta",
            """
            Os pacientes pararam de cantar. A água que formava o Arauto escorre pela fresta da Porta. Ferraz está de joelhos e já não consegue impedir vocês.

            Mesmo sem o canto, a Porta continua entreaberta. A respiração do outro lado fica mais forte. Se quiserem impedir que a criatura acorde, precisam fechar a passagem agora.
            """.trimIndent(),
            aiBrief = "Depois de vencer o Arauto à força, a Porta continua entreaberta e o que dorme do outro lado começa a acordar. É preciso fechá-la: com o sino (se tiverem o badalo), com o nome ao contrário (se souberem), com alguém ficando do lado de lá, empurrando com o corpo ou fugindo.",
            choices = listOf(
                opcao("sino", "Recolocar o badalo e tocar o sino da igreja", ARRISCAR, "O som do sino pode acordar os pacientes e fechar a Porta.",
                    requer = item("badalo"), mostrarBloqueada = true,
                    sucesso = out("Vocês prendem o badalo e balançam o sino. O som ecoa na caverna. Os pacientes abrem os olhos e a Porta se fecha.", marca("sino_tocado"), salvaLucio, next = "fim_despertar"),
                    palavras = listOf("sino", "badalo", "tocar")),
                opcao("nome", "Dizer o nome da criatura de trás para a frente", ARRISCAR, "Teste de Arcanismo.",
                    requer = sabeONome, mostrarBloqueada = true,
                    teste = teste(Skill.ARCANISMO, 13, vantagemSe = any(classe("ocultista"), origem("bibliofilo"), origem("seminarista")), porque = "Você já estudou a pronúncia de nomes antigos"),
                    sucesso = out("Você pronuncia o nome ao contrário. A respiração da criatura fica mais lenta. Enquanto ela volta a dormir, a Porta se fecha.", marca("nome_dito"), salvaLucio, next = "fim_despertar"),
                    falha = out("Você erra a pronúncia. A Porta treme, mas continua aberta. Ainda dá para tentar outro caminho.", abala("1d3", Alvo.ATIVO)),
                    palavras = listOf("nome", "dizer", "contrário")),
                opcao("empurrar", "Empurrar a Porta até fechar", ARRISCAR, "Teste de Atletismo, muito difícil.",
                    teste = teste(Skill.ATLETISMO, 16, vantagemSe = flag("lembraram"), porque = "Vocês já fizeram isso uma vez, em 1919"),
                    sucesso = out("Vocês apoiam os ombros no bronze e empurram juntos. A Porta se move aos poucos até encaixar na parede. A luz verde desaparece.", salvaLucio, next = "fim_despertar"),
                    falha = out("Mesmo com o esforço do grupo, a Porta não se move. Vocês ouvem uma risada do outro lado.", abala("1d3", Alvo.TODOS)),
                    palavras = listOf("empurrar", "fechar", "porta", "força")),
                opcao("ficar", "Uma pessoa atravessa a Porta e a segura pelo outro lado", DECIDIR, "Quem atravessar não poderá voltar. Essa escolha encerra a campanha.",
                    sucesso = out("Uma pessoa do grupo atravessa a abertura e puxa a Porta por dentro. A luz verde desaparece. A pessoa que atravessou fica presa do outro lado.", salvaLucio, next = "fim_vigilia"),
                    palavras = listOf("ficar", "sacrifício", "descer", "lado de lá")),
                opcao("fugir", "Voltar ao barco sem fechar a Porta", DECIDIR, "É um final.",
                    sucesso = out("Vocês sobem a escada em direção ao cais. A Porta continua aberta.", next = "fim_mare"),
                    palavras = listOf("fugir", "correr", "sair")),
            ),
        ),
        fim("fim_despertar", "O despertar", "porta", "A Porta se fechou e os pacientes acordaram.", "Final: o sino afogado tocou (ou a Porta foi fechada pelo nome ou à força); a vila e os internos acordam, a Porta se fecha, e os investigadores lembram de tudo."),
        fim("fim_vigilia", "A Vigília", "porta", "Alguém ficou do lado de lá.", "Final: um dos investigadores desceu para o lado de lá e segura a Porta para sempre."),
        fim("fim_mare", "Maré Alta", "travessia", "Vocês fugiram. Os moradores do Breu continuam entrando no mar enquanto dormem.", "Final: os investigadores fugiram; a Porta ficou aberta e a vila entrou no mar."),
        fim("fim_sonho", "Bom Dia, Turma de 1919", "asilo", "Era tudo um sonho, em 1919.", "Final de loucura: os investigadores acordam em 1919, pacientes do Dr. Ferraz, e tudo recomeça."),
        fim("fim_internados", "A Turma de 1926", "ala_leste", "Vocês foram internados.", "Final: capturados na Grande Sessão, os investigadores viram internos da Ala Leste, e a Porta abre um pouco mais a cada lua nova."),
    )
}
