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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

//Anel colorido que se expande a partir de uma casa e some. Usado pelos poderes das mutações.
public class Onda extends Image {

	private float espera;
	private float duracao;
	private float tempo;
	private float tamanho;
	private boolean luz;

	public Onda(){
		super( Effects.get( Effects.Type.RIPPLE ) );
		origin.set( width / 2, height / 2 );
	}

	public Onda reset( int cell, int cor, float tamanho, float duracao, float espera ){
		revive();
		int w = Dungeon.level.width();
		x = (cell % w) * DungeonTilemap.SIZE + (DungeonTilemap.SIZE - width) / 2;
		y = (cell / w) * DungeonTilemap.SIZE + (DungeonTilemap.SIZE - height) / 2;
		hardlight( cor );
		scale.set( 0 );
		alpha( 0 );
		this.tamanho = tamanho;
		this.duracao = duracao;
		this.espera = espera;
		this.tempo = duracao;
		return this;
	}

	public Onda luz(){
		luz = true;
		return this;
	}

	@Override
	public void update() {
		super.update();
		if (espera > 0) {
			espera -= Game.elapsed;
			return;
		}
		if ((tempo -= Game.elapsed) <= 0) {
			kill();
		} else {
			float p = tempo / duracao;
			alpha( p );
			scale.set( (1 - p) * tamanho );
		}
	}

	@Override
	public void draw() {
		if (luz) {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		} else {
			super.draw();
		}
	}

	//tamanho em casas (1 = do tamanho de uma casa)
	public static Onda em( int cell, int cor, float tamanho, float duracao ){
		return em( cell, cor, tamanho, duracao, 0 );
	}

	public static Onda em( int cell, int cor, float tamanho, float duracao, float espera ){
		Onda o = new Onda();
		o.reset( cell, cor, tamanho, duracao, espera );
		o.luz();
		GameScene.effect( o );
		return o;
	}
}
