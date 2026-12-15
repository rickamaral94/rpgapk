package cronicas.engine.campaign

import cronicas.engine.CampaignContent
import cronicas.engine.Pregen

/**
 * "O Que Sonha Sob o Sal": terror psicológico e cósmico no litoral brasileiro de 1926.
 * Entidade, cidade e personagens são originais, no espírito do horror cósmico.
 */
object TerrorCampaign {
    const val ID = "o_que_sonha"
    const val VERSION = 1

    val content: CampaignContent by lazy {
        CampaignContent(
            id = ID,
            version = VERSION,
            title = "O Que Sonha Sob o Sal",
            synopsis = "Em 1926, uma carta da Irmã Celeste leva vocês a Sant'Ana do Breu. Nessa vila de pescadores, os moradores entram no mar enquanto dormem. " +
                "No asilo da ilha, o diretor parece conhecer vocês. Por que ninguém se lembra dele?",
            worldBrief = TerrorWorld.WORLD_BRIEF,
            startScene = "c1_chegada",
            scenes = TerrorAct1.scenes + TerrorAct2.scenes + TerrorAct3.scenes,
            encounters = TerrorWorld.encounters,
            enemies = TerrorWorld.enemies,
            npcs = TerrorWorld.npcs,
            clues = TerrorWorld.clues,
            quests = TerrorWorld.quests,
            locations = TerrorWorld.locations,
            factions = TerrorWorld.factions,
            milestones = TerrorWorld.milestones,
            endings = TerrorWorld.endings,
            epilogue = TerrorWorld.epilogue,
            prologue = TerrorWorld.prologue,
            flagNames = TerrorWorld.flagNames,
            actTitles = TerrorWorld.actTitles,
            heroesLabel = "Investigadores do Breu",
            tagline = "Terror psicológico e cósmico · 1926, vila de pescadores, asilo e o que dorme no fundo · Lucidez",
            coverImage = "capa_breu",
            mapImage = "mapa_breu",
            classIds = listOf("combatente", "detetive", "medica", "ocultista", "reporter", "religioso"),
            originIds = listOf("policial", "marinheiro", "estudante", "herdeiro", "seminarista", "breu", "bibliofilo"),
            portraits = listOf(
                "retrato_t01" to "Ex-soldado de chapéu", "retrato_t02" to "Detetive de sobretudo",
                "retrato_t03" to "Médica de cabelo curto", "retrato_t04" to "Ocultista de óculos redondos",
                "retrato_t05" to "Repórter de boina", "retrato_t06" to "Padre jovem",
                "retrato_t07" to "Pescadora de lenço", "retrato_t08" to "Herdeira de luto",
            ),
            pregens = listOf(
                Pregen("Antônio Coutinho", "combatente", "policial", "retrato_t01"),
                Pregen("Helena Vasconcelos", "detetive", "herdeiro", "retrato_t02"),
                Pregen("Dra. Lúcia Prado", "medica", "estudante", "retrato_t03"),
                Pregen("Augusto Menezes", "ocultista", "bibliofilo", "retrato_t04"),
                Pregen("Clara Sampaio", "reporter", "breu", "retrato_t05"),
                Pregen("Padre Inácio", "religioso", "seminarista", "retrato_t06"),
                Pregen("Dita do Mar", "combatente", "marinheiro", "retrato_t07"),
            ),
            secretTerms = mapOf(
                "celeste_morta" to listOf("celeste está morta", "celeste morreu", "celeste afogou", "celeste se afogou", "celeste é um fantasma"),
                "turma_1919" to listOf("vocês já estiveram", "vocês eram pacientes", "turma de 1919", "sessão 47"),
                "nome_verdadeiro" to listOf("thal-nhuun", "thal nhuun", "nuuhn-laht", "nuuhn laht"),
                "plano_ferraz" to listOf("grande sessão", "abrir a porta", "ferraz quer abrir"),
                "igreja_afundada" to listOf("igreja afundada", "igreja afogada", "igreja de 1702"),
            ),
            currency = "mil-réis",
            lucidez = true,
            mood = "terror",
            finalTrack = "fim_terror",
            combatTrack = "terror_combate",
            defaultTrack = "nevoa",
            locationMusic = mapOf(
                "estacao" to "nevoa", "pensao" to "caixa_musica", "largo" to "nevoa", "igreja" to "orgao",
                "cemiterio" to "sussurros", "cais" to "nevoa", "praia" to "sussurros", "travessia" to "nevoa",
                "asilo" to "asilo", "ala_leste" to "pesadelo", "fundo" to "abismo", "porta" to "abismo",
            ),
            sceneMusic = mapOf(
                "c1_pensao_noite" to "caixa_musica", "c1_sonho" to "pesadelo", "c1_madrugada" to "sussurros",
                "c2_capela" to "orgao", "c2_hidroterapia" to "pesadelo", "c2_contencao" to "pesadelo",
                "c2_sessao" to "sussurros", "c3_1919" to "caixa_musica",
            ),
            encounterMusic = mapOf("e_arauto" to "arauto", "e_ferraz" to "arauto", "e_banheira" to "arauto"),
            sceneSfx = mapOf(
                "c1_chegada" to "ondas", "c1_igreja" to "sino", "c1_cais" to "ondas", "c1_pensao_noite" to "rangido",
                "c1_sonho" to "sussurro", "c1_madrugada" to "sino", "c1_praia" to "ondas", "c2_travessia" to "trovao",
                "c2_portao" to "rangido", "c2_hidroterapia" to "gotejar", "c2_ala_leste" to "grito", "c2_contencao" to "batimento",
                "c2_sessao" to "sussurro", "c3_descida" to "gotejar", "c3_igreja_afogada" to "gotejar", "c3_1919" to "batimento",
                "c3_porta" to "susto", "c3_silencio" to "batimento",
            ),
            ambientSfx = listOf("respiracao", "sussurro", "rangido", "gotejar", "batimento", "sino"),
            hallucinations = listOf(
                "{nome} jura que alguém acabou de dizer seu nome, baixinho, bem atrás da orelha. Não há ninguém ali.",
                "Por um instante, {nome} vê água escorrendo pelas paredes, subindo em vez de descer. Pisca, e a parede está seca.",
                "{nome} sente gosto de sal na boca, forte, como quem acabou de engolir água do mar.",
                "As sombras dos outros chegam meio segundo atrasadas aos movimentos. Só {nome} repara.",
                "{nome} conta as pessoas na sala e chega a uma a mais. Conta de novo, e o número está certo.",
                "Da beira do olho, {nome} vê uma noviça de branco parada na porta. Quando olha direito, é só o batente.",
                "{nome} ouve a cantiga do Breu sendo cantarolada dentro da própria cabeça, com a sua voz.",
                "As mãos de {nome} parecem molhadas e enrugadas, como as de um afogado. Ninguém mais vê nada de estranho nelas.",
                "{nome} tem certeza de que já esteve exatamente aqui, nesta mesma hora, de outra vez. Em 1919.",
                "Um cheiro de éter, de hospital, enche o nariz de {nome} e some sem deixar rastro.",
                "O chão inclina, devagar, na direção do mar. {nome} se segura em alguma coisa. Os outros nem balançam.",
                "{nome} vê o próprio nome escrito no pó, com letra de criança. Quando se abaixa para ler, não há nada.",
                "Alguém bate três vezes, de leve, do outro lado de uma parede que dá para o vazio. Só {nome} ouve.",
                "Por um momento, todos os rostos à volta de {nome} estão de olhos fechados, dormindo em pé. Então abrem, todos juntos.",
                "{nome} ouve um sino tocando muito longe, debaixo da terra, no ritmo de um coração.",
                "Na escuridão de um canto, {nome} vê algo respirar. Não um bicho: o próprio escuro.",
                "Uma mão fria e pequena segura os dedos de {nome}, como uma criança com medo. Não tem ninguém do lado.",
                "{nome} lembra, com toda a nitidez, de uma promessa que nunca fez. A lembrança dói como uma cicatriz.",
                "O relógio de bolso de alguém para. Recomeça. Só {nome} percebe que agora ele anda para trás.",
                "{nome} vê, no reflexo de um vidro, o grupo de pé numa sala alagada. Na sala de verdade, ninguém está molhado.",
                "Uma voz de médico, calma e paciente, diz ao ouvido de {nome}: \"Respire. Você está sonhando de novo.\"",
                "{nome} ouve o mar, alto e perto, mesmo aqui, onde não deveria haver mar nenhum.",
                "Por um instante, {nome} vê um rosto imenso debaixo do chão, de olhos fechados, sonhando. Depois, só tábuas.",
                "{nome} sente que está sendo lembrado por alguém que dorme. E que, se esse alguém acordar, {nome} deixa de existir.",
            ),
        )
    }
}
