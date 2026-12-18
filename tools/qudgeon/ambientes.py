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

# Modo chapado (estilo que pende para o lado Qud): sem pontilhado, cada material com poucos tons fortes.
PLANO = False


def usar(E):
    global PLANO
    PLANO = bool(E.get('plano'))


def tom(r, v, x, y):
    # v em 0..1 escolhe um tom da rampa com pontilhado ordenado (ou o tom mais perto, no modo chapado)
    v = max(0.0, min(0.999, v))
    f = v * (len(r) - 1)
    if PLANO:
        return r[min(len(r) - 1, int(f + 0.5))]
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
#   laje              lajes_planas: junta, base, base alternada, aresta, marca, marca clara
#   topo              miolo do topo das paredes (era preto): [0] pedrinhas, [1] cor chapada
#   musgo, grama      chão com musgo      metal   portas, grades        ferrugem  manchas e escorridos
#   brilho            seiva/luz da região agua    água (fundo -> espuma) madeira   estantes, barricadas
#   livros            lombadas            pedra   estátuas, pedestal    brasa      chão queimado

ESTILOS = {}

# Base comum (era a direção A, "Ferrugem e Seiva"): as outras regiões herdam daqui o que não redefinem.
ESTILOS['base'] = dict(
    nome='base',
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

# Direção B, "Pedra e Micélio" (escolhida pelo Alisson), no modo chapado que pende para o lado Qud:
# poucas marcas no chão, cores fortes, poucos tons por material e sem pontilhado.
# Leitura no celular (pedido do Alisson, "escuro e confuso"): o chão fica num tom médio e pouco saturado, bem acima
# do preto de fora; o miolo do topo das paredes ganha uma cor escura da região (chave topo) em vez de preto; paredes
# e bichos ficam mais claros e mais saturados que o chão.
# Cada região é mais estranha que a anterior: pedra e fungos, salinas de cristal, floresta de fungos,
# cantaria tomada por carne e olhos, e no fundo as paredes vivas da Maré.

# 1. Esgoto: galerias de pedra verde-azulada tomadas pelo Coro do Micélio; fungos magenta e brilho ciano.
ESTILOS['esgoto'] = dict(ESTILOS['base'],
    nome='esgoto', plano=True,
    chao=hexa('#2e3f42'),
    piso=rampa('#1c2729', '#243235', '#4c6466', '#6c8888', '#86a8a8', '#c0d8d0'),
    piso_junta=hexa('#1c2729'),
    topo=rampa('#0f1d1e', '#162b2b', '#1d3a38', '#2f7466', '#4fa588', '#86d4a8'),
    parede=rampa('#0f2426', '#1d4743', '#1d4743', '#2f7466', '#4fa588', '#86d4a8'),
    borda=rampa('#060a0b', '#1d4743', '#2f7466', '#4fa588', '#86d4a8', '#c4f5cc'),
    musgo=rampa('#0f2a22', '#1a4a36', '#2c7a4c', '#4cb05e', '#8ae07a'),
    grama=rampa('#0a1f1c', '#123a33', '#1d6a55', '#2ea57a', '#5fd8a0', '#b4ffd8'),
    ferrugem=rampa('#0c1a1a', '#143030', '#1d4743', '#2f7466', '#4fa588'),
    brilho=rampa('#0a2c4a', '#126a96', '#1fa8d8', '#5fe0ff', '#b8f8ff', '#ffffff'),
    agua=rampa('#04070f', '#081428', '#0f2a55', '#1e5aa8', '#4aa0f0', '#a8dcff'),
    fungos=rampa('#3a0f50', '#7a1f9a', '#c03ad8', '#ff78f0', '#ffd0fa'),
    madeira=rampa('#1a0f08', '#3a2212', '#6a3e1c', '#9a6228', '#c88a3c', '#f0b860'),
    metal=rampa('#0e1114', '#22303a', '#3e5664', '#6a8a98', '#a8c4cc', '#e8f4f4'),
    pedra=rampa('#0f1a1c', '#1f3a3a', '#3a6460', '#5f9488', '#94c8b4', '#d0f0e0'),
    laje=rampa('#1e2a2c', '#2e4042', '#33474a', '#40585a', '#5f7e7c', '#a0c0b8'),
    padrao_parede='pedra_bruta', padrao_piso='lajes_planas',
    deco_parede='bueiro', porta='madeira', barril='madeira', estatua='idolo', poco='pedra',
)

# 2. Prisão: as salinas da Vigília de Sal. Blocos de sal rosado, crosta branca escorrendo, cristais
# magenta brotando das paredes, juncos de sal no chão e salmoura verde.
ESTILOS['prisao'] = dict(ESTILOS['base'],
    nome='prisao', plano=True,
    chao=hexa('#43363e'),
    piso=rampa('#2a2128', '#342831', '#6a5664', '#9a8490', '#d8c0c8', '#ffffff'),
    piso_junta=hexa('#2a2128'),
    topo=rampa('#160d12', '#22141c', '#2e1c26', '#8a6474', '#c49aa8', '#f4dce2'),
    parede=rampa('#24161e', '#4e3644', '#4e3644', '#8a6474', '#c49aa8', '#f4dce2'),
    borda=rampa('#0c080a', '#4e3644', '#8a6474', '#c49aa8', '#f0d4dc', '#ffffff'),
    musgo=rampa('#3a3038', '#7a6a74', '#c0b0b8', '#f0e8ec', '#ffffff'),
    grama=rampa('#1f1c10', '#3a3418', '#6a5e28', '#a89440', '#e0cc6a', '#fff4b0'),
    ferrugem=rampa('#1a1216', '#2e2028', '#4e3644', '#8a6474', '#c49aa8'),
    brilho=rampa('#3a0a2a', '#7a1a5a', '#c03a90', '#ff70c8', '#ffc0e8', '#ffffff'),
    agua=rampa('#040a08', '#0a1a16', '#14362c', '#2a7058', '#6ac8a0', '#d8fff0'),
    fungos=rampa('#3a0a2a', '#7a1a5a', '#c03a90', '#ff70c8', '#ffc0e8'),
    metal=rampa('#0e1014', '#262c36', '#46505e', '#7a8898', '#b8c4d0', '#f0f4f8'),
    pedra=rampa('#1a1218', '#3a2a34', '#5e4654', '#8e6e7e', '#c4a2b0', '#f4dce4'),
    madeira=rampa('#1a120c', '#36261a', '#5a4028', '#86603a', '#b48650', '#e0b070'),
    laje=rampa('#2e242b', '#43363e', '#4a3c45', '#5a4a54', '#8a7482', '#d8c0c8'),
    padrao_parede='blocos', padrao_piso='lajes_planas', canos=False, crosta=True,
    marcas=('cristal', 'ponto', 'ponto', 'pedra'),
    deco_parede='cristal', deco='gaiola', estatua='robo',
)

# 3. Cavernas: a floresta de fungos. Rocha violeta com orelhas-de-pau acesas, cogumelos altos de chapéu
# laranja, esporos amarelo-esverdeados no chão e água roxa.
ESTILOS['cavernas'] = dict(ESTILOS['base'],
    nome='cavernas', plano=True,
    chao=hexa('#3b2d24'),
    piso=rampa('#251b14', '#2e221a', '#5e4a38', '#7e6448', '#e0b040', '#fff0a0'),
    piso_junta=hexa('#251b14'),
    topo=rampa('#120c16', '#1e1526', '#2a1e36', '#56406a', '#86689c', '#c0a2d4'),
    parede=rampa('#160f1c', '#34243e', '#34243e', '#56406a', '#86689c', '#c0a2d4'),
    borda=rampa('#0a070c', '#34243e', '#56406a', '#86689c', '#c0a2d4', '#f0e0ff'),
    musgo=rampa('#1a2a0a', '#3a5a12', '#6a9a1a', '#a8e02a', '#e8ff8a'),
    grama=rampa('#141a08', '#2c3a10', '#4e6a18', '#86b026', '#c8f04a', '#f4ffb0'),
    ferrugem=rampa('#140e18', '#24182c', '#34243e', '#56406a', '#86689c'),
    brilho=rampa('#2a3a0a', '#5a8a12', '#9ad81a', '#d8ff4a', '#f8ffb0', '#ffffff'),
    agua=rampa('#06040a', '#120c1e', '#26183e', '#46307a', '#8a6ad0', '#d8c8ff'),
    fungos=rampa('#4a1a08', '#8a3a10', '#d06a1a', '#ffa040', '#ffe0a0'),
    madeira=rampa('#1a0f08', '#3a2212', '#6a3e1c', '#9a6228', '#c88a3c', '#f0b860'),
    metal=rampa('#0e0c12', '#26222e', '#46404e', '#7a7084', '#b4aabc', '#f0eaf4'),
    pedra=rampa('#140e18', '#2e2238', '#4e3e5c', '#7a6488', '#ae96bc', '#e4d4f0'),
    laje=rampa('#2a1f18', '#3d2e24', '#443328', '#544032', '#7a6048', '#e0b040'),
    padrao_parede='rocha', padrao_piso='lajes_planas', borda_aspera=True,
    marcas=('esporo', 'ponto', 'virgula', 'pedra'), mato_ponta='chapeu',
    deco_parede='cogumelo', deco='estrutura', estatua='robo', porta='madeira', poco='pedra',
)
# minas da missão do ferreiro: mesma floresta, com outro brilho
ESTILOS['cavernas_cristal'] = dict(ESTILOS['cavernas'], nome='cavernas_cristal', mina='cristal',
    brilho=rampa('#2a0a4a', '#5a1a96', '#9a3ad8', '#d07aff', '#f0c8ff', '#ffffff'))
ESTILOS['cavernas_gnoll'] = dict(ESTILOS['cavernas'], nome='cavernas_gnoll', mina='pedregulho',
    brilho=rampa('#4a1a00', '#8a3a00', '#d06a10', '#ffa040', '#ffe0a0', '#ffffff'))

# 4. Metrópole Anã: a cantaria dos anões, com latão, sendo tomada por carne: tumores nas juntas,
# olhos abertos nas paredes, hastes com olhinhos no lugar do mato e água cor de vinho.
ESTILOS['cidade'] = dict(ESTILOS['base'],
    nome='cidade', plano=True,
    chao=hexa('#3c3038'),
    piso=rampa('#1c1519', '#271e24', '#3c3038', '#45373f', '#5a4852', '#7a6470'),
    piso_junta=hexa('#1c1519'),
    topo=rampa('#0e0a10', '#1a1420', '#241c2c', '#5c5468', '#8c84a0', '#c8c0da'),
    parede=rampa('#1a1620', '#38323f', '#38323f', '#5c5468', '#8c84a0', '#c8c0da'),
    borda=rampa('#0c0804', '#4a3410', '#7a5a1a', '#b08a2a', '#e0c050', '#fff0a0'),
    musgo=rampa('#2a0a14', '#5a1a2a', '#9a2a44', '#e05070', '#ffa0b0'),
    grama=rampa('#200a12', '#4a1424', '#7a2238', '#b03a52', '#e86a7a', '#ffc0c8'),
    ferrugem=rampa('#141018', '#221c28', '#38323f', '#5c5468', '#8c84a0'),
    brilho=rampa('#3a2a00', '#7a5a00', '#c09a10', '#f0d040', '#fff4a0', '#ffffff'),
    agua=rampa('#0a0306', '#1c0810', '#3a1020', '#6a1e3a', '#b04a6a', '#ffb0c8'),
    carne=rampa('#3a0a1a', '#7a1a34', '#c03a5a', '#ff7a8a', '#ffd0d0'),
    fungos=rampa('#3a0a1a', '#7a1a34', '#c03a5a', '#ff7a8a', '#ffd0d0'),
    metal=rampa('#140c04', '#3a2810', '#6a4a1a', '#a07a2a', '#d8b048', '#fff0a0'),
    madeira=rampa('#1e140e', '#352218', '#4e3222', '#6a452e', '#885b3c', '#a8744c'),
    pedra=rampa('#1a1620', '#38323f', '#5c5468', '#8c84a0', '#b8b0cc', '#e8e2f4'),
    padrao_parede='cantaria', padrao_piso='mosaico', mato_ponta='olho',
    deco_parede='olho', deco='pedestal_chama', estatua='anao',
)

# 5. Salões: perto do fundo a parede é Maré viva, micromáquinas que formam carne iridescente; veios
# amarelos acesos, olhos, filamentos de cromo e um lago de metal líquido.
ESTILOS['saloes'] = dict(ESTILOS['base'],
    nome='saloes', plano=True,
    chao=hexa('#382a46'),
    piso=rampa('#1a1222', '#2a1f36', '#382a46', '#40304f', '#4c3a5e', '#6a5482'),
    piso_junta=hexa('#2a1f36'),
    topo=rampa('#0e0816', '#1a1028', '#24163a', '#4a2a70', '#7a4ab0', '#c08af0'),
    parede=rampa('#100a18', '#22143a', '#3a2260', '#4a2a70', '#7a4ab0', '#c08af0'),
    borda=rampa('#06040a', '#4a1a5a', '#8a2a8a', '#d04ac0', '#ff8ae0', '#ffe0ff'),
    musgo=rampa('#1a1a20', '#3a3a46', '#6a6a7a', '#a8a8b8', '#e8e8f0'),
    grama=rampa('#0a2a2a', '#145a5a', '#1fa0a0', '#4ae0d0', '#a0fff0', '#ffffff'),
    ferrugem=rampa('#1a0a14', '#3a1028', '#6a1a44', '#a02a6a', '#d04a9a'),
    brilho=rampa('#3a1a00', '#8a4a00', '#e09a00', '#ffd040', '#fff0a0', '#ffffff'),
    agua=rampa('#0a0a0e', '#1a1a22', '#3a3a48', '#6a6a80', '#b0b0c8', '#ffffff'),
    carne=rampa('#2a0a3a', '#5a1a6a', '#9a3aa8', '#e07ae0', '#ffd0ff'),
    fungos=rampa('#0a2a2a', '#145a5a', '#1fa0a0', '#4ae0d0', '#a0fff0'),
    metal=rampa('#100c14', '#241c2e', '#3e3250', '#64547e', '#9a88b4', '#e0d4f0'),
    pedra=rampa('#140c18', '#2e1e38', '#4e345c', '#7a5488', '#ae86bc', '#e4c4f0'),
    padrao_parede='mare', padrao_piso='hexagonos',
    deco_parede='veia', deco='escombro', estatua='pilar',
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
    elif E['padrao_piso'] == 'glifos':
        piso_glifos(c, E, s + variante * 13, variante)
    elif E['padrao_piso'] == 'lajes_planas':
        lajes_planas(c, E, s + variante * 13, variante)
    elif E['padrao_piso'] == 'pedras':
        pedras(c, E, s + variante * 13)
    elif E['padrao_piso'] == 'terra':
        piso_terra(c, E, s + variante * 13, variante)
    elif E['padrao_piso'] == 'mosaico':
        piso_mosaico(c, E, s, variante)
    elif E['padrao_piso'] == 'hexagonos':
        piso_hex(c, E, s + variante * 7, variante)
    elif E['padrao_piso'] == 'tacos':
        for by in range(4):
            off = 4 if by % 2 else 0
            for bx in range(-1, 3):
                x0 = bx * 8 + off
                v0 = 0.4 + (h(bx, by, s + variante) - 0.5) * 0.18
                textura_laje(c, E, s + bx * 4 + by, max(0, x0), by * 4, min(15, x0 + 6), by * 4 + 2, base=v0, var=0.2)
                if 0 <= x0 + 7 < 16:
                    for y in range(by * 4, by * 4 + 4):
                        c.p(x0 + 7, y, junta)
            for x in range(16):
                c.p(x, by * 4 + 3, junta)
        if variante == 1:
            mancha(c, E, s + 9, 4 + h(s, 1) * 8, 10, 2.5, E['musgo'][0:2], 0.45)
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


def piso_glifos(c, E, s, variante):
    # chão quase preto com poucas marcas de um ou dois tons (pedrinhas, pontos, uma rachadura),
    # como num mapa de terminal; as marcas evitam a borda para a repetição não formar grade
    r = E['piso']
    c.ret(0, 0, 15, 15, E['chao'])
    marcas = E.get('marcas', ('pedra', 'ponto', 'ponto', 'virgula'))
    n = (2, 3, 2)[variante % 3]
    usados = []
    for k in range(n):
        for tent in range(8):
            x = 1 + int(h(k, tent, s) * 13)
            y = 1 + int(h(k, tent, s + 1) * 13)
            if all(abs(x - a) + abs(y - b) > 5 for (a, b) in usados):
                break
        usados.append((x, y))
        tipo = marcas[int(h(k, 9, s + 2) * len(marcas))]
        if tipo == 'pedra':
            c.p(x, y, r[2]); c.p(x + 1, y, r[1]); c.p(x + 1, y + 1, r[0])
        elif tipo == 'ponto':
            c.p(x, y, r[0] if h(x, y, s + 3) < 0.5 else r[1])
        elif tipo == 'risco':
            for d in range(3):
                c.p(x + d, y + (d == 1), r[0])
        elif tipo == 'virgula':
            c.p(x, y, r[2]); c.p(x - 1, y + 1, r[1])
        elif tipo == 'osso':
            c.p(x, y, r[3]); c.p(x + 1, y, r[2]); c.p(x + 2, y, r[3])
        elif tipo == 'cristal':
            c.p(x, y, r[3]); c.p(x - 1, y, r[1]); c.p(x + 1, y, r[1]); c.p(x, y - 1, r[2]); c.p(x, y + 1, r[1])
        elif tipo == 'esporo':
            b = E['brilho']
            c.p(x, y, b[2]); c.p(x + 2, y + 1, b[1]); c.p(x + 1, y + 2, b[3])
        elif tipo == 'veia':
            cn = E.get('carne', E['brilho'])
            for d in range(4):
                c.p(x + d, y + (1 if d in (1, 2) else 0), cn[1])
            c.p(x + 1, y + 1, cn[2])
    if variante == 2:
        # raro: um tufo de fungo ou um ossinho
        x, y = 5 + int(h(s, 3) * 5), 6 + int(h(s, 4) * 4)
        fg = E.get('fungos', E['brilho'])
        c.p(x, y, fg[3]); c.p(x + 1, y, fg[2]); c.p(x, y + 1, fg[1]); c.p(x + 3, y + 1, fg[2])


def lajes_planas(c, E, s, variante):
    # lajes grandes de cor chapada (escolha do Alisson): junta um tom abaixo, aresta um tom acima em cima e à
    # esquerda, poucas marcas. Rampa laje: junta, base, base alternada, aresta, marca, marca clara.
    r = E['laje']
    if variante == 1:
        lajes = [(0, 0, 14, 6), (0, 8, 6, 14), (8, 8, 14, 14)]
    else:
        lajes = [(0, 0, 6, 6), (8, 0, 14, 6), (0, 8, 6, 14), (8, 8, 14, 14)]
    c.ret(0, 0, 15, 15, r[0])
    for k, (x0, y0, x1, y1) in enumerate(lajes):
        c.ret(x0, y0, x1, y1, r[1] if h(k, variante, s) < 0.6 else r[2])
        for x in range(x0, x1 + 1):
            c.p(x, y0, r[3])
        for y in range(y0, y1 + 1):
            c.p(x0, y, r[3])
        if h(k, 2, s) < 0.3:
            c.p(x1, y1, r[0])
    marcas = E.get('marcas', ('pedra', 'ponto', 'ponto', 'virgula'))
    for k in range(2 + variante % 2):
        x, y = 2 + int(h(k, 1, s + 7) * 11), 2 + int(h(k, 2, s + 7) * 11)
        tipo = marcas[int(h(k, 9, s + 2) * len(marcas))]
        if tipo == 'pedra':
            c.p(x, y, r[4]); c.p(x + 1, y, r[3]); c.p(x + 1, y + 1, r[0])
        elif tipo == 'virgula':
            c.p(x, y, r[0]); c.p(x - 1, y + 1, r[0])
        elif tipo == 'cristal':
            c.p(x, y, r[5]); c.p(x - 1, y, r[4]); c.p(x + 1, y, r[4]); c.p(x, y - 1, r[4]); c.p(x, y + 1, r[3])
        elif tipo == 'esporo':
            b = E['brilho']
            c.p(x, y, b[3]); c.p(x + 2, y + 1, b[2])
        else:
            c.p(x, y, r[0])
    if variante == 2:
        x, y = 5 + int(h(s, 3) * 5), 6 + int(h(s, 4) * 4)
        fg = E.get('fungos', E['brilho'])
        c.p(x, y, fg[3]); c.p(x + 1, y, fg[2]); c.p(x, y + 1, fg[1]); c.p(x + 3, y + 1, fg[2])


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


def piso_terra(c, E, s, variante):
    # chão de mina: terra batida com pedrinhas; a variante tem um trilho de vagoneta
    r = E['piso']
    for y in range(16):
        for x in range(16):
            v = 0.38 + (ruido(x, y, s, 5) - 0.5) * 0.35 + (h(x, y, s + 2) - 0.5) * 0.08
            c.p(x, y, tom(r, v, x, y))
    for k in range(6):
        x, y = int(h(k, s, 1) * 14) + 1, int(h(k, s, 2) * 14) + 1
        c.p(x, y, r[4]); c.p(x + 1, y, r[3]); c.p(x, y + 1, r[1]); c.p(x + 1, y + 1, r[0])
    if variante == 2:
        m, md = E['metal'], E['madeira']
        for x in range(16):
            for yy in (4, 11):
                c.p(x, yy - 1, md[2]) if x % 4 == 1 else None
            if x % 4 == 1:
                for yy in range(3, 13):
                    c.p(x, yy, md[2] if yy not in (5, 10) else md[3])
            c.p(x, 5, m[4]); c.p(x, 6, m[1])
            c.p(x, 10, m[4]); c.p(x, 11, m[1])


def piso_mosaico(c, E, s, variante):
    # pedra polida em losangos com filete de latão nas juntas
    r, m = E['piso'], E['metal']
    for y in range(16):
        for x in range(16):
            dx, dy = abs(((x + 8) % 16) - 7.5), abs(((y + 8) % 16) - 7.5)
            d = dx + dy
            dentro = d < 7.5
            v = 0.42 + (ruido(x, y, s + (1 if dentro else 2), 4) - 0.5) * 0.18 + (0.08 if dentro else -0.04)
            if abs(d - 7.5) < 0.6:
                if PLANO:
                    # filete discreto (o chão claro não pode virar uma grade que briga com os bichos)
                    c.p(x, y, r[1])
                else:
                    c.p(x, y, m[1] if (x + y) % 2 else m[2])
                continue
            c.p(x, y, tom(r, v, x, y))
    if variante == 2:
        for (x, y) in ((7, 7), (8, 7), (7, 8), (8, 8), (6, 7), (9, 8), (7, 6), (8, 9)):
            c.p(x, y, m[3])
        for (x, y) in ((7, 7), (8, 8)):
            c.p(x, y, m[5])


def piso_hex(c, E, s, variante):
    # placas hexagonais de metal fundido, com rachaduras quentes
    r, b = E['piso'], E['brilho']
    def centro(x, y):
        best = None
        for cy in range(-1, 3):
            for cx in range(-1, 4):
                px = cx * 8 + (4 if cy % 2 else 0)
                py = cy * 7 + 3
                d = math.hypot(x - px, (y - py) * 1.1)
                if best is None or d < best[0]:
                    best = (d, cx, cy, px, py)
        return best
    for y in range(16):
        for x in range(16):
            d, cx, cy, px, py = centro(x, y)
            # distância à borda aproximada pela diferença para o segundo centro
            d2 = min(math.hypot(x - (ccx * 8 + (4 if ccy % 2 else 0)), (y - (ccy * 7 + 3)) * 1.1)
                     for ccy in range(-1, 3) for ccx in range(-1, 4) if (ccx, ccy) != (cx, cy))
            if d2 - d < 1.0:
                c.p(x, y, E['piso_junta'])
                continue
            v = 0.4 + h(cx & 1, cy & 1, s) * 0.15 + (ruido(x, y, s, 3) - 0.5) * 0.15
            if y < py and d > 2:
                v += 0.1
            c.p(x, y, tom(r, v, x, y))
    if variante == 2:
        x, y = 3 + int(h(s, 1) * 8), 2
        for k in range(10):
            c.p(x, y, b[2] if k % 3 else b[3])
            x += 1 if h(k, s, 3) < 0.5 else 0
            y += 1
            if y > 14:
                break


def piso_raro(c, E, s):
    # FLOOR_ALT_2 (5% do chão): um detalhe que quebra a repetição
    if E['padrao_piso'] in ('terra', 'mosaico', 'hexagonos', 'glifos'):
        piso_base(c, E, s, 2)
    elif E['nome'] == 'prisao':
        piso_base(c, E, s, 0)
        mancha(c, E, s + 5, 8, 8, 4.5, E['musgo'][0:3], 0.7)
    else:
        piso_base(c, E, s, 0)
        ralo(c, E, s)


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


def piso_entulho(c, E, s, alt=False):
    # EMPTY_DECO: cascalho e entulho de parede, com um pouco do que cresce na região
    piso_base(c, E, s, 1 if alt else 0)
    p = E['parede']
    pedacos = [(3, 4, 3), (10, 3, 2), (6, 10, 3), (12, 11, 2), (2, 12, 1), (9, 7, 1)]
    if alt:
        pedacos = [(4, 3, 2), (11, 5, 3), (3, 10, 2), (8, 12, 3), (13, 13, 1), (7, 6, 1)]
    for (x, y, t) in pedacos:
        x += int(h(x, y, s) * 2)
        if t >= 2:
            c.ret(x, y, x + t - 1, y + t - 2, p[3])
            for k in range(t):
                c.p(x + k, y - 1, p[4])
                c.p(x + k, y + t - 1, p[1])
            c.p(x + t, y, p[0]); c.p(x + t, y + t - 2, p[0])
        else:
            c.p(x, y, p[3]); c.p(x + 1, y, p[1])
    g = E['musgo']
    for k in range(3):
        x, y = int(h(s, k, 51) * 13) + 1, int(h(s, k, 52) * 13) + 1
        c.p(x, y, g[3]); c.p(x + 1, y, g[2])
    if alt:
        fg = E.get('fungos', E['brilho'])
        x, y = 5 + int(h(s, 1, 53) * 6), 4 + int(h(s, 1, 54) * 6)
        c.p(x, y, fg[3]); c.p(x - 1, y + 1, fg[2]); c.p(x + 1, y + 1, fg[2]); c.p(x, y + 1, fg[1])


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
    usar(E)
    img = Image.new('RGBA', (32, 32))
    s = 300 + fase * 7
    if PLANO:
        for y in range(32):
            for x in range(32):
                img.putpixel((x, y), a[1])
        # ondinhas "~" espalhadas, cada uma com 4 px
        for k in range(9):
            x0 = int(h(k, 1, s) * 32)
            y0 = (k * 7 + int(h(k, 2, s) * 3)) % 32
            cor = a[3] if k % 3 else a[4]
            for (dx, dy) in ((0, 1), (1, 0), (2, 0), (3, 1), (4, 1), (5, 0)):
                img.putpixel(((x0 + dx) % 32, (y0 + dy) % 32), cor if dx < 5 else a[2])
        for k in range(4):
            x, y = int(h(k, s, 1) * 32), int(h(k, s, 2) * 32)
            img.putpixel((x, y), b[3])
        return img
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
                if agua_perto and PLANO:
                    c.p(x, y, a[3])
                elif agua_perto:
                    c.p(x, y, a[5] if h(x, y, s + 9) < 0.55 else E['brilho'][0])
                elif E['padrao_piso'] == 'glifos':
                    c.p(x, y, E['chao'] if h(x, y, s + 3) > 0.06 else piso[1])
                elif E['padrao_piso'] == 'lajes_planas':
                    c.p(x, y, E['laje'][1] if h(x, y, s + 3) > 0.06 else E['laje'][0])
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
            if PLANO:
                comp = (2 + int(h(x, 1, s) * 4)) if h(x, 0, s + 40) < 0.22 else (1 if h(x, 2, s) < 0.5 else 0)
            for yy in range(4, 4 + max(0, comp)):
                c.p(x, yy, tom(g, 0.8 - (yy - 4) * 0.15, x, yy))
        if tipo == 'cano':
            # variante: mais musgo escorrendo e, às vezes, um par de cogumelos roxos numa junta
            for x in range(16):
                comp = int(ruido(x, 5, s + 41, 2.5) * 9) - 3
                if PLANO:
                    comp = (3 + int(h(x, 3, s) * 5)) if h(x, 4, s + 41) < 0.18 else 0
                for yy in range(4, 4 + max(0, comp)):
                    c.p(x, yy, tom(g, 0.75 - (yy - 4) * 0.12, x, yy))
            fg = E['fungos']
            if h(s, 3, 91) < 0.6:
                fx = 3 + int(h(s, 4, 92) * 10)
                fy = (8, 12, 15)[int(h(s, 5, 93) * 3)]
                for (dx, t) in ((0, 1), (2 if fx < 12 else -2, 0)):
                    x = fx + dx
                    y = fy - (1 if t else 0)
                    c.p(x, y - 1, fg[4]) if t else None
                    c.p(x - 1, y, fg[3]); c.p(x, y, fg[4] if not t else fg[3]); c.p(x + 1, y, fg[2])
                    c.p(x, y + 1, fg[1])
    elif E['padrao_parede'] == 'rocha':
        # rocha bruta com estratos inclinados e pedrinhas de minério
        for y in range(4, 15):
            for x in range(16):
                estr = math.sin((y * 1.7 + x * 0.35) + ruido(x, y, s, 4) * 2.0)
                v = 0.45 + estr * 0.12 + (ruido(x, y, s + 3, 3) - 0.5) * 0.3
                c.p(x, y, tom(r, v, x, y))
        for k in range(5):
            x, y = int(h(k, s, 1) * 14) + 1, int(h(k, s, 2) * 9) + 5
            c.p(x, y, r[0]); c.p(x + 1, y, r[1]); c.p(x, y - 1, r[4])
        if tipo == 'cano':
            # viga de escoramento da mina
            md = E['madeira']
            for y in range(4, 15):
                for x in (2, 3, 12, 13):
                    c.p(x, y, md[3] if x in (2, 12) else md[1])
            for x in range(1, 15):
                c.p(x, 5, md[4]); c.p(x, 6, md[2]); c.p(x, 7, md[0])
    elif E['padrao_parede'] == 'cantaria':
        # blocos entalhados grandes e uma faixa de latão
        m = E['metal']
        for (ya, yb, js) in ((4, 8, (7,)), (11, 14, (3, 11))):
            xs = [-1] + list(js) + [16]
            for k in range(len(xs) - 1):
                xa, xb = xs[k] + 1, xs[k + 1] - 1
                if xb >= xa:
                    bloco(c, r, s + k * 5 + ya, max(0, xa), ya, min(15, xb), yb)
                    # entalhe: moldura interna
                    if xb - xa > 5:
                        for x in range(xa + 2, xb - 1):
                            c.p(x, ya + 1, r[1]) if ya + 1 < yb else None
            for j in js:
                for y in range(ya, yb + 1):
                    c.p(j, y, r[0])
        for x in range(16):
            c.p(x, 9, m[4] if x % 4 else m[5])
            c.p(x, 10, m[2])
        if tipo == 'cano':
            f = E['ferrugem']
            for x in range(16):
                if ruido(x, 9, s, 2.5) > 0.5:
                    c.p(x, 9, f[3]); c.p(x, 10, f[2])
                    if h(x, 1, s) < 0.4:
                        c.p(x, 11, f[2])
    elif E['padrao_parede'] == 'mare':
        # massa de micromáquinas: células pequenas que brilham fraco, veios quentes
        b = E['brilho']
        for y in range(4, 15):
            for x in range(16):
                gx, gy = x + (y // 3) % 2 * 1.5, y
                cel_ = ((int(gx / 3) * 7 + int(gy / 3) * 13) % 5) / 5.0
                bord = (int(gx) % 3 == 0) or (gy % 3 == 0)
                v = 0.32 + cel_ * 0.25 + (ruido(x, y, s, 3) - 0.5) * 0.15
                c.p(x, y, r[1] if bord else tom(r, v, x, y))
        for k in range(1 if h(s, 77) < 0.6 else 0):
            x = int(h(k, s, 5) * 14) + 1
            y = 4 + int(h(k, s, 6) * 4)
            while y < 15:
                c.p(x, y, b[1] if h(x, y, s) < 0.7 else b[2])
                y += 1
                x += (1 if h(y, k, s) < 0.35 else (-1 if h(y, k, s) > 0.7 else 0))
                x = max(0, min(15, x))
        if tipo == 'cano':
            for k in range(3):
                x, y = int(h(k, s, 9) * 12) + 2, int(h(k, s, 10) * 7) + 6
                c.p(x, y, b[4]); c.p(x + 1, y, b[3])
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

    if E.get('carne') and E['padrao_parede'] != 'mare' and (tipo == 'cano' or h(s, 7, 60) < 0.5):
        tumores(c, E, s, 2 if tipo == 'cano' else 1)
    f = E['ferrugem']
    if tipo == 'cano' and E['padrao_parede'] in ('blocos', 'paineis') and E.get('canos', True):
        cano_horizontal(c, E, s, 8)
    if E.get('crosta'):
        # crosta de sal descendo da tampa (mais grossa na variante)
        g = E['musgo']
        for x in range(16):
            comp = int(ruido(x, 0, s + 40, 3) * (8 if tipo == 'cano' else 5)) - 1
            for yy in range(4, 4 + max(0, comp)):
                c.p(x, yy, mistura(c.g(x, yy), tom(g, 0.75 - (yy - 4) * 0.12, x, yy), 0.7))
    # escorridos de ferrugem descendo da tampa
    for k in range(2 if E['padrao_parede'] in ('blocos', 'paineis', 'pedra_bruta') else 0):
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


def tumores(c, E, s, n):
    # carne brotando das juntas da cantaria: bolhas rosadas com veias
    cn = E['carne']
    for k in range(n):
        if k > 0 and h(s, k, 61) < 0.4:
            continue
        cx = 2 + h(s, k, 62) * 11
        cy = 6 + h(s, k, 63) * 7
        rx = 2.0 + h(s, k, 64) * 1.6
        ry = 1.6 + h(s, k, 65) * 1.2
        for y in range(int(cy - ry) - 1, int(cy + ry) + 2):
            for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
                d = ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2
                if d < 1.0:
                    col = cn[3] if (y < cy - ry * 0.3 and x < cx) else cn[2]
                    if d > 0.6:
                        col = cn[1]
                    c.p(x, y, col)
                elif d < 1.5:
                    c.p(x, y, cn[0])
        c.p(int(cx - rx * 0.4), int(cy - ry * 0.5), cn[4])
        # veia descendo
        x, y = int(cx), int(cy + ry)
        for d in range(int(h(s, k, 66) * 4) + 1):
            c.p(x, y + d, cn[1])
            x += 1 if h(d, k, s) < 0.3 else 0


def olho_parede(c, E, s, alt):
    # um olho aberto no meio da parede; na variante, três olhinhos
    cn = E.get('carne', E['brilho'])
    b = E['brilho']
    olhos = [(7.5, 9.5, 3.6, 2.4)] if not alt else [(4.5, 7.5, 2.0, 1.4), (10.5, 8.5, 2.2, 1.5), (7, 12, 1.8, 1.3)]
    for (cx, cy, rx, ry) in olhos:
        for y in range(int(cy - ry) - 2, int(cy + ry) + 3):
            for x in range(int(cx - rx) - 2, int(cx + rx) + 3):
                d = ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2
                if d < 1.0:
                    di = math.hypot(x - cx - 0.4, (y - cy) * 1.2)
                    if di < ry * 0.45:
                        col = (6, 4, 6, 255)
                    elif di < ry * 0.95:
                        col = b[3]
                    else:
                        col = (232, 224, 214, 255)
                    c.p(x, y, col)
                elif d < 1.9:
                    c.p(x, y, cn[1] if y < cy else cn[2])
        c.p(int(cx - rx * 0.3), int(cy - ry * 0.4), (255, 255, 255, 255))


def cogumelo_parede(c, E, s, alt):
    # orelhas-de-pau que brilham, em prateleiras saindo da rocha
    fg, b = E.get('fungos', E['brilho']), E['brilho']
    grupos = [(4, 7, 4), (10, 10, 5), (5, 13, 3)] if not alt else [(8, 6, 5), (4, 11, 3), (11, 13, 4)]
    for (x, y, w) in grupos:
        for k in range(w):
            c.p(x + k - w // 2, y, fg[3] if k < w - 1 else fg[2])
            c.p(x + k - w // 2, y + 1, fg[1])
        c.p(x - w // 2, y - 1, fg[4])
        c.p(x, y + 2, b[2])
        if alt:
            c.p(x + 1, y + 2, b[3])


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


def face_bueiro(c, E, s, alt):
    # decoração do esgoto B: boca de bueiro em arco pingando água com brilho (as gotas do jogo saem daqui);
    # na variante, um nicho com um cacho de cogumelos que brilham
    r, b = E['parede'], E['brilho']
    fg = E.get('fungos', b)
    if not alt:
        cx = 7.5
        for y in range(5, 13):
            for x in range(3, 13):
                dx = abs(x - cx)
                topo = 8.5 - math.sqrt(max(0.0, 20.25 - dx * dx)) if dx < 4.5 else 99
                if y >= topo:
                    dentro = dx < 3.2 and y >= topo + 1.2
                    if dentro:
                        c.p(x, y, mistura((6, 8, 10, 255), b[0], max(0.0, (y - 9) * 0.12)))
                    else:
                        c.p(x, y, r[4] if y < 8 and x < cx else (r[1] if x > cx else r[3]))
        # aduelas do arco
        for y in range(4, 13):
            for x in range(2, 14):
                d = math.hypot(x - cx, (y - 9.0) * 1.0)
                if 4.3 <= d < 5.6 and y <= 12:
                    lado = x < cx
                    c.p(x, y, r[0] if d >= 5.2 else (r[4] if lado else r[2]))
        c.p(7, 4, r[5]); c.p(8, 4, r[4]); c.p(7, 3, r[0]); c.p(8, 3, r[0])
        # filete de água com brilho escorrendo
        for y in range(11, 16):
            c.p(7, y, b[3] if y < 15 else b[2])
            if y % 2 == 0:
                c.p(8, y, b[2])
        c.p(6, 15, b[1]); c.p(9, 15, b[1]); c.p(7, 15, b[4])
        # musgo na soleira
        g = E['musgo']
        for x in range(3, 13):
            if h(x, 12, s) < 0.55:
                c.p(x, 13, g[3])
    else:
        c.ret(4, 6, 11, 13, r[0])
        for y in range(7, 13):
            for x in range(5, 11):
                c.p(x, y, mistura((8, 10, 12, 255), b[0], 0.25 + (y - 7) * 0.08))
        for x in range(4, 12):
            c.p(x, 5, r[4]); c.p(x, 14, r[1])
        # cogumelos (chapéu claro, pé escuro)
        for (x, y, t) in ((6, 10, 1), (9, 9, 1), (7, 12, 0), (10, 12, 0)):
            c.p(x, y, b[4]); c.p(x - 1, y, b[3])
            if t:
                c.p(x + 1, y, b[3]); c.p(x, y - 1, b[5])
            c.p(x, y + 1, fg[1])
            if y + 2 <= 12:
                c.p(x, y + 2, fg[0])


def deco_parede(c, E, s, alt):
    tipo = E.get('deco_parede', 'cano')
    m, b = E['metal'], E['brilho']
    if tipo == 'cano':
        face_saida_cano(c, E, s, alt)
    elif tipo == 'bueiro':
        face_bueiro(c, E, s, alt)
    elif tipo == 'olho':
        olho_parede(c, E, s, alt)
    elif tipo == 'cogumelo':
        cogumelo_parede(c, E, s, alt)
    elif tipo == 'lampada':
        # arandela de metal com uma cuba de seiva acesa (as partículas do jogo saem daqui)
        if not alt:
            for y in range(6, 13):
                c.p(7, y, m[3]); c.p(8, y, m[1])
            c.ret(5, 9, 10, 9, m[4]); c.ret(5, 10, 10, 10, m[2])
            c.ret(6, 6, 9, 8, b[2]); c.ret(7, 6, 8, 7, b[4]); c.p(7, 6, b[5])
            c.p(5, 8, m[3]); c.p(10, 8, m[1])
            for y in range(11, 14):
                c.p(7, y, m[2])
        else:
            # grade da cela na parede, com luz fria atrás
            c.ret(3, 5, 12, 13, (0, 0, 0, 255))
            for y in range(6, 13):
                for x in range(4, 12):
                    c.p(x, y, tom(b[:3], 0.15 + 0.3 * (1 - abs(x - 7.5) / 5), x, y))
            for x in (4, 6, 8, 10):
                for y in range(5, 14):
                    c.p(x, y, m[3] if y > 5 else m[4])
            for x in range(3, 13):
                c.p(x, 5, m[4]); c.p(x, 13, m[1])
    elif tipo == 'cristal':
        # veio de cristal de memória brotando da rocha
        pts = [(4, 13), (5, 9), (7, 7), (9, 10), (11, 6), (12, 12)] if not alt else [(3, 8), (6, 12), (8, 6), (11, 9)]
        for (x, y) in pts:
            for k in range(4):
                c.p(x, y - k, b[3] if k < 2 else b[4])
                c.p(x + 1, y - k + 1, b[1]) if k < 3 else None
            c.p(x, y - 4, b[5])
    elif tipo == 'veia':
        # olho da massa da Maré, aceso
        cx, cy = 7.5, 9.5
        for y in range(5, 15):
            for x in range(2, 14):
                d = math.hypot((x - cx) / 4.5, (y - cy) / 3.2)
                if d < 1.0:
                    c.p(x, y, b[1] if d > 0.75 else (b[3] if d > 0.35 else (0, 0, 0, 255)))
        c.p(7, 9, b[5]); c.p(8, 10, b[2])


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
                c.p(x, y, cor_topo(E, i, x, y, s))
                continue
            if k == 2:
                c.p(x, y, r[0] if not _vizinho(cls, x, y, 4) else md[0])
                continue
            if E.get('borda_aspera') and k == 3 and _vizinho(cls, x, y, 1) and h(x, y, s) < 0.35:
                c.p(x, y, r[0])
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


def cor_topo(E, i, x, y, s):
    # miolo do topo da parede: preto no Shattered; aqui uma cor chapada escura da região, com poucas pedrinhas,
    # para a parede ler como um bloco e não sumir no escuro de fora (o jogo só mostra a primeira fileira)
    t = E.get('topo')
    if not t:
        return (0, 0, 0, 255)
    gx, gy = (i % 16) * 16 + x, (i // 16) * 16 + y
    if E.get('topo_claro'):
        return t[2] if h(gx, gy, s + 3) < 0.06 else t[1]
    return t[0] if h(gx, gy, s + 3) < 0.05 else t[1]


def _cls(cls, x, y):
    if 0 <= x < 16 and 0 <= y < 16:
        return cls[y][x]
    return 0


def _vizinho(cls, x, y, k):
    return any(_cls(cls, x + dx, y + dy) == k for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))


# ---------------------------------------------------------------- portas

def folha_porta(c, E, s, x0, y0, x1, y1, tranca=False, cristal=False):
    m, f = E['metal'], E['ferrugem']
    if not cristal and E.get('porta') == 'madeira':
        folha_madeira(c, E, s, x0, y0, x1, y1, tranca)
        return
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


def folha_madeira(c, E, s, x0, y0, x1, y1, tranca=False):
    # porta de tábuas grossas com cintas de ferro; um fungo roxo brotando no pé
    md, m = E['madeira'], E['metal']
    larg = 3 if x1 - x0 > 6 else 2
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            k = (x - x0) // larg
            borda = (x - x0) % larg == 0
            v = 0.5 + (h(k, 0, s) - 0.5) * 0.25 + (ruido(x, y, s + k, 2.5) - 0.5) * 0.2
            if borda:
                v -= 0.32
            if x == x1:
                v -= 0.2
            c.p(x, y, tom(md, v, x, y))
    for yy in (y0 + 2, y1 - 3):
        if y0 <= yy <= y1:
            for x in range(x0, x1 + 1):
                c.p(x, yy, m[3])
                c.p(x, yy + 1, m[1])
            for x in (x0 + 1, x1 - 1):
                c.p(x, yy, m[5])
    if tranca:
        cx = (x0 + x1) // 2
        cy = (y0 + y1) // 2 + 1
        c.ret(cx - 2, cy - 1, cx + 2, cy + 2, E['brasa'][3])
        c.ret(cx - 1, cy - 3, cx + 1, cy - 2, m[4])
        c.p(cx, cy - 2, m[0])
        c.ret(cx - 2, cy + 2, cx + 2, cy + 2, E['brasa'][1])
        c.p(cx, cy, m[0])
        c.p(cx, cy + 1, m[0])
    fg = E.get('fungos')
    if fg and x1 - x0 > 6:
        c.p(x0 + 1, y1 - 1, fg[3]); c.p(x0 + 2, y1 - 1, fg[2]); c.p(x0 + 1, y1, fg[1])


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
        if estado == 'fechada' and E.get('porta') == 'madeira':
            # argola de ferro
            c.ret(9, 6, 10, 6, m[1]); c.p(9, 6, m[4])
            for (x, y) in ((8, 7), (11, 7), (8, 8), (11, 8), (8, 9), (11, 9), (9, 10), (10, 10)):
                c.p(x, y, m[5] if x == 8 and y < 9 else (m[3] if y < 10 else m[2]))
            c.p(9, 11, m[0]); c.p(10, 11, m[0])
        elif estado == 'fechada':
            # volante da escotilha
            cx, cy = 7, 7
            for (x, y) in ((cx - 1, cy - 2), (cx, cy - 2), (cx + 1, cy - 2), (cx + 2, cy - 1), (cx + 2, cy), (cx + 2, cy + 1),
                           (cx + 1, cy + 2), (cx, cy + 2), (cx - 1, cy + 2), (cx - 2, cy + 1), (cx - 2, cy), (cx - 2, cy - 1)):
                c.p(x, y, E['ferrugem'][4])
            c.p(cx, cy, m[5])
            c.p(cx + 1, cy + 1, E['ferrugem'][1])
    bat = E['parede'] if E.get('porta') == 'madeira' else m
    for y in range(16):
        c.p(0, y, bat[3] if E.get('porta') == 'madeira' and y % 5 == 0 else bat[2])
        c.p(1, y, bat[0])
        c.p(14, y, bat[0])
        c.p(15, y, bat[2])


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
    if E.get('poco') == 'pedra':
        # boca de poço redonda de pedra, com musgo
        p, g = E['pedra'], E['musgo']
        for y in range(1, 15):
            for x in range(1, 15):
                d = math.hypot(x - 7.5, y - 7.5)
                if d < 6.6:
                    if d > 3.6:
                        ang = math.atan2(y - 7.5, x - 7.5)
                        v = 0.5 - math.sin(ang) * 0.22 + (h(x, y, s) - 0.5) * 0.15
                        if int((ang + 3.2) * 3.0) % 2 == 0 and abs(d - 5.1) < 0.6:
                            v -= 0.2
                        col = tom(p, v, x, y)
                        if ruido(x, y, s + 5, 2.5) > 0.62:
                            col = tom(g[1:], v, x, y)
                        if d > 6.0:
                            col = p[0]
                        c.p(x, y, col)
                    elif vazio:
                        c.p(x, y, (6, 7, 9, 255))
                    else:
                        c.img.putpixel((c.ox + x, c.oy + y), b[3][:3] + (90,))
        return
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
    if not alt and E.get('barril') == 'madeira':
        # barril de aduelas com aros de ferro e fungos brotando da tampa
        md, fg = E['madeira'], E.get('fungos', E['brilho'])
        for y in range(y0 + 1, y0 + 13):
            for x in range(x0, x0 + 10):
                rel = (x - x0) / 9.0
                bojo = 0.12 * math.sin((y - y0 - 1) / 11.0 * math.pi)
                v = 0.22 + 0.62 * math.sin(rel * math.pi) - (0.15 if rel > 0.6 else 0) + bojo
                if (x - x0) % 3 == 0:
                    v -= 0.12
                col = tom(md, v + (h(x, y, s) - 0.5) * 0.12, x, y)
                if y in (y0 + 3, y0 + 10):
                    col = tom(m, v + 0.05, x, y)
                c.p(x, y, col)
        for x in range(x0 + 1, x0 + 9):
            c.p(x, y0, md[4] if x < x0 + 6 else md[3])
            c.p(x, y0 + 1, md[2])
        for y in range(y0 + 1, y0 + 13):
            c.p(x0, y, md[0])
            c.p(x0 + 9, y, md[0])
        for x in range(x0, x0 + 10):
            c.p(x, y0 + 12, md[0])
        # fungos na tampa e escorrendo pela lateral
        c.p(x0 + 2, y0 - 1, fg[4]); c.p(x0 + 1, y0, fg[3]); c.p(x0 + 2, y0, fg[3]); c.p(x0 + 3, y0, fg[2])
        c.p(x0 + 5, y0, fg[3]); c.p(x0 + 5, y0 - 1, fg[4]); c.p(x0 + 6, y0, fg[2])
        c.p(x0 + 1, y0 + 5, b[3]); c.p(x0 + 1, y0 + 6, b[2]); c.p(x0 + 2, y0 + 7, b[2])
        return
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


IDOLO = """
...######...
..#FFfFFF#..
.#FFFFFFfF#.
#FfFFFFFFFF#
############
...#oooo#...
...#-oo-#...
...#oooo#...
..##oooo##..
.#oo#**#oo#.
.#oo#**#oo#.
############
"""


def estatua_idolo(c, E, s, especial=False):
    # figura encapuzada de pedra, coberta de musgo, segurando um fungo aceso (santuário do Coro do Micélio)
    p, g = E['pedra'], E['musgo']
    fg = E.get('fungos', E['brilho'])
    b = E['brilho']
    for y in range(12, 16):
        for x in range(2, 14):
            v = 0.5 + (0.25 if y == 12 else 0) - (0.3 if y == 15 else 0) - (x - 2) * 0.015
            c.p(x, y, tom(p, v, x, y))
    for yy, l in enumerate(IDOLO.strip('\n').split('\n')):
        for xx, ch in enumerate(l):
            if ch == '.':
                continue
            x, y = 2 + xx, yy
            if ch == '#':
                col = p[0]
            elif ch == '-':
                col = (8, 9, 12, 255) if not especial else b[4]
            elif ch == '*':
                col = b[4] if (xx + yy) % 2 == 0 or especial else b[3]
            elif ch in 'Ff':
                v = 1.0 - xx * 0.04 - (yy - 1) * 0.1
                col = tom(p, v, x, y) if ch == 'F' else (fg[3] if not especial else b[4])
            else:
                v = 1.0 - xx * 0.045 - yy * 0.01 + (h(x, y, s) - 0.5) * 0.12
                col = tom(p, v, x, y)
                if not especial and ruido(x, y, s + 3, 2.5) > 0.6 and yy > 4:
                    col = tom(g[1:], v, x, y)
            c.p(x, y, col)


def deco_regiao(c, E, s, alt):
    tipo = E.get('deco', 'barril')
    if tipo == 'barril':
        barril(c, E, s, alt)
    elif tipo == 'gaiola':
        gaiola(c, E, s, alt)
    elif tipo == 'estrutura':
        estrutura_mina(c, E, s, alt)
    elif tipo == 'pedestal_chama':
        pedestal_chama(c, E, s, alt)
    elif tipo == 'escombro':
        escombro(c, E, s, alt)


def gaiola(c, E, s, suspensa):
    m, f = E['metal'], E['ferrugem']
    if suspensa and not c.sem_piso:
        # pendurada sobre o abismo: o fundo é o vão escuro
        c.ret(0, 0, 15, 15, (0, 0, 0, 255))
        for y in range(0, 4):
            for x in range(16):
                c.p(x, y, mistura(tom(E['piso'], 0.35, x, y), (0, 0, 0, 255), y * 0.25))
    y0 = 2 if not suspensa else 1
    y1 = 14 if not suspensa else 12
    for x in range(3, 13):
        c.p(x, y0, m[4]); c.p(x, y0 + 1, m[2])
        c.p(x, y1, m[3]); c.p(x, y1 - 1, m[1])
    for x in (3, 5, 7, 8, 10, 12):
        for y in range(y0 + 2, y1 - 1):
            col = m[3] if x in (3, 7) else m[2]
            if ruido(x, y, s, 2.5) > 0.62:
                col = f[3]
            c.p(x, y, col)
    for x in range(3, 13):
        c.p(x, (y0 + y1) // 2, m[2])
    if suspensa:
        for y in range(0, y0):
            c.p(7, y, m[3]); c.p(8, y, m[1])
    else:
        for x in range(3, 13):
            c.p(x, 15, (10, 10, 12, 140)) if not c.sem_piso else None


def estrutura_mina(c, E, s, alt):
    # andaime de vigas de metal dos anões com trilhos em cima (ocupa a célula toda, como parede)
    m, f, md = E['metal'], E['ferrugem'], E['madeira']
    for y in range(2, 16):
        for x in (1, 2, 13, 14):
            c.p(x, y, m[3] if x in (1, 13) else m[1])
    for (a, b_) in ((3, 12), (12, 3)):
        c.lin(a, 4, b_, 14, f[3])
    for x in range(0, 16):
        c.p(x, 2, m[4]); c.p(x, 3, m[2]); c.p(x, 4, m[0])
        c.p(x, 9, m[3]) if 2 < x < 13 else None
    for x in range(1, 15, 3):
        c.p(x, 1, md[3]); c.p(x + 1, 1, md[2])
    for x in range(16):
        c.p(x, 0, m[4] if x % 2 else m[3])
    if alt:
        # vagoneta parada em cima
        c.ret(4, 5, 11, 8, f[2]); c.ret(4, 5, 11, 5, f[4]); c.p(5, 9, m[0]); c.p(10, 9, m[0])
        c.ret(5, 6, 10, 6, E['brilho'][2])


def pedestal_chama(c, E, s, alt):
    # pedestal de pedra com bacia de latão e chama verde de seiva (as partículas vêm do jogo)
    p, m, b = E['pedra'], E['metal'], E['brilho']
    for y in range(8, 16):
        for x in range(4, 12):
            v = 0.55 - (x - 4) * 0.04 + (0.2 if y == 8 else 0) - (0.25 if y == 15 else 0)
            c.p(x, y, tom(p, v, x, y))
    for x in range(3, 13):
        c.p(x, 6, m[4]); c.p(x, 7, m[2])
    c.p(3, 7, m[1]); c.p(12, 7, m[1])
    chama = ['...#..', '..##..', '..###.', '.####.', '.#oo##', '#oooo#']
    for yy, l in enumerate(chama):
        for xx, ch in enumerate(l):
            if ch != '.':
                c.p(5 + xx, yy, b[5] if ch == 'o' else (b[3] if yy > 2 else b[4]))
    if alt:
        for x in range(4, 12):
            c.p(x, 11, m[3])


def escombro(c, E, s, alt):
    p = E['pedra']
    pedras_ = [(7.5, 9.5, 5.5, 4.5)] if not alt else [(5.5, 10.5, 4.0, 3.5), (10.5, 9.0, 3.5, 3.5)]
    for (cx, cy, rx, ry) in pedras_:
        for y in range(16):
            for x in range(16):
                d = math.hypot((x - cx) / rx, (y - cy) / ry) + (ruido(x, y, s, 2.5) - 0.5) * 0.4
                if d < 1.0:
                    nx, ny = (x - cx) / rx, (y - cy) / ry
                    v = 0.5 - nx * 0.25 - ny * 0.35 + (h(x, y, s) - 0.5) * 0.12
                    c.p(x, y, tom(p, v, x, y))
    for k in range(3):
        x, y = int(h(k, s, 1) * 10) + 3, int(h(k, s, 2) * 6) + 7
        c.p(x, y, p[0]); c.p(x + 1, y + 1, p[0])
    c.p(int(h(s, 9) * 8) + 4, 12, E['brilho'][3])


def estatua_regiao(c, E, s, especial=False):
    tipo = E.get('estatua', 'robo')
    if tipo == 'idolo':
        estatua_idolo(c, E, s, especial)
        return
    if tipo == 'robo':
        estatua(c, E, s, especial)
    elif tipo == 'anao':
        estatua_anao(c, E, s, especial)
    elif tipo == 'pilar':
        pilar_cranios(c, E, s, especial)


ANAO = """
....###.....
...#ooo#....
..#oooo##...
..#o*o*o#...
..#ooooo#...
..########..
.#oooo*ooo#.
#oo#oooo#oo#
#o#.#oo#.#o#
.#..#oo#..#.
....#oo#....
...##..##...
"""


def estatua_anao(c, E, s, especial=False):
    # anão de pedra em pose heroica, barba e machado
    p = E['pedra'] if not especial else E['metal']
    for y in range(12, 16):
        for x in range(2, 14):
            v = 0.5 + (0.25 if y == 12 else 0) - (0.3 if y == 15 else 0)
            c.p(x, y, tom(E['pedra'], v, x, y))
    for yy, l in enumerate(ANAO.strip('\n').split('\n')):
        for xx, ch in enumerate(l):
            if ch == '.':
                continue
            x, y = 2 + xx, yy
            if ch == '#':
                col = p[0]
            elif ch == '*':
                col = p[5] if yy < 5 else E['metal'][4]
            else:
                col = tom(p, 0.85 - xx * 0.04 - yy * 0.012, x, y)
            c.p(x, y, col)
    # machado no ombro
    m = E['metal']
    c.lin(12, 1, 12, 8, E['madeira'][3])
    c.ret(12, 1, 14, 3, m[4]); c.p(14, 3, m[2])


def pilar_cranios(c, E, s, especial=False):
    p, b = E['pedra'], E['brilho']
    for y in range(0, 16):
        for x in range(3, 13):
            v = 0.55 - (x - 3) * 0.05
            c.p(x, y, tom(p, v - 0.15, x, y))
        c.p(3, y, p[0]); c.p(12, y, p[0])
    for (cx, cy) in ((5, 2), (9, 4), (6, 7), (10, 9), (5, 12), (9, 13)):
        c.ret(cx - 1, cy - 1, cx + 1, cy + 1, p[4])
        c.p(cx - 1, cy, p[0]); c.p(cx + 1, cy, p[0]); c.p(cx, cy + 1, p[2])
        c.p(cx - 1, cy - 1, p[5])
    c.p(5, 2, b[3]); c.p(10, 9, b[3])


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
            ponta(c, E, x, 1 + int(h(k, s, 5) * 3), k, alt)
        return
    if camada == 'pontas':
        c.limpar()
        for (x, alto, k) in hastes:
            topo = 16 - (alto - 13) - 2
            for y in range(topo, 16):
                c.p(x, y, g[4] if y < topo + 2 else g[3])
            if E.get('mato_ponta') and k % 2 == 1:
                ponta(c, E, x, topo, k, alt)
            else:
                c.p(x, topo, b[3] if (k % 2 == 1 and not alt) else g[5])


def ponta(c, E, x, y, k, alt):
    # ponta de uma haste do mato alto: brilho (padrão), chapéu de cogumelo ou um olhinho
    tipo = E.get('mato_ponta')
    g, b = E['grama'], E['brilho']
    if tipo == 'chapeu':
        fg = E.get('fungos', b)
        c.p(x - 1, y, fg[3]); c.p(x, y, fg[4]); c.p(x + 1, y, fg[3])
        c.p(x - 1, y + 1, fg[1]); c.p(x + 1, y + 1, fg[1]); c.p(x, y + 1, b[3] if k % 3 == 0 else fg[2])
    elif tipo == 'olho':
        c.p(x, y, (236, 228, 220, 255)); c.p(x + 1, y, (236, 228, 220, 255))
        c.p(x, y + 1, (236, 228, 220, 255)); c.p(x + 1, y + 1, (8, 6, 8, 255) if k % 2 else b[3])
    else:
        c.p(x, y, b[3] if not alt else g[5])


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
    usar(E)
    img = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    S = 1000

    def cel(i):
        return Cel(img, i)

    # chão
    piso_base(cel(FLOOR), E, S + 1, 0)
    piso_base(cel(FLOOR_ALT_1), E, S + 2, 1)
    piso_raro(cel(FLOOR_ALT_2), E, S + 3)
    if E.get('plano'):
        piso_entulho(cel(FLOOR_DECO), E, S + 4)
        piso_entulho(cel(FLOOR_DECO_ALT), E, S + 5, True)
    else:
        piso_musgo(cel(FLOOR_DECO), E, S + 4)
        piso_musgo(cel(FLOOR_DECO_ALT), E, S + 5, True)
    piso_grama(cel(GRASS), E, S + 6)
    piso_grama(cel(GRASS_ALT), E, S + 7, True)
    piso_brasas(cel(EMBERS), E, S + 8)
    piso_brasas(cel(EMBERS_ALT), E, S + 9, True)
    piso_especial(cel(FLOOR_SP), E, S + 10)
    piso_especial(cel(FLOOR_SP_ALT), E, S + 11, True)
    if E.get('plano'):
        piso_entulho(cel(MINE_DECO_HEAVY), E, S + 12)
        piso_entulho(cel(MINE_DECO_HEAVY_ALT), E, S + 13, True)
    else:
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
        deco_parede(c, E, S + 50 + i, alt)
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
        estatua_regiao(c, E, S + 88 + i, esp)
    for (i, alt) in ((10, False), (11, True)):
        c = cel(FLAT_OTHER + i)
        piso_base(c, E, S + 90 + i, 0)
        deco_regiao(c, E, S + 90 + i, alt)

    # faces das paredes (+1 abre à direita, +2 abre à esquerda)
    for v in range(4):
        d, e = bool(v & 1), bool(v & 2)
        face_parede(cel(RAISED_WALL + v), E, S + 100 + v, d, e)
        face_parede(cel(RAISED_WALL + 16 + v), E, S + 110 + v, d, e, 'cano')
        c = cel(RAISED_WALL + 4 + v)
        face_parede(c, E, S + 120 + v, d, e)
        deco_parede(c, E, S + 120, False)
        c = cel(RAISED_WALL + 20 + v)
        face_parede(c, E, S + 130 + v, d, e)
        deco_parede(c, E, S + 130, True)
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
        estatua_regiao(c, E, S + 192 + i, esp)
    for (i, alt) in ((10, False), (11, True)):
        c = cel(RAISED_OTHER + i)
        piso_base(c, E, S + 200 + i, 0)
        deco_regiao(c, E, S + 200 + i, alt)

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
    if E.get('mina'):
        celulas_mina(img, E)
    return img


# ---------------------------------------------------------------- minas da missão do ferreiro
# Cristais (azul, verde, vermelho) e pedregulhos. Cada objeto é desenhado numa tela 16x19: as 3 linhas de cima
# passam da célula e vão para o beiral da célula de cima (MINE_*_OVERHANG).

CRISTAIS = {
    'azul': rampa('#0a1f5a', '#1f4ec0', '#4a90f0', '#9ad0ff', '#e0f4ff'),
    'verde': rampa('#0a3a18', '#1a8a34', '#4ad05a', '#a8f590', '#eaffe0'),
    'vermelho': rampa('#4a0808', '#a82a0a', '#ec6a22', '#ffb060', '#fff0c8'),
}


def objeto_mina(E, tipo, var):
    # devolve uma imagem 16x19 com o objeto sobre fundo transparente
    img = Image.new('RGBA', (16, 19), (0, 0, 0, 0))

    def p(x, y, c):
        if 0 <= x < 16 and 0 <= y < 19:
            img.putpixel((x, y), c)
    if tipo in CRISTAIS:
        r = CRISTAIS[tipo]
        # prismas: (x do centro, altura, meia-largura)
        prismas = [(8, 15, 2), (4, 9, 1), (12, 11, 1), (10, 6, 1)] if var == 0 else [(7, 13, 2), (11, 15, 1), (3, 7, 1), (13, 8, 1)]
        for (cx, alt, mw) in prismas:
            base = 17
            topo = base - alt
            for y in range(topo, base + 1):
                larg = mw if y > topo + mw else max(0, y - topo)
                for x in range(cx - larg, cx + larg + 1):
                    if x < cx:
                        c = r[3]
                    elif x == cx:
                        c = r[2] if y > topo + 1 else r[4]
                    else:
                        c = r[1]
                    p(x, y, c)
                p(cx - larg - 1, y, r[0])
                p(cx + larg + 1, y, r[0])
            p(cx, topo - 1, r[0])
        # brilho nas faces
        for (cx, alt, mw) in prismas[:2]:
            p(cx - 1, 17 - alt + 4, r[4])
        for x in range(2, 15):
            if img.getpixel((x, 17))[3]:
                p(x, 18, r[0])
        return img
    # pedregulho: monte de pedras chapadas com rachaduras
    pr = E['parede']
    pedras_ = [[(8, 12, 6.5, 5.5), (4, 15, 3.5, 2.5)], [(7, 13, 6, 5), (12, 15, 3, 2.2)], [(8, 11, 5.5, 6), (3, 15, 2.5, 2)]][var]
    for (cx, cy, rx, ry) in pedras_:
        for y in range(19):
            for x in range(16):
                d = ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2
                if d < 1.0:
                    c = pr[4] if (y < cy - ry * 0.35 and x < cx + rx * 0.3) else (pr[3] if x < cx + rx * 0.45 else pr[2])
                    if d > 0.78 and y > cy:
                        c = pr[1]
                    p(x, y, c)
                elif d < 1.3 and img.getpixel((x, y))[3] == 0:
                    p(x, y, pr[0])
    cx, cy = pedras_[0][0], pedras_[0][1]
    for k in range(4):
        p(cx - 1 + k, cy - 1 + (k % 2), pr[1])
    p(cx + 2, cy + 2, pr[1]); p(cx + 3, cy + 3, pr[1])
    return img


def celulas_mina(img, E):
    if E['mina'] == 'cristal':
        flat = [('azul', 0), ('verde', 0), ('vermelho', 0)]
        raised = [('azul', 0), ('azul', 1), ('verde', 0), ('verde', 1), ('vermelho', 0), ('vermelho', 1)]
        beiral = [('azul', 0), ('verde', 0), ('vermelho', 0)]
    else:
        flat = raised = beiral = [('pedra', 0), ('pedra', 1), ('pedra', 2)]
    S = 1500

    def com_chao(i, obj, s):
        c = Cel(img, i)
        c.limpar()
        piso_base(c, E, s, 0)
        for y in range(16):
            for x in range(16):
                px = obj.getpixel((x, y + 3))
                if px[3]:
                    c.p(x, y, px)
    for k, (t, v) in enumerate(flat):
        com_chao(FLAT_OTHER + 12 + k, objeto_mina(E, t, v), S + k)
    for k, (t, v) in enumerate(raised):
        com_chao(RAISED_OTHER + 12 + k, objeto_mina(E, t, v), S + 10 + k)
    for k, (t, v) in enumerate(beiral):
        c = Cel(img, OTHER_OVERHANG + 12 + k)
        c.limpar()
        obj = objeto_mina(E, t, v)
        for y in range(3):
            for x in range(16):
                px = obj.getpixel((x, y))
                if px[3]:
                    c.p(x, 13 + y, px)


def mina_features(img):
    # terrain_features.png 210..215 cristais (azul 1/2, verde 1/2, vermelho 1/2) e 216..218 pedregulhos
    usar(ESTILOS['cavernas'])
    itens = [('azul', 0), ('azul', 1), ('verde', 0), ('verde', 1), ('vermelho', 0), ('vermelho', 1)]
    for k, (t, v) in enumerate(itens):
        c = Cel(img, 210 + k, sem_piso=True)
        c.limpar()
        obj = objeto_mina(ESTILOS['cavernas_cristal'], t, v)
        for y in range(16):
            for x in range(16):
                px = obj.getpixel((x, y + 3))
                if px[3]:
                    c.p(x, y, px)
    for k in range(3):
        c = Cel(img, 216 + k, sem_piso=True)
        c.limpar()
        obj = objeto_mina(ESTILOS['cavernas_gnoll'], 'pedra', k)
        for y in range(16):
            for x in range(16):
                px = obj.getpixel((x, y + 3))
                if px[3]:
                    c.p(x, y, px)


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
    usar(E)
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
    usar(E)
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
    estatua_regiao(cel(8), E, S + 200)
    deco_regiao(cel(9), E, S + 210, False)
    deco_regiao(cel(10), E, S + 211, True)
    for k, i in ((11, RAISED_DOOR), (12, RAISED_DOOR + 2), (13, RAISED_DOOR + 3)):
        cel(k).copiar_de(Cel(tiles, i))


def brasas_features(E, img):
    # células 208/209: brasas por cima do chão queimado (iguais em todas as regiões)
    usar(E)
    for k in range(2):
        c = Cel(img, 208 + k, sem_piso=True)
        c.limpar()
        br = E['brasa']
        for j in range(9 + k * 3):
            x, y = int(h(k, j, 61) * 15), int(h(k, j, 62) * 15)
            c.p(x, y, br[2 + int(h(k, j, 63) * 3)])
            if h(k, j, 64) < 0.3:
                c.p(x + 1, y, br[1])


REGIOES = {
    'esgoto': ('sewers', 0, 0),
    'prisao': ('prison', 1, 1),
    'cavernas': ('caves', 2, 2),
    'cidade': ('city', 3, 3),
    'saloes': ('halls', 4, 4),
    # minas da missão do ferreiro: só o tileset (água, mato e objetos são os das cavernas)
    'cavernas_cristal': ('caves_crystal', None, None),
    'cavernas_gnoll': ('caves_gnoll', None, None),
}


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
        if regiao is not None:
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
            if regiao == 2:
                mina_features(fimg)
            fimg.save(feat_path)
        print('gravado', n)


if __name__ == '__main__':
    main()
