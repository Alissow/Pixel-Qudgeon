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

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Sucata;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.Escavacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.Rachaduras;
import com.watabou.utils.Random;

//Cavidade Selada: um bolsão murado, sem porta, com coisas que alguém escondeu antes da Maré.
//Só se entra cavando ou explodindo. A parede onde seria a porta já está rachada (solta poeira).
public class CavidadeSelada extends SpecialRoom {

	@Override public int minWidth() { return 5; }
	@Override public int maxWidth() { return 7; }
	@Override public int minHeight() { return 5; }
	@Override public int maxHeight() { return 7; }

	@Override
	public void paint( Level level ) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_DECO );

		Door porta = entrance();
		porta.set( Door.Type.WALL );

		int n = 1 + (Random.Float() < 0.4f ? 1 : 0);
		for (int i = 0; i < n; i++) {
			soltar( level, Generator.random() );
		}
		if (Random.Float() < 0.6f) {
			soltar( level, new Sucata().quantity( Random.IntRange( 2, 4 ) ) );
		}

		//a dica: a parede da porta já começou a ceder
		int cell = level.pointToCell( porta );
		Blob.seed( cell, Math.round( Escavacao.resistencia( level, cell ) * 0.35f ), Rachaduras.class, level );
	}

	private void soltar( Level level, Item item ){
		int cell;
		int tentativas = 20;
		do {
			cell = level.pointToCell( random() );
		} while (level.heaps.get( cell ) != null && --tentativas > 0);
		level.drop( item, cell ).type = Heap.Type.HEAP;
	}
}
