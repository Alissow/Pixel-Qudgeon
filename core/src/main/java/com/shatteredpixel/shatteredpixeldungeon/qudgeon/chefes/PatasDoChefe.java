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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.PatasDeAranha;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;

//DM-300: patas de aranha tecelã presas nas laterais. Teias não o prendem, e quem o acerta de perto às vezes
//fica preso numa teia. Brecha: quando o herói chega ao lado, as patas às vezes se encolhem e ele trava um turno.
public class PatasDoChefe extends EnxertoDeChefe {

	public static final float TEIA = 0.20f;
	public static final float FINGIR = 0.20f;

	{
		immunities.add( Web.class );
	}

	private boolean heroiAoLado = false;

	@Override
	public Class<? extends Enxerto> tecido() {
		return PatasDeAranha.class;
	}

	@Override
	public String folha() {
		return "sprites/qudgeon_chefe_dm300_patas.png";
	}

	@Override
	public void atingido( Char atacante, int dano ) {
		if (atacante == null || !atacante.isAlive()) return;
		if (!Dungeon.level.adjacent( atacante.pos, target.pos )) return;
		if (Random.Float() < TEIA) {
			GameScene.add( Blob.seed( atacante.pos, 20, Web.class ) );
			aviso( "teia", atacante.name() );
		}
	}

	@Override
	public boolean act() {
		if (emLuta()) {
			boolean agora = Dungeon.level.adjacent( Dungeon.hero.pos, target.pos );
			if (agora && !heroiAoLado && target.buff( Paralysis.class ) == null && Random.Float() < FINGIR) {
				Buff.prolong( target, Paralysis.class, 1f );
				status( COR_STATUS, Messages.get( this, "fingiu_status" ) );
				aviso( "fingiu" );
			}
			heroiAoLado = agora;
		}
		spend( TICK );
		return true;
	}

	@Override
	public String vantagem() {
		return Messages.get( this, "vantagem", Math.round( TEIA * 100 ) );
	}

	@Override
	public String brecha() {
		return Messages.get( this, "brecha", Math.round( FINGIR * 100 ) );
	}
}
