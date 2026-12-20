package cronicas.engine.campaign

import cronicas.engine.*

// Pequena DSL em português para escrever a aventura de forma legível.

fun pista(id: String) = Effect.AddClue(id)
fun marca(nome: String, valor: Int = 1) = Effect.SetFlag(nome, valor)
fun relacao(id: String, delta: Int) = Effect.Relation(id, delta)
fun xp(n: Int) = Effect.Xp(n)
fun ganha(item: String, qtd: Int = 1) = Effect.GiveItem(item, qtd)
fun perde(item: String, qtd: Int = 1) = Effect.TakeItem(item, qtd)
fun ouro(n: Int) = Effect.Gold(n)
/** Compra repetível de loja: paga [preco] e recebe o item, fora do livro-razão de recompensas únicas. */
fun compra(item: String, preco: Int) = listOf(Effect.Gold(-preco, repeatable = true), Effect.GiveItem(item, 1, repeatable = true))
/** Escolha de loja: repetível enquanto o grupo carregar menos de [estoque] unidades do item. */
fun opcaoCompra(id: String, rotulo: String, dica: String, texto: String, item: String, preco: Int, estoque: Int,
    requer: Cond? = null, palavras: List<String> = emptyList()) =
    opcao(id, rotulo, ChoiceKind.CONVERSAR, dica,
        requer = if (requer == null) Cond.ItemLessThan(item, estoque) else all(requer, Cond.ItemLessThan(item, estoque)),
        sucesso = Outcome(texto, compra(item, preco)), umaVez = false, palavras = palavras)
fun dano(dados: String, alvo: Alvo = Alvo.ATIVO) = Effect.Damage(dados, alvo)
fun cura(dados: String, alvo: Alvo = Alvo.TODOS) = Effect.Heal(dados, alvo)
fun condicao(c: Condition, alvo: Alvo = Alvo.ATIVO) = Effect.AddCondition(c, alvo)
fun missao(id: String, etapa: Int = 0, status: QuestStatus = QuestStatus.ATIVA) = Effect.Quest(id, status, etapa)
fun revela(local: String) = Effect.Reveal(local)
fun marco(id: String) = Effect.Milestone(id)
fun descanso(longo: Boolean) = Effect.Rest(longo)
fun conhece(npc: String) = Effect.Meet(npc)
fun se(cond: Cond, vararg entao: Effect) = Effect.If(cond, entao.toList())
fun seSenao(cond: Cond, entao: List<Effect>, senao: List<Effect>) = Effect.If(cond, entao, senao)

fun out(texto: String, vararg efeitos: Effect, next: String? = null, combate: String? = null, conforme: List<Pair<Cond, String>> = emptyList()) =
    Outcome(texto.trimIndent(), efeitos.toList(), next, combate, conforme)

fun teste(s: Skill, cd: Int, oculta: Boolean = false, vantagemSe: Cond? = null, porque: String = "") =
    Check(s, s.attr, cd, oculta, vantagemSe, porque)

fun testeAtributo(a: Attr, cd: Int, oculta: Boolean = false, vantagemSe: Cond? = null, porque: String = "") =
    Check(null, a, cd, oculta, vantagemSe, porque)

fun opcao(
    id: String, rotulo: String, tipo: ChoiceKind, dica: String = "",
    requer: Cond? = null, mostrarBloqueada: Boolean = false,
    teste: Check? = null, combate: String? = null,
    sucesso: Outcome, falha: Outcome? = null, umaVez: Boolean = true, palavras: List<String> = emptyList(),
    parcial: Boolean = false,
) = Choice(id, rotulo, tipo, dica, requer, mostrarBloqueada, teste, combate, sucesso, falha, umaVez, palavras, parcial)

fun ir(id: String, rotulo: String, destino: String, requer: Cond? = null, dica: String = "", palavras: List<String> = emptyList()) =
    Choice(id, rotulo, ChoiceKind.MOVER, dica, requer, false, null, null, Outcome("", emptyList(), destino), null, false, palavras)

fun visited(id: String) = Cond.Visited(id)
fun aqui(id: String) = Cond.Here(id)
fun nao(c: Cond) = Cond.Not(c)
fun final(vararg ids: String) = Cond.Ending(ids.toList())
fun used(scene: String, choice: String) = Cond.Used(scene, choice)
fun perguntou(npc: String, assunto: String) = Cond.Asked(npc, assunto)
fun origem(id: String) = Cond.Origin(id)
fun classe(id: String) = Cond.Clazz(id)

// ---- Terror (Lucidez)
/** Teste de Lucidez do grupo (ou só de quem age): perde [sucesso] se passar, [falha] se não. */
fun horror(cd: Int, sucesso: String, falha: String, oQue: String = "", alvo: Alvo = Alvo.TODOS) = Effect.Horror(cd, sucesso, falha, alvo, oQue)
fun acalma(dados: String, alvo: Alvo = Alvo.TODOS) = Effect.Lucidez(dados, false, alvo)
fun abala(dados: String, alvo: Alvo = Alvo.ATIVO) = Effect.Lucidez(dados, true, alvo)
/** Alguém do grupo com Lucidez até [n]: o que só quem delira enxerga. */
fun delirio(n: Int = Lucidity.DELIRIUM_AT) = Cond.LucidezAtMost(n)

/** Ação demorada: avança o relógio de pressão da Brisaleira em uma maré. */
fun mare(n: Int = 1) = Effect.Pressure("mare_grande", n)
fun prazo(min: Int) = Cond.PressureAtLeast("mare_grande", min)
fun aindaDaTempo(max: Int) = Cond.PressureBelow("mare_grande", max)

/** Ação demorada na Coroa de Brasa: avança o relógio da lua nova em uma noite. */
fun lua(n: Int = 1) = Effect.Pressure("lua_nova", n)
fun luaPrazo(min: Int) = Cond.PressureAtLeast("lua_nova", min)
fun luaAntes(max: Int) = Cond.PressureBelow("lua_nova", max)

/** Ação demorada na Brisaleira II: avança o relógio das duas noites em uma vigília. */
fun vazante(n: Int = 1) = Effect.Pressure("duas_noites", n)
