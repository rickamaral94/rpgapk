package cronicas.engine.campaign

import cronicas.engine.CampaignContent

/** "A Luz de Brisaleira II: O Mar que Recua" — continua a história de "A Luz de Brisaleira", um ano depois. */
object Brisa2Campaign {
    const val ID = "luz_de_brisaleira_2"
    const val VERSION = 1

    val content: CampaignContent by lazy {
        val c1 = FarolCampaign.content
        CampaignContent(
            id = ID,
            version = VERSION,
            title = "A Luz de Brisaleira II: O Mar que Recua",
            synopsis = "Um ano depois, o mar de Brisaleira recuou para além do recife e o Sino Afogado toca sozinho. " +
                "Descubram quem mandou o mar embora, o que o fundo da baía escondia e como trazer a água de volta antes da Grande Onda.",
            worldBrief = Brisa2World.WORLD_BRIEF,
            startScene = "b1_chegada",
            scenes = Brisa2Act1.scenes + Brisa2Act2.scenes + Brisa2Act3.scenes,
            encounters = Brisa2World.encounters,
            enemies = Brisa2World.enemies,
            npcs = Brisa2World.npcs,
            clues = Brisa2World.clues,
            quests = Brisa2World.quests,
            locations = Brisa2World.locations,
            factions = Brisa2World.factions,
            milestones = Brisa2World.milestones,
            endings = Brisa2World.endings,
            epilogue = Brisa2World.epilogue,
            prologue = Brisa2World.prologue,
            glossary = Glossarios.brisaleira2,
            flagNames = Brisa2World.flagNames,
            actTitles = Brisa2World.actTitles,
            heroesLabel = "Heróis de Brisaleira",
            tagline = "Capítulo 2 · o mar que recua, um navio afundado e a Grande Onda",
            coverImage = "capa_brisaleira",
            mapImage = "mapa_base",
            // Os mesmos heróis do capítulo 1: mesmas classes, origens, retratos e personagens prontos.
            classIds = c1.classIds,
            originIds = c1.originIds,
            portraits = c1.portraits,
            classPortraits = c1.classPortraits,
            pregens = c1.pregens,
            secretTerms = mapOf(
                "carta_sal" to listOf("carta do sal", "salinas do recife"),
                "pagamento" to listOf("serviço das lanternas", "três mil moedas"),
                "plano_otilia" to listOf("danos aceitáveis"),
                "sino_canto" to listOf("o bronze guarda"),
            ),
            currency = "moedas de sal",
            locationMusic = mapOf(
                "vila" to "mar", "docas" to "mar", "templo" to "castelo", "farol" to "tensao", "sino" to "tensao",
                "leito" to "mar", "estrela" to "caverna", "garca" to "tensao", "estrada" to "vila", "gruta_conchas" to "caverna",
            ),
            sceneMusic = mapOf("b1_taverna" to "taverna"),
            encounterMusic = mapOf("e2_estrela" to "chefe", "e2_final_otilia" to "chefe"),
            continues = FarolCampaign.ID,
            chapter = 2,
            maxLevel = 7,
            startingXp = 1000,
            priorEndings = Brisa2World.priorEndings,
        )
    }
}
