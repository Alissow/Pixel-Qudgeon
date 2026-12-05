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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CaudaDeEscorpiao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Yog-Dzewa: cauda de escorpião. A cada tantos turnos dispara um espinho que aleija no herói.
//Brecha: a cauda pica às cegas, e às vezes o espinho acerta um punho de Yog com o dobro de dano.
public class CaudaDoChefe extends EnxertoDeChefe {

	public static final int RECARGA = 9;
	public static final int ALCANCE = 8;
	public static final int DANO_MIN = 8;
	public static final int DANO_MAX = 14;
	public static final float ALEIJAR = 3f;
	public static final float ERRAR = 0.25f;

	private int contador = RECARGA;

	@Override
	public Class<? extends Enxerto> tecido() {
		return CaudaDeEscorpiao.class;
	}

	@Override
	public String folha() {
		return "sprites/qudgeon_chefe_yog_cauda.png";
	}

	private ArrayList<Mob> punhos(){
		ArrayList<Mob> result = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (m instanceof YogFist && m.isAlive()) result.add( m );
		}
		return result;
	}

	@Override
	public boolean act() {
		if (emLuta() && --contador <= 0) {
			Char heroi = Dungeon.hero;
			if (heroi.invisible <= 0 && Dungeon.level.heroFOV[target.pos]
					&& Dungeon.level.distance( target.pos, heroi.pos ) <= ALCANCE
					&& new Ballistica( target.pos, heroi.pos, Ballistica.PROJECTILE ).collisionPos == heroi.pos) {
				ArrayList<Mob> punhos = punhos();
				if (!punhos.isEmpty() && Random.Float() < ERRAR) {
					espinho( Random.element( punhos ), true );
				} else {
					espinho( heroi, false );
				}
				contador = RECARGA;
			}
		}
		spend( TICK );
		return true;
	}

	private void espinho( Char alvo, boolean errou ){
		if (target.sprite != null && target.sprite.parent != null && alvo.sprite != null) {
			((MissileSprite) target.sprite.parent.recycle( MissileSprite.class )).reset(
					target.sprite, alvo.pos, new CaudaDeEscorpiao.Espinho(), null );
		}
		Sample.INSTANCE.play( Assets.Sounds.ATK_SPIRITBOW, 1f, 1.2f );
		int dano = Random.NormalIntRange( DANO_MIN, DANO_MAX );
		if (errou) {
			dano *= 2;
			aviso( "errou" );
		}
		alvo.damage( dano, this );
		if (alvo.isAlive()) {
			Buff.prolong( alvo, Cripple.class, ALEIJAR );
		} else if (alvo == Dungeon.hero) {
			Dungeon.fail( target );
		}
	}

	@Override
	public String vantagem() {
		return Messages.get( this, "vantagem", RECARGA, DANO_MIN, DANO_MAX, (int) ALEIJAR );
	}

	@Override
	public String brecha() {
		return Messages.get( this, "brecha", Math.round( ERRAR * 100 ) );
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
