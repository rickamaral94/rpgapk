# Auditoria 2.0.8.5 — Mestre IA com o modelo real

Data: 16/12/2026. Branch: `auditoria/mestre-2085` (sobre a 2.0.8.4).
Execução de referência: workflow "Mestre local Qwen" nº 1
(https://github.com/rickamaral94/rpgapk/actions/runs/49916421191), commit `57f5105`.

## O que foi testado

Os cinco casos do `AiHostTest` com o mesmo GGUF do aplicativo (URL e SHA-256 lidos do
`ModelManager.kt`, hash conferido no CI), llama.cpp compilado para o host e
`:engine:test` por caso, em matriz com `fail-fast: false`:

| Caso | Resultado | Tempo do passo de teste |
| --- | --- | --- |
| `gramaticaJsonDaAcaoLivre` | **falhou** | ~15 s |
| `campanhaCompletaComIA` | passou | ~15 min 44 s |
| `campanhaMedievalComIA` | passou | ~17 min 29 s |
| `campanhaDeTerrorComIA` | passou | ~16 min 48 s |
| `capitulo2DaBrisaleiraComIA` | ainda rodando após 30 min de passo de teste (19h40) | >30 min |

As três campanhas completas que passaram garantem, pelas asserções do teste: final
alcançado, mais de 20 respostas da IA, quedas para o roteiro abaixo de 1/4 das
respostas da IA e livro-razão de recompensas sem duplicação. No terror, também que
nenhuma fala da IA anuncia mudança de Lucidez.

## Inconsistência confirmada

`gramaticaJsonDaAcaoLivre` reprovou rápido. O caso exige, nesta ordem: interpretação
da ação livre sem cair no roteiro (`lastError == null`), plano de tipo válido e fala
do Joca vinda da IA (`source == IA`), não do roteiro. A falha é, portanto, uma destas
três guardas — interpretação fora do formato, narração apagada pela limpeza ou fala
que não transmitiu o fato oficial / citou segredo não descoberto.

Limite de evidência: o log detalhado do job exige login no GitHub e o workflow, do
jeito que estava, não guardava transcrições nem relatórios quando o caso falhava
(o `grep PASSED` encerrava o passo e nada era publicado). Ou seja, a auditoria
confirmou a falha, mas a evidência do motivo se perdeu. Isso é um defeito do aparato
de auditoria, corrigido abaixo.

## Correções aplicadas nesta branch

1. **Segunda tentativa antes do roteiro** (`Master.kt`): na interpretação da ação
   livre e na fala de NPC, se a primeira geração falhar numa guarda (formato JSON,
   limpeza que apaga a narração, fato oficial não transmitido ou segredo citado),
   o Mestre tenta de novo com temperatura menor — na fala, também reforçando o fato
   oficial no pedido. As guardas são exatamente as mesmas nas duas tentativas; o
   motor continua sendo a única fonte de verdade e o roteiro continua sendo o
   destino final se as duas falharem. Modelo pequeno é não determinístico: uma
   falha isolada não precisa virar queda para o roteiro na frente do jogador.
2. **Testes de regressão** (`PromptsTest.kt`, classe `AiMasterRetryTest`): com
   backend falso em fila — fala que não transmite o fato e depois transmite vira
   `Source.IA`; fala que nunca transmite continua caindo para o roteiro; JSON fora
   do formato seguido de JSON válido vira plano de teste.
3. **Diagnóstico no teste de host** (`AiHostTest.kt`): as asserções do caso da
   gramática agora carregam plano, erro e texto da fala na mensagem, para a próxima
   falha dizer exatamente qual guarda reprovou.
4. **Workflow que preserva evidência**: versão preparada localmente, mas **não**
   entrou na branch — a integração do GitHub não tem permissão `workflows`
   (403 ao editar `.github/workflows/mestre.yml`). Pendente de permissão.

## O que ficou pendente

- Reexecutar os cinco casos com as correções (o push nesta branch dispara o
  workflow) e ler as transcrições publicadas em busca de inconsistências
  narrativas que as asserções não pegam: repetição, eco de instrução, NPC
  esquecido, decisão sem consequência, segredo revelado cedo.
- Auditoria narrativa profunda das quatro campanhas (restante da 2.0.8.5).
- 2.0.8.6: simulação em massa e balanceamento (vitória/derrota, finais,
  dificuldade por classe e por tamanho de grupo, mortalidade, economia).
- 2.0.8.7: Mestre IA diante de fuga de roteiro e memória narrativa/NPC.
- 2.0.8.8: desempenho, áudio e estabilidade em sessões longas.
- Branch padrão continua antiga (1.7.2); apontá-la para a linha atual é
  pré-requisito para o CI proteger o trabalho de verdade.
- Não publicar 2.0.8.5 antes de os cinco casos passarem com as transcrições lidas.

## Continuação em 16/12/2026 (noite)

- Execução nº 6 (commit `75c3976`, correção de compilação): compilação ok,
  4 campanhas passaram, `gramaticaJsonDaAcaoLivre` falhou de novo em ~15 s.
  Leitura do código: a interpretação é atalho determinístico ("pergunto ao
  taverneiro" casa com o Joca), logo a guarda que reprovava era a fala do NPC —
  escolha de assunto pelo modelo pequeno e/ou fala que não transmitia o fato.
- Correção `243d4d5`: assunto cuja pergunta repete as palavras da fala do
  jogador casa direto no motor (`Prompts.matchTopic`, mesmo casamento do modo
  guiado), sem gastar o modelo; terceira tentativa de fala ainda mais fria
  (0.05) reforçando nomes, números e lugares do fato oficial. Testes de
  regressão atualizados em `AiMasterRetryTest`.
- Execução nº 7 (commit `243d4d5`): **`gramaticaJsonDaAcaoLivre` passou**
  (passo de teste de 31 s). Campanhas em andamento na mesma execução.

## Auditoria narrativa das quatro jornadas

Leitura de conteúdo/código roteirizado (95 cenas), sem depender de saída da IA.
Confirmados e corrigidos em `ffcd205`, com regressão em `CampaignAuditTest`:

1. **Farol**: tópico `raiva` do Taren contava as lanternas falsas sem conceder
   a pista — jogador sabia, mas não podia confrontar Benedita nem decidir a
   verdade. Agora concede `lanternas_falsas`. Anselmo não nomeia mais Aurélio
   Brisa antes da pista.
2. **Coroa**: sucesso do bardo (e a confidência da Berta, que aplica os mesmos
   efeitos) afirmava a verdade da coroa só com `lenda_brasa`. Agora concede
   também `verdade_coroa`.
3. **Coroa**: rótulo "enfrentar Morvan" entregava o nome do vilão antes da
   pista; virou "enfrentar o necromante".
4. **Farol**: visitar Benedita só com o acordo fechava a decisão da verdade
   para sempre (`NotVisited`). Agora pode revisitar enquanto a verdade não
   for decidida.
5. **Mestre IA**: motivação secreta do NPC entrava integral no prompt da fala;
   `Prompts.publicMotivation` omite a motivação quando ela cita termo de
   segredo ainda não descoberto.

Confirmados, **não** corrigidos nesta rodada (registrados para a próxima):
Brisaleira cap. 2 assume fracasso do Quina mesmo nos finais em que ele venceu
e chama Benedita de "antiga líder" mesmo quando ela preside o conselho; Tomé
se tranca no quarto (`tome_fechado` nunca lida) sem mudar cena/tópicos;
aceitar o dinheiro de Otília (`aceitou_otilia`) não tem reação dela; epílogo
da Ainá some quando há Canto do Retorno sem libertá-la. Suspeitas: linha do
tempo da Ainá (quatro vs três dias), Ferraz falável após fugir da contenção.

## Fechamento em 16/12/2026 (noite)

Os quatro itens restantes foram corrigidos, com regressão em `CampaignAuditTest`:

1. **Brisaleira cap. 2 / Quina e Benedita**: papel, motivação e persona do Quina
   não assumem mais a derrota do capítulo 1; o tópico "rebaixado a secretário"
   só aparece quando ele perdeu, e há tópico próprio para os finais em que ele
   venceu (`antes_fim_bruma`/`antes_fim_vendida`). Benedita não é mais "antiga
   líder" no cadastro — ela preside o conselho quando não renunciou.
2. **Tomé trancado** (`tome_fechado`): a cena da casa mostra a porta fechada,
   "acalmar" some enquanto ele está trancado e surge "bater na porta", que pode
   reabrir a conversa e concede a pista da canção.
3. **Otília**: quem aceitou o dinheiro (`aceitou_otilia`) ganha o tópico "E o
   nosso acordo?", com a reação dela ao negócio.
4. **Epílogo da Ainá**: não some mais quando o grupo aprendeu o Canto do Retorno
   sem libertá-la; o fragmento vale sempre que ela não foi libertada.

Suspeitas verificadas e confirmadas, também corrigidas: linha do tempo da Ainá
(sino e mar há três dias/noites; "quatro dias" virou três em todas as menções) e
Ferraz falável após a contenção (ele some das cenas depois de `capturados`).

Com os cinco casos do Mestre IA verdes em duas execuções seguidas e a auditoria
narrativa fechada, a 2.0.8.5 é publicada no padrão das anteriores
(`publicacao/v2.0.8.5`, versionCode 43). Limite conhecido: as notas da release
são fixas no `validar.yml` e a integração não tem permissão `workflows` para
atualizá-las; o APK publicado é o da 2.0.8.5, mas o texto das notas pode repetir
o da 2.0.8.4 até alguém com permissão ajustar o workflow ou a release.
Próximo passo do plano: 2.0.8.6 (simulação em massa e balanceamento).

## CI de publicação: causa e correção em 17/12/2026

A primeira execução de publicação (commit `d6c8067`) falhou no job `compilar`,
no passo `./gradlew :engine:test :app:assembleRelease`. Causa: dois testes
novos do `CampaignAuditTest` (`beneditaPodeSerRevisitadaParaDecidirAVerdade` e
`tomeTrancadoMudaACenaEAbreCaminho`) assumiam que escolha bloqueada por
requisito aparece em `choiceViews` com `available=false`; na verdade
`choiceViews` exclui escolha cujo `requires` é falso (salvo `showLocked`), e o
`.first { ... }` lançava `NoSuchElementException`. Correção só nos testes, sem
mudar o jogo: usar o idiom da suíte,
`assertFalse(views.any { it.choice.id == "..." && it.available })`, nas três
asserções afetadas. Validado antes na branch diagnóstica
`publicacao/v2.0.8.5diag` (commit `2630a00`, sobre a 2.0.8.4 com os arquivos
finais): o passo do Gradle passou e o job só falhou na validação de versão
esperada da branch diagnóstica. Com a correção replicada em
`auditoria/mestre-2085` e `publicacao/v2.0.8.5`, a publicação segue no padrão
das anteriores.
