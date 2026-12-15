package cronicas.app

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import cronicas.engine.Attr
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class K_RolagemFichaTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun offset() = rule.onNodeWithTag("rolagem_ficha").fetchSemanticsNode()
        .config[SemanticsProperties.VerticalScrollAxisRange].value()

    private fun checkPoints(guided: Boolean) = rule.withoutMusic {
        rule.waitTag("home")
        rule.click("nova_campanha")
        rule.click(if (guided) "criar_guiado" else "criar_livre")
        if (guided) repeat(3) { rule.click("proximo") }
        rule.onNodeWithTag("metodos_atributos").performScrollTo()
        rule.click("metodo_PONTOS")
        val attr = Attr.entries.last().sigla
        val plus = rule.onNodeWithTag("mais_$attr")
        plus.performScrollTo()
        rule.waitForIdle()
        val start = offset()
        assertTrue("A ficha precisa estar rolada", start > 0f)
        // Sem performScrollTo entre os toques, para não mascarar um salto ao topo.
        for ((index, value) in listOf(9, 10, 11, 10).withIndex()) {
            val button = if (index == 3) "menos" else "mais"
            rule.onNodeWithTag("${button}_$attr").assertIsDisplayed().performClick()
            rule.waitForIdle()
            rule.onNodeWithTag("valor_$attr").assertTextEquals(value.toString())
            assertEquals(start, offset(), 1f)
        }
        if (guided) {
            rule.click("proximo")
            assertEquals(0f, offset(), 1f)
        }
    }

    @Test fun retornoCampanha() = rule.withoutMusic {
        rule.waitTag("home")
        rule.click("nova_campanha")
        fun campaignOffset() = rule.onNodeWithTag("nova_campanha_tela").fetchSemanticsNode()
            .config[SemanticsProperties.VerticalScrollAxisRange].value()
        for (tag in listOf("criar_livre", "criar_guiado")) {
            val create = rule.onNodeWithTag(tag)
            create.performScrollTo()
            rule.waitForIdle()
            val before = campaignOffset()
            assertTrue("Campanha deve estar rolada", before > 0f)
            create.performClick()
            rule.click("cancelar_ficha")
            rule.waitTag("nova_campanha_tela")
            rule.waitForIdle()
            assertEquals(before, campaignOffset(), 1f)
        }
    }

    @Test fun livre() = checkPoints(false)
    @Test fun guiado() = checkPoints(true)
}
