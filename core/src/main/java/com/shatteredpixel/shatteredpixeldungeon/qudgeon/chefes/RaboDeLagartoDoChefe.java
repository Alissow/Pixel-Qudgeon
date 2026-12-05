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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.RaboDeLagarto;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Tengu: rabo de lagarto, do carcereiro das celas. Uma vez na luta, quando a vida cai abaixo de 1/4,
//o rabo se solta e o Tengu some por uns turnos. Às vezes o rabo cai antes da hora, e sem ele o Tengu
//perde o equilíbrio até o fim da luta.
public class RaboDeLagartoDoChefe extends EnxertoDeChefe {

	public static final float SUMIR = 2f;
	public static final float SUSTO = 0.05f;
	public static final float SEM_RABO = 0.8f;

	private boolean caiu = false;

	@Override
	public Class<? extends Enxerto> tecido() {
		return RaboDeLagarto.class;
	}

	@Override
	public String folha() {
		return "sprites/qudgeon_chefe_tengu_rabo.png";
	}

	@Override
	public boolean visivel() {
		return !caiu;
	}

	@Override
	public float evasao() {
		return caiu ? SEM_RABO : 1f;
	}

	@Override
	public int danoTomado( int dano, Object src ) {
		if (!caiu && dano > 0) {
			int depois = target.HP + target.shielding() - dano;
			if (depois > 0 && depois < target.HT / 4) {
				soltar( true );
			}
		}
		return dano;
	}

	@Override
	public void atingido( Char atacante, int dano ) {
		if (!caiu && dano > 0 && Random.Float() < SUSTO) {
			soltar( false );
		}
	}

	private void soltar( boolean sumir ){
		caiu = true;
		if (sumir) {
			Buff.affect( target, Invisibility.class, SUMIR );
			aviso( "soltou" );
		} else {
			aviso( "soltou_cedo" );
		}
		status( COR_STATUS, Messages.get( this, "rabo" ) );
		if (target.sprite != null && heroiVe()) {
			Splash.at( target.sprite.center(), 0x7A8A5A, 6 );
			Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH, 1f, 1.4f );
		}
	}

	@Override
	public String vantagem() {
		return Messages.get( this, "vantagem", (int) SUMIR );
	}

	@Override
	public String brecha() {
		return Messages.get( this, "brecha", Math.round( SUSTO * 100 ), Math.round( (1f - SEM_RABO) * 100 ) );
	}

	@Override
	protected String estado() {
		return caiu ? Messages.get( this, "sem_rabo" ) : null;
	}

	private static final String CAIU = "caiu";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CAIU, caiu );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		caiu = bundle.getBoolean( CAIU );
	}
}
