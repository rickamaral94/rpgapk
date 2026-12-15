package cronicas.engine.campaign

import cronicas.engine.ClassPortraits
import cronicas.engine.CampaignContent
import cronicas.engine.Pregen

object CoroaCampaign {
    const val ID = "coroa_de_brasa"
    const val VERSION = 1

    val content: CampaignContent by lazy {
        CampaignContent(
            id = ID,
            version = VERSION,
            title = "A Coroa de Brasa",
            synopsis = "Goblins levaram a filha do moleiro. Ao seguir os rastros, vocês descobrem por que os mortos voltaram a marchar pelo vale. " +
                "Reúnam aliados e recuperem a Coroa de Brasa antes que um mago use o poder dela para controlar um dragão.",
            worldBrief = CoroaWorld.WORLD_BRIEF,
            startScene = "c1_javali",
            scenes = CoroaAct1.scenes + CoroaAct2.scenes + CoroaAct3.scenes,
            encounters = CoroaWorld.encounters,
            enemies = CoroaWorld.enemies,
            npcs = CoroaWorld.npcs,
            clues = CoroaWorld.clues,
            quests = CoroaWorld.quests,
            locations = CoroaWorld.locations,
            factions = CoroaWorld.factions,
            milestones = CoroaWorld.milestones,
            endings = CoroaWorld.endings,
            epilogue = CoroaWorld.epilogue,
            prologue = CoroaWorld.prologue,
            glossary = Glossarios.coroa,
            flagNames = CoroaWorld.flagNames,
            actTitles = CoroaWorld.actTitles,
            heroesLabel = "Heróis de Corvalto",
            tagline = "Fantasia medieval clássica · estalagem, cavernas, castelo, mago e dragão",
            coverImage = "cena_castelo",
            mapImage = "mapa_coroa",
            classIds = listOf("guerreiro", "arqueiro", "ladino", "mago", "feiticeiro", "clerigo"),
            originIds = listOf("escudeiro", "cacador", "aprendiz", "estalajadeiro", "andarilho", "acolito"),
            portraits = listOf(
                "retrato_m01" to "Cavaleira de armadura", "retrato_m02" to "Arqueira de capuz verde",
                "retrato_m03" to "Ladino de máscara", "retrato_m04" to "Mago de barba branca",
                "retrato_m05" to "Feiticeira de olhos de brasa", "retrato_m06" to "Clérigo de manto dourado",
                "retrato_m07" to "Anã de tranças ruivas", "retrato_m08" to "Bárbaro de cicatrizes",
                "retrato_mclasse0" to "Cavaleiro de armadura",
                "retrato_mclasse1" to "Arqueiro de capuz",
                "retrato_mclasse2" to "Ladina de máscara",
                "retrato_mclasse3" to "Maga de manto azul",
                "retrato_mclasse4" to "Feiticeiro de olhos de brasa",
                "retrato_mclasse5" to "Clériga de manto branco",
            ),
            classPortraits = mapOf(
                "guerreiro" to ClassPortraits("retrato_m01", "retrato_mclasse0"),
                "arqueiro" to ClassPortraits("retrato_m02", "retrato_mclasse1"),
                "ladino" to ClassPortraits("retrato_mclasse2", "retrato_m03"),
                "mago" to ClassPortraits("retrato_mclasse3", "retrato_m04"),
                "feiticeiro" to ClassPortraits("retrato_m05", "retrato_mclasse4"),
                "clerigo" to ClassPortraits("retrato_mclasse5", "retrato_m06"),
            ),
            pregens = listOf(
                Pregen("Bruna Escudo-de-Ferro", "guerreiro", "escudeiro", "retrato_m01"),
                Pregen("Tália Arco-Verde", "arqueiro", "cacador", "retrato_m02"),
                Pregen("Fino Ligeiro", "ladino", "andarilho", "retrato_m03"),
                Pregen("Irmão Benício", "clerigo", "acolito", "retrato_m06"),
                Pregen("Zara Brasa", "feiticeiro", "estalajadeiro", "retrato_m05"),
                Pregen("Orlando Cinzel", "mago", "aprendiz", "retrato_m04"),
            ),
            secretTerms = mapOf(
                "rodrigo_traidor" to listOf("rodrigo é o traidor", "rodrigo traiu", "o mordomo traiu", "o mordomo envenenou", "rodrigo envenenou"),
                "barao_envenenado" to listOf("erva-moura", "barão foi envenenado"),
                "nome_morvan" to listOf("morvan"),
                "plano_morvan" to listOf("dominar o dragão", "escravizar o dragão", "escravo do dragão"),
                "verdade_coroa" to listOf("brasa do peito", "peito do dragão", "pedaço do dragão"),
                "passagem_minas" to listOf("túnel secreto"),
            ),
            currency = "coroas de prata",
            locationMusic = mapOf(
                "pedravau" to "vila", "moinho" to "vila", "estrada" to "floresta", "toca_funda" to "caverna", "castelo" to "castelo",
                "encruzilhada" to "vila", "torre" to "castelo", "bosque" to "tensao", "acampamento" to "tensao", "ponte" to "tensao",
                "monte" to "caverna", "covil" to "chefe",
            ),
            sceneMusic = mapOf(
                "c1_javali" to "taverna", "c1_noite" to "tensao", "c1_convocacao" to "castelo", "c2_cripta" to "caverna",
                "c2_conselho" to "castelo", "c3_sope" to "tensao",
            ),
            encounterMusic = mapOf(
                "e_dragao" to "chefe", "e_dragao_aliados" to "chefe", "e_morvan" to "chefe", "e_morvan_aliados" to "chefe",
                "e_troll" to "chefe", "e_ugra" to "chefe", "e_rodrigo" to "chefe",
            ),
        )
    }
}
