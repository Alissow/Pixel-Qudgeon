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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CouroDeSalamandra;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.watabou.utils.Random;

//Rei dos Anões: couro de salamandra-de-forja. Imune a queimadura e os golpes incendeiam; na água ou com frio
//a brasa apaga, e ele bate com metade da força e para de incendiar.
public class CouroDoChefe extends EnxertoDeChefe {

	public static final float INCENDIAR = 0.20f;
	public static final float APAGADO = 0.5f;

	{
		immunities.add( Burning.class );
	}

	@Override
	public Class<? extends Enxerto> tecido() {
		return CouroDeSalamandra.class;
	}

	@Override
	public String folha() {
		return "sprites/qudgeon_chefe_rei_couro.png";
	}

	public boolean apagado(){
		return target != null && target.pos >= 0 && target.pos < Dungeon.level.length()
				&& ((Dungeon.level.water[target.pos] && !target.flying)
				|| target.buff( Chill.class ) != null || target.buff( Frost.class ) != null);
	}

	@Override
	public float danoCausado( Char alvo, float dano ) {
		return apagado() ? dano * APAGADO : dano;
	}

	@Override
	public void acertou( Char alvo, int dano ) {
		if (alvo == null || !alvo.isAlive() || apagado()) return;
		if (Dungeon.level.water[alvo.pos]) return;
		if (Random.Float() < INCENDIAR) {
			Buff.affect( alvo, Burning.class ).reignite( alvo );
		}
	}

	@Override
	public String vantagem() {
		return Messages.get( this, "vantagem", Math.round( INCENDIAR * 100 ) );
	}

	@Override
	public String brecha() {
		return Messages.get( this, "brecha", Math.round( (1f - APAGADO) * 100 ) );
	}

	@Override
	protected String estado() {
		return apagado() ? Messages.get( this, "apagado_agora" ) : null;
	}
}
