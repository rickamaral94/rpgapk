#!/usr/bin/env bash
# Roda os testes de aceite no emulador/aparelho conectado (adb), na ordem certa:
#   A1 (ficha, troca de jogador, dados, combate, nível)  ->  app encerrado (force-stop)  ->
#   A2 (reabrir sem perdas, exportar e restaurar backup pelo seletor de arquivos)  ->
#   B  (campanhas guiadas completas, finais diferentes)  ->
#   D  (aventura medieval: feiticeira pela interface, magia em combate, ajustes de voz, dois finais)  ->
#   G  (aventura de terror: aviso, classes de 1926, barra de Lucidez, campanha completa)  ->
#   J  (capítulo 2 da Luz de Brisaleira: continuar a história com os mesmos heróis, reabrir sem duplicar, começar do zero)  ->
#   E  (dado animado com o valor do motor, música por cena, efeitos sonoros, ajustes de som)  ->  C (Mestre IA, só se o modelo foi copiado; rede desligada)
# Uso: tools/emulator-tests.sh [A|A2|I|B|D|G|J|E|F|FT|H|C|all]   (H: voz neural, com VOZES=<pasta dos .onnx>)   (F: uma partida de cada aventura com som, FT só a de terror; fora do "all")   (APKs já instalados: app-debug e app-debug-androidTest)
set -uo pipefail
PKG=io.github.rickamaral94.cronicasdamare
RUNNER=$PKG.test/androidx.test.runner.AndroidJUnitRunner
OUT="${OUT:-build/emulator-tests}"
mkdir -p "$OUT"
what="${1:-all}"

run() { # classe
  local cls="$1"
  echo ">> $cls"
  adb logcat -c
  # memória do app durante o teste (PSS total e bitmaps/gráficos, em KB), a cada 20 s
  ( while sleep 20; do
      adb shell dumpsys meminfo "$PKG" 2>/dev/null | tr -d '\r' | awk -v t="$(date +%s)" '/^ *TOTAL PSS:|^ *TOTAL:/{tot=$3} /^ *Graphics:/{g=$2} /^ *Native Heap:/{n=$3} END{if (tot) print t, "total", tot, "nativo", n, "graficos", g}'
    done ) > "$OUT/$cls.mem" 2>/dev/null &
  local mempid=$!
  adb shell am instrument -w -e class "cronicas.app.$cls" "$RUNNER" | tee "$OUT/$cls.txt"
  kill $mempid 2>/dev/null || true
  adb logcat -d -s CronicasTeste CronicasVoz > "$OUT/$cls.log"
  adb exec-out screencap -p > "$OUT/$cls.png" || true
  # capturas que o teste salvou (o adb pull pode não ter permissão nessa pasta; no emulador, o su resolve)
  local cap="/sdcard/Android/data/$PKG/files/capturas"
  adb pull "$cap" "$OUT/" >/dev/null 2>&1 || for f in $(adb shell su 0 ls "$cap" 2>/dev/null | tr -d '\r'); do
    mkdir -p "$OUT/capturas"; adb exec-out su 0 cat "$cap/$f" > "$OUT/capturas/$f"
  done
}

if [[ "$what" == A || "$what" == all ]]; then
  run A1_CriacaoEJogoTest
  adb shell am force-stop "$PKG"      # fecha o app de verdade (processo encerrado)
  run A2_ReabrirEBackupTest
fi
if [[ "$what" == A2 ]]; then   # só reabrir/backup (exige um A1 já rodado neste aparelho)
  adb shell am force-stop "$PKG"
  run A2_ReabrirEBackupTest
fi
if [[ "$what" == I || "$what" == all ]]; then   # avatares por classe e gênero; as 199 pinturas no aparelho
  run I_AvataresEArteTest
fi
if [[ "$what" == B || "$what" == all ]]; then
  run B_CampanhaGuiadaTest
fi
if [[ "$what" == D || "$what" == all ]]; then
  run D_AventuraMedievalTest
fi
if [[ "$what" == G || "$what" == all ]]; then
  run G_AventuraTerrorTest
fi
if [[ "$what" == J || "$what" == all ]]; then   # capítulo 2: continuar a história, reabrir, jogar até o fim; começar do zero
  run J_ContinuacaoTest
fi
if [[ "$what" == F || "$what" == FT ]]; then   # partidas inteiras com música e efeitos (FT: só a de terror)
  # a partida é longa: grava os eventos de som e de cena (com hora em segundos) enquanto ela roda
  adb logcat -G 16M >/dev/null 2>&1 || true
  adb shell su 0 rm -rf "/sdcard/Android/data/$PKG/files/som" >/dev/null 2>&1 || true   # só as gravações desta rodada
  adb logcat -c
  adb logcat -v epoch -s CronicasAudio:I CronicasTeste:I > "$OUT/F_PartidaComSomTest.eventos.log" &
  logpid=$!
  if [[ "$what" == FT ]]; then run "F_PartidaComSomTest#c_partidaTerror"; mv "$OUT/F_PartidaComSomTest#c_partidaTerror.txt" "$OUT/F_PartidaComSomTest.txt"
  else run F_PartidaComSomTest; fi
  sleep 2; kill $logpid 2>/dev/null || true
  # as gravações do espectro (Visualizer) ficam em files/som do app
  local_som="/sdcard/Android/data/$PKG/files/som"; mkdir -p "$OUT/som"
  for f in $(adb shell su 0 ls "$local_som" 2>/dev/null | tr -d '\r'); do adb exec-out su 0 cat "$local_som/$f" > "$OUT/som/$f"; done
fi
if [[ "$what" == E || "$what" == all ]]; then
  run E_DadoMusicaSomTest
fi
if [[ "$what" == H ]]; then
  # voz neural: copia os modelos (VOZES=pasta com pt_BR-faber-medium.onnx e pt_BR-cadu-medium.onnx), rede desligada
  # o adb não escreve na pasta do app: passa por /data/local/tmp e copia como root, com o dono certo
  dst="/sdcard/Android/data/$PKG/files/teste-vozes"
  uid=$(adb shell su 0 stat -c %u "/data/data/$PKG" | tr -d '\r')
  for f in pt_BR-faber-medium.onnx pt_BR-cadu-medium.onnx; do
    adb push "${VOZES:?defina VOZES}/$f" /data/local/tmp/ >/dev/null
    adb shell su 0 sh -c "'mkdir -p $dst && cp /data/local/tmp/$f $dst/ && rm /data/local/tmp/$f'"
  done
  adb shell su 0 chown -R "$uid:1078" "$dst"
  adb shell svc wifi disable; adb shell svc data disable
  run H_VozNeuralTest
  adb shell svc wifi enable; adb shell svc data enable
  mkdir -p "$OUT/voz"
  for f in $(adb shell su 0 ls "/sdcard/Android/data/$PKG/files/voz-gravada" 2>/dev/null | tr -d '\r'); do
    adb exec-out su 0 cat "/sdcard/Android/data/$PKG/files/voz-gravada/$f" > "$OUT/voz/$f"
  done
fi
if [[ "$what" == C ]]; then
  # rede desligada no aparelho durante o teste da IA
  adb shell svc wifi disable; adb shell svc data disable
  adb shell cmd connectivity airplane-mode enable 2>/dev/null || true
  run C_MestreIaEmuladorTest
  adb shell cmd connectivity airplane-mode disable 2>/dev/null || true
  adb shell svc wifi enable; adb shell svc data enable
fi
grep -h -E "^OK|FAILURES|Tests run" "$OUT"/*.txt
