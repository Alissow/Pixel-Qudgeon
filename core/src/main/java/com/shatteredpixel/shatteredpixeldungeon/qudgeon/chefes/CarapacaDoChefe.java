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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CarapacaDeBesouro;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.watabou.utils.Random;

//DM-300: carapaça de besouro soldada no casco. Mais armadura e golpes de longe pela metade do caminho;
//um golpe forte às vezes o faz se fechar na carapaça: fica parado (brecha para curar ou se posicionar),
//mas recebe metade do dano enquanto está fechado.
public class CarapacaDoChefe extends EnxertoDeChefe {

	public static final int ARMADURA = 4;
	public static final float DE_LONGE = 0.7f;
	public static final float ENCOLHER = 0.25f;
	public static final float FECHADO = 2f;

	@Override
	public Class<? extends Enxerto> tecido() {
		return CarapacaDeBesouro.class;
	}

	@Override
	public String folha() {
		return "sprites/qudgeon_chefe_dm300_carapaca.png";
	}

	@Override
	public int armadura() {
		return Random.NormalIntRange( 0, ARMADURA );
	}

	//um golpe é forte quando tira pelo menos 1/20 da vida máxima (15 no DM-300 normal)
	private int golpeForte(){
		return Math.max( 1, target.HT / 20 );
	}

	@Override
	public float danoDoGolpe( Char atacante, float dano ) {
		if (atacante != null && !Dungeon.level.adjacent( atacante.pos, target.pos )) {
			return dano * DE_LONGE;
		}
		return dano;
	}

	@Override
	public int danoTomado( int dano, Object src ) {
		if (target.buff( Fechado.class ) != null) return dano / 2;
		return dano;
	}

	@Override
	public void atingido( Char atacante, int dano ) {
		if (dano < golpeForte() || target.buff( Fechado.class ) != null) return;
		if (Random.Float() < ENCOLHER) {
			Buff.affect( target, Fechado.class, FECHADO );
			Buff.prolong( target, Paralysis.class, FECHADO );
			status( COR_STATUS, Messages.get( this, "fechou_status" ) );
			aviso( "fechou" );
		}
	}

	@Override
	public String vantagem() {
		return Messages.get( this, "vantagem", ARMADURA, Math.round( (1f - DE_LONGE) * 100 ) );
	}

	@Override
	public String brecha() {
		return Messages.get( this, "brecha", golpeForte(), Math.round( ENCOLHER * 100 ), (int) FECHADO );
	}

	//o DM-300 fechado na carapaça: recebe metade do dano
	public static class Fechado extends FlavourBuff {
		{
			type = buffType.NEUTRAL;
		}
	}
}
