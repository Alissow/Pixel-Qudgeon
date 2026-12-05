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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.LagartoCarcereiro;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Rabo de Lagarto: com pouca vida o rabo se solta, o herói some por uns turnos e os inimigos perdem o rastro;
//o rabo cresce de novo com o tempo. Às vezes ele se solta antes da hora.
public class RaboDeLagarto extends Enxerto {

	public static final int RECRESCER = 150;

	//turnos até o rabo crescer de novo (0 = rabo no lugar)
	private float recrescendo = 0;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.COSTAS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return LagartoCarcereiro.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.RABO_DE_LAGARTO;
	}

	@Override
	public int camada() {
		//sem rabo, não há o que desenhar
		return recrescendo > 0 ? -1 : CamadasDoCorpo.RABO_LAGARTO;
	}

	public static int sumir( int nivel ){
		return 2 + nivel;
	}

	public static float chanceSoltar( int nivel ){
		return 0.03f + 0.02f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ sumir( nivel ), RECRESCER };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( chanceSoltar( nivel ) * 100 ) };
	}

	@Override
	public String desc() {
		String d = super.desc();
		if (recrescendo > 0) d += "\n\n" + Messages.get( this, "sem_rabo", (int)Math.ceil( recrescendo ) );
		return d;
	}

	//golpe recebido, antes do dano entrar (Hero.defenseProc)
	public static void atingido( Hero hero, Char atacante, int dano ){
		RaboDeLagarto r = hero.buff( RaboDeLagarto.class );
		if (r == null || r.recrescendo > 0 || dano <= 0) return;
		int depois = hero.HP - dano;
		if (depois > 0 && depois < hero.HT / 4) {
			r.soltar( hero, false );
		} else if (depois > 0 && Random.Float() < r.chanceInstinto( chanceSoltar( r.nivel ) )) {
			r.soltar( hero, true );
		}
	}

	private void soltar( Hero hero, boolean antesDaHora ){
		recrescendo = RECRESCER;
		Buff.affect( hero, Invisibility.class, sumir( nivel ) );
		//quem estava caçando o herói perde o rastro e vai atrás do rabo que ficou no chão
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (m.alignment == Char.Alignment.ENEMY && m.state == m.HUNTING) {
				m.beckon( hero.pos );
			}
		}
		GLog.w( Messages.get( this, antesDaHora ? "soltou_cedo" : "soltou" ) );
		if (hero.sprite != null) {
			hero.sprite.showStatus( CharSprite.WARNING, Messages.get( this, "soltou_status" ) );
			Splash.at( hero.sprite.center(), 0x7A8A5A, 6 );
		}
		Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH, 1f, 1.4f );
		atualizarCorpo( hero );
	}

	@Override
	public boolean act() {
		if (recrescendo > 0) {
			recrescendo--;
			if (recrescendo <= 0) {
				recrescendo = 0;
				if (target instanceof Hero && target.isAlive()) {
					GLog.p( Messages.get( this, "cresceu" ) );
					atualizarCorpo( (Hero) target );
				}
			}
		}
		spend( TICK );
		return true;
	}

	private static final String RECRESCENDO = "recrescendo";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( RECRESCENDO, recrescendo );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		recrescendo = bundle.getFloat( RECRESCENDO );
	}
}
