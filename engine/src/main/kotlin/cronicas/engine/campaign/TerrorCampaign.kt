package cronicas.engine.campaign

import cronicas.engine.ClassPortraits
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
            glossary = Glossarios.terror,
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
                "retrato_tclasse0" to "Veterana de guerra",
                "retrato_tclasse1" to "Detetive de chapéu",
                "retrato_tclasse2" to "Médico de bigode",
                "retrato_tclasse3" to "Ocultista de cabelos brancos",
                "retrato_tclasse4" to "Repórter de boné",
                "retrato_tclasse5" to "Freira de véu preto",
            ),
            classPortraits = mapOf(
                "combatente" to ClassPortraits("retrato_tclasse0", "retrato_t01"),
                "detetive" to ClassPortraits("retrato_t02", "retrato_tclasse1"),
                "medica" to ClassPortraits("retrato_t03", "retrato_tclasse2"),
                "ocultista" to ClassPortraits("retrato_tclasse3", "retrato_t04"),
                "reporter" to ClassPortraits("retrato_t05", "retrato_tclasse4"),
                "religioso" to ClassPortraits("retrato_tclasse5", "retrato_t06"),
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
                "{nome} ouve alguém chamar seu nome bem perto do ouvido. Ao se virar, não vê ninguém.",
                "{nome} vê gotas de água subindo pela parede. Um instante depois, a parede está seca.",
                "{nome} sente a boca se encher de água salgada.",
                "{nome} vê todos pararem de andar. As sombras continuam andando por mais um segundo.",
                "{nome} conta uma pessoa a mais no grupo. Na segunda contagem, ela já sumiu.",
                "{nome} vê uma jovem de branco ao lado da porta. Quando olha de novo, a jovem sumiu.",
                "{nome} ouve a própria voz cantando a cantiga do Breu, mesmo de boca fechada.",
                "{nome} olha para as mãos. A pele está enrugada, como depois de horas na água.",
                "{nome} reconhece este lugar. Por um instante, lembra de ter estado aqui em 1919.",
                "{nome} sente um cheiro forte de éter, como num hospital. O cheiro logo passa.",
                "{nome} sente o chão se inclinar em direção ao mar. Todos os outros continuam de pé, sem se mover.",
                "{nome} vê o próprio nome escrito na poeira. Quando se abaixa, as letras somem.",
                "{nome} ouve três batidas debaixo dos pés. Depois, ouve mais três.",
                "{nome} vê todos à sua volta dormindo em pé. De repente, todos abrem os olhos ao mesmo tempo.",
                "{nome} ouve um sino debaixo do chão. A cada batida do coração, o sino toca uma vez.",
                "{nome} ouve alguém respirar no escuro. Quando prende a respiração, o som continua.",
                "{nome} sente uma mão pequena e fria apertar seus dedos. Não há ninguém por perto.",
                "{nome} se lembra de ouvir a própria voz dizer “Eu prometo”. A quem fez a promessa?",
                "{nome} vê os ponteiros de um relógio pararem. Quando voltam a andar, giram para trás.",
                "{nome} vê o grupo com água até a cintura no reflexo de uma janela. O chão está seco.",
                "{nome} ouve a voz calma de um médico. “Respire. Você está sonhando de novo.”",
                "{nome} ouve uma onda quebrar bem atrás do grupo. Ao se virar, não vê água.",
                "{nome} vê um rosto enorme sob os pés. Antes que os olhos se abram, o rosto desaparece.",
                "{nome} ouve alguém repetir seu nome durante o sono. A voz vem debaixo do chão.",
            ),
        )
    }
}
