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

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CamadasDoCorpo;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;

//Olhos de Brasa: vê inimigos através das paredes a até 2+nível casas; enxerga 2 casas a menos.
public class OlhosDeBrasa extends Mutacao {

	public static final int VISAO_PERDIDA = 2;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.OLHOS; }
	@Override public int icone() { return IconesQudgeon.OLHOS_DE_BRASA; }

	@Override
	public int camada() {
		//olhos enxertados tomam o lugar dos olhos de brasa
		if (target == null || Enxerto.naParte( target, Parte.OLHOS ) != null) return -1;
		switch (CamadasDoCorpo.cabeca( target )) {
			case CamadasDoCorpo.CABECA_CAO:     return CamadasDoCorpo.BRASA_CAO;
			case CamadasDoCorpo.CABECA_MORCEGO: return CamadasDoCorpo.BRASA_MORCEGO;
			default:                            return CamadasDoCorpo.BRASA;
		}
	}

	public static int alcance( int nivel ){
		return 2 + nivel;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ alcance( nivel ) };
	}

	//alcance em que inimigos aparecem através de paredes (0 = sem efeito)
	public static int alcanceTermico( Char ch ){
		int n = nivel( ch, OlhosDeBrasa.class );
		return n > 0 ? alcance( n ) : 0;
	}

	public static int visaoPerdida( Char ch ){
		return tem( ch, OlhosDeBrasa.class ) ? VISAO_PERDIDA : 0;
	}
}
