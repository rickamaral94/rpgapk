package cronicas.engine

import cronicas.engine.campaign.Campaigns
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Simulação em massa (2.0.8.6): partidas completas sem IA, com jogador simulado
 * em três políticas (aleatória, cautelosa, gananciosa), grupos de 1 a 4 e
 * pregens rodando para cobrir as classes. Determinística por seed.
 *
 * O relatório completo vai para stdout (visível no log do CI). As asserções
 * guardam invariantes de balanceamento: conclusão mínima por jornada e solo,
 * todos os finais alcançáveis, sem beco sem saída em massa.
 */
enum class SimPolicy { ALEATORIA, CAUTELOSA, GANANCIOSA }

data class SimResult(
    val contentId: String,
    val policy: SimPolicy,
    val partySize: Int,
    val endingId: String?,
    val steps: Int,
    val deadEnd: Boolean,
    val downAtEnd: Int,
    val partyAtEnd: Int,
    val gold: Int,
    val xp: Int,
    val level: Int,
    val scenesVisited: Set<String>,
    val choicesTaken: Set<String>,
    val classes: List<String>,
    // 2.1.0: medição das investigações e do relógio de pressão (descoberta, não só guarda)
    val flags: Set<String> = emptySet(),
    val clues: Set<String> = emptySet(),
    val pressure: Int = 0,
) {
    /** Investigações da Brisaleira I efetivamente abertas nesta partida. */
    val investigations: Int get() = listOf("a1_estivador", "a1_livros", "a1_noite", "a2_nomes").count { it in scenesVisited }
    /** Investigações da Coroa de Brasa (2.2.0) efetivamente abertas nesta partida. */
    val coroaInvestigations: Int get() = listOf("c1_cemiterio", "c1_elinor", "c2_mensageiro", "c2_guarda_sul", "c2_promessa").count { it in scenesVisited }
    /** Investigações da Brisaleira II (2.3.0) efetivamente abertas nesta partida. */
    val brisa2Investigations: Int get() = listOf("b1_mergulhadores", "b2_sino_engenharia", "b2_ossos", "b2_carta_regia", "b2_divida_sal").count { it in scenesVisited }
}

object Simulation {
    /** Partidas por jornada na rodada completa (divididas entre políticas e tamanhos de grupo). */
    const val GAMES_PER_CAMPAIGN = 1000

    fun runCampaign(content: CampaignContent, games: Int = GAMES_PER_CAMPAIGN, seedBase: Long = 2086): List<SimResult> {
        val out = mutableListOf<SimResult>()
        for (i in 0 until games) {
            val policy = SimPolicy.values()[i % SimPolicy.values().size]
            val partySize = 1 + (i / SimPolicy.values().size) % 4
            out += playOne(content, policy, partySize, seedBase + i * 7919L, pregenOffset = i)
        }
        return out
    }

    fun playOne(content: CampaignContent, policy: SimPolicy, partySize: Int, seed: Long, pregenOffset: Int = 0): SimResult {
        val party = (0 until partySize).map { k ->
            CharacterDraft.pregen(pregenOffset + k, "Jogador ${k + 1}", content)
                .build(solo = partySize == 1, id = "pc$k")
        }
        val engine = GameEngine(content, DefaultRng(seed))
        val master = GuidedMaster()
        val (state, ev) = engine.newCampaign("Simulação", party, master.mode, id = "sim-$seed")
        val session = GameSession(engine, state, master) { }
        session.start(ev)
        if (state.prologuePending) session.beginJourney()
        val player = SimPlayer(session, policy, Random(seed xor 0x5DEECE66DL))
        var deadEnd = false
        try {
            player.play()
        } catch (e: IllegalStateException) {
            deadEnd = true
        }
        return SimResult(
            contentId = content.id,
            policy = policy,
            partySize = partySize,
            endingId = state.endingId,
            steps = player.steps,
            deadEnd = deadEnd,
            downAtEnd = state.characters.count { it.isDown },
            partyAtEnd = state.characters.size,
            gold = state.characters.sumOf { it.gold },
            xp = state.characters.maxOfOrNull { it.xp } ?: 0,
            level = state.characters.maxOfOrNull { it.level } ?: 1,
            scenesVisited = player.scenesSeen.toSet(),
            choicesTaken = player.choicesTaken.toSet(),
            classes = party.map { it.clazz },
            flags = state.flags.filterValues { it > 0 }.keys.toSet(),
            clues = state.clues.toSet(),
            pressure = state.pressure.values.maxOrNull() ?: 0,
        )
    }

    fun report(content: CampaignContent, results: List<SimResult>): String = buildString {
        val done = results.filter { it.endingId != null }
        appendLine("== ${content.id} (${content.title}): ${results.size} partidas, conclusão ${done.size * 100 / results.size}%")
        for (p in SimPolicy.values()) {
            val r = results.filter { it.policy == p }
            appendLine("  $p: conclusão ${r.count { it.endingId != null } * 100 / r.size}%")
        }
        for (n in 1..4) {
            val r = results.filter { it.partySize == n }
            if (r.isNotEmpty()) appendLine("  grupo $n: conclusão ${r.count { it.endingId != null } * 100 / r.size}%")
        }
        appendLine("  finais: " + content.endings.joinToString { e -> "${e.id}=${done.count { it.endingId == e.id }}" })
        appendLine("  becos sem saída: ${results.count { it.deadEnd }}, sem final (loop/limite): ${results.count { it.endingId == null && !it.deadEnd }}")
        appendLine("  caídos no fim: ${results.sumOf { it.downAtEnd }}/${results.sumOf { it.partyAtEnd }} personagens")
        if (done.isNotEmpty()) {
            appendLine("  ouro médio no final: ${done.sumOf { it.gold } / done.size}, XP médio (maior da mesa): ${done.sumOf { it.xp } / done.size}, nível médio: ${done.sumOf { it.level } * 10 / done.size / 10.0}, nível máximo em ${done.count { it.level >= content.maxLevel }} partidas, compras em ${results.count { r -> r.choicesTaken.any { it.contains("/comprar_") } }} partidas")
            appendLine("  passos médios: ${done.sumOf { it.steps } / done.size}")
        }
        val visited = results.flatMap { it.scenesVisited }.toSet()
        val unvisited = content.scenes.map { it.id }.filter { it !in visited }
        appendLine("  cenas nunca visitadas (${unvisited.size}/${content.scenes.size}): $unvisited")
        val taken = results.flatMap { it.choicesTaken }.toSet()
        val allChoices = content.scenes.flatMap { sc -> sc.choices.map { "${sc.id}/${it.id}" } }
        val untaken = allChoices.filter { it !in taken }
        appendLine("  escolhas nunca tomadas (${untaken.size}/${allChoices.size}): $untaken")
        if (content.id == "luz_de_brisaleira") {
            fun pct(n: Int) = if (results.isEmpty()) 0 else n * 100 / results.size
            appendLine("  investigações (2.1.0): média ${results.sumOf { it.investigations } * 10 / results.size / 10.0} por partida; " +
                (0..4).joinToString { k -> "$k=${pct(results.count { it.investigations == k })}%" })
            for ((cena, nome) in listOf("a1_estivador" to "gaivota", "a1_livros" to "divida", "a1_noite" to "noite", "a2_nomes" to "nomes"))
                appendLine("    $nome: aberta em ${pct(results.count { cena in it.scenesVisited })}% das partidas")
            appendLine("  bifurcações: isca=${pct(results.count { "isca_do_consorcio" in it.clues })}% " +
                "quina_exposto=${pct(results.count { "quina_exposto" in it.flags })}% " +
                "estivador_ameacado=${pct(results.count { "estivador_ameacado" in it.flags })}% " +
                "contrato_fraude=${pct(results.count { "contrato_fraude" in it.flags })}% " +
                "divida_silencio=${pct(results.count { "divida_silencio" in it.flags })}% " +
                "ordem_rosa=${pct(results.count { "ordem_rosa" in it.clues })}% " +
                "rosa_fechada=${pct(results.count { "rosa_fechada" in it.flags })}% " +
                "nomes=${pct(results.count { "nomes_afogados" in it.clues })}% " +
                "pacto_fragil=${pct(results.count { "pacto_fragil" in it.flags })}% " +
                "guiado_bruma=${pct(results.count { "guiado_bruma" in it.flags })}%")
            appendLine("  relógio: pressão final média ${results.sumOf { it.pressure } * 10 / results.size / 10.0}/6; " +
                (0..6).joinToString { k -> "$k=${pct(results.count { it.pressure == k })}%" } +
                "; marcos ronda=${pct(results.count { "mare_ronda" in it.flags })}% cofre=${pct(results.count { "mare_cofre" in it.flags })}% quina_primeiro=${pct(results.count { "mare_quina_primeiro" in it.flags })}%")
            for (k in 0..4) {
                val r = results.filter { it.investigations == k }
                if (r.isNotEmpty()) appendLine("    com $k investigações (${r.size} partidas): conclusão ${r.count { it.endingId != null } * 100 / r.size}%, " +
                    "finais " + content.endings.joinToString { e -> "${e.id}=${r.count { it.endingId == e.id }}" })
            }
        }
        if (content.id == "coroa_de_brasa") {
            fun pct(n: Int) = if (results.isEmpty()) 0 else n * 100 / results.size
            appendLine("  investigações (2.2.0): média ${results.sumOf { it.coroaInvestigations } * 10 / results.size / 10.0} por partida; " +
                (0..5).joinToString { k -> "$k=${pct(results.count { it.coroaInvestigations == k })}%" })
            for ((cena, nome) in listOf("c1_cemiterio" to "cemiterio", "c1_elinor" to "elinor", "c2_mensageiro" to "mensageiro", "c2_guarda_sul" to "guarda_sul", "c2_promessa" to "promessa"))
                appendLine("    $nome: aberta em ${pct(results.count { cena in it.scenesVisited })}% das partidas")
            appendLine("  bifurcações: aldeao_exposto=${pct(results.count { "aldeao_exposto" in it.flags })}% " +
                "circulo_destruido=${pct(results.count { "circulo_destruido" in it.flags })}% " +
                "seguiu_mensageiro=${pct(results.count { "seguiu_mensageiro" in it.flags })}% " +
                "mensageiro_capturado=${pct(results.count { "mensageiro_capturado" in it.flags })}% " +
                "carta_falsa=${pct(results.count { "carta_falsa" in it.flags })}% " +
                "blefe_descoberto=${pct(results.count { "blefe_descoberto" in it.flags })}% " +
                "mensageiro_morto=${pct(results.count { "mensageiro_morto" in it.flags })}% " +
                "guarda_sul_voltou=${pct(results.count { "guarda_sul_voltou" in it.flags })}% " +
                "promessa_ratificada=${pct(results.count { "promessa_ratificada" in it.flags })}% " +
                "promessa_escondida=${pct(results.count { "promessa_escondida" in it.flags })}% " +
                "promessa_recusada=${pct(results.count { "promessa_recusada" in it.flags })}% " +
                "hugo_defensor=${pct(results.count { "hugo_defensor" in it.flags })}% " +
                "acusacao_sem_prova=${pct(results.count { "acusacao_sem_prova" in it.flags })}% " +
                "cripta_fechada=${pct(results.count { "cripta_fechada" in it.flags })}% " +
                "nome_morvan_cedo=${pct(results.count { "elinor_testemunha" in it.clues })}%")
            appendLine("  relógio: pressão final média ${results.sumOf { it.pressure } * 10 / results.size / 10.0}/6; " +
                (0..7).joinToString { k -> "$k=${pct(results.count { it.pressure == k })}%" } +
                "; marcos corvos=${pct(results.count { "lua_corvos" in it.flags })}% velas=${pct(results.count { "lua_velas_portao" in it.flags })}% ritual=${pct(results.count { "lua_ritual_pronto" in it.flags })}%")
            for ((faixa, r) in listOf("pouco (0-1)" to results.filter { it.coroaInvestigations <= 1 },
                "médio (2-3)" to results.filter { it.coroaInvestigations in 2..3 },
                "tudo (4-5)" to results.filter { it.coroaInvestigations >= 4 })) {
                if (r.isNotEmpty()) appendLine("    investiga $faixa (${r.size} partidas): conclusão ${r.count { it.endingId != null } * 100 / r.size}%, " +
                    "finais " + content.endings.joinToString { e -> "${e.id}=${r.count { it.endingId == e.id } }" })
            }
            for (k in 0..5) {
                val r = results.filter { it.coroaInvestigations == k }
                if (r.isNotEmpty()) appendLine("    com $k investigações (${r.size} partidas): conclusão ${r.count { it.endingId != null } * 100 / r.size}%, " +
                    "finais " + content.endings.joinToString { e -> "${e.id}=${r.count { it.endingId == e.id } }" })
            }
        }
        if (content.id == "luz_de_brisaleira_2") {
            fun pct(n: Int) = if (results.isEmpty()) 0 else n * 100 / results.size
            appendLine("  investigações (2.3.0): média ${results.sumOf { it.brisa2Investigations } * 10 / results.size / 10.0} por partida; " +
                (0..5).joinToString { k -> "$k=${pct(results.count { it.brisa2Investigations == k })}%" })
            for ((cena, nome) in listOf("b1_mergulhadores" to "mergulhadores", "b2_sino_engenharia" to "engenharia", "b2_ossos" to "ossos", "b2_carta_regia" to "carta_regia", "b2_divida_sal" to "divida_sal"))
                appendLine("    $nome: aberta em ${pct(results.count { cena in it.scenesVisited })}% das partidas")
            appendLine("  bifurcações: prova_mergulhadores=${pct(results.count { "prova_mergulhadores" in it.flags })}% " +
                "medo_do_casco=${pct(results.count { "medo_do_casco" in it.flags })}% " +
                "nome_morto=${pct(results.count { "nome_morto" in it.flags })}% " +
                "corrente_lenta=${pct(results.count { "corrente_lenta" in it.flags })}% " +
                "sino_gritou=${pct(results.count { "sino_gritou" in it.flags })}% " +
                "ossos_devolvidos=${pct(results.count { "ossos_devolvidos" in it.flags })}% " +
                "ossos_moeda=${pct(results.count { "ossos_moeda" in it.flags })}% " +
                "recife_rompeu=${pct(results.count { "recife_rompeu" in it.flags })}% " +
                "tome_estrada=${pct(results.count { "tome_estrada" in it.flags })}% " +
                "oficial_chega=${pct(results.count { "oficial_chega" in it.flags })}% " +
                "salgadeiras=${pct(results.count { "salgadeiras_aliadas" in it.flags })}% " +
                "grupo_comprado=${pct(results.count { "grupo_comprado" in it.flags })}% " +
                "nome_limpo=${pct(results.count { "nome_limpo" in it.flags })}% " +
                "carta_perdida_mar=${pct(results.count { "carta_perdida_mar" in it.flags })}%")
            appendLine("  relógio: pressão final média ${results.sumOf { it.pressure } * 10 / results.size / 10.0}/6; " +
                (0..7).joinToString { k -> "$k=${pct(results.count { it.pressure == k })}%" } +
                "; marcos casco=${pct(results.count { "casco_reforcado" in it.flags })}% guarda=${pct(results.count { "guarda_dobrada" in it.flags })}% queima=${pct(results.count { "queima_preparada" in it.flags })}%")
            for ((faixa, r) in listOf("pouco (0-1)" to results.filter { it.brisa2Investigations <= 1 },
                "médio (2-3)" to results.filter { it.brisa2Investigations in 2..3 },
                "tudo (4-5)" to results.filter { it.brisa2Investigations >= 4 })) {
                if (r.isNotEmpty()) appendLine("    investiga $faixa (${r.size} partidas): conclusão ${r.count { it.endingId != null } * 100 / r.size}%, " +
                    "finais " + content.endings.joinToString { e -> "${e.id}=${r.count { it.endingId == e.id } }" })
            }
            for (k in 0..5) {
                val r = results.filter { it.brisa2Investigations == k }
                if (r.isNotEmpty()) appendLine("    com $k investigações (${r.size} partidas): conclusão ${r.count { it.endingId != null } * 100 / r.size}%, " +
                    "finais " + content.endings.joinToString { e -> "${e.id}=${r.count { it.endingId == e.id } }" })
            }
        }
        val byClass = results.flatMap { r -> r.classes.map { it to r } }.groupBy({ it.first }, { it.second })
        for ((clazz, rs) in byClass.toSortedMap()) {
            appendLine("  classe $clazz: ${rs.size} mesas, conclusão ${rs.count { it.endingId != null } * 100 / rs.size}%")
        }
    }
}

/** Jogador simulado: conversa nos tópicos disponíveis e escolhe conforme a política. Combate igual ao Bot. */
class SimPlayer(
    private val session: GameSession,
    private val policy: SimPolicy,
    private val random: Random,
) {
    var steps = 0
        private set
    val scenesSeen = mutableListOf<String>()
    val choicesTaken = mutableListOf<String>()
    private val talked = mutableSetOf<String>()
    private val moveCount = mutableMapOf<String, Int>()
    private var combatActions = 0

    private val s get() = session.state
    private val e get() = session.engine

    fun play(maxSteps: Int = 3000) {
        while (s.phase != Phase.FIM && steps < maxSteps) {
            steps++
            when (s.phase) {
                Phase.TESTE_PENDENTE -> session.roll()
                Phase.COMBATE -> combatStep()
                Phase.CENA -> sceneStep()
                Phase.FIM -> {}
            }
        }
    }

    private fun sceneStep() {
        val sc = s.sceneId
        if (scenesSeen.lastOrNull() != sc) scenesSeen += sc
        // Conversa uma vez em cada tópico disponível (pistas e relações), exceto na política aleatória, que sorteia.
        for (npc in e.npcsHere(s)) {
            val topic = e.availableTopics(s, npc).firstOrNull { "${npc.id}/${it.id}" !in talked } ?: continue
            if (policy == SimPolicy.ALEATORIA && random.nextBoolean()) continue
            talked += "${npc.id}/${topic.id}"
            session.talkTopic(npc.id, topic.id)
            return
        }
        val views = e.choiceViews(s).filter { it.available }
        check(views.isNotEmpty()) { "Beco sem saída na cena $sc" }
        val usable = views.filter { it.choice.kind != ChoiceKind.MOVER || (moveCount["$sc/${it.choice.id}"] ?: 0) < 2 }
            .ifEmpty { views }
        val pick = when (policy) {
            SimPolicy.ALEATORIA -> usable[random.nextInt(usable.size)]
            SimPolicy.CAUTELOSA -> usable.maxByOrNull { cautiousScore(it.choice) + random.nextDouble() }!!
            SimPolicy.GANANCIOSA -> usable.maxByOrNull { greedyScore(it.choice) + random.nextDouble() }!!
        }
        if (pick.choice.kind == ChoiceKind.MOVER) {
            moveCount["$sc/${pick.choice.id}"] = (moveCount["$sc/${pick.choice.id}"] ?: 0) + 1
        }
        choicesTaken += "$sc/${pick.choice.id}"
        session.choose(pick.choice.id)
    }

    private fun effectScore(effects: List<Effect>): Double = effects.sumOf { ef ->
        when (ef) {
            is Effect.Gold -> ef.amount / 10.0
            is Effect.Xp -> ef.amount / 10.0
            is Effect.GiveItem -> 5.0
            is Effect.AddClue -> 3.0
            is Effect.Damage -> -5.0
            is Effect.Heal -> 2.0
            is Effect.If -> effectScore(ef.then)
            else -> 0.0
        }
    }

    private fun greedyScore(c: Choice): Double {
        var score = effectScore(c.success.effects)
        score += when (c.kind) {
            ChoiceKind.LUTAR -> 6.0
            ChoiceKind.ARRISCAR -> 4.0
            ChoiceKind.INVESTIGAR -> 2.0
            ChoiceKind.DECIDIR -> 1.0
            ChoiceKind.DESCANSAR -> -2.0
            ChoiceKind.MOVER -> if (c.id == "voltar") -3.0 else 0.5
            else -> 0.0
        }
        if (c.check != null) score -= (c.check.dc - 10) * 0.2
        return score
    }

    private fun cautiousScore(c: Choice): Double {
        var score = effectScore(c.success.effects) * 0.3
        score += when (c.kind) {
            ChoiceKind.DESCANSAR -> 8.0
            ChoiceKind.INVESTIGAR, ChoiceKind.CONVERSAR -> 4.0
            ChoiceKind.FURTIVO -> 2.0
            ChoiceKind.DECIDIR -> 1.0
            ChoiceKind.MOVER -> if (c.id == "voltar") -3.0 else 0.5
            ChoiceKind.ARRISCAR -> -6.0
            ChoiceKind.LUTAR -> -8.0
        }
        if (c.check != null) score -= (c.check.dc - 10) * 0.5
        // Grupo machucado procura descanso com mais vontade.
        if (s.characters.any { it.hp * 2 < it.maxHp } && c.kind == ChoiceKind.DESCANSAR) score += 6.0
        return score
    }

    private fun combatStep() {
        val cs = s.combat!!
        if (cs.outcome != null) { combatActions = 0; session.finishCombat(); return }
        val c = e.combat.currentCharacter(s) ?: error("sem personagem na vez")
        combatActions++
        if (combatActions > 400) {
            act(CombatAction.Flee)
            if (s.combat?.outcome == null) act(CombatAction.Surrender)
            return
        }
        // Cauteloso tenta fugir quando o grupo está muito machucado.
        if (policy == SimPolicy.CAUTELOSA && s.characters.all { it.hp * 3 < it.maxHp } && combatActions == 1) {
            act(CombatAction.Flee)
            if (s.combat?.outcome != null) return
        }
        val enemy = cs.enemies.firstOrNull { it.active } ?: return
        val down = s.characters.firstOrNull { it.isDown }
        val abil = Calc.abilities(c).map { it.id }.toSet()
        try {
            when {
                down != null && "toque_restaurador" in abil && (c.resources[Resource.GRACA] ?: 0) > 0 && !cs.acted ->
                    act(CombatAction.UseAbility("toque_restaurador", listOf(down.id)))
                (c.clazz == "arcanista" || c.clazz == "mago") && !cs.acted ->
                    act(CombatAction.UseAbility("dardo_arcano", listOf(enemy.uid)))
                c.clazz == "feiticeiro" && !cs.acted ->
                    act(CombatAction.UseAbility("raio_de_fogo", listOf(enemy.uid)))
                else -> {
                    val w = Rules.item(c.weapon)
                    if (w.arma == WeaponKind.CORPO && !cs.moved &&
                        (e.combat.zoneOf(cs, c) != Zone.PERTO || cs.enemies.none { it.active && it.zone == Zone.PERTO })
                    ) act(CombatAction.Move(Zone.PERTO, enemy.uid))
                    if (s.combat?.outcome == null && !cs.acted) {
                        val target = cs.enemies.firstOrNull {
                            it.active && e.combat.planWeaponAttack(s, c, it.uid, null).error == null
                        }
                        if (target != null) act(CombatAction.Attack(target.uid))
                    }
                }
            }
        } catch (ex: RuleViolation) {
            // Ação recusada pelas regras: encerra o turno abaixo.
        }
        if (s.combat != null && s.combat!!.outcome == null && e.combat.currentCharacter(s)?.id == c.id) {
            act(CombatAction.EndTurn)
        }
    }

    private fun act(a: CombatAction) {
        session.combatAct(a)
    }
}

class SimulationTest {
    @Test fun simulacaoEmMassa() {
        for (content in Campaigns.all) {
            val results = Simulation.runCampaign(content)
            println(Simulation.report(content, results))
            val done = results.count { it.endingId != null }
            assertTrue("${content.id}: conclusão $done/${results.size} abaixo de 70%",
                done * 100 >= results.size * 70)
            val solo = results.filter { it.partySize == 1 }
            val soloDone = solo.count { it.endingId != null }
            assertTrue("${content.id}: conclusão solo $soloDone/${solo.size} abaixo de 50%",
                soloDone * 100 >= solo.size * 50)
            for (ending in content.endings) {
                assertTrue("${content.id}: final ${ending.id} nunca alcançado em ${results.size} partidas",
                    results.any { it.endingId == ending.id })
            }
            assertTrue("${content.id}: becos sem saída demais: ${results.count { it.deadEnd }}",
                results.count { it.deadEnd } * 100 <= results.size * 2)
            // 2.0.8.6: progressão e economia — nível médio perto do teto, teto alcançável
            // e sumidouro de ouro (lojas) usado numa fração relevante das partidas.
            val doneResults = results.filter { it.endingId != null }
            val avgLevel10 = doneResults.sumOf { it.level } * 10 / doneResults.size
            val minAvg10 = if (content.maxLevel > Rules.MAX_LEVEL) 58 else 38
            assertTrue("${content.id}: nível médio ${avgLevel10 / 10.0} abaixo de ${minAvg10 / 10.0}",
                avgLevel10 >= minAvg10)
            assertTrue("${content.id}: nível máximo nunca alcançado",
                doneResults.any { it.level >= content.maxLevel })
            if (content.id == "luz_de_brisaleira") {
                // 2.1.0: investigações são descobertas de verdade, não conteúdo morto;
                // o relógio pressiona sem derrubar a conclusão de quem investiga pouco.
                val comInvestigacao = results.count { it.investigations >= 1 }
                assertTrue("brisaleira: só $comInvestigacao/${results.size} partidas abriram alguma investigação",
                    comInvestigacao * 100 >= results.size * 20)
                for (cena in listOf("a1_estivador", "a1_livros", "a1_noite", "a2_nomes")) {
                    val n = results.count { cena in it.scenesVisited }
                    assertTrue("brisaleira: investigação $cena aberta em só $n/${results.size} partidas",
                        n * 100 >= results.size * 3)
                }
                val poucas = results.filter { it.investigations <= 1 }
                if (poucas.size >= 50) {
                    val donePoucas = poucas.count { it.endingId != null }
                    assertTrue("brisaleira: quem investiga pouco conclui só $donePoucas/${poucas.size}",
                        donePoucas * 100 >= poucas.size * 60)
                }
                val relogioCheio = results.count { it.pressure >= 6 }
                assertTrue("brisaleira: relógio esgotado em $relogioCheio/${results.size} partidas (pressão demais)",
                    relogioCheio * 100 <= results.size * 80)
            }
            if (content.id == "coroa_de_brasa") {
                // 2.2.0: investigações são descobertas de verdade, não conteúdo morto;
                // o relógio pressiona sem derrubar a conclusão de quem investiga pouco.
                val comInvestigacao = results.count { it.coroaInvestigations >= 1 }
                assertTrue("coroa: só $comInvestigacao/${results.size} partidas abriram alguma investigação",
                    comInvestigacao * 100 >= results.size * 20)
                for (cena in listOf("c1_cemiterio", "c1_elinor", "c2_mensageiro", "c2_guarda_sul", "c2_promessa")) {
                    val n = results.count { cena in it.scenesVisited }
                    assertTrue("coroa: investigação $cena aberta em só $n/${results.size} partidas",
                        n * 100 >= results.size * 3)
                }
                val poucas = results.filter { it.coroaInvestigations <= 1 }
                if (poucas.size >= 50) {
                    val donePoucas = poucas.count { it.endingId != null }
                    assertTrue("coroa: quem investiga pouco conclui só $donePoucas/${poucas.size}",
                        donePoucas * 100 >= poucas.size * 60)
                }
                val relogioCheio = results.count { it.pressure >= 6 }
                assertTrue("coroa: relógio esgotado em $relogioCheio/${results.size} partidas (pressão demais)",
                    relogioCheio * 100 <= results.size * 80)
            }
            if (content.id == "luz_de_brisaleira_2") {
                // 2.3.0: investigações são descobertas de verdade, não conteúdo morto;
                // o relógio pressiona sem derrubar a conclusão de quem investiga pouco.
                val comInvestigacao = results.count { it.brisa2Investigations >= 1 }
                assertTrue("brisaleira2: só $comInvestigacao/${results.size} partidas abriram alguma investigação",
                    comInvestigacao * 100 >= results.size * 20)
                for (cena in listOf("b1_mergulhadores", "b2_sino_engenharia", "b2_ossos", "b2_carta_regia", "b2_divida_sal")) {
                    val n = results.count { cena in it.scenesVisited }
                    assertTrue("brisaleira2: investigação $cena aberta em só $n/${results.size} partidas",
                        n * 100 >= results.size * 3)
                }
                val poucas = results.filter { it.brisa2Investigations <= 1 }
                if (poucas.size >= 50) {
                    val donePoucas = poucas.count { it.endingId != null }
                    assertTrue("brisaleira2: quem investiga pouco conclui só $donePoucas/${poucas.size}",
                        donePoucas * 100 >= poucas.size * 60)
                }
                val relogioCheio = results.count { it.pressure >= 6 }
                assertTrue("brisaleira2: relógio esgotado em $relogioCheio/${results.size} partidas (pressão demais)",
                    relogioCheio * 100 <= results.size * 80)
            }
            val purchases = results.count { r -> r.choicesTaken.any { it.contains("/comprar_") } }
            assertTrue("${content.id}: lojas usadas em só $purchases/${results.size} partidas",
                purchases * 100 >= results.size * 10)
        }
    }
}
