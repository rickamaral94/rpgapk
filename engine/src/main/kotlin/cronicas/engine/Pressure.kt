package cronicas.engine

/*
 * Relógio de pressão (2.1.0): contador diegético por jornada/ato.
 *
 * Desenho (docs/plano-investigacoes.md, Fase 0): ações demoradas avançam o
 * relógio; em limiares, o antagonista age e o jogador fica sabendo. O relógio
 * NUNCA trava a campanha nem esconde o final bom atrás de perfeição: ele fecha
 * a opção perfeita e cobra preço. Quem investiga pouco chega ao fim do mesmo
 * jeito — só chega sabendo menos, ou com o antagonista mais preparado.
 *
 * Só o motor altera o contador (Effect.Pressure, uma vez por origem, pelo
 * livro-razão). O mestre (IA ou guiado) lê o rótulo e narra; não avança nada.
 */

/** Marco do antagonista: ao atingir [at], grava [flag] e avisa o jogador com [notice]. */
data class PressureMark(val at: Int, val flag: String, val notice: String)

/**
 * Um relógio de pressão da aventura. [total] é o tamanho em [unit]s
 * (ex.: 6 "marés" até a maré grande). [title] nomeia o prazo na ficção.
 */
data class PressureClockDef(
    val id: String,
    val title: String,
    val unit: String,
    val total: Int,
    val marks: List<PressureMark> = emptyList(),
) {
    init {
        require(total > 0) { "Relógio $id sem tamanho" }
        require(marks.all { it.at in 1..total }) { "Marco fora do relógio $id" }
    }
}

fun CampaignContent.pressureClock(id: String): PressureClockDef? = pressureClocks.firstOrNull { it.id == id }

/** Quanto já avançou neste relógio (save antigo sem o campo lê 0). */
fun CampaignState.pressureOf(clockId: String): Int = pressure[clockId] ?: 0

/** Quanto falta, nunca negativo: passar do total não cria dívida nova. */
fun CampaignState.pressureLeft(def: PressureClockDef): Int = (def.total - pressureOf(def.id)).coerceAtLeast(0)

/**
 * Rótulo diegético do relógio ativo, para a tela, o diário e o contexto do
 * mestre: o jogador sempre sabe quanto falta. Null quando a aventura não tem
 * relógio, no prefácio ou depois do final.
 */
fun GameEngine.pressureLabel(s: CampaignState): String? {
    if (s.prologuePending || s.phase == Phase.FIM) return null
    val def = content.pressureClocks.firstOrNull() ?: return null
    val left = s.pressureLeft(def)
    return when {
        left > 1 -> "${def.title}: faltam $left ${def.unit}s"
        left == 1 -> "${def.title}: falta 1 ${def.unit}"
        else -> "${def.title}: chegou a hora"
    }
}
