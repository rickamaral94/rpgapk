package cronicas.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cronicas.app.AudioDirector

/** Ajustes de música, efeitos, dado animado e vibração. Tudo fica guardado no aparelho. */
@Composable
fun SoundSettingsDialog(a: AudioDirector, onClose: () -> Unit) {
    AlertDialog(onDismissRequest = onClose, title = { Text("Música, efeitos e dado") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()).testTag("ajustes_som")) {
            Toggle("Animar cenários", a.animatedScenes, "cenarios_animados") { a.updateAnimatedScenes(it) }
            Toggle("Sons do ambiente", a.ambientOn, "sons_ambiente") { a.updateAmbientOn(it) }
            Toggle("Música ambiente", a.musicOn, "som_musica") { a.updateMusicOn(it) }
            Text("Volume da música", fontSize = 13.sp)
            Slider(a.musicVolume, { a.updateMusicVolume(it) }, enabled = a.musicOn, modifier = Modifier.testTag("som_vol_musica"))
            Text(a.playingTrack?.let { "Tocando agora: ${trackName(it)}" } ?: "Nenhuma música tocando", fontSize = 12.sp, color = Mist)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Toggle("Efeitos sonoros (dado, golpes, magias…)", a.effectsOn, "som_efeitos") { a.updateEffectsOn(it) }
            Text("Volume dos efeitos", fontSize = 13.sp)
            Slider(a.effectsVolume, { a.updateEffectsVolume(it) }, enabled = a.effectsOn, modifier = Modifier.testTag("som_vol_efeitos"))
            OutlinedButton(onClick = { a.sfx("dado"); a.sfxAt(900, "critico") }, enabled = a.effectsOn, modifier = Modifier.testTag("som_testar")) { Text("Ouvir um exemplo") }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Toggle("Dado animado nas rolagens", a.diceAnimation, "som_dado") { a.updateDiceAnimation(it) }
            Text("O dado gira e para no valor que o jogo já sorteou. Desligue para jogar mais rápido.", fontSize = 12.sp, color = Mist)
            Toggle("Vibrar ao rolar o dado, em críticos e golpes", a.vibration, "som_vibrar") { a.updateVibration(it) }
            Toggle("Oferecer a opção de dado físico (digitar o valor)", a.physicalDice, "som_dado_fisico") { a.updatePhysicalDice(it) }
        }
    }, confirmButton = { TextButton(onClick = onClose, Modifier.testTag("fechar_som")) { Text("Fechar") } })
}

@Composable
private fun Toggle(label: String, value: Boolean, tag: String, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Switch(value, onChange, Modifier.testTag(tag)); Spacer(Modifier.width(8.dp)); Text(label, fontSize = 14.sp)
    }
}

private fun trackName(id: String) = when (id) {
    "taverna" -> "Taverna"; "vila" -> "Vila e estrada"; "floresta" -> "Floresta"; "caverna" -> "Cavernas e criptas"
    "castelo" -> "Salões e castelo"; "mar" -> "Mar e bruma"; "tensao" -> "Tensão"; "combate" -> "Combate"
    "chefe" -> "Batalha decisiva"; "final" -> "Tema principal"; else -> id
}
