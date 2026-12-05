#!/usr/bin/env python3
# Pixel Qudgeon: desenha o logo da tela inicial (interfaces/banners.png) com letras próprias:
# placas de metal enferrujado, rebites e gosma mutagênica escorrendo. Grava as quatro regiões
# do título (retrato, brilho do retrato, paisagem, brilho da paisagem) nas mesmas posições que
# BannerSprites usa, sem tocar no resto do atlas.
# Uso: python3 tools/qudgeon/logo.py [previa.png]  (a partir da raiz do repositório)
from PIL import Image, ImageDraw
import os, random, sys

# letras desenhadas com formas simples (retângulos arredondados e polígonos), sem suavização,
# com 24 pixels de altura e hastes de 5 pixels
ALTURA = 24
ESPACO = 2
ESPACO_PALAVRA = 8


def _P(d):
    d.rounded_rectangle((0, 0, 14, 14), radius=5, fill=1)
    d.rectangle((0, 0, 4, 23), fill=1)
    d.rectangle((0, 0, 6, 3), fill=1)
    d.rounded_rectangle((5, 4, 9, 10), radius=1, fill=0)


def _I(d):
    d.rectangle((2, 0, 6, 23), fill=1)
    d.rectangle((0, 0, 8, 3), fill=1)
    d.rectangle((0, 20, 8, 23), fill=1)


def _X(d):
    d.polygon([(0, 0), (5, 0), (15, 23), (10, 23)], fill=1)
    d.polygon([(10, 0), (15, 0), (5, 23), (0, 23)], fill=1)


def _E(d):
    d.rectangle((0, 0, 4, 23), fill=1)
    d.rectangle((0, 0, 12, 3), fill=1)
    d.rectangle((0, 10, 10, 13), fill=1)
    d.rectangle((0, 20, 12, 23), fill=1)


def _L(d):
    d.rectangle((0, 0, 4, 23), fill=1)
    d.rectangle((0, 20, 12, 23), fill=1)


def _O(d):
    d.rounded_rectangle((0, 0, 15, 23), radius=6, fill=1)
    d.rounded_rectangle((5, 4, 10, 19), radius=2, fill=0)


def _Q(d):
    _O(d)
    # rabo saindo do canto de baixo, à direita
    d.polygon([(9, 16), (12, 16), (16, 22), (13, 22)], fill=1)
    d.line([(9, 15), (15, 23)], fill=0, width=1)
    d.polygon([(10, 15), (13, 15), (17, 22), (14, 22)], fill=1)
    d.rectangle((13, 21, 18, 25), fill=1)


def _U(d):
    d.rounded_rectangle((0, -12, 15, 23), radius=6, fill=1)
    d.rounded_rectangle((5, -12, 10, 19), radius=2, fill=0)


def _D(d):
    d.rounded_rectangle((0, 0, 15, 23), radius=7, fill=1)
    d.rectangle((0, 0, 7, 23), fill=1)
    d.rounded_rectangle((5, 4, 10, 19), radius=2, fill=0)


def _G(d):
    _O(d)
    d.rectangle((11, 6, 15, 11), fill=0)
    d.rectangle((8, 12, 15, 15), fill=1)
    d.rectangle((11, 12, 15, 23), fill=1)
    d.rounded_rectangle((0, 0, 15, 23), radius=6, outline=None)


def _N(d):
    d.rectangle((0, 0, 4, 23), fill=1)
    d.rectangle((11, 0, 15, 23), fill=1)
    d.polygon([(0, 0), (5, 0), (15, 23), (10, 23)], fill=1)


FORMAS = {'P': (15, _P), 'I': (9, _I), 'X': (16, _X), 'E': (13, _E), 'L': (13, _L), 'O': (16, _O),
          'Q': (19, _Q), 'U': (16, _U), 'D': (16, _D), 'G': (16, _G), 'N': (16, _N)}


def mascara_letra(ch):
    w, f = FORMAS[ch]
    img = Image.new('1', (w, ALTURA + 3), 0)
    f(ImageDraw.Draw(img))
    m = [[bool(img.getpixel((x, y))) for x in range(w)] for y in range(ALTURA + 3)]
    # chanfro de 1 pixel nos cantos de fora
    saida = [linha[:] for linha in m]
    for y in range(len(m)):
        for x in range(w):
            if not m[y][x]:
                continue
            viz = lambda xx, yy: 0 <= xx < w and 0 <= yy < len(m) and m[yy][xx]
            for dx, dy in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
                if not viz(x + dx, y) and not viz(x, y + dy):
                    saida[y][x] = False
    while saida and not any(saida[-1]):
        saida.pop()
    return saida


def largura_texto(texto):
    w = 0
    for i, ch in enumerate(texto):
        if ch == ' ':
            w += ESPACO_PALAVRA
            continue
        w += FORMAS[ch][0] + (ESPACO if i < len(texto) - 1 and texto[i + 1] != ' ' else 0)
    return w


# metal enferrujado, do brilho para a sombra
LUZ = (246, 196, 128)
CLARO = (214, 142, 78)
BASE = [(190, 112, 58), (168, 94, 48), (146, 78, 40), (124, 62, 34)]
ESCURO = (84, 40, 26)
RISCO = (102, 50, 30)
REBITE = (255, 226, 170)
CONTORNO = (22, 14, 18, 255)
SOMBRA = (8, 6, 10, 150)
# gosma mutagênica
GOSMA = [(46, 120, 52), (82, 182, 72), (150, 238, 104), (220, 255, 170)]


class Tela:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.m = [[0] * w for _ in range(h)]   # 0 vazio, n = id da letra
        self.cor = Image.new('RGBA', (w, h), (0, 0, 0, 0))
        self.gosma = [[0] * w for _ in range(h)]  # 0 nada, 1..4 tom da gosma
        self.letras = []  # (id, x0, y0, w, h)

    def escrever(self, texto, x0, y0):
        x = x0
        for i, ch in enumerate(texto):
            if ch == ' ':
                x += ESPACO_PALAVRA
                continue
            m = mascara_letra(ch)
            ident = len(self.letras) + 1
            self.letras.append((ident, x, y0, FORMAS[ch][0], len(m)))
            for yy, linha in enumerate(m):
                for xx, v in enumerate(linha):
                    if v and 0 <= x + xx < self.w and 0 <= y0 + yy < self.h:
                        self.m[y0 + yy][x + xx] = ident
            x += FORMAS[ch][0] + ESPACO

    def cheio(self, x, y):
        return 0 <= x < self.w and 0 <= y < self.h and self.m[y][x] != 0

    def pintar_letras(self, semente):
        rnd = random.Random(semente)
        for (ident, x0, y0, lw, lh) in self.letras:
            for y in range(y0, y0 + lh):
                for x in range(x0, x0 + lw):
                    if self.m[y][x] != ident:
                        continue
                    acima, abaixo = self.cheio(x, y - 1), self.cheio(x, y + 1)
                    esq, dir_ = self.cheio(x - 1, y), self.cheio(x + 1, y)
                    if not acima:
                        c = LUZ
                    elif not esq:
                        c = CLARO
                    elif not abaixo:
                        c = ESCURO
                    elif not dir_:
                        c = BASE[3]
                    else:
                        banda = min(3, (y - y0) * 4 // ALTURA)
                        c = BASE[banda]
                    self.cor.putpixel((x, y), c + (255,))
            # riscos de ferrugem
            for _ in range(lw * lh // 40):
                x, y = rnd.randrange(x0, x0 + lw), rnd.randrange(y0 + 2, y0 + lh - 2)
                if self.m[y][x] == ident and self.cheio(x, y - 1) and self.cheio(x, y + 1) \
                        and self.cheio(x - 1, y) and self.cheio(x + 1, y):
                    self.cor.putpixel((x, y), RISCO + (255,))
            # rebites nas hastes: um pixel claro com sombra embaixo
            for y in (y0 + 4, y0 + lh - 6):
                for x in range(x0 + 1, x0 + lw - 1):
                    if all(self.cheio(xx, yy) for xx in (x - 1, x, x + 1) for yy in (y - 1, y, y + 1, y + 2)) \
                            and not self.cheio(x - 2, y) and rnd.random() < 0.9:
                        self.cor.putpixel((x, y), REBITE + (255,))
                        self.cor.putpixel((x, y + 1), ESCURO + (255,))
                        break

    def escorrer(self, semente, chance_topo=0.6, gotas_por_letra=(1, 2)):
        rnd = random.Random(semente)
        livre = lambda x, y: 0 <= x < self.w and 0 <= y < self.h and self.m[y][x] == 0
        for (ident, x0, y0, lw, lh) in self.letras:
            # gosma cobrindo parte do topo da letra, com espessura irregular
            if rnd.random() < chance_topo:
                ini = x0 + rnd.randrange(0, max(1, lw // 2))
                fim = min(x0 + lw, ini + rnd.randrange(5, lw + 2))
                esp = rnd.randint(1, 2)
                for x in range(ini, fim):
                    topo = next((y for y in range(y0, y0 + lh) if self.m[y][x] == ident), None)
                    if topo is None:
                        continue
                    esp = max(1, min(3, esp + rnd.choice((-1, 0, 0, 1))))
                    for k in range(esp + 1):
                        if self.m[topo + k][x] == ident:
                            self.gosma[topo + k][x] = (4, 3, 2, 2)[k]
                    # um fio escorrendo pela frente da letra
                    if rnd.random() < 0.18:
                        comp = rnd.randint(2, 5)
                        for k in range(esp + 1, esp + 1 + comp):
                            if topo + k < self.h and self.m[topo + k][x] == ident:
                                self.gosma[topo + k][x] = 2
                        if topo + esp + comp < self.h and self.m[topo + esp + comp][x] == ident:
                            self.gosma[topo + esp + comp][x] = 3
            # gotas pingando da base das letras, sem invadir a linha de baixo
            n = rnd.randint(*gotas_por_letra)
            bases = []
            for x in range(x0, x0 + lw):
                ys = [y for y in range(y0, min(self.h, y0 + lh)) if self.m[y][x] == ident]
                if ys and livre(x, max(ys) + 1) and livre(x + 1, max(ys) + 1) and self.m[max(ys)][x + 1 if x + 1 < self.w else x] == ident:
                    bases.append((x, max(ys)))
            rnd.shuffle(bases)
            usados = []
            for x, fundo in bases:
                if len(usados) >= n:
                    break
                if any(abs(x - u) < 4 for u in usados):
                    continue
                usados.append(x)
                larg = 2 if rnd.random() < 0.75 else 1
                comp = rnd.randint(3, 10)
                y = fundo + 1
                k = 0
                while k < comp and all(livre(x + d, y + 2) for d in range(larg)):
                    for d in range(larg):
                        self.gosma[y][x + d] = 2 if d == larg - 1 and larg == 2 else 3
                    y += 1
                    k += 1
                    if k == 3 and larg == 2 and rnd.random() < 0.3:
                        larg = 1
                # gota na ponta
                if k >= 2:
                    gota = ((0, 0, 4), (1, 0, 3), (-1, 0, 2), (2, 0, 2), (0, 1, 2), (1, 1, 2), (-1, 1, 1), (2, 1, 1),
                            (0, 2, 1), (1, 2, 1)) if larg == 2 else \
                           ((0, 0, 4), (-1, 0, 3), (1, 0, 2), (0, 1, 2), (-1, 1, 2), (1, 1, 1), (0, 2, 1))
                    for (dx, dy, t) in gota:
                        if livre(x + dx, y + dy):
                            self.gosma[y + dy][x + dx] = max(self.gosma[y + dy][x + dx], t)

    def compor(self):
        img = Image.new('RGBA', (self.w, self.h), (0, 0, 0, 0))
        forma = [[self.m[y][x] != 0 or self.gosma[y][x] != 0 for x in range(self.w)] for y in range(self.h)]
        # sombra projetada
        for y in range(self.h):
            for x in range(self.w):
                if forma[y][x] and y + 2 < self.h and x + 1 < self.w:
                    img.putpixel((x + 1, y + 2), SOMBRA)
        # contorno
        for y in range(self.h):
            for x in range(self.w):
                if not forma[y][x]:
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                        nx, ny = x + dx, y + dy
                        if 0 <= nx < self.w and 0 <= ny < self.h and forma[ny][nx]:
                            img.putpixel((x, y), CONTORNO)
                            break
        img.alpha_composite(self.cor)
        for y in range(self.h):
            for x in range(self.w):
                g = self.gosma[y][x]
                if g:
                    img.putpixel((x, y), GOSMA[g - 1] + (255,))
        return img

    def brilho(self):
        # camada desenhada em modo de luz (somando), pulsando por cima do título
        img = Image.new('RGBA', (self.w, self.h), (0, 0, 0, 0))
        raio = 2
        for y in range(self.h):
            for x in range(self.w):
                melhor = 0
                for dy in range(-raio, raio + 1):
                    for dx in range(-raio, raio + 1):
                        xx, yy = x + dx, y + dy
                        if 0 <= xx < self.w and 0 <= yy < self.h and self.gosma[yy][xx]:
                            d = max(abs(dx), abs(dy))
                            melhor = max(melhor, (110, 60, 25)[d])
                if melhor:
                    img.putpixel((x, y), (90, 255, 120, melhor))
        return img


def titulo(w, h, linhas, semente):
    t = Tela(w, h)
    alt_total = len(linhas) * ALTURA + (len(linhas) - 1) * 6
    y = (h - alt_total) // 2 - 6
    for texto in linhas:
        lw = largura_texto(texto)
        t.escrever(texto, (w - lw) // 2, y)
        y += ALTURA + 6
    t.pintar_letras(semente)
    t.escorrer(semente + 1)
    return t.compor(), t.brilho()


REGIOES = {
    # (x, y, w, h) das regiões em banners.png, como em BannerSprites
    'retrato': (0, 0, 139, 100), 'brilho_retrato': (139, 0, 139, 100),
    'paisagem': (0, 100, 240, 57), 'brilho_paisagem': (240, 100, 240, 57),
}


def main():
    raiz = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
    caminho = os.path.join(raiz, 'core', 'src', 'main', 'assets', 'interfaces', 'banners.png')
    atlas = Image.open(caminho).convert('RGBA')
    ret, ret_b = titulo(139, 100, ['PIXEL', 'QUDGEON'], 7)
    pai, pai_b = titulo(240, 57, ['PIXEL QUDGEON'], 11)
    for nome, img in (('retrato', ret), ('brilho_retrato', ret_b), ('paisagem', pai), ('brilho_paisagem', pai_b)):
        x, y, w, h = REGIOES[nome]
        atlas.paste(Image.new('RGBA', (w, h), (0, 0, 0, 0)), (x, y))
        atlas.paste(img, (x, y))
    if len(sys.argv) > 1:
        fundo = Image.new('RGBA', atlas.size, (26, 28, 40, 255))
        fundo.alpha_composite(atlas)
        fundo.resize((atlas.width * 3, atlas.height * 3), Image.NEAREST).save(sys.argv[1])
    else:
        atlas.save(caminho)


if __name__ == '__main__':
    main()
