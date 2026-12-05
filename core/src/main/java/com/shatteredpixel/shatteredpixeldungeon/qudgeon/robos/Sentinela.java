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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.SonsQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

//Sentinela: robô de esteiras, lento de matar. Bate forte com o martelo e, quando vê inimigos,
//liga a sirene: por alguns turnos todos que estão perto vão atrás dele em vez do herói.
public class Sentinela extends Robo {

	public static final int RECARGA_SIRENE = 20;
	public static final float DURACAO_SIRENE = 6f;
	public static final int ALCANCE_SIRENE = 5;

	{
		spriteClass = RoboSprite.SentinelaSprite.class;
	}

	@Override
	public Chassi chassi() {
		return Chassi.SENTINELA;
	}

	@Override protected int vidaBase( int n )     { return 20 + 5 * n; }
	@Override protected int evasaoBase( int n )   { return 2 + n / 2; }
	@Override protected int precisaoBase( int n ) { return n + 9; }
	@Override protected int danoMin( int n )      { return 2 + n / 3; }
	@Override protected int danoMax( int n )      { return 5 + (3 * n) / 4; }
	@Override protected int armaduraMin( int n )  { return 1 + n / 5; }
	@Override protected int armaduraMax( int n )  { return 3 + n / 2; }

	@Override
	protected boolean especial() {
		ArrayList<Mob> perto = inimigosVisiveis( ALCANCE_SIRENE );
		if (perto.isEmpty()) return false;
		//só vale a pena se algum deles já está brigando
		boolean briga = false;
		for (Mob m : perto) {
			if (m.state == m.HUNTING) {
				briga = true;
				break;
			}
		}
		if (!briga) return false;

		Buff.prolong( this, StoneOfAggression.Aggression.class, DURACAO_SIRENE );
		for (Mob m : perto) {
			m.aggro( this );
		}
		recarga = RECARGA_SIRENE;

		if (sprite != null) {
			sprite.zap( pos );
			sprite.showStatus( CharSprite.WARNING, Messages.get( Sentinela.class, "sirene" ) );
			Onda.em( pos, 0xFF4030, 3f, 0.6f );
			Onda.em( pos, 0xFF8A70, 4.5f, 0.7f, 0.25f );
		}
		Sample.INSTANCE.play( SonsQudgeon.SIRENE );
		spend( TICK );
		return true;
	}
}
