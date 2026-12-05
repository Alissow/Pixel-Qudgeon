#!/usr/bin/env python3
# Pixel Qudgeon: desenha os moradores do Abrigo.
#  - sprites/qudgeon_moradores.png   quadros 16x16, uma linha por morador, 4 quadros por linha:
#                                    0 parado, 1 respirando, 2 piscando, 3 gesto próprio
#    linha 0 Tia Rebite (Ferrugentos), 1 Irmão Líquen (Coro do Micélio),
#    linha 2 Capitã Halita (Vigília de Sal), 3 Eco (a cópia que ficou)
# Arte original do Pixel Qudgeon. Cada desenho ganha contorno escuro automático
# (o de Eco é azulado e meio transparente, porque Eco saiu do tanque pela metade).
# Uso: python3 tools/qudgeon/moradores.py  (a partir da raiz do repositório)
from PIL import Image
import os
import sys

RAIZ = os.path.join(os.path.dirname(__file__), '..', '..')
SPRITES = os.path.join(RAIZ, 'core', 'src', 'main', 'assets', 'sprites')

Q = 16          # lado do quadro
QUADROS = 4     # quadros por morador


def hexa(c, a=255):
    c = c.lstrip('#')
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), a)


PALETA = {
    'k': hexa('1c161a'),                                            # olhos e detalhes escuros
    's': hexa('e8b48c'), 'S': hexa('b97a56'),                       # pele
    'h': hexa('c9c6cc'), 'H': hexa('8d8a94'),                       # cabelo grisalho
    'd': hexa('3d3a42'), 'g': hexa('6b6872'), 'l': hexa('9e9aa5'), 'w': hexa('dcd8de'),   # aço
    'm': hexa('6e2e16'), 'r': hexa('b4522a'), 'R': hexa('e07a4a'),  # ferrugem
    'b': hexa('a8742e'), 'B': hexa('e0b050'), 'c': hexa('5fd6e0'),  # latão e lente
    'o': hexa('4a3424'), 'O': hexa('76553a'),                       # couro e túnica marrom
    'v': hexa('2f4a2a'), 'n': hexa('4f7a3a'), 'N': hexa('82a95a'),  # musgo
    'e': hexa('c8462e'), 'E': hexa('f08a5a'), 'y': hexa('f2e6c4'),  # cogumelos
    'f': hexa('b6ffb0'),                                            # pontos que brilham
    'W': hexa('f4f8fa'), 'p': hexa('bcd4e4'), 'P': hexa('7f9ab2'),  # sal
    'z': hexa('26314e'), 'Z': hexa('3e5080'),                       # capa azul da Vigília
    'C': hexa('c8f8f8', 210), 'u': hexa('6cc4d0', 200), 'U': hexa('2e7c8c', 200),   # Eco
    'x': hexa('0e3a44', 220), 'X': hexa('f0ffff', 230),
}
CONTORNO = hexa('140f14')
CONTORNO_ECO = hexa('0c2a36', 190)


def pintar(img, arte, ox=0, oy=0):
    for y, linha in enumerate(arte.strip('\n').split('\n')):
        for x, ch in enumerate(linha):
            if ch in PALETA:
                px, py = ox + x, oy + y
                if 0 <= px < img.width and 0 <= py < img.height:
                    img.putpixel((px, py), PALETA[ch])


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


def trocar(arte, trocas):
    # trocas: lista de (linha, coluna, caractere)
    linhas = [list(l) for l in arte.strip('\n').split('\n')]
    for y, x, ch in trocas:
        linhas[y][x] = ch
    return '\n'.join(''.join(l) for l in linhas)


def respirar(arte, ate=8):
    # desce a cabeça e o tronco 1 pixel, mantendo as pernas no lugar
    linhas = arte.strip('\n').split('\n')
    vazia = '.' * len(linhas[0])
    topo = [vazia] + linhas[:ate]
    return '\n'.join(topo + linhas[ate + 1:])


def quadro(arte, contorno=CONTORNO):
    img = Image.new('RGBA', (Q, Q), (0, 0, 0, 0))
    pintar(img, arte)
    return contornar(img, contorno)


# ================================================================ Tia Rebite
# Sucateira velha dos Ferrugentos: coque grisalho, óculos de solda de latão na testa,
# macacão cor de ferrugem e o braço direito (da tela) de aço, segurando uma chave inglesa.

REBITE = """
................
......hhh.......
.....hHhhh......
....hhhhhhh.....
....bcBbBcb.....
....hssssss.....
....sksssks.....
.....ssSss......
....rrrrrrg.....
...srRrrrrlg....
...srrrrrrlgw...
...SrrRRrrgdw...
....rrrrrr.ww...
....mmmmmm.w....
....dd..dd......
................
"""


def rebite():
    q0 = REBITE
    q1 = respirar(REBITE, 12)
    q2 = trocar(REBITE, [(6, 5, 's'), (6, 8, 's'), (6, 5, 'S'), (6, 8, 'S')])
    # gesto: ergue a chave inglesa
    q3 = trocar(REBITE, [(10, 12, '.'), (11, 12, '.'), (12, 11, '.'), (12, 12, '.'), (13, 11, '.'),
                         (8, 11, 'w'), (7, 11, 'w'), (7, 12, 'w'), (6, 12, 'w'), (9, 12, 'g')])
    return [quadro(q) for q in (q0, q1, q2, q3)]


# ================================================================ Irmão Líquen
# Irmão do Coro do Micélio: capuz e túnica de musgo, rosto pálido com pontos que brilham,
# cogumelos crescendo no capuz e no ombro, cajado de raiz.

LIQUEN = """
................
........ee......
.......eEee.....
......vvyvv.....
.....vnnnnnv....
....vnssssnv....
....vskssksv....
....vnssSsnv....
..Ovvnnnnnnvvee.
..osnnnNnnnnEee.
..o.vnnNfnnv.y..
..o.vnnNnnnv....
..o.vnnNnnfv....
..o.vvnnnnvv....
..o..oo..oo.....
................
"""


def liquen():
    q0 = LIQUEN
    q1 = respirar(LIQUEN, 12)
    q2 = trocar(LIQUEN, [(6, 6, 's'), (6, 9, 's')])
    # gesto: os pontos do corpo e os cogumelos brilham
    q3 = trocar(LIQUEN, [(2, 8, 'f'), (9, 13, 'f'), (9, 7, 'f'), (11, 8, 'f'), (7, 9, 'f')])
    return [quadro(q) for q in (q0, q1, q2, q3)]


# ================================================================ Capitã Halita
# Capitã da Vigília de Sal: elmo de aço com crista de cristal de sal, ombreiras de sal,
# capa azul-escura e uma lança em pé.

HALITA = """
...........w....
......pW...l....
.....pWWp..l....
....gggggg.l....
....gssssg.l....
....gkssks.d....
.....ssss..d....
...WpzzzzpWsd...
..pWPzZZzPWsd...
...z.zZZzz..d...
...z.zzzzz..d...
...z.zzZzz..d...
....zzzzzz..d...
....ggg.gg..d...
....dd..dd..d...
................
"""


def halita():
    q0 = HALITA
    q1 = respirar(HALITA, 12)
    q2 = trocar(HALITA, [(5, 5, 's'), (5, 8, 's')])
    # gesto: bate a lança no chão (a ponta brilha e a capa balança)
    q3 = trocar(HALITA, [(0, 11, 'W'), (1, 11, 'W'), (9, 3, '.'), (9, 2, 'z'), (10, 3, '.'), (10, 2, 'z')])
    return [quadro(q) for q in (q0, q1, q2, q3)]


# ================================================================ Eco
# Uma cópia antiga que saiu do tanque pela metade: silhueta de gente azul-clara, meio
# transparente, com olhos vazios e faixas que falham como uma fita riscada.

ECO = """
................
.....uuuu.......
....uCCCCu......
....CCCCCCu.....
....CxCCxCu.....
....CCCCCCu.....
.....CCCC.......
....uuuuuuu.....
...uCuuuuuCu....
...uCuUUuuCu....
...uCuuuuuCu....
....uuuuuuu.....
....uUUUUUu.....
....uu...uu.....
....UU...UU.....
................
"""


def falha(arte, linha, desloca):
    linhas = [list(l) for l in arte.strip('\n').split('\n')]
    l = linhas[linha]
    if desloca > 0:
        linhas[linha] = ['.'] * desloca + l[:-desloca]
    else:
        linhas[linha] = l[-desloca:] + ['.'] * (-desloca)
    return '\n'.join(''.join(x) for x in linhas)


def eco():
    q0 = ECO
    q1 = respirar(ECO, 12)
    q2 = trocar(ECO, [(4, 5, 'C'), (4, 8, 'C')])
    # gesto: a fita falha, faixas do corpo escorregam para os lados e um brilho branco passa
    q3 = falha(falha(ECO, 4, 1), 9, -1)
    q3 = trocar(q3, [(10, 4, 'X'), (10, 5, 'X'), (10, 6, 'X'), (10, 7, 'X')])
    return [quadro(q, CONTORNO_ECO) for q in (q0, q1, q2, q3)]


MORADORES = [rebite, liquen, halita, eco]


def main():
    folha = Image.new('RGBA', (Q * QUADROS, Q * len(MORADORES)), (0, 0, 0, 0))
    for linha, desenhar in enumerate(MORADORES):
        for col, img in enumerate(desenhar()):
            folha.paste(img, (col * Q, linha * Q), img)
    folha.save(os.path.join(SPRITES, 'qudgeon_moradores.png'))

    if '--previa' in sys.argv:
        os.makedirs('/tmp/qg', exist_ok=True)
        fundo = Image.new('RGBA', folha.size, hexa('3a3440'))
        fundo.alpha_composite(folha)
        fundo.resize((folha.width * 10, folha.height * 10), Image.NEAREST).save('/tmp/qg/previa_moradores.png')


if __name__ == '__main__':
    main()
