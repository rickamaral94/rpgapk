# Inventário de branches (17/12/2026)

Base de comparação: `publicacao/v2.0.9` (`0638828`).
`git branch -r --merged origin/publicacao/v2.0.9`: 43 de 61 branches já contidas nela.
Nada foi apagado; arquivamento é decisão do dono.

## Já contidas na 2.0.9 (candidatas a arquivar)

- **arte/** (1): `arte/mesa-javali`
- **auditoria/** (3): `auditoria/desempenho-2088`, `auditoria/mestre-2087`, `auditoria/mestre-209`
- **claude/** (1): `claude/sharp-albattani-42s4cn`
- **feature/** (1): `feature/personalidade-209`
- **manutencao/** (1): `manutencao/pos-avaliacao-2.0.9`
- **publicacao/** (30): `publicacao/v1.7.3`, `publicacao/v1.7.4`, `publicacao/v1.8.0`, `publicacao/v1.8.1`, `publicacao/v1.9.0`, `publicacao/v1.9.1`, `publicacao/v1.9.2`, `publicacao/v1.9.3`, `publicacao/v1.9.3.1`, `publicacao/v1.9.4`, `publicacao/v1.9.5`, `publicacao/v1.9.6`, `publicacao/v2.0.0`, `publicacao/v2.0.1`, `publicacao/v2.0.2`, `publicacao/v2.0.3`, `publicacao/v2.0.4`, `publicacao/v2.0.5`, `publicacao/v2.0.6`, `publicacao/v2.0.7`, `publicacao/v2.0.8`, `publicacao/v2.0.8.1`, `publicacao/v2.0.8.2`, `publicacao/v2.0.8.3`, `publicacao/v2.0.8.4`, `publicacao/v2.0.8.5`, `publicacao/v2.0.8.6`, `publicacao/v2.0.8.7`, `publicacao/v2.0.8.8`, `publicacao/v2.0.9`
- **revisao/** (5): `revisao/avatares-161`, `revisao/capitulos-171`, `revisao/pares-162`, `revisao/rolagem-172`, `revisao/teste-catalogo-171`

## Não contidas na 2.0.9 (não arquivar sem olhar)

- **auditoria/** (3): `auditoria/mestre-2085`, `auditoria/mestre-2086`, `auditoria/simulacao-2086`
- **publicacao/** (2): `publicacao/v1.7.1`, `publicacao/v2.0.8.5diag`
- **revisao/** (1): `revisao/artes-e-narracao`
- **teste/** (13): `teste/android-artes`, `teste/assinatura-173`, `teste/assinatura-oficial`, `teste/avatares-161`, `teste/base-172`, `teste/breu-avatares`, `teste/capitulos-171`, `teste/catalogo-171`, `teste/editorial-151`, `teste/emulador-final`, `teste/pares-162`, `teste/rolagem-172`, `teste/verifica-171`

Observações:
- `auditoria/mestre-2085`, `auditoria/mestre-2086` e `auditoria/simulacao-2086` têm commits de diagnóstico/sonda fora da linha publicada; o conteúdo de jogo já entrou pelas branches de publicação.
- `publicacao/v2.0.8.5diag` foi a branch diagnóstica do CI da 2.0.8.5; `publicacao/v1.7.1` é anterior à troca de assinatura.
- `revisao/artes-e-narracao` e as `teste/*` são da linha 1.7.x; podem conter arte/testes não aproveitados.
- A branch padrão `claude/sharp-albattani-42s4cn` (1.7.2) aparece como contida porque é ancestral; ela continua sendo a padrão até o dono trocar (ver `docs/PUBLICAR.md`).

## Commit avulso aa63291

`aa63291` ("2.0.8.8 bump") nasceu sobre a base da 1.7.2 e mexe só em
`app/build.gradle.kts` (versionCode 17→45, versionName 1.7.2→2.0.8.7 e remoção
do bloco `debug` de teste isolado). Foi mesclado em `02ff879` e o bump de
verdade da 2.0.8.8 veio depois (`14ea8a9`, versionCode 46). Na árvore atual
(2.0.9, versionCode 47) não restou arquivo nem versão errados dele: é
inofensivo e não pede correção.
