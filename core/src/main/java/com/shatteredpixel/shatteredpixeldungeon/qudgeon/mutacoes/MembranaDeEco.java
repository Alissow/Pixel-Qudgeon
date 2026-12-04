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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

//Membrana de Eco: revela o mapa num raio de 4 casas, inimigos te notam mais fácil.
public class MembranaDeEco extends Mutacao {

	public static final int RAIO = 4;
	public static final float FURTIVIDADE = -0.5f;

	public static float furtividade( Char ch ){
		return tem( ch, MembranaDeEco.class ) ? FURTIVIDADE : 0f;
	}

	//marca como mapeadas as casas em volta do herói, através de paredes,
	//sem achar portas secretas
	public static void ecoar( Hero hero ){
		if (!tem( hero, MembranaDeEco.class ) || Dungeon.level == null) return;
		Level level = Dungeon.level;
		int w = level.width();
		int cx = hero.pos % w;
		int cy = hero.pos / w;
		for (int y = Math.max( 0, cy - RAIO ); y <= Math.min( level.height() - 1, cy + RAIO ); y++) {
			for (int x = Math.max( 0, cx - RAIO ); x <= Math.min( w - 1, cx + RAIO ); x++) {
				int dx = x - cx, dy = y - cy;
				if (dx*dx + dy*dy > RAIO*RAIO + RAIO) continue;
				int cell = x + y * w;
				if (level.discoverable[cell]) {
					level.mapped[cell] = true;
				}
			}
		}
	}

	@Override
	public int icon() {
		return BuffIndicator.VERTIGO;
	}
}
