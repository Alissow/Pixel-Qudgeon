#!/usr/bin/env python3
# Pixel Qudgeon: desenha a arte dos chefes com fusão.
#  - sprites/qudgeon_chefe_<chefe>_<parte>.png  partes enxertadas nos chefes. Cada folha tem o mesmo tamanho e a
#    mesma grade da folha do chefe no Shattered, e só os quadros vivos são desenhados (morte e fumaça ficam vazios).
#    CamadasDoChefe.java desenha a folha por cima do chefe copiando o quadro atual. Partes "atrás do corpo" já saem
#    recortadas aqui: só ocupam os pixels transparentes do chefe.
#  - sprites/qudgeon_enxertos_raros.png  partes dos enxertos raros no herói (células 16x16, 16 por linha);
#    as posições ficam em CamadasDoCorpo.DADOS_RAROS.
#  - interfaces/qudgeon_chefes.png  ícones 16x16 dos enxertos raros (8 por linha), com a estrela dourada de raro.
# Uso: python3 tools/qudgeon/chefes.py  (a partir da raiz do repositório)
from PIL import Image
import colorsys
import os

RAIZ = os.path.join(os.path.dirname(__file__), '..', '..')
SPRITES = os.path.join(RAIZ, 'core', 'src', 'main', 'assets', 'sprites')
INTERFACES = os.path.join(RAIZ, 'core', 'src', 'main', 'assets', 'interfaces')


def hexa(c, a=255):
    c = c.lstrip('#')
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), a)


def grade(arte):
    return [l for l in arte.strip('\n').split('\n')]


def pintar(img, arte, paleta, ox=0, oy=0, so_vazio=None):
    # so_vazio: imagem do chefe; quando dada, só pinta onde ela é transparente (parte atrás do corpo)
    for y, l in enumerate(grade(arte)):
        for x, ch in enumerate(l):
            if ch in paleta:
                ponto(img, ox + x, oy + y, paleta[ch], so_vazio)


def ponto(img, x, y, cor, so_vazio=None, limite=None):
    if limite is not None:
        x0, y0, x1, y1 = limite
        if not (x0 <= x < x1 and y0 <= y < y1):
            return
    if 0 <= x < img.width and 0 <= y < img.height:
        if so_vazio is not None and so_vazio.getpixel((x, y))[3] > 0:
            return
        img.putpixel((x, y), cor)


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


def linha(pontos_a, pontos_b):
    (x0, y0), (x1, y1) = pontos_a, pontos_b
    dx, dy = abs(x1 - x0), -abs(y1 - y0)
    sx, sy = (1 if x0 < x1 else -1), (1 if y0 < y1 else -1)
    err = dx + dy
    result = []
    while True:
        result.append((x0, y0))
        if (x0, y0) == (x1, y1):
            break
        e2 = 2 * err
        if e2 >= dy:
            err += dy
            x0 += sx
        if e2 <= dx:
            err += dx
            y0 += sy
    return result


def lum(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


# ---------------------------------------------------------------- folhas dos chefes

class Folha:
    """A folha de um chefe do Shattered, quadro a quadro, e a folha da parte enxertada (mesmo tamanho)."""

    def __init__(self, nome, fw, fh):
        self.chefe = Image.open(os.path.join(SPRITES, nome + '.png')).convert('RGBA')
        self.fw, self.fh = fw, fh
        self.por = self.chefe.width // fw

    def nova(self):
        return Image.new('RGBA', self.chefe.size, (0, 0, 0, 0))

    def origem(self, f):
        return ((f % self.por) * self.fw, (f // self.por) * self.fh)

    def quadro(self, f):
        x, y = self.origem(f)
        return self.chefe.crop((x, y, x + self.fw, y + self.fh))

    def corpo(self, f):
        q = self.quadro(f)
        return [[q.getpixel((x, y))[3] > 0 for x in range(self.fw)] for y in range(self.fh)]


def salvar(img, nome):
    img.save(os.path.join(SPRITES, 'qudgeon_chefe_' + nome + '.png'))


def topo(corpo, x):
    for y in range(len(corpo)):
        if corpo[y][x]:
            return y
    return None


def colunas(corpo):
    return [x for x in range(len(corpo[0])) if any(corpo[y][x] for y in range(len(corpo)))]


# cores das partes, as mesmas dos bichos de onde vêm (tools/qudgeon/fusao.py)
CORES = {
    # pinça de caranguejo
    'R': hexa('d0602c'), 'Y': hexa('f09050'), 'K': hexa('6a2410'),
    # rabo de rato
    'r': hexa('e8a0a0'), 's': hexa('b86868'),
    # rabo de lagarto
    'G': hexa('7a8a5a'), 'g': hexa('b0bc88'), 'H': hexa('2c3320'),
    # carapaça de besouro
    'A': hexa('16303c'), 'B': hexa('24505e'), 'C': hexa('3c7a7e'), 'h': hexa('8ad0c4'),
    # patas de aranha
    'X': hexa('2e2a36'), 'x': hexa('6a6278'), 'y': hexa('a098b0'),
    # cauda de escorpião
    'V': hexa('5a1e3a'), 'v': hexa('8a3a5a'), 'W': hexa('c06a8a'), 'k': hexa('2a0a1a'), 'p': hexa('a0f060'),
    # olho maligno
    'm': hexa('4a1e5a'), 'M': hexa('7a3a8a'), 'w': hexa('f0e8f0'), 'e': hexa('e02050'),
    # olhos de corvo
    'o': hexa('f0b020'),
}

PINCA = """
...KK..
..KYRK.
.KRRK..
.KRRRKK
KRRRRYK
KRRRRK.
.KKKK..
"""

# caminho do rabo de rato a partir da base, enrolando para cima (dx, dy, cor)
RABO_RATO = [(0, 0, 's'), (-1, 0, 's'), (-2, -1, 'r'), (-3, -2, 'r'), (-3, -3, 's'), (-3, -4, 'r'),
             (-2, -5, 'r'), (-1, -5, 's')]


def goo():
    f = Folha('goo', 20, 14)
    pinca = f.nova()
    rabo = f.nova()
    for q in (0, 1, 2, 3, 4, 8, 9, 10):
        ox, oy = f.origem(q)
        corpo = f.corpo(q)
        cols = colunas(corpo)
        lim = (ox, oy, ox + f.fw, oy + f.fh)
        # pinça na frente, saindo do alto do lado direito
        cx = cols[-1] - 3
        ax, ay = cx, topo(corpo, cx) + 2
        px = min(ax, f.fw - 7)
        py = max(0, ay - 6)
        pintar(pinca, PINCA, CORES, ox + px, oy + py)
        # rabo de rato atrás, saindo do alto do lado esquerdo
        bx = cols[0] + 2
        by = topo(corpo, bx) + 1
        for (dx, dy, c) in RABO_RATO:
            ponto(rabo, ox + bx + dx, oy + by + dy, CORES[c], f.chefe, lim)
    salvar(pinca, 'goo_pinca')
    salvar(rabo, 'goo_rabo')


# rabo de lagarto do Tengu: desce do quadril entre as pernas e a ponta se enrola no chão, para trás
RABO_LAGARTO = [(7, 11), (7, 12), (6, 13), (5, 14), (4, 14), (3, 15)]


def tengu():
    f = Folha('tengu', 14, 16)
    rabo = f.nova()
    escamas = f.nova()
    verdes = [hexa('2c4a24'), hexa('4a703a'), hexa('6a9a50'), hexa('8cc070')]
    for q in (0, 1, 6, 7):
        ox, oy = f.origem(q)
        corpo = f.corpo(q)
        # rabo atrás do corpo: só aparece entre as pernas e no chão
        parte = Image.new('RGBA', (f.fw, f.fh), (0, 0, 0, 0))
        for (x, y) in RABO_LAGARTO:
            ponto(parte, x, y, CORES['G'])
            ponto(parte, x + 1, y, CORES['g'])
        contornar(parte, CORES['H'])
        quadro = f.quadro(q)
        for y in range(f.fh):
            for x in range(f.fw):
                c = parte.getpixel((x, y))
                if c[3] > 0 and quadro.getpixel((x, y))[3] == 0:
                    rabo.putpixel((ox + x, oy + y), c)
        # escamas: pixel sim, pixel não, sobre a roupa (cinzas sem cor), da gola para baixo
        quadro = f.quadro(q)
        for y in range(6, f.fh):
            for x in range(f.fw):
                r, g, b, a = quadro.getpixel((x, y))
                if a == 0 or (x + y) % 2:
                    continue
                hh, ss, vv = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
                if ss > 0.18 or vv < 0.25 or vv > 0.72:
                    continue
                l = lum((r, g, b))
                cor = verdes[0] if l < 60 else verdes[1] if l < 100 else verdes[2] if l < 140 else verdes[3]
                escamas.putpixel((ox + x, oy + y), cor)
    salvar(rabo, 'tengu_rabo')
    salvar(escamas, 'tengu_escamas')


# patas de aranha do DM-300, em coordenadas do quadro 0: base no casco, joelho e pé no chão
# patas arqueadas: o joelho fica no canto vazio de cima e a ponta desce rente ao casco
PATAS_DM300 = [
    ((5, 6), (2, 1), (0, 8)),
    ((5, 9), (1, 4), (0, 13)),
    ((18, 5), (21, 0), (24, 6)),
    ((20, 8), (23, 3), (24, 11)),
]


def dm300():
    f = Folha('dm300', 25, 22)
    carapaca = f.nova()
    patas = f.nova()
    topo0 = None
    for q in (0, 1, 2, 3, 4, 5, 6, 7, 10, 11, 12, 13, 14, 15):
        ox, oy = f.origem(q)
        corpo = f.corpo(q)
        quadro = f.quadro(q)
        alto = min(y for y in range(f.fh) if any(corpo[y]))
        if topo0 is None:
            topo0 = alto
        dy = alto - topo0
        # carapaça: a cúpula clara do alto vira casco de besouro, com a fenda das asas no meio
        cupula = []
        for y in range(0, 9 + dy):
            for x in range(0, 16):
                r, g, b, a = quadro.getpixel((x, y))
                if a == 0:
                    continue
                if lum((r, g, b)) >= 140:
                    cupula.append((x, y))
        if cupula:
            xs = [p[0] for p in cupula]
            fenda = (min(xs) + max(xs)) // 2
            for (x, y) in cupula:
                r, g, b, a = quadro.getpixel((x, y))
                l = lum((r, g, b))
                if x == fenda or x == fenda + 1 and y % 3 == 0:
                    cor = CORES['A']
                elif l > 205:
                    cor = CORES['C']
                elif l > 170:
                    cor = CORES['B']
                else:
                    cor = CORES['A']
                carapaca.putpixel((ox + x, oy + y), cor)
            # brilho do casco no alto, à esquerda da fenda
            for (x, y) in cupula:
                if y <= min(p[1] for p in cupula) + 2 and fenda - 4 <= x <= fenda - 2:
                    carapaca.putpixel((ox + x, oy + y), CORES['h'])
                    break
        # patas na frente, saindo do casco para os lados até o chão
        lim = (ox, oy, ox + f.fw, oy + f.fh)
        for (base, joelho, pe) in PATAS_DM300:
            b = (base[0], base[1] + dy)
            j = (joelho[0], joelho[1] + dy)
            p = (pe[0], min(f.fh - 1, pe[1] + dy))
            for i, (x, y) in enumerate(linha(b, j)[1:] + linha(j, p)[1:]):
                ponto(patas, ox + x, oy + y, CORES['x'] if i % 2 else CORES['X'], None, lim)
            ponto(patas, ox + j[0], oy + j[1], CORES['y'], None, lim)
    contornar(carapaca, (0, 0, 0, 0))
    salvar(carapaca, 'dm300_carapaca')
    salvar(patas, 'dm300_patas')


# couro de salamandra: quase preto, com manchas de brasa (as mesmas cores da pele de salamandra do herói)
SALAMANDRA_PELE = [hexa('241a18'), hexa('2e2220'), hexa('3c2e2a'), hexa('4a3832'), hexa('52403a')]
MANCHA = hexa('f08a20')
MANCHA_CLARA = hexa('ffc050')


def pele_quente(r, g, b):
    hh, ss, vv = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
    graus = hh * 360
    return 5 <= graus <= 40 and 0.15 <= ss <= 0.72 and 0.25 <= vv <= 0.86


def rei():
    f = Folha('king', 16, 16)
    couro = f.nova()
    olhos = f.nova()
    for q in range(12):
        ox, oy = f.origem(q)
        quadro = f.quadro(q)
        for y in range(f.fh):
            for x in range(f.fw):
                r, g, b, a = quadro.getpixel((x, y))
                if a == 0:
                    continue
                if pele_quente(r, g, b):
                    l = lum((r, g, b))
                    i = min(4, max(0, int((l - 70) / 25)))
                    cor = SALAMANDRA_PELE[i]
                    if (x * 7 + y * 13) % 11 == 0:
                        cor = MANCHA
                    elif (x * 5 + y * 3) % 17 == 0:
                        cor = MANCHA_CLARA
                    couro.putpixel((ox + x, oy + y), cor)
                # olhos: os pixels pretos do rosto viram olhos de corvo, amarelos
                if y <= 6 and (r, g, b) == (0, 0, 0):
                    olhos.putpixel((ox + x, oy + y), CORES['o'])
    salvar(couro, 'rei_couro')
    salvar(olhos, 'rei_olhos')


OLHO_PEQUENO = """
.mm.
mwem
.MM.
"""
# onde ficam os olhos malignos no branco do olho de Yog (canto de cima à esquerda de cada um)
OLHOS_YOG = [(3, 7), (13, 7), (8, 9)]
# gomos da cauda de escorpião subindo pela esquerda de Yog, e o ferrão por cima
CAUDA_YOG = [(2, 14), (1, 12), (0, 10), (0, 8), (0, 6), (1, 4), (2, 2), (4, 1)]
FERRAO_YOG = [((6, 1), 'v'), ((7, 1), 'W'), ((7, 2), 'v'), ((8, 2), 'p'), ((8, 3), 'p')]


def yog():
    f = Folha('yog', 20, 19)
    olhos = f.nova()
    cauda = f.nova()
    for q in range(7):
        ox, oy = f.origem(q)
        quadro = f.quadro(q)
        for (ex, ey) in OLHOS_YOG:
            # só onde o olho de Yog está branco (não cobre a íris, que passeia pelo olho)
            branco = all(lum(quadro.getpixel((ex + dx, ey + dy))) > 200
                         for dx in range(4) for dy in range(3) if 0 <= ex + dx < f.fw and 0 <= ey + dy < f.fh)
            if branco:
                pintar(olhos, OLHO_PEQUENO, CORES, ox + ex, oy + ey)
        # cauda atrás do corpo
        parte = Image.new('RGBA', (f.fw, f.fh), (0, 0, 0, 0))
        for (x, y) in CAUDA_YOG:
            for (dx, dy, c) in ((0, 0, 'W'), (1, 0, 'v'), (0, 1, 'v'), (1, 1, 'V')):
                ponto(parte, x + dx, y + dy, CORES[c])
        for ((x, y), c) in FERRAO_YOG:
            ponto(parte, x, y, CORES[c])
        contornar(parte, CORES['k'])
        for y in range(f.fh):
            for x in range(f.fw):
                c = parte.getpixel((x, y))
                if c[3] > 0 and quadro.getpixel((x, y))[3] == 0:
                    cauda.putpixel((ox + x, oy + y), c)
    salvar(olhos, 'yog_olhos')
    salvar(cauda, 'yog_cauda')


# ---------------------------------------------------------------- partes dos enxertos raros no herói

HEROI = {
    # gosma do Goo
    'O': hexa('000000'), 'G': hexa('262626'), 'g': hexa('808080'), 'd': hexa('404040'),
    # penas do Tengu
    'F': hexa('262322'), 'f': hexa('696969'), 'q': hexa('dae6e6'),
    # fole: couro, rebites, chaminé
    'L': hexa('2a1a10'), 'B': hexa('7a4a2a'), 'b': hexa('9a6a40'), 'M': hexa('c0c0b3'), 'K': hexa('3b3b41'),
    'k': hexa('7d7d80'),
    # mão do rei: ferro e anel de ouro
    'P': hexa('3a3a40'), 'I': hexa('7e7e7e'), 'i': hexa('b9b9b9'), 'y': hexa('ffe940'),
    # olho de yog
    'm': hexa('35263d'), 'w': hexa('ffffff'), 'u': hexa('574461'), 'n': hexa('000000'),
}

# 0: braço de goo, 7x7 (posição +8,+6): a mão vira um punho de gosma preta que pinga
BRACO_GOO = """
..OOO..
.OgdGO.
OgGGGGO
OGGGGGO
OGGGGdO
.OGOGO.
..O..O.
"""
# 1: pernas de tengu, 12x4 atrás do corpo (posição 0,+11): tufos de pena saindo das canelas
PERNAS_TENGU = """
............
qF........Fq
Ff........fF
.F........F.
"""
# 2: fole de fornalha, 6x10 atrás do corpo (posição -3,+2): fole de couro nas costas, chaminé para cima
FOLE = """
.KK...
.Kk...
.Kk...
LLLL..
LbBBL.
LBMBBL
LBBBBL
LBMBBL
LBBBL.
LLLL..
"""
# 3: mão do rei, 5x5 (posição +9,+8): luva de ferro com o anel de ouro
MAO_REI = """
.PPP.
PiIiP
PIIIP
PyIIP
.PPP.
"""
# 4: olho de yog na testa, 5x4 (posição +6,+1)
OLHO_YOG = """
.mmm.
mwuwm
mwnum
.mmm.
"""
# 5 e 6: olho de yog na testa da cabeça de cão (+8,0) e da de morcego (+9,0), 4x3
OLHO_YOG_PEQUENO = """
.mm.
mnum
.mm.
"""


def atlas_raros():
    atlas = Image.new('RGBA', (16 * 16, 16), (0, 0, 0, 0))
    for i, arte in enumerate((BRACO_GOO, PERNAS_TENGU, FOLE, MAO_REI, OLHO_YOG, OLHO_YOG_PEQUENO, OLHO_YOG_PEQUENO)):
        pintar(atlas, arte, HEROI, 16 * i, 0)
    atlas.save(os.path.join(SPRITES, 'qudgeon_enxertos_raros.png'))


# ---------------------------------------------------------------- ícones dos enxertos raros

ICONE = dict(HEROI)
ICONE.update({
    'S': hexa('7f7f7f'), 's': hexa('a5a19e'), 'T': hexa('362f2d'),
    'v': hexa('70c040'), 'V': hexa('a8e070'),
    'r': hexa('ff9393'), 'R': hexa('d80000'),
    '*': hexa('ffd040'), '+': hexa('fff0a0'),
})

ICONES = [
    # braço de goo: punho de gosma que pinga
    """
................
................
.....OOOOO......
....OggGGGO.....
...OggGGGGGO....
...OgGGGGGGGO...
..OGGGGGGGGGO...
..OGGGGGGGGGGO..
..OGGGGGGGGdGO..
..OGGGGGGGddGO..
...OGGGGGGGGO...
...OGOGGGOGO....
....O.OGO.O.....
.......O........
................
................
""",
    # pernas de tengu: perna com penas escuras na canela
    """
................
......OOO.......
.....OsSSO......
.....OsSSO......
.....OsSSO......
....OqOsSO......
...OFfOsSO......
..OFFfOsSFO.....
..OFFFOsSfFO....
...OFFOsSOFO....
....OOsSSO......
.....OsSSO......
....OsSSSSO.....
...OsSOSOSSO....
...OO.O.O.OO....
................
""",
    # fole de fornalha: fole de couro com chaminé soltando gás tóxico
    """
................
.......vv.......
......vVVv......
.......vv.......
.......OO.......
......OKkO......
......OKkO......
...OOOOKkOOO....
..OLbbBBBBBLO...
.OLbBMBBBMBBLO..
.OLBBBBBBBBBLO..
.OLBBMBBBMBBLO..
..OLBBBBBBBLO...
...OOOOOOOOO....
................
................
""",
    # mão do rei: luva de ferro aberta, com o anel de ouro
    """
................
.....O.O.O......
....OiOiOiO.....
....OIOIOIO.O...
....OIOIOIOOiO..
....OIIIIIIOIO..
....OIIIIIIIIO..
....OIyyIIIIO...
....OIyyIIIIO...
....OIIIIIIO....
.....OIIIIIO....
.....OIIIIO.....
.....OOOOOO.....
................
................
................
""",
    # olho de yog: o olho do deus antigo, com veias de sangue
    """
................
................
.....OOOOOO.....
...OOmmmmmmOO...
..OmwwuuuuwwmO..
.OwwwuunnuuwwwO.
.OwwwuunnuuwwwO.
.OwwrwuuuuwwrwO.
..OwwrwwwwwrwO..
...OOwwrwwwOO...
.....OOOOOO.....
......R..R......
.......R........
................
................
................
""",
]

# estrela dourada de tecido raro, no canto de cima à direita
ESTRELA = [((13, 0), '*'), ((12, 1), '*'), ((13, 1), '+'), ((14, 1), '*'), ((13, 2), '*')]


def icones():
    atlas = Image.new('RGBA', (8 * 16, 16), (0, 0, 0, 0))
    for i, arte in enumerate(ICONES):
        pintar(atlas, arte, ICONE, 16 * i, 0)
        for ((x, y), c) in ESTRELA:
            atlas.putpixel((16 * i + x, y), ICONE[c])
    atlas.save(os.path.join(INTERFACES, 'qudgeon_chefes.png'))


if __name__ == '__main__':
    goo()
    tengu()
    dm300()
    rei()
    yog()
    atlas_raros()
    icones()
