# Relatório das versões 1.7.0, 1.6.3, 1.6.0, 1.5.2, 1.4.1, 1.4.0, 1.3.0, 1.2.1, 1.2.0, 1.1.0 e 1.0.0

Cada versão tem sua seção, da mais nova para a mais antiga. O que uma versão não mudou continua valendo como está
descrito nas seções anteriores.

# Versão 1.7.0

**Por que esta versão existe.** O dono do projeto pediu mais história depois do fim, na mesma aventura: "Vamos seguir com a luz da brisaleira, também em 3 atos". Ele aceitou a proposta abaixo:
- os mesmos personagens continuam;
- o final do capítulo 1 decide o começo;
- há um prefácio "um ano depois";
- dá para entrar gente nova;
- o epílogo ganha o botão "Continuar a história";
- os saves antigos continuam valendo, sem recompensa duplicada;
- os modos guiado e IA funcionam.

## O que mudou
- **Capítulo 2, "A Luz de Brisaleira II: O Mar que Recua"** (`Brisa2World.kt`, `Brisa2Act1..3.kt`, `Brisa2Campaign.kt`). Veja [release-1.7.0.md](release-1.7.0.md).
  - 3 atos, 21 cenas e 5 finais.
  - 11 personagens com tópicos de conversa, 6 adversários, 6 combates, 10 pistas e 4 missões.
  - Um prefácio com cinco trechos que dependem do final anterior.
  - 34 termos no glossário.
- **Motor:**
  - `CampaignContent` ganhou `continues`, `chapter`, `maxLevel`, `startingXp` e `priorEndings`.
  - `GameEngine.continueFrom` leva os heróis e muda as marcas, pistas e itens de missão do capítulo anterior para `antes_*`.
  - Recusa continuar uma história sem final, de outra aventura ou que já foi continuada.
  - `newCampaign(priorEnding = …)` serve para começar do zero.
  - O save tem `prequelId`, `sequelId` e `priorEndingId`. Os saves antigos abrem sem esses campos.
- **Regras:**
  - Os níveis 6 e 7 só existem onde a aventura permite (`maxLevel`). As outras continuam no nível 5.
  - Cada classe da Brisaleira ganhou uma habilidade no nível 6.
  - No nível 6 há mais 2 pontos de atributo, e o Ataque Furtivo chega a 4d6 no nível 7.
  - Os recursos de classe foram estendidos até o nível 7.
- **Equilíbrio na continuação:**
  - Quem vem do capítulo 1 mantém o XP e sobe pelo menos até o nível 5.
  - O recém-chegado recebe a média do grupo.
  - O combate final foi suavizado depois das partidas aleatórias: Otília tem 50 PV, e no jogo solo há um inimigo a menos.
- **App:**
  - O epílogo ganhou o botão "Continuar a história: capítulo N". Depois de começado o capítulo, o botão vira "Abrir o capítulo N".
  - A tela de continuação mostra os veteranos (dá para deixar algum para trás) e os recém-chegados.
  - Na nova campanha do capítulo 2, o grupo escolhe o final do capítulo 1.
  - A ficha mostra o nível máximo da aventura.
  - O capítulo novo é gravado antes do vínculo no anterior. Se o save do capítulo 2 for apagado, a continuação fica liberada de novo.
- **Correções que os testes pegaram:**
  - Abrir um save de outra aventura com a tela de jogo aberta dava "Cena desconhecida".
  - Ao abrir outra campanha, a tela "passe o aparelho" aparecia por cima do prefácio.
  - No roteiro, lutas podiam se repetir depois de vencidas, e Quina mudava de lado com uma pergunta feita na frente da chefe.
  - Dois trechos do epílogo contradiziam o final "A Carta Queimada".

## Testado na 1.7.0
- **Motor:** 148 testes, 0 falhas. 9 foram pulados porque precisam do modelo de IA, da voz ou de variável de ambiente.
  - `PromptsTest`: 5 casos novos, tirados das partidas com a IA real (anúncio, rótulo de nome, eco da ação, eco da fala do jogador, título solto, frase pendurada, pedaços do pedido) e um que garante que a narração que cita a ação e acrescenta algo fica.
  - `Brisa2CampaignTest`, 12 testes:
    - continuação com relações, marcas, pistas e itens;
    - recusa de capítulo sem fim, de outra aventura e de continuar duas vezes;
    - recém-chegado na média do grupo;
    - começo do zero para cada um dos 5 finais anteriores;
    - níveis 6 e 7 só no capítulo 2;
    - os finais Carta do Sal, Maré Mansa, Preço do Silêncio, Grande Onda e Carta Queimada;
    - 120 partidas aleatórias sem travar e sem recompensa repetida;
    - save antigo sem os campos novos.
  - **Partidas aleatórias** (120): onda 72, queimada 41, carta 4, silêncio 3. Os finais bons exigem escolhas; jogar no acaso costuma acabar mal, como no capítulo 1 e na Coroa.
  - **Leitura das transcrições** completas (sementes 5 e 23): os problemas encontrados foram corrigidos e a leitura repetida.
- **Emulador** (API 30, x86_64, sem aceleração), `J_ContinuacaoTest`: passou, 2 testes em 1060 s.
  - Capítulo 1 com dois heróis até "A Luz Renovada".
  - "Continuar a história": os 2 veteranos foram listados, entrou 1 recém-chegado e todos começaram no nível 5 com 1000 XP.
  - O capítulo 1 ficou apontando para o 2. Reaberto, o botão virou "Abrir o capítulo 2" e abriu o mesmo save, sem criar outro e com o mesmo XP.
  - Capítulo 2 até "A Grande Onda", nível 6, epílogo na tela e sem botão de continuar.
  - Capítulo 2 do zero com o final "A Bruma Vence": o personagem começou no nível 5 com 2 pontos de atributo para distribuir.
  - Memória: no máximo 143 MB de PSS.
  - O J rodou com o APK anterior às mudanças na limpeza do texto da IA. Essas mudanças só valem no modo IA e foram testadas no motor e nas partidas com o modelo real.
  - Antes de passar, o teste rodou mais quatro vezes:
    - a primeira pegou o "Cena desconhecida";
    - a segunda e a terceira, a tela "passe o aparelho";
    - na quarta, o emulador travou por falta de CPU (ANR), porque a partida com a IA real rodava ao mesmo tempo. A partida da IA foi pausada durante a quinta rodada.
- **APK de distribuição:**
  - versão 15 / 1.7.0, `io.github.rickamaral94.cronicasdamare`;
  - assinado com o certificado de sempre (`DE:28:BB:A0…35:62:88`) e conferido com `apksigner`;
  - `tools/art/check-apk.py` conferiu as 199 imagens.
- **Mestre IA com o modelo real** (computador, Qwen2.5-1.5B q4_k_m, rede desligada): `AiHostTest.capitulo2DaBrisaleiraComIA`. A partida começa do final "O Pacto das Duas Marés", com dois heróis no nível 5, ações livres e conversas.
  - **Três partidas, as três até o final "A Carta do Sal":**

    | Partida | Respostas da IA | Quedas para o roteiro | Chamadas | Média por resposta |
    | --- | --- | --- | --- | --- |
    | 1ª, antes das correções | 76 | 4 | 81 | 58 s, com o emulador disputando a CPU e 20 min de pausa |
    | 2ª | 73 | 7 | 81 | 12,8 s |
    | 3ª | 74 | 6 | 81 | 12,1 s |

  - **O que a IA nunca fez:** mudar a ficha, dar recompensa ou alterar um resultado de dado. O livro de recompensas não tem repetições, e toda recompensa saiu do motor.
  - **Problemas que a 1ª partida mostrou e foram corrigidos** na limpeza do texto (`Prompts.polish`), para todas as aventuras:
    - o modelo anunciava o texto ("Aqui está a cena:");
    - repetia a opção escolhida com o nome do personagem na frente ("Marta Salgueiro: Olhar a baía com atenção…");
    - repetia a fala do jogador como se fosse a resposta de Ilda;
    - devolvia o título da cena sozinho;
    - deixava frases terminando em dois-pontos ("Ilan Corvo responde:").
    - A narração das ações livres agora passa pela mesma limpeza.
  - **Problema que a 2ª partida mostrou e foi corrigido:** pedaços do próprio pedido apareciam como narração ("Este resultado é definitivo.", "Na primeira frase, diga…").
  - **Na 3ª partida:** zero vazamentos do pedido e zero anúncios. Restam erros do próprio modelo, que a limpeza não pega sem cortar texto bom:
    - troca de nome ("Ilana Corvo");
    - fatos inventados de leve: Frei Anselmo "no porão", Ainá indo "ao cofre de chumbo";
    - uma menção ao número do dado ("tirou 19 contra o CD secreta de 14").

    Nada disso muda regra, ficha ou recompensa. É a mesma qualidade irregular que as outras aventuras mostram com este modelo.
  - **Escopo:** o capítulo 2 funciona no modo IA do começo ao fim, com o roteiro assumindo quando a IA falha. A qualidade do texto continua abaixo da do modo guiado.
  - As transcrições das três partidas foram entregues junto com o APK.
- **Pendências:**
  - o capítulo 2 usa pinturas do capítulo 1 e retratos emprestados para Ainá e Otília; veja [artes-pedido-1.7.0.md](artes-pedido-1.7.0.md);
  - A1, A2, B, D, G, I, E, F e H não rodaram de novo: o fluxo deles não mudou, e os testes do motor cobrem as três aventuras inteiras.

# Versão 1.6.3

**Por que esta versão existe.** Dois pedidos do dono do projeto:
- integrar ao APK todas as pinturas da coleção feitas para a 1.6.2 (commit `deb9635`, 199 imagens), sem perder nada do que já existia;
- fazer uma segunda revisão editorial das três aventuras. Os jogadores vivem em 2026, então toda palavra datada da época da aventura precisa ser explicada durante o jogo.

## O que mudou
- **Pinturas:** veja [release-1.6.3.md](release-1.6.3.md) e a relação completa em [artes-1.6.3.md](artes-1.6.3.md).
  - As 199 imagens estão no APK, todas usadas pelo jogo. Damião, cuja pintura estava sem uso, agora aparece no diário.
  - A capa inicial junta as três capas pintadas.
  - Há 40 avatares: um par por classe nas 16 classes, mais 8 de escolha livre.
  - As falas mostram o retrato de quem fala, e o diário mostra os adversários enfrentados.
- **Desempenho das imagens:**
  - a decodificação roda em threads de fundo, já no tamanho de exibição;
  - o cache tem limite de 32 MB;
  - a tela só é atualizada pela thread principal.
- **Proteção:** os geradores procedurais antigos não escrevem por cima de nenhuma pintura (`tools/art/protegidas.js`).
- **Glossário:** veja [REVISAO-EDITORIAL.md](REVISAO-EDITORIAL.md).
  - `GlossaryTerm`, `Glossary.find` e `Glossary.seen` ficam no motor; os termos de cada aventura, em `Glossarios.kt`.
  - No app, `GlossText` sublinha os termos, e um toque abre `GlossaryDialog`.
  - O diário ganhou a aba "Glossário".
- **Mestre com IA:** o prompt diz que os jogadores vivem em 2026 e manda explicar na mesma frase qualquer palavra de época usada. O modelo continua o mesmo.
- **Texto:**
  - explicações dentro da frase (asilo, Arrais, mil-réis, beata, coreto, regedor, estalagem, alcaide, Consórcio, pincenê);
  - 178 falas passaram de aspas simples para aspas duplas;
  - palavras ambíguas foram trocadas;
  - a idade de serviço da faroleira ficou coerente.

## Testado na 1.6.3
- **Motor:** 130 testes, 0 falhas. 8 foram pulados porque precisam do modelo de IA, da voz ou de variável de ambiente.
  - `ArtTest`:
    - as 199 imagens são referenciadas e usadas;
    - os formatos estão certos;
    - há 40 avatares;
    - o gênero do avatar acompanha a troca de classe;
    - as falas trazem o retrato;
    - os adversários enfrentados sobrevivem ao save e são refeitos nos saves antigos.
  - `GlossaryTest`: 5 testes.
  - As transcrições completas das três aventuras foram lidas de novo.
- **APK:** `tools/art/check-apk.py` conferiu as 199 imagens do APK de release, byte a byte, contra o repositório.
- **Emulador** (API 30, x86_64, sem aceleração; tela de 1080 × 1920):
  - `I_AvataresEArteTest` passou (2 testes, 586 s):
    - feminino e masculino nas 16 classes das três aventuras (32 conferências);
    - escolha livre preservada ao trocar de classe;
    - 199 pinturas abrindo no aparelho com o tamanho certo.
    - As duas primeiras rodadas falharam por causa do próprio teste, não do jogo. O teste rolava só a faixa horizontal da galeria e tocava num retrato abaixo da borda da tela. Corrigido.
  - `G_AventuraTerrorTest`:
    - a campanha completa passou com dois jogadores, até o final `fim_despertar` (119 passos) e o epílogo na tela;
    - o teste de aviso, classes de 1926 e Lucidez passou com o glossário (319 s): tocou em "lampião", a explicação abriu, e a aba Glossário mostrou "asilo".
    - Antes da correção, esse teste falhou uma vez com "Animators may only be run on Looper threads". O ambiente de teste do Compose rodou um quadro na thread de E/S quando uma imagem terminou de carregar durante o toque. A decodificação passou a devolver o resultado pela thread principal.
  - `B_CampanhaGuiadaTest` passou (3 campanhas de Brisaleira até `fim_luz`, `fim_vendida` e `fim_bruma`, 1527 s).
  - `D_AventuraMedievalTest` passou (3 testes, finais `fim_sono` e `fim_sombrio`, 1212 s).
  - B e D rodaram com o APK de antes do glossário. As mudanças de texto depois disso estão cobertas pelos testes do motor, que jogam as três aventuras inteiras.
  - `A1_CriacaoEJogoTest` passou (643 s): duas fichas pela tela, prefácio, troca de jogador, dados, combate e nível. Uma rodada anterior, com o mesmo APK, começou a campanha com um personagem só e não se repetiu. A mensagem de erro agora diz quem estava na mesa.
  - `A2_ReabrirEBackupTest`, rodado logo depois do A1, passou (294 s): reabriu sem perdas, exportou o backup pelo seletor de arquivos e o restaurou com o mesmo progresso. Numa rodada anterior, o A2 falhou porque rodou depois de B, D e I: o botão "Continuar" abre a campanha mais recente, e ela não era a do A1. Ele precisa vir logo depois do A1, como `tools/emulator-tests.sh A` já faz.
- **Memória** (PSS total do app, uma amostra a cada 20 s durante os testes): no máximo 153 MB, com até 56 MB de heap nativo, onde ficam os bitmaps. O cache de imagens fica dentro do limite de 32 MB, mesmo nas partidas completas.
- **Tamanho do APK:** 66,1 MB. A 1.6.0 tinha 64,1 MB e a 1.4.1, com a arte procedural, 36,2 MB. Os PNGs originais (402 MB) ficam só no repositório.
- **APK de distribuição:** versão 14 / 1.6.3, `io.github.rickamaral94.cronicasdamare`, assinado com o certificado de sempre (`DE:28:BB:A0…35:62:88`) e conferido com `apksigner`.
- **Pendências:**
  - os 40 avatares chegaram só em JPG; os PNGs originais deles não estão no repositório;
  - o Mestre IA com o modelo real não foi rodado nesta versão. A nova regra de 2026 está no prompt e coberta por teste, mas o comportamento do modelo com ela não foi medido;
  - as partidas com som (F) e a voz neural (H) não rodaram de novo. Nada de áudio mudou.

# Versão 1.6.0

**Por que esta versão existe.** O dono do projeto disse que o jogo "começa na correria": a primeira cena já é ação, e ninguém sabe ainda onde está nem por quê. O pedido foi um prefácio para cada campanha, com um resumo da situação e de onde os personagens estão, antes de o jogo começar.

## O que mudou
- **Conteúdo:**
  - `PrologueSection` e `CampaignContent.prologue`;
  - as três campanhas ganharam cinco partes de prefácio cada uma: o mundo, o que aconteceu, quem são vocês, onde estão e o que está em jogo;
  - no terror, uma das partes explica a Lucidez.
- **Motor:**
  - `newCampaign` registra o prefácio no diário como narração do roteiro e marca `CampaignState.prologuePending`. Nessa entrada, `speaker` vale `PROLOGUE_SPEAKER`;
  - o prefácio traz os nomes dos personagens da mesa. Só os nomes: a forma dupla das classes, como "Guerreiro(a)", ficaria estranha lida em voz alta;
  - a primeira cena só começa com `beginJourney`;
  - enquanto o prefácio está pendente:
    - não há escolhas nem personagens para conversar;
    - `choose`, `talk` e `rollPending` recusam a ação;
    - a ação livre devolve um aviso;
  - saves antigos carregam `prologuePending = false` e continuam de onde estavam.
- **Voz:** cada título do prefácio começa com "## ". A preparação para a voz descarta o símbolo, e o título é dito sozinho, com pausa de parágrafo.
- **App:**
  - o prefácio aparece como um cartão com os títulos em destaque;
  - o topo mostra a capa da aventura e a palavra "Prefácio";
  - embaixo há o botão **Começar a jornada**. Ao tocar nele, a leitura em voz para e o mestre narra a primeira cena.
- **Textos:** as primeiras cenas das três campanhas foram ajustadas para continuar o prefácio sem repeti-lo.
  - Brisaleira: Benedita não repete o que aconteceu.
  - Coroa: a cena não repete onde fica a estalagem.
  - Breu: a carta não é citada de novo.
- **Testes do app:** os testes instrumentados tocam em "Começar a jornada" depois de criar a campanha (`startJourney`). Os testes que criam a campanha pela tela conferem que o prefácio vem primeiro.

## Testado na 1.6.0
- **Motor:** 114 testes, 0 falhas.
  - `PrologueTest` é novo. Ele confere, nas três campanhas:
    - que nada acontece antes de "Começar a jornada";
    - os nomes do grupo no texto;
    - a leitura em voz dos títulos;
    - que o prefácio pendente sobrevive ao save.
  - Os testes de regras começam a jornada direto (`TestKit.newSession(prologo = false)`).
  - As transcrições do `TranscriptDump` foram lidas, com o prefácio seguido da primeira cena nas três campanhas.
- **Emulador** (API 30, x86_64, sem aceleração):
  - `A1_CriacaoEJogoTest` passou em 568 s. O teste cria duas fichas pela tela, confere que o prefácio vem antes da primeira cena, toca em "Começar a jornada" e joga até combater e subir de nível.
  - `A2_ReabrirEBackupTest` passou: reabriu sem perdas, exportou o backup e o restaurou.
    - Na primeira rodada, o emulador acusou "app não responde" ao trocar de janela. Era o mesmo aviso de foco já visto nas versões 1.4.0 e 1.4.1. A segunda rodada passou inteira.
    - Nesse momento a reabertura já tinha sido conferida.
  - Na primeira tentativa, dois scripts de teste rodaram ao mesmo tempo. A reinstalação de um derrubou o processo do outro. Essa rodada foi descartada.
- **APK de distribuição:** assinado com o certificado de sempre (`DE:28:BB:A0…35:62:88`), conferido com `apksigner`. Versão 11 / 1.6.0.
- **Não testado:**
  - B, D, E, F e G (as campanhas completas pela interface) não rodaram nesta versão. Eles também passam pelo prefácio através do mesmo `startJourney`.
  - O Mestre IA com o modelo real não foi rodado. O prefácio é texto do roteiro, e a IA o recebe como contexto.

# Versão 1.5.2

**Por que esta versão existe.** O dono do projeto pediu uma revisão editorial de todas as campanhas: os textos estavam confusos e atrapalhavam a imersão. A pessoa pediu que narração, falas e interações fizessem sentido dentro de cada campanha.

**O que foi encontrado.** Em paralelo, a mesma branch recebeu as versões 1.5.0 e 1.5.1, com uma revisão frase a frase. Esta versão foi feita por cima delas. Nas partidas completas gravadas pelo motor, os problemas que restavam não estavam numa frase isolada. Estavam na relação entre o texto e o estado da partida:
- lugares de passagem repetiam a apresentação inteira a cada volta;
- lugares não mudavam depois dos acontecimentos (as salinas de Quina depois da fuga, o armazém depois do resgate);
- perguntas a personagens e ações da cena contavam a mesma conversa duas vezes;
- textos genéricos citavam aliados que não estavam lá;
- epílogos felizes apareciam em finais sombrios;
- depois de uma luta dentro de um lugar, a cena recomeçava como se o grupo tivesse acabado de chegar.

## O que mudou
- Motor:
  - `Scene.revisit`, `Scene.instead` e `Outcome.variants` (`conforme`);
  - as condições `Here`, `Asked` e `Ending`;
  - `CampaignState.askedTopics` e `CampaignState.reentry`, que os saves antigos carregam com valores padrão;
  - `Engine.entryText` e `Check.whyFor`.
- Mestre de IA: recebe `entryText`, o mesmo texto que o mestre guiado narraria. A regra de não inventar fatos continua.
- Conteúdo: veja [release-1.5.2.md](release-1.5.2.md) e [REVISAO-EDITORIAL.md](REVISAO-EDITORIAL.md).

## Testado na 1.5.2
- Motor: 110 testes, 0 falhas. É a suíte inteira, com os testes da 1.5.x vindos da branch remota (`EditorialTest`), e não só o teste novo.
  - `StateTextTest` é novo e tem 8 testes.
  - `TranscriptDump` jogou 6 partidas completas, duas por campanha. Elas terminaram em fim_luz, fim_chamas e fim_internados.
- APK de distribuição montado com `assembleRelease` e assinado com o certificado de sempre (`DE:28:BB:A0…35:62:88`), conferido com `apksigner`. O pacote é `io.github.rickamaral94.cronicasdamare`, versão 10 / 1.5.2.
- **Não testado:**
  - Esta versão não passou pela regressão no emulador. Só o conteúdo e o motor mudaram; o código do app é o mesmo da 1.5.1.
  - O mestre de IA com o modelo real não foi rodado de novo.
    Ele recebe os mesmos fatos do mestre guiado, então a revisão vale para os dois. Mas isso não valida a narração da IA.

# Versão 1.4.1

**Por que esta versão existe.** O dono do projeto jogou e pediu: ao rolar, o texto da IA já aparecia enquanto o dado
girava, "aparenta que a IA já sabe o resultado" e tira a emoção de ver o dado parar. Pediu etapas: o dado roda, o
resultado aparece, e só então o mestre narra.

**O que acontecia.** O motor já sorteava o dado antes de chamar o mestre (a regra "o mestre não pode mudar um resultado
depois de ver o dado" sempre valeu). O problema era a ordem na tela: o app mostrava "Rolando…" e o texto da IA ia
aparecendo; o dado animado só entrava quando a narração inteira terminava. A voz também começava a narrar o resultado
junto com o dado girando.

## O que mudou
- `GameSession.beforeNarration` (motor): é chamado uma vez por ação, depois que o motor decidiu tudo e antes de pedir
  qualquer texto ao mestre. Não muda o estado.
- No app (`GameViewModel.revealDice`): nesse momento a tela recebe o estado já decidido, o dado gira e para no valor, e
  a ação só continua quando o dado sai da tela (sozinho, ou com um toque). Aí o mestre (IA ou roteiro) começa a
  escrever, e a voz fala no fim, como antes. A espera não tem prazo de relógio: com o app em segundo plano, o dado espera
  a volta; fechar a campanha ou o app solta a espera.
- Sons e vibrações de cada etapa tocam uma vez só (o que já tocou com o dado não toca de novo no fim).
- Nada muda nas regras, nos saves nem nas recompensas.

## Testado na 1.4.1
- Motor: 94 testes, 0 falhas. Novo em `DiceFeedTest`: quando o aviso chega, o dado já está no registro com o valor do
  motor e o mestre ainda não foi chamado; o mestre é chamado depois, uma vez por ação; um turno de combate sem narração
  não gera aviso.
- Emulador, `tools/emulator-tests.sh E` (dado animado, dado físico, combate, música): passou. Na rolagem pela tela, o dado
  apareceu com a ação ainda em andamento e sem nenhum texto do mestre; com o dado parado em 3 ("3 + 1 = 4 · CD 10 →
  FALHA"), o mestre ainda não tinha narrado; depois que o dado saiu, o mestre narrou (rolagem #5, narração #7).
  - A primeira versão da espera tinha um prazo de 17,7 s de relógio. O teste congela o relógio das animações e o
    emulador é lento, então o prazo venceu com o dado ainda na tela e o mestre narrou antes da hora. O prazo foi
    retirado.
  - Numa das rodadas o emulador acusou "app não responde" ao abrir a janela de ajustes de som, depois de toda a parte do
    dado ter passado. A linha principal estava desenhando a janela, sem nada travado; na rodada seguinte o teste
    passou inteiro. É o mesmo aviso visto na regressão da 1.4.0.
- Emulador, `tools/emulator-tests.sh D` (aventura medieval pela interface, com o dado animado ligado no primeiro teste,
  e os dois finais): passou, 3 de 3 numa rodada só (28,5 min). Antes disso, duas rodadas pararam com "app não
  responde" ao abrir a janela de ajustes de voz, antes de qualquer rolagem (o mesmo da regressão da 1.4.0). O sistema
  registrava 2 a 4 s para o app tratar cada troca de foco de janela, com a música sendo decodificada e mixada em
  software no emulador; acima de 5 s o Android encerra o teste. O primeiro teste do D agora roda sem música, como os
  testes B e G já faziam (o som é testado no E). Num celular de verdade essa troca de foco leva milissegundos.
- APK de release 1.4.1 (versionCode 7): mesmo pacote e mesmo certificado (DE:28:BB:A0…62:88), sem permissão de
  microfone. SHA-256: `d41779468b307394356ca5ae0d0344b64f09eb26a3aebef836108a4ccab903b9`.

## Não testado na 1.4.1
- O Mestre IA de verdade no aparelho com esta mudança (o modelo não está no emulador). O caminho é o mesmo do mestre
  guiado: o aviso vem antes de qualquer chamada ao mestre, e isso está testado no motor.

# Versão 1.4.0

**Por que esta versão existe.** O dono do projeto pediu "voz neural offline para todas as jornadas/histórias/aventuras".
A voz do Android varia muito de aparelho para aparelho e muitas vezes soa robótica. Agora o narrador pode falar com uma
voz neural que roda no próprio aparelho, nas três aventuras, no modo guiado e no Mestre IA.

## O que mudou
- **Voz neural do narrador** (`app/.../NeuralVoice.kt`, `Narrator.kt`):
  - vozes Piper/VITS pt-BR **Faber** (narrador) e **Cadu** (personagens), ambas masculinas, 22 050 Hz, treinadas em dados
    CC0. São baixadas uma vez (63 MB cada) de `rhasspy/piper-voices` **numa revisão fixa do repositório**, com tamanho e
    SHA-256 conferidos antes do uso; também dá para importar o `.onnx`. A configuração das vozes vai no APK;
  - síntese com o ONNX Runtime 1.22 (otimização básica, até 4 linhas) numa linha própria, frase por frase, enquanto a
    frase anterior toca (`AudioTrack` em fluxo). As pausas entre trechos são as mesmas da voz do Android;
  - a velocidade vira a duração do modelo. O tom é feito por reamostragem, compensando a duração; o terror usa os
    mesmos fatores da voz do Android (0,88 e 0,9);
  - sem Cadu, as falas dos personagens saem com o Faber num tom mais grave;
  - a tela de ajustes e a tela inicial dizem **qual voz está falando**: "Voz neural do app: Faber…" ou "Voz neural
    não instalada; usando a voz do Android". Se a voz neural falhar, o motivo aparece e o jogo volta à voz do Android
    na mesma hora. Se o aparelho gerar a voz mais devagar do que ela fala, a tela avisa que pode haver pausas.
- **Pronúncia própria, sem eSpeak** (`engine/.../voice/`):
  - `PtText` escreve por extenso números, horas, ordinais, porcentagens, siglas, numerais romanos e abreviações, e
    troca travessões, parênteses e "·" por pausas;
  - `PtPhonemizer` faz o português do Brasil no formato de fonemas das vozes Piper:
    - sílaba tônica, vogais abertas e fechadas (tabela tirada da referência) e nasais;
    - "ti/di" chiados, "r" forte e fraco, "s" sonoro, "l" no fim da sílaba;
    - ditongos, advérbios em -mente, palavras com hífen;
    - ligação entre palavras ("de uma" → dʒj ˌumɐ, "com elas" → kõŋ…);
    - palavras gramaticais átonas;
    - léxico de 566 exceções, gerado da referência por `VoiceG2PEval`;
  - `PiperVoiceConfig` lê o `.onnx.json` e monta a entrada do modelo, juntando os ditongos como o Piper.
  - O eSpeak NG e o `piper-tts` são GPL e **não vão no app**: servem só no computador como régua (`tools/voice`).
- APK com as bibliotecas nativas comprimidas (o ONNX Runtime ocupa ~40 MB sem compressão).

## Testado na 1.4.0
### Motor (JVM, `./gradlew :engine:test`): 92 testes, 0 falhas
Os testes de ferramenta pulam sem as variáveis de ambiente. Os novos de voz (`VoiceTest`) conferem:
- o texto preparado para a voz (horas, romanos, abreviações, "·", vírgulas);
- seis frases das aventuras idênticas à pronúncia de referência, a ligação entre palavras, a divisão em frases e o
  formato dos números de entrada do Piper;
- **todo o texto das três aventuras (mais de 3 000 frases)** vira só fonemas que a voz conhece e treinou.

### Pronúncia contra o eSpeak (computador)
Referência: `piper-tts` 1.9.1, com o eSpeak NG que as vozes usaram, sobre o corpus de todo texto das aventuras mais as
falas da IA de uma partida gravada.

| Conjunto | Palavras idênticas: só regras | Palavras idênticas: regras + léxico | Erro por fonema |
|---|---|---|---|
| Texto das três aventuras (39 162 palavras) | 55,9% | 98,3% | 0,38% |
| Aventuras + falas da IA (48 968 palavras) | 55,6% | 98,3% | 0,37% |
| Palavras que só a IA usou, com o léxico tirado só das aventuras (1 159) | — | 92,2% | — |

A última linha é a medida honesta para texto novo da IA. O que sobra é quase todo timbre de "e"/"o" (aberto ou
fechado) e casos em que o próprio eSpeak varia.

### Inteligibilidade (computador, `tools/voice/inteligibilidade.py`)
120 frases (60 das aventuras, 60 só da IA), sintetizadas com cada voz duas vezes: com a pronúncia do app e com a do
eSpeak. O áudio foi transcrito pelo Whisper "small" e comparado com o texto (taxa de erro de palavras).

| Voz | Pronúncia do app | Pronúncia do eSpeak |
|---|---|---|
| Faber | **12,2%** | 12,5% |
| Cadu | **10,9%** | 11,3% |

A pronúncia própria é entendida tão bem quanto a do eSpeak. Os piores casos são iguais nos dois e quase todos são
nomes das aventuras ("Frei Anselmo", "Ilda Maresia", "alçapão") que o Whisper não conhece. No computador (4 núcleos,
dividindo a CPU com o emulador), a síntese levou de 0,04 a 0,10 segundo por segundo de fala.

### Android (emulador x86_64 sem aceleração, rede desligada, `tools/emulator-tests.sh H`)
- Um arquivo errado foi recusado ("Tamanho inesperado…") e nada foi instalado.
- Faber e Cadu foram importadas e conferidas por SHA-256 (72 s e 56 s).
- A tela mostrou "Voz neural do app: Faber · no aparelho, offline · personagens: Cadu".
- Narração ("A maré sobe devagar sobre o cais.", Faber) seguida de fala de personagem ("Quem vem lá?", Cadu): 2 frases,
  4,0 s de áudio. O áudio que saiu foi gravado: pico 0,92, RMS 0,10.
  - O Whisper transcreveu o WAV gravado no aparelho como "Amareço a me devagar sobre o cais. Quem vem lá?".
  - Com a pronúncia do eSpeak, no computador, a mesma frase sai "Amareço a…" em 2 de 3 tentativas: o tropeço está nessa
    frase curta para o Whisper, não no caminho do Android.
- **Velocidade no emulador não serve de medida.** A CPU é emulada em software, inclusive as instruções vetoriais que o
  ONNX Runtime usa: carregar o Faber levou 142 s e a primeira frase (2,6 s de áudio) levou 26 minutos, cerca de 600 vezes
  mais lento que o tempo real. No computador a mesma frase leva menos de 0,3 s. O teste no emulador prova que o caminho
  inteiro funciona (importar, conferir, carregar, sintetizar, tocar, gravar), não o tempo.
- **Bug achado pelo teste e corrigido:** a saída de áudio era criada na mesma linha da síntese. Numa narração de um trecho
  só com duas frases, o som da primeira esperava a segunda ser gerada. Agora a saída de áudio é criada à parte e a
  primeira frase toca assim que fica pronta.
- **Pular e desligar (emulador, com a correção):** a primeira frase ("Silêncio.", 1,1 s de áudio) começou a tocar 0,2 s
  depois de ficar pronta; o botão de pular parou a fala em 195 ms e ela não voltou nos 3 s seguintes. Desligar a voz
  neural fez o status voltar para a voz do Android; religar voltou para a voz neural.

- **Sem as vozes neurais (regressão, `tools/emulator-tests.sh D`, APK final):** a aventura medieval passou inteira
  (feiticeira criada pela interface, Raio de Fogo num combate real, ajustes de voz, os dois finais). A tela de ajustes
  disse "Voz neural não instalada; usando a voz do Android. Narração em voz do Android indisponível neste aparelho. O
  jogo segue em texto." (o emulador não tem voz pt-BR). Na primeira rodada o emulador acusou "app não responde" no meio
  da partida, com o app ocupado desenhando e recompondo a tela (não travado); rodando de novo, os três testes passaram
  (13 min e 13,5 min). Não se repetiu, e não há nada da voz neural nesse caminho sem as vozes instaladas.
- **APK de release** (`app-release.apk`, 36,2 MB, versionCode 6): mesmo pacote e mesmo certificado das versões
  anteriores (SHA-256 DE:28:BB:A0…62:88), sem permissão de microfone, ONNX Runtime para arm64 e x86_64, sem minificação.
  Instalado no emulador, abriu sem erro. SHA-256 do arquivo:
  `cbeab04a2977ab18a32e67ee877f973dada5e83e4c955ed305438dd7c2fcfd83`.

## Não testado na 1.4.0
- **Velocidade num celular de verdade.** Não há aparelho ARM aqui, e a velocidade no emulador não vale como medida (acima).
  Num aparelho que gere a voz mais devagar do que ela fala, haverá pausas entre as frases; a tela avisa, e a voz do
  Android continua disponível.
- **O download das vozes pelo próprio app.** O teste usou a importação, que passa pela mesma conferência de tamanho e
  SHA-256. Os endereços foram conferidos do computador: respondem, e o tamanho e o SHA-256 batem com os arquivos testados.
- A voz neural ouvida por uma pessoa. A qualidade foi medida por transcrição automática.
- As duas vozes são masculinas. Uma voz feminina para as personagens fica para uma próxima versão.

# Versão 1.3.0

**Por que esta versão existe.** O dono do projeto pediu uma campanha de terror psicológico no estilo dos mitos de
Cthulhu, "a mais horripilante e imersiva possível". Os nomes, criaturas e lugares dos contos de H. P. Lovecraft e dos jogos
comerciais baseados neles têm donos e marcas, então a aventura é **original**: o mesmo tipo de horror (algo antigo e
indiferente que sonha no fundo do mar, gente comum perdendo a razão), com uma entidade criada aqui, **Thal-Nhuun,
Aquele que Sonha Sob o Sal**, no litoral do Brasil em 1926.

## O que mudou
- **Terceira aventura, "O Que Sonha Sob o Sal"**:
  - 3 atos: a vila de Sant'Ana do Breu, o Asilo Santa Clara do Mar na Ilha da Vigília, e a descida até a igreja afundada;
  - 5 finais: O Sino que Acorda, A Vigília, Maré Alta, A Turma de 1926 (internados) e Bom Dia, Turma de 1919 (o sonho);
  - classes de 1926 (combatente, detetive, médica, ocultista, repórter, religioso), 7 origens, 8 retratos e 7 personagens prontos;
  - termos secretos que a IA não pode citar antes da pista certa (a noviça morta, a turma de 1919, o nome verdadeiro,
    o plano do Dr. Ferraz, a igreja afundada).
- **Lucidez** (só nessa aventura), sempre aplicada pelo motor, nunca pelo mestre:
  - máxima = 10 + Intuição + Presença (mínimo 6), menos as cicatrizes;
  - Abalado (metade ou menos): desvantagem em Destreza e Presença;
  - Delirante (3 ou menos): desvantagem em Percepção e Investigação, e algumas escolhas só aparecem para quem delira;
  - Perdido (zero em combate): fora de ação até ser acalmado. Zero fora de combate deixa uma cicatriz (máxima −1 para sempre);
  - o horror de cada cena só cobra uma vez (registro de recompensas), descanso curto devolve 1 e longo 1d4+1;
  - quem joga sozinho rola dois dados nos testes de horror.
- **Alucinações**:
  - ao entrar numa cena nova, quem está Delirante percebe algo que não está lá; quem está Abalado, uma vez em cada três;
  - aparecem como "Só <nome> percebe", com a etiqueta Roteiro, um sussurro e uma vibração curta;
  - são 24 frases do roteiro, sem repetir até acabar, e entre duas visões passa pelo menos uma cena;
  - a escolha não usa o dado da campanha, então não muda nenhum resultado.
- **Imersão no app** quando a aventura é de terror:
  - paleta escura;
  - vinheta que escurece com a pior Lucidez do grupo, pisca vermelho a cada perda e fica esverdeada no delírio;
  - barra de Lucidez na faixa do jogador, na ficha e no combate;
  - voz do narrador 12% mais lenta e 10% mais grave;
  - efeito de ambiente ao entrar nas cenas (ondas, sino, rangido, gotejar, grito ao longe, batimento);
  - aviso de conteúdo na escolha da aventura.
- **Arte**:
  - 34 cenas e finais em preto e branco com grão e arranhões de filme;
  - 8 retratos de 1926, 8 personagens do roteiro e 4 criaturas que nunca aparecem inteiras;
  - o mapa do Breu, gerado por `tools/art/generate-art-terror.js`.
- **Som** (todo sintetizado por `tools/audio/generate-audio.py`):
  - 10 trilhas **estéreo** com loops de 45 a 96 s: névoa, caixa de música com a cantiga do Breu, órgão, sussurros,
    asilo, pesadelo, abismo, combate em 7/8, o Arauto e o final;
  - instrumentos feitos para assustar:
    - cordas em enxame a quartos de tom que escorregam;
    - metal arcado com água (tipo *waterphone*);
    - uma criança cantarolando a cantiga, longe e de lado;
    - respiração colada no ouvido e sussurros que dão a volta;
    - grave de 32 a 38 Hz que respira;
    - escala de Shepard que desce sem fim;
    - caixa de música que perde a corda até a catraca dar corda de novo;
  - 10 efeitos: susto (cordas raspando, pancada de metal e o grave despencando), respiração, sussurro, batimento, sino,
    rangido, gotejar, grito, trovão e ondas;
  - o susto toca ao chegar à Porta e quando alguém enlouquece;
  - ambiente sem hora certa: a cada 35 a 95 s, numa cena (não no combate), um desses sons baixinho e de um lado só;
  - folga para a compressão: nenhuma trilha decodificada passa de 0,95 de pico.
- **Mestre IA**: o prompt ganha o tom de terror (assustar pelo detalhe, nunca descrever a criatura inteira, sem gore,
  nunca anunciar perda de Lucidez). A IA continua só narrando.
- Versão 1.3.0 (versionCode 5), mesma assinatura. APK SHA-256 `a79a6733…0dabcab0` (completo em `docs/release-1.3.0.md`).

## Testado na 1.3.0
### Motor (JVM, `./gradlew :engine:test`): 83 testes, 0 falhas (4 pulados: os da IA, que precisam do modelo)
- Campanhas completas do terror no modo guiado:
  - a investigação inteira até O Sino que Acorda;
  - ficar do lado de lá (A Vigília), fugir da Porta (Maré Alta), ser vencido na Grande Sessão (internados);
  - delirar e ficar em 1919 (o sonho);
  - falhar todas as rolagens sem travar;
  - 120 partidas aleatórias, todas terminando com Lucidez e PV dentro dos limites e sem recompensa repetida.
    Finais: internados 36, sonho 42, vigília 19, maré 19, despertar 4.
- Lucidez: máxima por atributos, limiares, cicatriz, desvantagens, horror cobrado uma vez só, save guarda Lucidez e cicatrizes.
- Alucinações: aparecem para quem delira e depois da narração; não repetem até acabar; Abalado vê às vezes; quem está
  bem, os finais e as outras aventuras nunca.
- Equilíbrio, com a investigação completa e o dado do motor (30 campanhas por tamanho de grupo):

  | Jogadores | Cicatrizes por personagem (média) | Lucidez na Porta (média) | O Sino que Acorda |
  |---|---|---|---|
  | 1 | 1,77 | 2,9 | 9 de 30 |
  | 2 | 1,25 | 5,2 | 13 de 30 |
  | 4 | 0,60 | 5,7 | 14 de 30 |

  As outras campanhas dessas sondas terminam internadas: o grupo chega à Porta, mas perde a luta final. É de propósito:
  o final bom exige a investigação e um pouco de sorte. Numa partida com dado médio (10) aparecem 7 visões sozinho,
  3 com dois jogadores e 20 com quatro.
- Arte, músicas e efeitos citados pela aventura existem (teste de conteúdo).

### Emulador
| Teste | Resultado |
|---|---|
| G1: aviso, criação pela interface, barra de Lucidez | **passou** (10 min) |
| G2: campanha de terror completa, dois jogadores, modo guiado | **passou**: O Sino que Acorda, Lucidez mínima 4, nenhuma narração da IA |
| FT: partida de terror inteira com som e espectro | **passou** (69 min) |
| A1 (criação e jogo pela interface) | **passou** (12 a 14 min, três vezes) |
| A2 (reabrir, exportar e restaurar backup) | **passou** (3,7 min) depois de corrigir o teste (abaixo) |
| B (campanhas guiadas) | **passou** (3 de 3, 24 min) |
| D (aventura medieval) | **passou** (3 de 3, 25 min) na segunda rodada; na primeira, o 3º teste parou por ANR (abaixo) |
| E (dado, música, som) | **passou** (14 min) |

**A2** falhou duas vezes antes de passar, as duas por causa do teste:
- O teste via a campanha restaurada na lista e mandava abrir enquanto o app ainda estava em "Restaurando backup…". Com
  o app ocupado, o pedido de abrir é ignorado. O teste agora espera o app terminar.
- Uma das rodadas foi do A2 sozinho, sem o A1 antes, e nesse caso "Continuar" abre outra campanha.

**D:** na primeira rodada, o terceiro teste parou por "app não responde" logo depois de uma luta. A causa foi o
sistema esperar 5 s para dar o foco à tela. Dessa vez nada mais rodava no computador. Oito rastreamentos da thread
principal durante o teste mostram só o trabalho normal da tela, sem código do app preso, com ela uns 70% ocupada.
Na segunda rodada, os 3 testes passaram.

A explicação mais provável é a lentidão do emulador sem aceleração (cada quadro leva dezenas de vezes mais que num
celular), mas não está provado. Fica como risco a conferir num celular de verdade.

**G1** achou dois problemas, os dois corrigidos:
- **No app:** o resumo da ficha, na criação, não mostrava a Lucidez, porque ela só era calculada ao começar a campanha.
  A prévia agora usa a mesma regra do motor.
- **No teste:** o aviso de conteúdo fica dentro do cartão clicável da aventura, e o teste o procurava no lugar errado
  da árvore de acessibilidade.

**FT, a partida de terror com som:**
- 2 jogadores, final A Turma de 1926 (internados), 118 passos e 35 rolagens no dado animado.
- Tocaram **as 10 trilhas de terror**.
- Efeitos pedidos:
  - 18 sussurros e 18 batimentos;
  - 12 gotejares, 7 sinos e 5 respirações;
  - 1 susto;
  - 136 vibrações.
- A Lucidez terminou em 2/11 e 6/11.

**O espectro gravado** (Visualizer do Android, 8 bits; `tools/audio/analisar-espectro.py`):
- **Trilhas, trechos de 30 s ou mais, pelo timbre (espectro médio, longe dos efeitos):**
  - terror: **16 de 18** certas;
  - Coroa: 20 de 22; Brisaleira: 15 de 17.
- **Alinhamento no tempo:** terror 9 de 18, Coroa 21 de 22, Brisaleira 11 de 17.
  - As trilhas de terror são texturas sem ritmo nem notas, e por isso alinham mal no tempo. A medida pelo timbre
    entrou no analisador para elas.
  - As duas que falharam são trechos do *abismo*. Quase toda a energia dele está num grave de 32 a 38 Hz, abaixo da
    faixa que a análise mede (a partir de 43 Hz). Nesses trechos, a gravação tem o grave forte e o médio
    30 dB abaixo, como o original.
- **Efeitos que subiram o nível do som:** terror 204 de 219, Coroa 228 de 241, Brisaleira 139 de 148.
- **Clipping:** 1 amostra no terror, 4 na Coroa, nenhuma na Brisaleira.

**Três tentativas de FT pararam por "app não responde" (ANR)** no começo da partida, com o mesmo sinal do D (o
sistema esperou 5 s para dar o foco à tela). Nelas, o teste da IA também rodava no computador, disputando o
processador. Os rastreamentos não mostram trava. Com o teste da IA pausado, a partida rodou inteira.

**Limites dessa medição:**
- o Visualizer tem 8 bits;
- o áudio do emulador engasga e atrasa até alguns segundos;
- o emulador não tem voz pt-BR;
- o emulador não vibra: o teste confere que o app pediu a vibração.

### Mestre IA na aventura de terror (computador, modelo real, rede desligada)
`AiHostTest.campanhaDeTerrorComIA`: **passou** em 23 min.
- O modelo foi o mesmo do app (Qwen2.5 1.5B Instruct Q4_K_M), pelo mesmo código nativo, com dois jogadores, ações
  livres e conversas.
- A campanha chegou ao final O Sino que Acorda.
- Foram 67 respostas da IA e 3 quedas para o roteiro (resposta recusada pelo motor, que usa o texto pronto).
- Cada chamada levou em média 19 s neste computador, sem placa de vídeo.
- Nenhuma resposta da IA anunciou perda ou ganho de Lucidez.
- Nenhuma recompensa foi dada duas vezes.
- As regras, as rolagens e a Lucidez continuaram só com o motor.

**Qualidade do texto, lida na transcrição:**
- A IA segue os fatos das cenas: a pensão com o relógio parado às 3h33, Lúcio desenhando a porta, o badalo no fundo
  da igreja afogada.
- Em umas três em cada dez narrações há erro de português ou frase sem sentido. Exemplos: "Nua na penumbra",
  "aranhaio", "recém-igualizada" e uma narração em primeira pessoa.
- O medo vem mais dos fatos do roteiro do que da escrita da IA.

O modo IA funciona nessa aventura, mas o modo guiado continua sendo a forma recomendada de jogar o terror. O app já
mostra qual mestre está narrando.

## Não testado na 1.3.0
- **Celular de verdade.** O emulador não vibra (o teste confere que o app pediu a vibração) e não tem voz pt-BR
  instalada, então a voz mais grave não foi ouvida.
- **Mestre IA na aventura de terror num celular.** Ele foi testado só no computador (acima), como nas outras aventuras.
- O efeito da vinheta e do vermelho em telas de outros tamanhos e brilhos.

# Versão 1.2.1

**Por que esta versão existe.** O dono do projeto testou a 1.2.0 e não queria ter que rolar um d20 físico. O que pediu
foi a animação na tela com som e vibração. Na 1.2.0 a escolha entre "Rolar d20 no app" e "Vou rolar um dado físico"
aparecia em todo teste, e a vibração só acontecia no 20 e no 1.

## O que mudou
- O painel do teste mostra um **d20 grande para tocar**, mais o botão "Rolar o d20".
- A opção de dado físico, no teste e no combate, fica escondida até ser ligada em "Música, efeitos e dado".
  Ela vem desligada.
- **Toda rolagem vibra**: um chacoalhar enquanto o dado quica e uma pancada quando ele para (mais forte no 20 e no 1).
- O dado quica e gira por 1,2 s (antes 0,9 s), e as faces desaceleram até parar.
- A animação do dado ignora a escala de animação do sistema. Com "remover animações" ligado, ela não pula mais direto
  para o resultado. Isso não foi testado num celular com essa opção ligada.
- Versão 1.2.1 (versionCode 4), mesma assinatura. APK SHA-256 `5312116e…262407dd` (completo em `docs/release-1.2.1.md`).

## Testado na 1.2.1 (emulador, app final)
| Teste | Resultado |
|---|---|
| E (dado, música, som) | **passou** (6,4 min) |
| A1, A2 (aceite da 1.0.0) | **passaram** (A1 em 9 min, A2 em 2,6 min) |
| D (aventura medieval) | **passou** (3 de 3, 18,7 min) |
| B (campanhas guiadas) | **passou** (3 de 3, 16,9 min) |

**Atualização 1.2.0 → 1.2.1 com os APKs de distribuição.**
- Uma campanha foi criada na 1.2.0 e a 1.2.1 foi instalada por cima. O Android aceitou, e o pacote passou a `versionCode=4`.
- "Continuar" voltou à campanha.
- Num teste de Investigação, o painel mostrou o d20 grande, sem opção de dado físico.
- Um toque no dado fez o d20 cair e girar na tela, e o resultado foi 17 → SUCESSO.

- **E:**
  - o teste toca **no próprio d20 do painel**;
  - confere que o dado gira e para no valor do motor, com o som "dado" e o do resultado;
  - confere que o app pediu **pelo menos duas vibrações** na rolagem (ao chacoalhar e ao parar).
- **A1 e E:** conferem que a opção de dado físico não aparece sem ser ligada. Depois a ligam e rolam um dado físico.
- **Vibração:** o emulador não vibra. O teste confere que o app pediu a vibração, não que o aparelho vibrou.
  Falta sentir num celular.

# Versão 1.2.0

## Entregáveis
| Item | Onde |
|---|---|
| APK `CronicasDaMare-1.2.0.apk` (assinado; SHA-256 `0ff1344e…85dfa7`, completo em `docs/release-1.2.0.md`) | entregue ao dono do projeto |
| Código-fonte | branch `claude/sharp-albattani-42s4cn` |

- Mesmo pacote, versão `1.2.0` (versionCode 3).
- **Mesma chave da 1.0.0 e da 1.1.0**: `apksigner verify --print-certs` mostra o certificado SHA-256 `DE:28:BB:A0:…:D4:35:62:88`.

## O que mudou
1. **Dado animado.** Cada rolagem do grupo (teste, ataque, magia, resistência) mostra um d20 que gira por 0,9 s e para.
   - **O motor rola antes e grava o resultado.** O motor passou a registrar cada rolagem (`DiceEvent`: quem, o quê,
     dados, bônus, total, CD ou Defesa, crítico, dano), e a animação só lê esse registro.
   - O número que passa durante o giro é sorteado à parte e não tem efeito. Pular a animação não muda nada.
   - Com dado físico, a tela mostra o valor digitado sem giro, com a marca "dado físico".
   - Com vantagem ou desvantagem, aparecem os dois dados e o descartado fica apagado.
2. **Música por cena.**
   - 10 trilhas em loop (26 a 46 s), escolhidas pelo conteúdo da aventura: lugar, cena, encontro, combate, final.
   - Os chefes têm trilha própria.
   - A troca entre trilhas é suave (cerca de 1,5 s).
   - A música abaixa para 35% enquanto o narrador fala e para quando o app sai da tela.
3. **16 efeitos sonoros** ligados aos eventos do jogo:
   - dado, sucesso, falha, crítico, desastre;
   - golpe e flecha recebidos, dano, magia, cura;
   - moedas, pista, nível, início de combate, vitória, derrota.
   - Há também vibração curta em críticos, golpes recebidos e nível.
4. **Painel "Música, efeitos e dado"** (tela inicial e Ajustes): música, efeitos, volumes, dado animado e vibração.
5. **Áudio original**, gerado por `tools/audio/generate-audio.py`:
   - síntese em numpy: corda dedilhada, flauta, órgão, coro, sino, metais, tambores, ruído filtrado e reverberação;
   - OGG Vorbis mono a 22 kHz, 1,7 MB no total.

## Testado na 1.2.0
### Motor (JVM): 63 testes, 0 falhas (3 da IA real pulados sem o modelo)
- `DiceFeedTest` (novo, 4 testes):
  - um teste de cena (dado digitado) grava os mesmos dados, total e resultado que o motor calculou; a CD só entra
    no registro quando não é secreta;
  - ataque do jogador com 20 natural (crítico, com dano) e com 1 natural (falha crítica, sem dano);
  - ataques dos inimigos entram como "do inimigo", com dano só quando acertam;
  - o registro fica limitado às 16 rolagens mais recentes, em ordem e sem repetição;
  - o registro sobrevive ao save e ao backup.
- `ContentTest.musicasExistem`: toda trilha citada pelas duas aventuras existe em `assets/audio/musica`.

### Emulador (API 30, x86_64, sem aceleração)
| Teste | O que faz | Resultado |
|---|---|---|
| E (novo) | Ver detalhes abaixo. | **passou** (5 rodadas seguidas; a última com o app final, em cerca de 6 min) |
| D | Os mesmos 3 testes da 1.1.0 (interface da feiticeira e duas campanhas medievais completas). | **passou** (3 de 3, 18,5 min) |
| A1, A2, B | Os testes de aceite da 1.0.0 (o A1 agora rola com o dado animado ligado). | **passaram** (A1 em 7,6 min, A2 em 2,6 min, B 3 de 3) |

Todos esses resultados são da última rodada, com o app final (só a cor do fundo do dado mudou depois, e o E foi
rodado de novo com ela).

### Atualização por cima da 1.1.0 (emulador, APKs de distribuição)
- **Instalação e campanha na 1.1.0:**
  - a 1.1.0 assinada foi instalada num emulador limpo;
  - uma campanha de A Coroa de Brasa foi criada pela interface e jogada até a praça de Pedravau.
- **Atualização:** a 1.2.0 assinada foi instalada por cima (`adb install -r`). O Android aceitou, o que confirma a
  mesma assinatura, e o pacote passou a `versionCode=3`.
- **Depois de abrir:**
  - "Continuar: A Coroa de Brasa — A praça de Pedravau" estava lá;
  - o cartão "Música e efeitos" apareceu;
  - o Android mostrou o player de música do app tocando (`dumpsys audio`).
- **Dado no APK de distribuição** (que passa pelo R8): um teste de Medicina rolado no app mostrou o dado caindo e
  girando, e o resultado (6, FALHA) foi registrado como no motor.
- Essa atualização foi feita com o APK de distribuição anterior ao fundo opaco do dado. O APK final só muda essa cor,
  e foi conferido com `apksigner` (mesmo certificado) e `aapt` (versão 1.2.0, versionCode 3).

**O que o teste E faz, passo a passo:**
1. Na tela inicial, confere que a trilha é o tema principal.
2. Cria uma campanha de A Coroa de Brasa pela interface e confere a trilha da estalagem.
3. Rola um teste no app com o relógio das animações parado e confere:
   - o dado aparece girando, sem valor;
   - depois de 1,1 s ele para no **mesmo número do motor**;
   - a linha de resultado traz o total e SUCESSO/FALHA;
   - os sons de dado e de resultado foram tocados;
   - o painel fecha sozinho.
4. Digita **20 num dado físico** e confere: nenhum giro, "20 natural!", "dado físico", som de crítico e nenhum som de rolar.
5. Entra numa briga e confere a trilha de combate e o som de início.
6. Ataca pelo botão e confere que o dado do ataque mostra a Defesa do alvo.
7. Vence e confere que a música volta para a da estalagem e que os sons golpe, vitória e página foram tocados.
8. Desliga e religa a música pelo painel.

Ao longo do teste, salva capturas do dado girando, parado e do dado físico 20.

**O que os testes encontraram e foi corrigido:**
- **Resultado visível durante o giro.** A primeira captura mostrou que o fundo do dado era transparente demais: dava para
  ler o resultado ("13 · SUCESSO") no painel atrás do dado enquanto ele ainda girava.
  - Primeiro o fundo ficou quase opaco (95%).
  - Na captura do APK de distribuição o resultado ainda aparecia de leve. Agora o fundo é totalmente opaco.
- **Tela travando ao carregar a música.** Ao começar uma campanha, a tela às vezes não ficava ociosa dentro do prazo do
  teste. O logcat mostrou a tela parada por até 8 s.
  - O app abria cada trilha com `MediaPlayer.prepare()` na thread principal. Agora usa `prepareAsync()`.
  - Neste emulador tudo roda em software. Com música tocando, o decodificador de áudio do Android ocupava quase um
    núcleo inteiro (94%); sem música, 7%.
  - Por isso os testes de aceite rodam com música e efeitos desligados:
    - A1 e A2 com o dado animado ligado;
    - B e D com o dado animado também desligado nas campanhas jogadas pelo ViewModel;
    - o E testa o som à parte.
  - Ainda assim, ao começar uma campanha a tela às vezes demorava mais que o prazo do Espresso para ficar ociosa.
    A espera do teste passou a tolerar isso dentro do próprio prazo (até 300 s); na última rodada isso aconteceu
    2 vezes, ambas no início de uma campanha. Um travamento de verdade ainda faria o teste falhar.
  - Com música ligada por uma campanha inteira, o emulador não acompanhou. Isso não diz como um celular se comporta,
    mas também não prova que ele vai bem.
- **Etiquetas fundidas no teste.** O painel do dado é clicável (toque para pular), e o Compose funde as etiquetas de
  teste dos filhos de um elemento clicável. O teste passou a procurar as peças do dado na árvore sem fusão.
- **Final do dragão solo dependia da sorte.** O teste D "solo pela ponte" esperava sempre `fim_dragao`. Mas, sozinho
  contra o dragão, o herói às vezes cai mesmo tirando 20 em tudo, porque os inimigos rolam com a semente aleatória da campanha.
  - No motor, com 60 sementes, deu `fim_dragao` 40 vezes, `fim_chamas` 15 e `fim_sombrio` 5. A 1.1.0 dá exatamente
    o mesmo, então não é efeito das mudanças desta versão.
  - O ajudante do teste no app só ataca, sem poções nem habilidades, e perdeu as duas vezes nesta rodada. Na 1.1.0 ele tinha ganhado.
  - O teste agora aceita os finais desse caminho. O `fim_dragao` continua garantido pelo teste do motor com semente fixa.
- **Teclado aberto travando o teste.** O teste agora fecha o teclado depois de digitar. Com o teclado aberto, o emulador
  lento às vezes não ficava ocioso.

### Medido nos arquivos de áudio (não ouvido)
- Trilhas:
  - volume médio entre −13,7 e −14,0 dBFS (normalizadas, sem saltos de volume entre cenas);
  - pico máximo −0,9 dBFS, sem clipping.
- Emenda dos loops: a diferença entre a última e a primeira amostra é no máximo 0,08. Está abaixo do passo normal entre
  duas amostras da própria música (o percentil 99 fica entre 0,17 e 0,27), então não deve haver estalo na volta.
- Efeitos: entre −27 e −15 dBFS, com pico máximo −1,2 dBFS.
- Os espectrogramas das trilhas foram revisados durante a geração: a trilha de combate saiu como um "muro de ruído"
  e foi refeita com baixo filtrado e pandeiro mais baixo.

## Não testado na 1.2.0
- **Ninguém ouviu a música nem os efeitos.** Eu não tenho como ouvir áudio. O emulador roda com `-no-audio`, e o teste
  só confirma que o Android abriu e tocou o arquivo certo (MediaPlayer e SoundPool sem erro).
  - A qualidade musical (se as trilhas são agradáveis, se cansam no loop, se os efeitos combinam) só foi verificada por
    medidas e espectrogramas.
  - Para avaliar, ouça os OGG de amostra enviados junto com o APK, ou o jogo num celular. Qualquer trilha pode ser
    ajustada e regerada pelo programa.
- **O loop do MediaPlayer pode ter uma pausa curta na volta** em alguns aparelhos (comportamento do Android com OGG).
  Não foi medido num celular.
- **A vibração não foi sentida**: o emulador não vibra. Só foi testado que o app pede a vibração sem erro.
- Desempenho num celular real (música tocando, dado animado), som com fones Bluetooth e interrupções por chamadas:
  nada disso foi testado.
- Continua valendo o que a 1.1.0 diz sobre a voz e o Mestre IA: o Mestre IA foi validado só no computador.

# Versão 1.1.0

## Entregáveis
| Item | Onde |
|---|---|
| APK `CronicasDaMare-1.1.0.apk` (assinado; SHA-256 `6a8c1f0c…0d914b5ac477`) | entregue ao dono do projeto; notas em `docs/release-1.1.0.md` |
| Código-fonte | branch `claude/sharp-albattani-42s4cn` |

- Mesmo pacote (`io.github.rickamaral94.cronicasdamare`), versão `1.1.0` (versionCode 2).
- **Mesma chave da 1.0.0.** `apksigner verify --print-certs` mostra o certificado SHA-256 `DE:28:BB:A0:…:D4:35:62:88`, o mesmo da 1.0.0.
  A chave continua fora do repositório.

## O que mudou
1. **Nova aventura "A Coroa de Brasa"** (fantasia medieval clássica):
   - 3 atos, 30 cenas (5 delas são os finais), 12 locais, 16 encontros e 21 tipos de inimigo.
   - 6 classes (guerreiro, arqueiro, ladino, mago, feiticeiro, clérigo), 6 origens e 6 personagens prontos.
   - Monstros escolhidos do folclore europeu (goblins, orcs, esqueletos, carniçais, lobos, aranhas gigantes, troll,
     armaduras animadas, dragão). Ficaram de fora, de propósito, as criaturas exclusivas de jogos comerciais.
2. **O motor passou a aceitar várias aventuras**. Cada save guarda a sua (`contentId`), e o backup recusa uma aventura que o app não conhece.
3. **Voz**:
   - Escolha automática da melhor voz pt offline e divisão em frases com pausas.
   - Segunda voz (ou outro tom) para falas de NPCs; termos de regra lidos por extenso.
   - Painel de ajustes: voz, velocidade, tom, mecanismo, exemplo e instalar vozes.
4. **Arte**: 63 imagens novas (cenas, retratos, criaturas, mapa e uma capa nova com as duas aventuras), geradas pelo
   programa `tools/art/generate-art-medieval.js`.

## Testado na 1.1.0
### Motor (JVM, `./gradlew :engine:test`): 57 testes, 0 falhas
Os 2 testes da IA real só rodam com o modelo (ver abaixo).
- As validações de conteúdo (referências, cenas alcançáveis, sem beco sem saída) agora rodam para **as duas aventuras**.
  - Um teste novo exige que toda imagem citada exista no APK.
  - Outro confere que cada classe e cada origem só usa habilidades e itens que existem.
- **A Coroa de Brasa no modo guiado**:
  - Campanhas completas até 4 finais diferentes:
    - `fim_sono` com 2 jogadores;
    - `fim_pacto_fogo` com 4;
    - `fim_dragao` solo pela ponte;
    - `fim_chamas` fugindo do dragão.
  - Falhando **todas** as rolagens com 1 e com 3 jogadores: termina em `fim_sombrio` sem travar.
  - 120 partidas com escolhas aleatórias, todas chegando a um final, com os cinco finais aparecendo.
  - Save e backup guardam e reabrem a aventura certa.
- **Voz** (`SpeechTest`, 4 testes): leitura de dados e siglas, separação de falas entre aspas e travessões, divisão em
  frases e pausas.
- Todos os testes da 1.0.0 (A Luz de Brisaleira) continuam passando.

### Atualização por cima da 1.0.0 (emulador, APKs de distribuição)
- O emulador tinha a 1.0.0 assinada instalada, com uma campanha salva. A 1.1.0 foi instalada por cima (`adb install -r`).
- O Android aceitou a atualização, o que confirma a mesma assinatura, e o pacote passou a `versionCode=2`.
- Ao abrir, a campanha salva na 1.0.0 continuou na lista e em "Continuar".
- A tela inicial mostra "2 aventuras" e o cartão "Voz do narrador".
- Feito duas vezes:
  - com um build anterior;
  - com o **APK final**: uma campanha criada na 1.0.0, depois a atualização, e "Continuar" voltou à mesma cena com o mesmo personagem.
- Com o APK final, uma campanha nova de A Coroa de Brasa foi começada pela tela "Nova campanha":
  - o seletor de aventura apareceu;
  - a cena da estalagem do Javali Dourado abriu com a personagem pronta Bruna Escudo-de-Ferro;
  - a etiqueta "MESTRE GUIADO" estava na tela.

### Emulador (API 30, x86_64, sem aceleração; testes instrumentados)
| Teste | O que faz | Resultado |
|---|---|---|
| D (novo) | **Pela interface**:<br>– escolhe "A Coroa de Brasa" e confere que só as classes medievais aparecem (guerreiro, arqueiro, mago…, sem as da outra aventura);<br>– cria "Zélia Faísca", feiticeira (origem aprendiz, magias recomendadas, retrato medieval), com uma arqueira pronta como 2º personagem;<br>– abre Ajustes → "Ajustar voz…", confere velocidade, tom e "Ouvir um exemplo" e fecha;<br>– na briga da estalagem, toca em "Usar" em **Raio de Fogo** e escolhe o alvo; o combate termina e a história segue.<br>Também joga **2 campanhas guiadas completas**:<br>– 2 jogadores até `fim_sono` (113 passos, nível 5);<br>– solo pela ponte até `fim_dragao` (95 passos, nível 5).<br>Em ambas aparece o epílogo, nenhuma entrada está marcada como IA e o save tem o mesmo final. | **passou** (3 de 3, 15 min) |
| A1, A2, B | Os testes de aceite da 1.0.0 (ficha, troca de jogador, dados, combate, nível, reabrir depois de encerrar o app, exportar e restaurar backup, 3 campanhas guiadas completas). | **passaram** |

Na primeira rodada, o A2 falhou: o novo cartão "Voz do narrador" empurrou o cartão da campanha para baixo, e o teste tocava
num botão "Exportar" que estava fora da tela. Uma pessoa rolaria a tela, então isso não era erro do app.
O teste passou a rolar até o botão (que ganhou uma etiqueta de teste), e A1 e A2 passaram de novo com o app final.

### Não testado na 1.1.0
- **A voz nova não foi ouvida.** A imagem do emulador não tem nenhum motor de voz, e o app mostrou corretamente
  "Narração em voz indisponível neste aparelho".
  - Foram testados a escolha da melhor voz, as pausas, a segunda voz e a leitura de termos: só a lógica (testes JVM)
    e a tela de ajustes (emulador).
  - Falta ouvir num celular. Para uma voz bem natural, instale a voz pt-BR de alta qualidade da "Fala do Google"
    (botão "Instalar vozes" no painel).
  - Um próximo passo possível é uma voz neural própria, offline, dentro do app (por exemplo Piper/sherpa-onnx).
    Ela aumentaria o APK em dezenas de MB.
- As mesmas limitações da 1.0.0 continuam: nenhum celular real foi usado; o Mestre IA não foi jogado dentro do app
  (só no computador, ver abaixo).

### Mestre IA na aventura medieval (computador, modelo real, sem rede)
Teste `AiHostTest.campanhaMedievalComIA`: mesmo motor e mesmo código nativo do app, Qwen2.5 1.5B, rede isolada (`unshare -n`).
- **A Coroa de Brasa jogada inteira com a IA**, com 2 jogadores e ações livres digitadas em 5 cenas: chegou ao final `fim_sono`.
- 70 chamadas ao modelo, 70 respostas da IA e **0 quedas para o roteiro**; média de **11,2 s** por resposta em 4 núcleos de servidor.
- Leitura da transcrição: a narração acompanha as cenas, os NPCs e a ordem da história (estalagem, encruzilhada, bosque,
  minas, salão do dragão). Como na outra aventura, o modelo pequeno às vezes inventa detalhes:
  - deu um nome ao barão, que o roteiro não nomeia;
  - citou "a luz do farol" nas minas;
  - escreveu algumas frases sem sentido ("o corvo… seus galhos").

  Isso não muda regras, recompensas nem pistas, que continuam com o motor.
- Com isso, o Mestre IA foi validado **no computador** nas duas aventuras. Num celular ele continua sem validação.



# Versão 1.0.0

O que foi **compilado**, o que foi **testado** (e onde) e o que **falta**, sem misturar os três.
Quando algo foi verificado só fora do Android, isso está escrito.

## 1. Entregáveis

| Item | Onde |
|---|---|
| APK de distribuição `CronicasDaMare-1.0.0.apk` (assinado; SHA-256 `ad0e7499…5627e2b`) | entregue ao dono do projeto. A página de Releases ainda precisa ser criada no GitHub (o ambiente de desenvolvimento não tem permissão para isso); o texto está em `docs/release-1.0.0.md` |
| Código-fonte | este repositório, branch `claude/sharp-albattani-42s4cn` |
| Instruções de compilar, instalar, modo IA e modo guiado | `README.md` |
| Testes automáticos | `engine/src/test` (JVM), `app/src/androidTest` (emulador), `tools/` |

### Pacote e assinatura
- Pacote: `io.github.rickamaral94.cronicasdamare`, versão `1.0.0` (versionCode 1), Android 8.0+ (minSdk 26, targetSdk 35).
- Assinatura **APK Signature Scheme v2**, 1 signatário, conferida com `apksigner verify --print-certs`.
  - Certificado: `CN=Cronicas da Mare, O=rickamaral94, C=BR`, RSA 4096, validade de 100 anos.
  - SHA-256 do certificado: `DE:28:BB:A0:86:32:51:61:29:15:DA:AD:5B:4F:EF:0C:E4:04:AB:89:25:D2:8A:DD:A6:CA:F8:65:D4:35:62:88`
- A chave privada e a senha **não estão no repositório** (`.gitignore` bloqueia `*.jks`, `*.keystore` e
  `keystore.properties`; o `build.gradle.kts` só lê a chave de fora do git). Elas foram entregues ao dono do projeto
  em separado. As próximas versões precisam ser assinadas com essa mesma chave e manter o mesmo pacote.
- O APK traz código nativo para `arm64-v8a` (celulares) e `x86_64` (emuladores e Chromebooks).

## 2. Compilado

- `engine` (Kotlin puro): regras d20 próprias, personagens, combate, motor, mestres IA e guiado, saves e a campanha.
- `app` (Jetpack Compose): todas as telas, TTS, download e verificação do modelo, backup pelo seletor de arquivos.
- `native` + `third_party/llama.cpp`: biblioteca JNI `librpgllama.so` (CPU, `-O3`), compilada para arm64-v8a e x86_64.
- O build de release passou com R8 desligado (o APK tem 22 MB e o modelo não vai dentro dele).

## 3. Testado

### 3.1 Motor e campanha (JVM, `./gradlew :engine:test`)
43 testes, 0 falhas. Os 2 testes da IA real só rodam quando o modelo é informado (ver 3.2).
- **Regras**: atributos, perícias, testes, vantagem e desvantagem, críticos, CD secreta.
  Não dá para mudar o resultado depois do dado: a CD é fixada antes e a rolagem é única por teste pendente.
- **Combate**: iniciativa, posições (perto, longe, cobertura), condições, habilidades e magias com custo,
  e saídas por fuga, negociação e rendição.
- **Progressão**: XP calculado pelo motor, subida de nível e benefícios.
  - Livro-razão de recompensas: repetir a ação, pedir a cena de novo ou recarregar o save **não** repete XP nem item.
- **Saves**: várias campanhas e cópia de segurança contra arquivo corrompido.
  - Backup com SHA-256; um backup adulterado é recusado; restaurar sem perder progresso.
- **Campanha completa no modo guiado**:
  - finais diferentes (Pacto, Venda, Reacender o farol);
  - falhando **todas** as rolagens (não trava);
  - 80 partidas com escolhas aleatórias, todas chegando a um final.
- **IA (sem modelo)**: um filtro bloqueia segredos ainda não descobertos. As propostas da IA passam pela validação do motor.
  - O texto da IA é limpo: tira listas de opções, números de regra, repetições e frases cortadas.
  - Uma fala de NPC que não transmite o fato oficial é trocada pelo roteiro, marcada como "Roteiro".

### 3.2 Mestre IA com o modelo real, sem rede (computador, Linux x86_64)
Teste: `tools/test-ai-host.sh` com o mesmo código nativo e o mesmo motor do app, num namespace de rede isolado
(`unshare -n`; o próprio teste confirma "REDE: BLOQUEADA").
- **Campanha completa jogada até o fim com a IA**: final `fim_passagem`, 65 chamadas ao modelo, 63 respostas da IA,
  0 quedas para o roteiro. Uma resposta levou em média **22,8 s** em 4 núcleos de servidor (sem GPU).
- Gramática JSON da ação livre: a IA classifica ações digitadas (perícia, dificuldade, alvo) e o motor valida.
- Leitura da transcrição: a narração é coerente com a cena, mas o modelo pequeno (1,5 B) às vezes repete frases,
  inventa detalhes pequenos e erra nomes.
  - Por isso entrou o filtro da seção 3.1. Depois dele, a fala do NPC que antes contradizia o roteiro passou a dar o fato certo.
  - Uma 2ª campanha com o código final, com esses filtros e sem rede, passou pelo ato 1 e por parte do ato 2.
    Ela foi interrompida pelo limite de 2 h do ambiente porque dividia a CPU com o emulador. Até ali não houve erro.
    Por isso a "campanha completa com IA" vale para o código anterior aos filtros; os filtros só limpam o texto ou trocam
    por roteiro, não mudam regras.

### 3.3 Emulador Android (API 30, x86_64, sem aceleração de hardware)
`tools/emulator-tests.sh` instala e roda os testes instrumentados. As saídas (texto, log e captura de tela) ficam em `build/emulator-tests`.

| Teste | O que faz, pela interface | Resultado |
|---|---|---|
| A1 | Cria a ficha no modo guiado ("Lia Maré": batedor, pescador, retrato) e escolhe um personagem pronto para o 2º jogador.<br>Troca o jogador ativo (tela "Passe o aparelho").<br>Rola no app (CD secreta) e digita um dado físico (17 e 4 com vantagem, registrado como dado físico).<br>Ganha uma briga na taverna (XP 20 → 40) e joga até os dois subirem para o **nível 2** (PV 10 → 17). | **passou** |
| A2 | Com o app **encerrado à força** depois de A1: "Continuar" volta à mesma cena, com o mesmo diário, XP, nível e PV, e nenhuma recompensa repetida.<br>Exporta o backup pelo seletor de arquivos do Android (o app relê e confere o arquivo).<br>Restaura pelo seletor: cria "Teste de Aceite (restaurada)" com o mesmo progresso e abre. | **passou** |
| B | 3 campanhas guiadas **completas**, sem modelo instalado:<br>– solo até o final `fim_luz`;<br>– 3 jogadores até o final `fim_vendida`;<br>– falhando todas as rolagens até o final `fim_bruma`.<br>Em todas: etiqueta "MESTRE GUIADO", nenhuma entrada marcada como IA, o save em disco tem o mesmo final e o epílogo aparece. | **passou** (3 de 3) |
| C1 | Mestre IA **dentro do app**, com Wi-Fi e dados desligados e modo avião.<br>O próprio app tenta conectar em huggingface.co e falha (`UnknownHostException`).<br>Instala o modelo de 1.117.320.736 bytes pelo mesmo caminho do download (tamanho + SHA-256).<br>Carrega com llama.cpp e gera texto real no aparelho: *"O farol, abandonado por anos na praia da vila de pescadores, agora emitia sombros e distorcidos brilhos em meio à escuridão…"*.<br>Velocidade: **0,04 tokens/s**, 1.842 s para 2 frases. O app mostrou o aviso de aparelho lento. | **passou** |
| C2 | Campanha no modo IA com a primeira cena narrada pelo modelo. | **pulado (não aprovado)**: a 0,04 tokens/s uma narração de cena levaria horas. O runner do Android imprime "OK", mas o teste foi pulado por regra (`assumeTrue`). |

Os testes A1, A2 e B foram repetidos com a versão final do app (A1 e A2 passaram de novo depois das últimas mudanças).
O **APK de distribuição assinado** (o mesmo arquivo entregue) também foi instalado no emulador, aberto e usado para começar
uma campanha com personagem pronto. A tela inicial e a tela de jogo apareceram, com a etiqueta "MESTRE GUIADO" e sem erros no log.

Observações do emulador: sem KVM, o Android roda por emulação de CPU, muito mais devagar que um celular.
O aviso "System UI isn't responding" aparece por isso (não é do app). O teste toca em "Wait" e segue.
Ao longo do caminho os testes acharam e corrigiram problemas de interface, como o botão "Encerrar turno" fora da tela
num painel alto (ele foi para o topo do painel) e a velocidade da IA que aparecia como "0,0 tokens/s".

## 4. Não testado / limitações conhecidas

- **Nenhum celular real foi usado.** Tudo no Android foi feito no emulador x86_64. A versão arm64 da biblioteca nativa
  foi compilada, mas não executada. Velocidade e memória num celular real ainda não foram medidas.
- **O Mestre IA não foi validado jogando no emulador.** No emulador ficou provado que o modelo instala, carrega e
  gera texto dentro do app, sem rede (C1). Uma campanha jogada pela IA dentro do app não rodou: o emulador deste ambiente
  não tem aceleração de hardware e chega a 0,04 tokens/s, centenas de vezes mais lento que um celular.
  - A campanha completa com IA foi verificada **no computador** (seção 3.2), com o mesmo motor e o mesmo código nativo,
    compilado para x86_64 Linux em vez de Android.
  - Falta jogar uma campanha no modo IA num **celular real** (arm64). Para isso: instale o APK, baixe o modelo em
    "Mestre IA local" e use "Testar o Mestre IA agora". Abaixo de ~2 tokens/s a experiência fica lenta demais.
- **Qualidade do texto da IA**: o modelo de 1,5 B parâmetros cabe em celulares comuns, mas escreve de forma simples
  e às vezes inventa detalhes. As regras, recompensas e segredos não dependem dele: o motor decide tudo.
  Quando a IA falha ou devolve algo inútil, a cena usa o roteiro e o diário mostra a etiqueta "Roteiro".
- **Voz (TTS)**: o código usa o TTS do Android em pt-BR, mas a imagem do emulador não tem nenhum motor de voz instalado, então
  só o caminho "sem voz, segue em texto" foi exercitado.
- **Download do modelo pela internet dentro do app**: não foi feito no emulador (rede do ambiente de testes limitada).
  O passo depois do download (conferir tamanho e SHA-256, instalar, carregar) foi testado no item C.
- Testado apenas em Android 11 (API 30). O app declara suporte do Android 8 ao 15.
