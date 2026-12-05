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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;

//Olhar de Yog: o poder do Olho de Yog. Todos os inimigos à vista, perto o bastante, ficam paralisados.
//Chefes resistem: ficam paralisados por metade do tempo.
public class OlharDeYog extends MutacaoAtiva {

	public static final int COR_BOTAO = 0x5A2A6A;
	public static final int RAIO = 6;

	@Override public Tipo tipo() { return Tipo.MENTAL; }
	@Override public Parte parte() { return Parte.OLHOS; }
	@Override public int icone() { return IconesQudgeon.OLHO_DE_YOG; }

	@Override
	public int nivelMax() {
		return nivel;
	}

	@Override
	public int corDoBotao() {
		return COR_BOTAO;
	}

	@Override
	public boolean precisaAlvo() {
		return false;
	}

	public static int paralisia( int nivel ){
		return 1 + nivel;
	}

	public static int recarga( int nivel ){
		return 70 - 10 * nivel;
	}

	@Override
	public int recargaTotal( int nivel ) {
		return recarga( nivel );
	}

	@Override
	public int fomeUso() {
		return 30;
	}

	@Override
	public String desc() {
		String d = Messages.get( this, "desc", RAIO, paralisia( nivel ) );
		d += "\n\n" + Messages.get( MutacaoAtiva.class, "uso", recargaTotal( nivel ), fomeUso() );
		if (!pronta()) {
			d += "\n" + Messages.get( MutacaoAtiva.class, "faltam", (int) Math.ceil( recarga ) );
		}
		return d;
	}

	@Override
	protected boolean executar( Hero hero, Integer alvo ) {
		int n = 0;
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (!inimigo( hero, mob ) || !Dungeon.level.heroFOV[mob.pos]) continue;
			if (Dungeon.level.distance( hero.pos, mob.pos ) > RAIO) continue;
			float t = paralisia( nivel );
			if (Char.hasProp( mob, Char.Property.BOSS ) || Char.hasProp( mob, Char.Property.MINIBOSS )) {
				t = Math.max( 1f, t / 2f );
			}
			Buff.prolong( mob, Paralysis.class, t );
			if (mob.sprite != null) mob.sprite.emitter().burst( PurpleParticle.BURST, 6 );
			n++;
		}
		new Flare( 8, 32 ).color( 0x9A4ACA, true ).show( hero.sprite, 1.2f );
		Onda.em( hero.pos, 0xB070E0, 2f + RAIO * 1.2f, 0.5f );
		GameScene.flash( 0x55502070 );
		Sample.INSTANCE.play( Assets.Sounds.RAY, 1f, 0.7f );
		hero.sprite.showStatus( 0xB070E0, Messages.get( this, n > 0 ? "status" : "nada" ) );
		animarUso( hero );
		gastarTurno( hero );
		return true;
	}
}
