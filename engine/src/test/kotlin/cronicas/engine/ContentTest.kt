package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

/** Valida a aventura: referências, alcance de cenas e ausência de becos sem saída no grafo. */
class ContentTest {
    private val c = TestKit.content

    private fun effectsOf(o: Outcome?): List<Effect> = o?.effects.orEmpty().flatMap { if (it is Effect.If) listOf(it) + it.then + it.otherwise else listOf(it) }

    private fun allOutcomes(): List<Pair<String, Outcome>> =
        c.scenes.flatMap { sc -> sc.choices.flatMap { ch -> listOfNotNull(ch.success, ch.failure).map { "${sc.id}/${ch.id}" to it } } } +
            c.encounters.flatMap { en -> en.outcomes.map { "${en.id}/${it.key}" to it.value } }

    @Test fun referenciasExistem() {
        for ((where, o) in allOutcomes()) {
            o.next?.let { assertTrue("$where -> cena $it", c.hasScene(it)) }
            o.combat?.let { c.encounter(it) }
            for (e in effectsOf(o)) checkEffect(where, e)
        }
        for (sc in c.scenes) {
            c.location(sc.location)
            sc.npcs.forEach { c.npc(it) }
            sc.onEnter.forEach { checkEffect(sc.id, it) }
            sc.choices.forEach { ch -> ch.combat?.let { c.encounter(it) } }
            assertTrue("${sc.id} sem escolhas e não é final", sc.ending || sc.choices.isNotEmpty())
        }
        for (en in c.encounters) {
            en.spawns.forEach { c.enemy(it.enemyId) }
            assertTrue("${en.id} precisa de inimigo para 1 jogador", en.spawns.any { it.minParty == 1 })
            for (o in CombatOutcome.entries) {
                if (o == CombatOutcome.RENDICAO && !en.canSurrender) continue
                if (o == CombatOutcome.FUGA && !en.canFlee) continue
                if (o == CombatOutcome.NEGOCIACAO && en.negotiation == null) continue
                assertNotNull("${en.id} sem desfecho para $o", en.outcomes[o])
            }
        }
        for (n in c.npcs) n.topics.forEach { t -> t.clue?.let { c.clue(it) } }
        for (e in c.endings) assertTrue(c.hasScene(e.id))
    }

    private fun checkEffect(where: String, e: Effect) {
        when (e) {
            is Effect.AddClue -> c.clue(e.id)
            is Effect.GiveItem -> Rules.item(e.id)
            is Effect.TakeItem -> Rules.item(e.id)
            is Effect.Quest -> c.quest(e.id)
            is Effect.Reveal -> c.location(e.locationId)
            is Effect.Milestone -> c.milestone(e.id)
            is Effect.Meet -> c.npc(e.npcId)
            is Effect.If -> (e.then + e.otherwise).forEach { checkEffect(where, it) }
            else -> {}
        }
    }

    /** Arestas do grafo de cenas: para onde cada cena pode levar (ignorando requisitos). */
    private fun edges(): Map<String, Set<String>> = c.scenes.associate { sc ->
        sc.id to sc.choices.flatMap { ch ->
            val outs = listOfNotNull(ch.success, ch.failure) + listOfNotNull(ch.combat).flatMap { c.encounter(it).outcomes.values }
            val viaCombat = outs.mapNotNull { it.combat }.flatMap { c.encounter(it).outcomes.values }
            (outs + viaCombat).map { it.next ?: sc.id }
        }.toSet()
    }

    @Test fun todasAsCenasAlcancaveisEDesembocamEmFinal() {
        val g = edges()
        val reach = mutableSetOf(c.startScene)
        val q = ArrayDeque(listOf(c.startScene))
        while (q.isNotEmpty()) for (n in g[q.removeFirst()].orEmpty()) if (reach.add(n)) q.add(n)
        val unreachable = c.scenes.map { it.id }.filter { it !in reach }
        assertTrue("Cenas inalcançáveis: $unreachable", unreachable.isEmpty())
        val endings = c.scenes.filter { it.ending }.map { it.id }.toSet()
        for (sc in c.scenes) {
            val seen = mutableSetOf(sc.id); val qq = ArrayDeque(listOf(sc.id))
            var found = sc.id in endings
            while (qq.isNotEmpty() && !found) for (n in g[qq.removeFirst()].orEmpty()) { if (n in endings) found = true; if (seen.add(n)) qq.add(n) }
            assertTrue("${sc.id} não leva a nenhum final", found)
        }
    }

    @Test fun cincoFinaisDistintos() {
        assertEquals(5, c.endings.size)
        assertEquals(3, c.scenes.map { it.act }.distinct().size)
    }
}
