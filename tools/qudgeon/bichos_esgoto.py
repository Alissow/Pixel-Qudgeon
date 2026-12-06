#!/usr/bin/env python3
# Pixel Qudgeon: bichos do esgoto redesenhados no estilo chapado (direção "Pedra e Micélio", puxando para o lado Qud).
# Desenhos feitos à mão em quadros ASCII (ver pixel.py), com contorno automático. Cada folha mantém o tamanho de
# quadro e a ordem de quadros da classe Sprite correspondente do Shattered, então nenhum código muda.
# Uso: python3 tools/qudgeon/bichos_esgoto.py [--saida DIR]
import argparse
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pixel import *  # noqa: E402,F401,F403

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
SPRITES = os.path.join(RAIZ, 'core', 'src', 'main', 'assets', 'sprites')


def _rato():
    # Rato do Fosso: baixo e corcunda, com cogumelos magenta brotando das costas e olho ciano.
    # rat.png: quadros 16x15, 16 por linha; linha 0 rato, 1 albino, 2 fétido.
    # Quadros: 0-1 parado, 2-5 ataque, 6-10 corrida, 11-14 morte.
    W,H=16,15
    CORPO = arte(r'''
    ................
    .....M..........
    ....MMm.M.......
    .....s.MMm......
    ....LLLLsL......
    ...LLFFFFFL.PP..
    ..LFFFFFFFFfPpP.
    .LFFFfFFFFFfLLL.
    PFFFFFfFFFfFFEFP
    PfFFFFFFFFfFFFp.
    .ffFFFFFFFffWf..
    ..fffffffff.....
    ''', W, H)
    PERNAS = arte(r'''
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ..p..p..p..p....
    .pp.pp..pp.pp...
    ''', W, H)
    PAL = {'K':'#0c0a0e','F':'#8e7c8a','f':'#4a3c50','L':'#cdbdc6','P':'#e08a96','p':'#9a4a60','E':'#5fe0ff',
           'M':'#ff78f0','m':'#b032c8','s':'#e8dcd0','W':'#ffffff'}
    BOCA = arte(r'''
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    .............EFP
    .............Kp.
    ............fWW.
    ............ff..
    ''', W, H)
    PERNAS_C = [arte(t, W, H) for t in (r'''
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .p..p...p..p....
    pp..pp.pp..pp...
    ''', r'''
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    ..p.p....pp.....
    .pp.pp...ppp....
    ''', r'''
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    ...pp....pp.....
    ...ppp...ppp....
    ''', r'''
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    ..p..p..p...p...
    .pp..pp.pp..pp..
    ''', r'''
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .p...pp..p.p....
    pp...ppp.pp.pp..
    ''')]
    def q(corpo, pernas, dx=0, dy=0):
        g = sobrepor(mover(corpo, dx, dy), pernas, dx, 0)
        return contornar(mover(g, 0, 1))
    def morto(g):
        return trocar(g, {'E':'K'})
    quadros = []
    quadros.append(q(CORPO, PERNAS))                  # 0 parado
    quadros.append(q(mover(CORPO,0,1), PERNAS))       # 1 respira
    quadros.append(q(CORPO, PERNAS_C[2], -1, 1))      # 2 prepara
    quadros.append(q(sobrepor(CORPO,BOCA), PERNAS_C[0], 1, 0))  # 3 bote
    quadros.append(q(CORPO, PERNAS_C[0], 1, 0))       # 4 morde
    quadros.append(q(CORPO, PERNAS))                  # 5 volta
    for k, dy in enumerate((0, -1, 0, 0, -1)):        # 6-10 corrida
        quadros.append(q(CORPO, PERNAS_C[k], 0, dy))
    m = morto(sobrepor(CORPO, PERNAS))
    quadros.append(contornar(mover(m, 0, 2)))                          # 11
    virado = mover([l for l in reversed(m)], 0, 0)
    ocup=[y for y in range(H) if any(ch!='.' for ch in virado[y])]
    virado = mover(virado, 0, (H-2)-ocup[-1])
    quadros.append(contornar(virado))                                  # 12 de barriga para cima
    quadros.append(contornar(achatar(virado, 0.6)))                    # 13
    quadros.append(contornar(trocar(achatar(virado, 0.4), {'M':'m','L':'F','P':'p'})))  # 14
    PALS = {
     'rato': PAL,
     'albino': dict(PAL, F='#e8e0e4', f='#a898a8', L='#ffffff', P='#ff9aaa', p='#c05a70', E='#ff3a5a', M='#d8b0ff', m='#9a6ad0'),
     'fetido': dict(PAL, F='#6e7a3a', f='#3e4822', L='#a0ac52', P='#c8a060', p='#7a5a30', E='#f0ff4a', M='#c8f040', m='#7a9a1a', s='#d8d0a0'),
    }

    return W, H, quadros, PALS


def _gnoll():
    # Hienídeo: catador com cara de hiena, ombreira de sucata e lança. Exilado cinza, trapaceiro laranja.
    # gnoll.png: quadros 12x15, 21 por linha; linha 0 gnoll, 1 exilado (21+), 2 trapaceiro (42+).
    # Quadros: 0-1 parado, 2-3 ataque, 4-7 corrida, 8-10 morte.
    W,H=12,15
    CORPO = arte(r'''
    ..J.J.......
    ..JjJ.......
    .JFFFF......
    .JFEFFFF....
    .JFFFddN....
    ..FFFdd.....
    ..JFFF......
    .MMFfFF.....
    .MmmFFFhh...
    .MmFfFF.....
    ..FFFF......
    ..PPPP......
    ''', W, H)
    PERNAS = [arte(t, W, H) for t in (r'''
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    ..d..d......
    ..d..d......
    .dd.dd......
    ''', r'''
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    ..d..d......
    .d...d......
    dd...dd.....
    ''', r'''
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    ...dd.......
    ...dd.......
    ..ddd.......
    ''', r'''
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    ..d..d......
    ..d...d.....
    .dd...dd....
    ''')]
    LANCA_V = [(9, y) for y in range(1, 15)]
    def lanca(g, pts, ponta):
        g = copia(g)
        for (x, y) in pts:
            if 0 <= x < W and 0 <= y < H: g[y][x] = 'W'
        x, y = ponta
        if 0 <= x < W and 0 <= y < H: g[y][x] = 'T'
        return g
    def q(corpo, pernas, dx=0, dy=0, spear='v'):
        g = sobrepor(mover(corpo, dx, dy), pernas, dx, 0)
        if spear == 'v':
            g = lanca(g, [(9 + dx, y + dy) for y in range(1, 15)], (9 + dx, 0 + dy))
        elif spear == 'atras':
            g = lanca(g, [(8 + dx, y) for y in range(2, 15)], (8 + dx, 1))
        elif spear == 'golpe':
            pts = [(4 + k, 11 - k) for k in range(7)]
            g = lanca(g, pts, (11, 4))
        g = trocar(g, {})
        return contornar(g)
    quadros = []
    quadros.append(q(CORPO, PERNAS[0]))
    quadros.append(q(mover(CORPO, 0, 1), PERNAS[0]))
    quadros.append(q(CORPO, PERNAS[0], -1, 0, 'atras'))
    quadros.append(q(CORPO, PERNAS[2], 1, 0, 'golpe'))
    for k, dy in enumerate((0, -1, 0, -1)):
        quadros.append(q(CORPO, PERNAS[k], 0, dy))
    # morte: cambaleia, ajoelha, cai
    m = trocar(sobrepor(CORPO, PERNAS[0]), {'E': 'K'})
    quadros.append(contornar(mover(m, -1, 1)))
    quadros.append(contornar(achatar(mover(m, -1, 0), 0.7)))
    deitado = vazia(W, H)
    # rotaciona 90 graus (cabeça para a direita, deitado no chão)
    for y in range(H):
        for x in range(W):
            ch = m[y][x]
            if ch != '.':
                nx, ny = (H - 1 - y) - 3, x + 3
                if 0 <= nx < W and 0 <= ny < H: deitado[ny][nx] = ch
    ocup=[y for y in range(H) if any(ch!='.' for ch in deitado[y])]
    deitado = mover(deitado, 0, (H-1)-ocup[-1]-1)
    quadros.append(contornar(deitado))
    PAL = {'K':'#0d0a08','F':'#c8a060','f':'#8a6a38','d':'#5e4426','J':'#3a2a1a','j':'#6a4a2a','E':'#5fe0ff','N':'#1a1210',
           'M':'#7a8a90','m':'#4a565c','h':'#c8a060','P':'#6a4ab0','p':'#3e2a70','W':'#9a7040','T':'#e8f4f4'}
    PALS = {
     'gnoll': PAL,
     'exilado': dict(PAL, F='#a8a8b0', f='#6e6e78', d='#46464e', J='#2a2a30', j='#5a5a64', h='#a8a8b0', E='#ffd040', P='#3a7a5a', p='#1f4a36', M='#c8b070', m='#7a6a3a'),
     'trapaceiro': dict(PAL, F='#e88a3a', f='#a85a1e', d='#6a3412', J='#3a1a0a', j='#7a3a14', h='#e88a3a', E='#c8ff4a', P='#d03a5a', p='#7a1a34', M='#c03a5a', m='#7a1a34', W='#5a4a3a', T='#c8ff4a'),
    }

    return W, H, quadros, PALS


def _caranguejos():
    # Caranguejo com cogumelos no casco; o ermitão mora num crânio; o grande é azul com olhos amarelos.
    # crab.png: quadros 16x16, 16 por linha; linha 0 caranguejo, 1 ermitão (16+), 2 grande (32+).
    # Quadros: 0-2 parado, 3-6 corrida, 7-9 ataque, 10-13 morte.
    W,H=16,16
    CASCO = arte(r'''
    ................
    ................
    ................
    ................
    ................
    ......e..e......
    ......E..E......
    .....SMMSMS.....
    ....SSSmSSSS....
    ...SSsSSSSsSS...
    ...SSSSSSSSSS...
    ....uuuuuuuu....
    ''', W, H)
    CRANIO = arte(r'''
    ................
    ................
    ................
    ................
    ................
    ......e..e......
    .....BBBBBB.....
    ....BBBBBBBB....
    ...BBkkBBkkBB...
    ...BBkkBBkkBB...
    ...BBBBkkBBBB...
    ....BbBbBbBb....
    ''', W, H)
    PINCA_E = arte(r'''
    .CC.
    CcC.
    CCC.
    .C..
    .CC.
    ''', 4, 5)
    PINCA_D = espelhar(PINCA_E)
    PINCA_E_ABERTA = arte(r'''
    C.C.
    C.C.
    CCC.
    .C..
    .CC.
    ''', 4, 5)
    PINCA_D_ABERTA = espelhar(PINCA_E_ABERTA)
    PERNAS = [arte(t, W, H) for t in (r'''
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    ..L..........L..
    .L.L........L.L.
    L..L........L..L
    ''', r'''
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    ...L........L...
    ..L.L......L.L..
    .L..L......L..L.
    ''', r'''
    .
    .
    .
    .
    .
    .
    .
    .
    .
    .
    ..L..........L..
    ..LL........LL..
    .L..L......L..L.
    ''')]
    def q(casco, pernas, pe=(1,3), pd=(11,3), ab=False, dy=0):
        g = sobrepor(vazia(W, H), pernas)
        g = sobrepor(g, mover(casco, 0, dy))
        e = PINCA_E_ABERTA if ab else PINCA_E
        d = PINCA_D_ABERTA if ab else PINCA_D
        g = sobrepor(g, e, pe[0], pe[1] + dy)
        g = sobrepor(g, d, pd[0], pd[1] + dy)
        # braços ligando a pinça ao casco
        for (x, y) in ((pe[0] + 2, pe[1] + 5 + dy), (pd[0] + 1, pd[1] + 5 + dy)):
            if 0 <= y < H: g[y][x] = 'C'
        return contornar(mover(g, 0, 2))
    def quadros_de(casco):
        qs = []
        qs.append(q(casco, PERNAS[0]))                         # 0
        qs.append(q(casco, PERNAS[0], (1, 2), (11, 2)))         # 1 pinças sobem
        qs.append(q(casco, PERNAS[0], dy=1))                    # 2 abaixa
        for k in range(4):                                      # 3-6 anda de lado
            qs.append(q(casco, PERNAS[(1, 2, 1, 0)[k]], dy=(0, -1, 0, -1)[k]))
        qs.append(q(casco, PERNAS[0], (1, 0), (11, 0), ab=True))  # 7 ergue abertas
        qs.append(q(casco, PERNAS[0], (2, 4), (10, 4), ab=False)) # 8 fecha na frente
        qs.append(q(casco, PERNAS[0], (1, 3), (11, 3), ab=True))  # 9
        m = trocar(sobrepor(q(casco, PERNAS[0]), vazia(W, H)), {'E': 'K', 'e': 'K'})
        qs.append(m)                                            # 10
        qs.append(contornar(achatar(trocar(q(casco, PERNAS[2], (0, 5), (12, 5)), {'E':'K','e':'K','K':'.'}), 0.8)))
        qs.append(contornar(achatar(trocar(q(casco, PERNAS[2], (0, 6), (12, 6)), {'E':'K','e':'K','K':'.'}), 0.55)))
        qs.append(contornar(achatar(trocar(q(casco, PERNAS[2], (0, 7), (12, 7)), {'E':'K','e':'K','K':'.'}), 0.35)))
        return qs
    PAL = {'K':'#0c0808','S':'#d0603a','s':'#8a3420','u':'#f0d0a0','C':'#e8823e','c':'#ffd070','L':'#a84a2a',
           'E':'#5fe0ff','e':'#e8823e','M':'#ff78f0','m':'#b032c8','B':'#e8e0cc','b':'#a8a090','k':'#1a1010'}
    LINHAS = [
      ('caranguejo', CASCO, PAL),
      ('ermitao', CRANIO, dict(PAL, C='#3aa8a0', c='#a0fff0', L='#1f6a64', e='#3aa8a0', E='#ff5a3a', u='#3aa8a0')),
      ('grande', CASCO, dict(PAL, S='#3a4ad0', s='#1f2680', u='#a8c0ff', C='#5a6ae8', c='#c8d8ff', L='#2a3490', e='#5a6ae8', E='#ffd040', M='#ffd040', m='#c08a10')),
    ]

    return W, H, LINHAS, quadros_de


def _gosmas():
    # Gosma: gelatina ciano com um olho boiando dentro; a cáustica é amarelo-ácida.
    # slime.png: quadros 14x12, 9 por linha; linha 0 gosma, 1 cáustica (9+). Quadros 0-7.
    W,H=14,12
    BASE = arte(r'''
    ..............
    .....GGGG.....
    ...GghGGGGG...
    ..GhgGGGGGGG..
    ..GgGGWWWGGG..
    .GGGGWWikGGGG.
    .GGGGWWiiGGGG.
    .GGGGGWWGGGGG.
    .GGGGGGGGGGGd.
    .dGGGGGGGGGdd.
    ..dddddddddd..
    ''', W, H)
    def q(g):
        return contornar(g)
    def chao(g):
        ocup=[y for y in range(H) if any(ch!='.' for ch in g[y])]
        return mover(g, 0, (H-2)-ocup[-1])
    qs = []
    qs.append(q(chao(BASE)))                                   # 0
    qs.append(q(chao(achatar(esticar_x(BASE, 1.08), 0.85))))   # 1
    qs.append(q(chao(esticar_x(achatar(BASE, 1.0), 0.85))))    # 2 estica
    alto = vazia(W, H)
    b2 = esticar_x(BASE, 0.8)
    qs.append(q(mover(chao(b2), 0, -1)))                       # 3 pulo
    qs.append(q(mover(chao(esticar_x(achatar(BASE, 0.8), 1.15)), 1, 0)))  # 4 bote
    qs.append(q(chao(achatar(esticar_x(BASE, 1.2), 0.6))))     # 5 achata
    sp = chao(achatar(esticar_x(trocar(BASE, {'W':'G','i':'G','k':'G'}), 1.3), 0.4))
    for (x, y) in ((1, 5), (12, 4), (3, 3), (10, 6)):
        sp[y][x] = 'g'
    qs.append(q(sp))                                           # 6 respingo
    qs.append(q(chao(achatar(esticar_x(trocar(BASE, {'W':'d','i':'d','k':'d','h':'G'}), 1.3), 0.25))))  # 7 poça
    PAL = {'K':'#06100f','G':'#2ab8b0','g':'#7af0e0','h':'#e0fffa','d':'#167068','W':'#f0ece4','i':'#ff5a8a','k':'#120808'}
    PALS = {'gosma': PAL,
            'caustica': dict(PAL, G='#a8c82a', g='#e0f86a', h='#fbffd0', d='#5a7012', W='#e8e0cc', i='#3a2a10', k='#3a2a10')}

    return W, H, qs, PALS


def _outros():
    # Enxame de moscas-de-esporo (swarm.png, 16x16, 15 quadros) e cobra de muitos olhos (snake.png, 12x11, 14 quadros).
    # ---------------- enxame de moscas-de-esporo (16x16)
    WE,HE=16,16
    def enxame(fase, modo='voa'):
        g = vazia(WE, HE)
        n = 7
        for k in range(n):
            a = fase * 1.05 + k * 2 * math.pi / n
            rx, ry = 4.5 + (k % 3), 3 + (k % 2) * 1.5
            cx, cy = 8, 8
            if modo == 'ataque':
                rx *= 0.6; ry *= 0.6; cx = 8 + fase
            if modo == 'morte':
                cy = 8 + fase * 1.6 + (k % 3)
                rx *= max(0.2, 1 - fase * 0.2)
            x = int(round(cx + math.cos(a) * rx))
            y = int(round(cy + math.sin(a * 1.3 + k) * ry))
            if modo == 'morte' and fase >= 3 and k % 2 == 0:
                continue
            if 0 <= x < WE and 0 <= y < HE:
                g[y][x] = 'B' if k % 3 else 'C'
                asa = y - 1 if (fase + k) % 2 == 0 else y
                if modo != 'morte' or fase < 2:
                    for xx in (x - 1, x + 1):
                        if 0 <= xx < WE and 0 <= asa < HE and g[asa][xx] == '.':
                            g[asa][xx] = 'w'
        return contornar(g)
    ENX = [enxame(f) for f in range(6)] + [enxame(f, 'ataque') for f in range(4)] + [enxame(f, 'morte') for f in range(5)]
    PAL_ENX = {'K':'#0a060c','B':'#ff78f0','C':'#5fe0ff','w':'#e8e0f0'}

    # ---------------- cobra de muitos olhos (12x11)
    WC,HC=12,11
    COBRA = arte(r'''
    ............
    ........SS..
    .......SESS.
    .......SSSS.
    ........Sb..
    ........Sb..
    ...SSSSSSb..
    ..SbEbSbEbS.
    .SSSSSSSSSS.
    ..ssssssss..
    ''', WC, HC)
    LINGUA = arte(r'''
    ............
    ............
    ............
    ...........t
    ''', WC, HC)
    def cq(g, dy=0, dx=0):
        return contornar(mover(g, dx, dy))
    def ondula(g, fase):
        out = vazia(WC, HC)
        for y in range(HC):
            for x in range(WC):
                if g[y][x] != '.':
                    d = 0
                    if y >= 6 and x < 8:
                        d = int(round(math.sin(x * 1.1 + fase * 1.6) * 0.7))
                    ny = y + d
                    if 0 <= ny < HC: out[ny][x] = g[y][x]
        return out
    CQ = []
    CQ.append(cq(COBRA))                                  # 0
    CQ.append(cq(COBRA, -1))                              # 1
    CQ.append(cq(sobrepor(COBRA, LINGUA), -1))            # 2
    CQ.append(cq(sobrepor(COBRA, LINGUA)))                # 3
    for f in range(4):                                    # 4-7
        CQ.append(cq(ondula(COBRA, f)))
    bote = copia(COBRA)
    CQ.append(cq(COBRA, 1, -1))                           # 8 recua
    CQ.append(cq(sobrepor(mover(COBRA, 1, 1), LINGUA, 1, 1)))  # 9 bote
    CQ.append(cq(COBRA, 0, 1))                            # 10
    morta = trocar(COBRA, {'E': 'K'})
    CQ.append(cq(morta, 1))                               # 11
    CQ.append(contornar(achatar(trocar(mover(morta, 0, 1), {}), 0.6)))  # 12
    CQ.append(contornar(achatar(trocar(mover(morta, 0, 1), {'E':'b'}), 0.35)))  # 13
    PAL_COBRA = {'K':'#0a0806','S':'#3a9a3a','b':'#1f5a26','s':'#d8d070','E':'#ffd040','t':'#ff4a6a'}

    return (WE, HE, ENX, PAL_ENX), (WC, HC, CQ, PAL_COBRA)


def gerar(saida):
    os.makedirs(saida, exist_ok=True)
    W, H, quadros, PALS = _rato()
    folha([[imagem(g, PALS[n]) for g in quadros] for n in ('rato', 'albino', 'fetido')], W, H, 16, 256, 64).save(
        os.path.join(saida, 'rat.png'))
    W, H, quadros, PALS = _gnoll()
    folha([[imagem(g, PALS[n]) for g in quadros] for n in ('gnoll', 'exilado', 'trapaceiro')], W, H, 21, 256, 64).save(
        os.path.join(saida, 'gnoll.png'))
    W, H, LINHAS, quadros_de = _caranguejos()
    folha([[imagem(g, p) for g in quadros_de(c)] for (_, c, p) in LINHAS], W, H, 16, 256, 64).save(
        os.path.join(saida, 'crab.png'))
    W, H, qs, PALS = _gosmas()
    linhas = [[imagem(g, PALS[n]) for g in qs] + [imagem(vazia(W, H), PALS[n])] for n in ('gosma', 'caustica')]
    folha(linhas, W, H, 9, 128, 32).save(os.path.join(saida, 'slime.png'))
    (WE, HE, ENX, PE), (WC, HC, CQ, PC) = _outros()
    folha([[imagem(g, PE) for g in ENX]], WE, HE, 16, 256, 16).save(os.path.join(saida, 'swarm.png'))
    folha([[imagem(g, PC) for g in CQ]], WC, HC, 21, 256, 16).save(os.path.join(saida, 'snake.png'))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--saida', default=SPRITES)
    a = ap.parse_args()
    gerar(a.saida)
    print('gravado em', a.saida)


if __name__ == '__main__':
    main()
