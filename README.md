# Crônicas da Maré

RPG de mesa para Android (fantasia e terror), com regras d20 próprias ("Maré d20"), criação de personagens
e um **mestre de jogo que roda no próprio aparelho**. De 1 a 4 pessoas jogam no mesmo aparelho, passando-o
de mão em mão, e terminam uma campanha completa sem internet.

- Três aventuras completas, e o capítulo 2 da primeira, cada uma em 3 atos, com 5 finais e um epílogo que muda conforme alianças, pistas e escolhas:
  - **A Luz de Brisaleira**: vila de pescadores, farol apagado, contrabandistas e um povo do mar.
  - **A Luz de Brisaleira II: O Mar que Recua** (nova na 1.7.0): o capítulo 2, um ano depois, também em 3 atos e com 5 finais.
    - O mar recuou de uma vez e deixou à vista o casco de um navio antigo. Se ninguém desfizer o canto que o afastou, ele volta numa onda só.
    - Os mesmos heróis continuam, com nível, XP, equipamento e as amizades e inimizades do capítulo 1. O final do capítulo 1 muda o começo: quem está vivo, quem ajuda, o que a vila lembra.
    - No epílogo do capítulo 1, o botão "Continuar a história" leva o grupo. Personagens novos podem entrar no nível do grupo.
    - Também dá para começar direto no capítulo 2, escolhendo como o capítulo 1 terminou.
    - Os heróis sobem até o nível 7 neste capítulo, com uma habilidade nova por classe no nível 6.
  - **A Coroa de Brasa** (nova na 1.1.0): fantasia medieval clássica, com taverna, castelo, cripta, torre de mago,
    toca de goblins, acampamento orc, minas e o covil de um dragão vermelho. Classes próprias: guerreiro, arqueiro,
    ladino, mago, feiticeiro e clérigo. Os monstros são os do folclore europeu (goblins, orcs, esqueletos, carniçais,
    lobos, aranhas gigantes, troll, armaduras animadas e dragão); não usamos criaturas exclusivas de nenhum jogo comercial.
  - **O Que Sonha Sob o Sal** (nova na 1.3.0): terror psicológico e cósmico no litoral do Brasil em 1926.
    - Uma vila de pescadores onde todos sonham o mesmo sonho, um asilo numa ilha e uma igreja afundada.
    - A coisa que sonha no fundo, Thal-Nhuun, é criação deste projeto. Não usamos nomes nem criaturas de outras obras.
    - Investigadores de 1926: combatente, detetive, médica, ocultista, repórter e religioso.
    - Regra de **Lucidez**: o horror cansa a mente, o delírio mexe nos dados e o que quebra deixa cicatriz.
    - Arte noir, trilhas e efeitos próprios, tela que escurece com a loucura e voz mais grave.
    - Tem aviso de conteúdo (horror, internação psiquiátrica, criança em perigo). Não tem violência explícita.
- Mundo, nomes, textos, regras e arte são originais deste projeto.
- Interface, narração e voz em português do Brasil.
- Dado animado, música ambiente que muda com o lugar e efeitos sonoros (novos na 1.2.0), todos originais.
- Textos revisados (1.5.x): cada lugar, fala e epílogo acompanha o que já aconteceu na partida.
- Prefácio (1.6.0): antes da primeira cena, cada aventura situa o grupo (mundo, situação, quem são, onde estão) e só começa quando vocês tocam em "Começar a jornada".
- Pinturas (1.6.3): 199 imagens pintadas, entre cenários, finais, personagens, adversários, mapas e capas. Cada uma das 16 classes tem um avatar feminino e um masculino. O diário mostra os adversários enfrentados, e as falas mostram o retrato de quem fala. Relação completa: [`docs/artes-1.6.3.md`](docs/artes-1.6.3.md).
- Palavras de época explicadas (1.6.3): as palavras antigas das aventuras (asilo, mil-réis, regedor, tabardo, alcaide…) ficam sublinhadas no texto; um toque mostra o significado, e a aba Glossário do diário reúne as que já apareceram. Detalhes em [`docs/REVISAO-EDITORIAL.md`](docs/REVISAO-EDITORIAL.md).

Pacote Android: `io.github.rickamaral94.cronicasdamare` (fixo: não mude, senão o Android trata como outro app).

---

## Instalar

1. Baixe o `CronicasDaMare.apk` da página de *Releases* do repositório (ou use o arquivo recebido)
   (SHA-256 do APK na nota de cada versão: [`docs/release-1.7.0.md`](docs/release-1.7.0.md)).
2. No Android, permita "instalar apps desconhecidos" para o navegador ou gerenciador de arquivos usado.
3. Abra o APK e instale. Android 8.0 ou superior.

**Migração de quem vem da 1.7.2 ou anterior**
A assinatura oficial mudou na 1.7.3 e é permanente desde então, então quem tem a 1.7.2 ou
anterior não atualiza por cima. Exporte as campanhas (backup) na versão antiga, desinstale,
instale a nova e importe o backup. Sem exportar antes, os saves se perdem.
A edição de teste usa outro identificador e pode coexistir durante a migração.
A partir da 1.7.3, instale cada atualização oficial por cima da anterior.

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
  - **Dado primeiro, mestre depois:** a narração do resultado (do Mestre IA ou do roteiro) e a voz só começam depois
    que o dado para e some da tela. Ninguém lê o que aconteceu com o dado ainda girando.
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
- **Lucidez** (só na aventura de terror):
  - Cada investigador tem uma barra de Lucidez, que vai de 10 + Intuição + Presença até zero.
  - Ver o que não devia (e falhar no teste de Vontade) custa Lucidez. Descansar, rezar, conversar e ações de cuidado devolvem um pouco.
  - **Abalado** (metade ou menos): desvantagem em Destreza e Presença.
  - **Delirante** (3 ou menos): desvantagem em Percepção e Investigação, mas algumas portas só aparecem para quem delira.
  - **Perdido** (zero, em combate): fora de ação até alguém trazer a pessoa de volta (Medicina, uma prece ou o fim do combate).
  - Zero fora de combate: a mente remenda torta. A Lucidez volta a 1, mas a máxima cai 1 para sempre (cicatriz).
  - Quem joga sozinho rola dois dados nos testes de horror e fica com o melhor.
  - **Alucinações**: quem está abalado ou delirante às vezes percebe, ao entrar numa cena, algo que só ele vê ("Só Helena
    percebe…"), com um sussurro e uma vibração curta. É texto do roteiro (24 frases), escolhido sem mexer no dado.
  - A tela escurece nas bordas conforme a pior Lucidez do grupo e pisca vermelho quando alguém perde.
  - No delírio, a tela ganha um tom esverdeado. Cada perda vem com sussurro, batimento e vibração.
- **Fichas**, **Diário** (resumo, pistas, missões, personagens, histórico) e **Mapa** (só lugares descobertos).
- **Voz neural do narrador** (todas as aventuras, opcional, recomendada): vozes **Faber** (narrador) e **Cadu**
  (personagens), modelos Piper/VITS em português do Brasil (vozes masculinas, dados de treino CC0) que **rodam no
  próprio aparelho** com o ONNX Runtime. Em **Voz do narrador → Ajustar → Voz neural do app**, cada voz é baixada uma
  vez (63 MB cada, do repositório `rhasspy/piper-voices` numa revisão fixa) e conferida por SHA-256; também dá para
  importar o `.onnx` baixado no computador. Depois disso, fala **sem internet**.
  - A pronúncia é feita por um **fonetizador próprio** do jogo (regras do português do Brasil + 566 exceções), porque o
    eSpeak NG, que o Piper usa normalmente, é GPL. Medido contra o eSpeak: 98,3% das palavras idênticas no texto das
    aventuras e das falas da IA, e a mesma inteligibilidade numa transcrição automática (ver `tools/voice/README.md`).
  - A tela sempre diz **qual voz está falando** ("Voz neural do app: Faber" ou a voz do Android). Sem as vozes
    baixadas, ou se a voz neural falhar no aparelho, a narração usa o TTS do Android e a tela diz isso.
  - O app sintetiza uma frase enquanto a anterior toca. Velocidade e tom valem também para a voz neural; na aventura de
    terror ela fica mais lenta e grave, como a do Android.
- **Voz do Android** (reserva, ou escolha do jogador): a narração é lida pelo TTS do Android (botões Repetir/Pular).
  Não precisa de microfone.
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
Certificado de distribuição desde a 1.7.3 (SHA-256)
`25b4e7eb926a6884af472a855a567beab010bc371ac9806794f312bbb8ba751d`

No GitHub Actions, use o segredo de repositório `CRONICAS_SIGNING` com o conteúdo integral
do arquivo privado de mesmo nome com extensão .txt. Nunca envie o backup para o Git.
O fluxo confere pacote, versão e certificado antes de publicar. Para uma nova versão,
incremente versionCode e versionName no Gradle e use a branch publicacao/v<versionName>.

## Testes

| O quê | Como |
|---|---|
| Regras, combate, progressão, saves, backup, voz (texto para fala), registro das rolagens para o dado animado, as três aventuras completas no modo guiado (no terror, também a Lucidez e o equilíbrio por tamanho de grupo) (vários finais, falhando tudo, partidas aleatórias), toda imagem e toda trilha citada existe | `./gradlew :engine:test` |
| Mestre IA com o modelo real, **sem rede**, numa campanha completa de cada aventura | `tools/test-ai-host.sh /caminho/modelo.gguf` |
| Aceite no Android (ficha, troca de jogador, dado no app e físico, combate, nível, reabrir, backup pelo seletor de arquivos, campanhas guiadas até o fim) | `tools/emulator-tests.sh A` e `tools/emulator-tests.sh B` (com os APKs de debug e de teste instalados) |
| Aventura medieval no Android (feiticeira criada pela interface, magia em combate, ajustes de voz, dois finais) | `tools/emulator-tests.sh D` |
| Aventura de terror no Android (aviso de conteúdo, classes e retratos de 1926, barra de Lucidez, campanha completa) | `tools/emulator-tests.sh G` |
| Dado animado (gira e para no valor do motor; dado físico não gira), trilha por cena, efeitos de combate, ajustes de som | `tools/emulator-tests.sh E` |
| Uma partida de cada aventura com música e efeitos, gravando o espectro do som que sai do app | `tools/emulator-tests.sh F` e `tools/audio/analisar-espectro.py` |
| Fonetizador da voz neural contra o eSpeak (só no computador) e inteligibilidade com Whisper | `tools/voice/README.md` |
| Voz neural no Android, sem rede: importar e conferir as vozes, recusar arquivo errado, narração + personagem, áudio gravado, pular | `VOZES=<pasta dos .onnx> tools/emulator-tests.sh H` |
| Mestre IA dentro do app, sem rede | `adb push qwen2.5-1.5b-instruct-q4_k_m.gguf /data/local/tmp/` e `tools/emulator-tests.sh C` |

Resultados, limitações e o que ainda não foi testado: [`docs/RELATORIO.md`](docs/RELATORIO.md).

## Estrutura

```
engine/   Kotlin puro: regras (Rules, Characters, Combat), motor (Engine), mestres (Master), saves (Saves),
          texto para a voz (voice/PtText), fonetizador pt-BR (voice/PtPhonemizer) e formato Piper (voice/PiperVoiceConfig)
engine/src/main/kotlin/cronicas/engine/campaign/   as aventuras: "A Luz de Brisaleira" (World, Act1–3, Campaign)
                                                   "A Coroa de Brasa" (CoroaWorld, CoroaAct1–3, CoroaCampaign)
                                                   e "O Que Sonha Sob o Sal" (TerrorWorld, TerrorAct1–3, TerrorCampaign)
app/      Android (Jetpack Compose): telas, download do modelo, voz neural (NeuralVoice) e TTS, música e efeitos (AudioDirector), dado animado, backup
native/   ponte JNI para o llama.cpp
third_party/llama.cpp   código do llama.cpp (MIT), só o necessário para CPU
tools/    arte procedural (tools/art), música e efeitos (tools/audio), testes da IA no computador
```

## Arte
Cenas, retratos e mapa foram gerados por um programa deste repositório (`tools/art/generate-art.js`,
ilustração vetorial procedural renderizada para JPEG). Para regerar: `node tools/art/generate-art.js app/src/main/assets/img`
(precisa de Playwright/Chromium).
A arte medieval vem de `tools/art/generate-art-medieval.js` (mesmo uso: `node tools/art/generate-art-medieval.js app/src/main/assets/img`).
A arte de terror (cenas em preto e branco com grão de filme, retratos de 1926, criaturas que nunca aparecem inteiras
e o mapa do Breu) vem de `tools/art/generate-art-terror.js`, com o mesmo uso.
Um teste do motor falha se alguma cena, retrato ou mapa citado pelas aventuras não existir em `app/src/main/assets/img`.

## Música e efeitos
As 20 trilhas e os 26 efeitos foram sintetizados por `tools/audio/generate-audio.py`.
- Instrumentos: alaúde dedilhado, flauta, órgão, coro, sinos, metais, tambores e ruído filtrado.
- A reverberação é calculada no próprio programa.
- As 10 trilhas de terror são **estéreo**, com loops longos (de 45 s a 1 min e meio) e acontecimentos esparsos,
  para a repetição não ficar previsível. No fone, sussurros e respiração passam de um ouvido para o outro.
  - Instrumentos: bordões graves, grave quase sub-sônico, caixa de música que perde a corda, uma criança cantarolando
    a cantiga, órgão, cordas em enxame que escorregam, metal arcado com água, piano velho que erra a nota,
    e uma escala que desce sem fim (Shepard).
  - Os 10 efeitos de terror: sussurro, respiração no ouvido, susto, batimento, sino, rangido, gotejar, grito, trovão e ondas.
  - Durante as cenas, de tempos em tempos e sem hora certa, o app toca um desses sons baixinho, de um lado só.
- Precisa de Python 3 com numpy, e de ffmpeg com libvorbis.

Para regerar: `python3 tools/audio/generate-audio.py app/src/main/assets/audio` (OGG mono, 22 kHz, cerca de 5,7 MB no total).
Um teste do motor falha se alguma trilha ou efeito citado pelas aventuras não existir.

## Licenças de terceiros
- llama.cpp / ggml — MIT (`third_party/llama.cpp/LICENSE`).
- Modelo Qwen2.5-1.5B-Instruct — Apache 2.0 (baixado pelo usuário; não faz parte do APK).
- ONNX Runtime (`com.microsoft.onnxruntime:onnxruntime-android`) — MIT.
- Vozes Piper pt-BR "faber" e "cadu" (`rhasspy/piper-voices`) — treinadas em dados CC0 (OHF-Voice/voice-datasets);
  baixadas pelo usuário, não fazem parte do APK. A configuração de cada voz (`.onnx.json`) vai em `app/src/main/assets/vozes`.
- O eSpeak NG e o `piper-tts` (GPL) são usados só no computador, como régua do fonetizador (`tools/voice`); não vão no app.
