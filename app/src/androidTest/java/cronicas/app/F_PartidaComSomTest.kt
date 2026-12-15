package cronicas.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import cronicas.engine.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Uma partida inteira de cada aventura com TUDO ligado: música, efeitos, dado animado e vibração, rolando os dados
 * no app (sorteio de verdade). Serve para gravar o som que o emulador realmente toca (emulador com "-audio wav") e
 * conferir depois, pelo espectro, cada trilha e efeito. O app registra no logcat (tag CronicasAudio) cada trilha e
 * efeito que pede, com a hora; este teste registra as cenas (tag CronicasTeste).
 *
 * Uso: tools/emulator-tests.sh F   (demora: o dado animado aparece em todas as rolagens)
 */
@RunWith(AndroidJUnit4::class)
class F_PartidaComSomTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    /** Grava o som do aparelho durante [block] em files/som/[file].bin (o script copia para a pasta de saída). */
    private fun <T> recording(file: String, block: () -> T): T {
        val inst = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
        val pkg = inst.targetContext.packageName
        inst.uiAutomation.grantRuntimePermission(pkg, android.Manifest.permission.RECORD_AUDIO)
        val rec = OutputSpectrumRecorder(java.io.File(inst.targetContext.getExternalFilesDir(null), "som/$file.bin"))
        // volume de mídia no máximo, como alguém jogando com som: o Visualizer mede o som depois do volume do aparelho
        val am = inst.targetContext.getSystemService(android.media.AudioManager::class.java)
        val vol = am.getStreamVolume(android.media.AudioManager.STREAM_MUSIC)
        am.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, am.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC), 0)
        say("volume de mídia: ${am.getStreamVolume(android.media.AudioManager.STREAM_MUSIC)}/${am.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC)} (antes $vol)")
        rec.start()
        try { return block() } finally {
            rec.stop()
            am.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, vol, 0)
            assertTrue("o Visualizer capturou o som", rec.captures > 50)
        }
    }

    @Test fun a0_capturaDoSomFunciona() = recording("tela_inicial") {
        rule.idle()
        rule.runOnUiThread { rule.vm.audio.updateMusicOn(true); rule.vm.audio.updateEffectsOn(true) }
        rule.waitUntil(30_000) { rule.vm.audio.playingTrack == "final" }
        Thread.sleep(6_000)
        rule.runOnUiThread { rule.vm.audio.sfx("dado") }
        Thread.sleep(3_000)
        rule.runOnUiThread { rule.vm.audio.sfx("critico") }
        Thread.sleep(4_000)
    }

    private fun play(adventure: String, name: String, players: Int, prefs: Map<String, List<String>>): CampaignState = recording(adventure) {
        playInner(adventure, name, players, prefs)
    }

    private fun playInner(adventure: String, name: String, players: Int, prefs: Map<String, List<String>>): CampaignState {
        rule.idle()
        val a = rule.vm.audio
        rule.runOnUiThread {
            a.updateMusicOn(true); a.updateEffectsOn(true); a.updateDiceAnimation(true); a.updateVibration(true)
            a.updatePhysicalDice(false)
            rule.vm.selectAdventure(adventure)
        }
        val content = rule.vm.content
        assertEquals(adventure, content.id)
        say("[$name] início da partida")
        val drafts = (0 until players).map { CharacterDraft.pregen(it, "Jogador ${it + 1}", content) }
        rule.runOnUiThread { rule.vm.createCampaign(name, drafts, DmMode.GUIADO) }
        rule.waitTag("tela_jogo", 300_000); rule.idle()
        rule.startJourney()
        val moves = mutableMapOf<String, Int>()
        val tracks = linkedSetOf<String>()
        var lastScene = ""
        var lastTrack: String? = null
        var steps = 0
        var rolls = 0
        while (rule.vm.view!!.phase != Phase.FIM && steps++ < 3000) {
            rule.idle()
            rule.runOnUiThread { rule.vm.passTo = null; rule.vm.levelUps.clear() }
            val v = rule.vm.view!!
            val vm = rule.vm
            if (v.sceneId != lastScene) { lastScene = v.sceneId; say("[$name] cena ${v.sceneId} (${content.scene(v.sceneId).location})") }
            val track = vm.audio.currentTrack
            if (track != lastTrack) { lastTrack = track; track?.let { tracks += it }; say("[$name] trilha $track") }
            rule.runOnUiThread {
                when (v.phase) {
                    Phase.TESTE_PENDENTE -> { rolls++; vm.roll(null, null) }
                    Phase.COMBATE -> { if (combat(vm, v)) rolls++ }
                    Phase.CENA -> {
                        val views = vm.engine.choiceViews(v).filter { it.available }
                        val sc = v.sceneId
                        val ok = views.filter { it.choice.kind != ChoiceKind.MOVER || (moves["$sc/${it.choice.id}"] ?: 0) < 2 }.ifEmpty { views }
                        val pick = prefs[sc]?.firstNotNullOfOrNull { id -> ok.firstOrNull { it.choice.id == id } }
                            ?: ok.firstOrNull { it.choice.kind !in setOf(ChoiceKind.MOVER, ChoiceKind.LUTAR, ChoiceKind.DECIDIR) }
                            ?: ok.firstOrNull { it.choice.kind == ChoiceKind.DECIDIR }
                            ?: ok.firstOrNull { it.choice.kind == ChoiceKind.MOVER && it.choice.id != "voltar" && (moves["$sc/${it.choice.id}"] ?: 0) == 0 }
                            ?: ok.firstOrNull { it.choice.kind == ChoiceKind.LUTAR } ?: ok.first()
                        if (pick.choice.kind == ChoiceKind.MOVER) moves["$sc/${pick.choice.id}"] = (moves["$sc/${pick.choice.id}"] ?: 0) + 1
                        vm.choose(pick.choice.id)
                    }
                    Phase.FIM -> {}
                }
            }
        }
        rule.idle()
        // deixa o tema final tocar um pouco para a gravação
        rule.waitUntil(30_000) { rule.vm.audio.currentTrack == content.finalTrack }
        Thread.sleep(8_000)
        val end = rule.vm.view!!
        say("[$name] trilha ${rule.vm.audio.currentTrack}")
        say("[$name] final ${end.endingId} em $steps passos, $rolls rolagens do grupo no dado animado; trilhas: ${tracks.joinToString()}")
        say("[$name] efeitos pedidos: ${rule.vm.audio.played.groupingBy { it }.eachCount()}")
        say("[$name] vibrações pedidas: ${rule.vm.audio.vibrationRequests}")
        assertEquals(Phase.FIM, end.phase)
        assertTrue("narração toda do roteiro", end.log.none { it.source == Source.IA })
        assertTrue("tocou música de combate", tracks.any { it == content.combatTrack || it in content.encounterMusic.values })
        assertTrue("tocou o tema final", content.finalTrack in tracks || rule.vm.audio.currentTrack == content.finalTrack)
        assertTrue("som do dado", "dado" in rule.vm.audio.played)
        return end
    }

    /** Ataca o primeiro inimigo ao alcance; devolve true se a ação rola dado. */
    private fun combat(vm: GameViewModel, v: CampaignState): Boolean {
        val cs = v.combat!!
        if (cs.outcome != null) { vm.finishCombat(); return false }
        val c = vm.engine.combat.currentCharacter(v) ?: return false
        val target = cs.enemies.firstOrNull { it.active && vm.engine.combat.planWeaponAttack(v, c, it.uid, null).error == null }
        val a: CombatAction = when {
            !cs.acted && target != null -> CombatAction.Attack(target.uid)
            !cs.acted && !cs.moved -> CombatAction.Move(Zone.PERTO, cs.enemies.first { it.active }.uid)
            else -> CombatAction.EndTurn
        }
        val rolls = vm.d20Needed(a) > 0
        vm.combat(a)
        return rolls
    }

    @Test fun a_partidaBrisaleira() {
        play("luz_de_brisaleira", "Som Brisaleira", 2, mapOf("a3_decisao" to listOf("reacender"), "a3_confronto" to listOf("lutar_quina", "escapar")))
    }

    @Test fun b_partidaCoroa() {
        play("coroa_de_brasa", "Som Coroa", 2, mapOf(
            "c1_javali" to listOf("berta", "bardo", "aceitar"),
            "c2_encruzilhada" to listOf("ir_castelo", "ir_torre", "ir_bosque", "conselho"),
            "c3_sope" to listOf("minas", "assalto", "ponte"),
            "c3_despertar" to listOf("palavra", "lutar_aliados", "lutar"),
        ))
    }

    @Test fun c_partidaTerror() {
        val end = play("o_que_sonha", "Som Terror", 2, mapOf(
            "c1_chegada" to listOf("carta", "ir_pensao"),
            "c1_pensao" to listOf("jantar", "ir_largo", "dormir"),
            "c1_largo" to listOf("ir_igreja", "ir_cemiterio", "ir_cais", "ir_pensao"),
            "c1_pensao_noite" to listOf("cantar", "dormir"),
            "c2_patio" to listOf("ir_hidro", "ir_ala_leste", "ir_capela", "sessao"),
            "c3_igreja_afogada" to listOf("badalo", "rampa"),
            "c3_porta" to listOf("sino", "lutar"),
        ))
        val sfx = rule.vm.audio.played.toSet()
        // os sons das cenas de terror (ondas na chegada, sino na igreja, rangido na pensão...) e os da Lucidez
        assertTrue("efeitos de cena do terror: $sfx", sfx.containsAll(listOf("ondas", "sino", "rangido")))
        assertTrue("efeitos de Lucidez: $sfx", "sussurro" in sfx || "batimento" in sfx)
        say("[Som Terror] Lucidez final ${end.characters.map { "${it.lucidez}/${it.maxLucidez}" }}")
    }

}
