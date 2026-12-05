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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;

//Clarividência (ativa): a mente sai do corpo e mapeia tudo num raio de 5+2*nível casas;
//no nível 3 acha passagens secretas, e no 4 também mostra os seres do andar por alguns turnos.
//Custo: os olhos voltados para dentro enxergam 1 casa a menos.
public class Clarividencia extends MutacaoAtiva {

	public static final int VISAO_PERDIDA = 1;

	@Override public Tipo tipo() { return Tipo.MENTAL; }
	@Override public Parte parte() { return Parte.MENTE; }
	@Override public int icone() { return IconesQudgeon.CLARIVIDENCIA; }

	public static int raio( int nivel ){ return 5 + 2 * nivel; }

	//não é um ataque: voar, saltar no espaço ou enxergar longe não revela quem está camuflado
	@Override
	public boolean quebraInvisibilidade() {
		return false;
	}

	@Override
	public int recargaTotal( int nivel ) {
		return 60 - 6 * nivel;
	}

	@Override
	public boolean precisaAlvo() {
		return false;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ raio( nivel ) };
	}

	@Override
	protected Object[] argsCusto() {
		return new Object[]{ VISAO_PERDIDA };
	}

	public static int visaoPerdida( Char ch ){
		return tem( ch, Clarividencia.class ) ? VISAO_PERDIDA : 0;
	}

	@Override
	protected boolean executar( Hero hero, Integer alvo ) {
		int n = nivel;
		MembranaDeEco.revelar( hero.pos, raio( n ), n >= 3 );
		if (n >= 4) {
			Buff.affect( hero, MindVision.class, 2 + n );
		}

		new Flare( 12, 48 ).color( 0x66DDFF, true ).show( hero.sprite, 1.5f );
		for (int i = 0; i < 4; i++) {
			Onda.em( hero.pos, i % 2 == 0 ? 0x66DDFF : 0xFFFFFF, raio( n ) * 2.2f, 0.9f, i * 0.18f );
		}
		hero.sprite.emitter().burst( Speck.factory( Speck.DISCOVER ), 8 );
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT, 1f, 0.7f );
		Sample.INSTANCE.play( Assets.Sounds.SCAN );
		GameScene.flash( 0x3366DDFF );
		Dungeon.observe();
		GameScene.updateFog();
		animarUso( hero );
		gastarTurno( hero );
		return true;
	}
}
