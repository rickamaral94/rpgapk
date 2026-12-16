package cronicas.engine

import cronicas.engine.campaign.*

enum class DayPart(val label: String) {
    LATE("Madrugada"), DAWN("Amanhecer"), MORNING("Manhã"), AFTERNOON("Tarde"), DUSK("Entardecer"), NIGHT("Noite")
}

private const val DAY = 1440
private fun dayPart(minutes: Int) = when (minutes % DAY / 60) {
    in 0..4 -> DayPart.LATE
    in 5..6 -> DayPart.DAWN
    in 7..11 -> DayPart.MORNING
    in 12..16 -> DayPart.AFTERNOON
    in 17..18 -> DayPart.DUSK
    else -> DayPart.NIGHT
}

private fun Int.two() = toString().padStart(2, '0')
fun calendarLabel(minutes: Int) = "Dia ${minutes / DAY + 1} · ${(minutes % DAY / 60).two()}:${(minutes % 60).two()} · ${dayPart(minutes).label}"

// Offsets are in story minutes, independent of wall time. Old saves start at their scene's milestone.
private val anchors = mapOf(
    "a1_passadico" to 1430, "a1_conselho" to DAY + 360, "a2_noite_bruma" to DAY + 1200,
    "a2_revelacao" to DAY * 2 + 360, "a3_descida" to DAY * 2 + 900,
    "b1_sino" to DAY, "b2_amanhecer" to DAY + 360, "b3_vespera" to DAY * 2 + 1080,
    "b3_contrato" to DAY * 3 + 360, "c1_noite" to 1260, "c2_encruzilhada" to DAY + 360,
    "c2_conselho" to DAY + 1200, "c3_sope" to DAY * 2 + 360,
    "c1_pensao_noite" to DAY + 10, "c1_sonho" to DAY + 180, "c1_madrugada" to DAY + 213,
    "c2_sessao" to DAY * 2
)

private fun CampaignState.estimate(): Int {
    anchors[sceneId]?.let { return it }
    return when (contentId) {
        FarolCampaign.ID -> when {
            sceneId.startsWith("a3") -> 2 * DAY + 960
            sceneId.startsWith("a2") -> DAY + 840
            sceneId.startsWith("a1_farol") -> DAY + 30
            else -> 1140
        }
        Brisa2Campaign.ID -> when {
            sceneId.startsWith("b3") -> 2 * DAY + 1200
            sceneId.startsWith("b2") -> DAY + 480
            sceneId == "b1_otilia" -> DAY + 60
            else -> 360
        }
        TerrorCampaign.ID -> when {
            sceneId.startsWith("c3") -> 2 * DAY + 30
            sceneId.startsWith("c2") || sceneId == "c1_praia" -> DAY + 255
            else -> 1140
        }
        else -> when {
            sceneId.startsWith("c3") -> DAY * 2 + 480
            sceneId.startsWith("c2") -> DAY + 480
            sceneId == "c1_convocacao" -> 1290
            else -> 1050
        }
    }
}

val CampaignState.storyTime: Int get() = storyMinutes ?: estimate()
val CampaignState.period: DayPart get() = dayPart(storyTime)
val CampaignState.clockLabel: String get() = calendarLabel(storyTime)
val CampaignState.dark: Boolean get() = period == DayPart.NIGHT || period == DayPart.LATE

data class TimedErrand(val hub: String, val destination: String, val person: String, val hours: IntRange,
    val name: String, val request: String, val resolution: String) {
    val shift get() = "${hours.first.two()}:00–${(hours.last + 1).two()}:00"
}

private val errands = mapOf(
    FarolCampaign.ID to TimedErrand("a1_vila", "a1_docas", "Lina, remendeira de redes", 18..22,
        "Luz para a neblina", "Leve meu lampião às docas antes que a névoa cubra o cais.",
        "A luz atravessa a bruma. Um pescador avista o cais e agradece com duas moedas."),
    Brisa2Campaign.ID to TimedErrand("b1_vila", "b1_taverna", "Zeca, vendedor de água", 5..16,
        "Água para a praça", "Avise na Âncora Torta que a carroça de água já chegou.",
        "Canecas vazias aparecem nas janelas. O primeiro comprador paga o recado."),
    CoroaCampaign.ID to TimedErrand("c1_praca", "c1_moinho", "Mara, aprendiz de moleira", 16..21,
        "O último saco de farinha", "Leve esta lona ao moinho antes da próxima chuva.",
        "A lona cobre a farinha a tempo. A família separa duas coroas pelo serviço."),
    TerrorCampaign.ID to TimedErrand("c1_largo", "c1_igreja", "Nair, zeladora do coreto", 18..22,
        "Um nome à luz de vela", "Deixe esta vela no altar da igreja. Meu irmão anda dormindo de olhos abertos.",
        "A chama inclina para o mar. Há duas moedas sob o castiçal e uma inscrição com o seu nome.")
)

fun CampaignState.errand(): TimedErrand? = errands[contentId]
fun CampaignState.onShift() = errand()?.let { sceneId == it.hub && storyTime % DAY / 60 in it.hours } == true
fun CampaignState.errandStatus(): String? = when (errandResult) {
    "done" -> "Concluída"
    "expired" -> "Prazo encerrado"
    else -> errandDue?.let { "Até ${calendarLabel(it)} · ${(it - storyTime).coerceAtLeast(0)} min restantes" }
}

internal fun GameEngine.advanceClock(s: CampaignState, minutes: Int) {
    require(minutes >= 0)
    val old = s.storyTime
    // Optional dream actions share the same 33 minutes until the bell.
    val remaining = 213 - old % DAY
    s.storyMinutes = old + if (s.sceneId == "c1_sonho" && remaining in 0..33) minOf(minutes, remaining) else minutes
    worldTick(s, old)
    if (s.errandResult == null && s.errandDue?.let { s.storyTime >= it } == true) {
        s.errandResult = "expired"
        s.record(MemoryKind.CALENDAR, "expired")
        log(s, LogKind.SISTEMA, "Prazo encerrado · ${s.errand()?.name}. A história principal continua.")
    }
    if (dayPart(old) != s.period && !s.prologuePending) {
        log(s, LogKind.SISTEMA, s.clockLabel)
    }
}

internal fun GameEngine.alignClock(s: CampaignState, first: Boolean) {
    if (s.storyMinutes == null) s.storyMinutes = s.storyTime
    if (!first) return
    val anchor = (if (s.sceneId == "b3_vespera") s.tideAt?.minus(360) else null) ?: anchors[s.sceneId] ?: return
    val now = s.storyTime
    // A small delay must not skip a day. Fixed bells repeat at the same time
    // if a party deliberately waited through more than one night in town.
    val late = now - anchor
    val bell = s.sceneId == "c1_madrugada"
    val next = when {
        late <= 0 -> anchor
        s.sceneId == "b3_vespera" && s.tideAt != null -> now
        bell -> now + (DAY - late % DAY) % DAY
        s.sceneId == "c1_sonho" && late % DAY > 33 -> now + DAY - late % DAY
        late % DAY <= 180 -> now
        else -> now + DAY - late % DAY
    }
    advanceClock(s, next - now)
    if (s.sceneId == "b2_amanhecer") s.tideAt = s.storyTime + 42 * 60
    if (s.sceneId == "b3_vespera" && s.tideAt == null) s.tideAt = s.storyTime + 360
    if (s.sceneId == "c1_madrugada") {
        s.record(MemoryKind.CALENDAR, "bell")
        log(s, LogKind.VISAO, "${s.clockLabel} · No vidro, seu reflexo caminha com os sonâmbulos. Você continua no quarto.")
    }
}

fun CampaignState.tideNotice(): String? {
    val due = tideAt ?: return null
    if (contentId != Brisa2Campaign.ID || phase == Phase.FIM || sceneId == "b3_contrato") return null
    val left = due - storyTime
    return if (left > 0) "Maré grande em ${left / 60}h${(left % 60).two()}" else "Chegou a hora da maré grande."
}

fun CampaignState.timeFlavor(): String = when (contentId) {
    FarolCampaign.ID -> when {
        sceneId == "a1_passadico" -> "A maré baixa expõe o passadiço sob a névoa."
        dark -> "Na costa, a bruma apaga as luzes dos barcos."
        else -> "Os pescadores conferem a altura da água nas estacas do cais."
    }
    Brisa2Campaign.ID -> tideNotice() ?: if (dark) "O eco do sino atravessa a costa." else "O vento espalha o cheiro de sal."
    CoroaCampaign.ID -> if (dark) "A patrulha acende tochas. Uivos cruzam o vale." else "O som dos cascos anuncia a troca da patrulha."
    else -> if (dark) "Um passo arrastado responde ao seu, sempre um pouco atrasado." else "A claridade revela rastros de pés molhados."
}

fun CampaignState.canWait() = phase == Phase.CENA && !prologuePending && sceneId == errand()?.hub
fun GameSession.waitHalfHour() {
    if (!state.canWait()) throw RuleViolation("Só se pode esperar na praça durante a exploração.")
    engine.advanceClock(state, 30)
    engine.log(state, LogKind.NARRACAO, "${state.clockLabel} · ${state.timeFlavor()}", Source.ROTEIRO)
    save()
}

fun GameSession.timedTask() {
    val s = state
    val job = s.errand() ?: throw RuleViolation("Sem tarefa.")
    if (s.prologuePending || s.phase != Phase.CENA || s.errandResult != null || s.activeCharacter.isDown)
        throw RuleViolation("Tarefa indisponível.")
    val hero = s.activeCharacter
    if (s.errandDue == null) {
        if (!s.onShift()) throw RuleViolation("Fora do horário.")
        s.errandDue = s.storyTime + 120
        s.record(MemoryKind.CALENDAR, "start", actor = hero.id)
        engine.log(s, LogKind.NPC, job.request, Source.ROTEIRO, job.person)
    } else {
        if (s.sceneId != job.destination || s.storyTime >= s.errandDue!!) throw RuleViolation("Entrega indisponível.")
        s.errandResult = "done"
        hero.gold += 2
        s.record(MemoryKind.CALENDAR, "done", actor = hero.id)
        engine.log(s, LogKind.NARRACAO, job.resolution, Source.ROTEIRO)
        engine.log(s, LogKind.RECOMPENSA, "${hero.name} recebeu 2 ${engine.content.currency}.")
        engine.advanceClock(s, 5)
    }
    save()
}

internal fun Choice.costMinutes() = when {
    success.effects.any { it is Effect.Rest } -> 0
    kind == ChoiceKind.MOVER -> 15
    kind == ChoiceKind.CONVERSAR -> 5
    kind == ChoiceKind.DESCANSAR || kind == ChoiceKind.LUTAR -> 0
    else -> 10
}

data class Watch(val title: String, val story: String, val action: String, val result: String)

// These are optional windows. The scenes' original choices and required contacts remain available.
fun CampaignState.watch(): Watch? {
    if (phase != Phase.CENA || prologuePending || "watch/$sceneId" in rewardLedger) return null
    return when {
        sceneId == "a1_docas" && dark -> Watch("Vigília das redes",
            "Na névoa, as lanternas dos pescadores piscam em sequência.", "Acompanhar os sinais",
            "Os pescadores marcam os bancos de areia com a luz. O caminho fica claro.")
        sceneId == "b2_amanhecer" && period in setOf(DayPart.DAWN, DayPart.MORNING) -> Watch("O risco da maré",
            "Ao sol baixo, uma fileira de conchas aponta para a linha escura da água.", "Medir o recuo",
            "A sombra das conchas revela a inclinação da baía. Vocês identificam o trecho mais firme.")
        sceneId == "c1_estrada" && dark -> Watch("Olhos na mata",
            "Uma patrulha se detém ao ouvir uma criatura no mato. Duas luzes amarelas se movem entre os troncos.", "Escutar a patrulha",
            "Os guardas reconhecem o uivo e mostram onde a trilha contorna a mata.")
        sceneId == "c2_encruzilhada" && !dark -> Watch("A ronda de Corvalto",
            "Uma patrulha compara a fumaça da montanha com o desenho do dia anterior.", "Consultar o diário da ronda",
            "As colunas de fumaça estão mais próximas. O ritual avança. A capitã deixou uma rota marcada no mapa.")
        sceneId == "c1_largo" && dark -> Watch("A volta do coreto",
            "Um sonâmbulo caminha em círculos. A sombra dele sempre termina a volta primeiro.", "Contar os passos",
            "Na décima terceira passada, a sombra cruza a praça sozinha. Vocês reconhecem o ritmo do sino.")
        else -> null
    }
}

fun GameSession.observeWatch(scene: String) {
    val s = state
    val event = s.watch()?.takeIf { scene == s.sceneId && !s.activeCharacter.isDown }
        ?: throw RuleViolation("A oportunidade passou.")
    s.rewardLedger.add("watch/$scene")
    s.activeCharacter.add(Condition.AJUDADO)
    s.record(MemoryKind.CALENDAR, "watch", event.title, s.activeCharacter.id)
    engine.log(s, LogKind.NARRACAO, event.result, Source.ROTEIRO)
    engine.log(s, LogKind.RECOMPENSA, "${s.activeCharacter.name} recebeu ajuda. Vantagem no próximo teste ou ataque, sem acumular.")
    engine.advanceClock(s, 10)
    save()
}
