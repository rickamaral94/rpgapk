# Personalidade dinâmica — 2.0.9

## Desenho

Cada NPC guarda, por herói, três eixos de humor (0..3) na `NpcMemory`:
**gratidão**, **medo** e **rancor** (`Personality.kt`). O humor derivado
(`Mood`) é determinístico: Rancoroso, Temeroso, Grato, Reservado, Cauteloso,
Simpático ou Neutro. Saves antigos carregam os eixos em 0 (neutro).

## O que move os eixos

Só fatos registrados pelo motor, nunca texto da IA:

- **Ajuda/prejuízo** (`deed`, via efeitos de relação e eventos pessoais como
  resgates e alianças): ajuda sobe gratidão, baixa rancor e medo; prejuízo
  sobe rancor e baixa gratidão; dano forte (delta ≤ −2) também assusta.
- **Promessa resolvida**: cumprida sobe gratidão e baixa rancor; quebrada,
  o inverso.
- Conversar sem fato registrado não move eixo nenhum.

## Efeitos para o jogador

- **Saudação e expressão**: NPC grato agradece, rancoroso lembra o prejuízo,
  temeroso pede para evitar confusão; retrato reage ao humor.
- **Relação exibida**: rancor e temor aparecem como estado próprio.
- **Favores**: rancor alto bloqueia conselho e confidência e encarece o kit;
  gratidão alta libera conselho mesmo sem confiança formal. Tudo continua
  passando pelo livro-razão (uma vez por herói) — humor não concede recompensa.
- **Tom da IA**: o prompt da fala recebe o humor atual com instrução explícita
  de que é só tom — sem criar fatos, sem revelar segredo, sem prometer
  recompensa. O `SpoilerGuard` e a guarda de transmissão do fato oficial
  seguem inalterados.

## Limites

- Eixos são por NPC×herói; facção continua na relação geral existente.
- Medo só nasce de dano forte registrado; intimidação em ação livre ainda não
  alimenta o eixo (candidato a fatia futura).
- Sem decaimento com o tempo: humor muda com fatos novos, não com o relógio.
- Validação: regressões determinísticas em `PersonalityTest` e a simulação em
  massa existente (`SimulationTest`) verde no CI. Caso com modelo real não foi
  incluído porque a matriz do `mestre.yml` é fixa e a integração não tem
  permissão `workflows`; o tom entra pelo mesmo `personalContext` já coberto
  pelas guardas da 2.0.8.7.
