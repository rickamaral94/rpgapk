# Voz neural: conferência do fonetizador

O app fala com vozes Piper (VITS, pt-BR) rodando no próprio aparelho. O Piper normalmente usa o eSpeak NG para
transformar texto em fonemas, mas o eSpeak NG é GPL e **não vai no app**. O app usa um fonetizador próprio,
escrito do zero em Kotlin (`engine/.../voice/PtPhonemizer.kt`), mais um léxico curto de exceções
(`engine/src/main/resources/cronicas/engine/voice/pt_br_lexico.txt`).

O eSpeak NG e o `piper-tts` servem só aqui no computador, como régua: as vozes aprenderam a pronúncia que o eSpeak
gera, então medimos o quanto o fonetizador próprio chega perto dela.

## Gerar a referência

1. Corpus (todo texto que o narrador fala nas três aventuras; opcionalmente as falas da IA de uma partida gravada):

       RPG_VOICE_CORPUS=/tmp/voz/jogo ./gradlew :engine:test --tests cronicas.engine.VoiceCorpusDump
       RPG_VOICE_CORPUS=/tmp/voz/ia RPG_VOICE_EXTRA=transcricao.txt ./gradlew :engine:test --tests cronicas.engine.VoiceCorpusDump

2. Fonemas de referência, com `piper-tts` 1.9.1 (traz o eSpeak NG que as vozes usaram) e uma voz pt-BR:

       python3 tools/voice/referencia.py /tmp/voz/jogo/corpus.txt /tmp/voz/jogo/ref.jsonl pt_BR-faber-medium

3. Medir (e, com `RPG_VOICE_LEX`, regenerar o léxico a partir do primeiro arquivo):

       RPG_VOICE_REF=/tmp/voz/ia/ref.jsonl:/tmp/voz/jogo/ref.jsonl RPG_VOICE_LEX=/tmp/voz/lex.txt \
         ./gradlew :engine:test --tests cronicas.engine.VoiceG2PEval

## Resultado atual

| Conjunto | Só regras | Regras + léxico | Erro por fonema |
|---|---|---|---|
| Texto das três aventuras (39 162 palavras) | 55,9% | 98,3% | 0,38% |
| Aventuras + falas da IA (48 968 palavras) | 55,6% | 98,3% | 0,37% |
| Palavras que só a IA usou, com o léxico tirado só das aventuras (1 159) | — | 92,2% | — |

"Só regras" fica baixo por causa das palavras gramaticais átonas ("a", "de", "o", "que"), que o eSpeak lê sem acento;
o léxico cobre essas. A última linha é o teste honesto para texto novo da IA: palavras que o léxico nunca viu. Os erros
que sobram são quase todos de timbre de "e"/"o" (aberto ou fechado) e de casos em que o próprio eSpeak varia.
