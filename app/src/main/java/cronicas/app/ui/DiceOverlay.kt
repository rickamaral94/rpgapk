package cronicas.app.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cronicas.app.DICE_MANUAL_MS
import cronicas.app.DICE_MS
import cronicas.app.GameViewModel
import cronicas.engine.DiceEvent
import cronicas.engine.DiceKind
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.MotionDurationScale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** O d20 parado no painel do teste: tocar nele rola o dado (na tela, com som e vibração). */
@Composable
fun TapToRollDice(count: Int, enabled: Boolean, onRoll: () -> Unit, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .clickable(enabled = enabled, interactionSource = remember { MutableInteractionSource() }, indication = null) { onRoll() }
                .testTag("dado_tocar")
                .semantics { contentDescription = if (count > 1) "Rolar dois d20" else "Rolar o d20" },
        ) {
            repeat(count.coerceIn(1, 2)) { i -> D20(20, Resin, if (count > 1) 0.75f else 0.9f, if (i == 0) -8f else 10f, 0f) }
        }
        Text("Toque no dado para rolar", color = Mist, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

/** Quanto tempo o d20 quica e gira antes de parar no valor. */
const val DICE_TUMBLE_MS = 1200

private object NormalMotion : MotionDurationScale { override val scaleFactor = 1f }

private val Resin = Color(0xFF3B2A6B)
private val ResinLight = Color(0xFF6A54B0)
private val GoldDie = Color(0xFFE8B23A)
private val RedDie = Color(0xFFB3262E)

/**
 * Mostra, uma de cada vez, as rolagens do grupo que o motor acabou de resolver. O valor final é SEMPRE o do motor
 * (o número que passa durante o giro é só enfeite). Tocar na tela pula a animação.
 */
@Composable
fun DiceOverlay(vm: GameViewModel) {
    val e = vm.diceQueue.firstOrNull() ?: return
    key(e.seq) { DiceShow(vm, e) }
}

@Composable
private fun DiceShow(vm: GameViewModel, e: DiceEvent) {
    val total = if (e.manual) DICE_MANUAL_MS else DICE_MS
    val tumbleMs = if (e.manual) 0 else DICE_TUMBLE_MS
    var landed by remember { mutableStateOf(e.manual) }
    var shown by remember { mutableIntStateOf(if (e.manual) e.kept else Random.nextInt(1, 21)) }
    val spin = remember { Animatable(if (e.manual) 0f else (540 + Random.nextInt(360)).toFloat() * if (Random.nextBoolean()) 1 else -1) }
    val drop = remember { Animatable(if (e.manual) 0f else -260f) }
    val pop = remember { Animatable(if (e.manual) 0.6f else 0.9f) }
    val fade = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    var done by remember { mutableStateOf(false) }

    fun land() {
        if (landed) return
        landed = true; shown = e.kept
        vm.onDiceLanded(e)
        scope.launch { pop.snapTo(1.25f); pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 500f)) }
    }
    fun finish() { if (!done) { done = true; vm.diceDone(e) } }

    // a animação do dado roda sempre na velocidade normal, mesmo com "remover animações" ligado no sistema
    LaunchedEffect(Unit) { withContext(NormalMotion) {
        if (e.manual) {
            vm.onDiceLanded(e)
            pop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 600f))
        } else {
            vm.onDiceThrown()
            launch { spin.animateTo(0f, tween(tumbleMs, easing = FastOutSlowInEasing)) }
            launch {
                drop.animateTo(0f, keyframes {
                    durationMillis = tumbleMs
                    -260f at 0; 0f at 380 using FastOutLinearInEasing; -110f at 600 using LinearOutSlowInEasing
                    0f at 820 using FastOutLinearInEasing; -32f at 960 using LinearOutSlowInEasing
                    0f at 1080 using FastOutLinearInEasing; -8f at 1140; 0f at 1190
                })
            }
            launch { pop.animateTo(1f, tween(tumbleMs)) }
            // as faces trocam rápido no começo e cada vez mais devagar, como um dado perdendo força
            var elapsed = 0L
            var step = 45L
            while (elapsed + step < tumbleMs - 40) {
                delay(step); elapsed += step
                if (!landed) shown = Random.nextInt(1, 21)
                step = (step * 1.18).toLong().coerceAtMost(220L)
            }
            delay((tumbleMs - elapsed).coerceAtLeast(0L))
            land()
        }
        delay(total - tumbleMs - 250)
        fade.animateTo(0f, tween(250))
        finish()
    } }

    val tone = when {
        !landed -> Resin
        e.critical || e.kept == 20 -> GoldDie
        e.fumble || e.kept == 1 -> RedDie
        else -> Resin
    }
    Box(
        Modifier.fillMaxSize().alpha(fade.value).background(Color(0xFF05070C))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { land(); finish() }
            .testTag("dado_animado")
            .semantics { contentDescription = "Dado: ${e.who}, ${e.label}" },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Text("${e.who} — ${e.label}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            if (e.manual) Text("dado físico", color = Lamp, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                if (e.rolls.size > 1) {
                    // vantagem/desvantagem: os dois dados; o que não vale fica apagado
                    val other = if (e.rolls[0] == e.kept) e.rolls[1] else e.rolls[0]
                    D20(if (landed) other else shown, if (landed) Color(0xFF3A3F4A) else Resin, 0.7f, spin.value * -0.8f, drop.value, Modifier.alpha(if (landed) 0.45f else 1f))
                }
                D20(shown, tone, pop.value, spin.value, drop.value, Modifier.testTag(if (landed) "dado_valor" else "dado_girando"))
            }
            Spacer(Modifier.height(18.dp))
            if (landed) {
                val headline = when {
                    e.critical -> "CRÍTICO!"
                    e.fumble -> "FALHA CRÍTICA"
                    e.kept == 20 -> "20 natural!"
                    e.kept == 1 -> "1 natural…"
                    else -> null
                }
                headline?.let { Text(it, color = if (tone == RedDie) Color(0xFFFF7A7A) else Lamp, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                Text(resultLine(e), color = Color.White, fontSize = 16.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp).testTag("dado_resultado"))
                Text("toque para continuar", color = Mist, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp))
            } else Text(" ", fontSize = 16.sp)
        }
    }
}

private fun resultLine(e: DiceEvent): String {
    val bonus = e.total - e.kept
    val sum = if (bonus == 0) "${e.kept}" else "${e.kept} ${if (bonus > 0) "+" else "−"} ${kotlin.math.abs(bonus)} = ${e.total}"
    val against = when {
        e.target == null -> "CD secreta"
        e.kind == DiceKind.ATAQUE || e.kind == DiceKind.MAGIA -> "Defesa ${e.target}"
        else -> "CD ${e.target}"
    }
    val verdict = when (e.kind) {
        DiceKind.ATAQUE, DiceKind.MAGIA -> if (e.success) "ACERTOU" + (e.damage?.let { " ($it de dano)" } ?: "") else "ERROU"
        DiceKind.RESISTENCIA -> if (e.success) "RESISTIU" else "NÃO RESISTIU"
        DiceKind.TESTE -> if (e.success) "SUCESSO" else "FALHA"
    }
    return "$sum · $against → $verdict"
}

/** Um d20 desenhado: hexágono de fora, triângulo da face da frente e as arestas, com o número no meio. */
@Composable
internal fun D20(value: Int, color: Color, scale: Float, rotation: Float, dropY: Float, modifier: Modifier = Modifier) {
    Box(modifier.size(132.dp).graphicsLayer { translationY = dropY * density }.scale(scale).rotate(rotation), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2, size.height / 2)
            val r = size.minDimension / 2 * 0.96f
            fun pt(rad: Float, deg: Double) = Offset(c.x + rad * cos(deg * PI / 180).toFloat(), c.y + rad * sin(deg * PI / 180).toFloat())
            val hex = (0 until 6).map { pt(r, -90.0 + 60 * it) }
            val tri = listOf(pt(r * 0.58f, -90.0), pt(r * 0.58f, 30.0), pt(r * 0.58f, 150.0))
            val hexPath = Path().apply { moveTo(hex[0].x, hex[0].y); hex.drop(1).forEach { lineTo(it.x, it.y) }; close() }
            val light = if (color == Resin) ResinLight else color.copy(alpha = 1f).let { Color(it.red * 0.6f + 0.4f, it.green * 0.6f + 0.4f, it.blue * 0.6f + 0.4f) }
            drawPath(hexPath, Brush.linearGradient(listOf(light, color, color.copy(red = color.red * 0.55f, green = color.green * 0.55f, blue = color.blue * 0.55f)), hex[5], hex[2]))
            val triPath = Path().apply { moveTo(tri[0].x, tri[0].y); lineTo(tri[1].x, tri[1].y); lineTo(tri[2].x, tri[2].y); close() }
            drawPath(triPath, Color.White.copy(alpha = 0.10f))
            val edge = Color.White.copy(alpha = 0.55f)
            val w = Stroke(width = 2.2f * density)
            drawPath(hexPath, edge, style = w)
            drawPath(triPath, edge, style = w)
            // cada vértice do triângulo liga aos vértices do hexágono vizinhos
            val links = listOf(0 to listOf(5, 0, 1), 1 to listOf(1, 2, 3), 2 to listOf(3, 4, 5))
            for ((ti, hs) in links) for (h in hs) drawLine(edge, tri[ti], hex[h], strokeWidth = 1.6f * density)
            if (color == GoldDie) drawCircle(Brush.radialGradient(listOf(Color(0x66FFE9A0), Color.Transparent), c, r * 1.4f), r * 1.4f, c)
        }
        Text("$value", color = Color.White, fontSize = if (value >= 10) 34.sp else 38.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.offset(y = 6.dp))
    }
}
