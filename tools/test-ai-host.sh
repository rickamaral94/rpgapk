#!/usr/bin/env bash
# Roda os testes do Mestre IA com o modelo real, SEM REDE (unshare -n), usando a biblioteca de host.
# Uso: tools/test-ai-host.sh /caminho/qwen2.5-1.5b-instruct-q4_k_m.gguf
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
MODEL="${1:?informe o caminho do arquivo .gguf}"
"$ROOT/tools/build-host-llama.sh" "$ROOT/build/host-llama" >/dev/null
export RPG_LLAMA_LIB="$ROOT/build/host-llama/librpgllama.so" RPG_MODEL="$MODEL"
CMD=("$ROOT/gradlew" --offline --no-daemon :engine:test --tests 'cronicas.engine.AiHostTest' -i)
if command -v unshare >/dev/null && unshare -n true 2>/dev/null; then
  echo ">> Rede desligada para o teste (unshare -n)"
  unshare -n sh -c "python3 \"$ROOT/tools/lo-up.py\" && \"\$@\"" sh "${CMD[@]}"
else
  echo ">> Aviso: não foi possível isolar a rede; rodando normalmente"
  "${CMD[@]}"
fi
