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
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.WindParticle;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.watabou.noosa.audio.Sample;

//Asas de Membrana (ativa): voa por 6+3*nível turnos, passando por cima de abismos, armadilhas e água.
//Custo: ossos ocos, recebe 10% a mais de dano.
public class AsasDeMembrana extends MutacaoAtiva {

	public static final float DANO_RECEBIDO = 1.1f;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.COSTAS; }
	@Override public int icone() { return IconesQudgeon.ASAS; }

	@Override
	public int camada() {
		return CamadasDoCorpo.ASAS;
	}

	public static int duracao( int nivel ){ return 6 + 3 * nivel; }

	//não é um ataque: voar, saltar no espaço ou enxergar longe não revela quem está camuflado
	@Override
	public boolean quebraInvisibilidade() {
		return false;
	}

	@Override
	public int recargaTotal( int nivel ) {
		return 50 - 5 * nivel;
	}

	@Override
	public int fomeUso() {
		return 25;
	}

	@Override
	public boolean precisaAlvo() {
		return false;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ duracao( nivel ) };
	}

	public static float danoRecebido( Char ch ){
		return tem( ch, AsasDeMembrana.class ) ? DANO_RECEBIDO : 1f;
	}

	@Override
	protected boolean executar( Hero hero, Integer alvo ) {
		Buff.affect( hero, Levitation.class, duracao( nivel ) );
		CellEmitter.bottom( hero.pos ).burst( Speck.factory( Speck.DUST ), 8 );
		hero.sprite.emitter().burst( WindParticle.FACTORY, 12 );
		hero.sprite.emitter().burst( Speck.factory( Speck.JET ), 6 );
		Onda.em( hero.pos, 0xBBDDFF, 2.5f, 0.4f );
		Sample.INSTANCE.play( Assets.Sounds.PUFF, 1f, 0.7f );
		animarUso( hero );
		gastarTurno( hero );
		return true;
	}
}
