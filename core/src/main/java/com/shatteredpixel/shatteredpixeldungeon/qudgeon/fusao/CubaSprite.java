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
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

//Desenhado por tools/qudgeon/fusao.py: 4 quadros borbulhando e 1 vazio, 16x16.
public class CubaSprite extends MobSprite {

	public static final String FOLHA = "sprites/qudgeon_cuba.png";

	private Animation vazia;

	public CubaSprite() {
		super();

		texture( FOLHA );
		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 5, true );
		idle.frames( frames, 0, 1, 2, 3 );

		vazia = new Animation( 1, true );
		vazia.frames( frames, 4 );

		run = idle.clone();
		attack = idle.clone();
		die = vazia.clone();

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof CubaDeEnxerto && ((CubaDeEnxerto) ch).usada) {
			play( vazia );
		}
	}

	@Override
	public void idle() {
		if (ch instanceof CubaDeEnxerto && ((CubaDeEnxerto) ch).usada) {
			play( vazia );
		} else {
			super.idle();
		}
	}

	public void esvaziar(){
		play( vazia );
	}
}
