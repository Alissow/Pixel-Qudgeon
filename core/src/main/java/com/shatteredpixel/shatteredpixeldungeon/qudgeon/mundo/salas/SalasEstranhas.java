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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Salas que não existem no Shattered, entrando na lista de salas de um andar comum
//(Ganchos.salasDoAndar, em RegularLevel.initRooms). Ficam mais comuns e variadas quanto mais fundo.
public class SalasEstranhas {

	public static final float CHANCE_CAVIDADE = 0.3f;
	public static final float CHANCE_FONTE = 0.25f;
	public static final float CHANCE_NINHO = 0.25f;

	public static void adicionar( ArrayList<Room> salas ){
		if (Dungeon.branch != 0 || Dungeon.bossLevel()) return;
		int andar = Dungeon.depth;
		int limite = andar >= 12 ? 2 : 1;

		ArrayList<Room> sorteadas = new ArrayList<>();
		if (andar >= 2 && Random.Float() < CHANCE_CAVIDADE) sorteadas.add( new CavidadeSelada() );
		if (andar >= 6 && Random.Float() < CHANCE_FONTE)    sorteadas.add( new FonteMutagenica() );
		if (andar >= 8 && Random.Float() < CHANCE_NINHO)    sorteadas.add( new NinhoMutante() );

		Random.shuffle( sorteadas );
		for (int i = 0; i < sorteadas.size() && i < limite; i++) {
			salas.add( sorteadas.get( i ) );
		}
	}
}
