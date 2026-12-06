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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.salas;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

//Fonte Mutagênica: um poço onde a seiva da Maré brota pura, cercado de musgo e poças.
//Beber muda o corpo ao acaso (AguaMutagenica): mutação, defeito ou um alívio raro.
public class FonteMutagenica extends SpecialRoom {

	@Override
	public void paint( Level level ) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY );

		for (int i = 0; i < (width() * height()) / 6; i++) {
			Point p = random();
			if (Random.Int( 2 ) == 0) {
				Painter.set( level, p, Terrain.GRASS );
			} else {
				Painter.set( level, p, Terrain.WATER );
			}
		}

		Point c = center();
		Painter.set( level, c.x, c.y, Terrain.WELL );
		WellWater.seed( c.x + level.width() * c.y, 1, AguaMutagenica.class, level );

		entrance().set( Door.Type.REGULAR );
	}
}
