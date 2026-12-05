/*
 * Pixel Qudgeon
 * Copyright (C) 2026 Pixel Qudgeon contributors
 *
 * Baseado no Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * e no Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.qudgeon;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.GooWarn;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.VaultFlameTraps;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Set;

//Auto-explorar: o herói anda sozinho pelo andar, um passo por vez, até ver um inimigo,
//se ferir, ficar faminto ou não ter mais nada para descobrir. No caminho ele recolhe
//os itens soltos que enxerga, desvia de armadilhas, plantas, poços e gases perigosos,
//abre portas trancadas quando tem a chave de ferro do andar,
//e quando o andar acaba vai até a escada de descida (sem descer).
public class AutoExplorar {

	private static volatile boolean ativo = false;

	//estado do andar atual, refeito quando o herói troca de andar
	private static Level andar = null;
	private static final Set<Integer> pisados = new HashSet<>();
	//itens que não couberam na mochila (os largados pelo jogador ficam marcados no próprio item)
	private static final Set<Item> ignorados = Collections.newSetFromMap(new IdentityHashMap<Item, Boolean>());
	//portas que o explorador já tentou destrancar, para não insistir se a chave não serviu
	private static final Set<Integer> portasTentadas = new HashSet<>();

	//item que o último passo foi recolher, para saber se a coleta falhou
	private static Item itemAlvo = null;
	private static int posItemAlvo = -1;
	private static int vidaAnterior = -1;
	private static int ultimaPos = -1;
	private static boolean esperavaAndar = false;
	private static boolean indoParaSaida = false;
	//há itens ou partes do andar que só se alcançam passando por gás ou fogo
	private static boolean restaAtrasDePerigo = false;
	//acabou o que dava para ver e a escada de descida ainda não apareceu
	private static boolean saidaEscondida = false;
	private static int passosParados = 0;

	@SuppressWarnings("unchecked")
	private static final Class<? extends Blob>[] PERIGOS = new Class[]{
			Fire.class, Inferno.class, Freezing.class, Blizzard.class, Electricity.class,
			ToxicGas.class, CorrosiveGas.class, ParalyticGas.class, ConfusionGas.class,
			StenchGas.class, SmokeScreen.class, Web.class, GooWarn.class, VaultFlameTraps.class
	};

	public static boolean ativo() {
		return ativo;
	}

	//botão de explorar apertado com o herói pronto
	public static void iniciar() {
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || !hero.ready) return;

		String motivo = motivoParaNaoExplorar(hero);
		if (motivo != null) {
			GLog.w(motivo);
			return;
		}

		prepararAndar();
		vidaAnterior = vidaTotal(hero);
		ultimaPos = hero.pos;
		esperavaAndar = false;
		indoParaSaida = false;
		passosParados = 0;
		itemAlvo = null;
		ativo = true;
		//libera o herói para agir: o próximo turno passa por Hero.ready(), que chama continuar()
		hero.next();
	}

	public static void parar() {
		ativo = false;
		itemAlvo = null;
	}

	//chamado no fim de Hero.interrupt(): inimigo à vista, dano sério, fome...
	public static void aoInterromper(Hero hero) {
		if (ativo) {
			parar();
			//não oferece "retomar" um passo isolado do explorador
			hero.lastAction = null;
		}
	}

	//chamado em Hero.ready(). Devolve true quando escolheu o próximo passo,
	//e nesse caso o herói continua ocupado em vez de esperar o jogador.
	public static boolean continuar(Hero hero) {
		if (!ativo) return false;

		if (!hero.isAlive() || Dungeon.level != andar) {
			parar();
			return false;
		}

		//a última coleta não deu certo (mochila cheia, orvalho com vida cheia...)
		if (itemAlvo != null) {
			Heap heap = Dungeon.level.heaps.get(posItemAlvo);
			if (hero.pos == posItemAlvo && heap != null && !heap.isEmpty() && heap.peek() == itemAlvo) {
				ignorados.add(itemAlvo);
			}
			itemAlvo = null;
		}

		int vida = vidaTotal(hero);
		if (vida < vidaAnterior) {
			pararCom(Messages.get(AutoExplorar.class, "ferido"));
			return false;
		}
		vidaAnterior = vida;

		String motivo = motivoParaNaoExplorar(hero);
		if (motivo != null) {
			pararCom(motivo);
			return false;
		}

		//se o herói tenta andar e não sai do lugar algumas vezes, algo bloqueia o caminho
		if (esperavaAndar && hero.pos == ultimaPos) {
			if (++passosParados >= 3) {
				pararCom(Messages.get(AutoExplorar.class, "bloqueado"));
				return false;
			}
		} else {
			passosParados = 0;
		}
		ultimaPos = hero.pos;

		pisados.add(hero.pos);

		HeroAction acao = proximaAcao(hero);
		if (acao == null) {
			String fim = restaAtrasDePerigo ? "fim_perigo" : (saidaEscondida ? "fim_sem_saida" : "fim");
			pararCom(Messages.get(AutoExplorar.class, fim));
			return false;
		}

		//destrancar acontece parado, ao lado da porta
		esperavaAndar = !(acao instanceof HeroAction.Unlock) && acao.dst != hero.pos;
		hero.curAction = acao;
		hero.busy();
		//sem isto o laço de atores continua esperando uma ordem do jogador
		hero.next();
		return true;
	}

	private static void pararCom(String mensagem) {
		parar();
		GLog.i(mensagem);
	}

	private static void prepararAndar() {
		if (andar != Dungeon.level) {
			andar = Dungeon.level;
			pisados.clear();
			ignorados.clear();
			portasTentadas.clear();
		}
	}

	//só a vida conta: escudos que se desgastam sozinhos não devem parar a exploração
	private static int vidaTotal(Hero hero) {
		return hero.HP;
	}

	//devolve a frase que explica por que não dá para explorar agora, ou null
	public static String motivoParaNaoExplorar(Hero hero) {
		if (inimigoVisivel(hero)) {
			return Messages.get(AutoExplorar.class, "inimigos");
		}
		if (hero.buff(Blindness.class) != null) {
			return Messages.get(AutoExplorar.class, "cego");
		}
		Hunger fome = hero.buff(Hunger.class);
		if (fome != null && fome.isStarving()) {
			return Messages.get(AutoExplorar.class, "faminto");
		}
		if (hero.rooted) {
			return Messages.get(AutoExplorar.class, "preso");
		}
		return null;
	}

	//inimigos à vista que não estão parados como estátuas ou baús disfarçados
	public static boolean inimigoVisivel(Hero hero) {
		if (Dungeon.level == null) return false;
		boolean[] fov = Dungeon.level.heroFOV;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.alignment == Char.Alignment.ENEMY
					&& m.pos >= 0 && m.pos < fov.length && fov[m.pos]
					&& m.invisible <= 0
					&& m.state != m.PASSIVE) {
				return true;
			}
		}
		return false;
	}

	//casas por onde o explorador aceita andar
	private static boolean[] caminhavel(Hero hero, boolean evitarPerigos) {
		Level l = Dungeon.level;
		int len = l.length();
		boolean[] ok = new boolean[len];
		for (int i = 0; i < len; i++) {
			ok[i] = l.passable[i]
					&& (l.visited[i] || l.mapped[i])
					&& !l.avoid[i]
					&& l.map[i] != Terrain.WELL
					&& l.plants.get(i) == null;
		}

		for (Blob b : l.blobs.values().toArray(new Blob[0])) {
			if (!evitarPerigos) break;
			if (b.volume <= 0 || b.cur == null || !perigoso(b)) continue;
			for (int y = b.area.top; y < b.area.bottom; y++) {
				for (int x = b.area.left; x < b.area.right; x++) {
					int cell = x + y * l.width();
					if (cell >= 0 && cell < len && b.cur[cell] > 0) ok[cell] = false;
				}
			}
		}

		for (Char ch : Actor.chars()) {
			if (ch != hero && ch.pos >= 0 && ch.pos < len && l.heroFOV[ch.pos]) {
				ok[ch.pos] = false;
			}
		}

		ok[hero.pos] = true;
		return ok;
	}

	private static boolean perigoso(Blob b) {
		for (Class<? extends Blob> c : PERIGOS) {
			if (c.isInstance(b)) return true;
		}
		return false;
	}

	private static boolean itemParaPegar(Level l, int cell) {
		Heap heap = l.heaps.get(cell);
		return heap != null
				&& heap.type == Heap.Type.HEAP
				&& heap.seen
				&& !heap.isEmpty()
				&& !heap.peek().largadoPeloJogador
				&& !ignorados.contains(heap.peek());
	}

	private static boolean fronteira(Level l, int cell) {
		if (pisados.contains(cell)) return false;
		if (!l.visited[cell]) return true;
		int len = l.length();
		for (int n : PathFinder.NEIGHBOURS8) {
			int viz = cell + n;
			if (viz >= 0 && viz < len && !l.visited[viz]) return true;
		}
		return false;
	}

	//porta trancada que o herói consegue abrir agora com a chave de ferro deste andar.
	//Portas de cristal ficam de fora: atrás delas há escolhas que são do jogador.
	private static boolean portaParaAbrir(Level l, int cell) {
		return l.map[cell] == Terrain.LOCKED_DOOR
				&& (l.visited[cell] || l.mapped[cell])
				&& !portasTentadas.contains(cell)
				//chaves não valem em sub-andares, igual ao Hero.actUnlock
				&& Dungeon.branch == 0
				&& Notes.keyCount(new IronKey(Dungeon.depth)) > 0;
	}

	//resultado de uma busca em largura a partir do herói
	private static class Busca {
		int[] dist;
		int[] veioDe;
		int alvoItem = -1;
		int alvoFronteira = -1;
		int alvoPorta = -1;
	}

	private static Busca buscar(Hero hero, boolean evitarPerigos) {
		Level l = Dungeon.level;
		int len = l.length();
		boolean[] ok = caminhavel(hero, evitarPerigos);

		Busca b = new Busca();
		b.dist = new int[len];
		b.veioDe = new int[len];
		Arrays.fill(b.dist, -1);

		int[] fila = new int[len];
		int ini = 0, fim = 0;
		fila[fim++] = hero.pos;
		b.dist[hero.pos] = 0;

		while (ini < fim) {
			int c = fila[ini++];
			if (b.alvoItem == -1 && c != hero.pos && itemParaPegar(l, c)) b.alvoItem = c;
			if (b.alvoFronteira == -1 && c != hero.pos && fronteira(l, c)) b.alvoFronteira = c;
			//a busca é em largura, então o primeiro de cada tipo é o mais próximo
			if (b.alvoItem != -1 && b.alvoFronteira != -1) break;

			for (int n : PathFinder.NEIGHBOURS8) {
				int viz = c + n;
				if (viz < 0 || viz >= len || b.dist[viz] != -1) continue;
				if (!ok[viz]) {
					//a porta trancada não entra na fila: o herói destranca de fora
					if (b.alvoPorta == -1 && portaParaAbrir(l, viz)) {
						b.dist[viz] = b.dist[c] + 1;
						b.veioDe[viz] = c;
						b.alvoPorta = viz;
					}
					continue;
				}
				b.dist[viz] = b.dist[c] + 1;
				b.veioDe[viz] = c;
				fila[fim++] = viz;
			}
		}
		return b;
	}

	private static HeroAction proximaAcao(Hero hero) {
		Level l = Dungeon.level;
		restaAtrasDePerigo = false;
		saidaEscondida = false;

		//item debaixo do herói
		if (itemParaPegar(l, hero.pos)) {
			return pegar(l, hero.pos);
		}

		int len = l.length();
		Busca b = buscar(hero, true);

		//o mais próximo entre item, canto não visto e porta trancada; no empate o item vence, depois o canto
		int alvo = -1;
		for (int candidato : new int[]{b.alvoItem, b.alvoFronteira, b.alvoPorta}) {
			if (candidato != -1 && (alvo == -1 || b.dist[candidato] < b.dist[alvo])) {
				alvo = candidato;
			}
		}
		if (alvo != -1) {
			indoParaSaida = false;
		} else {
			//o que falta só se alcança atravessando gás ou fogo? o explorador não faz isso sozinho
			Busca semPerigo = buscar(hero, false);
			restaAtrasDePerigo = semPerigo.alvoItem != -1 || semPerigo.alvoFronteira != -1 || semPerigo.alvoPorta != -1;

			//nada mais para descobrir: vai até a escada de descida, se ela já foi vista
			int saida = l.exit();
			if (saida <= 0 || saida == hero.pos || saida >= len || b.dist[saida] == -1) {
				saidaEscondida = saida > 0 && saida < len && !l.visited[saida] && !l.mapped[saida];
				return null;
			}
			if (!indoParaSaida) {
				indoParaSaida = true;
				GLog.i(Messages.get(AutoExplorar.class, restaAtrasDePerigo ? "para_saida_perigo" : "para_saida"));
			}
			alvo = saida;
		}

		//volta pelo caminho até achar o primeiro passo
		int passo = alvo;
		while (b.veioDe[passo] != hero.pos && passo != hero.pos) {
			passo = b.veioDe[passo];
		}

		if (passo == alvo && alvo == b.alvoItem) {
			return pegar(l, alvo);
		}
		if (passo == alvo && alvo == b.alvoPorta) {
			portasTentadas.add(alvo);
			return new HeroAction.Unlock(alvo);
		}
		return new HeroAction.Move(passo);
	}

	private static HeroAction pegar(Level l, int cell) {
		itemAlvo = l.heaps.get(cell).peek();
		posItemAlvo = cell;
		return new HeroAction.PickUp(cell);
	}
}
