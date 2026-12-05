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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores;

import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Random;

//O desenho de um morador (sprites/qudgeon_moradores.png, de tools/qudgeon/moradores.py).
//Quatro quadros por morador: parado, respirando, piscando e um gesto próprio. Animado, o morador
//respira devagar, pisca de vez em quando e às vezes faz o gesto (Eco falha como fita riscada).
public class RetratoMorador extends Image {

	public static final String ATLAS = "sprites/qudgeon_moradores.png";
	public static final int TAMANHO = 16;
	private static final int QUADROS = 4;

	private static final int PARADO = 0;
	private static final int RESPIRANDO = 1;
	private static final int PISCANDO = 2;
	private static final int GESTO = 3;

	private static TextureFilm film;

	private final Morador morador;
	private final boolean animado;
	private int quadro = PARADO;
	private float tempo;

	public RetratoMorador( Morador morador ){
		this( morador, true );
	}

	public RetratoMorador( Morador morador, boolean animado ){
		super( ATLAS );
		this.morador = morador;
		this.animado = animado;
		if (film == null) {
			film = new TextureFilm( TextureCache.get( ATLAS ), TAMANHO, TAMANHO );
		}
		mostrar( PARADO );
		//cada morador começa num ponto diferente do ciclo, para não respirarem juntos
		tempo = Random.Float( 0.2f, 1.2f );
	}

	private void mostrar( int q ){
		quadro = q;
		frame( film.get( morador.ordinal() * QUADROS + q ) );
	}

	@Override
	public void update() {
		super.update();
		if (!animado) return;

		tempo -= Game.elapsed;
		if (tempo > 0) return;

		switch (quadro){
			case PARADO: default:
				float sorte = Random.Float();
				if (sorte < 0.15f) {
					mostrar( GESTO );
					tempo = morador == Morador.ECO ? 0.12f : 0.6f;
				} else if (sorte < 0.4f) {
					mostrar( PISCANDO );
					tempo = 0.15f;
				} else {
					mostrar( RESPIRANDO );
					tempo = 0.7f;
				}
				break;
			case RESPIRANDO: case PISCANDO: case GESTO:
				mostrar( PARADO );
				tempo = Random.Float( 0.8f, 1.6f );
				break;
		}
	}
}
