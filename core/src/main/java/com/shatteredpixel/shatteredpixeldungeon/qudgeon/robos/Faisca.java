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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

//Faísca: drone pequeno e rápido que dispara arcos elétricos de até 4 casas. Voa, desvia bem,
//mas aguenta pouco.
public class Faisca extends Robo {

	public static final int ALCANCE = 4;

	{
		spriteClass = RoboSprite.FaiscaSprite.class;
		flying = true;
		properties.add( Property.ELECTRIC );
	}

	@Override
	public Chassi chassi() {
		return Chassi.FAISCA;
	}

	@Override protected int vidaBase( int n )     { return 8 + 3 * n; }
	@Override protected int evasaoBase( int n )   { return n + 8; }
	@Override protected int precisaoBase( int n ) { return n + 10; }
	@Override protected int danoMin( int n )      { return 1 + n / 4; }
	@Override protected int danoMax( int n )      { return 4 + n / 2; }

	private boolean naMira( Char alvo ){
		return Dungeon.level.distance( pos, alvo.pos ) <= ALCANCE
				&& new Ballistica( pos, alvo.pos, Ballistica.MAGIC_BOLT ).collisionPos == alvo.pos;
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack( enemy ) || naMira( enemy );
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		//o golpe dele é sempre o arco elétrico, mesmo de perto
		if (!naMira( enemy )) {
			return super.doAttack( enemy );
		}

		spend( attackDelay() );
		Invisibility.dispel( this );
		if (hit( this, enemy, true )) {
			int dano = damageRoll();
			enemy.damage( dano, new Arco() );
			modulosNoGolpe( enemy, dano );
			if (enemy.sprite != null && enemy.sprite.visible) {
				enemy.sprite.centerEmitter().burst( SparkParticle.FACTORY, 3 );
				enemy.sprite.flash();
			}
		} else if (enemy.sprite != null) {
			enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
		}

		if (sprite != null && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
			sprite.zap( enemy.pos );
			return false;
		}
		return true;
	}

	//para as resistências diferenciarem o disparo do golpe corpo a corpo
	public static class Arco {}

	@Override
	public float speed() {
		float v = super.speed();
		//volta para perto do herói voando o dobro
		if (state == WANDERING && defendingPos == -1 && Dungeon.level.distance( pos, Dungeon.hero.pos ) > 1) {
			v *= 2;
		}
		return v;
	}
}
