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

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CamadasDoCorpo;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.watabou.utils.Random;

//Espinhos Dorsais: quem te acerta corpo a corpo leva de 1 a 1+2*nível de dano;
//armaduras exigem 1 de força a mais.
public class EspinhosDorsais extends Mutacao {

	public static final int FORCA_EXTRA = 1;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.COSTAS; }
	@Override public int icone() { return IconesQudgeon.ESPINHOS; }

	@Override
	public int camada() {
		return CamadasDoCorpo.ESPINHOS;
	}

	public static int maximo( int nivel ){
		return 1 + 2 * nivel;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ maximo( nivel ) };
	}

	@Override
	protected Object[] argsCusto() {
		return new Object[]{ FORCA_EXTRA };
	}

	public static int forcaExtra( Char ch ){
		return tem( ch, EspinhosDorsais.class ) ? FORCA_EXTRA : 0;
	}

	//chamado quando o herói é atingido
	public static void espetar( Hero hero, Char atacante, int dano ){
		int n = nivel( hero, EspinhosDorsais.class );
		if (n == 0 || atacante == null || dano <= 0 || !atacante.isAlive()) return;
		if (Dungeon.level.distance( hero.pos, atacante.pos ) > 1) return;
		int espinho = Math.round( Random.NormalIntRange( 1, maximo( n ) ) * escala( hero ) );
		atacante.damage( espinho, hero );
		if (atacante.sprite != null) {
			atacante.sprite.emitter().burst( BloodParticle.BURST, 4 );
		}
	}
}
