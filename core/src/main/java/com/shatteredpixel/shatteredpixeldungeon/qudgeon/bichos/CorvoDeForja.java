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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Corvo-de-Forja: corvo preto de fuligem que vive nas chaminés da cidade dos anões. Voa rápido e
//rouba ouro: depois de bicar e pegar umas moedas, foge com elas. Matá-lo devolve o ouro.
//Deixa a amostra que vira os Olhos de Corvo.
public class CorvoDeForja extends Mob {

	{
		spriteClass = CorvoSprite.class;

		HP = HT = 40;
		defenseSkill = 28;
		baseSpeed = 2f;
		flying = true;

		EXP = 10;
		maxLvl = 22;

		FLEEING = new Fugindo();
	}

	//ouro roubado que ele carrega
	private int ouro = 0;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 8, 15 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 28;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange( 0, 4 );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (ouro == 0 && enemy instanceof Hero && Dungeon.gold > 0 && Random.Int( 2 ) == 0) {
			ouro = Math.min( Dungeon.gold, Random.IntRange( 20, 40 ) + 2 * Dungeon.depth );
			Dungeon.gold -= ouro;
			//o ouro volta quando o corvo morre e não deve contar duas vezes na pontuação
			Statistics.goldCollected = Math.max( 0, Statistics.goldCollected - ouro );
			GLog.w( Messages.get( this, "roubou", ouro ) );
			if (sprite != null) {
				sprite.showStatus( CharSprite.NEGATIVE, Messages.get( this, "roubou_status" ) );
			}
			Sample.INSTANCE.play( Assets.Sounds.GOLD, 1f, 1.3f );
			state = FLEEING;
		}
		return damage;
	}

	@Override
	public void die( Object cause ) {
		flying = false;
		super.die( cause );
		if (ouro > 0) {
			Dungeon.level.drop( new Gold( ouro ), pos ).sprite.drop();
			ouro = 0;
		}
	}

	@Override
	public String description() {
		String d = super.description();
		if (ouro > 0) d += "\n\n" + Messages.get( this, "carregando", ouro );
		return d;
	}

	//longe da vista, o corvo se acalma e volta a rondar com as moedas
	private class Fugindo extends Fleeing {
		@Override
		protected void escaped() {
			state = WANDERING;
		}
	}

	private static final String OURO = "ouro";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( OURO, ouro );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		ouro = bundle.getInt( OURO );
	}
}
