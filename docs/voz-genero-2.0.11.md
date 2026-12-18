# Voz por gênero do personagem — 2.0.11

Problema relatado no playtest da 2.0.10: personagens femininos falavam com voz
masculina. Causa: toda fala de personagem usava a mesma voz (Cadu na neural,
outra voz ou tom mais grave no Android), sem saber quem estava falando.

## Como ficou

- Cada NPC tem gênero de voz (`Npc.voice`: FEMININO, MASCULINO ou NEUTRO).
  O registro `NpcVoices` (em `Content.kt`) preenche os 38 NPCs das quatro
  jornadas a partir do conteúdo — nome, papel, descrição e pronomes
  (ex.: Ugra é "ela", Vharzul é "ele"). NPC novo sem registro fala neutro
  até ser registrado; a definição pode trazer o gênero explicitamente.
- A fala de NPC carrega o gênero até a voz: `LogEntry.speaker` (nome) →
  `SpeechPart.voice` no `GameViewModel` → `SpeechSegment.voice` no roteiro.
  Narração é sempre neutra e segue com a voz do narrador. Diálogo entre
  aspas dentro da narração, sem falante identificado, segue neutro.
- **Voz neural (Piper):** não há voz feminina em pt-BR no Piper — Faber
  (narrador) e Cadu (personagens) são masculinas. A personagem feminina fala
  com a voz de personagem e o tom subido em 1,22×; o repitch desloca também
  os formantes e o `length_scale` compensa a duração, então não acelera.
  Masculino segue no Cadu (0,97×). Sem o Cadu instalado, a base é o Faber
  com os mesmos fatores.
- **Voz do Android (TTS):** se o mecanismo tem voz feminina/masculina
  instalada (o nome costuma dizer `female`/`male`, ex.:
  `pt-br-x-afs#female_1-local`), cada fala usa a voz do seu gênero. Sem voz
  do gênero, o tom compensa: feminina 1,22×, masculino 0,86× sobre a voz de
  personagem ou do narrador.
- Troca de voz entre falas segue enfileirada como antes: uma fonte por vez,
  interrupção e fallback intactos (correções da 2.0.8.8 preservadas). A
  prévia de voz nos ajustes agora tem narração, fala feminina e fala
  masculina, para ouvir a diferença sem entrar numa campanha.

## Limites

- A voz feminina neural é uma voz masculina com tom/formantes deslocados,
  não uma voz feminina gravada: convence como personagem feminina, mas quem
  conhece o Cadu reconhece a origem. Se um dia houver modelo Piper feminino
  em pt-BR (ou outra voz CC0 compatível), basta adicioná-lo ao
  `NeuralVoiceSpec` e apontar o gênero feminino para ele.
- No Android, a identificação de gênero depende do nome da voz; mecanismos
  que não expõem `female`/`male` no nome caem no ajuste de tom.
- Heróis do grupo não falam por voz (só NPC e narração), então o gênero do
  herói não entra aqui.

## Como calibrar

Os fatores moram num lugar só: `VoiceCasting.pitchFor` em `Speech.kt`
(feminina sem voz própria 1,22; com voz própria 1,05; masculino 0,86/0,97).
Subir a feminina para 1,28 deixa mais aguda e mais artificial; 1,15 fica
mais natural e menos feminina. O teste `VozGeneroTest` guarda os intervalos.
