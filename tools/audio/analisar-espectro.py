#!/usr/bin/env python3
"""
Confere, pelo espectro, o som que o aparelho tocou numa partida (teste F_PartidaComSomTest).

Entradas (o tools/emulator-tests.sh F junta tudo na pasta de saída):
  som/<aventura>.bin               capturas do Visualizer do Android (mistura final: música + efeitos)
  F_PartidaComSomTest.eventos.log  logcat com hora: "musica X", "efeito Y" (CronicasAudio) e as cenas (CronicasTeste)
  app/src/main/assets/audio        os OGG originais

Para cada aventura:
  - Música: cada trecho entre duas trocas de trilha é cortado em janelas de 4 s. Em cada janela, o espectrograma
    gravado é alinhado no tempo com o de cada trilha da aventura (as 10 de fantasia, ou as 10 de terror), procurando
    em todo o loop o atraso que melhor encaixa, com a mesma busca para todas, e medido pela correlação do desenho no
    tempo: notas, ritmo e ataques, sem o espectro médio. O trecho passa se a trilha pedida for a que mais se parece.
    No emulador sem aceleração o áudio trava e atrasa de forma irregular (falta CPU para mixar em tempo real), por isso
    o atraso muda de uma janela para outra e cada janela é alinhada sozinha.
  - Efeitos: o "estouro" de cada efeito (descontado o fundo musical logo antes) é comparado com todos os efeitos.
  - Níveis: pico, RMS, clipping (amostra no limite) e buracos de silêncio com música ligada (por exemplo na volta do loop).
  - Figuras: espectrograma da partida inteira com as trilhas marcadas, nível ao longo do tempo,
    e espectro gravado x original de cada trilha.

Os originais passam pela mesma "lente" do Visualizer antes de comparar: o nível do trecho gravado e 8 bits por amostra.

Uso: analisar-espectro.py <pasta-de-saida-do-teste> <assets/audio> <pasta-do-relatorio>
Precisa de numpy, matplotlib e ffmpeg.
"""
import json
import re
import struct
import subprocess
import sys
from pathlib import Path

import numpy as np

SR = 44100
N = 1024
FREQS = np.fft.rfftfreq(N, 1 / SR)
WIN = np.hanning(N)
# faixas logarítmicas de 43 Hz a 11 kHz, definidas em bins de 43 Hz para nenhuma ficar vazia (os bordões graves ficam abaixo de 130 Hz)
_EDGES = np.unique(np.round(np.geomspace(1, 256, 30)).astype(int))
BAND_IDX = [np.arange(a, b) for a, b in zip(_EDGES[:-1], _EDGES[1:])]
BAND_LO = FREQS[_EDGES[:-1]]
BAND_HI = FREQS[_EDGES[1:]]
TERROR_TRACKS = {"nevoa", "caixa_musica", "orgao", "sussurros", "asilo", "pesadelo", "abismo", "terror_combate", "arauto", "fim_terror"}
MUSIC_VOL = 0.45   # volume padrão da música no app
FADE_S = 2.5       # ignora o começo de cada trilha (fade-in) e a troca

# ---------------------------------------------------------------- leitura
def load_capture(path):
    d = Path(path).read_bytes()
    magic, sr_mhz, n = struct.unpack(">iii", d[:12])
    assert magic == 0x43524F4E and n == N, (hex(magic), n)
    rec = 16 + n + n
    k = (len(d) - 12) // rec
    t = np.empty(k); peak = np.empty(k); rms = np.empty(k); wave = np.empty((k, n), np.float32)
    for i in range(k):
        b = d[12 + i * rec: 12 + (i + 1) * rec]
        ms, pk, r = struct.unpack(">qii", b[:16])
        t[i] = ms / 1000.0; peak[i] = pk / 100.0; rms[i] = r / 100.0
        wave[i] = (np.frombuffer(b[16:16 + n], np.uint8).astype(np.float32) - 128.0) / 128.0
    return t, peak, rms, wave


LINE = re.compile(r"^\s*(\d+\.\d+)\s+\d+\s+\d+\s+[VDIWEF]\s+(\S+?)\s*:\s(.*)$")

def load_events(path):
    ev = []
    for line in Path(path).read_text(errors="replace").splitlines():
        m = LINE.match(line)
        if m:
            ev.append((float(m.group(1)), m.group(2), m.group(3).strip()))
    return ev


def decode(path):
    raw = subprocess.run(["ffmpeg", "-v", "error", "-i", str(path), "-f", "f32le", "-ac", "1", "-ar", str(SR), "-"],
                         check=True, capture_output=True).stdout
    return np.frombuffer(raw, np.float32).copy()

# ---------------------------------------------------------------- espectro
def frame_power(frames):
    """Potência por faixa (linear) de cada quadro de N amostras."""
    spec = np.abs(np.fft.rfft(frames * WIN, axis=1)) ** 2
    return np.stack([spec[:, ix].mean(axis=1) for ix in BAND_IDX], axis=1) + 1e-12


def db(x):
    return 10 * np.log10(np.maximum(x, 1e-12))


def reference_bands(signal, target_rms):
    """Espectro médio do original visto pela 'lente' do Visualizer: no nível medido e em 8 bits."""
    s = signal.copy()
    r = np.sqrt(np.mean(s ** 2)) + 1e-9
    s = s * (target_rms / r)
    s = np.clip(np.round(s * 128), -128, 127) / 128.0
    k = len(s) // N
    frames = s[: k * N].reshape(k, N)[:: 2]          # metade dos quadros basta
    return frame_power(frames).mean(axis=0)


def similarity(a_db, b_db):
    a = a_db - a_db.mean(); b = b_db - b_db.mean()
    return float(np.dot(a, b) / (np.linalg.norm(a) * np.linalg.norm(b) + 1e-9))

REF_HOP = 441   # 10 ms


class TrackRef:
    """Espectrograma de uma trilha original (que toca em loop), num passo de 10 ms, já pela 'lente' do Visualizer."""

    def __init__(self, signal, level):
        s = signal * (level / (np.sqrt(np.mean(signal ** 2)) + 1e-9))
        s = np.clip(np.round(s * 128), -128, 127) / 128.0
        self.length = len(s) / SR
        ext = np.concatenate([s, s[:N]])
        starts = np.arange(0, len(s), REF_HOP)
        frames = np.lib.stride_tricks.sliding_window_view(ext, N)[starts]
        self.spec = db(np.concatenate([frame_power(frames[i:i + 2048]) for i in range(0, len(frames), 2048)]))
        self.mean_db = db(np.mean(10 ** (self.spec / 10), axis=0))   # espectro médio (timbre), sem o tempo

    def at(self, seconds):
        """Quadros da trilha que terminam nos instantes dados (segundos desde o início do loop)."""
        i = (np.round((np.asarray(seconds) % self.length) * SR / REF_HOP).astype(int) - N // REF_HOP) % len(self.spec)
        return self.spec[i]


def pattern(M):
    """Tira o espectro médio e normaliza cada quadro: sobra o desenho no tempo (notas, ritmo, ataques)."""
    M = M - M.mean(axis=0, keepdims=True)
    return M / (np.linalg.norm(M, axis=1, keepdims=True) + 1e-9)


LAG_STEP = 0.05


def alignment_curve(rec_db, rel_t, ref):
    """Correlação média entre o gravado e a trilha para cada atraso (lag) de 0 ao tamanho do loop, em passos de 50 ms."""
    R = pattern(rec_db)
    lags = np.arange(0, ref.length, LAG_STEP)
    return np.array([float(np.mean(np.sum(R * pattern(ref.at(rel_t - lag)), axis=1))) for lag in lags])




WINDOW_S = 4.0     # janela de comparação
MAX_WINDOWS = 6    # janelas por trecho, espalhadas


# ---------------------------------------------------------------- análise de uma partida
def analyse(name, cap, events, refs_music, refs_sfx, sfx_len):
    t, peak, rms, wave = cap
    t0, t1 = t[0], t[-1]
    ev = [e for e in events if t0 - 5 <= e[0] <= t1 + 5]
    music = [(ts, msg.split(" ", 1)[1]) for ts, tag, msg in ev if tag == "CronicasAudio" and msg.startswith("musica ")]
    sfx = [(ts, msg.split(" ", 1)[1]) for ts, tag, msg in ev if tag == "CronicasAudio" and msg.startswith("efeito ")]
    scenes = [(ts, msg) for ts, tag, msg in ev if tag == "CronicasTeste"]
    power = frame_power(wave)
    frame_rms = np.sqrt(np.mean(wave ** 2, axis=1))

    def busy_with_sfx(ts):
        return any(s - 0.15 <= ts <= s + sfx_len.get(n, 1.0) + 0.3 for s, n in sfx)

    # ---- trechos de música: alinha no tempo com cada trilha original
    segs = []
    marks = [(ts, tr) for ts, tr in music if tr != "desligada"]
    for i, (ts, track) in enumerate(marks):
        end = marks[i + 1][0] if i + 1 < len(marks) else t1
        sel = np.where((t >= ts + FADE_S) & (t < end - 0.5))[0]
        sel = np.array([j for j in sel if not busy_with_sfx(t[j])], int)
        seg = dict(track=track, start=ts - t0, dur=end - ts, frames=int(len(sel)), skipped=True)
        segs.append(seg)
        if len(sel) < 20 or track not in refs_music:
            continue
        # janelas de ~4 s espalhadas pelo trecho
        wins = []
        cuts = np.linspace(t[sel[0]], t[sel[-1]], MAX_WINDOWS + 1)
        for k in range(MAX_WINDOWS):
            w = sel[(t[sel] >= cuts[k]) & (t[sel] < cuts[k] + WINDOW_S)]
            if len(w) >= 12:
                wins.append(w)
        if not wins:
            continue
        rows = []
        for w in wins:
            rel = t[w] - ts
            scores = {}
            # mesma busca para todas as trilhas (inclusive a pedida): o atraso pode ser qualquer ponto do loop
            for cand, ref in refs_music.items():
                c = alignment_curve(db(power[w]), rel, ref)
                scores[cand] = (float(c.max()), float(np.argmax(c) * LAG_STEP))
            rows.append(scores)
        mean = {n: float(np.mean([r[n][0] for r in rows])) for n in refs_music}
        ranked = sorted(mean, key=mean.get, reverse=True)
        lags_right = [r[track][1] for r in rows]
        level = float(np.sqrt(np.mean(frame_rms[sel] ** 2)))
        seg.update(skipped=False, windows=len(rows), level_db=20 * np.log10(level + 1e-9), best=ranked[0],
                   rank=ranked.index(track) + 1, score=mean[track],
                   other_best=max(v for k, v in mean.items() if k != track),
                   other_name=max((k for k in mean if k != track), key=mean.get),
                   lag_s=float(np.median(lags_right)), lag_spread_s=float(np.ptp(lags_right)), lags=lags_right,
                   win_ok=sum(1 for r in rows if max(r, key=lambda n: r[n][0]) == track),
                   rec_db=db(power[sel].mean(axis=0)).tolist())
    # ---- efeitos
    fx = []
    for ts, n in sfx:
        if n not in refs_sfx:
            continue
        L = min(sfx_len.get(n, 1.0), 1.5)
        burst = np.where((t >= ts - 0.05) & (t <= ts + L))[0]
        base = np.where((t >= ts - 1.6) & (t < ts - 0.15))[0]
        base = np.array([j for j in base if not any(s - 0.15 <= t[j] <= s + sfx_len.get(m, 1.0) + 0.3 for s, m in sfx if s < ts)], int)
        if len(burst) < 2:
            fx.append(dict(name=n, at=ts - t0, ok=None, why="sem capturas no instante"))
            continue
        b = power[burst]
        bg = np.median(power[base], axis=0) if len(base) >= 3 else np.full(power.shape[1], 1e-12)
        top = b[np.argsort(b.sum(axis=1))[-max(2, len(b) // 2):]].mean(axis=0)   # metade mais forte do estouro
        resid = np.maximum(top - bg, 1e-12)
        rise = float(db(top.sum()) - db(bg.sum()))
        level = float(np.sqrt(np.mean(wave[burst] ** 2)))
        scores = {k: similarity(db(resid), db(reference_bands(sig, level))) for k, sig in refs_sfx.items()}
        ranked = sorted(scores, key=scores.get, reverse=True)
        overlap = [m for s, m in sfx if s != ts and ts - sfx_len.get(m, 1.0) < s < ts + L]
        fx.append(dict(name=n, at=ts - t0, rise_db=rise, best=ranked[0], rank=ranked.index(n) + 1, score=scores[n],
                       overlap=overlap, ok=rise > 1.0))
    # ---- níveis, clipping, buracos
    clipped = int(np.sum(np.abs(wave) >= 127 / 128))
    music_on = []
    allm = sorted(music)
    for i, (ts, tr) in enumerate(allm):
        end = allm[i + 1][0] if i + 1 < len(allm) else t1
        if tr != "desligada":
            music_on.append((ts + FADE_S, end))
    silent = (rms < -55)
    holes = []
    run_start = None
    for j in range(len(t)):
        inside = any(a <= t[j] <= b for a, b in music_on)
        if inside and silent[j]:
            run_start = t[j] if run_start is None else run_start
        else:
            if run_start is not None and t[j] - run_start >= 0.3:
                holes.append((run_start - t0, t[j] - run_start))
            run_start = None
    gaps = np.diff(t)
    summary = dict(
        adventure=name, duration_min=(t1 - t0) / 60, captures=int(len(t)),
        capture_interval_ms=float(np.median(gaps) * 1000), longest_capture_gap_s=float(gaps.max()),
        peak_max_db=float(peak.max()), rms_median_db=float(np.median(rms)), clipped_samples=clipped,
        clipped_frames=int(np.sum(np.max(np.abs(wave), axis=1) >= 127 / 128)),
        silent_holes_with_music=holes, music_segments=segs, effects=fx, scenes=len(scenes),
    )
    return summary, (t - t0, power, rms, peak, marks, sfx, scenes, t0)

# ---------------------------------------------------------------- figuras
INK, INK2, GRID, AXIS = "#191919", "#666666", "#e7e7e7", "#c2c2c2"
BLUE, ORANGE = "#257de0", "#f47230"
SEQ = ["#ffffff", "#cce3fd", "#9dc8f7", "#6aabf1", "#338ced", "#2370cd", "#1757ac", "#0e3d7e"]


def style(ax):
    for s in ("top", "right"):
        ax.spines[s].set_visible(False)
    for s in ("left", "bottom"):
        ax.spines[s].set_color(AXIS)
    ax.tick_params(colors=INK2, labelsize=9)
    ax.yaxis.label.set_color(INK2); ax.xaxis.label.set_color(INK2)
    ax.grid(color=GRID, linewidth=0.6); ax.set_axisbelow(True)


def plot_game(path, title, data, summary):
    import matplotlib; matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    from matplotlib.colors import LinearSegmentedColormap
    rt, power, rms, peak, marks, sfx, scenes, t0 = data
    cmap = LinearSegmentedColormap.from_list("azul", SEQ)
    fig, (a1, a2) = plt.subplots(2, 1, figsize=(18, 7.5), sharex=True, gridspec_kw=dict(height_ratios=[3, 1.3], hspace=0.08))
    fig.subplots_adjust(top=0.9)
    fig.patch.set_facecolor("white")
    m = rt / 60
    centers = np.sqrt(BAND_LO * BAND_HI)
    Z = db(power).T
    a1.pcolormesh(m, centers, Z, cmap=cmap, vmin=np.percentile(Z, 5), vmax=np.percentile(Z, 99.5), shading="nearest", rasterized=True)
    a1.set_yscale("log"); a1.set_ylabel("Frequência (Hz)")
    a1.set_yticks([100, 300, 1000, 3000, 10000]); a1.set_yticklabels(["100", "300", "1k", "3k", "10k"])
    style(a1); a1.grid(False)
    ok = {round(s["start"], 1): s for s in summary["music_segments"]}
    for i, (ts, tr) in enumerate(marks):
        x = (ts - t0) / 60
        a1.axvline(x, color=INK, linewidth=0.8, alpha=0.55)
        s = ok.get(round(ts - t0, 1))
        # nome só nos trechos de 45 s ou mais (os curtos ficam só com a linha, para não amontoar)
        if s is None or s["dur"] < 45:
            continue
        tag = "" if s.get("skipped") else ("  ✓" if s["rank"] == 1 else f"  ✗ ({s['best']})")
        a1.text(x, 11500, f" {tr}{tag}", rotation=90, va="top", ha="left", fontsize=8, color=INK,
                bbox=dict(facecolor="white", alpha=0.75, edgecolor="none", pad=1))
    fig.suptitle(title, x=0.125, y=0.975, ha="left", fontsize=14, color=INK)
    fig.text(0.125, 0.935, "Espectrograma do som que o aparelho tocou (Visualizer do Android). Linhas: troca de trilha "
             "(nome nos trechos de 45 s ou mais); ✓ = o espectro do trecho bate com a trilha pedida.", fontsize=9.5, color=INK2, ha="left")
    a2.plot(m, rms, color=BLUE, linewidth=1.2, label="RMS")
    a2.plot(m, peak, color=ORANGE, linewidth=1.0, label="Pico")
    for ts, n in sfx:
        a2.plot([(ts - t0) / 60], [-2], marker="|", color=INK2, markersize=7)
    a2.set_ylabel("Nível (dBFS)"); a2.set_xlabel("Tempo de partida (min)")
    a2.set_ylim(-70, 3); style(a2)
    a2.plot([], [], marker="|", linestyle="none", color=INK2, markersize=7, label="Efeito sonoro (traço no topo)")
    a2.legend(loc="lower right", frameon=False, fontsize=9, labelcolor=INK2)
    fig.savefig(path, dpi=110, bbox_inches="tight")
    plt.close(fig)


def plot_tracks(path, segs_all, refs_music):
    import matplotlib; matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    best = {}
    for s in segs_all:
        if s.get("skipped"):
            continue
        if s["track"] not in best or s["frames"] > best[s["track"]]["frames"]:
            best[s["track"]] = s
    names = sorted(best)
    cols = 4
    rows = (len(names) + cols - 1) // cols
    fig, axes = plt.subplots(rows, cols, figsize=(16, 3.4 * rows), squeeze=False, gridspec_kw=dict(hspace=0.55, wspace=0.18))
    centers = np.sqrt(BAND_LO * BAND_HI)
    for ax, n in zip(axes.flat, names):
        s = best[n]
        rec = np.array(s["rec_db"]); ref = db(reference_bands(refs_music[n], 10 ** (s["level_db"] / 20)))
        ax.plot(centers, rec - rec.max(), color=BLUE, linewidth=2, label="Gravado no aparelho")
        ax.plot(centers, ref - ref.max(), color=ORANGE, linewidth=2, label="Arquivo original")
        ax.set_xscale("log"); style(ax); ax.set_ylim(-45, 3)
        ax.set_xticks([100, 1000, 10000]); ax.set_xticklabels(["100 Hz", "1 kHz", "10 kHz"])
        ax.set_title(f"{n}\ncorrelação no tempo {s['score']:.2f}; melhor outra trilha {s['other_best']:.2f}", fontsize=9.5, color=INK, loc="left")
    for ax in list(axes.flat)[len(names):]:
        ax.axis("off")
    axes.flat[0].set_ylabel("dB (relativo)")
    h, l = axes.flat[0].get_legend_handles_labels()
    fig.legend(h, l, loc="upper right", frameon=False, fontsize=10, labelcolor=INK2, ncol=2)
    fig.suptitle("Espectro de cada trilha: o que o aparelho tocou x o arquivo original", x=0.01, ha="left", fontsize=13, color=INK)
    fig.tight_layout(rect=(0, 0, 1, 0.95))
    fig.savefig(path, dpi=110)
    plt.close(fig)

# ---------------------------------------------------------------- principal
def main():
    out, assets, rep = Path(sys.argv[1]), Path(sys.argv[2]), Path(sys.argv[3])
    rep.mkdir(parents=True, exist_ok=True)
    raw_music = {p.stem: decode(p) * MUSIC_VOL for p in sorted((assets / "musica").glob("*.ogg"))}
    refs_sfx = {p.stem: decode(p) for p in sorted((assets / "sfx").glob("*.ogg"))}
    sfx_len = {k: len(v) / SR for k, v in refs_sfx.items()}
    events = load_events(out / "F_PartidaComSomTest.eventos.log")
    results = []
    segs_all = []
    titles = {"luz_de_brisaleira": "A Luz de Brisaleira", "coroa_de_brasa": "A Coroa de Brasa", "o_que_sonha": "O Que Sonha Sob o Sal", "tela_inicial": "Tela inicial"}
    for f in sorted((out / "som").glob("*.bin")):
        cap = load_capture(f)
        level = float(np.median(np.sqrt(np.mean(cap[3] ** 2, axis=1))))
        # só as trilhas da própria aventura concorrem (as das outras nunca tocam nela)
        family = TERROR_TRACKS if f.stem == "o_que_sonha" else set(raw_music) - TERROR_TRACKS
        refs_music = {k: TrackRef(v, level) for k, v in raw_music.items() if k in family}
        summary, data = analyse(f.stem, cap, events, refs_music, refs_sfx, sfx_len)
        # segunda medida, para trilhas de textura (sem ritmo nem notas): o espectro médio do trecho, sem o tempo
        # Os efeitos saem com atraso irregular no emulador: aqui fica de fora tudo a menos de 4 s de um efeito.
        t_cap, wave_cap = cap[0], cap[3]
        fx_t = np.array([ts for ts, tag, msg in events if tag == "CronicasAudio" and msg.startswith("efeito ")] or [-1e9])
        for s in summary["music_segments"]:
            if s.get("skipped"):
                continue
            a0 = t_cap[0] + s["start"] + FADE_S
            sel = np.where((t_cap >= a0) & (t_cap < t_cap[0] + s["start"] + s["dur"] - 0.5))[0]
            sel = sel[np.min(np.abs(fx_t[None, :] - t_cap[sel][:, None]), axis=1) > 4.0] if len(sel) else sel
            s["timbre_frames"] = int(len(sel))
            rec = db(frame_power(wave_cap[sel]).mean(axis=0)) if len(sel) >= 40 else np.array(s["rec_db"])
            tim = {k: similarity(rec, r.mean_db) for k, r in refs_music.items()}
            order = sorted(tim, key=tim.get, reverse=True)
            s.update(timbre_rank=order.index(s["track"]) + 1, timbre_best=order[0])
        results.append(summary)
        segs_all += summary["music_segments"]
        if f.stem != "tela_inicial":
            plot_game(rep / f"espectrograma-{f.stem}.png", f"{titles.get(f.stem, f.stem)}: a partida inteira", data, summary)
    plot_tracks(rep / "espectro-das-trilhas.png", segs_all, {k: v for k, v in raw_music.items() if any(s["track"] == k for s in segs_all)})
    for r in results:
        for s in r["music_segments"]:
            s.pop("rec_db", None)
    (rep / "analise.json").write_text(json.dumps(results, ensure_ascii=False, indent=1, default=float))
    # resumo no terminal
    for r in results:
        segs = [s for s in r["music_segments"] if not s.get("skipped")]
        good = sum(s["rank"] == 1 for s in segs)
        fx = [e for e in r["effects"] if e.get("ok") is not None]
        fx_heard = sum(e["ok"] for e in fx)
        fx_top3 = sum(e["rank"] <= 3 for e in fx)
        print(f"== {r['adventure']}: {r['duration_min']:.1f} min, {r['captures']} capturas (1 a cada {r['capture_interval_ms']:.0f} ms)")
        print(f"   música: {good}/{len(segs)} trechos com a trilha certa em 1º lugar "
              f"({len(r['music_segments']) - len(segs)} trechos curtos demais para medir)")
        longs = [s for s in segs if s["dur"] >= 30]
        print(f"   trechos de 30 s ou mais: {sum(s['rank'] == 1 for s in longs)}/{len(longs)} no tempo; "
              f"{sum(s['timbre_rank'] == 1 for s in longs)}/{len(longs)} pelo timbre (espectro médio); "
              f"{sum(s['rank'] == 1 or s['timbre_rank'] == 1 for s in longs)}/{len(longs)} por um dos dois")
        for s in segs:
            flag = "ok " if s["rank"] == 1 else "!! "
            print(f"     {flag}{s['start'] / 60:5.1f} min  {s['track']:9s} {s['dur']:6.1f}s  nível {s['level_db']:6.1f} dB  "
                  f"correlação {s['score']:.3f} x {s['other_best']:.3f} ({s['other_name']})  janelas {s['win_ok']}/{s['windows']}  "
                  + "atrasos " + " ".join(f"{x:.0f}" for x in s["lags"]) + " s"
                  + f"  timbre: {s['timbre_rank']}º" + ("" if s["timbre_rank"] == 1 else f" ({s['timbre_best']})"))
        print(f"   efeitos: {fx_heard}/{len(fx)} subiram o nível; {fx_top3}/{len(fx)} com o efeito certo entre os 3 mais parecidos")
        by = {}
        for e in fx:
            d = by.setdefault(e["name"], [0, 0, 0, 0, 0])
            d[0] += 1; d[2] += e["ok"]
            if not e["overlap"]:
                d[3] += 1; d[1] += e["rank"] == 1; d[4] += e["rank"] <= 3
        print("     efeito          vezes  subiu o nível   sozinho (sem outro efeito junto): 1º lugar / entre os 3")
        for n, (c, r1, ok, alone, top3) in sorted(by.items()):
            print(f"     {n:15s} {c:4d}   {ok:3d}/{c:<3d}        {r1:3d}/{alone:<3d} / {top3:3d}/{alone:<3d}")
        print(f"   pico máximo {r['peak_max_db']:.1f} dBFS; amostras no limite (clipping): {r['clipped_samples']} "
              f"em {r['clipped_frames']} capturas; buracos de silêncio com música: {len(r['silent_holes_with_music'])}")
        print(f"   maior intervalo entre capturas: {r['longest_capture_gap_s']:.1f} s")


if __name__ == "__main__":
    main()
