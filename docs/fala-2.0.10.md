# Fala 2.0.10 — prompt com exemplos e entonação na voz

Rodada aprovada pelo dono ("Vamos na 1 e 3 então"): (1) prompt e exemplos para
o Mestre IA falar melhor; (3) entonação na voz. A queixa era fala simples/rasa
em pontuação, entonação e humor. A camada 2 (reescrever falas do roteiro) não
entrou nesta rodada.

Base: `main` (manutenção pós-2.0.9 já mesclada nela). Branch de trabalho
`feature/fala-2.0.10`; validação do modelo real em `auditoria/mestre-2.0.10`;
publicação em `publicacao/v2.0.10` (versionCode 48).

## Camada 1 — prompt e exemplos (`Master.kt`, `Personality.kt`)

O prompt de sistema mandava o contrário do que se queria: "frases curtas",
"uma ideia por frase", "evite floreios, comparações" e "preserve a frase".
Isso achatava narração e fala de NPC. Mudanças:

- **Ritmo**: alternar frase curta que bate com frase longa que respira com
  vírgulas; dizer quem age, o que acontece e o que muda (clareza mantida).
- **Pontuação como entonação**: `?` na pergunta de verdade, `!` só no susto,
  na ordem ou na alegria forte, reticências na hesitação, travessão para
  cortar ou destacar; não terminar toda frase do mesmo jeito. O texto é lido
  em voz alta, então a pontuação vira pausa e tom na camada 3.
- **Humor com limite**: comentário seco, comparação simples do dia a dia e
  reação humana quando a cena permite; recolher no perigo, no luto e no
  terror; nunca piada dos jogadores nem quebrar a cena para ser engraçado.
- **Cada personagem do seu jeito**: fofoqueiro enrola e ri, guarda é seca e
  irônica, jovem nervoso atropela as palavras, vilão educado nunca levanta a
  voz. Personalidade e humor atual (2.0.9) mandam no tom; a informação é a
  mesma.
- **Exemplos de tom (few-shot)** no prompt de sistema, marcados como
  não-fatos ("não copie as palavras, copie o ritmo"): narração, taverneiro
  fofoqueiro, guarda seca, anciã mordaz, jovem nervoso e vilão educado. No
  terror, exemplos de contenção (narração, dona de pensão cansada, médico
  apreensivo), sem graça.
- **Tarefa da fala de NPC**: começar reagindo à pergunta (surpresa, graça,
  desconfiança, cansaço conforme personalidade e humor), depois entregar o
  fato oficial; variar o tamanho das frases; pergunta de volta quando couber;
  humor só se combinar com personagem e humor atual (rancoroso ou com medo,
  nada de graça); não repetir as palavras da pergunta nem começar sempre do
  mesmo jeito; evitar frase genérica. Teto da fala: 140 → 160 tokens.
- **Tarefas de narração** (cena e resultado): frase curta que fisga, detalhe
  concreto (som, cheiro, gesto), fala de quem está presente soando como
  gente; no resultado, frase curta quando foi por pouco ou doeu.
- **Temperatura**: cena 0,45 → 0,55; resultado 0,45 → 0,5. Fala de NPC segue
  0,6 com as novas tentativas mais frias (0,25 e 0,05) se uma guarda falhar.
- **Humor atual (`Personality.kt`)**: os tons ganharam instrução de
  pontuação — medo hesita com reticências, rancor é curto e cortante sem
  graça, gratidão pode ter uma graça breve, etc.

### Guardas (nada enfraquecido)

As frases críticas do prompt de sistema ficaram palavra por palavra: só os
FATOS fornecidos, não inventar pistas/segredos/itens/recompensas, nunca
revelar o não descoberto, nunca decidir dado, não falar de mecânicas. Fora do
prompt, tudo igual: a IA só produz texto, `SpoilerGuard` e `conveys` mandam
na fala (com as novas tentativas mais frias), recompensa só via
`rewardLedger`, modo guiado identificado como guiado. Teste determinístico
(`FalaTest`) confere estilo, exemplos por clima e as guardas no prompt, e que
a tarefa da fala pede reação/pontuação/humor sem trocar a fonte do fato.

### Custo em tokens

Medido em caracteres do prompt de sistema montado (o teste imprime por
campanha) e convertido a ~3–3,5 caracteres/token, típico do Qwen2.5 em
português:

- Antes: template de ~1.529 caracteres (fantasia, sem o resumo do mundo).
- Depois: template de ~2.498 caracteres + exemplos de ~944 (fantasia) ou
  ~544 (terror).
- Acréscimo: ~1.913 caracteres ≈ **550–640 tokens** na fantasia e ~1.513 ≈
  **430–500 tokens** no terror, sempre no prefixo estável do sistema (o
  cache do modelo reaproveita entre chamadas; o contexto é 4096).
- A tarefa da fala de NPC cresceu ~450 caracteres (~130 tokens) só nas
  chamadas de diálogo.

Se o aparelho mostrar lentidão na primeira resposta ou queda de qualidade por
contexto cheio em campanha longa, o primeiro corte é reduzir os exemplos de
seis para três — o teste de orçamento (`< 5200` caracteres de sistema) avisa
se crescer de novo.

## Camada 3 — entonação (`Speech.kt`, `Narrator.kt`)

A voz neural (Piper) **não aceita marcação de prosódia** (sem SSML): a entrada
é fonema + pontuação. Então a entonação é feita por segmentação, pausa e
fatores de ritmo/tom por trecho — os mesmos nos dois mecanismos:

- `SpeechSegment` ganhou `rateFactor` e `pitchFactor` (1 = normal).
- **Pausa pela pontuação**: cláusula 130 ms (`;` 180, `:` 160), ponto final
  180, exclamação 320, pergunta 340 (`?!` 360), reticências 480, troca de voz
  300, parágrafo 560. Antes era 180/260/520 para tudo.
- **Prosódia pela pontuação**: pergunta ritmo 0,97 e tom 1,07; exclamação
  1,04/1,08; `?!` 1,02/1,10; reticências 0,88/0,95 (arrasta e desce); frase
  curta e seca de personagem ("Demoraram.") 0,94/0,98 com pausa de troca de
  voz; palavra gritada em maiúsculas ganha tom.
- **Frase longa quebra nas cláusulas** (`;`, `:`, travessão) acima de 120
  caracteres, com os dois lados substanciais, para a voz respirar em vez de
  achatar num bloco só. Nenhuma letra some (teste confere).
- **Fusão de frases curtas** só na narração e só quando a seguinte termina em
  ponto final: pergunta, exclamação, hesitação e fala curta de personagem
  não achatam mais na frase seguinte.
- **Aplicação**: no Android, velocidade/tom do trecho multiplicam os ajustes
  do jogador (com os tetos de sempre) e a pausa é silêncio enfileirado; na
  voz neural, o ritmo entra no `length_scale` e o tom no `repitch`, e a
  pausa vira silêncio entre sínteses. Personagem continua com outra voz
  (Cadu) ou tom 0,86 sem ela; terror continua mais lento e grave por cima.
- **Correções da 2.0.8.8 intactas**: interrupção (`stopNeural`/`tts.stop`),
  teto de 220 caracteres por trecho neural, uma fonte de cada vez e fallback
  para o TTS do Android se a voz neural falhar. Teste confere teto e texto
  sem letras.

A prévia de voz nos ajustes agora mostra exclamação, reticências e pergunta
na mesma fala.

## Testes

- `FalaTest` (novo, determinístico): prompt com estilo/exemplos/guardas e
  orçamento, exemplos por clima, tarefa da fala capturada de um backend falso,
  tons do humor, pausa e prosódia por pontuação, fala curta sem achatar,
  quebra em cláusula sem perder letras, palavra gritada, teto de frase.
- Suíte do engine completa verde localmente: **258 testes OK** (248 anteriores
  + 10 do `FalaTest`), incluindo a simulação em massa. Prompt de sistema
  montado: 3.914 caracteres (Brisaleira), 4.123 (Coroa de Brasa), 3.489
  (terror) e 4.254 (Brisaleira II).
- Modelo real: workflow **Mestre local Qwen** (`mestre.yml`), execução #37
  (run 50205719945) na branch `auditoria/mestre-2.0.10`, commit `13c6b62`:
  **os 5 jobs verdes** — `gramaticaJsonDaAcaoLivre` (6m41, inclui fuga de
  roteiro e pesca de segredo), `campanhaDeTerrorComIA` (22m25),
  `campanhaCompletaComIA` (32m19), `capitulo2DaBrisaleiraComIA` (33m43) e
  `campanhaMedievalComIA` (34m29). Sonda não é validação; nenhum `probe(`
  foi usado.

## Amostras antes/depois

Limitação registrada: o workflow imprime o fim das transcrições no log do
job, mas o log exige login no GitHub e não foi acessível nesta rodada — não
há amostras antes/depois extraídas do modelo real. O que dá para comparar
sem log é o alvo de estilo: antes, a instrução era frase curta e simples
("evite floreios"); depois, os exemplos de tom acima são o padrão pedido ao
modelo, e a tarefa da fala exige reação antes do fato. A comparação de
verdade fica para o playtest no aparelho (e para uma próxima rodada com o
log aberto pelo dono).

## Limites e playtest

- Exemplo no prompt não garante humor no aparelho: o Qwen2.5-1.5B pode copiar
  o ritmo ou pode ignorar; só o playtest diz se a fala ficou viva sem virar
  caricatura nem atrasar a resposta.
- Prosódia é fator fixo por pontuação, não atuação: pergunta sempre sobe o
  mesmo tanto. Se soar exagerado ou tímido, os fatores estão num lugar só
  (`SpeechScript.prosody` e as constantes de pausa).
- Quebrar em cláusulas aumenta o número de sínteses neurais por parágrafo
  (trechos menores, primeira frase mais rápida); aparelho lento pode notar
  mais pausas entre trechos.
