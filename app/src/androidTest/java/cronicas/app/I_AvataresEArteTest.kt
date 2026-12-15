package cronicas.app

import android.graphics.BitmapFactory
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cronicas.engine.campaign.Campaigns
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Artes integradas na 1.6.2, conferidas pela interface:
 * - os 40 retratos jogáveis;
 * - feminino e masculino em cada uma das 16 classes;
 * - a troca de classe mantém o gênero escolhido;
 * - a escolha livre da galeria não muda com a classe;
 * - as 199 pinturas abrem no aparelho com o tamanho certo.
 */
@RunWith(AndroidJUnit4::class)
class I_AvataresEArteTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun avataresPorClasseEGenero() = rule.withoutMusic {
        var checked = 0
        for (c in Campaigns.all.filter { it.continues == null }) {
            rule.waitTag("home")
            rule.click("nova_campanha")
            if (rule.vm.sequelOf(c.id) != null) rule.click("jornada_${c.id}")
            rule.click("aventura_${c.id}")
            rule.click("criar_livre")
            // A galeria mostra todos os retratos da campanha: em destaque o par da classe, e os demais em seguida.
            for (gender in listOf("feminino", "masculino")) {
                for ((i, cl) in c.classIds.withIndex()) {
                    rule.click("classe_$cl")
                    val pair = c.classPortraits.getValue(cl)
                    val (want, other) = if (gender == "feminino") pair.female to pair.male else pair.male to pair.female
                    // Primeira classe: o jogador escolhe o gênero. Nas seguintes, a escolha acompanha a classe.
                    if (i == 0) rule.click("retrato_$want")
                    scrollTo("retrato_$want"); rule.onNodeWithTag("retrato_$want").assertIsSelected()
                    scrollTo("retrato_$other"); rule.onNodeWithTag("retrato_$other").assertIsNotSelected()
                    checked++
                }
                say("${c.id}: $gender acompanha as ${c.classIds.size} classes")
            }
            // Escolha livre: um retrato fora dos pares de classe não muda ao trocar de classe.
            val paired = c.classPortraits.values.flatMap { listOf(it.female, it.male) }.toSet()
            val extra = c.portraits.first { it.first !in paired }.first
            scrollTo("retrato_$extra"); rule.onNodeWithTag("retrato_$extra").performClick(); rule.waitForIdle()
            scrollTo("retrato_$extra"); rule.onNodeWithTag("retrato_$extra").assertIsSelected()
            rule.click("classe_${c.classIds.last()}")
            rule.click("classe_${c.classIds.first()}")
            scrollTo("retrato_$extra"); rule.onNodeWithTag("retrato_$extra").assertIsSelected()
            // Todos os retratos da campanha aparecem na galeria.
            for ((id, _) in c.portraits) { scrollTo("retrato_$id"); rule.onNodeWithTag("retrato_$id").assertExists() }
            say("${c.id}: ${c.portraits.size} retratos na galeria, escolha livre preservada ($extra)")
            rule.click("cancelar_ficha")
            rule.waitTag("nova_campanha_tela")
            rule.activity.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
            rule.waitTag("home")
        }
        assertEquals(32, checked)
        assertEquals(40, Campaigns.all.filter { it.continues == null }.sumOf { it.portraits.size })
    }

    @Test fun pinturasAbremNoAparelho() {
        val assets = InstrumentationRegistry.getInstrumentation().targetContext.assets
        val names = assets.list("img").orEmpty().sorted()
        assertEquals(199, names.size)
        val bad = mutableListOf<String>()
        var bytes = 0L
        for (n in names) {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            assets.open("img/$n").use { s -> bytes += s.available(); BitmapFactory.decodeStream(s, null, opts) }
            val want = when (n.substringBefore('_')) {
                "cena", "fim", "capa" -> 1024 to 576
                "mapa" -> 1024 to 1024
                else -> 384 to 384
            }
            if (opts.outWidth != want.first || opts.outHeight != want.second || opts.outMimeType != "image/jpeg") bad += "$n ${opts.outWidth}×${opts.outHeight} ${opts.outMimeType}"
        }
        assertEquals(emptyList<String>(), bad)
        say("199 pinturas abrem no aparelho (${bytes / 1024} KB em JPG)")
    }

    /**
     * Os "outros retratos" ficam numa faixa que rola para os lados dentro da tela que rola para baixo.
     * O performScrollTo só rola o contêiner mais próximo: primeiro traz a faixa para a tela, depois o retrato para a faixa.
     */
    private fun scrollTo(tag: String) {
        rule.waitTag(tag)
        runCatching { rule.onNodeWithTag("galeria_retratos").performScrollTo() }
        runCatching { rule.onNodeWithTag(tag).performScrollTo() }
        rule.waitForIdle()
    }
}
