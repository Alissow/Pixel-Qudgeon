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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

//Pinça de Caranguejo: golpes corpo a corpo mais fortes que às vezes prendem o alvo;
//mas às vezes a pinça não solta e o herói fica preso junto.
public class PincaDeCaranguejo extends Enxerto {

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.BRACOS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Crab.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.PINCA;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.PINCA;
	}

	public static float dano( int nivel ){
		return 0.10f + 0.05f * nivel;
	}

	public static float chancePrender( int nivel ){
		return 0.15f + 0.05f * nivel;
	}

	public static float chanceAgarrar( int nivel ){
		return 0.10f + 0.05f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ Math.round( dano( nivel ) * 100 ), Math.round( chancePrender( nivel ) * 100 ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( chanceAgarrar( nivel ) * 100 ) };
	}

	//golpe do herói que acertou (Hero.attackProc)
	public static int atacou( Hero hero, Char alvo, int dano ){
		PincaDeCaranguejo p = hero.buff( PincaDeCaranguejo.class );
		if (p == null || alvo == null || hero.belongings.attackingWeapon() instanceof MissileWeapon) return dano;

		dano = Math.round( dano * (1f + dano( p.nivel )) );
		if (alvo.isAlive() && Random.Float() < chancePrender( p.nivel )) {
			Buff.prolong( alvo, Cripple.class, 2f );
		}
		if (alvo.isAlive() && Random.Float() < p.chanceInstinto( chanceAgarrar( p.nivel ) )) {
			Buff.prolong( hero, Roots.class, 1f );
			Buff.prolong( alvo, Roots.class, 1f );
			GLog.w( Messages.get( PincaDeCaranguejo.class, "agarrou" ) );
		}
		return dano;
	}
}
