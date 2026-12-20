# Investigações da Brisaleira II — 2.3.0

Fase 3 do plano de investigações: a Brisaleira II ganha o relógio das duas
noites e cinco investigações com consequência, no mesmo desenho da
Brisaleira I (2.1.0) e da Coroa de Brasa (2.2.0). Diagnóstico que motivou:
os dois mergulhadores mortos eram só boato, a corrente do sino só tinha duas
saídas (cantar ou arrancar), os ossos prometidos a Ainá não eram ação do
jogador, Tomé não tinha função na reta final e aceitar o dinheiro de Otília
não custava nada diante da vila.

## Relógio: maré grande (6 vigílias)

- Reaproveita o relógio genérico da 2.1.0 (`Pressure`, `Effect.Pressure`,
  `pressureLabel`): na tela aparece como **"Maré grande: faltam X vigílias"**.
- Cada investigação demora **1 vigília** ao entrar nela; a espinha demora 2
  (a oferta de Otília no fim do Ato I e a noite da maré grande). Fazer as
  cinco + espinha = 7 > 6; quatro + espinha = 6 exato. Passar do total não
  cria dívida nem fecha a campanha: sempre há caminho até um final.
- Marcos: **3** o casco da Estrela é reforçado; **5** a guarda do rochedo
  dobra; **6** a queima já está preparada quando a maré grande chega.

## As cinco investigações

1. **Os dois que não voltaram** (Ato I, `b1_mergulhadores`). Examinar a conta
   prova a negligência de Otília (ordem de mergulho sem corda de segurança):
   abre desmascarar no rochedo mesmo sem cópias, vila ou Quina, e os guardas
   baixam as lanças. Ouvir os mortos assusta a vila (relação cai, vender a
   Carta parece saída). Guardar o nome de um morto abre o disfarce, mas o
   parceiro dele reconhece o nome na Garça Branca.
2. **A engenharia do sino** (Ato II, `b2_sino_engenharia`). Seguir a corrente
   ou convencer o engenheiro ensina a soltar os contrapesos na ordem certa:
   **terceira via no clímax** — o mar volta em duas marés, sem canto e sem
   onda, mas cobre o casco da Estrela e a Carta se ela ainda estiver lá.
   Sabotar cedo faz o sino gritar e dobra a guarda.
3. **Os ossos prometidos** (Ato II, `b2_ossos`). Recolher os ossos da
   tripulação e **devolver ao Recife** fortalece o coro (vantagem no canto
   final; Ainá responde de dentro do bronze mesmo presa). Guardar como moeda
   rende adiantamento e troca pela liberdade de Ainá — e rompe com o Recife
   para sempre.
4. **A carta régia e a estrada** (Ato II, `b2_carta_regia`). Mandar **Tomé**
   com as cópias tira ele da vila na noite da onda; com prova forte (livro +
   Carta, ou prova dos mergulhadores + um dos dois) ele volta com um oficial
   dos magistrados, que abre desmascarar e trava a carta régia. Mandar só o
   cavaleiro é seguro e lento; não enviar deixa tudo no rochedo.
5. **A dívida e o sal** (Ato II, `b2_divida_sal`). Mapear quem deve e quem
   lucra com o Consórcio e convencer as salgadeiras com um plano de sal do
   Recife evacua a vila sem teste. Quem aceitou o dinheiro de Otília e
   investiga a dívida é exposto como **comprado**: a verdade no conselho só
   volta a funcionar depois de assumir diante da vila.

## Segredos e modelo real

Cada pista nova tem termo secreto novo em `secretTerms` (sem corda de
segurança, não atrasar por equipamento, mãos de lama segurando as cordas,
nome do mergulhador morto, soltar os contrapesos, corrente aos poucos, ossos
prometidos a Ainá, redes de ossos, mapa da dívida do sal, quem lucra com o
Consórcio), com teste de fuga hostil no `EscapeTest` e pesca dos segredos +
textos gerados nas cenas novas dentro dos casos existentes do `AiHostTest`
(matriz fixa do workflow do mestre, sem enfraquecer guardas). Nenhum NPC novo
foi criado e nenhuma arte nova: as cinco cenas reaproveitam imagens, música e
vozes existentes. A pendência de arte do Bento das Cordas segue intocada.

## Simulação como descoberta (1.000 partidas, local)

Antes dos ajustes: conclusão 100%, investigações média 2,0/partida,
pressão final média 4,0/6, marcos casco 83% / guarda 42% / queima 19% —
calibragem já próxima das fases anteriores. Dois problemas encontrados e
corrigidos por número:

- **Tomé era caminho morto** (`tome_estrada` em 0% das partidas,
  `oficial_chega` em 0%): a escolha antiga de cópias no arquivo enviava o
  cavaleiro antes de a investigação abrir, e mandar Tomé ainda custava ouro.
  A escolha de cópias virou a porta da decisão (quem leva: Tomé, cavaleiro ou
  ninguém), Tomé vai no cavalo emprestado sem custo e prova forte passou a
  aceitar prova dos mergulhadores + um documento. Depois: `tome_estrada` em
  32%, `oficial_chega` em 11%.
- **Ossos como moeda dominava** (devolver caiu de 10% para 1% quando a moeda
  ganhou adiantamento): devolver passou a render mais XP e o adiantamento
  caiu pela metade. Depois: devolver 9%, moeda 1% — a troca existe e está
  coberta por teste determinístico, mas as políticas simuladas preferem o
  Recife; quem joga ganancioso de verdade ainda encontra o caminho.

Números finais da simulação local (1.000 partidas da Brisaleira II): conclusão
**100%** em todos os tamanhos de grupo (solo incluso), 0 becos sem saída,
cinco finais alcançados (carta 16, maré mansa 10, silêncio 227, onda 612,
queimada 135). Investigações: média **2,0**/partida (0=16%, 1=22%, 2=24%,
3=17%, 4=13%, 5=5%); abertura mergulhadores 37%, engenharia 51%, ossos 30%,
carta régia 43%, dívida e sal 43%. Bifurcações: prova dos mergulhadores 21%,
medo do casco 10%, nome do morto 16%, corrente lenta 26%, sino gritou 16%,
ossos devolvidos 9%, ossos moeda 1%, Tomé na estrada 32%, oficial 11%,
salgadeiras 10%, grupo comprado 21%, nome limpo 20%, Carta perdida no mar 2%.
Relógio: pressão final média **4,0/6**; marcos casco 83%, guarda 42%, queima
18%. Guardas novas no `SimulationTest` travam esses pisos/tetos.

## Limites honestos

Simulação e testes não substituem o playtest no aparelho: ritmo das cenas
novas, leitura do relógio na tela, áudio e sensação de dificuldade só o
Ricardo julga. Flags intermediárias são estado com consequência mecânica ou
textual imediata, sem epílogo próprio de propósito; toda bifurcação com preço
tem epílogo.

## O que julgar no playtest

- Percebe-se que escolheu o que investigar — e que algo ficou de fora?
- "Maré grande: faltam X vigílias" pressiona sem frustrar?
- Soltar a corrente aos poucos parece terceira via de verdade, com preço?
- Devolver os ossos (ou trocar por Ainá) pesou na decisão?
- Tomé na estrada fez falta na noite da onda? O oficial convence?
- Aceitar o dinheiro de Otília e ser exposto como comprado cobrou o preço
  certo?
- Alguma investigação soou como coleta disfarçada? Dá vontade de rejogar
  investigando outra coisa?
