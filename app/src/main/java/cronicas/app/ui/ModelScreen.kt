package cronicas.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cronicas.app.AiStatus
import cronicas.app.GameViewModel
import cronicas.app.ModelSpec
import cronicas.app.Screen

@Composable
fun ModelScreen(vm: GameViewModel) {
    val reqs = remember(vm.ai, vm.download) { vm.models.requirements() }
    var allowMobile by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) vm.importModel(uri) }
    val installed = vm.models.installed

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("tela_modelo")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { vm.screen = Screen.Home }) { Text("‹ Voltar") }
            Text("Mestre IA local", style = MaterialTheme.typography.headlineSmall)
        }
        Text("O Mestre IA narra cenas, interpreta personagens e entende ações livres usando um modelo de linguagem que roda " +
            "inteiramente no seu aparelho. O download é feito uma única vez; depois o jogo funciona sem internet.", fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        Text("As regras, dados, fichas e recompensas são sempre calculados pelo motor do jogo — a IA só propõe e narra.", fontSize = 13.sp, color = Mist)

        SectionTitle("O que será baixado")
        InfoCard {
            LabeledRow("Modelo", ModelSpec.NAME)
            LabeledRow("Tamanho do download", ModelSpec.sizeText())
            LabeledRow("Licença", ModelSpec.LICENSE)
            LabeledRow("Origem", "huggingface.co (Qwen)")
            Text("Integridade conferida por SHA-256 antes de usar.", fontSize = 12.sp, color = Mist)
        }

        SectionTitle("Requisitos deste aparelho")
        InfoCard {
            reqs.forEach { r ->
                Row(Modifier.padding(vertical = 2.dp)) {
                    Text(if (r.ok) "✓" else "✗", color = if (r.ok) Kelp else Coral, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp))
                    Column { Text(r.label, fontWeight = FontWeight.SemiBold); Text(r.detail, fontSize = 12.sp, color = Mist) }
                }
            }
            Text("Com 3–4 GB de RAM a narração pode levar de 10 a 40 segundos por resposta. Em aparelhos mais novos, bem menos.", fontSize = 12.sp, color = Mist)
        }

        SectionTitle("Situação")
        Text(vm.ai.text, color = when (vm.ai) { is AiStatus.Ready, AiStatus.Installed -> Kelp; is AiStatus.Failed, AiStatus.Unsupported -> Coral; else -> Foam }, modifier = Modifier.testTag("status_ia"))
        vm.download?.let { d ->
            Spacer(Modifier.height(6.dp))
            Text("Baixando: ${ModelSpec.sizeText(d.bytes)} de ${ModelSpec.sizeText(if (d.total > 0) d.total else ModelSpec.SIZE)}" +
                if (d.status == android.app.DownloadManager.STATUS_PAUSED) " (pausado: aguardando rede/Wi-Fi)" else "")
            LinearProgressIndicator(progress = { if (d.total > 0) d.fraction else 0f }, Modifier.fillMaxWidth())
            TextButton(onClick = { vm.cancelDownload() }) { Text("Cancelar download") }
        }
        vm.modelWork?.let { w -> Text(w.first); LinearProgressIndicator(progress = { w.second }, Modifier.fillMaxWidth()) }

        Spacer(Modifier.height(12.dp))
        if (!installed && vm.download == null) {
            val blocking = reqs.filter { !it.ok }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(allowMobile, { allowMobile = it }); Text("Permitir baixar usando dados móveis", fontSize = 14.sp)
            }
            Button(onClick = { confirm = true }, enabled = blocking.isEmpty(), modifier = Modifier.fillMaxWidth().testTag("baixar_modelo")) {
                Text("Baixar modelo (${ModelSpec.sizeText()})")
            }
            if (blocking.isNotEmpty()) Text("Este aparelho não atende: ${blocking.joinToString { it.label }}. Use o Mestre guiado.", color = Coral, fontSize = 13.sp)
            OutlinedButton(onClick = { importer.launch(arrayOf("*/*")) }, Modifier.fillMaxWidth()) { Text("Já tenho o arquivo .gguf (importar)") }
        }
        if (installed) {
            Button(onClick = { vm.testModel() }, Modifier.fillMaxWidth().testTag("testar_modelo")) { Text("Testar o Mestre IA agora") }
            vm.modelTest?.let { InfoCard(Modifier.padding(top = 8.dp)) { Text("Resposta gerada pelo modelo:", fontWeight = FontWeight.Bold); Text(it) } }
            OutlinedButton(onClick = { confirmDelete = true }, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Remover modelo (liberar ${ModelSpec.sizeText()})") }
        }
        Spacer(Modifier.height(16.dp))
        Text("Sem o modelo — ou se ele falhar — o jogo usa o Mestre guiado: cenas e respostas escritas à mão, com as mesmas regras, " +
            "o mesmo save e o mesmo final. A tela de jogo sempre mostra qual mestre está ativo.", fontSize = 13.sp, color = Mist)
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("Baixar ${ModelSpec.sizeText()}?") },
        text = { Text("O download pode demorar e continua em segundo plano (aparece na barra de notificações). " +
            (if (allowMobile) "Pode usar dados móveis." else "Só acontece em Wi-Fi.")) },
        confirmButton = { TextButton(onClick = { confirm = false; vm.startDownload(allowMobile) }) { Text("Baixar") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
    if (confirmDelete) AlertDialog(onDismissRequest = { confirmDelete = false },
        title = { Text("Remover o modelo?") }, text = { Text("Campanhas em andamento passam a usar o Mestre guiado. Você pode baixar de novo depois.") },
        confirmButton = { TextButton(onClick = { confirmDelete = false; vm.deleteModel() }) { Text("Remover") } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } })
    BusyOverlay(vm)
}
