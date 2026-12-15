package cronicas.engine.campaign

import cronicas.engine.GlossaryTerm

/**
 * Palavras de época, ou pouco usadas no Brasil de hoje, que aparecem nas campanhas.
 * Durante o jogo, ficam sublinhadas no texto e explicam o sentido quando tocadas.
 * A aba Glossário do diário reúne as que já apareceram.
 * Ao escrever um texto novo com palavra assim, inclua-a aqui. O GlossaryTest confere que todo termo
 * listado aparece de fato no texto da campanha.
 */
object Glossarios {
    private fun t(term: String, meaning: String, vararg forms: String) = GlossaryTerm(term, meaning, forms.toList())

    /** Nomes de perícias do jogo que não são palavras do dia a dia. */
    private val regras = listOf(
        t("Ladinagem", "Perícia do jogo: abrir fechaduras, desarmar armadilhas e pegar coisas sem ser notado."),
        t("Arcanismo", "Perícia do jogo: conhecer magia, símbolos antigos e fenômenos sobrenaturais."),
    )

    // Palavras que aparecem em mais de uma aventura.
    private val taverna = t("taverna", "Bar antigo, com bebida, comida e às vezes quartos. O dono é o taverneiro.", "tavernas", "taverneiro", "taverneira")
    private val gibao = t("gibão", "Casaco curto e justo, de couro ou tecido grosso, usado antigamente por homens e soldados.")
    /** Vila de pescadores: Brisaleira e o Breu. */
    private val litoral = listOf(
        t("caiada", "Pintada de cal, uma tinta branca e barata feita de pedra calcária.", "caiadas", "caiado", "caiados"),
        t("craca", "Bicho marinho pequeno, de casca dura, que vive grudado em pedras e cascos de barco.", "cracas"),
        t("cisterna", "Reservatório de água, quase sempre embaixo da terra.", "cisternas"),
    )

    val brisaleira = listOf(
        t("faroleira", "Quem mora no farol e cuida para que a luz nunca se apague.", "faroleiro", "faroleiras", "faroleiros"),
        t("Consórcio", "Aqui, uma companhia de comerciantes de Porto Aurífero que controla o sal e os portos da costa. Não tem relação com o consórcio de carros de hoje.", "Consórcio do Sal Branco"),
        t("passadiço", "Caminho estreito de pedras que liga a vila ao farol e só aparece na maré baixa."),
        t("estivador", "Trabalhador do porto que carrega e descarrega os barcos.", "estivadores"),
        t("besta leve", "Besta: arma antiga que dispara flechas curtas, os virotes, a partir de um arco preso numa coronha. Mira-se como uma espingarda."),
        t("besteiro", "Soldado armado com besta, arma antiga que dispara flechas curtas.", "besteiros"),
        t("frei", "Título dos frades, religiosos que vivem em convento: Frei Anselmo."),
        t("casaca", "Paletó comprido e elegante, com abas atrás."),
        t("atracadouro", "Lugar onde os barcos encostam e são amarrados."),
        t("salmoura", "Água com muito sal, usada nas salinas e para conservar peixe."),
        t("salinas", "Terrenos com tanques rasos onde a água do mar evapora e deixa o sal.", "salina"),
        t("maré grande", "A maré mais alta do mês, que vem na lua cheia ou na lua nova. A água sobe mais e as ondas ficam mais fortes."),
        t("alcaide", "Nome antigo de quem governa uma vila, como um prefeito."),
        t("madrepérola", "A camada brilhante, com reflexos de arco-íris, do lado de dentro das conchas."),
        t("penedo", "Rochedo grande à beira-mar.", "penedos"),
        t("falésias", "Paredões altos de rocha à beira do mar.", "falésia"),
        t("ilhota", "Ilha pequena."),
        t("couraça", "Armadura que protege o peito e as costas."),
        t("bengala-espada", "Bengala com uma lâmina escondida dentro."),
        t("estalagmites", "Pontas de pedra que crescem do chão das grutas, formadas por gotas de água com minerais.", "estalagmite"),
        t("escrivão", "Funcionário que escreve e registra documentos e contratos."),
        t("magistrados", "Juízes e autoridades da justiça.", "magistrado"),
        t("carcereiros", "Guardas encarregados de uma prisão.", "carcereiro"),
        t("caserna", "Alojamento de soldados. \"Língua de caserna\" é o jeito de falar de quem foi soldado."),
    ) + litoral + taverna + gibao + t("vielas", "Ruas estreitas.", "viela") + regras

    /** Capítulo 2 da Luz de Brisaleira: as palavras do capítulo 1 que voltam e as do mar que recua. */
    val brisaleira2 = listOf(
        t("faroleiro", "Quem mora no farol e cuida para que a luz nunca se apague.", "faroleira", "faroleiros", "faroleiras"),
        brisaleira.first { it.term == "Consórcio" },
        brisaleira.first { it.term == "passadiço" },
        brisaleira.first { it.term == "maré grande" },
        brisaleira.first { it.term == "alcaide" },
        brisaleira.first { it.term == "penedo" },
        brisaleira.first { it.term == "falésias" },
        brisaleira.first { it.term == "casaca" },
        brisaleira.first { it.term == "magistrados" },
        t("recife", "Fileira de rochas logo abaixo da superfície do mar, perto da costa. Protege a baía das ondas grandes. Os Filhos do Recife tiram o nome dele."),
        t("escafandro", "Roupa antiga de mergulho, com capacete de metal e uma mangueira que manda ar de cima, de um barco.", "escafandros"),
        t("luneta", "Tubo com lentes para ver de longe, usado por marinheiros."),
        t("grilhões", "Argolas de ferro presas a uma corrente, para prender os pulsos ou os tornozelos de um prisioneiro.", "grilhão"),
        t("escotilha", "Abertura com tampa no casco ou no piso de um navio.", "escotilhas"),
        t("convés", "O piso de cima de um navio, a céu aberto."),
        t("popa", "A parte de trás de um navio."),
        t("proa", "A parte da frente de um navio."),
        t("leme", "Peça na parte de trás do barco que muda a direção dele."),
        t("lacre", "Cera derretida que fecha cartas e documentos, com a marca de quem os mandou."),
        t("pergaminho", "Couro fino de animal, preparado para escrever, usado antes do papel comum."),
        t("carta régia", "Documento assinado pelo rei que dá um direito, um cargo ou uma terra a alguém."),
        t("Superintendente", "Chefe que comanda outros chefes. No Consórcio, manda nos inspetores."),
        t("vazante", "A maré baixando, quando o mar se afasta da praia. Aqui, também o nome de um canto do Recife: o Canto da Vazante."),
        t("florete", "Espada fina e leve, feita para estocar com a ponta."),
        t("contramestre", "Marinheiro que comanda a tripulação logo abaixo do capitão."),
        t("salgadeiras", "Mulheres que salgam o peixe para ele durar sem estragar.", "salgadeira"),
        t("gazua", "Ferro torto usado para abrir fechaduras sem a chave.", "gazuas"),
        t("piche", "Massa preta e grudenta usada para vedar barcos e não deixar a água entrar."),
        t("virotes", "Flechas curtas e grossas, disparadas por bestas.", "virote"),
        t("trouxas", "Embrulhos de roupa e objetos amarrados num pano, para carregar nas costas.", "trouxa"),
        t("lamparinas", "Pequenas lâmpadas a óleo, com pavio.", "lamparina"),
        regras.first(),
    ) + litoral.filter { it.term == "craca" } + taverna

    val coroa = listOf(
        t("estalagem", "Hospedaria antiga, com comida e cama para viajantes.", "estalagens"),
        t("estalajadeira", "Dona da estalagem.", "estalajadeiro"),
        t("moleiro", "Quem trabalha no moinho, moendo grãos para fazer farinha.", "moleiros", "moleira"),
        t("regedor", "Chefe da aldeia, que a governa em nome do barão."),
        t("lavradores", "Gente que trabalha na terra, plantando e colhendo.", "lavrador"),
        t("bardo", "Músico e contador de histórias que viaja de lugar em lugar.", "bardos"),
        t("tabardo", "Túnica sem mangas usada por cima da armadura, com o brasão do senhor a quem o soldado serve.", "tabardos"),
        t("cota de malha", "Armadura feita de pequenos anéis de ferro entrelaçados."),
        t("elmo", "Capacete de metal de uma armadura.", "elmos"),
        t("florete", "Espada fina e leve, feita para estocar com a ponta.", "floretes"),
        t("balista", "Besta gigante montada numa base, que dispara virotes do tamanho de lanças.", "balistas"),
        t("virotes", "Flechas curtas e grossas, disparadas por bestas e balistas.", "virote"),
        t("forcado", "Garfo grande de cabo comprido, usado na roça para mexer palha e feno.", "forcados"),
        t("sinete", "Anel com o brasão do dono, usado para carimbar a cera que fecha as cartas."),
        t("grimório", "Livro de feitiços.", "grimórios"),
        t("tributos", "Pagamento que um senhor exige de quem vive nas terras dele.", "tributo"),
        t("necromante", "Feiticeiro que levanta e comanda os mortos.", "necromantes", "necromancia"),
        t("carniçal", "Morto-vivo que se alimenta de carne de cadáveres.", "carniçais"),
        t("erva-moura", "Planta de frutinhas pretas, venenosa em doses altas."),
        t("freixo", "Árvore de madeira dura e flexível, boa para cabos e bengalas."),
        t("clava", "Porrete pesado de guerra.", "clavas"),
        t("sopé", "A base de uma montanha, onde a subida começa."),
        t("em riste", "Apontada para a frente, pronta para atacar."),
        t("ossário", "Lugar onde se guardam os ossos dos mortos.", "ossários"),
        t("cripta", "Câmara de sepulturas embaixo de uma igreja ou de um castelo.", "criptas"),
        t("covil", "Esconderijo de fera ou de bandidos."),
        t("matilha", "Grupo de lobos ou de cães que caçam juntos.", "matilhas"),
        t("runas", "Letras antigas gravadas em pedra ou metal; algumas guardam magia.", "runa"),
        t("barão", "Nobre dono das terras do vale. A baronesa é a mulher que governa no lugar dele.", "barões", "baronesa"),
    ) + taverna + gibao + regras

    val terror = listOf(
        t("asilo", "Em 1926, \"asilo\" era o nome dos hospitais psiquiátricos (os asilos de alienados). Hoje a palavra lembra casa de idosos, mas aqui é um hospício.", "asilos"),
        t("Arrais", "Arrais é quem comanda um barco. Na vila, o barqueiro é chamado assim: Mestre Arrais."),
        t("mil-réis", "O dinheiro do Brasil em 1926. O real só surgiria em 1994."),
        t("lampião", "Lanterna a querosene ou a gás, usada antes de a luz elétrica chegar às vilas.", "lampiões"),
        t("pincenê", "Óculos sem hastes, presos ao nariz por uma mola."),
        t("barbitúrico", "Calmante forte, usado na época para fazer dormir. Hoje quase não se receita.", "barbitúricos"),
        t("éter", "Líquido de cheiro forte, usado nos hospitais antigos para anestesiar."),
        t("gazuas", "Ferramentas de ladrão para abrir fechaduras sem a chave.", "gazua"),
        t("fornilho", "A parte do cachimbo onde vai o fumo."),
        t("hidroterapia", "Tratamento psiquiátrico da época: o paciente passava horas em banhos, às vezes preso dentro da banheira."),
        t("trapiche", "Cais pequeno de madeira, com depósito, onde os barcos encostam."),
        t("légua", "Medida antiga de distância, perto de 6 km. Meia légua dá uns 3 km.", "léguas"),
        t("beata", "Mulher muito religiosa, que passa boa parte do dia rezando na igreja.", "beatas"),
        t("noviça", "Moça que se prepara para virar freira.", "noviças"),
        t("rendeiras", "Mulheres que fazem renda à mão, um trabalho de linha tradicional do litoral.", "rendeira"),
        t("coreto", "Palco coberto no meio da praça, onde a banda tocava nos dias de festa."),
        t("vigário", "Padre responsável pela igreja de uma vila."),
        t("Matriz", "A igreja principal da vila. O Largo da Matriz é a praça em frente a ela."),
        t("sacristia", "Sala ao lado do altar onde o padre guarda as roupas da missa e os livros de registro."),
        t("batina", "Roupa preta e comprida que os padres usavam."),
        t("terço", "Colar de contas usado para rezar, uma oração por conta.", "terços"),
        t("púlpito", "Tribuna alta de onde o padre fazia o sermão."),
        t("Quaresma", "Os quarenta dias antes da Páscoa, tempo de jejum e oração."),
        t("metrônomo", "Aparelho que marca um ritmo com batidas regulares, usado por músicos."),
        t("divã", "Sofá sem encosto onde o paciente se deitava durante a consulta."),
        t("Requiem aeternam", "Começo de uma oração em latim pelos mortos: \"Dai-lhes, Senhor, o descanso eterno\"."),
        t("Irmandade", "Associação religiosa de leigos, comum nas vilas da época. Aqui, o grupo de enfermeiros que serve ao Dr. Ferraz."),
        t("pensão", "Casa onde se aluga quarto, com comida incluída.", "pensões"),
        t("sobrado", "Casa de dois andares."),
        t("sonâmbulos", "Pessoas que andam enquanto dormem.", "sonâmbulo", "sonâmbula", "sonâmbulas"),
    ) + litoral + regras
}
