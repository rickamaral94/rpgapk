# Crônicas da Maré

RPG de mesa de fantasia para Android, com regras d20 próprias ("Maré d20"), criação de personagens
e um **mestre de jogo que roda no próprio aparelho**. De 1 a 4 pessoas jogam no mesmo aparelho, passando-o
de mão em mão, e terminam uma campanha completa sem internet.

- Duas aventuras completas, cada uma em 3 atos, com 5 finais e um epílogo que muda conforme alianças, pistas e escolhas:
  - **A Luz de Brisaleira**: vila de pescadores, farol apagado, contrabandistas e um povo do mar.
  - **A Coroa de Brasa** (nova na 1.1.0): fantasia medieval clássica, com taverna, castelo, cripta, torre de mago,
    toca de goblins, acampamento orc, minas e o covil de um dragão vermelho. Classes próprias: guerreiro, arqueiro,
    ladino, mago, feiticeiro e clérigo. Os monstros são os do folclore europeu (goblins, orcs, esqueletos, carniçais,
    lobos, aranhas gigantes, troll, armaduras animadas e dragão); não usamos criaturas exclusivas de nenhum jogo comercial.
- Mundo, nomes, textos, regras e arte são originais deste projeto.
- Interface, narração e voz em português do Brasil.
- Dado animado, música ambiente que muda com o lugar e efeitos sonoros (novos na 1.2.0), todos originais.

Pacote Android: `io.github.rickamaral94.cronicasdamare` (fixo: não mude, senão o Android trata como outro app).

---

## Instalar

1. Baixe o `CronicasDaMare-<versão>.apk` da página de *Releases* do repositório (ou use o arquivo recebido)
   (SHA-256 do APK na nota de cada versão: [`docs/release-1.2.1.md`](docs/release-1.2.1.md)).
2. No Android, permita "instalar apps desconhecidos" para o navegador ou gerenciador de arquivos usado.
3. Abra o APK e instale. Android 8.0 ou superior.

Atualizações: instale o APK novo por cima. Ele só é aceito se tiver **a mesma assinatura** do anterior
(veja "Assinatura" abaixo). Os saves ficam no aparelho e não se perdem na atualização.

## Os dois mestres

A tela de jogo sempre mostra qual mestre está ativo: **MESTRE IA LOCAL** ou **MESTRE GUIADO · roteiro pronto**.
Cada texto do diário tem uma etiqueta de origem: `IA`, `Roteiro`, `Regras` ou `Jogador`.

### Mestre IA local
- Narra as cenas com palavras próprias, interpreta os personagens e entende **ações livres** digitadas
  ("procuro marcas no chão", "pergunto ao taverneiro sobre os forasteiros").
- Usa o modelo **Qwen2.5 1.5B Instruct (Q4_K_M)**, licença Apache 2.0, executado com llama.cpp dentro do app.
- **Download único de 1,12 GB** (1.117.320.736 bytes). Tela "Mestre IA local" → "Gerenciar" mostra tamanho,
  licença e se o aparelho atende aos requisitos **antes** de baixar:
  - processador ARM64 com instruções *dotprod* (ARMv8.2, a maioria dos celulares de 2018 em diante) ou x86_64;
  - 3 GB de RAM ou mais;
  - ~1,4 GB livres.
- O download usa o gerenciador de downloads do Android (continua em segundo plano; por padrão só em Wi-Fi).
  Depois de baixado, o arquivo é conferido por SHA-256
  (`6a1a2eb6d15622bf3c96857206351ba97e1af16c30d7a74ee38970e434e9407e`) e só então é usado.
- Quem preferir pode baixar o arquivo `qwen2.5-1.5b-instruct-q4_k_m.gguf` no computador
  (https://huggingface.co/Qwen/Qwen2.5-1.5B-Instruct-GGUF) e usar "Já tenho o arquivo .gguf (importar)".
- Depois de instalado, **o jogo não usa a internet**. O botão "Testar o Mestre IA agora" gera um texto real e mostra a velocidade.
- Cada resposta leva de alguns segundos a dezenas de segundos, conforme o aparelho; o texto aparece enquanto é gerado.

### Mestre guiado
- Cenas, falas e consequências escritas à mão. Funciona em qualquer aparelho, sem download.
- Ações livres são reconhecidas por palavras-chave (ex.: "examinar", "escutar", "convencer").
- É usado automaticamente quando não há modelo, quando o aparelho não atende aos requisitos ou se a IA falhar
  numa resposta — e o app **avisa** na tela quando isso acontece. O mesmo save funciona nos dois modos e dá
  para trocar a qualquer momento em "Ajustes".

### A IA não mexe na ficha
O estado oficial (fichas, PV, XP, nível, inventário, condições, turnos, missões, pistas, relações e marcos)
é alterado **somente pelo motor de regras**. A IA recebe um resumo e devolve texto ou *propostas*
(ex.: "isto é um teste de Furtividade, dificuldade média"); o motor valida, fixa a CD **antes** da rolagem,
rola e aplica. Cada recompensa tem uma chave num livro-razão: reabrir o save, pedir para descrever a cena de novo
ou repetir uma resposta **não concede a mesma recompensa duas vezes**. A IA só recebe informações já descobertas,
e um filtro bloqueia segredos de pistas que o grupo ainda não achou.

## Como jogar

- **Nova campanha**: escolha a **aventura**, o mestre e crie de 1 a 4 personagens — no modo **guiado** (passo a passo, com
  recomendações), na **edição livre** (tudo numa página) ou com um **personagem pronto**. Cada escolha mostra o
  efeito em linguagem simples: o que a habilidade faz, quando usar e o que gasta.
- **Vez de quem?** A faixa no topo mostra quem decide agora. Com várias pessoas, aparece a tela
  "Passe o aparelho para…". Dá para trocar o jogador ativo em "Trocar".
- **Testes**: o app mostra perícia, bônus, vantagem/desvantagem e a CD (quando não é secreta). **Toque no d20 da tela**
  (ou em "Rolar o d20"): o app rola o dado com animação, som e vibração.
  - Quem prefere dado de verdade liga "Oferecer a opção de dado físico" em **Música, efeitos e dado**. Aí aparece
    "Vou rolar um dado físico" para digitar o valor, que fica registrado como "dado físico".
- **Dado animado**: a cada rolagem do grupo (testes, ataques, magias) um d20 cai, quica e gira na tela por pouco mais de
  1 segundo, com o som do dado e o celular vibrando; depois para no valor que o motor sorteou e mostra a conta
  (bônus, total, CD ou Defesa) e o resultado.
  - O 20 natural fica dourado e o 1 natural fica vermelho, com som e vibração.
  - Com vantagem ou desvantagem aparecem os dois dados.
  - Com dado físico só aparece o valor digitado.
  - Toque para pular.
  - O número que passa durante o giro é só enfeite: o resultado já está decidido e gravado antes da animação.
- **Música e efeitos**:
  - a trilha muda com o lugar (taverna, vila, floresta, cavernas, castelo, mar, tensão, combate, batalha decisiva, final);
  - há sons de dado, críticos, golpes, flechas, magia, cura, dano, moedas, pistas, nível, vitória e derrota;
  - a música abaixa enquanto o narrador fala e para quando o app sai da tela.
  - Em **Música e efeitos → Ajustar** (tela inicial) ou em **Ajustes** durante o jogo: ligar e desligar música, efeitos,
    dado animado e vibração, com volumes separados.
- **Combate** por turnos, com iniciativa e posições simples: *Perto*, *Longe* e *Atrás de cobertura*.
  Atacar, habilidades, magias, poções, esquivar, esconder, ajudar, estabilizar — e também **negociar, fugir ou se render**.
  Perder uma luta ou falhar num teste nunca trava a campanha: a história segue com consequências.
- **Fichas**, **Diário** (resumo, pistas, missões, personagens, histórico) e **Mapa** (só lugares descobertos).
- **Voz**: a narração é lida pelo TTS do Android (botões Repetir/Pular). Não precisa de microfone.
  - O app escolhe sozinho a melhor voz em português **instalada no aparelho** (pt-BR primeiro, maior qualidade, sem
    depender de internet), lê frase por frase com pausas e usa uma **segunda voz** (ou outro tom) para as falas de personagens.
  - Termos de regra viram fala natural: "2d6+3" é lido "dois dados de seis mais três", "PV" é "pontos de vida".
  - Em **Voz do narrador → Ajustar** dá para escolher a voz, a velocidade, o tom, o mecanismo de voz e ouvir um exemplo.
    Dica: o mecanismo "Fala do Google" com a voz pt-BR de alta qualidade baixada (botão "Instalar vozes") soa bem menos robótico.
  - Sem voz pt-BR instalada, tudo segue em texto.
- **Salvamento automático** após cada decisão. Várias campanhas; "Continuar" volta à última cena.
- **Backup**: "Exportar" grava um `.json` com soma SHA-256; o app relê o arquivo gravado para conferir.
  "Restaurar backup" importa (se a campanha já existir, cria uma cópia "(restaurada)").

## Compilar

Requisitos: JDK 17 ou mais novo, Android SDK 35, NDK `27.2.12479018`, CMake `3.22.1`.

```bash
echo "sdk.dir=/caminho/android-sdk" > local.properties
./gradlew :engine:test          # regras, campanha, saves, mestre guiado (JVM, rápido)
./gradlew :app:assembleDebug    # APK de depuração (assinado com a chave de debug local)
./gradlew :app:assembleRelease  # APK de distribuição (precisa da chave, abaixo)
```

O código nativo (llama.cpp, em `third_party/llama.cpp`, licença MIT) é compilado para `arm64-v8a` e `x86_64`.

### Assinatura
A chave de distribuição **não está no repositório** (`.gitignore` bloqueia `*.jks`, `*.keystore`, `keystore.properties`).
Para gerar o APK de release, crie `keystore.properties` na raiz (fora do git):

```properties
storeFile=/caminho/seguro/cronicasdamare-release.jks
storePassword=...
keyAlias=cronicasdamare
keyPassword=...
```

ou defina `CRONICAS_KEYSTORE`, `CRONICAS_KEYSTORE_PASSWORD`, `CRONICAS_KEY_ALIAS`, `CRONICAS_KEY_PASSWORD`.
Use **sempre a mesma chave**: sem ela, o Android não aceita a atualização por cima da versão instalada.
Certificado (o mesmo de todas as versões desde a 1.0.0; SHA-256):
`DE:28:BB:A0:86:32:51:61:29:15:DA:AD:5B:4F:EF:0C:E4:04:AB:89:25:D2:8A:DD:A6:CA:F8:65:D4:35:62:88`

## Testes

| O quê | Como |
|---|---|
| Regras, combate, progressão, saves, backup, voz (texto para fala), registro das rolagens para o dado animado, as duas aventuras completas no modo guiado (vários finais, falhando tudo, partidas aleatórias), toda imagem e toda trilha citada existe | `./gradlew :engine:test` |
| Mestre IA com o modelo real, **sem rede**, numa campanha completa de cada aventura | `tools/test-ai-host.sh /caminho/modelo.gguf` |
| Aceite no Android (ficha, troca de jogador, dado no app e físico, combate, nível, reabrir, backup pelo seletor de arquivos, campanhas guiadas até o fim) | `tools/emulator-tests.sh A` e `tools/emulator-tests.sh B` (com os APKs de debug e de teste instalados) |
| Aventura medieval no Android (feiticeira criada pela interface, magia em combate, ajustes de voz, dois finais) | `tools/emulator-tests.sh D` |
| Dado animado (gira e para no valor do motor; dado físico não gira), trilha por cena, efeitos de combate, ajustes de som | `tools/emulator-tests.sh E` |
| Mestre IA dentro do app, sem rede | `adb push qwen2.5-1.5b-instruct-q4_k_m.gguf /data/local/tmp/` e `tools/emulator-tests.sh C` |

Resultados, limitações e o que ainda não foi testado: [`docs/RELATORIO.md`](docs/RELATORIO.md).

## Estrutura

```
engine/   Kotlin puro: regras (Rules, Characters, Combat), motor (Engine), mestres (Master), saves (Saves)
engine/src/main/kotlin/cronicas/engine/campaign/   as aventuras: "A Luz de Brisaleira" (World, Act1–3, Campaign)
                                                   e "A Coroa de Brasa" (CoroaWorld, CoroaAct1–3, CoroaCampaign)
app/      Android (Jetpack Compose): telas, download do modelo, TTS, música e efeitos (AudioDirector), dado animado, backup
native/   ponte JNI para o llama.cpp
third_party/llama.cpp   código do llama.cpp (MIT), só o necessário para CPU
tools/    arte procedural (tools/art), música e efeitos (tools/audio), testes da IA no computador
```

## Arte
Cenas, retratos e mapa foram gerados por um programa deste repositório (`tools/art/generate-art.js`,
ilustração vetorial procedural renderizada para JPEG). Para regerar: `node tools/art/generate-art.js app/src/main/assets/img`
(precisa de Playwright/Chromium).
A arte medieval vem de `tools/art/generate-art-medieval.js` (mesmo uso: `node tools/art/generate-art-medieval.js app/src/main/assets/img`).
Um teste do motor falha se alguma cena, retrato ou mapa citado pelas aventuras não existir em `app/src/main/assets/img`.

## Música e efeitos
As 10 trilhas e os 16 efeitos foram sintetizados por `tools/audio/generate-audio.py`.
- Instrumentos: alaúde dedilhado, flauta, órgão, coro, sinos, metais, tambores e ruído filtrado.
- A reverberação é calculada no próprio programa.
- Precisa de Python 3 com numpy, e de ffmpeg com libvorbis.

Para regerar: `python3 tools/audio/generate-audio.py app/src/main/assets/audio` (OGG mono, 22 kHz, cerca de 1,7 MB no total).
Um teste do motor falha se alguma trilha citada pelas aventuras não existir.

## Licenças de terceiros
- llama.cpp / ggml — MIT (`third_party/llama.cpp/LICENSE`).
- Modelo Qwen2.5-1.5B-Instruct — Apache 2.0 (baixado pelo usuário; não faz parte do APK).
