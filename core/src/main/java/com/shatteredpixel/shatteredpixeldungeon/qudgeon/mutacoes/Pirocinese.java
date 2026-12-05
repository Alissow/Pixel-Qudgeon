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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//Pirocinese (ativa): uma bola de fogo mental explode no alvo; a partir do nível 3 a explosão
//pega as casas em volta. Custo: o corpo quente faz o fogo te ferir 50% mais.
public class Pirocinese extends MutacaoAtiva {

	public static final float VULNERABILIDADE = 1.5f;

	@Override public Tipo tipo() { return Tipo.MENTAL; }
	@Override public Parte parte() { return Parte.MENTE; }
	@Override public int icone() { return IconesQudgeon.PIROCINESE; }

	public static int danoMin( int nivel ){ return 2 + nivel; }
	public static int danoMax( int nivel ){ return 5 + 2 * nivel; }

	@Override
	public int recargaTotal( int nivel ) {
		return 24 - 2 * nivel;
	}

	@Override
	public int fomeUso() {
		return 25;
	}

	@Override
	public int alcance() {
		return 7;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ danoMin( nivel ), danoMax( nivel ) };
	}

	@Override
	protected Object[] argsCusto() {
		return new Object[]{ Math.round( (VULNERABILIDADE - 1) * 100 ) };
	}

	public static float vulnerabilidade( Char ch, Object src ){
		return tem( ch, Pirocinese.class ) && (src instanceof Burning || src instanceof Fire)
				? VULNERABILIDADE : 1f;
	}

	@Override
	protected boolean executar( final Hero hero, Integer alvo ) {
		final int centro = new Ballistica( hero.pos, alvo, Ballistica.MAGIC_BOLT ).collisionPos;
		final int n = nivel;
		hero.busy();
		hero.sprite.zap( centro );
		Sample.INSTANCE.play( Assets.Sounds.ZAP, 1f, 0.8f );
		MagicMissile.boltFromChar( hero.sprite.parent, MagicMissile.FIRE, hero.sprite, centro, new Callback() {
			@Override
			public void call() {
				explodir( hero, centro );
				if (n >= 3) {
					for (int i : PathFinder.NEIGHBOURS8) {
						int cell = centro + i;
						if (cell != hero.pos && !Dungeon.level.solid[cell]) explodir( hero, cell );
					}
				}
				CellEmitter.center( centro ).burst( BlastParticle.FACTORY, 20 + 4 * n );
				CellEmitter.get( centro ).burst( FlameParticle.FACTORY, 16 );
				Onda.em( centro, 0xFF8822, n >= 3 ? 4f : 2.5f, 0.4f );
				Onda.em( centro, 0xFFEE88, 1.5f, 0.25f, 0.08f );
				Sample.INSTANCE.play( Assets.Sounds.BLAST, 1f, 0.9f );
				Sample.INSTANCE.play( Assets.Sounds.BURNING );
				GameScene.flash( 0x44FF6600 );
				PixelScene.shake( 2 + 0.3f * n, 0.4f );
				hero.sprite.idle();
				gastarTurno( hero );
			}
		} );
		return true;
	}

	private void explodir( Hero hero, int cell ){
		Char ch = Actor.findChar( cell );
		if (ch != null && ch != hero) {
			ch.damage( Math.round( Random.NormalIntRange( danoMin( nivel ), danoMax( nivel ) ) * escala( hero ) ), this );
			if (ch.isAlive()) Buff.affect( ch, Burning.class ).reignite( ch );
		}
		if (!Dungeon.level.water[cell]) {
			GameScene.add( Blob.seed( cell, 3 + nivel, Fire.class ) );
		}
	}
}
