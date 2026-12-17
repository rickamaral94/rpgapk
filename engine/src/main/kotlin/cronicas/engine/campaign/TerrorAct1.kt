package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

/** Ato I — A Vila que Não Dorme: Sant'Ana do Breu, na véspera da lua nova. */
object TerrorAct1 {
    private val explorouAVila = Cond.CountAtLeast(2, listOf(visited("c1_igreja"), visited("c1_cemiterio"), visited("c1_cais")))

    val scenes = listOf(
        Scene(
            "c1_chegada", 1, "O último ônibus", "estacao", "cena_chegada",
            """
            O ônibus para no fim da estrada, em Sant'Ana do Breu. O motorista mal espera vocês descerem e já quer partir.

            Debaixo do lampião do ponto, vocês percebem que cada um segura a mesma carta. Os rostos parecem familiares, mas ninguém se lembra de onde se conhecem.

            Do outro lado do canal, na ilha onde fica o asilo, só uma janela está acesa.
            """.trimIndent(),
            variants = listOf(
                delirio(4) to "Ao olhar para a ilha, você vê a janela piscar. Quando desvia os olhos, a luz fica estável.",
            ),
            aiBrief = "Chegada à vila pesqueira de Sant'Ana do Breu, em 1926, numa noite de chuva fina, na véspera da lua nova. O motorista do ônibus quer ir embora depressa. Os investigadores não se conhecem, mas todos têm a mesma carta de Irmã Celeste. Do outro lado do canal, o asilo na ilha, com uma janela acesa.",
            onEnter = listOf(revela("estacao"), revela("pensao"), marco("chegada"), missao("q_carta", 0), pista("carta"), ganha("carta_celeste")),
            choices = listOf(
                opcao("carta", "Reler a carta à luz do lampião", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 11),
                    sucesso = out("""
                        Os carimbos mostram que todas as cartas foram postadas em Sant'Ana do Breu há três semanas, no mesmo dia, às 3h33. A essa hora, o correio estava fechado. Você passa o dedo no papel e a tinta ainda borra.
                        """, pista("carimbo"), xp(10)),
                    falha = out("O carimbo mostra que as cartas saíram do Breu há três semanas, às 3h33 da madrugada. Ao guardar a sua, você percebe que a tinta ainda mancha os dedos.", pista("carimbo")),
                    palavras = listOf("carta", "reler", "ler", "carimbo", "lampião")),
                opcao("motorista", "Perguntar por que o motorista quer sair logo da vila", CONVERSAR, "Teste de Persuasão.",
                    teste = teste(Skill.PERSUASAO, 10),
                    sucesso = out("""
                        O motorista segura o volante. "Na lua nova, quem dorme aqui acaba andando até o mar sem acordar."

                        Ele olha para vocês pela janela, com mais atenção. "Espera aí. Eu já trouxe vocês aqui antes, não foi?" E arranca sem esperar resposta.
                        """, xp(10)),
                    falha = out("O motorista evita a pergunta. Ele dá boa noite e parte antes de fechar a porta."),
                    palavras = listOf("motorista", "pressa", "perguntar", "jardineira", "ônibus")),
                opcao("ilha", "Olhar a janela acesa do outro lado do canal", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12, vantagemSe = origem("breu"), porque = "Você nasceu aqui e conhece essa ilha"),
                    sucesso = out("""
                        A luz pisca três vezes, faz uma pausa e repete o sinal. Uma mulher de véu põe a mão no vidro. A luz se apaga antes que vocês consigam ver o rosto dela.
                        """, horror(10, "0", "1", "a janela que pisca"), xp(10)),
                    falha = out("A chuva impede que vocês vejam quem está na janela."),
                    palavras = listOf("ilha", "janela", "asilo", "luz", "olhar", "canal")),
                ir("ir_pensao", "Descer até a Pensão Iracema", "c1_pensao", dica = "O endereço está no verso da carta.", palavras = listOf("pensão", "pensao", "iracema", "descer", "dormir", "hospedagem")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Observar a vila e a ilha pode render detalhes inquietantes."),
        ),
        Scene(
            "c1_pensao", 1, "Pensão Iracema", "pensao", "cena_pensao",
            """
            Na Pensão Iracema, a dona recebe vocês com um sorriso. "Podem subir. Os quartos já estão prontos."

            Antes que alguém diga o próprio nome, ela entrega uma chave a cada um. Todas têm uma placa de metal com o nome certo. Atrás do balcão, o relógio está parado às 3h33.
            """.trimIndent(),
            revisit = "Vocês voltam à Pensão Iracema. O relógio atrás do balcão continua parado às 3h33, e as chaves com os nomes de vocês esperam no gancho.",
            variants = listOf(
                visited("c1_igreja") to "Ao ver vocês voltarem da igreja, Iracema aperta o terço e começa a rezar.",
                delirio(4) to "Por um instante, você vê o rosto de Dona Iracema se deformar. Quando pisca, ela está como antes.",
            ),
            aiBrief = "A Pensão Iracema, sobrado azul descascado. Dona Iracema, dona da pensão, já esperava os investigadores e tem chaves antigas com os nomes deles gravados. Cantarola a cantiga do Breu sem parar. No quarto dos fundos está o filho dela, Tião, que voltou do mar errado.",
            npcs = listOf("iracema"),
            onEnter = listOf(revela("pensao"), revela("largo"), conhece("iracema")),
            choices = listOf(
                opcaoCompra("comprar_kit_curandeiro", "Comprar kit de curandeiro (10 mil-réis)", "A dona da pensão vende. O grupo pode carregar até 2.", "A dona da pensão entrega kit de curandeiro e guarda as moedas sem cerimônia.", "kit_curandeiro", 10, 2, palavras = listOf("comprar", "curandeiro", "loja")),
                opcaoCompra("comprar_cantil", "Comprar cantil com cachaça (5 mil-réis)", "A dona da pensão vende. O grupo pode carregar até 2.", "A dona da pensão entrega cantil com cachaça e guarda as moedas sem cerimônia.", "cantil", 5, 2, palavras = listOf("comprar", "cachaça", "loja")),
                opcao("chaves", "Examinar as chaves com os seus nomes", INVESTIGAR, "Sem teste; o que vocês veem pode abalar.",
                    sucesso = out("""
                        Sob cada nome há uma data gravada no metal. Junho de 1919, sete anos atrás.

                        Iracema nota a surpresa de vocês. "Foi a Irmã Celeste que mandou fazer as chaves. Ela disse que um dia vocês iam voltar."
                        """, horror(10, "0", "1", "as chaves com os seus nomes"), xp(10)),
                    palavras = listOf("chaves", "nomes", "plaquinhas", "examinar", "balcão")),
                opcao("jantar", "Aceitar o caldo de peixe de Dona Iracema", CONVERSAR, "Descanso curto. Ela canta enquanto vocês comem.",
                    sucesso = out("""
                        Dona Iracema serve o caldo e canta baixinho. "Dorme, dorme, meu amor. Se o mar chamar, não vá. Quando o sino tocar, é hora de acordar."

                        Sem combinar, vocês cantam junto. Todos sabem a letra, mas ninguém se lembra de ter aprendido a música.
                        """, marca("cantiga"), acalma("1"), descanso(false)),
                    palavras = listOf("caldo", "jantar", "comer", "sopa", "cantiga")),
                ir("ir_largo", "Investigar a praça em frente à igreja", "c1_largo", dica = "A igreja, o cemitério e o cais ficam a poucos passos.", palavras = listOf("largo", "sair", "rua", "praça", "matriz", "vila")),
                ir("dormir", "Subir para os quartos e tentar dormir", "c1_pensao_noite", requer = explorouAVila,
                    dica = "Visitem pelo menos dois lugares antes de dormir. Podem escolher entre a igreja, o cemitério e o cais.", palavras = listOf("dormir", "quarto", "subir", "deitar", "noite")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Conversas na pensão podem revelar boatos sobre os sonâmbulos e o asilo."),
        ),
        Scene(
            "c1_largo", 1, "A praça da igreja", "largo", "cena_largo",
            """
            Vocês chegam ao Largo da Matriz, a praça em frente à igreja de Sant'Ana. Uma beata, dessas senhoras que passam o dia na igreja, reza nos degraus. No meio da praça fica o coreto, o palco coberto onde a banda toca nos dias de festa. No piso de madeira dele, alguém desenhou dezenas de portas a giz.

            Um caminho ao lado da igreja sobe até o cemitério. A rua que desce até o mar leva ao cais, onde vocês podem procurar um barco para a ilha.
            """.trimIndent(),
            revisit = "Vocês voltam ao Largo da Matriz. A beata continua rezando nos degraus, e as portas de giz continuam no coreto. A igreja e o cemitério ficam ao norte; a rua ao sul desce até o cais; a pensão fica logo atrás.",
            variants = listOf(
                flag("obitos_vistos") to "Ao verem vocês, os moradores se afastam das janelas. Uma delas se fecha com força.",
                delirio(4) to "Você vê uma das portas desenhadas no chão se abrir. Quando olha de novo, só vê o desenho.",
            ),
            aiBrief = "Largo de areia diante da igreja de Sant'Ana, com um coreto coberto de desenhos de portas a giz. Moradores olham pelas janelas apagadas. Uma beata reza nos degraus da igreja. Daqui se vai à igreja, ao cemitério da encosta, ao cais e de volta à pensão.",
            onEnter = listOf(revela("largo"), revela("igreja"), revela("cemiterio"), revela("cais")),
            choices = listOf(
                ir("ir_igreja", "Entrar na Igreja de Sant'Ana", "c1_igreja", palavras = listOf("igreja", "padre", "matriz", "sino")),
                ir("ir_cemiterio", "Subir o morro do cemitério", "c1_cemiterio", palavras = listOf("cemitério", "cemiterio", "morro", "túmulos", "cruzes")),
                ir("ir_cais", "Descer até o cais dos pescadores", "c1_cais", palavras = listOf("cais", "barco", "pescadores", "barqueiro", "mar")),
                ir("ir_pensao", "Voltar à Pensão Iracema", "c1_pensao", palavras = listOf("pensão", "pensao", "voltar", "iracema")),
                opcao("beata", "Perguntar à mulher nos degraus por que ela está rezando", CONVERSAR, "Teste de Perspicácia.",
                    teste = teste(Skill.PERSPICACIA, 11, vantagemSe = origem("breu"), porque = "Ela reconhece o sotaque da terra"),
                    sucesso = out("""
                        A mulher aperta seu pulso. "Eu rezo pra ficar acordada. Às 3h33 o sino toca e quem está dormindo desce pra praia e entra no mar. Poucos voltam."

                        Ela aponta para a torre. "Desde a Quaresma, o sino toca sozinho."
                        """, pista("sino_sozinho"), relacao("vila", 1), xp(10)),
                    falha = out("A mulher não responde. Continua rezando de olhos fixos no mar."),
                    palavras = listOf("beata", "velha", "terço", "rezar", "senhora")),
                opcao("coreto", "Examinar os desenhos de portas no coreto", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 11),
                    sucesso = out("""
                        Debaixo dos desenhos de giz, vocês encontram portas iguais riscadas na madeira há anos. Sob uma delas ainda dá para ler "Não esqueça". A letra parece a sua.
                        """, horror(11, "0", "1", "a letra no coreto"), xp(15)),
                    falha = out("A chuva borrou as palavras. Só dá para reconhecer os desenhos de portas."),
                    palavras = listOf("coreto", "desenhos", "portas", "giz", "chão")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Moradores assustados podem falar dos sonâmbulos se abordados com cuidado."),
        ),
        Scene(
            "c1_igreja", 1, "A Igreja de Sant'Ana", "igreja", "cena_igreja",
            """
            Na igreja da vila, o padre Elias está sentado no primeiro banco. Há uma garrafa de cachaça aos pés dele.

            "Foi a Irmã Celeste que chamou vocês? Então podem entrar."

            A porta ao lado do altar está aberta. É a sacristia, onde o padre guarda os registros de batismos, casamentos e mortes.
            """.trimIndent(),
            revisit = "Vocês voltam à igreja. Padre Elias continua no primeiro banco, com a garrafa aos pés, e a poça de água salgada não secou.",
            variants = listOf(
                flag("obitos_vistos") to "O padre Elias evita olhar para vocês desde que descobriram seus nomes no livro de mortes.",
                delirio(4) to "Por um instante, você vê as estátuas dos santos virarem a cabeça em direção ao mar.",
            ),
            aiBrief = "Igreja colonial de Sant'Ana, fria, com os santos cobertos de roxo e uma poça de água salgada perto da pia batismal. Padre Elias Montenegro bebe no primeiro banco. Na sacristia ficam os livros de registro, incluindo o de óbitos de 1919. O sino da torre toca sozinho às 3h33.",
            npcs = listOf("elias"),
            onEnter = listOf(revela("igreja"), conhece("elias")),
            choices = listOf(
                opcao("livro", "Pedir ao padre o registro das mortes de 1919", CONVERSAR, "Teste de Persuasão. O padre não quer mostrar.",
                    teste = teste(Skill.PERSUASAO, 12, vantagemSe = any(origem("seminarista"), origem("herdeiro"), classe("religioso")), porque = "Você sabe falar com padres"),
                    sucesso = out("""
                        O padre abre o livro de mortes da vila. Na última semana de junho de 1919, ele registrou trinta e uma mortes por febre no asilo. Os nomes de vocês estão na lista.

                        "Assinei sem ver os corpos. O doutor mandou os caixões fechados." O padre arranca a página e entrega a vocês.
                        """, pista("obitos"), ganha("registro_1919"), marca("obitos_vistos"), marco("obitos"), missao("q_1919", 0), relacao("vila", 1),
                        horror(13, "1", "1d6", "os próprios nomes entre os mortos"), xp(25)),
                    falha = out("O padre aperta a garrafa contra o peito. \"Os registros são da igreja. Não vou mostrar o livro a vocês.\" Ao dizer isso, ele olha para a porta da sacristia."),
                    palavras = listOf("livro", "óbitos", "obitos", "registro", "1919", "mortos")),
                opcao("sacristia", "Procurar o registro de mortes na sala ao lado do altar sem ser visto", FURTIVO, "Teste de Furtividade.",
                    requer = all(Cond.Used("c1_igreja", "livro"), noFlag("obitos_vistos")),
                    teste = teste(Skill.FURTIVIDADE, 11),
                    sucesso = out("""
                        Enquanto o padre cochila, vocês encontram o livro de 1919 na sacristia. Segundo o registro, trinta e uma pessoas morreram de febre no asilo na última semana de junho. Os nomes de vocês estão entre os mortos. Vocês levam a página.
                        """, pista("obitos"), ganha("registro_1919"), marca("obitos_vistos"), marco("obitos"), missao("q_1919", 0),
                        horror(13, "1", "1d6", "os próprios nomes entre os mortos"), xp(25)),
                    falha = out("""
                        O chão range e o padre ouve vocês. "Querem o livro? Então leiam." Ele joga o livro aberto aos pés de vocês. A página lista os mortos da febre do asilo em junho de 1919. Os nomes de vocês estão lá.
                        """, pista("obitos"), ganha("registro_1919"), marca("obitos_vistos"), marco("obitos"), missao("q_1919", 0), relacao("vila", -1),
                        horror(14, "1", "1d6", "os próprios nomes entre os mortos")),
                    palavras = listOf("sacristia", "escondido", "roubar", "livro")),
                opcao("torre", "Subir a escada da torre do sino", ARRISCAR, "Teste de Atletismo. A escada é podre.",
                    teste = teste(Skill.ATLETISMO, 11),
                    sucesso = out("""
                        No alto da torre, água salgada pinga do sino. Há cracas grudadas no bronze, como no casco de um barco.

                        Pela janela, vocês veem uma pessoa de véu no telhado do asilo. Ela acena para vocês.
                        """, pista("sino_sozinho"), horror(11, "0", "1d2", "o sino molhado de mar"), xp(15)),
                    falha = out("Um degrau quebra. Você se segura no corrimão e consegue descer, mas não chega ao sino.", dano("1d4")),
                    palavras = listOf("torre", "sino", "subir", "escada")),
                opcao("rezar", "Sentar num banco e rezar em silêncio", DESCANSAR, "Recupera um pouco de Lucidez, uma vez.",
                    sucesso = out("Vocês se sentam no banco da igreja e rezam em silêncio. Por alguns minutos, as vozes param de chamar vocês.", acalma("1d2"))),
                ir("ir_largo", "Voltar ao largo", "c1_largo", palavras = listOf("sair", "largo", "voltar")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "O padre sabe muito sobre 1919 e sobre a igreja afundada, mas só fala com quem tem paciência."),
        ),
        Scene(
            "c1_cemiterio", 1, "O Cemitério da Encosta", "cemiterio", "cena_cemiterio",
            """
            No alto do morro, trinta e uma cruzes de madeira apontam para o mar. Nenhuma traz o nome de quem foi enterrado ali. Em todas, vocês leem as mesmas palavras. "Febre, 1919."

            A terra cedeu sobre algumas sepulturas. Junto ao portão há uma cruz bem mais recente, cercada de flores murchas.
            """.trimIndent(),
            revisit = "Vocês sobem de novo ao cemitério. As trinta e uma cruzes continuam viradas para o mar, e as flores murchas continuam junto à cruz nova.",
            variants = listOf(
                delirio(4) to "Você ouve a cantiga da pensão. A voz parece vir de uma das covas.",
            ),
            aiBrief = "Cemitério no morro, de frente para o mar, com cruzes viradas para a água. Trinta e uma covas iguais da \"febre de 1919\", afundadas. Uma cruz nova: \"Irmã Celeste do Mar, 1901–1926\", enterrada sem corpo há três semanas.",
            onEnter = listOf(revela("cemiterio")),
            choices = listOf(
                opcao("cruz", "Ler a cruz nova perto do portão", INVESTIGAR, "Sem teste.",
                    sucesso = out("""
                        Na cruz está escrito "Irmã Celeste do Mar, 1901–1926". A data da morte é de três semanas atrás. Um bilhete do coveiro confirma que a cova está vazia. O corpo nunca chegou ao cemitério.

                        Vocês conferem o carimbo das cartas. Elas foram enviadas no mesmo dia em que Celeste teria morrido.
                        """, pista("tumulo_celeste"), missao("q_celeste", 0), horror(12, "0", "1d3", "a data no túmulo"), xp(15)),
                    palavras = listOf("cruz", "nova", "celeste", "túmulo", "ler")),
                opcao("covas", "Examinar as covas afundadas de 1919", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 12, vantagemSe = origem("estudante"), porque = "Você conhece o trabalho de um coveiro"),
                    sucesso = out("""
                        A terra cedeu e deixou parte de um caixão à vista. Dentro dele vocês encontram um pente, uma medalha e um botão de roupa de hospital. Não há ossos. Só areia molhada, ainda quente, misturada com conchas e algas.
                        """, pista("febre_1919"), horror(12, "0", "1d3", "a areia e as algas dentro dos caixões"), xp(20)),
                    falha = out("A terra está encharcada de água salgada. Vocês param de cavar antes de chegar aos caixões."),
                    palavras = listOf("covas", "1919", "febre", "caixão", "cavar", "examinar")),
                opcao("cova_aberta", "Deitar sobre a sepultura de onde vem a voz", ARRISCAR, "Só quem delira vê esta opção. Custa Lucidez, mas mostra a verdade.",
                    requer = delirio(4),
                    sucesso = out("""
                        Você se deita sobre a cova e sente o corpo afundar. Por um instante, vê uma igreja no fundo do mar. Há pessoas sentadas nos bancos e uma enorme porta de bronze sob o prédio.

                        Alguém puxa sua camisa. Você está de volta ao cemitério, cuspindo areia.
                        """, pista("igreja_afundada"), abala("1d2"), xp(20)),
                    palavras = listOf("deitar", "cova", "chamado")),
                ir("ir_largo", "Voltar à praça da igreja", "c1_largo", palavras = listOf("descer", "largo", "voltar")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "O cemitério guarda os mortos de 1919 e os túmulos sem corpo dos que entraram no mar."),
        ),
        Scene(
            "c1_cais", 1, "O Cais dos Pescadores", "cais", "cena_cais",
            """
            Para chegar ao asilo, vocês precisam atravessar o canal. Só há um barco a motor no cais. O dono é Mestre Arrais. "Arrais" é como se chama quem comanda um barco, e a vila inteira o chama assim. Ele está sentado na proa, fumando um cachimbo.

            Quando vê vocês, Arrais tira o cachimbo da boca e examina cada rosto em silêncio.
            """.trimIndent(),
            revisit = "Vocês voltam ao cais. Mestre Arrais continua no barco branco, com o cachimbo virado para baixo.",
            variants = listOf(
                flag("arrais_aceita") to "Arrais já preparou o barco. \"Saímos de madrugada, quando a maré estiver cheia.\"",
                delirio(4) to "Entre os pilares do cais, você vê rostos debaixo da água. Ninguém sobe para respirar.",
            ),
            aiBrief = "Cais de madeira podre sobre a água escura. Mestre Joaquim Arrais, velho barqueiro de olho leitoso, é o único que atravessa para a ilha, e só de noite, na maré cheia. Ele lembra de ter levado os investigadores para lá em 1919.",
            npcs = listOf("arrais"),
            onEnter = listOf(revela("cais"), conhece("arrais")),
            choices = listOf(
                opcao("pagar", "Pagar adiantado a viagem de volta, como ele pede", DECIDIR, "Custa 10 mil-réis, o dinheiro da época.", requer = noFlag("arrais_aceita"),
                    sucesso = out("""
                        Arrais guarda o dinheiro. "Está combinado. Levo vocês de madrugada, na maré cheia. Em 1919, ninguém pagou a volta. Nenhum daqueles passageiros voltou comigo."
                        """, ouro(-10), marca("arrais_pago"), marca("arrais_aceita"), relacao("vila", 1)),
                    palavras = listOf("pagar", "volta", "dinheiro", "viagem")),
                opcao("convencer", "Convencer Arrais a levar vocês sem cobrar", CONVERSAR, "Teste de Persuasão.", requer = noFlag("arrais_aceita"),
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = any(origem("marinheiro"), origem("breu")), porque = "Gente do mar entende gente do mar"),
                    sucesso = out("Arrais concorda em levar vocês de graça. \"Eu devo essa viagem a vocês. Estejam aqui de madrugada, na maré cheia.\"", marca("arrais_aceita"), xp(10)),
                    falha = out("Arrais balança a cabeça. \"Sem o dinheiro da volta, eu não saio do cais.\""),
                    palavras = listOf("convencer", "levar", "atravessar", "barco", "ilha")),
                opcao("agua", "Examinar a água entre os pilares do cais", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12),
                    sucesso = out("""
                        Entre os pilares do cais, vocês veem uma rua de pedra no fundo do canal. Há luzes verdes acesas nas janelas das casas submersas. Arrais avisa sem se virar. "Não olha por muito tempo. Dá vontade de descer."
                        """, pista("igreja_afundada"), horror(12, "0", "1d2", "a rua no fundo do mar"), xp(15)),
                    falha = out("Você vê o reflexo de uma lua cheia na água. Quando olha para o céu, não vê lua nenhuma.", abala("1")),
                    palavras = listOf("água", "agua", "olhar", "pilares", "fundo")),
                ir("ir_largo", "Voltar ao largo", "c1_largo", palavras = listOf("voltar", "largo", "vila")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Arrais fala por provérbios e não olha a água de frente."),
        ),
        Scene(
            "c1_pensao_noite", 1, "A noite na pensão", "pensao", "cena_quarto_noite",
            """
            De volta à pensão, vocês sobem para os quartos. Já passou da meia-noite. O calendário na parede ainda marca junho de 1919.

            Vocês fecharam a porta do guarda-roupa ao entrar. Agora ela está aberta.
            """.trimIndent(),
            variants = listOf(
                all(noFlag("tiao_dorme"), noFlag("tiao_desfeito")) to "No fim do corredor há um quarto trancado por fora. Vocês ouvem unhas arranhando a porta e água pingando lá dentro.",
                flag("tiao_desfeito") to "O quarto dos fundos está vazio. Só restam água e algas no chão.",
                flag("tiao_dorme") to "Tião dorme no quarto dos fundos. A porta está aberta e os arranhões pararam.",
                delirio(4) to "Do guarda-roupa vem uma voz chamando seu nome. A voz é igual à sua.",
            ),
            aiBrief = "Noite na pensão. Siga o estado atual do quarto dos fundos. Um guarda-roupa entreaberto num dos quartos. Dormir leva ao sonho compartilhado.",
            npcs = listOf("iracema"),
            choices = listOf(
                opcao("fundos", "Destrancar a porta dos fundos", LUTAR, "Vocês podem encontrar quem está fazendo barulho.",
                    combate = "e_tiao", sucesso = out("Quando você solta a tranca, a porta se abre. Água salgada escorre do quarto até seus pés."),
                    palavras = listOf("porta", "fundos", "tião", "tiao", "destrancar", "abrir")),
                opcao("cantar", "Pedir a Dona Iracema que cante na porta dos fundos", CONVERSAR, "Precisa conhecer a cantiga do Breu. Acalma o grupo.",
                    requer = all(flag("cantiga"), noFlag("tiao_dorme"), noFlag("tiao_desfeito")), mostrarBloqueada = true,
                    sucesso = out("""
                        Dona Iracema se senta junto à porta dos fundos e canta a cantiga do Breu. O barulho de unhas arranhando a porta para. Vocês cantam com ela e, aos poucos, o medo passa.
                        """, acalma("1d3"), relacao("vila", 1)),
                    palavras = listOf("cantar", "cantiga", "iracema")),
                opcao("armario", "Responder à voz que chama seu nome de dentro do guarda-roupa", ARRISCAR, "Só quem delira ouve a voz. Custa Lucidez.",
                    requer = delirio(4),
                    sucesso = out("""
                        Entre os cabides, você vê uma versão mais jovem de si, com a cabeça raspada e roupa de hospital. A figura segura seu pulso e sussurra.

                        "Toquem o sino da igreja que afundou. Ele acorda quem está sonhando. Se alguém tiver que ficar atrás da Porta, não deixem que seja uma criança."

                        Você pisca. O guarda-roupa está vazio.
                        """, pista("sino_acorda"), abala("1d2"), xp(20)),
                    palavras = listOf("guarda-roupa", "armário", "armario", "voz", "responder")),
                opcao("dormir", "Apagar o lampião e dormir", DESCANSAR, "Descanso longo. A investigação na vila termina quando vocês dormirem.",
                    sucesso = out("Vocês se deitam. Pouco depois, todos adormecem.", next = "c1_sonho"),
                    umaVez = false, palavras = listOf("dormir", "deitar", "apagar", "lampião", "sono")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "A noite na pensão é cheia de barulhos; investigar pode ajudar ou assustar."),
        ),
        Scene(
            "c1_sonho", 1, "O sonho", "pensao", "cena_sonho",
            """
            Enquanto dormem na pensão, todos entram no mesmo sonho.

            Vocês caminham pelo fundo do mar com roupas de hospital. Uma escada de pedra leva a uma igreja submersa. Abaixo do altar há uma enorme porta de bronze.

            A porta está entreaberta. Pela fresta, vocês ouvem uma voz chamando cada um pelo nome.
            """.trimIndent(),
            aiBrief = "O primeiro sonho compartilhado: os investigadores andam de mãos dadas no fundo do mar, de camisola de hospital, até uma igreja afundada e uma porta de bronze entreaberta, de onde algo diz seus nomes com um som de ralo.",
            onEnter = listOf(descanso(true), pista("sonho_comum"), marco("sonho"), horror(12, "1", "1d4", "o sonho da porta")),
            choices = listOf(
                opcao("porta", "Tocar a porta de bronze no sonho", ARRISCAR, "O contato pode trazer uma lembrança, mas vocês perdem Lucidez.",
                    sucesso = out("""
                        Ao tocar o bronze morno, você vê por um instante a própria mão, mais magra, com uma pulseira de hospital. Nela está escrito "Sessão 47". Você se lembra de ter tocado nessa porta antes.
                        """, abala("1d2", Alvo.TODOS), xp(20)),
                    palavras = listOf("porta", "encostar", "tocar", "mão")),
                opcao("olhar_atras", "Olhar para trás, para a escadaria", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12),
                    sucesso = out("No alto da escada, uma freira ergue um lampião e grita. A água abafa a voz, mas vocês conseguem ler os lábios dela. \"Acordem!\"", xp(15)),
                    falha = out("Vocês procuram o início da escada. Os degraus desaparecem na escuridão.", abala("1")),
                    palavras = listOf("olhar", "trás", "escada", "subir")),
                opcao("acordar", "Acordar", DECIDIR, "O sino está tocando.",
                    sucesso = out("O som de um sino interrompe o sonho. Vocês acordam na pensão com gosto de sal na boca. Todos vocês se lembram da mesma porta de bronze.", next = "c1_madrugada"),
                    palavras = listOf("acordar", "sino", "despertar")),
            ),
        ),
        Scene(
            "c1_madrugada", 1, "Três e trinta e três", "largo", "cena_madrugada",
            """
            Vocês estão acordados, de volta aos quartos da pensão. São 3h33. O sino da igreja da vila está tocando.

            Pela janela, vocês veem Dona Iracema e os vizinhos descendo a rua de pijama. Todos cantam a mesma melodia. Mesmo de olhos abertos, parecem estar dormindo.

            Os primeiros já chegaram à praia e continuam andando para dentro do mar.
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
                        Vocês seguem os moradores à distância. Na praia, eles entram na água até a cintura. Uma freira de véu cinza passa entre eles. Cada pessoa que ela toca acorda e volta à areia. Quando vocês se aproximam, a freira desaparece.
                        """, xp(25), next = "c1_praia"),
                    falha = out("Você chuta uma lata no escuro da rua. Trinta cabeças se viram ao mesmo tempo, com os mesmos olhos abertos e vazios, e começam a andar na direção de vocês.", combate = "e_sonambulos"),
                    palavras = listOf("seguir", "esconder", "escondidos", "procissão")),
                opcao("janela", "Ficar na janela, olhando", DECIDIR, "Vocês observam a praia sem intervir. A cena pode causar perda de Lucidez.",
                    sucesso = out("""
                        Da janela, vocês veem a água chegar ao queixo dos moradores. Uma criança afunda e não volta à superfície. Vocês correm para a praia.
                        """, horror(13, "1", "1d4", "a vila entrando no mar"), next = "c1_praia"),
                    palavras = listOf("janela", "olhar", "ficar", "assistir")),
            ),
        ),
        Scene(
            "c1_praia", 1, "A Praia do Breu", "praia", "cena_praia",
            """
            Na praia, alguns moradores acordam assustados, sem saber como chegaram ali. Outros continuam dormindo em pé, com água pela cintura, voltados para a ilha do asilo.

            No cais, Mestre Arrais liga o motor. "A maré cobriu as pedras! Se querem ir pra ilha, embarquem agora!"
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
                        Vocês entram no mar gelado e chamam os moradores pelo nome. Uma menina acorda nos braços de vocês e pede pela mãe. A mãe desperta ao lado dela. Quando o barco apita, vocês já tiraram mais de vinte pessoas da água.
                        """, relacao("vila", 1), acalma("1"), xp(30)),
                    falha = out("Vocês levam os moradores até a areia, mas eles continuam dormindo. Assim que vocês os soltam, voltam para a água. Arrais apita do barco.", abala("1", Alvo.ATIVO)),
                    palavras = listOf("acordar", "água", "agua", "gente", "pessoas", "salvar")),
                opcao("embarcar", "Correr para o barco de Mestre Arrais", MOVER, "A travessia para a ilha.",
                    sucesso = out("Vocês pulam no barco, encharcados. Arrais acelera sem esperar ninguém sentar.", se(noFlag("arrais_aceita"), marca("arrais_aceita")), next = "c2_travessia",
                        conforme = listOf(
                            flag("arrais_pago") to "Ele bate no bolso da camisa, onde guardou o dinheiro. \"A volta está paga. Desta vez eu trago vocês de volta.\"",
                            noFlag("arrais_pago") to "\"Vocês não pagaram a volta\", ele diz, sem olhar. \"Não importa. Eu vim buscar vocês. Eu devia isso.\"",
                        )),
                    umaVez = false, palavras = listOf("barco", "embarcar", "arrais", "ilha", "atravessar", "travessia")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Na praia, salvar quem está na água ou correr para o barco."),
        ),
    )
}
