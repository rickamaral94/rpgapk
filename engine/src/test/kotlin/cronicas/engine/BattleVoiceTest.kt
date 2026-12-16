package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class BattleVoiceTest {
    @Test fun ataquesNarradosEmCadaAventura() {
        for (content in TestKit.all) {
            val game = TestKit.newSession(content = content, seed = 42)
            val state = game.state
            val combat = game.engine.combat
            combat.start(state, content.encounters.first().id, mutableListOf())
            val cs = state.combat!!
            val hero = combat.currentCharacter(state)!!
            val enemy = cs.enemies.first { it.active }
            cs.zones[hero.id] = Zone.PERTO
            enemy.zone = Zone.PERTO
            game.combatAct(CombatAction.Attack(enemy.uid), listOf(20, 20, 20, 20))
            val copy = state.deepCopy()
            val lines = copy.log.filter { it.id > cs.actionStart }.mapNotNull { it.commentary }
            assertTrue(content.title, lines.any { hero.name in it && enemy.name in it && "crítico" in it })
        }
    }

    @Test fun falhaNaoNarraDano() {
        val roll = DiceEvent(1, "Lia", "Ataque", listOf(1), 1, 5, 12, false, DiceKind.ATAQUE, fumble = true)
        val line = roll.describeStrike("Guarda", "Espada", false)
        assertTrue("erro" in line)
        assertFalse("cai" in line)
    }
}
