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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

//Rabo de Rato: mais esquiva, e foge rápido quando está mal; mas com pouca vida pode travar de medo.
public class RaboDeRato extends Enxerto {

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.COSTAS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Rat.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.RABO_DE_RATO;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.RABO_RATO;
	}

	public static float esquiva( int nivel ){
		return 0.05f + 0.05f * nivel;
	}

	public static float pressa( int nivel ){
		return 0.20f + 0.05f * nivel;
	}

	public static float chanceMedo( int nivel ){
		return 0.25f + 0.05f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ Math.round( esquiva( nivel ) * 100 ), Math.round( pressa( nivel ) * 100 ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( chanceMedo( nivel ) * 100 ) };
	}

	public static float evasao( Char ch ){
		int n = nivel( ch, RaboDeRato.class );
		return n == 0 ? 1f : 1f + esquiva( n );
	}

	public static float velocidade( Char ch ){
		int n = nivel( ch, RaboDeRato.class );
		if (n == 0 || ch.HP * 3 >= ch.HT) return 1f;
		return 1f + pressa( n );
	}

	//quando leva um golpe com pouca vida, pode travar de medo por um turno
	public static void covardia( Hero hero, Char atacante, int dano ){
		RaboDeRato r = hero.buff( RaboDeRato.class );
		if (r == null || atacante == null) return;
		if ((hero.HP - dano) * 4 >= hero.HT) return;
		if (Random.Float() < r.chanceInstinto( chanceMedo( r.nivel ) )) {
			Buff.prolong( hero, Paralysis.class, 1f );
			GLog.w( Messages.get( RaboDeRato.class, "medo" ) );
			if (hero.sprite != null) {
				hero.sprite.showStatus( CharSprite.WARNING, Messages.get( RaboDeRato.class, "medo_status" ) );
			}
		}
	}
}
