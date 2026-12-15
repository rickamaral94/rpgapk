package cronicas.engine

import cronicas.engine.campaign.Brisa2Campaign
import cronicas.engine.campaign.FarolCampaign
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class StoryArtTest {
    private val c = Brisa2Campaign.content
    private val s = CampaignState("teste", "Teste", 0, 0, c.id, c.version, sceneId = c.startScene)

    @Test fun acervoDoCapitulo() {
        val images = listOf(c.coverImage) + c.scenes.map { it.image } + c.encounters.map { it.image } +
            c.roundImages.values + c.clueImages.values + c.sceneVariants.map { it.image }
        assertEquals(60, images.size)
        assertEquals(60, images.distinct().size)
        val old = FarolCampaign.content
        assertTrue(images.intersect((old.scenes.map { it.image } + old.encounters.map { it.image } + old.coverImage).toSet()).isEmpty())
        assertEquals(c.clues.map { it.id }.toSet(), c.clueImages.keys)
        assertEquals(c.encounters.map { it.id }.toSet(), c.roundImages.keys)
        for ((id, sounds) in c.sceneAmbience) {
            assertTrue(c.hasScene(id))
            sounds.forEach { assertTrue(File("../app/src/main/assets/audio/sfx/$it.ogg").isFile) }
        }
    }

    @Test fun pistasNaoAparecemAntesDaDescoberta() {
        c.clues.forEach { clue ->
            val entry = LogEntry(1, LogKind.RECOMPENSA, "Nova pista: ${clue.nome}", Source.MOTOR)
            assertNull(c.discoveryImage(s, entry))
            s.clues.add(clue.id)
            assertEquals(c.clueImages.getValue(clue.id), c.discoveryImage(s, entry))
            assertNull(c.discoveryImage(s, entry.copy(kind = LogKind.JOGADOR)))
        }
    }

    @Test fun capaCenasEscolhasCombatesEFinais() {
        s.prologuePending = true
        assertEquals(c.coverImage, c.storyImage(s))
        s.prologuePending = false
        c.scenes.forEach { s.sceneId = it.id; assertEquals(it.image, c.storyImage(s)) }
        c.sceneVariants.forEach {
            s.sceneId = it.sceneId
            s.flags[it.flag] = 1
            assertEquals(it.image, c.storyImage(s))
            s.flags.clear()
            assertEquals(c.scene(it.sceneId).image, c.storyImage(s))
        }
        c.encounters.forEach {
            s.combat = CombatState(it.id)
            assertEquals(it.image, c.storyImage(s))
            s.combat!!.round = 2
            assertEquals(c.roundImages.getValue(it.id), c.storyImage(s))
            s.combat!!.round = 3
            assertEquals(it.image, c.storyImage(s))
        }
        s.combat = null
        c.endings.forEach { s.endingId = it.id; assertEquals(it.image, c.storyImage(s)) }
    }
}
