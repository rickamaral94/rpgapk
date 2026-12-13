#!/usr/bin/env bash
# Compila a ponte JNI + llama.cpp para Linux/macOS (para testar a IA real fora do Android).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="${1:-$ROOT/build/host-llama}"
mkdir -p "$OUT"
cmake -S "$ROOT/native" -B "$OUT" -DCMAKE_BUILD_TYPE=Release
cmake --build "$OUT" --target rpgllama -j"$(nproc 2>/dev/null || echo 4)"
echo "Biblioteca: $OUT/librpgllama.so"
