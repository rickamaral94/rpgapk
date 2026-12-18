package cronicas.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import cronicas.app.GameViewModel
import cronicas.engine.*

// ======================================================================================= Fichas
@Composable
fun SheetsTab(vm: GameViewModel, v: CampaignState) {
    var sel by remember { mutableIntStateOf(v.activeIndex) }
    val idx = sel.coerceIn(0, v.characters.lastIndex)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp).testTag("aba_fichas")) {
        if (v.characters.size > 1) Row(Modifier.horizontalScroll(rememberScrollState())) {
            v.characters.forEachIndexed { i, c ->
                FilterChip(idx == i, { sel = i }, label = { Text(c.name + if (c.pendingAttrPoints > 0) " ★" else "") }, modifier = Modifier.padding(end = 4.dp).testTag("ficha_$i"))
            }
        }
        val c = v.characters[idx]
        RelicPanel(vm, v, c)
        CharacterSheet(c, v.characters.size == 1, onSpend = { a -> vm.spendPoint(c.id, a) }, maxLevel = vm.content.maxLevel, currency = vm.content.currency)
    }
}

// ======================================================================================= Diário
@Composable
fun JournalTab(vm: GameViewModel, v: CampaignState) {
    var sub by rememberSaveable(v.id) { mutableIntStateOf(0) }
    val content = vm.content
    Column(Modifier.fillMaxSize()) {
        ScrollableTabRow(sub, edgePadding = 8.dp, containerColor = MaterialTheme.colorScheme.background) {
            val pages = listOf("Resumo", "Pistas", "Missões", "Personagens", "Bestiário", "Glossário", "Histórico", "Crônicas do Mundo", "Influências e Facções")
            pages.forEachIndexed { i, t ->
                Tab(sub == i, { sub = i }, text = { Text(t) }, modifier = Modifier.testTag("diario_$t"))
            }
        }
        if (sub == 7) {
            WorldChronicle(content, v)
            return@Column
        }
        val scroll = key(sub) { rememberScrollState() }
        Column(Modifier.weight(1f).verticalScroll(scroll).padding(12.dp)) {
            when (sub) {
                8 -> FactionJournal(content, v)
                0 -> {
                    Illustration(content.storyImage(v), content.title, v.name)
                    OutlinedButton({ sub = 7 }, Modifier.fillMaxWidth().padding(top = 8.dp).testTag("abrir_cronicas")) {
                        Text("Crônicas do Mundo")
                    }
                    SectionTitle("Calendário da jornada")
                    Text(v.clockLabel, color = Lamp, fontWeight = FontWeight.Bold)
                    vm.engine.pressureLabel(v)?.let { Text(it, color = Lamp, fontWeight = FontWeight.Bold) }
                    v.tideNotice()?.let { Text(it, color = Lamp) }
                    Text("Conversar leva 5 min, investigar 10 min e viajar 15 min. Descansos duram 1 h ou 8 h, salvo saltos previstos no roteiro. O tempo para ao fechar o jogo.", fontSize = 13.sp, color = Mist)
                    SectionTitle("A história até aqui")
                    val ms = v.milestones.map { content.milestone(it).resumo }
                    if (ms.isEmpty()) Text("A aventura está só começando.", color = Mist)
                    ms.forEach { Text("• $it", Modifier.padding(vertical = 3.dp)) }
                    SectionTitle("Onde vocês estão")
                    val sc = content.scene(v.sceneId)
                    Text("Ato ${sc.act} — ${content.actTitles[sc.act] ?: ""}: ${sc.title}")
                    OutlinedButton({ sub = 8 }, Modifier.fillMaxWidth().testTag("abrir_influencias")) {
                        Text("Influências e Facções")
                    }
                    SectionTitle("Relações do roteiro")
                    content.factions.forEach { f ->
                        val r = v.relation(f.id)
                        LabeledRow(f.nome, when { r >= 2 -> "aliados ($r)"; r == 1 -> "simpáticos (+1)"; r == 0 -> "neutros"; r == -1 -> "desconfiados (−1)"; else -> "hostis ($r)" })
                    }
                    SectionTitle("Estatísticas")
                    LabeledRow("Decisões", "${v.decisions}")
                    LabeledRow("Pistas", "${v.clues.size} de ${content.clues.size}")
                    LabeledRow("Locais conhecidos", "${content.knownPlaces(v).size} de ${content.locations.size}")
                    TextButton(onClick = { sub = 4 }, modifier = Modifier.testTag("abrir_bestiario")) {
                        Text("Bestiário · ${vm.engine.facedEnemies(v).size} adversários")
                    }
                }
                1 -> {
                    SectionTitle("Pistas encontradas · ${v.clues.size} de ${content.clues.size}")
                    if (v.clues.isEmpty()) Text("Investigue, converse e observe para reunir pistas.", color = Mist)
                    CollectionPages(v.clues, "pista") { id ->
                        val clue = content.clue(id)
                        val origin = content.clueOrigin(v, id)
                        val art = content.clueImages[id] ?: origin?.image
                        if (art != null) Illustration(art, clue.nome)
                        PageTitle(clue.nome)
                        origin?.let { Text(it.title, color = Mist, fontSize = 13.sp) }
                        GlossText(clue.texto, lineHeight = 23.sp)
                    }
                }
                2 -> {
                    v.politics.mission?.let { id ->
                        Text("Missão de ${content.factionName(id)} · conclua em outra região pelo painel de influência.", color = Lamp)
                    }
                    v.errand()?.let { task ->
                        if (v.errandDue != null || v.canWait()) InfoCard(Modifier.padding(vertical = 4.dp)) {
                            Text("Opcional · ${task.name}", color = Lamp, fontWeight = FontWeight.Bold)
                            Text(v.errandStatus() ?: "${task.person} · ${task.shift}")
                            if (v.errandResult == null) Text(task.request, fontSize = 13.sp)
                        }
                    }
                    if (v.quests.isEmpty() && v.errandDue == null && !v.canWait() && v.politics.mission == null) Text("Nenhuma missão ainda.", color = Mist)
                    v.quests.forEach { (id, q) ->
                        val def = content.quest(id)
                        InfoCard(Modifier.padding(vertical = 4.dp)) {
                            Row { Text(def.nome, Modifier.weight(1f), fontWeight = FontWeight.Bold); Tag(q.status.nome, when (q.status) { QuestStatus.ATIVA -> Lamp; QuestStatus.CONCLUIDA -> Kelp; QuestStatus.FALHOU -> Coral }) }
                            def.etapas.take(q.stage + 1).forEachIndexed { i, e ->
                                Text((if (i < q.stage || q.status != QuestStatus.ATIVA) "✓ " else "→ ") + e, fontSize = 14.sp)
                            }
                        }
                    }
                }
                3 -> {
                    if (v.metNpcs.isEmpty()) Text("Vocês ainda não conheceram ninguém.", color = Mist)
                    v.metNpcs.map { content.npc(it) }.forEach { n ->
                        InfoCard(Modifier.padding(vertical = 4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Portrait(n.portrait, 52.dp); Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(n.name, fontWeight = FontWeight.Bold); Text(n.role, fontSize = 12.sp, color = Mist)
                                    n.faction?.let { Text("Relação com ${content.factionName(it)}: ${Text.signed(v.relation(it))}", fontSize = 12.sp) }
                                }
                            }
                            GlossText(n.description, fontSize = 13.sp)
                            v.allyProfile()?.takeIf { it.npc == n.id }?.let { ally ->
                                Text(when {
                                    v.companionLeft -> "Parceria encerrada"
                                    v.travelAlly() != null -> "Acompanha o grupo"
                                    else -> "Pode acompanhar o grupo · converse para convidar"
                                }, fontWeight = FontWeight.Bold, color = Lamp)
                                Text(ally.support, fontSize = 13.sp, color = Mist)
                            }
                            v.characters.forEach { hero ->
                                v.bond(n.id, hero.id)?.let { memory ->
                                    Text("Vínculo com ${hero.name}", fontWeight = FontWeight.Bold)
                                    Text(memory.summary(), fontSize = 13.sp, color = Mist)
                                }
                            }
                        }
                    }
                }
                4 -> {
                    val foes = vm.engine.facedEnemies(v)
                    SectionTitle("Bestiário · ${foes.size} de ${content.enemies.size}")
                    if (foes.isEmpty()) Text("O primeiro adversário que vocês enfrentarem aparecerá aqui.", color = Mist)
                    CollectionPages(foes, "adversario") { foe ->
                        Row(Modifier.testTag("adversario_${foe.id}"), verticalAlignment = Alignment.CenterVertically) {
                            AssetImage(foe.journalImage, Modifier.size(108.dp), description = foe.name)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                PageTitle(foe.name)
                                Text("PV ${foe.hp}  ·  Defesa ${foe.defense}", fontSize = 14.sp)
                                Text(if (foe.ranged) "Ataque à distância" else "Corpo a corpo", color = Mist, fontSize = 13.sp)
                            }
                        }
                        GlossText(foe.description, lineHeight = 23.sp)
                        foe.special?.let {
                            PageTitle(it.nome)
                            GlossText(it.description)
                        }
                    }
                }
                5 -> {
                    val seen = remember(v.logSeq) { Glossary.seen(v, content.glossary) }
                    Text("Palavras de época ou pouco usadas hoje que já apareceram na história. Durante o jogo, elas ficam sublinhadas: toque para ver o significado.", fontSize = 13.sp, color = Mist)
                    if (seen.isEmpty()) Text("Nenhuma ainda.", color = Mist, modifier = Modifier.padding(top = 8.dp))
                    seen.forEach { t ->
                        InfoCard(Modifier.padding(vertical = 4.dp).testTag("glossario_${t.term}")) {
                            Text(t.term.replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold, color = Lamp)
                            Text(t.meaning, fontSize = 14.sp)
                        }
                    }
                }
                6 -> {
                    var expanded by remember(v.id) { mutableStateOf<Long?>(null) }
                    v.log.forEach { e ->
                        content.eventImage(v, e)?.let { image ->
                            val open = expanded == e.id
                            TextButton(onClick = { expanded = if (open) null else e.id }) {
                                Text(if (open) "Recolher ilustração" else "Ver ilustração")
                            }
                            if (open) Illustration(image, e.text.take(120))
                        }
                        val prefix = when (e.source) { Source.IA -> "[IA] "; Source.ROTEIRO -> "[Roteiro] "; Source.MOTOR -> "[Regras] "; Source.JOGADOR -> "" }
                        Text(prefix + (if (e.kind == LogKind.VISAO) "(só ${e.speaker} percebe) " else e.speaker?.let { "$it: " } ?: "") + e.text.replace("## ", "") + if (e.manual) " [dado físico]" else "", fontSize = 12.sp, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PageTitle(title: String) {
    Text(title, color = Lamp, fontFamily = FontFamily.Serif, fontSize = 21.sp, lineHeight = 25.sp)
}

@Composable
private fun <T> CollectionPages(entries: List<T>, tag: String, page: @Composable ColumnScope.(T) -> Unit) {
    if (entries.isEmpty()) return
    var index by rememberSaveable(tag, entries.size) { mutableIntStateOf(entries.lastIndex) }
    val current = index.coerceIn(entries.indices)
    val shape = RoundedCornerShape(12.dp)
    Column(Modifier.fillMaxWidth().background(SeaDark, shape).border(1.dp, Lamp.copy(alpha = .55f), shape)
        .padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (entries.size > 1) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { index = current - 1 }, enabled = current > 0,
                modifier = Modifier.testTag("${tag}_anterior")) { Text("Anterior") }
            Text("${current + 1} / ${entries.size}", color = Lamp)
            TextButton(onClick = { index = current + 1 }, enabled = current < entries.lastIndex,
                modifier = Modifier.testTag("${tag}_proxima")) { Text("Próxima") }
        }
        key(current) { page(entries[current]) }
    }
}

@Composable
private fun WorldChronicle(content: CampaignContent, state: CampaignState) {
    var localOnly by rememberSaveable(state.id) { mutableStateOf(false) }
    val location = content.scene(state.sceneId).location
    val entries = remember(state, localOnly) {
        state.chronicle.asReversed().mapNotNull { memory ->
            val scene = memory.scene.takeIf(content::hasScene)?.let(content::scene)
            if (localOnly && scene?.location != location) return@mapNotNull null
            val text = content.describeMemory(state, memory) ?: return@mapNotNull null
            Triple(memory, scene, text)
        }
    }
    Row(Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(!localOnly, { localOnly = false }, label = { Text("Toda a jornada") })
        FilterChip(localOnly, { localOnly = true }, label = { Text("Neste local") },
            modifier = Modifier.testTag("cronicas_local"))
    }
    key(localOnly) {
        LazyColumn(Modifier.fillMaxSize().testTag("cronicas_mundo"), contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (entries.isEmpty()) item { Text("Ainda não há acontecimentos registrados.", color = Mist) }
            items(entries) { (memory, scene, text) ->
                InfoCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Tag(memory.kind.title, Lamp)
                        if (scene != null) Text("Ato ${scene.act} · ${scene.title}",
                            Modifier.weight(1f).padding(start = 8.dp), color = Mist, fontSize = 13.sp)
                    }
                    if (memory.kind == MemoryKind.ARRIVAL && scene != null) Illustration(scene.image, scene.title)
                    GlossText(text, Modifier.padding(vertical = 6.dp), lineHeight = 22.sp)
                    if (memory.recovered) Text("Save anterior · ordem desconhecida", color = Mist, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun RelicPanel(vm: GameViewModel, v: CampaignState, hero: Character) {
    var expanded by rememberSaveable(v.id, hero.id) { mutableStateOf(false) }
    var giving by remember(hero.id) { mutableStateOf<Relic?>(null) }
    val bag = hero.inventory.mapNotNull { relics[it.itemId] }
    val pair = hero.completeSet()
    InfoCard(Modifier.fillMaxWidth().testTag("reliquias")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Relíquias", fontWeight = FontWeight.Bold, color = Lamp, modifier = Modifier.weight(1f))
            TextButton(onClick = { expanded = !expanded }, modifier = Modifier.testTag("abrir_reliquias")) {
                Text(if (expanded) "Recolher" else "Gerenciar e ver dicas")
            }
        }
        JewelSlot.entries.forEach { slot ->
            val current = hero.worn(slot)
            Text("${slot.label} · ${current?.name ?: "Vazio"}", fontSize = 14.sp)
        }
        if (pair != null) Text("${pair.name} · 2/2 · ${pair.bonus.label}", color = Kelp, fontWeight = FontWeight.Bold)
        if (expanded) {
            Text("O primeiro acessório de cada tipo é equipado ao encontrar ou comprar. Combine as duas peças de um conjunto para ativar o bônus.", fontSize = 13.sp, color = Mist)
            if (!v.canDress()) Text("Trocas disponíveis durante a exploração.", fontSize = 13.sp, color = Lamp)
            bag.forEach { r ->
                val equipped = hero.worn(r.slot) == r
                Text(r.name, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                Text(r.info, fontSize = 13.sp, color = when (r.grade) {
                    RelicGrade.LEGENDARY -> Lamp
                    RelicGrade.RARE -> Kelp
                    RelicGrade.UNCOMMON -> Foam
                })
                Text("${r.family.name} · 2 peças · ${r.family.bonus.label}", fontSize = 13.sp, color = Mist)
                if (v.canDress()) Row {
                    TextButton(onClick = { vm.changeRelic(hero.id, r.id) }, modifier = Modifier.testTag("equipar_${r.id}")) {
                        Text(if (equipped) "Guardar" else if (hero.worn(r.slot) != null) "Substituir" else "Equipar")
                    }
                    if (v.characters.size > 1) TextButton(onClick = { giving = r }) { Text("Entregar") }
                }
            }
            SectionTitle("Conjuntos da aventura")
            relicSets.filter { it.campaign == v.contentId }.forEach { family ->
                val parts = relics.values.filter { it.family == family }
                val count = parts.count { r -> v.characters.any { it.itemCount(r.id) > 0 } }
                Text("${family.name} · grupo $count/2", color = Lamp, fontWeight = FontWeight.Bold)
                parts.forEach { r ->
                    val owner = v.characters.find { it.itemCount(r.id) > 0 }
                    val hint = when {
                        owner != null -> "${r.name} · ${owner.name}"
                        r.brooch -> "Broche à venda com ${vm.content.npc(family.merchant).name}."
                        else -> family.hint
                    }
                    Text(hint, fontSize = 13.sp, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
        }
    }
    giving?.let { r ->
        AlertDialog(onDismissRequest = { giving = null }, title = { Text("Entregar ${r.name}") },
            text = {
                Column {
                    Text("A peça vai para a mochila de quem a receber.")
                    v.characters.filter { it.id != hero.id }.forEach { target ->
                        TextButton(onClick = { giving = null; vm.changeRelic(hero.id, r.id, target.id) }) {
                            Text("${target.name} · ${target.playerName}")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { giving = null }) { Text("Cancelar") } })
    }
}
