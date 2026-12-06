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

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

//Estômago de Carniça: carne crua não faz mal e cada inimigo morto sacia um pouco;
//mas com fome o herói não consegue passar perto de comida sem parar.
public class EstomagoDeCarnica extends Enxerto {

	private int ultimoMonte = -1;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.ORGAOS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Gnoll.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.ESTOMAGO;
	}

	public static int saciedade( int nivel ){
		return 10 * nivel;
	}

	public static int raioGula( int nivel ){
		return nivel + 1;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ saciedade( nivel ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ raioGula( nivel ) };
	}

	//carne misteriosa não traz efeito ruim
	public static boolean estomagoForte( Char ch ){
		return nivel( ch, EstomagoDeCarnica.class ) > 0;
	}

	//cada inimigo que morre à vista sacia um pouco
	public static void aoMorrer( Mob mob ){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || Dungeon.level == null) return;
		int n = nivel( hero, EstomagoDeCarnica.class );
		if (n == 0 || !Dungeon.level.heroFOV[mob.pos]) return;
		//máquina, pedra e fogo não têm carne
		if (mob.properties().contains( Char.Property.INORGANIC )) return;
		float sacia = saciedade( n );
		//o desafio de dieta do Shattered corta a comida para 1/3; a carniça também
		if (Dungeon.isChallenged( Challenges.NO_FOOD )) sacia /= 3f;
		Hunger h = hero.buff( Hunger.class );
		if (h != null) h.satisfy( sacia );
	}

	@Override
	public boolean act() {
		if (target instanceof Hero && target.isAlive() && Dungeon.level != null) {
			Hero hero = (Hero) target;
			Hunger h = hero.buff( Hunger.class );
			if (h != null && h.hunger() >= Hunger.HUNGRY) {
				int raio = raioGula( nivel );
				for (Heap heap : Dungeon.level.heaps.valueList()) {
					if (heap.pos == ultimoMonte || !Dungeon.level.heroFOV[heap.pos]) continue;
					if (Dungeon.level.distance( hero.pos, heap.pos ) > raio) continue;
					if (temComida( heap )) {
						ultimoMonte = heap.pos;
						hero.interrupt();
						GLog.w( Messages.get( this, "gula" ) );
						break;
					}
				}
			}
		}
		spend( TICK );
		return true;
	}

	private static boolean temComida( Heap heap ){
		if (heap.type != Heap.Type.HEAP) return false;
		for (Item i : heap.items) {
			if (i instanceof Food) return true;
		}
		return false;
	}
}
