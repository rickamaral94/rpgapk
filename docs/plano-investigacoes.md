# Plano de investigações e decisões com consequência — Crônicas da Maré

Pedido de Ricardo (18/12/2026): as histórias estão chapadas e previsíveis, sem árvores de decisão que mudem a história. A melhoria **não** é criar jornadas paralelas, e sim **investigações e histórias curtas que ajudem a desvendar o problema principal** de cada jornada, com decisões que mudam caminho, aliados, recursos, informação e custo — não só o final.

Base: conteúdo atual da 2.0.11 lido no repositório (cenas, escolhas, pistas, NPCs e finais das quatro jornadas). Este documento é só plano, para aprovação. Nenhum código foi alterado.

## Diagnóstico comum às quatro jornadas

O padrão se repete nas quatro, e é ele que gera a sensação de chapado:

1. **Espinha fixa com hubs de coleta.** Atos I e II são hubs livres, mas o avanço é sempre pelo mesmo portão (contagem de visitas ou cena forçada) e o Ato III é um corredor. A ordem de visita muda; o rumo, não.
2. **Investigação sem risco de não saber.** Pistas críticas têm 2–6 fontes redundantes e várias são entregues mesmo na falha do teste. Investigar bem ou mal raramente fecha ou abre uma porta — muda custo, XP e texto.
3. **Mistério telegrafado.** A verdade central é dita por vários NPCs cedo demais; o jogador atento resolve no Ato I e o resto é confirmação. Não há hipóteses concorrentes nem acusação errada possível.
4. **Escolha de método, não de rumo.** Furtivo, conversa e luta levam ao mesmo próximo nó. Alianças não são exclusivas: dá para agradar todo mundo e alcançar o final dourado como checklist.
5. **Relógio sem pressão.** Há prazos na ficção (maré grande, lua nova, duas noites), mas nada avança enquanto o grupo revisita tudo. O antagonista espera.
6. **NPCs de função única.** Cada um entrega pista, loja ou flag e esgota. Ninguém tem agenda, segredo negociável ou reação ao que o grupo fez em outro lugar (além de variantes de texto e do humor da 2.0.9).

**Princípio do plano:** cada investigação nova precisa ter (a) uma pergunta ligada ao problema central, (b) pelo menos duas respostas possíveis com custos diferentes, (c) uma consequência persistente que aparece depois — aliado que falta, rota que fecha, prova que muda uma negociação, recurso que se ganha ou se perde, antagonista que reage — e (d) um jeito de falhar que não trava o jogo, mas cobra preço. Sem isso, vira só mais uma cena de coleta.

**Ferramentas que já existem e devem ser reaproveitadas:** flags e pistas formais, relação com facções, humor de NPC (gratidão/medo/rancor), promessas, lojas, descanso limitado, vantagens por pista/item/origem, epílogo modular por flags, simulação em massa e guardas de segredo do Mestre IA. Quase tudo abaixo é conteúdo e regra de cena, sem sistema novo — exceto o relógio de pressão, que é a única mecânica nova proposta (ver Fase 0).

---

## 1. A Luz de Brisaleira

**Problema central:** farol apagado, Ilda desaparecida, Pedra-Aurora é o Coração do Recife roubado há 120 anos; Benedita vendeu o farol ao Consórcio e Quina prendeu Ilda.

**Diagnóstico em uma frase:** a verdade tem três vias redundantes (Ilda, diário, Recife), o local da pedra é garantido pelo roteiro e o pacto resolve o dilema sem custo, então o caminho ótimo é um checklist visível.

### Investigações propostas

**1.1 Quem preparou a Gaivota Rubra** (Ato I, docas — 3 cenas)
- Gancho: o manifesto “pedra luminosa”, correntes novas e o caixote do Consórcio já existem nos destroços; Nilo ouviu vozes chamando pelo nome.
- Pergunta: o naufrágio foi acidente da Bruma ou alguém atraiu o barco para testar a pedra antes de recuperá-la?
- Bifurcação: seguir o manifesto até o estivador que carregou o caixote. Ele pode ser (a) pago para falar — revela que Quina mandou embarcar uma réplica oca para medir a reação dos Afogados, pista nova `isca_do_consorcio`; (b) ameaçado — foge e avisa Quina, que reforça o farol no Ato I (combate mais duro, mas Rosa desconfia dele e fica mais fácil de recrutar); (c) ignorado — nada muda, mas Nilo perde a confiança e não conta o nome que as vozes chamavam, fechando uma vantagem na Noite da Bruma.
- Consequência persistente: com a pista, dá para confrontar Quina nas salinas com prova de crime, abrindo negociação sem acordo e fechando a venda “limpa” da pedra (vender continua possível, mas como suborno, com rancor de Rosa e da vila). Sem a pista, Quina mantém a pose de comprador legítimo.
- Reaproveita: docas, Nilo, Joca, arte de docas/destroços. Novo: 1 NPC menor (estivador), sem arte própria (retrato genérico ou só texto).

**1.2 A dívida de Brisaleira** (Ato I–II, vila — 3 cenas)
- Gancho: três anos de impostos, contrato de Benedita, controle do sal pelo Consórcio.
- Pergunta: a vila deve mesmo, ou a dívida foi inflada para forçar a venda do farol?
- Bifurcação: examinar os livros com Frei Anselmo ou com pescadores. Descobrir cobrança dupla abre caminho para anular o contrato por fraude (sem precisar da verdade das lanternas) — mas Benedita, exposta, perde autoridade e o conselho do Ato II fica dividido: metade da vila apoia o Consórcio pelo medo de ficar sem comprador de sal. Escolher proteger Benedita e negociar a dívida em silêncio mantém a vila unida, mas o Consórcio mantém um gancho legal sobre o farol mesmo no final do pacto (epílogo e relação).
- Consequência: muda quem preside a vila, a dificuldade de revelar a verdade e o preço político de cada final. Liga direto com Brisaleira II (Joca alcaide, dívida lembrada por Benedita).
- Reaproveita: Benedita, Anselmo, arquivo, praça. Novo: nenhum recurso visual.

**1.3 A noite do desaparecimento** (Ato I, casa/farol — 2–3 cenas)
- Gancho: muitas lanternas no passadiço, grito chamando Ilda, pegadas até o atracadouro, corte de Tomé.
- Pergunta: o que Ilda fez por vontade própria e o que os Lanternas Pardas fizeram?
- Bifurcação: reconstruir a noite com Tomé e com os mercenários. Se o grupo provar que Rosa mandou não machucar Ilda, Rosa vira aliada sem teste de persuasão, mas um dos mercenários, ressentido, passa a vigiar o grupo e pode emboscar na descida da Gruta do Eco se o grupo entrar pelo alçapão. Se o grupo acusar Rosa sem prova, ela fecha a porta e o recrutamento exige duelo ou favor.
- Consequência: muda o confronto do Ato III (emboscada ou cobertura de Rosa) e a confiança de Tomé, que pode ou não entregar a chave e a canção completa.
- Reaproveita: Tomé, Rosa, farol, passadiço.

**1.4 Os nomes dos Afogados** (Ato II, gruta/arquivo — 3 cenas)
- Gancho: Capitão Afogado, vozes que chamam pelo nome, memorial no epílogo da verdade.
- Pergunta: quem eram os mortos da Estrela e o que cada um pede para partir?
- Bifurcação: identificar três mortos pelo diário e pela concha. Cada nome aprendido é uma alavanca: na Noite da Bruma, chamar pelo nome acalma sem teste; no final, libertar com nomes aprendidos dispensa o teste de Intuição, mas exige escolher entre gastar o tempo da maré nisso ou chegar antes de Quina à gruta (relógio). Não aprender mantém os testes atuais.
- Consequência: transforma o Canto da Passagem de teste único em preparação investigativa, e dá ao pacto um custo: com nomes, o Recife exige o memorial público, o que fere famílias fundadoras e pode custar relação com a vila.
- Reaproveita: Saluá, Taren, Anselmo, diário, Bruma.

**Ajuste estrutural:** o pacto passa a custar algo — por exemplo, a vila aceita dividir o farol, mas o Recife exige o memorial e a devolução das salinas em prazo, e Benedita ou Joca precisa assinar diante de todos. Quem guardou o segredo ou vendeu a isca do Consórcio não consegue o pacto limpo; consegue um pacto frágil, com epílogo próprio. E `local_pedra` deixa de ser garantido: sem Ilda, sem canto e sem nomes, o grupo chega à gruta guiado pela Bruma, com custo de dano e Quina chegando primeiro.

---

## 2. A Coroa de Brasa

**Problema central:** barão envenenado por Rodrigo, coroa entregue a Morvan para escravizar Vharzul na lua nova; goblins e orcs são refugiados, não vilões.

**Diagnóstico em uma frase:** é a jornada mais aberta, mas o mistério é telegrafado (Berta, Bento, bardo e Brunilda apontam Rodrigo antes do castelo) e aliados funcionam como interruptor binário de dificuldade no fim.

### Investigações propostas

**2.1 O cemitério velho e as luzes verdes** (Ato I, novo local curto — 3 cenas)
- Gancho: citado por lenhadores e Berta, origem dos mortos que atacam Pedravau, hoje não é visitável.
- Pergunta: quem está levantando os mortos da aldeia — Morvan à distância ou algo local?
- Bifurcação: investigar à noite com o amuleto de osso esquentando como instrumento. Descobrir um círculo de velas e cera verde (mesma cera da cripta) prova ligação com o castelo antes do Ato II, mas quem acende é um aldeão coagido: expor o aldeão protege a vila e fecha a fonte; seguir o aldeão revela o mensageiro de “M.” e abre a investigação 2.2; destruir o círculo sem entender faz os mortos atacarem mais cedo e mais fortes em `c1_noite`, mas a vila vê o grupo lutando e a relação sobe.
- Consequência: muda a força e o momento do ataque noturno, a relação com a vila e o quanto Morvan sabe do grupo.
- Reaproveita: amuleto, Berta, Bento, arte de cemitério/floresta. Novo: 1 cena de local, arte reaproveitada.

**2.2 O mensageiro de “M.”** (Ato II, castelo/estrada — 3 cenas)
- Gancho: cartas de “M.”, bilhete “Uma gota por cálice”, capangas de Rodrigo, passagem secreta.
- Pergunta: como a coroa saiu do castelo e quem mais serve a Morvan?
- Bifurcação: rastrear o mensageiro pela cera verde e pela pena de corvo da cripta. Capturá-lo dá prova que prende Rodrigo sem combate e revela que Morvan espera a coroa no salão — vantagem para roubar a coroa. Deixá-lo ir com uma carta falsa atrasa o ritual e enfraquece Morvan, mas ele descobre o blefe se Rodrigo estiver livre. Matá-lo fecha a fonte e Isolda questiona os métodos do grupo, custando relação com o castelo.
- Consequência: muda o confronto com Rodrigo, o estado de alerta de Morvan de forma mecânica (não só texto) e a legitimidade de Isolda.
- Reaproveita: Rodrigo, Brunilda, Isolda, cripta, aposentos.

**2.3 A guarda mandada para o sul** (Ato II, castelo — 2 cenas)
- Gancho: Brunilda conta que Rodrigo afastou metade da guarda uma semana antes da morte do barão.
- Pergunta: a guarda obedeceu por lealdade, medo ou pagamento?
- Bifurcação: buscar a ordem escrita e falar com os soldados. Provar ordem falsa traz a guarda de volta como aliada mesmo sem prender Rodrigo — mas deixa o sul desprotegido e, no epílogo, saqueadores atacam uma aldeia vizinha. Não buscar mantém `castelo_aliado` dependente de Rodrigo preso, como hoje.
- Consequência: aliado novo por investigação, com custo fora da tela que volta no epílogo; identidade do aliado passa a importar (guarda segura o ossário, orcs assaltam o portão, goblins abrem túneis, Aldemar duela) em vez de só contar para o limiar de dois.
- Reaproveita: Brunilda, Isolda, castelo.

**2.4 A promessa aos orcs** (Ato II, conselho — 2 cenas)
- Gancho: Ugra pede a encosta leste; o grupo promete sem Isolda presente; hoje ninguém ratifica.
- Pergunta: quem paga pela aliança?
- Bifurcação: levar a promessa a Isolda no conselho. Ratificar dá orcs aliados firmes e relação com o castelo, mas fazendeiros da encosta viram oposição e a vila perde relação. Esconder mantém tudo como hoje até o epílogo, onde a promessa cobrada sem ratificação vira conflito. Recusar a promessa perde os orcs, mas Ugra respeita a honestidade e ainda indica o caminho do Portão Velho.
- Consequência: aliança com preço político e três desfechos sociais distintos, não só flag de aliado.
- Reaproveita: Ugra, Isolda, Bento, conselho.

**2.5 Elinor testemunha** (Ato I–II, moinho — 2 cenas)
- Gancho: Elinor ouviu os goblins com medo dos ossudos; hoje não conta nada investigável.
- Pergunta: o que uma criança de 12 anos viu que os adultos não viram?
- Bifurcação: conversar com Elinor resgatada (ou, se ficou presa, com Hugo sobre o que ela gritou). Ela lembra de um homem de manto contando os mortos como quem conta gado e de um nome dito uma vez. Isso antecipa `nome_morvan` sem Aldemar, mas contar isso a Hugo o faz querer vingança e ele pode se ferir tentando seguir o grupo, a menos que o grupo o convença a ficar e guardar a vila — o que o torna defensor em `c1_noite` se a investigação for feita antes.
- Consequência: fonte alternativa de pista central com custo emocional e efeito num combate.
- Reaproveita: Hugo, moinho, Gorgolho.

**Ajuste estrutural:** acusar Rodrigo sem prova deixa de ser só combate: acusação errada ou sem prova diante de Isolda custa relação com o castelo e pode fechar a cripta, obrigando entrada pela passagem secreta descoberta em 2.2. E o bardo deixa de revelar `verdade_coroa` inteira no Ato I: ele canta duas versões da lenda, uma falsa, e só a cripta/Aldemar confirmam qual é a verdadeira.

---

## 3. O Que Sonha Sob o Sal (terror)

**Problema central:** vila que caminha para o mar às 3h33, Ferraz e o Sono Profundo, Porta de bronze e Thal-Nhuun, memória apagada de 1919, Celeste morta.

**Diagnóstico em uma frase:** é a mais bem escrita em atmosfera e a mecânica de delírio é original, mas a espinha é única, as reviravoltas são repetidas até o Ato I resolver tudo e Ferraz não é jogável como pessoa — a Grande Sessão acontece sempre, do mesmo jeito.

### Investigações propostas

**3.1 Os 31 caixões vazios** (Ato I, cemitério/vila — 3 cenas)
- Gancho: covas com areia quente, conchas e objetos pessoais, sem ossos; quem eram os outros 25?
- Pergunta: o que aconteceu com as famílias que ainda esperam?
- Bifurcação: identificar três famílias pelo registro de óbitos e pelos objetos. Contar a verdade a uma família gera aliado que guarda a vila na noite da lua nova e reduz sonâmbulos no clímax, mas a família pode tentar ir à ilha e virar refém na sessão. Guardar o segredo preserva Lucidez do grupo e a relação, mas os objetos pessoais, levados à Porta, são uma das chaves para acordar internos sem Medicina.
- Consequência: objetos de lore ganham uso mecânico; verdade tem custo humano imediato.
- Reaproveita: Elias, cemitério, óbitos, Iracema.

**3.2 A Irmandade por dentro** (Ato II, asilo — 3 cenas)
- Gancho: terço de contas pretas, enfermeiros rezando com a mão no chão, enfermeiro de plantão que vende itens, Damião só como combate.
- Pergunta: quem na Irmandade duvida?
- Bifurcação: aproximar-se do enfermeiro de plantão. Ele vende porque precisa de dinheiro para fugir; pagar a fuga dele abre a Ala Leste sem chave e revela onde ficam os sedativos, mas ele some e Damião reforça a patrulha. Denunciá-lo a Ferraz ganha confiança do diretor e acesso ao gabinete, mas fecha a loja e o grupo carrega a culpa em Lucidez. Ignorar mantém tudo como hoje.
- Consequência: duas rotas sociais opostas para o mesmo portão, com custos diferentes; Damião ganha uma cena de pessoa antes do combate.
- Reaproveita: enfermaria, loja, Damião, Ferraz.

**3.3 Sabotar a Grande Sessão** (Ato II, asilo — 3 cenas, relógio)
- Gancho: sedativos, velas, metrônomo que marca o canto, aquário de areia no gabinete.
- Pergunta: dá para enfraquecer a sessão antes da meia-noite?
- Bifurcação: com o que 3.2 revelar, escolher um alvo: trocar sedativos (internos acordam mais fácil no clímax, mas um deles entra em crise e pode morrer, custo de Lucidez e epílogo), quebrar o metrônomo (Ferraz perde o ritmo e o Arauto chega enfraquecido, mas o alarme antecipa a contenção), ou não sabotar e usar o tempo para salvar Lúcio e Celeste com calma. Cada sabotagem consome tempo do relógio do Ato II.
- Consequência: o clímax deixa de ser idêntico para todo mundo; preparação investigativa muda o chefe final.
- Reaproveita: hidroterapia, gabinete, capela, Lúcio.

**3.4 Quem pôs Celeste na cisterna** (Ato II, hidroterapia/arquivo — 3 cenas)
- Gancho: sessões 40 e 46, Celeste afastada das sessões, corpo na cisterna, cartas postadas às 3h33.
- Pergunta: Ferraz mandou, Damião fez, ou ela entrou sozinha para esconder algo?
- Bifurcação: cruzar arquivo, horários e o terço dela. A resposta muda a negociação final: prova contra Damião faz Ferraz hesitar e pode virá-lo contra o próprio plano; prova de que Celeste se sacrificou para deixar a chave e as cartas dá ao grupo a frase certa para o fantasma dela se despedir, recuperando Lucidez e fechando `q_celeste` de outro jeito; acusar Ferraz sem prova fecha a negociação e ele antecipa a sessão.
- Consequência: o mistério policial alimenta diretamente o desfecho, em vez de ser só epílogo.
- Reaproveita: Celeste, Ferraz, arquivo, hidroterapia.

**3.5 A cantiga do Breu** (Ato I–II, pensão/cais — 2 cenas)
- Gancho: avó de Iracema cantava para acalmar quem sonhava com o mar; o Arauto canta ao contrário; o grupo sabe a letra sem ter aprendido.
- Pergunta: de onde vem a cantiga e por que o grupo a conhece?
- Bifurcação: aprender a cantiga inteira com Iracema e com Tião exige escolher quem ensina o último verso: Iracema ensina o verso de acordar, Tião, que voltou do mar, ensina o verso de chamar — mais forte contra sonâmbulos, mas cada uso custa Lucidez e aproxima o delírio. Não aprender mantém a cantiga atual, suficiente e segura.
- Consequência: ferramenta com duas versões e preço, ligada ao tema da memória.
- Reaproveita: Iracema, Tião, cantiga, Lucidez.

**Ajuste estrutural:** reduzir a repetição das reviravoltas — “vocês estiveram aqui em 1919” e “Celeste está morta” passam a ser ditas uma vez com força e depois só confirmadas por quem investigou; quem não investigou chega ao Ato III sabendo menos, e o flashback cobra isso em Lucidez. E a relação com a Irmandade passa a existir de verdade via 3.2.

---

## 4. Brisaleira II: O Mar que Recua

**Problema central:** mar recuado pelo Canto da Vazante guardado no sino, Ainá acorrentada na Garça Branca, Carta do Sal no casco da Estrela, Otília quer a Grande Onda para apagar provas.

**Diagnóstico em uma frase:** o relógio de “duas noites” não pressiona nada, o mistério se resolve no Ato I e cópias, verdade à vila e Quina virado são três chaves intercambiáveis para o mesmo desmascaramento.

### Investigações propostas

**4.1 Os dois mergulhadores perdidos** (Ato I–II, taverna/docas — 3 cenas)
- Gancho: “já perdemos dois homens”, Consórcio contratando substitutos nas docas, conta dos mergulhadores no balcão de Joca.
- Pergunta: os mortos da Estrela mataram, ou o Consórcio escondeu um acidente?
- Bifurcação: investigar os corpos e a conta. Provar que Otília mandou mergulhar sem segurança dá prova que abala os guardas no rochedo e pode fazer metade deles baixar as armas; provar que os mortos atacaram assusta a vila e fortalece quem quer vender a Carta; usar a vaga de mergulhador como disfarce continua possível, mas quem investigou sabe o nome do morto que está substituindo e pode ser reconhecido.
- Consequência: o desmascaramento deixa de ser chave única e passa a ter graus; disfarce ganha risco narrativo.
- Reaproveita: Joca, taverna, docas, mergulhadores, casco.

**4.2 A engenharia do sino** (Ato I–II, sino/Garça — 3 cenas)
- Gancho: corrente de bronze, tubo de latão, armação de madeira preta, bote sobre trilhos.
- Pergunta: quem instalou e quem sabe soltar?
- Bifurcação: seguir a corrente e falar com o engenheiro do Consórcio. Aprender a soltar a corrente aos poucos cria uma terceira via no clímax: mar volta em duas marés, sem canto e sem onda, mas a Estrela afunda com a Carta se ela ainda estiver no casco — escolher entre salvar a vila devagar e perder a prova, ou cantar e arriscar o teste. Sabotar a corrente antes da hora faz o sino gritar e Otília dobra a guarda.
- Consequência: o clímax ganha uma solução de engenharia investigada, não só canto ou corrente arrancada.
- Reaproveita: sino, Garça, porão, Pedra-Aurora.

**4.3 Os ossos prometidos a Ainá** (Ato II, casco/gruta — 3 cenas)
- Gancho: Otília prometeu os ossos do povo de Ainá e a Carta; os ossos nunca são procurados.
- Pergunta: onde estão os ossos da tripulação da Estrela?
- Bifurcação: procurar os ossos no casco com Taren ou com o diário de bordo. Devolver os ossos ao Recife antes do clímax faz o coro cantar sem teste e Ainá, se ainda presa, ouve e ganha força para cantar de dentro do tubo, enfraquecendo a Vazante; guardar os ossos como moeda de troca com Otília funciona uma vez e destrói a confiança do Recife para sempre.
- Consequência: a promessa que moveu Ainá vira ação do jogador, com peso moral e efeito no canto final.
- Reaproveita: Estrela, cabine, diário, Saluá, Taren, Ainá.

**4.4 A carta régia e a estrada** (Ato II, arquivo/conselho — 2–3 cenas)
- Gancho: Porto Aurífero, rei assina no fim do mês, cavaleiro das cópias, estrada da costa.
- Pergunta: dá para atrasar a assinatura em vez de só provar depois?
- Bifurcação: enviar as cópias como hoje, ou mandar uma pessoa — Tomé quer ir e provar que é adulto. Mandar Tomé tira ele da vila na noite da onda (seguro, mas a vila perde quem conhece o farol) e ele pode voltar com um oficial se o grupo tiver prova forte, mudando `b3_sino`; mandar só o cavaleiro é seguro e lento; não enviar nada mantém tudo no rochedo.
- Consequência: Tomé deixa de sumir como agente; prova ganha tempo e presença física no clímax.
- Reaproveita: arquivo, Joca, Tomé, conselho.

**4.5 A dívida e o sal** (Ato II, conselho/taverna — 2 cenas)
- Gancho: peixe e sal precificados pelo Consórcio, salgadeiras e pescadores decidem evacuação num teste só.
- Pergunta: quem na vila ganha com o Consórcio?
- Bifurcação: mapear quem deve e quem lucra. Convencer as salgadeiras com um plano de sal do Recife evacua a vila sem teste e cria oposição a vender a Carta; ignorar mantém o teste atual; aceitar o dinheiro de Otília no Ato I e depois investigar a dívida expõe o grupo como comprado, e o conselho exige prova maior.
- Consequência: aceitar o dinheiro de Otília passa a ter cobrança social, que hoje não existe.
- Reaproveita: conselho, Benedita/Joca, Rosa, taverna.

**Ajuste estrutural:** relógio de duas noites de verdade no Ato II — cada investigação grande consome meio dia; Otília avança por marcos (reforça o casco, transfere Ainá, prepara a queima da Carta) e nem tudo cabe antes da maré grande. O canto final deixa de ser teste único: preparação (coro, ossos, Pedra-Aurora, corrente afrouxada) transforma falha em sucesso parcial com custo, em vez de onda automática.

---

## Fase 0 — a única mecânica nova: relógio de pressão

Um contador simples por ato (“faltam X marés/noites”), avançado por ações marcadas como demoradas, com marcos do antagonista em limiares. Sem isso, investigação nova vira só mais coleta, porque sempre cabe fazer tudo. Com relógio, escolher o que investigar vira a decisão central — que é exatamente o que falta hoje.

Regras de desenho: o relógio nunca trava o jogo nem esconde final bom atrás de perfeição; ele fecha a opção perfeita e cobra preço. O jogador sempre sabe quanto tempo falta e o que o antagonista fez. A simulação precisa medir quantas investigações cabem por partida e garantir conclusão alta para quem investiga pouco.

## Ordem de implementação recomendada

Uma jornada por versão, da mais barata para a mais cara, validando o desenho antes de escalar:

1. **Fase 0 + Brisaleira I (2.1.0)** — relógio de pressão e as investigações 1.1–1.4. É a jornada de entrada, a mais jogada, e testa relógio, prova com grau e pacto com custo. Esforço: médio-alto (mecânica nova + ~12 cenas).
2. **Coroa de Brasa (2.2.0)** — investigações 2.1–2.5, identidade dos aliados e acusação com consequência. Reaproveita o relógio. Esforço: médio (~12 cenas).
3. **Brisaleira II (2.3.0)** — investigações 4.1–4.5 e relógio de duas noites, já sabendo o que a Brisaleira I nova entrega de continuidade. Esforço: médio (~13 cenas).
4. **Terror (2.4.0)** — investigações 3.1–3.5 e redução da repetição das reviravoltas. Por último porque mexer em atmosfera e Lucidez é o mais delicado e se beneficia do desenho já provado. Esforço: médio-alto (~14 cenas).

Cada fase: conteúdo + testes de regressão das bifurcações + simulação em massa (conclusão, finais alcançáveis, investigações visitadas) + validação com modelo real nas pistas novas (segredo não vaza antes da hora) + changelog e publicação no padrão atual.

## Riscos e como testar

- **Quebrar finais e continuidade:** toda flag nova precisa de epílogo ou de silêncio consciente; Brisaleira II lê o passado da I, então flags novas da I só entram na II na fase dela. Teste: matriz de finais na simulação continua com os 5 alcançáveis por jornada.
- **Simulação virar passeio ou parede:** relógio mal calibrado pode punir quem explora ou não pressionar nada. Teste: simulação com políticas que investigam pouco, médio e tudo; conclusão alta em todas, finais melhores concentrados em quem investigou com escolha, não só quantidade.
- **Segredo vazar pelo Mestre IA:** pista nova é termo secreto novo; precisa entrar no `SpoilerGuard` e nos testes de fuga de roteiro. Teste: casos novos no padrão da 2.0.8.7 para cada pista.
- **Save antigo:** campos novos com padrão seguro; campanha em andamento não pode quebrar ao atualizar. Teste de compatibilidade como o da 1.7.2.
- **Inflar sem aprofundar:** se uma investigação não muda nada depois, ela não entra. Critério de corte em revisão: nomear a consequência persistente ou remover.

## O que validar no playtest (por fase)

- O jogador percebe que escolheu o que investigar e que algo ficou de fora?
- A consequência aparece depois, sem o jogo precisar explicar?
- Dá vontade de rejogar fazendo outra investigação, ou só de ver outro final?
- O relógio pressiona sem frustrar?
- Alguma investigação soou como tarefa de coleta disfarçada?
