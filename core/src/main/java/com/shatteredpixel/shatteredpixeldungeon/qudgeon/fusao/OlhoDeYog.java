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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.HashSet;

//Olho de Yog (raro, de Yog-Dzewa): um olho do deus antigo no lugar de um dos seus. Enxerga um pouco mais longe,
//e o poder Olhar de Yog paralisa todos os inimigos à vista. Instinto: o olho às vezes se fixa num inimigo
//que acabou de aparecer, e você fica um turno parado encarando.
public class OlhoDeYog extends Enxerto {

	private HashSet<Integer> vistos;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.OLHOS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return YogDzewa.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.OLHO_DE_YOG;
	}

	@Override
	public int camada() {
		switch (CamadasDoCorpo.cabeca( target )) {
			case CamadasDoCorpo.CABECA_CAO:     return CamadasDoCorpo.OLHO_YOG_CAO;
			case CamadasDoCorpo.CABECA_MORCEGO: return CamadasDoCorpo.OLHO_YOG_MORCEGO;
			default:                            return CamadasDoCorpo.OLHO_YOG;
		}
	}

	@Override
	public boolean raro() {
		return true;
	}

	@Override
	public int cargaPorNivel() {
		return 2;
	}

	@Override
	public Class<? extends MutacaoAtiva> poder() {
		return OlharDeYog.class;
	}

	public static final int VISAO = 1;

	public static float chanceEncarar( int nivel ){
		return 0.08f + 0.02f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ VISAO, OlharDeYog.RAIO, OlharDeYog.paralisia( nivel ), OlharDeYog.recarga( nivel ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( chanceEncarar( nivel ) * 100 ) };
	}

	//casas de visão a mais (Level.updateFieldOfView)
	public static int visaoExtra( Char ch ){
		return nivel( ch, OlhoDeYog.class ) > 0 ? VISAO : 0;
	}

	@Override
	public boolean act() {
		if (target instanceof Hero && target.isAlive()) {
			Hero hero = (Hero) target;
			HashSet<Integer> agora = new HashSet<>();
			boolean novo = false;
			for (Mob m : hero.getVisibleEnemies()) {
				agora.add( m.id() );
				if (vistos != null && !vistos.contains( m.id() )) novo = true;
			}
			if (novo && hero.buff( Paralysis.class ) == null && Random.Float() < chanceInstinto( chanceEncarar( nivel ) )) {
				Buff.prolong( hero, Paralysis.class, 1f );
				GLog.w( Messages.get( this, "encarou" ) );
				if (hero.sprite != null) {
					hero.sprite.showStatus( CharSprite.WARNING, Messages.get( this, "encarou_status" ) );
				}
			}
			vistos = agora;
		}
		spend( TICK );
		return true;
	}
}
