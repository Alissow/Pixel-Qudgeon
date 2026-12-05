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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Lagarto-Carcereiro: lagarto grande que caça ratos nas celas da prisão.
//Na primeira vez que fica com menos de metade da vida, solta o rabo e foge por alguns turnos.
//Deixa a amostra que vira o Rabo de Lagarto.
public class LagartoCarcereiro extends Mob {

	{
		spriteClass = LagartoSprite.class;

		HP = HT = 28;
		defenseSkill = 10;

		EXP = 5;
		maxLvl = 12;
	}

	private boolean semRabo = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 8 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 13;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 2 );
	}

	@Override
	public void damage( int dmg, Object src ) {
		super.damage( dmg, src );
		if (!semRabo && isAlive() && HP < HT / 2) {
			soltarRabo( src );
		}
	}

	private void soltarRabo( Object src ){
		semRabo = true;
		Terror t = Buff.affect( this, Terror.class, Random.IntRange( 4, 5 ) );
		if (src instanceof Char) t.object = ((Char) src).id();
		if (sprite != null && sprite.visible) {
			Splash.at( sprite.center(), 0x7A8A5A, 8 );
			sprite.showStatus( CharSprite.WARNING, Messages.get( this, "soltou" ) );
			Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH );
		}
	}

	private static final String SEM_RABO = "sem_rabo";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SEM_RABO, semRabo );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		semRabo = bundle.getBoolean( SEM_RABO );
	}
}
