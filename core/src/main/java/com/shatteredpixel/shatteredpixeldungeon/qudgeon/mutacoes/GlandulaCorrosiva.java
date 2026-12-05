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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.CorrosionParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

//Glândula Corrosiva (ativa): cospe um leque de ácido que corrói quem estiver na frente.
//Custo: o ácido no estômago faz a comida saciar 20% menos.
public class GlandulaCorrosiva extends MutacaoAtiva {

	public static final float SACIEDADE = 0.8f;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.ORGAOS; }
	@Override public int icone() { return IconesQudgeon.GLANDULA_CORROSIVA; }

	public static int distancia( int nivel ){ return 3 + nivel / 2; }
	public static int dano( int nivel ){ return 1 + nivel; }
	public static int duracao( int nivel ){ return 4 + nivel; }

	@Override
	public int recargaTotal( int nivel ) {
		return 25 - 2 * nivel;
	}

	@Override
	public int fomeUso() {
		return 25;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ distancia( nivel ), dano( nivel ), duracao( nivel ) };
	}

	public static float saciedade( Char ch ){
		return tem( ch, GlandulaCorrosiva.class ) ? SACIEDADE : 1f;
	}

	@Override
	protected boolean executar( final Hero hero, Integer alvo ) {
		final int n = nivel;
		Ballistica mira = new Ballistica( hero.pos, alvo, Ballistica.WONT_STOP );
		int dist = Math.min( mira.dist, distancia( n ) );
		final ConeAOE cone = new ConeAOE( mira, dist, 55 + 5 * n, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET );

		hero.busy();
		for (Ballistica raio : cone.outerRays) {
			((MagicMissile) hero.sprite.parent.recycle( MagicMissile.class )).reset(
					MagicMissile.CORROSION_CONE, hero.sprite, raio.path.get( raio.dist ), null );
		}
		hero.sprite.zap( alvo );
		Sample.INSTANCE.play( Assets.Sounds.GAS, 1f, 1.3f );
		GameScene.flash( 0x3366AA22 );

		MagicMissile.boltFromChar( hero.sprite.parent, MagicMissile.CORROSION_CONE, hero.sprite,
				cone.coreRay.path.get( Math.max( 1, dist * 2 / 3 ) ), new Callback() {
			@Override
			public void call() {
				int dano = Math.max( 1, Math.round( dano( n ) * escala( hero ) ) );
				for (int cell : cone.cells) {
					Char ch = Actor.findChar( cell );
					if (inimigo( hero, ch )) {
						Buff.affect( ch, Corrosion.class ).set( duracao( n ), dano, GlandulaCorrosiva.class );
						if (ch.sprite != null) ch.sprite.emitter().burst( CorrosionParticle.SPLASH, 6 );
					}
				}
				hero.sprite.idle();
				gastarTurno( hero );
			}
		} );
		return true;
	}
}
