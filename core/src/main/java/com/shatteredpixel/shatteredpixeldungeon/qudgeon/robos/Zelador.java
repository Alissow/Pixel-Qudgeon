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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.SonsQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

//Zelador: drone de apoio. Bate pouco, mas a cada tanto projeta uma barreira de energia no herói
//quando há perigo por perto ou o herói está ferido.
public class Zelador extends Robo {

	public static final int RECARGA_BARREIRA = 15;
	public static final int ALCANCE = 3;

	{
		spriteClass = RoboSprite.ZeladorSprite.class;
		flying = true;
	}

	@Override
	public Chassi chassi() {
		return Chassi.ZELADOR;
	}

	@Override protected int vidaBase( int n )     { return 10 + 3 * n; }
	@Override protected int evasaoBase( int n )   { return n + 6; }
	@Override protected int precisaoBase( int n ) { return n + 8; }
	@Override protected int danoMin( int n )      { return 1; }
	@Override protected int danoMax( int n )      { return 2 + n / 3; }

	public static int barreira( int nivel ){
		return 3 + nivel;
	}

	@Override
	protected boolean especial() {
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || fieldOfView == null || !fieldOfView[hero.pos]) return false;
		if (Dungeon.level.distance( pos, hero.pos ) > ALCANCE) return false;
		boolean perigo = !inimigosVisiveis( 6 ).isEmpty();
		if (!perigo && hero.HP >= hero.HT) return false;
		Barrier b = hero.buff( Barrier.class );
		int valor = barreira( nivelHeroi() );
		if (b != null && b.shielding() >= valor) return false;

		Buff.affect( hero, Barrier.class ).setShield( valor );
		recarga = RECARGA_BARREIRA;

		if (sprite != null && sprite.parent != null && hero.sprite != null) {
			sprite.zap( hero.pos );
			PointF de = sprite.center();
			de.y += 4;
			Beam raio = new Beam.LightRay( de, hero.sprite.center() );
			raio.hardlight( 0x5FD6E0 );
			sprite.parent.add( raio );
			hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( valor ), FloatingText.SHIELDING );
			Onda.em( hero.pos, 0x5FD6E0, 1.5f, 0.4f );
		}
		Sample.INSTANCE.play( SonsQudgeon.ESCUDO );
		spend( TICK );
		return true;
	}

	@Override
	public float speed() {
		float v = super.speed();
		if (state == WANDERING && defendingPos == -1 && Dungeon.level.distance( pos, Dungeon.hero.pos ) > 1) {
			v *= 2;
		}
		return v;
	}
}
