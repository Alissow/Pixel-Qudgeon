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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//Pulso Telecinético (ativa): uma onda de força explode no alvo e arremessa quem estiver em volta.
//Custo: dores de cabeça, -10% de precisão.
public class PulsoTelecinetico extends MutacaoAtiva {

	public static final float PRECISAO = 0.9f;

	@Override public Tipo tipo() { return Tipo.MENTAL; }
	@Override public Parte parte() { return Parte.MENTE; }
	@Override public int icone() { return IconesQudgeon.PULSO; }

	public static int forca( int nivel ){ return 2 + nivel; }
	public static int danoMin( int nivel ){ return 1 + nivel; }
	public static int danoMax( int nivel ){ return 3 + 2 * nivel; }

	@Override
	public int recargaTotal( int nivel ) {
		return 18 - 2 * nivel;
	}

	@Override
	public int alcance() {
		return 6;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ danoMin( nivel ), danoMax( nivel ), forca( nivel ) };
	}

	public static float precisao( Char ch ){
		return tem( ch, PulsoTelecinetico.class ) ? PRECISAO : 1f;
	}

	@Override
	protected boolean executar( final Hero hero, Integer alvo ) {
		final Ballistica bolt = new Ballistica( hero.pos, alvo, Ballistica.MAGIC_BOLT );
		final int centro = bolt.collisionPos;
		final int n = nivel;

		hero.busy();
		hero.sprite.zap( centro );
		Sample.INSTANCE.play( Assets.Sounds.ZAP );
		MagicMissile.boltFromChar( hero.sprite.parent, MagicMissile.FORCE, hero.sprite, centro, new Callback() {
			@Override
			public void call() {
				//o próprio alvo é empurrado para longe do herói; os vizinhos, para longe do centro
				Char noCentro = Actor.findChar( centro );
				if (inimigo( hero, noCentro )) {
					empurrar( hero, noCentro, bolt.path.size() > bolt.dist + 1
							? new Ballistica( centro, bolt.path.get( bolt.dist + 1 ), Ballistica.MAGIC_BOLT )
							: new Ballistica( centro, centro + (centro - hero.pos), Ballistica.MAGIC_BOLT ), n );
				}
				for (int i : PathFinder.NEIGHBOURS8) {
					Char ch = Actor.findChar( centro + i );
					if (inimigo( hero, ch )) {
						empurrar( hero, ch, new Ballistica( ch.pos, ch.pos + i, Ballistica.MAGIC_BOLT ), n );
					}
				}
				WandOfBlastWave.BlastWave.blast( centro, 2.5f + 0.3f * n, 0xAACCFF );
				Onda.em( centro, 0x99BBFF, 3f + 0.4f * n, 0.4f );
				Onda.em( centro, 0xFFFFFF, 1.5f, 0.25f, 0.1f );
				Sample.INSTANCE.play( Assets.Sounds.BLAST, 1f, 1.2f );
				PixelScene.shake( 2 + 0.3f * n, 0.4f );
				hero.sprite.idle();
				gastarTurno( hero );
			}
		} );
		return true;
	}

	private void empurrar( Hero hero, Char ch, Ballistica trajetoria, int n ){
		int dano = Math.round( Random.NormalIntRange( danoMin( n ), danoMax( n ) ) * escala( hero ) );
		ch.damage( dano, this );
		if (ch.isAlive()) {
			WandOfBlastWave.throwChar( ch, trajetoria, forca( n ), true, true, this );
		}
	}
}
