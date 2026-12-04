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
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

//Olhos de Brasa: vê inimigos através das paredes a até 3 casas, enxerga 2 casas a menos.
public class OlhosDeBrasa extends Mutacao {

	public static final int ALCANCE_TERMICO = 3;
	public static final int VISAO_PERDIDA = 2;

	//alcance em que inimigos aparecem através de paredes (0 = sem efeito)
	public static int alcanceTermico( Char ch ){
		return tem( ch, OlhosDeBrasa.class ) ? ALCANCE_TERMICO : 0;
	}

	public static float visao( Char ch, float visao ){
		if (!tem( ch, OlhosDeBrasa.class )) return visao;
		return Math.max( 1, visao - VISAO_PERDIDA );
	}

	@Override
	public int icon() {
		return BuffIndicator.FORESIGHT;
	}
}
