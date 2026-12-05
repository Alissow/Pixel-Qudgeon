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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.SonsQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Besouro-Couraça: besouro do tamanho de um cão que vive nas cavernas. Lento e quase sem brecha na carapaça.
//Quando leva um golpe forte, se fecha na carapaça por dois turnos e quase não sente dano.
//Deixa a amostra que vira a Carapaça de Besouro.
public class BesouroCouraca extends Mob {

	public static final int TURNOS_ENCOLHIDO = 2;
	public static final int FOLEGO = 8;

	{
		spriteClass = BesouroSprite.class;

		HP = HT = 45;
		defenseSkill = 8;
		baseSpeed = 0.5f;

		EXP = 8;
		maxLvl = 17;
	}

	//turnos que ainda fica fechado na carapaça
	private int encolhido = 0;
	//turnos até poder se fechar de novo
	private int folego = 0;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 6, 14 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 2, 9 );
	}

	public boolean encolhido(){
		return encolhido > 0;
	}

	@Override
	protected boolean act() {
		if (encolhido > 0) {
			encolhido--;
			if (encolhido == 0 && sprite != null) {
				sprite.idle();
			}
			spend( TICK );
			return true;
		}
		if (folego > 0) folego--;
		return super.act();
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (encolhido > 0) {
			dmg = Math.round( dmg / 3f );
		}
		super.damage( dmg, src );
		if (isAlive() && encolhido == 0 && folego == 0 && dmg >= HT / 5) {
			encolhido = TURNOS_ENCOLHIDO;
			folego = FOLEGO;
			if (sprite instanceof BesouroSprite) {
				((BesouroSprite) sprite).encolher();
				if (sprite.visible) {
					sprite.showStatus( CharSprite.WARNING, Messages.get( this, "encolheu" ) );
					Sample.INSTANCE.play( SonsQudgeon.CARAPACA );
				}
			}
		}
	}

	private static final String ENCOLHIDO = "encolhido";
	private static final String FOLEGO_KEY = "folego";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ENCOLHIDO, encolhido );
		bundle.put( FOLEGO_KEY, folego );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		encolhido = bundle.getInt( ENCOLHIDO );
		folego = bundle.getInt( FOLEGO_KEY );
	}
}
