package cronicas.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cronicas.engine.*

private fun CharacterDraft.editableCopy() = copy(
    baseAttrs = baseAttrs.toMutableMap(),
    skills = skills.toMutableList(),
    spells = spells.toMutableList()
)

/**
 * Criação de personagem. Modo guiado: um passo por vez, com recomendações já aplicadas.
 * Modo livre: tudo numa página só. Em ambos, cada escolha mostra o efeito em linguagem simples.
 */
@Composable
fun CharacterEditor(initial: CharacterDraft, guided: Boolean, content: CampaignContent, solo: Boolean, onDone: (CharacterDraft) -> Unit, onCancel: () -> Unit) {
    // Uma nova referência atualiza as seções sem desmontar os campos e as áreas roláveis.
    var draft by remember { mutableStateOf(initial.editableCopy(), referentialEqualityPolicy()) }
    val d = draft
    fun changed() { draft = d.editableCopy() }
    val cd = Rules.clazz(d.clazz)
    val steps = buildList {
        add("Quem joga"); add("Classe"); add("Origem"); add("Atributos"); add("Perícias")
        if (cd.magiasEscolhas > 0) add("Magias")
        add("Retrato"); add("Resumo")
    }
    var step by remember { mutableIntStateOf(0) }
    val st = step.coerceAtMost(steps.lastIndex)

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onCancel, Modifier.testTag("cancelar_ficha")) { Text("‹ Cancelar") }
            Text(if (guided) "Criação guiada · ${st + 1}/${steps.size}: ${steps[st]}" else "Edição livre", style = MaterialTheme.typography.titleMedium)
        }
        key(st) {
            Column(Modifier.weight(1f).testTag("rolagem_ficha").verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                if (!guided || steps[st] == "Quem joga") NamesSection(d, ::changed)
                if (!guided || steps[st] == "Classe") ClassSection(d, guided, content, ::changed)
                if (!guided || steps[st] == "Origem") OriginSection(d, guided, content, ::changed)
                if (!guided || steps[st] == "Atributos") AttrSection(d, ::changed)
                if (!guided || steps[st] == "Perícias") SkillSection(d, ::changed)
                if ((!guided || steps[st] == "Magias") && cd.magiasEscolhas > 0) SpellSection(d, ::changed)
                if (!guided || steps[st] == "Retrato") PortraitSection(d, content, ::changed)
                if (!guided || steps[st] == "Resumo") SummarySection(d, solo, content)
                Spacer(Modifier.height(16.dp))
            }
        }
        val errors = d.validate()
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (guided && st > 0) OutlinedButton(onClick = { step = st - 1 }, Modifier.weight(1f)) { Text("Voltar") }
            if (guided && st < steps.lastIndex) Button(onClick = { step = st + 1 }, Modifier.weight(1f).testTag("proximo")) { Text("Próximo") }
            else Button(onClick = { onDone(d) }, enabled = errors.isEmpty(), modifier = Modifier.weight(1f).testTag("confirmar_ficha")) { Text("Confirmar ficha") }
        }
    }
}

@Composable
private fun NamesSection(d: CharacterDraft, changed: () -> Unit) {
    SectionTitle("Quem joga e o nome do personagem")
    OutlinedTextField(d.playerName, { d.playerName = it; changed() }, Modifier.fillMaxWidth().testTag("campo_jogador"), label = { Text("Nome de quem vai jogar") }, singleLine = true)
    OutlinedTextField(d.name, { d.name = it; changed() }, Modifier.fillMaxWidth().testTag("campo_personagem"), label = { Text("Nome do personagem") }, singleLine = true)
    Text("O nome do jogador aparece quando for a vez dele de decidir (modo passar o aparelho).", fontSize = 12.sp, color = Mist)
}

@Composable
private fun ClassSection(d: CharacterDraft, guided: Boolean, content: CampaignContent, changed: () -> Unit) {
    SectionTitle("Classe")
    Text("A classe define o papel no grupo, os Pontos de Vida e as habilidades.", fontSize = 13.sp, color = Mist)
    content.classes.forEach { c ->
        val sel = d.clazz == c.id
        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable {
            d.selectClass(content, c.id); changed()
        }.testTag("classe_${c.id}"), colors = CardDefaults.cardColors(containerColor = if (sel) Sea else MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(sel, null); Text(c.nome, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
                Text(c.resumo)
                Text("Papel: ${c.papel}", fontSize = 13.sp, color = Mist)
                Text("Vida: d${c.dadoVida} por nível · Atributo principal: ${c.atributoPrincipal.nome}", fontSize = 13.sp, color = Mist)
                if (sel) {
                    (c.habilidadesPorNivel[1] ?: emptyList()).map { Rules.ability(it) }.forEach { AbilityText(it) }
                    val later = c.habilidadesPorNivel.filterKeys { it > 1 }.flatMap { (lv, ids) -> ids.map { lv to Rules.ability(it) } }
                    if (later.isNotEmpty()) Text("Mais tarde: " + later.joinToString { "${it.second.nome} (nível ${it.first})" }, fontSize = 12.sp, color = Mist)
                }
            }
        }
    }
    if (guided) Text("Ao trocar de classe, atributos, perícias e magias recomendados são aplicados automaticamente. Você pode mudar nos próximos passos.", fontSize = 12.sp, color = Mist)
}

@Composable
fun AbilityText(a: Ability) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Text("• ${a.nome}${if (a.isSpell) " (magia)" else ""} — ${a.uso.nome}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Text("O que faz: ${a.oQueFaz}", fontSize = 13.sp)
        Text("Quando usar: ${a.quando}", fontSize = 13.sp)
        Text("Custo: ${a.custoTexto()}", fontSize = 13.sp, color = Mist)
    }
}

@Composable
private fun OriginSection(d: CharacterDraft, guided: Boolean, content: CampaignContent, changed: () -> Unit) {
    SectionTitle("Origem")
    Text("A origem é o passado do personagem: dá duas perícias, bônus de atributo, um item e um traço especial.", fontSize = 13.sp, color = Mist)
    content.origins.forEach { o ->
        val sel = d.origin == o.id
        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable {
            d.origin = o.id
            if (guided) d.applyClassDefaults() else d.skills.removeAll { it in o.pericias }
            changed()
        }.testTag("origem_${o.id}"), colors = CardDefaults.cardColors(containerColor = if (sel) Sea else MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(sel, null); Text(o.nome, fontWeight = FontWeight.Bold) }
                Text(o.historia, fontSize = 13.sp)
                if (sel) {
                    Text("Perícias: ${o.pericias.joinToString { it.nome }}", fontSize = 13.sp)
                    Text("Bônus: ${o.bonusAtributos.entries.joinToString { "${it.key.nome} +${it.value}" }}", fontSize = 13.sp)
                    Text("Item: ${Rules.item(o.item).nome} — ${Rules.item(o.item).descricao}", fontSize = 13.sp)
                    Text("Traço: ${o.traco}", fontSize = 13.sp, color = Lamp)
                }
            }
        }
    }
}

@Composable
private fun AttrSection(d: CharacterDraft, changed: () -> Unit) {
    SectionTitle("Atributos")
    Text("Cada atributo dá um modificador (10–11 = +0, 12–13 = +1, 14–15 = +2, 16–17 = +3). O modificador soma nos testes e ataques ligados a ele.", fontSize = 13.sp, color = Mist)
    Row(Modifier.horizontalScroll(rememberScrollState()).testTag("metodos_atributos")) {
        CharacterDraft.AttrMethod.entries.forEach { m ->
            FilterChip(d.attrMethod == m, onClick = {
                if (d.attrMethod == m) return@FilterChip
                d.attrMethod = m
                when (m) {
                    CharacterDraft.AttrMethod.RECOMENDADO -> d.baseAttrs = Rules.clazz(d.clazz).arranjoRecomendado.toMutableMap()
                    CharacterDraft.AttrMethod.ARRANJO -> {}
                    CharacterDraft.AttrMethod.PONTOS -> d.baseAttrs = Attr.entries.associateWith { 8 }.toMutableMap()
                }
                changed()
            }, label = { Text(m.nome, fontSize = 12.sp) }, modifier = Modifier.padding(end = 6.dp).testTag("metodo_${m.name}"))
        }
    }
    val bonus = Rules.origin(d.origin).bonusAtributos
    if (d.attrMethod == CharacterDraft.AttrMethod.PONTOS) {
        val cost = Rules.pointBuyCost(d.baseAttrs)
        Text("Pontos gastos: $cost de ${Rules.POINT_BUY_TOTAL} (8 custa 0; 15 custa 9)", color = if (cost > Rules.POINT_BUY_TOTAL) Coral else Foam)
    }
    Attr.entries.forEach { a ->
        val base = d.baseAttrs[a] ?: 8
        val fin = base + (bonus[a] ?: 0)
        Column(Modifier.padding(vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${a.nome} (${a.sigla})", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                when (d.attrMethod) {
                    CharacterDraft.AttrMethod.PONTOS -> {
                        TextButton(onClick = { if (base > 8) { d.baseAttrs[a] = base - 1; changed() } }, modifier = Modifier.testTag("menos_${a.sigla}")) { Text("−") }
                        Text("$base", Modifier.width(28.dp).testTag("valor_${a.sigla}"))
                        TextButton(onClick = { if (base < 15) { d.baseAttrs[a] = base + 1; changed() } }, modifier = Modifier.testTag("mais_${a.sigla}")) { Text("+") }
                    }
                    CharacterDraft.AttrMethod.ARRANJO -> {
                        Rules.STANDARD_ARRAY.forEach { v ->
                            val selected = base == v
                            Text("$v", Modifier.padding(horizontal = 3.dp).clickable {
                                // troca o valor com o atributo que já o usava
                                val other = Attr.entries.firstOrNull { it != a && d.baseAttrs[it] == v }
                                if (other != null) d.baseAttrs[other] = base
                                d.baseAttrs[a] = v; changed()
                            }, color = if (selected) Lamp else Mist, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                    CharacterDraft.AttrMethod.RECOMENDADO -> Text("$base")
                }
                Text(" → $fin (${Text.signed(Rules.mod(fin))})", fontWeight = FontWeight.Bold, color = Lamp)
            }
            Text(a.descricao + (bonus[a]?.let { " Origem: +$it." } ?: ""), fontSize = 12.sp, color = Mist)
        }
    }
}

@Composable
private fun SkillSection(d: CharacterDraft, changed: () -> Unit) {
    val cd = Rules.clazz(d.clazz)
    val od = Rules.origin(d.origin)
    SectionTitle("Perícias")
    Text("Perícias treinadas somam +2 (bônus de proficiência) nos testes. Da origem: ${od.pericias.joinToString { it.nome }}. Escolha ${cd.periciasEscolhas} da classe.", fontSize = 13.sp, color = Mist)
    val chosen = d.skills.filter { it !in od.pericias }
    Text("Escolhidas: ${chosen.size}/${cd.periciasEscolhas}", color = if (chosen.size == cd.periciasEscolhas) Kelp else Lamp)
    cd.periciasOpcoes.forEach { s ->
        val fromOrigin = s in od.pericias
        val on = fromOrigin || s in d.skills
        Row(Modifier.fillMaxWidth().clickable(enabled = !fromOrigin) {
            if (s in d.skills) d.skills.remove(s) else if (chosen.size < cd.periciasEscolhas) d.skills.add(s)
            changed()
        }.testTag("pericia_${s.name}"), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(on, null, enabled = !fromOrigin)
            Column {
                Text("${s.nome} (${s.attr.sigla})" + if (fromOrigin) " — já vem da origem" else "", fontWeight = FontWeight.SemiBold)
                Text(s.descricao, fontSize = 12.sp, color = Mist)
            }
        }
    }
}

@Composable
private fun SpellSection(d: CharacterDraft, changed: () -> Unit) {
    val cd = Rules.clazz(d.clazz)
    SectionTitle("Magias")
    // o recurso vem das próprias magias da classe (Foco, Graça...), e algumas cobram também Lucidez
    val spells = cd.magiasOpcoes.map { Rules.ability(it) }
    val res = spells.mapNotNull { it.custo?.first }.distinct()
    val resText = if (res.isEmpty()) "" else " Magias com custo gastam ${res.joinToString(" ou ") { it.nome }}, que voltam num descanso ${if (res.all { it.recarga == Rest.LONGO }) "longo" else "curto"}."
    val lucText = if (spells.any { it.custoLucidez > 0 }) " Algumas também cobram Lucidez: o preço de ler o que não se deve." else ""
    Text("Escolha ${cd.magiasEscolhas}.$resText$lucText", fontSize = 13.sp, color = Mist)
    cd.magiasOpcoes.map { Rules.ability(it) }.forEach { a ->
        val on = a.id in d.spells
        Row(Modifier.fillMaxWidth().clickable {
            if (on) d.spells.remove(a.id) else if (d.spells.size < cd.magiasEscolhas) d.spells.add(a.id)
            changed()
        }.testTag("magia_${a.id}"), verticalAlignment = Alignment.Top) {
            Checkbox(on, null); AbilityText(a)
        }
    }
}

@Composable
private fun PortraitSection(d: CharacterDraft, content: CampaignContent, changed: () -> Unit) {
    val pair = content.classPortraits[d.clazz]
    val gallery = content.portraits.ifEmpty { Rules.portraits }
    // "selected" entra como parâmetro: o rascunho não é estado do Compose, e sem isso a opção
    // poderia pular a recomposição e manter o destaque antigo.
    @Composable
    fun Option(id: String, label: String, featured: Boolean, selected: Boolean) {
        Column(
            Modifier.padding(4.dp).clickable { d.portrait = id; changed() }.semantics { this.selected = selected }.testTag("retrato_$id"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Portrait(id, if (featured) 96.dp else 72.dp, highlight = selected)
            if (featured) {
                Text(label, color = if (selected) Lamp else Foam, fontWeight = FontWeight.Bold)
                if (selected) Text("Selecionado", color = Lamp, fontSize = 12.sp)
            } else {
                Text(label, fontSize = 11.sp, modifier = Modifier.width(90.dp), maxLines = 3)
            }
        }
    }
    if (pair != null) {
        SectionTitle("Retratos de ${Rules.clazz(d.clazz).nome}")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            key(pair.female) { Option(pair.female, "Feminino", true, d.portrait == pair.female) }
            key(pair.male) { Option(pair.male, "Masculino", true, d.portrait == pair.male) }
        }
    }
    SectionTitle("Outros retratos da campanha")
    Row(Modifier.horizontalScroll(rememberScrollState()).testTag("galeria_retratos")) {
        gallery.filter { it.first != pair?.female && it.first != pair?.male }
            .forEach { (id, desc) -> key(id) { Option(id, desc, false, d.portrait == id) } }
    }
}

@Composable
private fun SummarySection(d: CharacterDraft, solo: Boolean, content: CampaignContent) {
    SectionTitle("Resumo da ficha")
    val errors = d.validate()
    if (errors.isNotEmpty()) {
        InfoCard { Text("Falta ajustar:", fontWeight = FontWeight.Bold, color = Coral); errors.forEach { Text("• $it", color = Coral) } }
        return
    }
    // a Lucidez é calculada pelo motor ao começar a campanha; aqui só a prévia, com a mesma regra
    val c = d.build(solo, id = "previa").also { if (content.lucidez) Lucidity.init(it) }
    CharacterSheet(c, solo, maxLevel = content.maxLevel)
    if (content.startingXp > 0) Text("Esta história começa no nível ${Rules.levelForXp(content.startingXp)}: a ficha sobe de nível ao começar, e os pontos de atributo extras aparecem para distribuir na aba Fichas.",
        fontSize = 12.sp, color = Mist)
}

/** Ficha completa em linguagem clara (usada na criação e durante o jogo). */
@Composable
fun CharacterSheet(c: Character, solo: Boolean, onSpend: ((Attr) -> Unit)? = null, maxLevel: Int = Rules.MAX_LEVEL, currency: String? = null) {
    val cd = Rules.clazz(c.clazz)
    InfoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Portrait(c.portrait, 64.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(c.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("${cd.nome} · ${Rules.origin(c.origin).nome}", fontSize = 13.sp)
                Text("Jogador(a): ${c.playerName}", fontSize = 12.sp, color = Mist)
            }
        }
        Spacer(Modifier.height(6.dp))
        LabeledRow("Nível", "${c.level}" + if (c.level < maxLevel) " (${c.xp}/${Rules.XP_FOR_LEVEL[c.level]} XP)" else " (máximo · ${c.xp} XP)")
        LabeledRow("Pontos de Vida", "${c.hp}/${c.maxHp}" + if (solo) " (bônus de aventura solo)" else "")
        HpBar(c.hp, c.maxHp, Modifier.fillMaxWidth())
        if (c.maxLucidez > 0) {
            LabeledRow("Lucidez", lucidityLabel(c).removePrefix("Lucidez "))
            LucidityBar(c, Modifier.fillMaxWidth())
            Text("Metade ou menos: Abalado (desvantagem em Destreza e Presença). 3 ou menos: Delirante (desvantagem em Percepção e Investigação, mas vê o que os outros não veem). 0: Perdido. Descansar, a fé e a medicina devolvem um pouco.", fontSize = 11.sp, color = Mist)
        }
        LabeledRow("Defesa", "${Calc.defense(c)}")
        val w = Calc.weapon(c)
        LabeledRow("Arma", "${w.nome}: ${Text.signed(Calc.attackBonus(c))} para acertar, ${w.dano}${Text.signed(Calc.mod(c, Calc.weaponAttr(c)))} de dano")
        if (cd.atributoMagia != null) LabeledRow("CD das magias", "${Calc.spellDc(c)}")
        LabeledRow("Bônus de proficiência", Text.signed(Calc.prof(c)))
        LabeledRow(if (currency == null) "Dinheiro inicial" else "Saldo", "${c.gold} ${currency ?: "moedas"}")
    }
    SectionTitle("Atributos")
    if (c.pendingAttrPoints > 0 && onSpend != null) Text("Você tem ${c.pendingAttrPoints} ponto(s) de atributo para distribuir: toque em +.", color = Lamp)
    Attr.entries.forEach { a ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${a.nome}", Modifier.weight(1f))
            Text("${c.attrs[a]} (${Text.signed(Calc.mod(c, a))})", fontWeight = FontWeight.Bold)
            if (c.pendingAttrPoints > 0 && onSpend != null) TextButton(onClick = { onSpend(a) }, Modifier.testTag("gastar_${a.sigla}")) { Text("+") }
        }
    }
    SectionTitle("Perícias")
    Skill.entries.forEach { s ->
        val trained = s in c.skills
        Row { Text((if (trained) "● " else "○ ") + s.nome + " (${s.attr.sigla})", Modifier.weight(1f), color = if (trained) Foam else Mist, fontSize = 14.sp); Text(Text.signed(Calc.skillBonus(c, s)), fontSize = 14.sp) }
    }
    SectionTitle("Habilidades e magias")
    Calc.abilities(c).forEach { AbilityText(it) }
    val res = Calc.resourceList(c)
    if (res.isNotEmpty()) {
        SectionTitle("Recursos")
        res.forEach { r -> LabeledRow(r.nome, "${c.resources[r] ?: 0}/${Calc.maxResource(c, r)} · recupera em ${r.recarga.nome}") }
    }
    if (c.conditions.isNotEmpty()) {
        SectionTitle("Condições")
        c.conditions.forEach { Text("• ${it.condition.nome}: ${it.condition.efeito}", fontSize = 13.sp) }
    }
    SectionTitle("Equipamento")
    c.inventory.forEach { st ->
        val it = Rules.item(st.itemId)
        Text("• ${it.nome}${if (st.qty > 1) " ×${st.qty}" else ""}${if (c.weapon == it.id || c.armor == it.id || it.id in c.wornRelics.values) " (em uso)" else ""}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Text(it.descricao, fontSize = 12.sp, color = Mist)
    }
    Text("Traço de origem: ${Rules.origin(c.origin).traco}", fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
}
