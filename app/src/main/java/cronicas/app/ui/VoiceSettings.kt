package cronicas.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cronicas.app.Narrator

/** Ajustes da voz do narrador: voz, mecanismo, velocidade, tom e vozes dos personagens. Tudo offline. */
@Composable
fun VoiceSettingsDialog(n: Narrator, onClose: () -> Unit) {
    val ctx = LocalContext.current
    AlertDialog(onDismissRequest = onClose, modifier = Modifier.testTag("ajustes_voz"), title = { Text("Voz do narrador") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(n.enabled, { n.setOn(it) }, Modifier.testTag("voz_ligada")); Spacer(Modifier.width(8.dp)); Text("Ler a narração em voz alta", fontSize = 14.sp)
            }
            Text(n.statusText, fontSize = 12.sp, color = Mist, modifier = Modifier.testTag("voz_status"))

            if (n.voices.isNotEmpty()) {
                Text("Voz", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                n.voices.forEach { v ->
                    Row(Modifier.fillMaxWidth().clickable { n.selectVoice(v.name); n.preview() }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(n.voiceName == v.name, { n.selectVoice(v.name); n.preview() })
                        Text(v.label, fontSize = 13.sp)
                    }
                }
            }
            Text("Velocidade: ${"%.2f".format(n.rate)}×", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
            Slider(n.rate, { n.updateRate(it) }, valueRange = 0.6f..1.4f, modifier = Modifier.testTag("voz_velocidade"))
            Text("Tom: ${"%.2f".format(n.pitch)}", fontWeight = FontWeight.Bold)
            Slider(n.pitch, { n.updatePitch(it) }, valueRange = 0.7f..1.3f, modifier = Modifier.testTag("voz_tom"))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(n.characterVoices, { n.updateCharacterVoices(it) }); Spacer(Modifier.width(8.dp))
                Text("Falas dos personagens com outra voz (ou outro tom)", fontSize = 14.sp)
            }
            OutlinedButton(onClick = { n.preview() }, enabled = n.available, modifier = Modifier.fillMaxWidth().testTag("voz_ouvir")) { Text("Ouvir um exemplo") }

            if (n.engines.size > 1) {
                Text("Mecanismo de voz", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                n.engines.forEach { e ->
                    Row(Modifier.fillMaxWidth().clickable { n.selectEngine(e.pkg) }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(n.enginePkg == e.pkg, { n.selectEngine(e.pkg) }); Text(e.label, fontSize = 13.sp)
                    }
                }
            }
            Text("Vozes melhores", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
            Text("A voz vem do próprio Android. Muitos aparelhos oferecem vozes pt-BR de \"alta qualidade\" que são baixadas uma única vez e depois funcionam sem internet. Depois de instalar, toque em \"Atualizar lista\".", fontSize = 12.sp, color = Mist)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = { runCatching { ctx.startActivity(n.installVoicesIntent()) } }) { Text("Instalar vozes") }
                TextButton(onClick = { runCatching { ctx.startActivity(n.ttsSettingsIntent()) } }) { Text("Ajustes do Android") }
                TextButton(onClick = { n.reload() }) { Text("Atualizar lista") }
            }
        }
    }, confirmButton = { TextButton(onClick = onClose, Modifier.testTag("fechar_voz")) { Text("Fechar") } })
}
