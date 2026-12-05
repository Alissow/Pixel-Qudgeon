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

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CamadasDoCorpo;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;

//Fotossíntese: regenera vida 25%+25% por nível mais rápido; fome 25% mais rápida (o dobro no escuro).
public class Fotossintese extends Mutacao {

	public static final float FOME           = 1.25f;
	public static final float FOME_NO_ESCURO = 2f;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.PELE; }
	@Override public int icone() { return IconesQudgeon.FOTOSSINTESE; }

	@Override
	public int camada() {
		return CamadasDoCorpo.cabeca( target ) == CamadasDoCorpo.CABECA_HUMANA ? CamadasDoCorpo.BROTOS : -1;
	}

	public static int bonus( int nivel ){
		return 25 + 25 * nivel;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ bonus( nivel ) };
	}

	//divide o intervalo entre pontos de vida regenerados
	public static float regeneracao( Char ch ){
		int n = nivel( ch, Fotossintese.class );
		return n > 0 ? 1f + bonus( n ) / 100f : 1f;
	}

	//multiplica a fome ganha por turno
	public static float fome( Char ch ){
		if (!tem( ch, Fotossintese.class )) return 1f;
		return escuro() ? FOME_NO_ESCURO : FOME;
	}

	public static boolean escuro(){
		return Dungeon.isChallenged( Challenges.DARKNESS )
				|| (Dungeon.level != null && Dungeon.level.feeling == Level.Feeling.DARK);
	}
}
