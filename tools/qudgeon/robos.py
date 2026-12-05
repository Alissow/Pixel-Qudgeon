#!/usr/bin/env python3
# Pixel Qudgeon: desenha a arte dos robôs e drones montados com sucata.
#  - sprites/qudgeon_robos.png            Faísca, Zelador e Sentinela (quadros 16x16, 20 por linha)
#                                         e, na última linha, as peças que voam na montagem
#  - interfaces/qudgeon_robos_icones.png  ícones 16x16 dos módulos e dos chassis (8 por linha)
#  - sprites/items.png                    Núcleo do robô na linha do Qudgeon, coluna 9 (QUDGEON+8)
# Arte original do Pixel Qudgeon. Cada desenho ganha contorno escuro automático;
# a sombra dos drones no chão é semitransparente e fica fora do contorno.
# Uso: python3 tools/qudgeon/robos.py  (a partir da raiz do repositório)
from PIL import Image
import os
import sys

RAIZ = os.path.join(os.path.dirname(__file__), '..', '..')
ASSETS = os.path.join(RAIZ, 'core', 'src', 'main', 'assets')
SPRITES = os.path.join(ASSETS, 'sprites')
INTERFACES = os.path.join(ASSETS, 'interfaces')

Q = 16          # lado do quadro
COLUNAS = 20    # quadros por linha da folha


def hexa(c, a=255):
    c = c.lstrip('#')
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), a)


PALETA = {
    'k': hexa('1c161a'),                      # quase preto (detalhes por dentro)
    'd': hexa('3d3a42'), 'g': hexa('6b6872'), 'l': hexa('9e9aa5'), 'w': hexa('dcd8de'),   # aço
    'm': hexa('6e2e16'), 'r': hexa('b4522a'), 'R': hexa('e07a4a'),                      # ferrugem
    'u': hexa('1f6f7e'), 'c': hexa('5fd6e0'), 'C': hexa('c8f6fa'),                      # ciano de máquina
    'v': hexa('3f4a26'), 'n': hexa('68753a'), 'N': hexa('9aa65a'),                      # pintura oliva
    'y': hexa('ffd84a'), 'Y': hexa('fff6c0'), 'o': hexa('ff8a20'),                      # luzes
    'e': hexa('d8302a'), 'E': hexa('ff8a70'),                                           # sirene
    'b': hexa('8a5a2b'), 'B': hexa('c08850'),                                           # cobre
}
CONTORNO = hexa('140f14')
SOMBRA = (0, 0, 0, 80)


def grade(arte):
    linhas = arte.strip('\n').split('\n')
    return linhas


def pintar(img, arte, ox=0, oy=0, troca=None):
    for y, l in enumerate(grade(arte)):
        for x, ch in enumerate(l):
            if troca and ch in troca:
                ch = troca[ch]
            if ch in PALETA:
                px, py = ox + x, oy + y
                if 0 <= px < img.width and 0 <= py < img.height:
                    img.putpixel((px, py), PALETA[ch])


def ponto(img, x, y, ch):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), PALETA[ch])


def contornar(img, cor=CONTORNO):
    base = img.copy()
    for y in range(img.height):
        for x in range(img.width):
            if base.getpixel((x, y))[3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < img.width and 0 <= ny < img.height and base.getpixel((nx, ny))[3] > 0:
                        img.putpixel((x, y), cor)
                        break
    return img


def com_sombra(img, cx, largura, y=14):
    # sombra elíptica no chão por baixo do desenho já contornado
    fundo = Image.new('RGBA', img.size, (0, 0, 0, 0))
    meia = largura // 2
    for x in range(cx - meia, cx + meia + (largura % 2)):
        fundo.putpixel((x, y), SOMBRA)
    for x in range(cx - meia + 1, cx + meia + (largura % 2) - 1):
        fundo.putpixel((x, y + 1), SOMBRA)
    fundo.alpha_composite(img)
    return fundo


def novo():
    return Image.new('RGBA', (Q, Q), (0, 0, 0, 0))


# ================================================================ Faísca
# Drone pequeno de ataque: casco redondo de ferrugem, cúpula de aço, um olho ciano na frente
# (virado para a direita) e dois rotores em cima. Paira: o corpo sobe e desce e tem sombra.

FAISCA_CORPO = """
...gggg...
..glwllgg.
.glwlllkkk
.gllllkCck
.gllllkcuk
rrrrrrrkkr
mrRRrrrrrm
.mmrrrrmm.
"""

FAISCA_OLHO_ACESO = {'C': 'Y', 'c': 'C', 'u': 'c'}
FAISCA_OLHO_APAGADO = {'C': 'd', 'c': 'k', 'u': 'k'}

ROTOR_ABERTO = "lllll"
ROTOR_FECHADO = ".lwl."


def faisca(dy=0, rotor=0, olho=None, inclina=0, faisca_antena=False, jato=0):
    img = novo()
    ox, oy = 3, 4 + dy
    pintar(img, FAISCA_CORPO, ox + inclina, oy, olho)
    # mastros dos rotores, um em cada ponta do casco
    for mx in (ox + 1, ox + 8):
        ponto(img, mx + inclina, oy, 'd')
        ponto(img, mx + inclina, oy - 1, 'd')
    # pás: alternam entre abertas e de lado para parecer que giram
    for i, mx in enumerate((ox + 1, ox + 8)):
        pa = ROTOR_ABERTO if (rotor + i) % 2 == 0 else ROTOR_FECHADO
        pintar(img, pa, mx - 2 + inclina, oy - 2)
    if faisca_antena:
        ponto(img, ox + 4 + inclina, oy - 1, 'y')
        ponto(img, ox + 5 + inclina, oy - 2, 'Y')
    contornar(img)
    # jato do propulsor embaixo, sem contorno
    cor = PALETA['c'] if jato == 0 else PALETA['C']
    img.putpixel((ox + 4 + inclina, oy + 9), cor)
    img.putpixel((ox + 5 + inclina, oy + 9), cor)
    return com_sombra(img, 8 + inclina, 7 - abs(dy))


def faisca_morte(etapa):
    img = novo()
    if etapa == 0:
        # sacode, olho apagando, faíscas
        pintar(img, FAISCA_CORPO, 4, 6, FAISCA_OLHO_APAGADO)
        pintar(img, ROTOR_ABERTO, 3, 4)
        ponto(img, 13, 5, 'y')
        ponto(img, 2, 7, 'Y')
        contornar(img)
        return com_sombra(img, 8, 6)
    if etapa == 1:
        # cai de lado, um rotor solto
        pintar(img, FAISCA_CORPO, 3, 8, FAISCA_OLHO_APAGADO)
        pintar(img, ROTOR_FECHADO, 11, 4)
        ponto(img, 12, 6, 'y')
        contornar(img)
        return com_sombra(img, 7, 8)
    if etapa == 2:
        # no chão, amassado
        pintar(img, """
..ggg.....
.glllgkdk.
rrrrrrkkr.
mrRrrrrrm.
.mmmmmmm..
""", 3, 10)
        ponto(img, 13, 12, 'l')
        ponto(img, 14, 12, 'l')
        ponto(img, 7, 8, 'y')
        contornar(img)
        return img
    # peças espalhadas e fumaça
    pintar(img, """
.gg.......
glrr...l..
.mrrm.gld.
..mm...d..
""", 3, 11)
    ponto(img, 13, 13, 'l')
    if etapa == 3:
        ponto(img, 6, 8, 'l')
        ponto(img, 7, 7, 'g')
    contornar(img)
    return img


def linha_faisca():
    return [
        faisca(0, 0),                                   # 0 parado
        faisca(-1, 1, jato=1),                          # 1
        faisca(-1, 0, faisca_antena=True),              # 2
        faisca(0, 1, jato=1),                           # 3
        faisca(0, 0, inclina=1, jato=1),                # 4 voando
        faisca(-1, 1, inclina=1),                       # 5
        faisca(-1, 0, inclina=1, jato=1),               # 6
        faisca(0, 1, inclina=1),                        # 7
        faisca(0, 0, olho=FAISCA_OLHO_ACESO),           # 8 disparo: olho carrega
        faisca(0, 1, olho=FAISCA_OLHO_ACESO, faisca_antena=True),  # 9 dispara
        faisca(-1, 0),                                  # 10 volta
        faisca_morte(0),                                # 11 morrendo
        faisca_morte(1),                                # 12
        faisca_morte(2),                                # 13
        faisca_morte(3),                                # 14
        faisca_morte(4),                                # 15
    ]


# ================================================================ Zelador
# Drone de suporte: casco oliva com faixa amarela, cúpula de vidro, lente ciano embaixo
# e dois bracinhos (chave à esquerda, soldador à direita).

ZELADOR_CORPO = """
...gwwg...
..gCuCug..
.vnnnnnnv.
lvnNNNNnvl
gyyyyyyyyg
k.vnnnnv.k
...vccv...
....uu....
"""

ZELADOR_LENTE_ACESA = {'c': 'C', 'u': 'c'}
ZELADOR_APAGADO = {'c': 'd', 'u': 'k', 'C': 'g'}


def zelador(dy=0, braco=0, lente=None, inclina=0, faisca_solda=False):
    img = novo()
    ox, oy = 3, 4 + dy
    pintar(img, ZELADOR_CORPO, ox + inclina, oy, lente)
    # braços: a chave sobe e desce, o soldador avança
    if braco == 1:
        ponto(img, ox - 1 + inclina, oy + 4, 'l')
        ponto(img, ox + 10 + inclina, oy + 5, 'l')
        ponto(img, ox + 11 + inclina, oy + 5, 'o')
    if faisca_solda:
        ponto(img, ox + 11 + inclina, oy + 5, 'Y')
        ponto(img, ox + 12 + inclina, oy + 4, 'y')
        ponto(img, ox + 12 + inclina, oy + 6, 'y')
    contornar(img)
    return com_sombra(img, 8 + inclina, 6 - abs(dy))


def zelador_raio(forca):
    # lente brilha forte e solta um feixe curto para baixo
    img = zelador(0, 0, ZELADOR_LENTE_ACESA)
    if forca:
        for y in range(12, 14):
            img.putpixel((7, y), PALETA['C'])
            img.putpixel((8, y), PALETA['c'])
    return img


def zelador_morte(etapa):
    img = novo()
    if etapa == 0:
        pintar(img, ZELADOR_CORPO, 3, 6, ZELADOR_APAGADO)
        ponto(img, 2, 5, 'y')
        ponto(img, 13, 9, 'Y')
        contornar(img)
        return com_sombra(img, 8, 6)
    if etapa == 1:
        pintar(img, ZELADOR_CORPO, 3, 8, ZELADOR_APAGADO)
        contornar(img)
        return com_sombra(img, 8, 8)
    if etapa == 2:
        pintar(img, """
..gwwgg...
.vnnnnnnv.
gyyyyyyyyg
.vnnnnnnv.
""", 3, 11)
        ponto(img, 13, 13, 'l')
        ponto(img, 9, 9, 'g')
        contornar(img)
        return img
    pintar(img, """
.gw....g.
vnnv..yyg
.yyyv.nv.
""", 3, 12)
    ponto(img, 12, 14, 'u')
    contornar(img)
    return img


def linha_zelador():
    return [
        zelador(0, 0),                                  # 0 parado
        zelador(-1, 0),                                 # 1
        zelador(-1, 1),                                 # 2
        zelador(0, 1),                                  # 3
        zelador(0, 0, inclina=1),                       # 4 voando
        zelador(-1, 1, inclina=1),                      # 5
        zelador(-1, 0, inclina=1),                      # 6
        zelador(0, 1, inclina=1),                       # 7
        zelador(0, 1, inclina=1),                       # 8 ataque: soldador avança
        zelador(0, 1, inclina=1, faisca_solda=True),    # 9
        zelador_raio(False),                            # 10 projeta barreira
        zelador_raio(True),                             # 11
        zelador_morte(0),                               # 12 morrendo
        zelador_morte(1),                               # 13
        zelador_morte(2),                               # 14
        zelador_morte(3),                               # 15
    ]


# ================================================================ Sentinela
# Robô de esteiras, pesado: cabeça de cúpula com visor laranja, sirene vermelha em cima,
# corpo de ferrugem com rebites, braço de martelo na frente.

SENTINELA_CABECA = """
..gggg..
.glwllg.
.glllldk
.gkooook
..gddgg.
"""

SENTINELA_CORPO = """
.mrrrrrrm.
mrRRrrrrrm
mrRrBrrBrm
mrrrrrrrrm
.mmmmmmmm.
"""

ESTEIRA = [
    """
.dddddddddd.
dlgldlgldlgd
.dddddddddd.
""",
    """
.dddddddddd.
dgldlgldlgld
.dddddddddd.
""",
    """
.dddddddddd.
dldlgldlgldd
.dddddddddd.
""",
]


def sentinela(passo=0, visor=0, braco=0, sirene=0, dy=0, sacode=0):
    img = novo()
    bx, by = 2 + sacode, 13
    pintar(img, ESTEIRA[passo % 3], bx, by - 0)
    pintar(img, SENTINELA_CORPO, bx + 1, by - 5 + dy)
    hx, hy = bx + 2, by - 10 + dy
    troca = None
    if visor == 1:
        troca = {'o': 'y'}
    pintar(img, SENTINELA_CABECA, hx, hy, troca)
    # o visor varre de um lado para o outro (um pixel mais claro)
    ponto(img, hx + 3 + visor, hy + 3, 'Y' if visor else 'y')
    # sirene em cima da cabeça
    cor = 'e' if sirene == 0 else ('E' if sirene == 1 else 'Y')
    ponto(img, hx + 3, hy - 1, cor)
    ponto(img, hx + 4, hy - 1, cor)
    if sirene == 2:
        ponto(img, hx + 2, hy - 2, 'E')
        ponto(img, hx + 5, hy - 2, 'E')
    # braço de trás (garra) e da frente (martelo)
    ponto(img, bx, by - 4 + dy, 'g')
    ponto(img, bx, by - 3 + dy, 'd')
    if braco == 0:
        pintar(img, """
gl
.g
ld
""", bx + 10, by - 4 + dy)
    elif braco == 1:
        # martelo erguido
        pintar(img, """
dll
dll
.g.
g..
""", bx + 10, by - 8 + dy)
    else:
        # martelo batendo à frente
        pintar(img, """
g...
.gdl
..dl
""", bx + 10, by - 3 + dy)
    contornar(img)
    return img


def sentinela_morte(etapa):
    img = novo()
    if etapa == 0:
        img = sentinela(0, 0, 0, 2, sacode=1)
        img.putpixel((12, 3), PALETA['y'])
        return img
    if etapa == 1:
        # a cabeça salta, fumaça
        pintar(img, ESTEIRA[0], 2, 13)
        pintar(img, SENTINELA_CORPO, 3, 9)
        pintar(img, SENTINELA_CABECA, 7, 1, {'o': 'd'})
        ponto(img, 5, 7, 'l')
        contornar(img)
        return img
    if etapa == 2:
        pintar(img, ESTEIRA[0], 2, 13)
        pintar(img, """
.mrrrr.rm.
mrRrr..rrm
mmmmmmmmm.
""", 3, 10)
        pintar(img, SENTINELA_CABECA, 9, 8, {'o': 'd'})
        contornar(img)
        return img
    pintar(img, """
.dddd...gg...
dlgld.mrrm.gl
.ddddmmrrrmdd
""", 1, 13)
    ponto(img, 6, 11, 'g')
    contornar(img)
    return img


def linha_sentinela():
    return [
        sentinela(0, 0),                     # 0 parado: visor varre
        sentinela(0, 1),                     # 1
        sentinela(0, 2),                     # 2
        sentinela(0, 1),                     # 3
        sentinela(0, 0, dy=0),               # 4 andando: esteira gira
        sentinela(1, 0, dy=-1),              # 5
        sentinela(2, 0, dy=0),               # 6
        sentinela(1, 0, dy=-1),              # 7
        sentinela(0, 0, braco=1),            # 8 ataque: ergue o martelo
        sentinela(0, 0, braco=2, sacode=1),  # 9 bate
        sentinela(0, 0, braco=0),            # 10 volta
        sentinela(0, 0, sirene=1),           # 11 sirene
        sentinela(0, 0, sirene=2),           # 12
        sentinela_morte(0),                  # 13 morrendo
        sentinela_morte(1),                  # 14
        sentinela_morte(2),                  # 15
        sentinela_morte(3),                  # 16
    ]


# ================================================================ peças da montagem
# Pedaços pequenos que voam do herói até a casa onde o robô aparece.

PECAS = [
    """
.l.l.
lgggl
.gdg.
lgggl
.l.l.
""",  # engrenagem
    """
rrRr
rmmr
""",  # placa
    """
w
l
g
""",  # parafuso
    """
B.
.B
B.
.B
""",  # mola
    """
c..
.uc
..c
""",  # fio
    """
lll
.d.
""",  # pá de rotor
]


def linha_pecas():
    quadros = []
    for arte in PECAS:
        img = novo()
        linhas = grade(arte)
        h, w = len(linhas), max(len(l) for l in linhas)
        pintar(img, arte, (Q - w) // 2, (Q - h) // 2)
        contornar(img)
        quadros.append(img)
    return quadros


# ================================================================ ícones
# Ordem igual a qudgeon/robos/ModuloRobo.java, depois os chassis e o encaixe vazio.

ICONES = [
    # 0 blindagem
    """
.gggggggg.
gllwlllllg
glkllllklg
gllllllllg
gllllllllg
glkllllklg
.gllllllg.
..gllllg..
...gggg...
""",
    # 1 servomotores
    """
....l.l.....
...lgggl....
..lggdggl...
...gdkdg..y.
..lggdggl.yy
...lgggl.yyy
....l.l...yy
..........y.
""",
    # 2 bobina de choque
    """
....y....
...yY....
..gBg....
..BbB....
..gBg.y..
..BbB.Yy.
..gBg..y.
..BbB....
..gdg....
""",
    # 3 lança-chamas
    """
.......y..
......yoy.
.ggg.yoYo.
gllldoYYo.
gddddoYo..
.ggg..oy..
..d.......
""",
    # 4 projetor de escudo
    """
...cccc...
..cC..Cc..
.cC....Cc.
.c..ll..c.
.c.lwwl.c.
.cC.gg.Cc.
..cC..Cc..
...cccc...
""",
    # 5 scanner
    """
.........c.
...ggg..c..
..gllwg..c.
.glkCklg.c.
..gllwg..c.
...ggg..c..
....d....c.
...ddd.....
""",
    # 6 bateria auxiliar
    """
...gg...
.dddddd.
.dYyyyd.
.dyyyyd.
.dddddd.
.dnnnnd.
.dnnnnd.
.dddddd.
""",
    # 7 autorreparo
    """
.ll.......
lgl.......
.lgl...N..
..lgl..N..
...lgl.NNN
....lg.N..
.....gNN..
""",
    # 8 chassi Faísca (ícone)
    None,
    # 9 chassi Zelador
    None,
    # 10 chassi Sentinela
    None,
    # 11 encaixe vazio
    """
.d.d.d.d.
d.......d
.........
d.......d
.........
d.......d
.d.d.d.d.
""",
]

# ================================================================ Núcleo (item)

NUCLEO = """
....y.....
....d.....
..gggggg..
.gwlllllgd
.gl.cc.lgd
.glcCCclgd
.glcCCclgd
.gl.cc.lgd
.glllllgdd
..gddddgd.
..........
"""


def icone(arte):
    img = novo()
    linhas = grade(arte)
    h, w = len(linhas), max(len(l) for l in linhas)
    pintar(img, arte, (Q - w) // 2, (Q - h) // 2)
    contornar(img)
    return img


def main():
    linhas = [linha_faisca(), linha_zelador(), linha_sentinela(), linha_pecas()]
    folha = Image.new('RGBA', (Q * COLUNAS, Q * len(linhas)), (0, 0, 0, 0))
    for j, quadros in enumerate(linhas):
        for i, q in enumerate(quadros):
            folha.paste(q, (Q * i, Q * j))
    folha.save(os.path.join(SPRITES, 'qudgeon_robos.png'))

    retratos = {8: linhas[0][0], 9: linhas[1][0], 10: linhas[2][0]}
    colunas = 8
    total = len(ICONES)
    atlas = Image.new('RGBA', (Q * colunas, Q * ((total + colunas - 1) // colunas)), (0, 0, 0, 0))
    for i, arte in enumerate(ICONES):
        img = retratos[i] if arte is None else icone(arte)
        atlas.paste(img, ((i % colunas) * Q, (i // colunas) * Q))
    atlas.save(os.path.join(INTERFACES, 'qudgeon_robos_icones.png'))

    # Núcleo do robô em items.png: linha do Qudgeon (y = 12), coluna 9 (x = 8)
    items_path = os.path.join(SPRITES, 'items.png')
    items = Image.open(items_path).convert('RGBA')
    x0, y0 = 8 * Q, 12 * Q
    for y in range(Q):
        for x in range(Q):
            items.putpixel((x0 + x, y0 + y), (0, 0, 0, 0))
    n = Image.new('RGBA', (12, 13), (0, 0, 0, 0))
    pintar(n, NUCLEO, 1, 1)
    contornar(n)
    items.paste(n, (x0, y0), n)
    items.save(items_path)

    if '--previa' in sys.argv:
        escala = 6
        previa = folha.resize((folha.width * escala, folha.height * escala), Image.NEAREST)
        fundo = Image.new('RGBA', previa.size, (58, 50, 46, 255))
        fundo.alpha_composite(previa)
        fundo.save('/tmp/qg/previa_robos.png')
        a = atlas.resize((atlas.width * 8, atlas.height * 8), Image.NEAREST)
        f2 = Image.new('RGBA', a.size, (58, 50, 46, 255))
        f2.alpha_composite(a)
        f2.save('/tmp/qg/previa_icones.png')
        it = items.crop((x0, y0, x0 + Q, y0 + Q)).resize((Q * 10, Q * 10), Image.NEAREST)
        f3 = Image.new('RGBA', it.size, (58, 50, 46, 255))
        f3.alpha_composite(it)
        f3.save('/tmp/qg/previa_nucleo.png')


if __name__ == '__main__':
    main()
