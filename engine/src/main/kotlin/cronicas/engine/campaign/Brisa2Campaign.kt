package cronicas.engine.campaign

import cronicas.engine.CampaignContent
import cronicas.engine.PressureClockDef
import cronicas.engine.PressureMark
import cronicas.engine.SceneArt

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
            scenes = Brisa2Act1.scenes + Brisa2Act2.scenes + Brisa2Act3.scenes + Brisa2Investigacoes.scenes,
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
            coverImage = "capa_mar_recua",
            sceneAmbience = mapOf(
                "b1_taverna" to listOf("rangido", "moeda"),
                "b1_gruta" to listOf("gotejar", "rangido"),
                "b1_sino" to listOf("sino", "rangido"),
                "b2_cabine" to listOf("rangido", "gotejar"),
                "b2_garca" to listOf("ondas", "rangido"),
                "b2_porao" to listOf("rangido", "ondas"),
                "b2_recife" to listOf("gotejar", "sino"),
                "b3_vespera" to listOf("sino", "trovao"),
                "b3_sino" to listOf("sino", "trovao"),
                "b3_canto" to listOf("trovao", "ondas"),
                "b3_onda" to listOf("ondas", "trovao"),
                "b3_contrato" to listOf("ondas", "rangido"),
            ),
            roundImages = mapOf(
                "e2_patrulha" to "cena_acao_e2_patrulha",
                "e2_sino" to "cena_acao_e2_sino",
                "e2_estrela" to "cena_acao_e2_estrela",
                "e2_casco" to "cena_acao_e2_casco",
                "e2_garca" to "cena_acao_e2_garca",
                "e2_final_otilia" to "cena_acao_e2_final_otilia",
            ),
            clueImages = mapOf(
                "garca_branca" to "cena_pista_garca_branca",
                "mergulhadores" to "cena_pista_mergulhadores",
                "canto_vazante" to "cena_pista_canto_vazante",
                "sino_canto" to "cena_pista_sino_canto",
                "aina_sumida" to "cena_pista_aina_sumida",
                "estrela_exposta" to "cena_pista_estrela_exposta",
                "carta_sal" to "cena_pista_carta_sal",
                "livro_fundadores" to "cena_pista_livro_fundadores",
                "pagamento" to "cena_pista_pagamento",
                "plano_otilia" to "cena_pista_plano_otilia",
                // 2.3.0: pistas das investigações reaproveitam a arte existente.
                "mergulhadores_sem_seguranca" to "cena_pista_mergulhadores",
                "mortos_atacaram" to "cena_pista_estrela_exposta",
                "nome_mergulhador" to "cena_pista_mergulhadores",
                "engenharia_sino" to "cena_pista_sino_canto",
                "ossos_estrela" to "cena_pista_aina_sumida",
                "divida_sal" to "cena_pista_pagamento",
            ),
            sceneVariants = listOf(
                SceneArt("b1_chegada", "antes_fim_luz", "cena_evento_antes_fim_luz"),
                SceneArt("b1_chegada", "antes_fim_passagem", "cena_evento_antes_fim_passagem"),
                SceneArt("b1_chegada", "antes_fim_pacto", "cena_evento_antes_fim_pacto"),
                SceneArt("b1_chegada", "antes_fim_vendida", "cena_evento_antes_fim_vendida"),
                SceneArt("b1_chegada", "antes_fim_bruma", "cena_evento_antes_fim_bruma"),
                SceneArt("b2_porao", "aina_livre", "cena_evento_aina_livre"),
                SceneArt("b2_estrela", "estrela_em_paz", "cena_evento_estrela_em_paz"),
                SceneArt("b3_vespera", "evacuacao", "cena_evento_evacuacao"),
                SceneArt("b2_arquivo", "copias_enviadas", "cena_evento_copias_enviadas"),
                SceneArt("b1_farol", "luz_na_baia", "cena_evento_luz_na_baia"),
                SceneArt("b2_recife", "canto_retorno", "cena_evento_canto_retorno"),
            ),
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
                "mergulhadores_sem_seguranca" to listOf("sem corda de segurança", "não atrasar por equipamento"),
                "mortos_atacaram" to listOf("mãos de lama segurando as cordas"),
                "nome_mergulhador" to listOf("nome do mergulhador morto"),
                "engenharia_sino" to listOf("soltar os contrapesos", "corrente aos poucos"),
                "ossos_estrela" to listOf("ossos prometidos a ainá", "redes de ossos"),
                "divida_sal" to listOf("mapa da dívida do sal", "quem lucra com o consórcio"),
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
            // Relógio de pressão (2.3.0): 6 vigílias até a maré grande. Cada
            // investigação demora 1; a espinha demora 2 (a oferta de Otília e
            // a noite da maré grande). Fazer as cinco + espinha = 7 > 6.
            pressureClocks = listOf(
                PressureClockDef(
                    id = "duas_noites", title = "Maré grande", unit = "vigília", total = 6,
                    marks = listOf(
                        PressureMark(3, "casco_reforcado", "Homens do Consórcio reforçaram o casco da Estrela com vigas novas: Otília não quer ninguém perto da popa."),
                        PressureMark(5, "guarda_dobrada", "Lanternas novas acenderam no rochedo do sino: a guarda de Otília dobrou."),
                        PressureMark(6, "queima_preparada", "A maré grande chegou. No rochedo, Otília já espera com a lanterna de vidro acesa."),
                    ),
                ),
            ),
        )
    }
}
