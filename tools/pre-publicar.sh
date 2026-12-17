#!/usr/bin/env bash
# Pré-publicação local: as mesmas checagens do CI, antes do push.
# Uso: tools/pre-publicar.sh [versão]   (ex.: tools/pre-publicar.sh 2.0.10)
# Sem argumento, usa o versionName do app/build.gradle.kts.
set -euo pipefail
cd "$(dirname "$0")/.."

falha() { echo "ERRO: $*" >&2; exit 1; }

version_code=$(sed -n 's/.*versionCode = \([0-9]*\).*/\1/p' app/build.gradle.kts | head -1)
version_name=$(sed -n 's/.*versionName = "\([^"]*\)".*/\1/p' app/build.gradle.kts | head -1)
versao="${1:-$version_name}"
[ -n "$version_code" ] && [ -n "$version_name" ] || falha "não achei versionCode/versionName em app/build.gradle.kts"

# 1) versionName bate com a versão pedida (e, por consequência, com a branch publicacao/v<versão>)
[ "$version_name" = "$versao" ] || falha "versionName ($version_name) != versão pedida ($versao); a branch seria publicacao/v$versao"

# 2) versionCode maior que o da última release (tag v* mais recente, se houver git e tags)
ultima_tag=$(git tag --list 'v*' --sort=-v:refname 2>/dev/null | head -1 || true)
if [ -n "${ultima_tag:-}" ] && [ "$ultima_tag" != "v$versao" ]; then
  codigo_anterior=$(git show "$ultima_tag:app/build.gradle.kts" 2>/dev/null | sed -n 's/.*versionCode = \([0-9]*\).*/\1/p' | head -1 || true)
  if [ -n "${codigo_anterior:-}" ] && [ "$version_code" -le "$codigo_anterior" ]; then
    falha "versionCode ($version_code) não é maior que o da última release $ultima_tag ($codigo_anterior)"
  fi
fi

# 3) changelog tem entrada para a versão
grep -q "^## v$versao\$" CHANGELOG.md || falha "CHANGELOG.md sem seção '## v$versao'"

# 4) trava contra sondas: AiHostTest sem probe( e com os 5 testes reais
ai=engine/src/test/kotlin/cronicas/engine/AiHostTest.kt
if grep -q 'probe(' "$ai"; then falha "$ai contém probe( — sonda não é validação de IA"; fi
for t in gramaticaJsonDaAcaoLivre campanhaCompletaComIA campanhaMedievalComIA campanhaDeTerrorComIA capitulo2DaBrisaleiraComIA; do
  grep -q "fun $t" "$ai" || falha "$ai sem o teste real $t"
done
if grep -B1 'fun .*ComIA\|fun gramaticaJsonDaAcaoLivre' "$ai" | grep -q '@Ignore'; then
  falha "teste de IA marcado com @Ignore em $ai"
fi

# 5) testes do engine
./gradlew :engine:test

echo "OK: pré-publicação da v$versao (versionCode $version_code) passou. Branch: publicacao/v$versao"
