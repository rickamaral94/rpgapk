#!/usr/bin/env python3
"""
Gera a música e os efeitos sonoros ORIGINAIS do jogo, por síntese (numpy), e grava em OGG Vorbis com o ffmpeg.

Uso:  python3 tools/audio/generate-audio.py app/src/main/assets/audio [filtro]

Nada aqui vem de gravações ou músicas de terceiros: cada som é calculado a partir de ondas simples
(senoides, ruído, cordas dedilhadas por Karplus-Strong), com melodias compostas neste arquivo.
As trilhas são loops: duram um número inteiro de compassos e a cauda do eco é dobrada de volta no começo.
"""
import math
import os
import subprocess
import sys
import tempfile
import wave

import numpy as np

SR = 22050          # 22 kHz (suficiente para um celular e deixa o APK leve); mono, menos a trilha de terror (estéreo)
RNG = np.random.default_rng(20261213)


# ----------------------------------------------------------------------------------------------- utilidades
def midi(n):
    return 440.0 * 2 ** ((n - 69) / 12)


NOTE = {"C": 0, "C#": 1, "Db": 1, "D": 2, "D#": 3, "Eb": 3, "E": 4, "F": 5, "F#": 6, "Gb": 6, "G": 7, "G#": 8, "Ab": 8,
        "A": 9, "A#": 10, "Bb": 10, "B": 11}


def n(name):
    """'D4' -> número MIDI."""
    p, o = (name[:-1], int(name[-1]))
    return 12 * (o + 1) + NOTE[p]


def t(sec):
    return np.arange(int(sec * SR)) / SR


def env_adsr(length, a=0.01, d=0.1, s=0.7, r=0.2):
    N = length
    e = np.ones(N) * s
    ai, di, ri = int(a * SR), int(d * SR), int(r * SR)
    ai = min(ai, N); di = min(di, max(0, N - ai)); ri = min(ri, N)
    if ai > 0: e[:ai] = np.linspace(0, 1, ai, endpoint=False)
    if di > 0: e[ai:ai + di] = np.linspace(1, s, di, endpoint=False)
    if ri > 0: e[N - ri:] *= np.linspace(1, 0, ri)
    return e


def fft_filter(x, lo=None, hi=None, soft=0.15):
    """Filtro passa-faixa suave no domínio da frequência (rápido e sem scipy)."""
    X = np.fft.rfft(x)
    f = np.fft.rfftfreq(len(x), 1 / SR)
    g = np.ones_like(f)
    if lo:
        g *= 1 / (1 + (lo / np.maximum(f, 1e-3)) ** (2 / soft * 0.15 * 4))
    if hi:
        g *= 1 / (1 + (f / hi) ** (2 / soft * 0.15 * 4))
    return np.fft.irfft(X * g, len(x))


def fft_conv(x, h):
    L = len(x) + len(h) - 1
    nfft = 1 << (L - 1).bit_length()
    y = np.fft.irfft(np.fft.rfft(x, nfft) * np.fft.rfft(h, nfft), nfft)[:L]
    return y


def reverb_ir(sec=2.0, damp=3000, decay=3.0):
    tt = t(sec)
    ir = RNG.standard_normal(len(tt)) * np.exp(-decay * tt)
    ir = fft_filter(ir, hi=damp)
    ir[0] = 0
    return ir / np.sqrt(np.sum(ir ** 2))


def add(buf, sig, at):
    i = int(at * SR)
    if i >= len(buf): return
    j = min(len(buf), i + len(sig))
    buf[i:j] += sig[:j - i]


def normalize(x, peak=0.8):
    m = np.max(np.abs(x)) or 1.0
    return x / m * peak


def soft_limit(x, drive=1.2):
    return np.tanh(x * drive) / np.tanh(drive)


# ----------------------------------------------------------------------------------------------- instrumentos
def pluck(f, dur, bright=0.5, decay=0.996):
    """Corda dedilhada (alaúde/harpa) por Karplus-Strong, vetorizado por período."""
    N = max(2, int(SR / f))
    total = int(dur * SR)
    burst = RNG.uniform(-1, 1, N)
    burst = bright * burst + (1 - bright) * np.convolve(burst, np.ones(4) / 4, mode="same")
    out = np.zeros(total + N)
    out[:N] = burst
    pos = N
    prev = burst
    while pos < total + N:
        nxt = decay * 0.5 * (prev + np.roll(prev, 1))
        k = min(N, total + N - pos)
        out[pos:pos + k] = nxt[:k]
        prev = nxt
        pos += N
    y = out[:total]
    y *= env_adsr(total, 0.002, 0.05, 1.0, min(0.08, dur / 3))
    return y


def flute(f, dur, vib=5.2, breath=0.06):
    tt = t(dur)
    vibamt = np.clip((tt - 0.18) / 0.3, 0, 1) * 0.006
    ph = 2 * np.pi * np.cumsum(f * (1 + vibamt * np.sin(2 * np.pi * vib * tt))) / SR
    y = np.sin(ph) + 0.22 * np.sin(2 * ph) + 0.07 * np.sin(3 * ph)
    nz = fft_filter(RNG.standard_normal(len(tt)), lo=f * 0.8, hi=f * 4) * breath
    y = (y + nz) * env_adsr(len(tt), 0.07, 0.1, 0.85, min(0.12, dur / 3))
    return y * 0.5


def pad(freqs, dur, harm=6, detune=0.004, a=0.8, r=1.0, bright=1.0):
    tt = t(dur)
    y = np.zeros(len(tt))
    for f in freqs:
        for d in (-detune, 0, detune):
            for h in range(1, harm + 1):
                amp = (1 / h) * (bright ** (h - 1))
                y += amp * np.sin(2 * np.pi * f * (1 + d) * h * tt + RNG.uniform(0, 6.28))
    y *= env_adsr(len(tt), a, 0.2, 0.9, r)
    return y / (len(freqs) * 3 * 2.5)


def organ(freqs, dur, a=0.15, r=0.6):
    tt = t(dur)
    y = np.zeros(len(tt))
    for f in freqs:
        for h, amp in ((0.5, 0.5), (1, 1.0), (2, 0.6), (3, 0.3), (4, 0.25), (6, 0.1)):
            y += amp * np.sin(2 * np.pi * f * h * tt)
    trem = 1 + 0.04 * np.sin(2 * np.pi * 5.5 * tt)
    return y * trem * env_adsr(len(tt), a, 0.1, 0.9, r) / (len(freqs) * 2.8)


def choir(freqs, dur, vowel=(700, 1150), a=1.0, r=1.2):
    tt = t(dur)
    y = np.zeros(len(tt))
    for f in freqs:
        for voice in range(4):
            det = 1 + RNG.uniform(-0.006, 0.006)
            vib = 1 + 0.005 * np.sin(2 * np.pi * (4.5 + voice * 0.3) * tt + voice)
            ph = 2 * np.pi * np.cumsum(f * det * vib) / SR
            for h in range(1, 14):
                fh = f * h
                amp = (np.exp(-((fh - vowel[0]) / 220) ** 2) + 0.7 * np.exp(-((fh - vowel[1]) / 300) ** 2) + 0.25 / h)
                y += amp * np.sin(h * ph)
    return y * env_adsr(len(tt), a, 0.3, 0.9, r) / (len(freqs) * 12)


def bell(f, dur, amp=1.0):
    tt = t(dur)
    y = np.zeros(len(tt))
    for ratio, a, d in ((1, 1, 1.2), (2.76, 0.5, 2.2), (5.4, 0.25, 3.5), (8.93, 0.12, 5), (0.5, 0.3, 0.9)):
        y += a * np.sin(2 * np.pi * f * ratio * tt) * np.exp(-d * tt)
    y *= env_adsr(len(tt), 0.002, 0.01, 1, 0.05)
    return y * amp * 0.4


def brass(f, dur, a=0.04, r=0.12):
    tt = t(dur)
    br = np.clip(tt / 0.08, 0, 1)
    y = np.zeros(len(tt))
    for h in range(1, 12):
        y += (1 / h ** 1.1) * (0.3 + 0.7 * br ** (h / 3)) * np.sin(2 * np.pi * f * h * tt)
    return y * env_adsr(len(tt), a, 0.08, 0.75, r) * 0.35


def drum(f0=90, dur=0.5, noise=0.25, drop=2.5):
    tt = t(dur)
    f = f0 * (1 + drop * np.exp(-tt * 30))
    ph = 2 * np.pi * np.cumsum(f) / SR
    y = np.sin(ph) * np.exp(-tt * 7)
    nz = fft_filter(RNG.standard_normal(len(tt)), lo=200, hi=3000) * np.exp(-tt * 40) * noise
    return (y + nz) * 0.9


def tamb(dur=0.18, level=0.25):
    tt = t(dur)
    nz = fft_filter(RNG.standard_normal(len(tt)), lo=5000, hi=10000)
    jingle = np.sin(2 * np.pi * 6200 * tt) * 0.3 + np.sin(2 * np.pi * 7900 * tt) * 0.2
    return (nz + jingle) * np.exp(-tt * 25) * level


def noise_bed(sec, lo, hi, level, swell=None):
    nz = fft_filter(RNG.standard_normal(int(sec * SR)), lo=lo, hi=hi)
    nz = nz / (np.std(nz) or 1) * level
    if swell:
        tt = t(sec)
        nz *= 0.6 + 0.4 * np.sin(2 * np.pi * tt / swell) ** 2
    return nz


# ----------------------------------------------------------------------------------------------- loops
def finish_loop(dry, loop_len, wet=0.25, ir=None, peak=0.62):
    """Aplica eco, dobra a cauda sobre o começo (loop sem emenda) e normaliza."""
    ir = reverb_ir() if ir is None else ir
    rev = fft_conv(dry, ir)
    y = np.zeros(int(loop_len * SR))
    mix = dry * (1 - wet) + rev[:len(dry)] * wet
    full = np.concatenate([mix, rev[len(dry):] * wet])
    L = len(y)
    for k in range(0, len(full), L):
        seg = full[k:k + L]
        y[:len(seg)] += seg
    # todas as trilhas com o mesmo volume médio (RMS), com um limitador suave para os picos
    y = y / (np.sqrt(np.mean(y ** 2)) or 1) * 0.16
    y = soft_limit(y / 0.8, 1.0) * 0.8
    return y


def song(bpm, beats_per_bar, bars):
    beat = 60 / bpm
    return beat, beat * beats_per_bar * bars


def m_taverna():
    beat, L = song(116, 3, 24)
    buf = np.zeros(int((L + 3) * SR))
    # D dórico: progressão Dm - C - Dm - Am ... em compasso ternário (jiga lenta)
    chords = [("D3", "A3", "D4", "F4"), ("C3", "G3", "C4", "E4"), ("D3", "A3", "D4", "F4"), ("A2", "E3", "A3", "C4"),
              ("Bb2", "F3", "Bb3", "D4"), ("C3", "G3", "C4", "E4"), ("D3", "A3", "D4", "F4"), ("A2", "E3", "A3", "C#4")]
    melody = [
        ["D5", "E5", "F5"], ["E5", "D5", "C5"], ["D5", "A4", "D5"], ["E5", "-", "C5"],
        ["D5", "F5", "G5"], ["E5", "C5", "G4"], ["A4", "D5", "F5"], ["E5", "-", "-"],
        ["A5", "G5", "F5"], ["G5", "F5", "E5"], ["F5", "E5", "D5"], ["C5", "E5", "A4"],
        ["Bb4", "D5", "F5"], ["E5", "C5", "E5"], ["D5", "-", "A4"], ["D5", "-", "-"],
    ]
    for bar in range(24):
        ch = chords[bar % 8]
        b0 = bar * 3 * beat
        add(buf, pluck(midi(n(ch[0])), beat * 2.5, 0.3, 0.995) * 0.55, b0)              # baixo
        for k, nm in enumerate(ch[1:]):                                                   # rasgueado no tempo 2 e 3
            add(buf, pluck(midi(n(nm)), beat * 1.2, 0.6) * 0.22, b0 + beat + k * 0.012)
            add(buf, pluck(midi(n(nm)), beat * 1.0, 0.6) * 0.18, b0 + 2 * beat + k * 0.012)
        add(buf, drum(110, 0.3, 0.15) * 0.35, b0)
        add(buf, tamb(0.15, 0.22), b0 + beat)
        add(buf, tamb(0.15, 0.16), b0 + 2 * beat)
        if bar >= 4 and bar < 20:
            mel = melody[(bar - 4) % 16]
            for k, nm in enumerate(mel):
                if nm == "-": continue
                hold = 1
                while k + hold < 3 and mel[k + hold] == "-": hold += 1
                add(buf, flute(midi(n(nm)), beat * hold * 0.95) * 0.55, b0 + k * beat)
        else:
            mel = melody[bar % 16]
            for k, nm in enumerate(mel):
                if nm != "-": add(buf, pluck(midi(n(nm)), beat * 1.4, 0.7) * 0.35, b0 + k * beat)
    return finish_loop(buf, L, wet=0.18, ir=reverb_ir(1.2, 4000, 4))


def m_vila():
    beat, L = song(84, 4, 16)
    buf = np.zeros(int((L + 4) * SR))
    # G mixolídio, calmo: G - F - C - G
    prog = [("G2", "D3", "G3", "B3"), ("F2", "C3", "F3", "A3"), ("C3", "G3", "C4", "E4"), ("G2", "D3", "G3", "B3")]
    mel = ["B4", "D5", "C5", "A4", "G4", "-", "A4", "B4", "C5", "E5", "D5", "C5", "B4", "-", "-", "-",
           "D5", "E5", "F5", "E5", "D5", "C5", "A4", "-", "B4", "C5", "D5", "B4", "G4", "-", "-", "-"]
    for bar in range(16):
        ch = prog[bar % 4]
        b0 = bar * 4 * beat
        add(buf, pad([midi(n(x)) for x in ch[1:]], beat * 4.3, harm=4, a=0.6, r=0.8, bright=0.6) * 0.5, b0)
        for k in range(8):                                                                # harpa em colcheias
            nm = [ch[0], ch[1], ch[2], ch[3], ch[2], ch[1], ch[2], ch[3]][k]
            add(buf, pluck(midi(n(nm)) * 2, beat * 1.2, 0.4, 0.997) * 0.2, b0 + k * beat / 2)
        if bar >= 4:
            for k in range(4):
                nm = mel[((bar - 4) * 4 + k) % len(mel)]
                if nm == "-": continue
                hold = 1
                idx = ((bar - 4) * 4 + k)
                while k + hold < 4 and mel[(idx + hold) % len(mel)] == "-": hold += 1
                add(buf, flute(midi(n(nm)), beat * hold * 0.97) * 0.5, b0 + k * beat)
    return finish_loop(buf, L, wet=0.3)


def m_floresta():
    beat, L = song(70, 4, 12)
    buf = np.zeros(int((L + 4) * SR))
    buf[:int(L * SR)] += noise_bed(L, 200, 1500, 0.035, swell=7)                          # vento nas folhas
    prog = [("E3", "B3", "G4"), ("C3", "G3", "E4"), ("D3", "A3", "F#4"), ("B2", "F#3", "D4")]
    for bar in range(12):
        ch = prog[bar % 4]
        b0 = bar * 4 * beat
        add(buf, pad([midi(n(x)) for x in ch], beat * 4.5, harm=3, a=1.2, r=1.5, bright=0.5) * 0.5, b0)
        for k in (0, 3, 5):
            nm = ["E5", "B4", "G5", "F#5", "D5", "A4"][(bar + k) % 6]
            add(buf, pluck(midi(n(nm)), beat * 2, 0.3, 0.998) * 0.16, b0 + k * beat / 2 + 0.03)
        if bar % 3 == 1:                                                                    # pássaros
            for j in range(3):
                tt = t(0.09)
                f = 3200 + 900 * np.sin(np.linspace(0, math.pi, len(tt)))
                chirp = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.hanning(len(tt)) * 0.08
                add(buf, chirp, b0 + 1.3 + j * 0.13)
    return finish_loop(buf, L, wet=0.35)


def m_caverna():
    beat, L = song(60, 4, 10)
    buf = np.zeros(int((L + 5) * SR))
    tt = t(L)
    drone = (np.sin(2 * np.pi * midi(n("D2")) * tt) + 0.5 * np.sin(2 * np.pi * midi(n("A2")) * tt * 1.001)
             + 0.25 * np.sin(2 * np.pi * midi(n("D3")) * tt * 0.999))
    drone *= 0.12 * (0.7 + 0.3 * np.sin(2 * np.pi * tt / L * 2) ** 2)
    buf[:len(tt)] += drone
    buf[:len(tt)] += noise_bed(L, 80, 600, 0.04, swell=L / 3)
    for k in range(18):                                                                     # gotas d'água
        at = RNG.uniform(0, L - 0.5)
        f = RNG.uniform(900, 1700)
        d = t(0.25)
        drip = np.sin(2 * np.pi * np.cumsum(f * (1 + 0.6 * np.exp(-d * 40))) / SR) * np.exp(-d * 22) * 0.12
        add(buf, drip, at)
    for k, nm in enumerate(["D5", "Eb5", "A4", "C5", "Bb4"]):                                # sinos distantes, desafinados
        add(buf, bell(midi(n(nm)), 4) * 0.18, 1.0 + k * L / 5)
    return finish_loop(buf, L, wet=0.5, ir=reverb_ir(3.5, 2000, 1.6))


def m_castelo():
    beat, L = song(66, 4, 12)
    buf = np.zeros(int((L + 4) * SR))
    # Lá menor nobre: Am - F - C - G - Am - Dm - E - E
    prog = [("A2", "E3", "A3", "C4"), ("F2", "C3", "F3", "A3"), ("C3", "G3", "C4", "E4"), ("G2", "D3", "G3", "B3"),
            ("A2", "E3", "A3", "C4"), ("D3", "A3", "D4", "F4"), ("E3", "B3", "E4", "G#4"), ("E3", "B3", "E4", "G#4")]
    mel = ["E5", "C5", "A4", "B4", "C5", "D5", "E5", "G5", "F5", "E5", "D5", "C5", "B4", "-", "-", "-"]
    for bar in range(12):
        ch = prog[bar % 8]
        b0 = bar * 4 * beat
        add(buf, organ([midi(n(x)) for x in ch], beat * 4.1) * 0.55, b0)
        add(buf, drum(55, 1.2, 0.1, 1.2) * 0.45, b0)
        if bar % 2 == 1: add(buf, drum(55, 1.0, 0.1, 1.2) * 0.3, b0 + 2 * beat)
        if 4 <= bar < 12:
            for k in range(2):
                nm = mel[((bar - 4) * 2 + k) % len(mel)]
                if nm != "-": add(buf, brass(midi(n(nm)), beat * 1.9) * 0.45, b0 + k * 2 * beat)
    return finish_loop(buf, L, wet=0.35, ir=reverb_ir(2.8, 2500, 2.0))


def m_mar():
    beat, L = song(64, 4, 12)
    buf = np.zeros(int((L + 4) * SR))
    buf[:int(L * SR)] += noise_bed(L, 150, 2500, 0.07, swell=6.0)                          # ondas
    prog = [("D3", "A3", "F4"), ("Bb2", "F3", "D4"), ("F3", "C4", "A4"), ("C3", "G3", "E4")]
    for bar in range(12):
        ch = prog[bar % 4]
        b0 = bar * 4 * beat
        add(buf, pad([midi(n(x)) for x in ch], beat * 4.6, harm=3, a=1.5, r=1.5, bright=0.5) * 0.55, b0)
        if bar % 2 == 0: add(buf, bell(midi(n(["A5", "F5", "D5", "E5"][bar // 2 % 4])), 3.5) * 0.15, b0 + beat)
    return finish_loop(buf, L, wet=0.4)


def m_tensao():
    beat, L = song(72, 4, 8)
    buf = np.zeros(int((L + 4) * SR))
    tt = t(L)
    buf[:len(tt)] += 0.07 * (np.sin(2 * np.pi * midi(n("C2")) * tt) + 0.6 * np.sin(2 * np.pi * midi(n("F#2")) * tt))
    trem = (0.5 + 0.5 * np.sin(2 * np.pi * 7 * tt)) * 0.035
    buf[:len(tt)] += trem * (np.sin(2 * np.pi * midi(n("G5")) * tt) + np.sin(2 * np.pi * midi(n("Ab5")) * tt))
    for bar in range(8):
        b0 = bar * 4 * beat
        for k in (0, 0.35):                                                                  # batida de coração
            add(buf, drum(48, 0.5, 0.05, 0.8) * 0.5, b0 + k)
            add(buf, drum(48, 0.5, 0.05, 0.8) * 0.5, b0 + 2 * beat + k)
    return finish_loop(buf, L, wet=0.35, ir=reverb_ir(2.5, 2000, 2.0))


def m_combate():
    beat, L = song(138, 4, 16)
    buf = np.zeros(int((L + 3) * SR))
    roots = ["D2", "D2", "Bb1", "C2", "D2", "D2", "F2", "A1"]
    for bar in range(16):
        b0 = bar * 4 * beat
        r = midi(n(roots[bar % 8]))
        for k in range(8):                                                                   # baixo ostinato em colcheias
            f = r * (2 if k in (3, 6) else 1)
            add(buf, fft_filter(pluck(f, beat * 0.45, 0.15, 0.992), hi=900) * 0.9, b0 + k * beat / 2)
        add(buf, drum(70, 0.5, 0.3, 2.0) * 0.8, b0)                                          # tambores de guerra
        add(buf, drum(70, 0.5, 0.3, 2.0) * 0.55, b0 + 1.5 * beat)
        add(buf, drum(95, 0.35, 0.5, 2.0) * 0.6, b0 + 2 * beat)
        add(buf, drum(70, 0.5, 0.3, 2.0) * 0.55, b0 + 3 * beat)
        add(buf, drum(120, 0.25, 0.6, 2.0) * 0.4, b0 + 3.5 * beat)
        for k in range(4): add(buf, tamb(0.08, 0.05), b0 + k * beat + beat / 2)
        if bar >= 4:                                                                          # metais
            stab = {0: ("D4", "F4", "A4"), 2: ("Bb3", "D4", "F4"), 3: ("C4", "E4", "G4"), 6: ("F4", "A4", "C5"), 7: ("E4", "A4", "C#5")}
            if bar % 8 in stab:
                for nm in stab[bar % 8]: add(buf, brass(midi(n(nm)), beat * 1.6) * 0.32, b0)
            if bar % 2 == 1:
                for k, nm in enumerate(["A4", "G4", "F4", "E4"]): add(buf, brass(midi(n(nm)), beat * 0.45) * 0.3, b0 + 2 * beat + k * beat / 2)
    return finish_loop(buf, L, wet=0.15, ir=reverb_ir(1.5, 3500, 3))


def m_chefe():
    beat, L = song(92, 4, 12)
    buf = np.zeros(int((L + 4) * SR))
    prog = [("C3", "G3", "Eb4"), ("Ab2", "Eb3", "C4"), ("Db3", "Ab3", "F4"), ("G2", "D3", "B3")]
    for bar in range(12):
        b0 = bar * 4 * beat
        ch = prog[bar % 4]
        add(buf, choir([midi(n(x)) for x in ch], beat * 4.2, vowel=(600, 1000), a=0.5, r=0.8) * 0.9, b0)
        add(buf, drum(45, 1.2, 0.2, 1.5) * 0.9, b0)
        add(buf, drum(45, 1.2, 0.2, 1.5) * 0.6, b0 + 1.5 * beat)
        add(buf, drum(60, 0.8, 0.4, 1.5) * 0.7, b0 + 2 * beat)
        add(buf, drum(45, 1.2, 0.2, 1.5) * 0.6, b0 + 3 * beat)
        add(buf, pluck(midi(n(ch[0])) / 2, beat * 3.5, 0.5, 0.997) * 0.5, b0)
        if bar >= 4 and bar % 2 == 0:
            for k, nm in enumerate(["C5", "D5", "Eb5", "G5"]): add(buf, brass(midi(n(nm)), beat * 0.9) * 0.3, b0 + k * beat)
    return finish_loop(buf, L, wet=0.3, ir=reverb_ir(3.0, 2500, 1.8))


def m_final():
    beat, L = song(70, 4, 12)
    buf = np.zeros(int((L + 5) * SR))
    prog = [("F2", "C3", "A3", "C4"), ("D2", "A2", "F3", "A3"), ("Bb2", "F3", "D4", "F4"), ("C3", "G3", "E4", "G4")]
    mel = ["A4", "C5", "F5", "E5", "D5", "C5", "A4", "-", "Bb4", "D5", "F5", "A5", "G5", "-", "-", "-"]
    for bar in range(12):
        b0 = bar * 4 * beat
        ch = prog[bar % 4]
        add(buf, pad([midi(n(x)) for x in ch], beat * 4.4, harm=5, a=0.8, r=1.2, bright=0.6) * 0.55, b0)
        for k in range(4): add(buf, pluck(midi(n(ch[k % 4])) * 2, beat * 2, 0.35, 0.998) * 0.18, b0 + k * beat)
        if bar >= 2:
            for k in range(2):
                nm = mel[((bar - 2) * 2 + k) % len(mel)]
                if nm != "-": add(buf, flute(midi(n(nm)), beat * 1.9) * 0.5, b0 + k * 2 * beat)
    return finish_loop(buf, L, wet=0.4)


MUSIC = {
    "taverna": m_taverna, "vila": m_vila, "floresta": m_floresta, "caverna": m_caverna, "castelo": m_castelo,
    "mar": m_mar, "tensao": m_tensao, "combate": m_combate, "chefe": m_chefe, "final": m_final,
}


# ----------------------------------------------------------------------------------------------- efeitos
def fx_finish(y, peak=0.9, wet=0.12):
    y = np.concatenate([y, np.zeros(int(0.3 * SR))])
    rev = fft_conv(y, reverb_ir(0.6, 5000, 7))[:len(y)]
    y = y * (1 - wet) + rev * wet
    tail = np.ones(len(y)); f = int(0.05 * SR); tail[-f:] = np.linspace(1, 0, f)
    return normalize(y * tail, peak)


def click(f=2500, dur=0.04, level=1.0):
    tt = t(dur)
    nz = fft_filter(RNG.standard_normal(len(tt)), lo=f * 0.5, hi=f * 2) * np.exp(-tt * 140)
    ping = np.sin(2 * np.pi * f * 1.7 * tt) * np.exp(-tt * 90) * 0.5
    return (nz + ping) * level


def sfx_dado():
    """Um d20 de resina quicando na mesa de madeira até parar."""
    buf = np.zeros(int(1.1 * SR))
    at, gap, lvl = 0.0, 0.11, 1.0
    for k in range(9):
        add(buf, click(RNG.uniform(1800, 3200), 0.05, lvl), at)
        add(buf, drum(180, 0.06, 0.4, 0.5) * 0.25 * lvl, at)
        at += gap; gap *= 0.8; lvl *= 0.78
    for k in range(5):                                                                     # rolando no fim
        add(buf, click(RNG.uniform(2500, 3500), 0.02, 0.15), at + k * 0.03)
    return fx_finish(buf, 0.85)


def sfx_sucesso():
    buf = np.zeros(int(0.9 * SR))
    add(buf, bell(midi(n("E6")), 0.8) * 0.6, 0)
    add(buf, bell(midi(n("B6")), 0.8) * 0.6, 0.09)
    return fx_finish(buf, 0.6, 0.25)


def sfx_falha():
    buf = np.zeros(int(0.8 * SR))
    add(buf, pluck(midi(n("D3")), 0.5, 0.2) * 0.7, 0)
    add(buf, pluck(midi(n("Ab2")), 0.6, 0.2) * 0.7, 0.14)
    return fx_finish(buf, 0.55, 0.2)


def sfx_critico():
    buf = np.zeros(int(1.6 * SR))
    for k, nm in enumerate(["C5", "E5", "G5", "C6", "E6"]):
        add(buf, bell(midi(n(nm)), 1.2) * 0.5, k * 0.06)
    add(buf, brass(midi(n("C5")), 0.7) * 0.5, 0.3)
    add(buf, brass(midi(n("G5")), 0.7) * 0.4, 0.3)
    sh = noise_bed(1.2, 6000, 10000, 0.05) * np.exp(-t(1.2) * 2.5)
    add(buf, sh, 0.25)
    return fx_finish(buf, 0.85, 0.3)


def sfx_desastre():
    buf = np.zeros(int(1.2 * SR))
    tt = t(0.9)
    f = 220 * np.exp(-tt * 1.6)
    wah = np.sin(2 * np.pi * np.cumsum(f) / SR) * env_adsr(len(tt), 0.02, 0.1, 0.8, 0.3)
    wah += 0.5 * np.sin(2 * 2 * np.pi * np.cumsum(f) / SR) * env_adsr(len(tt), 0.02, 0.1, 0.8, 0.3)
    add(buf, wah * 0.5, 0)
    add(buf, drum(60, 0.6, 0.3, 1.0) * 0.8, 0.75)
    return fx_finish(buf, 0.75, 0.2)


def sfx_golpe():
    buf = np.zeros(int(0.7 * SR))
    tt = t(0.12)
    sw = fft_filter(RNG.standard_normal(len(tt)), lo=800, hi=5000) * np.hanning(len(tt)) * 0.5
    add(buf, sw, 0)
    add(buf, drum(85, 0.35, 0.8, 1.5) * 0.9, 0.1)
    for ratio in (1, 2.4, 3.9):                                                             # anel metálico
        tr = t(0.5)
        add(buf, np.sin(2 * np.pi * 1450 * ratio * tr) * np.exp(-tr * 9) * 0.12, 0.1)
    return fx_finish(buf, 0.85)


def sfx_flecha():
    buf = np.zeros(int(0.7 * SR))
    tt = t(0.3)
    nz = RNG.standard_normal(len(tt))
    sweep = fft_filter(nz, lo=1500, hi=7000) * np.hanning(len(tt)) ** 2 * 0.6
    add(buf, sweep, 0)
    add(buf, drum(160, 0.15, 0.6, 1.0) * 0.6, 0.28)
    add(buf, pluck(180, 0.3, 0.4, 0.98) * 0.3, 0.28)
    return fx_finish(buf, 0.8)


def sfx_magia():
    buf = np.zeros(int(1.3 * SR))
    tt = t(0.9)
    f = 300 * np.exp(tt * 2.2)
    sweep = np.sin(2 * np.pi * np.cumsum(f) / SR) * env_adsr(len(tt), 0.05, 0.2, 0.7, 0.3) * 0.3
    add(buf, sweep, 0)
    for k in range(12):
        add(buf, bell(RNG.uniform(1800, 4200), 0.4) * 0.12, 0.1 + k * 0.06)
    add(buf, noise_bed(0.5, 200, 2000, 0.25) * np.exp(-t(0.5) * 6), 0.8)                     # o estalo do raio
    return fx_finish(buf, 0.8, 0.3)


def sfx_cura():
    buf = np.zeros(int(1.3 * SR))
    for k, nm in enumerate(["G5", "B5", "D6", "G6"]):
        add(buf, pluck(midi(n(nm)), 0.9, 0.3, 0.998) * 0.4, k * 0.09)
        add(buf, bell(midi(n(nm)), 0.9) * 0.15, k * 0.09)
    return fx_finish(buf, 0.6, 0.35)


def sfx_dano():
    buf = np.zeros(int(0.6 * SR))
    add(buf, drum(70, 0.4, 0.9, 1.0) * 0.9, 0)
    tt = t(0.25)
    grunt = fft_filter(RNG.standard_normal(len(tt)), lo=150, hi=700) * np.hanning(len(tt)) * 0.5
    add(buf, grunt, 0.03)
    return fx_finish(buf, 0.75)


def sfx_nivel():
    buf = np.zeros(int(2.0 * SR))
    for k, nm in enumerate(["C5", "E5", "G5"]):
        add(buf, brass(midi(n(nm)), 0.22) * 0.5, k * 0.15)
    for nm in ("C5", "E5", "G5", "C6"):
        add(buf, brass(midi(n(nm)), 1.0) * 0.35, 0.48)
    add(buf, drum(80, 0.8, 0.2, 1.0) * 0.5, 0.48)
    return fx_finish(buf, 0.8, 0.3)


def sfx_moeda():
    buf = np.zeros(int(0.7 * SR))
    for k, f in enumerate((3950, 5200, 4400)):
        tr = t(0.35)
        y = (np.sin(2 * np.pi * f * tr) + 0.6 * np.sin(2 * np.pi * f * 1.5 * tr)) * np.exp(-tr * 14) * 0.3
        add(buf, y, k * 0.08)
    return fx_finish(buf, 0.55)


def sfx_inicio_combate():
    buf = np.zeros(int(1.8 * SR))
    for k in range(10):
        add(buf, drum(80, 0.3, 0.5, 2.0) * (0.3 + k * 0.05), k * 0.07)
    add(buf, brass(midi(n("D4")), 1.0) * 0.55, 0.7)
    add(buf, brass(midi(n("A4")), 1.0) * 0.45, 0.7)
    add(buf, drum(55, 1.0, 0.3, 1.5), 0.7)
    return fx_finish(buf, 0.85, 0.25)


def sfx_vitoria():
    buf = np.zeros(int(2.6 * SR))
    notes = [("G4", 0, 0.18), ("C5", 0.18, 0.18), ("E5", 0.36, 0.18), ("G5", 0.54, 0.5), ("E5", 1.04, 0.18), ("G5", 1.22, 1.0)]
    for nm, at, d in notes:
        add(buf, brass(midi(n(nm)), d) * 0.5, at)
    for nm in ("C4", "E4", "G4"):
        add(buf, organ([midi(n(nm))], 1.2) * 0.4, 1.22)
    add(buf, drum(60, 0.8, 0.2, 1.0) * 0.6, 1.22)
    return fx_finish(buf, 0.8, 0.3)


def sfx_derrota():
    buf = np.zeros(int(2.6 * SR))
    for nm in ("D3", "F3", "A3"):
        add(buf, organ([midi(n(nm))], 2.0, 0.3, 1.0) * 0.4, 0)
    add(buf, flute(midi(n("A4")), 0.6) * 0.4, 0.2)
    add(buf, flute(midi(n("F4")), 0.6) * 0.4, 0.8)
    add(buf, flute(midi(n("D4")), 1.2) * 0.4, 1.4)
    return fx_finish(buf, 0.6, 0.4)


def sfx_pagina():
    tt = t(0.25)
    nz = fft_filter(RNG.standard_normal(len(tt)), lo=1500, hi=8000) * np.sin(np.linspace(0, math.pi, len(tt))) ** 3 * 0.4
    return fx_finish(nz, 0.35, 0.05)


SFX = {
    "dado": sfx_dado, "sucesso": sfx_sucesso, "falha": sfx_falha, "critico": sfx_critico, "desastre": sfx_desastre,
    "golpe": sfx_golpe, "flecha": sfx_flecha, "magia": sfx_magia, "cura": sfx_cura, "dano": sfx_dano, "nivel": sfx_nivel,
    "moeda": sfx_moeda, "inicio_combate": sfx_inicio_combate, "vitoria": sfx_vitoria, "derrota": sfx_derrota, "pagina": sfx_pagina,
}


# ----------------------------------------------------------------------------------------------- terror (1926)
# Trilhas e efeitos de "O Que Sonha Sob o Sal". Cada função ressemeia o gerador aleatório, para que o resultado
# seja o mesmo gerando tudo ou só uma trilha.
def seeded(k):
    def deco(fn):
        def run():
            global RNG
            RNG = np.random.default_rng(1926_0000 + k)
            return fn()
        run.__name__ = fn.__name__
        return run
    return deco


def drone(freqs, sec, level=0.1, beat=0.13, harm=4, lp=None):
    """Bordão: senoides levemente desafinadas entre si (batimento lento) com poucos harmônicos."""
    tt = t(sec)
    y = np.zeros(len(tt))
    for f in freqs:
        for d in (-beat, beat):
            for h in range(1, harm + 1):
                y += (1 / h ** 1.4) * np.sin(2 * np.pi * (f + d) * h * tt + RNG.uniform(0, 6.28))
    y = y / (len(freqs) * 2 * 1.6) * level
    return fft_filter(y, hi=lp) if lp else y


def glide(f0, f1, sec, level=0.3, harm=3, a=0.4, r=0.6, curve=1.0):
    """Nota que escorrega de f0 a f1 (gemido, canto de baleia, sirene distante)."""
    tt = t(sec)
    u = (tt / sec) ** curve
    f = f0 * (f1 / f0) ** u
    ph = 2 * np.pi * np.cumsum(f) / SR
    y = sum((1 / h ** 1.5) * np.sin(h * ph) for h in range(1, harm + 1))
    return y * env_adsr(len(tt), a, 0.1, 0.9, r) * level


def musicbox(f, dur=1.2, amp=1.0, detune=0.0):
    """Lâmina de caixinha de música: ataque metálico curto e parciais inarmônicos."""
    tt = t(dur)
    f = f * (1 + detune)
    y = (np.sin(2 * np.pi * f * tt) * np.exp(-3.2 * tt) + 0.35 * np.sin(2 * np.pi * f * 3.9 * tt) * np.exp(-9 * tt)
         + 0.18 * np.sin(2 * np.pi * f * 6.8 * tt) * np.exp(-16 * tt))
    return y * env_adsr(len(tt), 0.001, 0.02, 1, 0.05) * amp * 0.35


def piano_far(f, dur=2.5, amp=1.0):
    """Piano velho e longe: corda de Karplus-Strong escura, com um segundo coro desafinado."""
    y = pluck(f, dur, 0.25, 0.9985) + 0.6 * pluck(f * 1.006, dur, 0.2, 0.9985)
    return fft_filter(y, hi=2200) * amp * 0.6


def whisper(sec, level=0.3):
    """Sussurro sem palavras: ruído passado por formantes de vogais que mudam a cada sílaba."""
    N = int(sec * SR)
    y = np.zeros(N)
    pos = 0
    vowels = [(300, 2300), (700, 1200), (400, 800), (500, 1700), (350, 2000)]
    while pos < N:
        L = int(RNG.uniform(0.08, 0.22) * SR)
        f1, f2 = vowels[RNG.integers(len(vowels))]
        nz = RNG.standard_normal(L)
        syl = fft_filter(nz, lo=f1 * 0.7, hi=f1 * 1.5) + 0.7 * fft_filter(nz, lo=f2 * 0.8, hi=f2 * 1.3) + 0.5 * fft_filter(nz, lo=4000, hi=8000)
        env = np.sin(np.linspace(0, math.pi, L)) ** 1.5 * RNG.uniform(0.4, 1.0)
        k = min(L, N - pos)
        y[pos:pos + k] += (syl * env)[:k]
        pos += L + int(RNG.uniform(0.0, 0.25) * SR) * (RNG.random() < 0.4)
    return y / (np.std(y) or 1) * level * 0.25


def heartbeat(bpm=60, sec=4.0, level=0.8):
    y = np.zeros(int(sec * SR) + SR)
    beat = 60 / bpm
    k = 0.0
    while k < sec:
        add(y, fft_filter(drum(42, 0.35, 0.02, 0.6), hi=180) * level, k)
        add(y, fft_filter(drum(38, 0.3, 0.02, 0.5), hi=160) * level * 0.65, k + 0.28)
        k += beat
    return y[:int(sec * SR)]


def clank(f=180, dur=1.4, level=0.6):
    """Porta de ferro ou cano batendo: parciais inarmônicos graves e ruído metálico."""
    tt = t(dur)
    y = np.zeros(len(tt))
    for ratio, a, d in ((1, 1, 3), (1.47, 0.7, 4), (2.31, 0.5, 6), (3.9, 0.3, 9), (5.2, 0.2, 12)):
        y += a * np.sin(2 * np.pi * f * ratio * tt) * np.exp(-d * tt)
    y += fft_filter(RNG.standard_normal(len(tt)), lo=800, hi=5000) * np.exp(-tt * 30) * 0.6
    return y * level * 0.35


def reverse(y):
    return y[::-1].copy()


# --- estéreo: as trilhas e alguns efeitos de terror usam os dois canais (no fone, o som anda de um ouvido ao outro)
def pan(y, p=0.0):
    """Mono -> estéreo com potência constante; p de -1 (esquerda) a 1 (direita)."""
    a = (np.clip(p, -1, 1) + 1) * math.pi / 4
    return np.stack([y * np.cos(a), y * np.sin(a)], axis=1)


def pan_path(y, ps):
    """Pan que anda: ps é a lista de posições, interpoladas ao longo do som."""
    u = np.linspace(0, 1, len(y))
    p = np.interp(u, np.linspace(0, 1, len(ps)), ps)
    return pan(y, p)


def stbuf(sec):
    return np.zeros((int(sec * SR), 2))


def sadd(buf, sig, at, p=0.0):
    if sig.ndim == 1:
        sig = pan(sig, p)
    i = int(at * SR)
    if i >= len(buf): return
    j = min(len(buf), i + len(sig))
    buf[i:j] += sig[:j - i]


def both(fn):
    """Mesma ideia nos dois canais, mas gerada duas vezes (fases e ruídos diferentes): som largo, que envolve."""
    return np.stack([fn(), fn()], axis=1)


def finish_loop_st(dry, loop_len, wet=0.4, ir=(3.0, 2500, 1.6), rms=0.14, peak=0.8):
    """finish_loop em estéreo: um eco diferente em cada canal (abre o espaço), mesma dobra da cauda e mesmo volume médio."""
    L = int(loop_len * SR)
    out = np.zeros((L, 2))
    for c in range(2):
        d = dry[:, c]
        rev = fft_conv(d, reverb_ir(*ir))
        mix = d * (1 - wet) + rev[:len(d)] * wet
        full = np.concatenate([mix, rev[len(d):] * wet])
        for k in range(0, len(full), L):
            seg = full[k:k + L]
            out[:len(seg), c] += seg
    out = out / (np.sqrt(np.mean(out ** 2)) or 1) * rms
    out = soft_limit(out / 0.85, 1.0) * 0.85
    return out * min(1.0, peak / (np.max(np.abs(out)) or 1))      # folga para o Vorbis: o OGG decodificado não passa de 1


def fx_finish_st(y, peak=0.9, wet=0.15, ir=(0.9, 4000, 5)):
    y = np.concatenate([y, np.zeros((int(0.3 * SR), 2))])
    out = np.zeros_like(y)
    for c in range(2):
        rev = fft_conv(y[:, c], reverb_ir(*ir))[:len(y)]
        out[:, c] = y[:, c] * (1 - wet) + rev * wet
    f = int(0.05 * SR)
    out[-f:] *= np.linspace(1, 0, f)[:, None]
    return normalize(out, peak)


# --- instrumentos de terror
def strings(freqs, dur, a=1.5, r=1.5, gliss=1.0, trem=0.0, bright=0.6, voices=3, vib=0.004, level=1.0):
    """Naipe de cordas arcadas (dente de serra com vibrato), com glissando até gliss× a nota e trêmolo opcional."""
    tt = t(dur)
    y = np.zeros(len(tt))
    for f in freqs:
        for v in range(voices):
            det = 1 + RNG.uniform(-0.005, 0.005)
            fc = f * det * (1 + vib * np.sin(2 * np.pi * RNG.uniform(4.6, 5.8) * tt + RNG.uniform(0, 6.28)))
            if gliss != 1.0:
                fc = fc * gliss ** ((tt / dur) ** 1.4)
            ph = 2 * np.pi * np.cumsum(fc) / SR + RNG.uniform(0, 6.28)
            top = f * max(1.0, gliss)
            for h in range(1, 12):
                if top * h > SR * 0.45: break
                y += (bright ** (h - 1)) / h * np.sin(h * ph)
    y /= len(freqs) * voices * 1.6
    bow = fft_filter(RNG.standard_normal(len(tt)), lo=2500, hi=8000) * 0.03 * bright
    y = y + bow
    if trem:
        y *= 1 - trem * (0.5 + 0.5 * np.sin(2 * np.pi * 12.5 * tt))
    return y * env_adsr(len(tt), a, 0.2, 0.9, r) * level


def cluster(center, width_semis, count, dur, **kw):
    """Aglomerado de notas a quartos de tom em volta de uma nota (o 'enxame' de cordas do cinema de terror)."""
    fs = [center * 2 ** ((-width_semis / 2 + width_semis * k / max(1, count - 1)) / 12) for k in range(count)]
    return strings(fs, dur, voices=2, **kw)


def waterphone(f, dur, level=0.5):
    """Metal arcado com água dentro: parciais inarmônicos que ondulam de afinação, entra e sai devagar."""
    tt = t(dur)
    wob = 1 + 0.022 * np.sin(2 * np.pi * 0.31 * tt + RNG.uniform(0, 6)) + 0.009 * np.sin(2 * np.pi * 1.7 * tt)
    y = np.zeros(len(tt))
    for ratio, amp in ((1, 1.0), (2.32, 0.7), (4.25, 0.5), (6.63, 0.3), (9.1, 0.18)):
        if f * ratio > SR * 0.45: break
        y += amp * np.sin(2 * np.pi * np.cumsum(f * ratio * wob) / SR + RNG.uniform(0, 6))
    y += fft_filter(RNG.standard_normal(len(tt)), lo=f * 3, hi=f * 6) * 0.08
    env = np.sin(np.pi * np.clip(tt / dur, 0, 1)) ** 1.2
    return y * env * level * 0.3


def child_voice(f, dur, vowel=(340, 850), level=1.0, sharp=0.0):
    """Voz de criança cantarolando de boca fechada: fundamental aguda, formantes de 'u', sopro e um vibrato que tarda."""
    tt = t(dur)
    vib = 1 + 0.011 * np.sin(2 * np.pi * 5.6 * tt) * np.clip(tt / 0.35, 0, 1)
    fc = f * (1 + sharp) * vib * (1 + 0.006 * np.sin(2 * np.pi * 0.7 * tt))
    ph = 2 * np.pi * np.cumsum(fc) / SR
    y = np.zeros(len(tt))
    for h in range(1, 14):
        fh = f * h
        if fh > SR * 0.45: break
        y += (np.exp(-((fh - vowel[0]) / 160) ** 2) + 0.5 * np.exp(-((fh - vowel[1]) / 260) ** 2) + 0.12 / h) * np.sin(h * ph)
    air = fft_filter(RNG.standard_normal(len(tt)), lo=vowel[0] * 0.8, hi=vowel[1] * 2.5) * 0.06
    return (y * 0.5 + air) * env_adsr(len(tt), 0.07, 0.1, 0.85, min(0.25, dur / 3)) * level


def child_cantiga(beat, notes=None, transpose=0.75, stretch=1.0, level=0.5, sloppy=0.0):
    """A cantiga do Breu cantarolada por uma criança: mono, para ser posta longe e de lado."""
    notes = CANTIGA if notes is None else notes
    out = np.zeros(int((len(notes) * beat * stretch + 2) * SR))
    for i, nm in enumerate(notes):
        if nm == "-": continue
        dur = beat * stretch * (1.9 if i + 1 < len(notes) and notes[i + 1] == "-" else 0.95)
        sharp = sloppy * math.sin(i * 1.7)
        add(out, child_voice(midi(n(nm)) * transpose, dur, level=level, sharp=sharp), i * beat * stretch)
    return out


def breath(sec=2.6, level=0.6):
    """Respiração bem perto do ouvido: inspira, segura, solta."""
    y = np.zeros(int(sec * SR))
    nz = RNG.standard_normal(len(y))
    tt = t(sec)
    inh = np.interp(tt, [0, 0.15, 0.8, 1.0], [0, 1, 0.8, 0])
    exh = np.interp(tt, [1.25, 1.35, 2.1, 2.5], [0, 1, 0.5, 0])
    y = fft_filter(nz, lo=900, hi=4200) * inh * 0.8 + fft_filter(nz, lo=250, hi=1600) * exh
    return y / (np.std(y) or 1) * level * 0.25


def scream(level=1.0, sec=1.6, f0=380):
    """Grito ao longe, atrás de paredes: vogal 'a' que sobe e quebra, abafada."""
    tt = t(sec)
    f = f0 * (1 + 0.8 * np.sin(np.pi * np.clip(tt / (sec * 0.8), 0, 1)) ** 0.7) * (1 + 0.02 * np.sin(2 * np.pi * 6 * tt))
    ph = 2 * np.pi * np.cumsum(f) / SR
    y = np.zeros(len(tt))
    for h in range(1, 16):
        amp = np.exp(-((f * h - 900) / 260) ** 2) + 0.6 * np.exp(-((f * h - 1400) / 300) ** 2) + 0.15 / h
        y += amp * np.sin(h * ph)
    y += fft_filter(RNG.standard_normal(len(tt)), lo=800, hi=3000) * 0.25
    return fft_filter(y, hi=1600) * env_adsr(len(tt), 0.08, 0.2, 0.8, 0.5) * level * 0.25


def creak(sec=1.6, level=1.0, slow=1.0):
    """Madeira que range (porta, cadeira de rodas, casco de barco)."""
    N = int(sec * SR)
    y = np.zeros(N)
    pos = 0.0
    i = 0
    while pos < sec - 0.01:
        rate = (140 + 90 * math.sin(i * 0.03) - 60 * (pos / sec)) / slow
        add(y, np.exp(-np.arange(int(0.004 * SR)) / (0.0008 * SR)) * RNG.uniform(0.6, 1.0), pos)
        pos += 1 / max(25, rate) * RNG.uniform(0.85, 1.15)
        i += 1
    y = fft_filter(y, lo=300, hi=3500)
    body = fft_conv(y, np.sin(2 * np.pi * 420 * t(0.03)) * np.exp(-t(0.03) * 120))[:N]
    return (y + body * 0.3) * np.sin(np.linspace(0, math.pi, N)) ** 0.3 * level


def knock(level=0.6):
    """Uma batida em madeira."""
    return fft_filter(drum(170, 0.18, 0.7, 0.4), lo=120, hi=2600) * level


def knocks(count=3, gap=0.42, level=0.6):
    y = np.zeros(int((count * gap + 0.4) * SR))
    for k in range(count):
        add(y, knock(level * RNG.uniform(0.8, 1.0)), k * gap * RNG.uniform(0.95, 1.05))
    return y


def sub(sec, f=38.0, level=0.3, period=7.0):
    """Grave que se sente mais do que se ouve (no fone), respirando devagar; o segundo harmônico aparece no alto-falante."""
    tt = t(sec)
    am = 0.55 + 0.45 * np.sin(2 * np.pi * tt / period) ** 2
    return (np.sin(2 * np.pi * f * tt) + 0.35 * np.sin(2 * np.pi * 2 * f * tt + 1.0)) * am * level


def screech(sec=1.6, level=1.0):
    """Cordas agudas raspando perto do cavalete: o 'susto' dos filmes."""
    fs = [midi(n(x)) for x in ("C6", "C#6", "D6", "Eb6", "F#6")]
    y = strings(fs, sec, a=0.01, r=sec * 0.7, trem=0.4, bright=0.85, voices=2, vib=0.012)
    y += fft_filter(RNG.standard_normal(len(y)), lo=3000, hi=9000) * 0.15 * np.exp(-t(sec) * 2.5)
    return y * level


# ----------------------------------------------------------------------------------------------- trilhas de terror
@seeded(1)
def m_nevoa():
    """A vila na neblina: bordão e vento que envolvem, buzina de nevoeiro, um piano que erra a nota,
    metal que geme e, longe, uma criança cantarolando a cantiga."""
    L = 84.0
    buf = stbuf(L + 6)
    N = int(L * SR)
    buf[:N] += both(lambda: drone([midi(n("D2")), midi(n("A2"))], L, 0.5, beat=0.09, lp=900))
    buf[:N, 0] += noise_bed(L, 200, 1400, 0.05, swell=7.0)
    buf[:N, 1] += noise_bed(L, 200, 1400, 0.05, swell=9.5)
    beat = 60 / 56
    for at in (2.0, 44.0):                                                                    # buzina de nevoeiro
        sadd(buf, fft_filter(glide(midi(n("D2")), midi(n("C#2")), beat * 9, 0.35, harm=6, a=1.5, r=2.5), hi=500), at, -0.3)
    phrase = ["D4", "F4", "E4", "-", "D4", "A3", "Bb3", "-", "A3", "-", "G#3", "-"]
    for i, nm in enumerate(phrase * 2):
        if nm == "-": continue
        det = 0.0 if (i % 7) else 0.035                                                        # uma nota sempre desafinada
        sadd(buf, piano_far(midi(n(nm)) * (1 + det), beat * 3, 0.45), 8 + beat * 2 * i, 0.3)
    sadd(buf, waterphone(midi(n("D3")), 7.0, 0.5), 33.0, 0.65)
    sadd(buf, waterphone(midi(n("Ab2")), 8.0, 0.45), 70.0, -0.6)
    sadd(buf, bell(midi(n("A3")), 5, 0.25) * 0.5, 40.0, 0.1)
    child = fft_filter(child_cantiga(60 / 84, CANTIGA[:12], level=0.5, sloppy=0.006), lo=250, hi=2600)
    sadd(buf, pan_path(child * 0.55, [-0.85, -0.6]), 54.0)                                      # longe, à esquerda
    sadd(buf, knocks(3, 0.45, 0.35), 78.5, 0.85)
    return finish_loop_st(buf, L, wet=0.55, ir=(3.5, 1800, 1.4))


CANTIGA = ["E5", "G5", "A5", "-", "A5", "G5", "E5", "D5", "E5", "-", "C5", "D5", "E5", "D5", "B4", "-",
           "A4", "C5", "E5", "-", "D5", "C5", "B4", "G4", "A4", "-", "-", "-", "B4", "C5", "A4", "-"]


@seeded(2)
def m_caixa_musica():
    """A cantiga do Breu três vezes: na caixinha; com uma criança cantando junto, atrasada; e a corda acabando,
    a melodia afundando e falhando até a catraca dar corda de novo (e o loop recomeça)."""
    beat = 60 / 84
    pos = 1.0
    plan = []                                                                                 # (instante, nota, desafino, volume)
    for rep in range(3):
        for i, nm in enumerate(CANTIGA):
            u = i / len(CANTIGA)
            if rep < 2:
                step = beat
                drift = 0.012 * math.sin(i * 0.7) + (0.03 if i in (13, 27) else 0)
                vol = 0.9
            else:                                                                             # a corda acabando
                step = beat * (1 + 0.9 * u ** 1.6)
                drift = 0.012 * math.sin(i * 0.7) - 0.05 * u ** 1.5
                vol = 0.9 * (1 - 0.5 * u)
                if u > 0.6 and i % 3 == 1: nm = "-"                                            # lâminas que não tocam mais
            plan.append((pos, nm, drift, vol, rep))
            pos += step
    L = pos + 2.5
    buf = stbuf(L + 4)
    for at, nm, drift, vol, rep in plan:
        if nm == "-": continue
        sadd(buf, musicbox(midi(n(nm)), 1.6, vol, drift), at, -0.1)
    # segunda vez: a criança canta junto, um pouco atrasada e à direita
    start2 = plan[len(CANTIGA)][0]
    child = fft_filter(child_cantiga(beat, level=0.45, sloppy=0.01), lo=220, hi=3000)
    sadd(buf, pan_path(child * 0.6, [0.55, 0.75]), start2 + 0.12)
    # catraca da corda no fim (leva de volta ao começo do loop)
    for k in range(9):
        sadd(buf, click(1800 + 300 * (k % 2), 0.03, 1.0) * 0.25, L - 2.2 + k * 0.2, -0.1)
    N = int(L * SR)
    buf[:N] += both(lambda: drone([midi(n("A2"))], L, 0.16, beat=0.05, lp=400))
    buf[:N, 0] += noise_bed(L, 2000, 8000, 0.007)                                                # chiado
    buf[:N, 1] += noise_bed(L, 2000, 8000, 0.007)
    for k in range(int(L / (beat * 2))):                                                       # relógio da sala
        sadd(buf, click(2900, 0.025, 1.0) * 0.035, k * beat * 2, -0.7)
    return finish_loop_st(buf, L, wet=0.45, ir=(2.5, 2500, 2.0))


@seeded(3)
def m_orgao():
    """Órgão da matriz: acordes lentos que nunca resolvem; por baixo, cordas que se aglomeram; um coro que sussurra."""
    beat = 60 / 48
    bars = 16
    L = bars * 4 * beat
    buf = stbuf(L + 7)
    prog = [("D3", "A3", "D4", "Eb4"), ("Bb2", "F3", "D4", "E4"), ("G2", "D3", "Bb3", "C#4"), ("A2", "E3", "G3", "Bb3")]
    for bar in range(bars):
        ch = prog[bar % 4]
        sadd(buf, organ([midi(n(x)) for x in ch], beat * 4.3, a=0.6, r=1.2) * 0.8, bar * 4 * beat, 0.0)
        sadd(buf, organ([midi(n(ch[0])) / 2], beat * 4.3, a=0.8, r=1.2) * 0.5, bar * 4 * beat, 0.0)
    sadd(buf, choir([midi(n("D4")), midi(n("Ab4"))], beat * 8, vowel=(450, 800), a=3, r=3) * 0.35, 4 * 4 * beat, 0.2)
    cl_l = cluster(midi(n("D2")), 2.0, 5, beat * 4 * 4, a=8, r=4, bright=0.5, level=0.55)
    cl_r = cluster(midi(n("D2")), 2.0, 5, beat * 4 * 4, a=8, r=4, bright=0.5, level=0.55)
    sadd(buf, np.stack([cl_l, cl_r], axis=1), 9 * 4 * beat)
    sadd(buf, pan_path(whisper(4.5, 0.7), [-0.9, 0.9]), 13 * 4 * beat)
    return finish_loop_st(buf, L, wet=0.55, ir=(4.5, 2200, 1.1))


@seeded(4)
def m_sussurros():
    """Vozes sem palavras que andam em volta de quem escuta, respiração no ouvido, um vidro que canta e o coração."""
    L = 92.0
    buf = stbuf(L + 5)
    N = int(L * SR)
    buf[:N] += both(lambda: drone([midi(n("C2")), midi(n("F#2"))], L, 0.32, beat=0.2, lp=600))
    tt = t(L)
    buf[:N, 0] += np.sin(2 * np.pi * midi(n("B5")) * tt) * (0.5 + 0.5 * np.sin(2 * np.pi * tt / 9.0)) * 0.022
    buf[:N, 1] += np.sin(2 * np.pi * midi(n("C6")) * tt) * (0.5 + 0.5 * np.cos(2 * np.pi * tt / 7.0)) * 0.02
    buf[:N] += pan(sub(L, 36, 0.12, 9.0), 0)
    for k in range(14):                                                                        # sussurros que dão a volta
        p0 = RNG.uniform(-1, 1)
        sadd(buf, pan_path(whisper(RNG.uniform(1.5, 3.2), 0.5) * RNG.uniform(0.5, 1.0), [p0, -p0 * 0.6, p0 * 0.3]), RNG.uniform(0, L - 4))
    for at, side in ((17.0, -0.95), (49.0, 0.95), (76.0, -0.9)):                               # respiração colada no ouvido
        sadd(buf, breath(2.6, 0.9), at, side)
    beat = 60 / 52
    for bar in range(0, int(L / (4 * beat)), 2):
        sadd(buf, heartbeat(52, 4 * beat, 0.45), bar * 4 * beat, 0)
    return finish_loop_st(buf, L, wet=0.5, ir=(3.0, 3000, 1.6), peak=0.7)   # sussurros: o Vorbis exagera os picos do ruído


@seeded(5)
def m_asilo():
    """O asilo: relógio, lâmpada zumbindo, uma valsa no piano do refeitório (que na volta sai desafinada),
    uma cadeira de rodas que passa, batidas numa porta e um grito lá no fundo do corredor."""
    beat = 60 / 66
    bars = 32
    L = bars * 3 * beat
    buf = stbuf(L + 5)
    N = int(L * SR)
    tt = t(L)
    hum = sum((1 / h) * np.sin(2 * np.pi * 60 * h * tt) for h in (1, 2, 3, 5)) * 0.012
    buf[:N] += pan(hum, 0.15)
    for k in range(int(L / beat)):
        sadd(buf, click(3200 if k % 2 else 2600, 0.03, 1.0) * 0.08, k * beat, -0.35 if k % 2 else -0.25)
    waltz = ["A3", "C4", "E4", "B3", "D4", "F4", "G#3", "B3", "E4", "A3", "C4", "E4"]
    mel = ["E5", "-", "D5", "C5", "-", "B4", "A4", "-", "G#4", "A4", "-", "-", "C5", "-", "B4", "A4", "-", "G#4", "F4", "-", "E4", "E4", "-", "-"]
    for bar in range(bars):
        b0 = bar * 3 * beat
        ch = waltz[(bar % 4) * 3:(bar % 4) * 3 + 3]
        out = 1.0 if bar < 16 else 1 + 0.02 * math.sin(bar)                                    # na volta, desafinado
        sadd(buf, piano_far(midi(n(ch[0])) / 2 * out, beat * 1.5, 0.45), b0, -0.05)
        sadd(buf, piano_far(midi(n(ch[1])) * out, beat, 0.25), b0 + beat, 0.05)
        sadd(buf, piano_far(midi(n(ch[2])) * out, beat, 0.25), b0 + 2 * beat, 0.05)
        if 4 <= bar < 12 or 20 <= bar < 28:
            for k in range(3):
                nm = mel[((bar % 16 - 4) * 3 + k) % len(mel)]
                if nm != "-": sadd(buf, piano_far(midi(n(nm)) * (0.97 if bar in (9, 25, 26) else 1.0), beat * 1.4, 0.4), b0 + k * beat, 0.1)
    sadd(buf, clank(150, 2.0, 0.8), 10 * 3 * beat + 0.4, -0.6)
    sadd(buf, pan_path(creak(3.5, 0.35, slow=1.6), [-0.9, 0.9]), 40.0)                         # cadeira de rodas
    sadd(buf, knocks(3, 0.5, 0.4), 58.0, 0.8)
    sadd(buf, fft_filter(scream(0.6), hi=1200), 70.0, 0.7)                                     # grito no fim do corredor
    return finish_loop_st(buf, L, wet=0.42, ir=(3.0, 2500, 1.6))


@seeded(6)
def m_pesadelo():
    """Pesadelo: uma escada que desce sem fim (em cada ouvido num passo), enxames de cordas que escorregam,
    aglomerados que crescem ao contrário e cortam no seco, batidas fora do tempo, vozes."""
    L = 64.0
    buf = stbuf(L + 5)
    N = int(L * SR)
    tt = t(L)
    for c, period in ((0, L / 2), (1, L / 2 * 1.0)):
        base = 55.0 * (1.0 if c == 0 else 1.012)
        y = np.zeros(len(tt))
        for o in range(6):
            u = ((o + 1 - (tt % period) / period) % 6) / 6.0
            f = base * 2 ** (u * 6)
            w = np.exp(-((u - 0.5) / 0.2) ** 2)
            y += w * np.sin(2 * np.pi * np.cumsum(f) / SR)
        buf[:N, c] += y * 0.05
    beat = 60 / 70
    for bar in (1, 3, 5, 7, 11, 15):                                                          # crescendos ao contrário
        cl = sum(pad([midi(n(x))], beat * 3, harm=5, a=0.01, r=2.5, bright=0.7) for x in ("C4", "C#4", "D4", "F#4"))
        sadd(buf, reverse(cl) * 0.9, bar * 4 * beat, RNG.uniform(-0.5, 0.5))
    down = np.stack([cluster(midi(n("A4")), 3, 7, 9.0, a=2, r=2, gliss=0.5, level=0.5),
                     cluster(midi(n("A4")), 3, 7, 9.0, a=2, r=2, gliss=0.48, level=0.5)], axis=1)
    sadd(buf, down, 18.0)
    up = np.stack([cluster(midi(n("D3")), 4, 7, 8.0, a=3, r=1, gliss=2.2, trem=0.3, level=0.5),
                   cluster(midi(n("D3")), 4, 7, 8.0, a=3, r=1, gliss=2.3, trem=0.3, level=0.5)], axis=1)
    sadd(buf, up, 44.0)
    for k in range(18):                                                                       # batidas fora do tempo
        sadd(buf, drum(55, 0.6, 0.3, 1.2) * RNG.uniform(0.3, 0.7), RNG.uniform(0, L), RNG.uniform(-0.8, 0.8))
    for k in range(4):
        p0 = RNG.choice([-1, 1]) * 0.9
        sadd(buf, pan_path(whisper(2.5, 0.6), [p0, -p0]), RNG.uniform(2, L - 4))
    return finish_loop_st(buf, L, wet=0.45, ir=(2.5, 2500, 1.8))


@seeded(7)
def m_abismo():
    """O fundo: um bordão que respira, cantos de baleia que não são baleias, metal que geme sob a pressão
    e um coro num trítono, muito longe."""
    L = 96.0
    buf = stbuf(L + 7)
    N = int(L * SR)
    tt = t(L)
    breath_ = 0.55 + 0.45 * np.sin(2 * np.pi * tt / (L / 6)) ** 2
    buf[:N] += both(lambda: drone([midi(n("D1")), midi(n("A1")), midi(n("Ab2"))], L, 0.9, beat=0.06, harm=5, lp=350)) * breath_[:, None]
    buf[:N] += pan(sub(L, 32, 0.15, L / 6), 0)
    for k in range(7):
        f0 = RNG.uniform(180, 320)
        g = fft_filter(glide(f0, f0 * RNG.uniform(0.55, 0.75), RNG.uniform(3, 5.5), 0.16, harm=4, a=0.8, r=1.2, curve=0.6), lo=120, hi=1400)
        sadd(buf, pan_path(g, [RNG.uniform(-1, 1), RNG.uniform(-1, 1)]), RNG.uniform(1, L - 7))
    for at, p, f in ((12.0, -0.7, midi(n("F2"))), (47.0, 0.7, midi(n("B1"))), (80.0, 0.0, midi(n("D2")))):
        sadd(buf, waterphone(f, 9.0, 0.55), at, p)
    for at, p in ((30.0, 0.85), (66.0, -0.85)):                                               # casco sob pressão
        sadd(buf, fft_filter(clank(60, 3.0, 0.9), hi=700), at, p)
    sadd(buf, choir([midi(n("D3")), midi(n("Ab3"))], 14.0, vowel=(380, 700), a=4, r=4) * 0.45, 52.0, -0.2)
    buf[:N, 0] += noise_bed(L, 40, 300, 0.05, swell=L / 5)
    buf[:N, 1] += noise_bed(L, 40, 300, 0.05, swell=L / 4)
    return finish_loop_st(buf, L, wet=0.6, ir=(5.0, 1200, 0.9))


@seeded(8)
def m_terror_combate():
    """Combate: ostinato em 7/8, cordas graves raspadas, golpes de metal de um lado e de outro, cordas agudas
    em trêmolo que não param e um grito de metais dissonante."""
    e = 60 / 150
    bars = 16
    L = bars * 7 * e
    buf = stbuf(L + 4)
    roots = ["D2", "D2", "Eb2", "D2", "C2", "C#2", "D2", "Bb1"]
    accents = (0, 2, 4)                                                                       # 2+2+3
    for bar in range(bars):
        b0 = bar * 7 * e
        r = midi(n(roots[bar % 8]))
        for k in range(7):
            f = r * (2 if k == 5 else 1) * (1.06 if k == 6 else 1)
            sadd(buf, fft_filter(pluck(f, e * 0.9, 0.6, 0.99), hi=1200) * (1.0 if k in accents else 0.55), b0 + k * e, -0.2)
        sadd(buf, drum(60, 0.5, 0.3, 2.0) * 0.8, b0, 0)
        sadd(buf, drum(80, 0.4, 0.5, 2.0) * 0.6, b0 + 4 * e, 0.1)
        sadd(buf, clank(220, 0.5, 0.35), b0 + 2 * e, 0.7 if bar % 2 else -0.7)
        if bar % 4 == 3:
            for nm in ("D4", "Eb4", "A4"): sadd(buf, brass(midi(n(nm)), e * 3) * 0.3, b0 + 4 * e, 0.35)
    tr = 12 * 7 * e
    hi_l = cluster(midi(n("D6")), 1.0, 3, tr, a=2.0, r=1.5, trem=0.5, bright=0.7, level=0.25)
    hi_r = cluster(midi(n("D6")), 1.0, 3, tr, a=2.0, r=1.5, trem=0.5, bright=0.7, level=0.25)
    sadd(buf, np.stack([hi_l, hi_r], axis=1), 4 * 7 * e)
    sadd(buf, screech(1.2, 0.5), 8 * 7 * e, 0.0)
    return finish_loop_st(buf, L, wet=0.22, ir=(1.8, 3000, 2.6), rms=0.15)


@seeded(9)
def m_arauto():
    """O Arauto: o coro canta ao contrário, tambores enormes dos dois lados, o sino rachado, metais num trítono
    e cordas que sobem sem parar."""
    beat = 60 / 80
    bars = 16
    L = bars * 4 * beat
    buf = stbuf(L + 6)
    prog = [("D3", "Ab3", "D4"), ("C#3", "G3", "C#4"), ("D3", "Ab3", "F4"), ("Bb2", "E3", "Bb3")]
    for bar in range(bars):
        b0 = bar * 4 * beat
        ch = prog[bar % 4]
        rc = reverse(choir([midi(n(x)) for x in ch], beat * 4, vowel=(500, 900), a=0.05, r=2.5))
        sadd(buf, rc, b0, -0.15)
        sadd(buf, drum(38, 1.4, 0.25, 1.2) * 1.0, b0, -0.4)
        sadd(buf, drum(38, 1.4, 0.25, 1.2) * 0.6, b0 + 1.5 * beat, 0.4)
        sadd(buf, drum(52, 0.9, 0.4, 1.2) * 0.8, b0 + 2.5 * beat, 0.0)
        sadd(buf, drum(38, 1.4, 0.25, 1.2) * 0.5, b0 + 3 * beat, -0.4)
        if bar % 4 == 0: sadd(buf, bell(midi(n("D3")) * 1.013, 4.5, 0.6), b0, 0.2)
        if bar >= 4 and bar % 2 == 1:
            for k, nm in enumerate(["D4", "Ab4", "D5"]): sadd(buf, brass(midi(n(nm)), beat * 1.2) * 0.28, b0 + k * beat, 0.3)
        if bar % 4 == 2:                                                                      # cordas que sobem
            up = cluster(midi(n("D3")), 3, 5, beat * 8, a=2, r=0.6, gliss=2.0, trem=0.25, level=0.4)
            sadd(buf, np.stack([up, np.roll(up, int(0.011 * SR))], axis=1), b0)
    N = int(L * SR)
    buf[:N] += both(lambda: drone([midi(n("D1"))], L, 0.35, beat=0.05, lp=200))
    buf[:N] += pan(sub(L, 36.7, 0.12, 4 * beat * 2), 0)
    return finish_loop_st(buf, L, wet=0.35, ir=(3.0, 2200, 1.6), rms=0.15)


@seeded(10)
def m_fim_terror():
    """Depois: ondas dos dois lados, a cantiga outra vez, mais lenta, uma criança que canta o fim baixinho
    e uma nota que não resolve."""
    beat = 60 / 60
    bars = 18
    L = bars * 4 * beat
    buf = stbuf(L + 6)
    N = int(L * SR)
    buf[:N, 0] += noise_bed(L, 150, 2200, 0.05, swell=6.0)
    buf[:N, 1] += noise_bed(L, 150, 2200, 0.05, swell=7.7)
    prog = [("A2", "E3", "C4"), ("F2", "C3", "A3"), ("D2", "A2", "F3"), ("E2", "B2", "G#3")]
    for bar in range(bars):
        ch = prog[bar % 4]
        sadd(buf, pad([midi(n(x)) for x in ch], beat * 4.5, harm=3, a=1.5, r=1.8, bright=0.45) * 0.5, bar * 4 * beat, 0)
    for i, nm in enumerate(CANTIGA[:28]):
        if nm == "-": continue
        sadd(buf, musicbox(midi(n(nm)), 2.2, 0.7, 0.004 * math.sin(i)), 2 * 4 * beat + i * beat * 1.0, -0.15)
    child = fft_filter(child_cantiga(beat * 1.1, CANTIGA[16:28], level=0.45, sloppy=0.004), lo=220, hi=3000)
    sadd(buf, pan_path(child * 0.5, [0.7, 0.4]), 11 * 4 * beat)
    sadd(buf, waterphone(midi(n("G#2")), 8.0, 0.35), 15 * 4 * beat, -0.5)
    return finish_loop_st(buf, L, wet=0.5, ir=(3.5, 2400, 1.4))


MUSIC.update({
    "nevoa": m_nevoa, "caixa_musica": m_caixa_musica, "orgao": m_orgao, "sussurros": m_sussurros, "asilo": m_asilo,
    "pesadelo": m_pesadelo, "abismo": m_abismo, "terror_combate": m_terror_combate, "arauto": m_arauto, "fim_terror": m_fim_terror,
})


@seeded(101)
def sfx_sussurro():
    """Sussurro que passa de um ouvido para o outro."""
    y = whisper(1.8, 1.0)
    y = y * np.sin(np.linspace(0, math.pi, len(y))) ** 0.5
    return fx_finish_st(pan_path(y, [-0.9, 0.9]), 0.6, 0.35)


@seeded(102)
def sfx_batimento():
    return fx_finish(heartbeat(72, 1.7, 1.0), 0.85, 0.05)


@seeded(103)
def sfx_sino():
    """O sino da matriz, grave e molhado: dois parciais quase iguais batem entre si."""
    tt = t(5.5)
    f = midi(n("A2"))
    y = np.zeros(len(tt))
    for ratio, a, d in ((0.5, 0.6, 0.35), (1, 1, 0.5), (1.19, 0.6, 0.7), (1.5, 0.4, 0.9), (2, 0.45, 1.1), (2.01, 0.3, 1.1), (2.66, 0.25, 1.6), (3.98, 0.12, 2.5)):
        y += a * np.sin(2 * np.pi * f * ratio * tt) * np.exp(-d * tt)
    y += fft_filter(RNG.standard_normal(len(tt)), lo=400, hi=3000) * np.exp(-tt * 40) * 0.4
    return fx_finish(y * env_adsr(len(tt), 0.003, 0.01, 1, 0.3), 0.8, 0.4)


@seeded(104)
def sfx_rangido():
    """Porta que range: atrito que prende e solta, cada vez mais devagar, num corpo de madeira."""
    return fx_finish(creak(1.6), 0.7, 0.2)


@seeded(105)
def sfx_gotejar():
    y = np.zeros(int(1.8 * SR))
    for at in (0.05, 0.62, 0.91, 1.45):
        tt = t(0.12)
        f = RNG.uniform(900, 1400) * (1 + 1.5 * tt / 0.12)
        add(y, np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-tt * 45) * RNG.uniform(0.6, 1.0), at)
    return fx_finish(y, 0.6, 0.45)


@seeded(106)
def sfx_grito():
    """Grito ao longe, atrás de paredes: vogal 'a' que sobe e quebra, abafada e com muito eco."""
    return fx_finish(scream(4.0), 0.55, 0.6)


@seeded(107)
def sfx_trovao():
    tt = t(4.0)
    crack = fft_filter(RNG.standard_normal(len(tt)), lo=600, hi=6000) * np.exp(-tt * 18)
    rumble = fft_filter(RNG.standard_normal(len(tt)), lo=25, hi=220) * np.exp(-tt * 0.9) * (0.6 + 0.4 * np.sin(2 * np.pi * 1.3 * tt) ** 2)
    rumble = rumble / (np.std(rumble) or 1) * 0.35
    crack = crack / (np.std(crack) or 1) * 0.25
    return fx_finish(crack + rumble * env_adsr(len(tt), 0.15, 0.2, 1, 1.5), 0.85, 0.3)


@seeded(108)
def sfx_ondas():
    tt = t(3.2)
    env = np.interp(tt, [0, 0.9, 1.2, 3.2], [0.1, 1.0, 0.7, 0.0])
    wave_ = fft_filter(RNG.standard_normal(len(tt)), lo=120, hi=2600) * env
    fizz = fft_filter(RNG.standard_normal(len(tt)), lo=3000, hi=9000) * np.interp(tt, [0, 1.1, 1.4, 3.2], [0, 0.4, 0.6, 0]) * 0.5
    return fx_finish(wave_ + fizz, 0.6, 0.25)


@seeded(109)
def sfx_respiracao():
    """Alguém respirando colado no seu ouvido esquerdo."""
    return fx_finish_st(pan(breath(2.6, 1.0), -0.92), 0.55, 0.06)


@seeded(110)
def sfx_susto():
    """O susto: cordas agudas raspando, uma pancada de metal, o chão caindo (grave que despenca) e o eco."""
    sec = 2.8
    y = stbuf(sec)
    sc = screech(1.6, 1.0)
    sadd(y, np.stack([sc, np.roll(sc, int(0.013 * SR))], axis=1), 0.0)
    sadd(y, clank(90, 1.6, 1.4), 0.0, 0.0)
    sadd(y, drum(45, 1.2, 0.6, 2.0) * 0.9, 0.0, 0.0)
    tt = t(2.2)
    drop = np.sin(2 * np.pi * np.cumsum(120 * 2 ** (-tt * 1.8)) / SR) * np.exp(-tt * 1.3) * 0.7
    sadd(y, drop, 0.05, 0.0)
    return fx_finish_st(y, 0.92, 0.3, ir=(2.0, 3000, 2.2))


SFX.update({
    "sussurro": sfx_sussurro, "batimento": sfx_batimento, "sino": sfx_sino, "rangido": sfx_rangido,
    "gotejar": sfx_gotejar, "grito": sfx_grito, "trovao": sfx_trovao, "ondas": sfx_ondas,
    "respiracao": sfx_respiracao, "susto": sfx_susto,
})


# ----------------------------------------------------------------------------------------------- saída
def write_ogg(y, path, quality):
    pcm = (np.clip(y, -1, 1) * 32767).astype(np.int16)          # estéreo: (N, 2), intercalado na ordem certa
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
        wav = tmp.name
    with wave.open(wav, "wb") as w:
        w.setnchannels(2 if y.ndim == 2 else 1); w.setsampwidth(2); w.setframerate(SR); w.writeframes(pcm.tobytes())
    subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i", wav, "-c:a", "libvorbis", "-q:a", str(quality),
                    "-metadata", "title=" + os.path.basename(path), "-metadata", "artist=Crônicas da Maré (gerado)", path], check=True)
    os.remove(wav)


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else "app/src/main/assets/audio"
    only = set(sys.argv[2].split(",")) if len(sys.argv) > 2 else None
    os.makedirs(os.path.join(out, "musica"), exist_ok=True)
    os.makedirs(os.path.join(out, "sfx"), exist_ok=True)
    for name, fn in MUSIC.items():
        if only and name not in only: continue
        y = fn()
        write_ogg(y, os.path.join(out, "musica", name + ".ogg"), 3)
        print(f"música {name}: {len(y) / SR:.1f} s, pico {np.max(np.abs(y)):.2f}, RMS {np.sqrt(np.mean(y ** 2)):.3f}")
    for name, fn in SFX.items():
        if only and name not in only: continue
        y = fn()
        write_ogg(y, os.path.join(out, "sfx", name + ".ogg"), 4)
        print(f"efeito {name}: {len(y) / SR:.2f} s, pico {np.max(np.abs(y)):.2f}")


if __name__ == "__main__":
    main()
