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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Acompanha o corpo enxertado: no estado Caótico a regeneração cai, e na Rejeição
//o corpo tenta expelir o enxerto mais novo de tempos em tempos.
//Morrer da rejeição (ou de arrancar um enxerto) conta como morte: credita os fragmentos e entra no ranking.
public class CargaQuimerica extends Buff implements Hero.Doom {

	public static final int INTERVALO_REJEICAO = 50;

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	private int contador = 0;

	@Override
	public boolean act() {
		if (Enxerto.doCorpo( target ).isEmpty()) {
			detach();
			return true;
		}

		if (Enxerto.estado( target ) == Enxerto.Estado.REJEICAO) {
			contador++;
			if (contador >= INTERVALO_REJEICAO) {
				contador = 0;
				rejeitar();
			}
		} else {
			contador = 0;
		}

		spend( TICK );
		return true;
	}

	private void rejeitar(){
		Enxerto novo = null;
		for (Enxerto e : Enxerto.doCorpo( target )) {
			if (novo == null || e.quando > novo.quando) novo = e;
		}
		if (novo == null) return;

		if (target.sprite != null) {
			Splash.at( target.sprite.center(), 0x9ef07a, 10 );
		}
		target.damage( Math.max( 1, target.HT / 10 ), this );
		if (Random.Float() < 0.25f) {
			GLog.n( Messages.get( this, "expeliu", novo.name() ) );
			novo.detach();
			if (target instanceof Hero) Enxerto.atualizarCorpo( (Hero) target );
		} else {
			GLog.w( Messages.get( this, "tremor" ) );
		}
	}

	//no estado Caótico ou pior, a regeneração natural cai 25%
	public static float regeneracao( Char ch ){
		if (ch == null || ch.buff( CargaQuimerica.class ) == null) return 1f;
		Enxerto.Estado e = Enxerto.estado( ch );
		return (e == Enxerto.Estado.CAOTICO || e == Enxerto.Estado.REJEICAO) ? 0.75f : 1f;
	}

	@Override
	public int icon() {
		return BuffIndicator.NONE;
	}

	//dano que não vem de golpe só encerra a cópia (Dungeon.fail) se a fonte for um Hero.Doom
	@Override
	public void onDeath() {
		Dungeon.fail( this );
		GLog.n( Messages.get( this, "ondeath" ) );
	}

	private static final String CONTADOR = "contador";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CONTADOR, contador );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		contador = bundle.getInt( CONTADOR );
	}
}
