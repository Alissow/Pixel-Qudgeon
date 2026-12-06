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

//Defeito Ossos Frágeis: recebe 15% a mais de dano.
public class OssosFrageis extends Mutacao {

	public static final float FATOR = 1.15f;

	{
		//neutro, não negativo: limpeza (poção, talento, magias do Clérigo, meditação do Monge) só tira
		//efeitos passageiros; um defeito é parte do genoma e não pode sumir nem ser barrado assim
		type = buffType.NEUTRAL;
	}

	@Override public Tipo tipo() { return Tipo.DEFEITO; }
	@Override public Parte parte() { return Parte.COSTAS; }
	@Override public int icone() { return IconesQudgeon.OSSOS_FRAGEIS; }

	public static float danoRecebido( Char ch ){
		return tem( ch, OssosFrageis.class ) ? FATOR : 1f;
	}
}
