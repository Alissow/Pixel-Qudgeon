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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.EscamasDeSerpente;
import com.watabou.utils.Random;

//Tengu: escamas de serpente. Armadura e veneno pela metade, mas o sangue frio deixa frio e
//congelamento durarem o dobro nele.
public class EscamasDoChefe extends EnxertoDeChefe {

	public static final int ARMADURA = 3;
	public static final float FRIO = 2f;

	@Override
	public Class<? extends Enxerto> tecido() {
		return EscamasDeSerpente.class;
	}

	@Override
	public String folha() {
		return "sprites/qudgeon_chefe_tengu_escamas.png";
	}

	@Override
	public int armadura() {
		return Random.NormalIntRange( 0, ARMADURA );
	}

	@Override
	public float resistencia( Class efeito ) {
		if (Poison.class.isAssignableFrom( efeito )) return 0.5f;
		if (Chill.class.isAssignableFrom( efeito ) || Frost.class.isAssignableFrom( efeito )) return FRIO;
		return 1f;
	}

	@Override
	public String vantagem() {
		return Messages.get( this, "vantagem", ARMADURA );
	}

	@Override
	public String brecha() {
		return Messages.get( this, "brecha", Math.round( FRIO * 100 ) );
	}
}
