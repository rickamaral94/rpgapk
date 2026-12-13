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

SR = 22050          # música e efeitos em mono, 22 kHz (suficiente para um celular e deixa o APK leve)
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


# ----------------------------------------------------------------------------------------------- saída
def write_ogg(y, path, quality):
    pcm = (np.clip(y, -1, 1) * 32767).astype(np.int16)
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
        wav = tmp.name
    with wave.open(wav, "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes(pcm.tobytes())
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
