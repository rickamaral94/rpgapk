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


@seeded(1)
def m_nevoa():
    """A vila na neblina: bordão grave, vento, nevoeiro de buzina distante e um piano que erra a nota."""
    beat, L = song(56, 4, 12)
    buf = np.zeros(int((L + 5) * SR))
    buf[:int(L * SR)] += drone([midi(n("D2")), midi(n("A2"))], L, 0.5, beat=0.09, lp=900)
    buf[:int(L * SR)] += noise_bed(L, 200, 1400, 0.05, swell=7.0)                               # vento
    for bar in (0, 6):                                                                          # buzina de nevoeiro
        add(buf, fft_filter(glide(midi(n("D2")), midi(n("C#2")), beat * 9, 0.35, harm=6, a=1.5, r=2.5), hi=500), bar * 4 * beat + beat)
    phrase = ["D4", "F4", "E4", "-", "D4", "A3", "Bb3", "-", "A3", "-", "G#3", "-"]
    for i, nm in enumerate(phrase * 2):
        if nm == "-": continue
        det = 0.0 if (i % 7) else 0.035                                                         # uma nota sempre desafinada
        add(buf, piano_far(midi(n(nm)) * (1 + det), beat * 3, 0.5), beat * 2 * i + beat * 0.5)
    add(buf, bell(midi(n("A3")), 5, 0.25) * 0.5, 9 * 4 * beat)
    return finish_loop(buf, L, wet=0.5, ir=reverb_ir(3.5, 1800, 1.4))


CANTIGA = ["E5", "G5", "A5", "-", "A5", "G5", "E5", "D5", "E5", "-", "C5", "D5", "E5", "D5", "B4", "-",
           "A4", "C5", "E5", "-", "D5", "C5", "B4", "G4", "A4", "-", "-", "-", "B4", "C5", "A4", "-"]


@seeded(2)
def m_caixa_musica():
    """A cantiga do Breu numa caixinha de música que vai perdendo a corda e saindo do tom."""
    beat, L = song(84, 4, 8)
    buf = np.zeros(int((L + 4) * SR))
    for i, nm in enumerate(CANTIGA):
        if nm == "-": continue
        at = i * beat
        drift = 0.012 * math.sin(i * 0.7) + (0.03 if i in (13, 27) else 0)                     # mola cansada
        add(buf, musicbox(midi(n(nm)), 1.6, 0.9, drift), at + 0.01 * math.sin(i * 1.3))
        if i % 4 == 0: add(buf, musicbox(midi(n(nm)) / 2, 1.6, 0.45, drift * 0.5), at)
    tt = t(L)
    buf[:len(tt)] += drone([midi(n("A2"))], L, 0.18, beat=0.05, lp=400)
    buf[:len(tt)] += noise_bed(L, 2000, 8000, 0.008)                                            # chiado de disco
    return finish_loop(buf, L, wet=0.45, ir=reverb_ir(2.5, 2500, 2.0))


@seeded(3)
def m_orgao():
    """Órgão da matriz: acordes lentos que nunca resolvem, com a segunda menor sempre presente."""
    beat, L = song(48, 4, 8)
    buf = np.zeros(int((L + 6) * SR))
    prog = [("D3", "A3", "D4", "Eb4"), ("Bb2", "F3", "D4", "E4"), ("G2", "D3", "Bb3", "C#4"), ("A2", "E3", "G3", "Bb3")]
    for bar in range(8):
        ch = prog[bar % 4]
        add(buf, organ([midi(n(x)) for x in ch], beat * 4.3, a=0.6, r=1.2) * 0.8, bar * 4 * beat)
        add(buf, organ([midi(n(ch[0])) / 2], beat * 4.3, a=0.8, r=1.2) * 0.5, bar * 4 * beat)
    add(buf, choir([midi(n("D4")), midi(n("Ab4"))], beat * 8, vowel=(450, 800), a=3, r=3) * 0.35, 4 * 4 * beat)
    return finish_loop(buf, L, wet=0.55, ir=reverb_ir(4.5, 2200, 1.1))


@seeded(4)
def m_sussurros():
    """Vozes sem palavras, um vidro que canta e o coração de quem escuta."""
    beat, L = song(60, 4, 10)
    buf = np.zeros(int((L + 4) * SR))
    tt = t(L)
    buf[:len(tt)] += drone([midi(n("C2")), midi(n("F#2"))], L, 0.35, beat=0.2, lp=600)
    glass = np.sin(2 * np.pi * midi(n("B5")) * tt) * (0.5 + 0.5 * np.sin(2 * np.pi * tt / 9.0)) * 0.025
    glass += np.sin(2 * np.pi * midi(n("C6")) * tt) * (0.5 + 0.5 * np.cos(2 * np.pi * tt / 7.0)) * 0.02
    buf[:len(tt)] += glass
    for k in range(9):
        add(buf, whisper(RNG.uniform(1.5, 3.0), 0.5) * RNG.uniform(0.5, 1.0), RNG.uniform(0, L - 3))
    for bar in range(0, 10, 2):
        add(buf, heartbeat(52, 4 * beat, 0.45), bar * 4 * beat)
    return finish_loop(buf, L, wet=0.5, ir=reverb_ir(3.0, 3000, 1.6))


@seeded(5)
def m_asilo():
    """O asilo: relógio, zumbido de lâmpada, uma valsa no piano do refeitório e uma porta de ferro lá longe."""
    beat, L = song(66, 3, 16)
    buf = np.zeros(int((L + 4) * SR))
    tt = t(L)
    hum = sum((1 / h) * np.sin(2 * np.pi * 60 * h * tt) for h in (1, 2, 3, 5)) * 0.012          # lâmpada
    buf[:len(tt)] += hum
    for k in range(int(L / beat)):
        add(buf, click(3200 if k % 2 else 2600, 0.03, 1.0) * 0.08, k * beat)                    # tique-taque
    waltz = ["A3", "C4", "E4", "B3", "D4", "F4", "G#3", "B3", "E4", "A3", "C4", "E4"]
    mel = ["E5", "-", "D5", "C5", "-", "B4", "A4", "-", "G#4", "A4", "-", "-", "C5", "-", "B4", "A4", "-", "G#4", "F4", "-", "E4", "E4", "-", "-"]
    for bar in range(16):
        b0 = bar * 3 * beat
        ch = waltz[(bar % 4) * 3:(bar % 4) * 3 + 3]
        add(buf, piano_far(midi(n(ch[0])) / 2, beat * 1.5, 0.45), b0)
        add(buf, piano_far(midi(n(ch[1])), beat, 0.25), b0 + beat)
        add(buf, piano_far(midi(n(ch[2])), beat, 0.25), b0 + 2 * beat)
        if 4 <= bar < 12:
            for k in range(3):
                nm = mel[((bar - 4) * 3 + k) % len(mel)]
                if nm != "-": add(buf, piano_far(midi(n(nm)) * (1.0 if bar != 9 else 0.97), beat * 1.4, 0.4), b0 + k * beat)
    add(buf, clank(150, 2.0, 0.8), 10 * 3 * beat + 0.4)
    return finish_loop(buf, L, wet=0.4, ir=reverb_ir(3.0, 2500, 1.6))


@seeded(6)
def m_pesadelo():
    """Pesadelo: uma escada de tons que desce sem fim, aglomerados que crescem ao contrário e cortam no seco."""
    beat, L = song(70, 4, 8)
    buf = np.zeros(int((L + 4) * SR))
    tt = t(L)
    # escala de Shepard descendente: oitavas sobrepostas, pesos em sino no log da frequência
    base = 55.0
    period = L / 2
    y = np.zeros(len(tt))
    for o in range(6):
        u = ((o + 1 - (tt % period) / period * 1.0) % 6) / 6.0
        f = base * 2 ** (u * 6)
        w = np.exp(-((u - 0.5) / 0.2) ** 2)
        y += w * np.sin(2 * np.pi * np.cumsum(f) / SR)
    buf[:len(tt)] += y * 0.05
    for bar in (1, 3, 5, 7):                                                                   # crescendos ao contrário
        cl = sum(pad([midi(n(x))], beat * 3, harm=5, a=0.01, r=2.5, bright=0.7) for x in ("C4", "C#4", "D4", "F#4"))
        add(buf, reverse(cl) * 0.9, bar * 4 * beat)
    for k in range(14):                                                                        # batidas fora do tempo
        add(buf, drum(55, 0.6, 0.3, 1.2) * RNG.uniform(0.3, 0.7), RNG.uniform(0, L))
    add(buf, whisper(2.5, 0.6), 2 * 4 * beat)
    return finish_loop(buf, L, wet=0.45, ir=reverb_ir(2.5, 2500, 1.8))


@seeded(7)
def m_abismo():
    """O fundo: um bordão que respira, cantos de baleia que não são baleias e um coro num trítono."""
    beat, L = song(50, 4, 10)
    buf = np.zeros(int((L + 6) * SR))
    tt = t(L)
    breath = 0.55 + 0.45 * np.sin(2 * np.pi * tt / (L / 5)) ** 2
    buf[:len(tt)] += drone([midi(n("D1")), midi(n("A1")), midi(n("Ab2"))], L, 0.9, beat=0.06, harm=5, lp=350) * breath
    for k in range(5):
        f0 = RNG.uniform(180, 320)
        add(buf, fft_filter(glide(f0, f0 * RNG.uniform(0.55, 0.75), RNG.uniform(3, 5), 0.16, harm=4, a=0.8, r=1.2, curve=0.6), lo=120, hi=1400), RNG.uniform(1, L - 6))
    add(buf, choir([midi(n("D3")), midi(n("Ab3"))], beat * 12, vowel=(380, 700), a=4, r=4) * 0.45, beat * 14)
    buf[:len(tt)] += noise_bed(L, 40, 300, 0.05, swell=L / 5)
    return finish_loop(buf, L, wet=0.6, ir=reverb_ir(5.0, 1200, 0.9))


@seeded(8)
def m_terror_combate():
    """Combate: ostinato em 7/8, cordas graves raspadas, golpes de metal e um grito de metais dissonante."""
    beat, L = song(150, 7, 12)                                                                # 7 colcheias por compasso
    e = beat / 2 * 2                                                                         # uma colcheia = uma "batida" do song()
    buf = np.zeros(int((L + 3) * SR))
    roots = ["D2", "D2", "Eb2", "D2", "C2", "C#2", "D2", "Bb1"]
    accents = (0, 2, 4)                                                                       # 2+2+3
    for bar in range(12):
        b0 = bar * 7 * e
        r = midi(n(roots[bar % 8]))
        for k in range(7):
            f = r * (2 if k == 5 else 1) * (1.06 if k == 6 else 1)
            add(buf, fft_filter(pluck(f, e * 0.9, 0.6, 0.99), hi=1200) * (1.0 if k in accents else 0.55), b0 + k * e)
        add(buf, drum(60, 0.5, 0.3, 2.0) * 0.8, b0)
        add(buf, drum(80, 0.4, 0.5, 2.0) * 0.6, b0 + 4 * e)
        add(buf, clank(220, 0.5, 0.35), b0 + 2 * e)
        if bar % 4 == 3:
            for nm in ("D4", "Eb4", "A4"): add(buf, brass(midi(n(nm)), e * 3) * 0.3, b0 + 4 * e)
        if bar >= 4:
            add(buf, np.sin(2 * np.pi * midi(n("D6")) * t(e * 7)) * 0.02 * (0.5 + 0.5 * np.sin(2 * np.pi * 11 * t(e * 7))), b0)
    return finish_loop(buf, L, wet=0.2, ir=reverb_ir(1.8, 3000, 2.6))


@seeded(9)
def m_arauto():
    """O Rei Afogado: o coro canta ao contrário, tambores enormes, o sino rachado e metais num trítono."""
    beat, L = song(80, 4, 12)
    buf = np.zeros(int((L + 5) * SR))
    prog = [("D3", "Ab3", "D4"), ("C#3", "G3", "C#4"), ("D3", "Ab3", "F4"), ("Bb2", "E3", "Bb3")]
    for bar in range(12):
        b0 = bar * 4 * beat
        ch = prog[bar % 4]
        add(buf, reverse(choir([midi(n(x)) for x in ch], beat * 4, vowel=(500, 900), a=0.05, r=2.5)) * 1.0, b0)
        add(buf, drum(38, 1.4, 0.25, 1.2) * 1.0, b0)
        add(buf, drum(38, 1.4, 0.25, 1.2) * 0.6, b0 + 1.5 * beat)
        add(buf, drum(52, 0.9, 0.4, 1.2) * 0.8, b0 + 2.5 * beat)
        add(buf, drum(38, 1.4, 0.25, 1.2) * 0.5, b0 + 3 * beat)
        if bar % 4 == 0: add(buf, bell(midi(n("D3")) * 1.013, 4.5, 0.6), b0)
        if bar >= 4 and bar % 2 == 1:
            for k, nm in enumerate(["D4", "Ab4", "D5"]): add(buf, brass(midi(n(nm)), beat * 1.2) * 0.28, b0 + k * beat)
    tt = t(L)
    buf[:len(tt)] += drone([midi(n("D1"))], L, 0.35, beat=0.05, lp=200)
    return finish_loop(buf, L, wet=0.35, ir=reverb_ir(3.0, 2200, 1.6))


@seeded(10)
def m_fim_terror():
    """Depois: a cantiga outra vez, mais lenta, sobre ondas, terminando numa nota que não resolve."""
    beat, L = song(60, 4, 10)
    buf = np.zeros(int((L + 5) * SR))
    buf[:int(L * SR)] += noise_bed(L, 150, 2200, 0.05, swell=6.0)
    prog = [("A2", "E3", "C4"), ("F2", "C3", "A3"), ("D2", "A2", "F3"), ("E2", "B2", "G#3")]
    for bar in range(10):
        ch = prog[bar % 4]
        add(buf, pad([midi(n(x)) for x in ch], beat * 4.5, harm=3, a=1.5, r=1.8, bright=0.45) * 0.5, bar * 4 * beat)
    for i, nm in enumerate(CANTIGA[:28]):
        if nm == "-": continue
        add(buf, musicbox(midi(n(nm)), 2.2, 0.7, 0.004 * math.sin(i)), 2 * 4 * beat + i * beat * 1.0)
    return finish_loop(buf, L, wet=0.5, ir=reverb_ir(3.5, 2400, 1.4))


MUSIC.update({
    "nevoa": m_nevoa, "caixa_musica": m_caixa_musica, "orgao": m_orgao, "sussurros": m_sussurros, "asilo": m_asilo,
    "pesadelo": m_pesadelo, "abismo": m_abismo, "terror_combate": m_terror_combate, "arauto": m_arauto, "fim_terror": m_fim_terror,
})


@seeded(101)
def sfx_sussurro():
    y = whisper(1.6, 1.0)
    y = y * np.sin(np.linspace(0, math.pi, len(y))) ** 0.5
    return fx_finish(y, 0.6, 0.35)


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
    sec = 1.6
    N = int(sec * SR)
    y = np.zeros(N)
    pos = 0.0
    i = 0
    while pos < sec - 0.01:
        rate = 140 + 90 * math.sin(i * 0.03) - 60 * (pos / sec)
        add(y, np.exp(-np.arange(int(0.004 * SR)) / (0.0008 * SR)) * RNG.uniform(0.6, 1.0), pos)
        pos += 1 / max(30, rate) * RNG.uniform(0.85, 1.15)
        i += 1
    y = fft_filter(y, lo=300, hi=3500)
    body = fft_conv(y, np.sin(2 * np.pi * 420 * t(0.03)) * np.exp(-t(0.03) * 120))[:N]
    return fx_finish((y + body * 0.3) * np.sin(np.linspace(0, math.pi, N)) ** 0.3, 0.7, 0.2)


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
    tt = t(1.6)
    f = 380 * (1 + 0.8 * np.sin(np.pi * np.clip(tt / 1.3, 0, 1)) ** 0.7) * (1 + 0.02 * np.sin(2 * np.pi * 6 * tt))
    ph = 2 * np.pi * np.cumsum(f) / SR
    y = np.zeros(len(tt))
    for h in range(1, 16):
        amp = np.exp(-((f * h - 900) / 260) ** 2) + 0.6 * np.exp(-((f * h - 1400) / 300) ** 2) + 0.15 / h
        y += amp * np.sin(h * ph)
    y += fft_filter(RNG.standard_normal(len(tt)), lo=800, hi=3000) * 0.25
    y = fft_filter(y, hi=1600) * env_adsr(len(tt), 0.08, 0.2, 0.8, 0.5)
    return fx_finish(y, 0.55, 0.6)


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


SFX.update({
    "sussurro": sfx_sussurro, "batimento": sfx_batimento, "sino": sfx_sino, "rangido": sfx_rangido,
    "gotejar": sfx_gotejar, "grito": sfx_grito, "trovao": sfx_trovao, "ondas": sfx_ondas,
})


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
