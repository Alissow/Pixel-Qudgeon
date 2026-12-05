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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.chefes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Amostra;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

//Os chefes do Pixel Qudgeon também passaram pela fusão: cada um carrega dois enxertos de bichos da própria
//região (ou de antes dela), que aparecem no sprite e mudam a luta, cada um com uma brecha.
//Ao morrer, cada chefe deixa uma amostra rara do próprio tecido, que vira um enxerto raro na Cuba.
public class QuimerasDosChefes {

	@SuppressWarnings("unchecked")
	public static List<Class<? extends EnxertoDeChefe>> enxertos( Mob m ){
		if (m instanceof Goo) {
			return Arrays.asList( PincaDoChefe.class, RaboDeRatoDoChefe.class );
		} else if (m instanceof Tengu) {
			return Arrays.asList( RaboDeLagartoDoChefe.class, EscamasDoChefe.class );
		} else if (m instanceof DM300) {
			return Arrays.asList( CarapacaDoChefe.class, PatasDoChefe.class );
		} else if (m instanceof DwarfKing) {
			return Arrays.asList( CouroDoChefe.class, OlhosDeCorvoDoChefe.class );
		} else if (m instanceof YogDzewa) {
			return Arrays.asList( OlhoMalignoDoChefe.class, CaudaDoChefe.class );
		}
		return new ArrayList<>();
	}

	//chamado quando o bicho entra na lista de atores (Mob.onAdd), na criação do andar e a cada carregamento.
	//Os enxertos entram um instante depois, porque o Tengu recusa buffs antes de estar entre os personagens.
	public static void preparar( final Mob m ){
		final List<Class<? extends EnxertoDeChefe>> lista = enxertos( m );
		if (lista.isEmpty() || !m.buffs( EnxertoDeChefe.class ).isEmpty()) return;

		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				if (!m.isAlive() || !m.buffs( EnxertoDeChefe.class ).isEmpty()) {
					Actor.remove( this );
					return true;
				}
				if (!Actor.chars().contains( m )) {
					//fora do andar agora (o Tengu sai e volta entre as fases): tenta de novo depois
					spend( TICK );
					return true;
				}
				for (Class<? extends EnxertoDeChefe> c : lista) {
					Buff.affect( m, c );
				}
				Actor.remove( this );
				return true;
			}
		} );
	}

	//o enxerto raro que este chefe deixa, ou null
	public static Class<? extends Enxerto> raroDe( Mob m ){
		Class<? extends Enxerto> e = Enxerto.doBicho( m.getClass() );
		if (e != null && Enxerto.exemplo( e ).raro()) return e;
		return null;
	}

	//chefe morreu (Ganchos.inimigoMorreu): a amostra rara sempre cai
	public static void aoMorrer( Mob m ){
		Class<? extends Enxerto> raro = raroDe( m );
		if (raro == null || Dungeon.level == null) return;
		Dungeon.level.drop( new Amostra( raro ), m.pos ).sprite.drop();
		GLog.p( Messages.get( QuimerasDosChefes.class, "amostra_rara", Enxerto.exemplo( raro ).nomeDoBicho() ) );
	}
}
