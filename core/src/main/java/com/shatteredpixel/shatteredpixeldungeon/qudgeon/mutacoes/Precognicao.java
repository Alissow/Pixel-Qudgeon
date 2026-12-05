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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;

//Precognição: +8% de evasão por nível; regenera 20% mais devagar (as visões tiram o sono).
public class Precognicao extends Mutacao {

	public static final float REGENERACAO = 0.8f;

	@Override public Tipo tipo() { return Tipo.MENTAL; }
	@Override public Parte parte() { return Parte.MENTE; }
	@Override public int icone() { return IconesQudgeon.PRECOGNICAO; }

	public static int bonus( int nivel ){
		return 8 * nivel;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ bonus( nivel ) };
	}

	public static float evasao( Char ch ){
		int n = nivel( ch, Precognicao.class );
		return n > 0 ? 1f + bonus( n ) / 100f : 1f;
	}

	public static float regeneracao( Char ch ){
		return tem( ch, Precognicao.class ) ? REGENERACAO : 1f;
	}
}
