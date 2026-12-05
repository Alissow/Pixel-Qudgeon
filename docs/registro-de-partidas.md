# Histórico das cópias (registro de partidas)

Cada partida que termina (morte ou vitória) vira uma linha de JSON no arquivo local `partidas.dat`,
ao lado de `abrigo.dat`. Nada sai do aparelho sozinho: no Abrigo, o botão do canto de cima à esquerda
abre o **Histórico das cópias**, que mostra as últimas partidas e tem os botões **Compartilhar**
(janela de compartilhar do Android) e **Copiar** (área de transferência, em qualquer plataforma).
O número dourado ao lado do botão conta as partidas que ainda não foram enviadas.

O aparelho guarda as últimas 300 partidas. O texto exportado tem no máximo 150 mil caracteres:
se passar disso, as partidas mais antigas ficam de fora (o cabeçalho avisa).

Código: `core/.../qudgeon/RegistroDePartidas.java` (dados e arquivo), `qudgeon/ui/WndHistorico.java`
(janela), `qudgeon/ui/BotaoHistorico.java` (botão do Abrigo). Os textos ficam em
`messages/qudgeon/historico.properties`.

## Formato do texto exportado

```
# Pixel Qudgeon: histórico das cópias (formato 1)
# jogo 4.0.3 build 932027, exportado em 2026-12-05 18:40
# 12 partidas, 3 novas desde o último envio
# uma partida por linha em JSON; chaves explicadas em docs/registro-de-partidas.md
{"n":7,"ts":1764950000000,...}
...
```

Linhas que começam com `#` são comentários. Cada partida pode aparecer em mais de um envio:
use `ts` (começo da partida, em milissegundos) para tirar as repetidas.

Os nomes de mutações, enxertos, poderes, mods, itens, chassis e causas de morte são os nomes das
classes ou dos enums no código (ex. `PeleDeCasca`, `PresasDeMorcego`, `Rat`, `FAISCA`).

## Chaves de cada partida

| Chave | O que é |
|---|---|
| `n` | número da cópia no Abrigo |
| `ts` | começo da partida (epoch em ms; 0 = jogo salvo de antes do histórico) |
| `ini`, `fim` | começo e fim, data e hora locais do aparelho |
| `v` | versão do jogo / versionCode |
| `res` | `morte` ou `vitoria` |
| `causa`, `causa_nome` | classe que matou e o nome dela no jogo (só em morte) |
| `classe`, `sub`, `hab` | classe do herói, subclasse e habilidade da armadura |
| `nv`, `hp`, `ht`, `for` | nível, vida no fim, vida máxima, força |
| `andar` | andar mais fundo alcançado |
| `morreu_em` | andar onde a partida terminou |
| `inicio` | andar onde começou (o Elevador pode pular andares) |
| `turnos` | turnos de jogo (`Statistics.duration`) |
| `seg` | segundos de tela na masmorra (para de contar com o app em segundo plano) |
| `abates`, `ouro`, `comida`, `melhorias` | inimigos mortos, ouro coletado, comidas, pergaminhos de melhoria usados |
| `perma` | modo Permamorte (sem meta-progressão) |
| `desafios`, `diaria`, `semente` | máscara de desafios, partida diária, semente personalizada (só aparecem se usados) |
| `frag` | fragmentos: `col` coletados, `bonus` do fim, `total` levado ao Abrigo, `abrigo` saldo depois |
| `corpo` | `mut` {mutação: nível}, `def` [defeitos], `enx` {enxerto: nível}, `carga` quimérica e `estado` |
| `corpo_ini` | o mesmo no começo da partida (genoma e Câmara de Enxerto) |
| `pm` | Pontos de Mutação que sobraram |
| `sucata` | sucata na mochila no fim |
| `equip` | `arma`, `arma2` (segunda arma da Duelista), `armadura`, `artefato`, `anel`, `extra`: `i` classe, `nv` nível, `qtd`, `enc` encantamento ou glifo, `maldito`, `mods` |
| `mods_mochila` | itens com mods que não estavam equipados |
| `robo` | `chassi`, `modulos`, `vivo` (se o robô estava inteiro no fim) |
| `usos` | {poder ativo: vezes usado}, mutações e enxertos |
| `andares` | um por andar novo: `[andar, nível, turno, segundos, vida, vida máxima]` na chegada |
| `ev` | eventos `[tipo, nome, andar, turno]`; tipos: `mut` mutação, `def` defeito, `evo` evolução (`Nome:nível`), `enx` enxerto (`Nome:nível`), `mod` (`Item:MOD`), `robo` chassi montado, `modulo` módulo instalado |
| `abr` | Abrigo quando a partida começou: `frag`, `copias`, `recorde`, `vitorias`, `moldes`, `genoma`, `constr` {construção: nível} |

## Resumir um histórico

```
python3 tools/qudgeon/partidas.py historico.txt [outro.txt ...]
```

Junta os arquivos, tira as partidas repetidas e mostra: partidas por classe, andar médio,
causas de morte, onde as partidas terminam, nível do herói ao chegar em cada andar,
mutações, enxertos, mods e robôs mais usados (com o andar médio de quem usou) e os fragmentos por partida.
