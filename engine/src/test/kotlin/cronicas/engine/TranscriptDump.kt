package cronicas.engine

import cronicas.engine.campaign.Campaigns
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Ferramenta de revisão (não é teste de regra): joga cada aventura no modo guiado e grava o diário como o jogador o lê,
 * com o menu de opções de cada cena e todas as conversas disponíveis. Serve para a revisão editorial dos textos.
 * Só roda com RPG_TRANSCRIPT=<pasta>.
 */
class TranscriptDump {
    @Test fun dump() {
        val dir = System.getenv("RPG_TRANSCRIPT").orEmpty()
        assumeTrue("defina RPG_TRANSCRIPT para gerar as transcrições", dir.isNotBlank())
        File(dir).mkdirs()
        for (c in Campaigns.all) for (seed in listOf(5L, 23L)) {
            File(dir, "${c.id}-$seed.md").writeText(play(c, seed))
        }
    }

    private fun play(c: CampaignContent, seed: Long): String {
        val out = StringBuilder()
        val s = TestKit.newSession(2, seed, content = c)
        val e = s.engine
        var printed = 0L
        var lastScene = ""
        val talked = mutableSetOf<String>()
        val moves = mutableMapOf<String, Int>()
        val rnd = kotlin.random.Random(seed)
        fun flush() {
            for (l in s.state.log.filter { it.id > printed }) {
                val who = l.speaker?.let { "$it: " } ?: ""
                out.append(when (l.kind) {
                    LogKind.NARRACAO -> "\n${l.text}\n"
                    LogKind.NPC -> "\n**${l.speaker}:** ${l.text}\n"
                    LogKind.JOGADOR -> "\n> ${l.text}\n"
                    LogKind.ROLAGEM -> "\n`[dado] ${l.text}`\n"
                    LogKind.COMBATE -> "`[combate] ${l.text}`\n"
                    LogKind.RECOMPENSA -> "`[ganho] ${l.text}`\n"
                    LogKind.SISTEMA -> "`[sistema] $who${l.text}`\n"
                    LogKind.VISAO -> "\n*[visão de ${l.speaker}] ${l.text}*\n"
                })
                printed = l.id
            }
        }
        val bot = Bot(s, random = null)
        var steps = 0
        while (s.state.phase != Phase.FIM && steps++ < 2500) {
            flush()
            when (s.state.phase) {
                Phase.TESTE_PENDENTE -> s.roll()
                Phase.COMBATE -> {
                    // combate: o bot resolve; só a narração e as linhas de combate entram na transcrição
                    val before = steps
                    val b = Bot(s)
                    runCatching { val m = Bot::class.java.getDeclaredMethod("combatStep"); m.isAccessible = true; m.invoke(b) }
                    if (steps == before) Unit
                }
                Phase.CENA -> {
                    val sc = e.scene(s.state)
                    if (sc.id != lastScene) {
                        lastScene = sc.id
                        out.append("\n\n## ${sc.title}  ·  `${sc.id}`\n")
                    }
                    // conversa: todos os assuntos de quem está aqui, uma vez
                    val talk = e.npcsHere(s.state).flatMap { n -> e.availableTopics(s.state, n).map { n to it } }
                        .firstOrNull { (n, t) -> "${n.id}/${t.id}" !in talked }
                    if (talk != null) { talked += "${talk.first.id}/${talk.second.id}"; s.talkTopic(talk.first.id, talk.second.id); continue }
                    val views = e.choiceViews(s.state)
                    out.append("\n*Opções:* " + views.joinToString(" | ") { v ->
                        v.choice.label + (if (v.choice.hint.isNotBlank()) " — _${v.choice.hint}_" else "") + (if (!v.available) " [${v.lockedReason}]" else "")
                    } + "\n")
                    val ok = views.filter { it.available }
                    val acts = ok.filter { it.choice.kind != ChoiceKind.MOVER && it.choice.kind != ChoiceKind.DESCANSAR }
                    val pick = acts.firstOrNull { it.choice.kind != ChoiceKind.LUTAR && it.choice.kind != ChoiceKind.DECIDIR && rnd.nextInt(4) != 0 }
                        ?: ok.filter { it.choice.kind == ChoiceKind.MOVER && (moves["${sc.id}/${it.choice.id}"] ?: 0) == 0 && it.choice.id != "voltar" }.randomOrNull(rnd)
                        ?: acts.firstOrNull()
                        ?: ok.filter { it.choice.kind == ChoiceKind.MOVER }.minByOrNull { moves["${sc.id}/${it.choice.id}"] ?: 0 }
                        ?: ok.first()
                    if (pick.choice.kind == ChoiceKind.MOVER) moves["${sc.id}/${pick.choice.id}"] = (moves["${sc.id}/${pick.choice.id}"] ?: 0) + 1
                    s.choose(pick.choice.id)
                }
                Phase.FIM -> {}
            }
        }
        flush()
        out.insert(0, "# ${c.title} (semente $seed): final ${s.state.endingId}, ${steps} passos\n")
        return out.toString()
    }
}
