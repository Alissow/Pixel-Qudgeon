#!/usr/bin/env python3
# Pixel Qudgeon: desenha os tilesets das regiões do Fosso com arte própria.
#
# Cada região ganha environment/tiles_<regiao>.png (mesma grade de 16x16 células do DungeonTileSheet do Shattered,
# porque o código escolhe as células por índice), as texturas de água water<n>.png e a sua linha em
# raised_terrain.png (mato alto e batente de porta desenhados por cima dos personagens).
#
# Nada aqui copia a arte antiga: a única coisa lida do tileset original do esgoto é a GEOMETRIA das bordas do topo das
# paredes (quais pixels de cada célula de "parede interna" e "beiral" são vão preto, contorno ou borda), porque é ela
# que faz as células se encaixarem. Texturas, cores, portas, móveis e objetos são desenhados do zero aqui.
#
# Uso (a partir da raiz do repositório):
#   python3 tools/qudgeon/ambientes.py                 grava todas as regiões nos assets
#   python3 tools/qudgeon/ambientes.py --saida DIR     grava em outra pasta (prévias)
#   python3 tools/qudgeon/ambientes.py --estilo NOME   só um estilo (ver ESTILOS)
from PIL import Image
import argparse
import math
import os

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
ENV = os.path.join(RAIZ, 'core', 'src', 'main', 'assets', 'environment')
GEOMETRIA = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'geometria_bordas.png')


def hexa(c, a=255):
    c = c.lstrip('#')
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), a)


def rampa(*cores):
    return [hexa(c) for c in cores]


def mistura(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3)) + (255,)


# ---------------------------------------------------------------- ruído determinístico

def h(x, y, s=0):
    n = (x * 374761393 + y * 668265263 + s * 2147483647) & 0xffffffff
    n = ((n ^ (n >> 13)) * 1274126177) & 0xffffffff
    n = n ^ (n >> 16)
    return (n & 0xffffff) / float(0x1000000)


def suave(x, y, s, esc):
    fx, fy = x / esc, y / esc
    x0, y0 = int(math.floor(fx)), int(math.floor(fy))
    tx, ty = fx - x0, fy - y0
    tx = tx * tx * (3 - 2 * tx)
    ty = ty * ty * (3 - 2 * ty)
    a = h(x0, y0, s) + (h(x0 + 1, y0, s) - h(x0, y0, s)) * tx
    b = h(x0, y0 + 1, s) + (h(x0 + 1, y0 + 1, s) - h(x0, y0 + 1, s)) * tx
    return a + (b - a) * ty


def ruido(x, y, s, esc=4.0):
    return 0.65 * suave(x, y, s, esc) + 0.35 * suave(x, y, s + 17, esc / 2.0)


BAYER = [[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]


def tom(r, v, x, y):
    # v em 0..1 escolhe um tom da rampa com pontilhado ordenado
    v = max(0.0, min(0.999, v))
    f = v * (len(r) - 1)
    i = int(f)
    if i >= len(r) - 1:
        return r[-1]
    return r[i + 1] if (f - i) * 16 > BAYER[y & 3][x & 3] + 0.5 else r[i]


# ---------------------------------------------------------------- célula

class Cel:
    def __init__(self, img, i, cols=16, sem_piso=False):
        self.img = img
        self.i = i
        self.sem_piso = sem_piso  # objetos de terrain_features.png: desenha só o objeto, sem o chão
        self.ox = (i % cols) * 16
        self.oy = (i // cols) * 16

    def p(self, x, y, c):
        if c is not None and 0 <= x < 16 and 0 <= y < 16:
            if len(c) == 4 and c[3] < 255 and c[3] > 0:
                base = self.g(x, y)
                if base[3] > 0:
                    t = c[3] / 255.0
                    c = mistura(base, c, t)
            self.img.putpixel((self.ox + x, self.oy + y), c)

    def g(self, x, y):
        if 0 <= x < 16 and 0 <= y < 16:
            return self.img.getpixel((self.ox + x, self.oy + y))
        return (0, 0, 0, 0)

    def ret(self, x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.p(x, y, c)

    def lin(self, x0, y0, x1, y1, c):
        for x, y in linha((x0, y0), (x1, y1)):
            self.p(x, y, c)

    def limpar(self, x0=0, y0=0, x1=15, y1=15):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.img.putpixel((self.ox + x, self.oy + y), (0, 0, 0, 0))

    def copiar_de(self, outra, x0=0, y0=0, x1=15, y1=15):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.img.putpixel((self.ox + x, self.oy + y), outra.g(x, y))


def linha(a, b):
    (x0, y0), (x1, y1) = a, b
    dx, dy = abs(x1 - x0), -abs(y1 - y0)
    sx, sy = (1 if x0 < x1 else -1), (1 if y0 < y1 else -1)
    err = dx + dy
    out = []
    while True:
        out.append((x0, y0))
        if (x0, y0) == (x1, y1):
            break
        e2 = 2 * err
        if e2 >= dy:
            err += dy
            x0 += sx
        if e2 <= dx:
            err += dx
            y0 += sy
    return out


# ---------------------------------------------------------------- índices do DungeonTileSheet

def xy(x, y):
    return (x - 1) + 16 * (y - 1)


FLOOR = xy(1, 1)
FLOOR_DECO, GRASS, EMBERS, FLOOR_SP, MINE_DECO_HEAVY = FLOOR + 1, FLOOR + 2, FLOOR + 3, FLOOR + 4, FLOOR + 5
FLOOR_ALT_1, FLOOR_DECO_ALT, GRASS_ALT, EMBERS_ALT, FLOOR_SP_ALT, MINE_DECO_HEAVY_ALT = range(FLOOR + 6, FLOOR + 12)
FLOOR_ALT_2 = FLOOR + 12
ENTRANCE, EXIT, WELL, EMPTY_WELL, PEDESTAL = FLOOR + 16, FLOOR + 17, FLOOR + 18, FLOOR + 19, FLOOR + 20
ENTRANCE_SP = FLOOR + 22
CHASM = xy(9, 2)
WATER = xy(1, 3)
FLAT = xy(1, 4)
FLAT_OTHER = xy(1, 5)
RAISED_WALL = xy(1, 6)
RAISED_DOOR = xy(1, 8)
RAISED_OTHER = xy(9, 8)
WALLS_INTERNAL = xy(1, 10)
WALLS_OVERHANG = xy(1, 13)
DOOR_OVERHANG = xy(1, 15)
OTHER_OVERHANG = xy(9, 15)


# ---------------------------------------------------------------- estilos
# Cada região define rampas (escuro -> claro) e escolhas de desenho. Os nomes das chaves:
#   piso, piso_junta  laje do chão        parede  face das paredes      borda  topo/beiral (contorno primeiro)
#   musgo, grama      chão com musgo      metal   portas, grades        ferrugem  manchas e escorridos
#   brilho            seiva/luz da região agua    água (fundo -> espuma) madeira   estantes, barricadas
#   livros            lombadas            pedra   estátuas, pedestal    brasa      chão queimado

ESTILOS = {}

ESTILOS['esgoto'] = dict(
    nome='esgoto',
    piso=rampa('#151519', '#1f1e24', '#28272e', '#333139', '#3f3c45', '#4e4a52'),
    piso_junta=hexa('#0c0c0f'),
    parede=rampa('#1f1917', '#332925', '#4a3d36', '#62524a', '#7b685c', '#978070'),
    borda=rampa('#130b08', '#45230f', '#6f3816', '#985222', '#c07133', '#e09a52'),
    musgo=rampa('#16231b', '#1f3324', '#2a462d', '#3c5f37', '#577f45'),
    grama=rampa('#14211a', '#1d3123', '#29452c', '#3a5f36', '#557f44', '#86ad62'),
    metal=rampa('#141519', '#23262c', '#363a42', '#4e545c', '#6d747b', '#959ca0'),
    ferrugem=rampa('#261209', '#431f10', '#673016', '#8c451d', '#b46229'),
    brilho=rampa('#164a2c', '#227238', '#3aa548', '#74d75a', '#c1f58a', '#efffcf'),
    agua=rampa('#0b1f20', '#102b2a', '#163834', '#1d473f', '#28594c', '#3b7361'),
    madeira=rampa('#1c120c', '#311f14', '#4a301e', '#654327', '#835a33', '#a57545'),
    livros=[hexa('#5e2a27'), hexa('#2b465e'), hexa('#55532a'), hexa('#355e40'), hexa('#5e4227'), hexa('#43305a')],
    pedra=rampa('#1b1a1f', '#302e35', '#46434b', '#625e66', '#837e85', '#a9a3a3'),
    brasa=rampa('#2a0d07', '#6e1d0b', '#b8400f', '#f07a1e', '#ffc25a'),
    padrao_parede='blocos',
    padrao_piso='lajes',
    deco='barril',
)

# Variação B da prévia: o esgoto tomado pelo Coro do Micélio: pedra velha, musgo e fungos que brilham em ciano.
ESTILOS['esgoto_micelio'] = dict(ESTILOS['esgoto'],
    nome='esgoto_micelio',
    piso=rampa('#111316', '#191c20', '#22262a', '#2c3135', '#383e41', '#484e4f'),
    piso_junta=hexa('#0a0b0d'),
    parede=rampa('#1a1d20', '#2b3134', '#3e4648', '#535d5c', '#6b7873', '#8a9a8e'),
    borda=rampa('#0b0d0e', '#2c3a33', '#40564a', '#567563', '#73957b', '#9ebf9a'),
    musgo=rampa('#132223', '#1a3130', '#22443f', '#2e5e52', '#3f7d67'),
    grama=rampa('#121f22', '#192d2f', '#22413f', '#2e5a52', '#417867', '#6fa58c'),
    ferrugem=rampa('#1a1d1c', '#252b28', '#323b34', '#3f4c40', '#4e5e4c'),
    brilho=rampa('#1f2c5a', '#2c4f8a', '#3f86c0', '#62c4e6', '#a8f0f5', '#eefeff'),
    agua=rampa('#090f1c', '#0d1726', '#122032', '#192b40', '#223950', '#344f68'),
    padrao_parede='pedra_bruta',
    padrao_piso='pedras',
    fungos=rampa('#3b2350', '#5d3478', '#8a4fa8', '#c07fd6', '#f0c8f5'),
)


# ---------------------------------------------------------------- materiais básicos

def textura_laje(c, E, s, x0, y0, x1, y1, base=0.42, var=0.22, rampa_=None):
    # uma laje com chanfro: claro em cima/esquerda, escuro em baixo/direita, ruído suave no meio
    r = rampa_ or E['piso']
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            v = base + (ruido(x + c.i * 16, y, s, 4.0) - 0.5) * var
            if h(x, y, s + 5) < 0.025:
                v -= 0.15
            if y == y0 or x == x0:
                v += 0.18
            if y == y1 or x == x1:
                v -= 0.16
            c.p(x, y, tom(r, v, x, y))


def rachadura(c, E, s, x, y, passos, r=None):
    r = r or E['piso']
    for k in range(passos):
        c.p(x, y, r[0])
        if 0 <= x + 1 < 16:
            c.p(x + 1, y + 1, r[min(len(r) - 1, 3)]) if h(x, y, s + k) < 0.3 else None
        d = h(k, s, 91)
        if d < 0.45:
            x += 1
        elif d < 0.6:
            x -= 1
        y += 1 if h(k, s, 92) < 0.7 else 0
        if not (0 <= x < 16 and 0 <= y < 16):
            break


def mancha(c, E, s, cx, cy, raio, cores, densidade=1.0):
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, (y - cy) * 1.2) / raio + (ruido(x, y, s, 2.5) - 0.5) * 0.9
            if d < 1.0 and h(x, y, s + 3) < densidade:
                c.p(x, y, tom(cores, 1.0 - d, x, y))


def piso_base(c, E, s, variante=0):
    if c.sem_piso:
        return
    junta = E['piso_junta']
    if E['padrao_piso'] == 'lajes':
        # lajes de concreto 8x8 com juntas; as variantes juntam ou partem lajes
        if variante == 1:
            textura_laje(c, E, s, 0, 0, 14, 6)
            textura_laje(c, E, s + 1, 0, 8, 6, 14)
            textura_laje(c, E, s + 2, 8, 8, 14, 14)
        else:
            textura_laje(c, E, s, 0, 0, 6, 6)
            textura_laje(c, E, s + 1, 8, 0, 14, 6)
            textura_laje(c, E, s + 2, 0, 8, 6, 14)
            textura_laje(c, E, s + 3, 8, 8, 14, 14)
        for k in range(16):
            c.p(15, k, junta)
            c.p(k, 15, junta)
            c.p(k, 7, junta)
            if variante != 1 or k > 7:
                c.p(7, k, junta)
        if variante == 1:
            pass
    elif E['padrao_piso'] == 'pedras':
        pedras(c, E, s + variante * 13)
    else:
        # ladrilhos 4x4 pequenos, gastos
        for by in range(4):
            for bx in range(4):
                v0 = 0.38 + (h(bx, by, s) - 0.5) * 0.25
                textura_laje(c, E, s + bx * 4 + by, bx * 4, by * 4, bx * 4 + 2, by * 4 + 2, base=v0, var=0.3)
        for k in range(16):
            for j in (3, 7, 11, 15):
                c.p(j, k, junta)
                c.p(k, j, junta)
        if variante == 1:
            for by in range(4):
                for bx in range(4):
                    if h(bx, by, s + 9) < 0.25:
                        c.ret(bx * 4, by * 4, bx * 4 + 2, by * 4 + 2, E['piso'][1])
                        c.p(bx * 4, by * 4, E['piso'][0])


def pedras(c, E, s):
    # calçamento irregular: pontos sorteados numa grade 3x3 que repete nas bordas da célula
    pts = []
    for gy in range(3):
        for gx in range(3):
            pts.append((gx * 16 / 3.0 + 1 + h(gx, gy, s) * 3.6, gy * 16 / 3.0 + 1 + h(gx, gy, s + 1) * 3.6, gx + gy * 3))
    def dono(x, y):
        best = []
        for (px, py, k) in pts:
            for ox in (-16, 0, 16):
                for oy in (-16, 0, 16):
                    d = math.hypot(x - px - ox, (y - py - oy) * 1.15)
                    best.append((d, k))
        best.sort()
        return best[0][1], best[1][0] - best[0][0]
    tab = [[dono(x, y) for x in range(16)] for y in range(16)]
    r = E['piso']
    for y in range(16):
        for x in range(16):
            k, borda = tab[y][x]
            if borda < 1.1:
                c.p(x, y, E['piso_junta'])
                continue
            v = 0.32 + h(k, 0, s + 7) * 0.25 + (ruido(x, y, s, 3) - 0.5) * 0.15
            if tab[(y - 1) % 16][x][0] != k or tab[y][(x - 1) % 16][0] != k:
                v += 0.2
            if tab[(y + 1) % 16][x][0] != k or tab[y][(x + 1) % 16][0] != k:
                v -= 0.18
            c.p(x, y, tom(r, v, x, y))


def ralo(c, E, s):
    # grade de ralo com a seiva brilhando por baixo
    m, b = E['metal'], E['brilho']
    c.ret(3, 3, 12, 12, m[0])
    for y in range(4, 12):
        for x in range(4, 12):
            c.p(x, y, tom(b[:3], 0.05 + 0.45 * (1 - math.hypot(x - 7.5, y - 7.5) / 5), x, y) if (y % 2 == 0) else m[1])
    for x in range(3, 13):
        c.p(x, 3, m[3])
        c.p(x, 12, m[1])
    for y in range(3, 13):
        c.p(3, y, m[3])
        c.p(12, y, m[1])
    for (x, y) in ((4, 4), (11, 4), (4, 11), (11, 11)):
        c.p(x, y, m[4])


def placa_metal(c, E, s, alt=False):
    if c.sem_piso:
        return
    m = E['metal']
    for by in (0, 8):
        for bx in (0, 8):
            for y in range(by, by + 8):
                for x in range(bx, bx + 8):
                    v = 0.42 + (ruido(x, y, s + bx + by, 4) - 0.5) * 0.2
                    if y == by or x == bx:
                        v += 0.2
                    if y == by + 7 or x == bx + 7:
                        v -= 0.25
                    c.p(x, y, tom(m, v, x, y))
            for (rx, ry) in ((bx + 1, by + 1), (bx + 6, by + 1), (bx + 1, by + 6), (bx + 6, by + 6)):
                c.p(rx, ry, m[4])
                c.p(rx + 1, ry + 1, m[1]) if rx + 1 < bx + 7 and ry + 1 < by + 7 else None
    if alt:
        f = E['ferrugem']
        mancha(c, E, s + 7, 11, 4, 4, f[1:4], 0.8)


def piso_musgo(c, E, s, alt=False):
    piso_base(c, E, s, 1 if alt else 0)
    g = E['musgo']
    mancha(c, E, s + 11, 4 + h(s, 2) * 8, 4 + h(s, 3) * 8, 4.5, g, 0.95)
    mancha(c, E, s + 12, 12 - h(s, 4) * 6, 11, 3.0, g, 0.9)
    b = E['brilho']
    for k in range(3):
        x, y = int(h(s, k, 7) * 14) + 1, int(h(s, k, 8) * 14) + 1
        if c.g(x, y)[:3] in [cc[:3] for cc in g]:
            c.p(x, y, b[3])


def piso_grama(c, E, s, alt=False):
    # líquen baixo cobrindo o chão (grama curta do Shattered)
    piso_base(c, E, s, 0)
    g = E['grama']
    if c.sem_piso:
        # por cima do chão (terrain_features): só os tufinhos
        for k in range(4 if not alt else 6):
            x, y = int(h(s, k, 31) * 13) + 1, int(h(s, k, 32) * 12) + 3
            c.p(x, y, g[3]); c.p(x, y - 1, g[4]); c.p(x + 1, y, g[2])
        return
    for y in range(16):
        for x in range(16):
            v = ruido(x, y, s + 21, 4.0)
            if v > 0.38:
                c.p(x, y, tom(g[:5], 0.25 + (v - 0.38) * 1.1, x, y))
    # tufinhos
    for k in range(4 if not alt else 6):
        x, y = int(h(s, k, 31) * 13) + 1, int(h(s, k, 32) * 12) + 3
        c.p(x, y, g[3])
        c.p(x, y - 1, g[4])
        c.p(x + 1, y, g[2])
    if alt:
        b = E['brilho']
        x, y = int(h(s, 1, 41) * 12) + 2, int(h(s, 1, 42) * 12) + 2
        c.p(x, y, b[3])


def piso_brasas(c, E, s, alt=False):
    piso_base(c, E, s, 1 if alt else 0)
    for y in range(16):
        for x in range(16):
            px = c.g(x, y)
            d = 0.55 + (ruido(x, y, s + 51, 3) - 0.5)
            if d > 0.45:
                c.p(x, y, mistura(px, (12, 10, 10, 255), min(0.75, d - 0.2)))
    br = E['brasa']
    for k in range(9):
        x, y = int(h(s, k, 61) * 15), int(h(s, k, 62) * 15)
        c.p(x, y, br[2 + int(h(s, k, 63) * 3)])
        if h(s, k, 64) < 0.3:
            c.p(x + 1, y, br[1])


def piso_especial(c, E, s, alt=False):
    placa_metal(c, E, s, alt)


# ---------------------------------------------------------------- água

def textura_agua(E, fase):
    # 32x32, repete nas bordas; fase 0..4 só muda a semente (o jogo usa uma textura por região)
    a, b = E['agua'], E['brilho']
    img = Image.new('RGBA', (32, 32))
    s = 300 + fase * 7
    for y in range(32):
        for x in range(32):
            # ruído periódico: amostra num toro
            ang1, ang2 = x / 32 * 2 * math.pi, y / 32 * 2 * math.pi
            v = 0.0
            for k, (fx, fy, amp) in enumerate(((1, 1, 0.5), (2, 1, 0.25), (1, 3, 0.18), (3, 2, 0.12))):
                v += amp * math.sin(fx * ang1 + math.sin(fy * ang2 + k) * 1.3 + s * 0.37 * (k + 1))
            v = 0.42 + v * 0.35
            c = tom(a, v, x, y)
            img.putpixel((x, y), c)
    # pontinhos de seiva boiando
    for k in range(6):
        x, y = int(h(k, s, 1) * 32), int(h(k, s, 2) * 32)
        img.putpixel((x, y), b[2])
        if k % 2 == 0:
            img.putpixel(((x + 1) % 32, y), b[1])
    return img


def borda_agua(c, E, s, flags):
    # células 32..47: margem de chão entrando na água (+1 em cima, +2 direita, +4 embaixo, +8 esquerda)
    a = E['agua']
    piso = E['piso']
    c.limpar()
    if flags == 0:
        return

    def chao(x, y):
        if not (0 <= x < 16 and 0 <= y < 16):
            return True
        d = 99
        if flags & 1: d = min(d, y)
        if flags & 2: d = min(d, 15 - x)
        if flags & 4: d = min(d, 15 - y)
        if flags & 8: d = min(d, x)
        ao_longo = x if (flags & 5) and d in (y, 15 - y) else y
        onda = 2.6 + 0.9 * math.sin(ao_longo * 0.75 + s * 0.7) + 0.5 * math.sin(ao_longo * 1.9 + s)
        return d < onda

    for y in range(16):
        for x in range(16):
            if chao(x, y):
                v = 0.4 + (ruido(x, y, s, 4) - 0.5) * 0.2
                agua_perto = not all(chao(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                if agua_perto:
                    c.p(x, y, a[5] if h(x, y, s + 9) < 0.55 else E['brilho'][0])
                else:
                    c.p(x, y, tom(piso, v, x, y))
            elif chao(x, y - 1) and (flags & 1 or not chao(x, y - 2)):
                # sombra da margem na água
                c.img.putpixel((c.ox + x, c.oy + y), a[0][:3] + (150,))


# ---------------------------------------------------------------- paredes: face

def tampa(c, E, s, abre_dir, abre_esq, rampa_=None):
    # linhas 0..2: a borda do topo vista de frente; linha 3: contorno
    r = rampa_ or E['borda']
    for x in range(16):
        c.p(x, 0, r[4])
        c.p(x, 1, r[3])
        c.p(x, 2, r[2])
        c.p(x, 3, r[0])
    if E['padrao_parede'] == 'pedra_bruta':
        for x in range(16):
            if h(x, 1, s) < 0.35:
                c.p(x, 0, r[5])
            if x % 6 == 2:
                c.p(x, 1, r[1]); c.p(x, 2, r[1])
    else:
        for x in range(2, 16, 5):
            c.p(x, 1, r[5])
            c.p(x, 2, r[1])
    if abre_dir:
        for y in range(4):
            c.p(15, y, r[0])
    if abre_esq:
        for y in range(4):
            c.p(0, y, r[0])


def bloco(c, r, s, x0, y0, x1, y1):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            v = 0.48 + (ruido(x + c.i * 16, y, s, 3) - 0.5) * 0.35
            if h(x, y, s + 2) < 0.07:
                v -= 0.25
            if y == y0:
                v += 0.25
            if x == x0:
                v += 0.1
            if y == y1:
                v -= 0.22
            c.p(x, y, tom(r, v, x, y))


def face_parede(c, E, s, abre_dir, abre_esq, tipo='lisa'):
    r = E['parede']
    if E['padrao_parede'] == 'blocos':
        juntas = [(4, 6, (5, 13)), (8, 10, (1, 9)), (12, 14, (5, 13))]
        for (ya, yb, js) in juntas:
            xs = [-1] + list(js) + [16]
            for k in range(len(xs) - 1):
                xa, xb = xs[k] + 1, xs[k + 1] - 1
                if xb >= xa:
                    bloco(c, r, s + k * 3 + ya, max(0, xa), ya, min(15, xb), yb)
            for j in js:
                for y in range(ya, yb + 1):
                    c.p(j, y, r[0])
            for x in range(16):
                c.p(x, yb + 1, r[0])
    elif E['padrao_parede'] == 'pedra_bruta':
        y = 4
        fila = 0
        for (ya, yb) in ((4, 7), (9, 11), (13, 14)):
            x = -int(h(fila, 0, s) * 5)
            while x < 16:
                larg = 4 + int(h(x, fila, s + 3) * 5)
                bloco(c, r, s + x * 7 + fila, max(0, x), ya, min(15, x + larg - 2), yb)
                if 0 <= x + larg - 1 < 16:
                    for yy in range(ya, yb + 1):
                        c.p(x + larg - 1, yy, r[0])
                x += larg
            for xx in range(16):
                c.p(xx, yb + 1, r[0])
            fila += 1
        # musgo pendurado da borda
        g = E['musgo']
        for x in range(16):
            comp = int(ruido(x, 0, s + 40, 3) * 7) - 1
            for yy in range(4, 4 + max(0, comp)):
                c.p(x, yy, tom(g, 0.8 - (yy - 4) * 0.15, x, yy))
        if tipo == 'cano':
            # cacho de fungos que brilham
            fg = E['fungos']
            for (fx, fy, t) in ((3, 12, 2), (6, 13, 1), (10, 11, 2), (12, 13, 1)):
                c.ret(fx - t + 1, fy - 1, fx + t - 1, fy - 1, fg[4])
                c.ret(fx - t, fy, fx + t, fy, fg[3])
                c.p(fx, fy + 1, fg[1])
                c.p(fx, fy + 2, fg[0])
    else:
        # painéis de concreto pré-moldado com parafusos
        for (xa, xb) in ((0, 7), (8, 15)):
            for y in range(4, 15):
                for x in range(xa, xb + 1):
                    v = 0.45 + (ruido(x + c.i * 16, y, s + xa, 4) - 0.5) * 0.25
                    if x == xa:
                        v += 0.2
                    if x == xb:
                        v -= 0.25
                    if y == 4:
                        v += 0.15
                    c.p(x, y, tom(r, v, x, y))
            c.p(xa + 2, 6, r[5])
            c.p(xb - 2, 6, r[5])
            c.p(xa + 2, 12, r[5])
            c.p(xb - 2, 12, r[5])
        for x in range(16):
            c.p(x, 9, r[1]) if h(x, 0, s) < 0.6 else None
        for x in range(16):
            c.p(x, 15, r[0])

    f = E['ferrugem']
    if tipo == 'cano' and E['padrao_parede'] != 'pedra_bruta':
        cano_horizontal(c, E, s, 8)
    # escorridos de ferrugem descendo da tampa
    for k in range(2):
        x = int(h(s, k, 71) * 14) + 1
        comp = 2 + int(h(s, k, 72) * 7)
        for y in range(4, 4 + comp):
            px = c.g(x, y)
            c.p(x, y, mistura(px, f[2 + (y < 6)], 0.55))
    # sombra no pé
    for x in range(16):
        c.p(x, 15, r[0])
    if abre_dir:
        for y in range(4, 16):
            c.p(15, y, mistura(c.g(15, y), r[0], 0.6))
    if abre_esq:
        for y in range(4, 16):
            c.p(0, y, mistura(c.g(0, y), r[0], 0.35))
    tampa(c, E, s, abre_dir, abre_esq)


def cano_horizontal(c, E, s, y0):
    m, f = E['metal'], E['ferrugem']
    for x in range(16):
        c.p(x, y0 - 1, E['parede'][0])
        c.p(x, y0, f[4] if h(x, y0, s) < 0.7 else m[4])
        c.p(x, y0 + 1, tom(f, 0.55 + (h(x, y0, s + 1) - 0.5) * 0.4, x, y0 + 1))
        c.p(x, y0 + 2, f[1])
        c.p(x, y0 + 3, E['parede'][0])
    for fx in (3, 12):
        for y in range(y0 - 1, y0 + 4):
            c.p(fx, y, m[3] if y < y0 + 2 else m[1])
        c.p(fx, y0, m[5])
    # gota de seiva vazando da junta
    b = E['brilho']
    c.p(12, y0 + 4, b[2])
    c.p(12, y0 + 5, b[1]) if y0 + 5 < 15 else None


def face_saida_cano(c, E, s, alt):
    # decoração: boca de cano pingando seiva (ou grade de ventilação com brilho, na variante)
    m, b = E['metal'], E['brilho']
    if not alt:
        cx, cy = 7.5, 8.5
        for y in range(5, 13):
            for x in range(3, 13):
                d = math.hypot(x - cx, y - cy)
                if d < 4.3:
                    c.p(x, y, m[1] if d > 3.2 else (E['parede'][0] if d > 2.2 else b[0]))
                    if 3.2 < d < 4.3 and y < cy:
                        c.p(x, y, m[3])
                    if 3.2 < d < 4.3 and x > cx + 1 and y > cy:
                        c.p(x, y, m[0])
        for y in range(10, 16):
            c.p(7, y, b[3] if y < 15 else b[2])
            c.p(8, y, b[2] if y % 2 == 0 else None)
        c.p(7, 15, b[4])
        c.p(6, 15, b[2])
        c.p(9, 15, b[2])
    else:
        c.ret(3, 6, 12, 12, m[0])
        for y in range(7, 12):
            for x in range(4, 12):
                c.p(x, y, m[2] if y % 2 == 1 else tom(b, 0.25, x, y))
        for x in range(3, 13):
            c.p(x, 6, m[4])
        c.p(3, 12, m[1])
        c.p(12, 12, m[1])
        c.p(6, 9, b[4])
        c.p(9, 9, b[4])


def face_estante(c, E, s, abre_dir, abre_esq):
    md, m = E['madeira'], E['metal']
    c.ret(0, 4, 15, 15, md[0])
    for prat in (4, 10):
        x = 1
        k = 0
        while x < 15:
            larg = 1 + int(h(x, prat, s) < 0.35)
            alt = 4 + int(h(x, prat, s + 1) * 2)
            topo = prat + 5 - alt
            if h(x, prat, s + 2) < 0.12:
                # pote com seiva
                b = E['brilho']
                for y in range(prat + 2, prat + 5):
                    for xx in range(x, min(15, x + 2)):
                        c.p(xx, y, b[1] if y > prat + 2 else b[3])
                c.p(x, prat + 1, m[3])
                x += 3
                continue
            cor = E['livros'][int(h(x, prat, s + 3) * len(E['livros']))]
            for y in range(topo, prat + 5):
                for xx in range(x, min(15, x + larg)):
                    c.p(xx, y, cor)
            c.p(x, topo, mistura(cor, (255, 255, 255, 255), 0.3))
            if alt > 4:
                c.p(x, topo + 2, mistura(cor, (230, 210, 150, 255), 0.5))
            x += larg + (1 if h(x, prat, s + 4) < 0.25 else 0)
            k += 1
        for x in range(16):
            c.p(x, prat + 5, md[3])
    for y in range(4, 16):
        c.p(0, y, md[2])
        c.p(15, y, md[1])
    for x in range(16):
        c.p(x, 15, md[0])
    tampa(c, E, s, abre_dir, abre_esq, rampa_=[md[0], md[1], md[2], md[3], md[4], md[5]])


def face_batente(c, E, s, abre_dir, abre_esq):
    # parede acima de uma porta lateral: a face com o batente de metal no meio
    face_parede(c, E, s, abre_dir, abre_esq)
    m = E['metal']
    for y in range(4, 16):
        c.p(4, y, m[0])
        c.p(5, y, m[3])
        for x in range(6, 10):
            c.p(x, y, tom(m, 0.45 + (h(x, y, s) - 0.5) * 0.2, x, y))
        c.p(10, y, m[1])
        c.p(11, y, m[0])
    c.p(7, 6, m[5])
    c.p(7, 12, m[5])


# ---------------------------------------------------------------- bordas (topo das paredes), pela geometria

_GEO = None


def geometria():
    # classes por pixel das células 144..230 do esgoto original: 0 vazio, 1 vão preto, 2 contorno, 3 borda, 4 madeira
    global _GEO
    if _GEO is None:
        g = Image.open(GEOMETRIA).convert('RGBA')
        _GEO = g
    return _GEO


def classe(i, x, y):
    g = geometria()
    r, gg, b, a = g.getpixel(((i % 16) * 16 + x, (i // 16) * 16 + y))
    if a == 0:
        return 0
    return {(0, 0, 0): 1, (255, 0, 0): 2, (0, 255, 0): 3, (0, 0, 255): 4, (255, 255, 0): 5}.get((r, gg, b), 0)


def borda_por_geometria(c, E, s):
    r = E['borda']
    md = E['madeira']
    i = c.i
    cls = [[classe(i, x, y) for x in range(16)] for y in range(16)]
    for y in range(16):
        for x in range(16):
            k = cls[y][x]
            if k == 0:
                continue
            if k == 1:
                c.p(x, y, (0, 0, 0, 255))
                continue
            if k == 2:
                c.p(x, y, r[0] if not _vizinho(cls, x, y, 4) else md[0])
                continue
            if k == 5:
                k = 3
            rr = r if k == 3 else md
            borda = (2,) if k != 4 else (0, 1)
            cima = _cls(cls, x, y - 1) in borda
            esq = _cls(cls, x - 1, y) in borda
            baixo = _cls(cls, x, y + 1) in borda
            dir_ = _cls(cls, x + 1, y) in borda
            v = 3
            if cima or esq:
                v = 4
            if baixo or dir_:
                v = 2
            if (cima and dir_) or (esq and baixo):
                v = 3
            col = rr[v]
            if k == 3 and not (cima or baixo or esq or dir_):
                # meio da faixa: rebites
                if (x + 2 * y) % 6 == 0:
                    col = r[4]
            if k == 4 and (x + y * 3) % 7 == 0:
                col = md[1]
            c.p(x, y, col)


def _cls(cls, x, y):
    if 0 <= x < 16 and 0 <= y < 16:
        return cls[y][x]
    return 0


def _vizinho(cls, x, y, k):
    return any(_cls(cls, x + dx, y + dy) == k for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))


# ---------------------------------------------------------------- portas

def folha_porta(c, E, s, x0, y0, x1, y1, tranca=False, cristal=False):
    m, f = E['metal'], E['ferrugem']
    if cristal:
        b = E['brilho']
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                c.p(x, y, tom(b, 0.35 + 0.3 * ((x + y) % 4 == 0) + (h(x, y, s) - 0.5) * 0.2, x, y))
        for x in range(x0, x1 + 1):
            c.p(x, y0, m[3])
        return
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            v = 0.42 + (ruido(x, y, s, 3) - 0.5) * 0.25
            if x == x0:
                v += 0.25
            if x == x1:
                v -= 0.3
            col = tom(m, v, x, y)
            if ruido(x, y, s + 4, 2.5) > 0.66:
                col = tom(f[1:], v, x, y)
            c.p(x, y, col)
    # faixas reforçadas
    for yy in (y0 + 2, y1 - 2):
        if y0 <= yy <= y1:
            for x in range(x0, x1 + 1):
                c.p(x, yy, m[1])
                c.p(x, yy - 1, m[4]) if x % 3 == 0 else None
    if tranca:
        cx = (x0 + x1) // 2
        cy = (y0 + y1) // 2 + 1
        c.ret(cx - 2, cy - 1, cx + 2, cy + 2, E['brasa'][3])
        c.ret(cx - 1, cy - 3, cx + 1, cy - 2, m[4])
        c.p(cx, cy - 2, m[0])
        c.ret(cx - 2, cy + 2, cx + 2, cy + 2, E['brasa'][1])
        c.p(cx, cy, m[0])
        c.p(cx, cy + 1, m[0])


def porta_frente(c, E, s, estado):
    # RAISED_DOOR*: porta numa parede horizontal (linha de cima fica no beiral, linhas 12..15 da célula acima)
    m = E['metal']
    piso_base(c, E, s, 0)
    if estado == 'aberta':
        for y in range(16):
            for x in range(2, 14):
                c.p(x, y, mistura(c.g(x, y), (0, 0, 0, 255), 0.55 - y * 0.025))
    else:
        folha_porta(c, E, s, 2, 0, 13, 15, tranca=(estado == 'trancada'), cristal=(estado == 'cristal'))
        if estado == 'fechada':
            # volante da escotilha
            cx, cy = 7, 7
            for (x, y) in ((cx - 1, cy - 2), (cx, cy - 2), (cx + 1, cy - 2), (cx + 2, cy - 1), (cx + 2, cy), (cx + 2, cy + 1),
                           (cx + 1, cy + 2), (cx, cy + 2), (cx - 1, cy + 2), (cx - 2, cy + 1), (cx - 2, cy), (cx - 2, cy - 1)):
                c.p(x, y, E['ferrugem'][4])
            c.p(cx, cy, m[5])
            c.p(cx + 1, cy + 1, E['ferrugem'][1])
    for y in range(16):
        c.p(0, y, m[2])
        c.p(1, y, m[0])
        c.p(14, y, m[0])
        c.p(15, y, m[2])


def porta_lado_piso(c, E, s):
    # RAISED_DOOR_SIDEWAYS: chão de uma porta numa parede vertical, com a soleira
    piso_base(c, E, s, 0)
    m = E['metal']
    for y in range(8, 16):
        c.p(5, y, m[1])
        c.p(10, y, m[1])
    for x in range(5, 11):
        c.p(x, 15, m[2])


def porta_lado(c, E, s, estado, y0, y1):
    # folha vista de lado (estreita, x 5..10)
    m = E['metal']
    if estado == 'aberta':
        return
    if estado == 'cristal':
        folha_porta(c, E, s, 5, y0, 10, y1, cristal=True)
        return
    folha_porta(c, E, s, 5, y0, 10, y1)
    if estado == 'trancada':
        cy = (y0 + y1) // 2 + 2
        for y in range(cy - 1, cy + 3):
            for x in range(4, 12):
                c.p(x, y, E['brasa'][3] if y > cy else m[4])
        c.p(7, cy + 1, m[0])
        c.p(8, cy + 1, m[0])


# ---------------------------------------------------------------- objetos

def escada(c, E, s, desce, especial=False):
    m = E['metal'] if not especial else E['pedra']
    piso_base(c, E, s, 0)
    if desce:
        # poço com degraus de grade descendo para o escuro
        for y in range(1, 15):
            for x in range(1, 15):
                c.p(x, y, (0, 0, 0, 255))
        for k in range(5):
            y = 2 + k * 3
            esc = k * 0.19
            for x in range(2 + k, 14):
                c.p(x, y, mistura(m[4], (0, 0, 0, 255), esc))
                c.p(x, y + 1, mistura(m[2], (0, 0, 0, 255), esc + 0.1))
        for y in range(1, 15):
            c.p(1, y, m[4])
            c.p(14, y, m[1])
        for x in range(1, 15):
            c.p(x, 1, m[4])
            c.p(x, 14, m[2])
        for (x, y) in ((1, 1), (14, 1), (1, 14), (14, 14)):
            c.p(x, y, E['ferrugem'][3])
    else:
        # degraus subindo, de baixo (largos) para cima
        for k in range(4):
            y = 12 - k * 3
            for yy in range(y, y + 3):
                for x in range(1 + k, 15):
                    v = 0.7 if yy == y else (0.45 if yy == y + 1 else 0.2)
                    c.p(x, yy, tom(m, v - k * 0.05, x, yy))
        for y in range(3, 15):
            c.p(1 + max(0, (12 - y) // 3), y, m[0])
            c.p(15, y, m[0]) if False else None
        # corrimão
        for y in range(1, 15):
            c.p(14, y, E['ferrugem'][3] if y % 4 else E['ferrugem'][4])
        c.p(14, 0, E['ferrugem'][2])


def poco(c, E, s, vazio):
    # WELL: tanque de seiva com borda de metal; o meio deixa ver a camada de água
    m, b = E['metal'], E['brilho']
    piso_base(c, E, s, 0)
    for y in range(2, 14):
        for x in range(2, 14):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if d < 6:
                c.p(x, y, m[2] if d > 4.6 else (m[4] if d > 4.1 and (y < 7) else m[1]))
    for y in range(5, 11):
        for x in range(5, 11):
            if vazio:
                c.p(x, y, E['piso'][0] if (x + y) % 3 else E['piso'][1])
            else:
                c.img.putpixel((c.ox + x, c.oy + y), b[3][:3] + (80,))
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
        c.p(x, y, m[5])


def pedestal(c, E, s):
    p = E['pedra']
    piso_base(c, E, s, 0)
    for y in range(3, 14):
        for x in range(3, 13):
            v = 0.5 + (h(x, y, s) - 0.5) * 0.15
            if y == 3 or x == 3:
                v += 0.25
            if y == 13 or x == 12:
                v -= 0.3
            c.p(x, y, tom(p, v, x, y))
    for x in range(4, 12):
        c.p(x, 6, p[1])
    c.ret(6, 8, 9, 11, E['brilho'][1])
    c.ret(7, 9, 8, 10, E['brilho'][3])


def abismo(c, E, s, tipo):
    # CHASM: preto; as variantes são a beirada (chão, parede, água) que cai para dentro
    c.ret(0, 0, 15, 15, (0, 0, 0, 255))
    if tipo == 'piso':
        for y in range(0, 5):
            for x in range(16):
                c.p(x, y, mistura(tom(E['piso'], 0.35 + (h(x, y, s) - 0.5) * 0.3, x, y), (0, 0, 0, 255), y * 0.2))
    elif tipo == 'sp':
        for y in range(0, 5):
            for x in range(16):
                c.p(x, y, mistura(tom(E['metal'], 0.4, x, y), (0, 0, 0, 255), y * 0.2))
    elif tipo == 'parede':
        for y in range(0, 7):
            for x in range(16):
                c.p(x, y, mistura(tom(E['parede'], 0.4 + (h(x, y, s) - 0.5) * 0.3, x, y), (0, 0, 0, 255), y * 0.14))
    elif tipo == 'agua':
        for y in range(0, 6):
            for x in range(16):
                c.p(x, y, mistura(tom(E['agua'], 0.6, x, y), (0, 0, 0, 255), y * 0.17))
        for y in range(6, 16):
            if h(3, y, s) < 0.7:
                c.p(7 + (y % 2), y, E['agua'][4])


def barril(c, E, s, alt=False, x0=3, y0=2):
    # tambor enferrujado com faixa de seiva; alt = caixote
    f, b, m = E['ferrugem'], E['brilho'], E['metal']
    if not alt:
        for y in range(y0, y0 + 13):
            for x in range(x0, x0 + 10):
                rel = (x - x0) / 9.0
                v = 0.25 + 0.6 * math.sin(rel * math.pi) - (0.15 if rel > 0.6 else 0)
                col = tom(f, v + (h(x, y, s) - 0.5) * 0.15, x, y)
                if y in (y0 + 3, y0 + 9):
                    col = tom(m, v, x, y)
                if y0 + 5 <= y <= y0 + 7:
                    col = tom(b[:4], v * 0.9, x, y)
                c.p(x, y, col)
        for x in range(x0, x0 + 10):
            c.p(x, y0 + 12, f[0])
        for x in range(x0 + 1, x0 + 9):
            c.p(x, y0, f[4] if x < x0 + 6 else f[3])
        for y in range(y0, y0 + 13):
            c.p(x0, y, f[0])
            c.p(x0 + 9, y, f[0])
        c.p(x0 + 2, y0 + 6, b[5])
    else:
        md = E['madeira']
        for y in range(y0 + 2, y0 + 13):
            for x in range(x0, x0 + 10):
                v = 0.5 + (h(x, y, s) - 0.5) * 0.2
                if y == y0 + 2 or x == x0:
                    v += 0.25
                if y == y0 + 12 or x == x0 + 9:
                    v -= 0.3
                if (y - y0) % 4 == 1:
                    v -= 0.2
                c.p(x, y, tom(md, v, x, y))
        c.lin(x0 + 1, y0 + 3, x0 + 8, y0 + 11, md[1])
        c.lin(x0 + 8, y0 + 3, x0 + 1, y0 + 11, md[1])
        for (x, y) in ((x0 + 1, y0 + 3), (x0 + 8, y0 + 3), (x0 + 1, y0 + 11), (x0 + 8, y0 + 11)):
            c.p(x, y, m[4])


ROBO_CASCA = """
...######...
...#oooo#...
...#o*oo#...
...#oooo#...
....####....
..########..
.##oo##oo##.
.#oooooooo#.
.#o##oo##o#.
.#oooooooo#.
..#oooooo#..
..##o##o##..
"""


def estatua(c, E, s, especial=False):
    # casca de um robô do mundo antigo sentado num pedestal (estátuas animadas continuam com o sprite próprio)
    p = E['pedra'] if especial else E['metal']
    f = E['ferrugem']
    for y in range(12, 16):
        for x in range(2, 14):
            v = 0.5 + (0.25 if y == 12 else 0) - (0.3 if y == 15 else 0) - (x - 2) * 0.015
            c.p(x, y, tom(E['pedra'], v, x, y))
    for yy, l in enumerate(ROBO_CASCA.strip('\n').split('\n')):
        for xx, ch in enumerate(l):
            if ch == '.':
                continue
            x, y = 2 + xx, yy
            if ch == '#':
                col = p[0]
            elif ch == '*':
                col = E['brilho'][3] if not especial else E['brilho'][4]
            else:
                v = 0.92 - xx * 0.045 - yy * 0.015 + (h(x, y, s) - 0.5) * 0.12
                col = tom(p, v, x, y)
                if ruido(x, y, s + 3, 2.5) > 0.64:
                    col = tom(f[1:], v, x, y)
            c.p(x, y, col)


def caldeirao(c, E, s):
    # ALCHEMY: pequena cuba com borda de metal; o meio é transparente (mostra a água)
    m = E['metal']
    piso_base(c, E, s, 0)
    for y in range(3, 15):
        for x in range(2, 14):
            d = math.hypot((x - 7.5) / 6.0, (y - 9) / 6.0)
            if d < 1.0:
                col = tom(m, 0.65 - (x - 2) * 0.04 + (0.1 if y < 9 else -0.1), x, y)
                c.p(x, y, col)
    for y in range(4, 10):
        for x in range(4, 12):
            d = math.hypot((x - 7.5) / 3.6, (y - 6.5) / 2.6)
            if d < 1.0:
                c.img.putpixel((c.ox + x, c.oy + y), (0, 0, 0, 0))
    c.p(3, 12, m[1])
    c.p(12, 12, m[1])


def barricada(c, E, s):
    md = E['madeira']
    piso_base(c, E, s, 0)
    for k, y in enumerate((3, 7, 11)):
        for x in range(1, 15):
            yy = y + (x * (1 if k % 2 else -1)) // 6
            for d in range(3):
                c.p(x, yy + d, tom(md, 0.65 - d * 0.25 + (h(x, y, s) - 0.5) * 0.15, x, yy + d))
    for x in (3, 11):
        for y in range(1, 15):
            c.p(x, y, md[1] if y % 3 else E['metal'][3])


def mato_alto(c, E, s, alt, camada):
    # camada: 'fundo' (terreno, célula inteira), 'frente' (raised_terrain, por cima do herói),
    #         'pontas' (beiral, linhas 8..15 da célula de cima)
    g, b = E['grama'], E['brilho']
    hastes = []
    n = 9 if not alt else 8
    for k in range(n):
        x = 1 + int((k + h(k, s, 1) * 0.8) * 14 / n)
        alto = 13 + int(h(k, s, 2) * 6)
        hastes.append((x, alto, k))
    if camada == 'fundo':
        piso_grama(c, E, s, alt)
        for (x, alto, k) in hastes:
            for y in range(max(0, 16 - alto), 16):
                c.p(x, y, g[2] if y > 8 else g[3])
            c.p(x - 1, 15, g[1])
        return
    if camada == 'frente':
        c.limpar()
        for (x, alto, k) in hastes:
            if k % 2 == 0:
                continue
            for y in range(1 + int(h(k, s, 5) * 3), 11):
                c.p(x + (1 if y < 4 and k % 3 == 0 else 0), y, g[4] if y < 5 else g[3])
            c.p(x, 1 + int(h(k, s, 5) * 3), b[3] if not alt else g[5])
        return
    if camada == 'pontas':
        c.limpar()
        for (x, alto, k) in hastes:
            topo = 16 - (alto - 13) - 2
            for y in range(topo, 16):
                c.p(x, y, g[4] if y < topo + 2 else g[3])
            c.p(x, topo, b[3] if (k % 2 == 1 and not alt) else g[5])


def mato_pisado(c, E, s, alt, camada):
    g = E['grama']
    if camada == 'fundo':
        piso_grama(c, E, s + 1, alt)
        for k in range(10):
            x, y = int(h(k, s, 11) * 14) + 1, int(h(k, s, 12) * 12) + 3
            c.lin(x, y, x + 2, y + 1, g[2])
        return
    c.limpar()
    if camada == 'frente':
        for k in range(5):
            x = 1 + k * 3
            for y in range(7, 11):
                c.p(x + (y - 7) // 2, y, g[3])
        return
    if camada == 'pontas':
        for k in range(4):
            x = 2 + k * 4
            c.p(x, 15, g[3])
            c.p(x + 1, 14, g[4])


# ---------------------------------------------------------------- montagem do tileset

def gerar(E):
    img = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    S = 1000

    def cel(i):
        return Cel(img, i)

    # chão
    piso_base(cel(FLOOR), E, S + 1, 0)
    piso_base(cel(FLOOR_ALT_1), E, S + 2, 1)
    piso_base(cel(FLOOR_ALT_2), E, S + 3, 0)
    ralo(cel(FLOOR_ALT_2), E, S + 3)
    piso_musgo(cel(FLOOR_DECO), E, S + 4)
    piso_musgo(cel(FLOOR_DECO_ALT), E, S + 5, True)
    piso_grama(cel(GRASS), E, S + 6)
    piso_grama(cel(GRASS_ALT), E, S + 7, True)
    piso_brasas(cel(EMBERS), E, S + 8)
    piso_brasas(cel(EMBERS_ALT), E, S + 9, True)
    piso_especial(cel(FLOOR_SP), E, S + 10)
    piso_especial(cel(FLOOR_SP_ALT), E, S + 11, True)
    piso_musgo(cel(MINE_DECO_HEAVY), E, S + 12)
    piso_musgo(cel(MINE_DECO_HEAVY_ALT), E, S + 13, True)
    escada(cel(ENTRANCE), E, S + 14, False)
    escada(cel(EXIT), E, S + 15, True)
    escada(cel(ENTRANCE_SP), E, S + 16, False, especial=True)
    poco(cel(WELL), E, S + 17, False)
    poco(cel(EMPTY_WELL), E, S + 18, True)
    pedestal(cel(PEDESTAL), E, S + 19)

    abismo(cel(CHASM), E, S + 20, 'nada')
    abismo(cel(CHASM + 1), E, S + 21, 'piso')
    abismo(cel(CHASM + 2), E, S + 22, 'sp')
    abismo(cel(CHASM + 3), E, S + 23, 'parede')
    abismo(cel(CHASM + 4), E, S + 24, 'agua')

    for f in range(16):
        borda_agua(cel(WATER + f), E, S + 30 + f, f)

    # paredes planas (modo de visão plana)
    for (i, var) in ((0, 0), (4, 1)):
        c = cel(FLAT + i)
        face_parede(c, E, S + 40 + i, False, False, 'cano' if var else 'lisa')
        tampa(c, E, S + 40 + i, False, False)
    for (i, alt) in ((1, False), (5, True)):
        c = cel(FLAT + i)
        face_parede(c, E, S + 50 + i, False, False)
        face_saida_cano(c, E, S + 50 + i, alt)
    for i in (2, 6):
        face_estante(cel(FLAT + i), E, S + 60 + i, False, False)
    porta_frente(cel(FLAT + 8), E, S + 70, 'fechada')
    porta_frente(cel(FLAT + 9), E, S + 71, 'aberta')
    porta_frente(cel(FLAT + 10), E, S + 72, 'trancada')
    porta_frente(cel(FLAT + 11), E, S + 73, 'cristal')
    saida_portao(cel(FLAT + 12), E, S + 74, False)
    saida_portao(cel(FLAT + 13), E, S + 75, True)

    # objetos planos
    caldeirao(cel(FLAT_OTHER + 0), E, S + 80)
    barricada(cel(FLAT_OTHER + 1), E, S + 81)
    mato_alto(cel(FLAT_OTHER + 2), E, S + 82, False, 'fundo')
    mato_pisado(cel(FLAT_OTHER + 3), E, S + 83, False, 'fundo')
    mato_alto(cel(FLAT_OTHER + 5), E, S + 85, True, 'fundo')
    mato_pisado(cel(FLAT_OTHER + 6), E, S + 86, True, 'fundo')
    for (i, esp) in ((8, False), (9, True)):
        c = cel(FLAT_OTHER + i)
        piso_base(c, E, S + 88 + i, 0) if not esp else piso_especial(c, E, S + 88 + i)
        estatua(c, E, S + 88 + i, esp)
    for (i, alt) in ((10, False), (11, True)):
        c = cel(FLAT_OTHER + i)
        piso_base(c, E, S + 90 + i, 0)
        barril(c, E, S + 90 + i, alt)

    # faces das paredes (+1 abre à direita, +2 abre à esquerda)
    for v in range(4):
        d, e = bool(v & 1), bool(v & 2)
        face_parede(cel(RAISED_WALL + v), E, S + 100 + v, d, e)
        face_parede(cel(RAISED_WALL + 16 + v), E, S + 110 + v, d, e, 'cano')
        c = cel(RAISED_WALL + 4 + v)
        face_parede(c, E, S + 120 + v, d, e)
        face_saida_cano(c, E, S + 120, False)
        c = cel(RAISED_WALL + 20 + v)
        face_parede(c, E, S + 130 + v, d, e)
        face_saida_cano(c, E, S + 130, True)
        face_batente(cel(RAISED_WALL + 8 + v), E, S + 140 + v, d, e)
        face_batente(cel(RAISED_WALL + 24 + v), E, S + 150 + v, d, e)
        face_estante(cel(RAISED_WALL + 12 + v), E, S + 160, d, e)
        face_estante(cel(RAISED_WALL + 28 + v), E, S + 170, d, e)

    # portas
    porta_frente(cel(RAISED_DOOR + 0), E, S + 180, 'fechada')
    porta_frente(cel(RAISED_DOOR + 1), E, S + 181, 'aberta')
    porta_frente(cel(RAISED_DOOR + 2), E, S + 182, 'trancada')
    porta_frente(cel(RAISED_DOOR + 3), E, S + 183, 'cristal')
    porta_lado_piso(cel(RAISED_DOOR + 4), E, S + 184)

    # objetos em pé
    c = cel(RAISED_OTHER + 0); caldeirao(c, E, S + 190)
    c = cel(RAISED_OTHER + 1); barricada(c, E, S + 191)
    mato_alto(cel(RAISED_OTHER + 2), E, S + 82, False, 'fundo')
    mato_pisado(cel(RAISED_OTHER + 3), E, S + 83, False, 'fundo')
    mato_alto(cel(RAISED_OTHER + 5), E, S + 85, True, 'fundo')
    mato_pisado(cel(RAISED_OTHER + 6), E, S + 86, True, 'fundo')
    for (i, esp) in ((8, False), (9, True)):
        c = cel(RAISED_OTHER + i)
        piso_base(c, E, S + 192 + i, 0) if not esp else piso_especial(c, E, S + 192 + i)
        estatua(c, E, S + 192 + i, esp)
    for (i, alt) in ((10, False), (11, True)):
        c = cel(RAISED_OTHER + i)
        piso_base(c, E, S + 200 + i, 0)
        barril(c, E, S + 200 + i, alt)

    # topo das paredes e beirais pela geometria
    for i in list(range(WALLS_INTERNAL, WALLS_INTERNAL + 48)) + list(range(WALLS_OVERHANG, WALLS_OVERHANG + 16)):
        borda_por_geometria(cel(i), E, S + i)
    # beirais com porta lateral: aberta 16, fechada 20, trancada 24, cristal 28
    for k, estado in ((16, 'aberta'), (20, 'fechada'), (24, 'trancada'), (28, 'cristal')):
        for v in range(4):
            c = cel(WALLS_OVERHANG + k + v)
            borda_por_geometria(c, E, S + 300 + v)
            porta_lado(c, E, S + 310, estado, 0, 4)
    # porta: beirais e folhas laterais
    beiral_porta(cel(DOOR_OVERHANG + 0), E, S + 320, 'fechada')
    beiral_porta(cel(DOOR_OVERHANG + 1), E, S + 321, 'aberta')
    beiral_porta(cel(DOOR_OVERHANG + 2), E, S + 322, 'cristal')
    for k, estado in ((3, 'fechada'), (4, 'trancada'), (5, 'cristal')):
        c = cel(DOOR_OVERHANG + k)
        porta_lado(c, E, S + 330 + k, estado, 7, 15)
    c = cel(DOOR_OVERHANG + 6)
    for x in range(16):
        c.p(x, 0, E['borda'][3])
        c.p(x, 1, E['borda'][0])

    # pontas dos objetos altos na célula de cima
    c = cel(OTHER_OVERHANG + 0)
    for x in range(4, 12):
        c.p(x, 15, E['metal'][3])
    c = cel(OTHER_OVERHANG + 1)
    for x in (3, 11):
        for y in range(12, 16):
            c.p(x, y, E['madeira'][2])
    mato_alto(cel(OTHER_OVERHANG + 2), E, S + 82, False, 'pontas')
    mato_pisado(cel(OTHER_OVERHANG + 3), E, S + 83, False, 'pontas')
    mato_alto(cel(OTHER_OVERHANG + 5), E, S + 85, True, 'pontas')
    mato_pisado(cel(OTHER_OVERHANG + 6), E, S + 86, True, 'pontas')
    for (i, esp) in ((8, False), (9, True)):
        c = cel(OTHER_OVERHANG + i)
        p = E['pedra'] if not esp else E['metal']
        for x in range(6, 9):
            c.p(x, 15, p[3])
        c.p(7, 14, p[4])
    return img


def beiral_porta(c, E, s, estado):
    # linhas 12..15 da célula acima de uma porta frontal: verga do batente e topo da folha
    m = E['metal']
    for y in range(12, 16):
        c.p(0, y, m[2]); c.p(1, y, m[0]); c.p(14, y, m[0]); c.p(15, y, m[2])
    for x in range(0, 16):
        c.p(x, 12, m[1])
    if estado == 'aberta':
        return
    for y in range(13, 16):
        for x in range(2, 14):
            c.p(x, y, tom(m if estado != 'cristal' else E['brilho'], 0.55 - (y - 13) * 0.1, x, y))
    for x in range(2, 14):
        c.p(x, 13, m[4] if estado != 'cristal' else E['brilho'][4])


def saida_portao(c, E, s, trancada):
    m = E['metal']
    face_parede(c, E, s, False, False)
    c.ret(2, 4, 13, 15, (0, 0, 0, 255))
    for y in range(4, 16):
        c.p(2, y, m[3]); c.p(13, y, m[1])
    if trancada:
        for x in range(3, 13, 3):
            for y in range(4, 16):
                c.p(x, y, m[3] if y % 4 else m[4])
        for x in range(3, 13):
            c.p(x, 9, m[2])
        c.ret(6, 8, 9, 10, E['brasa'][3])


def raised_linha(E, img, regiao):
    # 8 células da região em raised_terrain.png: 0 mato alto, 1 pisado, 2 mato alt, 3 pisado alt, 4 batente
    for k, (fn, alt) in enumerate(((mato_alto, False), (mato_pisado, False), (mato_alto, True), (mato_pisado, True))):
        c = Cel(img, regiao * 8 + k, cols=8)
        c.limpar()
        fn(c, E, 1000 + [82, 83, 85, 86][k], alt, 'frente')
    c = Cel(img, regiao * 8 + 4, cols=8)
    c.limpar()
    m = E['metal']
    for y in range(0, 12):
        c.p(0, y, m[2]); c.p(1, y, m[0]); c.p(14, y, m[0]); c.p(15, y, m[2])


def features_linha(E, tiles, img, regiao):
    # terrain_features.png: linha 8 + regiao. Objetos desenhados por cima do terreno (sem o chão).
    base = 128 + 16 * regiao
    S = 1000
    for k in range(16):
        Cel(img, base + k).limpar()

    def cel(k):
        return Cel(img, base + k, sem_piso=True)
    mato_alto(cel(0), E, S + 82, False, 'fundo')
    mato_alto(cel(1), E, S + 85, True, 'fundo')
    mato_pisado(cel(2), E, S + 83, False, 'fundo')
    mato_pisado(cel(3), E, S + 86, True, 'fundo')
    piso_grama(cel(4), E, S + 6)
    piso_grama(cel(5), E, S + 7, True)
    barricada(cel(6), E, S + 191)
    caldeirao(cel(7), E, S + 190)
    estatua(cel(8), E, S + 200)
    barril(cel(9), E, S + 210, False)
    barril(cel(10), E, S + 211, True)
    for k, i in ((11, RAISED_DOOR), (12, RAISED_DOOR + 2), (13, RAISED_DOOR + 3)):
        cel(k).copiar_de(Cel(tiles, i))


def brasas_features(E, img):
    # células 208/209: brasas por cima do chão queimado (iguais em todas as regiões)
    for k in range(2):
        c = Cel(img, 208 + k, sem_piso=True)
        c.limpar()
        br = E['brasa']
        for j in range(9 + k * 3):
            x, y = int(h(k, j, 61) * 15), int(h(k, j, 62) * 15)
            c.p(x, y, br[2 + int(h(k, j, 63) * 3)])
            if h(k, j, 64) < 0.3:
                c.p(x + 1, y, br[1])


REGIOES = {'esgoto': ('sewers', 0, 0)}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--saida', default=ENV)
    ap.add_argument('--estilo', default=None)
    a = ap.parse_args()
    os.makedirs(a.saida, exist_ok=True)
    nomes = [a.estilo] if a.estilo else list(REGIOES)
    for n in nomes:
        E = ESTILOS[n]
        img = gerar(E)
        arq, regiao, agua = REGIOES.get(n, (n, 0, 0))
        img.save(os.path.join(a.saida, 'tiles_%s.png' % arq))
        textura_agua(E, agua).save(os.path.join(a.saida, 'water%d.png' % agua))
        raised_path = os.path.join(a.saida, 'raised_terrain.png')
        base = os.path.join(ENV, 'raised_terrain.png')
        rimg = Image.open(raised_path if os.path.exists(raised_path) else base).convert('RGBA')
        raised_linha(E, rimg, regiao)
        rimg.save(raised_path)
        feat_path = os.path.join(a.saida, 'terrain_features.png')
        base = os.path.join(ENV, 'terrain_features.png')
        fimg = Image.open(feat_path if os.path.exists(feat_path) else base).convert('RGBA')
        features_linha(E, img, fimg, regiao)
        if regiao == 0:
            brasas_features(E, fimg)
        fimg.save(feat_path)
        print('gravado', n)


if __name__ == '__main__':
    main()
