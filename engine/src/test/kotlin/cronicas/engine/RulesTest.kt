package cronicas.engine

import org.junit.Assert.*
import org.junit.Test

class RulesTest {
    @Test fun modificadores() {
        assertEquals(-1, Rules.mod(8)); assertEquals(0, Rules.mod(10)); assertEquals(0, Rules.mod(11)); assertEquals(2, Rules.mod(15)); assertEquals(-1, Rules.mod(9))
    }

    @Test fun criacaoGuiadaEValidacao() {
        val d = CharacterDraft(playerName = "Ana", name = "Lira", clazz = "arcanista", origin = "erudito").also { it.applyClassDefaults() }
        assertTrue(d.validate().toString(), d.validate().isEmpty())
        val c = d.build(solo = false)
        assertEquals(16, c.attrs[Attr.INT]) // 15 + 1 da origem
        assertEquals(6 + Rules.mod(13), c.maxHp) // dado de vida 6 + VIG 13
        assertEquals(3, c.resources[Resource.FOCO])
        assertTrue(Skill.HISTORIA in c.skills && Skill.ARCANISMO in c.skills)
        assertEquals(2, c.spells.size)
        assertEquals(10 + 2, Calc.defense(c)) // sem armadura: 10 + DES 14
        assertEquals(8 + 2 + 3, Calc.spellDc(c))
    }

    @Test fun edicaoLivreComCompraDePontos() {
        val d = CharacterDraft(playerName = "Bia", name = "Tor", clazz = "guardiao", origin = "pescador").also { it.applyClassDefaults() }
        d.attrMethod = CharacterDraft.AttrMethod.PONTOS
        d.baseAttrs = mutableMapOf(Attr.FOR to 15, Attr.DES to 15, Attr.VIG to 15, Attr.INT to 10, Attr.INU to 8, Attr.PRE to 8)
        assertTrue(d.validate().any { it.contains("27") })
        d.baseAttrs = mutableMapOf(Attr.FOR to 15, Attr.DES to 14, Attr.VIG to 14, Attr.INT to 8, Attr.INU to 10, Attr.PRE to 10)
        assertEquals(27, Rules.pointBuyCost(d.baseAttrs))
        assertTrue(d.validate().toString(), d.validate().isEmpty())
        d.skills = mutableListOf(Skill.ARCANISMO, Skill.PERCEPCAO)
        assertTrue(d.validate().any { it.contains("não oferece") })
    }

    @Test fun defesaComArmaduraEEscudo() {
        val c = CharacterDraft.pregen(0, "A").build(false)
        assertEquals("guardiao", c.clazz)
        assertEquals(16 + 2, Calc.defense(c))
    }

    @Test fun xpSobeDeNivelEMostraBeneficios() {
        val c = CharacterDraft.pregen(0, "A").build(false)
        val hp1 = c.maxHp
        val r = Progression.gainXp(c, 320, false)
        assertEquals(listOf(2, 3), r.map { it.newLevel })
        assertEquals(3, c.level)
        assertTrue(c.maxHp > hp1)
        assertTrue(r[0].benefits.any { it.contains("Postura de Muralha") })
        assertTrue(r[1].benefits.any { it.contains("Fúria das Ondas") })
        val r4 = Progression.gainXp(c, 300, false)
        assertEquals(4, c.level); assertEquals(2, c.pendingAttrPoints)
        assertTrue(r4[0].benefits.any { it.contains("pontos") })
        assertTrue(Progression.spendAttrPoint(c, Attr.FOR)); assertTrue(Progression.spendAttrPoint(c, Attr.FOR))
        assertFalse(Progression.spendAttrPoint(c, Attr.FOR))
    }

    @Test fun curvaDeXpAlcancaOTeto() {
        // 2.0.8.6: limiares novos — campanha bem jogada (~700 XP) chega ao nível 5;
        // capítulo II começa com 1000 XP no nível 5 e o 7 pede 1600.
        assertEquals(1, Rules.levelForXp(79)); assertEquals(2, Rules.levelForXp(80))
        assertEquals(4, Rules.levelForXp(500)); assertEquals(5, Rules.levelForXp(700))
        assertEquals(5, Rules.levelForXp(1000)); assertEquals(6, Rules.levelForXp(1100))
        assertEquals(7, Rules.levelForXp(1600))
    }

    @Test fun compraDeLojaRepeteForaDoLivroRazao() {
        val s = TestKit.newSession(2, 3)
        s.choose("aceitar"); s.choose("ir_taverna")
        s.state.characters.forEach { it.gold = 100; it.inventory.removeAll { st -> st.itemId == "pocao_cura" } }
        s.choose("comprar_pocao_cura"); s.choose("comprar_pocao_cura")
        assertEquals(2, s.state.characters.sumOf { it.itemCount("pocao_cura") })
        assertEquals(150, s.state.characters.sumOf { it.gold })
        s.choose("comprar_pocao_cura")
        // Estoque cheio (3): a escolha some das opções disponíveis.
        assertTrue(s.engine.choiceViews(s.state).none { it.choice.id == "comprar_pocao_cura" && it.available })
    }

    @Test fun dados() {
        assertEquals(DiceExpr(2, 6, 3), DiceExpr.parse("2d6+3"))
        val r = Dice.roll(FixedRng(4, 5), "2d6+1")
        assertEquals(10, r.total)
        assertEquals(4 * 2, Dice.roll(FixedRng(1), "4d6", critical = true).rolls.size)
    }
}
