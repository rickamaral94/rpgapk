import sys, json
from piper_tts import PiperVoice
v = PiperVoice.load(sys.argv[3]+".onnx", config_path=sys.argv[3]+".json")
with open(sys.argv[1]) as f, open(sys.argv[2], "w") as o:
    for line in f:
        line = line.rstrip("\n")
        if not line: continue
        o.write(json.dumps({"t": line, "p": v.phonemize(line)}, ensure_ascii=False) + "\n")
