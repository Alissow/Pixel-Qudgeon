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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//Anomalias de andar: o efeito vale no andar inteiro enquanto a cópia está nele.
//Quem faz cada uma acontecer é AnomaliasDoAndar (efeitos no tempo) e os ganchos que consultam
//AnomaliasDoAndar.tem (visão, carga, temperatura, mortes de bichos).
public enum Anomalia {
	//          andar mínimo, cor
	SANGUE_FERTIL     ( 3, 0xC04060 ),
	NEVOA_DE_ESPOROS  ( 3, 0x9FB86A ),
	MICELIO_FAMINTO   ( 4, 0x7FD9C8 ),
	NINHO_MUTANTE     ( 4, 0x7FD957 ),
	GRAVIDADE_PESADA  ( 5, 0x8C7A6B ),
	GRAVIDADE_LEVE    ( 5, 0xB8D8FF ),
	AR_MUTAGENICO     ( 6, 0xB98CFF ),
	FEBRE_DO_FOSSO    ( 8, 0xFF8040 ),
	FRIO_DO_VAZIO     ( 8, 0x80C8FF ),
	RELOGIO_QUEBRADO  ( 10, 0xE0D070 ),
	ESTATICA          ( 12, 0xFFFF80 ),
	ECOS_DOS_MORTOS   ( 14, 0xC8C8E0 ),
	PAREDES_FAMINTAS  ( 16, 0xD06050 );

	public final int andarMinimo;
	public final int cor;

	Anomalia( int andarMinimo, int cor ){
		this.andarMinimo = andarMinimo;
		this.cor = cor;
	}

	//anomalias que não podem estar juntas no mesmo andar
	public boolean conflita( Anomalia outra ){
		return (this == GRAVIDADE_PESADA && outra == GRAVIDADE_LEVE)
				|| (this == GRAVIDADE_LEVE && outra == GRAVIDADE_PESADA)
				|| (this == FEBRE_DO_FOSSO && outra == FRIO_DO_VAZIO)
				|| (this == FRIO_DO_VAZIO && outra == FEBRE_DO_FOSSO);
	}

	public String nome(){
		return Messages.get( Anomalia.class, name().toLowerCase() + "_nome" );
	}

	public String desc(){
		return Messages.get( Anomalia.class, name().toLowerCase() + "_desc" );
	}
}
