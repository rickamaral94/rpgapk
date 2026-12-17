# 2.0.8.8 — Desempenho, áudio e estabilidade

Auditoria sem aparelho físico, sobre a `publicacao/v2.0.8.7` (9854277). Correções só onde o
problema era confirmado no código e a correção é segura; o que depende de aparelho ou é
arriscado ficou registrado como recomendação, não aplicado às cegas.

## Medições

| Item | Medição |
|---|---|
| APK da release v2.0.8.7 | 79.987.189 bytes (~76,3 MiB), universal (arm64-v8a + x86_64) |
| `assets/img` | 371 imagens, 45.854.644 bytes (~43,7 MiB) — maior fatia do APK |
| `assets/audio/musica` | 20 trilhas, 5.454.660 bytes |
| `assets/audio/sfx` | 28 efeitos, 405.869 bytes |
| Config de voz no APK | 2 arquivos JSON (~12,5 KB); modelos Piper (~63 MB cada) são baixados |
| Cache de arte | LruCache de 32 MiB, decode fora da main (pool de 2 threads), `inSampleSize` |
| Release | `isMinifyEnabled = false`, `useLegacyPackaging = true`, `largeHeap = true`, jpg sem compressão |

## Correções aplicadas

### Voz neural e TTS (`Narrator.kt`, `NeuralVoice.kt`, `Speech.kt`)
1. **`speaking` preso em `true`** — interromper a fala neural (desligar a voz neural nos
   ajustes, trecho sem letras) não limpava o estado: a música ficava duckada a 35% e o
   ambiente suprimido até outra fala completar. `stopNeural()` agora limpa, e `speaking`
   liga já ao enfileirar a fala (duck reage durante a síntese da primeira frase).
2. **Frase longa = síntese bloqueante gigante** — a voz neural usava o teto padrão de
   3.800 caracteres; parágrafo de IA só com vírgulas virava uma síntese só, de minutos,
   sem cancelamento possível. Agora o teto neural é 220 caracteres e o corte prefere
   vírgula/ponto-e-vírgula. Regressão em `SpeechTest`.
3. **Fontes de voz sobrepostas** — falar pela neural não parava o TTS e vice-versa;
   trocar de mecanismo/recarregar vozes também não. Agora cada início de fala para a
   outra fonte, e `setNeural`/`selectEngine`/`reload` chamam `skip()`.
4. **Falha neural fechava sessões ONNX de outra thread** — `neuralBroke` rodava na Main
   e fechava sessões que o produtor podia estar usando (risco de crash nativo), e o
   fallback falava por cima do áudio já enfileirado. Fechamento agora vai para a linha
   da síntese e o `PcmPlayer` para antes do fallback.
5. **`AudioTrack` não inicializado = narração muda sem aviso** — agora é tratado como
   falha neural e cai para a voz do Android. `drain()` ganhou prazo (trilha pausada por
   fora não prende a fala nem o duck).
6. **Regex recompiladas por frase** em `Speech.kt` — içadas para constantes.
   `OrtSession.SessionOptions` agora é fechado (vazamento nativo pequeno por carga).

### Música e efeitos (`AudioDirector.kt`, `GameViewModel.kt`)
7. **`played` crescia sem limite** a sessão inteira (só serve para teste) — mantém os
   últimos 200.
8. **Efeito agendado tocava em segundo plano / após fechar a campanha** — geração de
   agendamento invalidada ao sair do primeiro plano e ao fechar a campanha; `sfx()`
   não toca fora do primeiro plano.
9. **Música que falhava nunca se recuperava na mesma trilha** — o erro limpava o player
   mas não `currentTrack`, e pedir a mesma trilha retornava cedo. Agora limpa os dois.
10. **Fade-out saltava para o volume cheio** ao trocar de trilha durante o fade-in —
    parte do volume de fato aplicado; runnable de fade-out é cancelável.

### Salvamento (`Saves.kt`)
11. **Campanha com arquivo principal corrompido sumia da lista** mesmo com `.bak`
    íntegro (o `load` já recuperava). `list()` agora cai para a cópia. Regressão em
    `SaveAndCampaignTest`.
12. **Gravação sem `fsync`** — o `.tmp` agora sincroniza antes do rename atômico, e
    `delete()` remove também um `.tmp` esquecido.
13. **Importações sem teto** — importar modelo/voz copiava o arquivo inteiro antes de
    conferir o tamanho (arquivo de vários GB enchia o aparelho) e importar backup lia
    tudo em memória sem limite (OOM). Agora a cópia aborta ao passar do tamanho esperado
    e o backup tem teto de 16 MB. `cpuSupportsModel()` também lia `/proc/cpuinfo` duas
    vezes por chamada de `requirements()`.

## Achados registrados para depois (sem correção nesta etapa)

- **Custo por ação cresce com o diário**: salva a cada ação + 2–3 serializações JSON
  completas do estado por ação (save, `deepCopy`, dado animado), sem poda do `log`;
  `list()` decodifica cada save inteiro só para o resumo. Medir com um
  `PerformanceTest` de bytes/contagens (determinístico) antes de mexer em poda de log
  ou resumo leve — poda mexe em save e exige migração testada.
- **Arte**: sem deduplicação de decode em voo; cena sempre em resolução cheia mesmo em
  tela estreita; retrato de fala decodifica 384×384 para exibir ~112 dp.
- **Baseline Profile** exige aparelho/emulador com macrobenchmark.

## Recomendações que precisam de decisão/aparelho (não aplicadas)

- **R8/shrink (`isMinifyEnabled`)**: o código Kotlin/Compose é fração pequena dos
  ~76 MiB; o ganho seria modesto e o risco é real sem aparelho (JNI do llama.cpp,
  ONNX, serialização). Se for ligar, precisa de regras de keep + teste instrumentado
  do caminho completo (abrir campanha, Mestre IA, voz neural) antes de publicar.
- **ABI splits**: publicar APKs por ABI cortaria a biblioteca nativa duplicada
  (x86_64 só serve a emulador), mas muda o fluxo de distribuição manual — decisão do
  Ricardo. Alternativa simples: manter universal.
- **`largeHeap`/`useLegacyPackaging`**: o legacy packaging comprime as `.so` no APK
  (ONNX ~40 MB sem compressão) ao custo de extração na instalação; `largeHeap` ajuda
  com modelo + voz + arte residentes. Mexer sem medir em aparelho fraco é chute.
- **Audio focus**: música, narração, TTS e efeitos não pedem foco; ligação ou outro
  app sobrepõe o jogo. Implementar e validar com ligação/outros apps no aparelho.
- **Narração em segundo plano**: hoje continua falando ao sair do app — decidir se é
  o comportamento desejado e registrar; se não, parar no `onStop`.
- **Cadu carrega no meio da primeira fala de personagem** (sessão ONNX de ~63 MB) e o
  aquecimento só cobre o Faber. Aquecer os dois custa memória; medir em aparelho fraco.
- **Pronúncia para escuta**: siglas de 4+ maiúsculas não soletradas, decimal com
  vírgula ("1,50"), abreviações por substring. Só o ouvido valida.
- **Threads do ONNX (até 4) + Mestre IA + renderização** em aparelho fraco podem
  picotar a narração; o app já avisa quando o fator de tempo real passa de 1.

## Limites desta etapa

Sem aparelho físico: nada de bateria, memória residente, tempo de resposta do modelo
local nem comportamento com outros apps foi medido. As correções de áudio/voz são de
estado e concorrência, revisadas no código; a validação audível fica para o playtest.
