package cronicas.app.ui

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Sea = Color(0xFF1D3B53)
val SeaDark = Color(0xFF0E1C29)
val Foam = Color(0xFFE8EEF2)
val Lamp = Color(0xFFFFC857)
val Coral = Color(0xFFD9684A)
val Kelp = Color(0xFF3E7C59)
val Mist = Color(0xFF9FB3C2)

private val scheme = darkColorScheme(
    primary = Lamp, onPrimary = Color(0xFF2A1E00),
    secondary = Mist, onSecondary = SeaDark,
    tertiary = Coral,
    background = SeaDark, onBackground = Foam,
    surface = Color(0xFF142838), onSurface = Foam,
    surfaceVariant = Color(0xFF1F3A50), onSurfaceVariant = Color(0xFFCCD8E0),
    error = Color(0xFFFF8A80),
)

@Composable
fun CronicasTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = scheme, content = content)

private val cache = object : LruCache<String, ImageBitmap>(24 * 1024 * 1024) {
    override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4
}

@Composable
fun assetBitmap(name: String): ImageBitmap? {
    val ctx = LocalContext.current
    return remember(name) {
        cache.get(name) ?: runCatching {
            ctx.assets.open("img/$name.jpg").use { BitmapFactory.decodeStream(it) }.asImageBitmap()
        }.getOrNull()?.also { cache.put(name, it) }
    }
}

@Composable
fun AssetImage(name: String, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Crop, description: String? = null) {
    val bmp = assetBitmap(name)
    if (bmp != null) Image(bmp, description, modifier, contentScale = contentScale)
    else Box(modifier.background(Sea))
}

@Composable
fun Portrait(name: String, size: Dp, modifier: Modifier = Modifier, highlight: Boolean = false) {
    AssetImage(name, modifier.size(size).clip(CircleShape).border(if (highlight) 3.dp else 1.dp, if (highlight) Lamp else Mist, CircleShape))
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
