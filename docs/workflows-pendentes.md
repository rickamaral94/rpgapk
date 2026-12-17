# Workflows: alterações preparadas (aplicadas)

> **Situação:** aplicadas na manutenção pós-2.0.9, com permissão
> `workflows`. Diferença em relação ao texto abaixo: a seção do
> `CHANGELOG.md` é extraída no job `compilar` (falha cedo, antes de assinar)
> e segue para o job `publicar` dentro do artefato `oficial`, porque o job
> `publicar` não faz checkout do repositório. O `publicar-173.yml` foi
> removido (nota em `docs/historico/publicar-173.md`). O texto abaixo fica
> como registro do que foi preparado.

A integração usada pelo agente não tem permissão `workflows`, então editar
`.github/workflows/*` retorna 403. As alterações abaixo estão prontas para
aplicar à mão (ou concedendo a permissão). Nada aqui muda a assinatura: o
`validar.yml` já assina com `CRONICAS_SIGNING` e já falha se o fingerprint
do certificado for diferente de `25b4e7eb…751d`.

## 1. Trava contra sondas no `validar.yml`

No job `compilar`, antes de `./gradlew :engine:test :app:assembleRelease`,
adicionar o passo:

```yaml
      - name: Trava contra sondas de IA
        run: |
          ai=engine/src/test/kotlin/cronicas/engine/AiHostTest.kt
          if grep -q 'probe(' "$ai"; then
            echo "::error::$ai contém probe( — sonda não é validação de IA"
            exit 1
          fi
          for t in gramaticaJsonDaAcaoLivre campanhaCompletaComIA campanhaMedievalComIA campanhaDeTerrorComIA capitulo2DaBrisaleiraComIA; do
            grep -q "fun $t" "$ai" || { echo "::error::$ai sem o teste real $t"; exit 1; }
          done
          if grep -B1 'fun .*ComIA\|fun gramaticaJsonDaAcaoLivre' "$ai" | grep -q '@Ignore'; then
            echo "::error::teste de IA marcado com @Ignore em $ai"
            exit 1
          fi
```

Sondas podem existir num arquivo separado (ex.: `AiProbeTest.kt`), nunca
substituindo os testes reais.

## 2. Notas de versão a partir do `CHANGELOG.md`

No job `publicar` do `validar.yml`, trocar o texto fixo das notas por:

```yaml
        run: |
          versao="${GITHUB_REF_NAME#publicacao/}"
          # extrai só a seção da versão; falha se não existir
          awk -v v="## $versao" '
            $0 == v { dentro=1; next }
            /^## v/ && dentro { exit }
            dentro { print }
          ' CHANGELOG.md > notas
          test -s notas || { echo "::error::CHANGELOG.md sem seção ## $versao"; exit 1; }
          {
            echo
            echo "> **Quem vem da 1.7.2 ou anterior:** exporte as campanhas (backup) na versão antiga, desinstale, instale esta e importe o backup. Da 1.7.3 em diante, atualize por cima."
            echo
            sha256sum CronicasDaMare.apk
          } >> notas
          gh release create "$versao" CronicasDaMare.apk --target "$GITHUB_SHA" --title 'Crônicas da Maré' --notes-file notas --latest
```

Isso exige que o `CHANGELOG.md` esteja na branch de publicação (ele entra
pela branch de manutenção; branches `publicacao/v*` futuras devem nascer
dela ou mesclá-la).

## 3. `publicar-173.yml`

Workflow histórico da transição de assinatura da 1.7.3: baixa um artefato
por ID de execução fixo e transplanta um bloco de assinatura. Não é mais
necessário e a lógica não deve ser reutilizada. Como apagar arquivo de
workflow também exige a permissão, fica para o dono: apagar
`.github/workflows/publicar-173.yml` ou movê-lo para `docs/historico/` com
esta nota. Ele só dispara em push para `publicacao/v1.7.3`, então está
inerte enquanto ninguém empurrar para essa branch.

## 4. Recomendação (opcional)

Publicação de versão que muda prompts (`Prompts.kt`, `Master.kt`,
`Dialogue.kt`, `NpcMemory.kt`) deveria exigir uma execução verde do
`mestre.yml` no mesmo commit. Sem permissão de workflow e com o
`workflow_dispatch` dependendo da branch padrão, isso hoje é manual: ver
`docs/PUBLICAR.md`, passo 5.
