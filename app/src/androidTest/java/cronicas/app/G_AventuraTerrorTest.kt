package cronicas.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import cronicas.engine.*
import cronicas.engine.campaign.TerrorCampaign
import androidx.compose.ui.test.onAllNodesWithTag
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * A aventura de terror "O Que Sonha Sob o Sal" no app:
 * aviso de conteúdo, classes e retratos de 1926 na criação pela interface, a barra de Lucidez na tela,
 * a Lucidez caindo em jogo pela interface, e uma campanha guiada completa até um final (sem IA simulada).
 */
@RunWith(AndroidJUnit4::class)
class G_AventuraTerrorTest {
    @get:Rule val rule = androidx.compose.ui.test.junit4.createAndroidComposeRule<MainActivity>()

    @Test fun avisoClassesDe1926EBarraDeLucidez() {
        rule.idle()
        rule.click("nova_campanha")
        // o aviso fica dentro do cartão clicável da aventura, que junta a semântica dos filhos: procura na árvore sem junção
        val aviso = { rule.onAllNodesWithTag("aviso_terror", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        assertFalse("sem aviso antes de escolher o terror", aviso())
        rule.click("aventura_o_que_sonha")
        assertEquals("o_que_sonha", rule.vm.content.id)
        rule.waitUntil(120_000) { aviso() }
        say("aviso de conteúdo visível")
        rule.type("nome_campanha", "Sal pela interface")
        rule.click("criar_guiado")
        rule.type("campo_jogador", "Rita")
        rule.type("campo_personagem", "Aurélio Bastos")
        rule.click("proximo")                    // -> Classe
        assertTrue("classes de 1926 na tela", rule.has("classe_detetive") && rule.has("classe_ocultista") && rule.has("classe_medica"))
        assertFalse("classes de fantasia não aparecem", rule.has("classe_guerreiro") || rule.has("classe_batedor"))
        rule.click("classe_detetive")
        rule.click("proximo")                    // -> Origem
        rule.click("origem_bibliofilo")
        var guard = 0                            // Atributos, Perícias e (se a classe tiver) Magias
        while (!rule.has("retrato_retrato_t04") && guard++ < 5) rule.click("proximo")
        assertTrue("retratos de 1926", rule.has("retrato_retrato_t04"))
        assertFalse("retratos de fantasia não aparecem", rule.has("retrato_retrato_m05"))
        assertTrue(rule.has("retrato_retrato_t02"))
        rule.click("retrato_retrato_tclasse1")
        rule.click("retrato_retrato_t04")
        rule.click("proximo")                    // -> Resumo
        assertTrue("a ficha mostra a Lucidez", rule.hasText("Lucidez"))
        rule.click("confirmar_ficha")
        rule.type("jogador_pronto", "Saulo")
        rule.click("usar_pronto")
        rule.click("mestre_guiado")
        rule.click("comecar")
        rule.waitTag("tela_jogo", 300_000)
        rule.idle()
        assertTrue("prefácio antes da primeira cena", rule.vm.view!!.prologuePending)
        rule.startJourney()

        val v0 = rule.vm.view!!
        assertEquals("o_que_sonha", v0.contentId)
        assertEquals("c1_chegada", v0.sceneId)
        val a = v0.characters.first { it.name == "Aurélio Bastos" }
        assertEquals("detetive", a.clazz); assertEquals("bibliofilo", a.origin); assertEquals("retrato_t04", a.portrait)
        assertTrue("começa com a Lucidez cheia", a.lucidez == a.maxLucidez && a.maxLucidez >= 6)
        val saulo = v0.characters.first { it.playerName == "Saulo" }
        assertTrue("personagem pronto é de 1926", saulo.clazz in TerrorCampaign.content.classIds)
        assertTrue(rule.has("modo_guiado")); assertFalse(rule.has("modo_ia"))
        assertTrue("barra de Lucidez de quem joga", rule.has("lucidez_${v0.activeCharacter.id}"))
        say("terror: ${a.name} Lucidez ${a.lucidez}/${a.maxLucidez}; ${saulo.name} (${saulo.clazz}) ${saulo.lucidez}/${saulo.maxLucidez}")

        // palavras de 1926 sublinhadas: o toque abre a explicação, e a aba Glossário do diário guarda as que já apareceram
        val tocada = rule.tapGlossaryWord()
        assertNotNull("uma palavra de época sublinhada na cena abre a explicação", tocada)
        say("glossário: tocou em \"$tocada\"")
        rule.click("glossario_ok")
        assertFalse(rule.has("glossario_dialogo"))
        rule.click("aba_Diário")
        rule.click("diario_Glossário")
        assertTrue("o diário explica \"asilo\", que aparece no prefácio", rule.has("glossario_asilo"))
        rule.click("aba_Cena")

        // joga pela interface até alguém perder Lucidez (a noite na pensão, o sonho ou o cemitério)
        fun lost() = rule.vm.view!!.characters.any { it.lucidez < it.maxLucidez }
        rule.withoutMusic { rule.playByUi(150) { lost() || rule.vm.view!!.phase == Phase.FIM } }
        val v = rule.vm.view!!
        assertTrue("alguém perdeu Lucidez em jogo (cena ${v.sceneId})", lost())
        val c = v.characters.first { it.lucidez < it.maxLucidez }
        say("${c.name} perdeu Lucidez: ${c.lucidez}/${c.maxLucidez} em ${v.sceneId}")
        assertTrue(v.log.any { it.text.contains("Lucidez") })
        assertTrue(rule.has("lucidez_${v.activeCharacter.id}"))
        assertTrue(v.log.none { it.source == Source.IA })
        // o save guarda a Lucidez
        val saved = rule.vm.store.load(v.id).characters.first { it.id == c.id }
        assertEquals(c.lucidez, saved.lucidez); assertEquals(c.scars, saved.scars)
    }

    private val investigacao = mapOf(
        "c1_chegada" to listOf("carta", "motorista", "ir_pensao"),
        "c1_pensao" to listOf("jantar", "chaves", "ir_largo", "dormir"),
        "c1_largo" to listOf("beata", "coreto", "ir_igreja", "ir_cemiterio", "ir_cais", "ir_pensao"),
        "c1_igreja" to listOf("livro", "sacristia", "torre", "ir_largo"),
        "c1_cemiterio" to listOf("cruz", "covas", "ir_largo"),
        "c1_cais" to listOf("convencer", "ir_largo"),
        "c1_pensao_noite" to listOf("cantar", "dormir"),
        "c1_praia" to listOf("acordar_gente", "embarcar"),
        "c2_travessia" to listOf("ouvir", "olhar_agua", "chegar"),
        "c2_portao" to listOf("ler_ferraz", "entrar"),
        "c2_patio" to listOf("ir_enfermaria", "ir_arquivo", "ir_diretor", "ir_capela", "ir_ala_leste", "ir_hidro", "sessao"),
        "c2_enfermaria" to listOf("examinar", "esconder_lucio", "voltar"),
        "c2_arquivo" to listOf("fichas", "ler_tudo", "voltar"),
        "c2_diretor" to listOf("gaveta", "forcar", "estante", "voltar"),
        "c2_hidroterapia" to listOf("cisterna", "voltar"),
        "c2_ala_leste" to listOf("cama", "paredes", "voltar"),
        "c2_capela" to listOf("altar", "rezar", "voltar"),
        "c2_sessao" to listOf("descer"),
        "c3_descida" to listOf("esgueirar"),
        "c3_igreja_afogada" to listOf("badalo", "descansar", "rampa"),
        "c3_1919" to listOf("lembrar"),
        "c3_porta" to listOf("sino"),
        "c3_silencio" to listOf("sino"),
    )
    private val conversas = mapOf(
        "c1_pensao" to listOf("iracema" to "cantiga"),
        "c2_enfermaria" to listOf("lucio" to "desenho", "lucio" to "sino"),
    )

    /** Campanha guiada inteira pelo ViewModel (dois jogadores, dado físico sempre 20), com a investigação completa. */
    @Test fun campanhaCompletaDeTerror_doisJogadores() = rule.withoutDiceAnimation {
        rule.idle()
        rule.runOnUiThread { rule.vm.selectAdventure("o_que_sonha") }
        val content = rule.vm.content
        assertEquals("o_que_sonha", content.id)
        val drafts = (0 until 2).map { CharacterDraft.pregen(it, "Jogador ${it + 1}", content) }
        rule.runOnUiThread { rule.vm.createCampaign("Sal completo", drafts, DmMode.GUIADO) }
        rule.waitTag("tela_jogo", 300_000); rule.idle()
        rule.startJourney()
        assertTrue(rule.has("modo_guiado"))
        val moves = mutableMapOf<String, Int>()
        val talked = mutableSetOf<String>()
        var minLucidez = Int.MAX_VALUE
        var steps = 0
        while (rule.vm.view!!.phase != Phase.FIM && steps++ < 4000) {
            rule.idle()
            rule.runOnUiThread { rule.vm.passTo = null; rule.vm.levelUps.clear() }
            val v = rule.vm.view!!
            val vm = rule.vm
            v.characters.forEach {
                assertTrue("${it.name} Lucidez ${it.lucidez}/${it.maxLucidez}", it.lucidez in 0..it.maxLucidez)
                minLucidez = minOf(minLucidez, it.lucidez)
            }
            val talk = if (v.phase == Phase.CENA) conversas[v.sceneId]?.firstOrNull { "${v.sceneId}/${it.first}/${it.second}" !in talked } else null
            rule.runOnUiThread {
                when {
                    talk != null -> {
                        talked += "${v.sceneId}/${talk.first}/${talk.second}"
                        say("[Sal] conversa com ${talk.first}: ${talk.second}")
                        vm.talkTopic(talk.first, talk.second)
                    }
                    v.phase == Phase.TESTE_PENDENTE -> vm.roll(List(vm.engine.pendingD20Count(v)) { 20 }, null)
                    v.phase == Phase.COMBATE -> combat(vm, v)
                    v.phase == Phase.CENA -> {
                        val views = vm.engine.choiceViews(v).filter { it.available }
                        val sc = v.sceneId
                        val ok = views.filter { it.choice.kind != ChoiceKind.MOVER || (moves["$sc/${it.choice.id}"] ?: 0) < 2 }.ifEmpty { views }
                        val pick = investigacao[sc]?.firstNotNullOfOrNull { id -> ok.firstOrNull { it.choice.id == id } }
                            ?: ok.firstOrNull { it.choice.kind !in setOf(ChoiceKind.MOVER, ChoiceKind.LUTAR, ChoiceKind.DECIDIR) }
                            ?: ok.firstOrNull { it.choice.kind == ChoiceKind.DECIDIR }
                            ?: ok.firstOrNull { it.choice.kind == ChoiceKind.MOVER && it.choice.id != "voltar" && (moves["$sc/${it.choice.id}"] ?: 0) == 0 }
                            ?: ok.firstOrNull { it.choice.kind == ChoiceKind.LUTAR } ?: ok.first()
                        if (pick.choice.kind == ChoiceKind.MOVER) moves["$sc/${pick.choice.id}"] = (moves["$sc/${pick.choice.id}"] ?: 0) + 1
                        vm.choose(pick.choice.id)
                    }
                    else -> {}
                }
            }
        }
        rule.idle()
        val end = rule.vm.view!!
        say("[Sal] final ${end.endingId} em $steps passos; Lucidez ${end.characters.map { "${it.lucidez}/${it.maxLucidez} cic ${it.scars}" }}; mínima $minLucidez; flags ${end.flags.keys.sorted()}")
        assertEquals(Phase.FIM, end.phase)
        assertEquals("o_que_sonha", end.contentId)
        // com a investigação completa e o dado em 20 o caminho é o do sino; o combate final ainda pode ser perdido
        // (os inimigos rolam com a semente da campanha) e aí o grupo acaba internado
        assertTrue("final ${end.endingId}", end.endingId in setOf("fim_despertar", "fim_internados"))
        assertTrue("a cantiga e o desenho de Lúcio foram achados", "cantiga" in end.flags && "lucio_amigo" in end.flags)
        assertTrue("a Lucidez caiu em algum momento", minLucidez < end.characters.maxOf { it.maxLucidez })
        assertTrue("narração toda do roteiro (nenhuma IA simulada)", end.log.none { it.source == Source.IA })
        val saved = rule.vm.store.load(end.id)
        assertEquals(end.endingId, saved.endingId)
        assertEquals(end.characters.map { it.lucidez to it.scars }, saved.characters.map { it.lucidez to it.scars })
        rule.waitInScene("epilogo")
        say("[Sal] epílogo visível na tela")
    }

    private fun combat(vm: GameViewModel, v: CampaignState) {
        val cs = v.combat!!
        if (cs.outcome != null) { vm.finishCombat(); return }
        val c = vm.engine.combat.currentCharacter(v) ?: return
        val target = cs.enemies.firstOrNull { it.active && vm.engine.combat.planWeaponAttack(v, c, it.uid, null).error == null }
        val a: CombatAction = when {
            !cs.acted && target != null -> CombatAction.Attack(target.uid)
            !cs.acted && !cs.moved -> CombatAction.Move(Zone.PERTO, cs.enemies.first { it.active }.uid)
            else -> CombatAction.EndTurn
        }
        val n = vm.d20Needed(a)
        vm.combat(a, if (n > 0) List(n) { 20 } else null)
    }
}
