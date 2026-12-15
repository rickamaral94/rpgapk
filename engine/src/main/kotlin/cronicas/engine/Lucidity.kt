package cronicas.engine

/*
 * Lucidez: a sanidade dos investigadores na aventura de terror. Só o motor mexe nela, sempre por efeitos do roteiro,
 * habilidades ou ataques de inimigos — nunca o mestre (IA ou guiado) diretamente.
 *
 *  - Lucidez máxima = 10 + Intuição + Presença (mínimo 6), menos as cicatrizes.
 *  - Metade ou menos: Abalado (desvantagem em Destreza e Presença).
 *  - 3 ou menos: Delirante (desvantagem em Percepção e Investigação; abre caminhos que só quem delira vê).
 *  - 0 em combate: Perdido (fora de ação até ser acalmado ou o combate acabar).
 *  - 0 fora de combate: a mente quebra e remenda torta — volta a 1, mas a Lucidez máxima cai 1 para sempre (cicatriz).
 */
object Lucidity {
    const val DELIRIUM_AT = 3
    const val MIN_MAX = 4

    fun baseMax(c: Character): Int = maxOf(6, 10 + Calc.mod(c, Attr.INU) + Calc.mod(c, Attr.PRE))

    fun init(c: Character) {
        c.maxLucidez = maxOf(MIN_MAX, baseMax(c) - c.scars)
        c.lucidez = c.maxLucidez
        sync(c)
    }

    /** Põe e tira Abalado, Delirante e Perdido conforme o valor atual. */
    fun sync(c: Character) {
        if (c.maxLucidez <= 0) return
        fun set(cond: Condition, on: Boolean) { if (on) c.add(cond) else c.remove(cond) }
        set(Condition.ABALADO, c.lucidez <= c.maxLucidez / 2 && c.lucidez > DELIRIUM_AT)
        set(Condition.DELIRANTE, c.lucidez in 1..DELIRIUM_AT)
        set(Condition.PERDIDO, c.lucidez <= 0)
    }

    fun state(c: Character): String = when {
        c.maxLucidez <= 0 -> ""
        c.lucidez <= 0 -> "perdido(a) dentro da própria mente"
        c.lucidez <= DELIRIUM_AT -> "delirante: vê e ouve coisas que os outros não veem"
        c.lucidez <= c.maxLucidez / 2 -> "abalado(a), com as mãos tremendo"
        else -> "lúcido(a)"
    }

    /**
     * Muda a Lucidez de [c] em [delta] e devolve o texto do que aconteceu. [inCombat] decide se chegar a 0
     * derruba (Perdido) ou deixa cicatriz.
     */
    fun change(c: Character, delta: Int, inCombat: Boolean): String {
        if (c.maxLucidez <= 0 || delta == 0) return ""
        val before = c.lucidez
        c.lucidez = (c.lucidez + delta).coerceIn(0, c.maxLucidez)
        // Quem já está com a mente inteira não "recupera 0": não há nada a dizer.
        if (delta > 0 && c.lucidez == before) return ""
        val parts = mutableListOf<String>()
        parts += if (delta < 0) "${c.name} perde ${before - c.lucidez} de Lucidez (${c.lucidez}/${c.maxLucidez})."
            else "${c.name} recupera ${c.lucidez - before} de Lucidez (${c.lucidez}/${c.maxLucidez})."
        if (c.lucidez <= 0 && !inCombat) {
            c.scars += 1
            c.maxLucidez = maxOf(MIN_MAX, c.maxLucidez - 1)
            c.lucidez = 1
            parts += "Algo dentro de ${c.name} quebra e remenda torto: volta a si com 1 de Lucidez, mas a Lucidez máxima cai para ${c.maxLucidez} para sempre."
        }
        val wasDelirious = before in 1..DELIRIUM_AT
        sync(c)
        when {
            c.lucidez <= 0 -> parts += "${c.name} fica Perdido(a): olha para o nada e não responde."
            c.lucidez <= DELIRIUM_AT && !wasDelirious && delta < 0 -> parts += "${c.name} fica Delirante."
            c.lucidez <= c.maxLucidez / 2 && before > c.maxLucidez / 2 && delta < 0 -> parts += "${c.name} fica Abalado(a)."
        }
        return parts.joinToString(" ")
    }
}
