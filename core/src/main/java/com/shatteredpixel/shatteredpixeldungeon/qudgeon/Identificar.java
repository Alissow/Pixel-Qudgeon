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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//Atalho "Identificar" na janela de um item não identificado: em vez de ler o pergaminho
//e depois escolher o item, um toque no próprio item. Hoje a fonte é o pergaminho de
//identificação já conhecido; uma habilidade ou mutação que identifique entra em fonte().
public class Identificar {

	public static String nomeDoBotao() {
		return Messages.get(Identificar.class, "botao");
	}

	//o pergaminho que serviria, ou null. Um pergaminho ainda desconhecido não conta,
	//para o botão não entregar o que ele é.
	private static ScrollOfIdentify fonte( Hero hero ) {
		ScrollOfIdentify pergaminho = hero.belongings.getItem( ScrollOfIdentify.class );
		if (pergaminho != null && pergaminho.isKnown() && pergaminho.quantity() > 0) {
			return pergaminho;
		}
		return null;
	}

	public static boolean disponivel( Hero hero, Item item ) {
		return hero != null && hero.isAlive()
				&& item != null && !item.isIdentified()
				&& hero.belongings.contains( item )
				&& fonte( hero ) != null;
	}

	public static void identificar( Hero hero, Item item ) {
		ScrollOfIdentify pergaminho = fonte( hero );
		if (pergaminho == null || item.isIdentified()) return;

		//cego, sem magia ou com o grimório amaldiçoado: deixa o próprio pergaminho explicar
		//por que não dá para ler (a leitura normal só mostra o aviso e não gasta nada)
		UnstableSpellbook.bookRecharge livro = hero.buff( UnstableSpellbook.bookRecharge.class );
		if (hero.buff( MagicImmune.class ) != null
				|| hero.buff( Blindness.class ) != null
				|| (livro != null && livro.isCursed())) {
			pergaminho.execute( hero, Scroll.AC_READ );
			return;
		}

		pergaminho.identificarDireto( hero, item );
	}
}
