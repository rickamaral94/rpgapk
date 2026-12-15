package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

/** Valida todas as aventuras: referências, alcance de cenas e ausência de becos sem saída no grafo. */
class ContentTest {
    private var c: CampaignContent = TestKit.content

    private fun forEachCampaign(block: () -> Unit) {
        for (camp in TestKit.all) {
            c = camp
            try { block() } catch (e: AssertionError) { throw AssertionError("[${camp.id}] ${e.message}", e) }
        }
    }

    private fun effectsOf(o: Outcome?): List<Effect> = o?.effects.orEmpty().flatMap { if (it is Effect.If) listOf(it) + it.then + it.otherwise else listOf(it) }

    private fun allOutcomes(): List<Pair<String, Outcome>> =
        c.scenes.flatMap { sc -> sc.choices.flatMap { ch -> listOfNotNull(ch.success, ch.failure).map { "${sc.id}/${ch.id}" to it } } } +
            c.encounters.flatMap { en -> en.outcomes.map { "${en.id}/${it.key}" to it.value } }

    @Test fun referenciasExistem() = forEachCampaign {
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

    /** Toda imagem citada pelo conteúdo precisa existir em app/src/main/assets/img. */
    @Test fun imagensExistem() {
        val dir = listOf(java.io.File("../app/src/main/assets/img"), java.io.File("app/src/main/assets/img")).firstOrNull { it.isDirectory }
            ?: return // sem o módulo do app ao lado (por exemplo, motor isolado): nada a verificar
        val have = dir.list().orEmpty().map { it.substringBeforeLast('.') }.toSet()
        val missing = mutableListOf<String>()
        fun need(where: String, img: String) { if (img.isNotBlank() && img !in have) missing += "$where: $img" }
        Rules.portraits.forEach { need("Rules", it.first) }
        forEachCampaign {
            need(c.id, c.coverImage); need(c.id, c.mapImage)
            c.scenes.forEach { need(it.id, it.image) }
            c.enemies.forEach { need(it.id, it.image); need(it.id, it.journalImage) }
            c.encounters.forEach { need(it.id, it.image) }
            c.npcs.forEach { need(it.id, it.portrait) }
            c.endings.forEach { need(it.id, it.image) }
            c.portraits.forEach { need(c.id, it.first) }
            c.pregens.forEach { need(it.name, it.portrait) }
            c.classPortraits.forEach { (cl, p) -> need(cl, p.female); need(cl, p.male) }
        }
        assertTrue("Imagens ausentes: $missing", missing.isEmpty())
    }

    /** Toda trilha citada existe em assets/audio/musica, e os mapas de música só citam locais, cenas e encontros reais. */
    @Test fun musicasExistem() {
        val dir = listOf(java.io.File("../app/src/main/assets/audio/musica"), java.io.File("app/src/main/assets/audio/musica")).firstOrNull { it.isDirectory }
            ?: return
        val have = dir.list().orEmpty().map { it.substringBeforeLast('.') }.toSet()
        for (t in listOf("final", "combate", "vila")) assertTrue("trilha padrão $t", t in have)
        forEachCampaign {
            c.locationMusic.forEach { (k, v) -> c.location(k); assertTrue("$k -> $v", v in have) }
            c.sceneMusic.forEach { (k, v) -> assertTrue("cena $k", c.hasScene(k)); assertTrue("$k -> $v", v in have) }
            c.encounterMusic.forEach { (k, v) -> c.encounter(k); assertTrue("$k -> $v", v in have) }
            for (l in c.locations) assertTrue("local ${l.id} sem trilha", l.id in c.locationMusic)
            for (t in listOf(c.finalTrack, c.combatTrack, c.defaultTrack)) assertTrue("trilha da aventura $t", t in have)
        }
        val sfx = java.io.File(dir.parentFile, "sfx").list().orEmpty().map { it.substringBeforeLast('.') }.toSet()
        forEachCampaign {
            c.sceneSfx.forEach { (k, v) -> assertTrue("cena $k", c.hasScene(k)); assertTrue("efeito $k -> $v", v in sfx) }
            c.ambientSfx.forEach { assertTrue("efeito de ambiente $it", it in sfx) }
        }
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

    @Test fun todasAsCenasAlcancaveisEDesembocamEmFinal() = forEachCampaign {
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

    @Test fun cincoFinaisDistintos() = forEachCampaign {
        assertEquals(5, c.endings.size)
        assertEquals(3, c.scenes.map { it.act }.distinct().size)
    }

    @Test fun aventurasTemIdsUnicosEPersonagensProntosValidos() {
        assertEquals(TestKit.all.size, TestKit.all.map { it.id }.toSet().size)
        for (camp in TestKit.all) {
            assertTrue(camp.id, camp.pregens.size >= 4)
            for (p in camp.pregens) {
                assertTrue("${camp.id}: ${p.clazz}", p.clazz in camp.classIds)
                assertTrue("${camp.id}: ${p.origin}", p.origin in camp.originIds)
                assertTrue("${camp.id}: ${p.portrait}", camp.portraits.any { it.first == p.portrait })
            }
            assertTrue(camp.id, camp.coverImage.isNotBlank() && camp.mapImage.isNotBlank())
            // toda pista secreta existe
            camp.secretTerms.keys.forEach { camp.clue(it) }
            // personagens prontos constroem fichas válidas, em grupo e sozinhos
            for (n in 1..4) TestKit.party(n, camp).forEach { ch -> assertTrue(ch.hp > 0 && ch.maxHp == ch.hp) }
        }
    }

    @Test fun habilidadesDasClassesExistem() {
        for (cl in Rules.classes.values) {
            cl.habilidadesPorNivel.values.flatten().forEach { Rules.ability(it) }
            cl.magiasOpcoes.forEach { Rules.ability(it) }
            (cl.equipamento + cl.armaInicial + listOfNotNull(cl.armaduraInicial)).forEach { Rules.item(it) }
        }
        Rules.origins.values.forEach { o -> Rules.item(o.item) }
    }
}
