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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LifeLink;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SkeletonSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//Servo esqueleto levantado pela Mão do Rei: luta do lado do herói por alguns turnos e depois desmorona.
//A força acompanha o nível do herói. Metade do dano que ele leva passa para o herói (elo do rei).
public class ServoDoRei extends Mob {

	{
		spriteClass = SkeletonSprite.class;
		alignment = Alignment.ALLY;
		state = HUNTING;
		EXP = 0;
		maxLvl = -2;
		properties.add( Property.UNDEAD );
		properties.add( Property.INORGANIC );
	}

	private int nivel = 1;
	private float restante = 20;

	private void ajustar( int nivel ){
		this.nivel = nivel;
		HT = 8 + 2 * nivel;
		defenseSkill = 5 + nivel / 2;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1 + nivel / 3, 4 + nivel / 2 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 10 + nivel;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, nivel / 4 );
	}

	@Override
	protected boolean act() {
		restante--;
		if (restante <= 0) {
			if (sprite != null && Dungeon.level.heroFOV[pos]) {
				CellEmitter.get( pos ).burst( Speck.factory( Speck.BONE ), 6 );
				GLog.i( Messages.get( this, "desmoronou" ) );
			}
			die( null );
			return true;
		}
		return super.act();
	}

	@Override
	public String description() {
		return super.description() + "\n\n" + Messages.get( this, "restante", (int) Math.ceil( restante ) );
	}

	//o servo que está de pé no andar, ou null
	public static ServoDoRei ativo(){
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (m instanceof ServoDoRei && m.isAlive()) return (ServoDoRei) m;
		}
		return null;
	}

	public static boolean levantar( int pos, int turnos, Hero hero ){
		if (Dungeon.level.solid[pos] || Actor.findChar( pos ) != null) {
			pos = -1;
			for (int i : PathFinder.NEIGHBOURS8) {
				int c = hero.pos + i;
				if (!Dungeon.level.solid[c] && Dungeon.level.passable[c] && Actor.findChar( c ) == null) {
					pos = c;
					break;
				}
			}
			if (pos == -1) return false;
		}
		ServoDoRei s = new ServoDoRei();
		s.ajustar( hero.lvl );
		s.HP = s.HT;
		s.restante = turnos;
		s.pos = pos;
		GameScene.add( s );
		Dungeon.level.occupyCell( s );
		LifeLink elo = Buff.affect( s, LifeLink.class, turnos + 1 );
		elo.object = hero.id();
		if (s.sprite != null) {
			CellEmitter.get( pos ).burst( Speck.factory( Speck.BONE ), 6 );
		}
		return true;
	}

	private static final String NIVEL = "nivel";
	private static final String RESTANTE = "restante";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( NIVEL, nivel );
		bundle.put( RESTANTE, restante );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		ajustar( bundle.getInt( NIVEL ) );
		restante = bundle.getFloat( RESTANTE );
	}
}
