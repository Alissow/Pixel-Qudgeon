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
import com.watabou.utils.Random;

//Pele de Casca: +1 a 3 de armadura em todo golpe recebido, -10% de velocidade.
public class PeleDeCasca extends Mutacao {

	public static final float VELOCIDADE = 0.9f;

	//somado à rolagem de armadura do herói
	public static int armaduraExtra( Char ch ){
		return tem( ch, PeleDeCasca.class ) ? Random.NormalIntRange( 1, 3 ) : 0;
	}

	public static float velocidade( Char ch ){
		return tem( ch, PeleDeCasca.class ) ? VELOCIDADE : 1f;
	}

	@Override
	public int icon() {
		return BuffIndicator.BARKSKIN;
	}
}
