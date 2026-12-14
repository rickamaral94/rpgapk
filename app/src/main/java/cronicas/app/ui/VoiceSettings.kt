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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import cronicas.app.Narrator
import cronicas.app.NeuralVoiceSpec

/**
 * Ajustes da voz do narrador: voz neural do app (download único), voz do Android, velocidade, tom e vozes dos
 * personagens. Tudo fala offline.
 */
@Composable
fun VoiceSettingsDialog(n: Narrator, onClose: () -> Unit) {
    val ctx = LocalContext.current
    AlertDialog(onDismissRequest = onClose, modifier = Modifier.testTag("ajustes_voz"), title = { Text("Voz do narrador") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(n.enabled, { n.setOn(it) }, Modifier.testTag("voz_ligada")); Spacer(Modifier.width(8.dp)); Text("Ler a narração em voz alta", fontSize = 14.sp)
            }
            Text(n.statusText, fontSize = 12.sp, color = Mist, modifier = Modifier.testTag("voz_status"))

            NeuralVoiceSection(n)

            if (n.voices.isNotEmpty()) {
                Text("Voz do Android" + if (n.neuralActive) " (reserva)" else "", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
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
            OutlinedButton(onClick = { n.preview() }, enabled = n.ready, modifier = Modifier.fillMaxWidth().testTag("voz_ouvir")) { Text("Ouvir um exemplo") }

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

/** Voz neural do app: Faber (narrador) e Cadu (personagens), baixadas uma vez e conferidas. */
@Composable
private fun NeuralVoiceSection(n: Narrator) {
    val files = n.neuralFiles
    var importFor by remember { mutableStateOf<NeuralVoiceSpec.Spec?>(null) }
    var mobile by remember { mutableStateOf(false) }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val v = importFor; if (uri != null && v != null) files.import(v, uri)
    }
    Text("Voz neural do app", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
    Text("Vozes masculinas em português do Brasil que rodam no próprio aparelho, sem internet depois de baixadas. " +
        "Soam bem mais naturais que a maioria das vozes do Android. ${NeuralVoiceSpec.LICENSE}.", fontSize = 12.sp, color = Mist)
    NeuralVoiceSpec.all.forEach { v ->
        val st = files.states[v.id]
        Column(Modifier.fillMaxWidth().padding(top = 6.dp).testTag("voz_neural_${v.id}")) {
            Text("${v.name} · ${v.role} · ${v.sizeText}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            when {
                st == null -> {}
                st.installed -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✓ instalada", color = Kelp, fontSize = 12.sp, modifier = Modifier.testTag("voz_neural_ok_${v.id}"))
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { files.delete(v) }) { Text("Apagar") }
                }
                st.working != null -> { Text(st.working, fontSize = 12.sp); LinearProgressIndicator(Modifier.fillMaxWidth()) }
                st.downloading -> {
                    Text("Baixando: %.0f de %.0f MB".format(st.downloaded / 1e6, st.total / 1e6) +
                        if (st.paused) " (pausado: aguardando rede/Wi-Fi)" else "", fontSize = 12.sp)
                    LinearProgressIndicator(progress = { (st.downloaded.toFloat() / st.total).coerceIn(0f, 1f) }, Modifier.fillMaxWidth())
                    TextButton(onClick = { files.cancel(v) }) { Text("Cancelar") }
                }
                else -> {
                    st.error?.let { Text(it, color = Coral, fontSize = 12.sp) }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = { files.download(v, mobile) }, modifier = Modifier.testTag("baixar_voz_${v.id}")) { Text("Baixar") }
                        TextButton(onClick = { importFor = v; importer.launch(arrayOf("*/*")) }) { Text("Importar .onnx") }
                    }
                }
            }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(mobile, { mobile = it }); Text("Permitir baixar pelos dados móveis", fontSize = 12.sp)
    }
    if (files.states[NeuralVoiceSpec.FABER.id]?.installed == true) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(n.preferNeural, { n.setNeural(it) }, Modifier.testTag("usar_voz_neural")); Spacer(Modifier.width(8.dp))
            Text("Usar a voz neural (desligado: voz do Android)", fontSize = 14.sp)
        }
    }
}
