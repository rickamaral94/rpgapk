package cronicas.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cronicas.app.GameViewModel
import cronicas.engine.*
import kotlinx.coroutines.delay

private data class Piece(
    val id: String, val name: String, val portrait: String, val zone: Zone,
    val hp: Int, val maxHp: Int, val enemy: Boolean, val status: String?
)

@Composable
internal fun BattleStage(vm: GameViewModel, state: CampaignState, perform: (CombatAction) -> Unit) {
    val combat = state.combat ?: return
    val encounter = vm.content.encounter(combat.encounterId)
    val current = vm.engine.combat.currentCharacter(state)?.takeIf { combat.outcome == null }
    var tactical by rememberSaveable(state.id) { mutableStateOf(false) }
    var selected by remember(state.id, state.logSeq) { mutableStateOf<String?>(null) }
    val pieces = combat.enemies.map { e ->
        Piece(e.uid, e.name, vm.content.enemy(e.defId).image, e.zone, e.hp, e.maxHp, true, when {
            e.fled -> "Fugiu"
            e.surrendered -> "Rendido"
            !e.active -> "Caído"
            else -> null
        })
    } + state.characters.map { c ->
        Piece(c.id, c.name, c.portrait, vm.engine.combat.zoneOf(combat, c), c.hp, c.maxHp, false,
            if (c.isDown) "Fora de ação" else null)
    }
    val image = vm.content.storyImage(state)
    val scene = vm.content.scene(state.sceneId)
    val shape = RoundedCornerShape(12.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(SeaDark).border(1.dp, Lamp.copy(alpha = .5f), shape)
        .testTag("painel_combate")) {
        Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(encounter.title, fontFamily = FontFamily.Serif, color = Lamp, fontSize = 19.sp)
                Text("Rodada ${combat.round}", color = Mist, fontSize = 12.sp)
            }
            TextButton({ tactical = !tactical }, modifier = Modifier.testTag("alternar_mesa")) {
                Text(if (tactical) "Voltar à cena" else "Mesa tática")
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Iniciativa", color = Mist, fontSize = 12.sp)
            combat.order.forEachIndexed { index, entry ->
                val piece = pieces.firstOrNull { it.id == entry.id && it.enemy != entry.isPlayer } ?: return@forEachIndexed
                Portrait(piece.portrait, 32.dp, highlight = index == combat.turn && combat.outcome == null)
                Text(entry.initiative.toString(), fontSize = 11.sp, color = if (index == combat.turn) Lamp else Mist)
            }
        }
        Box(Modifier.fillMaxWidth().testTag(if (tactical) "mesa_tatica" else "cena_combate")) {
            AssetImage(image, Modifier.matchParentSize(), description = encounter.title)
            if (!tactical) Atmosphere(sceneWeather(scene.location, image), vm.audio.animatedScenes, Modifier.matchParentSize())
            val shade = if (tactical) listOf(Color(0xC0092929), Color(0xD8091820))
                else listOf(Color(0x77001220), Color.Transparent, Color(0xBB00101C))
            Column(Modifier.fillMaxWidth().background(Brush.verticalGradient(shade)).padding(6.dp)) {
                @Composable
                fun lane(members: List<Piece>) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        members.forEach { piece ->
                            key(piece.enemy, piece.id) {
                                BattleToken(piece, current?.id == piece.id && !piece.enemy, vm.audio.animatedScenes,
                                    if (piece.enemy && piece.status == null && current != null) {
                                        { selected = piece.id }
                                    } else null)
                            }
                        }
                    }
                }
                if (tactical) {
                    Zone.entries.forEach { zone ->
                        val members = pieces.filter { it.zone == zone && it.status == null }
                        Text(zone.nome, Modifier.padding(vertical = 4.dp), color = Lamp, fontSize = 13.sp)
                        if (members.isEmpty()) Text("Livre", color = Mist, fontSize = 12.sp) else lane(members)
                        HorizontalDivider(Modifier.padding(top = 5.dp), color = Mist.copy(alpha = .3f))
                    }
                } else {
                    lane(pieces.filter { it.enemy })
                    Spacer(Modifier.height(108.dp))
                    lane(pieces.filterNot { it.enemy })
                }
            }
        }
        val entries = if (combat.actionStart == 0L) emptyList() else
            state.log.filter { it.id > combat.actionStart && it.kind == LogKind.COMBATE }
        val words = entries.mapNotNull { it.commentary }.filter { it.isNotBlank() }
        val speech = words.joinToString("\n").ifBlank { entries.lastOrNull()?.text ?: combat.log.lastOrNull() ?: encounter.intro }
        Column(Modifier.padding(12.dp)) {
            Text(current?.let { "Vez de ${it.name}" } ?: combat.outcome?.nome.orEmpty(), color = Lamp, fontWeight = FontWeight.Bold)
            Text(speech, Modifier.padding(top = 6.dp).testTag("narracao_combate"),
                fontFamily = FontFamily.Serif, fontSize = 17.sp, lineHeight = 23.sp, color = Foam)
            entries.filter { it.text.contains("d20") || it.text.contains(" de dano") }.forEach {
                Text(it.text, color = Mist, fontSize = 12.sp, lineHeight = 16.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (vm.narrator.available) {
                    TextButton(onClick = { vm.narrator.speak(speech) }, enabled = vm.narrator.enabled) { Text("Ouvir") }
                    if (vm.narrator.speaking) TextButton({ vm.narrator.skip() }) { Text("Pular") }
                }
                Spacer(Modifier.weight(1f))
                TextButton({ selected = "" }) { Text("Registro") }
            }
        }
    }
    if (selected == "") AlertDialog(onDismissRequest = { selected = null }, title = { Text("Registro da batalha") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                combat.log.asReversed().forEach { Text(it, Modifier.padding(vertical = 5.dp), fontSize = 14.sp) }
            }
        }, confirmButton = { TextButton({ selected = null }) { Text("Fechar") } })
    combat.enemies.firstOrNull { it.uid == selected && it.active }?.let { target ->
        if (current == null) return@let
        val plan = vm.engine.combat.planWeaponAttack(state, current, target.uid, null)
        AlertDialog(onDismissRequest = { selected = null }, title = { Text(target.name) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("${target.zone.nome} · PV ${target.hp}/${target.maxHp} · Defesa ${vm.content.enemy(target.defId).defense}")
                    plan.error?.let { Text(it, color = Coral) }
                    Button({ selected = null; perform(CombatAction.Attack(target.uid)) },
                        Modifier.fillMaxWidth(), enabled = !combat.acted && plan.error == null) {
                        Text("Atacar · ${Calc.weapon(current).nome}")
                    }
                    if (target.zone != Zone.PERTO || vm.engine.combat.zoneOf(combat, current) != Zone.PERTO)
                        OutlinedButton({ selected = null; perform(CombatAction.Move(Zone.PERTO, target.uid)) },
                            Modifier.fillMaxWidth(), enabled = !combat.moved && !current.has(Condition.AMEDRONTADO)) { Text("Aproximar") }
                }
            }, confirmButton = { TextButton({ selected = null }) { Text("Voltar") } })
    }
}

@Composable
private fun BattleToken(piece: Piece, active: Boolean, animate: Boolean, choose: (() -> Unit)?) {
    val shape = RoundedCornerShape(9.dp)
    val accent = if (active) Lamp else if (piece.enemy) Coral else Kelp
    val fraction = (piece.hp.toFloat() / piece.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val life by animateFloatAsState(fraction, tween(if (animate) 480 else 0), label = "Vida")
    var previous by remember { mutableIntStateOf(piece.hp) }
    var delta by remember { mutableIntStateOf(0) }
    LaunchedEffect(piece.hp) {
        delta = piece.hp - previous
        previous = piece.hp
        if (delta != 0) { delay(1800); delta = 0 }
    }
    val tap = if (choose == null) Modifier else Modifier.clickable(role = Role.Button, onClickLabel = "Selecionar alvo", onClick = choose)
    Column(Modifier.width(144.dp).clip(shape).background(Color(0xE8071420))
        .border(if (active) 2.dp else 1.dp, accent, shape).then(tap).padding(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Portrait(piece.portrait, 34.dp, highlight = active)
            Column(Modifier.weight(1f).padding(start = 5.dp)) {
                Text(piece.name, fontWeight = FontWeight.Bold, color = Foam, fontSize = 12.sp, lineHeight = 14.sp)
                Text(piece.status ?: "${piece.hp}/${piece.maxHp} PV", fontSize = 11.sp, color = accent)
                if (delta != 0) Text(if (delta > 0) "+$delta" else "$delta", color = if (delta > 0) Kelp else Coral)
            }
        }
        Box(Modifier.fillMaxWidth().height(5.dp).background(Sea)) {
            Box(Modifier.fillMaxWidth(life).fillMaxHeight().background(if (piece.enemy) Coral else Kelp))
        }
    }
}
