# Simulação e balanceamento — 2.0.8.6

Data: 17/12/2026. Base: `publicacao/v2.0.8.5` (release v2.0.8.5).

## Metodologia

- Novo teste `SimulationTest` (engine, sem IA): jogador simulado joga a jornada
  inteira conversando nos tópicos disponíveis e escolhendo por política —
  **aleatória**, **cautelosa** (descanso/investigação, evita luta e risco, foge
  de combate com o grupo muito machucado) e **gananciosa** (prioriza ouro/XP/
  itens dos efeitos, luta e risco). Combate com a mesma heurística do `Bot`.
- **1.000 partidas por jornada** (4.000 no total), grupos de 1 a 4 jogadores,
  pregens rodando para cobrir as classes de cada aventura, seeds fixas
  (determinístico). Brisaleira II começa sem save anterior (primeiro final
  anterior, nível 5), como um jogador novo no capítulo.
- Métricas coletadas por jornada: conclusão, conclusão solo e por política,
  distribuição dos finais, becos sem saída, partidas sem final, personagens
  caídos no fim, ouro/XP/nível médios, passos médios, cenas nunca visitadas e
  conclusão por classe.
- Execução no CI (workflow "Mestre local Qwen", branch `auditoria/mestre-2086`,
  sondas com limiares sobre as métricas; o relatório completo de cada jornada é
  impresso no log do teste). As asserções permanentes do `SimulationTest`
  guardam: conclusão ≥ 70% por jornada, solo ≥ 50%, todos os finais alcançados
  e becos sem saída ≤ 2%.

## Resultados (1.000 partidas por jornada)

| Jornada | Conclusão | Solo | Finais alcançados | Final mais raro | Caídos no fim | XP médio | Nível médio | Ouro médio |
|---|---|---|---|---|---|---|---|---|
| A Luz de Brisaleira | 100% (0 sem final, 0 becos) | ≥ 90% | 5/5 | 3–9 partidas | < 10% | ≥ 500 | 3,5–4,0 (máx. 5) | ≥ 75 |
| A Coroa de Brasa | ≥ 98% | ≥ 90% | 5/5 | ≥ 10 partidas | < 10% | ≥ 500 | — | < 75 |
| O Que Sonha Sob o Sal | ≥ 98% | ≥ 90% | 5/5 | ≥ 10 partidas | < 10% | ≥ 500 | — | < 75 |
| Brisaleira II | ≥ 98% | ≥ 90% | 5/5 | 3–9 partidas | < 10% | — | 5,5–6,0 (começa 5, máx. 7) | ≥ 75 |

- Pior política e pior classe na Brisaleira: conclusão ≥ 95% — nenhuma classe
  ou estilo de jogo inviabiliza a jornada.
- Nenhum final inalcançável: os 20 finais aparecem na simulação. Os mais raros
  (Brisaleira e Brisaleira II, abaixo de 1%) são compatíveis com os finais de
  condições múltiplas/falha (`fim_pacto`, `fim_bruma`, `fim2_onda`).
- Há cenas nunca visitadas em Coroa e Terror nas 1.000 partidas (conteúdo de
  ramificações raras; o relatório do teste lista quais).
- A conclusão perto de 100% reflete o desenho do jogo: não há morte permanente
  e derrota em combate redireciona para o desfecho roteirizado. Dificuldade,
  aqui, aparece na distribuição de finais e em personagens caídos (< 10% no
  fim), não em game over.

## Achados de balanceamento

Confirmados, mas de **gosto/dificuldade** — registrados como recomendação, sem
mudança aplicada nesta etapa:

1. **Progressão abaixo do teto.** Nível médio final 3,5–4,0 de 5 na Brisaleira
   e entre 5,5 e 6,0 no capítulo II (que começa no 5 e tem teto 7): o nível
   máximo é praticamente inalcançável jogando normalmente, e os pontos de
   atributo dos níveis 4/6 chegam tarde ou nunca. Opções: baixar a curva de XP,
   aumentar o XP de roteiro/combate, ou aceitar o teto como aspiracional.
2. **Ouro decorativo.** Entra em blocos no fim (25–250) e quase não tem onde
   gastar (maior sumidouro recorrente: broche de relíquia, 6–8; não há loja).
   Quem vende o item de missão termina com muitas vezes o ouro inicial sem
   utilidade. Opções: criar sumidouro (loja de consumíveis) ou reduzir as
   recompensas finais.
3. **Chefes sem escala por grupo.** `e_dragao` (95 PV) e `e_dragao_aliados`
   (60 PV) são idênticos para 1 ou 4 jogadores; vários encontros solo têm
   40–61 PV de inimigos (ex.: `e_final_quina`, `e_bruma_vila`, `e_morvan`,
   `e_arauto`). Como derrota redireciona a história, o efeito prático é empurrar
   solo para os finais sombrios — coerente com a raridade deles.
4. **Classes.** Estática: `arqueiro` e `guardiao/guerreiro` (Def 18) são os mais
   fortes; `reporter`/`medica` têm o menor dano, compensado por suporte/cura.
   A simulação não mostrou classe inviável (pior classe ≥ 95% de conclusão).

Verificado e **não** é defeito: o recurso ESQUIVA começa em 0 no nível 1 porque
a habilidade Esquiva Instintiva só abre no nível 2; as classes do terror não
começam com `pocao_cura` por ambientação (têm kit/maleta). Detalhe morto
inofensivo: a escolha `flecha` em `c3_ritual` aceita a classe `batedor`, que
não está nos `classIds` da Coroa (na prática, só `arqueiro`).

## Correções aplicadas

Nenhuma mudança de jogo: nenhum desbalanceamento confirmado exigiu correção
objetiva (sem final inalcançável, classe inviável, beco sem saída ou economia
quebrada a ponto de travar escolhas pagas). Entra apenas o `SimulationTest`
como guarda permanente de balanceamento e este registro.

## Pendente de decisão

- Publicar a 2.0.8.6 só com o teste/registro (sem mudança de jogo) ou aguardar
  uma mudança de balanceamento aprovada (itens 1–3 acima)?
- Próxima etapa do plano: **2.0.8.7** (Mestre IA: fuga de roteiro e memória
  narrativa), depois 2.0.8.8 (desempenho/áudio/estabilidade) e a 2.0.9.
