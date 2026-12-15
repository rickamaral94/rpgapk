package cronicas.app.ui

import android.animation.ValueAnimator
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import kotlin.math.sin
import kotlin.random.Random

internal enum class Weather { Rain, Mist, Embers }

internal fun sceneWeather(location: String, image: String): Weather? = when {
    "taverna" in image || location == "acampamento" -> Weather.Embers
    location in setOf("cemiterio", "travessia", "gruta_eco", "gruta_conchas") || "bruma" in image -> Weather.Mist
    image in setOf("cena_b3_onda", "cena_fim2_onda", "cena_b3_canto") -> Weather.Rain
    else -> null
}

@Composable
internal fun Atmosphere(weather: Weather?, enabled: Boolean, modifier: Modifier) {
    if (weather == null || !enabled || !ValueAnimator.areAnimatorsEnabled()) return
    val transition = rememberInfiniteTransition(label = "Ambiente")
    val time = transition.animateFloat(0f, 1f, infiniteRepeatable(tween(
        when (weather) { Weather.Rain -> 1700; Weather.Embers -> 6200; Weather.Mist -> 12000 },
        easing = LinearEasing)), label = "Movimento")
    val points = remember(weather) {
        val random = Random(190)
        List(if (weather == Weather.Rain) 64 else 18) { Offset(random.nextFloat(), random.nextFloat()) }
    }
    Canvas(modifier.testTag("ambiente_" + weather.name)) {
        val t = time.value
        if (weather == Weather.Mist) {
            for (i in 0..2) {
                val x = size.width * (0.2f + i * 0.3f + 0.16f * sin((t * 6.283f + i)))
                val center = Offset(x, size.height * (0.58f + 0.1f * i))
                val radius = size.width * 0.42f
                drawCircle(Brush.radialGradient(listOf(Color(0x2292BCBC), Color.Transparent), center, radius), radius, center)
            }
        } else for (p in points) {
            val phase = (p.y + t) % 1f
            if (weather == Weather.Rain) {
                val pos = Offset(((p.x + 1f - phase * .12f) % 1f) * size.width, phase * size.height)
                drawLine(Color(0x609FBECE), pos, pos + Offset(-3f, 10f), 1.2f)
            } else {
                val pos = Offset((p.x + .015f * sin(phase * 6.283f)) * size.width, (1f - phase * .55f) * size.height)
                drawCircle(Color(0xFFFFBD66).copy(alpha = .55f * sin(phase * 3.14159f)), 1f + 1.6f * p.x, pos)
            }
        }
    }
}
