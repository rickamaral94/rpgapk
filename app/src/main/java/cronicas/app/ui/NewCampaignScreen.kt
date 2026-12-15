package cronicas.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cronicas.app.AiStatus
import cronicas.app.GameViewModel
import cronicas.app.Screen
import cronicas.engine.CharacterDraft
import cronicas.engine.DmMode
import cronicas.engine.Rules

@Composable
fun NewCampaignScreen(vm: GameViewModel) {
    val drafts = remember { mutableStateListOf<CharacterDraft>() }
    var name by remember(vm.content.id) { mutableStateOf(vm.content.title) }
    val aiOk = vm.ai is AiStatus.Ready || vm.ai == AiStatus.Installed
    var dm by remember { mutableStateOf(if (aiOk) DmMode.IA else DmMode.GUIADO) }
    var editing by remember { mutableStateOf<Pair<Int, Boolean>?>(null) } // índice (-1 = novo), guiado?

    editing?.let { (idx, guided) ->
        val base = if (idx >= 0) drafts[idx] else CharacterDraft.blank(vm.content)
        CharacterEditor(base, guided, vm.content, solo = drafts.size + (if (idx < 0) 1 else 0) == 1,
            onDone = { d -> if (idx >= 0) drafts[idx] = d else drafts.add(d); editing = null },
            onCancel = { editing = null })
        return
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("nova_campanha_tela")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { vm.screen = Screen.Home }) { Text("‹ Voltar") }
            Text("Nova campanha", style = MaterialTheme.typography.headlineSmall)
        }
        SectionTitle("Aventura")
        vm.adventures.forEach { adv ->
            val sel = adv.id == vm.content.id
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable {
                if (!sel) { vm.selectAdventure(adv.id); drafts.clear() }
            }.testTag("aventura_${adv.id}"), colors = CardDefaults.cardColors(containerColor = if (sel) Sea else MaterialTheme.colorScheme.surface)) {
                Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Capa inteira em 16:9: o recorte quadrado cortava o farol, o castelo e o asilo.
                    AssetImage(adv.coverImage, Modifier.width(112.dp).height(63.dp).clip(RoundedCornerShape(8.dp)), description = adv.title)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(sel, null); Text(adv.title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = if (sel) Lamp else Foam) }
                        Text(adv.tagline, fontSize = 12.sp, color = Mist)
                        if (sel) Text(adv.synopsis, fontSize = 13.sp)
                        if (sel && adv.mood == "terror") Text(
                            "Aviso: terror psicológico. Há internação psiquiátrica à força, afogamento, criança em perigo e perda de sanidade. " +
                                "Os personagens têm Lucidez, além de PV. Melhor com fones e luz apagada, e com quem topou o tema.",
                            fontSize = 12.sp, color = Coral, modifier = Modifier.padding(top = 4.dp).testTag("aviso_terror"))
                    }
                }
            }
        }
        Text("Aventura em 3 atos · 1 a 4 jogadores no mesmo aparelho. Cada aventura tem suas próprias classes e origens; trocar de aventura limpa os personagens criados.", fontSize = 12.sp, color = Mist)
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth().padding(top = 8.dp).testTag("nome_campanha"), label = { Text("Nome do save") }, singleLine = true)

        SectionTitle("Mestre de jogo")
        Row(Modifier.fillMaxWidth().clickable(enabled = aiOk) { dm = DmMode.IA }.testTag("mestre_ia"), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(dm == DmMode.IA, { dm = DmMode.IA }, enabled = aiOk)
            Column {
                Text("Mestre IA local", fontWeight = FontWeight.SemiBold)
                Text(if (aiOk) "Narra com palavras próprias e entende ações livres. Roda no aparelho, sem internet." else "Indisponível: ${vm.ai.text}. Instale o modelo em \"Gerenciar\" na tela inicial.", fontSize = 12.sp, color = Mist)
            }
        }
        Row(Modifier.fillMaxWidth().clickable { dm = DmMode.GUIADO }.testTag("mestre_guiado"), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(dm == DmMode.GUIADO, { dm = DmMode.GUIADO })
            Column {
                Text("Mestre guiado", fontWeight = FontWeight.SemiBold)
                Text("Cenas e respostas escritas à mão. Funciona em qualquer aparelho. Dá para trocar depois.", fontSize = 12.sp, color = Mist)
            }
        }

        SectionTitle("Personagens (${drafts.size}/4)")
        drafts.forEachIndexed { i, d ->
            InfoCard(Modifier.padding(vertical = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Portrait(d.portrait, 48.dp)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(d.name, fontWeight = FontWeight.Bold)
                        Text("${Rules.clazz(d.clazz).nome} · ${Rules.origin(d.origin).nome}", fontSize = 12.sp)
                        Text("Jogador(a): ${d.playerName}", fontSize = 12.sp, color = Mist)
                    }
                    TextButton(onClick = { editing = i to false }) { Text("Editar") }
                    TextButton(onClick = { drafts.removeAt(i) }) { Text("Remover", color = Coral) }
                }
            }
        }
        if (drafts.size < 4) {
            Button(onClick = { editing = -1 to true }, Modifier.fillMaxWidth().testTag("criar_guiado")) { Text("Criar personagem (guiado, passo a passo)") }
            OutlinedButton(onClick = { editing = -1 to false }, Modifier.fillMaxWidth().testTag("criar_livre")) { Text("Criar personagem (edição livre)") }
            var player by remember { mutableStateOf("") }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(player, { player = it }, Modifier.weight(1f).testTag("jogador_pronto"), label = { Text("Jogador(a)") }, singleLine = true)
                TextButton(onClick = {
                    drafts.add(CharacterDraft.pregen(drafts.size, player.ifBlank { "Jogador ${drafts.size + 1}" }, vm.content)); player = ""
                }, Modifier.testTag("usar_pronto")) { Text("Usar personagem pronto") }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(if (drafts.size == 1) "Jogo solo: o personagem recebe mais Pontos de Vida para equilibrar." else
            "Com mais de um jogador, o app pede para passar o aparelho quando a vez mudar.", fontSize = 12.sp, color = Mist)
        Button(onClick = { vm.createCampaign(name, drafts.toList(), dm) }, enabled = drafts.isNotEmpty() && vm.busy == null,
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(top = 8.dp).testTag("comecar")) {
            Text("Começar a aventura")
        }
    }
    BusyOverlay(vm)
}
