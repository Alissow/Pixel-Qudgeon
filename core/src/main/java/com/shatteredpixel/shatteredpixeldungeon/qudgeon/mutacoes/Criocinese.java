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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//Criocinese (ativa): congela o alvo e esfria quem estiver em volta.
//Custo: sangue frio, anda 5% mais devagar.
public class Criocinese extends MutacaoAtiva {

	public static final float VELOCIDADE = 0.95f;

	@Override public Tipo tipo() { return Tipo.MENTAL; }
	@Override public Parte parte() { return Parte.MENTE; }
	@Override public int icone() { return IconesQudgeon.CRIOCINESE; }

	public static int danoMin( int nivel ){ return 1 + nivel; }
	public static int danoMax( int nivel ){ return 3 + 2 * nivel; }
	public static int frio( int nivel ){ return 2 + nivel; }

	@Override
	public int recargaTotal( int nivel ) {
		return 22 - 2 * nivel;
	}

	@Override
	public int alcance() {
		return 7;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ danoMin( nivel ), danoMax( nivel ), frio( nivel ) };
	}

	public static float velocidade( Char ch ){
		return tem( ch, Criocinese.class ) ? VELOCIDADE : 1f;
	}

	@Override
	protected boolean executar( final Hero hero, Integer alvo ) {
		final Char ch = alvoNaLinha( hero, alvo );
		if (!inimigo( hero, ch )) {
			GLog.w( Messages.get( this, "sem_alvo" ) );
			return false;
		}
		final int n = nivel;
		hero.busy();
		hero.sprite.zap( ch.pos );
		Sample.INSTANCE.play( Assets.Sounds.ZAP, 1f, 1.3f );
		MagicMissile.boltFromChar( hero.sprite.parent, MagicMissile.FROST, hero.sprite, ch.pos, new Callback() {
			@Override
			public void call() {
				ch.damage( Math.round( Random.NormalIntRange( danoMin( n ), danoMax( n ) ) * escala( hero ) ), Criocinese.this );
				if (ch.isAlive()) {
					Buff.affect( ch, Frost.class, Frost.DURATION );
				}
				for (int i : PathFinder.NEIGHBOURS8) {
					Char viz = Actor.findChar( ch.pos + i );
					if (inimigo( hero, viz )) {
						Buff.affect( viz, Chill.class, frio( n ) );
					}
					if (!Dungeon.level.solid[ch.pos + i]) {
						CellEmitter.get( ch.pos + i ).burst( SnowParticle.FACTORY, 4 );
					}
				}
				CellEmitter.get( ch.pos ).burst( SnowParticle.FACTORY, 16 );
				Onda.em( ch.pos, 0x88CCFF, 3f, 0.45f );
				Onda.em( ch.pos, 0xFFFFFF, 1.5f, 0.3f, 0.1f );
				Sample.INSTANCE.play( Assets.Sounds.SHATTER, 1f, 1.2f );
				GameScene.flash( 0x3388CCFF );
				hero.sprite.idle();
				gastarTurno( hero );
			}
		} );
		return true;
	}
}
