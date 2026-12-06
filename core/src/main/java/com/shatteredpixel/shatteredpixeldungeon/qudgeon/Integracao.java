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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.BesouroCouraca;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.CaoDeEsgoto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.CorvoDeForja;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.LagartoCarcereiro;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.SalamandraDeForja;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.Sanguessuga;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Amostra;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CubaDeEnxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.FragmentoDeMemoria;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.corpo.Atadura;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Picareta;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.SeivaMutagenica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Sucata;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mods.Mods;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.Faisca;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.NucleoDeRobo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.Sentinela;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.Zelador;

import java.util.ArrayList;
import java.util.HashMap;

//Costuras entre o conteúdo do Pixel Qudgeon e os sistemas do Shattered que não sabem dele:
//a subida com o Amuleto, o diário (bestiário e catálogo), as lojas, a alquimia e os itens que
//substituem outros (transmutar, reforjar, imbuir o cajado).
//Regra do Alisson (2026-12-06): quando os dois lados brigam, o jogo pende para o lado Qud
//(mutações, enxertos, sucata, robôs), e a mecânica do Shattered é que se adapta.
public class Integracao {

	// ---- subida com o Amuleto (AscensionChallenge) ----

	//Na subida, cada bicho do Shattered fica mais forte na proporção inversa da profundidade dele
	//(o rato 10x, o escorpião 1,1x). Sem estar na tabela, os bichos novos subiam com a força
	//normal e viravam passeio. Cada um usa o fator de um bicho do Shattered parecido da mesma faixa.
	public static void bichosNaSubida( HashMap<Class<? extends Mob>, Float> fatores ){
		fatores.put( CaoDeEsgoto.class,       9f );    //andares 2-5, como o gnoll
		fatores.put( LagartoCarcereiro.class, 5f );    //andares 6-10, como o esqueleto
		fatores.put( Sanguessuga.class,       5f );    //andares 7-12, como o ladrão
		fatores.put( BesouroCouraca.class,    2.25f ); //andares 11-15, como o bruto
		fatores.put( CorvoDeForja.class,      1.67f ); //andares 16-20, como o carniçal
		fatores.put( SalamandraDeForja.class, 1.67f ); //andares 17-20, como o elemental
	}

	// ---- diário ----

	//bichos novos na aba de bichos regionais do bestiário
	public static Class<?>[] bichosDoBestiario(){
		return new Class<?>[]{ CaoDeEsgoto.class, LagartoCarcereiro.class, Sanguessuga.class,
				BesouroCouraca.class, CorvoDeForja.class, SalamandraDeForja.class };
	}

	//a Cuba de Enxerto entre os personagens neutros (vira "vista" quando aparece na tela)
	public static Class<?>[] neutrosDoBestiario(){
		return new Class<?>[]{ CubaDeEnxerto.class };
	}

	//os robôs de sucata entre os aliados
	public static Class<?>[] aliadosDoBestiario(){
		return new Class<?>[]{ Faisca.class, Zelador.class, Sentinela.class };
	}

	//itens do fork no catálogo de consumíveis diversos
	public static Class<?>[] consumiveisDoCatalogo(){
		return new Class<?>[]{ Sucata.class, SeivaMutagenica.class, Amostra.class, FragmentoDeMemoria.class,
				Atadura.class };
	}

	//e no de equipamentos diversos
	public static Class<?>[] equipamentosDoCatalogo(){
		return new Class<?>[]{ NucleoDeRobo.class, Picareta.class };
	}

	// ---- lojas ----

	//Os mercadores da masmorra também negociam o que move o lado Qud do jogo: um monte de sucata
	//(maior nos andares fundos) e um frasco de Seiva Mutagênica. Preço pelo valor do item, como o resto.
	public static void estoqueDaLoja( ArrayList<Item> itens ){
		itens.add( new Sucata( 4 + Dungeon.depth / 5 ) );
		itens.add( new SeivaMutagenica() );
	}

	// ---- espólio dos bichos ----

	//as mesmas regras do espólio comum do Shattered (Mob.rollToDropLoot): bicho que ainda vale
	//experiência e herói não muito acima do nível dele, para não render criação de bicho
	public static boolean deixaEspolio( Mob mob ){
		return Dungeon.hero != null && Dungeon.level != null
				&& mob.EXP > 0 && Dungeon.hero.lvl <= mob.maxLvl + 2;
	}

	// ---- itens que substituem outros ----

	//transmutar, reforjar ou imbuir o cajado troca o item por outro: os mods de sucata vão junto
	//(como os encantamentos), e os que não servem ou não cabem no novo voltam como sucata,
	//metade do preço, como ao desmontar
	public static void herdarMods( Item de, Item para ){
		int sobra = Mods.herdar( de, para );
		if (sobra > 0) {
			Sucata s = new Sucata( sobra );
			if (!s.collect() && Dungeon.level != null && Dungeon.hero != null) {
				Dungeon.level.drop( s, Dungeon.hero.pos ).sprite.drop();
			}
		}
	}
}
