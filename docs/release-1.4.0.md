**Crônicas da Maré 1.4.0**: voz neural offline para o narrador, em todas as aventuras.

### Voz neural
- O narrador pode falar com uma **voz neural** que roda **no próprio aparelho**, sem internet, nas três aventuras
  (A Luz de Brisaleira, A Coroa de Brasa e O Que Sonha Sob o Sal), no modo guiado e no Mestre IA.
  - **Faber** narra; **Cadu** faz as falas dos personagens. As duas são vozes masculinas do português do Brasil
    (modelos Piper/VITS, treinados em dados CC0).
  - Cada voz é baixada **uma vez** (63 MB cada) em *Voz do narrador → Ajustar → Voz neural do app*. O arquivo é conferido
    por SHA-256 antes de ser usado. Quem baixou no computador pode importar o `.onnx`.
  - O app prepara a próxima frase enquanto a atual toca. Velocidade e tom continuam ajustáveis, e no terror a voz fica
    mais lenta e grave.
  - A tela sempre diz **qual voz está falando**. Sem as vozes baixadas, ou se a voz neural falhar no aparelho, o jogo usa
    a voz do Android, como antes, e avisa.
- **Pronúncia própria.** O Piper normalmente usa o eSpeak NG para transformar texto em fonemas, e o eSpeak NG é GPL.
  Por isso o jogo tem um fonetizador próprio do português do Brasil: regras, ligação entre palavras e um léxico de
  566 exceções. Ele foi medido contra o eSpeak no computador:
  - 98,3% das palavras ficam iguais no texto das aventuras e nas falas da IA;
  - 92,2% em palavras que ele nunca viu;
  - numa transcrição automática (Whisper) de 120 frases, a voz gerada com a pronúncia do jogo foi entendida tão bem
    quanto com o eSpeak: 12,2% contra 12,5% de palavras erradas com o Faber e 10,9% contra 11,3% com o Cadu.
    A maior parte desses erros são nomes próprios das aventuras.
- Números, horas, siglas, numerais romanos e abreviações são escritos por extenso antes de falar.

### Outras mudanças
- APK de 36,2 MB: um pouco maior por causa do ONNX Runtime (bibliotecas comprimidas). As vozes não vão dentro do APK.
- Mesmo identificador de pacote e mesma assinatura das versões anteriores: instala por cima, sem perder saves.

### Limites conhecidos
- A velocidade da voz neural num celular de verdade não foi medida (só computador e emulador). Se o aparelho gerar a
  voz mais devagar do que ela fala, a tela avisa e a voz do Android continua disponível.
- As duas vozes são masculinas.

**SHA-256 do APK** (`CronicasDaMare-1.4.0.apk`): `cbeab04a2977ab18a32e67ee877f973dada5e83e4c955ed305438dd7c2fcfd83`
