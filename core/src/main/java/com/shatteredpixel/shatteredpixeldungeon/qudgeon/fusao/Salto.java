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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

//Salto: o poder das Pernas de Tengu. Leva o herói a uma casa livre que ele esteja vendo.
public class Salto extends MutacaoAtiva {

	public static final int COR_BOTAO = 0x4A4A5A;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.PERNAS; }
	@Override public int icone() { return IconesQudgeon.PERNAS_DE_TENGU; }

	@Override
	public int nivelMax() {
		return nivel;
	}

	@Override
	public int corDoBotao() {
		return COR_BOTAO;
	}

	public static int alcance( int nivel ){
		return 3 + nivel;
	}

	public static int recarga( int nivel ){
		return 30 - 5 * nivel;
	}

	@Override
	public int alcance() {
		return alcance( nivel );
	}

	@Override
	public int recargaTotal( int nivel ) {
		return recarga( nivel );
	}

	@Override
	public int fomeUso() {
		return 15;
	}

	@Override
	public String desc() {
		String d = Messages.get( this, "desc", alcance( nivel ) );
		d += "\n\n" + Messages.get( MutacaoAtiva.class, "uso", recargaTotal( nivel ), fomeUso() );
		if (!pronta()) {
			d += "\n" + Messages.get( MutacaoAtiva.class, "faltam", (int) Math.ceil( recarga ) );
		}
		return d;
	}

	@Override
	protected boolean executar( Hero hero, Integer alvo ) {
		if (alvo == null || !Dungeon.level.heroFOV[alvo] || !Dungeon.level.passable[alvo]
				|| Actor.findChar( alvo ) != null) {
			GLog.w( Messages.get( this, "invalido" ) );
			return false;
		}
		PernasDeTengu.saltar( hero, alvo );
		gastarTurno( hero );
		return true;
	}
}
