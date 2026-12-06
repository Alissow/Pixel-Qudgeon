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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.corpo;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

//Atadura: estanca sangramento e trata a pior ferida (desce um nível e o resto sara mais rápido).
public class Atadura extends Item {

	public static final String AC_ENFAIXAR = "ENFAIXAR";
	public static final float TEMPO = 2f;

	{
		image = ItemSpriteSheet.ATADURA;
		stackable = true;
		defaultAction = AC_ENFAIXAR;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_ENFAIXAR );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_ENFAIXAR )) {
			Ferimentos f = hero.buff( Ferimentos.class );
			boolean sangrando = hero.buff( Bleeding.class ) != null;
			if ((f == null || f.vazio()) && !sangrando) {
				GLog.w( Messages.get( this, "nada" ) );
				return;
			}
			detach( hero.belongings.backpack );
			Buff.detach( hero, Bleeding.class );
			if (f != null) f.tratarPior();
			GLog.p( Messages.get( this, "usou" ) );
			Sample.INSTANCE.play( Assets.Sounds.UNLOCK, 0.6f, 1.3f );
			hero.sprite.operate( hero.pos );
			hero.busy();
			hero.spendAndNext( TEMPO );
		}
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
		return 8 * quantity;
	}
}
