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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//Módulos que se encaixam em qualquer chassi de robô, montados com sucata.
//Os efeitos ficam em Robo (e Robo.projetor para a armadura do herói).
public enum ModuloRobo {

	BLINDAGEM       ( 6 ),
	SERVOMOTORES    ( 6 ),
	BOBINA          ( 8 ),
	LANCA_CHAMAS    ( 8 ),
	PROJETOR        ( 10 ),
	SCANNER         ( 5 ),
	BATERIA         ( 7 ),
	AUTORREPARO     ( 9 );

	public final int custo;

	ModuloRobo( int custo ){
		this.custo = custo;
	}

	public String nome(){
		return Messages.get( ModuloRobo.class, name().toLowerCase() + "_nome" );
	}

	public String desc(){
		return Messages.get( ModuloRobo.class, name().toLowerCase() + "_desc" );
	}

	public int icone(){
		return IconesRobos.MODULOS + ordinal();
	}

	public static ModuloRobo porNome( String nome ){
		try {
			return ModuloRobo.valueOf( nome );
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
}
