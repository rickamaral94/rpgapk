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
