package cronicas.engine.campaign

import cronicas.engine.CampaignContent

object FarolCampaign {
    const val ID = "luz_de_brisaleira"
    const val VERSION = 1

    val content: CampaignContent by lazy {
        CampaignContent(
            id = ID,
            version = VERSION,
            title = "A Luz de Brisaleira",
            synopsis = "O farol de uma vila costeira apagou, a faroleira sumiu e a bruma está cada vez mais faminta. " +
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
            flagNames = World.flagNames,
            actTitles = World.actTitles,
        )
    }
}
