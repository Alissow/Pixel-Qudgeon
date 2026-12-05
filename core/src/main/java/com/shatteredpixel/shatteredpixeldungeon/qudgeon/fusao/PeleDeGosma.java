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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;

//Pele de Gosma: golpes fortes afundam na gosma e perdem parte do dano; mas fogo derrete a pele.
public class PeleDeGosma extends Enxerto {

	public static final int LIMITE = 8;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.PELE;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Slime.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.PELE_DE_GOSMA;
	}

	@Override
	public String pele() {
		return "gosma";
	}

	//quanto do dano acima do limite passa
	public static float excesso( int nivel ){
		return 0.6f - 0.1f * nivel;
	}

	public static float fogo( int nivel ){
		return 1.25f + 0.25f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ LIMITE, Math.round( (1f - excesso( nivel )) * 100 ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( (fogo( nivel ) - 1f) * 100 ) };
	}

	//dano recebido depois dos multiplicadores (Hero.damage)
	public static float limitar( Char ch, float dano ){
		int n = nivel( ch, PeleDeGosma.class );
		if (n == 0 || dano <= LIMITE) return dano;
		return LIMITE + (dano - LIMITE) * excesso( n );
	}

	public static float resistencia( Char ch, Class efeito ){
		int n = nivel( ch, PeleDeGosma.class );
		if (n == 0) return 1f;
		if (Burning.class.isAssignableFrom( efeito ) || Fire.class.isAssignableFrom( efeito )) return fogo( n );
		return 1f;
	}
}
