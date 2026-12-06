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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.SeivaMutagenica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.BichoMutante;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

//Ninho Mutante: capim alto, ossos e bichos do andar dormindo, todos mutantes.
//No meio, a seiva que deformou o ninho.
public class NinhoMutante extends SpecialRoom {

	@Override public int minWidth() { return 6; }
	@Override public int minHeight() { return 6; }

	@Override
	public void paint( Level level ) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.HIGH_GRASS );
		for (int i = 0; i < (width() * height()) / 5; i++) {
			Painter.set( level, random(), Terrain.EMPTY_DECO );
		}

		Point c = center();
		int meio = level.pointToCell( c );
		Painter.set( level, c.x, c.y, Terrain.EMPTY_DECO );
		level.drop( new SeivaMutagenica(), meio ).type = Heap.Type.HEAP;

		entrance().set( Door.Type.REGULAR );

		int n = 2 + (Dungeon.depth >= 15 ? 1 : 0);
		for (int i = 0; i < n; i++) {
			Mob m = level.createMob();
			if (m == null) continue;
			int cell;
			int tentativas = 30;
			do {
				cell = level.pointToCell( random() );
			} while ((cell == meio || level.findMob( cell ) != null) && --tentativas > 0);
			if (tentativas <= 0) continue;
			m.pos = cell;
			m.state = m.SLEEPING;
			if (BichoMutante.podeMutar( m )) {
				BichoMutante.mutar( m, Dungeon.depth );
				if (Random.Int( 3 ) == 0) BichoMutante.mutar( m, Dungeon.depth );
			}
			level.mobs.add( m );
		}
	}
}
