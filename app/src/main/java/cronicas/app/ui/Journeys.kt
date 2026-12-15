package cronicas.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cronicas.app.GameViewModel
import cronicas.app.R
import cronicas.engine.CampaignContent

private val gold = Color(0xFFFFDE98)
private val brass = Color(0xFFB48A4E)
private val ink = Color(0xFF061923)

@Composable
fun MenuArt(animated: Boolean, settings: (() -> Unit)? = null) {
    val home = settings != null
    val edge = if (home) Color(0xFF20130F) else SeaDark
    Column {
        if (home) Row(Modifier.fillMaxWidth().background(Color(0xFF140E0D)).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.dado_coroado), null, Modifier.size(56.dp).clip(CircleShape))
            Text("Crônicas da Maré", Modifier.weight(1f), fontFamily = FontFamily.Serif,
                color = gold, fontSize = 24.sp, textAlign = TextAlign.Center)
            IconButton(onClick = settings!!, modifier = Modifier.testTag("configuracoes").semantics { contentDescription = "Configurações" }) {
                Text("⚙", color = gold, fontSize = 28.sp)
            }
        }
        Box(Modifier.fillMaxWidth().heightIn(max = 310.dp).aspectRatio(16f/9f)) {
            Image(painterResource(if (home) R.drawable.taverna_menu else R.drawable.farol_menu),
                if (home) "Mesa da taverna diante do farol" else "Farol de Brisaleira na tempestade",
                Modifier.matchParentSize(), contentScale = ContentScale.Crop, alignment = Alignment.CenterEnd)
            Atmosphere(if (home) Weather.Embers else Weather.Rain, animated, Modifier.matchParentSize())
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(0.72f to Color.Transparent, 1f to edge)))
        }
    }
}

@Composable
fun MenuAction(label: String, tag: String, primary: Boolean, detail: String? = null, action: () -> Unit) {
    val shape = CutCornerShape(15.dp)
    val colors = if (primary) listOf(Color(0xFF16787A), Color(0xFF07383F), Color(0xFF09515B))
        else listOf(Color(0xFF183341), ink)
    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(shape)
        .background(Brush.verticalGradient(colors)).border(1.dp, gold, shape)
        .testTag(tag).clickable(role = Role.Button, onClick = action)
        .padding(4.dp).border(1.dp, brass.copy(alpha = 0.5f), CutCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontFamily = FontFamily.Serif, fontSize = if (primary) 23.sp else 19.sp, color = gold)
        if (detail != null) Text(detail, fontSize = 13.sp, color = Foam, textAlign = TextAlign.Center)
    }
}

@Composable
fun Journeys(vm: GameViewModel, expanded: String?, expand: (String?) -> Unit,
             selected: String? = null, choose: (CampaignContent) -> Unit) {
    val groups = remember(vm.adventures) {
        val children = vm.adventures.groupBy { it.continues }
        fun chapters(root: CampaignContent): List<CampaignContent> =
            listOf(root) + children[root.id].orEmpty().sortedBy { it.chapter }.flatMap { chapters(it) }
        children[null].orEmpty().map { chapters(it) }
    }
    Row(Modifier.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(Modifier.weight(1f), color = brass)
        Text("AVENTURAS", Modifier.padding(horizontal = 15.dp), color = gold, fontFamily = FontFamily.Serif,
            fontSize = 19.sp, letterSpacing = 3.sp)
        HorizontalDivider(Modifier.weight(1f), color = brass)
    }
    for (group in groups) key(group.first().id) {
        val root = group.first()
        val n = group.size - 1
        val open = expanded == root.id
        val active = group.firstOrNull { it.id == selected }
        val shape = RoundedCornerShape(13.dp)
        Column(Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(shape)
            .background(Brush.horizontalGradient(listOf(Color(0xFF194455), ink)))
            .border(1.dp, if (active != null) gold else brass, shape)) {
            Row(Modifier.fillMaxWidth().testTag(if (n > 0) "jornada_" + root.id else "aventura_" + root.id)
                .semantics { if (n > 0) stateDescription = if (open) "Expandida" else "Recolhida" }
                .clickable(role = Role.Button) {
                    if (n == 0) choose(root) else expand(if (open) null else root.id)
                }, verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(88.dp).height(82.dp)) {
                    AssetImage(root.coverImage, Modifier.matchParentSize())
                    Atmosphere(if (home) Weather.Embers else Weather.Rain, animated, Modifier.matchParentSize())
            Box(Modifier.matchParentSize().background(Brush.horizontalGradient(0.65f to Color.Transparent, 1f to Color(0xFF153B4C))))
                }
                Column(Modifier.weight(1f).padding(8.dp)) {
                    Text(root.title, color = gold, fontSize = 19.sp, fontFamily = FontFamily.Serif)
                    if (n > 0) {
                        val count = if (n == 1) "+1 capítulo" else "+$n capítulos"
                        Text(if (active == null) count else "$count · Cap. ${active.chapter} selecionado",
                            fontSize = 13.sp, color = Foam)
                    } else if (active != null) Text("Selecionada", color = Foam, fontSize = 13.sp)
                }
                if (n > 0) {
                    val angle by animateFloatAsState(if (open) 180f else 0f, label = "Seta")
                    Canvas(Modifier.padding(end = 16.dp).size(16.dp).rotate(angle)) {
                        val mid = androidx.compose.ui.geometry.Offset(size.width/2, size.height*0.75f)
                        for (x in listOf(0f, size.width)) drawLine(gold, androidx.compose.ui.geometry.Offset(x, size.height/4), mid, 2.dp.toPx())
                    }
                }
            }
            AnimatedVisibility(visible = n > 0 && open) {
                Column(Modifier.padding(start = 18.dp, end = 10.dp, bottom = 8.dp)) {
                    group.forEach { chapter ->
                        val available = vm.unlocked(chapter)
                        val title = if (chapter == root) root.title else chapter.title.substringAfter(": ")
                        HorizontalDivider(color = brass.copy(alpha = .4f))
                        Column(Modifier.fillMaxWidth().testTag("aventura_" + chapter.id)
                            .clickable(enabled = available, role = Role.Button) { choose(chapter) }
                            .padding(10.dp)) {
                            Text("${chapter.chapter} · $title", color = if (available) gold else Mist, fontSize = 17.sp, fontFamily = FontFamily.Serif)
                            val parent = group.firstOrNull { it.id == chapter.continues }
                            Text(when {
                                !available -> "🔒 Bloqueado · Conclua o capítulo ${parent?.chapter} para liberar"
                                vm.finished(chapter.id) -> "✓ Concluído"
                                chapter.id == selected -> "Selecionado"
                                vm.campaigns.any { it.contentId == chapter.id } -> "Em andamento"
                                else -> "Disponível"
                            }, Modifier.testTag(if (available) "estado_" + chapter.id else "bloqueado_" + chapter.id), color = Foam, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
