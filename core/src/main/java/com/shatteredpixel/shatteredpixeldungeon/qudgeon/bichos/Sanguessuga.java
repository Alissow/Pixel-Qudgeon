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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Random;

//Sanguessuga das Poças: verme gordo que vive na água parada das cavernas.
//Lenta, mas cada mordida devolve a ela metade do sangue que tirou.
//Deixa a amostra que vira a Ventosa.
public class Sanguessuga extends Mob {

	{
		spriteClass = SanguessugaSprite.class;

		HP = HT = 18;
		defenseSkill = 6;
		baseSpeed = 0.75f;

		EXP = 5;
		maxLvl = 12;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 5 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 13;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 1 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		int cura = Math.min( damage / 2, HT - HP );
		if (cura > 0) {
			HP += cura;
			if (sprite != null && sprite.visible) {
				sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( cura ), FloatingText.HEALING );
			}
		}
		return damage;
	}
}
