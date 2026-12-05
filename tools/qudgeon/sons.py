#!/usr/bin/env python3
# Pixel Qudgeon: sintetiza os sons próprios do jogo (sounds/qudgeon_*.mp3), sem nenhuma amostra
# de fora: tudo sai de osciladores, ruído, filtros e envelopes definidos abaixo.
# Precisa de numpy e do ffmpeg (para gravar em mp3).
# Uso: python3 tools/qudgeon/sons.py [pasta_para_wav]  (a partir da raiz do repositório)
import numpy as np
import os, subprocess, sys, tempfile, wave

SR = 44100
RND = np.random.default_rng(1729)


# ---------------------------------------------------------------- blocos básicos

def tempo(dur):
    return np.arange(int(SR * dur)) / SR


def vazio(dur):
    return np.zeros(int(SR * dur))


def fase(freq, n=None):
    f = np.full(n, float(freq)) if np.isscalar(freq) else np.asarray(freq, dtype=float)
    return 2 * np.pi * np.cumsum(f) / SR


def seno(freq, dur):
    return np.sin(fase(freq, int(SR * dur)))


def quadrada(freq, dur, suave=0.15):
    # quadrada arredondada: menos chiado que a quadrada pura
    return np.tanh(np.sin(fase(freq, int(SR * dur))) / suave)


def serra(freq, dur):
    p = fase(freq, int(SR * dur)) / (2 * np.pi)
    return 2 * (p - np.floor(p + 0.5))


def ruido(dur):
    return RND.uniform(-1, 1, int(SR * dur))


def varre(f0, f1, dur, curva='exp'):
    t = np.linspace(0, 1, int(SR * dur))
    if curva == 'exp':
        return f0 * (f1 / f0) ** t
    return f0 + (f1 - f0) * t


def env(dur, ataque=0.005, queda=0.2, forma=1.0):
    t = tempo(dur)
    a = np.clip(t / max(ataque, 1e-4), 0, 1)
    d = np.exp(-np.maximum(t - ataque, 0) / max(queda, 1e-4)) ** forma
    return a * d


def env_linear(dur, pontos):
    # pontos = [(t, nível), ...] em segundos
    t = tempo(dur)
    xs = [p[0] for p in pontos]
    ys = [p[1] for p in pontos]
    return np.interp(t, xs, ys)


def biquad(x, tipo, freq, q=0.707):
    # filtro RBJ; freq pode variar no tempo (array do tamanho de x)
    x = np.asarray(x, dtype=float)
    n = len(x)
    fr = np.clip(np.full(n, float(freq)) if np.isscalar(freq) else np.asarray(freq, dtype=float), 20, SR * 0.45)
    w = 2 * np.pi * fr / SR
    cw, sw = np.cos(w), np.sin(w)
    al = sw / (2 * q)
    if tipo == 'pb':
        b0, b1, b2 = (1 - cw) / 2, 1 - cw, (1 - cw) / 2
    elif tipo == 'pa':
        b0, b1, b2 = (1 + cw) / 2, -(1 + cw), (1 + cw) / 2
    else:  # passa-faixa, ganho 1 no pico
        b0, b1, b2 = al, np.zeros(n), -al
    a0, a1, a2 = 1 + al, -2 * cw, 1 - al
    c = [list(v / a0) for v in (b0, b1, b2, a1, a2)]
    y = [0.0] * n
    xs = x.tolist()
    x1 = x2 = y1 = y2 = 0.0
    B0, B1, B2, A1, A2 = c
    for i in range(n):
        v = B0[i] * xs[i] + B1[i] * x1 + B2[i] * x2 - A1[i] * y1 - A2[i] * y2
        x2, x1, y2, y1 = x1, xs[i], y1, v
        y[i] = v
    return np.array(y)


def pb(x, f, q=0.707):
    return biquad(x, 'pb', f, q)


def pa(x, f, q=0.707):
    return biquad(x, 'pa', f, q)


def pf(x, f, q=2.0):
    return biquad(x, 'pf', f, q)


def em(base, som, inicio, ganho=1.0):
    # mistura som dentro de base a partir de inicio (segundos), aumentando base se preciso
    i = int(SR * inicio)
    fim = i + len(som)
    if fim > len(base):
        base = np.concatenate([base, np.zeros(fim - len(base))])
    base[i:fim] += som * ganho
    return base


def soma(*sons):
    n = max(len(x) for x in sons)
    return sum(np.concatenate([x, np.zeros(n - len(x))]) for x in sons)


def eco(x, atrasos=((0.031, 0.35), (0.053, 0.25), (0.089, 0.18), (0.137, 0.12)), cauda=0.25):
    # sala pequena: alguns ecos curtos com realimentação, para não soar seco demais
    y = np.concatenate([x, np.zeros(int(SR * cauda))])
    seco = y.copy()
    for d, g in atrasos:
        k = int(SR * d)
        c = np.zeros_like(y)
        c[k:] = seco[:-k] * g
        for _ in range(3):
            c2 = np.zeros_like(y)
            c2[k:] = c[:-k] * 0.45
            c = c + c2 * 0.5
        y = y + pb(c, 3500)
    return y


def sino(freq, dur, queda=0.35, parciais=((1, 1), (2.76, 0.4), (5.4, 0.18), (8.93, 0.08))):
    s = vazio(dur)
    for mult, g in parciais:
        s += np.sin(fase(freq * mult, len(s))) * g * env(dur, 0.002, queda / (mult ** 0.5))
    return s


def metal(freq, dur, queda=0.18, brilho=1.0):
    # batida metálica: parciais inarmônicas com quedas diferentes e um estalo de ruído
    parciais = ((1, 1), (1.47, 0.7), (2.09, 0.55), (2.56, 0.4), (3.39, 0.3), (4.17, 0.22), (5.31, 0.12))
    s = vazio(dur)
    for mult, g in parciais:
        s += np.sin(fase(freq * mult * RND.uniform(0.995, 1.005), len(s))) * g * \
             env(dur, 0.001, queda / (mult ** 0.7)) * (brilho if mult > 2 else 1)
    s += pa(ruido(dur), 2500) * env(dur, 0.0005, 0.012) * 0.8
    return s


def bolha(f0, dur=0.07, subida=2.6):
    # bolha estourando: seno que sobe rápido com queda curta
    t = tempo(dur)
    f = f0 * (1 + subida * t / dur)
    return np.sin(fase(f)) * env(dur, 0.003, dur / 3.0) * np.clip(1 - t / dur, 0, 1)


def clique(dur=0.012, f=3200, q=3.0):
    return pf(ruido(dur), f, q) * env(dur, 0.0003, dur / 4)


def normalizar(x, pico_db=-3.0):
    x = x - np.mean(x)
    # rampa curta no fim para não estalar
    k = min(len(x), int(SR * 0.01))
    x[-k:] *= np.linspace(1, 0, k)
    m = np.max(np.abs(x)) or 1.0
    return x / m * (10 ** (pico_db / 20))


# ---------------------------------------------------------------- os sons

def mutar():
    # mutação nova ou evoluída: bolhas subindo sobre um zumbido orgânico que cresce
    dur = 0.95
    t = tempo(dur)
    f = varre(95, 210, dur) * (1 + 0.025 * np.sin(2 * np.pi * 6.5 * t) * (t / dur))
    pad = serra(f, dur) * 0.6 + serra(f * 1.005, dur) * 0.6
    pad = pb(pad, varre(300, 2600, dur), 2.5)
    pad *= env_linear(dur, [(0, 0), (0.35, 0.7), (0.7, 0.55), (dur, 0)])
    s = pad * 0.55
    for i, (ti, f0) in enumerate(((0.05, 260), (0.16, 330), (0.25, 300), (0.34, 420), (0.42, 390), (0.5, 520), (0.57, 600))):
        s = em(s, bolha(f0, 0.075), ti, 0.55)
    brilho = soma(sino(1318.5, 0.5, 0.25) * 0.25, sino(1975.5, 0.45, 0.2) * 0.15)
    s = em(s, brilho, 0.55)
    return eco(s, cauda=0.2)


def defeito():
    # defeito aceito: duas serras desafinadas descendo, tremendo, com um chape no começo
    dur = 0.85
    t = tempo(dur)
    f = varre(240, 95, dur)
    trem = 0.6 + 0.4 * np.sin(2 * np.pi * 9 * t)
    s = (serra(f, dur) + serra(f * 1.03, dur)) * 0.5
    s = pb(s, varre(1600, 260, dur), 3.0) * trem * env_linear(dur, [(0, 0), (0.04, 1), (0.6, 0.6), (dur, 0)])
    chape = pf(ruido(0.18), varre(900, 250, 0.18), 1.5) * env(0.18, 0.002, 0.05)
    s = em(s, chape, 0, 0.9)
    return eco(s, cauda=0.15)


def costura():
    # enxerto costurado: chape molhado, três pontos de agulha com a linha correndo, e um selo
    s = vazio(0.8)
    chape = pf(ruido(0.22), varre(1100, 280, 0.22), 1.2) * env(0.22, 0.003, 0.06)
    baque = seno(varre(190, 60, 0.18), 0.18) * env(0.18, 0.002, 0.06)
    s = em(s, chape, 0, 0.8)
    s = em(s, baque, 0, 0.7)
    for ti, f in ((0.26, 3600), (0.38, 4100), (0.5, 4600)):
        s = em(s, clique(0.01, f, 4), ti, 0.9)
        linha = pf(ruido(0.05), varre(2000, 5200, 0.05), 3) * env(0.05, 0.004, 0.018)
        s = em(s, linha, ti + 0.012, 0.45)
    selo = bolha(320, 0.09, 1.5) * 0.6 + pf(ruido(0.09), 600, 1.5) * env(0.09, 0.002, 0.03) * 0.5
    s = em(s, selo, 0.62)
    return eco(s, cauda=0.12)


def cuba():
    # cuba de enxerto: bolhas no líquido sobre um ronco baixo
    dur = 1.0
    ronco = pb(ruido(dur), 180, 1.2) * env_linear(dur, [(0, 0), (0.1, 1), (0.7, 0.8), (dur, 0)]) * 1.5
    s = ronco * 0.5
    tempos = np.sort(RND.uniform(0.02, 0.8, 11))
    for ti in tempos:
        s = em(s, bolha(RND.uniform(220, 640), RND.uniform(0.05, 0.09)), ti, RND.uniform(0.35, 0.7))
    return eco(s, cauda=0.15)


def sucata():
    # sucata: pedaços de metal batendo e caindo uns sobre os outros
    s = vazio(0.55)
    for ti, f, g in ((0.0, 610, 1.0), (0.06, 830, 0.7), (0.11, 470, 0.8), (0.19, 990, 0.45), (0.27, 720, 0.3)):
        s = em(s, metal(f, 0.25, 0.09), ti, g)
    return eco(s, cauda=0.1)


def encaixe():
    # mod ou módulo instalado: catraca apertando, encaixe firme e um tinido limpo
    s = vazio(0.75)
    for i in range(4):
        s = em(s, clique(0.009, 2600 + i * 350, 5), 0.0 + i * 0.045, 0.8)
    s = em(s, metal(150, 0.25, 0.08, 0.5), 0.2, 0.7)
    s = em(s, seno(varre(160, 80, 0.12), 0.12) * env(0.12, 0.001, 0.04), 0.2, 0.6)
    tinido = soma(sino(1568, 0.5, 0.3) * 0.5, sino(2349, 0.45, 0.22) * 0.3)
    s = em(s, tinido, 0.24)
    return eco(s, cauda=0.2)


def ferramenta():
    # ajuste ou retirada de peça: três cliques de catraca descendo e um toque de metal
    s = vazio(0.4)
    for i in range(3):
        s = em(s, clique(0.009, 3300 - i * 450, 5), i * 0.05, 0.8)
    s = em(s, metal(520, 0.2, 0.06, 0.6), 0.16, 0.45)
    return eco(s, cauda=0.08)


def robo_liga():
    # robô montado: varredura subindo, como um motor ligando, e dois bipes
    dur = 0.5
    f = varre(110, 640, dur)
    s = quadrada(f, dur, 0.3) * 0.5 + serra(f * 0.5, dur) * 0.4
    s = pb(s, varre(400, 4000, dur), 1.5) * env_linear(dur, [(0, 0), (0.05, 0.6), (0.45, 1), (dur, 0.2)])
    s = np.concatenate([s, vazio(0.45)])
    s = em(s, quadrada(880, 0.07, 0.25) * env(0.07, 0.002, 0.05), 0.55, 0.45)
    s = em(s, quadrada(1318.5, 0.11, 0.25) * env(0.11, 0.002, 0.08), 0.65, 0.45)
    return eco(s, cauda=0.12)


def bip():
    # ordem para o robô: bipe duplo curto
    s = vazio(0.18)
    s = em(s, quadrada(1046.5, 0.05, 0.3) * env(0.05, 0.002, 0.03), 0.0, 0.5)
    s = em(s, quadrada(1396.9, 0.06, 0.3) * env(0.06, 0.002, 0.04), 0.07, 0.5)
    return s


def arco():
    # arco elétrico da Faísca: estalos esparsos sobre um zumbido sujo
    dur = 0.45
    t = tempo(dur)
    zumbido = np.tanh(serra(120 + 15 * np.sin(2 * np.pi * 31 * t), dur) * 4) * 0.35
    zumbido = pb(zumbido, 2500) * env(dur, 0.002, 0.18)
    portao = (RND.random(len(t)) < 0.012).astype(float)
    portao = np.convolve(portao, np.exp(-np.arange(200) / 30.0))[:len(t)]
    estalos = pf(ruido(dur), 4200, 0.9) * np.clip(portao, 0, 1.5) * env(dur, 0.001, 0.2)
    s = zumbido + estalos * 0.9
    s = em(s, pa(ruido(0.05), 3000) * env(0.05, 0.0005, 0.01), 0, 0.8)
    return s


def sirene():
    # sirene da Sentinela: dois tons alternando com deslize
    dur = 1.0
    t = tempo(dur)
    lfo = 0.5 + 0.5 * np.tanh(np.sin(2 * np.pi * 2.0 * t) * 3)
    f = 700 + 260 * lfo
    s = quadrada(f, dur, 0.5) * 0.5 + seno(f * 2, dur) * 0.15
    s = pb(s, 2600, 1.0) * env_linear(dur, [(0, 0), (0.03, 1), (0.85, 0.9), (dur, 0)])
    return s


def escudo():
    # barreira do Zelador: acorde que cresce e brilha, subindo um pouco no fim
    dur = 0.8
    t = tempo(dur)
    sobe = 1 + 0.06 * (t / dur) ** 2
    s = vazio(dur)
    for f, g in ((330, 0.5), (495, 0.4), (660, 0.35), (990, 0.2)):
        for det in (0.997, 1.003):
            s += np.sin(fase(f * det * sobe)) * g
    brilho = np.sin(fase(2640 * sobe)) * np.sin(2 * np.pi * 13 * t) * 0.12
    s = (s + brilho) * env_linear(dur, [(0, 0), (0.25, 0.9), (0.55, 1), (dur, 0)])
    return eco(s * 0.3, cauda=0.2)


def robo_quebra():
    # robô destruído: batida de lata amassando, motor morrendo e chiado de curto
    s = vazio(0.9)
    s = em(s, pb(ruido(0.2), 1400) * env(0.2, 0.001, 0.05), 0, 1.0)
    s = em(s, metal(240, 0.35, 0.12), 0, 0.8)
    s = em(s, metal(380, 0.3, 0.1), 0.05, 0.5)
    morre = serra(varre(420, 50, 0.55), 0.55)
    morre = pb(morre, varre(2000, 200, 0.55)) * env_linear(0.55, [(0, 0), (0.03, 0.7), (0.4, 0.4), (0.55, 0)])
    s = em(s, morre, 0.08, 0.6)
    chiado = pa(ruido(0.6), 5000) * env(0.6, 0.01, 0.2)
    s = em(s, chiado, 0.15, 0.35)
    return eco(s, cauda=0.15)


def construir():
    # construção no Abrigo: três marteladas e um arpejo de sinos
    s = vazio(1.2)
    for i, ti in enumerate((0.0, 0.14, 0.28)):
        s = em(s, metal(300 + i * 40, 0.25, 0.07, 0.8), ti, 0.7)
        s = em(s, seno(varre(150, 60, 0.1), 0.1) * env(0.1, 0.001, 0.03), ti, 0.6)
    for i, f in enumerate((1046.5, 1318.5, 1568.0, 2093.0)):
        s = em(s, sino(f, 0.6, 0.35), 0.44 + i * 0.075, 0.38)
    return eco(s, cauda=0.3)


def fragmento():
    # fragmento de memória: brilho cristalino descendo e subindo, com um sopro
    s = vazio(0.85)
    for i, f in enumerate((2637.0, 2093.0, 3136.0, 4186.0)):
        s = em(s, sino(f, 0.55, 0.3, ((1, 1), (2.0, 0.25), (3.01, 0.1))), i * 0.06, 0.35)
    sopro = pf(ruido(0.5), varre(1500, 6000, 0.5), 1.2) * env_linear(0.5, [(0, 0), (0.15, 1), (0.5, 0)])
    s = em(s, sopro, 0, 0.12)
    return eco(s, cauda=0.35)


def carapaca():
    # carapaça de besouro aparando um golpe: estalo seco de quitina
    s = vazio(0.25)
    toc = pf(ruido(0.06), 1700, 6) * env(0.06, 0.0005, 0.015) * 2.5
    corpo = seno(varre(520, 300, 0.08), 0.08) * env(0.08, 0.001, 0.025)
    s = em(s, toc, 0, 0.8)
    s = em(s, corpo, 0, 0.7)
    s = em(s, pf(ruido(0.04), 900, 4) * env(0.04, 0.0005, 0.01) * 2, 0.03, 0.4)
    return s


SONS = {
    # nome: (função, pico em dB)
    'mutar': (mutar, -2.0),
    'defeito': (defeito, -3.0),
    'costura': (costura, -2.5),
    'cuba': (cuba, -5.0),
    'sucata': (sucata, -4.0),
    'encaixe': (encaixe, -3.0),
    'ferramenta': (ferramenta, -6.0),
    'robo_liga': (robo_liga, -7.0),
    'bip': (bip, -14.0),
    'arco': (arco, -4.0),
    'sirene': (sirene, -13.0),
    'escudo': (escudo, -8.0),
    'robo_quebra': (robo_quebra, -2.5),
    'construir': (construir, -2.0),
    'fragmento': (fragmento, -5.0),
    'carapaca': (carapaca, -5.0),
}


def gravar_wav(caminho, x):
    pcm = (np.clip(x, -1, 1) * 32767).astype('<i2')
    with wave.open(caminho, 'wb') as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(pcm.tobytes())


def main():
    raiz = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
    destino = os.path.join(raiz, 'core', 'src', 'main', 'assets', 'sounds')
    pasta_wav = sys.argv[1] if len(sys.argv) > 1 else tempfile.mkdtemp()
    os.makedirs(pasta_wav, exist_ok=True)
    for nome, (f, pico) in SONS.items():
        x = normalizar(f(), pico)
        wav = os.path.join(pasta_wav, 'qudgeon_' + nome + '.wav')
        gravar_wav(wav, x)
        mp3 = os.path.join(destino, 'qudgeon_' + nome + '.mp3')
        subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', wav, '-ac', '1', '-ar', str(SR),
                        '-codec:a', 'libmp3lame', '-b:a', '64k', '-map_metadata', '-1', mp3], check=True)
        print('%-12s %.2fs' % (nome, len(x) / SR))


if __name__ == '__main__':
    main()
