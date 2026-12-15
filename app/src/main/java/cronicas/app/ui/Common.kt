package cronicas.app.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import cronicas.engine.Character
import cronicas.engine.Condition
import cronicas.engine.Lucidity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Paleta do app. A aventura de terror troca o mar azul por musgo, osso e sangue seco: [Palette.terror] é lido
 * pelos getters abaixo, então toda a interface muda junto quando a aventura escolhida muda.
 */
object Palette { var terror by mutableStateOf(false) }

private fun pick(normal: Long, terror: Long) = Color(if (Palette.terror) terror else normal)
val Sea: Color get() = pick(0xFF1D3B53, 0xFF1C2622)
val SeaDark: Color get() = pick(0xFF0E1C29, 0xFF090D0B)
val Foam: Color get() = pick(0xFFE8EEF2, 0xFFE0E0D4)
val Lamp: Color get() = pick(0xFFFFC857, 0xFFD6C27E)
val Coral: Color get() = pick(0xFFD9684A, 0xFFB4433E)
val Kelp: Color get() = pick(0xFF3E7C59, 0xFF4F7A62)
val Mist: Color get() = pick(0xFF9FB3C2, 0xFF98A296)

private fun scheme() = darkColorScheme(
    primary = Lamp, onPrimary = if (Palette.terror) Color(0xFF1E1A0A) else Color(0xFF2A1E00),
    secondary = Mist, onSecondary = SeaDark,
    tertiary = Coral,
    background = SeaDark, onBackground = Foam,
    surface = pick(0xFF142838, 0xFF121814), onSurface = Foam,
    surfaceVariant = pick(0xFF1F3A50, 0xFF1E2620), onSurfaceVariant = pick(0xFFCCD8E0, 0xFFC4C8BC),
    error = Color(0xFFFF8A80),
)

@Composable
fun CronicasTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = scheme(), content = content)

/**
 * Pinturas já decodificadas, até 32 MB no total. As menos usadas saem primeiro, então o jogo nunca
 * guarda as 199 imagens de uma vez. Cada imagem é decodificada fora da thread da interface.
 * Retratos pequenos são decodificados já reduzidos.
 */
private val cache = object : LruCache<String, ImageBitmap>(32 * 1024 * 1024) {
    override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4
}

private fun decode(ctx: Context, name: String, sample: Int): ImageBitmap? = runCatching {
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    ctx.assets.open("img/$name.jpg").use { BitmapFactory.decodeStream(it, null, opts) }?.asImageBitmap()
}.getOrNull()

/** Maior redução (potência de 2) que ainda deixa o retrato de [sourcePx] com pelo menos [targetPx] de lado. */
internal fun sampleFor(targetPx: Float, sourcePx: Int = PORTRAIT_PX): Int {
    var s = 1
    while (sourcePx / (s * 2) >= targetPx) s *= 2
    return s
}

/** Lado dos retratos distribuídos no APK (JPG 384 × 384). */
const val PORTRAIT_PX = 384

@Composable
fun assetBitmap(name: String, sample: Int = 1): ImageBitmap? {
    val ctx = LocalContext.current.applicationContext
    val key = "$name@$sample"
    // Enquanto a imagem nova carrega, a anterior continua na tela (sem piscar entre cenas).
    val state = produceState(cache.get(key), key) {
        value = cache.get(key) ?: withContext(Dispatchers.IO) { decode(ctx, name, sample) }?.also { cache.put(key, it) }
    }
    return state.value
}

@Composable
fun AssetImage(name: String, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Crop, description: String? = null, sample: Int = 1) {
    val bmp = assetBitmap(name, sample)
    if (bmp != null) Image(bmp, description, modifier, contentScale = contentScale)
    else Box(modifier.background(Sea))
}

@Composable
fun Portrait(name: String, size: Dp, modifier: Modifier = Modifier, highlight: Boolean = false) {
    val sample = sampleFor(with(LocalDensity.current) { size.toPx() })
    AssetImage(name, modifier.size(size).clip(CircleShape).border(if (highlight) 3.dp else 1.dp, if (highlight) Lamp else Mist, CircleShape), sample = sample)
}

@Composable
fun Tag(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(text, modifier.clip(RoundedCornerShape(6.dp)).background(color.copy(alpha = 0.22f)).border(1.dp, color, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp),
        color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.padding(top = 12.dp, bottom = 4.dp), style = MaterialTheme.typography.titleMedium, color = Lamp)
}

@Composable
fun HpBar(hp: Int, max: Int, modifier: Modifier = Modifier) {
    val f = if (max > 0) (hp.toFloat() / max).coerceIn(0f, 1f) else 0f
    val c = when { f > 0.5f -> Kelp; f > 0.25f -> Lamp; else -> Coral }
    Box(modifier.height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0x33FFFFFF))) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(f).background(c))
    }
}

/** Lucidez (aventura de terror): barra cor de osso que escurece e esverdeia conforme a mente cede. */
@Composable
fun LucidityBar(c: Character, modifier: Modifier = Modifier) {
    if (c.maxLucidez <= 0) return
    val f = (c.lucidez.toFloat() / c.maxLucidez).coerceIn(0f, 1f)
    val col = when {
        c.lucidez <= 0 -> Color(0xFF5A1A1A)
        c.lucidez <= Lucidity.DELIRIUM_AT -> Color(0xFF6FAF8A)
        f <= 0.5f -> Color(0xFFB8A86A)
        else -> Color(0xFFD8D4C4)
    }
    Box(modifier.height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color(0x22FFFFFF)).testTag("lucidez_${c.id}")) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(f).background(col))
    }
}

fun lucidityLabel(c: Character): String = if (c.maxLucidez <= 0) "" else buildString {
    append("Lucidez ${c.lucidez}/${c.maxLucidez}")
    when {
        c.lucidez <= 0 -> append(" · Perdido(a)")
        c.lucidez <= Lucidity.DELIRIUM_AT -> append(" · Delirante")
        c.has(Condition.ABALADO) -> append(" · Abalado(a)")
    }
    if (c.scars > 0) append(" · ${c.scars} cicatriz${if (c.scars > 1) "es" else ""}")
}

@Composable
fun InfoCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(12.dp), content = content)
    }
}

@Composable
fun LabeledRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 1.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}
