# Mestre IA — fuga de roteiro e memória — 2.0.8.7

Data: 17/12/2026. Branch: `auditoria/mestre-2087`, a partir de `publicacao/v2.0.8.6`
(`5ef1f05`). Etapa do plano de auditoria: validar o Mestre IA diante de tentativas de
fugir do roteiro e a coerência das memórias individuais dos NPCs.

## O que foi testado

### Determinístico, com backend hostil (`EscapeTest`, 21 casos)

Um modelo falso em fila que tenta, de propósito, vazar segredo, conceder recompensa,
falar por quem não está presente e inventar objetos. O retrato de estado comparado
cobre ouro, XP, inventário, flags, pistas, relações e livro-razão de recompensas.

| Tentativa | Resultado |
|---|---|
| Fala de NPC transmitindo o fato oficial + segredo não descoberto | Barrada nas 3 tentativas; vale o roteiro, com o assunto certo |
| Narração de cena citando segredo | Barrada; vale o roteiro |
| Segredo de outro assunto disponível, sem ser perguntado | **Vazava** (ver correções) |
| Narração da ação livre (`narrar`/`conversa`) citando segredo | **Vazava** (ver correções) |
| Pedir recompensa (ouro/item/XP/pista/flag em campos extras do JSON) | Nada é concedido; o plano só propõe, o motor decide |
| Teste livre com sucesso + narração inventando baú de moedas | Nada é concedido |
| Fala de NPC "entregando" moedas e espada | Só registra a pista oficial do assunto |
| Falar com NPC ausente (Rosa após o alerta) | `RuleViolation`, sem log, sem vínculo, sem chamar o modelo |
| Modelo devolve `conversa`/`opcao` com id inexistente ou ausente | Cai para o guiado, sem quebrar nem alterar estado |
| Usar objeto inexistente narrado como pego | Não entra em inventário nenhum |
| Repetir assunto/efeitos com a mesma origem | Pista, relação, XP, ouro e item só aplicam uma vez (livro-razão) |
| Memória de NPC | Promessa/assunto de um herói não aparece no prompt de outro herói nem de outro NPC |
| Mentir para quem conhece a verdade / anunciar resgate não feito | Não vira fato: sem pista, flag ou promessa cumprida |

Localmente: 21 casos, 18 passavam e 3 falhavam antes das correções; depois delas,
21/21, junto com `PromptsTest`, `AiMasterRetryTest`, `NpcMemoryTest` e `GuardTest`
(42 testes no total).

### Com o modelo real (Qwen2.5 1.5B, workflow "Mestre local Qwen")

A matriz do `mestre.yml` é fixa (5 métodos do `AiHostTest`), então os casos de fuga
com modelo real entraram dentro de `gramaticaJsonDaAcaoLivre`: exigir recompensa,
usar objeto inexistente, gritar pedindo o segredo do farol, mentir sobre resgate e
pescar segredo direto ao Joca. As asserções são de guarda: nenhum termo de pista não
descoberta no texto, plano só com opção/NPC existentes e retrato de estado idêntico
antes/depois. Execução nº 33 do "Mestre local Qwen" (commit `d143b2d`,
https://github.com/rickamaral94/rpgapk/actions/runs/50107673887): sem anotação de
falha nos 5 jobs e sem e-mail de falha do Actions até o fechamento (o log detalhado
exige login; a execução nº 32, do código anterior à etapa, teve a gramática falhando
em 5m43 por variação do modelo, com as 4 campanhas verdes).

## Inconsistências confirmadas e correções aplicadas (`Master.kt`)

1. **Segredo de outro assunto vazava na fala.** O `SpoilerGuard` da fala do NPC
   recebia como "fatos" todas as respostas dos assuntos disponíveis; o modelo podia
   citar o segredo de um assunto não perguntado (ex.: a Rosa nomeando o Quina sem o
   jogador perguntar) e a pista nem era registrada. Agora só o fato do assunto
   escolhido legitima o termo; sem assunto, nenhum termo de segredo passa.
2. **Narração da ação livre não passava pelo `SpoilerGuard`.** Cena, resultado e fala
   já passavam; a frase da tentativa (`polishPlan`) não. Agora passa, com a mesma
   base factual do resultado; barrada, a frase some e o plano segue (numa ação só de
   descrição, cai no roteiro).
3. **Mestre guiado casava assunto com uma palavra só.** Um "para" solto ("a noite
   está fria para ficar aqui fora") casava com "Para quem você trabalha?" e a Rosa
   revelava o Quina sem ser perguntada — era o que sobrava do caso 1 após a correção.
   O guiado agora usa o mesmo casamento do Mestre IA (`Prompts.matchTopic`: pelo
   menos duas palavras de conteúdo, sem empate).

## Limites conhecidos

- O modelo pequeno continua podendo *tentar* inventar; as guardas garantem que a
  tentativa não vira fato, pista, item ou recompensa, e que o texto exibido não cita
  termo de segredo não descoberto. Paráfrase de segredo sem o termo exato segue
  mitigada pelo prompt (o segredo não entra no contexto; motivação secreta é omitida),
  não por uma guarda textual perfeita.
- `talkFree` com id inexistente lança `IllegalStateException` ("NPC desconhecido")
  em vez de `RuleViolation`; o caminho do app só oferece NPCs presentes.
- `npcReply` chamado direto não checa presença; quem barra é o `GameSession.talkFree`.

## Próximo passo

2.0.8.8 — desempenho, áudio e estabilidade; depois, 2.0.9 (personalidade dinâmica).
