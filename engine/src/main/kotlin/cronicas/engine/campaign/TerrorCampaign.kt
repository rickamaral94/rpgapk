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
            synopsis = "1926. Uma carta sem remetente chama vocês a Sant'Ana do Breu, uma vila de pescadores onde a maré não volta e todos sonham o mesmo sonho. " +
                "Do outro lado da água, um asilo, um médico gentil e uma ala trancada. Vocês já estiveram aqui. Vocês só não lembram.",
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
            flagNames = TerrorWorld.flagNames,
            actTitles = TerrorWorld.actTitles,
            heroesLabel = "Investigadores do Breu",
            tagline = "Terror psicológico e cósmico · 1926, vila de pescadores, asilo e o que dorme no fundo · Lucidez",
            coverImage = "cena_asilo",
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
                "c3_porta" to "sussurro", "c3_silencio" to "batimento",
            ),
        )
    }
}
