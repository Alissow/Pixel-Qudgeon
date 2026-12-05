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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.CaoDeEsgoto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.HashSet;

//Cabeça de Cão: faro que sente inimigos através das paredes; às vezes late quando sente um inimigo novo.
public class CabecaDeCao extends Enxerto {

	//inimigos já sentidos, para latir só para os novos (não vai para o save: ao carregar, conta os que já estão à vista)
	private HashSet<Integer> sentidos = null;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.CABECA;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return CaoDeEsgoto.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.CABECA_DE_CAO;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.CABECA_CAO;
	}

	public static int alcance( int nivel ){
		return 2 + 2 * nivel;
	}

	public static float chanceLatido( int nivel ){
		return 0.20f + 0.05f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ alcance( nivel ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( chanceLatido( nivel ) * 100 ) };
	}

	//alcance do faro (visão de inimigos através das paredes)
	public static int faro( Char ch ){
		int n = nivel( ch, CabecaDeCao.class );
		return n == 0 ? 0 : alcance( n );
	}

	@Override
	public boolean act() {
		if (target instanceof Hero && target.isAlive()) {
			Hero hero = (Hero) target;
			HashSet<Integer> agora = new HashSet<>();
			boolean novo = false;
			for (Mob m : hero.getVisibleEnemies()) {
				agora.add( m.id() );
				if (sentidos != null && !sentidos.contains( m.id() )) novo = true;
			}
			if (novo && Random.Float() < chanceInstinto( chanceLatido( nivel ) )) {
				latir( hero );
			}
			sentidos = agora;
		}
		spend( TICK );
		return true;
	}

	private void latir( Hero hero ){
		GLog.w( Messages.get( this, "latiu" ) );
		if (hero.sprite != null) {
			hero.sprite.showStatus( CharSprite.WARNING, Messages.get( this, "au" ) );
		}
		Sample.INSTANCE.play( Assets.Sounds.CHALLENGE, 0.8f, 1.7f );
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.distance( hero.pos, m.pos ) <= 8) {
				m.beckon( hero.pos );
			}
		}
	}
}
