**Crônicas da Maré 1.6.3**: todas as pinturas da coleção no jogo, sem perder o que já existia.

### O que entra
Esta versão junta, numa só:
- as artes das versões 1.6.1 e 1.6.2 (commit `deb9635`): 199 pinturas e os avatares por classe;
- o prefácio da 1.6.0;
- a revisão editorial da 1.5.2;
- a voz neural, o dado animado, a trilha, a IA local, os saves e os backups.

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

### Arquivo
- **APK:** `CronicasDaMare-1.6.3.apk`. Android 8.0 ou superior.
- **Versão:** 1.6.3 (14). Instale por cima de qualquer versão anterior: os saves e as vozes baixadas continuam.
- **Identificador:** `io.github.rickamaral94.cronicasdamare`, o de sempre.
- **Assinatura:** a mesma de todas as versões, certificado SHA-256 `DE:28:BB:A0:86:32:51:61:29:15:DA:AD:5B:4F:EF:0C:E4:04:AB:89:25:D2:8A:DD:A6:CA:F8:65:D4:35:62:88`.
- **SHA-256 do APK:** `@SHA@`
- **Tamanho:** @TAM@
