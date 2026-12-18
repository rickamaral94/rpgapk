package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

/**
 * Voz por gênero do personagem (2.0.11): feminina fala com voz feminina, masculino com
 * voz masculina, narração segue com o narrador. Determinístico, sem aparelho.
 */
class VozGeneroTest {

    @Test fun todosOsNpcsDasQuatroJornadasTemGeneroDeVoz() {
        for (content in TestKit.all) {
            for (npc in content.npcs) {
                assertTrue("${content.title}: ${npc.id} sem gênero de voz", npc.voice != VoiceGender.NEUTRO)
            }
        }
        // exemplos lidos do conteúdo (descrição e pronomes)
        val brisa = TestKit.all.first { it.npcs.any { n -> n.id == "benedita" } }
        assertEquals(VoiceGender.FEMININO, brisa.npc("benedita").voice)
        assertEquals(VoiceGender.FEMININO, brisa.npc("salua").voice)
        assertEquals(VoiceGender.MASCULINO, brisa.npc("joca").voice)
        val coroa = TestKit.all.first { it.npcs.any { n -> n.id == "ugra" } }
        assertEquals(VoiceGender.FEMININO, coroa.npc("ugra").voice) // "Ela bate no peito"
        assertEquals(VoiceGender.MASCULINO, coroa.npc("vharzul").voice) // "ele sempre a quis"
    }

    @Test fun roteiroCarregaGeneroSoNoDialogo() {
        val segs = SpeechScript.build(listOf(
            SpeechPart("A chuva bate nas janelas.", false),
            SpeechPart("Sentem-se perto do fogo!", true, VoiceGender.FEMININO),
            SpeechPart("E não reparem no bardo.", true, VoiceGender.MASCULINO),
        ))
        assertEquals(VoiceGender.NEUTRO, segs[0].voice)
        assertFalse(segs[0].dialogue)
        assertEquals(VoiceGender.FEMININO, segs[1].voice)
        assertEquals(VoiceGender.MASCULINO, segs[2].voice)
        // narração nunca herda gênero, mesmo se quem chama passar um
        val narr = SpeechScript.build(listOf(SpeechPart("O vento uiva.", false, VoiceGender.FEMININO)))
        assertEquals(VoiceGender.NEUTRO, narr.single().voice)
        // caminho antigo (pares) segue neutro, como antes
        val antigo = SpeechScript.build(listOf("Olá, viajantes." to true))
        assertEquals(VoiceGender.NEUTRO, antigo.single().voice)
    }

    @Test fun tomCompensaQuandoNaoHaVozDoGenero() {
        // sem voz própria: feminina sobe bem o tom, masculino desce, neutro como antes
        assertTrue(VoiceCasting.pitchFor(VoiceGender.FEMININO, hasOwnVoice = false) > 1.15f)
        assertTrue(VoiceCasting.pitchFor(VoiceGender.MASCULINO, hasOwnVoice = false) < 0.95f)
        assertEquals(0.86f, VoiceCasting.pitchFor(VoiceGender.NEUTRO, hasOwnVoice = false), 0.001f)
        // com voz própria: só um empurrão leve, a voz já é do gênero
        assertTrue(VoiceCasting.pitchFor(VoiceGender.FEMININO, hasOwnVoice = true) in 1f..1.1f)
        assertTrue(VoiceCasting.pitchFor(VoiceGender.MASCULINO, hasOwnVoice = true) in 0.9f..1f)
    }

    @Test fun escolhaDeVozDoAndroidPeloNome() {
        val nomes = listOf(
            "pt-br-x-afs#female_1-local",
            "pt-br-x-afs#male_1-local",
            "pt-BR-language",
        )
        // "female" contém "male": o feminino tem de ser reconhecido primeiro
        assertEquals(VoiceGender.FEMININO, VoiceCasting.genderOfVoiceName(nomes[0]))
        assertEquals(VoiceGender.MASCULINO, VoiceCasting.genderOfVoiceName(nomes[1]))
        assertEquals(VoiceGender.NEUTRO, VoiceCasting.genderOfVoiceName(nomes[2]))
        assertEquals(nomes[0], VoiceCasting.pickVoiceName(nomes, VoiceGender.FEMININO))
        assertEquals(nomes[1], VoiceCasting.pickVoiceName(nomes, VoiceGender.MASCULINO))
        // sem voz do gênero instalada: null, e quem chama cai no tom
        assertNull(VoiceCasting.pickVoiceName(listOf("pt-BR-language"), VoiceGender.FEMININO))
        assertNull(VoiceCasting.pickVoiceName(nomes, VoiceGender.NEUTRO))
    }
}
