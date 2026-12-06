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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.corpo;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.watabou.utils.Random;

//Junta os sistemas do corpo (carga, ferimentos, temperatura) para os ganchos.
public class Corpo {

	//chance de um andar comum ter ataduras e quantas
	public static final float CHANCE_ATADURA = 0.4f;

	//os buffs que acompanham a cópia o tempo todo; jogos salvos antes deles ganham na hora
	public static void garantir( Hero hero ){
		if (hero == null) return;
		if (hero.buff( Temperatura.class ) == null) Buff.affect( hero, Temperatura.class );
		if (hero.buff( Carga.class ) == null) Buff.affect( hero, Carga.class );
	}

	//na criação do andar, antes dos itens serem espalhados
	public static void itensDoAndar( RegularLevel level ){
		if (Dungeon.branch != 0) return;
		if (Random.Float() < CHANCE_ATADURA) {
			level.addItemToSpawn( new Atadura().quantity( Random.IntRange( 1, 2 ) ) );
		}
	}
}
