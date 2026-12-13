package cronicas.engine

import java.text.Normalizer
import kotlin.random.Random

object Text {
    /** Minúsculas sem acento — para comparar nomes digitados. */
    fun fold(s: String): String =
        Normalizer.normalize(s.trim().lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")

    fun signed(n: Int) = if (n >= 0) "+$n" else "$n"
}

/** Fonte de números aleatórios. Injetável para testes determinísticos. */
interface Rng {
    fun roll(sides: Int): Int
}

class DefaultRng(seed: Long? = null) : Rng {
    private val r = if (seed != null) Random(seed) else Random.Default
    override fun roll(sides: Int): Int = r.nextInt(1, sides + 1)
}

/** Rng que devolve valores pré-definidos (testes). Depois que acaba, repete o último. */
class FixedRng(vararg values: Int) : Rng {
    private val q = ArrayDeque(values.toList())
    private var last = values.lastOrNull() ?: 10
    override fun roll(sides: Int): Int {
        val v = if (q.isEmpty()) last else q.removeFirst().also { last = it }
        return v.coerceIn(1, sides)
    }
}

data class DiceExpr(val count: Int, val sides: Int, val bonus: Int) {
    override fun toString(): String = buildString {
        if (count > 0) append("${count}d$sides")
        if (bonus != 0) append(if (bonus > 0 && count > 0) "+$bonus" else "$bonus")
        if (isEmpty()) append("0")
    }

    companion object {
        private val re = Regex("^\\s*(\\d*)d(\\d+)\\s*([+-]\\s*\\d+)?\\s*$")
        fun parse(s: String): DiceExpr {
            if (s.isBlank()) return DiceExpr(0, 0, 0)
            s.trim().toIntOrNull()?.let { return DiceExpr(0, 0, it) }
            val m = re.matchEntire(s) ?: error("Expressão de dados inválida: $s")
            val c = m.groupValues[1].ifEmpty { "1" }.toInt()
            val b = m.groupValues[3].replace(" ", "").ifEmpty { "0" }.toInt()
            return DiceExpr(c, m.groupValues[2].toInt(), b)
        }
    }
}

data class DiceRoll(val expr: String, val rolls: List<Int>, val bonus: Int) {
    val total: Int get() = (rolls.sum() + bonus).coerceAtLeast(0)
    fun describe(): String = if (rolls.isEmpty()) "$total" else
        "${rolls.joinToString("+")}${if (bonus != 0) Text.signed(bonus) else ""} = $total"
}

object Dice {
    fun roll(rng: Rng, expr: String, extraBonus: Int = 0, critical: Boolean = false): DiceRoll {
        val e = DiceExpr.parse(expr)
        val n = if (critical) e.count * 2 else e.count
        val rolls = (1..n).map { rng.roll(e.sides) }
        return DiceRoll(expr, rolls, e.bonus + extraBonus)
    }

    fun average(expr: String): Int {
        val e = DiceExpr.parse(expr)
        return e.count * (e.sides + 1) / 2 + e.bonus
    }
}
