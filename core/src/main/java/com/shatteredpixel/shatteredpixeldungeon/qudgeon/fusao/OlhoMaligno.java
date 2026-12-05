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
package com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;

//Olho Maligno: um olho a mais na testa, que dispara o raio desintegrador do bicho (poder ativo, na barra de poderes).
//Depois de cada raio, o olho arde e o herói fica cego por uns turnos. Pesa no corpo: 2 de carga por nível.
public class OlhoMaligno extends Enxerto {

	//cegueira depois do raio, antes de multiplicar pelo estado do corpo
	public static final int CEGUEIRA = 2;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.OLHOS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Eye.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.OLHO_MALIGNO;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.OLHO_MALIGNO;
	}

	@Override
	public int cargaPorNivel() {
		return 2;
	}

	@Override
	public Class<? extends MutacaoAtiva> poder() {
		return RaioMaligno.class;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		float escala = Dungeon.hero == null ? 1f : Mutacao.escala( Dungeon.hero );
		return new Object[]{
				Math.round( RaioMaligno.danoMin( nivel ) * escala ),
				Math.round( RaioMaligno.danoMax( nivel ) * escala ),
				RaioMaligno.recarga( nivel ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ CEGUEIRA };
	}
}
