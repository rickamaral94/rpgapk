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
4. **Workflow que preserva evidência** (`.github/workflows/mestre.yml`): o passo de
   teste não morre mais no `grep`; ele imprime motivo da falha e fim das
   transcrições passe ou falhe, mantém o código de saída do Gradle e publica
   transcrições + relatórios como artefato `mestre-<caso>` por 30 dias.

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
