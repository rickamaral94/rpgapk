package cronicas.app.ui

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

internal data class Vertex(val x: Float, val y: Float, val z: Float) {
    operator fun minus(v: Vertex) = Vertex(x - v.x, y - v.y, z - v.z)
    operator fun plus(v: Vertex) = Vertex(x + v.x, y + v.y, z + v.z)
    fun dot(v: Vertex) = x * v.x + y * v.y + z * v.z
    fun cross(v: Vertex) = Vertex(y * v.z - z * v.y, z * v.x - x * v.z, x * v.y - y * v.x)
    fun unit(): Vertex {
        val length = sqrt(dot(this))
        return Vertex(x / length, y / length, z / length)
    }
}

internal data class Facet(val a: Int, val b: Int, val c: Int, val number: Int)

/** Icosaedro regular. As faces opostas somam 21 e a numeração acompanha o sólido. */
internal object DieMesh {
    private val vertices = buildList {
        val phi = (1f + sqrt(5f)) / 2
        for (i in listOf(-1f, 1f)) for (j in listOf(-phi, phi)) {
            add(Vertex(0f, i, j))
            add(Vertex(i, j, 0f))
            add(Vertex(j, 0f, i))
        }
    }
    private fun adjacent(i: Int, j: Int): Boolean {
        val delta = vertices[i] - vertices[j]
        return delta.dot(delta) < 4.01f
    }

    private val opposite = vertices.map { v ->
        vertices.indexOfFirst { it.x == -v.x && it.y == -v.y && it.z == -v.z }
    }

    val faces = buildList {
        val assigned = mutableMapOf<Set<Int>, Int>()
        val numbers = listOf(20, 2, 8, 14, 4, 16, 10, 18, 6, 12).iterator()
        for (a in vertices.indices) for (b in a + 1 until vertices.size) {
            if (!adjacent(a, b)) continue
            for (c in b + 1 until vertices.size) {
                if (!adjacent(a, c) || !adjacent(b, c)) continue
                val indices = setOf(a, b, c)
                val number = assigned[indices] ?: numbers.next().also {
                    assigned[indices.map { index -> opposite[index] }.toSet()] = 21 - it
                }
                val normal = (vertices[b] - vertices[a]).cross(vertices[c] - vertices[a])
                add(if (normal.dot(vertices[a]) > 0) Facet(a, b, c, number) else Facet(a, c, b, number))
            }
        }
    }

    // Base ortonormal da face final, com um vértice no alto e o número na vertical.
    fun resting(value: Int): List<Vertex> {
        val face = faces.first { it.number == value }
        val a = vertices[face.a]
        val b = vertices[face.b]
        val c = vertices[face.c]
        val forward = (a + b + c).unit()
        val right = (b - c).unit()
        val down = forward.cross(right)
        return vertices.map { it.unit() }.map { Vertex(it.dot(right), it.dot(down), it.dot(forward)) }
    }

    fun rotate(points: List<Vertex>, angle: Float): List<Vertex> {
        val cx = cos(angle)
        val sx = sin(angle)
        val cy = cos(angle * .71f)
        val sy = sin(angle * .71f)
        return points.map {
            val y = cx * it.y - sx * it.z
            val z = sx * it.y + cx * it.z
            Vertex(cy * it.x + sy * z, y, cy * z - sy * it.x)
        }
    }
}

/** Queda livre seguida de impactos com perda de velocidade. Altura em raios do dado. */
internal fun bounceHeight(progress: Float): Float {
    if (progress >= 1f) return 0f
    val restitution = .52f
    val firstImpact = (1f - restitution) / (1f + restitution)
    val gravity = 2f * 1.45f / (firstImpact * firstImpact)
    var time = progress - firstImpact
    if (time < 0f) return 1.45f - gravity * progress * progress / 2
    var speed = gravity * firstImpact * restitution
    while (speed > .1f) {
        val duration = 2 * speed / gravity
        if (time < duration) return time * (speed - gravity * time / 2)
        time -= duration
        speed *= restitution
    }
    return 0f
}
