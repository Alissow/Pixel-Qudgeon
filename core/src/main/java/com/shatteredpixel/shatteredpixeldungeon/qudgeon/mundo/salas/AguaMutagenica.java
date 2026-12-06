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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.salas;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PontosDeMutacao;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Água da Fonte Mutagênica (uso único, como os poços do Shattered): metade das vezes dá uma mutação,
//um quarto um defeito (que rende Pontos de Mutação), um quarto cura tudo e dá 1 Ponto de Mutação.
public class AguaMutagenica extends WellWater {

	@Override
	protected boolean affectHero( Hero hero ) {
		if (!hero.isAlive()) return false;

		Sample.INSTANCE.play( Assets.Sounds.DRINK );
		hero.sprite.emitter().burst( PurpleParticle.BURST, 16 );
		hero.interrupt();

		int r = Random.Int( 4 );
		if (r <= 1) {
			ArrayList<Class<? extends Mutacao>> m = Mutacao.sortear( hero, 1 );
			if (!m.isEmpty()) {
				GLog.p( Messages.get( this, "mutou" ) );
				Mutacao.ganhar( hero, m.get( 0 ) );
				return true;
			}
		} else if (r == 2) {
			Class<? extends Mutacao> d = Mutacao.sortearDefeito( hero );
			if (d != null) {
				GLog.w( Messages.get( this, "deformou" ) );
				Mutacao.ganhar( hero, d );
				return true;
			}
		}
		hero.HP = hero.HT;
		hero.sprite.emitter().start( Speck.factory( Speck.HEALING ), 0.4f, 4 );
		PontosDeMutacao.ganhar( hero, 1 );
		GLog.p( Messages.get( this, "aliviou" ) );
		return true;
	}

	@Override
	protected Item affectItem( Item item, int pos ) {
		return null;
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		emitter.start( PurpleParticle.BURST, 0.6f, 0 );
	}

	@Override
	public String tileDesc() {
		return Messages.get( this, "desc" );
	}
}
