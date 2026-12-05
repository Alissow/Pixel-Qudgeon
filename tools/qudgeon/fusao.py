#!/usr/bin/env python3
# Pixel Qudgeon: desenha a arte da fusão com criaturas.
#  - sprites/qudgeon_cao.png         Cão-de-Esgoto (16x15 por quadro)
#  - sprites/qudgeon_cuba.png        Cuba de Enxerto (16x16 por quadro)
#  - sprites/qudgeon_lagarto.png     Lagarto-Carcereiro (16x10 por quadro)
#  - sprites/qudgeon_sanguessuga.png Sanguessuga das Poças (12x8 por quadro)
#  - sprites/qudgeon_besouro.png     Besouro-Couraça (16x12 por quadro)
#  - sprites/qudgeon_corvo.png       Corvo-de-Forja (14x12 por quadro)
#  - sprites/qudgeon_salamandra.png  Salamandra-de-Forja (16x10 por quadro)
#  - sprites/qudgeon_enxertos.png    partes de enxertos e mutações desenhadas junto com o herói (células 16x16)
#  - sprites/qudgeon_<pele>_<classe>.png  folhas do herói com a pele trocada (escamas, gosma, salamandra, casca)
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
    # morcego
    'Q': hexa('241824'), 'A': hexa('6b5468'), 'a': hexa('4a3848'), 'i': hexa('c47a90'), 'F': hexa('ff4040'),
    # aranha
    'X': hexa('2e2a36'), 'x': hexa('6a6278'),
    # lagarto
    'G': hexa('7a8a5a'), 'g': hexa('b0bc88'), 'H': hexa('2c3320'),
    # sanguessuga
    'V': hexa('6a2a2a'), 'v': hexa('9a4a3a'), 'M': hexa('d07060'), 'm': hexa('2a1010'),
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


# 3: cabeça de morcego, 14x10, cobre a cabeça do herói (posição +1,-2)
CABECA_MORCEGO = """
.Q.........Q..
QiQ.QQQQQ.QiQ.
QiiQAAAAAQiiQ.
QAiAAAAAAAiAQ.
QAAAAAAAAAAAAQ
QaAAAAAAAFAAAQ
QaAAAAAAAAAAiQ
QaaAAAAAAAQWQW
.QaaAAAAAAQQ..
..QQaaaaaQ....
"""

# 5: rabo de lagarto, 8x6, atrás do quadril (posição -5,+8)
RABO_LAGARTO = """
......HH
....HHGH
..HHGGgH
.HGGgHH.
HGgHH...
.HH.....
"""

# 6: ventosa de sanguessuga, 6x6, presa na mão da frente (posição +9,+7)
VENTOSA = """
.mm...
mvVm..
mVvVm.
.mVvVm
..mMMm
...mm.
"""

# 4: patas de aranha, desenhadas como linhas em coordenadas do quadro do herói;
# a célula começa em (-3, +6) e tem 16x9
PATAS_ORIGEM = (-3, 6)
PATAS = [
    ((3, 9), (0, 7), (-2, 10)),
    ((3, 10), (-1, 9), (-3, 13)),
    ((3, 11), (0, 11), (-1, 14)),
    ((8, 9), (10, 7), (12, 10)),
    ((8, 10), (11, 9), (12, 13)),
    ((8, 11), (11, 11), (11, 14)),
]


def linha(img, a, b, cor, ox, oy):
    (x0, y0), (x1, y1) = a, b
    dx, dy = abs(x1 - x0), -abs(y1 - y0)
    sx, sy = (1 if x0 < x1 else -1), (1 if y0 < y1 else -1)
    err = dx + dy
    while True:
        px, py = x0 - ox, y0 - oy
        if 0 <= px < img.width and 0 <= py < img.height:
            img.putpixel((px, py), cor)
        if (x0, y0) == (x1, y1):
            break
        e2 = 2 * err
        if e2 >= dy:
            err += dy
            x0 += sx
        if e2 <= dx:
            err += dx
            y0 += sy


def patas_aranha():
    img = Image.new('RGBA', (16, 9), (0, 0, 0, 0))
    ox, oy = PATAS_ORIGEM
    for (base, joelho, pe) in PATAS:
        linha(img, base, joelho, PARTES['X'], ox, oy)
        linha(img, joelho, pe, PARTES['X'], ox, oy)
        img.putpixel((joelho[0] - ox, joelho[1] - oy), PARTES['x'])
    return img


# ---------------------------------------------------------------- Lagarto-Carcereiro

LAGARTO = {
    'G': hexa('7a8a5a'), 'g': hexa('b0bc88'), 'd': hexa('586640'), 'e': hexa('f0c040'),
    'n': hexa('1c2014'), 't': hexa('e05060'), 'w': hexa('efe9da'),
}
LAGARTO_CONTORNO = hexa('2c3320')

LAGARTO_CORPO = """
..........GGG...
.........GGGeG..
...dGGGGGGGGGGG.
.ddGGGGGGGGgggn.
dd..dGGGGGggg...
"""
LAGARTO_BOCA = """
..........GGG...
.........GGGeGG.
...dGGGGGGGGGG..
.ddGGGGGGGGggw.w
dd..dGGGGGgggtt.
"""


def quadro_lagarto(dy=0, pernas=((5, 0), (7, 0), (10, 0), (12, 0)), corpo=LAGARTO_CORPO, lingua=False, dx=0,
                   paleta=LAGARTO, contorno=LAGARTO_CONTORNO, manchas=None):
    img = Image.new('RGBA', (16, 10), (0, 0, 0, 0))
    pintar(img, corpo, paleta, dx, 3 + dy)
    if manchas:
        manchas(img, dx, dy)
    for (x, lado) in pernas:
        img.putpixel((x + dx, 8 + dy), paleta['d'])
        img.putpixel((x + dx + lado, 9), paleta['d'])
    if lingua:
        img.putpixel((15, 6 + dy), paleta['t'])
    contornar(img, contorno)
    return img


def quadro_lagarto_morto(fase, **kw):
    base = quadro_lagarto(pernas=(), **kw)
    if fase == 0:
        return base
    virado = base.transpose(Image.FLIP_TOP_BOTTOM)
    out = Image.new('RGBA', (16, 10), (0, 0, 0, 0))
    out.paste(virado, (0, 2), virado)
    if fase == 2:
        px = out.load()
        for y in range(out.height):
            for x in range(out.width):
                r, g, b, a = px[x, y]
                if a:
                    px[x, y] = (int(r * 0.7), int(g * 0.7), int(b * 0.7), a)
    return out


def folha_lagarto():
    quadros = [
        quadro_lagarto(),                                                 # 0 parado
        quadro_lagarto(lingua=True),                                      # 1 parado, língua
        quadro_lagarto(pernas=((4, -1), (7, 1), (10, -1), (13, 1))),      # 2 correndo
        quadro_lagarto(dy=-1, pernas=((5, 0), (7, 0), (10, 0), (12, 0))), # 3
        quadro_lagarto(pernas=((4, 1), (7, -1), (10, 1), (13, -1))),      # 4
        quadro_lagarto(dy=-1, pernas=((5, 0), (7, 0), (10, 0), (12, 0))), # 5
        quadro_lagarto(dx=-1),                                            # 6 ataque: recua
        quadro_lagarto(corpo=LAGARTO_BOCA),                               # 7 ataque: morde
        quadro_lagarto(),                                                 # 8 ataque: volta
        quadro_lagarto_morto(0),                                          # 9 morrendo
        quadro_lagarto_morto(1),                                          # 10 de barriga para cima
        quadro_lagarto_morto(2),                                          # 11 morto
    ]
    folha = Image.new('RGBA', (16 * len(quadros), 10), (0, 0, 0, 0))
    for i, q in enumerate(quadros):
        folha.paste(q, (16 * i, 0))
    folha.save(os.path.join(SPRITES, 'qudgeon_lagarto.png'))


# ---------------------------------------------------------------- Sanguessuga das Poças

SANG = {'V': hexa('6a2a2a'), 'v': hexa('9a4a3a'), 'M': hexa('d07060'), 'l': hexa('c06850')}
SANG_CONTORNO = hexa('2a1010')

SANG_RETA = """
.vVvVvVvV.
VvVvVvVvVM
.VVVVVVVV.
"""
SANG_ARCO = """
...vVvV...
..VvVvVv..
.vV....VvM
.V......V.
"""
SANG_ERGUIDA = """
.......VM
......vVM
.....VvV.
.vVvVvV..
VvVvVvV..
.VVVVV...
"""
SANG_MURCHA = """
..........
.vVvVvVv..
VVVVVVVVM.
"""


def quadro_sang(arte, oy, ox=1, brilho=None, escurecer=False):
    img = Image.new('RGBA', (12, 8), (0, 0, 0, 0))
    pintar(img, arte, SANG, ox, oy)
    if brilho:
        img.putpixel(brilho, SANG['l'])
    if escurecer:
        px = img.load()
        for y in range(img.height):
            for x in range(img.width):
                r, g, b, a = px[x, y]
                if a:
                    px[x, y] = (int(r * 0.6), int(g * 0.6), int(b * 0.6), a)
    contornar(img, SANG_CONTORNO)
    return img


def folha_sanguessuga():
    quadros = [
        quadro_sang(SANG_RETA, 4, brilho=(4, 5)),        # 0 parada
        quadro_sang(SANG_RETA, 4, brilho=(7, 5)),        # 1 parada, pulsando
        quadro_sang(SANG_RETA, 4, ox=0),                 # 2 andando: esticada
        quadro_sang(SANG_ARCO, 3, ox=1),                 # 3 arco
        quadro_sang(SANG_ARCO, 3, ox=2),                 # 4 arco à frente
        quadro_sang(SANG_RETA, 4, ox=2),                 # 5 esticada à frente
        quadro_sang(SANG_ERGUIDA, 1, ox=1),              # 6 ataque: ergue
        quadro_sang(SANG_ERGUIDA, 1, ox=2),              # 7 ataque: avança
        quadro_sang(SANG_RETA, 4),                       # 8 ataque: volta
        quadro_sang(SANG_RETA, 4),                       # 9 morrendo
        quadro_sang(SANG_MURCHA, 4),                     # 10 murchando
        quadro_sang(SANG_MURCHA, 4, escurecer=True),     # 11 morta
    ]
    folha = Image.new('RGBA', (12 * len(quadros), 8), (0, 0, 0, 0))
    for i, q in enumerate(quadros):
        folha.paste(q, (12 * i, 0))
    folha.save(os.path.join(SPRITES, 'qudgeon_sanguessuga.png'))


# ---------------------------------------------------------------- fase 3: Besouro-Couraça (cavernas)

BESOURO = {
    'A': hexa('16303c'), 'B': hexa('24505e'), 'C': hexa('3c7a7e'), 'H': hexa('8ad0c4'),
    'K': hexa('2a2a34'), 'k': hexa('14141a'), 'e': hexa('e0c040'), 'm': hexa('7a6644'),
}
BESOURO_CONTORNO = hexa('0c1418')

BESOURO_CASCO = """
...AAAAA....
.AABBBBBAA..
ABBBBBBHHBA.
ABCBBBBBBHBA
ABBCBBBBBBBA
AABBCCBBBBAA
.AAAAAAAAAA.
"""
# pronoto (a placa entre a carapaça e a cabeça)
BESOURO_PRONOTO = """
.AA
ABA
ABA
.A.
"""
BESOURO_CABECA = """
.KK..
KKKKm
KeKm.
.KKmm
"""
BESOURO_CABECA_MORDE = """
.KK.m
KKKKm
KeK..
.KKmm
"""
BESOURO_BOLA = """
..AAAAAA..
.ABBBBHBA.
ABBBBBBHBA
ABCBBBBBBA
ABBCBBBBBA
ABBBCBBBBA
.ABBBBBBA.
..AAAAAA..
"""


def quadro_besouro(dy=0, pernas=((3, 0), (6, 0), (9, 0)), cabeca=BESOURO_CABECA, cx=12, dx=0):
    img = Image.new('RGBA', (16, 12), (0, 0, 0, 0))
    for (x, lado) in pernas:
        # pata com joelho: desce do casco, dobra para fora e apoia no chão
        img.putpixel((x + dx, 9 + dy), BESOURO['K'])
        img.putpixel((x + dx + lado, 10 + dy), BESOURO['k'])
        img.putpixel((x + dx + lado + (1 if x > 6 else -1), 11), BESOURO['k'])
    pintar(img, BESOURO_CASCO, BESOURO, 0 + dx, 3 + dy)
    pintar(img, BESOURO_PRONOTO, BESOURO, 10 + dx, 5 + dy)
    pintar(img, cabeca, BESOURO, cx + dx - 1, 6 + dy)
    contornar(img, BESOURO_CONTORNO)
    return img


def quadro_besouro_bola():
    img = Image.new('RGBA', (16, 12), (0, 0, 0, 0))
    pintar(img, BESOURO_BOLA, BESOURO, 3, 3)
    contornar(img, BESOURO_CONTORNO)
    return img


def quadro_besouro_morto(fase):
    base = quadro_besouro(pernas=())
    if fase == 0:
        return base
    virado = base.transpose(Image.FLIP_TOP_BOTTOM)
    out = Image.new('RGBA', (16, 12), (0, 0, 0, 0))
    out.paste(virado, (0, 1), virado)
    # patas para cima
    for x in (4, 7, 10):
        out.putpixel((x, 2), BESOURO['k'])
        out.putpixel((x + (1 if fase == 1 else 0), 1), BESOURO['k'])
    if fase == 2:
        px = out.load()
        for y in range(out.height):
            for x in range(out.width):
                r, g, b, a = px[x, y]
                if a:
                    px[x, y] = (int(r * 0.7), int(g * 0.7), int(b * 0.7), a)
    return out


def folha_besouro():
    quadros = [
        quadro_besouro(),                                           # 0 parado
        quadro_besouro(cabeca=BESOURO_CABECA_MORDE),                # 1 parado, mandíbulas
        quadro_besouro(pernas=((2, -1), (6, 1), (9, -1))),          # 2 andando
        quadro_besouro(dy=-1),                                      # 3
        quadro_besouro(pernas=((3, 1), (6, -1), (10, 1))),          # 4
        quadro_besouro(dy=-1),                                      # 5
        quadro_besouro(dx=-1),                                      # 6 ataque: recua
        quadro_besouro(cabeca=BESOURO_CABECA_MORDE, dx=1),          # 7 ataque: morde
        quadro_besouro(),                                           # 8 ataque: volta
        quadro_besouro_morto(0),                                    # 9 morrendo
        quadro_besouro_morto(1),                                    # 10 de costas
        quadro_besouro_morto(2),                                    # 11 morto
        quadro_besouro_bola(),                                      # 12 encolhido na carapaça
    ]
    folha = Image.new('RGBA', (16 * len(quadros), 12), (0, 0, 0, 0))
    for i, q in enumerate(quadros):
        folha.paste(q, (16 * i, 0))
    folha.save(os.path.join(SPRITES, 'qudgeon_besouro.png'))


# ---------------------------------------------------------------- fase 3: Corvo-de-Forja (cidade dos anões)

CORVO = {
    'k': hexa('16161c'), 'K': hexa('2c2c3a'), 'G': hexa('50506a'), 'b': hexa('3a3430'),
    'B': hexa('786a5a'), 'e': hexa('ff9a2a'), 'o': hexa('c85a1e'), 'y': hexa('f0c040'),
}
CORVO_CONTORNO = hexa('08080c')

CORVO_CORPO = """
.......kkk...
......kKKek..
......kKKkbbB
..kkkkKKKk...
.kKKKKKKKk...
kkKGKKKKk....
..kkkkkk.....
"""
CORVO_CORPO_BICADA = """
........kkk..
.......kKKek.
.......kKKkbb
..kkkkkKKKk.B
.kKKKKKKKk...
kkKGKKKKk....
..kkkkkk.....
"""
# asas: por cima do corpo (alto), no meio, e por baixo (embaixo)
CORVO_ASA_ALTO = """
.k.......
.Kk......
.oKk.....
..oKKk...
...kKKk..
"""
CORVO_ASA_MEIO = """
.........
.........
.okkk....
.oKKKKk..
..kkKKk..
"""
CORVO_ASA_BAIXO = """
.........
.........
.........
...kKKKk.
..oKKKk..
.oKkk....
.ok......
"""


def quadro_corvo(asa=CORVO_ASA_ALTO, corpo=CORVO_CORPO, dy=0, dx=0, pes=True):
    img = Image.new('RGBA', (14, 12), (0, 0, 0, 0))
    pintar(img, corpo, CORVO, dx, 2 + dy)
    if pes:
        img.putpixel((5 + dx, 9 + dy), CORVO['B'])
        img.putpixel((7 + dx, 9 + dy), CORVO['B'])
    pintar(img, asa, CORVO, 2 + dx, 1 + dy)
    contornar(img, CORVO_CONTORNO)
    return img


CORVO_CAIDO = """
.............
.............
.............
.............
..oKk.....kkk
.okKKkkkkKKek
kkKGKKKKKKkbB
.kkkkkkkkkk..
"""


def quadro_corvo_morto(fase):
    if fase == 0:
        return quadro_corvo(asa=CORVO_ASA_MEIO, dy=1)
    img = Image.new('RGBA', (14, 12), (0, 0, 0, 0))
    pintar(img, CORVO_CAIDO, CORVO, 0, 3)
    if fase == 2:
        img.putpixel((11, 8), CORVO['k'])  # olho apagado
    contornar(img, CORVO_CONTORNO)
    return img


def folha_corvo():
    quadros = [
        quadro_corvo(CORVO_ASA_ALTO),                         # 0 parado: asas para cima
        quadro_corvo(CORVO_ASA_BAIXO, dy=1),                  # 1 parado: asas para baixo
        quadro_corvo(CORVO_ASA_ALTO),                         # 2 voando
        quadro_corvo(CORVO_ASA_MEIO),                         # 3
        quadro_corvo(CORVO_ASA_BAIXO, dy=1),                  # 4
        quadro_corvo(CORVO_ASA_MEIO),                         # 5
        quadro_corvo(CORVO_ASA_ALTO, dx=-1),                  # 6 ataque: recua
        quadro_corvo(CORVO_ASA_MEIO, corpo=CORVO_CORPO_BICADA),  # 7 ataque: bica
        quadro_corvo(CORVO_ASA_ALTO),                         # 8 ataque: volta
        quadro_corvo_morto(0),                                # 9 caindo
        quadro_corvo_morto(1),                                # 10 caído
        quadro_corvo_morto(2),                                # 11 morto
    ]
    folha = Image.new('RGBA', (14 * len(quadros), 12), (0, 0, 0, 0))
    for i, q in enumerate(quadros):
        folha.paste(q, (14 * i, 0))
    folha.save(os.path.join(SPRITES, 'qudgeon_corvo.png'))


# ---------------------------------------------------------------- fase 3: Salamandra-de-Forja (cidade dos anões)
# Mesmo corpo do lagarto, preta com manchas de brasa, e a mordida solta faíscas.

SALAMANDRA = {
    'G': hexa('2e2422'), 'g': hexa('4a3630'), 'd': hexa('201816'), 'e': hexa('f8c040'),
    'n': hexa('100a08'), 't': hexa('ff7a20'), 'w': hexa('ffd070'),
}
SALAMANDRA_CONTORNO = hexa('120a08')
MANCHA = hexa('f08a20')
MANCHA_CLARA = hexa('ffc050')
MANCHAS_SALAMANDRA = [(4, 5), (6, 4), (8, 5), (10, 4), (12, 5), (11, 3), (2, 6)]


def manchas_salamandra(img, dx, dy):
    for (x, y) in MANCHAS_SALAMANDRA:
        px, py = x + dx, y + dy
        if 0 <= px < img.width and 0 <= py < img.height and img.getpixel((px, py))[3] > 0:
            img.putpixel((px, py), MANCHA_CLARA if (x * 3 + y) % 4 == 0 else MANCHA)


def folha_salamandra():
    kw = dict(paleta=SALAMANDRA, contorno=SALAMANDRA_CONTORNO, manchas=manchas_salamandra)
    quadros = [
        quadro_lagarto(**kw),                                                 # 0 parada
        quadro_lagarto(lingua=True, **kw),                                    # 1 parada, faísca
        quadro_lagarto(pernas=((4, -1), (7, 1), (10, -1), (13, 1)), **kw),    # 2 andando
        quadro_lagarto(dy=-1, pernas=((5, 0), (7, 0), (10, 0), (12, 0)), **kw),
        quadro_lagarto(pernas=((4, 1), (7, -1), (10, 1), (13, -1)), **kw),
        quadro_lagarto(dy=-1, pernas=((5, 0), (7, 0), (10, 0), (12, 0)), **kw),
        quadro_lagarto(dx=-1, **kw),                                          # 6 ataque: recua
        quadro_lagarto(corpo=LAGARTO_BOCA, **kw),                             # 7 ataque: morde
        quadro_lagarto(**kw),                                                 # 8 ataque: volta
        quadro_lagarto_morto(0, **kw),                                        # 9 morrendo
        quadro_lagarto_morto(1, **kw),                                        # 10
        quadro_lagarto_morto(2, **kw),                                        # 11 morta
    ]
    # mordida em brasa: faíscas na frente da boca
    for (x, y, c) in ((15, 5, 'w'), (14, 4, 't'), (15, 3, 't')):
        quadros[7].putpixel((x, y), SALAMANDRA[c])
    folha = Image.new('RGBA', (16 * len(quadros), 10), (0, 0, 0, 0))
    for i, q in enumerate(quadros):
        folha.paste(q, (16 * i, 0))
    folha.save(os.path.join(SPRITES, 'qudgeon_salamandra.png'))


# ---------------------------------------------------------------- fase 3: partes no herói (enxertos e mutações)
# Células 7 em diante do atlas qudgeon_enxertos.png. As posições ficam em CamadasDoCorpo.java.
# Olhos do herói (todas as classes): (6,4) e (9,4). Olho da cabeça de cão: (9,3). Do morcego: (10,3).

PARTES3 = {
    # carapaça de besouro
    'A': hexa('16303c'), 'B': hexa('24505e'), 'C': hexa('3c7a7e'), 'H': hexa('8ad0c4'),
    # cauda de escorpião
    'V': hexa('5a1e3a'), 'v': hexa('8a3a5a'), 'W': hexa('c06a8a'), 'k': hexa('14141a'), 'Y': hexa('a0f060'),
    # olhos de corvo
    'n': hexa('16161c'), 'y': hexa('f0b020'),
    # olho maligno
    'm': hexa('4a1e5a'), 'M': hexa('7a3a8a'), 'w': hexa('f0e8f0'), 'R': hexa('e02050'),
    # espinhos dorsais (osso)
    'e': hexa('efe9da'), 'E': hexa('b8ac88'),
    # asas de membrana
    'Q': hexa('3a2a34'), 'a': hexa('a07888'), 'i': hexa('6a4858'),
    # olhos de brasa
    'F': hexa('ff4a1a'), 'f': hexa('ffb040'),
    # membrana de eco
    'p': hexa('d8a0a8'), 'P': hexa('a86a78'),
    # brotos (fotossíntese)
    'L': hexa('a8f070'), 'G': hexa('60c040'), 'h': hexa('2e7a2a'),
}

# 7: carapaça de besouro, 9x8, atrás do corpo (posição -3,+5)
CARAPACA = """
..AAAAA..
.ABBBBBA.
ABHBBBBBA
ABBHBBBBA
ABCBBBBBA
ABBCBBBBA
.ABBBBBA.
..AAAAA..
"""

# 8: cauda de escorpião, 14x16, atrás do corpo (posição -5,-4): sai do quadril, sobe pelas costas em
# gomos e o ferrão fica por cima da cabeça. Desenhada por gomos (centros em coordenadas do quadro do herói).
CAUDA_ORIGEM = (-5, -4)
CAUDA_GOMOS = [(1, 9), (-1, 9), (-2, 7), (-3, 5), (-3, 3), (-2, 1), (-1, -1), (1, -2), (3, -3)]
CAUDA_FERRAO = [((5, -3), 'v'), ((6, -3), 'W'), ((6, -2), 'v'), ((7, -2), 'e'), ((7, -1), 'E'), ((8, 0), 'Y')]


def cauda_escorpiao():
    img = Image.new('RGBA', (14, 16), (0, 0, 0, 0))
    ox, oy = CAUDA_ORIGEM
    for i, (x, y) in enumerate(CAUDA_GOMOS):
        for (dx, dy, c) in ((0, 0, 'W'), (1, 0, 'v'), (0, 1, 'v'), (1, 1, 'V')):
            img.putpixel((x + dx - ox, y + dy - oy), PARTES3[c])
    for ((x, y), c) in CAUDA_FERRAO:
        img.putpixel((x - ox, y - oy), PARTES3[c])
    contornar(img, hexa('2a0a1a'))
    return img

# 9: olhos de corvo no rosto do herói, 6x2 (posição +5,+3)
OLHOS_CORVO = """
nn..nn
.y..y.
"""
# 10: olho de corvo na cabeça de cão, 3x2 (posição +8,+2)
OLHOS_CORVO_CAO = """
nnn
.y.
"""
# 11: olho de corvo na cabeça de morcego, 3x2 (posição +9,+2)
OLHOS_CORVO_MORCEGO = """
nnn
.y.
"""

# 12: olho maligno na testa, 4x3 (posição +6,+1)
OLHO_MALIGNO = """
.mm.
mwRm
.MM.
"""

# 13: espinhos dorsais, 5x8, atrás do corpo (posição -2,+4): três espinhos de osso saindo das costas
ESPINHOS = """
ee...
.EEe.
.....
ee...
.EEe.
.....
.ee..
..EEe
"""

# 14: asas de membrana dobradas, 7x10, atrás do corpo (posição -4,+1)
ASAS = """
....Q..
...QaQ.
..QaiQ.
.QaiaQ.
QaiaaQ.
QiaaaQ.
.QiaaQ.
..QiaQ.
...QaQ.
....Q..
"""

# 15-17: olhos de brasa no rosto humano (+6,+4), na cabeça de cão (+9,+3) e na de morcego (+10,+3)
BRASA = """
F..F
"""
BRASA_UM = """
F
"""

# 18: membrana de eco na orelha, 3x5 (posição 0,+1)
ECO = """
P..
pP.
ppP
.pP
..P
"""

# 19: brotos de folha no alto da cabeça, 5x3 (posição +6,-2)
BROTOS = """
LG.GL
.LhL.
..h..
"""


def atlas_partes():
    # 16 células de 16x16 por linha
    atlas = Image.new('RGBA', (16 * 16, 32), (0, 0, 0, 0))

    def cel(i):
        return (16 * (i % 16), 16 * (i // 16))

    for i, arte in enumerate((CABECA_CAO, RABO_RATO, PINCA, CABECA_MORCEGO)):
        pintar(atlas, arte, PARTES, *cel(i))
    atlas.paste(patas_aranha(), cel(4))
    pintar(atlas, RABO_LAGARTO, PARTES, *cel(5))
    pintar(atlas, VENTOSA, PARTES, *cel(6))

    fase3 = {
        7: CARAPACA, 9: OLHOS_CORVO, 10: OLHOS_CORVO_CAO, 11: OLHOS_CORVO_MORCEGO,
        12: OLHO_MALIGNO, 13: ESPINHOS, 14: ASAS, 15: BRASA, 16: BRASA_UM, 17: BRASA_UM, 18: ECO, 19: BROTOS,
    }
    for i, arte in fase3.items():
        pintar(atlas, arte, PARTES3, *cel(i))
    atlas.paste(cauda_escorpiao(), cel(8))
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


# couro de salamandra: quase preto, com manchas de brasa
SALAMANDRA_PELE = ['4a3832', '52403a', '3c2e2a', '2e2220', '241a18']
SALAMANDRA_PELE_ESCURA = ['3c2e2a', '342622', '2e2220', '160e0c']
# pele de casca (mutação): casca de árvore, com veios
CASCA = ['b08a60', 'b89068', '8a6a48', '6e5238', '5a4230']
CASCA_ESCURA = ['7a5a3c', '6e5238', '5a4230', '2e2014']


def manchas_de_brasa(x, y, cor):
    # manchas espalhadas sem padrão de grade
    if (x * 7 + y * 13) % 11 == 0:
        return (240, 138, 32)
    if (x * 5 + y * 3) % 17 == 0:
        return (255, 192, 80)
    return cor


def veios_de_casca(x, y, cor):
    if x % 3 == 0:
        return (int(cor[0] * 0.8), int(cor[1] * 0.8), int(cor[2] * 0.8))
    return cor


def trocar_pele(classe, nome, clara, escura, alfa, xadrez, textura=None):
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
            if textura:
                nr, ng, nb = textura(x % 12, y % 15, (nr, ng, nb))
            px[x, y] = (nr, ng, nb, alfa)
    out.save(os.path.join(SPRITES, 'qudgeon_' + nome + '_' + classe + '.png'))


def peles():
    for classe in CLASSES:
        trocar_pele(classe, 'escamas', ESCAMAS, ESCAMAS_ESCURAS, 255, True)
        trocar_pele(classe, 'gosma', GOSMA, GOSMA_ESCURA, 200, False)
        trocar_pele(classe, 'salamandra', SALAMANDRA_PELE, SALAMANDRA_PELE_ESCURA, 255, False, manchas_de_brasa)
        trocar_pele(classe, 'casca', CASCA, CASCA_ESCURA, 255, False, veios_de_casca)


if __name__ == '__main__':
    folha_cao()
    folha_cuba()
    folha_lagarto()
    folha_sanguessuga()
    folha_besouro()
    folha_corvo()
    folha_salamandra()
    atlas_partes()
    peles()
