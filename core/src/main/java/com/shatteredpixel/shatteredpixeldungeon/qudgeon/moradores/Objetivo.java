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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Sucata;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;

import java.util.Locale;

//O que uma missão de morador pede. Tudo vale para uma única cópia (uma descida):
//os contadores ficam em Moradores.Copia e zeram quando o tanque imprime a próxima.
public enum Objetivo {

	ANDAR,              //alvo = andar alcançado
	CHEFE,              //alvo = região do chefe (1 Esgotos, 2 Prisão, 3 Cavernas, 4 Cidade Anã)
	INIMIGOS,           //alvo = inimigos derrotados
	SUCATA,             //alvo = sucata na mochila ao mesmo tempo
	FRAGMENTOS,         //alvo = Fragmentos de Memória coletados
	SEIVAS,             //alvo = Seivas Mutagênicas bebidas
	AMOSTRAS,           //alvo = amostras de bicho pegas do chão
	ENXERTO,            //alvo = enxertos costurados numa Cuba
	ROBO,               //alvo = robôs montados
	MOD,                //alvo = mods de sucata instalados
	MUTACOES,           //alvo = mutações no corpo ao mesmo tempo
	ENXERTOS_NO_CORPO,  //alvo = andar, alvo2 = enxertos no corpo ao chegar lá
	PURO,               //alvo = andar alcançado sem beber seiva nem costurar enxerto nesta cópia
	OUTRA_CLASSE;       //alvo = andar alcançado com uma classe que não seja o Guerreiro

	public boolean cumprido( Hero hero, int alvo, int alvo2 ){
		int andar = Dungeon.depth;
		switch (this){
			case ANDAR:
				return Math.max( Statistics.deepestFloor, andar ) >= alvo;
			case CHEFE:
				return (Moradores.Copia.chefes & (1 << alvo)) != 0;
			case INIMIGOS:
				return Statistics.enemiesSlain >= alvo;
			case SUCATA:
				Sucata s = hero.belongings.getItem( Sucata.class );
				return s != null && s.quantity() >= alvo;
			case FRAGMENTOS:
				return Abrigo.Copia.fragmentos >= alvo;
			case SEIVAS:
				return Moradores.Copia.seivas >= alvo;
			case AMOSTRAS:
				return Moradores.Copia.amostras >= alvo;
			case ENXERTO:
				return Moradores.Copia.enxertos >= alvo;
			case ROBO:
				return Moradores.Copia.robos >= alvo;
			case MOD:
				return Moradores.Copia.mods >= alvo;
			case MUTACOES:
				return Mutacao.doCorpo( hero ).size() >= alvo;
			case ENXERTOS_NO_CORPO:
				return andar >= alvo && Enxerto.doCorpo( hero ).size() >= alvo2;
			case PURO:
				return andar >= alvo && Moradores.Copia.seivas == 0 && Moradores.Copia.enxertos == 0;
			case OUTRA_CLASSE:
				return andar >= alvo && hero.heroClass != HeroClass.WARRIOR;
		}
		return false;
	}

	public String texto( int alvo, int alvo2 ){
		String chave = name().toLowerCase( Locale.ENGLISH );
		if (this == CHEFE) {
			return Messages.get( Objetivo.class, chave, Messages.get( Objetivo.class, "chefe_" + alvo ) );
		}
		//textos no singular quando o alvo é 1 (beba uma seiva, monte um robô...)
		if (alvo == 1) {
			String singular = Messages.get( Objetivo.class, chave + "_1" );
			if (!singular.equals( Messages.NO_TEXT_FOUND )) return singular;
		}
		return Messages.get( Objetivo.class, chave, alvo, alvo2 );
	}
}
