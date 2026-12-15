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
        packed = {i.filename[len('assets/img/'):]: i for i in apk.infolist() if i.filename.startswith('assets/img/') and not i.is_dir()}
        if packed.keys() != {p.name for p in assets.values()}:
            sys.exit(f'Imagens diferentes no pacote: faltam {sorted({p.name for p in assets.values()} - packed.keys())}, sobram {sorted(packed.keys() - {p.name for p in assets.values()})}')
        for path in assets.values():
            if apk.read('assets/img/' + path.name) != path.read_bytes():
                sys.exit(f'Imagem alterada no pacote: {path.name}')
        size = sum(i.compress_size for i in packed.values())
        print(f'{name}: {len(packed)} JPGs conferidos byte a byte ({size / 1048576:.1f} MB no pacote)')
