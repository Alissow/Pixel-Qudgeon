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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;

//Escamas de Serpente: armadura e metade do dano de veneno; mas o sangue frio faz o frio durar mais.
public class EscamasDeSerpente extends Enxerto {

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.PELE;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Snake.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.ESCAMAS;
	}

	@Override
	public String pele() {
		return "escamas";
	}

	public static float frio( int nivel ){
		return 1.5f + 0.5f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ nivel };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( frio( nivel ) * 100 ) };
	}

	public static int armadura( Char ch ){
		return nivel( ch, EscamasDeSerpente.class );
	}

	public static float resistencia( Char ch, Class efeito ){
		int n = nivel( ch, EscamasDeSerpente.class );
		if (n == 0) return 1f;
		if (Poison.class.isAssignableFrom( efeito )) return 0.5f;
		if (Chill.class.isAssignableFrom( efeito ) || Frost.class.isAssignableFrom( efeito )) return frio( n );
		return 1f;
	}
}
