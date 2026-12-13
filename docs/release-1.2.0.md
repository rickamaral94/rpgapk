**Crônicas da Maré 1.2.0**: dado animado, música e efeitos sonoros.

### Novidades
- **Dado animado**: a cada rolagem do grupo, um d20 gira na tela e para no valor que o jogo sorteou.
  - Depois mostra a conta (bônus, total, CD ou Defesa) e o resultado.
  - O 20 natural brilha em dourado e o 1 natural fica vermelho, com som e vibração.
  - Com vantagem ou desvantagem aparecem os dois dados, e o que não vale fica apagado.
  - Com dado físico a tela só mostra o valor digitado, sem giro.
  - Toque para pular. Dá para desligar o dado animado nos ajustes.
  - O valor é sempre o do motor: o número que passa durante o giro é só enfeite.
- **Música ambiente** que muda com o lugar:
  - 10 trilhas em loop: taverna, vila e estrada, floresta, cavernas e criptas, castelo, mar e bruma, tensão, combate, batalha decisiva e tema principal;
  - o dragão, o necromante, o troll e os chefes da outra aventura têm trilha própria;
  - a troca entre trilhas é suave, e a música abaixa enquanto o narrador fala e para quando o app sai da tela.
- **Efeitos sonoros**:
  - dado rolando, acerto crítico e falha crítica;
  - golpe de espada, flecha, magia, cura e dano recebido;
  - moedas, nova pista, subida de nível, início de combate, vitória e derrota.
- **Vibração curta** em críticos, golpes recebidos e subida de nível.
- **Novo painel "Música, efeitos e dado"**, na tela inicial e em Ajustes: liga e desliga cada coisa, com volumes separados para música e efeitos.
- Toda a música e todos os efeitos são originais, gerados por um programa deste projeto (`tools/audio/generate-audio.py`).
  Ocupam 1,7 MB.

### Arquivo
- **APK:** `CronicasDaMare-1.2.0.apk`. Android 8.0 ou superior; arm64 e x86_64.
- **Pacote:** `io.github.rickamaral94.cronicasdamare`, versão 1.2.0 (3). Instale por cima da 1.0.0 ou da 1.1.0: os saves continuam.
- **Assinatura:** a mesma das versões anteriores (v2), certificado SHA-256 `DE:28:BB:A0:86:32:51:61:29:15:DA:AD:5B:4F:EF:0C:E4:04:AB:89:25:D2:8A:DD:A6:CA:F8:65:D4:35:62:88`.
- **SHA-256 do APK:** `0ff1344e170c52bf98a3468966ba5cdfbe64105b30c8e38839ff632afa85dfa7`

O que foi testado e o que falta está em [docs/RELATORIO.md](../blob/claude/sharp-albattani-42s4cn/docs/RELATORIO.md).
