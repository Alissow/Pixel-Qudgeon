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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Amostra;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PontosDeMutacao;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//As anomalias de um andar e o relógio delas. É um blob sem volume: serve de lugar salvo junto com o
//andar e de ator que age a cada turno (os blobs do andar atual sempre agem). Sorteado na criação do
//andar (Ganchos.bichosCriados), anunciado quando a cópia entra (Ganchos.entrouNoAndar).
public class AnomaliasDoAndar extends Blob {

	public static final int TURNOS_MUTAGENICO = 150;
	public static final float CHANCE_MORDIDA = 0.02f;
	public static final float CHANCE_ECO = 0.2f;
	public static final float CHANCE_FUNGO = 0.4f;

	public ArrayList<Anomalia> lista = new ArrayList<>();

	private int turnosMutagenico = 0;
	private int proximoRelogio = 40;
	private int proximaEstatica = 30;
	private int alvoEstatica = -1;
	private int turnoEfeito = 0;

	// ---- consultas ----

	public static AnomaliasDoAndar doAndar(){
		Level level = Dungeon.level;
		if (level == null) return null;
		return (AnomaliasDoAndar) level.blobs.get( AnomaliasDoAndar.class );
	}

	public static boolean tem( Anomalia a ){
		AnomaliasDoAndar x = doAndar();
		return x != null && x.lista.contains( a );
	}

	public static ArrayList<Anomalia> doAndarAtual(){
		AnomaliasDoAndar x = doAndar();
		return x == null ? new ArrayList<Anomalia>() : x.lista;
	}

	// ---- sorteio, na criação do andar ----

	public static void sortear( RegularLevel level ){
		if (Dungeon.branch != 0) return;
		int n = Estranheza.anomaliasNoAndar( Dungeon.depth );
		if (n <= 0) return;

		ArrayList<Anomalia> opcoes = new ArrayList<>();
		for (Anomalia a : Anomalia.values()) {
			if (a.andarMinimo <= Dungeon.depth) opcoes.add( a );
		}
		AnomaliasDoAndar blob = new AnomaliasDoAndar();
		while (blob.lista.size() < n && !opcoes.isEmpty()) {
			Anomalia a = opcoes.remove( Random.Int( opcoes.size() ) );
			boolean ok = true;
			for (Anomalia b : blob.lista) {
				if (a.conflita( b )) ok = false;
			}
			if (ok) blob.lista.add( a );
		}
		if (blob.lista.isEmpty()) return;
		blob.cur = new int[level.length()];
		blob.off = new int[level.length()];
		level.blobs.put( AnomaliasDoAndar.class, blob );
	}

	// ---- o andar no tempo ----

	@Override
	public boolean act() {
		spend( TICK );
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		if (hero == null || !hero.isAlive() || level == null || level.blobs.get( AnomaliasDoAndar.class ) != this) {
			return true;
		}
		if (cur == null || cur.length != level.length()) {
			cur = new int[level.length()];
			off = new int[level.length()];
		}
		turnoEfeito++;
		for (Anomalia a : new ArrayList<>( lista )) {
			agir( a, hero, level );
		}
		return true;
	}

	private void agir( Anomalia a, Hero hero, Level level ){
		switch (a) {
			case NEVOA_DE_ESPOROS:
				if (turnoEfeito % 2 == 0) enfeitar( hero, level, Speck.factory( Speck.STENCH ), 1 );
				break;
			case MICELIO_FAMINTO:
				if (turnoEfeito % 4 == 0) enfeitar( hero, level, LeafParticle.LEVEL_SPECIFIC, 2 );
				break;
			case AR_MUTAGENICO:
				if (turnoEfeito % 3 == 0) enfeitar( hero, level, PurpleParticle.BURST, 2 );
				if (++turnosMutagenico >= TURNOS_MUTAGENICO) {
					turnosMutagenico = 0;
					PontosDeMutacao.ganhar( hero, 1 );
					Buff.affect( hero, Vertigo.class, 3f );
					hero.sprite.emitter().burst( PurpleParticle.BURST, 12 );
					GLog.p( Messages.get( this, "mutagenico" ) );
				}
				break;
			case FEBRE_DO_FOSSO:
				if (turnoEfeito % 3 == 0) enfeitar( hero, level, FlameParticle.FACTORY, 1 );
				break;
			case FRIO_DO_VAZIO:
				if (turnoEfeito % 2 == 0) enfeitar( hero, level, SnowParticle.FACTORY, 2 );
				break;
			case RELOGIO_QUEBRADO:
				if (--proximoRelogio <= 0) {
					proximoRelogio = Random.IntRange( 30, 50 );
					soluco( hero, level );
				}
				break;
			case ESTATICA:
				estatica( hero, level );
				break;
			case PAREDES_FAMINTAS:
				mordida( hero, level );
				break;
			default:
				break;
		}
	}

	//partículas em casas vistas perto do herói, para o andar parecer errado
	private void enfeitar( Hero hero, Level level, com.watabou.noosa.particles.Emitter.Factory f, int n ){
		for (int i = 0; i < n; i++) {
			int cell = hero.pos + Random.IntRange( -4, 4 ) + Random.IntRange( -4, 4 ) * level.width();
			if (cell >= 0 && cell < level.length() && level.heroFOV[cell] && !level.solid[cell]) {
				CellEmitter.get( cell ).burst( f, 1 );
			}
		}
	}

	private void soluco( Hero hero, Level level ){
		GLog.w( Messages.get( this, "relogio" ) );
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT, 0.6f, 0.6f );
		tempoTorto( hero );
		for (Mob m : level.mobs.toArray( new Mob[0] )) {
			if (m.isAlive() && m.pos >= 0 && level.heroFOV[m.pos]) tempoTorto( m );
		}
	}

	private void tempoTorto( Char ch ){
		if (Random.Int( 2 ) == 0) {
			Buff.affect( ch, Haste.class, 3f );
		} else {
			Buff.affect( ch, Slow.class, 3f );
		}
		if (ch.sprite != null) ch.sprite.emitter().burst( Speck.factory( Speck.STAR ), 4 );
	}

	private void estatica( Hero hero, Level level ){
		if (alvoEstatica >= 0) {
			int cell = alvoEstatica;
			alvoEstatica = -1;
			proximaEstatica = Random.IntRange( 25, 45 );
			if (cell >= level.length()) return;
			if (level.heroFOV[cell]) {
				CellEmitter.center( cell ).burst( SparkParticle.FACTORY, 14 );
				Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
				GameScene.flash( 0x33333355 );
			}
			int dano = 4 + Dungeon.depth / 2;
			ArrayList<Integer> casas = new ArrayList<>();
			casas.add( cell );
			//na água a descarga se espalha
			if (level.water[cell]) {
				for (int i : PathFinder.NEIGHBOURS8) {
					if (level.water[cell + i]) casas.add( cell + i );
				}
			}
			for (int c : casas) {
				Char ch = Actor.findChar( c );
				if (ch != null && ch.isAlive()) {
					ch.damage( dano, new Descarga() );
					if (ch.sprite != null) ch.sprite.flash();
				}
			}
		} else if (--proximaEstatica <= 0) {
			int cell;
			ArrayList<Integer> vistos = new ArrayList<>();
			for (Mob m : level.mobs) {
				if (m.isAlive() && m.pos >= 0 && level.heroFOV[m.pos]) vistos.add( m.pos );
			}
			if (Random.Int( 2 ) == 0 || vistos.isEmpty()) {
				cell = hero.pos;
			} else {
				cell = Random.element( vistos );
			}
			alvoEstatica = cell;
			CellEmitter.get( cell ).burst( SparkParticle.STATIC, 10 );
			Sample.INSTANCE.play( Assets.Sounds.ZAP, 0.5f, 1.5f );
			if (cell == hero.pos) {
				GLog.w( Messages.get( this, "estatica_voce" ) );
			} else if (level.heroFOV[cell]) {
				GLog.w( Messages.get( this, "estatica" ) );
			}
		}
	}

	private void mordida( Hero hero, Level level ){
		if (Random.Float() >= CHANCE_MORDIDA) return;
		ArrayList<Integer> paredes = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + i;
			if (level.map[c] == Terrain.WALL || level.map[c] == Terrain.WALL_DECO) paredes.add( c );
		}
		if (paredes.isEmpty()) return;
		int parede = Random.element( paredes );
		CellEmitter.center( parede ).burst( BloodParticle.BURST, 6 );
		Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH, 0.8f, 0.7f );
		GLog.n( Messages.get( this, "mordida" ) );
		hero.damage( 1 + Dungeon.depth / 4, new Mordida() );
	}

	// ---- mortes no andar (Ganchos.inimigoMorreu) ----

	public static void bichoMorreu( Mob mob ){
		AnomaliasDoAndar x = doAndar();
		if (x == null || mob.alignment != Char.Alignment.ENEMY || mob.pos < 0) return;
		Level level = Dungeon.level;

		if (x.lista.contains( Anomalia.SANGUE_FERTIL )) {
			//mais uma rolagem de amostra: o dobro da chance
			Amostra.talvezSoltar( mob );
		}
		if (x.lista.contains( Anomalia.MICELIO_FAMINTO ) && Random.Float() < CHANCE_FUNGO) {
			int t = level.map[mob.pos];
			if (!level.solid[mob.pos] && !level.pit[mob.pos] && !level.water[mob.pos] && level.plants.get( mob.pos ) == null
					&& t != Terrain.TRAP && t != Terrain.SECRET_TRAP && t != Terrain.INACTIVE_TRAP) {
				Plant.Seed semente = (Plant.Seed) Generator.randomUsingDefaults( Generator.Category.SEED );
				level.plant( semente, mob.pos );
				if (level.heroFOV[mob.pos]) {
					CellEmitter.get( mob.pos ).burst( LeafParticle.LEVEL_SPECIFIC, 8 );
					GLog.i( Messages.get( AnomaliasDoAndar.class, "fungo" ) );
				}
			}
		}
		if (x.lista.contains( Anomalia.ECOS_DOS_MORTOS ) && !(mob instanceof Wraith) && mob.EXP > 0
				&& Random.Float() < CHANCE_ECO) {
			Wraith eco = Wraith.spawnAt( mob.pos );
			if (eco != null && level.heroFOV[eco.pos]) {
				GLog.w( Messages.get( AnomaliasDoAndar.class, "eco" ) );
			}
		}
	}

	// ---- fontes de dano (morrer por elas conta como morte de verdade) ----

	public static class Descarga implements Hero.Doom {
		@Override
		public void onDeath() {
			GLog.n( Messages.get( AnomaliasDoAndar.class, "morte_estatica" ) );
			Dungeon.fail( this );
		}
	}

	public static class Mordida implements Hero.Doom {
		@Override
		public void onDeath() {
			GLog.n( Messages.get( AnomaliasDoAndar.class, "morte_mordida" ) );
			Dungeon.fail( this );
		}
	}

	// ---- bundle ----

	private static final String LISTA       = "anomalias";
	private static final String MUTAGENICO  = "turnos_mutagenico";
	private static final String RELOGIO     = "proximo_relogio";
	private static final String ESTATICA_T  = "proxima_estatica";
	private static final String ESTATICA_A  = "alvo_estatica";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		String[] nomes = new String[lista.size()];
		for (int i = 0; i < nomes.length; i++) nomes[i] = lista.get( i ).name();
		bundle.put( LISTA, nomes );
		bundle.put( MUTAGENICO, turnosMutagenico );
		bundle.put( RELOGIO, proximoRelogio );
		bundle.put( ESTATICA_T, proximaEstatica );
		bundle.put( ESTATICA_A, alvoEstatica );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		lista.clear();
		if (bundle.contains( LISTA )) {
			for (String n : bundle.getStringArray( LISTA )) {
				try {
					lista.add( Anomalia.valueOf( n ) );
				} catch (IllegalArgumentException e) {
					//anomalia removida numa versão nova: ignora
				}
			}
		}
		turnosMutagenico = bundle.getInt( MUTAGENICO );
		proximoRelogio = bundle.contains( RELOGIO ) ? bundle.getInt( RELOGIO ) : 40;
		proximaEstatica = bundle.contains( ESTATICA_T ) ? bundle.getInt( ESTATICA_T ) : 30;
		alvoEstatica = bundle.contains( ESTATICA_A ) ? bundle.getInt( ESTATICA_A ) : -1;
	}
}
