#!/usr/bin/env python3
# Pixel Qudgeon: resume o histórico das cópias exportado pelo jogo (Abrigo > Histórico das cópias).
# Uso: python3 tools/qudgeon/partidas.py historico.txt [outro.txt ...]
# Aceita vários envios: as partidas repetidas (mesmo "ts" e "n") contam uma vez só.
# As chaves estão explicadas em docs/registro-de-partidas.md.
import json
import sys
from collections import Counter, defaultdict


def ler(caminhos):
    partidas = {}
    ruins = 0
    for caminho in caminhos:
        with open(caminho, encoding='utf-8') as f:
            for linha in f:
                linha = linha.strip()
                if not linha or linha.startswith('#'):
                    continue
                inicio = linha.find('{')
                if inicio < 0:
                    continue
                try:
                    p = json.loads(linha[inicio:])
                except json.JSONDecodeError:
                    ruins += 1
                    continue
                chave = (p.get('ts') or 0, p.get('n'), p.get('fim'))
                partidas[chave] = p
    lista = sorted(partidas.values(), key=lambda p: (p.get('ts') or 0, p.get('n') or 0))
    return lista, ruins


def media(valores):
    valores = list(valores)
    return sum(valores) / len(valores) if valores else 0


def tabela(titulo, linhas, limite=None):
    print(f'\n== {titulo} ==')
    if not linhas:
        print('  (nada)')
        return
    for linha in linhas[:limite]:
        print('  ' + linha)


def por_uso(partidas, extrair, titulo, limite=25):
    # quantas partidas usaram cada coisa e o andar médio dessas partidas
    andares = defaultdict(list)
    for p in partidas:
        for nome in set(extrair(p)):
            andares[nome].append(p.get('andar', 0))
    linhas = [f'{nome:<26} {len(a):>4} partidas  andar médio {media(a):5.1f}'
              for nome, a in sorted(andares.items(), key=lambda kv: (-len(kv[1]), kv[0]))]
    tabela(titulo, linhas, limite)


def resumir(partidas):
    total = len(partidas)
    vitorias = sum(1 for p in partidas if p.get('res') == 'vitoria')
    print(f'{total} partidas, {vitorias} vitórias')
    if not total:
        return
    print(f"andar médio {media(p.get('andar', 0) for p in partidas):.1f}, "
          f"nível médio {media(p.get('nv', 0) for p in partidas):.1f}, "
          f"turnos médios {media(p.get('turnos', 0) for p in partidas):.0f}, "
          f"minutos médios {media(p.get('seg', 0) for p in partidas) / 60:.1f}")
    primeira, ultima = partidas[0], partidas[-1]
    print(f"de {primeira.get('ini') or primeira.get('fim')} a {ultima.get('fim')}, "
          f"versões: {', '.join(sorted({str(p.get('v')) for p in partidas}))}")

    classes = defaultdict(list)
    for p in partidas:
        classes[p.get('classe', '?')].append(p)
    tabela('Por classe', [
        f"{c:<10} {len(ps):>4} partidas  andar médio {media(x.get('andar', 0) for x in ps):5.1f}  "
        f"recorde {max(x.get('andar', 0) for x in ps):>2}  vitórias {sum(1 for x in ps if x.get('res') == 'vitoria')}"
        for c, ps in sorted(classes.items(), key=lambda kv: -len(kv[1]))])

    causas = Counter()
    for p in partidas:
        if p.get('res') == 'morte':
            causas[f"{p.get('causa') or '?'} ({p.get('causa_nome') or '?'})"] += 1
    tabela('Causas de morte', [f'{n:>4}  {c}' for c, n in causas.most_common()], 20)

    fins = Counter(p.get('morreu_em', p.get('andar', 0)) for p in partidas)
    tabela('Onde as partidas terminam (andar: partidas)',
           ['  '.join(f'{a}:{fins[a]}' for a in sorted(fins))])

    chegada = defaultdict(list)
    minutos = defaultdict(list)
    for p in partidas:
        for registro in p.get('andares', []):
            if len(registro) >= 4:
                chegada[registro[0]].append(registro[1])
                minutos[registro[0]].append(registro[3] / 60)
    tabela('Chegada em cada andar (andar: partidas, nível médio, minuto médio)', [
        f'{a:>2}: {len(chegada[a]):>4}  nv {media(chegada[a]):4.1f}  min {media(minutos[a]):5.1f}'
        for a in sorted(chegada)])

    por_uso(partidas, lambda p: p.get('corpo', {}).get('mut', {}).keys(), 'Mutações no fim')
    por_uso(partidas, lambda p: p.get('corpo', {}).get('def', []), 'Defeitos no fim')
    por_uso(partidas, lambda p: p.get('corpo', {}).get('enx', {}).keys(), 'Enxertos no fim')

    def mods(p):
        itens = list((p.get('equip') or {}).values()) + list(p.get('mods_mochila') or [])
        return [m for it in itens if it for m in it.get('mods', [])]
    por_uso(partidas, mods, 'Mods no fim')
    por_uso(partidas, lambda p: [p['robo']['chassi']] if p.get('robo') else [], 'Robôs (chassi)')
    por_uso(partidas, lambda p: p['robo'].get('modulos', []) if p.get('robo') else [], 'Módulos de robô')

    usos = Counter()
    for p in partidas:
        usos.update(p.get('usos') or {})
    tabela('Poderes usados (vezes no total)', [f'{n:>5}  {c}' for c, n in usos.most_common()], 25)

    frag = [p['frag'] for p in partidas if p.get('frag')]
    if frag:
        print(f"\n== Fragmentos ==\n  por partida: coletados {media(f['col'] for f in frag):.1f}, "
              f"bônus {media(f['bonus'] for f in frag):.1f}, total {media(f['total'] for f in frag):.1f}; "
              f"saldo no Abrigo depois da última: {frag[-1].get('abrigo')}")

    tabela('Últimas partidas', [
        f"#{p.get('n')} {p.get('fim')} {p.get('classe')} nv {p.get('nv')} andar {p.get('andar')} "
        f"{'VITÓRIA' if p.get('res') == 'vitoria' else (p.get('causa_nome') or p.get('causa') or '?')} "
        f"({p.get('seg', 0) // 60} min)"
        for p in partidas[-10:]])


def main():
    if len(sys.argv) < 2:
        print(__doc__ or 'uso: partidas.py historico.txt [...]')
        print('uso: python3 tools/qudgeon/partidas.py historico.txt [outro.txt ...]')
        sys.exit(1)
    partidas, ruins = ler(sys.argv[1:])
    if ruins:
        print(f'({ruins} linhas não eram JSON válido e ficaram de fora)')
    resumir(partidas)


if __name__ == '__main__':
    main()
