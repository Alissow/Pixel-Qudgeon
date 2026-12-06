#!/usr/bin/env python3
# Pixel Qudgeon: ferramentas para desenhar bichos à mão em quadros ASCII (estilo chapado, poucos tons).
# Cada desenho é uma lista de linhas; '.' é transparente e cada outra letra é uma cor da paleta.
# As funções daqui movem, sobrepõem, achatam e contornam desenhos para montar as animações.
import textwrap

from PIL import Image


def hexa(c, a=255):
    c = c.lstrip('#')
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), a)


def arte(texto, w, h):
    """Converte um bloco de texto em grade w x h (completa com '.'); ignora a indentação comum."""
    linhas = [l for l in textwrap.dedent(texto).strip('\n').split('\n')]
    grade = []
    for y in range(h):
        l = linhas[y] if y < len(linhas) else ''
        l = (l + '.' * w)[:w]
        grade.append(list(l))
    return grade


def copia(g):
    return [list(l) for l in g]


def vazia(w, h):
    return [['.'] * w for _ in range(h)]


def mover(g, dx, dy):
    h, w = len(g), len(g[0])
    out = vazia(w, h)
    for y in range(h):
        for x in range(w):
            if g[y][x] != '.':
                nx, ny = x + dx, y + dy
                if 0 <= nx < w and 0 <= ny < h:
                    out[ny][nx] = g[y][x]
    return out


def sobrepor(base, cima, dx=0, dy=0):
    out = copia(base)
    h, w = len(out), len(out[0])
    for y in range(len(cima)):
        for x in range(len(cima[0])):
            ch = cima[y][x]
            if ch != '.':
                nx, ny = x + dx, y + dy
                if 0 <= nx < w and 0 <= ny < h:
                    out[ny][nx] = ' ' if ch == ' ' else ch
    # ' ' apaga (vira transparente)
    for y in range(h):
        for x in range(w):
            if out[y][x] == ' ':
                out[y][x] = '.'
    return out


def trocar(g, mapa):
    return [[mapa.get(ch, ch) for ch in l] for l in g]


def espelhar(g):
    return [list(reversed(l)) for l in g]


def achatar(g, fator, chao=None):
    """Achata na vertical mantendo o pé no chão (linha mais baixa ocupada)."""
    h, w = len(g), len(g[0])
    ocup = [y for y in range(h) if any(ch != '.' for ch in g[y])]
    if not ocup:
        return copia(g)
    topo, pe = ocup[0], ocup[-1] if chao is None else chao
    alt = pe - topo + 1
    nova = max(1, int(round(alt * fator)))
    out = vazia(w, h)
    for k in range(nova):
        src = topo + int(k * alt / nova)
        out[pe - nova + 1 + k] = list(g[src])
    return out


def esticar_x(g, fator):
    h, w = len(g), len(g[0])
    cx = w / 2.0
    out = vazia(w, h)
    for y in range(h):
        for x in range(w):
            sx = int(round(cx + (x - cx) / fator))
            if 0 <= sx < w:
                out[y][x] = g[y][sx]
    return out


def contornar(g, cor='K', diagonais=False):
    """Contorno de 1 px por fora de tudo que não é transparente."""
    h, w = len(g), len(g[0])
    out = copia(g)
    viz = [(1, 0), (-1, 0), (0, 1), (0, -1)]
    if diagonais:
        viz += [(1, 1), (-1, 1), (1, -1), (-1, -1)]
    for y in range(h):
        for x in range(w):
            if g[y][x] == '.':
                for dx, dy in viz:
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < w and 0 <= ny < h and g[ny][nx] not in ('.', cor):
                        out[y][x] = cor
                        break
    return out


def imagem(g, pal):
    h, w = len(g), len(g[0])
    im = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    for y in range(h):
        for x in range(w):
            ch = g[y][x]
            if ch != '.' and ch in pal:
                c = pal[ch]
                im.putpixel((x, y), hexa(c) if isinstance(c, str) else c)
    return im


def folha(linhas_de_quadros, w, h, por_linha, largura=None, altura=None):
    """linhas_de_quadros: lista de listas de imagens; cada lista começa numa linha nova da folha."""
    W = largura or w * por_linha
    n_linhas = sum((len(q) + por_linha - 1) // por_linha for q in linhas_de_quadros)
    H = altura or h * n_linhas
    out = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    linha = 0
    for quadros in linhas_de_quadros:
        for k, q in enumerate(quadros):
            out.alpha_composite(q, ((k % por_linha) * w, (linha + k // por_linha) * h))
        linha += (len(quadros) + por_linha - 1) // por_linha
    return out
