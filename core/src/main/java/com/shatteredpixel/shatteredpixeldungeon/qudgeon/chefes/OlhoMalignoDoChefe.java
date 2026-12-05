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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.OlhoMaligno;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Yog-Dzewa: olhos malignos costurados na esclera. De tempos em tempos um deles mira uma casa (marcada no
//chão) e no turno seguinte dispara um raio que atravessa a sala. Brecha: o olho enxertado não reconhece os
//punhos de Yog, e o raio que passa por um punho causa o dobro nele.
public class OlhoMalignoDoChefe extends EnxertoDeChefe {

	public static final int RECARGA = 12;
	public static final int DANO_MIN = 10;
	public static final int DANO_MAX = 18;

	private int contador = RECARGA;
	private int mira = -1;

	@Override
	public Class<? extends Enxerto> tecido() {
		return OlhoMaligno.class;
	}

	@Override
	public String folha() {
		return "sprites/qudgeon_chefe_yog_olhos.png";
	}

	@Override
	public boolean act() {
		if (emLuta()) {
			if (mira >= 0) {
				disparar( mira );
				mira = -1;
				contador = RECARGA;
			} else if (--contador <= 0 && Dungeon.level.heroFOV[target.pos] && Dungeon.hero.invisible <= 0) {
				mira = Dungeon.hero.pos;
				GameScene.targetedCell( mira, 1f );
				Dungeon.hero.interrupt();
				status( COR_STATUS, Messages.get( this, "mira_status" ) );
				aviso( "mira" );
			}
		} else {
			mira = -1;
		}
		spend( TICK );
		return true;
	}

	private void disparar( int cel ){
		Ballistica raio = new Ballistica( target.pos, cel, Ballistica.STOP_SOLID );
		if (target.sprite != null && target.sprite.parent != null) {
			target.sprite.parent.add( new Beam.DeathRay( target.sprite.center(),
					DungeonTilemap.raisedTileCenterToWorld( raio.collisionPos ) ) );
		}
		Sample.INSTANCE.play( Assets.Sounds.RAY );
		for (int c : raio.subPath( 1, raio.dist )) {
			Char ch = Actor.findChar( c );
			if (ch == null || ch == target) continue;
			int dano = Random.NormalIntRange( DANO_MIN, DANO_MAX );
			if (ch instanceof YogFist) {
				dano *= 2;
				if (Dungeon.level.heroFOV[c]) aviso( "queimou_punho" );
			} else if (ch.alignment == target.alignment) {
				continue;
			}
			ch.damage( dano, new Eye.DeathGaze() );
			if (ch.sprite != null && Dungeon.level.heroFOV[c]) {
				ch.sprite.flash();
				CellEmitter.center( c ).burst( PurpleParticle.BURST, Random.IntRange( 1, 2 ) );
			}
			if (ch == Dungeon.hero && !ch.isAlive()) {
				Dungeon.fail( target );
			}
		}
	}

	@Override
	public String vantagem() {
		return Messages.get( this, "vantagem", RECARGA, DANO_MIN, DANO_MAX );
	}

	@Override
	public String brecha() {
		return Messages.get( this, "brecha" );
	}

	@Override
	protected String estado() {
		return mira >= 0 ? Messages.get( this, "mirando" ) : null;
	}

	private static final String CONTADOR = "contador";
	private static final String MIRA = "mira";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CONTADOR, contador );
		bundle.put( MIRA, mira );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		contador = bundle.getInt( CONTADOR );
		mira = bundle.contains( MIRA ) ? bundle.getInt( MIRA ) : -1;
	}
}
