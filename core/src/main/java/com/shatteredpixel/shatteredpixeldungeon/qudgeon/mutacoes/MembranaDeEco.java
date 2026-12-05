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

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CamadasDoCorpo;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;

//Membrana de Eco: revela o mapa num raio de 3+nível casas; inimigos te notam mais fácil.
public class MembranaDeEco extends Mutacao {

	public static final float FURTIVIDADE = -0.5f;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.CABECA; }
	@Override public int icone() { return IconesQudgeon.MEMBRANA_DE_ECO; }

	@Override
	public int camada() {
		//numa cabeça enxertada a orelha é a do bicho
		return CamadasDoCorpo.cabeca( target ) == CamadasDoCorpo.CABECA_HUMANA ? CamadasDoCorpo.ECO : -1;
	}

	public static int raio( int nivel ){
		return 3 + nivel;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ raio( nivel ) };
	}

	public static float furtividade( Char ch ){
		return tem( ch, MembranaDeEco.class ) ? FURTIVIDADE : 0f;
	}

	//marca como mapeadas as casas em volta do herói, através de paredes,
	//sem achar portas secretas
	public static void ecoar( Hero hero ){
		int n = nivel( hero, MembranaDeEco.class );
		if (n == 0 || Dungeon.level == null) return;
		revelar( hero.pos, raio( n ), false );
	}

	//também usado pela Clarividência
	public static void revelar( int centro, int raio, boolean segredos ){
		Level level = Dungeon.level;
		int w = level.width();
		int cx = centro % w;
		int cy = centro / w;
		for (int y = Math.max( 0, cy - raio ); y <= Math.min( level.height() - 1, cy + raio ); y++) {
			for (int x = Math.max( 0, cx - raio ); x <= Math.min( w - 1, cx + raio ); x++) {
				int dx = x - cx, dy = y - cy;
				if (dx*dx + dy*dy > raio*raio + raio) continue;
				int cell = x + y * w;
				if (level.discoverable[cell]) {
					level.mapped[cell] = true;
					if (segredos && level.secret[cell]) {
						level.discover( cell );
					}
				}
			}
		}
	}
}
