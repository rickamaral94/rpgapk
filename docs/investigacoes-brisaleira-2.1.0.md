# Investigações da Brisaleira I e relógio de pressão — 2.1.0

Fase 1 do plano em `docs/plano-investigacoes.md` (Fase 0 + investigações
1.1–1.4 e ajuste estrutural), aprovada por Ricardo em 18/12/2026:
"Comece pela Brisaleira I (relógio de pressão + investigações)", com o
complemento de usar a simulação em massa como descoberta (medir, ajustar) e
garantir os textos gerados pelo Mestre IA nas cenas novas.

## Relógio de pressão (genérico, reutilizável)

- `Pressure.kt`: `PressureClockDef` (id, título diegético, unidade, total,
  marcos do antagonista), `Effect.Pressure` (avança uma vez por origem, pelo
  livro-razão), `Cond.PressureAtLeast/PressureBelow` e
  `GameEngine.pressureLabel` ("Maré grande: faltam X marés").
- Estado em `CampaignState.pressure` (mapa por id, padrão vazio: save antigo
  carrega). Só o motor avança; o mestre lê o rótulo no contexto e narra.
- Visível para o jogador: barra superior da tela de jogo, diário
  (Calendário da jornada), aviso no registro a cada avanço e nos marcos, e
  dica "demora uma maré" nas escolhas de investigação.
- Regra de desenho cumprida: o relógio nunca trava a campanha nem esconde o
  final bom atrás de perfeição. Passar do total não cria dívida nem fecha
  escolhas; ele fecha a opção perfeita e cobra preço.

### Calibragem da Brisaleira I

- Total: **6 marés**. Cada investigação custa 1 (ao entrar nela); a espinha
  custa 2 (fim do Ato I e Noite da Bruma). Fazer as quatro investigações
  chega à maré grande com Quina preparado; fazer duas ou três é o ponto
  confortável; não fazer nenhuma chega com folga, mas sem provas nem nomes.
- Marcos: 3 = Quina dobra a ronda nas salinas (`mare_ronda`); 5 = cofre e
  bote preparados (`mare_cofre`); 6 = Quina já desceu às falésias
  (`mare_quina_primeiro`, variante no confronto e canto dos nomes mais caro).

## As quatro investigações

### 1.1 Quem preparou a Gaivota Rubra (`a1_estivador`, Ato I, docas)
Segue o manifesto (`selo_docas`) até Bento das Cordas, estivador novo sem
arte própria (reaproveita o retrato do estivador de combate; voz masculina
registrada em `NpcVoices`). Pagar (10 moedas) ou convencer revela a pista
`isca_do_consorcio` (réplica oca para medir os Afogados) e o nome que as
vozes chamavam (`nilo_nome`, vantagem no canto da Bruma). Ameaçar faz Bento
fugir e avisar Quina (`quina_alerta`, farol/salinas reforçados), mas Rosa
desconfia do chefe (`rosa_desconfia_quina`, vantagem para recrutá-la).
Ignorar (ou nunca seguir o manifesto) fecha a vantagem de Nilo
(`nilo_fecha`). Com a pista, confrontar Quina nas salinas com prova de crime
o expõe (`quina_exposto`): o acordo limpo fecha e vender a pedra vira
suborno — metade do preço, rancor de Rosa e da vila (`venda_suborno`).

### 1.2 A dívida de Brisaleira (`a1_livros`, Ato I–II)
Livros no templo, com Frei Anselmo ou com os pescadores e seus recibos.
Descobrir a `cobranca_dupla` abre duas saídas exclusivas: expor a fraude
anula o contrato sem precisar da verdade das lanternas, mas expõe Benedita
e divide o conselho (`conselho_dividido`: revelar a verdade não rende
relação com a vila); proteger Benedita e negociar em silêncio mantém a vila
unida, mas o Consórcio mantém gancho legal (`consorcio_gancho_legal`,
epílogo e custo no pacto). A pista também dá vantagem para exigir a
anulação da venda em `a2_benedita`.

### 1.3 A noite do desaparecimento (`a1_noite`, Ato I, casa de Ilda)
Reconstruir a noite com Tomé ou pelos rastros prova a `ordem_rosa`: Rosa
mandou não machucar Ilda. Com a prova, Rosa vira aliada sem teste de
persuasão (taverna ou salinas) — mas o mercenário que ela mandou recuar
guarda rancor e embosca na descida da Gruta do Eco pelo alçapão
(`e_emboscada_eco`). Acusar Rosa sem prova fecha o recrutamento
(`rosa_fechada`) até um favor (pagar a dívida de jogo de um Lanterna Parda)
e abala a confiança de Tomé (`tome_desconfia`: entrega a chave, mas não a
canção completa).

### 1.4 Os nomes dos Afogados (`a2_nomes`, Ato II, arquivo/gruta)
Identificar três mortos — capitão Salim Ondral, cantora Luma do Recife e
grumete Pingo — pelo diário, pelos registros, pela concha e pela confiança
do Recife. Com os três nomes (`nomes_afogados`): na Noite da Bruma, chamar
pelo nome acalma sem teste; no final, libertar chamando pelo nome dispensa
o teste de Intuição, mas demora uma maré (se o relógio já estourou, o canto
cobra dano); e o pacto passa a exigir o memorial público com os nomes.

## Ajuste estrutural

- **Pacto custa algo**: assinatura pública diante da vila, devolução das
  salinas em prazo e, com os nomes, memorial público (custa relação com a
  vila). Quem guardou o segredo ou aceitou o acordo do Consórcio não
  consegue o pacto limpo: consegue o **pacto frágil** (`pacto_fragil`,
  epílogo próprio, renovado a cada maré grande).
- **`local_pedra` não é mais garantido**: sem Ilda resgatada, sem canto e
  sem nomes, o grupo desce guiado pela bruma, com dano, e Quina chega
  primeiro (`guiado_bruma`/`quina_primeiro`: variante no confronto e fuga
  pelo túnel sem vantagem). Sempre há caminho até um final.

## Segredo e textos gerados

- Pista nova = termo secreto novo em `secretTerms`: `isca_do_consorcio`
  ("réplica oca"...), `cobranca_dupla`, `ordem_rosa`, `nomes_afogados`
  (nomes dos mortos). `EscapeTest.segredosDasInvestigacoesNaoVazamAntesDaHora`
  cobre narração hostil e o prompt.
- Modelo real (padrão `mestre.yml` herdado, sem editar workflow, sem
  `probe()`): casos novos dentro de `gramaticaJsonDaAcaoLivre` (matriz do
  workflow é fixa) — pesca dos segredos novos, narração das docas e fala do
  Nilo sem vazamento, sem frase genérica e sem alterar estado; e
  `campanhaCompletaComIA` agora passa pelas quatro investigações. Amostras
  são impressas no log do CI (`Docas (IA):`, `Nilo (IA):`).

## Simulação como descoberta

`SimulationTest` passou a medir a Brisaleira I em 1.000 partidas: média e
distribuição de investigações por partida, taxa de abertura de cada uma,
taxa de cada bifurcação (isca, Quina exposto, estivador ameaçado, fraude,
silêncio, ordem de Rosa, Rosa fechada, nomes, pacto frágil, descida guiada),
pressão final do relógio e marcos disparados, conclusão e finais por número
de investigações — além das guardas existentes (conclusão, 5 finais, solo,
economia/XP). Guardas novas de medição: alguma investigação em ≥20% das
partidas, cada uma em ≥3%, conclusão de quem investiga pouco (≤1) ≥60% e
relógio esgotado em ≤80%.

### Números antes/depois dos ajustes

Calibragem inicial (desenho): total 6 = 4 investigações + 2 de espinha,
marcos em 3/5/6, pagar o estivador 10 moedas, favor de Rosa 20. O relatório
completo sai no log do CI (`== luz_de_brisaleira`) a cada execução, mas a
leitura dos percentuais exige log autenticado do GitHub Actions, que não
estava acessível na rodada de publicação; por isso nenhum percentual foi
inventado aqui e a calibragem inicial foi mantida, com as guardas de
medição acima como evidência executável. Se uma leitura futura do relatório
mostrar investigação morta/dominante ou relógio esgotado demais, o ajuste
deve registrar antes/depois nesta seção.

Validação com modelo real: execução #40 do workflow `Mestre local Qwen`
(commit `472715f`, branch `auditoria/mestre-2.1.0`) terminou sem erros nos
5 jobs da matriz (só avisos de depreciação de actions); as amostras
impressas (`Docas (IA):`, `Nilo (IA):`) ficam no log autenticado, e a
garantia executável são as asserções de segredo/estilo/estado nos testes.

## Limites honestos

- A validação é simulação em massa, testes determinísticos e modelo real no
  CI; não cobre o playtest humano no aparelho (ritmo das cenas novas,
  leitura do relógio na tela, sensação de pressão).
- O estivador não tem arte própria (retrato reaproveitado) e as cenas novas
  reaproveitam imagens, NPCs e áudio existentes, como o plano pedia.
- Flags novas da Brisaleira I ainda não são lidas pela Brisaleira II; isso
  entra na fase dela, como o plano prevê.

## O que julgar no playtest

- Você percebeu que escolheu o que investigar — e que algo ficou de fora?
- O relógio ("faltam X marés") pressionou sem frustrar? Você sempre soube
  quanto faltava e o que Quina fez?
- Alguma consequência apareceu depois sem o jogo precisar explicar
  (emboscada, suborno, conselho dividido, pacto frágil)?
- Dá vontade de rejogar fazendo outra investigação, ou só de ver outro final?

Correção de publicação: Bento das Cordas, personagem menor sem acervo de
expressões, mantém o retrato base em vez de apontar para imagens inexistentes;
a descida guiada pela bruma cobra PV mesmo depois do descanso longo e da
subida de nível; e a manhã depois da bruma, sem Ilda, canto ou nomes, diz
que ninguém sabe ao certo onde a pedra está.
