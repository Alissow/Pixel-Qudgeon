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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

//Pernas de Mola (ativa): salta até 2+nível casas e o impacto atordoa quem estiver em volta.
//Custo: pernas longas e desajeitadas, -10% de evasão.
public class PernasDeMola extends MutacaoAtiva {

	public static final float EVASAO = 0.9f;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.PERNAS; }
	@Override public int icone() { return IconesQudgeon.PERNAS_DE_MOLA; }

	public static int distancia( int nivel ){ return 2 + nivel; }
	public static int atordoamento( int nivel ){ return 1 + nivel / 2; }

	@Override
	public int recargaTotal( int nivel ) {
		return 22 - 2 * nivel;
	}

	@Override
	public int fomeUso() {
		return 15;
	}

	@Override
	public int alcance() {
		return distancia( nivel );
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ distancia( nivel ), atordoamento( nivel ) };
	}

	public static float evasao( Char ch ){
		return tem( ch, PernasDeMola.class ) ? EVASAO : 1f;
	}

	@Override
	protected boolean executar( final Hero hero, Integer alvo ) {
		if (hero.rooted) {
			PixelScene.shake( 1, 0.5f );
			return false;
		}

		Ballistica rota = new Ballistica( hero.pos, alvo, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID );
		int cell = rota.collisionPos;
		int volta = rota.dist - 1;
		while (Actor.findChar( cell ) != null && cell != hero.pos && volta >= 0) {
			cell = rota.path.get( volta-- );
		}
		if (cell == hero.pos) return false;

		final int destino = cell;
		final int n = nivel;
		hero.busy();
		Sample.INSTANCE.play( Assets.Sounds.PUFF, 1f, 1.4f );
		CellEmitter.bottom( hero.pos ).burst( Speck.factory( Speck.DUST ), 6 );
		hero.sprite.jump( hero.pos, destino, 18 + 4 * n, 0.25f + 0.04f * n, new Callback() {
			@Override
			public void call() {
				hero.move( destino );
				Dungeon.level.occupyCell( hero );
				Dungeon.observe();
				GameScene.updateFog();

				for (int i : PathFinder.NEIGHBOURS8) {
					Char ch = Actor.findChar( hero.pos + i );
					if (inimigo( hero, ch )) {
						Buff.prolong( ch, Paralysis.class, atordoamento( n ) );
						Ballistica empurrao = new Ballistica( ch.pos, ch.pos + i, Ballistica.MAGIC_BOLT );
						WandOfBlastWave.throwChar( ch, empurrao, 1, true, false, PernasDeMola.this );
					}
				}

				CellEmitter.get( hero.pos ).burst( EarthParticle.FACTORY, 10 + 2 * n );
				CellEmitter.bottom( hero.pos ).burst( Speck.factory( Speck.DUST ), 10 );
				WandOfBlastWave.BlastWave.blast( hero.pos, 2 + n * 0.4f );
				Onda.em( hero.pos, 0xC8A060, 2.5f + n * 0.3f, 0.35f );
				Sample.INSTANCE.play( Assets.Sounds.ROCKS, 1f, 0.9f );
				PixelScene.shake( 2 + n * 0.3f, 0.4f );
				gastarTurno( hero );
			}
		} );
		return true;
	}
}
