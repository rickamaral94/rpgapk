package cronicas.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cronicas.app.AiStatus
import cronicas.app.GameViewModel
import cronicas.engine.*

@Composable
fun GameScreen(vm: GameViewModel) {
    val v = vm.view
    if (v == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var settings by remember { mutableStateOf(false) }
    var switchPlayer by remember { mutableStateOf(false) }
    // Palavras de época: sublinhadas no texto; o toque abre o significado.
    var gloss by remember { mutableStateOf<GlossaryTerm?>(null) }
    val glossUi = remember(vm.content.id) { GlossaryUi(vm.content.glossary) { gloss = it } }

    CompositionLocalProvider(LocalGlossary provides glossUi) {
    Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().testTag("tela_jogo")) {
        // Barra superior: campanha + mestre ativo (sempre visível, para nunca confundir IA com roteiro)
        Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { vm.closeCampaign() }) { Text("‹") }
            Column(Modifier.weight(1f)) {
                Text(v.name, fontWeight = FontWeight.Bold, maxLines = 1)
                ModeTag(vm)
                if (!v.prologuePending) Text(v.clockLabel, color = Lamp, fontSize = 12.sp, modifier = Modifier.testTag("hora_mundo"))
                vm.engine.pressureLabel(v)?.let { Text(it, color = Coral, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("relogio_pressao")) }
            }
            TextButton(onClick = { settings = true }, Modifier.testTag("ajustes")) { Text("Ajustes") }
        }
        vm.modeNotice?.let { Text(it, Modifier.fillMaxWidth().background(Coral.copy(alpha = 0.25f)).padding(8.dp), fontSize = 12.sp) }
        // Quem decide agora
        val active = v.activeCharacter
        Row(Modifier.fillMaxWidth().background(Sea).padding(8.dp).testTag("jogador_ativo"), verticalAlignment = Alignment.CenterVertically) {
            Portrait(active.portrait, 40.dp, highlight = true)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("Vez de ${active.playerName}", fontWeight = FontWeight.Bold, color = Lamp)
                Text("${active.name} · PV ${active.hp}/${active.maxHp} · Nível ${active.level}", fontSize = 12.sp)
                if (active.maxLucidez > 0) {
                    Text(lucidityLabel(active), fontSize = 11.sp, color = Mist)
                    LucidityBar(active, Modifier.fillMaxWidth(0.6f))
                }
            }
            if (v.characters.size > 1 && v.phase != Phase.COMBATE && v.phase != Phase.FIM)
                TextButton(onClick = { switchPlayer = true }, Modifier.testTag("trocar_jogador")) { Text("Trocar") }
        }
        TabRow(tab, containerColor = MaterialTheme.colorScheme.surface) {
            listOf("Cena", "Fichas", "Diário", "Mapa").forEachIndexed { i, t ->
                Tab(tab == i, { tab = i }, text = { Text(if (i == 2) "Grimório" else t, fontSize = 13.sp) }, modifier = Modifier.testTag("aba_$t"))
            }
        }
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> SceneTab(vm, v)
                1 -> SheetsTab(vm, v)
                2 -> JournalTab(vm, v)
                3 -> MapTab(vm, v)
            }
        }
    }
    if (vm.content.lucidez) MadnessOverlay(v)
    }

    if (switchPlayer) AlertDialog(onDismissRequest = { switchPlayer = false }, title = { Text("Quem age agora?") }, text = {
        Column {
            v.characters.forEachIndexed { i, c ->
                Row(Modifier.fillMaxWidth().clickable { vm.setActive(i); switchPlayer = false }.padding(6.dp).testTag("escolher_${c.playerName}"), verticalAlignment = Alignment.CenterVertically) {
                    Portrait(c.portrait, 36.dp, highlight = i == v.activeIndex)
                    Spacer(Modifier.width(8.dp))
                    Column { Text(c.playerName, fontWeight = FontWeight.Bold); Text("${c.name}${if (c.isDown) " (fora de ação)" else ""}", fontSize = 12.sp) }
                }
            }
        }
    }, confirmButton = { TextButton(onClick = { switchPlayer = false }) { Text("Fechar") } })

    if (settings) SettingsDialog(vm, v) { settings = false }

    vm.levelUps.firstOrNull()?.let { r ->
        AlertDialog(onDismissRequest = {}, title = { Text("${r.characterName} chegou ao nível ${r.newLevel}!") }, text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("+${r.hpGain} Pontos de Vida máximos.", color = Lamp)
                r.benefits.forEach { Text("• $it", Modifier.padding(top = 4.dp)) }
                Text("Veja a aba Fichas para os detalhes${if (v.characters.any { it.pendingAttrPoints > 0 }) " e para distribuir pontos de atributo" else ""}.", fontSize = 12.sp, color = Mist, modifier = Modifier.padding(top = 8.dp))
            }
        }, confirmButton = { TextButton(onClick = { vm.levelUps.removeAt(0) }, Modifier.testTag("ok_nivel")) { Text("Ótimo!") } })
    }

    vm.passTo?.let { c ->
        Box(Modifier.fillMaxSize().background(SeaDark).clickable(enabled = false) {}.testTag("passar_aparelho"), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text("Passe o aparelho para", fontSize = 18.sp, color = Mist)
                Text(c.playerName, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Lamp)
                Spacer(Modifier.height(16.dp))
                Portrait(c.portrait, 120.dp, highlight = true)
                Text(c.name, fontSize = 20.sp, modifier = Modifier.padding(top = 8.dp))
                Text("${Rules.clazz(c.clazz).nome} · PV ${c.hp}/${c.maxHp}", color = Mist)
                Spacer(Modifier.height(24.dp))
                Button(onClick = { vm.passTo = null }, Modifier.testTag("continuar_vez")) { Text("Sou ${c.playerName} — continuar") }
            }
        }
    }
    }
    gloss?.let { g -> GlossaryDialog(g) { gloss = null } }
}

/**
 * O que a mente do grupo está passando, desenhado por cima da tela: a borda escurece conforme a Lucidez de quem
 * está pior cai, ganha um verde de fundo do mar no delírio, e cada perda dá um clarão curto. Só imagem: não cobre
 * os toques, não muda o texto e nunca é a única forma de saber o estado (a ficha e a barra dizem o número).
 * Sem animação infinita: a tela fica parada quando nada acontece (e os testes de interface conseguem esperar).
 */
@Composable
private fun MadnessOverlay(v: CampaignState) {
    val worst = v.characters.filter { it.maxLucidez > 0 }.minByOrNull { it.lucidez.toFloat() / it.maxLucidez } ?: return
    val f = (worst.lucidez.toFloat() / worst.maxLucidez).coerceIn(0f, 1f)
    val delirium = worst.lucidez <= Lucidity.DELIRIUM_AT
    val edge = ((1f - f) * 0.75f).coerceIn(0f, 0.75f)
    val total = v.characters.sumOf { it.lucidez * 100 + it.scars * -1000 }
    var lastTotal by remember { mutableIntStateOf(total) }
    val flash = remember { Animatable(0f) }
    LaunchedEffect(total) {
        if (total < lastTotal) { flash.snapTo(0.45f); flash.animateTo(0f, tween(1400)) }
        lastTotal = total
    }
    val tint = if (delirium) Color(0xFF0B3A2A) else Color(0xFF000000)
    Box(Modifier.fillMaxSize().drawBehind {
        if (edge > 0.02f) drawRect(Brush.radialGradient(
            0.55f to Color.Transparent, 1f to tint.copy(alpha = edge),
            center = center, radius = size.maxDimension * 0.75f))
        if (delirium) drawRect(Color(0xFF1A5A40).copy(alpha = 0.07f))
        if (flash.value > 0.01f) drawRect(Color(0xFF3A0808).copy(alpha = flash.value))
    })
}

@Composable
fun ModeTag(vm: GameViewModel) {
    if (vm.activeMode == DmMode.IA) Tag("MESTRE IA LOCAL", Kelp, Modifier.testTag("modo_ia"))
    else Tag("MESTRE GUIADO · roteiro pronto", Mist, Modifier.testTag("modo_guiado"))
}

@Composable
private fun SettingsDialog(vm: GameViewModel, v: CampaignState, onClose: () -> Unit) {
    var voice by remember { mutableStateOf(false) }
    var sound by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest = onClose, title = { Text("Ajustes da mesa") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Text("Mestre", fontWeight = FontWeight.Bold)
            val aiOk = vm.ai is AiStatus.Ready || vm.ai == AiStatus.Installed
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(v.dmPreference == DmMode.IA, { vm.setDmPreference(DmMode.IA) }, enabled = aiOk)
                Text("Mestre IA local" + if (!aiOk) " (${vm.ai.text})" else "", fontSize = 14.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(v.dmPreference == DmMode.GUIADO, { vm.setDmPreference(DmMode.GUIADO) })
                Text("Mestre guiado (roteiro pronto)", fontSize = 14.sp)
            }
            Text("Em uso agora: ${if (vm.activeMode == DmMode.IA) "Mestre IA local" else "Mestre guiado"}", fontSize = 12.sp, color = Mist)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(v.passDeviceScreen, { vm.setPassDevice(it) }); Spacer(Modifier.width(8.dp)); Text("Tela \"passe o aparelho\" ao trocar de jogador", fontSize = 14.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(v.autoRotate, { vm.setAutoRotate(it) }); Spacer(Modifier.width(8.dp)); Text("Passar a vez automaticamente após cada teste", fontSize = 14.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(vm.narrator.enabled, { vm.narrator.setOn(it) }); Spacer(Modifier.width(8.dp)); Text("Ler a narração em voz alta", fontSize = 14.sp)
            }
            Text(vm.narrator.statusText, fontSize = 12.sp, color = Mist)
            TextButton(onClick = { voice = true }, Modifier.testTag("abrir_voz")) { Text("Ajustar voz, velocidade e tom…") }
            TextButton(onClick = { sound = true }, Modifier.testTag("abrir_som")) { Text("Música, efeitos e dado animado…") }
        }
    }, confirmButton = { TextButton(onClick = onClose, Modifier.testTag("fechar_ajustes")) { Text("Fechar") } })
    if (voice) VoiceSettingsDialog(vm.narrator) { voice = false }
    if (sound) SoundSettingsDialog(vm.audio) { sound = false }
}

@Composable
internal fun Illustration(image: String, description: String, caption: String? = null, weather: Weather? = null, tint: Color = Color.Transparent) {
    var enlarged by remember(image) { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).testTag("arte_$image")
        .clickable(onClickLabel = "Ampliar ilustração") { enlarged = true }) {
        AssetImage(image, Modifier.fillMaxSize(), description = description)
        Box(Modifier.matchParentSize().background(tint))
        Atmosphere(weather, !enlarged, Modifier.matchParentSize())
        if (caption != null) Text(caption, Modifier.align(Alignment.BottomStart).fillMaxWidth()
            .background(SeaDark.copy(alpha = 0.72f)).padding(8.dp), fontWeight = FontWeight.Bold)
    }
    if (enlarged) androidx.compose.ui.window.Dialog(
        onDismissRequest = { enlarged = false },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black).clickable(onClickLabel = "Fechar imagem") { enlarged = false }) {
            AssetImage(image, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Fit, description = description)
            TextButton(onClick = { enlarged = false }, modifier = Modifier.align(Alignment.TopEnd)
                .padding(12.dp).background(Color.Black.copy(alpha = .78f)).testTag("fechar_arte")) { Text("Fechar") }
        }
    }
}

@Composable
private fun StoryPanel(vm: GameViewModel, v: CampaignState, sc: Scene, image: String) {
    val title = when {
        v.prologuePending -> "${vm.content.title}\nPrefácio"
        sc.ending -> sc.title
        else -> "${vm.content.actTitles[sc.act] ?: "Ato ${sc.act}"}\n${sc.title}"
    }
    val tint = if (v.prologuePending || sc.ending) Color.Transparent else when (v.period) {
        DayPart.LATE -> Color(0x33141B4E)
        DayPart.DAWN -> Color(0x20FFB799)
        DayPart.MORNING -> Color(0x0BFFF7D4)
        DayPart.AFTERNOON -> Color(0x10FFCD70)
        DayPart.DUSK -> Color(0x29FF7733)
        DayPart.NIGHT -> Color(0x28142E59)
    }
    Illustration(image, sc.title, title, if (vm.audio.animatedScenes && !v.prologuePending) sceneWeather(sc.location, image) else null, tint)
}

// ======================================================================================= Cena
@Composable
private fun SceneTab(vm: GameViewModel, v: CampaignState) {
    if (v.phase == Phase.COMBATE && v.combat != null) {
        val battleList = rememberLazyListState()
        LaunchedEffect(v.logSeq) { battleList.scrollToItem(0) }
        LazyColumn(Modifier.fillMaxSize().testTag("lista_cena"), state = battleList,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
            item { Column { CombatPanel(vm, v) } }
        }
        return
    }
    val sc = vm.content.scene(v.sceneId)
    val entries = remember(v.id, v.logSeq) { v.log.takeLast(60) }
    val image = vm.content.storyImage(v)
    val eventArt = remember(v.id, v.logSeq) {
        entries.mapNotNull { entry -> vm.content.eventImage(v, entry)?.let { entry.id to it } }.toMap()
    }
    val currentNarrations = entries.takeLastWhile { it.sceneId == sc.id }
        .filter { it.kind == LogKind.NARRACAO && it.speaker != PROLOGUE_SPEAKER }
    val artAt = (currentNarrations.lastOrNull { eventArt[it.id] == image } ?: currentNarrations.lastOrNull())?.id
    val listState = rememberLazyListState()
    val lastRollId = remember(v.logSeq) { v.log.lastOrNull { it.kind == LogKind.ROLAGEM }?.id }
    // Rola até o primeiro texto novo (para ler a narração desde o começo); ao abrir, até a última narração.
    var lastSeen by remember { mutableLongStateOf(-1L) }
    LaunchedEffect(v.logSeq) {
        val idx = if (lastSeen < 0) entries.indexOfLast { it.kind == LogKind.NARRACAO } else entries.indexOfFirst { it.id > lastSeen }
        lastSeen = v.logSeq
        if (idx >= 0) listState.animateScrollToItem(1 + idx)
    }
    LaunchedEffect(vm.streaming.isNotBlank(), vm.streaming.length / 120) {
        if (vm.streaming.isNotBlank()) listState.animateScrollToItem(1 + entries.size)
    }
    LazyColumn(Modifier.fillMaxSize().testTag("lista_cena"), state = listState, contentPadding = PaddingValues(bottom = 16.dp)) {
        // Preserva o índice do histórico. A arte do capítulo acompanha a narração visível.
        item {
            if (artAt == null) StoryPanel(vm, v, sc, image)
        }
        items(entries, key = { it.id }) { e ->
            if (e.id == artAt) {
                StoryPanel(vm, v, sc, image)
            } else eventArt[e.id]?.let { painting ->
                val title = if (e.kind == LogKind.NARRACAO) vm.content.scene(e.sceneId).title else e.text
                Illustration(painting, title)
            }
            LogItem(e, if (e.id == lastRollId) v.lastCheck else null, vm.engine.speakerPortrait(e))
        }
        item {
            val b = vm.busy
            if (!b.isNullOrEmpty()) {
                Column(Modifier.padding(12.dp)) {
                    if (vm.streaming.isNotBlank()) {
                        Row { Tag("IA · gerando no aparelho", Kelp) }
                        Text(vm.streaming, Modifier.padding(top = 4.dp), lineHeight = 22.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp); Spacer(Modifier.width(8.dp)); Text(b, color = Mist)
                    }
                }
            }
        }
        item { VoiceControls(vm) }
        item {
            Column(Modifier.padding(horizontal = 12.dp)) {
                if (vm.busy.isNullOrEmpty()) when {
                    v.phase == Phase.FIM || v.endingId != null -> EpilogueActions(vm, v)
                    v.phase == Phase.TESTE_PENDENTE -> RollPanel(vm, v)
                    v.prologuePending -> ProloguePanel(vm)
                    else -> ScenePanel(vm, v)
                }
            }
        }
    }
}

/** Fim do prefácio: o grupo decide quando a história começa. */
@Composable
private fun ProloguePanel(vm: GameViewModel) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Quando todos tiverem lido (ou ouvido), comecem.", color = Mist, fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Button(onClick = { vm.beginJourney() }, Modifier.fillMaxWidth().testTag("comecar_jornada")) { Text("Começar a jornada") }
    }
}

/** O prefácio aparece como um cartão: títulos de cada parte em destaque, texto do roteiro embaixo. */
@Composable
private fun PrologueCard(e: LogEntry, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(10.dp)).background(Sea.copy(alpha = 0.12f)).padding(12.dp).testTag("prefacio")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Prefácio", fontWeight = FontWeight.Bold, color = Lamp, fontSize = 18.sp); Spacer(Modifier.width(8.dp)); SourceTag(e.source)
        }
        e.text.split("\n\n").forEach { p ->
            if (p.startsWith("## ")) Text(p.removePrefix("## "), Modifier.padding(top = 12.dp), fontWeight = FontWeight.Bold, color = Lamp, fontSize = 15.sp)
            else GlossText(p, Modifier.padding(top = 4.dp), lineHeight = 22.sp, fontSize = 16.sp)
        }
    }
}

@Composable
private fun VoiceControls(vm: GameViewModel) {
    val n = vm.narrator
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (n.available) {
            TextButton(onClick = { n.repeat() }, Modifier.testTag("repetir_voz")) { Text("↻ Repetir") }
            TextButton(onClick = { n.skip() }, enabled = n.speaking, modifier = Modifier.testTag("pular_voz")) { Text("⏭ Pular") }
            Text(if (n.enabled) "voz ligada" else "voz desligada", fontSize = 11.sp, color = Mist)
        } else Text(n.statusText, fontSize = 11.sp, color = Mist, modifier = Modifier.padding(4.dp))
    }
}

@Composable
private fun LogItem(e: LogEntry, roll: CheckResult?, portrait: String? = null) {
    val pad = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
    when (e.kind) {
        LogKind.NARRACAO -> if (e.speaker == PROLOGUE_SPEAKER) PrologueCard(e, pad) else Column(pad) {
            Row { SourceTag(e.source) }
            GlossText(e.text, Modifier.padding(top = 2.dp), lineHeight = 22.sp, fontSize = 16.sp)
        }
        LogKind.NPC -> Column(pad.clip(RoundedCornerShape(12.dp)).background(SeaDark)) {
            val gesture = e.expression()?.gesture
            Row(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Sea, SeaDark))),
                verticalAlignment = Alignment.CenterVertically) {
                if (portrait != null) {
                    AssetImage(portrait, Modifier.size(112.dp).testTag("fala_retrato"), description = e.speaker)
                }
                Column(Modifier.weight(1f).padding(12.dp)) {
                    Text(e.speaker.orEmpty(), fontWeight = FontWeight.Bold, color = Lamp, fontSize = 18.sp)
                    if (gesture != null) Text(gesture, color = Mist, fontSize = 13.sp, fontStyle = FontStyle.Italic)
                    SourceTag(e.source)
                }
            }
            GlossText("“${e.text}”", Modifier.padding(14.dp), fontStyle = FontStyle.Italic, lineHeight = 23.sp)
        }
        // alucinação: só quem está abalado ou delirante percebe (texto do roteiro, nunca da IA)
        LogKind.VISAO -> Column(pad.clip(RoundedCornerShape(8.dp)).background(Kelp.copy(alpha = 0.16f)).padding(8.dp).testTag("visao")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Só ${e.speaker ?: "alguém"} percebe", fontWeight = FontWeight.Bold, color = Coral, fontSize = 13.sp)
                Spacer(Modifier.width(6.dp)); SourceTag(e.source)
            }
            GlossText(e.text, fontStyle = FontStyle.Italic, lineHeight = 21.sp, color = Foam.copy(alpha = 0.85f))
        }
        LogKind.JOGADOR -> Text("▶ ${e.text}", pad, color = Mist, fontWeight = FontWeight.SemiBold)
        LogKind.ROLAGEM -> if (roll != null) DiceCard(roll, pad) else Column(pad) {
            Row { Tag("Regras · dado", Lamp); if (e.manual) { Spacer(Modifier.width(4.dp)); Tag("dado físico", Coral) } }
            Text(e.text, fontSize = 14.sp)
        }
        LogKind.RECOMPENSA -> Text("★ ${e.text}", pad, color = Lamp, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        LogKind.SISTEMA -> Text(e.text, pad, color = Mist, fontStyle = FontStyle.Italic, fontSize = 13.sp)
        LogKind.COMBATE -> Column(pad) {
            e.commentary?.let { Text(it, fontStyle = FontStyle.Italic, color = Foam) }
            if (e.manual) { Tag("dado físico", Coral); Spacer(Modifier.width(4.dp)) }
            Text(e.text, fontSize = 13.sp, color = Color(0xFFCFD9E0))
        }
    }
}

@Composable
private fun SourceTag(s: Source) = when (s) {
    Source.IA -> Tag("IA", Kelp)
    Source.ROTEIRO -> Tag("Roteiro", Mist)
    Source.MOTOR -> Tag("Regras", Lamp)
    Source.JOGADOR -> Tag("Jogador", Foam)
}

/** Resultado de um teste: o dado, o bônus, o total, a CD (se revelável) e a explicação. */
@Composable
fun DiceCard(r: CheckResult, modifier: Modifier = Modifier) {
    Card(modifier.testTag("resultado_dado"), colors = CardDefaults.cardColors(containerColor = if (r.success) Kelp.copy(alpha = 0.3f) else Coral.copy(alpha = 0.3f))) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)).background(Foam), contentAlignment = Alignment.Center) {
                Text("${r.kept}", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = SeaDark)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Row {
                    Text(if (r.success) "SUCESSO" else "FALHA", fontWeight = FontWeight.Bold, color = if (r.success) Color(0xFF9BE3B4) else Color(0xFFFFB4A2))
                    if (r.manual) { Spacer(Modifier.width(6.dp)); Tag("dado físico", Coral) }
                }
                Text("${r.characterName} · ${r.label}", fontSize = 13.sp)
                Text("d20 ${if (r.rolls.size > 1) "${r.rolls.joinToString(" e ")} (${if (r.advantage) "vantagem: maior" else "desvantagem: menor"}) " else ""}${r.kept} ${Text.signed(r.bonus)} = ${r.total}" +
                    if (r.dcRevealed) "  vs  CD ${r.dc}" else "  (CD secreta)", fontWeight = FontWeight.SemiBold)
                if (r.bonusParts.isNotEmpty()) Text("Bônus: ${r.bonusParts.joinToString(", ")}", fontSize = 12.sp, color = Mist)
                Text(if (r.dcRevealed) (if (r.success) "O total alcançou a CD ${r.dc}." else "Faltaram ${r.dc - r.total} para a CD ${r.dc}.")
                    else (if (r.success) "O total foi suficiente." else "O total não foi suficiente."), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ScenePanel(vm: GameViewModel, v: CampaignState) {
    val views = remember(v.logSeq, v.activeIndex) { vm.engine.choiceViews(v) }
    val npcs = remember(v.logSeq) { vm.engine.npcsHere(v) }
    var talkTo by remember { mutableStateOf<Npc?>(null) }
    var free by rememberSaveable { mutableStateOf("") }

    LocalInfluence(vm, v)
    v.tideNotice()?.let { Text(it, color = Lamp, fontWeight = FontWeight.Bold) }
    v.errand()?.let { job ->
        if (v.canWait() || (v.errandDue != null && v.errandResult == null)) {
            InfoCard(Modifier.fillMaxWidth().testTag("tempo_local")) {
                Text(v.timeFlavor(), color = Mist, fontSize = 13.sp)
                if (v.errandResult == null) {
                    Text(job.name, fontWeight = FontWeight.Bold, color = Lamp)
                    if (v.errandDue == null) {
                        Text("${job.person} · ${job.shift}", fontSize = 13.sp)
                        if (v.onShift()) {
                            Text(job.request)
                            TextButton(onClick = { vm.timedTask() }, enabled = !v.activeCharacter.isDown,
                                modifier = Modifier.testTag("aceitar_prazo")) { Text("Aceitar entrega · 2 h · opcional") }
                        } else Text("Fora do horário de atendimento.", color = Mist)
                    } else {
                        Text("Destino · ${vm.content.scene(job.destination).title}")
                        Text(v.errandStatus().orEmpty(), fontSize = 13.sp, color = Lamp)
                        if (job.destination == v.sceneId)
                            Button(onClick = { vm.timedTask() }, enabled = !v.activeCharacter.isDown,
                                modifier = Modifier.testTag("entregar_prazo")) { Text("Concluir entrega · +2 ${vm.content.currency}") }
                    }
                }
                if (v.canWait()) TextButton(onClick = { vm.waitHalfHour() },
                    modifier = Modifier.testTag("esperar_meia_hora")) { Text("Esperar 30 minutos") }
            }
        }
    }
    v.watch()?.let { watch ->
        InfoCard(Modifier.fillMaxWidth().testTag("evento_horario")) {
            Text(watch.title, color = Lamp, fontWeight = FontWeight.Bold)
            Text(watch.story)
            TextButton(onClick = { vm.observeWatch(v.sceneId) }, enabled = !v.activeCharacter.isDown) {
                Text(watch.action + " · 10 min · vantagem sem acumular")
            }
        }
    }
    v.travelAlly()?.let { ally ->
        val npc = vm.content.npc(ally.npc)
        var confirm by remember { mutableStateOf(false) }
        InfoCard(Modifier.fillMaxWidth().testTag("companhia")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Portrait(npc.portrait, 52.dp)
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(npc.name, color = Lamp, fontWeight = FontWeight.Bold)
                    Text(ally.support, fontSize = 13.sp)
                }
            }
            if ((v.companionBond?.objections ?: 0) > 0)
                Text("Outra discordância pode encerrar a parceria.", color = Coral, fontSize = 13.sp)
            TextButton(onClick = { confirm = true }) { Text("Despedir-se") }
        }
        if (confirm) AlertDialog(onDismissRequest = { confirm = false },
            title = { Text("Despedir-se de ${npc.name}?") },
            text = { Text("A despedida vale até o fim desta aventura.") },
            confirmButton = { TextButton(onClick = { confirm = false; vm.dismissAlly() }) { Text("Confirmar despedida") } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
    }
    v.cacheHere()?.let { piece ->
        InfoCard(Modifier.fillMaxWidth().testTag("tesouro")) {
            Tag("Pista · ${vm.content.clue(piece.family.clue).nome}", Lamp)
            Text("Algo passou despercebido.", fontWeight = FontWeight.Bold)
            TextButton(onClick = { vm.acquireRelic(piece.id) }, modifier = Modifier.testTag("buscar_tesouro")) {
                Text(piece.family.search, textAlign = TextAlign.Start)
            }
        }
    }
    v.roadEvent()?.let { event ->
        InfoCard(Modifier.fillMaxWidth().padding(vertical = 6.dp).testTag("encontro_opcional")) {
            Tag("Encontro opcional", Lamp)
            Text(event.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(vertical = 6.dp))
            Text(event.intro, lineHeight = 21.sp)
            Text("${v.activeCharacter.name} · ${event.benefit(v, vm.engine.content.currency)}",
                color = Lamp, fontSize = 13.sp, modifier = Modifier.padding(vertical = 6.dp))
            Button(onClick = { vm.respondRoad(event.id, true) }, enabled = !v.activeCharacter.isDown,
                modifier = Modifier.fillMaxWidth().testTag("aceitar_encontro")) { Text(event.action) }
            TextButton(onClick = { vm.respondRoad(event.id, false) },
                modifier = Modifier.fillMaxWidth().testTag("recusar_encontro")) { Text("Deixar passar") }
            Text("Disponível até sair desta cena.", fontSize = 12.sp, color = Mist)
        }
    }
    SectionTitle("O que ${v.activeCharacter.name} faz?")
    views.forEach { cv ->
        val ch = cv.choice
        OutlinedCard(onClick = { vm.choose(ch.id) }, enabled = cv.available, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).testTag("opcao_${ch.id}")) {
            Column(Modifier.padding(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tag(ch.kind.nome, if (ch.kind == ChoiceKind.LUTAR) Coral else Mist)
                    Spacer(Modifier.width(6.dp))
                    Text(ch.label, fontWeight = FontWeight.SemiBold)
                }
                cv.checkText?.let { Text("🎲 $it", fontSize = 12.sp, color = Lamp) }
                if (ch.combat != null) Text("⚔ Leva a um combate", fontSize = 12.sp, color = Coral)
                if (ch.hint.isNotBlank()) Text(ch.hint, fontSize = 12.sp, color = Mist)
                cv.lockedReason?.let { Text("🔒 $it", fontSize = 12.sp, color = Coral) }
            }
        }
    }
    if (npcs.isNotEmpty()) {
        SectionTitle("Conversar")
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            npcs.forEach { n ->
                AssistChip(onClick = { talkTo = n }, label = { Text(n.name) }, leadingIcon = { Portrait(n.portrait, 24.dp) }, modifier = Modifier.padding(end = 6.dp).testTag("npc_${n.id}"))
            }
        }
    }
    SectionTitle("Ação livre")
    Text(if (vm.activeMode == DmMode.IA) "Descreva qualquer coisa. O Mestre IA decide se é uma das opções, uma conversa ou um teste — e o motor rola o dado."
         else "Descreva o que tenta fazer. O mestre guiado reconhece palavras-chave (ex.: \"examinar\", \"escutar\", \"convencer\").", fontSize = 12.sp, color = Mist)
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(free, { free = it }, Modifier.weight(1f).testTag("acao_livre"), placeholder = { Text("Ex.: examino as marcas na porta") }, maxLines = 3)
        TextButton(onClick = { vm.freeAction(free); free = "" }, enabled = free.isNotBlank(), modifier = Modifier.testTag("enviar_acao")) { Text("Fazer") }
    }
    TextButton(onClick = { vm.redescribe() }) { Text("Pedir ao mestre para descrever a cena de novo") }

    talkTo?.let { n -> TalkDialog(vm, v, n) { talkTo = null } }
}

@Composable
private fun TalkDialog(vm: GameViewModel, v: CampaignState, n: Npc, onClose: () -> Unit) {
    val topics = remember(v.logSeq) { vm.engine.availableTopics(v, n) }
    var text by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onClose, title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Portrait(n.portraitFor(n.reaction(v)), 72.dp); Spacer(Modifier.width(8.dp))
            Column { Text(n.name); Text(n.role, fontSize = 12.sp, color = Mist) }
        }
    }, text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Text(n.description, fontSize = 13.sp)
            v.bond(n.id)?.let { memory ->
                SectionTitle("O que lembra de ${v.activeCharacter.name}")
                Text(memory.summary(), fontSize = 13.sp, color = Mist)
            }
            v.allyProfile()?.takeIf { it.npc == n.id && v.companionBond == null }?.let { ally ->
                SectionTitle("Companhia de jornada")
                val reason = v.inviteBlocked(n.id)
                if (reason != null) Text(reason, fontSize = 13.sp, color = Mist)
                else {
                    Text(ally.support + " Uma vez por combate.", fontSize = 13.sp)
                    Button(onClick = { vm.inviteAlly(n.id); onClose() }, modifier = Modifier.testTag("convidar_aliado")) {
                        Text("Convidar para a jornada")
                    }
                }
            }
            SectionTitle("Perguntar sobre")
            topics.forEach { t ->
                val asked = "${n.id}/${t.id}" in v.askedTopics || v.rewardLedger.any { it.startsWith("topic:${n.id}/${t.id}/") }
                TextButton(onClick = { vm.talkTopic(n.id, t.id); onClose() }, Modifier.testTag("topico_${t.id}")) {
                    Text((if (asked) "✓ " else "• ") + t.question, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
                }
            }
            val stock = vm.engine.relicOffers(v, n.id)
            if (stock.isNotEmpty()) {
                SectionTitle("Relíquias à venda")
                Text("${v.activeCharacter.name} · ${v.activeCharacter.gold} ${vm.content.currency}", color = Lamp)
                stock.forEach { offer ->
                    val piece = offer.relic
                    Text(piece.name, fontWeight = FontWeight.Bold)
                    Text(piece.description, fontSize = 13.sp, color = Mist)
                    val enough = v.activeCharacter.gold >= offer.price
                    TextButton(onClick = { vm.acquireRelic(piece.id); onClose() }, enabled = enough,
                        modifier = Modifier.testTag("comprar_${piece.id}")) {
                        Text((if (enough) "Comprar" else "Saldo insuficiente") + " · ${offer.price} ${vm.content.currency}" +
                            if (offer.price < piece.basePrice) " (antes ${piece.basePrice})" else "")
                    }
                }
            }
            val offers = vm.engine.offers(v, n.id)
            if (offers.isNotEmpty()) {
                SectionTitle("Favores para ${v.activeCharacter.name}")
                offers.forEach { offer ->
                    if (offer.enabled) {
                        TextButton(onClick = { vm.askFavor(n.id, offer.favor); onClose() },
                            modifier = Modifier.testTag("favor_${offer.favor.name}")) {
                            Text(offer.label, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
                        }
                    } else {
                        Text(offer.label, color = Mist, fontSize = 13.sp, modifier = Modifier.padding(vertical = 5.dp))
                    }
                }
            }
            SectionTitle("Ou diga com suas palavras")
            val options = v.promiseOptions(n.id)
            if (options.isNotEmpty()) {
                Text("Escolha uma promessa e toque em Dizer. O resultado do grupo afeta a confiança em ${v.activeCharacter.name}.", fontSize = 12.sp, color = Mist)
                options.forEach { line ->
                    TextButton(onClick = { text = line }) { Text(line) }
                }
            }
            Text("Ou comece com “Prometo …”. O Grimório guarda as 5 últimas promessas livres por vínculo, com até 180 caracteres cada.", fontSize = 12.sp, color = Mist)
            OutlinedTextField(text, { text = it }, Modifier.fillMaxWidth().testTag("fala_livre"), maxLines = 3)
        }
    }, confirmButton = {
        TextButton(onClick = { vm.talkFree(n.id, text); onClose() }, enabled = text.isNotBlank()) { Text("Dizer") }
    }, dismissButton = { TextButton(onClick = onClose) { Text("Fechar") } })
}

// ======================================================================================= Testes
@Composable
private fun RollPanel(vm: GameViewModel, v: CampaignState) {
    val pc = v.pendingCheck ?: return
    var rollerId by remember(pc.id) { mutableStateOf(pc.characterId) }
    var physical by remember(pc.id) { mutableStateOf(false) }
    val roller = v.char(rollerId)
    val (adv, dis) = remember(pc.id, rollerId) { vm.engine.checkModifiers(v, pc, roller) }
    val count = remember(pc.id, rollerId) { vm.engine.pendingD20Count(v, rollerId) }
    val mod = Rules.mod(roller.attrs[pc.attr] ?: 10)
    val gear = roller.relicBonus(pc.skill)
    val prof = if (pc.skill != null && pc.skill in roller.skills) Calc.prof(roller) else 0

    InfoCard(Modifier.padding(top = 8.dp).testTag("painel_teste")) {
        Text("Teste: ${pc.skill?.nome ?: pc.attr.nome} (${pc.attr.sigla})", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Lamp)
        Text(pc.reason, fontSize = 13.sp)
        Text(if (pc.dcRevealed) "Dificuldade: CD ${pc.dc} (${Rules.Dificuldade.forDc(pc.dc).nome})" else "Dificuldade: secreta", fontWeight = FontWeight.SemiBold)
        Text("A CD foi fixada antes da rolagem e não muda depois.", fontSize = 11.sp, color = Mist)
        if (v.characters.size > 1) {
            Text("Quem rola:", Modifier.padding(top = 6.dp), fontSize = 13.sp)
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                v.characters.filter { !it.isDown }.forEach { c ->
                    FilterChip(rollerId == c.id, { rollerId = c.id }, label = { Text("${c.name} (${Text.signed(Calc.mod(c, pc.attr) + c.relicBonus(pc.skill) + if (pc.skill != null && pc.skill in c.skills) Calc.prof(c) else 0)})") }, modifier = Modifier.padding(end = 4.dp))
                }
            }
        }
        Text("Bônus de ${roller.name}: ${pc.attr.sigla} ${Text.signed(mod)}" + (if (prof > 0) " + proficiência ${Text.signed(prof)}" else " (sem treino nesta perícia)") + (if (gear > 0) " + relíquias +$gear" else "") + " = ${Text.signed(mod + prof + gear)}", fontSize = 13.sp)
        if (adv.isNotEmpty()) Text("Vantagem (rola 2d20, fica o maior): ${adv.joinToString()}", fontSize = 13.sp, color = Kelp)
        if (dis.isNotEmpty()) Text("Desvantagem (rola 2d20, fica o menor): ${dis.joinToString()}", fontSize = 13.sp, color = Coral)
        Spacer(Modifier.height(8.dp))
        if (!physical) {
            // o app rola o d20 na tela (com som e vibração); o dado físico só aparece se foi ligado nos ajustes
            TapToRollDice(count, campaign = v.contentId, enabled = vm.busy == null, onRoll = { vm.roll(null, rollerId) })
            Button(onClick = { vm.roll(null, rollerId) }, Modifier.fillMaxWidth().padding(top = 6.dp).testTag("rolar_app")) {
                Text(if (count > 1) "Rolar 2d20" else "Rolar o d20")
            }
            if (vm.audio.physicalDice) {
                TextButton(onClick = { physical = true }, Modifier.fillMaxWidth().testTag("usar_dado_fisico")) { Text("Vou rolar um dado físico") }
            }
        } else PhysicalDiceInput(count, onCancel = { physical = false }) { vm.roll(it, rollerId) }
    }
}

@Composable
fun PhysicalDiceInput(count: Int, onCancel: () -> Unit, onConfirm: (List<Int>) -> Unit) {
    val values = remember(count) { mutableStateListOf(*Array(count) { "" }) }
    Text(if (count > 1) "Role dois d20 e digite os dois valores:" else "Role seu d20 e digite o valor:", fontSize = 13.sp)
    Row(verticalAlignment = Alignment.CenterVertically) {
        for (i in 0 until count) {
            OutlinedTextField(values[i], { s -> values[i] = s.filter { it.isDigit() }.take(2) }, Modifier.width(90.dp).padding(end = 6.dp).testTag("dado_fisico_$i"),
                label = { Text("d20 #${i + 1}") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }
    }
    val parsed = values.map { it.toIntOrNull() }
    val ok = parsed.all { it != null && it in 1..20 }
    if (!ok && values.any { it.isNotEmpty() }) Text("Valores de 1 a 20.", color = Coral, fontSize = 12.sp)
    Text("O valor fica registrado no diário como entrada manual (dado físico).", fontSize = 11.sp, color = Mist)
    Row {
        TextButton(onClick = onCancel) { Text("Voltar") }
        Button(onClick = { onConfirm(parsed.map { it!! }) }, enabled = ok, modifier = Modifier.testTag("confirmar_dado")) { Text("Confirmar valor") }
    }
}

// ======================================================================================= Final
@Composable
private fun EpilogueActions(vm: GameViewModel, v: CampaignState) {
    val end = v.endingId?.let { vm.content.ending(it) }
    InfoCard(Modifier.padding(top = 8.dp).testTag("epilogo")) {
        Text("Fim: ${end?.title ?: ""}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Lamp)
        Text("A campanha terminou. O epílogo acima reflete suas alianças, pistas e escolhas.", fontSize = 13.sp)
        Text("Decisões tomadas: ${v.decisions} · Pistas: ${v.clues.size}/${vm.content.clues.size}", fontSize = 12.sp, color = Mist)
        val sequel = vm.sequelOf(v.contentId)
        if (sequel != null && v.endingId != null) {
            Text("A história continua em \"${sequel.title}\". Os mesmos heróis seguem, com nível, equipamento e alianças, e o final de vocês muda o começo.",
                fontSize = 13.sp, color = Foam, modifier = Modifier.padding(top = 8.dp))
            Button(onClick = { vm.continueStory(v.id) }, Modifier.fillMaxWidth().padding(top = 6.dp).testTag("continuar_historia")) {
                Text(if (v.sequelId != null) "Abrir o capítulo ${sequel.chapter}" else "Continuar a história: capítulo ${sequel.chapter}")
            }
            OutlinedButton(onClick = { vm.closeCampaign() }, Modifier.fillMaxWidth().padding(top = 4.dp)) { Text("Voltar ao menu") }
        } else Button(onClick = { vm.closeCampaign() }, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Voltar ao menu") }
    }
}
