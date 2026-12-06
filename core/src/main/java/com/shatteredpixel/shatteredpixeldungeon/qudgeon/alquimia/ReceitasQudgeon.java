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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.alquimia;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.ShrapnelBomb;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Amostra;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.SeivaMutagenica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Sucata;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

//Receitas de alquimia do Pixel Qudgeon: a panela do Shattered também trabalha com o que é do fork.
//Sucata derrete em metal líquido (que conserta armas de arremesso) e enche bombas de estilhaços;
//amostras de tecido dissolvidas viram Seiva Mutagênica. Números de Claude, ainda não validados.
public class ReceitasQudgeon {

	public static final int SUCATA_POR_METAL   = 3;
	public static final int METAL_POR_FUNDICAO = 15;
	public static final int SUCATA_POR_BOMBA   = 2;
	public static final int AMOSTRAS_POR_SEIVA = 3;

	//cada casa da panela recebe uma unidade de sucata (AlchemyScene só põe a pilha inteira para
	//metal líquido e armas de arremesso), então as receitas de sucata ocupam as três casas
	private static final List<Recipe> TRES = Arrays.<Recipe>asList( new FundirSucata(), new BombaDeSucata() );
	//as amostras podem vir de bichos diferentes: de uma a três pilhas na panela
	private static final List<Recipe> QUALQUER = Collections.<Recipe>singletonList( new SeivaDeAmostras() );

	//receitas que servem para esta quantidade de pilhas na panela (Recipe.findRecipes)
	public static List<Recipe> receitas( int pilhas ){
		ArrayList<Recipe> lista = new ArrayList<>( QUALQUER );
		if (pilhas == 3) lista.addAll( TRES );
		return lista;
	}

	//3 sucata derretem em 15 de metal líquido (menos do que derreter as próprias armas de arremesso)
	public static class FundirSucata extends Recipe.SimpleRecipe {
		{
			inputs = new Class[]{ Sucata.class };
			inQuantity = new int[]{ SUCATA_POR_METAL };
			cost = 1;
			output = LiquidMetal.class;
			outQuantity = METAL_POR_FUNDICAO;
		}
	}

	//uma bomba recheada com 2 sucata vira bomba de estilhaços (sem precisar do fragmento de metal do ferreiro)
	public static class BombaDeSucata extends Recipe.SimpleRecipe {
		{
			inputs = new Class[]{ Bomb.class, Sucata.class };
			inQuantity = new int[]{ 1, SUCATA_POR_BOMBA };
			cost = 3;
			output = ShrapnelBomb.class;
			outQuantity = 1;
		}
	}

	//3 amostras comuns (de qualquer bicho) dissolvidas viram uma Seiva Mutagênica.
	//Amostra de chefe não entra: é rara demais para virar sopa.
	public static class SeivaDeAmostras extends Recipe {

		public static final int CUSTO = 6;

		private static boolean serve( Item i ){
			return i instanceof Amostra && ((Amostra) i).enxerto != null && !((Amostra) i).exemplo().raro();
		}

		@Override
		public boolean testIngredients( ArrayList<Item> ingredients ) {
			if (ingredients.isEmpty() || ingredients.size() > AMOSTRAS_POR_SEIVA) return false;
			int total = 0;
			for (Item i : ingredients) {
				if (!serve( i )) return false;
				total += i.quantity();
			}
			return total >= AMOSTRAS_POR_SEIVA;
		}

		@Override
		public int cost( ArrayList<Item> ingredients ) {
			return CUSTO;
		}

		@Override
		public Item brew( ArrayList<Item> ingredients ) {
			if (!testIngredients( ingredients )) return null;
			int falta = AMOSTRAS_POR_SEIVA;
			for (Item i : ingredients) {
				int usa = Math.min( falta, i.quantity() );
				i.quantity( i.quantity() - usa );
				falta -= usa;
				if (falta <= 0) break;
			}
			return sampleOutput( null );
		}

		@Override
		public Item sampleOutput( ArrayList<Item> ingredients ) {
			return new SeivaMutagenica();
		}
	}
}
