package cronicas.app.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cronicas.app.GameViewModel
import cronicas.engine.*

@Composable
fun MapTab(vm: GameViewModel, v: CampaignState) {
    val content = vm.content
    val here = content.scene(v.sceneId).location.takeUnless { v.prologuePending }
    val known = content.knownPlaces(v)
    val visited = content.visitedScenes(v)
    var selected by rememberSaveable(v.id) { mutableStateOf<String?>(null) }
    var zoom by rememberSaveable(v.id) { mutableIntStateOf(1) }
    val across = rememberScrollState()
    val down = rememberScrollState()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp).testTag("aba_mapa")) {
        if (known.isEmpty()) {
            Text("Comece a jornada para descobrir o primeiro local.", color = Mist)
            return@Column
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Locais · ${known.size} de ${content.locations.size}", Modifier.weight(1f), color = Lamp)
            TextButton({ zoom-- }, enabled = zoom > 1, modifier = Modifier.testTag("reduzir_mapa")) { Text("−", fontSize = 22.sp) }
            Text("${zoom}×")
            TextButton({ zoom++ }, enabled = zoom < 3, modifier = Modifier.testTag("ampliar_mapa")) { Text("+", fontSize = 22.sp) }
        }
        BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp))) {
            val side = maxWidth * zoom
            val viewport = constraints.maxWidth
            LaunchedEffect(zoom, viewport) {
                val center = known.firstOrNull { it.id == here } ?: known.first()
                across.scrollTo(((center.x * zoom - .5f) * viewport).toInt().coerceAtLeast(0))
                down.scrollTo(((center.y * zoom - .5f) * viewport).toInt().coerceAtLeast(0))
            }
            Box(Modifier.fillMaxSize().horizontalScroll(across).verticalScroll(down)) {
                Box(Modifier.size(side)) {
                    AssetImage(content.mapImage, Modifier.fillMaxSize())
                    Canvas(Modifier.fillMaxSize()) {
                        for (a in known) for (link in a.links) {
                            val b = known.firstOrNull { it.id == link } ?: continue
                            drawLine(Color(0xFF614329), Offset(a.x * size.width, a.y * size.height),
                                Offset(b.x * size.width, b.y * size.height), 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
                        }
                    }
                    known.forEachIndexed { i, place ->
                        val color = if (place.id == here) Color(0xFF9F3526) else Color(0xFF133C51)
                        Box(Modifier.offset(side * place.x - 20.dp, side * place.y - 20.dp)
                            .size(40.dp).testTag("ponto_${place.id}")
                            .clickable(role = Role.Button, onClickLabel = place.nome) { selected = place.id },
                            contentAlignment = Alignment.Center) {
                            Box(Modifier.size(26.dp).background(color, CircleShape)
                                .border(1.dp, Color(0xFFFFE7AF), CircleShape), contentAlignment = Alignment.Center) {
                                Text("${i + 1}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        Text("Toque em um ponto ou nome para explorar. O vermelho indica onde vocês estão.",
            fontSize = 13.sp, color = Mist, modifier = Modifier.padding(vertical = 8.dp))
        known.forEachIndexed { i, place ->
            Row(Modifier.fillMaxWidth().testTag("local_${place.id}").clickable(role = Role.Button) {
                selected = place.id
            }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${i + 1}", Modifier.width(32.dp), color = Lamp)
                Text(place.nome, Modifier.weight(1f))
                Text(when {
                    here == place.id -> "Você está aqui"
                    visited.any { it.location == place.id } -> "Visitado"
                    else -> "Descoberto"
                }, color = if (here == place.id) Lamp else Mist, fontSize = 12.sp)
            }
            HorizontalDivider()
        }
    }
    known.firstOrNull { it.id == selected }?.let { place ->
        val scenes = visited.filter { it.location == place.id }
        val links = known.filter { it.id in place.links || place.id in it.links }
        val clues = v.clues.filter { content.clueOrigin(v, it)?.location == place.id }
        key(place.id) {
            AlertDialog(onDismissRequest = { selected = null }, title = { Text(place.nome) }, text = {
                Column(Modifier.verticalScroll(rememberScrollState()).testTag("detalhe_${place.id}"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(place.descricao)
                    if (scenes.isNotEmpty()) SectionTitle("Cenas visitadas")
                    scenes.forEach { scene ->
                        val picture = v.log.lastOrNull { it.sceneId == scene.id && it.kind == LogKind.NARRACAO &&
                            it.illustration != null }?.let { content.eventImage(v, it) } ?: scene.image
                        Illustration(picture, scene.title, scene.title)
                    }
                    if (clues.isNotEmpty()) SectionTitle("Pistas encontradas")
                    clues.forEach { Text(content.clue(it).nome, color = Lamp) }
                    if (links.isNotEmpty()) SectionTitle("Locais ligados")
                    links.forEach { other ->
                        OutlinedButton({ selected = other.id }, Modifier.fillMaxWidth()) { Text(other.nome) }
                    }
                }
            }, confirmButton = {
                TextButton({ selected = null }, Modifier.testTag("fechar_local")) { Text("Voltar ao mapa") }
            })
        }
    }
}
