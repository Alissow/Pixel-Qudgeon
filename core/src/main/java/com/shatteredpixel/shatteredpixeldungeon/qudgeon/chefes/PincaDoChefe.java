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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.chefes;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.PincaDeCaranguejo;
import com.watabou.utils.Random;

//Goo: pinça de caranguejo. Os golpes aleijam; às vezes a pinça trava no alvo e o Goo fica preso no lugar,
//o que dá tempo de se afastar antes do golpe inflado.
public class PincaDoChefe extends EnxertoDeChefe {

	public static final float ALEIJAR = 0.25f;
	public static final float DURACAO_ALEIJAR = 3f;
	public static final float AGARRAR = 0.15f;
	public static final float PRESO = 2f;

	@Override
	public Class<? extends Enxerto> tecido() {
		return PincaDeCaranguejo.class;
	}

	@Override
	public String folha() {
		return "sprites/qudgeon_chefe_goo_pinca.png";
	}

	@Override
	public void acertou( Char alvo, int dano ) {
		if (alvo == null || !alvo.isAlive()) return;
		if (Random.Float() < ALEIJAR) {
			Buff.prolong( alvo, Cripple.class, DURACAO_ALEIJAR );
		}
		if (Random.Float() < AGARRAR) {
			Buff.prolong( target, Roots.class, PRESO );
			status( COR_STATUS, Messages.get( this, "presa" ) );
			aviso( "agarrou" );
		}
	}

	@Override
	public String vantagem() {
		return Messages.get( this, "vantagem", Math.round( ALEIJAR * 100 ), (int) DURACAO_ALEIJAR );
	}

	@Override
	public String brecha() {
		return Messages.get( this, "brecha", Math.round( AGARRAR * 100 ), (int) PRESO );
	}
}
