package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

object CoroaAct3 {
    private val aliados = CoroaWorld.aliados
    private val sabePalavra = any(item("pergaminho_sono"), flag("palavra_sono"))

    private fun fim(id: String, titulo: String, narracao: String, brief: String) = Scene(
        id, 3, titulo, "covil", CoroaWorld.endings.first { it.id == id }.image, narracao.trimIndent(), aiBrief = brief,
        onEnter = listOf(marco("final"), xp(150), missao("q_coroa", 2,
            if (id == "fim_sombrio" || id == "fim_chamas") QuestStatus.FALHOU else QuestStatus.CONCLUIDA)),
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
        opcao("${id}_aliados", "Enfrentar o dragão Vharzul com os aliados", LUTAR, "Balistas, machados e flechas ajudam vocês.",
            requer = aliados, combate = "e_dragao_aliados", sucesso = out("\"Agora!\", grita alguém, e uma chuva de flechas, machados e virotes de balista acerta o dragão."), umaVez = false,
            palavras = listOf("lutar", "dragão", "matar", "enfrentar", "aliados")),
    )

    val scenes = listOf(
        Scene(
            "c3_sope", 3, "A base do Monte Fendido", "monte", "cena_monte",
            """
            Vocês chegam à base do Monte Fendido. O chão treme e pedras rolam pela encosta.

            A ponte leva direto ao Portão Velho. Os orcs podem ajudar num ataque de frente. Há também uma passagem escondida nas minas. Para encontrá-la, vocês precisam de um mapa ou de um guia goblin.
            """.trimIndent(),
            variants = listOf(
                flag("orcs_aliados") to "Ugra e a Horda esperam o seu sinal, de machados nas mãos.",
                flag("castelo_aliado") to "Brunilda posiciona as balistas numa rocha alta, apontadas para a fenda.",
                flag("pacto_goblin") to "Gorgolho aponta um buraco entre as pedras: \"Por ali! Gorgolho conhece todos os túneis!\"",
                flag("morvan_alerta") to "Lá no alto, luzes verdes piscam no Portão Velho: alguém avisou Morvan que vocês estão vindo.",
                flag("lua_ritual_pronto") to "A lua nova já chegou e o ritual começou lá embaixo: cada minuto conta, e Morvan sabe disso.",
                flag("ritual_atrasado") to "As luzes verdes do Portão Velho estão apagadas: a carta falsa atrasou o ritual, e Morvan ainda espera notícias.",
                flag("promessa_recusada") to "Sem a Horda, o sopé está quieto demais. O caminho do Portão Velho que Ugra indicou continua lá, esperando.",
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
            Assim que vocês pisam na ponte, um troll de três metros sai do riacho e bloqueia a passagem. Ele carrega um tronco no ombro e usa um saco de pano como babador.

            "Grumbo cobra pedágio! Querem passar? Paguem ou resolvam uma charada!"
            """.trimIndent(),
            aiBrief = "Ponte de pedra estreita sobre um riacho fumegante. Grumbo, um troll enorme, guloso e bobo, cobra pedágio ou pede uma charada. Também dá para lutar ou enganá-lo.",
            onEnter = listOf(revela("ponte")),
            choices = listOf(
                opcao("charada", "Propor uma charada ao troll", CONVERSAR, "Teste de Inteligência. Se ele adivinhar, quer briga.",
                    teste = testeAtributo(Attr.INT, 12, vantagemSe = any(classe("mago"), origem("aprendiz"), origem("estalajadeiro"), flag("portao_velho_indicado")), porque = "Você conhece charadas de sobra / Ugra avisou que o troll cobra pedágio"),
                    sucesso = out("\"Quanto mais se tira, maior fica. O que é?\" Grumbo pensa um pouco e desiste. Quando vocês respondem \"um buraco\", ele ri tanto que cai sentado no riacho. O caminho está livre.", xp(30), next = "c3_ossario"),
                    falha = out("\"Uma pedra!\", grita Grumbo, errado, mas convencido de que acertou. \"Grumbo ganhou! Agora Grumbo come!\"", combate = "e_troll"),
                    palavras = listOf("charada", "enigma", "adivinha", "propor")),
                opcao("pagar", "Pagar o pedágio", CONVERSAR, "Até 20 coroas. Grumbo aceita uma ou mais.", parcial = true,
                    sucesso = out("Grumbo morde cada moeda para ver se é de verdade e sai da frente, satisfeito. \"Volta sempre! Paga sempre!\"", ouro(-20), next = "c3_ossario"),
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
            Vocês descem pelos túneis da mina, passando por carrinhos tombados. As vigas de madeira estão podres e o ar fica cada vez mais quente.

            De repente, o chão vibra. Alguns segundos depois, vibra de novo. É o ritmo da respiração de algo enorme lá embaixo.
            """.trimIndent(),
            variants = listOf(flag("pacto_goblin") to "Gorgolho vai na frente, com a panela na cabeça e uma vela na mão, sussurrando \"por aqui, por aqui\"."),
            aiBrief = "Túneis apertados e quentes das minas velhas dos goblins, que levam por um caminho secreto ao salão do dragão. Dá para se perder.",
            onEnter = listOf(revela("monte")),
            choices = listOf(
                opcao("guiar", "Encontrar o caminho até o salão do dragão", INVESTIGAR, "Teste de Sobrevivência. Se falhar, vocês se perdem e saem no ossário.",
                    teste = teste(Skill.SOBREVIVENCIA, 13, vantagemSe = any(flag("pacto_goblin"), item("mapa_minas")), porque = "Um goblin guia vocês / Vocês têm o mapa dos túneis"),
                    sucesso = out("Vocês descem por túneis cada vez mais quentes até uma fresta na parede. Do outro lado, lá embaixo, está o salão do dragão, e ninguém sabe que vocês estão ali.", marca("chegada_secreta"), xp(30), next = "c3_salao"),
                    falha = out("Um túnel desaba atrás de vocês. Tossindo poeira, vocês encontram outra saída... que dá direto no ossário dos mineiros mortos.", dano("1d6", Alvo.TODOS), next = "c3_ossario"),
                    palavras = listOf("caminho", "guiar", "encontrar", "túneis", "descer")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c3_ossario", 3, "O ossário dos mineiros", "monte", "cena_ossario",
            """
            Vocês entram no corredor onde os anões guardavam os ossos dos mineiros. Velas verdes iluminam as paredes cobertas de crânios.

            Quando vocês dão o primeiro passo, os crânios viram na direção do grupo. Ossos começam a se soltar das paredes.
            """.trimIndent(),
            variants = listOf(
                flag("orcs_no_portao") to "Atrás de vocês, a Horda de Ugra segura o portão e grita para vocês seguirem em frente.",
                flag("castelo_aliado") to "Brunilda e os soldados da guarda ocupam a entrada do ossário, de lanças abaixadas: \"A gente segura os mortos aqui. Desçam.\"",
                flag("lua_velas_portao") to "As velas verdes do ossário já estão todas acesas, em fileiras: o ritual foi preparado com tempo de sobra.",
                item("amuleto_osso") to "O amuleto de osso está tão quente que fumega.",
            ),
            aiBrief = "Ossário dos mineiros anões, com paredes de crânios e velas verdes. Esqueletos e carniçais de Morvan se levantam. No fim, uma escadaria desce para o salão do dragão.",
            choices = listOf(
                opcao("lutar", "Lutar contra os mortos do ossário", LUTAR, "Combate contra esqueletos e carniçais.",
                    combate = "e_ossario", sucesso = out("Vocês formam uma linha e avançam entre as velas verdes."),
                    palavras = listOf("lutar", "atacar", "mortos", "esqueletos")),
                opcao("esgueirar", "Atravessar o ossário apagando as velas pelo caminho", FURTIVO, "Teste de Furtividade. Sem as velas, os mortos não enxergam.",
                    teste = teste(Skill.FURTIVIDADE, 14, vantagemSe = any(classe("ladino"), all(flag("plano_bom"), noFlag("lua_velas_portao"))), porque = "Você sabe sumir nas sombras / Vocês planejaram bem"),
                    sucesso = out("Vela por vela, vocês apagam as chamas verdes. Os crânios perdem o rumo e voltam a dormir. Vocês descem a escadaria em silêncio.", xp(30), next = "c3_salao"),
                    falha = out("Uma vela cai e rola pelo chão, ainda acesa. Todos os crânios se viram ao mesmo tempo.", combate = "e_ossario"),
                    palavras = listOf("esgueirar", "velas", "apagar", "furtivo", "silêncio")),
                opcao("expulsar", "Erguer o símbolo sagrado e expulsar os mortos", DECIDIR, "Teste de Intuição. Só um clérigo pode tentar.",
                    requer = classe("clerigo"), mostrarBloqueada = true,
                    teste = testeAtributo(Attr.INU, 13),
                    sucesso = out("A luz da Aurora explode do seu símbolo sagrado. Os mortos se encolhem contra as paredes, e os ossos se desfazem em pó. O caminho está livre.", xp(40), next = "c3_salao"),
                    falha = out("A luz vacila. Alguns mortos recuam, mas os carniçais avançam, famintos.", combate = "e_ossario"),
                    palavras = listOf("expulsar", "símbolo", "sagrado", "aurora", "prece")),
                opcao("guarda_segura", "Deixar a guarda segurar o ossário e descer para o salão", MOVER, "Brunilda e os soldados ficam para trás, lutando entre os crânios.",
                    requer = flag("castelo_aliado"),
                    sucesso = out("\"Vão!\" Brunilda crava a lança num esqueleto e os soldados fecham a fileira atrás de vocês. Vocês descem a escadaria com o som da batalha ficando para trás.", marca("guarda_no_ossario"), next = "c3_salao"),
                    palavras = listOf("guarda", "brunilda", "segurar", "descer", "soldados")),
                opcao("horda", "Deixar a Horda segurar os mortos e correr para baixo", MOVER, "Os orcs ficam para trás, lutando.",
                    requer = flag("orcs_no_portao"),
                    sucesso = out("\"VÃO!\", berra Ugra, partindo um esqueleto ao meio. Vocês correm entre os orcs e os mortos e descem a escadaria.", next = "c3_salao"),
                    palavras = listOf("horda", "orcs", "correr", "segurar")),
            ),
            improv = Improv(successEffects = listOf(xp(5))),
        ),
        Scene(
            "c3_salao", 3, "O salão da Fauce Rubra", "covil", "cena_salao_dragao",
            """
            Vharzul, o dragão, dorme sobre uma pilha de moedas. O calor já derreteu parte do ouro.

            Esqueletos guardam o altar onde o mago Morvan ergue a Coroa de Brasa. A cada palavra do ritual, o dragão se mexe.
            """.trimIndent(),
            variants = listOf(
                flag("chegada_secreta") to "Vocês estão numa fresta no alto da parede, escondidos. Ninguém sabe que estão aqui.",
                flag("capturados") to "Vocês estão de joelhos, amarrados, entre os esqueletos. Mas as cordas estão frouxas, e os mortos não sabem dar nós.",
                all(flag("aldemar_aliado"), noFlag("chegada_secreta")) to "Aldemar aperta o cajado. \"Morvan\", ele chama. O necromante para por um instante.",
                all(flag("morvan_alerta"), noFlag("chegada_secreta")) to "Morvan sorri ao ver vocês. \"Rodrigo mandou lembranças. Eu estava esperando.\"",
                flag("lua_ritual_pronto") to "O ritual já vai longe: a coroa arde sobre o altar e o dragão se mexe a cada palavra. Não há tempo para plano bonito.",
                flag("ritual_atrasado") to "Morvan olha para a entrada a cada instante, esperando um mensageiro que não vem. O ritual ainda não começou de verdade.",
            ),
            aiBrief = "O covil do dragão: caverna imensa e quente, ouro derretido, Vharzul dormindo e se mexendo. Morvan, o necromante, no altar diante da cabeça do dragão, ergue a Coroa de Brasa e recita o ritual para dominá-lo. Esqueletos o protegem.",
            npcs = listOf("morvan"),
            onEnter = listOf(revela("covil"), conhece("morvan"), pista("nome_morvan")),
            choices = lutarMorvan("lutar") + listOf(
                opcao("roubar", "Pegar a coroa de surpresa antes que Morvan reaja", FURTIVO, "Teste de Acrobacia. Se falhar, a luta começa.",
                    requer = noFlag("lua_ritual_pronto"),
                    teste = teste(Skill.ACROBACIA, 15, vantagemSe = any(all(flag("chegada_secreta"), noFlag("lua_corvos"), noFlag("corvos_avisaram")), classe("ladino"), flag("mensageiro_capturado"), flag("ritual_atrasado")), porque = "Ninguém viu vocês chegarem / Mãos rápidas são o seu ofício / Vocês sabem onde ele espera a coroa / O ritual atrasou"),
                    sucesso = out("Você pega a coroa e rola para longe do ouro derretido. Os esqueletos se dispersam e Morvan foge. O ritual parou, mas o dragão já começou a acordar.", ganha("coroa_brasa"), marca("morvan_fugiu"), marca("ritual_interrompido"), marco("coroa"), missao("q_coroa", 1), xp(60), next = "c3_despertar"),
                    falha = out("Morvan gira o cajado sem nem olhar. \"Previsível.\" Os mortos fecham o cerco.", dano("1d6")),
                    palavras = listOf("roubar", "arrancar", "coroa", "agarrar", "saltar")),
                opcao("roubar_tarde", "Pegar a coroa com o ritual já começado", FURTIVO, "Teste de Acrobacia mais difícil: a lua nova chegou e Morvan já está no meio das palavras.",
                    requer = flag("lua_ritual_pronto"),
                    teste = teste(Skill.ACROBACIA, 17, vantagemSe = any(classe("ladino"), flag("mensageiro_capturado")), porque = "Mãos rápidas são o seu ofício / Vocês sabem onde ele espera a coroa"),
                    sucesso = out("Você pega a coroa e rola para longe do ouro derretido. Os esqueletos se dispersam e Morvan foge. O ritual parou, mas o dragão já começou a acordar.", ganha("coroa_brasa"), marca("morvan_fugiu"), marca("ritual_interrompido"), marco("coroa"), missao("q_coroa", 1), xp(60), next = "c3_despertar"),
                    falha = out("Morvan gira o cajado sem nem olhar. \"Tarde demais.\" Os mortos fecham o cerco.", dano("1d6")),
                    palavras = listOf("roubar", "arrancar", "coroa", "agarrar", "saltar")),
                opcao("aldemar", "Deixar Aldemar enfrentar o antigo aprendiz", CONVERSAR, "Teste de Persuasão para apoiar as palavras do mago.",
                    requer = all(flag("aldemar_aliado"), clue("plano_morvan")), mostrarBloqueada = true,
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = any(flag("palavra_sono"), flag("ritual_atrasado")), porque = "Vocês também sabem a Palavra / O ritual atrasou e Morvan está inseguro"),
                    sucesso = out("""
                        "Morvan, assim que esse dragão abrir os olhos, ele vai devorar você." Morvan hesita ao ouvir o aviso de Aldemar. O mago aproveita e o prende com correntes de luz.

                        A coroa cai aos pés de vocês. Vharzul já está acordando.
                        """, ganha("coroa_brasa"), marca("morvan_derrotado"), marco("coroa"), missao("q_coroa", 1), relacao("aldemar", 1), xp(80), next = "c3_despertar"),
                    falha = out("Morvan ri. \"Ainda com sermões, velho?\" Uma onda de frio joga Aldemar no chão.", dano("1d6")),
                    palavras = listOf("aldemar", "mestre", "aprendiz", "convencer")),
            ),
            improv = Improv(successEffects = listOf(xp(5)), note = "Morvan é vaidoso e despreza Aldemar; o dragão está quase acordando e cada barulho alto o agita."),
        ),
        Scene(
            "c3_ritual", 3, "A coroação sombria", "covil", "cena_ritual",
            """
            Morvan sobe no focinho de Vharzul e começa a colocar a Coroa de Brasa entre os chifres do dragão. Um dos olhos de Vharzul se abre.

            Faltam poucos segundos para a coroa tocar a cabeça do dragão e completar o ritual.
            """.trimIndent(),
            aiBrief = "Morvan está prestes a pousar a coroa na cabeça do dragão que acorda. Última chance de impedir.",
            npcs = listOf("morvan"),
            choices = listOf(
                opcao("saltar", "Saltar sobre Morvan para interromper o ritual", ARRISCAR, "Teste de Atletismo.",
                    teste = teste(Skill.ATLETISMO, 14, vantagemSe = classe("guerreiro"), porque = "Você foi treinado para esse tipo de loucura"),
                    sucesso = out("Você escala o focinho do dragão em três passos e se joga sobre Morvan. Os dois rolam pelo ouro, e a coroa cai nas suas mãos. O necromante foge pelas sombras. O dragão abre o outro olho.", ganha("coroa_brasa"), marca("morvan_fugiu"), marco("coroa"), missao("q_coroa", 1), xp(40), next = "c3_despertar"),
                    falha = out("Você escorrega no ouro derretido. Quando levanta a cabeça, a coroa já está entre os chifres do dragão.", next = "fim_sombrio"),
                    palavras = listOf("saltar", "correr", "pular", "impedir")),
                opcao("flecha", "Atirar na coroa para tirá-la das mãos de Morvan", ARRISCAR, "Teste de Destreza. Só quem tem arco ou besta pode tentar.",
                    requer = any(classe("arqueiro"), classe("batedor")), mostrarBloqueada = true,
                    teste = testeAtributo(Attr.DES, 13),
                    sucesso = out("A flecha acerta o aro da coroa com um estalo metálico. A Coroa de Brasa voa longe e cai aos seus pés. Morvan, desarmado, foge pelas sombras.", ganha("coroa_brasa"), marca("morvan_fugiu"), marco("coroa"), missao("q_coroa", 1), xp(40), next = "c3_despertar"),
                    falha = out("A flecha passa a um dedo da coroa. Tarde demais.", next = "fim_sombrio"),
                    palavras = listOf("atirar", "flecha", "arco", "mirar")),
                opcao("contra_feitico", "Pedir a Aldemar que interrompa o feitiço", DECIDIR, "O velho mago ainda tem um truque.",
                    requer = flag("aldemar_aliado"), mostrarBloqueada = true,
                    sucesso = out("Aldemar grita uma única palavra, e a coroa salta das mãos de Morvan como se tivesse levado um coice. O necromante foge. Aldemar cai sentado, exausto: \"Peguem logo essa coisa!\"", ganha("coroa_brasa"), marca("morvan_fugiu"), marco("coroa"), missao("q_coroa", 1), next = "c3_despertar"),
                    palavras = listOf("aldemar", "contrafeitiço", "mago", "magia")),
            ),
        ),
        Scene(
            "c3_despertar", 3, "O despertar do dragão", "covil", "cena_dragao",
            """
            Vharzul levanta a cabeça. O chão treme e o ouro derretido escorre pela caverna. O dragão olha para a Coroa de Brasa nas mãos de vocês.

            "Ladrões! Essa coroa é minha!"
            """.trimIndent(),
            variants = listOf(
                aliados to "Atrás de vocês, seus aliados se espalham pelo salão, prontos para o que vier.",
                clue("verdade_coroa") to "Vocês sabem o que a coroa é de verdade: uma brasa arrancada do peito desse dragão.",
                flag("palavra_sono") to "As sílabas da Palavra de Sono estão na ponta da língua.",
                all(noFlag("palavra_sono"), item("pergaminho_sono")) to "O pergaminho com a Palavra de Sono está com vocês. Basta ler sem errar.",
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
                    teste = teste(Skill.PERSUASAO, 15, vantagemSe = any(flag("lenda_brasa"), classe("feiticeiro")), porque = "Vocês sabem como agradar um dragão / O fogo do seu sangue fala a língua dele"),
                    sucesso = out("\"Devolvemos o que é seu\", vocês dizem. \"Em troca, Aldária nunca mais verá suas asas.\" O dragão fica em silêncio por uma eternidade. Então abaixa a cabeça até o chão.", relacao("castelo", 1), next = "fim_pacto_fogo"),
                    falha = out("\"Vocês ousam NEGOCIAR com o que me roubaram?\" O fogo sobe pela garganta do dragão.", next = "c3_furia"),
                    palavras = listOf("devolver", "brasa", "paz", "pacto", "negociar", "oferecer")),
            ) + lutarDragao("lutar") + listOf(
                opcao("fugir", "Fugir com a coroa e avisar o vale", MOVER, "O dragão vai atrás de vocês.",
                    sucesso = out("Vocês correm pelos túneis. Atrás, a montanha inteira ruge e se abre.", next = "fim_chamas"),
                    palavras = listOf("fugir", "correr", "avisar", "sair")),
            ),
            improv = Improv(note = "O dragão é vaidoso, antiquíssimo e odeia ladrões; bajulação ganha tempo, mas não resolve nada sozinha."),
        ),
        Scene(
            "c3_furia", 3, "A fúria da Fauce Rubra", "covil", "cena_furia",
            """
            Vharzul abre as asas de uma parede à outra da caverna. O calor faz os olhos de vocês arderem. O dragão avança sem esperar resposta.

            Vocês ainda podem fugir ou ficar e lutar.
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
