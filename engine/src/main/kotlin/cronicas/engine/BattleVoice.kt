package cronicas.engine

/** Narração local. Só lê a rolagem resolvida, sem consumir a sequência de dados da campanha. */
internal fun DiceEvent.describeStrike(targetName: String, technique: String?, down: Boolean): String {
    val opening = when {
        kind == DiceKind.MAGIA -> "$who conjura $technique contra $targetName."
        technique != null -> "$who usa $technique contra $targetName."
        ranged -> "$who mira em $targetName e dispara."
        else -> "$who parte para cima de $targetName."
    }
    val result = when {
        fumble -> if (ranged || kind == DiceKind.MAGIA) "O ataque passa longe do alvo!" else "O golpe corta o vazio. Que erro de cálculo!"
        !success -> when (seq % 3L) {
            0L -> "Por um triz! O ataque passa de raspão."
            1L -> "A defesa de $targetName segura o ataque."
            else -> "Desta vez, $targetName escapa ileso."
        }
        damage == 0 -> "O ataque acerta, mas o impacto é absorvido."
        critical -> "Um golpe crítico! O impacto atravessa a defesa de $targetName."
        ranged -> "O disparo encontra uma brecha na defesa."
        kind == DiceKind.MAGIA -> "A magia atinge $targetName em cheio."
        else -> when (seq % 3L) {
            0L -> "O golpe passa pela guarda e acerta em cheio."
            1L -> "Bastou um instante de descuido. O golpe encontra o alvo."
            else -> "A defesa cede ao impacto."
        }
    }
    return "$opening $result" + if (success && down) " $targetName cai." else ""
}

internal fun CombatOutcome.closingLine(): String = when (this) {
    CombatOutcome.VITORIA -> "A resistência acaba. O campo é de vocês."
    CombatOutcome.DERROTA -> "O último integrante do grupo cai. A luta acabou."
    CombatOutcome.FUGA -> "Vocês encontram uma saída e deixam o combate para trás."
    CombatOutcome.NEGOCIACAO -> "As palavras surtem efeito. Os dois lados chegam a um acordo."
    CombatOutcome.RENDICAO -> "Vocês se rendem. O confronto chega ao fim."
}
