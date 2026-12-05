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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.RaboDeRato;
import com.watabou.utils.Random;

//Goo: rabo de rato. Mais esquiva; com pouca vida, os golpes recebidos às vezes o travam de medo.
public class RaboDeRatoDoChefe extends EnxertoDeChefe {

	public static final float ESQUIVA = 1.15f;
	public static final float MEDO = 0.30f;

	@Override
	public Class<? extends Enxerto> tecido() {
		return RaboDeRato.class;
	}

	@Override
	public String folha() {
		return "sprites/qudgeon_chefe_goo_rabo.png";
	}

	@Override
	public float evasao() {
		return ESQUIVA;
	}

	@Override
	public void atingido( Char atacante, int dano ) {
		if (dano <= 0 || target.HP >= target.HT / 4) return;
		if (target.buff( Paralysis.class ) == null && Random.Float() < MEDO) {
			Buff.prolong( target, Paralysis.class, 1f );
			status( COR_STATUS, Messages.get( this, "medo" ) );
			aviso( "travou" );
		}
	}

	@Override
	public String vantagem() {
		return Messages.get( this, "vantagem", Math.round( (ESQUIVA - 1f) * 100 ) );
	}

	@Override
	public String brecha() {
		return Messages.get( this, "brecha", Math.round( MEDO * 100 ) );
	}
}
