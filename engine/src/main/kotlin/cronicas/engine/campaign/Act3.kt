package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

object Act3 {
    private val conheceCanto = any(clue("cancao_ilda"), flag("canto_passagem"), flag("ilda_resgatada"))
    private val aliadoRecife = all(rel("recife", 2), noFlag("recife_inimigo"))

    private fun fim(id: String, titulo: String, narracao: String, brief: String) = Scene(
        id, 3, titulo, "farol", World.endings.first { it.id == id }.image, narracao.trimIndent(), aiBrief = brief,
        onEnter = listOf(marco("final"), xp(150), missao("q_farol", 2,
            if (id == "fim_bruma") QuestStatus.FALHOU else QuestStatus.CONCLUIDA)) +
            if (id == "fim_luz" || id == "fim_pacto") listOf(se(flag("aceitou"), ouro(25))) else emptyList(),
        choices = emptyList(), ending = true,
    )

    val scenes = listOf(
        Scene(
            "a3_descida", 3, "A descida", "farol", "cena_gruta_eco",
            """
            A maré já começa a subir. Vocês precisam entrar na Gruta do Eco, debaixo do farol.

            Há dois caminhos. Um alçapão no porão do farol dá acesso ao antigo reservatório de água. A outra entrada fica no mar, onde as ondas já batem com força nas pedras.
            """.trimIndent(),
            variants = listOf(flag("ilda_resgatada") to "Ilda vem junto, apoiada no cajado e de queixo erguido. \"Conheço essa gruta melhor do que a minha cozinha.\""),
            aiBrief = "Início do Ato III, ao entardecer da maré grande, no Penedo do Vigia. Duas entradas para a Gruta do Eco: o alçapão da cisterna no porão do farol (exige chave) ou a boca da gruta pelo mar.",
            onEnter = listOf(revela("gruta_eco"), missao("q_farol", 1)),
            choices = listOf(
                opcao("alcapao", "Abrir o alçapão da cisterna com a chave do farol", MOVER, "Caminho seguro e silencioso.",
                    requer = all(item("chave_farol"), noFlag("mercenario_ressentido")), mostrarBloqueada = true,
                    sucesso = out("A chave gira com um rangido. Uma escada de ferro desce para a escuridão úmida, e um eco distante repete cada passo de vocês.", marca("entrada_silenciosa"), next = "a3_porta"),
                    palavras = listOf("alçapão", "chave", "cisterna", "porão")),
                opcao("alcapao_emboscada", "Descer pelo alçapão da cisterna", MOVER, "Rosa avisou: o mercenário ressentido pode estar esperando lá embaixo.",
                    requer = all(item("chave_farol"), flag("mercenario_ressentido")), mostrarBloqueada = true,
                    combate = "e_emboscada_eco",
                    sucesso = out("A chave gira com um rangido. Vocês descem devagar, de armas na mão — e fazem bem."),
                    palavras = listOf("alçapão", "chave", "cisterna", "porão", "emboscada")),
                opcao("barco", "Entrar pelo mar num barco do Recife", MOVER, "Os Filhos do Recife conhecem a passagem.",
                    requer = any(flag("barco_recife"), aliadoRecife), mostrarBloqueada = true,
                    sucesso = out("Um barco estreito do Recife desliza entre as rochas, guiado por quem conhece cada corrente, e entra na gruta pela boca do mar.", marca("entrada_silenciosa"), next = "a3_porta"),
                    palavras = listOf("barco", "mar", "aliados", "recife")),
                opcao("bote_rosa", "Entrar pelo mar no bote de Rosa Vidal", MOVER, "Rosa conhece as rotas dos contrabandistas.",
                    requer = all(flag("rosa_aliada"), not(any(flag("barco_recife"), aliadoRecife))),
                    sucesso = out("Rosa rema em silêncio por uma rota de contrabandistas, colada às rochas, e põe o bote dentro da gruta sem que ninguém veja. \"Daqui em diante é com vocês.\"", marca("entrada_silenciosa"), next = "a3_porta"),
                    palavras = listOf("bote", "rosa", "mar", "aliados")),
                opcao("nadar", "Nadar até a boca da gruta", ARRISCAR, "Teste de Atletismo. Arriscado, mas sempre possível.",
                    teste = teste(Skill.ATLETISMO, 13, vantagemSe = origem("pescador"), porque = "Você conhece essas correntes"),
                    sucesso = out("Vocês enfrentam as ondas e se arrastam para dentro da gruta, encharcados mas inteiros.", next = "a3_porta"),
                    falha = out("As ondas fortes jogam vocês contra as rochas antes de cuspi-los dentro da gruta.", dano("1d6", Alvo.TODOS), next = "a3_porta"),
                    umaVez = false, palavras = listOf("nadar", "mar", "ondas")),
            ),
        ),
        Scene(
            "a3_porta", 3, "A parede de madrepérola", "gruta_eco", "cena_porta_canto",
            """
            No fundo da Gruta do Eco, uma parede de madrepérola, o material brilhante das conchas, bloqueia a passagem. Dá para ver a luz dourada da Pedra-Aurora através dela.

            Cada passo de vocês produz um eco. Por um instante, parece que alguém responde do outro lado.
            """.trimIndent(),
            aiBrief = "Fundo da Gruta do Eco: uma parede de madrepérola luminosa esconde a pedra, cujo brilho dourado pulsa atrás dela. A gruta ecoa cada som. A parede responde a canto.",
            onEnter = listOf(revela("gruta_eco")),
            choices = listOf(
                opcao("cantar", "Cantar a canção dos faroleiros", DECIDIR, "A parede responde ao canto certo.",
                    requer = conheceCanto, mostrarBloqueada = true,
                    sucesso = out("Três notas para a maré, duas para a lua, uma para quem se foi. A madrepérola se abre como uma flor, e a Pedra-Aurora flutua devagar até as mãos de vocês, quente como um coração.", ganha("pedra_aurora"), marco("pedra"), xp(40), next = "a3_confronto"),
                    palavras = listOf("cantar", "canção", "canto")),
                opcao("decifrar", "Ouvir como os sons se repetem na gruta", INVESTIGAR, "Teste de Arcanismo.",
                    teste = teste(Skill.ARCANISMO, 15, vantagemSe = any(clue("coracao_recife"), flag("berco_cantado")), porque = "Vocês entendem a natureza da pedra"),
                    sucesso = out("Você percebe que os ecos formam uma melodia e a imita nota por nota. A parede se abre, relutante, e a pedra desliza até vocês.", ganha("pedra_aurora"), marco("pedra"), xp(40), next = "a3_confronto"),
                    falha = out("Os ecos se embaralham em sua cabeça até virar dor."),
                    palavras = listOf("decifrar", "ecos", "padrão", "magia")),
                opcao("forcar", "Quebrar a parede à força", ARRISCAR, "Teste de Atletismo. Sempre funciona, mas a pedra pode rachar mais.",
                    teste = teste(Skill.ATLETISMO, 14),
                    sucesso = out("A madrepérola estala e cede. A pedra cai em suas mãos — e uma nova rachadura corre pela superfície dela como um raio.", ganha("pedra_aurora"), marca("pedra_rachada"), marco("pedra"), xp(20), next = "a3_confronto"),
                    falha = out("Horas de golpes. Estilhaços cortam as mãos de todos. Quando a parede finalmente cede, a pedra está mais rachada do que nunca.", dano("2d4", Alvo.TODOS), ganha("pedra_aurora"), marca("pedra_rachada"), marco("pedra"), next = "a3_confronto"),
                    palavras = listOf("quebrar", "forçar", "parede", "golpear")),
            ),
        ),
        Scene(
            "a3_confronto", 3, "Vozes na gruta", "gruta_eco", "cena_confronto",
            """
            Vocês pegam a Pedra-Aurora. Logo em seguida, a luz de várias tochas ilumina a entrada da gruta. Pelo barulho dos passos na água, há gente se aproximando.
            """.trimIndent(),
            variants = listOf(
                not(flag("acordo_consorcio")) to "Lázaro Quina entra com seus homens, ajeitando as luvas brancas. \"Obrigado por fazerem o trabalho difícil. Agora, a pedra.\"",
                any(flag("acordo_consorcio"), flag("recife_inimigo")) to "Do lado do mar, Taren salta das pedras com guerreiros do Recife: \"O coração volta para casa hoje!\"",
                all(not(flag("acordo_consorcio")), not(flag("recife_inimigo"))) to "Atrás deles, pelo lado do mar, os Filhos do Recife observam em silêncio, arpões em punho, esperando para ver o que vocês farão.",
                flag("rosa_aliada") to "Rosa Vidal e alguns Lanternas Pardas se posicionam discretamente ao lado de vocês.",
                flag("quina_primeiro") to "Quina já estava na gruta quando vocês chegaram, com cordas e tochas preparadas. Ele sorri como quem esperava visita.",
                all(prazo(6), noFlag("quina_primeiro")) to "A maré grande já bate na boca da gruta. Não há mais tempo para negociar com calma: é agora.",
            ),
            aiBrief = "Assim que o grupo pega a pedra, rivais chegam à gruta: Quina e seus homens (se o grupo não fez acordo com o Consórcio) e/ou Taren com guerreiros do Recife (se o grupo se aliou ao Consórcio ou ficou inimigo do Recife). Pode haver luta, mediação ou fuga.",
            npcs = listOf("quina", "taren"),
            choices = listOf(
                opcao("mediar", "Contar a todos a verdade sobre as Lanternas Falsas", CONVERSAR, "Teste de Persuasão. Pode encerrar o impasse sem sangue.",
                    requer = any(item("diario_primeiro"), flag("verdade_revelada")), mostrarBloqueada = true,
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = any(flag("ilda_resgatada"), flag("rosa_aliada")), porque = "Ilda confirma cada palavra / Rosa confirma cada palavra"),
                    sucesso = out("""
                        Vocês contam a história da Noite das Lanternas Falsas, e a gruta repete cada palavra, como se cem vozes falassem junto.
                        """, marca("paz_mediada"), se(not(flag("acordo_consorcio")), marca("quina_recuou")), relacao("recife", 1), xp(100), next = "a3_decisao",
                        conforme = listOf(
                            item("diario_primeiro") to "As páginas do diário de Aurélio Brisa passam de mão em mão à luz das tochas.",
                            all(not(flag("acordo_consorcio")), flag("rosa_aliada")) to "Rosa Vidal é a primeira a guardar a espada: \"Ninguém aqui vai morrer por um roubo de cento e vinte anos.\" Os mercenários a seguem.",
                            all(not(flag("acordo_consorcio")), noFlag("rosa_aliada")) to "O mais velho dos homens de Quina abaixa a besta: \"Não vou morrer por um roubo de cento e vinte anos.\" Os outros fazem o mesmo.",
                            not(flag("acordo_consorcio")) to "Sem ninguém para dar ordens, Lázaro Quina recua para as sombras e some pelo túnel.",
                            any(flag("acordo_consorcio"), flag("recife_inimigo")) to "Taren crava o arpão na areia e baixa a cabeça. Atrás dele, os guerreiros do Recife fazem o mesmo.",
                            all(not(flag("acordo_consorcio")), not(flag("recife_inimigo"))) to "Do lado do mar, os Filhos do Recife abaixam os arpões.",
                        )),
                    falha = out("As palavras se perdem no barulho da água e dos insultos. Ninguém está ouvindo — as armas sobem."),
                    palavras = listOf("ler", "confissão", "diário", "mediar", "paz")),
                opcao("lutar_quina", "Enfrentar Lázaro Quina", LUTAR, "Combate final contra o Consórcio.",
                    requer = not(flag("acordo_consorcio")),
                    combate = "e_final_quina", sucesso = out("Vocês se colocam entre Quina e a pedra."), umaVez = false,
                    palavras = listOf("quina", "lutar", "enfrentar", "atacar")),
                opcao("lutar_taren", "Enfrentar Taren", LUTAR, "Combate final contra os guerreiros do Recife.",
                    requer = any(flag("acordo_consorcio"), flag("recife_inimigo")),
                    combate = "e_final_taren", sucesso = out("Vocês erguem as armas contra Taren."), umaVez = false,
                    palavras = listOf("taren", "lutar", "enfrentar")),
                opcao("escapar", "Fugir com a pedra pelo túnel submerso", FURTIVO, "Teste de Furtividade. Se falhar, a luta começa.",
                    teste = teste(Skill.FURTIVIDADE, 15, vantagemSe = all(flag("entrada_silenciosa"), noFlag("quina_primeiro")), porque = "Ninguém sabe por onde vocês entraram"),
                    sucesso = out("Vocês prendem a respiração e mergulham no túnel escuro. Emergem sob o farol, com a pedra brilhando entre os dedos.", xp(30), next = "a3_decisao"),
                    falha = out("Um grito: \"Estão fugindo!\" Vocês são cercados na entrada do túnel.", dano("1d6")),
                    palavras = listOf("fugir", "túnel", "escapar", "mergulhar")),
            ),
        ),
        Scene(
            "a3_perseguicao", 3, "O barco na bruma", "farol", "cena_barco_bruma",
            """
            Os homens de Quina estão fugindo de barco com a Pedra-Aurora. A luz da pedra ainda permite seguir o barco. Em poucos instantes, a névoa vai encobri-lo.
            """.trimIndent(),
            aiBrief = "Quina fugiu com a pedra num barco a remo para dentro da bruma. Última chance de recuperá-la.",
            choices = listOf(
                opcao("alcancar", "Saltar das rochas e alcançar o barco", ARRISCAR, "Teste de Atletismo.",
                    teste = teste(Skill.ATLETISMO, 14),
                    sucesso = out("Você salta, agarra a borda e rola para dentro do barco. Os remadores pulam na água. Encurralado na proa, Quina entrega a pedra e ergue as mãos enluvadas.", ganha("pedra_aurora"), marca("quina_derrotado"), xp(40), next = "a3_decisao"),
                    falha = out("Você cai na água gelada. Quando volta à tona, o barco já é só uma luz distante dentro da bruma.", next = "fim_bruma"),
                    palavras = listOf("saltar", "barco", "alcançar", "pular")),
                opcao("chamar_recife", "Chamar os Filhos do Recife para interceptar o barco", CONVERSAR, "Seus aliados do mar podem ajudar.",
                    requer = all(rel("recife", 1), noFlag("recife_inimigo")), mostrarBloqueada = true,
                    sucesso = out("O canto de Saluá corta a bruma. Do nada, barcos estreitos cercam o de Quina. Taren salta a bordo e volta com a pedra erguida acima da cabeça.", ganha("pedra_aurora"), marca("quina_derrotado"), relacao("recife", 1), next = "a3_decisao"),
                    palavras = listOf("recife", "chamar", "ajuda", "aliados")),
                opcao("rosa_ajuda", "Pedir a Rosa que mande os Lanternas Pardas atrás do barco", CONVERSAR, "Seus aliados podem ajudar.",
                    requer = flag("rosa_aliada"), mostrarBloqueada = true,
                    sucesso = out("Rosa assobia. Dois botes dos Lanternas Pardas cortam o caminho de Quina. \"Desculpe, chefe. Fim de contrato.\"", ganha("pedra_aurora"), marca("quina_derrotado"), next = "a3_decisao"),
                    palavras = listOf("rosa", "lanternas", "ajuda")),
            ),
        ),
        Scene(
            "a3_decisao", 3, "O destino do farol", "farol", "cena_decisao",
            """
            Vocês voltam ao alto do farol com a Pedra-Aurora nas mãos. O suporte de bronze está à frente de vocês. Lá fora, as vozes na névoa ficam mais altas.

            Agora vocês precisam decidir o que fazer com a pedra.
            """.trimIndent(),
            variants = listOf(
                flag("pedra_rachada") to "A rachadura na pedra brilha mais do que o resto, como uma ferida.",
                flag("ilda_resgatada") to "Ilda está ao lado de vocês, com a mão no suporte de bronze.",
                aliadoRecife to "Na praia lá embaixo, os Filhos do Recife esperam com tochas, e Saluá ergue o rosto para o farol.",
                flag("acordo_consorcio") to "Um mensageiro do Consórcio espera ao pé da escada, com um cofre de ferro aberto.",
            ),
            aiBrief = "Topo do farol na maré grande. A bruma sobe com vozes. O grupo tem a pedra e precisa decidir: reacender o farol, devolver o coração ao Recife e cantar a passagem, entregar ao Consórcio ou propor um pacto entre a vila e o Recife (se tiver conquistado as condições).",
            npcs = listOf("ilda"),
            onEnter = listOf(missao("q_farol", 2)),
            choices = listOf(
                opcao("reacender", "Recolocar a pedra no suporte e reacender o farol", DECIDIR, "A luz protege os barcos, mas os mortos continuam presos na névoa.",
                    requer = item("pedra_aurora"),
                    teste = testeAtributo(Attr.INU, 12, vantagemSe = flag("ilda_resgatada"), porque = "Ilda canta com vocês"),
                    sucesso = out("Vocês encaixam a Pedra-Aurora no suporte de bronze e começam a cantar.", next = "fim_luz",
                        conforme = listOf(
                            flag("ilda_resgatada") to "Ilda canta junto, firme como há quarenta anos, e a luz explode pelas lentes, varrendo a bruma.",
                            noFlag("ilda_resgatada") to "A pedra responde à voz de vocês, e a luz explode pelas lentes, varrendo a bruma.",
                        )),
                    falha = out("Vocês encaixam a pedra no suporte e cantam, mas a voz falha. A luz acende fraca e trêmula: falta a voz certa.", marca("luz_fraca"), next = "fim_luz"),
                    palavras = listOf("reacender", "acender", "suporte", "berço", "luz")),
                opcao("libertar", "Devolver a pedra ao Recife e cantar para libertar os mortos", DECIDIR, "Os mortos descansam. A vila terá de usar óleo para iluminar o farol.",
                    requer = all(item("pedra_aurora"), any(flag("canto_passagem"), all(flag("ilda_resgatada"), rel("recife", 1)))), mostrarBloqueada = true,
                    teste = testeAtributo(Attr.INU, 12, vantagemSe = aliadoRecife, porque = "Os Filhos do Recife cantam com vocês"),
                    sucesso = out("Vocês erguem a pedra na janela da lanterna e cantam a Passagem. O canto desce pelo penedo, e a bruma inteira responde em coro.", relacao("recife", 2), next = "fim_passagem"),
                    falha = out("Vocês erguem a pedra e cantam a Passagem, mas o canto vacila. Alguns espíritos se revoltam antes de partir, e o frio deles corta a carne.", marca("passagem_dolorosa"), dano("2d4", Alvo.TODOS), next = "fim_passagem"),
                    palavras = listOf("devolver", "passagem", "libertar", "afogados", "coração")),
                opcao("libertar_nomes", "Libertar os mortos chamando-os pelo nome", DECIDIR, "Sem teste de Intuição: os nomes fazem o trabalho. Mas cantar nome por nome demora uma maré.",
                    requer = all(item("pedra_aurora"), clue("nomes_afogados"), any(flag("canto_passagem"), all(flag("ilda_resgatada"), rel("recife", 1)))), mostrarBloqueada = true,
                    sucesso = out("Vocês erguem a pedra na janela da lanterna e chamam: Salim, Luma, Pingo — e depois todos os outros, nome por nome, até a bruma inteira responder com vozes humanas.",
                        mare(), relacao("recife", 2), se(prazo(6), dano("1d6", Alvo.TODOS)), next = "fim_passagem",
                        conforme = listOf(prazo(5) to "O canto demora, e a maré grande já cobre o passadiço quando a última voz parte. O frio da bruma morde fundo, mas ninguém fica para trás.")),
                    palavras = listOf("nomes", "libertar", "chamar", "salim", "luma", "pingo")),
                opcao("vender", "Entregar a pedra ao Consórcio", DECIDIR, "Dinheiro para a vila e para vocês; a bruma ficará mais forte.",
                    requer = all(item("pedra_aurora"), any(flag("acordo_consorcio"), rel("consorcio", 1))), mostrarBloqueada = true,
                    sucesso = out("Vocês descem a escada com a pedra nas mãos.", perde("pedra_aurora"), marca("vendeu_pedra"),
                        seSenao(flag("acordo_consorcio"), listOf(ouro(50)),
                            listOf(seSenao(all(flag("quina_exposto"), noFlag("acordo_consorcio")), listOf(ouro(75), marca("venda_suborno"), relacao("vila", -1), relacao("rosa", -1)), listOf(ouro(150))))),
                        relacao("consorcio", 2), next = "fim_vendida",
                        conforme = listOf(
                            flag("acordo_consorcio") to "Ao pé da escada, o mensageiro do Consórcio guarda a pedra no cofre de ferro e fecha a tampa com um estalo. O mensageiro entrega as cinquenta moedas restantes do acordo.",
                            all(noFlag("acordo_consorcio"), flag("quina_exposto")) to "Depois da história da réplica oca, ninguém chama isto de venda: é suborno, pago no escuro e pela metade. Rosa vira as costas. Na vila, ninguém brinda.",
                            all(noFlag("acordo_consorcio"), noFlag("quina_exposto")) to "No cais, um bote do Consórcio já espera. Um escrivão de luvas brancas examina a pedra, guarda-a num cofre e conta as moedas sem pressa.",
                        )),
                    palavras = listOf("entregar", "vender", "consórcio", "cofre")),
                opcao("pacto", "Propor que a vila e o Recife cuidem juntos do farol", DECIDIR, "A vila e o Recife dividem o farol. Exige verdade revelada, confiança do Recife e alguém que saiba cantar a pedra.",
                    requer = all(item("pedra_aurora"), flag("verdade_revelada"), aliadoRecife, any(flag("ilda_resgatada"), flag("canto_passagem"))), mostrarBloqueada = true,
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = flag("paz_mediada"), porque = "Vocês já evitaram uma guerra hoje"),
                    sucesso = out("Vocês descem até a praia e repetem a proposta diante de Saluá: a pedra não será de ninguém, e o farol será das duas marés. Saluá sobe os 212 degraus devagar.",
                        marco("verdade"), marca("pacto_assinado_publico"), marca("pacto_salinas"),
                        se(clue("nomes_afogados"), marca("pacto_memorial"), relacao("vila", -1)),
                        se(flag("consorcio_gancho_legal"), relacao("consorcio", -1)),
                        xp(50), next = "fim_pacto",
                        conforme = listOf(
                            flag("ilda_resgatada") to "No topo, segura a mão de Ilda sobre a pedra.",
                            noFlag("ilda_resgatada") to "No topo, segura a mão de vocês sobre a pedra.",
                            clue("nomes_afogados") to "O Recife exige o memorial público com os nomes dos mortos, e a devolução das salinas em prazo. Benedita assina diante de todos — as famílias fundadoras ouvem em silêncio, e algumas viram as costas.",
                            not(clue("nomes_afogados")) to "O pacto é assinado diante de toda a vila, com a devolução das salinas em prazo. Quem assina pela vila o faz à vista de todos.",
                            flag("consorcio_gancho_legal") to "O escrivão do Consórcio anota tudo, sem pressa: o gancho legal continua no papel, mesmo com o farol dividido.",
                        )),
                    falha = out("Vocês descem até a praia e fazem a proposta. Saluá ouve até o fim, mas não sobe a escada. \"Ainda não. Talvez nunca.\" Vocês precisam escolher outro caminho."),
                    palavras = listOf("pacto", "duas marés", "dividir", "juntos", "acordo")),
                opcao("pacto_fragil", "Propor um pacto sem dizer toda a verdade", DECIDIR, "Quem guardou o segredo ou vendeu a isca não consegue o pacto limpo — só um frágil, renovado a cada maré.",
                    requer = all(item("pedra_aurora"), aliadoRecife, any(flag("ilda_resgatada"), flag("canto_passagem")),
                        any(flag("segredo_guardado"), flag("acordo_consorcio")), noFlag("verdade_revelada")), mostrarBloqueada = true,
                    teste = teste(Skill.PERSUASAO, 15, vantagemSe = flag("paz_mediada"), porque = "Vocês já evitaram uma guerra hoje"),
                    sucesso = out("Vocês fazem a proposta na praia, sem contar tudo. Saluá ouve, olha para a bruma e para a vila, e aceita — com uma condição: o acordo se renova a cada maré grande, diante dos dois povos, até a verdade poder ser dita.",
                        marca("pacto_fragil"), xp(30), next = "fim_pacto"),
                    falha = out("Saluá balança a cabeça. \"Pacto sem verdade é só trégua com nome bonito.\" Vocês precisam escolher outro caminho."),
                    palavras = listOf("pacto", "frágil", "trégua", "dividir", "juntos")),
            ),
        ),
        fim("fim_luz", "A Luz Renovada", "A luz do Farol da Vigília volta a cortar a bruma.", "Final: o farol foi reaceso com a pedra; a vila está segura, mas os espíritos continuam presos."),
        fim("fim_passagem", "A Passagem dos Afogados", "O Coração do Recife volta ao mar e os mortos partem.", "Final: o coração foi devolvido e os afogados descansaram; o farol arde com óleo comum."),
        fim("fim_vendida", "A Luz Vendida", "A Pedra-Aurora parte para Porto Aurífero.", "Final: a pedra foi vendida ao Consórcio; a bruma ficará mais forte."),
        fim("fim_pacto", "O Pacto das Duas Marés", "Vila e Recife dividem o farol pela primeira vez.", "Final: pacto entre a vila e o Recife; o farol vira farol de passagem."),
        fim("fim_bruma", "A Bruma Vence", "O barco de Quina desaparece na bruma com a pedra.", "Final: a pedra foi perdida e a bruma tomou parte da vila."),
    )
}
