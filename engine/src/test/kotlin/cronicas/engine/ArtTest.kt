package cronicas.engine

import cronicas.engine.campaign.Campaigns
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import javax.imageio.ImageIO

/** Acervo de pinturas: toda imagem citada existe, toda imagem distribuída é usada e tem o formato certo. */
class ArtTest {
    private val dir = listOf(File("../app/src/main/assets/img"), File("app/src/main/assets/img")).firstOrNull { it.isDirectory }
    private val arte = listOf(File("../arte"), File("arte")).firstOrNull { it.isDirectory }

    /** Todas as imagens que o jogo pode mostrar, com todos os lugares onde aparecem. */
    private fun referenced(): Map<String, List<String>> {
        val out = linkedMapOf<String, MutableList<String>>()
        fun add(img: String, where: String) { if (img.isNotBlank()) out.getOrPut(img) { mutableListOf() }.let { if (where !in it) it += where } }
        add("capa_inicio", "tela inicial")
        for (c in Campaigns.all) {
            c.roundImages.forEach { (id, img) -> add(img, "combate: $id") }
            c.clueImages.forEach { (id, img) -> add(img, "pista: $id") }
            c.sceneVariants.forEach { add(it.image, "variação: ${it.flag}") }
            add(c.coverImage, "capa (escolha da aventura e prefácio)"); add(c.mapImage, "mapa")
            c.scenes.forEach { add(it.image, if (it.ending) "final: ${it.title}" else "cena ${it.act}: ${it.title}") }
            c.encounters.forEach { add(it.image, "combate: ${it.title}") }
            c.enemies.forEach { add(it.image, "adversário: ${it.name}"); if (it.portrait.isNotBlank()) add(it.portrait, "diário (adversário fora do combate): ${it.name}") }
            c.npcs.forEach { npc ->
                add(npc.portrait, "personagem: ${npc.name}")
                Expression.entries.forEach { add(npc.portraitFor(it), "personagem: ${npc.name}") }
            }
            c.endings.forEach { add(it.image, "desfecho: ${it.title}") }
            c.classPortraits.forEach { (cl, p) -> val nome = Rules.clazz(cl).nome; add(p.female, "avatar feminino: $nome"); add(p.male, "avatar masculino: $nome") }
            c.portraits.forEach { (id, desc) -> add(id, "avatar: $desc") }
            c.pregens.forEach { add(it.portrait, "personagem pronto: ${it.name}") }
        }
        Rules.portraits.forEach { add(it.first, "avatar padrão") }
        return out
    }

    private fun campaignOf(img: String): String = when {
        img == "capa_inicio" -> "Tela inicial"
        else -> Campaigns.all.firstOrNull { c ->
            img in c.roundImages.values || img in c.clueImages.values || c.sceneVariants.any { it.image == img } ||
                img in listOf(c.coverImage, c.mapImage) || c.scenes.any { it.image == img } || c.encounters.any { it.image == img } ||
                c.enemies.any { it.image == img || it.portrait == img } || c.npcs.any { npc -> npc.portrait == img || Expression.entries.any { npc.portraitFor(it) == img } } || c.endings.any { it.image == img } ||
                c.portraits.any { it.first == img }
        }?.title ?: "?"
    }

    /** Relação das imagens do APK (docs/artes.md). Só roda com RPG_ARTE=<arquivo>. */
    @Test fun relacao() {
        val target = System.getenv("RPG_ARTE") ?: return
        val d = dir ?: return
        val refs = referenced()
        val sb = StringBuilder()
        val groups = refs.keys.sorted().groupBy { campaignOf(it) }
        sb.append("| Campanha | Imagem | Tamanho | Onde aparece |\n| --- | --- | --- | --- |\n")
        for (camp in listOf("Tela inicial") + Campaigns.all.map { it.title }) for (img in groups[camp].orEmpty()) {
            val f = File(d, "$img.jpg"); val i = ImageIO.read(f)
            sb.append("| $camp | `$img` | ${i.width}×${i.height}, ${f.length() / 1024} KB | ${refs.getValue(img).joinToString("; ")} |\n")
        }
        File(target).writeText(sb.toString())
    }

    @Test fun todaImagemDistribuidaEUsadaEToda371Existem() {
        val d = dir ?: return
        val have = d.list().orEmpty().filter { it.endsWith(".jpg") }.map { it.removeSuffix(".jpg") }.toSet()
        val refs = referenced()
        assertEquals("só JPG em assets/img", have.size, d.list().orEmpty().size)
        assertEquals("imagens citadas sem arquivo", emptySet<String>(), refs.keys - have)
        assertEquals("imagens no APK que o jogo nunca mostra", emptySet<String>(), have - refs.keys)
        assertEquals(371, have.size)
    }

    @Test fun formatosDasPinturas() {
        val d = dir ?: return
        val bad = mutableListOf<String>()
        for (f in d.listFiles().orEmpty().sortedBy { it.name }) {
            val img = ImageIO.read(f) ?: run { bad += "${f.name}: não abre"; null } ?: continue
            val want = when (f.name.substringBefore('_')) {
                "cena", "fim", "capa" -> 1024 to 576
                "mapa" -> 1024 to 1024
                "npc", "inimigo", "retrato" -> 384 to 384
                else -> null
            }
            if (want == null || img.width != want.first || img.height != want.second) bad += "${f.name}: ${img.width}×${img.height}"
        }
        assertEquals(emptyList<String>(), bad)
    }

    /** Cada pintura original (PNG em arte/) tem a cópia JPG no app, com a mesma proporção. */
    @Test fun originaisTemCopiaNoApp() {
        val d = dir ?: return; val a = arte ?: return
        val galeria = setOf("extra_bico", "npc_ferraz_1919", "npc_celeste_1919") // só referência, fora do jogo (arte/*/README.md)
        val bad = mutableListOf<String>()
        for (png in a.listFiles().orEmpty().flatMap { it.listFiles().orEmpty().toList() }.filter { it.extension == "png" }) {
            val name = png.nameWithoutExtension
            if (name in galeria) continue
            val jpg = File(d, "$name.jpg")
            if (!jpg.exists()) { bad += "$name sem JPG"; continue }
            val o = ImageIO.createImageInputStream(png).use { s -> ImageIO.getImageReaders(s).next().run { input = s; getWidth(0).toDouble() / getHeight(0) } }
            val j = ImageIO.read(jpg).run { width.toDouble() / height }
            if (kotlin.math.abs(o - j) > 0.02) bad += "$name: proporção ${"%.3f".format(o)} → ${"%.3f".format(j)}"
        }
        assertEquals(emptyList<String>(), bad)
    }

    @Test fun quarentaRetratosJogaveis() {
        // Capítulos de continuação repetem os retratos da aventura que continuam (são os mesmos heróis).
        val aventuras = Campaigns.all.filter { it.continues == null }
        for (c in Campaigns.all.filter { it.continues != null }) {
            val antes = Campaigns.get(c.continues!!)
            assertEquals(c.id, antes.portraits, c.portraits)
            assertEquals(c.id, antes.classPortraits, c.classPortraits)
        }
        val all = aventuras.flatMap { c -> c.portraits.map { it.first } }
        assertEquals(40, all.size)
        assertEquals(40, all.toSet().size)
        val porClasse = aventuras.flatMap { c -> c.classPortraits.values.flatMap { listOf(it.female, it.male) } }
        assertEquals(16, aventuras.sumOf { it.classPortraits.size })
        assertEquals(32, porClasse.toSet().size)
        assertEquals(8, (all - porClasse.toSet()).size)
        for (c in Campaigns.all) for (p in c.pregens) assertTrue("${p.name}: ${p.portrait}", c.portraits.any { it.first == p.portrait })
    }

    /** Feminino/masculino em cada uma das 16 classes, e a preferência sobrevive à troca de classe. */
    @Test fun generoEscolhidoAcompanhaATrocaDeClasse() {
        for (c in Campaigns.all) for (gender in listOf(true, false)) {
            val d = CharacterDraft.blank(c)
            for (from in c.classIds) for (to in c.classIds) {
                d.selectClass(c, from)
                val pairFrom = c.classPortraits.getValue(from)
                d.portrait = if (gender) pairFrom.female else pairFrom.male
                d.selectClass(c, to)
                val pairTo = c.classPortraits.getValue(to)
                assertEquals("${c.id} $from→$to", if (gender) pairTo.female else pairTo.male, d.portrait)
                assertEquals(to, d.clazz)
                // A ficha montada leva o retrato escolhido.
                assertEquals(d.portrait, d.copy(name = "Teste", playerName = "Jogador").build(solo = true, id = "x").portrait)
            }
        }
    }

    @Test fun reacaoFicaNaFalaMesmoDepoisDeMudarARelacao() {
        val game = TestKit.newSession(1)
        val state = game.state
        val npc = game.engine.content.npcs.first { it.portrait == "npc_joca" }
        val faction = npc.faction ?: npc.id
        state.relations[faction] = 2
        assertEquals(Expression.ALEGRIA, npc.reaction(state))
        game.engine.log(state, LogKind.NPC, "Olá", speaker = npc.name, reaction = npc.reaction(state))
        state.relations[faction] = -3
        assertEquals(Expression.RAIVA, npc.reaction(state))
        val line = state.deepCopy().log.last()
        assertEquals("npc_joca_alegria", game.engine.speakerPortrait(line))
        assertEquals("npc_joca", game.engine.speakerPortrait(line.copy(reaction = null)))
    }

    @Test fun expressoesDeTodosOsPersonagensDeTodasAsAventuras() {
        for (campaign in Campaigns.all) {
            val game = TestKit.newSession(content = campaign)
            for (npc in campaign.npcs) {
                val label = "${campaign.id}/${npc.id}"
                val portraits = Expression.entries.map { expression ->
                    val line = LogEntry(1, LogKind.NPC, "Olá", Source.ROTEIRO, npc.name, reaction = expression.name)
                    val image = game.engine.speakerPortrait(line)
                    assertEquals(label, npc.portraitFor(expression), image)
                    // Personagem menor sem acervo de expressões mantém o retrato base.
                    if (npc.portrait.startsWith("npc_") || npc.id == "aina") assertNotEquals(label, npc.portrait, image)
                    else assertEquals(label, npc.portrait, image)
                    image
                }
                assertEquals(label, if (npc.portrait.startsWith("npc_") || npc.id == "aina") 4 else 1, portraits.distinct().size)
                game.state.relations.clear()
                assertTrue(label, npc.topics.any { npc.reaction(game.state, it.id) != null })
            }
        }
    }

    @Test fun falaDePersonagemTrazORetrato() {
        val s = TestKit.newSession(1)
        val npc = s.engine.npcsHere(s.state).first()
        val topic = s.engine.availableTopics(s.state, npc).first()
        s.talkTopic(npc.id, topic.id)
        val e = s.state.log.last { it.kind == LogKind.NPC }
        assertEquals(npc.portraitFor(npc.reaction(s.state, topic.id)), s.engine.speakerPortrait(e))
        assertNull(s.engine.speakerPortrait(s.state.log.first { it.kind == LogKind.NARRACAO }))
    }

    @Test fun adversariosEnfrentadosNoDiarioESaveAntigo() {
        val dirSave = TestKit.tempDir()
        val store = SaveStore(dirSave, Campaigns.all)
        val s = TestKit.newSession(1, seed = 3, store = store)
        assertTrue(s.engine.facedEnemies(s.state).isEmpty())
        s.choose("aceitar"); s.choose("ir_taverna"); s.choose("briga")
        val ids = s.state.combat!!.enemies.map { it.defId }.distinct()
        assertEquals(ids, s.state.facedEnemies)
        assertEquals(ids, s.engine.facedEnemies(s.state).map { it.id })
        store.save(s.state)
        assertEquals(ids, store.load(s.state.id).facedEnemies)
        // Save anterior à lista: o diário reconstrói pelo registro do combate.
        val old = store.load(s.state.id).also { it.facedEnemies.clear() }
        assertEquals(ids, s.engine.facedEnemies(old).map { it.id })
    }

    @Test fun damiaoUsaORetratoDeNpcForaDoCombate() {
        val terror = Campaigns.all.first { it.enemies.any { e -> e.id == "damiao" } }
        val d = terror.enemies.first { it.id == "damiao" }
        assertEquals("inimigo_damiao", d.image)
        assertEquals("npc_damiao", d.journalImage)
    }
}
