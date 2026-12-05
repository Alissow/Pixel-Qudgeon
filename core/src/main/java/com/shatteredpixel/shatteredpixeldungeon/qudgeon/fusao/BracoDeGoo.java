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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.HashSet;

//Braço de Goo (raro, do chefe do esgoto): um braço de gosma negra. Os golpes às vezes cobrem o alvo de gosma
//ácida, e o poder Inflar deixa o próximo golpe muito mais forte, como o golpe inflado do Goo.
//Instinto: quando um inimigo chega ao lado, o braço às vezes incha sozinho; você perde o turno, mas o golpe
//inflado fica pronto.
public class BracoDeGoo extends Enxerto {

	private HashSet<Integer> aoLado;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.BRACOS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Goo.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.BRACO_DE_GOO;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.BRACO_GOO;
	}

	@Override
	public boolean raro() {
		return true;
	}

	@Override
	public int cargaPorNivel() {
		return 2;
	}

	@Override
	public Class<? extends MutacaoAtiva> poder() {
		return Inflar.class;
	}

	public static float chanceGosma( int nivel ){
		return 0.20f + 0.05f * nivel;
	}

	public static float multiplicador( int nivel ){
		return 1.5f + 0.5f * nivel;
	}

	public static float chanceInchar( int nivel ){
		return 0.08f + 0.02f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ Math.round( chanceGosma( nivel ) * 100 ), Inflar.texto( nivel ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( chanceInchar( nivel ) * 100 ) };
	}

	//golpe corpo a corpo do herói que acertou (Hero.attackProc)
	public static int atacou( Hero hero, Char alvo, int dano ){
		BracoDeGoo b = hero.buff( BracoDeGoo.class );
		if (b == null) return dano;
		Inflado inflado = hero.buff( Inflado.class );
		if (inflado != null) {
			dano = Math.round( dano * multiplicador( b.nivel ) );
			inflado.detach();
			PixelScene.shake( 3, 0.2f );
			if (alvo.sprite != null) alvo.sprite.burst( 0x000000, 8 );
		}
		if (alvo.isAlive() && Random.Float() < chanceGosma( b.nivel )) {
			Buff.affect( alvo, Ooze.class ).set( Ooze.DURATION );
			if (alvo.sprite != null) alvo.sprite.burst( 0x000000, 5 );
		}
		return dano;
	}

	@Override
	public boolean act() {
		if (target instanceof Hero && target.isAlive()) {
			Hero hero = (Hero) target;
			HashSet<Integer> agora = new HashSet<>();
			boolean novo = false;
			for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.adjacent( hero.pos, m.pos )) {
					agora.add( m.id() );
					if (aoLado != null && !aoLado.contains( m.id() )) novo = true;
				}
			}
			if (novo && hero.buff( Paralysis.class ) == null && hero.buff( Inflado.class ) == null
					&& Random.Float() < chanceInstinto( chanceInchar( nivel ) )) {
				Buff.prolong( hero, Paralysis.class, 1f );
				Buff.affect( hero, Inflado.class, Inflado.DURACAO );
				GLog.w( Messages.get( this, "inchou" ) );
				if (hero.sprite != null) {
					hero.sprite.showStatus( CharSprite.WARNING, Messages.get( this, "inchou_status" ) );
				}
			}
			aoLado = agora;
		}
		spend( TICK );
		return true;
	}

	//o braço inflado: o próximo golpe corpo a corpo sai muito mais forte
	public static class Inflado extends FlavourBuff {

		public static final float DURACAO = 5f;

		{
			type = buffType.POSITIVE;
			announced = true;
		}

		@Override
		public int icon() {
			return BuffIndicator.FURY;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight( 0x404040 );
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, (DURACAO - visualcooldown()) / DURACAO );
		}

		@Override
		public String name() {
			return Messages.get( this, "name" );
		}

		@Override
		public String desc() {
			int n = Enxerto.nivel( target, BracoDeGoo.class );
			return Messages.get( this, "desc", Inflar.texto( Math.max( 1, n ) ), dispTurns() );
		}
	}
}
