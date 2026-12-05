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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.watabou.noosa.audio.Sample;

//Pele Camaleônica (ativa): fica invisível por 4+2*nível turnos.
//Custo: a pele fina absorve 1 de dano a menos por golpe.
public class PeleCamaleonica extends MutacaoAtiva {

	public static final int ARMADURA = 1;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.PELE; }
	@Override public int icone() { return IconesQudgeon.PELE_CAMALEONICA; }

	public static int duracao( int nivel ){ return 4 + 2 * nivel; }

	@Override
	public int recargaTotal( int nivel ) {
		return 40 - 4 * nivel;
	}

	@Override
	public int fomeUso() {
		return 15;
	}

	@Override
	public boolean precisaAlvo() {
		return false;
	}

	@Override
	public boolean quebraInvisibilidade() {
		return false;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ duracao( nivel ) };
	}

	@Override
	protected Object[] argsCusto() {
		return new Object[]{ ARMADURA };
	}

	public static int armaduraPerdida( Char ch ){
		return tem( ch, PeleCamaleonica.class ) ? ARMADURA : 0;
	}

	@Override
	protected boolean executar( Hero hero, Integer alvo ) {
		Buff.affect( hero, Invisibility.class, duracao( nivel ) );
		hero.sprite.emitter().burst( SmokeParticle.FACTORY, 10 );
		hero.sprite.emitter().burst( Speck.factory( Speck.LIGHT ), 6 );
		Onda.em( hero.pos, 0x88DDAA, 2f, 0.5f );
		Sample.INSTANCE.play( Assets.Sounds.MELD );
		animarUso( hero );
		gastarTurno( hero );
		return true;
	}
}
