package cronicas.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
        CharacterSheet(c, v.characters.size == 1, onSpend = { a -> vm.spendPoint(c.id, a) }, maxLevel = vm.content.maxLevel)
    }
}

// ======================================================================================= Diário
@Composable
fun JournalTab(vm: GameViewModel, v: CampaignState) {
    var sub by remember { mutableIntStateOf(0) }
    val content = vm.content
    Column(Modifier.fillMaxSize()) {
        ScrollableTabRow(sub, edgePadding = 8.dp, containerColor = MaterialTheme.colorScheme.background) {
            listOf("Resumo", "Pistas", "Missões", "Personagens", "Glossário", "Histórico").forEachIndexed { i, t ->
                Tab(sub == i, { sub = i }, text = { Text(t) }, modifier = Modifier.testTag("diario_$t"))
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(12.dp)) {
            when (sub) {
                0 -> {
                    SectionTitle("A história até aqui")
                    val ms = v.milestones.map { content.milestone(it).resumo }
                    if (ms.isEmpty()) Text("A aventura está só começando.", color = Mist)
                    ms.forEach { Text("• $it", Modifier.padding(vertical = 3.dp)) }
                    SectionTitle("Onde vocês estão")
                    val sc = content.scene(v.sceneId)
                    Text("Ato ${sc.act} — ${content.actTitles[sc.act] ?: ""}: ${sc.title}")
                    SectionTitle("Relações")
                    content.factions.forEach { f ->
                        val r = v.relation(f.id)
                        LabeledRow(f.nome, when { r >= 2 -> "aliados ($r)"; r == 1 -> "simpáticos (+1)"; r == 0 -> "neutros"; r == -1 -> "desconfiados (−1)"; else -> "hostis ($r)" })
                    }
                    SectionTitle("Estatísticas")
                    LabeledRow("Decisões", "${v.decisions}")
                    LabeledRow("Pistas", "${v.clues.size} de ${content.clues.size}")
                }
                1 -> {
                    if (v.clues.isEmpty()) Text("Nenhuma pista ainda. Investigue, converse e observe.", color = Mist)
                    v.clues.forEach { id ->
                        val clue = content.clue(id)
                        InfoCard(Modifier.padding(vertical = 4.dp)) {
                            content.clueImages[id]?.let { Illustration(it, clue.nome) }
                            Text(clue.nome, fontWeight = FontWeight.Bold, color = Lamp)
                            Text(clue.texto, fontSize = 14.sp)
                        }
                    }
                }
                2 -> {
                    if (v.quests.isEmpty()) Text("Nenhuma missão ainda.", color = Mist)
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
                        }
                    }
                    val foes = vm.engine.facedEnemies(v)
                    if (foes.isNotEmpty()) {
                        SectionTitle("Adversários enfrentados")
                        foes.forEach { d ->
                            InfoCard(Modifier.padding(vertical = 4.dp).testTag("adversario_${d.id}")) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Portrait(d.journalImage, 52.dp); Spacer(Modifier.width(8.dp))
                                    Column { Text(d.name, fontWeight = FontWeight.Bold); GlossText(d.description, fontSize = 13.sp) }
                                }
                            }
                        }
                    }
                }
                4 -> {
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
                5 -> {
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

// ======================================================================================= Mapa
@Composable
fun MapTab(vm: GameViewModel, v: CampaignState) {
    val content = vm.content
    val here = content.scene(v.sceneId).location
    val known = content.locations.filter { it.id in v.discovered || it.id == here }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp).testTag("aba_mapa")) {
        BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1f)) {
            val w = constraints.maxWidth.toFloat()
            AssetImage(content.mapImage, Modifier.fillMaxSize())
            Canvas(Modifier.fillMaxSize()) {
                for (a in known) for (l in a.links) {
                    val b = known.firstOrNull { it.id == l } ?: continue
                    drawLine(Color(0xFF6A5434), Offset(a.x * size.width, a.y * size.height), Offset(b.x * size.width, b.y * size.height), 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
                }
                for (a in known) {
                    val c = Offset(a.x * size.width, a.y * size.height)
                    drawCircle(if (a.id == here) Color(0xFFD9684A) else Color(0xFF2E4A5E), if (a.id == here) 16f else 11f, c)
                    drawCircle(Color(0xFFEFE2C2), 5f, c)
                }
            }
            val density = androidx.compose.ui.platform.LocalDensity.current
            val breu = content.mapImage == "mapa_breu"
            val chart = breu || content.mapImage == "mapa_base"
            known.forEach { a ->
                with(density) {
                    val above = if (breu) {
                        a.id == "cemiterio" || a.id == "igreja" || a.id == "ala_leste"
                    } else chart && (a.id == "farol" || a.id == "vila" || a.id == "casa_ilda")
                    // Os nomes completos continuam na lista abaixo da carta.
                    val caption = if (breu) when (a.id) {
                        "estacao" -> "Ônibus"
                        "pensao" -> "Pensão"
                        "largo" -> "Largo"
                        "igreja" -> "Sant’Ana"
                        "cemiterio" -> "Cemitério"
                        "cais" -> "Cais"
                        "praia" -> "Praia"
                        "asilo" -> "Asilo"
                        else -> a.nome
                    } else a.nome
                    val offsetY = when {
                        above -> (-40).dp
                        chart && a.id == "gruta_eco" -> 34.dp
                        else -> 10.dp
                    }
                    val left = (a.x * w).toDp() - 50.dp
                    val x = if (chart) left.coerceIn(0.dp, maxOf(0.dp, w.toDp() - 100.dp)) else left
                    val label = Modifier.offset(x = x, y = (a.y * w).toDp() + offsetY).width(100.dp)
                    val position = if (above) label.height(30.dp).wrapContentSize(Alignment.BottomCenter)
                        else label.wrapContentWidth()
                    Text(
                        caption,
                        if (chart) position.background(Color(0xF5F9E7BD), RoundedCornerShape(4.dp))
                            .padding(horizontal = 3.dp, vertical = 1.dp) else label,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2A1E10),
                        lineHeight = if (chart) 12.sp else LocalTextStyle.current.lineHeight,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
        Text("O mapa mostra só os lugares que o grupo já descobriu. Ponto vermelho: onde vocês estão.", fontSize = 12.sp, color = Mist, modifier = Modifier.padding(top = 6.dp))
        known.forEach { Text("• ${it.nome}: ${it.descricao}", fontSize = 13.sp) }
    }
}
