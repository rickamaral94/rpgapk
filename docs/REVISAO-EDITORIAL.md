# Crônicas da Maré · Revisão editorial 1.5.0

O problema mais frequente era a distância entre uma pista e a ação que ela permite. Ao ouvir uma fala longa, o jogador precisava lembrar vários nomes enquanto tentava descobrir aonde ir. Havia também descrições que continuavam apresentando um personagem depois do resgate.

## O que mudou

- As aberturas das 74 cenas e os 15 desfechos das três campanhas passaram por revisão direta. A prioridade foi situar o grupo, mostrar o que mudou e manter um detalhe que ajude a imaginar o lugar.
- Em Brisaleira, Benedita agora separa as pistas por destino. A fala informa onde mora Tomé, onde está o sobrevivente e quando dá para chegar ao farol. O texto chama a base da pedra de “suporte de bronze”. O comando antigo com “berço” continua válido.
- Em Corvalto, Bento explica o ritual de inverno em etapas. A antiga charada “O que sobe e nunca desce?” aceitava várias respostas. A nova dá pistas sobre o fogo e o vento.
- No Breu, as 21 respostas dos personagens foram revistas. As descrições da enfermaria e da fila acompanham o resgate de Lúcio. Na cena do barco, é a luz da lanterna que alcança a torre submersa. O jogador não perde a lanterna.
- O mestre de IA recebe a descrição correspondente ao estado da partida ao narrar a cena e interpretar ações. Uma resposta cortada depois de “Dr.” não deve ser lida como se estivesse completa.

## Como validar

A suíte do motor verifica os caminhos das campanhas e a preparação do texto para a voz. O teste de segmentação compara as letras e os números antes e depois de reduzir o limite de cada trecho para 80 caracteres. A coleta automática percorre textos de três palavras ou mais, inclusive descrições, pistas e resultados. Esse teste detecta cortes, mas não avalia interpretação ou naturalidade.

Para conferir no Android, ouça a oferta de Benedita, o relato de Bento e o horário das cartas no Breu. Compare o áudio com o diário. Verifique em seguida se o resultado aparece e é narrado somente depois da rolagem. Repita com o mestre guiado e com o modelo local. As falas geradas variam por partida.

A versão de teste usa outro identificador de aplicativo. Para atualizar a instalação principal sem perder o acesso aos dados dela, a versão de distribuição precisa da assinatura da 1.4.1. Confira o certificado registrado em [release-1.4.1.md](release-1.4.1.md).

# Revisão editorial 1.5.2

A 1.5.0 deixou cada texto claro por si. A 1.5.2 revisou como os textos se encadeiam numa partida: o que aparece ao voltar a um lugar, depois de uma luta, depois de um resgate e no epílogo.

## Como foi feita

O teste `TranscriptDump` joga partidas inteiras das três campanhas, com sementes fixas e escolhas automáticas, e grava tudo o que o jogador leria. Essa transcrição foi lida como um leitor leria. Cada trecho que contradizia o estado da partida, repetia uma conversa já feita ou reapresentava um lugar conhecido virou uma correção. Para gerar de novo:

```
RPG_TRANSCRIPT=<pasta> ./gradlew :engine:test --tests 'cronicas.engine.TranscriptDump'
```

## Recursos novos do roteiro

- `revisit`: frase curta para quando o grupo volta a um lugar. A descrição completa continua disponível pelo pedido "descrever a cena".
- `instead`: substitui a descrição quando o lugar mudou (por exemplo, as salinas em ruínas).
- `conforme` em `out(...)`: acrescenta frases ao resultado só quando a condição vale.
- Condições `aqui(cena)`, `perguntou(npc, assunto)`, `nao(...)` e `final(...)`.
  - `final(...)` faz um fragmento de epílogo aparecer só em certos finais.
- O motivo de uma vantagem com várias causas mostra só as que valem agora.
- Ao reabrir a mesma cena depois de uma luta, o motor narra só o que mudou. Se nada mudou, não narra nada.

## Testes

`StateTextTest` cobre:
- a volta a um lugar;
- o motivo da vantagem;
- escolhas que se excluem;
- as falas depois do resgate de Ilda;
- a manhã depois da bruma;
- os epílogos por final;
- a cena depois de uma luta;
- o acordo com o barqueiro.

# Revisão editorial 1.6.3: palavras de época

O pedido: os jogadores vivem em 2026, e toda palavra datada da época da aventura precisa ser explicada durante o jogo.

## Como foi feita
- Transcrições completas das três campanhas (`TranscriptDump`, semente 23) lidas do início ao fim, de novo, depois da 1.6.0.
- Lista das palavras raras de cada campanha, comparada com uma lista de frequência do português do Brasil, para achar o que um leitor de hoje talvez não conheça.
- Cada palavra encontrada teve um de três destinos:
  - **explicada na própria frase**, quando é central para entender a cena (asilo, Arrais, mil-réis, beata, coreto, Largo da Matriz, regedor, estalagem, alcaide, Consórcio, pincenê);
  - **trocada por uma palavra de hoje**, quando a antiga só atrapalhava (ressaca, render, facho, rege, trinta lanças, lista negra, se perfilam);
  - **mantida e posta no glossário**, quando dá o clima da época e se entende pelo contexto.

## Glossário
- `Glossarios.kt` guarda os termos de cada aventura: Brisaleira 32, Coroa 33, Breu 35.
- No jogo, a palavra fica sublinhada. O toque abre o significado. A aba **Glossário** do diário reúne as que já apareceram.
- O mestre com IA recebe a regra de explicar na mesma frase qualquer palavra de época que usar.
- Ao escrever texto novo com palavra assim, inclua-a no glossário. O `GlossaryTest` confere que cada termo listado aparece de fato no texto.

## Outros ajustes
- Falas entre aspas simples passaram para aspas duplas (178 trechos). Aspas simples ficam só para citação dentro de fala.
- A faroleira canta para a pedra há quarenta anos, no prefácio e nas falas. Antes, o prefácio dizia cinquenta.
- O prefácio de Brisaleira ganhou uma frase mais direta sobre o farol.
- Irmã Celeste "dorme nesta sala, perto da cisterna", em vez de "'fica' aqui".

## Testes
`GlossaryTest` confere:
- que todo termo aparece no texto da campanha;
- que as listas não têm repetição nem explicação longa demais;
- que a busca respeita o começo e o fim das palavras ("asilo" sim, "asilado" não);
- que o prefácio do terror explica "asilo";
- que a regra de 2026 está no prompt do mestre.

No emulador, o teste do terror toca numa palavra sublinhada, confere a explicação e abre a aba Glossário.
