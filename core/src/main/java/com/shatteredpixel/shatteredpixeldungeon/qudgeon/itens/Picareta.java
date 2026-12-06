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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.Escavacao;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

//Picareta de mineiro: basta estar na mochila para cavar a parede vizinha que você tocar
//(Escavacao). A ação CAVAR faz o mesmo escolhendo a parede. É outra classe que a picareta
//do ferreiro, para a missão dele (que leva a picareta de volta) não pegar a sua por engano.
public class Picareta extends Item {

	public static final String AC_CAVAR = "CAVAR";

	{
		image = ItemSpriteSheet.PICKAXE;
		defaultAction = AC_CAVAR;
		bones = false;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_CAVAR );
		return actions;
	}

	@Override
	public void execute( final Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_CAVAR )) {
			GameScene.selectCell( new CellSelector.Listener() {
				@Override
				public void onSelect( Integer cell ) {
					if (cell == null) return;
					if (Escavacao.podeComecar( hero, cell )) {
						hero.curAction = new HeroAction.Mine( cell );
						hero.next();
					} else if (!Escavacao.andarPermite( Dungeon.level )) {
						GLog.w( Messages.get( Picareta.class, "andar_proibido" ) );
					} else {
						GLog.w( Messages.get( Picareta.class, "nao_da" ) );
					}
				}

				@Override
				public String prompt() {
					return Messages.get( Picareta.class, "prompt" );
				}
			} );
		}
	}

	@Override
	public String desc() {
		String d = super.desc();
		if (Dungeon.hero != null) {
			d += "\n\n" + Messages.get( this, "forca", Escavacao.forcaDaPicareta( Dungeon.hero ) );
		}
		return d;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 40;
	}
}
