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
import cronicas.engine.CampaignState
import cronicas.engine.CharacterDraft
import cronicas.engine.campaign.Campaigns
import cronicas.engine.DmMode
import cronicas.engine.Rules

@Composable
fun NewCampaignScreen(vm: GameViewModel) {
    val drafts = remember { mutableStateListOf<CharacterDraft>() }
    var name by remember(vm.content.id) { mutableStateOf(vm.content.title) }
    val aiOk = vm.ai is AiStatus.Ready || vm.ai == AiStatus.Installed
    var dm by remember { mutableStateOf(if (aiOk) DmMode.IA else DmMode.GUIADO) }
    var editing by remember { mutableStateOf<Pair<Int, Boolean>?>(null) } // índice (-1 = novo), guiado?
    // continuação: heróis da história anterior que ficam para trás, e o final escolhido num começo do zero
    val prev = vm.continuing
    val dropped = remember(prev?.id) { mutableStateListOf<String>() }
    var priorEnding by remember(vm.content.id) { mutableStateOf(vm.content.priorEndings.firstOrNull()?.id) }
    val veterans = prev?.characters?.count { it.id !in dropped } ?: 0
    val party = veterans + drafts.size

    // A campanha continua na mesma posição enquanto a ficha ocupa a tela.
    val campaignScroll = rememberScrollState()
    editing?.let { (idx, guided) ->
        val base = if (idx >= 0) drafts[idx] else CharacterDraft.blank(vm.content)
        CharacterEditor(base, guided, vm.content, solo = party + (if (idx < 0) 1 else 0) == 1,
            onDone = { d -> if (idx >= 0) drafts[idx] = d else drafts.add(d); editing = null },
            onCancel = { editing = null })
        return
    }

    Column(Modifier.fillMaxSize().verticalScroll(campaignScroll).padding(16.dp).testTag("nova_campanha_tela")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { vm.screen = Screen.Home }) { Text("‹ Voltar") }
            Text(if (prev != null) "Continuar a história" else "Nova campanha", style = MaterialTheme.typography.headlineSmall)
        }
        if (prev != null) ContinuationHeader(vm, prev, dropped)
        else SectionTitle("Aventura")
        if (prev == null) vm.adventures.forEach { adv ->
            val available = vm.unlocked(adv)
            val parent = adv.continues?.let { Campaigns.byId(it) }
            val sel = available && adv.id == vm.content.id
            Card(Modifier.fillMaxWidth().padding(start = if (parent == null) 0.dp else 16.dp, top = 4.dp, bottom = 4.dp).clickable(enabled = available) {
                if (!sel) { vm.selectAdventure(adv.id); drafts.clear() }
            }.testTag("aventura_${adv.id}"), colors = CardDefaults.cardColors(containerColor = if (sel) Sea else MaterialTheme.colorScheme.surface)) {
                Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Capa inteira em 16:9: o recorte quadrado cortava o farol, o castelo e o asilo.
                    AssetImage(adv.coverImage, Modifier.width(112.dp).height(63.dp).clip(RoundedCornerShape(8.dp)), description = adv.title)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(sel, null, enabled = available); Text(adv.title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = if (sel) Lamp else Foam) }
                        if (!available) {
                            Text("Bloqueado · Conclua ${parent?.title} para liberar este capítulo.",
                                fontSize = 13.sp, color = Lamp, modifier = Modifier.testTag("bloqueado_${adv.id}"))
                        } else {
                            if (parent == null && vm.sequelOf(adv.id) != null)
                                Text("Capítulo 1", fontSize = 12.sp, color = Lamp)
                            Text(adv.tagline, fontSize = 12.sp, color = Mist)
                        }
                        if (sel) Text(adv.synopsis, fontSize = 13.sp)
                        if (sel && adv.mood == "terror") Text(
                            "Aviso: terror psicológico. Há internação psiquiátrica à força, afogamento, criança em perigo e perda de sanidade. " +
                                "Os personagens têm Lucidez, além de PV. Melhor com fones e luz apagada, e com quem topou o tema.",
                            fontSize = 12.sp, color = Coral, modifier = Modifier.padding(top = 4.dp).testTag("aviso_terror"))
                    }
                }
            }
        }
        if (prev == null) Text("Aventura em 3 atos · 1 a 4 jogadores no mesmo aparelho. Cada aventura tem suas próprias classes e origens; trocar de aventura limpa os personagens criados.", fontSize = 12.sp, color = Mist)
        if (prev == null && vm.content.continues != null) PriorEndingPicker(vm, priorEnding) { priorEnding = it }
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

        if (prev != null) {
            SectionTitle("Novos personagens (${drafts.size}) · grupo ${party}/4")
            Text("Quem entra agora começa no nível do grupo, com o mesmo XP médio dos veteranos.", fontSize = 12.sp, color = Mist)
        } else SectionTitle("Personagens (${drafts.size}/4)")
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
        if (party < 4) {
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
        Text(if (party == 1) "Jogo solo: o personagem recebe mais Pontos de Vida para equilibrar." else
            "Com mais de um jogador, o app pede para passar o aparelho quando a vez mudar.", fontSize = 12.sp, color = Mist)
        if (prev != null) Button(onClick = { vm.continueCampaign(name, drafts.toList(), dm, dropped.toSet()) }, enabled = veterans > 0 && party in 1..4 && vm.busy == null,
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(top = 8.dp).testTag("comecar")) {
            Text("Começar o capítulo ${vm.content.chapter}")
        } else Button(onClick = { vm.createCampaign(name, drafts.toList(), dm, priorEnding) }, enabled = vm.unlocked(vm.content) && drafts.isNotEmpty() && vm.busy == null,
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(top = 8.dp).testTag("comecar")) {
            Text("Começar a aventura")
        }
    }
    BusyOverlay(vm)
}

/** Capítulo seguinte: capa, como terminou a história anterior e quem segue viagem. */
@Composable
private fun ContinuationHeader(vm: GameViewModel, prev: CampaignState, dropped: MutableList<String>) {
    val adv = vm.content
    val before = Campaigns.byId(prev.contentId)
    val endTitle = prev.endingId?.let { e -> runCatching { before?.ending(e)?.title }.getOrNull() }
    InfoCard(Modifier.padding(vertical = 4.dp).testTag("continuacao")) {
        AssetImage(adv.coverImage, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(8.dp)), description = adv.title)
        Text(adv.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Lamp, modifier = Modifier.padding(top = 6.dp))
        Text("Capítulo ${adv.chapter} · ${adv.tagline}", fontSize = 12.sp, color = Mist)
        Text(adv.synopsis, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
        if (endTitle != null) Text("O capítulo anterior terminou em \"$endTitle\". O que vocês fizeram lá muda o começo deste.", fontSize = 13.sp, color = Foam, modifier = Modifier.padding(top = 6.dp))
    }
    SectionTitle("Quem segue viagem")
    Text("Os heróis levam nível, XP, equipamento e as amizades e inimizades que fizeram. Itens de missão ficam no capítulo anterior.", fontSize = 12.sp, color = Mist)
    prev.characters.forEach { c ->
        val goes = c.id !in dropped
        Row(Modifier.fillMaxWidth().clickable { if (goes) dropped.add(c.id) else dropped.remove(c.id) }.testTag("veterano_${c.id}"), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(goes, { if (it) dropped.remove(c.id) else dropped.add(c.id) })
            Portrait(c.portrait, 44.dp)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(c.name, fontWeight = FontWeight.Bold)
                Text("${Rules.clazz(c.clazz).nome} · nível ${c.level} · ${c.xp} XP", fontSize = 12.sp)
                Text("Jogador(a): ${c.playerName}" + if (!goes) " · fica para trás" else "", fontSize = 12.sp, color = if (goes) Mist else Coral)
            }
        }
    }
    if (prev.characters.all { it.id in dropped }) Text("Pelo menos um herói precisa seguir viagem.", fontSize = 12.sp, color = Coral)
}

/** Começar o capítulo 2 sem o save do capítulo 1: o grupo escolhe como a história terminou. */
@Composable
private fun PriorEndingPicker(vm: GameViewModel, selected: String?, onSelect: (String) -> Unit) {
    val adv = vm.content
    val saves = vm.campaigns.filter { it.contentId == adv.continues && it.ended }
    if (saves.isNotEmpty()) {
        SectionTitle("Continuar com seus heróis")
        saves.forEach { save ->
            OutlinedButton(onClick = { vm.continueStory(save.id) }, enabled = vm.busy == null,
                modifier = Modifier.fillMaxWidth().testTag("continuar_save_${save.id}")) {
                Text("Continuar · ${save.name} (${save.characters.joinToString()})")
            }
        }
    }
    SectionTitle("Começar com outro grupo")
    Text("Escolha o final que vai servir de ponto de partida. Os novos personagens começam no nível ${Rules.levelForXp(adv.startingXp)}.",
        fontSize = 12.sp, color = Mist)
    adv.priorEndings.forEach { p ->
        val sel = p.id == selected
        Row(Modifier.fillMaxWidth().clickable { onSelect(p.id) }.padding(vertical = 2.dp).testTag("final_anterior_${p.id}"), verticalAlignment = Alignment.Top) {
            RadioButton(sel, { onSelect(p.id) })
            Column(Modifier.padding(top = 10.dp)) {
                Text(p.title, fontWeight = FontWeight.SemiBold, color = if (sel) Lamp else Foam)
                if (sel) Text(p.summary, fontSize = 12.sp)
            }
        }
    }
}
