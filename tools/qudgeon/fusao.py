#!/usr/bin/env python3
# Pixel Qudgeon: desenha a arte da fusão com criaturas.
#  - sprites/qudgeon_cao.png         Cão-de-Esgoto (16x15 por quadro)
#  - sprites/qudgeon_cuba.png        Cuba de Enxerto (16x16 por quadro)
#  - sprites/qudgeon_enxertos.png    partes enxertadas desenhadas por cima do herói (células 16x16)
#  - sprites/qudgeon_<pele>_<classe>.png  folhas do herói com a pele trocada (escamas, gosma)
# Uso: python3 tools/qudgeon/fusao.py  (a partir da raiz do repositório)
from PIL import Image
import os

RAIZ = os.path.join(os.path.dirname(__file__), '..', '..')
SPRITES = os.path.join(RAIZ, 'core', 'src', 'main', 'assets', 'sprites')


def hexa(c, a=255):
    c = c.lstrip('#')
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), a)


def grade(arte):
    return [l for l in arte.strip('\n').split('\n')]


def pintar(img, arte, paleta, ox=0, oy=0):
    for y, l in enumerate(grade(arte)):
        for x, ch in enumerate(l):
            if ch in paleta:
                px, py = ox + x, oy + y
                if 0 <= px < img.width and 0 <= py < img.height:
                    img.putpixel((px, py), paleta[ch])


def contornar(img, cor, x0=0, y0=0, w=None, h=None):
    w = w or img.width
    h = h or img.height
    base = img.copy()
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            if base.getpixel((x, y))[3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if x0 <= nx < x0 + w and y0 <= ny < y0 + h and base.getpixel((nx, ny))[3] > 0:
                        img.putpixel((x, y), cor)
                        break


# ---------------------------------------------------------------- Cão-de-Esgoto

CAO = {
    'b': hexa('9a7b6c'), 'B': hexa('bf9f8a'), 's': hexa('735a50'), 'p': hexa('d07a78'),
    'e': hexa('ff5a2a'), 'n': hexa('241414'), 't': hexa('efe9da'), 'x': hexa('3b2723'),
}
CAO_CONTORNO = hexa('3b2723')

CORPO = """
sbbbbbBbb
sbBbbbBBb
ssbbbbbbs
"""
CABECA = """
.p..p.
bBBBb.
bBeBBB
bBBBBBn
bbbtpb.
"""
CABECA_ATAQUE = """
.p..p.
bBBBb.
bBeBBB
bBBBBBn
bbbt.t.
.bbttt.
"""
CABECA_MORTA = """
.p..p.
bBBBb.
bBxBBB
bBBBBBn
bbbbbb.
"""


def quadro_cao(dy=0, pernas=((4, 0), (6, 0), (9, 0), (11, 0)), cabeca=CABECA, cx=10, cy=None, rabo=0, morto=False):
    img = Image.new('RGBA', (16, 15), (0, 0, 0, 0))
    if morto:
        # deitado de lado: corpo no chão, pernas para a frente
        pintar(img, CORPO, CAO, 3, 11)
        pintar(img, cabeca, CAO, 9, 9)
        for x in (5, 7, 10):
            img.putpixel((x, 13), CAO['s'])
        img.putpixel((2, 12), CAO['b'])
        img.putpixel((1, 12), CAO['b'])
        contornar(img, CAO_CONTORNO)
        return img
    if cy is None:
        cy = 4
    pintar(img, CORPO, CAO, 3, 9 + dy)
    img.putpixel((10, 8 + dy), CAO['b'])
    img.putpixel((11, 8 + dy), CAO['b'])
    for (x, lado) in pernas:
        # lado: -1 perna esticada para trás, 1 para a frente, 0 reta
        img.putpixel((x, 12 + dy), CAO['b'])
        img.putpixel((x + lado, 13), CAO['s'] if lado else CAO['b'])
    pintar(img, cabeca, CAO, cx, cy + dy)
    # rabo fino
    if rabo == 0:
        img.putpixel((2, 8 + dy), CAO['b'])
        img.putpixel((1, 7 + dy), CAO['b'])
    else:
        img.putpixel((2, 8 + dy), CAO['b'])
        img.putpixel((2, 7 + dy), CAO['b'])
        img.putpixel((1, 6 + dy), CAO['b'])
    contornar(img, CAO_CONTORNO)
    return img


def folha_cao():
    quadros = [
        quadro_cao(),                                                     # 0 parado
        quadro_cao(rabo=1),                                               # 1 parado, rabo abanando
        quadro_cao(pernas=((4, -1), (6, -1), (10, 1), (12, 1))),          # 2 correndo: esticado
        quadro_cao(dy=-1, pernas=((5, 0), (6, 0), (9, 0), (10, 0)), rabo=1),  # 3 correndo: encolhido
        quadro_cao(pernas=((4, 1), (6, -1), (10, -1), (12, 1))),          # 4 correndo
        quadro_cao(dy=-1, pernas=((5, 0), (7, 0), (9, 0), (11, 0))),      # 5 correndo
        quadro_cao(cx=11),                                                # 6 ataque: avança
        quadro_cao(cx=12, cabeca=CABECA_ATAQUE, pernas=((4, -1), (6, -1), (10, 1), (12, 1))),  # 7 ataque: morde
        quadro_cao(cx=11),                                                # 8 ataque: volta
        quadro_cao(dy=1, cy=5, pernas=((4, 0), (6, 0), (9, 0), (11, 0))),  # 9 morrendo: cai
        quadro_cao(morto=True, cabeca=CABECA),                            # 10 caído
        quadro_cao(morto=True, cabeca=CABECA_MORTA),                      # 11 morto
    ]
    folha = Image.new('RGBA', (16 * len(quadros), 15), (0, 0, 0, 0))
    for i, q in enumerate(quadros):
        folha.paste(q, (16 * i, 0))
    folha.save(os.path.join(SPRITES, 'qudgeon_cao.png'))


# ---------------------------------------------------------------- Cuba de Enxerto

CUBA = {
    'm': hexa('6a7078'), 'M': hexa('9aa2aa'), 'k': hexa('3a3f46'),
    'g': hexa('b8e0e8'), 'G': hexa('4fc060'), 'L': hexa('9ef07a'), 'h': hexa('2e7a3a'),
    'w': hexa('e8fff0'), 'p': hexa('c06070'), 'P': hexa('e890a0'), 'v': hexa('25302a'),
}
CUBA_CONTORNO = hexa('20242a')

CUBA_BASE = """
..mMMMMMMMMm..
..kmmmmmmmmk..
...g......g...
...g......g...
...g......g...
...g......g...
...g......g...
...g......g...
...g......g...
...g......g...
..mMMMMMMMMm..
.mMmmmmmmmmMm.
.kmmmkkkkmmmk.
"""


def quadro_cuba(bolhas, cheia=True, rachada=False):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    pintar(img, CUBA_BASE, CUBA, 1, 2)
    topo = 4 if cheia else 9
    for y in range(4, 12):
        for x in range(5, 11):
            if y >= topo:
                img.putpixel((x, y), CUBA['G'] if (x + y) % 5 else CUBA['L'])
            else:
                img.putpixel((x, y), CUBA['v'])
    if cheia:
        # o tecido boiando no meio do líquido
        for (x, y, c) in ((7, 7, 'p'), (8, 7, 'P'), (7, 8, 'p'), (8, 8, 'p'), (6, 8, 'P')):
            img.putpixel((x, y), CUBA[c])
        for (x, y) in bolhas:
            img.putpixel((x, y), CUBA['w'])
        for y in range(4, 12):
            img.putpixel((5, y), CUBA['L'])
    if rachada:
        for (x, y) in ((9, 5), (10, 6), (9, 7), (10, 8)):
            img.putpixel((x, y), CUBA['g'])
    contornar(img, CUBA_CONTORNO)
    return img


def folha_cuba():
    quadros = [
        quadro_cuba([(9, 10), (6, 6)]),
        quadro_cuba([(9, 8), (6, 5)]),
        quadro_cuba([(10, 6), (6, 10)]),
        quadro_cuba([(9, 4), (7, 9)]),
        quadro_cuba([], cheia=False, rachada=True),   # usada
    ]
    folha = Image.new('RGBA', (16 * len(quadros), 16), (0, 0, 0, 0))
    for i, q in enumerate(quadros):
        folha.paste(q, (16 * i, 0))
    folha.save(os.path.join(SPRITES, 'qudgeon_cuba.png'))


# ---------------------------------------------------------------- partes enxertadas no herói
# Cada parte fica numa célula 16x16 do atlas, desenhada a partir do canto superior esquerdo.
# As posições em relação ao quadro do herói (12x15, virado para a direita) ficam em
# qudgeon/fusao/CorpoQuimerico.java.

PARTES = {
    'O': hexa('3b2723'), 'T': hexa('9a7b6c'), 'D': hexa('735a50'), 'L': hexa('bf9f8a'),
    'P': hexa('d07a78'), 'E': hexa('ff5a2a'), 'W': hexa('efe9da'), 'N': hexa('241414'),
    'r': hexa('e8a0a0'), 's': hexa('b86868'),
    'R': hexa('d0602c'), 'Y': hexa('f09050'), 'K': hexa('6a2410'),
}

# 0: cabeça de cão, 13x9, cobre a cabeça inteira do herói (posição +2,-1 em relação ao quadro)
CABECA_CAO = """
..OO.........
.OPDOTTOO....
ODTDOTTTTO...
OTTTTTTTTTO..
OTTTTTOETTOO.
ODTTTTTLLLLLO
ODTTTTLLLLLLN
ODTTTOOWOWOO.
.ODDTLLLLLO..
"""

# 1: rabo de rato, 6x7, atrás do quadril
RABO_RATO = """
.rs...
r..s..
r.....
sr....
.sr...
..srr.
....sr
"""

# 2: pinça de caranguejo, 7x7, na mão da frente
PINCA = """
...KK..
..KYRK.
.KRRK..
.KRRRKK
KRRRRYK
KRRRRK.
.KKKK..
"""


def atlas_partes():
    atlas = Image.new('RGBA', (16 * 4, 16), (0, 0, 0, 0))
    for i, arte in enumerate((CABECA_CAO, RABO_RATO, PINCA)):
        pintar(atlas, arte, PARTES, 16 * i, 0)
    atlas.save(os.path.join(SPRITES, 'qudgeon_enxertos.png'))


# ---------------------------------------------------------------- peles trocadas

CLASSES = ['warrior', 'mage', 'rogue', 'huntress', 'duelist', 'cleric']

# tons de pele das folhas do Shattered, do mais claro ao mais escuro
PELE_CLARA = ['ffdabf', 'ffba8f', 'dcb497', 'b89778', 'be7f59']
PELE_ESCURA = ['734e4d', '6c4540', '5f3a34', '351c15']

ESCAMAS = ['b8d890', 'c0e098', '8cc070', '6a9a50', '557f40']
ESCAMAS_ESCURAS = ['5f8a4a', '557f40', '4a703a', '22381a']
GOSMA = ['b0f8c8', 'b8ffd0', '78d8a0', '58b888', '48a078']
GOSMA_ESCURA = ['78d8a0', '68c890', '58b888', '2e6a50']


def trocar_pele(classe, nome, clara, escura, alfa, xadrez):
    origem = Image.open(os.path.join(SPRITES, classe + '.png')).convert('RGBA')
    mapa = {}
    for de, para in zip(PELE_CLARA, clara):
        mapa[hexa(de)[:3]] = hexa(para)[:3]
    if classe == 'duelist':
        mapa = {}
        for de, para in zip(PELE_ESCURA, escura):
            mapa[hexa(de)[:3]] = hexa(para)[:3]
    out = origem.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            if a == 0 or (r, g, b) not in mapa:
                continue
            nr, ng, nb = mapa[(r, g, b)]
            if xadrez and (x + y) % 2 == 0:
                # escamas: um pixel sim, outro não, um tom abaixo
                nr, ng, nb = int(nr * 0.86), int(ng * 0.86), int(nb * 0.86)
            px[x, y] = (nr, ng, nb, alfa)
    out.save(os.path.join(SPRITES, 'qudgeon_' + nome + '_' + classe + '.png'))


def peles():
    for classe in CLASSES:
        trocar_pele(classe, 'escamas', ESCAMAS, ESCAMAS_ESCURAS, 255, True)
        trocar_pele(classe, 'gosma', GOSMA, GOSMA_ESCURA, 200, False)


if __name__ == '__main__':
    folha_cao()
    folha_cuba()
    atlas_partes()
    peles()
