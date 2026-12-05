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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;

//Lampejo (ativa): some e reaparece numa casa visível a até 3+nível casas.
//Custo: o salto no espaço deixa tonto por 2 turnos.
public class Lampejo extends MutacaoAtiva {

	public static final int TONTURA = 2;

	@Override public Tipo tipo() { return Tipo.MENTAL; }
	@Override public Parte parte() { return Parte.MENTE; }
	@Override public int icone() { return IconesQudgeon.LAMPEJO; }

	public static int distancia( int nivel ){ return 3 + nivel; }

	//não é um ataque: voar, saltar no espaço ou enxergar longe não revela quem está camuflado
	@Override
	public boolean quebraInvisibilidade() {
		return false;
	}

	@Override
	public int recargaTotal( int nivel ) {
		return 16 - 2 * nivel;
	}

	@Override
	public int fomeUso() {
		return 15;
	}

	@Override
	public int alcance() {
		return distancia( nivel );
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ distancia( nivel ) };
	}

	@Override
	protected Object[] argsCusto() {
		return new Object[]{ TONTURA };
	}

	@Override
	protected boolean executar( Hero hero, Integer alvo ) {
		if (!Dungeon.level.heroFOV[alvo] || !Dungeon.level.passable[alvo]
				|| Actor.findChar( alvo ) != null || hero.rooted) {
			GLog.w( Messages.get( this, "invalido" ) );
			return false;
		}

		int origem = hero.pos;
		CellEmitter.get( origem ).burst( PurpleParticle.BURST, 14 );
		Onda.em( origem, 0xCC88FF, 2f, 0.3f );

		hero.sprite.interruptMotion();
		hero.move( alvo, false );
		hero.sprite.place( alvo );
		Dungeon.level.occupyCell( hero );

		hero.sprite.alpha( 0 );
		hero.sprite.parent.add( new AlphaTweener( hero.sprite, 1, 0.3f ) );
		hero.sprite.emitter().burst( PurpleParticle.BURST, 14 );
		hero.sprite.emitter().start( Speck.factory( Speck.LIGHT ), 0.15f, 3 );
		new Flare( 6, 20 ).color( 0xCC88FF, true ).show( hero.sprite, 0.8f );
		Onda.em( alvo, 0xCC88FF, 2.5f, 0.35f, 0.05f );
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT, 1f, 1.3f );

		Dungeon.observe();
		GameScene.updateFog();
		Buff.prolong( hero, Vertigo.class, TONTURA );
		gastarTurno( hero );
		return true;
	}
}
