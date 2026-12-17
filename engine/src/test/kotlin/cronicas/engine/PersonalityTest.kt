package cronicas.engine

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.junit.Assert.*
import org.junit.Test

class PersonalityTest {
    @Test fun humorEvoluiComFatosENaoSemEvento() {
        val game = TestKit.newSession()
        val s = game.state
        s.sceneId = "a1_taverna"
        game.setActive(0)
        val joca = game.engine.content.npc("joca")
        // Conversar, sem fato registrado, não move eixo nenhum.
        val topic = game.engine.availableTopics(s, joca).first()
        game.talkTopic("joca", topic.id)
        assertEquals(Mood.NEUTRO, s.bond("joca")!!.mood())
        // Ajudar duas vezes: gratidão e humor grato, com expressão e saudação próprias.
        s.deed("joca", "pc0", "ajuda", 1)
        assertEquals(Mood.SIMPATIA, s.bond("joca")!!.mood())
        s.deed("joca", "pc0", "outra ajuda", 1)
        val bond = s.bond("joca")!!
        assertEquals(2, bond.gratitude)
        assertEquals(Mood.GRATIDAO, bond.mood())
        assertEquals(Expression.ALEGRIA, joca.reaction(s))
        assertTrue(joca.recall(s, null, "Pois não.").contains("devo muito"))
        assertTrue(joca.personalContext(s).contains("HUMOR ATUAL"))
        assertTrue(joca.personalContext(s).contains("Grato"))
        // Isolado por herói: o outro personagem continua neutro para o Joca.
        game.setActive(1)
        assertNull(s.bond("joca"))
        assertEquals("", joca.personalContext(s))
    }

    @Test fun prejuizoGeraRancorEMedoEBloqueiaFavores() {
        val game = TestKit.newSession()
        val s = game.state
        s.sceneId = "a1_taverna"
        game.setActive(0)
        val joca = game.engine.content.npc("joca")
        s.deed("joca", "pc0", "ajuda", 1)
        assertTrue(game.engine.offers(s, "joca").any { it.favor == Favor.APOIO && it.enabled })
        s.deed("joca", "pc0", "prejuízo", -1)
        s.deed("joca", "pc0", "outro prejuízo", -1)
        val bond = s.bond("joca")!!
        assertEquals(2, bond.resentment)
        assertEquals(Mood.RANCOR, bond.mood())
        assertEquals("Rancor", bond.standing())
        assertEquals(Expression.RAIVA, joca.reaction(s))
        assertTrue(joca.recall(s, null, "Hm.").contains("não esqueci"))
        assertFalse(game.engine.offers(s, "joca").any { it.favor == Favor.APOIO && it.enabled })
        // Dano forte assusta; ajuda posterior acalma e reduz o rancor.
        s.deed("joca", "pc0", "ameaça", -2)
        assertEquals(1, s.bond("joca")!!.fear)
        s.deed("joca", "pc0", "reparação", 1)
        assertEquals(0, s.bond("joca")!!.fear)
        assertEquals(2, s.bond("joca")!!.resentment)
    }

    @Test fun promessaCumpridaOuQuebradaMoveOHumor() {
        val game = TestKit.newSession()
        val s = game.state
        s.sceneId = "a1_taverna"
        game.setActive(0)
        game.talkFree("joca", "Prometo resgatar Ilda")
        game.engine.applyEffects(s, listOf(Effect.SetFlag("ilda_resgatada")), "teste", mutableListOf(), "pc0")
        val bond = s.bond("joca")!!
        assertEquals(1, bond.results.size)
        assertTrue(bond.results.single().kept)
        assertEquals(1, bond.gratitude)
        assertEquals(0, bond.resentment)
    }

    @Test fun saveAntigoSemEixosCarregaNeutro() {
        val json = """{"id":"x","name":"Antiga","createdAt":1,"updatedAt":1,"contentId":"farol","contentVersion":1,""" +
            """"characters":[],"npcMemories":[{"npc":"joca","hero":"pc0","trust":1}]}"""
        val restored = GameJson.decodeFromString<CampaignState>(json)
        val bond = restored.bond("joca", "pc0")!!
        assertEquals(0, bond.gratitude)
        assertEquals(0, bond.fear)
        assertEquals(0, bond.resentment)
        assertEquals(Mood.NEUTRO, bond.mood())
        // E o save novo preserva os eixos na ida e volta.
        val moved = bond.shifted(gratitude = 2, fear = 1)
        val round = GameJson.decodeFromString<NpcMemory>(GameJson.encodeToString(NpcMemory.serializer(), moved))
        assertEquals(moved, round)
    }
}
