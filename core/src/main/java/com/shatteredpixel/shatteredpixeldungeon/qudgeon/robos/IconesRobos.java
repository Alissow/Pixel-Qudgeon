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

import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

//Atlas de ícones 16x16 dos robôs (interfaces/qudgeon_robos_icones.png), 8 por linha:
//módulos na ordem de ModuloRobo, retratos dos chassis e o encaixe vazio.
//Desenhado por tools/qudgeon/robos.py.
public class IconesRobos {

	public static final String ATLAS = "interfaces/qudgeon_robos_icones.png";
	public static final int TAMANHO = 16;

	public static final int MODULOS         = 0;
	public static final int FAISCA          = 8;
	public static final int ZELADOR         = 9;
	public static final int SENTINELA       = 10;
	public static final int ENCAIXE_VAZIO   = 11;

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
