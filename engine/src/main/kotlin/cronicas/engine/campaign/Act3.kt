package cronicas.engine.campaign

import cronicas.engine.*
import cronicas.engine.ChoiceKind.*

object Act3 {
    private val conheceCanto = any(clue("cancao_ilda"), flag("canto_passagem"), flag("ilda_resgatada"))
    private val aliadoRecife = all(rel("recife", 2), noFlag("recife_inimigo"))

    private fun fim(id: String, titulo: String, narracao: String, brief: String) = Scene(
        id, 3, titulo, "farol", World.endings.first { it.id == id }.image, narracao.trimIndent(), aiBrief = brief,
        onEnter = listOf(marco("final"), xp(150), missao("q_farol", 2, QuestStatus.CONCLUIDA)),
        choices = emptyList(), ending = true,
    )

    val scenes = listOf(
        Scene(
            "a3_descida", 3, "A descida", "farol", "cena_gruta_eco",
            """
            A maré já está subindo quando vocês chegam ao Penedo do Vigia. Há duas entradas para a Gruta do Eco. Pelo porão do farol, vocês podem descer pelo alçapão da antiga cisterna. Pelo mar, terão de enfrentar as ondas que batem na entrada da gruta.
            """.trimIndent(),
            variants = listOf(flag("ilda_resgatada") to "Ilda vem junto, com a chave pendurada no pescoço e o queixo erguido."),
            aiBrief = "Início do Ato III, ao entardecer da maré grande, no Penedo do Vigia. Duas entradas para a Gruta do Eco: o alçapão da cisterna no porão do farol (exige chave) ou a boca da gruta pelo mar.",
            onEnter = listOf(revela("gruta_eco"), missao("q_farol", 1)),
            choices = listOf(
                opcao("alcapao", "Abrir o alçapão da cisterna com a chave do farol", MOVER, "Caminho seguro e silencioso.",
                    requer = item("chave_farol"), mostrarBloqueada = true,
                    sucesso = out("A chave gira com um rangido. Uma escada de ferro desce para a escuridão úmida, e um eco distante repete cada passo de vocês.", marca("entrada_silenciosa"), next = "a3_porta"),
                    palavras = listOf("alçapão", "chave", "cisterna", "porão")),
                opcao("barco", "Entrar pelo mar num barco do Recife", MOVER, "Seus aliados conhecem a passagem.",
                    requer = any(flag("barco_recife"), aliadoRecife, flag("rosa_aliada")), mostrarBloqueada = true,
                    sucesso = out("Um barco estreito desliza entre as rochas, guiado por quem conhece cada corrente, e entra na gruta pela boca do mar.", marca("entrada_silenciosa"), next = "a3_porta"),
                    palavras = listOf("barco", "mar", "aliados")),
                opcao("nadar", "Nadar até a boca da gruta", ARRISCAR, "Teste de Atletismo. Arriscado, mas sempre possível.",
                    teste = teste(Skill.ATLETISMO, 13, vantagemSe = origem("pescador"), porque = "Você conhece essas correntes"),
                    sucesso = out("Vocês enfrentam as ondas e se arrastam para dentro da gruta, encharcados mas inteiros.", next = "a3_porta"),
                    falha = out("A ressaca joga vocês contra as rochas antes de cuspi-los dentro da gruta.", dano("1d6", Alvo.TODOS), next = "a3_porta"),
                    umaVez = false, palavras = listOf("nadar", "mar", "ondas")),
            ),
        ),
        Scene(
            "a3_porta", 3, "A parede de madrepérola", "gruta_eco", "cena_porta_canto",
            """
            No fundo da Gruta do Eco, uma parede lisa e brilhante bloqueia a passagem. É feita de madrepérola, o material que reveste o interior das conchas. Atrás dela, a luz dourada da Pedra-Aurora fica mais forte e depois enfraquece, num ritmo constante.

            Cada som que vocês fazem volta em ecos que parecem vozes.
            """.trimIndent(),
            aiBrief = "Fundo da Gruta do Eco: uma parede de madrepérola luminosa esconde a pedra, cujo brilho dourado pulsa atrás dela. A gruta ecoa cada som. A parede responde a canto.",
            onEnter = listOf(revela("gruta_eco")),
            choices = listOf(
                opcao("cantar", "Cantar a canção dos faroleiros", DECIDIR, "A parede responde ao canto certo.",
                    requer = conheceCanto, mostrarBloqueada = true,
                    sucesso = out("Três notas para a maré, duas para a lua, uma para quem se foi. A madrepérola se abre como uma flor, e a Pedra-Aurora flutua devagar até as mãos de vocês, quente como um coração.", ganha("pedra_aurora"), marco("pedra"), xp(40), next = "a3_confronto"),
                    palavras = listOf("cantar", "canção", "canto")),
                opcao("decifrar", "Decifrar o padrão dos ecos", INVESTIGAR, "Teste de Arcanismo.",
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
            Assim que vocês pegam a Pedra-Aurora, a luz de tochas e lanternas ilumina a entrada da gruta. Vocês ouvem passos na água. Alguém se aproxima.
            """.trimIndent(),
            variants = listOf(
                not(flag("acordo_consorcio")) to "Lázaro Quina entra com seus homens, ajeitando as luvas brancas. \"Obrigado por fazerem o trabalho difícil. Agora, a pedra.\"",
                any(flag("acordo_consorcio"), flag("recife_inimigo")) to "Do lado do mar, Taren salta das pedras com guerreiros do Recife: \"O coração volta para casa hoje!\"",
                all(not(flag("acordo_consorcio")), not(flag("recife_inimigo"))) to "Atrás deles, pelo lado do mar, os Filhos do Recife observam em silêncio, arpões em punho, esperando para ver o que vocês farão.",
                flag("rosa_aliada") to "Rosa Vidal e alguns Lanternas Pardas se posicionam discretamente ao lado de vocês.",
            ),
            aiBrief = "Assim que o grupo pega a pedra, rivais chegam à gruta: Quina e seus homens (se o grupo não fez acordo com o Consórcio) e/ou Taren com guerreiros do Recife (se o grupo se aliou ao Consórcio ou ficou inimigo do Recife). Pode haver luta, mediação ou fuga.",
            npcs = listOf("quina", "taren"),
            choices = listOf(
                opcao("mediar", "Ler a confissão do primeiro faroleiro para todos", CONVERSAR, "Teste de Persuasão. Pode encerrar o impasse sem sangue.",
                    requer = any(item("diario_primeiro"), flag("verdade_revelada")), mostrarBloqueada = true,
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = any(flag("ilda_resgatada"), flag("rosa_aliada")), porque = "Ilda / Rosa confirmam suas palavras"),
                    sucesso = out("""
                        Sua voz ecoa pela gruta como se cem vozes lessem junto. Quando a confissão termina, até os mercenários abaixam as armas. Uma voz se destaca entre os mercenários: "Não vou morrer por um roubo de cento e vinte anos." Quina, sozinho, recua para as sombras e some. Taren crava o arpão na areia.
                        """, marca("paz_mediada"), marca("quina_recuou"), relacao("recife", 1), xp(100), next = "a3_decisao"),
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
                    teste = teste(Skill.FURTIVIDADE, 15, vantagemSe = flag("entrada_silenciosa"), porque = "Ninguém sabe por onde vocês entraram"),
                    sucesso = out("Vocês prendem a respiração e mergulham no túnel escuro. Emergem sob o farol, com a pedra brilhando entre os dedos.", xp(30), next = "a3_decisao"),
                    falha = out("Um grito: 'Estão fugindo!' Vocês são cercados na entrada do túnel.", dano("1d6")),
                    palavras = listOf("fugir", "túnel", "escapar", "mergulhar")),
            ),
        ),
        Scene(
            "a3_perseguicao", 3, "O barco na bruma", "farol", "cena_barco_bruma",
            """
            Os homens de Quina remam em direção à névoa. A Pedra-Aurora brilha na frente do barco. Se vocês agirem agora, ainda podem alcançá-los.
            """.trimIndent(),
            aiBrief = "Quina fugiu com a pedra num barco a remo para dentro da bruma. Última chance de recuperá-la.",
            choices = listOf(
                opcao("alcancar", "Saltar das rochas e alcançar o barco", ARRISCAR, "Teste de Atletismo.",
                    teste = teste(Skill.ATLETISMO, 14),
                    sucesso = out("Você salta, agarra a borda e rola para dentro do barco. Na confusão, os remadores pulam na água e Quina fica olhando a pedra voltar para suas mãos.", ganha("pedra_aurora"), marca("quina_derrotado"), xp(40), next = "a3_decisao"),
                    falha = out("Você cai na água gelada. Quando volta à tona, o barco já é só uma luz distante dentro da bruma.", next = "fim_bruma"),
                    palavras = listOf("saltar", "barco", "alcançar", "pular")),
                opcao("chamar_recife", "Chamar os Filhos do Recife para interceptar o barco", CONVERSAR, "Seus aliados do mar podem ajudar.",
                    requer = all(rel("recife", 1), noFlag("recife_inimigo")), mostrarBloqueada = true,
                    sucesso = out("O canto de Saluá corta a bruma. Do nada, barcos estreitos cercam o de Quina. Taren salta a bordo e volta com a pedra erguida acima da cabeça.", ganha("pedra_aurora"), marca("quina_derrotado"), relacao("recife", 1), next = "a3_decisao"),
                    palavras = listOf("recife", "chamar", "ajuda", "aliados")),
                opcao("rosa_ajuda", "Pedir a Rosa que mande os Lanternas Pardas atrás do barco", CONVERSAR, "Seus aliados podem ajudar.",
                    requer = flag("rosa_aliada"), mostrarBloqueada = true,
                    sucesso = out("Rosa assobia. Dois botes dos Lanternas Pardas cortam o caminho de Quina. 'Desculpe, chefe. Fim de contrato.'", ganha("pedra_aurora"), marca("quina_derrotado"), next = "a3_decisao"),
                    palavras = listOf("rosa", "lanternas", "ajuda")),
            ),
        ),
        Scene(
            "a3_decisao", 3, "O destino do farol", "farol", "cena_decisao",
            """
            No alto do Farol da Vigília, o vento faz as janelas vibrarem. A névoa sobe pelas pedras e traz consigo um coro de vozes. A Pedra-Aurora pulsa nas mãos de vocês.

            O destino do farol depende do que vocês fizerem com a pedra.
            """.trimIndent(),
            variants = listOf(
                flag("pedra_rachada") to "A rachadura na pedra brilha mais do que o resto, como uma ferida.",
                flag("ilda_resgatada") to "Ilda está ao lado de vocês, com a mão no suporte de bronze.",
                aliadoRecife to "Na praia lá embaixo, os Filhos do Recife esperam com tochas, e Saluá ergue o rosto para o farol.",
                flag("acordo_consorcio") to "Um mensageiro do Consórcio espera ao pé da escada, com um cofre de ferro aberto.",
            ),
            aiBrief = "Topo do farol na maré grande. A bruma sobe com vozes. O grupo tem a pedra e precisa decidir: reacender o farol, devolver o coração ao Recife e cantar a passagem, entregar ao Consórcio ou propor um pacto entre a vila e o Recife (se tiver conquistado as condições).",
            npcs = listOf("ilda", "salua"),
            onEnter = listOf(missao("q_farol", 2)),
            choices = listOf(
                opcao("reacender", "Recolocar a pedra no suporte e reacender o farol", DECIDIR, "A vila fica protegida; os mortos continuam presos.",
                    requer = item("pedra_aurora"),
                    teste = testeAtributo(Attr.INU, 12, vantagemSe = flag("ilda_resgatada"), porque = "Ilda canta com vocês"),
                    sucesso = out("A canção sai firme. A luz explode pelas lentes e varre a bruma.", next = "fim_luz"),
                    falha = out("A luz acende, mas fraca e trêmula: falta a voz certa.", marca("luz_fraca"), next = "fim_luz"),
                    palavras = listOf("reacender", "acender", "suporte", "berço", "luz")),
                opcao("libertar", "Devolver o Coração e cantar a Passagem dos Afogados", DECIDIR, "Os mortos descansam; o farol passa a arder com óleo comum.",
                    requer = all(item("pedra_aurora"), any(flag("canto_passagem"), all(flag("ilda_resgatada"), rel("recife", 1)))), mostrarBloqueada = true,
                    teste = testeAtributo(Attr.INU, 12, vantagemSe = aliadoRecife, porque = "Os Filhos do Recife cantam com vocês"),
                    sucesso = out("O canto sobe, e a bruma inteira responde em coro.", relacao("recife", 2), next = "fim_passagem"),
                    falha = out("O canto vacila; alguns espíritos se revoltam antes de partir.", marca("passagem_dolorosa"), dano("2d4", Alvo.TODOS), next = "fim_passagem"),
                    palavras = listOf("devolver", "passagem", "libertar", "afogados", "coração")),
                opcao("vender", "Entregar a pedra ao Consórcio", DECIDIR, "Dinheiro para a vila e para vocês; a bruma ficará mais forte.",
                    requer = all(item("pedra_aurora"), any(flag("acordo_consorcio"), rel("consorcio", 1))), mostrarBloqueada = true,
                    sucesso = out("O mensageiro fecha o cofre com um estalo. A bolsa de moedas pesa nas mãos de vocês.", perde("pedra_aurora"), marca("vendeu_pedra"), ouro(150), relacao("consorcio", 2), next = "fim_vendida"),
                    palavras = listOf("entregar", "vender", "consórcio", "cofre")),
                opcao("pacto", "Propor o Pacto das Duas Marés", DECIDIR, "A vila e o Recife dividem o farol. Exige verdade revelada, confiança do Recife e alguém que saiba cantar a pedra.",
                    requer = all(item("pedra_aurora"), flag("verdade_revelada"), aliadoRecife, any(flag("ilda_resgatada"), flag("canto_passagem"))), mostrarBloqueada = true,
                    teste = teste(Skill.PERSUASAO, 14, vantagemSe = flag("paz_mediada"), porque = "Vocês já evitaram uma guerra hoje"),
                    sucesso = out("Saluá sobe os 212 degraus devagar. Quando chega ao topo, segura a mão de Ilda — ou a de vocês — sobre a pedra.", marco("verdade"), xp(50), next = "fim_pacto"),
                    falha = out("Saluá hesita no pé da escada. 'Ainda não, talvez nunca.' Vocês precisam escolher outro caminho."),
                    palavras = listOf("pacto", "duas marés", "dividir", "juntos", "acordo")),
            ),
        ),
        fim("fim_luz", "A Luz Renovada", "A luz do Farol da Vigília volta a cortar a bruma.", "Final: o farol foi reaceso com a pedra; a vila está segura, mas os espíritos continuam presos."),
        fim("fim_passagem", "A Passagem dos Afogados", "O Coração do Recife volta ao mar e os mortos partem.", "Final: o coração foi devolvido e os afogados descansaram; o farol arde com óleo comum."),
        fim("fim_vendida", "A Luz Vendida", "A Pedra-Aurora parte para Porto Aurífero.", "Final: a pedra foi vendida ao Consórcio; a bruma ficará mais forte."),
        fim("fim_pacto", "O Pacto das Duas Marés", "Vila e Recife dividem o farol pela primeira vez.", "Final: pacto entre a vila e o Recife; o farol vira farol de passagem."),
        fim("fim_bruma", "A Bruma Vence", "O barco de Quina desaparece na bruma com a pedra.", "Final: a pedra foi perdida e a bruma tomou parte da vila."),
    )
}
