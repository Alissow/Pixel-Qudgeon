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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

//Mão do Rei (raro, do Rei dos Anões): a mão morta que ainda se mexe pela magia do rei, com o anel dele.
//Quem morre pelos golpes do herói às vezes se levanta como servo esqueleto por um tempo.
//Instinto: o elo do rei. Metade do dano que o servo leva passa para o herói.
public class MaoDoRei extends Enxerto {

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.BRACOS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return DwarfKing.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.MAO_DO_REI;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.MAO_REI;
	}

	@Override
	public boolean raro() {
		return true;
	}

	@Override
	public int cargaPorNivel() {
		return 2;
	}

	public static float chanceServo( int nivel ){
		return 0.10f + 0.05f * nivel;
	}

	public static int duracao( int nivel ){
		return 15 + 5 * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ Math.round( chanceServo( nivel ) * 100 ), duracao( nivel ) };
	}

	//golpe corpo a corpo do herói que acertou (Hero.attackProc): marca o alvo, para saber quem matou
	public static void atacou( Hero hero, Char alvo ){
		if (hero.buff( MaoDoRei.class ) == null || !(alvo instanceof Mob)) return;
		if (Char.hasProp( alvo, Char.Property.BOSS ) || Char.hasProp( alvo, Char.Property.MINIBOSS )) return;
		Buff.affect( alvo, Marca.class, 1f );
	}

	//um inimigo morreu (Ganchos.inimigoMorreu)
	public static void aoMorrer( Mob mob ){
		final Hero hero = Dungeon.hero;
		if (hero == null || mob.buff( Marca.class ) == null) return;
		MaoDoRei mao = hero.buff( MaoDoRei.class );
		if (mao == null || ServoDoRei.ativo() != null) return;
		if (Random.Float() >= chanceServo( mao.nivel )) return;

		final int pos = mob.pos;
		final int turnos = duracao( mao.nivel );
		//o corpo ainda ocupa a casa: o servo se levanta logo depois
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove( this );
				if (hero.isAlive() && ServoDoRei.levantar( pos, turnos, hero )) {
					GLog.p( Messages.get( MaoDoRei.class, "levantou" ) );
				}
				return true;
			}
		} );
	}

	//alvo atingido pela mão nesta rodada
	public static class Marca extends FlavourBuff {
		{
			type = buffType.NEUTRAL;
		}
	}
}
