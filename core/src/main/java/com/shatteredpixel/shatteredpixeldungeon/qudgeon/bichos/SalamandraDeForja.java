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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Random;

//Salamandra-de-Forja: salamandra preta com manchas de brasa que vive nas fornalhas da cidade dos anões.
//O fogo não a machuca e a mordida dela incendeia.
//Deixa a amostra que vira o Couro de Salamandra.
public class SalamandraDeForja extends Mob {

	public static final float CHANCE_INCENDIAR = 0.3f;

	{
		spriteClass = SalamandraSprite.class;

		HP = HT = 60;
		defenseSkill = 20;

		EXP = 12;
		maxLvl = 23;

		immunities.add( Burning.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 18 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 28;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 6 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (Random.Float() < CHANCE_INCENDIAR) {
			Buff.affect( enemy, Burning.class ).reignite( enemy );
		}
		return damage;
	}
}
