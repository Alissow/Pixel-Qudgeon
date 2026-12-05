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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui;

import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

//Atlas de ícones 16x16 dos mods de arremesso, varinha e armadura (interfaces/qudgeon_mods.png), 8 por linha.
//Fica separado de IconesQudgeon para não disputar índices com outras partes do jogo.
//Desenhado por tools/qudgeon/mods.py. Os mods de arma corpo a corpo continuam em IconesQudgeon.MODS.
public class IconesMods {

	public static final String ATLAS = "interfaces/qudgeon_mods.png";
	public static final int TAMANHO = 16;

	//na ordem dos enums: PONTA_REFORCADA, CARRETEL, ESTILHACOS
	public static final int ARREMESSO = 0;
	//na ordem de ModVarinha
	public static final int VARINHA   = 3;
	//na ordem de ModArmadura
	public static final int ARMADURA  = 9;

	private static TextureFilm film;

	public static Image get( int indice ){
		Image img = new Image( ATLAS );
		if (film == null) {
			film = new TextureFilm( TextureCache.get( ATLAS ), TAMANHO, TAMANHO );
		}
		img.frame( film.get( indice ) );
		return img;
	}
}
