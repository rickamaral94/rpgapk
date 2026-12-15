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
            É junho de 1926. O último ônibus da noite para em Sant'Ana do Breu. Vocês se conhecem ao descer do ônibus e descobrem que todos receberam a mesma carta.

            "Venham ao Breu antes da lua nova. Ele sabe o nome de vocês. Vocês prometeram."

            Quem escreveu foi a Irmã Celeste, do Asilo Santa Clara do Mar. A lua nova começa amanhã. Do outro lado do canal, na ilha onde fica o asilo, só uma janela está acesa.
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
                        Os carimbos mostram que todas as cartas foram postadas em Sant'Ana do Breu há três semanas, no mesmo dia, às 3h33. A essa hora, o correio estava fechado. Você passa o dedo no papel e a tinta ainda borra.
                        """, pista("carimbo"), xp(10)),
                    falha = out("O carimbo diz Sant'Ana do Breu, três semanas atrás, 3h33. Alguém carimbou uma carta de madrugada. Você guarda o papel e limpa os dedos na calça: a tinta borrou.", pista("carimbo")),
                    palavras = listOf("carta", "reler", "ler", "carimbo", "lampião")),
                opcao("motorista", "Perguntar ao motorista por que tanta pressa", CONVERSAR, "Teste de Persuasão.",
                    teste = teste(Skill.PERSUASAO, 10),
                    sucesso = out("""
                        O motorista segura o volante. "Na lua nova, quem dorme aqui acaba andando até o mar sem acordar."

                        Ele olha para vocês pela janela, com mais atenção. "Espera aí. Eu já trouxe vocês aqui antes, não foi?" E arranca sem esperar resposta.
                        """, xp(10)),
                    falha = out("'Boa noite', diz o motorista, e arranca com a porta ainda aberta."),
                    palavras = listOf("motorista", "pressa", "perguntar", "jardineira", "ônibus")),
                opcao("ilha", "Olhar a janela acesa do outro lado do canal", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12, vantagemSe = origem("breu"), porque = "Você nasceu aqui e conhece essa ilha"),
                    sucesso = out("""
                        A luz da janela pisca em três grupos de três. Uma mulher de véu encosta a mão no vidro. Antes que vocês reconheçam o rosto dela, a luz se apaga.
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
            Ao entrarem na Pensão Iracema, vocês ouvem a dona cantarolar uma música familiar. O relógio atrás do balcão parou às 3h33.

            "Boa noite, meus filhos. Os quartos estão prontos."

            Vocês ainda nem se apresentaram. Mesmo assim, cada chave no balcão já tem o nome de um de vocês.
            """.trimIndent(),
            revisit = "Vocês voltam à Pensão Iracema. O relógio atrás do balcão continua parado às 3h33, e as chaves com os nomes de vocês esperam no gancho.",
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
                        Embaixo de cada nome há uma data quase apagada. Junho de 1919.

                        Dona Iracema explica. "Foi a Irmã Celeste que encomendou essas chaves. Ela me disse que um dia vocês iam voltar."
                        """, horror(10, "0", "1", "as chaves com os seus nomes"), xp(10)),
                    palavras = listOf("chaves", "nomes", "plaquinhas", "examinar", "balcão")),
                opcao("jantar", "Aceitar o caldo de peixe de Dona Iracema", CONVERSAR, "Descanso curto. Ela canta enquanto vocês comem.",
                    sucesso = out("""
                        Enquanto vocês tomam o caldo, Dona Iracema canta baixinho. "Dorme, dorme, sem descer, que lá embaixo tem quem quer. Dorme, dorme, sem sonhar, que quem sonha vai pro mar."

                        Vocês sabem a letra inteira. Ninguém lembra onde aprendeu a música.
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
            Na praça da vila, uma mulher reza nos degraus da igreja. Os moradores observam vocês pelas janelas.

            No chão do coreto há dezenas de portas desenhadas a giz. A chuva apagou o que estava escrito abaixo delas.

            Ao norte ficam a igreja e o cemitério. A rua ao sul desce até o cais.
            """.trimIndent(),
            revisit = "Vocês voltam ao Largo da Matriz. A beata continua rezando nos degraus, e as portas de giz continuam no coreto. A igreja e o cemitério ficam ao norte; a rua ao sul desce até o cais; a pensão fica logo atrás.",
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
                        A mulher aperta seu pulso. "Eu rezo pra ficar acordada. Às 3h33 o sino toca e quem está dormindo desce pra praia e entra no mar. Poucos voltam."

                        Ela aponta para a torre. "Desde a Quaresma, o sino toca sozinho."
                        """, pista("sino_sozinho"), relacao("vila", 1), xp(10)),
                    falha = out("A beata não responde. Só reza mais rápido, olhando para o mar."),
                    palavras = listOf("beata", "velha", "terço", "rezar", "senhora")),
                opcao("coreto", "Examinar os desenhos de portas no coreto", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 11),
                    sucesso = out("""
                        Debaixo dos desenhos de giz, vocês encontram portas iguais riscadas na madeira há anos. Sob uma delas ainda dá para ler "Não esqueça". A letra parece a sua.
                        """, horror(11, "0", "1", "a letra no coreto"), xp(15)),
                    falha = out("Portas e mais portas a giz, borradas pela chuva. Crianças desenham coisas estranhas em vilas estranhas."),
                    palavras = listOf("coreto", "desenhos", "portas", "giz", "chão")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Moradores assustados podem falar dos sonâmbulos se abordados com cuidado."),
        ),
        Scene(
            "c1_igreja", 1, "A Igreja de Sant'Ana", "igreja", "cena_igreja",
            """
            O padre está sentado no primeiro banco, com uma garrafa de cachaça aos pés. Ele reconhece vocês de imediato. "São vocês que a Irmã Celeste chamou? Podem se sentar."

            Há uma poça de água salgada junto à pia onde o padre faz os batismos. Pela porta aberta da sacristia, vocês veem os livros que registram os batismos, casamentos e mortes da vila.
            """.trimIndent(),
            revisit = "Vocês voltam à igreja. Padre Elias continua no primeiro banco, com a garrafa aos pés, e a poça de água salgada não secou.",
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
                        O padre abre o livro de mortes da vila. Na última semana de junho de 1919, ele registrou trinta e uma mortes por febre no asilo. Os nomes de vocês estão na lista.

                        "Assinei sem ver os corpos. O doutor mandou os caixões fechados." O padre arranca a página e entrega a vocês.
                        """, pista("obitos"), ganha("registro_1919"), marca("obitos_vistos"), marco("obitos"), missao("q_1919", 0), relacao("vila", 1),
                        horror(13, "1", "1d6", "os próprios nomes entre os mortos"), xp(25)),
                    falha = out("'Os mortos são de Deus e do livro', diz o padre, e põe a garrafa no colo. 'Não são de forasteiro.' Os olhos dele vão até a sacristia, e voltam depressa."),
                    palavras = listOf("livro", "óbitos", "obitos", "registro", "1919", "mortos")),
                opcao("sacristia", "Entrar escondido na sacristia e procurar o livro de óbitos", FURTIVO, "Teste de Furtividade.",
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
            No alto do morro, vocês encontram trinta e uma sepulturas sem nome. Todas as cruzes estão voltadas para o mar e trazem a mesma inscrição. "Febre, 1919."

            A terra afundou sobre os túmulos. Perto do portão, há flores murchas ao redor de uma cruz nova.
            """.trimIndent(),
            revisit = "Vocês sobem de novo ao cemitério. As trinta e uma cruzes continuam viradas para o mar, e as flores murchas continuam junto à cruz nova.",
            variants = listOf(
                delirio(4) to "Você ouve, muito baixinho, alguém cantando a cantiga do Breu debaixo da terra. A voz vem de uma das trinta e uma covas.",
            ),
            aiBrief = "Cemitério no morro, de frente para o mar, com cruzes viradas para a água. Trinta e uma covas iguais da 'febre de 1919', afundadas. Uma cruz nova: 'Irmã Celeste do Mar, 1901–1926', enterrada sem corpo há três semanas.",
            onEnter = listOf(revela("cemiterio")),
            choices = listOf(
                opcao("cruz", "Ler a cruz nova perto do portão", INVESTIGAR, "Sem teste.",
                    sucesso = out("""
                        A cruz traz o nome de Irmã Celeste e a data da morte: três semanas atrás. Preso na cruz, um bilhete do coveiro diz: "Enterro sem corpo. O mar não devolveu."

                        Vocês olham o carimbo da carta. Ela foi postada no mesmo dia. Celeste escreveu para vocês no dia em que morreu.
                        """, pista("tumulo_celeste"), missao("q_celeste", 0), horror(12, "0", "1d3", "a data no túmulo"), xp(15)),
                    palavras = listOf("cruz", "nova", "celeste", "túmulo", "ler")),
                opcao("covas", "Examinar as covas afundadas de 1919", INVESTIGAR, "Teste de Investigação.",
                    teste = teste(Skill.INVESTIGACAO, 12, vantagemSe = origem("estudante"), porque = "Você já viu covas antes, por dentro"),
                    sucesso = out("""
                        A terra cedeu e deixou parte de um caixão à vista. Dentro dele vocês encontram um pente, uma medalha e um botão de roupa de hospital. Não há ossos. Só areia molhada, ainda quente, misturada com conchas e algas.
                        """, pista("febre_1919"), horror(12, "0", "1d3", "os caixões cheios de mar"), xp(20)),
                    falha = out("A terra das covas é úmida e cheira a mar, não a terra. Vocês não têm coragem de cavar mais."),
                    palavras = listOf("covas", "1919", "febre", "caixão", "cavar", "examinar")),
                opcao("cova_aberta", "Deitar na cova afundada (só você ouve alguém chamando lá de baixo)", ARRISCAR, "Só quem delira vê esta opção. Custa Lucidez, mas mostra a verdade.",
                    requer = delirio(4),
                    sucesso = out("""
                        Você se deita sobre a cova e sente o corpo afundar. Por um instante, vê uma igreja no fundo do mar. Há pessoas sentadas nos bancos e uma enorme porta de bronze sob o prédio.

                        Alguém puxa sua camisa. Você está de volta ao cemitério, cuspindo areia.
                        """, pista("igreja_afundada"), abala("1d2"), xp(20)),
                    palavras = listOf("deitar", "cova", "chamado")),
                ir("ir_largo", "Descer de volta ao largo", "c1_largo", palavras = listOf("descer", "largo", "voltar")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "O cemitério guarda os mortos de 1919 e os túmulos sem corpo dos que entraram no mar."),
        ),
        Scene(
            "c1_cais", 1, "O Cais dos Pescadores", "cais", "cena_cais",
            """
            Só há um barco a motor no cais. Um velho fuma na parte da frente do barco branco. Para a chuva não apagar o fumo, ele vira o cachimbo de cabeça para baixo.

            Do outro lado do canal, vocês avistam a ilha do asilo.
            """.trimIndent(),
            revisit = "Vocês voltam ao cais. Mestre Arrais continua no barco branco, com o cachimbo virado para baixo.",
            variants = listOf(
                flag("arrais_aceita") to "Mestre Arrais já preparou o barco. 'Hoje de madrugada, na maré cheia', ele lembra.",
                delirio(4) to "Debaixo do trapiche, entre os pilares, há rostos na água. Muitos. Eles não respiram, porque não precisam.",
            ),
            aiBrief = "Cais de madeira podre sobre a água escura. Mestre Joaquim Arrais, velho barqueiro de olho leitoso, é o único que atravessa para a ilha, e só de noite, na maré cheia. Ele lembra de ter levado os investigadores para lá em 1919.",
            npcs = listOf("arrais"),
            onEnter = listOf(revela("cais"), conhece("arrais")),
            choices = listOf(
                opcao("pagar", "Pagar adiantado a viagem de volta, como ele pede", DECIDIR, "Custa 10 mil-réis.", requer = noFlag("arrais_pago"),
                    sucesso = out("""
                        Arrais conta as notas com cuidado, uma por uma, e guarda no bolso da camisa, junto do peito. "Quem paga a volta, volta", ele diz. "Em 1919 ninguém pagou."
                        """, ouro(-10), marca("arrais_pago"), marca("arrais_aceita"), relacao("vila", 1)),
                    palavras = listOf("pagar", "volta", "dinheiro", "viagem")),
                opcao("convencer", "Convencer Arrais a levar vocês sem cobrar", CONVERSAR, "Teste de Persuasão.", requer = noFlag("arrais_aceita"),
                    teste = teste(Skill.PERSUASAO, 13, vantagemSe = any(origem("marinheiro"), origem("breu")), porque = "Gente do mar entende gente do mar"),
                    sucesso = out("O velho cospe na água. 'Eu devo isso a vocês. Hoje de madrugada, na maré cheia. Mas a volta... a volta eu não garanto.'", marca("arrais_aceita"), xp(10)),
                    falha = out("'Sem pagar a volta, ninguém atravessa no meu barco', diz Arrais, e vira o rosto para o mar."),
                    palavras = listOf("convencer", "levar", "atravessar", "barco", "ilha")),
                opcao("agua", "Olhar a água entre os pilares do trapiche", INVESTIGAR, "Teste de Percepção.",
                    teste = teste(Skill.PERCEPCAO, 12),
                    sucesso = out("""
                        Entre os pilares do cais, vocês veem uma rua de pedra no fundo do canal. Há luzes verdes acesas nas janelas das casas submersas. Arrais avisa sem se virar. "Não olha por muito tempo. Dá vontade de descer."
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
            Já passa da meia-noite. O calendário do quarto ainda marca 1919, sete anos atrás.

            A porta do guarda-roupa está entreaberta. Vocês têm certeza de que a fecharam.
            """.trimIndent(),
            variants = listOf(
                all(noFlag("tiao_dorme"), noFlag("tiao_desfeito")) to "No fim do corredor, uma porta está trancada por fora. Do outro lado, algo arranha a madeira. Vocês ouvem gotas caírem no assoalho.",
                flag("tiao_desfeito") to "O quarto dos fundos está vazio. Só restam água e algas no chão.",
                flag("tiao_dorme") to "Agora a pensão está quieta. No fim do corredor, a porta dos fundos está aberta, e Tião dorme numa cama encharcada.",
                delirio(4) to "Dentro do guarda-roupa, alguém respira. E alguém está dizendo o seu nome, com a sua própria voz.",
            ),
            aiBrief = "Noite na pensão. Siga o estado atual do quarto dos fundos. Um guarda-roupa entreaberto num dos quartos. Dormir leva ao sonho compartilhado.",
            npcs = listOf("iracema"),
            choices = listOf(
                opcao("fundos", "Destrancar a porta dos fundos", LUTAR, "Vocês podem encontrar quem está fazendo barulho.",
                    combate = "e_tiao", sucesso = out("Você puxa a tranca de ferro. A porta se abre sozinha, para dentro, e a água escorre pelo assoalho até os seus pés."),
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
                        Dentro do guarda-roupa você vê uma versão de si de sete anos atrás, de cabeça raspada e roupa de hospital. Uma mão molhada agarra seu pulso.

                        "O sino acorda as pessoas. Não deixe que seja a criança."

                        Quando você olha de novo, só há cabides.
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
            No sonho, vocês caminham pelo fundo do mar usando roupas de hospital. Conseguem andar sem respirar.

            Uma escada leva a uma igreja de torre quebrada. Debaixo dela há uma enorme porta de bronze. As letras gravadas no metal se movem.

            A porta está aberta só um palmo. Do outro lado, uma voz chama cada um de vocês pelo nome.
            """.trimIndent(),
            aiBrief = "O primeiro sonho compartilhado: os investigadores andam de mãos dadas no fundo do mar, de camisola de hospital, até uma igreja afundada e uma porta de bronze entreaberta, de onde algo diz seus nomes com um som de ralo.",
            onEnter = listOf(descanso(true), pista("sonho_comum"), marco("sonho"), horror(12, "1", "1d4", "o sonho da porta")),
            choices = listOf(
                opcao("porta", "Encostar a mão na porta de bronze", ARRISCAR, "Custa Lucidez. Vocês vão entender alguma coisa.",
                    sucesso = out("""
                        Ao tocar o bronze morno, você vê por um instante a própria mão, mais magra, com uma pulseira de hospital. Nela está escrito "Sessão 47". Você se lembra de ter tocado nessa porta antes.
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
            Às 3h33, o sino da igreja toca. Da janela da pensão, vocês veem os moradores saírem descalços, de olhos abertos. Todos cantarolam a mesma música.

            Dona Iracema e a beata que rezava nos degraus da igreja estão na fila. Ao chegar à praia, os primeiros entram no mar sem parar de andar.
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
                opcao("janela", "Ficar na janela, olhando", DECIDIR, "Ver tudo tem um preço.",
                    sucesso = out("""
                        Da janela, vocês veem a água chegar ao queixo dos moradores. Uma criança afunda e não volta à superfície. Vocês correm para a praia.
                        """, horror(13, "1", "1d4", "a vila entrando no mar"), next = "c1_praia"),
                    palavras = listOf("janela", "olhar", "ficar", "assistir")),
            ),
        ),
        Scene(
            "c1_praia", 1, "A Praia do Breu", "praia", "cena_praia",
            """
            Dezenas de moradores estão parados dentro do mar, de frente para a ilha. Os que acordaram na areia não sabem como chegaram ali.

            No cais, Mestre Arrais liga o motor do barco branco e acena para vocês. "A maré tá cheia! Se quiserem chegar à ilha, tem que ser agora. Depois, só na próxima lua!"

            Uma janela do asilo volta a se acender.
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
                    falha = out("Vocês puxam, gritam, sacodem. As pessoas não acordam; só andam de novo para dentro do mar assim que vocês soltam. Arrais apita, desesperado.", abala("1", Alvo.ATIVO)),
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
