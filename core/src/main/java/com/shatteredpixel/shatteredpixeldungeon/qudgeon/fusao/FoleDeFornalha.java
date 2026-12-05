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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;

//Fole de Fornalha (raro, do DM-300): o pulmão de carne que a máquina levava entre as engrenagens, com uma
//chaminé. Gás tóxico e corrosivo não fazem mal, e o poder Bafo Tóxico solta uma nuvem em volta.
//Instinto: a fornalha queima energia, e a fome vem mais rápido.
public class FoleDeFornalha extends Enxerto {

	{
		immunities.add( ToxicGas.class );
		immunities.add( CorrosiveGas.class );
	}

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.COSTAS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return DM300.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.FOLE_DE_FORNALHA;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.FOLE;
	}

	@Override
	public boolean raro() {
		return true;
	}

	@Override
	public int cargaPorNivel() {
		return 2;
	}

	@Override
	public Class<? extends MutacaoAtiva> poder() {
		return BafoToxico.class;
	}

	public static float fomeExtra( int nivel ){
		return 0.15f + 0.05f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ BafoToxico.recarga( nivel ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( fomeExtra( nivel ) * 100 ) };
	}

	//multiplica a fome (Hunger)
	public static float fome( Char ch ){
		int n = nivel( ch, FoleDeFornalha.class );
		return n == 0 ? 1f : 1f + fomeExtra( n );
	}
}
