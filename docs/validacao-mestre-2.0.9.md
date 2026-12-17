# Validação do mestre IA na 2.0.9

Workflow "Mestre local Qwen" (`mestre.yml`) sobre o código da 2.0.9, com o
Qwen2.5 1.5B real. `AiHostTest.kt` contém os 5 testes reais e nenhuma
chamada `probe(`.

## Execução #34 — commit `0638828` (a própria 2.0.9 publicada)

https://github.com/rickamaral94/rpgapk/actions/runs/50173849944

| Job | Resultado | Duração |
|---|---|---|
| gramaticaJsonDaAcaoLivre | sucesso | 5m21s |
| campanhaCompletaComIA | sucesso | 20m03s |
| campanhaMedievalComIA | sucesso | 15m17s |
| campanhaDeTerrorComIA | sucesso | 19m25s |
| capitulo2DaBrisaleiraComIA | sucesso | 23m35s |

## Execução #35 — commit `3a15a18` (branch `auditoria/mestre-209`)

https://github.com/rickamaral94/rpgapk/actions/runs/50174296480

| Job | Resultado | Duração |
|---|---|---|
| gramaticaJsonDaAcaoLivre | sucesso | 8m38s |
| campanhaCompletaComIA | sucesso | 19m35s |
| campanhaMedievalComIA | sucesso | 21m27s |
| campanhaDeTerrorComIA | sucesso | 30m42s |
| capitulo2DaBrisaleiraComIA | sucesso | 18m36s |

Modo IA validado na 2.0.9: os 5 jobs reais passaram nas duas execuções.
A contagem de respostas da IA × fallbacks fica nos logs dos jobs, que
exigem login no GitHub para leitura detalhada.
