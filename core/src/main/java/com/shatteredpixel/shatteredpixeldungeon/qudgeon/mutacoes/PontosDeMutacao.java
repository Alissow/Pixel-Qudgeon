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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.MutacaoIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

//Pontos de Mutação da cópia: 1 a cada nível que o herói sobe, 3 por defeito aceito.
//Gastos para evoluir mutações. Não voltam para o Abrigo.
public class PontosDeMutacao extends Buff {

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	public int pontos = 0;

	public static int pontos( Char ch ){
		PontosDeMutacao p = ch.buff( PontosDeMutacao.class );
		return p == null ? 0 : p.pontos;
	}

	public static void ganhar( Hero hero, int n ){
		Buff.affect( hero, PontosDeMutacao.class ).pontos += n;
		MutacaoIndicator.atualizar();
	}

	public static void gastar( Hero hero, int n ){
		PontosDeMutacao p = Buff.affect( hero, PontosDeMutacao.class );
		p.pontos = Math.max( 0, p.pontos - n );
		MutacaoIndicator.atualizar();
	}

	//chamado quando o herói sobe de nível
	public static void subiuDeNivel( Hero hero ){
		ganhar( hero, 1 );
		GLog.p( Messages.get( PontosDeMutacao.class, "ganhou", pontos( hero ) ) );
	}

	private static final String PONTOS = "pontos";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PONTOS, pontos );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		pontos = bundle.getInt( PONTOS );
	}
}
