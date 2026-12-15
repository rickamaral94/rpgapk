package cronicas.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import cronicas.app.AiStatus
import cronicas.app.GameViewModel
import cronicas.app.Screen
import cronicas.engine.CampaignSummary
import cronicas.engine.DmMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(vm: GameViewModel) {
    var exportId by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf<CampaignSummary?>(null) }
    var voiceDialog by remember { mutableStateOf(false) }
    var soundDialog by remember { mutableStateOf(false) }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val id = exportId
        if (uri != null && id != null) vm.exportBackup(id, uri)
        exportId = null
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) vm.importBackup(uri) }
    LaunchedEffect(Unit) { vm.refreshCampaigns(); vm.refreshAi() }

    LazyColumn(Modifier.fillMaxSize().testTag("home"), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(220.dp)) {
                AssetImage("capa_inicio", Modifier.fillMaxSize(), description = "O farol de Brisaleira, o castelo de Corvalto e o asilo da Ilha da Vigília")
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, MaterialTheme.colorScheme.background))))
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text("Crônicas da Maré", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Lamp)
                    Text("RPG de mesa com mestre no aparelho · ${vm.adventures.size} aventuras", color = Foam)
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                val last = vm.campaigns.firstOrNull { !it.ended }
                if (last != null) {
                    Button(onClick = { vm.openCampaign(last.id) }, Modifier.fillMaxWidth().height(56.dp).testTag("continuar")) {
                        Text("Continuar: ${last.name} — ${last.sceneTitle}", maxLines = 1)
                    }
                    Spacer(Modifier.height(8.dp))
                }
                OutlinedButton(onClick = { vm.screen = Screen.NewCampaign }, Modifier.fillMaxWidth().height(52.dp).testTag("nova_campanha")) { Text("Nova campanha") }
                Spacer(Modifier.height(12.dp))
                InfoCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Mestre IA local", fontWeight = FontWeight.Bold)
                            Text(vm.ai.text, fontSize = 13.sp, color = when (vm.ai) { is AiStatus.Ready, AiStatus.Installed -> Kelp; is AiStatus.Failed, AiStatus.Unsupported -> Coral; else -> Mist })
                            if (vm.ai == AiStatus.NotInstalled) Text("Sem o modelo, todas as campanhas usam o Mestre guiado (roteiro pronto).", fontSize = 12.sp)
                        }
                        TextButton(onClick = { vm.screen = Screen.Model }, Modifier.testTag("abrir_modelo")) { Text("Gerenciar") }
                    }
                }
                Spacer(Modifier.height(8.dp))
                InfoCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Voz do narrador", fontWeight = FontWeight.Bold)
                            Text(vm.narrator.statusText, fontSize = 12.sp, color = Mist)
                        }
                        TextButton(onClick = { voiceDialog = true }, Modifier.testTag("abrir_voz_home")) { Text("Ajustar") }
                    }
                }
                InfoCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Música e efeitos", fontWeight = FontWeight.Bold)
                            Text(listOfNotNull(if (vm.audio.musicOn) "música ligada" else "música desligada", if (vm.audio.effectsOn) "efeitos ligados" else "efeitos desligados",
                                if (vm.audio.diceAnimation) "dado animado" else null).joinToString(" · "), fontSize = 12.sp, color = Mist)
                        }
                        TextButton(onClick = { soundDialog = true }, Modifier.testTag("abrir_som_home")) { Text("Ajustar") }
                    }
                }
                SectionTitle("Campanhas salvas")
                if (vm.campaigns.isEmpty()) Text("Nenhuma campanha ainda. Crie uma nova para começar.", color = Mist)
            }
        }
        items(vm.campaigns, key = { it.id }) { c ->
            CampaignCard(c, onOpen = { vm.openCampaign(c.id) }, onExport = {
                exportId = c.id
                exporter.launch("cronicas-${c.name.replace(Regex("[^A-Za-z0-9]+"), "-").lowercase()}.json")
            }, onDelete = { confirmDelete = c })
        }
        item {
            Column(Modifier.padding(16.dp)) {
                OutlinedButton(onClick = { importer.launch(arrayOf("application/json", "application/octet-stream", "*/*")) }, Modifier.fillMaxWidth().testTag("importar")) {
                    Text("Restaurar backup (.json)")
                }
                Spacer(Modifier.height(8.dp))
                Text("Os saves ficam só neste aparelho. Exporte um backup para guardar ou levar a outro aparelho.", fontSize = 12.sp, color = Mist)
            }
        }
    }
    confirmDelete?.let { c ->
        AlertDialog(onDismissRequest = { confirmDelete = null },
            title = { Text("Excluir \"${c.name}\"?") },
            text = { Text("O progresso desta campanha será apagado deste aparelho. Backups exportados não são afetados.") },
            confirmButton = { TextButton(onClick = { vm.deleteCampaign(c.id); confirmDelete = null }) { Text("Excluir") } },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("Cancelar") } })
    }
    if (voiceDialog) VoiceSettingsDialog(vm.narrator) { voiceDialog = false }
    if (soundDialog) SoundSettingsDialog(vm.audio) { soundDialog = false }
    BusyOverlay(vm)
}

@Composable
private fun CampaignCard(c: CampaignSummary, onOpen: () -> Unit, onExport: () -> Unit, onDelete: () -> Unit) {
    val fmt = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")) }
    InfoCard(Modifier.padding(horizontal = 16.dp, vertical = 4.dp).testTag("campanha_${c.name}")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(c.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                if (c.adventure.isNotBlank()) Text(c.adventure, fontSize = 12.sp, color = Lamp)
                Text(if (c.ended) "Concluída" else "Ato ${c.act} · ${c.sceneTitle}", fontSize = 13.sp)
                Text(c.characters.joinToString(), fontSize = 12.sp, color = Mist)
                Text("Salvo em ${fmt.format(Date(c.updatedAt))} · ${if (c.dm == DmMode.IA) "prefere Mestre IA" else "Mestre guiado"}", fontSize = 11.sp, color = Mist)
            }
        }
        Row {
            TextButton(onClick = onOpen) { Text(if (c.ended) "Ver epílogo" else "Jogar") }
            TextButton(onClick = onExport, Modifier.testTag("exportar_${c.name}")) { Text("Exportar") }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDelete) { Text("Excluir", color = Coral) }
        }
    }
}

@Composable
fun BusyOverlay(vm: GameViewModel) {
    val b = vm.busy
    if (!b.isNullOrEmpty() && vm.screen != Screen.Game) {
        AlertDialog(onDismissRequest = {}, confirmButton = {}, title = { Text(b) }, text = {
            Column {
                val w = vm.modelWork
                if (w != null) { Text(w.first); LinearProgressIndicator(progress = { w.second }, Modifier.fillMaxWidth()) }
                else LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        })
    }
}
