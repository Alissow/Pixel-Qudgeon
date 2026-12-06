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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

//Dano acumulado nas paredes de um andar (Escavacao). Fica parado (não espalha como gás) e é salvo
//com o andar como qualquer blob. Paredes rachadas soltam poeira de vez em quando.
public class Rachaduras extends Blob {

	@Override
	protected void evolve() {
		Level level = Dungeon.level;
		int cell;
		for (int i = area.top - 1; i <= area.bottom; i++) {
			for (int j = area.left - 1; j <= area.right; j++) {
				cell = j + i * level.width();
				if (cell < 0 || cell >= level.length()) continue;
				//a parede pode ter caído por outro motivo (fogo numa estante, por exemplo)
				if (cur[cell] > 0 && Escavacao.ehParede( level.map[cell] )) {
					off[cell] = cur[cell];
				} else {
					off[cell] = 0;
				}
				volume += off[cell];
			}
		}
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.pour( EarthParticle.FALLING, 0.7f );
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}

	// ---- consultas ----

	public static int dano( Level level, int cell ){
		Rachaduras r = (Rachaduras) level.blobs.get( Rachaduras.class );
		if (r == null || r.volume <= 0 || r.cur == null) return 0;
		return r.cur[cell];
	}

	//soma dano e devolve o total da parede
	public static int danificar( Level level, int cell, int dano ){
		Rachaduras r = Blob.seed( cell, dano, Rachaduras.class, level );
		if (r == null) return dano;
		if (level == Dungeon.level) {
			GameScene.add( r );
		}
		return r.cur[cell];
	}

	public static void limpar( Level level, int cell ){
		Rachaduras r = (Rachaduras) level.blobs.get( Rachaduras.class );
		if (r != null && r.cur != null) r.clear( cell );
	}
}
