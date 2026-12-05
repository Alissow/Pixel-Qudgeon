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
package com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos;

import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

//Desenhado por tools/qudgeon/fusao.py: 12 quadros de 16x10 (mesmo corpo do lagarto, com manchas de brasa).
public class SalamandraSprite extends MobSprite {

	public static final String FOLHA = "sprites/qudgeon_salamandra.png";

	public SalamandraSprite() {
		super();

		texture( FOLHA );
		TextureFilm frames = new TextureFilm( texture, 16, 10 );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 0, 1, 0, 1, 0 );

		run = new Animation( 12, true );
		run.frames( frames, 2, 3, 4, 5 );

		attack = new Animation( 14, false );
		attack.frames( frames, 6, 7, 8, 0 );

		die = new Animation( 10, false );
		die.frames( frames, 9, 10, 11 );

		play( idle );
	}

	@Override
	public int blood() {
		return 0xFFF08A20;
	}
}
