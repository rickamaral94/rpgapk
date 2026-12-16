package cronicas.app.ui

import android.graphics.Canvas as NativeCanvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp
import kotlin.math.min

@Composable
internal fun D20(value: Int, color: Color, diameter: Dp, modifier: Modifier = Modifier,
                 progress: Float = 1f, turns: Float = 0f) {
    val mesh = remember(value) { DieMesh.resting(value) }
    val renderer = remember { DieRenderer() }
    Canvas(modifier.size(diameter).semantics {
        if (progress >= 1f) text = AnnotatedString(value.toString())
    }) {
        val remaining = 1f - progress
        val points = DieMesh.rotate(mesh, turns * remaining * remaining)
        renderer.draw(drawContext.canvas.nativeCanvas, points, color, size.minDimension, bounceHeight(progress))
    }
}

private class DieRenderer {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeJoin = Paint.Join.ROUND }
    private val lettering = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        color = 0xfffff4cc.toInt()
    }
    private val path = Path()
    private val matrix = Matrix()
    private val face = floatArrayOf(0f, -100f, 86.60254f, 50f, -86.60254f, 50f)
    private val projected = FloatArray(6)
    private val light = Vertex(-.48f, -.64f, .72f).unit()

    fun draw(canvas: NativeCanvas, points: List<Vertex>, color: Color, size: Float, height: Float) {
        val radius = size * .46f
        val center = size / 2
        val shadow = radius * (.75f - height * .22f)
        paint.style = Paint.Style.FILL
        paint.shader = null
        paint.color = Color.Black.copy(alpha = .58f - .25f * height).toArgb()
        canvas.drawOval(center - shadow, .85f * size, center + shadow, .98f * size, paint)
        canvas.save()
        canvas.translate(center, center - height * radius * .62f)
        for (facet in DieMesh.faces) {
            val a = points[facet.a]
            val b = points[facet.b]
            val c = points[facet.c]
            val normal = (b - a).cross(c - a).unit()
            if (normal.z <= .001f) continue
            val intensity = normal.dot(light).coerceIn(0f, 1f)
            val base = lerp(Color.Black, color, .38f + .60f * intensity)
            val highlight = lerp(base, Color.White, .04f + .40f * intensity * intensity)
            projected[0] = a.x * radius
            projected[1] = a.y * radius
            projected[2] = b.x * radius
            projected[3] = b.y * radius
            projected[4] = c.x * radius
            projected[5] = c.y * radius
            path.rewind()
            path.moveTo(projected[0], projected[1])
            path.lineTo(projected[2], projected[3])
            path.lineTo(projected[4], projected[5])
            path.close()
            paint.style = Paint.Style.FILL
            paint.shader = LinearGradient(0f, min(a.y, min(b.y, c.y)) * radius, 0f,
                maxOf(a.y, b.y, c.y) * radius, highlight.toArgb(), base.toArgb(), Shader.TileMode.CLAMP)
            paint.color = android.graphics.Color.WHITE
            canvas.drawPath(path, paint)
            paint.shader = null
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = radius * .018f
            paint.color = lerp(Color(0xFFAE7839), Color(0xFFFFEDBA), intensity).toArgb()
            canvas.drawPath(path, paint)
            if (normal.z < .14f) continue
            // A inscrição usa o mesmo plano projetado da face.
            matrix.setPolyToPoly(face, 0, projected, 0, 3)
            canvas.save()
            canvas.concat(matrix)
            lettering.textSize = if (facet.number < 10) 70f else 58f
            lettering.isUnderlineText = facet.number == 6 || facet.number == 9
            lettering.setShadowLayer(4f, 1f, 2f, android.graphics.Color.BLACK)
            canvas.drawText(facet.number.toString(), 0f, 22f, lettering)
            canvas.restore()
        }
        canvas.restore()
    }
}
