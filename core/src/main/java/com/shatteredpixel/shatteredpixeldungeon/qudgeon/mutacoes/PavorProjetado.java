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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//Pavor Projetado (ativa): um grito mental fere e aterroriza os inimigos visíveis a até 3+nível casas.
//Custo: pesadelos, regenera 15% mais devagar.
public class PavorProjetado extends MutacaoAtiva {

	public static final float REGENERACAO = 0.85f;

	@Override public Tipo tipo() { return Tipo.MENTAL; }
	@Override public Parte parte() { return Parte.MENTE; }
	@Override public int icone() { return IconesQudgeon.PAVOR; }

	public static int raio( int nivel ){ return 3 + nivel; }
	public static int duracao( int nivel ){ return 3 + nivel; }
	public static int danoMax( int nivel ){ return 2 + nivel; }

	@Override
	public int recargaTotal( int nivel ) {
		return 35 - 3 * nivel;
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
		return new Object[]{ raio( nivel ), danoMax( nivel ), duracao( nivel ) };
	}

	public static float regeneracao( Char ch ){
		return tem( ch, PavorProjetado.class ) ? REGENERACAO : 1f;
	}

	@Override
	protected boolean executar( Hero hero, Integer alvo ) {
		int n = nivel;
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (!inimigo( hero, mob ) || !Dungeon.level.heroFOV[mob.pos]) continue;
			if (Dungeon.level.distance( hero.pos, mob.pos ) > raio( n )) continue;
			mob.damage( Math.round( Random.NormalIntRange( 1, danoMax( n ) ) * escala( hero ) ), this );
			if (mob.isAlive()) {
				Buff.prolong( mob, Terror.class, duracao( n ) ).object = hero.id();
				if (mob.sprite != null) mob.sprite.emitter().burst( Speck.factory( Speck.SCREAM ), 1 );
			}
		}

		new Flare( 10, 40 ).color( 0xFF3366, true ).show( hero.sprite, 1.2f );
		for (int i = 0; i < 3; i++) {
			Onda.em( hero.pos, i == 1 ? 0xFFFFFF : 0xDD44AA, 2f + raio( n ) * 1.2f, 0.5f, i * 0.12f );
		}
		hero.sprite.emitter().burst( Speck.factory( Speck.SCREAM ), 3 );
		Sample.INSTANCE.play( Assets.Sounds.CHALLENGE, 1f, 1.2f );
		GameScene.flash( 0x55AA2266 );
		PixelScene.shake( 3, 0.5f );
		animarUso( hero );
		gastarTurno( hero );
		return true;
	}
}
