package cronicas.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cronicas.app.GameViewModel
import cronicas.engine.*

@Composable
private fun Crest(region: Region) {
    Box(Modifier.size(44.dp, 50.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val shape = Path().apply {
                moveTo(.05f*w,.06f*h)
                lineTo(.95f*w,.06f*h)
                lineTo(.95f*w,.52f*h)
                quadraticBezierTo(.94f*w,.79f*h,.5f*w,.97f*h)
                quadraticBezierTo(.06f*w,.79f*h,.05f*w,.52f*h)
                close()
            }
            drawPath(shape, SeaDark)
            drawPath(shape, Lamp, style = Stroke(1.5.dp.toPx()))
        }
        Text(region.crest, color = Lamp, fontSize = 23.sp, modifier = Modifier.padding(bottom = 5.dp))
    }
}

@Composable
private fun RankBar(label: String, value: Int) {
    val tone = when { value < 0 -> Coral; value > 0 -> Kelp; else -> Mist }
    Text("$label · ${rankName(value)} (${Text.signed(value)})", color = tone, fontSize = 13.sp)
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(7) { n ->
            Box(Modifier.weight(1f).height(6.dp).background(if (n <= value + 3) tone else Mist.copy(alpha = .18f), RoundedCornerShape(4.dp)))
        }
    }
}

@Composable
internal fun FactionJournal(content: CampaignContent, v: CampaignState) {
    SectionTitle("Influências e Facções")
    Text("A reputação na região afeta o comércio e as conversas. As facções disputam influência a cada 6 h. Rumores viajam em 2 h.", color = Mist, fontSize = 13.sp)
    v.regions().forEach { region ->
        val id = region.id
        val name = content.factionName(id)
        InfoCard(Modifier.fillMaxWidth().padding(vertical = 6.dp).testTag("faccao_$id")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Crest(region)
                Column(Modifier.padding(start = 12.dp)) {
                    Text(name, color = Lamp, fontWeight = FontWeight.Bold)
                    Text(region.aim, color = Mist, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            RankBar("Facção", v.factionRank(id))
            RankBar(region.name, v.localRank(id))
            Text("Influência · ${v.power(id)}/100", fontWeight = FontWeight.SemiBold)
            Box(Modifier.fillMaxWidth().padding(vertical = 5.dp).height(5.dp).background(Mist.copy(alpha = .18f))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(v.power(id) / 100f).background(Lamp))
            }
            val lands = v.regions().filter { v.ruler(it.id) == id }.joinToString { it.name }
            Text("Territórios · ${lands.ifEmpty { "Nenhum" }}", fontSize = 13.sp)
            v.regions().filter { it.id == region.rival || it.rival == id }.forEach { other ->
                val status = if (v.friends(id, other.id)) "Acordo" else "Rivalidade"
                Text("$status · ${content.factionName(other.id)}", fontSize = 13.sp)
            }
            if ("honor/$id" in v.rewardLedger) Text("★ Insígnia de $name", color = Lamp)
            v.politics.gossip[id]?.let { Text(it, color = Mist, fontSize = 13.sp) }
        }
    }
    SectionTitle("Histórico político")
    if (v.politics.history.isEmpty()) Text("As próximas decisões e mudanças de influência aparecerão aqui.", color = Mist)
    v.politics.history.asReversed().forEach { Text(it, fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp)) }
}

@Composable
internal fun LocalInfluence(vm: GameViewModel, v: CampaignState) {
    if (!v.inCivicHub()) return
    val content = vm.content
    val region = content.region(v) ?: return
    var expanded by rememberSaveable(v.sceneId) { mutableStateOf(false) }
    val owner = v.ruler(region.id)
    val options = content.civicOptions(v)
    TextButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth().testTag("influencia_local")) {
        Text("${region.crest}  ${region.name} · ${rankName(v.localRank(region.id))}  ${if (expanded) "▴" else "▾"}")
    }
    if (content.pursued(v)) Text("Perseguição · desvantagem em Furtividade e Persuasão", color = Coral, fontSize = 13.sp)
    if (!expanded) return
    InfoCard(Modifier.fillMaxWidth()) {
        Text(content.factionName(owner), color = Lamp, fontWeight = FontWeight.Bold)
        RankBar("Facção dominante", v.factionRank(owner))
        Text(when (content.localScore(v)) {
            -3,-2 -> "Preços maiores. Sem conselho ou confidência."
            -1 -> "Os moradores evitam confidências."
            0 -> "Comércio a preço normal."
            else -> "Preços menores e acesso a confidências locais."
        }, fontSize = 13.sp)
        v.politics.gossip[region.id]?.let { Text(it, color = Mist, fontSize = 13.sp) }
        v.politics.mission?.let { Text("Em curso · ${content.factionName(it)}. Faça a entrega em outra região.", color = Lamp) }
        Text("Apoiar ou contestar altera a reputação local e com a facção. Uma escolha por região em cada ato.", fontSize = 12.sp, color = Mist)
        options.forEach { option ->
            TextButton(onClick = { vm.civic(option.action, v.sceneId) }, modifier = Modifier.testTag("politica_${option.action.name}")) {
                Text(option.label)
            }
        }
    }
}
