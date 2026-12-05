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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Bundle;

//Uma missão curta de morador: o que pedir (objetivo e alvos) e quantos Fragmentos de Memória ela vale.
public class Missao {

	public final Objetivo objetivo;
	public final int alvo;
	public final int alvo2;
	public final int recompensa;

	public Missao( Objetivo objetivo, int alvo, int recompensa ){
		this( objetivo, alvo, 0, recompensa );
	}

	public Missao( Objetivo objetivo, int alvo, int alvo2, int recompensa ){
		this.objetivo = objetivo;
		this.alvo = alvo;
		this.alvo2 = alvo2;
		this.recompensa = recompensa;
	}

	public boolean cumprida( Hero hero ){
		return objetivo.cumprido( hero, alvo, alvo2 );
	}

	public String texto(){
		return objetivo.texto( alvo, alvo2 );
	}

	private static final String OBJETIVO    = "objetivo";
	private static final String ALVO        = "alvo";
	private static final String ALVO2       = "alvo2";
	private static final String RECOMPENSA  = "recompensa";

	public Bundle bundle(){
		Bundle b = new Bundle();
		b.put( OBJETIVO, objetivo.name() );
		b.put( ALVO, alvo );
		b.put( ALVO2, alvo2 );
		b.put( RECOMPENSA, recompensa );
		return b;
	}

	//null se o objetivo guardado não existe mais
	public static Missao deBundle( Bundle b ){
		try {
			return new Missao( Objetivo.valueOf( b.getString( OBJETIVO ) ),
					b.getInt( ALVO ), b.getInt( ALVO2 ), b.getInt( RECOMPENSA ) );
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
}
