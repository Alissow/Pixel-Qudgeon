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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.mods;

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.RegistroDePartidas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//Porta única para os três tipos de mod: a bancada (WndModificar), a sucata e as descrições
//falam com esta classe e ela repassa para ModArma, ModVarinha ou ModArmadura conforme o item.
public class Mods {

	//armas de arremesso quebram com o uso: os mods saem por 60% do preço
	public static final float DESCONTO_ARREMESSO = 0.6f;

	public static boolean aceita( Item item ){
		if (item instanceof Weapon) return ModArma.aceita( (Weapon) item );
		if (item instanceof Wand) return ModVarinha.aceita( item );
		if (item instanceof Armor) return ModArmadura.aceita( item );
		return false;
	}

	public static int encaixes( Item item ){
		if (item instanceof Weapon) return ModArma.encaixes( (Weapon) item );
		if (item instanceof Wand) return ModVarinha.encaixes( (Wand) item );
		if (item instanceof Armor) return ModArmadura.encaixes( (Armor) item );
		return 0;
	}

	public static List<? extends Mod> instalados( Item item ){
		if (item instanceof Weapon) return ((Weapon) item).mods;
		if (item instanceof Wand) return ((Wand) item).mods;
		if (item instanceof Armor) return ((Armor) item).mods;
		return Collections.emptyList();
	}

	//todos os mods que servem no item
	public static Mod[] todos( Item item ){
		ArrayList<Mod> lista = new ArrayList<>();
		if (item instanceof Weapon) {
			for (ModArma m : ModArma.values()) if (ModArma.serve( (Weapon) item, m )) lista.add( m );
		} else if (item instanceof Wand) {
			for (ModVarinha m : ModVarinha.values()) if (ModVarinha.serve( (Wand) item, m )) lista.add( m );
		} else if (item instanceof Armor) {
			for (ModArmadura m : ModArmadura.values()) if (ModArmadura.aceita( item )) lista.add( m );
		}
		return lista.toArray( new Mod[0] );
	}

	//instalados primeiro, depois o resto, para a bancada
	public static ArrayList<Mod> opcoes( Item item ){
		ArrayList<Mod> lista = new ArrayList<>( instalados( item ) );
		for (Mod m : todos( item )) if (!lista.contains( m )) lista.add( m );
		return lista;
	}

	public static boolean instalado( Item item, Mod m ){
		return instalados( item ).contains( m );
	}

	public static int custo( Item item, Mod m ){
		if (item instanceof MissileWeapon) {
			return Math.max( 2, Math.round( m.custo() * DESCONTO_ARREMESSO ) );
		}
		return m.custo();
	}

	public static boolean podeInstalar( Item item, Mod m ){
		if (item instanceof Weapon && m instanceof ModArma) {
			return ModArma.podeInstalar( (Weapon) item, (ModArma) m );
		}
		if (item instanceof Wand && m instanceof ModVarinha) {
			return ModVarinha.podeInstalar( (Wand) item, (ModVarinha) m );
		}
		if (item instanceof Armor && m instanceof ModArmadura) {
			return ModArmadura.podeInstalar( (Armor) item, (ModArmadura) m );
		}
		return false;
	}

	public static void instalar( Item item, Mod m ){
		RegistroDePartidas.evento( "mod", item.getClass().getSimpleName() + ":" + m.name() );
		if (item instanceof Weapon && m instanceof ModArma) {
			ModArma.instalar( (Weapon) item, (ModArma) m );
		} else if (item instanceof Wand && m instanceof ModVarinha) {
			ModVarinha.instalar( (Wand) item, (ModVarinha) m );
		} else if (item instanceof Armor && m instanceof ModArmadura) {
			ModArmadura.instalar( (Armor) item, (ModArmadura) m );
		}
		Moradores.evento( Moradores.Evento.MOD );
	}

	public static void remover( Item item, Mod m ){
		if (item instanceof Weapon && m instanceof ModArma) {
			ModArma.remover( (Weapon) item, (ModArma) m );
		} else if (item instanceof Wand && m instanceof ModVarinha) {
			ModVarinha.remover( (Wand) item, (ModVarinha) m );
		} else if (item instanceof Armor && m instanceof ModArmadura) {
			ModArmadura.remover( (Armor) item, (ModArmadura) m );
		}
	}

	//passa os mods de um item para o que vai substituí-lo (transmutar, reforjar, imbuir o cajado).
	//Devolve a sucata dos que não servem ou não cabem no novo: metade do preço, como ao desmontar.
	//Não conta como montar um mod (nem para as missões dos moradores).
	public static int herdar( Item de, Item para ){
		if (de == null || de == para) return 0;
		int sobra = 0;
		for (Mod m : new ArrayList<>( instalados( de ) )) {
			if (para != null && podeInstalar( para, m )) {
				if (para instanceof Weapon) {
					ModArma.instalar( (Weapon) para, (ModArma) m );
				} else if (para instanceof Wand) {
					ModVarinha.instalar( (Wand) para, (ModVarinha) m );
				} else if (para instanceof Armor) {
					ModArmadura.instalar( (Armor) para, (ModArmadura) m );
				}
			} else {
				sobra += custo( de, m ) / 2;
			}
		}
		instalados( de ).clear();
		return sobra;
	}

	//sucata que volta ao desmontar o item: metade do que os mods custaram
	public static int reembolso( Item item ){
		int total = 0;
		for (Mod m : instalados( item )) total += custo( item, m ) / 2;
		return total;
	}

	//bloco de texto para a descrição do item ("" se ele não aceita mods)
	public static String info( Item item ){
		if (!aceita( item )) return "";
		List<? extends Mod> mods = instalados( item );
		StringBuilder sb = new StringBuilder();
		String chave = item instanceof SpiritBow ? "encaixes_arco" : "encaixes";
		sb.append( Messages.get( Mods.class, chave, mods.size(), encaixes( item ) ) );
		for (Mod m : mods) {
			sb.append( "\n_" ).append( m.nome() ).append( ":_ " ).append( m.desc() );
		}
		return sb.toString();
	}

	//o mesmo bloco já com a linha em branco antes, para colar no fim de uma descrição
	public static String paragrafo( Item item ){
		String info = info( item );
		return info.isEmpty() ? "" : "\n\n" + info;
	}
}
