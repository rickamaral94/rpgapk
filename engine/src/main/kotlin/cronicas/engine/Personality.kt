package cronicas.engine

/*
 * Personalidade dinâmica (2.0.9): o humor de um NPC em relação a UM herói
 * evolui com os fatos registrados pelo motor — ajuda, prejuízo, promessa
 * cumprida ou quebrada. Três eixos (0..3) vivem na NpcMemory: gratidão,
 * medo e rancor. O humor derivado muda tom, expressão, saudação e favores,
 * mas nunca concede recompensa nem revela segredo: quem decide continua
 * sendo o motor, e o SpoilerGuard continua mandando na fala da IA.
 */
enum class Mood(val label: String, val tone: String) {
    RANCOR("Rancoroso", "fale seco e ressentido, sem esquecer o prejuízo"),
    MEDO("Temeroso", "fale cauteloso e apreensivo, querendo evitar confusão"),
    GRATIDAO("Grato", "fale caloroso e agradecido pelo que o herói fez"),
    RESERVA("Reservado", "fale com reserva, medindo as palavras"),
    CAUTELA("Cauteloso", "fale com cautela, sem se expor"),
    SIMPATIA("Simpático", "fale com simpatia e boa vontade"),
    NEUTRO("Neutro", "fale no tom habitual do personagem")
}

fun NpcMemory.mood(): Mood = when {
    resentment >= 2 && resentment >= gratitude -> Mood.RANCOR
    fear >= 2 -> Mood.MEDO
    gratitude >= 2 -> Mood.GRATIDAO
    resentment == 1 -> Mood.RESERVA
    fear == 1 -> Mood.CAUTELA
    gratitude == 1 -> Mood.SIMPATIA
    else -> Mood.NEUTRO
}

internal fun NpcMemory.shifted(gratitude: Int = 0, fear: Int = 0, resentment: Int = 0): NpcMemory = copy(
    gratitude = (this.gratitude + gratitude).coerceIn(0, 3),
    fear = (this.fear + fear).coerceIn(0, 3),
    resentment = (this.resentment + resentment).coerceIn(0, 3)
)
