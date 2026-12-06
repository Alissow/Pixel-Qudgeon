#!/usr/bin/env python3
# Pixel Qudgeon: rasterizador simples de bichos em pixel art.
# Um quadro é uma lista de partes (elipses, linhas, pontos) com material e profundidade. Cada pixel fica com a parte
# mais na frente, ganha um tom pela "normal" da elipse (luz vinda de cima e da esquerda) e no fim tudo recebe um
# contorno escuro da cor vizinha. Assim as animações saem só mexendo números, sem desenhar quadro a quadro.
from PIL import Image
import math


def hexa(c, a=255):
    c = c.lstrip('#')
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), a)


def rampa(*cores):
    return [hexa(c) for c in cores]


def mistura(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3)) + (255,)


def h(x, y, s=0):
    n = (x * 374761393 + y * 668265263 + s * 2147483647) & 0xffffffff
    n = ((n ^ (n >> 13)) * 1274126177) & 0xffffffff
    n = n ^ (n >> 16)
    return (n & 0xffffff) / float(0x1000000)


BAYER = [[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]


def tom(r, v, x, y, pontilhar=True):
    v = max(0.0, min(0.999, v))
    f = v * (len(r) - 1)
    i = int(f)
    if i >= len(r) - 1:
        return r[-1]
    if not pontilhar:
        return r[i + 1] if f - i > 0.5 else r[i]
    return r[i + 1] if (f - i) * 16 > BAYER[y & 3][x & 3] + 0.5 else r[i]


class Elipse:
    def __init__(self, cx, cy, rx, ry, mat, z=0, ang=0.0, luz=0.0, plano=False):
        self.cx, self.cy, self.rx, self.ry = cx, cy, rx, ry
        self.mat, self.z, self.ang, self.luz, self.plano = mat, z, ang, luz, plano

    def amostra(self, x, y):
        dx, dy = x + 0.5 - self.cx, y + 0.5 - self.cy
        if self.ang:
            ca, sa = math.cos(self.ang), math.sin(self.ang)
            dx, dy = dx * ca + dy * sa, -dx * sa + dy * ca
        nx, ny = dx / self.rx, dy / self.ry
        d = nx * nx + ny * ny
        if d > 1.0:
            return None
        if self.plano:
            return 0.55 + self.luz
        nz = math.sqrt(max(0.0, 1.0 - d))
        # luz de cima-esquerda
        v = 0.5 + (-0.45 * nx - 0.65 * ny + 0.35 * nz) * 0.55 + self.luz
        return v


class Linha:
    def __init__(self, pts, mat, z=0, larg=1.0, luz=0.0):
        self.pts, self.mat, self.z, self.larg, self.luz = pts, mat, z, larg, luz

    def amostra(self, x, y):
        px, py = x + 0.5, y + 0.5
        best = 9e9
        for (ax, ay), (bx, by) in zip(self.pts, self.pts[1:]):
            vx, vy = bx - ax, by - ay
            L = vx * vx + vy * vy
            t = 0 if L == 0 else max(0.0, min(1.0, ((px - ax) * vx + (py - ay) * vy) / L))
            qx, qy = ax + vx * t, ay + vy * t
            best = min(best, math.hypot(px - qx, py - qy))
        if best <= self.larg * 0.5 + 0.15:
            return 0.5 + self.luz
        return None


class Ponto:
    def __init__(self, x, y, mat, z=100, tom_=0.5):
        self.x, self.y, self.mat, self.z, self.t = int(x), int(y), mat, z, tom_

    def amostra(self, x, y):
        return self.t if (x == self.x and y == self.y) else None


def desenhar(w, h_, partes, paletas, contorno=True, cor_contorno=None, escurecer=0.0, alfa=1.0, textura=None,
             pontilhar=False):
    # paletas: material -> rampa (escuro -> claro). Material começando com '!' não pontilha (olhos, brilho).
    melhor = [[None] * w for _ in range(h_)]
    for p in partes:
        for y in range(h_):
            for x in range(w):
                v = p.amostra(x, y)
                if v is None:
                    continue
                atual = melhor[y][x]
                if atual is None or p.z >= atual[0]:
                    melhor[y][x] = (p.z, p.mat, v)
    img = Image.new('RGBA', (w, h_), (0, 0, 0, 0))
    for y in range(h_):
        for x in range(w):
            m = melhor[y][x]
            if m is None:
                continue
            z, mat, v = m
            r = paletas[mat.lstrip('!')]
            if textura and mat in textura:
                v += (h(x, y, textura[mat]) - 0.5) * 0.25
            c = tom(r, v, x, y, pontilhar=pontilhar and not mat.startswith('!'))
            if escurecer:
                c = mistura(c, (10, 10, 14, 255), escurecer)
            img.putpixel((x, y), c[:3] + (int(255 * alfa),))
    if contorno:
        base = img.copy()
        for y in range(h_):
            for x in range(w):
                if base.getpixel((x, y))[3] > 0:
                    continue
                viz = []
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < w and 0 <= ny < h_ and base.getpixel((nx, ny))[3] > 0:
                        viz.append(base.getpixel((nx, ny)))
                if viz:
                    if cor_contorno:
                        c = cor_contorno
                    else:
                        r_ = sum(v[0] for v in viz) // len(viz)
                        g_ = sum(v[1] for v in viz) // len(viz)
                        b_ = sum(v[2] for v in viz) // len(viz)
                        c = (r_ // 4, g_ // 4, b_ // 4 + 4, 255)
                    img.putpixel((x, y), c[:3] + (int(255 * alfa),))
    return img


def folha(quadros, w, h_, por_linha=16, linhas=None):
    linhas = linhas or (len(quadros) + por_linha - 1) // por_linha
    img = Image.new('RGBA', (w * por_linha, h_ * linhas), (0, 0, 0, 0))
    for i, q in enumerate(quadros):
        if q is not None:
            img.alpha_composite(q, ((i % por_linha) * w, (i // por_linha) * h_))
    return img
