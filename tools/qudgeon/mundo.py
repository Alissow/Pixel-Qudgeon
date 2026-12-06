#!/usr/bin/env python3
# Pixel Qudgeon: arte das paredes destrutíveis, do mundo estranho e do corpo (qudgeon/mundo, qudgeon/corpo).
#  - interfaces/qudgeon_mundo.png  ícones 16x16 (8 por linha); índice em IconesQudgeon = MUNDO + célula
#  - sprites/items.png             atadura na linha do Qudgeon, célula QUDGEON+12 (12x11 no topo da célula)
# Usa o mesmo desenho por grades de texto e contorno automático de tools/qudgeon/icones.py.
# Uso: python3 tools/qudgeon/mundo.py  (a partir da raiz do repositório)
from PIL import Image
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
from icones import desenhar  # noqa: E402

ICONES = {
    # 0: Garras Escavadoras - mão com unhas largas como pá, cavando pedra
    0: """
..SSSSSSSSS...
.SsssssssssS..
SsssssssssssS.
SssSssSssSssS.
.SsSssSssSsS..
..eEeeEeeEe...
..eEeeEeeEe...
..eEe.eEe.eE..
...Ee..Ee..E..
...E...E...E..
..............
.dg...dg..gd..
dggd.dggddggd.
""",
}

ATADURA = """
....eeee....
..eeEEEEee..
.eEEeeeeEEe.
eEeerrreeeEe
eEerrRrreEEe
eEeerrreeEEe
.eEEeeeeEEe.
..eeEEEEeeS.
....eeeeSSS.
.......SSS..
........S...
"""


def main():
    raiz = os.path.join(os.path.dirname(__file__), '..', '..')
    assets = os.path.join(raiz, 'core', 'src', 'main', 'assets')

    colunas, linhas = 8, 1
    atlas = Image.new('RGBA', (16 * colunas, 16 * linhas), (0, 0, 0, 0))
    for i, arte in ICONES.items():
        atlas.paste(desenhar(arte, (16, 16)), ((i % colunas) * 16, (i // colunas) * 16))
    atlas.save(os.path.join(assets, 'interfaces', 'qudgeon_mundo.png'))

    # atadura: linha 13 (y = 12), coluna 13 (x = 12)
    items_path = os.path.join(assets, 'sprites', 'items.png')
    items = Image.open(items_path).convert('RGBA')
    x0, y0 = 12 * 16, 12 * 16
    for y in range(16):
        for x in range(16):
            items.putpixel((x0 + x, y0 + y), (0, 0, 0, 0))
    a = desenhar(ATADURA, (12, 11))
    items.paste(a, (x0, y0), a)
    items.save(items_path)


if __name__ == '__main__':
    main()
