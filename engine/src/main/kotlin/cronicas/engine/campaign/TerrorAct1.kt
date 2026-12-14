package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

/** Ato I — A Vila que Não Dorme: Sant'Ana do Breu, na véspera da lua nova. */
object TerrorAct1 {
    private val explorouAVila = Cond.CountAtLeast(2, listOf(visited("c1_igreja"), visited("c1_cemiterio"), visited("c1_cais")))

    val scenes = listOf(
        Scene(
            "c1_chegada", 1, "A última jardineira", "estacao", "cena_chegada",
            """
            A jardineira para de repente, com um tranco, no fim da estrada de terra. O motorista não desliga o motor. Não olha para trás. "Sant'Ana do Breu", ele diz, e abre a porta antes de vocês levantarem.

            Lá fora chove fino e frio, de lado, com cheiro de sal e de peixe podre. Um lampião de querosene balança no poste do ponto. Lá embaixo, a vila: casas caiadas descascando, uma igreja branca, um cais de madeira escura. E, do outro lado do canal, na ilha de pedra negra, um casarão de três andares com uma única janela acesa.

            Vocês não se conhecem. Mas cada um de vocês tem, no bolso do casaco, a mesma carta, na mesma letra apressada, no mesmo papel úmido: "Venham ao Breu antes da lua nova. Ele sabe o nome de vocês. Vocês prometeram. — Irmã Celeste, Asilo Santa Clara do Mar."

            A lua nova é amanhã.
            """.trimIndent(),
            variants = listOf(
                delirio(4) to "A janela acesa na ilha pisca. Você tem certeza: ela piscou na hora em que você olhou.",
            ),
            aiBrief = "Chegada à vila pesqueira de Sant'Ana do Breu, em 1926, numa noite de chuva fina, na véspera da lua nova. O motorista da jardineira quer ir embora depressa. Os investigadores não se conhecem, mas todos têm a mesma carta de Irmã Celeste. Do outro lado do canal, o asilo na ilha, com uma janela acesa.",
            onEnter = listOf(revela("estacao"), revela("pensao"), marco("chegada"), missao("q_carta", 0), pista("carta"), ganha("carta_celeste")),
            choices = listOf(
                opcao("carta", "Reler a carta à luz do lampião", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 11),
                    sucesso = out("""
                        O carimbo do correio é de Sant'Ana do Breu, de três semanas atrás: todas as cartas foram postadas no mesmo dia, às 3h33 da madrugada. O correio da vila fecha às cinco da tarde. E tem mais uma coisa: a tinta. Depois de três semanas, ela ainda borra quando você passa o dedo. Como se tivesse acabado de ser escrita.
                        """, pista("carimbo"), xp(10)),
                    falha = out("O carimbo diz Sant'Ana do Breu, três semanas atrás, 3h33. Alguém carimbou uma carta de madrugada. Você guarda o papel e limpa os dedos na calça: a tinta borrou.", pista("carimbo")),
                    palavras = listOf("carta", "reler", "ler", "carimbo", "lampião")),
                opcao("motorista", "Perguntar ao motorista por que tanta pressa", CONVERSAR, "Teste de Persuasão.",
                    teste = teste(Skill.PERSUASAO, 10),
                    sucesso = out("""
                        O motorista segura o volante com as duas mãos. "Ninguém dorme no Breu na lua nova, moço. Quem dorme, anda. E quem anda, vai pro mar." Ele finalmente olha para vocês pelo retrovisor, e o rosto dele muda. "Eu já não trouxe vocês aqui uma vez? Não... não. Esquece. Boa noite." A jardineira some na chuva antes de vocês fecharem a boca.
                        """, xp(10)),
                    falha = out("'Boa noite', diz o motorista, e arranca com a porta ainda aberta."),
                    palavras = listOf("motorista", "pressa", "perguntar", "jardineira", "ônibus")),
                opcao("ilha", "Olhar a janela acesa do outro lado do canal", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12, vantagemSe = origem("breu"), porque = "Você nasceu aqui e conhece essa ilha"),
                    sucesso = out("""
                        A luz da janela pisca. Três vezes. Pausa. Três vezes. Pausa. Três vezes, três vezes. Três e trinta e três. Por um segundo, contra a luz, há uma silhueta de mulher, de véu, com a mão espalmada no vidro. Depois a luz se apaga, e a ilha inteira some no escuro.
                        """, horror(10, "0", "1", "a janela que pisca"), xp(10)),
                    falha = out("A chuva embaça tudo. A janela acesa parece uma vela num quarto muito longe."),
                    palavras = listOf("ilha", "janela", "asilo", "luz", "olhar", "canal")),
                ir("ir_pensao", "Descer até a Pensão Iracema", "c1_pensao", dica = "O endereço está no verso da carta.", palavras = listOf("pensão", "pensao", "iracema", "descer", "dormir", "hospedagem")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Observar a vila e a ilha pode render detalhes inquietantes."),
        ),
        Scene(
            "c1_pensao", 1, "Pensão Iracema", "pensao", "cena_pensao",
            """
            A Pensão Iracema é um sobrado azul de janelas verdes, com o reboco caindo em placas. Lá dentro cheira a peixe frito, alfazema e mofo. Na sala, um relógio de pêndulo parado às 3h33. Uma senhora miúda de coque branco e xale preto espera vocês atrás do balcão, como se soubesse a hora exata em que iam chegar. Ela cantarola, baixinho, uma cantiga que vocês não conhecem e que, ainda assim, parece familiar.

            "Boa noite, meus filhos. Os quartos de vocês estão prontos." Sobre o balcão, enfileiradas, há chaves de latão antigas. Cada uma tem uma plaquinha com um nome gravado. Os nomes de vocês.
            """.trimIndent(),
            variants = listOf(
                visited("c1_igreja") to "Dona Iracema não canta mais quando vocês passam. Ela segura o terço com força e reza baixo.",
                delirio(4) to "Por um instante, o rosto de Dona Iracema escorre, como tinta numa parede molhada. Você pisca. Ela está sorrindo. Ela sempre esteve sorrindo.",
            ),
            aiBrief = "A Pensão Iracema, sobrado azul descascado. Dona Iracema, dona da pensão, já esperava os investigadores e tem chaves antigas com os nomes deles gravados. Cantarola a cantiga do Breu sem parar. No quarto dos fundos está o filho dela, Tião, que voltou do mar errado.",
            npcs = listOf("iracema"),
            onEnter = listOf(revela("pensao"), revela("largo"), conhece("iracema")),
            choices = listOf(
                opcao("chaves", "Examinar as chaves com os seus nomes", INVESTIGAR, "Sem teste; o que vocês veem pode abalar.",
                    sucesso = out("""
                        As plaquinhas são velhas, de latão gasto pelo uso, e os nomes foram gravados à mão, com capricho. Embaixo de cada nome, quase apagada, uma data: junho de 1919. Dona Iracema percebe o olhar de vocês. "Foi a irmã que encomendou, meu filho. Faz tempo. Ela disse que vocês iam voltar."
                        """, horror(10, "0", "1", "as chaves com os seus nomes"), xp(10)),
                    palavras = listOf("chaves", "nomes", "plaquinhas", "examinar", "balcão")),
                opcao("jantar", "Aceitar o caldo de peixe de Dona Iracema", CONVERSAR, "Descanso curto. Ela canta enquanto vocês comem.",
                    sucesso = out("""
                        O caldo é quente, grosso, salgado demais. Dona Iracema senta com vocês e canta, baixinho, olhando pela janela para o mar: "Dorme, dorme, sem descer, que lá embaixo tem quem quer. Dorme, dorme, sem sonhar, que quem sonha vai pro mar." Vocês sabem a letra. Vocês sabem a letra inteira, e nenhum de vocês sabe de onde.
                        """, marca("cantiga"), acalma("1"), descanso(false)),
                    palavras = listOf("caldo", "jantar", "comer", "sopa", "cantiga")),
                ir("ir_largo", "Sair para o Largo da Matriz", "c1_largo", dica = "A igreja, o cemitério e o cais ficam a poucos passos.", palavras = listOf("largo", "sair", "rua", "praça", "matriz", "vila")),
                ir("dormir", "Subir para os quartos e tentar dormir", "c1_pensao_noite", requer = explorouAVila,
                    dica = "Antes, vale conhecer a vila: igreja, cemitério ou cais.", palavras = listOf("dormir", "quarto", "subir", "deitar", "noite")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Conversas na pensão podem revelar boatos sobre os sonâmbulos e o asilo."),
        ),
        Scene(
            "c1_largo", 1, "O Largo da Matriz", "largo", "cena_largo",
            """
            O largo é um quadrado de areia molhada diante da igreja, com um coreto torto e bancos de pedra. Não há ninguém na rua, mas há gente em todas as janelas, de luz apagada, olhando. Uma beata de véu preto reza o terço sentada nos degraus da igreja, embora não seja hora de missa nenhuma.

            No chão do coreto, alguém desenhou a giz, muitas vezes, a mesma coisa: uma porta. Portas grandes, pequenas, tortas, sempre fechadas, sempre com alguma coisa escrita embaixo que a chuva já apagou.

            Ao norte, a igreja branca e o morro do cemitério. Ao sul, o cais e o cheiro do mar.
            """.trimIndent(),
            variants = listOf(
                flag("obitos_vistos") to "As pessoas nas janelas se afastam quando vocês passam. Alguém fecha uma veneziana com força.",
                delirio(4) to "Uma das portas de giz, a maior, está entreaberta. Você não sabe como um desenho pode estar entreaberto. Mas está.",
            ),
            aiBrief = "Largo de areia diante da igreja de Sant'Ana, com um coreto coberto de desenhos de portas a giz. Moradores olham pelas janelas apagadas. Uma beata reza nos degraus da igreja. Daqui se vai à igreja, ao cemitério da encosta, ao cais e de volta à pensão.",
            onEnter = listOf(revela("largo"), revela("igreja"), revela("cemiterio"), revela("cais")),
            choices = listOf(
                ir("ir_igreja", "Entrar na Igreja de Sant'Ana", "c1_igreja", palavras = listOf("igreja", "padre", "matriz", "sino")),
                ir("ir_cemiterio", "Subir o morro do cemitério", "c1_cemiterio", palavras = listOf("cemitério", "cemiterio", "morro", "túmulos", "cruzes")),
                ir("ir_cais", "Descer até o cais dos pescadores", "c1_cais", palavras = listOf("cais", "barco", "pescadores", "barqueiro", "mar")),
                ir("ir_pensao", "Voltar à Pensão Iracema", "c1_pensao", palavras = listOf("pensão", "pensao", "voltar", "iracema")),
                opcao("beata", "Sentar ao lado da beata que reza nos degraus", CONVERSAR, "Teste de Perspicácia.",
                    teste = teste(Skill.PERSPICACIA, 11, vantagemSe = origem("breu"), porque = "Ela reconhece o sotaque da terra"),
                    sucesso = out("""
                        A beata não para de passar as contas. "A gente reza pra não dormir, meu filho. Quem dorme, anda. O sino chama às três e trinta e três e a gente desce pra praia, de olho aberto, e entra na água. Uns voltam. A maioria não." Ela segura o pulso de você com a mão gelada. "O sino toca sozinho desde a quaresma. Ninguém sobe lá. Ninguém."
                        """, pista("sino_sozinho"), relacao("vila", 1), xp(10)),
                    falha = out("A beata não responde. Só reza mais rápido, olhando para o mar."),
                    palavras = listOf("beata", "velha", "terço", "rezar", "senhora")),
                opcao("coreto", "Examinar os desenhos de portas no coreto", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 11),
                    sucesso = out("""
                        São desenhos de criança, quase todos. Mas por baixo dos mais recentes há outros, mais antigos, gravados a prego na madeira do piso, de anos atrás. As mesmas portas. E embaixo de uma delas, gravado fundo, ainda legível: "NÃO ESQUEÇA". A letra é estranhamente parecida com a sua.
                        """, horror(11, "0", "1", "a letra no coreto"), xp(15)),
                    falha = out("Portas e mais portas a giz, borradas pela chuva. Crianças desenham coisas estranhas em vilas estranhas."),
                    palavras = listOf("coreto", "desenhos", "portas", "giz", "chão")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Moradores assustados podem falar dos sonâmbulos se abordados com cuidado."),
        ),
        Scene(
            "c1_igreja", 1, "A Igreja de Sant'Ana", "igreja", "cena_igreja",
            """
            A igreja é fria e cheira a cera velha e a maresia. As imagens dos santos estão cobertas com panos roxos, como na quaresma, embora a quaresma tenha acabado há dois meses. No chão, perto da pia batista, uma poça de água salgada que ninguém secou.

            Um padre magro, de batina manchada e barba por fazer, está sentado no primeiro banco com uma garrafa de cachaça entre os pés. Ele não se levanta. "Os forasteiros da Irmã Celeste", ele diz, sem perguntar. "Sentem. Ou não sentem. Deus está ocupado no Breu."

            Na sacristia, atrás de uma porta entreaberta, uma estante com os livros de registro da paróquia: batismos, casamentos, óbitos.
            """.trimIndent(),
            variants = listOf(
                flag("obitos_vistos") to "O padre evita olhar para vocês. Na estante da sacristia falta um livro.",
                delirio(4) to "Debaixo dos panos roxos, os santos viraram a cabeça. Todos estão olhando para a porta. Para o mar.",
            ),
            aiBrief = "Igreja colonial de Sant'Ana, fria, com os santos cobertos de roxo e uma poça de água salgada perto da pia batismal. Padre Elias Montenegro bebe no primeiro banco. Na sacristia ficam os livros de registro, incluindo o de óbitos de 1919. O sino da torre toca sozinho às 3h33.",
            npcs = listOf("elias"),
            onEnter = listOf(revela("igreja"), conhece("elias")),
            choices = listOf(
                opcao("livro", "Pedir ao padre para ver o livro de óbitos de 1919", CONVERSAR, "Teste de Persuasão. O padre não quer mostrar.",
                    teste = teste(Skill.PERSUASAO, 12, vantagemSe = any(origem("seminarista"), origem("herdeiro"), classe("religioso")), porque = "Você sabe falar com padres"),
                    sucesso = out("""
                        O padre fecha os olhos, bebe um gole longo e vai buscar o livro. Ele abre na última semana de junho de 1919 e vira para vocês sem olhar. "Febre do asilo", está escrito trinta e uma vezes, na letra dele. E ali, no meio dos mortos, com data, hora e causa, estão os nomes de vocês. Todos. Vocês morreram em 1919.

                        "Eu assinei sem ver os corpos", diz o padre. "O doutor mandou os caixões lacrados." Ele arranca a página com um puxão e põe na mão de vocês. "Levem. Eu não quero mais isso na minha igreja."
                        """, pista("obitos"), ganha("registro_1919"), marca("obitos_vistos"), marco("obitos"), missao("q_1919", 0), relacao("vila", 1),
                        horror(13, "1", "1d6", "os próprios nomes entre os mortos"), xp(25)),
                    falha = out("'Os mortos são de Deus e do livro', diz o padre, e põe a garrafa no colo. 'Não são de forasteiro.' Os olhos dele vão até a sacristia, e voltam depressa."),
                    palavras = listOf("livro", "óbitos", "obitos", "registro", "1919", "mortos")),
                opcao("sacristia", "Entrar escondido na sacristia e procurar o livro de óbitos", FURTIVO, "Teste de Furtividade.",
                    requer = all(Cond.Used("c1_igreja", "livro"), noFlag("obitos_vistos")),
                    teste = teste(Skill.FURTIVIDADE, 11),
                    sucesso = out("""
                        Enquanto o padre cochila, vocês entram na sacristia e acham o livro de 1919. Última semana de junho: "febre do asilo", trinta e uma vezes. E no meio dos mortos, com data, hora e causa, os nomes de vocês. Todos. Vocês morreram em 1919. Vocês arrancam a página com as mãos tremendo.
                        """, pista("obitos"), ganha("registro_1919"), marca("obitos_vistos"), marco("obitos"), missao("q_1919", 0),
                        horror(13, "1", "1d6", "os próprios nomes entre os mortos"), xp(25)),
                    falha = out("""
                        O assoalho range. "Ladrões na casa de Deus", diz o padre, sem se levantar. "Levem o livro. Leiam. Depois não digam que eu não avisei." Ele joga o livro aberto no chão da nave. Na última semana de junho de 1919, entre os mortos da febre do asilo: os nomes de vocês.
                        """, pista("obitos"), ganha("registro_1919"), marca("obitos_vistos"), marco("obitos"), missao("q_1919", 0), relacao("vila", -1),
                        horror(14, "1", "1d6", "os próprios nomes entre os mortos")),
                    palavras = listOf("sacristia", "escondido", "roubar", "livro")),
                opcao("torre", "Subir a escada da torre do sino", ARRISCAR, "Teste de Atletismo. A escada é podre.",
                    teste = teste(Skill.ATLETISMO, 11),
                    sucesso = out("""
                        No alto da torre o vento corta. O sino é grande, de bronze esverdeado, e está molhado: água salgada escorre pela boca dele e pinga lá embaixo. Dentro, grudadas no bronze, há cracas, como no casco de um barco que passou anos no fundo. Da janela da torre se vê a ilha. No telhado do asilo, alguém de véu acena devagar. Acena para vocês.
                        """, pista("sino_sozinho"), horror(11, "0", "1d2", "o sino molhado de mar"), xp(15)),
                    falha = out("Um degrau quebra sob o seu pé e você fica pendurado no escuro, com o coração na boca, até conseguir voltar. Lá em cima, o sino balança uma vez, sozinho, sem tocar.", dano("1d4")),
                    palavras = listOf("torre", "sino", "subir", "escada")),
                opcao("rezar", "Sentar num banco e rezar em silêncio", DESCANSAR, "Recupera um pouco de Lucidez, uma vez.",
                    sucesso = out("O silêncio da igreja é pesado, mas é silêncio. Por alguns minutos, ninguém está chamando o nome de vocês.", acalma("1d2"))),
                ir("ir_largo", "Voltar ao largo", "c1_largo", palavras = listOf("sair", "largo", "voltar")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "O padre sabe muito sobre 1919 e sobre a igreja afundada, mas só fala com quem tem paciência."),
        ),
        Scene(
            "c1_cemiterio", 1, "O Cemitério da Encosta", "cemiterio", "cena_cemiterio",
            """
            O cemitério sobe o morro em degraus de terra, com cruzes tortas de madeira e túmulos de azulejo português comidos pelo sal. Todas as cruzes estão viradas para o mar, como gente esperando um barco.

            Num canto, separadas das outras, trinta e uma cruzes iguais, sem nome, só com a inscrição "Febre, 1919". A terra sobre elas afundou, como se os caixões tivessem cedido por dentro.

            Perto do portão, uma cruz nova, de madeira ainda clara, com flores do campo murchas.
            """.trimIndent(),
            variants = listOf(
                delirio(4) to "Você ouve, muito baixinho, alguém cantando a cantiga do Breu debaixo da terra. A voz vem de uma das trinta e uma covas.",
            ),
            aiBrief = "Cemitério no morro, de frente para o mar, com cruzes viradas para a água. Trinta e uma covas iguais da 'febre de 1919', afundadas. Uma cruz nova: 'Irmã Celeste do Mar, 1901–1926', enterrada sem corpo há três semanas.",
            onEnter = listOf(revela("cemiterio")),
            choices = listOf(
                opcao("cruz", "Ler a cruz nova perto do portão", INVESTIGAR, "Sem teste.",
                    sucesso = out("""
                        "Irmã Celeste do Mar. 1901–1926. Que o mar a devolva." A data da morte é de três semanas atrás. A terra não foi remexida: a cova é rasa e está vazia, só uma cruz e flores. Vocês tiram as cartas do bolso. Foram postadas no mesmo dia. Às 3h33. Ela escreveu para vocês no dia em que morreu. Ou depois.
                        """, pista("tumulo_celeste"), missao("q_celeste", 0), horror(12, "0", "1d3", "a data no túmulo"), xp(15)),
                    palavras = listOf("cruz", "nova", "celeste", "túmulo", "ler")),
                opcao("covas", "Examinar as covas afundadas de 1919", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 12, vantagemSe = origem("estudante"), porque = "Você já viu covas antes, por dentro"),
                    sucesso = out("""
                        Numa das covas, a terra cedeu tanto que a tampa do caixão aparece, podre. Vocês afastam a madeira. Não há ossos. O caixão está cheio de areia molhada, conchas e algas, e no meio da areia, um pente de osso, uma medalha, um botão de camisola de hospital. A areia está úmida, embora não chova aqui em cima desde a tarde. E está quente.
                        """, pista("febre_1919"), horror(12, "0", "1d3", "os caixões cheios de mar"), xp(20)),
                    falha = out("A terra das covas é úmida e cheira a mar, não a terra. Vocês não têm coragem de cavar mais."),
                    palavras = listOf("covas", "1919", "febre", "caixão", "cavar", "examinar")),
                opcao("cova_aberta", "Deitar na cova afundada (só você ouve alguém chamando lá de baixo)", ARRISCAR, "Só quem delira vê esta opção. Custa Lucidez, mas mostra a verdade.",
                    requer = delirio(4),
                    sucesso = out("""
                        Você deita na terra fria e fecha os olhos, e a terra é água. Você afunda devagar, através da cova, através do morro, até ver: uma igreja inteira no fundo do mar, de torre quebrada, com gente sentada nos bancos. Debaixo da igreja, uma porta de bronze do tamanho de um navio. Alguém puxa você pelo colarinho. Você está de volta ao morro, cuspindo areia.
                        """, pista("igreja_afundada"), abala("1d2"), xp(20)),
                    palavras = listOf("deitar", "cova", "chamado")),
                ir("ir_largo", "Descer de volta ao largo", "c1_largo", palavras = listOf("descer", "largo", "voltar")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "O cemitério guarda os mortos de 1919 e os túmulos sem corpo dos que entraram no mar."),
        ),
        Scene(
            "c1_cais", 1, "O Cais dos Pescadores", "cais", "cena_cais",
            """
            O trapiche de madeira escura avança sobre a água preta, gemendo a cada onda. Canoas viradas na areia, redes estendidas que ninguém recolheu, um cheiro forte de óleo de peixe. No fim do trapiche, um único barco a motor, pintado de branco, e um velho sentado na proa fumando um cachimbo de fornilho virado para baixo.

            A água bate nos pilares do cais com um barulho de boca. Do outro lado do canal, meia légua de escuro, a ilha.
            """.trimIndent(),
            variants = listOf(
                flag("arrais_aceita") to "Mestre Arrais já preparou o barco. 'Hoje de madrugada, na maré cheia', ele lembra.",
                delirio(4) to "Debaixo do trapiche, entre os pilares, há rostos na água. Muitos. Eles não respiram, porque não precisam.",
            ),
            aiBrief = "Cais de madeira podre sobre a água escura. Mestre Joaquim Arrais, velho barqueiro de olho leitoso, é o único que atravessa para a ilha, e só de noite, na maré cheia. Ele lembra de ter levado os investigadores para lá em 1919.",
            npcs = listOf("arrais"),
            onEnter = listOf(revela("cais"), conhece("arrais")),
            choices = listOf(
                opcao("pagar", "Pagar adiantado a viagem de volta, como ele pede", DECIDIR, "Custa 10 mil-réis.",
                    sucesso = out("""
                        Arrais conta as notas com cuidado, uma por uma, e guarda no bolso da camisa, junto do peito. "Quem paga a volta, volta", ele diz. "Em 1919 ninguém pagou."
                        """, ouro(-10), marca("arrais_pago"), marca("arrais_aceita"), relacao("vila", 1)),
                    palavras = listOf("pagar", "volta", "dinheiro", "viagem")),
                opcao("convencer", "Convencer Arrais a levar vocês sem cobrar", CONVERSAR, "Teste de Persuasão.",
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = any(origem("marinheiro"), origem("breu")), porque = "Gente do mar entende gente do mar"),
                    sucesso = out("O velho cospe na água. 'Eu devo isso a vocês. Hoje de madrugada, na maré cheia. Mas a volta... a volta eu não garanto.'", marca("arrais_aceita"), xp(10)),
                    falha = out("'Sem pagar a volta, ninguém atravessa no meu barco', diz Arrais, e vira o rosto para o mar."),
                    palavras = listOf("convencer", "levar", "atravessar", "barco", "ilha")),
                opcao("agua", "Olhar a água entre os pilares do trapiche", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12),
                    sucesso = out("""
                        A água entre os pilares é transparente demais para um mar de inverno. Lá embaixo, a três braças, há uma rua. Uma rua de pedra, com casas, no fundo do canal, e luzinhas verdes acesas nas janelas. "Não olha muito", diz Arrais sem se virar. "Quem olha muito, desce."
                        """, pista("igreja_afundada"), horror(12, "0", "1d2", "a rua no fundo do mar"), xp(15)),
                    falha = out("Só água preta e o reflexo da lua que não existe. Lua nova. De onde vem esse reflexo?", abala("1")),
                    palavras = listOf("água", "agua", "olhar", "pilares", "fundo")),
                ir("ir_largo", "Voltar ao largo", "c1_largo", palavras = listOf("voltar", "largo", "vila")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Arrais fala por provérbios e não olha a água de frente."),
        ),
        Scene(
            "c1_pensao_noite", 1, "A noite na pensão", "pensao", "cena_quarto_noite",
            """
            Os quartos são pequenos, com camas de ferro e colchas de crochê, e cheiram a naftalina e a mar. Nas paredes, quadros de santos e um calendário de 1919 que ninguém trocou. A chuva para. O silêncio que fica é pior.

            Passa da meia-noite quando começa o barulho, no fim do corredor: uma porta trancada por fora, com uma tranca de ferro nova. Do outro lado, algo arranha a madeira, devagar. E pinga. Vocês ouvem as gotas, uma a uma, caindo no assoalho.

            No quarto de um de vocês, o guarda-roupa de jacarandá está com a porta entreaberta. Vocês têm certeza de que estava fechado.
            """.trimIndent(),
            variants = listOf(
                flag("tiao_dorme") to "Agora a pensão está quieta. No fim do corredor, a porta dos fundos está aberta, e Tião dorme numa cama encharcada.",
                delirio(4) to "Dentro do guarda-roupa, alguém respira. E alguém está dizendo o seu nome, com a sua própria voz.",
            ),
            aiBrief = "Noite na pensão. Do quarto dos fundos, trancado por fora, vem um arranhar lento e um pingar constante: é Tião, o filho de Dona Iracema que voltou do mar. Um guarda-roupa entreaberto num dos quartos. Dormir leva ao sonho compartilhado.",
            npcs = listOf("iracema"),
            choices = listOf(
                opcao("fundos", "Destrancar a porta dos fundos", LUTAR, "O que voltou do mar está ali. Talvez não queira machucar ninguém.",
                    combate = "e_tiao", sucesso = out("Você puxa a tranca de ferro. A porta se abre sozinha, para dentro, e a água escorre pelo assoalho até os seus pés."),
                    palavras = listOf("porta", "fundos", "tião", "tiao", "destrancar", "abrir")),
                opcao("cantar", "Pedir a Dona Iracema que cante na porta dos fundos", CONVERSAR, "Precisa conhecer a cantiga do Breu. Acalma o grupo.",
                    requer = flag("cantiga"), mostrarBloqueada = true,
                    sucesso = out("""
                        Dona Iracema senta no chão do corredor, de camisola, encostada na porta dos fundos, e canta a cantiga do Breu, devagar. O arranhar para. O pingar fica mais lento. Vocês cantam junto, sem perceber. Pela primeira vez desde a chegada, alguma coisa dentro de vocês relaxa.
                        """, acalma("1d3"), relacao("vila", 1)),
                    palavras = listOf("cantar", "cantiga", "iracema")),
                opcao("armario", "Responder à voz que chama seu nome de dentro do guarda-roupa", ARRISCAR, "Só quem delira ouve a voz. Custa Lucidez.",
                    requer = delirio(4),
                    sucesso = out("""
                        Você abre o guarda-roupa. Lá dentro, no escuro, entre os cabides, está você. Você com sete anos a menos, de camisola de hospital, a cabeça raspada, os olhos fundos. O outro você segura o seu pulso com a mão molhada e diz, muito rápido: "A porta é o sino. O sino acorda. Não deixe ser a criança." Depois o guarda-roupa está vazio, e cheira a mar.
                        """, pista("sino_acorda"), abala("1d2"), xp(20)),
                    palavras = listOf("guarda-roupa", "armário", "armario", "voz", "responder")),
                opcao("dormir", "Apagar o lampião e dormir", DESCANSAR, "Descanso longo. O sono, aqui, não é só sono.",
                    sucesso = out("Vocês se deitam com as roupas do corpo. O arranhar continua, depois para. O sono vem como uma maré: devagar, e depois de uma vez.", next = "c1_sonho"),
                    umaVez = false, palavras = listOf("dormir", "deitar", "apagar", "lampião", "sono")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "A noite na pensão é cheia de barulhos; investigar pode ajudar ou assustar."),
        ),
        Scene(
            "c1_sonho", 1, "O sonho", "pensao", "cena_sonho",
            """
            Vocês estão andando no fundo do mar. Não falta ar, porque vocês não estão respirando. A água é morna, verde, e há luz vindo de baixo, não de cima.

            Vocês estão juntos, de mãos dadas, de camisola de hospital, descendo uma escadaria de pedra coberta de algas. Lá embaixo há uma igreja de torre quebrada, com gente sentada nos bancos, e embaixo da igreja, no meio da areia, uma porta. Uma porta de bronze maior que a igreja, coberta de letras que se mexem como enguias.

            A porta está um palmo aberta. E do outro lado, muito devagar, alguma coisa diz o nome de cada um de vocês, com um som de água escorrendo por um ralo.
            """.trimIndent(),
            aiBrief = "O primeiro sonho compartilhado: os investigadores andam de mãos dadas no fundo do mar, de camisola de hospital, até uma igreja afundada e uma porta de bronze entreaberta, de onde algo diz seus nomes com um som de ralo.",
            onEnter = listOf(descanso(true), pista("sonho_comum"), marco("sonho"), horror(12, "1", "1d4", "o sonho da porta")),
            choices = listOf(
                opcao("porta", "Encostar a mão na porta de bronze", ARRISCAR, "Custa Lucidez. Vocês vão entender alguma coisa.",
                    sucesso = out("""
                        O bronze é morno e macio como pele, e pulsa. Por um instante, vocês veem outra mão encostada na sua, do mesmo jeito, no mesmo lugar: a sua mão, mais magra, com uma pulseira de hospital escrito "Sessão 47". Vocês já estiveram aqui. Vocês já encostaram nesta porta.
                        """, abala("1d2", Alvo.TODOS), xp(20)),
                    palavras = listOf("porta", "encostar", "tocar", "mão")),
                opcao("olhar_atras", "Olhar para trás, para a escadaria", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12),
                    sucesso = out("No alto da escadaria, muito longe, há uma freira de hábito cinza, segurando um lampião. Ela grita alguma coisa que a água engole. Pelo movimento da boca, é uma palavra só: 'acordem'.", xp(15)),
                    falha = out("Atrás de vocês, a escadaria sobe para o escuro. Ela não termina. Ela nunca terminou.", abala("1")),
                    palavras = listOf("olhar", "trás", "escada", "subir")),
                opcao("acordar", "Acordar", DECIDIR, "O sino está tocando.",
                    sucesso = out("Um som de bronze atravessa a água. Uma vez. Duas. Três. Vocês acordam encharcados de suor, com gosto de sal na boca. O relógio da pensão bate. São 3h33.", next = "c1_madrugada"),
                    palavras = listOf("acordar", "sino", "despertar")),
            ),
        ),
        Scene(
            "c1_madrugada", 1, "Três e trinta e três", "largo", "cena_madrugada",
            """
            O sino da igreja toca. Ninguém está na torre.

            Da janela da pensão vocês veem as portas da vila se abrindo, uma a uma. Os moradores saem para a rua de camisola, de pijama, descalços, de olhos abertos, e descem em procissão para a praia, sem pressa, cantarolando de boca fechada. Crianças, velhos, a beata dos degraus da igreja. No meio deles, de xale preto, Dona Iracema.

            Lá embaixo, na beira da água, eles não param.
            """.trimIndent(),
            aiBrief = "Às 3h33 o sino toca sozinho e a vila inteira sai de casa dormindo, de olhos abertos, cantarolando, e desce em procissão para o mar. Dona Iracema está entre eles.",
            onEnter = listOf(revela("praia")),
            choices = listOf(
                opcao("descer", "Correr para a rua e tentar segurar as pessoas", LUTAR, "Eles são inocentes. E são muitos.",
                    combate = "e_sonambulos", sucesso = out("Vocês descem a escada da pensão aos pulos e se jogam no meio da procissão."),
                    palavras = listOf("correr", "segurar", "parar", "rua", "descer", "acordar")),
                opcao("seguir", "Seguir a procissão escondidos, para ver aonde vai", FURTIVO, "Teste de Furtividade.",
                    teste = teste(Skill.FURTIVIDADE, 12),
                    sucesso = out("""
                        Vocês seguem de longe, colados às paredes. Na praia, os moradores entram na água até a cintura e param, todos virados para a ilha, cantarolando. No meio deles, uma freira de véu cinza anda entre as pessoas e toca o ombro de cada uma. Quem é tocado acorda, cambaleia, volta para a areia. Quando vocês chegam mais perto, a freira não está mais lá.
                        """, xp(25), next = "c1_praia"),
                    falha = out("Um galho estala sob o seu pé. Trinta cabeças se viram ao mesmo tempo, com os mesmos olhos abertos e vazios, e começam a andar na direção de vocês.", combate = "e_sonambulos"),
                    palavras = listOf("seguir", "esconder", "escondidos", "procissão")),
                opcao("janela", "Ficar na janela, olhando", DECIDIR, "Ver tudo tem um preço.",
                    sucesso = out("""
                        Vocês ficam. Vocês veem as pessoas entrarem no mar até o peito, até o queixo, e pararem ali, com as cabeças para fora, cantando. Vocês veem uma cabeça pequena afundar e não voltar. Quando conseguem se mexer de novo, estão correndo escada abaixo, para a praia, sem lembrar de ter decidido.
                        """, horror(13, "1", "1d4", "a vila entrando no mar"), next = "c1_praia"),
                    palavras = listOf("janela", "olhar", "ficar", "assistir")),
            ),
        ),
        Scene(
            "c1_praia", 1, "A Praia do Breu", "praia", "cena_praia",
            """
            A praia é uma faixa de areia escura sob um céu sem lua. A água está cheia de gente, parada, virada para a ilha. Alguns já acordaram e choram na areia, enrolados em cobertores, sem saber como chegaram ali.

            No fim do cais, o barco branco de Mestre Arrais está com o motor ligado e a lanterna de proa acesa. O velho acena com o braço inteiro. "Agora!", ele grita. "A maré tá cheia! É agora ou na próxima lua!"

            Na ilha, a janela do asilo acendeu de novo.
            """.trimIndent(),
            variants = listOf(
                flag("puxados_mar") to "Vocês ainda tossem água salgada. A areia gruda nas roupas molhadas como mãos.",
            ),
            aiBrief = "A praia do Breu na madrugada da lua nova: moradores sonâmbulos parados dentro da água, virados para a ilha. Mestre Arrais espera com o barco ligado: a maré cheia permite a travessia agora. Fim do Ato I.",
            npcs = listOf("arrais"),
            onEnter = listOf(revela("praia"), marco("ato1"), missao("q_carta", 1)),
            choices = listOf(
                opcao("acordar_gente", "Entrar na água e acordar quem ainda está dormindo", CONVERSAR, "Teste de Medicina. Cada minuto conta.",
                    teste = teste(Skill.MEDICINA, 12, vantagemSe = flag("cantiga"), porque = "Vocês cantam a cantiga do Breu enquanto acordam as pessoas"),
                    sucesso = out("""
                        Vocês entram na água gelada até a cintura e acordam as pessoas uma por uma: um tapa leve, um nome dito no ouvido, a cantiga. Uma menina acorda nos braços de vocês e pergunta pela mãe. A mãe está do lado, acordando também. Vocês tiram da água mais de vinte pessoas antes do barco apitar.
                        """, relacao("vila", 1), acalma("1"), xp(30)),
                    falha = out("Vocês puxam, gritam, sacodem. As pessoas não acordam; só andam de novo para dentro do mar assim que vocês soltam. Arrais apita, desesperado.", abala("1", Alvo.ATIVO)),
                    palavras = listOf("acordar", "água", "agua", "gente", "pessoas", "salvar")),
                opcao("embarcar", "Correr para o barco de Mestre Arrais", MOVER, "A travessia para a ilha.",
                    sucesso = out("""
                        Vocês pulam no barco, encharcados. Arrais acelera sem esperar ninguém sentar. "Vocês pagaram a volta?", ele pergunta, sem olhar. "Não importa. Eu vim buscar vocês. Eu devia isso."
                        """, se(noFlag("arrais_aceita"), marca("arrais_aceita")), next = "c2_travessia"),
                    umaVez = false, palavras = listOf("barco", "embarcar", "arrais", "ilha", "atravessar", "travessia")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Na praia, salvar quem está na água ou correr para o barco."),
        ),
    )
}
