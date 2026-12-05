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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;

//Coração Duplo: +4 de vida máxima por nível; fome 20% mais rápida.
public class CoracaoDuplo extends Mutacao {

	public static final float FOME = 1.2f;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.ORGAOS; }
	@Override public int icone() { return IconesQudgeon.CORACAO_DUPLO; }

	public static int vida( int nivel ){
		return 4 * nivel;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ vida( nivel ) };
	}

	public static int vidaExtra( Char ch ){
		int n = nivel( ch, CoracaoDuplo.class );
		return n > 0 ? vida( n ) : 0;
	}

	public static float fome( Char ch ){
		return tem( ch, CoracaoDuplo.class ) ? FOME : 1f;
	}

	@Override
	protected void aoGanhar( Hero hero ) {
		hero.updateHT( true );
	}

	@Override
	protected void aoEvoluir( Hero hero ) {
		hero.updateHT( true );
	}
}
