package cronicas.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import kotlinx.coroutines.launch
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cronicas.app.GameViewModel
import cronicas.engine.*

/** As duas visões usam as mesmas ações e rolagens. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun CombatPanel(vm: GameViewModel, v: CampaignState) {
    val cs = v.combat ?: return
    val enc = vm.content.encounter(cs.encounterId)
    var physical by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<Pair<CombatAction, Int>?>(null) }
    var picker by remember { mutableStateOf<Picker?>(null) }

    fun perform(a: CombatAction) {
        if (vm.busy != null) return
        val n = vm.d20Needed(a)
        if (physical && vm.audio.physicalDice && n > 0) pending = a to n else vm.combat(a)
    }

    var details by remember { mutableStateOf(false) }
    if (pending == null) BattleStage(vm, v, ::perform)
    if (vm.busy != null) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        return
    }
    val shortcuts = remember { List(4) { BringIntoViewRequester() } }
    val scope = rememberCoroutineScope()
    val turn = vm.engine.combat.currentCharacter(v)
    if (pending == null && cs.outcome == null && turn != null) {
        val hasSkills = Calc.abilities(turn).any { it.uso == AbilityUse.ACAO || it.uso == AbilityUse.ACAO_BONUS }
        val labels = listOf("Atacar", "Mover", "Habilidades", "Mais ações")
        for (row in 0..1) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in row * 2..row * 2 + 1) {
                Button(onClick = { scope.launch { shortcuts[i].bringIntoView() } },
                    modifier = Modifier.weight(1f), enabled = i != 2 || hasSkills,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(9.dp)) { Text(labels[i]) }
            }
        }
    }
    if (pending == null) TextButton({ details = !details }, Modifier.fillMaxWidth()) {
        Text(if (details) "Recolher detalhes" else "Terreno, defesas e condições")
    }
    if (details && pending == null) InfoCard(Modifier.padding(top = 8.dp)) {
        Text("⚔ ${enc.title} · rodada ${cs.round}", fontWeight = FontWeight.Bold, color = Coral)
        Text(enc.terrain, fontSize = 12.sp, color = Mist)
        SectionTitle("Ordem de iniciativa")
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            cs.order.forEachIndexed { i, c ->
                val name = if (c.isPlayer) v.char(c.id).name else cs.enemies.first { it.uid == c.id }.name
                val gone = if (c.isPlayer) v.char(c.id).isDown else !cs.enemies.first { it.uid == c.id }.active
                Tag("${c.initiative} $name", if (i == cs.turn) Lamp else if (gone) Color30 else Mist, Modifier.padding(end = 4.dp))
            }
        }
        SectionTitle("Inimigos")
        cs.enemies.forEach { e ->
            val d = vm.content.enemy(e.defId)
            Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Portrait(d.image, 36.dp)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text("${e.name} · ${e.zone.nome}" + when { e.fled -> " (fugiu)"; e.surrendered -> " (rendido)"; e.hp <= 0 -> " (caído)"; else -> "" }, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    if (e.active) HpBar(e.hp, e.maxHp, Modifier.fillMaxWidth())
                    val conds = e.conditions.joinToString { it.condition.nome }
                    Text("Defesa ${d.defense}" + (if (d.ranged) " · ataca à distância" else " · corpo a corpo") + if (conds.isNotBlank()) " · $conds" else "", fontSize = 11.sp, color = Mist)
                }
            }
        }
        SectionTitle("Grupo")
        v.characters.forEach { c ->
            Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Portrait(c.portrait, 30.dp, highlight = vm.engine.combat.currentCharacter(v)?.id == c.id)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text("${c.name} · ${(cs.zones[c.id] ?: Zone.LONGE).nome} · PV ${c.hp}/${c.maxHp} · Def ${Calc.defense(c)}", fontSize = 13.sp)
                    HpBar(c.hp, c.maxHp, Modifier.fillMaxWidth())
                    if (c.maxLucidez > 0) { Text(lucidityLabel(c), fontSize = 11.sp, color = Mist); LucidityBar(c, Modifier.fillMaxWidth()) }
                    if (c.conditions.isNotEmpty()) Text(c.conditions.joinToString { it.condition.nome + if (it.rounds > 0) " (${it.rounds})" else "" }, fontSize = 11.sp, color = Mist)
                }
            }
        }
    }

    if (cs.outcome != null) {
        InfoCard(Modifier.padding(top = 8.dp)) {
            Text("Fim do combate: ${cs.outcome!!.nome}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Lamp)
            Text("Ao continuar, o motor aplica o resultado (XP, consequências) e o mestre narra.", fontSize = 12.sp, color = Mist)
            Button(onClick = { vm.finishCombat() }, Modifier.fillMaxWidth().testTag("encerrar_combate")) { Text("Continuar a história") }
        }
        return
    }
    val c = vm.engine.combat.currentCharacter(v) ?: return
    val myZone = cs.zones[c.id] ?: Zone.LONGE
    val active = cs.enemies.filter { it.active }
    val downAllies = v.characters.filter { it.isDown }
    val otherAllies = v.characters.filter { it.id != c.id && !it.isDown }

    pending?.let { (a, n) ->
        InfoCard(Modifier.padding(top = 8.dp)) {
            PhysicalDiceInput(n, onCancel = { pending = null }) { vm.combat(a, it); pending = null }
        }
        return
    }

    InfoCard(Modifier.padding(top = 8.dp).testTag("acoes_combate")) {
        Text("Turno de ${c.name} (${c.playerName})", fontWeight = FontWeight.Bold, color = Lamp, fontSize = 17.sp)
        Text("Neste turno: 1 movimento ${if (cs.moved) "(usado)" else ""}, 1 ação ${if (cs.acted) "(usada)" else ""}, 1 ação bônus ${if (cs.bonusUsed) "(usada)" else ""}.", fontSize = 12.sp)
        // sempre no topo do painel, para não precisar rolar depois de agir
        Button(onClick = { perform(CombatAction.EndTurn) }, Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("encerrar_turno"),
            colors = if (cs.acted) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors()) { Text(if (cs.acted) "Encerrar turno" else "Encerrar turno sem agir") }
        // o app rola os dados do combate na tela; o dado físico só aparece se foi ligado em "Música, efeitos e dado"
        if (vm.audio.physicalDice) Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(physical, { physical = it }, Modifier.testTag("combate_dado_fisico")); Spacer(Modifier.width(6.dp)); Text("Usar dado físico nas rolagens", fontSize = 13.sp)
        }

        SectionTitle("Mover (você está: ${myZone.nome})", Modifier.bringIntoViewRequester(shortcuts[1]).padding(bottom = 12.dp))
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            OutlinedButton(onClick = { picker = Picker.MoveNear }, enabled = !cs.moved, modifier = Modifier.padding(end = 4.dp).testTag("mover_perto")) { Text("Perto de…") }
            OutlinedButton(onClick = { perform(CombatAction.Move(Zone.LONGE)) }, enabled = !cs.moved && myZone != Zone.LONGE, modifier = Modifier.padding(end = 4.dp)) { Text("Longe") }
            OutlinedButton(onClick = { perform(CombatAction.Move(Zone.COBERTURA)) }, enabled = !cs.moved && myZone != Zone.COBERTURA) { Text("Cobertura") }
        }
        Text("Perto: corpo a corpo. Longe: só à distância e magias. Cobertura: +3 de Defesa contra ataques à distância.", fontSize = 11.sp, color = Mist)

        SectionTitle("Atacar", Modifier.bringIntoViewRequester(shortcuts[0]).padding(bottom = 12.dp))
        val weapons = c.inventory.map { Rules.item(it.itemId) }.filter { it.tipo == ItemType.ARMA }.distinctBy { it.id }
        var weaponId by remember(c.id) { mutableStateOf(c.weapon) }
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            weapons.forEach { w -> FilterChip(weaponId == w.id, { weaponId = w.id }, label = { Text("${w.nome} ${w.dano}") }, modifier = Modifier.padding(end = 4.dp)) }
        }
        active.forEach { e ->
            val plan = remember(v.logSeq, e.uid, weaponId) { vm.engine.combat.planWeaponAttack(v, c, e.uid, weaponId) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("${e.name} (${e.zone.nome})", fontSize = 14.sp)
                    Text(plan.error ?: buildString {
                        append("${Text.signed(Calc.attackBonus(c, Rules.item(weaponId)))} contra Defesa")
                        if (plan.advantage.isNotEmpty()) append(" · vantagem: ${plan.advantage.joinToString()}")
                        if (plan.disadvantage.isNotEmpty()) append(" · desvantagem: ${plan.disadvantage.joinToString()}")
                    }, fontSize = 11.sp, color = if (plan.error != null) Coral else Mist)
                }
                Button(onClick = { perform(CombatAction.Attack(e.uid, weaponId)) }, enabled = !cs.acted && plan.error == null, modifier = Modifier.testTag("atacar_${e.uid}")) { Text("Atacar") }
            }
        }

        val abilities = Calc.abilities(c).filter { it.uso == AbilityUse.ACAO || it.uso == AbilityUse.ACAO_BONUS }
        if (abilities.isNotEmpty()) {
            SectionTitle("Habilidades e magias", Modifier.bringIntoViewRequester(shortcuts[2]).padding(bottom = 12.dp))
            abilities.forEach { a ->
                val res = a.custo?.let { (r, n) -> (c.resources[r] ?: 0) >= n } ?: true
                val slotFree = if (a.uso == AbilityUse.ACAO) !cs.acted else !cs.bonusUsed
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("${a.nome} · ${a.uso.nome}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(a.oQueFaz, fontSize = 11.sp)
                        Text("Custo: ${a.custo?.let { "${it.second} ${it.first.nome} (tem ${c.resources[it.first] ?: 0})" } ?: "nenhum"}", fontSize = 11.sp, color = if (res) Mist else Coral)
                    }
                    OutlinedButton(onClick = {
                        when (a.alvo) {
                            TargetType.ENEMY -> picker = Picker.Ability(a, enemies = true, max = 1)
                            TargetType.ENEMY_GROUP -> picker = Picker.Ability(a, enemies = true, max = a.efeitos.firstNotNullOfOrNull { when (it) { is AbilityEffect.SaveCondition -> it.maxTargets; is AbilityEffect.SaveDamage -> it.maxTargets; else -> null } } ?: 2)
                            TargetType.ALLY -> picker = Picker.Ability(a, enemies = false, max = 1)
                            else -> perform(CombatAction.UseAbility(a.id))
                        }
                    }, enabled = res && slotFree, modifier = Modifier.testTag("habilidade_${a.id}")) { Text("Usar") }
                }
            }
        }

        SectionTitle("Outras ações", Modifier.bringIntoViewRequester(shortcuts[3]).padding(bottom = 12.dp))
        FlowRowCompat {
            if (c.itemCount("pocao_cura") > 0) OutlinedButton(onClick = { picker = Picker.Potion }, enabled = !cs.acted) { Text("Poção (${c.itemCount("pocao_cura")})") }
            OutlinedButton(onClick = { perform(CombatAction.Dodge) }, enabled = !cs.acted, modifier = Modifier.testTag("esquivar")) { Text("Esquivar") }
            OutlinedButton(onClick = { perform(CombatAction.Hide) }, enabled = !cs.acted && myZone != Zone.PERTO) { Text("Esconder-se") }
            if (otherAllies.isNotEmpty()) OutlinedButton(onClick = { picker = Picker.Help }, enabled = !cs.acted) { Text("Ajudar aliado") }
            if (downAllies.isNotEmpty()) OutlinedButton(onClick = { picker = Picker.Stabilize }, enabled = !cs.acted) { Text("Estabilizar") }
            enc.negotiation?.let { n ->
                if (!cs.negotiationTried) OutlinedButton(onClick = { picker = Picker.Negotiate(n) }, enabled = !cs.acted, modifier = Modifier.testTag("negociar")) { Text("Negociar") }
            }
            if (enc.canFlee) OutlinedButton(onClick = { perform(CombatAction.Flee) }, enabled = !cs.acted, modifier = Modifier.testTag("fugir")) { Text("Fugir (CD ${enc.fleeDc})") }
            if (enc.canSurrender) OutlinedButton(onClick = { picker = Picker.Surrender }, modifier = Modifier.testTag("render")) { Text("Render-se") }
        }
    }

    picker?.let { p ->
        val close = { picker = null }
        when (p) {
            Picker.MoveNear -> ChoiceDialog("Avançar até qual inimigo?", active.map { it.uid to "${it.name} (${it.zone.nome})" }, close) { perform(CombatAction.Move(Zone.PERTO, it)); close() }
            Picker.Potion -> ChoiceDialog("Dar a poção a quem?", v.characters.map { it.id to "${it.name} (PV ${it.hp}/${it.maxHp})" }, close) { perform(CombatAction.UseItem("pocao_cura", it)); close() }
            Picker.Help -> ChoiceDialog("Ajudar quem? (vantagem no próximo ataque ou teste)", otherAllies.map { it.id to it.name }, close) { perform(CombatAction.Help(it)); close() }
            Picker.Stabilize -> ChoiceDialog("Estabilizar quem? (Medicina CD 10" + if (Calc.kitItem(c) != null) "; ou use o kit)" else ")",
                v.characters.filter { it.isDown }.flatMap { a -> listOfNotNull("med:${a.id}" to "${a.name} — teste de Medicina" + if (a.has(Condition.PERDIDO) && a.hp > 0) " (trazer de volta à razão)" else "", if (Calc.kitItem(c) != null && !(a.has(Condition.PERDIDO) && a.hp > 0)) "kit:${a.id}" to "${a.name} — usar kit (sem teste)" else null) }, close) {
                val (how, id) = it.split(":", limit = 2)
                perform(if (how == "kit") CombatAction.UseItem(Calc.kitItem(c) ?: "kit_curandeiro", id) else CombatAction.Stabilize(id)); close()
            }
            is Picker.Negotiate -> ChoiceDialog("${p.n.pitch} — CD ${p.n.dc}. Qual perícia?", p.n.skills.map { s -> s.name to "${s.nome} (${Text.signed(Calc.skillBonus(c, s))})" }, close) {
                perform(CombatAction.Negotiate(Skill.valueOf(it))); close()
            }
            Picker.Surrender -> AlertDialog(onDismissRequest = close, title = { Text("Render-se?") },
                text = { Text("O combate termina agora. A história continua, mas com consequências.") },
                confirmButton = { TextButton(onClick = { perform(CombatAction.Surrender); close() }) { Text("Render-se") } },
                dismissButton = { TextButton(onClick = close) { Text("Cancelar") } })
            is Picker.Ability -> MultiChoiceDialog("${p.a.nome}: escolha ${if (p.max > 1) "até ${p.max} alvos" else "o alvo"}",
                if (p.enemies) active.map { it.uid to "${it.name} (${it.zone.nome})" } else v.characters.map { it.id to "${it.name} (PV ${it.hp}/${it.maxHp})" },
                p.max, close) { perform(CombatAction.UseAbility(p.a.id, it)); close() }
        }
    }
}

private val Color30 = androidx.compose.ui.graphics.Color(0x55FFFFFF)

private sealed interface Picker {
    data object MoveNear : Picker
    data object Potion : Picker
    data object Help : Picker
    data object Stabilize : Picker
    data object Surrender : Picker
    data class Negotiate(val n: Negotiation) : Picker
    data class Ability(val a: cronicas.engine.Ability, val enemies: Boolean, val max: Int) : Picker
}

@Composable
private fun ChoiceDialog(title: String, options: List<Pair<String, String>>, onClose: () -> Unit, onPick: (String) -> Unit) {
    AlertDialog(onDismissRequest = onClose, title = { Text(title) }, text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            options.forEach { (id, label) ->
                Text(label, Modifier.fillMaxWidth().clickable { onPick(id) }.padding(vertical = 10.dp).testTag("escolha_$id"))
            }
        }
    }, confirmButton = { TextButton(onClick = onClose) { Text("Cancelar") } })
}

@Composable
private fun MultiChoiceDialog(title: String, options: List<Pair<String, String>>, max: Int, onClose: () -> Unit, onPick: (List<String>) -> Unit) {
    if (max <= 1) { ChoiceDialog(title, options, onClose) { onPick(listOf(it)) }; return }
    val sel = remember { mutableStateListOf<String>() }
    AlertDialog(onDismissRequest = onClose, title = { Text(title) }, text = {
        Column {
            options.forEach { (id, label) ->
                Row(Modifier.fillMaxWidth().clickable { if (id in sel) sel.remove(id) else if (sel.size < max) sel.add(id) }, verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(id in sel, null); Text(label)
                }
            }
        }
    }, confirmButton = { TextButton(onClick = { onPick(sel.toList()) }, enabled = sel.isNotEmpty()) { Text("Confirmar") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancelar") } })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowCompat(content: @Composable () -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { content() }
}
