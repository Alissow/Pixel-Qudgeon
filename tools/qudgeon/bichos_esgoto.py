#!/usr/bin/env python3
# Pixel Qudgeon: bichos do esgoto redesenhados (mesma grade de quadros dos sprites do Shattered, arte nova).
# Uso: python3 tools/qudgeon/bichos_esgoto.py [--saida DIR]
from PIL import Image
import argparse
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from forma import Elipse, Linha, Ponto, desenhar, folha, rampa, hexa  # noqa: E402

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
SPRITES = os.path.join(RAIZ, 'core', 'src', 'main', 'assets', 'sprites')

# ---------------------------------------------------------------- rato do Fosso
# Rato baixo e comprido, corcunda, com um caroço de seiva brilhando nas costas (bebeu a seiva por gerações).
# Folha rat.png: quadros 16x15, 16 por linha. Linha 0 rato, 1 albino, 2 rato fétido.
# Quadros: 0-1 parado, 2-5 ataque, 6-10 corrida, 11-14 morte.

RATOS = {
    'rato': dict(pelo=rampa('#2a2024', '#43343a', '#5e4b4e', '#7b6563', '#998177'),
                 pele=rampa('#5a2f36', '#8a4a50', '#b8706e', '#dd9a8e'),
                 seiva=rampa('#1c5a30', '#2f8f44', '#5fcf58', '#b9f58a', '#eaffcf'),
                 olho=rampa('#ff5a3a', '#ff5a3a'),
                 barriga=rampa('#4a3a3c', '#6a5552', '#8a7468', '#a48b7a'),
                 pele_escura=rampa('#3a1e24', '#6a3a40', '#8a5050'), boca=rampa('#1a0c0e', '#3a1a1c')),
    'albino': dict(pelo=rampa('#6d6470', '#9a929a', '#c4bec2', '#e2dedd', '#fbf8f2'),
                   pele=rampa('#8a4a58', '#c06a78', '#e494a0', '#ffc4c8'),
                   seiva=rampa('#7a2232', '#b8344a', '#ec5a6a', '#ff9aa0', '#ffe0e0'),
                   olho=rampa('#ff2a3a', '#ff2a3a'),
                   barriga=rampa('#a69ea4', '#c8c2c4', '#e2dedd', '#f6f2ee'),
                   pele_escura=rampa('#6a3442', '#9a5462', '#b86a78'), boca=rampa('#3a1018', '#5a2028')),
    'fetido': dict(pelo=rampa('#1e2418', '#323b26', '#4a5532', '#65713f', '#83904e'),
                   pele=rampa('#4a3a24', '#6e5a34', '#968048', '#bca866'),
                   seiva=rampa('#4a5a14', '#76881e', '#a8bf2e', '#d6ee6a', '#f4ffb8'),
                   olho=rampa('#e8f04a', '#e8f04a'),
                   barriga=rampa('#3a4026', '#545c36', '#6e7846', '#8a9458'),
                   pele_escura=rampa('#2e2414', '#4a3a22', '#6a5634'), boca=rampa('#141008', '#2a2010')),
}


def rato(p, cx=7.5, cy=10.0, bob=0.0, cabeca=(0.0, 0.0), boca=0.0, pernas=(0, 0, 0, 0), rabo=0.0, brilho=0.0,
         deitado=False, olho_x=False, achatar=0.0):
    partes = []
    cy += bob
    if deitado:
        # de lado no chão, patas para cima
        partes.append(Elipse(cx - 1.0, 12.0 + achatar * 0.5, 4.6, 2.3 - achatar, 'pelo', 1))
        partes.append(Elipse(cx + 4.2, 12.2 + achatar * 0.3, 2.3, 1.8 - achatar * 0.4, 'pelo', 2))
        partes.append(Elipse(cx + 6.4, 12.6, 1.2, 0.9, 'pelo', 2))
        partes.append(Elipse(cx - 0.5, 13.0, 3.6, 0.9, 'barriga', 3, luz=0.1))
        for k, dx in enumerate((-3, -1.5, 1.5, 3)):
            partes.append(Linha([(cx + dx, 10.8 + achatar), (cx + dx + 0.6, 9.4 + achatar + (k % 2) * 0.6)], 'pele', 0))
        partes.append(Linha([(cx - 5.2, 12.8), (cx - 6.8, 13.6), (cx - 7.6, 12.6)], 'pele', 0))
        if brilho > -0.4:
            partes.append(Elipse(cx - 1.5, 9.8 + achatar, 1.3, 1.0, '!seiva', 4, luz=brilho))
        partes.append(Ponto(cx + 4.8, 11 + achatar * 0.5, '!olho', 10, 0.1))
        return partes
    # rabo comprido, balança
    t = [(cx - 3.6, cy + 2.0)]
    for k in range(1, 5):
        t.append((cx - 3.6 - k * 1.2, cy + 2.4 + math.sin(k * 1.1 + rabo) * 0.9 + k * 0.3))
    partes.append(Linha(t, 'pele', 0, larg=0.9))
    # patas finas: traseira longe, traseira perto, dianteira longe, dianteira perto
    pt = [(cx - 2.6, 0), (cx - 1.4, 3), (cx + 3.0, 0), (cx + 4.0, 3)]
    for k, ((px, z), d) in enumerate(zip(pt, pernas)):
        partes.append(Linha([(px, cy + 2.0), (px + d * 0.9, 14.3)], 'pele' if z else 'pele_escura', z, larg=0.9))
    # corpo: anca alta atrás, tronco
    partes.append(Elipse(cx - 1.6, cy - 0.2, 3.3, 3.1, 'pelo', 1))
    partes.append(Elipse(cx + 1.6, cy + 0.6, 3.2, 2.4, 'pelo', 1))
    partes.append(Elipse(cx + 0.8, cy + 2.2, 3.0, 0.9, 'barriga', 2, luz=0.15))
    # cabeça, focinho fino e nariz
    hx, hy = cx + 5.0 + cabeca[0], cy - 0.1 + cabeca[1]
    partes.append(Elipse(hx, hy, 2.0, 1.8, 'pelo', 4, luz=0.08))
    if boca > 0:
        partes.append(Elipse(hx + 1.9, hy - 0.5, 1.4, 0.7, 'pelo', 5, luz=0.1))
        partes.append(Elipse(hx + 1.6, hy + 0.9, 1.1, 0.5, 'pele', 5))
        partes.append(Ponto(hx + 1.4, hy + 0.2, 'boca', 6, 0.2))
        partes.append(Ponto(hx + 2.2, hy + 0.2, 'boca', 6, 0.2))
        partes.append(Ponto(hx + 2.9, hy - 0.6, 'pele', 7, 0.9))
    else:
        partes.append(Elipse(hx + 1.8, hy + 0.3, 1.4, 1.0, 'pelo', 5, luz=0.1))
        partes.append(Ponto(hx + 3.1, hy + 0.1, 'pele', 7, 0.9))
    # orelha
    partes.append(Elipse(hx - 1.0, hy - 1.9, 1.2, 1.2, 'pele', 3, luz=0.15))
    # olho
    partes.append(Ponto(hx + 0.5, hy - 0.6, '!olho', 10, 0.1 if olho_x else 0.9))
    # caroço de seiva nas costas
    partes.append(Elipse(cx - 1.8, cy - 3.0, 1.5, 1.3, '!seiva', 6, luz=0.1 + brilho))
    return partes


def quadros_rato(nome):
    p = RATOS[nome]
    q = []
    W, H = 16, 15

    def d(partes, **kw):
        return desenhar(W, H, partes, p, **kw)

    # parado (respira; o caroço pulsa)
    q.append(d(rato(p)))
    q.append(d(rato(p, bob=0.3, brilho=0.25, rabo=0.6)))
    # ataque: recua, avança de boca aberta, morde, volta
    q.append(d(rato(p, cx=7.0, cabeca=(-0.4, 0.3), pernas=(0.6, 0.6, -0.4, -0.4))))
    q.append(d(rato(p, cx=8.8, cabeca=(0.8, 0.2), boca=1.0, pernas=(-0.8, -0.6, 0.8, 1.0))))
    q.append(d(rato(p, cx=9.2, cabeca=(1.0, 0.4), boca=0.0, pernas=(-1.0, -0.8, 1.0, 1.0), brilho=0.3)))
    q.append(d(rato(p, cx=8.4, cabeca=(0.3, 0.0), pernas=(-0.3, -0.3, 0.3, 0.3))))
    # corrida em galope
    ciclo = [(0.0, (1, 1, -1, -1)), (-0.5, (0.4, 0.6, 0.4, 0.2)), (-0.8, (-1, -0.8, 1, 1)),
             (-0.4, (-0.4, -0.2, 0.2, 0.4)), (0.0, (0.6, 0.8, -0.6, -0.8))]
    for k, (bob, pern) in enumerate(ciclo):
        q.append(d(rato(p, bob=bob, pernas=pern, rabo=k * 1.2, cabeca=(0.2, -bob * 0.3))))
    # morte
    q.append(d(rato(p, cx=7.4, cabeca=(-0.6, -0.8), olho_x=True, pernas=(0.5, 0.5, 0.5, 0.5), brilho=0.3)))
    q.append(d(rato(p, deitado=True, olho_x=True, brilho=0.1)))
    q.append(d(rato(p, deitado=True, olho_x=True, achatar=0.3, brilho=-0.2)))
    q.append(d(rato(p, deitado=True, olho_x=True, achatar=0.5, brilho=-0.45), escurecer=0.15))
    q.append(None)
    return q


def folha_ratos():
    qs = []
    for n in ('rato', 'albino', 'fetido'):
        qs += quadros_rato(n)
    img = folha(qs, 16, 15, 16, 3)
    out = Image.new("RGBA", (256, 64), (0, 0, 0, 0))
    out.paste(img, (0, 0))
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--saida', default=SPRITES)
    a = ap.parse_args()
    os.makedirs(a.saida, exist_ok=True)
    folha_ratos().save(os.path.join(a.saida, 'rat.png'))
    print('gravado rat.png')


if __name__ == '__main__':
    main()
