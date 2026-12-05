#!/usr/bin/env python3
# Pixel Qudgeon: desenha o ícone do app Android a partir das
# grades de texto abaixo. O ícone adaptativo do Android tem três camadas de 54x54 pixels de arte
# (cada pixel = 2dp): fundo, frente e monocromático (ícone temático do Android 13+).
# Uso, a partir da raiz do repositório:
#   python3 tools/qudgeon/icone_app.py opcoes saida.png   -> folha comparando as opções
#   python3 tools/qudgeon/icone_app.py                    -> grava o ícone escolhido (ESCOLHIDO)
from PIL import Image, ImageDraw, ImageFont
import math, os, sys

ESCOLHIDO = 'cuba'  # escolhido pelo Alisson em 2026-12-05

PALETA = {
    # pele humana e cabelo
    'a': (150, 92, 62), 's': (214, 152, 110), 'S': (242, 198, 158),
    'h': (70, 44, 28), 'H': (118, 76, 44), 'I': (160, 108, 62),
    # pele mutante
    'g': (34, 96, 52), 'G': (70, 158, 72), 'L': (132, 214, 96), 'M': (196, 246, 150),
    # olhos
    'y': (255, 230, 70), 'Y': (255, 252, 190), 'w': (240, 240, 236), 'u': (70, 120, 200),
    # orelha
    'f': (96, 62, 44), 'F': (150, 104, 72), 'p': (210, 130, 130),
    # costura, boca, dente
    'x': (110, 30, 36), 'X': (214, 184, 150), 'm': (80, 24, 30), 't': (250, 250, 240),
    # latão
    '1': (92, 58, 30), '2': (150, 100, 46), '3': (206, 156, 72), '4': (246, 214, 130),
    # vidro e líquido mutagênico
    'v': (40, 70, 80), 'V': (120, 180, 190), 'W': (210, 246, 250),
    'q': (28, 110, 60), 'Q': (60, 180, 80), 'R': (140, 236, 110), 'T': (220, 255, 180), 'e': (20, 60, 40),
    # metal
    '5': (52, 56, 66), '6': (96, 104, 116), '7': (152, 160, 172), '8': (214, 220, 228),
    # ciano
    'c': (30, 110, 150), 'C': (80, 206, 240), 'D': (200, 250, 255),
    # ferrugem e faísca
    'r': (108, 46, 26), 'n': (170, 80, 38), 'N': (222, 132, 64), 'O': (250, 186, 110),
    'z': (255, 236, 90), 'Z': (255, 255, 210),
    'k': (20, 16, 24),
}
CONTORNO = (20, 16, 24, 255)

# metade herói, metade quimera: orelha de bicho, olho que brilha e a costura do enxerto
QUIMERA = """
......................F...
.....................FF...
....................FfF...
....................FpF...
...................FppfF..
......hhhhhhh.....FpppfF..
....hhHHHHHHHhh..GFpppfF..
...hHHIIIHHHHHhxGGFpppF...
..hHHIIHHHHHHHhxGLGFppF...
..hHIHHHHHHhhHhxGLLGFfF...
.hHHHHHhhhhsshhXXGLGGFF...
.hHHHhhsssssssaxGGGLGGGg..
.hHHhsssSSSSssaxGgGGGLGGg.
.hHhsshhhhSSssaxGGgggGGGg.
.hhssSSSSSSSssaXXGGGGGgGGg
.hhssskkkkSSssaxGgyyyygGGg
.hhsskwwukSSssaxgyYYyyygGg
.hhsskwukkSsssaxgyYyykygGg
.ahsssskkkSSssaXXyyyykygGg
..assSSSSSSssaaxggyyyygGGg
..assSSSSSsssaaxGGggggGGg.
..asssSSSSsssaaxgGGGLGGGg.
...asssssssssaXXgGGGGGGg..
...assssssssaaaxgGGGGGGg..
...asssmmmmmmmmxmmmmmmgg..
....assssssaaaaxmtGGtGg...
.....aassssaaaaXXGGGGgg...
......aaaaaaaaaxgggggg....
"""

# a Cuba de Enxerto: líquido mutagênico com uma cópia em formação
CUBA = """
..........5775..........
..........5665..........
....2222222222222222....
...234444444444444432...
...233333333333333332...
...123222222222222321...
...111111111111111111...
....vVVVVVVVVVVVVVqv....
....vWRRTRRRRRRRTRqv....
....vWQQQQQQQQQRQQqv....
....vVQQQeQQQQQQQQqv....
....vWQQQeeQeeQQRQqv....
....vWQQQeeeeeQQQQqv....
....vVQQQeeyeeQQQQqv....
....vWQQQQeeeQQQRQqv....
....vWQQeeeeeeeQQQqv....
....vVQeQQeeeeQeQQqv....
....vWQQQQeeeeQQQQqv....
....vWQQQQeeeeeQeQqv....
....vVQQQQeQQeQeeQqv....
....vWQRQeeQQeeQQQqv....
....vWQQQQQQQQQRQQqv....
....vVQQRQQQQQQQQQqv....
....vWqqqqqqqqqqqqqv....
...111111111111111111...
...123222222222222321...
...233333333333333332...
..23444444444444444432..
.1222222222222222222221.
..11111111111111111111..
"""

# a Faísca, o drone de sucata
FAISCA = """
..666677.......776666...
....666677787776666.....
..........565......z....
..........565.....zZz...
.......5556665555..z....
.....556777777776655....
....56778877777777665...
...5678877777777776665..
...5678777777777777665..
..567877ccccccccc77665..
..56777cCDDCCkkCCc7665..
..56777cDDCCCkkCCc7665..
..56777cCCCCCkkCCc7665..
..56677cCCCCCCCCCc6665..
..556677cccccccc766655..
..rnNNOOnnnnnnnnnnnnr...
..rnNNNnnnnnnnnnnnnnr...
..rnNnnn5nnnnnn5nnnnr...
...rnnnnnnnnnnnnnnnr....
....rrnnnnnnnnnnnrr.....
......rrrrrrrrrrr.......
........66...66.........
........CC...CC.........
........DD...DD.........
.........C....C.........
"""

OPCOES = {
    # nome: (arte, cor base do fundo, cor do brilho)
    'quimera': (QUIMERA, (30, 36, 40), (60, 140, 70)),
    'cuba': (CUBA, (28, 30, 38), (50, 120, 70)),
    'faisca': (FAISCA, (32, 30, 36), (60, 150, 190)),
}

GRADE = 54  # 108dp / 2dp por pixel


def desenhar(arte):
    linhas = arte.strip('\n').split('\n')
    w, h = max(len(l) for l in linhas), len(linhas)
    img = Image.new('RGBA', (w + 2, h + 2), (0, 0, 0, 0))
    for y, l in enumerate(linhas):
        for x, ch in enumerate(l):
            if ch in PALETA:
                img.putpixel((x + 1, y + 1), PALETA[ch] + (255,))
    base = img.copy()
    for y in range(h + 2):
        for x in range(w + 2):
            if base.getpixel((x, y))[3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < w + 2 and 0 <= ny < h + 2 and base.getpixel((nx, ny))[3] > 0:
                        img.putpixel((x, y), CONTORNO)
                        break
    return img


def frente(nome):
    arte = desenhar(OPCOES[nome][0])
    camada = Image.new('RGBA', (GRADE, GRADE), (0, 0, 0, 0))
    camada.paste(arte, ((GRADE - arte.width) // 2, (GRADE - arte.height) // 2 + 1), arte)
    return camada


def mistura(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def fundo(nome):
    base, brilho = OPCOES[nome][1], OPCOES[nome][2]
    img = Image.new('RGBA', (GRADE, GRADE), base + (255,))
    junta = mistura(base, (0, 0, 0), 0.35)
    claro = mistura(base, (255, 255, 255), 0.06)
    # parede de pedra discreta: tijolos de 12x6 com as juntas desencontradas
    for y in range(GRADE):
        linha = y // 6
        for x in range(GRADE):
            desloc = 6 if linha % 2 else 0
            if y % 6 == 5 or (x + desloc) % 12 == 11:
                img.putpixel((x, y), junta + (255,))
            elif y % 6 == 0 or (x + desloc) % 12 == 0:
                img.putpixel((x, y), claro + (255,))
    # brilho mutagênico em degraus atrás do desenho
    c = (GRADE - 1) / 2
    for y in range(GRADE):
        for x in range(GRADE):
            d = math.hypot(x - c, y - c)
            t = 0.0
            if d < 9: t = 0.42
            elif d < 13: t = 0.28
            elif d < 17: t = 0.15
            elif d < 21: t = 0.06
            if t:
                img.putpixel((x, y), mistura(img.getpixel((x, y))[:3], brilho, t) + (255,))
    return img


def monocromatico(nome):
    # silhueta com os detalhes escuros vazados, para o Android pintar com a cor do tema
    f = frente(nome)
    vazados = {CONTORNO[:3], PALETA['e'], PALETA['v'], PALETA['k'], PALETA['5']}
    img = Image.new('RGBA', (GRADE, GRADE), (0, 0, 0, 0))
    for y in range(GRADE):
        for x in range(GRADE):
            r, g, b, a = f.getpixel((x, y))
            if a and (r, g, b) not in vazados:
                img.putpixel((x, y), (255, 255, 255, 255))
    return img


def ampliar(img, fator):
    return img.resize((img.width * fator, img.height * fator), Image.NEAREST)


def mascara(tamanho, forma):
    m = Image.new('L', (tamanho, tamanho), 0)
    d = ImageDraw.Draw(m)
    if forma == 'circulo':
        d.ellipse((0, 0, tamanho - 1, tamanho - 1), fill=255)
    else:
        d.rounded_rectangle((0, 0, tamanho - 1, tamanho - 1), radius=tamanho // 5, fill=255)
    return m


def composto(nome, forma='squircle', fator=16):
    # a parte visível do ícone adaptativo: os 72dp centrais (36 pixels de arte)
    img = fundo(nome)
    img.alpha_composite(frente(nome))
    img = ampliar(img.crop((9, 9, 45, 45)), fator)
    saida = Image.new('RGBA', img.size, (0, 0, 0, 0))
    saida.paste(img, (0, 0), mascara(img.width, forma))
    return saida


def folha_de_opcoes(caminho):
    nomes = list(OPCOES)
    rotulos = {'quimera': 'A  Quimera', 'cuba': 'B  Cuba', 'faisca': 'C  Faísca'}
    col = 330
    folha = Image.new('RGBA', (col * len(nomes) + 20, 530), (16, 20, 28, 255))
    d = ImageDraw.Draw(folha)
    try:
        fonte = ImageFont.truetype('DejaVuSans-Bold.ttf', 22)
        fonte2 = ImageFont.truetype('DejaVuSans.ttf', 16)
    except OSError:
        fonte = fonte2 = ImageFont.load_default()
    for i, n in enumerate(nomes):
        x0 = 20 + i * col
        grande = composto(n, 'squircle', 8)
        folha.alpha_composite(grande, (x0, 20))
        # tamanhos reais aproximados de tela inicial, em círculo e em quadrado arredondado
        for j, (forma, tam) in enumerate((('circulo', 96), ('squircle', 96), ('circulo', 48))):
            p = composto(n, forma, 16).resize((tam, tam), Image.LANCZOS)
            folha.alpha_composite(p, (x0 + j * 104, 330 + (96 - tam)))
        mono = ampliar(monocromatico(n).crop((9, 9, 45, 45)), 2)
        tinta = Image.new('RGBA', mono.size, (190, 220, 200, 255))
        disco = Image.new('RGBA', mono.size, (40, 52, 46, 255))
        disco.paste(tinta, (0, 0), mono)
        circ = Image.new('RGBA', mono.size, (0, 0, 0, 0))
        circ.paste(disco, (0, 0), mascara(mono.width, 'circulo'))
        folha.alpha_composite(circ, (x0 + 208, 446))
        d.text((x0, 452), rotulos[n], fill=(240, 240, 240, 255), font=fonte)
        d.text((x0, 484), 'Pixel Qudgeon', fill=(180, 190, 200, 255), font=fonte2)
    folha.save(caminho)


DENSIDADES = {'mdpi': 1, 'hdpi': 1.5, 'xhdpi': 2, 'xxhdpi': 3, 'xxxhdpi': 4}


def gravar(nome):
    raiz = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
    res = [os.path.join(raiz, 'android', 'src', t, 'res') for t in ('main', 'debug')]
    camadas = {'foreground': frente(nome), 'background': fundo(nome), 'monochrome': monocromatico(nome)}
    for pasta in res:
        for dens, esc in DENSIDADES.items():
            fator = int(esc * 2)  # pixels de tela por pixel de arte (2dp cada)
            for sufixo, img in camadas.items():
                ampliar(img, fator).save(os.path.join(pasta, 'mipmap-' + dens, 'ic_launcher_' + sufixo + '.png'))
        # ícone antigo (Android 7 e anteriores): 48dp com cantos arredondados
        for dens, esc in dict(DENSIDADES, ldpi=0.75).items():
            tam = int(48 * esc)
            composto(nome, 'squircle', 16).resize((tam, tam), Image.LANCZOS).save(
                os.path.join(pasta, 'mipmap-' + dens, 'ic_launcher.png'))


if __name__ == '__main__':
    if len(sys.argv) > 2 and sys.argv[1] == 'opcoes':
        folha_de_opcoes(sys.argv[2])
    else:
        gravar(sys.argv[1] if len(sys.argv) > 1 else ESCOLHIDO)
