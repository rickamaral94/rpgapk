package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

object CoroaAct3 {
    private val aliados = CoroaWorld.aliados
    private val sabePalavra = any(item("pergaminho_sono"), flag("palavra_sono"))

    private fun fim(id: String, titulo: String, narracao: String, brief: String) = Scene(
        id, 3, titulo, "covil", CoroaWorld.endings.first { it.id == id }.image, narracao.trimIndent(), aiBrief = brief,
        onEnter = listOf(marco("final"), xp(150), missao("q_coroa", 2, QuestStatus.CONCLUIDA)),
        choices = emptyList(), ending = true,
    )

    private fun lutarMorvan(id: String) = listOf(
        opcao(id, "Enfrentar Morvan e seus mortos", LUTAR, "Combate contra o necromante.",
            requer = not(aliados), combate = "e_morvan", sucesso = out("Vocês avançam pelo salão quente, entre os mortos."), umaVez = false,
            palavras = listOf("lutar", "morvan", "atacar", "enfrentar", "necromante")),
        opcao("${id}_aliados", "Enfrentar Morvan com os aliados", LUTAR, "Combate contra o necromante, com reforços.",
            requer = aliados, combate = "e_morvan_aliados", sucesso = out("Seus aliados entram atrás de vocês, gritando."), umaVez = false,
            palavras = listOf("lutar", "morvan", "atacar", "enfrentar", "aliados")),
    )

    private fun lutarDragao(id: String) = listOf(
        opcao(id, "Enfrentar a Fauce Rubra", LUTAR, "Um combate extremamente perigoso.",
            requer = not(aliados), combate = "e_dragao", sucesso = out("Vocês erguem as armas contra um dragão. Os bardos vão adorar, se alguém sobreviver para contar."), umaVez = false,
            palavras = listOf("lutar", "dragão", "matar", "enfrentar", "atacar")),
        opcao("${id}_aliados", "Enfrentar a Fauce Rubra com os aliados", LUTAR, "Balistas, machados e flechas ajudam vocês.",
            requer = aliados, combate = "e_dragao_aliados", sucesso = out("'Agora!', grita alguém, e uma chuva de flechas, machados e virotes de balista acerta o dragão."), umaVez = false,
            palavras = listOf("lutar", "dragão", "matar", "enfrentar", "aliados")),
    )

    val scenes = listOf(
        Scene(
            "c3_sope", 3, "O sopé do Monte Fendido", "monte", "cena_monte",
            """
            O Monte Fendido parece uma montanha partida ao meio por um machado de gigante. Da fenda sobe uma fumaça vermelha que cheira a enxofre, e o chão treme de tempos em tempos, como se alguém roncasse lá embaixo. Há três caminhos para dentro: a ponte de pedra sobre o riacho negro, que leva ao Portão Velho dos anões; as bocas das minas velhas dos goblins, escondidas entre as pedras; e o próprio Portão Velho, que pode ser tomado à força, se houver força para isso.
            """.trimIndent(),
            variants = listOf(
                flag("orcs_aliados") to "Ugra e a Horda esperam o seu sinal, de machados nas mãos.",
                flag("castelo_aliado") to "Brunilda posiciona as balistas numa rocha alta, apontadas para a fenda.",
                flag("pacto_goblin") to "Gorgolho aponta um buraco entre as pedras: 'Por ali! Gorgolho conhece todos os túneis!'",
                flag("morvan_alerta") to "Lá no alto, luzes verdes piscam no Portão Velho: alguém avisou Morvan que vocês estão vindo.",
            ),
            aiBrief = "Sopé do Monte Fendido, na noite de lua nova. Fumaça vermelha, enxofre, tremores. Caminhos: a ponte do troll até o Portão Velho dos anões; os túneis secretos dos goblins (se tiverem o mapa ou o pacto com os goblins); ou o ataque frontal ao portão com os orcs (se forem aliados).",
            onEnter = listOf(revela("monte"), revela("ponte"), missao("q_coroa", 1)),
            choices = listOf(
                ir("ponte", "Seguir até a ponte de pedra", "c3_ponte", dica = "O caminho de sempre. Dizem que há um troll.", palavras = listOf("ponte", "troll", "portão", "caminho")),
                opcao("minas", "Entrar pelos túneis secretos das minas", MOVER, "Um caminho que Morvan não vigia.",
                    requer = any(item("mapa_minas"), flag("pacto_goblin")), mostrarBloqueada = true,
                    sucesso = out("Vocês se espremem por uma fenda entre as pedras e entram na escuridão das minas velhas.", next = "c3_minas"),
                    palavras = listOf("minas", "túneis", "goblins", "secreto", "mapa")),
                opcao("assalto", "Atacar o Portão Velho junto com a Horda", DECIDIR, "Os orcs abrem caminho à força até o ossário.",
                    requer = flag("orcs_aliados"), mostrarBloqueada = true,
                    sucesso = out("Ugra solta um brado de guerra, e a Horda sobe a encosta como uma avalanche. O Portão Velho cai em minutos. Lá dentro, porém, os mortos esperam.", relacao("orcs", 1), marca("orcs_no_portao"), xp(20), next = "c3_ossario"),
                    palavras = listOf("atacar", "portão", "horda", "orcs", "assalto")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c3_ponte", 3, "A ponte do troll", "ponte", "cena_ponte",
            """
            A ponte de pedra é estreita, sem parapeito, sobre um riacho de águas negras que fumegam. Assim que vocês pisam nela, a água borbulha e um troll de três metros se levanta, pingando lodo, com uma clava de tronco no ombro e um babador de saco amarrado no pescoço. "Ninguém passa sem pagar! Grumbo cobra pedágio! Ou charada! Grumbo gosta de charada!"
            """.trimIndent(),
            aiBrief = "Ponte de pedra estreita sobre um riacho fumegante. Grumbo, um troll enorme, guloso e bobo, cobra pedágio ou pede uma charada. Também dá para lutar ou enganá-lo.",
            onEnter = listOf(revela("ponte")),
            choices = listOf(
                opcao("charada", "Propor uma charada ao troll", CONVERSAR, "Teste de Inteligência. Se ele adivinhar, quer briga.",
                    teste = testeAtributo(Attr.INT, 12, vantagemSe = any(classe("mago"), origem("aprendiz"), origem("estalajadeiro")), porque = "Você conhece charadas de sobra"),
                    sucesso = out("'O que é, o que é: quanto mais se tira, maior fica?' Grumbo pensa. Pensa mais. Fumaça quase sai das orelhas. 'Desisto! Grumbo desiste!' Vocês respondem: 'um buraco'. O troll gargalha tanto que cai sentado no riacho, e vocês passam.", xp(30), next = "c3_ossario"),
                    falha = out("'Uma pedra!', grita Grumbo, errado, mas convencido de que acertou. 'Grumbo ganhou! Agora Grumbo come!'", combate = "e_troll"),
                    palavras = listOf("charada", "enigma", "adivinha", "propor")),
                opcao("pagar", "Pagar o pedágio", CONVERSAR, "Custa 20 coroas (ou o que vocês tiverem).",
                    sucesso = out("Grumbo morde cada moeda para ver se é de verdade e sai da frente, satisfeito. 'Volta sempre! Paga sempre!'", ouro(-20), next = "c3_ossario"),
                    palavras = listOf("pagar", "pedágio", "moedas", "dinheiro")),
                opcao("lutar", "Abrir caminho à força", LUTAR, "Combate contra o troll.",
                    combate = "e_troll", sucesso = out("Vocês sacam as armas. Grumbo sorri, mostrando dentes do tamanho de telhas."),
                    palavras = listOf("lutar", "atacar", "troll", "força")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Grumbo é bobo, vaidoso e guloso: comida e elogios funcionam."),
        ),
        Scene(
            "c3_minas", 3, "As minas velhas", "monte", "cena_minas",
            """
            As minas velhas são um labirinto de túneis baixos escorados por vigas podres, com trilhos enferrujados e carrinhos tombados. O calor aumenta a cada passo. Em algum lugar lá embaixo, um som rítmico e profundo faz as pedras vibrarem: a respiração de algo enorme.
            """.trimIndent(),
            variants = listOf(flag("pacto_goblin") to "Gorgolho vai na frente, com a panela na cabeça e uma vela na mão, sussurrando 'por aqui, por aqui'."),
            aiBrief = "Túneis apertados e quentes das minas velhas dos goblins, que levam por um caminho secreto ao salão do dragão. Dá para se perder.",
            onEnter = listOf(revela("monte")),
            choices = listOf(
                opcao("guiar", "Encontrar o caminho até o salão do dragão", INVESTIGAR, "Teste de Sobrevivência. Se falhar, vocês se perdem e saem no ossário.",
                    teste = teste(Skill.SOBREVIVENCIA, 13, vantagemSe = any(flag("pacto_goblin"), item("mapa_minas")), porque = "Vocês têm um guia goblin / o mapa dos túneis"),
                    sucesso = out("Vocês descem por túneis cada vez mais quentes até uma fresta na parede. Do outro lado, lá embaixo, está o salão do dragão, e ninguém sabe que vocês estão ali.", marca("chegada_secreta"), xp(30), next = "c3_salao"),
                    falha = out("Um túnel desaba atrás de vocês. Tossindo poeira, vocês encontram outra saída... que dá direto no ossário dos mineiros mortos.", dano("1d6", Alvo.TODOS), next = "c3_ossario"),
                    palavras = listOf("caminho", "guiar", "encontrar", "túneis", "descer")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c3_ossario", 3, "O ossário dos mineiros", "monte", "cena_ossario",
            """
            Depois do Portão Velho, um corredor largo leva ao ossário dos antigos mineiros anões. As paredes são feitas de crânios e ossos empilhados com cuidado, e em cada nicho arde uma vela verde. Quando vocês entram, os crânios todos giram, devagar, para olhar para vocês. Alguns ossos começam a se desprender das paredes.
            """.trimIndent(),
            variants = listOf(
                flag("orcs_no_portao") to "Atrás de vocês, a Horda de Ugra segura o portão e grita para vocês seguirem em frente.",
                item("amuleto_osso") to "O amuleto de osso está tão quente que fumega.",
            ),
            aiBrief = "Ossário dos mineiros anões, com paredes de crânios e velas verdes. Esqueletos e carniçais de Morvan se levantam. No fim, uma escadaria desce para o salão do dragão.",
            choices = listOf(
                opcao("lutar", "Lutar contra os mortos do ossário", LUTAR, "Combate contra esqueletos e carniçais.",
                    combate = "e_ossario", sucesso = out("Vocês formam uma linha e avançam entre as velas verdes."),
                    palavras = listOf("lutar", "atacar", "mortos", "esqueletos")),
                opcao("esgueirar", "Atravessar o ossário apagando as velas pelo caminho", FURTIVO, "Teste de Furtividade. Sem as velas, os mortos não enxergam.",
                    teste = teste(Skill.FURTIVIDADE, 14, vantagemSe = any(classe("ladino"), flag("plano_bom")), porque = "Vocês planejaram bem / sabem sumir nas sombras"),
                    sucesso = out("Vela por vela, vocês apagam as chamas verdes. Os crânios perdem o rumo e voltam a dormir. Vocês descem a escadaria em silêncio.", xp(30), next = "c3_salao"),
                    falha = out("Uma vela cai e rola pelo chão, ainda acesa. Todos os crânios se viram ao mesmo tempo.", combate = "e_ossario"),
                    palavras = listOf("esgueirar", "velas", "apagar", "furtivo", "silêncio")),
                opcao("expulsar", "Erguer o símbolo sagrado e expulsar os mortos", DECIDIR, "Teste de Intuição. Só um clérigo pode tentar.",
                    requer = classe("clerigo"), mostrarBloqueada = true,
                    teste = testeAtributo(Attr.INU, 13),
                    sucesso = out("A luz da Aurora explode do seu símbolo sagrado. Os mortos se encolhem contra as paredes, e os ossos se desfazem em pó. O caminho está livre.", xp(40), next = "c3_salao"),
                    falha = out("A luz vacila. Alguns mortos recuam, mas os carniçais avançam, famintos.", combate = "e_ossario"),
                    palavras = listOf("expulsar", "símbolo", "sagrado", "aurora", "prece")),
                opcao("horda", "Deixar a Horda segurar os mortos e correr para baixo", MOVER, "Os orcs ficam para trás, lutando.",
                    requer = flag("orcs_no_portao"),
                    sucesso = out("'VÃO!', berra Ugra, partindo um esqueleto ao meio. Vocês correm entre os orcs e os mortos e descem a escadaria.", next = "c3_salao"),
                    palavras = listOf("horda", "orcs", "correr", "segurar")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c3_salao", 3, "O salão da Fauce Rubra", "covil", "cena_salao_dragao",
            """
            A escadaria termina numa caverna imensa, tão quente que o ar treme. No chão, montanhas de moedas de ouro derretidas e endurecidas como cera. E sobre elas, enrolado como um gato do tamanho de uma igreja, dorme Vharzul, a Fauce Rubra: escamas cor de ferrugem, chifres como torres, e no peito uma cicatriz escura, onde falta uma brasa.

            Diante da cabeça do dragão, sobre um altar de pedra, um homem pálido de manto de penas de corvo ergue a Coroa de Brasa, que arde como um sol pequeno. Esqueletos formam um círculo ao redor dele. Ele recita em voz alta, e a cada palavra o dragão se mexe no sono.
            """.trimIndent(),
            variants = listOf(
                flag("chegada_secreta") to "Vocês estão numa fresta no alto da parede, escondidos. Ninguém sabe que estão aqui.",
                flag("capturados") to "Vocês estão de joelhos, amarrados, entre os esqueletos. Mas as cordas estão frouxas, e os mortos não sabem dar nós.",
                flag("aldemar_aliado") to "Aldemar, ao lado de vocês, aperta o cajado. 'Morvan', ele chama. O necromante para por um instante.",
                flag("morvan_alerta") to "Morvan sorri ao ver vocês. 'Rodrigo mandou lembranças. Eu estava esperando.'",
            ),
            aiBrief = "O covil do dragão: caverna imensa e quente, ouro derretido, Vharzul dormindo e se mexendo. Morvan, o necromante, no altar diante da cabeça do dragão, ergue a Coroa de Brasa e recita o ritual para dominá-lo. Esqueletos o protegem.",
            npcs = listOf("morvan", "vharzul"),
            onEnter = listOf(revela("covil"), conhece("morvan"), pista("nome_morvan")),
            choices = lutarMorvan("lutar") + listOf(
                opcao("roubar", "Arrancar a coroa das mãos de Morvan num bote", FURTIVO, "Teste de Acrobacia. Se falhar, a luta começa.",
                    teste = teste(Skill.ACROBACIA, 15, vantagemSe = any(flag("chegada_secreta"), classe("ladino")), porque = "Ninguém viu vocês chegarem / mãos rápidas são o seu ofício"),
                    sucesso = out("Você salta da sombra, agarra a coroa e rola pelo ouro derretido. Morvan grita de fúria, o círculo de esqueletos se desfaz, e o necromante foge pelas sombras, amaldiçoando vocês. Mas o ritual, interrompido no meio, deixou o dragão acordando.", ganha("coroa_brasa"), marca("morvan_fugiu"), marca("ritual_interrompido"), marco("coroa"), missao("q_coroa", 1), xp(60), next = "c3_despertar"),
                    falha = out("Morvan gira o cajado sem nem olhar. 'Previsível.' Os mortos fecham o cerco.", dano("1d6")),
                    palavras = listOf("roubar", "arrancar", "coroa", "agarrar", "saltar")),
                opcao("aldemar", "Deixar Aldemar enfrentar o antigo aprendiz", CONVERSAR, "Teste de Persuasão para apoiar as palavras do mago.",
                    requer = all(flag("aldemar_aliado"), clue("plano_morvan")), mostrarBloqueada = true,
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = flag("palavra_sono"), porque = "Vocês também sabem a Palavra"),
                    sucesso = out("""
                        "Morvan, olhe para ele. Olhe de verdade", diz Aldemar. "Ninguém prende um dragão. Ele vai te devorar no instante em que abrir os olhos." Vocês confirmam cada palavra. Morvan hesita, e nesse segundo Aldemar ergue o cajado: correntes de luz prendem o necromante. A Coroa de Brasa cai e rola até vocês. O dragão, porém, já está acordando.
                        """, ganha("coroa_brasa"), marca("morvan_derrotado"), marco("coroa"), missao("q_coroa", 1), relacao("aldemar", 1), xp(80), next = "c3_despertar"),
                    falha = out("Morvan ri. 'Ainda com sermões, velho?' Uma onda de frio joga Aldemar no chão.", dano("1d6")),
                    palavras = listOf("aldemar", "mestre", "aprendiz", "convencer")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Morvan é vaidoso e despreza Aldemar; o dragão está quase acordando e cada barulho alto o agita."),
        ),
        Scene(
            "c3_ritual", 3, "A coroação sombria", "covil", "cena_salao_dragao",
            """
            Morvan sobe no focinho do dragão, a Coroa de Brasa erguida acima da cabeça, recitando a última linha do ritual. A coroa começa a descer devagar entre os chifres de Vharzul, que abre um olho. Ainda dá tempo, por um fio.
            """.trimIndent(),
            aiBrief = "Morvan está prestes a pousar a coroa na cabeça do dragão que acorda. Última chance de impedir.",
            npcs = listOf("morvan"),
            choices = listOf(
                opcao("saltar", "Correr e saltar sobre o necromante", ARRISCAR, "Teste de Atletismo.",
                    teste = teste(Skill.ATLETISMO, 14, vantagemSe = classe("guerreiro"), porque = "Você foi treinado para esse tipo de loucura"),
                    sucesso = out("Você escala o focinho do dragão em três passos e se joga sobre Morvan. Os dois rolam pelo ouro, e a coroa cai nas suas mãos. O necromante foge pelas sombras. O dragão abre o outro olho.", ganha("coroa_brasa"), marca("morvan_fugiu"), marco("coroa"), missao("q_coroa", 1), xp(40), next = "c3_despertar"),
                    falha = out("Você escorrega no ouro derretido. Quando levanta a cabeça, a coroa já está entre os chifres do dragão.", next = "fim_sombrio"),
                    palavras = listOf("saltar", "correr", "pular", "impedir")),
                opcao("flecha", "Atirar na coroa para derrubá-la das mãos dele", ARRISCAR, "Teste de Destreza. Só quem tem arco ou besta pode tentar.",
                    requer = any(classe("arqueiro"), classe("batedor")), mostrarBloqueada = true,
                    teste = testeAtributo(Attr.DES, 13),
                    sucesso = out("A flecha acerta o aro da coroa com um estalo metálico. A Coroa de Brasa voa longe e cai aos seus pés. Morvan, desarmado, foge pelas sombras.", ganha("coroa_brasa"), marca("morvan_fugiu"), marco("coroa"), missao("q_coroa", 1), xp(40), next = "c3_despertar"),
                    falha = out("A flecha passa a um dedo da coroa. Tarde demais.", next = "fim_sombrio"),
                    palavras = listOf("atirar", "flecha", "arco", "mirar")),
                opcao("contra_feitico", "Pedir a Aldemar um contrafeitiço", DECIDIR, "O velho mago ainda tem um truque.",
                    requer = flag("aldemar_aliado"), mostrarBloqueada = true,
                    sucesso = out("Aldemar grita uma única palavra, e a coroa salta das mãos de Morvan como se tivesse levado um coice. O necromante foge. Aldemar cai sentado, exausto: 'Peguem logo essa coisa!'", ganha("coroa_brasa"), marca("morvan_fugiu"), marco("coroa"), missao("q_coroa", 1), next = "c3_despertar"),
                    palavras = listOf("aldemar", "contrafeitiço", "mago", "magia")),
            ),
        ),
        Scene(
            "c3_despertar", 3, "O despertar do dragão", "covil", "cena_dragao",
            """
            O chão treme. O ouro escorre como água. Vharzul, a Fauce Rubra, ergue a cabeça imensa, e os olhos de ouro derretido se fixam em vocês, ou melhor, na coisa que vocês seguram: a Coroa de Brasa. A voz dele enche a caverna como um trovão abafado.

            "LADRÕES. Vocês têm o que é MEU."
            """.trimIndent(),
            variants = listOf(
                aliados to "Atrás de vocês, seus aliados se espalham pelo salão, prontos para o que vier.",
                clue("verdade_coroa") to "Vocês sabem o que a coroa é de verdade: uma brasa arrancada do peito desse dragão.",
                sabePalavra to "As sílabas da Palavra de Sono estão na ponta da língua... ou no pergaminho.",
            ),
            aiBrief = "O dragão Vharzul despertou, furioso, e exige a brasa da coroa de volta. O grupo tem a Coroa de Brasa e precisa decidir: dizer a Palavra de Sono (se a conhece), devolver a brasa em troca de paz (se sabe o segredo), lutar ou fugir.",
            npcs = listOf("vharzul"),
            onEnter = listOf(conhece("vharzul"), missao("q_coroa", 2)),
            choices = listOf(
                opcao("palavra", "Erguer a coroa e dizer a Palavra de Sono", DECIDIR, "Teste de Intuição. O dragão volta a dormir por mais trezentos anos.",
                    requer = all(item("coroa_brasa"), sabePalavra), mostrarBloqueada = true,
                    teste = testeAtributo(Attr.INU, 13, vantagemSe = flag("palavra_sono"), porque = "Vocês sabem as sílabas de cor"),
                    sucesso = out("As sílabas antigas saem firmes. A coroa brilha como um sol, e os olhos do dragão começam a pesar.", next = "fim_sono"),
                    falha = out("Uma sílaba sai errada. O dragão ruge, e o fogo sobe pela garganta dele.", next = "c3_furia"),
                    palavras = listOf("palavra", "sono", "dormir", "coroa", "sílabas")),
                opcao("devolver", "Oferecer a brasa de volta em troca da paz do vale", CONVERSAR, "Teste de Persuasão. O dragão fica livre, mas pode partir.",
                    requer = all(item("coroa_brasa"), clue("verdade_coroa")), mostrarBloqueada = true,
                    teste = teste(Skill.PERSUASAO, 15, vantagemSe = any(flag("lenda_brasa"), classe("feiticeiro")), porque = "Vocês sabem bajular um dragão / o fogo do seu sangue fala a língua dele"),
                    sucesso = out("'Devolvemos o que é seu', vocês dizem. 'Em troca, Aldária nunca mais verá suas asas.' O dragão fica em silêncio por uma eternidade. Então abaixa a cabeça até o chão.", relacao("castelo", 1), next = "fim_pacto_fogo"),
                    falha = out("'Vocês ousam NEGOCIAR com o que me roubaram?' O fogo sobe pela garganta do dragão.", next = "c3_furia"),
                    palavras = listOf("devolver", "brasa", "paz", "pacto", "negociar", "oferecer")),
            ) + lutarDragao("lutar") + listOf(
                opcao("fugir", "Fugir com a coroa e avisar o vale", MOVER, "O dragão vai atrás de vocês.",
                    sucesso = out("Vocês correm pelos túneis. Atrás, a montanha inteira ruge e se abre.", next = "fim_chamas"),
                    palavras = listOf("fugir", "correr", "avisar", "sair")),
            ),
            improv = Improv(note = "O dragão é vaidoso, antiquíssimo e odeia ladrões; bajulação ganha tempo, mas não resolve nada sozinha."),
        ),
        Scene(
            "c3_furia", 3, "A fúria da Fauce Rubra", "covil", "cena_dragao",
            """
            Vharzul se ergue inteiro, e as asas abertas tocam as duas paredes do salão. O calor queima a pele e seca os olhos. Não há mais conversa possível: ou vocês lutam, ou correm.
            """.trimIndent(),
            aiBrief = "O dragão está totalmente desperto e furioso. Restam lutar ou fugir.",
            npcs = listOf("vharzul"),
            onEnter = listOf(dano("1d6", Alvo.TODOS)),
            choices = lutarDragao("lutar") + listOf(
                opcao("fugir", "Fugir pelos túneis", MOVER, "O vale vai sofrer as consequências.",
                    sucesso = out("Vocês correm, com o fogo lambendo as paredes atrás.", next = "fim_chamas"),
                    palavras = listOf("fugir", "correr", "sair")),
            ),
        ),
        fim("fim_sono", "O Sono do Dragão", "O dragão volta a dormir sob o Monte Fendido.", "Final: a Palavra de Sono foi dita com a coroa; o dragão dorme de novo e a coroa volta à cripta."),
        fim("fim_dragao", "A Queda da Fauce Rubra", "O dragão foi morto no coração da montanha.", "Final: o dragão Vharzul foi morto pelos heróis."),
        fim("fim_pacto_fogo", "O Pacto do Fogo", "A brasa volta ao dragão, que parte para o norte.", "Final: os heróis devolveram a brasa ao dragão, que partiu prometendo nunca voltar a Aldária."),
        fim("fim_chamas", "O Vale em Chamas", "O dragão desperto queima o vale.", "Final: o dragão escapou, livre e furioso, e queimou parte do vale."),
        fim("fim_sombrio", "O Senhor do Dragão", "Morvan domina o dragão com a coroa.", "Final sombrio: Morvan pousou a coroa no dragão e o dominou."),
    )
}
