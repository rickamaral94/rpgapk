"""Compõe a capa da tela inicial (capa_inicio.jpg) a partir das três capas pintadas.

Não desenha nada novo: recorta uma faixa vertical de cada capa (Brisaleira, Coroa, Breu)
e funde as emendas. Rode de novo se alguma capa for trocada.
"""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter

root = Path(__file__).resolve().parents[2]
img = root / 'app/src/main/assets/img'
W, H, FEATHER = 1024, 576, 48
# (imagem, centro horizontal do recorte em pixels da imagem de 1024 × 576)
sources = [('capa_brisaleira', 512), ('cena_castelo', 490), ('capa_breu', 512)]
strip = W // 3
out = Image.new('RGB', (W, H))
for i, (name, cx) in enumerate(sources):
    src = Image.open(img / f'{name}.jpg').convert('RGB')
    assert src.size == (W, H), (name, src.size)
    left = i * strip - (FEATHER if i else 0)
    right = W if i == 2 else (i + 1) * strip + FEATHER
    width = right - left
    x0 = max(0, min(W - width, cx - width // 2))
    piece = src.crop((x0, 0, x0 + width, H))
    mask = Image.new('L', (width, H), 255)
    if i:
        d = ImageDraw.Draw(mask)
        for x in range(2 * FEATHER):
            d.line([(x, 0), (x, H)], fill=int(255 * x / (2 * FEATHER)))
    out.paste(piece, (left, 0), mask)
out.save(img / 'capa_inicio.jpg', 'JPEG', quality=86, optimize=True, progressive=False)
print('capa_inicio.jpg', out.size)
