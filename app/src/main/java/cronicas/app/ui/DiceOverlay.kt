package cronicas.app.ui

import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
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
import kotlinx.coroutines.withContext
import androidx.compose.ui.MotionDurationScale

/** O d20 parado no painel do teste: tocar nele rola o dado (na tela, com som e vibração). */
@Composable
fun TapToRollDice(count: Int, enabled: Boolean, onRoll: () -> Unit, modifier: Modifier = Modifier, campaign: String = "") {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .clickable(enabled = enabled, interactionSource = remember { MutableInteractionSource() }, indication = null) { onRoll() }
                .testTag("dado_tocar")
                .semantics { contentDescription = if (count > 1) "Rolar dois d20" else "Rolar o d20" },
        ) {
            repeat(count.coerceIn(1, 2)) { D20(20, resin(campaign), if (count > 1) 104.dp else 124.dp) }
        }
        Text("Toque no dado para rolar", color = Mist, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

/** Quanto tempo o d20 quica e gira antes de parar no valor. */
const val DICE_TUMBLE_MS = 1200

private object NormalMotion : MotionDurationScale { override val scaleFactor = 1f }

private fun resin(campaign: String) = when (campaign) {
    "luz_de_brisaleira" -> Color(0xFF087F88)
    "luz_de_brisaleira_2" -> Color(0xFF2859AB)
    "coroa_de_brasa" -> Color(0xFFBE461D)
    "o_que_sonha" -> Color(0xFF685691)
    else -> Color(0xFF584598)
}
private val GoldDie = Color(0xFFE8B23A)
private val RedDie = Color(0xFFB3262E)

/**
 * Mostra, uma de cada vez, as rolagens do grupo que o motor acabou de resolver. O valor final é SEMPRE o do motor.
 * Tocar na tela pula a animação.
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
    val progress = remember { Animatable(if (e.manual) 1f else 0f) }
    val resinColor = resin(vm.content.id)
    val turns = 11f + (e.seq % 5).toFloat()
    val fade = remember { Animatable(1f) }
    var done by remember { mutableStateOf(false) }

    fun land() {
        if (landed) return
        landed = true
        vm.onDiceLanded(e)
    }
    fun finish() { if (!done) { done = true; vm.diceDone(e) } }

    // a animação do dado roda sempre na velocidade normal, mesmo com "remover animações" ligado no sistema
    LaunchedEffect(Unit) { withContext(NormalMotion) {
        if (e.manual) {
            vm.onDiceLanded(e)
        } else {
            vm.onDiceThrown()
            progress.animateTo(1f, tween(tumbleMs, easing = LinearEasing))
            land()
        }
        delay(total - tumbleMs - 250)
        fade.animateTo(0f, tween(250))
        finish()
    } }

    val tone = when {
        !landed -> resinColor
        e.critical || e.kept == 20 -> GoldDie
        e.fumble || e.kept == 1 -> RedDie
        else -> resinColor
    }
    val glow = lerp(Color(0xFF050910), resinColor, .38f)
    Box(
        Modifier.fillMaxSize().alpha(fade.value).background(Brush.radialGradient(listOf(glow, Color(0xFF040710))))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { land(); finish() }
            .testTag("dado_animado")
            .semantics { contentDescription = "Dado: ${e.who}, ${e.label}" },
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
            val diameter = minOf(if (e.rolls.size > 1) (maxWidth - 12.dp) / 2 else maxWidth,
                maxHeight * .45f, 214.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${e.who} — ${e.label}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                if (e.manual) Text("dado físico", color = Lamp, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (e.rolls.size > 1) {
                        val other = if (e.rolls[0] == e.kept) e.rolls[1] else e.rolls[0]
                        D20(other, if (landed) Color(0xFF505666) else resinColor, diameter,
                            Modifier.testTag("dado_descartado").alpha(if (landed) .62f else 1f),
                            progress.value, -turns * .84f)
                    }
                    D20(e.kept, tone, diameter, Modifier.testTag(if (landed) "dado_valor" else "dado_girando"),
                        progress.value, turns)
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
