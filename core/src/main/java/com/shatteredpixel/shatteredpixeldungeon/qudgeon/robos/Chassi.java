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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//Os três modelos de robô que dá para montar com sucata. Cada um tem custo, encaixes de módulo
//e a classe do companheiro que nasce dele.
public enum Chassi {

	FAISCA      ( 8,  2, Faisca.class,    IconesRobos.FAISCA ),
	ZELADOR     ( 10, 2, Zelador.class,   IconesRobos.ZELADOR ),
	SENTINELA   ( 12, 3, Sentinela.class, IconesRobos.SENTINELA );

	public final int custo;
	public final int encaixes;
	public final Class<? extends Robo> classe;
	public final int icone;

	Chassi( int custo, int encaixes, Class<? extends Robo> classe, int icone ){
		this.custo = custo;
		this.encaixes = encaixes;
		this.classe = classe;
		this.icone = icone;
	}

	public String nome(){
		return Messages.get( Chassi.class, name().toLowerCase() + "_nome" );
	}

	public String desc(){
		return Messages.get( Chassi.class, name().toLowerCase() + "_desc" );
	}

	//remontar um chassi destruído custa metade, porque o núcleo e os módulos sobram
	public int custoRemontar(){
		return (custo + 1) / 2;
	}

	public Robo criar(){
		switch (this) {
			case FAISCA:    return new Faisca();
			case ZELADOR:   return new Zelador();
			default:        return new Sentinela();
		}
	}
}
