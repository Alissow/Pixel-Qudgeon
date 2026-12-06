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
import com.watabou.utils.Random;

//O quanto o mundo fica estranho em cada andar. Perto da superfície a Maré Cinza mal tocou as coisas;
//quanto mais fundo, mais anomalias por andar e mais bichos mutantes. Números são palpites de Claude,
//ainda não validados em partida longa.
public class Estranheza {

	//0 no andar 1, 1 no andar 24
	public static float fator( int andar ){
		return Math.max( 0f, Math.min( 1f, (andar - 1) / 23f ) );
	}

	//quantas anomalias um andar comum recebe (sorteado na criação do andar)
	public static int anomaliasNoAndar( int andar ){
		if (andar <= 2 || Dungeon.bossLevel( andar )) return 0;
		float chance;
		int certas;
		if (andar <= 4) {
			certas = 0; chance = 0.25f;
		} else if (andar <= 9) {
			certas = 0; chance = 0.5f;
		} else if (andar <= 14) {
			certas = 1; chance = 0.2f;
		} else if (andar <= 19) {
			certas = 1; chance = 0.5f;
		} else {
			certas = 2; chance = 0.3f;
		}
		return certas + (Random.Float() < chance ? 1 : 0);
	}

	//chance de um bicho comum nascer com uma mutação
	public static float chanceDeMutante( int andar ){
		if (andar <= 2) return 0f;
		float c = (andar - 2) * 0.016f;
		if (AnomaliasDoAndar.tem( Anomalia.NINHO_MUTANTE )) c *= 2.5f;
		return Math.min( 0.75f, c );
	}

	//chance de um mutante ganhar mais uma mutação (pode repetir no fundo)
	public static float chanceDeOutraMutacao( int andar ){
		if (andar >= 20) return 0.35f;
		if (andar >= 12) return 0.25f;
		return 0f;
	}
}
