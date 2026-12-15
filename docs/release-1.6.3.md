**Crônicas da Maré 1.6.3**: todas as pinturas da coleção no jogo, sem perder o que já existia.

### O que entra
Esta versão junta, numa só:
- as artes das versões 1.6.1 e 1.6.2 (commit `deb9635`): 199 pinturas e os avatares por classe;
- o prefácio da 1.6.0;
- a revisão editorial da 1.5.2;
- a voz neural, o dado animado, a trilha, a IA local, os saves e os backups.

E traz uma segunda revisão editorial das três aventuras, com as palavras de época explicadas durante o jogo (veja abaixo).

A integração foi um merge comum, sem reset e sem force push. Depois do merge, o código ficou igual ao do commit de referência. As únicas diferenças eram as notas da 1.6.0.

### Imagens
- **Acervo:** 199 pinturas no APK:
  - 77 cenários;
  - 15 desfechos;
  - 28 personagens;
  - 33 adversários e chefes;
  - 3 mapas;
  - 40 avatares jogáveis;
  - 3 capas, contando a da tela inicial.

  A lista completa, com o lugar onde cada imagem aparece, está em [artes-1.6.3.md](artes-1.6.3.md).
- **Tela inicial:** a capa era o último desenho procedural do jogo. Agora junta as três capas pintadas: o farol de Brisaleira, o castelo de Corvalto e o asilo da Ilha da Vigília. O nome do arquivo continua `capa_inicio`. A composição é feita por `tools/art/compose-capa-inicio.py` e não desenha nada novo.
- **Escolha da aventura:** a capa aparece inteira, em 16:9. Antes, o recorte quadrado cortava o farol, o castelo e o asilo.
- **Conversas:** cada fala de um personagem mostra o retrato dele ao lado.
- **Diário, aba Personagens:** nova seção "Adversários enfrentados", com o retrato de cada inimigo e chefe que o grupo já encontrou.
  - Damião, o enfermeiro-chefe, aparece ali com o retrato de fora do combate (`npc_damiao`), como pede a direção de arte. Antes, essa pintura estava no APK sem uso.
  - Nos saves antigos, a lista é refeita a partir dos combates registrados no histórico.
- **Avatares:** cada uma das 16 classes tem um retrato feminino e um masculino, em destaque ao escolher a classe. Os outros retratos da campanha continuam disponíveis para escolha livre.
  - Ao trocar de classe, o gênero escolhido se mantém.
  - Um retrato escolhido livremente não muda com a classe.
  - Os identificadores dos retratos antigos não mudaram, e as fichas salvas abrem com o mesmo rosto.

### Desempenho
- **Carregamento:** as imagens são decodificadas fora da thread da interface. Enquanto a próxima cena carrega, a anterior continua na tela, sem piscar.
- **Retratos pequenos:** saem reduzidos já na decodificação. Um chip de 24 dp usa 96 × 96 px, em vez de 384 × 384.
- **Memória:** o cache guarda até 32 MB de imagens. As menos usadas saem primeiro, então o jogo nunca mantém as 199 na memória.
- **APK:** leva os JPGs otimizados. Os PNGs originais, 402 MB, ficam só no repositório, em `arte/`.
- **Offline:** tudo funciona sem internet, como antes.

### Proteção das pinturas
Os geradores procedurais antigos (`tools/art/generate-art*.js`) consultam [protegidas.js](../tools/art/protegidas.js) antes de gravar. Eles não escrevem por cima de:
- nenhuma pintura com PNG em `arte/`;
- nenhum retrato jogável;
- a capa inicial.

Hoje isso cobre as 199 imagens do APK.

### Palavras de época explicadas no jogo
Os jogadores vivem em 2026, e as aventuras se passam em 1926 ou num mundo medieval. Toda palavra de época agora é explicada durante o jogo.
- **No texto:** a palavra fica sublinhada na narração, nas falas e no diário. Um toque abre o significado, e o botão "Entendi" fecha.
- **Diário, aba Glossário:** reúne as palavras que já apareceram na partida, com o significado de cada uma.
- **Glossário de cada aventura:**
  - Brisaleira: 32 termos, como faroleira, passadiço, casaca, alcaide e maré grande.
  - Coroa de Brasa: 33 termos, como regedor, tabardo, balista, sinete e erva-moura.
  - O Que Sonha Sob o Sal: 35 termos, como asilo, mil-réis, pincenê, lampião e coreto.
- **Explicação dentro da própria frase:** quando a palavra é central para entender a cena, o texto já a explica. Exemplos:
  - "asilo", que em 1926 era o nome dos hospitais psiquiátricos;
  - "Arrais", quem comanda um barco;
  - "mil-réis, o dinheiro da época";
  - beata, coreto, Largo da Matriz, regedor, estalagem e o Consórcio do Sal Branco ("não tem relação com o consórcio de carros").
- **Mestre com IA:** recebe a regra de que os jogadores vivem em 2026. Deve preferir palavras de hoje e explicar na mesma frase qualquer palavra de época que usar. O modelo continua o mesmo.
- **Revisão do texto:**
  - as falas entre aspas simples passaram para aspas duplas, como no resto do jogo (178 trechos);
  - palavras ambíguas ou raras foram trocadas: "ressaca" (ondas fortes), "render" (dominar), "facho" (luz), "rege" (conduz), "trinta lanças" (trinta soldados) e "lista negra" (lista de proibidos);
  - a idade de serviço da faroleira ficou coerente: quarenta anos no prefácio e nas falas.

### Arquivo
- **APK:** `CronicasDaMare-1.6.3.apk`. Android 8.0 ou superior.
- **Versão:** 1.6.3 (14). Instale por cima de qualquer versão anterior: os saves e as vozes baixadas continuam.
- **Identificador:** `io.github.rickamaral94.cronicasdamare`, o de sempre.
- **Assinatura:** a mesma de todas as versões, certificado SHA-256 `DE:28:BB:A0:86:32:51:61:29:15:DA:AD:5B:4F:EF:0C:E4:04:AB:89:25:D2:8A:DD:A6:CA:F8:65:D4:35:62:88`.
- **SHA-256 do APK:** `28dfe704ee7ecc2c71cca77e44f2354b3abcb915456af637fc820466cbadaaf3`
- **Tamanho:** 66,1 MB (66.129.482 bytes). A 1.6.0 tinha 64,1 MB: as pinturas novas somam 2 MB.
