# Investigações da Coroa de Brasa — 2.2.0

Fase 2 do plano de investigações: a Coroa ganha o relógio da lua nova e
cinco investigações com consequência, no mesmo desenho da Brisaleira I
(2.1.0). Diagnóstico que motivou: mistério telegrafado antes do castelo
(bardo entregava a verdade inteira no Ato I) e aliados como interruptor
binário (castelo_aliado sem identidade nem preço).

## Relógio: lua nova (6 noites)

- Reaproveita o relógio genérico da 2.1.0 (`Pressure`, `Effect.Pressure`,
  `Cond.PressureAtLeast/PressureBelow`, `pressureLabel`): na tela aparece
  como **"Lua nova: faltam X noites"**.
- Cada investigação demora **1 noite** ao entrar nela; a espinha demora 2
  (partir de Pedravau e partir do conselho de guerra). Fazer as cinco +
  espinha = 7 > 6; quatro + espinha = 6 exato; duas ou três é o ponto
  confortável. Passar do total não cria dívida nem fecha a campanha:
  sempre há caminho até um final.
- Marcos: **3** corvos de olhos verdes vigiam o vale (negam a chegada
  secreta ao pegar a coroa); **5** luzes verdes no Portão Velho (negam a
  vantagem de apagar as velas do ossário); **6** o ritual já começou
  (roubar a coroa vira CD 17 em vez de 15; carta falsa não pode mais ser
  enviada). Textos que diziam "lua nova amanhã" foram suavizados para não
  contradizer o relógio.

## As cinco investigações

1. **Cemitério velho e luzes verdes** (Ato I, `c1_cemiterio`). Entra pelo
   gancho da Berta/lenhadores. Examinar o círculo revela o aldeão coagido;
   **expor** o aldeão enfraquece o ataque a Pedravau e ele conta quem
   recebia o relatório; **seguir** leva ao mensageiro, mas os corvos podem
   avisar Morvan; **destruir** o círculo sem entender fortalece e antecipa
   o ataque (dois carniçais) e rende relação com a vila.
2. **Mensageiro de "M."** (Ato II, `c2_mensageiro`). **Capturar** é prova
   viva: prende Rodrigo sem cartas e sem combate, revela a passagem
   secreta e dá vantagem para pegar a coroa. **Carta falsa** atrasa o
   ritual se Rodrigo estiver preso; se estiver livre, o blefe cai no
   conselho e Morvan fica alerta. **Matar** fecha a fonte e custa relação
   com o castelo (Isolda questiona, epílogo próprio).
3. **Guarda mandada para o sul** (Ato II, `c2_guarda_sul`). Provar a ordem
   falsa traz a guarda de volta: **castelo aliado mesmo sem prender
   Rodrigo**, mas o sul fica desprotegido e saqueadores atacam no epílogo.
   No Ato III a guarda tem identidade: Brunilda e os soldados **seguram o
   ossário** e o grupo desce direto (orcs assaltam o portão, goblins abrem
   túneis, Aldemar duela — cada aliado faz uma coisa diferente).
4. **Promessa aos orcs** (Ato II, `c2_promessa`). A promessa da encosta
   leste vira pista formal. **Ratificar** firma os orcs e ganha o castelo,
   mas custa a vila (fazendeiros). **Esconder** — inclusive por omissão,
   partindo do conselho sem resolver — vira conflito no epílogo.
   **Recusar** perde os orcs, mas Ugra respeita a honestidade e indica o
   Portão Velho (vantagem na charada do troll).
5. **Elinor testemunha** (Ato I–II, `c1_elinor`). Ouvir Elinor (resgatada
   ou pelo relato do que ela gritou presa) antecipa o **nome de Morvan**
   sem Aldemar. Contar a Hugo pode gerar um **defensor** na barricada de
   Pedravau ou um juramento de vingança no epílogo; guardar o nome evita o
   risco e não cria defensor.

## Ajuste estrutural

- **Bardo canta duas versões da lenda, uma falsa** (`lenda_duas_versoes`):
  sucesso não entrega mais `verdade_coroa`; só a cripta e Aldemar
  confirmam a verdade.
- **Acusar Rodrigo sem prova** (pista do veneno, sem cartas e sem
  mensageiro) é teste diante de Isolda: sucesso faz Rodrigo fugir pela
  passagem secreta; falha ofende Isolda, custa relação e **fecha a
  cripta** — a entrada passa a ser a passagem secreta (investigação 2.2),
  sem beco sem saída.

## Segredos e modelo real

Cada pista nova tem termo secreto novo em `secretTerms` (círculo de cera
verde, aldeão coagido, mensageiro de M., ordem falsa da guarda, promessa
da encosta leste, o que Elinor ouviu, duas versões da lenda), com teste de
fuga hostil no `EscapeTest` (narração que cita o termo cai para o roteiro;
o prompt não carrega os termos antes das pistas) e pesca dos segredos +
textos gerados nas cenas novas dentro dos casos existentes do
`AiHostTest` (matriz fixa do workflow do mestre, sem enfraquecer guardas).
Nenhum NPC novo foi criado (aldeão, mensageiro e Elinor são texto de cena,
como o bardo) e nenhuma arte nova: as cinco cenas reaproveitam imagens,
música e vozes existentes. A pendência de arte do Bento das Cordas segue
intocada.

## Simulação como descoberta (1.000 partidas, local)

Antes dos ajustes: conclusão 100%, investigações média 1,9/partida,
pressão final média 3,9/6, marcos corvos 87% / velas 34% / ritual 9% —
calibragem já próxima da Brisaleira I (média 2,3; 3,9/6; 88/34/9).
Dois problemas encontrados e corrigidos por número:

- **Expor o aldeão era caminho morto** (escolha tomada em 10/1.000,
  `aldeao_exposto` em 9): sucesso passou a conceder também a pista do
  mensageiro. Depois: escolha em 59/1.000, `aldeao_exposto` em 45.
- **Acusar sem prova dominava** (460/1.000 tomadas, cripta fechada em
  23%): mantida como escolha de combate nas políticas e exigindo a pista
  do veneno. Depois: 131/1.000 tomadas, cripta fechada em 4%, e expor com
  prova subiu de 250 para 291/1.000.

Números finais da simulação local (1.000 partidas da Coroa): conclusão
**100%** em todos os tamanhos de grupo (solo incluso), 0 becos sem saída,
cinco finais alcançados (sono 10, dragão 196, pacto de fogo 158, chamas
420, sombrio 216). Investigações: média **1,9**/partida (0=12%, 1=25%,
2=29%, 3=23%, 4=7%, 5=1%); abertura cemitério 25%, Elinor 42%,
mensageiro 55%, guarda do sul 45%, promessa 22%. Relógio: pressão final
média **3,9/6**; marcos corvos 87%, velas 32%, ritual 8%. Conclusão por
faixa: pouco (0–1, 376 partidas) 100%, médio (2–3, 538) 100%, tudo (4–5,
86) 100% — investigar pouco não pune, investigar tudo cobra o relógio.
Guardas novas no `SimulationTest` travam esses pisos/tetos.

## Limites honestos

Simulação e testes não substituem o playtest no aparelho: ritmo das cenas
novas, leitura do relógio na tela, áudio e sensação de dificuldade só o
Ricardo julga. Flags intermediárias (resolvido/visto/ouvida etc.) são
estado com consequência mecânica ou textual imediata, sem epílogo próprio
de propósito; toda bifurcação com preço tem epílogo.

## O que julgar no playtest

- Percebe-se que escolheu o que investigar — e que algo ficou de fora?
- "Lua nova: faltam X noites" pressiona sem frustrar?
- A consequência aparece depois sem o jogo explicar (ataque fraco/forte,
  Hugo na praça, Rodrigo preso pelo mensageiro, blefe descoberto, guarda
  segurando o ossário, promessa no epílogo, cripta fechada)?
- O bardo com duas versões reduz o telegrafado sem esconder a verdade?
- Acusar sem prova parece risco justo, não armadilha invisível?
- A identidade dos aliados importa no Ato III ou ainda parece contagem?
- Alguma investigação soou como coleta disfarçada? Dá vontade de rejogar
  investigando outra coisa?
