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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;

import java.util.ArrayList;

//Ícone na barra de buffs enquanto a cópia está num andar anômalo; tocar nele lista as anomalias.
public class AnomaliaSentida extends Buff {

	{
		type = buffType.NEUTRAL;
		announced = false;
	}

	@Override
	public boolean act() {
		if (AnomaliasDoAndar.doAndarAtual().isEmpty()) {
			detach();
		}
		spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		return AnomaliasDoAndar.doAndarAtual().isEmpty() ? BuffIndicator.NONE : BuffIndicator.HEX;
	}

	@Override
	public void tintIcon( Image icon ) {
		ArrayList<Anomalia> lista = AnomaliasDoAndar.doAndarAtual();
		icon.hardlight( lista.isEmpty() ? 0xB98CFF : lista.get( 0 ).cor );
	}

	@Override
	public String name() {
		return Messages.get( this, "name" );
	}

	@Override
	public String desc() {
		StringBuilder sb = new StringBuilder( Messages.get( this, "desc" ) );
		for (Anomalia a : AnomaliasDoAndar.doAndarAtual()) {
			sb.append( "\n\n_" ).append( a.nome() ).append( "_: " ).append( a.desc() );
		}
		return sb.toString();
	}

	//a cópia chegou a um andar (Ganchos.entrouNoAndar)
	public static void aoEntrar( Hero hero ){
		ArrayList<Anomalia> lista = AnomaliasDoAndar.doAndarAtual();
		if (lista.isEmpty()) {
			Buff.detach( hero, AnomaliaSentida.class );
			return;
		}
		Buff.affect( hero, AnomaliaSentida.class );
		StringBuilder nomes = new StringBuilder();
		for (Anomalia a : lista) {
			if (nomes.length() > 0) nomes.append( ", " );
			nomes.append( a.nome() );
		}
		GLog.w( Messages.get( AnomaliaSentida.class, "aviso", nomes.toString() ) );
	}
}
