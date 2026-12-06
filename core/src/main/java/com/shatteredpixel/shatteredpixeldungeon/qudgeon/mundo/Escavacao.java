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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BattleAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Cudgel;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Flail;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greataxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HandAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarHammer;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CrystalChoiceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CrystalPathRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Picareta;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Sucata;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.GarrasEscavadoras;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//Paredes destrutíveis, no espírito do Qud: toda parede tem resistência (mais dura quanto mais fundo)
//e cede a golpes de picareta, garras escavadoras, armas pesadas ou explosões.
//O dano acumulado fica no blob Rachaduras, que é salvo junto com o andar.
//Regras que mantêm o jogo inteiro: nada se cava em andares de chefe nem nos andares de missão
//(mina do ferreiro e cofre), a borda do mapa nunca cede, e salas cujo enigma depende das paredes
//(as de portas de cristal) são reforçadas.
public class Escavacao {

	//fome extra a cada golpe na parede (cavar cansa)
	public static final float FOME_POR_GOLPE = 1f;
	//chance de achar sucata enterrada ao derrubar uma parede comum
	public static final float CHANCE_SUCATA = 0.04f;
	//chance de um pergaminho perdido cair de uma estante derrubada
	public static final float CHANCE_PERGAMINHO = 0.10f;

	// ---- o que pode ser cavado ----

	//terrenos sólidos que uma escavação derruba
	public static boolean ehParede( int terreno ){
		switch (terreno) {
			case Terrain.WALL:
			case Terrain.WALL_DECO:
			case Terrain.SECRET_DOOR:
			case Terrain.BOOKSHELF:
			case Terrain.BARRICADE:
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return true;
			default:
				return false;
		}
	}

	//o andar aceita escavação: só andares comuns do caminho principal
	public static boolean andarPermite( Level level ){
		return level instanceof RegularLevel
				&& !(level instanceof MiningLevel)
				&& level == Dungeon.level
				&& Dungeon.branch == 0
				&& !Dungeon.bossLevel()
				&& !level.locked;
	}

	//paredes de salas cujo enigma seria quebrado por um túnel
	public static boolean reforcada( Level level, int cell ){
		if (!(level instanceof RegularLevel)) return false;
		int x = cell % level.width();
		int y = cell / level.width();
		for (Room r : ((RegularLevel) level).rooms()) {
			if (r instanceof CrystalPathRoom || r instanceof CrystalChoiceRoom) {
				if (x >= r.left && x <= r.right && y >= r.top && y <= r.bottom) return true;
			}
		}
		return false;
	}

	public static boolean podeCavar( Level level, int cell ){
		return level != null
				&& cell >= 0 && cell < level.length()
				&& level.insideMap( cell )
				&& ehParede( level.map[cell] )
				&& andarPermite( level )
				&& !reforcada( level, cell );
	}

	//quanto dano a parede aguenta antes de ceder
	public static int resistencia( Level level, int cell ){
		int base = 20 + 2 * Dungeon.depth;
		switch (level.map[cell]) {
			case Terrain.BOOKSHELF:
			case Terrain.BARRICADE:
				return Math.round( base * 0.4f );
			case Terrain.SECRET_DOOR:
				return Math.round( base * 0.7f );
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Math.round( base * 1.3f );
			default:
				return base;
		}
	}

	// ---- ferramentas ----

	//armas pesadas abrem paredes devagar
	public static boolean armaPesada( KindOfWeapon w ){
		return w instanceof Cudgel || w instanceof HandAxe || w instanceof Mace || w instanceof BattleAxe
				|| w instanceof Flail || w instanceof WarHammer || w instanceof Greataxe;
	}

	public static int forcaDaPicareta( Hero hero ){
		return 8 + 2 * Math.max( 0, hero.STR() - 10 );
	}

	//dano por golpe na parede com o melhor meio que o herói tem, 0 se não tem nenhum
	public static int forca( Hero hero ){
		int f = 0;
		int bonus = Math.max( 0, hero.STR() - 10 );
		if (hero.belongings.getItem( Picareta.class ) != null || hero.belongings.getItem( Pickaxe.class ) != null) {
			f = Math.max( f, forcaDaPicareta( hero ) );
		}
		int garras = Mutacao.nivel( hero, GarrasEscavadoras.class );
		if (garras > 0) {
			f = Math.max( f, GarrasEscavadoras.forca( garras ) + bonus );
		}
		KindOfWeapon w = hero.belongings.weapon();
		if (armaPesada( w )) {
			f = Math.max( f, 1 + ((MeleeWeapon) w).tier + bonus / 2 );
		}
		return f;
	}

	//o herói tocou numa parede vizinha e tem com o que cavar (Hero.handle)
	public static boolean podeComecar( Hero hero, int cell ){
		Level level = Dungeon.level;
		return level != null && level.adjacent( hero.pos, cell ) && podeCavar( level, cell ) && forca( hero ) > 0;
	}

	// ---- a ação de cavar ----

	//um golpe na parede (Hero.actMine fora da mina do ferreiro). A ação continua sozinha até a parede
	//ceder; tocar na tela, ver um inimigo ou levar dano interrompe, e o dano feito fica na parede.
	//Devolve false se não deu para golpear (o herói volta a esperar ordens).
	public static boolean cavar( final Hero hero, final int cell ){
		final Level level = Dungeon.level;
		if (!podeComecar( hero, cell )) {
			return false;
		}

		if (Rachaduras.dano( level, cell ) == 0) {
			GLog.i( Messages.get( Escavacao.class, "comecou" ) );
		}

		hero.sprite.attack( cell, new Callback() {
			@Override
			public void call() {
				Hunger fome = hero.buff( Hunger.class );
				if (fome != null) fome.affectHunger( -FOME_POR_GOLPE );

				boolean caiu = danificar( level, cell, forca( hero ) );
				if (!caiu) {
					Sample.INSTANCE.play( Assets.Sounds.MINE, 0.8f, Random.Float( 0.9f, 1.1f ) );
					CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 2 );
					int pct = Math.min( 99, Rachaduras.dano( level, cell ) * 100 / resistencia( level, cell ) );
					hero.sprite.showStatus( 0xC8B48C, pct + "%" );
				}

				//sem ação, o próximo turno do herói volta a esperar ordens
				if (caiu) hero.curAction = null;
				hero.spendAndNext( Hero.TICK );
			}
		} );
		return true;
	}

	//acumula dano numa parede; true se ela cedeu
	public static boolean danificar( Level level, int cell, int dano ){
		if (!podeCavar( level, cell ) || dano <= 0) return false;
		int total = Rachaduras.danificar( level, cell, dano );
		if (total >= resistencia( level, cell )) {
			quebrar( level, cell );
			return true;
		}
		return false;
	}

	//derruba a parede: vira chão com entulho, atualiza rotas, visão e desenho do mapa
	public static void quebrar( Level level, int cell ){
		int antes = level.map[cell];
		int depois = (antes == Terrain.BOOKSHELF || antes == Terrain.BARRICADE) ? Terrain.EMPTY : Terrain.EMPTY_DECO;

		Rachaduras.limpar( level, cell );
		Level.set( cell, depois, level );

		for (int i : PathFinder.NEIGHBOURS9) {
			if (cell + i >= 0 && cell + i < level.length()) {
				level.discoverable[cell + i] = true;
			}
		}
		for (int i : PathFinder.NEIGHBOURS9) {
			if (cell + i >= 0 && cell + i < level.length()) {
				GameScene.updateMap( cell + i );
			}
		}

		if (level.heroFOV[cell]) {
			CellEmitter.get( cell ).burst( Speck.factory( Speck.ROCK ), 6 );
			CellEmitter.center( cell ).burst( Speck.factory( Speck.DUST ), 6 );
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
			PixelScene.shake( 0.5f, 0.4f );
		}

		//o que estava enterrado na parede
		if (antes == Terrain.BOOKSHELF) {
			if (Random.Float() < CHANCE_PERGAMINHO) {
				level.drop( Generator.random( Generator.Category.SCROLL ), cell ).sprite.drop();
			}
		} else if (antes == Terrain.WALL || antes == Terrain.WALL_DECO) {
			if (Random.Float() < CHANCE_SUCATA) {
				level.drop( new Sucata().quantity( Random.IntRange( 1, 2 ) ), cell ).sprite.drop();
				GLog.i( Messages.get( Escavacao.class, "achou_sucata" ) );
			}
		}

		Dungeon.observe();
		GameScene.updateFog();
	}

	//explosões derrubam as paredes coladas no centro e racham as do anel seguinte (Bomb.explode)
	public static void explosao( int centro, int raio ){
		Level level = Dungeon.level;
		if (level == null || !andarPermite( level )) return;
		int w = level.width();
		int cx = centro % w, cy = centro / w;
		int alcance = Math.max( 1, raio ) + 1;
		for (int y = cy - alcance; y <= cy + alcance; y++) {
			for (int x = cx - alcance; x <= cx + alcance; x++) {
				if (x < 0 || y < 0 || x >= w || y >= level.height()) continue;
				int cell = x + y * w;
				if (!podeCavar( level, cell )) continue;
				int dist = Math.max( Math.abs( x - cx ), Math.abs( y - cy ) );
				int res = resistencia( level, cell );
				int dano = dist <= raio ? res : res / 2;
				danificar( level, cell, dano );
			}
		}
	}

	// ---- a picareta da cópia ----

	//andar onde a picareta aparece: um do 2 ao 4 (pela semente), ou o primeiro andar quando o Elevador
	//deixou a cópia mais fundo
	public static int andarDaPicareta(){
		if (Abrigo.Copia.inicio > 1) return Abrigo.Copia.inicio;
		return 2 + (int) Math.abs( Dungeon.seed % 3 );
	}

	//na criação de um andar comum, antes dos itens serem espalhados (Ganchos.bichosCriados)
	public static void colocarPicareta( RegularLevel level ){
		if (Dungeon.branch == 0 && Dungeon.depth == andarDaPicareta()) {
			level.addItemToSpawn( new Picareta() );
		}
	}
}
