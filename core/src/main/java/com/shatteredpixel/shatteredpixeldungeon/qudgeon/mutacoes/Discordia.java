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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

//Discórdia (ativa): enche a mente de um inimigo de fúria e ele ataca quem estiver perto por 4+2*nível turnos.
//Custo: a mente dividida te distrai, -10% de evasão.
public class Discordia extends MutacaoAtiva {

	public static final float EVASAO = 0.9f;

	@Override public Tipo tipo() { return Tipo.MENTAL; }
	@Override public Parte parte() { return Parte.MENTE; }
	@Override public int icone() { return IconesQudgeon.DISCORDIA; }

	public static int duracao( int nivel ){ return 4 + 2 * nivel; }

	@Override
	public int recargaTotal( int nivel ) {
		return 30 - 3 * nivel;
	}

	@Override
	public int alcance() {
		return 7;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ duracao( nivel ) };
	}

	public static float evasao( Char ch ){
		return tem( ch, Discordia.class ) ? EVASAO : 1f;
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
		Sample.INSTANCE.play( Assets.Sounds.CHARMS, 1f, 0.8f );
		MagicMissile.boltFromChar( hero.sprite.parent, MagicMissile.SHADOW, hero.sprite, ch.pos, new Callback() {
			@Override
			public void call() {
				float dur = duracao( n );
				if (ch.properties().contains( Char.Property.BOSS )) dur /= 2f;
				Buff.prolong( ch, Amok.class, dur );
				if (ch.sprite != null) {
					ch.sprite.emitter().burst( ShadowParticle.UP, 12 );
					ch.sprite.emitter().burst( Speck.factory( Speck.CONFUSION ), 4 );
					new Flare( 5, 16 ).color( 0xAA44FF, true ).show( ch.sprite, 0.8f );
				}
				Onda.em( ch.pos, 0x9944DD, 2f, 0.35f );
				Sample.INSTANCE.play( Assets.Sounds.DEBUFF, 1f, Random.Float( 0.9f, 1.1f ) );
				hero.sprite.idle();
				gastarTurno( hero );
			}
		} );
		return true;
	}
}
