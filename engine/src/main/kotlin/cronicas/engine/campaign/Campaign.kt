package cronicas.engine.campaign

import cronicas.engine.ClassPortraits
import cronicas.engine.CampaignContent
import cronicas.engine.Pregen
import cronicas.engine.PressureClockDef
import cronicas.engine.PressureMark

object FarolCampaign {
    const val ID = "luz_de_brisaleira"
    const val VERSION = 1

    val content: CampaignContent by lazy {
        CampaignContent(
            id = ID,
            version = VERSION,
            title = "A Luz de Brisaleira",
            synopsis = "O farol de Brisaleira está apagado há três noites. A faroleira sumiu e um barco naufragou na névoa. " +
                "Descubra quem levou a luz, escolha em quem confiar e decida o destino do Farol da Vigília.",
            worldBrief = World.WORLD_BRIEF,
            startScene = "a1_chegada",
            scenes = Act1.scenes + Act2.scenes + Act3.scenes,
            encounters = World.encounters,
            enemies = World.enemies,
            npcs = World.npcs,
            clues = World.clues,
            quests = World.quests,
            locations = World.locations,
            factions = World.factions,
            milestones = World.milestones,
            endings = World.endings,
            epilogue = World.epilogue,
            prologue = World.prologue,
            glossary = Glossarios.brisaleira,
            flagNames = World.flagNames,
            actTitles = World.actTitles,
            heroesLabel = "Heróis de Brisaleira",
            tagline = "Mistério costeiro · farol, bruma e espíritos do mar",
            coverImage = "capa_brisaleira",
            mapImage = "mapa_base",
            classIds = listOf("guardiao", "batedor", "arcanista", "vigia"),
            originIds = listOf("pescador", "erudito", "contrabandista", "novico", "ex_guarda"),
            portraits = listOf(
                "retrato_01" to "Marinheira de lenço vermelho", "retrato_02" to "Erudita de óculos redondos",
                "retrato_03" to "Guerreira de trança", "retrato_04" to "Batedor encapuzado",
                "retrato_05" to "Sacerdotisa de véu azul", "retrato_06" to "Velho lobo-do-mar",
                "retrato_07" to "Jovem de cabelo cacheado", "retrato_08" to "Mercenária de cicatriz",
                "retrato_bclasse0" to "Guardião de armadura",
                "retrato_bclasse1" to "Batedora de capuz",
                "retrato_bclasse2" to "Arcanista de óculos",
                "retrato_bclasse3" to "Sacerdote da Maré",
            ),
            classPortraits = mapOf(
                "guardiao" to ClassPortraits("retrato_03", "retrato_bclasse0"),
                "batedor" to ClassPortraits("retrato_bclasse1", "retrato_04"),
                "arcanista" to ClassPortraits("retrato_02", "retrato_bclasse2"),
                "vigia" to ClassPortraits("retrato_05", "retrato_bclasse3"),
            ),
            pregens = listOf(
                Pregen("Marta Salgueiro", "guardiao", "pescador", "retrato_03"),
                Pregen("Ilan Corvo", "batedor", "contrabandista", "retrato_04"),
                Pregen("Teodora Lume", "arcanista", "erudito", "retrato_02"),
                Pregen("Irmã Celeste", "vigia", "novico", "retrato_05"),
            ),
            secretTerms = mapOf(
                "lanternas_falsas" to listOf("lanternas falsas", "afundaram a estrela", "aurélio brisa"),
                "coracao_recife" to listOf("coração do recife"),
                "local_pedra" to listOf("gruta do eco"),
                "nome_quina" to listOf("quina"),
                "benedita_acordo" to listOf("vendeu o farol", "venda do farol"),
                "plano_quina" to listOf("porto aurífero"),
                "rachadura" to listOf("rachando", "rachadura"),
                // Investigações da 2.1.0: pista nova = termo secreto novo.
                "isca_do_consorcio" to listOf("réplica oca", "replica oca", "isca do consórcio", "medir a reação dos afogados"),
                "cobranca_dupla" to listOf("cobrança dupla", "cobranca dupla", "cobrado duas vezes", "livros adulterados"),
                "ordem_rosa" to listOf("mandou não machucar", "ordem de rosa", "rosa protegeu ilda"),
                "nomes_afogados" to listOf("salim ondral", "luma do recife", "nomes dos afogados"),
            ),
            currency = "moedas de sal",
            locationMusic = mapOf(
                "vila" to "mar", "docas" to "mar", "passadico" to "mar", "casa_ilda" to "tensao", "templo" to "castelo",
                "farol" to "tensao", "gruta_eco" to "caverna", "estrada" to "vila", "salinas" to "vila", "gruta_conchas" to "caverna",
            ),
            sceneMusic = mapOf("a1_taverna" to "taverna"),
            encounterMusic = mapOf("e_duelo_taren" to "chefe", "e_final_quina" to "chefe", "e_final_taren" to "chefe"),
            // Relógio de pressão (2.1.0): 6 marés até a maré grande. Cada investigação
            // custa 1; a espinha custa 2 (fim do Ato I e Noite da Bruma). Fazer as
            // quatro investigações chega à maré grande com Quina preparado — fecha a
            // opção perfeita, não o final bom. Ver docs/investigacoes-brisaleira-2.1.0.md.
            pressureClocks = listOf(
                PressureClockDef(
                    id = "mare_grande", title = "Maré grande", unit = "maré", total = 6,
                    marks = listOf(
                        PressureMark(3, "mare_ronda", "Nas salinas, Quina dobrou a ronda: os guardas do Consórcio agora andam em pares."),
                        PressureMark(5, "mare_cofre", "Um bote do Consórcio já espera no cais com um cofre de ferro: Quina preparou a retirada da pedra."),
                        PressureMark(6, "mare_quina_primeiro", "A maré grande chegou. Homens de Quina já desceram às falésias com cordas, rumo à gruta."),
                    ),
                ),
            ),
        )
    }
}

/** Todas as aventuras do app. A primeira é a padrão (saves antigos sem id caem nela). */
object Campaigns {
    val all: List<CampaignContent> by lazy { listOf(FarolCampaign.content, CoroaCampaign.content, TerrorCampaign.content, Brisa2Campaign.content) }
    fun byId(id: String): CampaignContent? = all.firstOrNull { it.id == id }
    fun get(id: String): CampaignContent = byId(id) ?: error("Aventura desconhecida: $id")
}
