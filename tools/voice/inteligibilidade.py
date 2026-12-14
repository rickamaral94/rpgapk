"""Sintetiza frases com uma voz Piper a partir de dois fonetizadores (o do app e o eSpeak do Piper) e transcreve o
áudio com o Whisper, para comparar a inteligibilidade (taxa de erro de palavras). Só para o computador.

uso: python3 inteligibilidade.py amostra_ids.jsonl pasta_das_vozes voz1,voz2 saida.json
"""
import json, re, sys, time, unicodedata, wave
import numpy as np, onnxruntime as ort
from piper_tts import PiperVoice
from piper_tts.phoneme_ids import phonemes_to_ids
from faster_whisper import WhisperModel

ids_path, vdir, voices, out_path = sys.argv[1], sys.argv[2], sys.argv[3].split(","), sys.argv[4]
rows = [json.loads(l) for l in open(ids_path)]
asr = WhisperModel("small", device="cpu", compute_type="int8")

def norm(t):
    t = unicodedata.normalize("NFC", t.lower())
    t = re.sub(r"[^\w\s]", " ", t)
    return t.split()

def wer(ref, hyp):
    d = list(range(len(hyp) + 1))
    for i in range(1, len(ref) + 1):
        prev, d[0] = d[0], i
        for j in range(1, len(hyp) + 1):
            cur = d[j]
            d[j] = min(d[j] + 1, d[j - 1] + 1, prev + (ref[i - 1] != hyp[j - 1]))
            prev = cur
    return d[len(hyp)]

result = {}
for v in voices:
    pv = PiperVoice.load(f"{vdir}/{v}.onnx", config_path=f"{vdir}/{v}.json")
    sess = pv.session; cfg = pv.config
    scales = np.array([cfg.noise_scale, cfg.length_scale, cfg.noise_w_scale], dtype=np.float32)
    def synth(id_lists):
        chunks = []
        for ids in id_lists:
            a = sess.run(None, {"input": np.array([ids], dtype=np.int64),
                                "input_lengths": np.array([len(ids)], dtype=np.int64), "scales": scales})[0].squeeze()
            a = a / max(1e-4, np.abs(a).max())
            chunks += [a, np.zeros(int(cfg.sample_rate * 0.2), dtype=np.float32)]
        return np.concatenate(chunks)
    for who in ("app", "espeak"):
        errs = words = 0; t_syn = 0.0; dur = 0.0; worst = []
        for k, r in enumerate(rows):
            if who == "app": id_lists = r["ids"]
            else: id_lists = [phonemes_to_ids(s, cfg.phoneme_id_map) for s in pv.phonemize(r["t"])]
            t0 = time.time(); audio = synth(id_lists); t_syn += time.time() - t0
            dur += len(audio) / cfg.sample_rate
            if k < 3:
                with wave.open(f"{out_path}.{v}.{who}.{k}.wav", "wb") as w:
                    w.setnchannels(1); w.setsampwidth(2); w.setframerate(cfg.sample_rate)
                    w.writeframes((np.clip(audio, -1, 1) * 32000).astype(np.int16).tobytes())
            seg, _ = asr.transcribe(audio.astype(np.float32) if cfg.sample_rate == 16000 else
                                    np.interp(np.arange(0, len(audio), cfg.sample_rate / 16000), np.arange(len(audio)), audio).astype(np.float32),
                                    language="pt", beam_size=5, condition_on_previous_text=False)
            hyp = " ".join(s.text for s in seg)
            ref = norm(r["t"]); e = wer(ref, norm(hyp))
            errs += e; words += len(ref)
            worst.append((e / max(1, len(ref)), r["t"], hyp, k))
        worst.sort(reverse=True)
        result[f"{v}/{who}"] = {"wer": errs / words, "palavras": words, "rtf": t_syn / dur,
                                "jogo_wer": None, "piores": worst[:8]}
        print(v, who, f"WER {100*errs/words:.1f}%  RTF {t_syn/dur:.3f}", flush=True)
json.dump(result, open(out_path, "w"), ensure_ascii=False, indent=1)
