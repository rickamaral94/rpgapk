"""Confere as imagens distribuídas pelo Android, inclusive em APK sem assinatura."""
from pathlib import Path
from zipfile import ZipFile
import sys

root = Path(__file__).resolve().parents[2]
images = root / 'app/src/main/assets/img'
extras = {'extra_bico', 'npc_ferraz_1919', 'npc_celeste_1919'}
originals = {p.stem for p in (root / 'arte').glob('*/*.png')} - extras
assets = {p.stem: p for p in images.glob('*.jpg')}
missing = originals - assets.keys()
if missing:
    sys.exit(f'Pinturas sem JPG: {sorted(missing)}')
print(f'{len(originals)} pinturas e {len(assets)} imagens de jogo no total')
for name in sys.argv[1:]:
    with ZipFile(name) as apk:
        for path in assets.values():
            if apk.read('assets/img/' + path.name) != path.read_bytes():
                sys.exit(f'Imagem alterada no pacote: {path.name}')
        print(f'{name}: todos os JPGs conferidos')
