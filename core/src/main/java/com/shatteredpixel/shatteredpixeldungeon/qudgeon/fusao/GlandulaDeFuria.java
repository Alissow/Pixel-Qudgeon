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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

//Glândula de Fúria: uma vez por andar, em vez de morrer o herói fica com 1 de vida e um escudo que derrete;
//depois da fúria vem a ressaca (fraqueza).
public class GlandulaDeFuria extends Enxerto {

	//andar em que a fúria já foi usada (-1 = pronta)
	private int andarUsado = -1;
	private int ramoUsado = 0;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.ORGAOS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Brute.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.GLANDULA_DE_FURIA;
	}

	public static float escudo( int nivel ){
		return 0.20f + 0.10f * nivel;
	}

	public static int ressaca( int nivel ){
		return 10 + 5 * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ Math.round( escudo( nivel ) * 100 ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ ressaca( nivel ) };
	}

	public boolean pronta(){
		return andarUsado != Dungeon.depth || ramoUsado != Dungeon.branch;
	}

	@Override
	public String desc() {
		return super.desc() + "\n\n" + Messages.get( this, pronta() ? "pronta" : "usada" );
	}

	//chamado no começo de Hero.die: se a fúria segura a morte, o herói continua vivo
	public static boolean evitarMorte( Hero hero ){
		GlandulaDeFuria g = hero.buff( GlandulaDeFuria.class );
		if (g == null || !g.pronta()) return false;

		g.andarUsado = Dungeon.depth;
		g.ramoUsado = Dungeon.branch;
		hero.HP = 1;
		GLog.n( Messages.get( GlandulaDeFuria.class, "furia" ) );
		Buff.affect( hero, Barrier.class ).setShield( Math.max( 1, Math.round( hero.HT * escudo( g.nivel ) ) ) );
		//a ressaca dura mais quanto mais misturado o corpo estiver
		Buff.affect( hero, Weakness.class, ressaca( g.nivel ) * estado( hero ).fator );

		if (hero.sprite != null) {
			hero.sprite.showStatus( CharSprite.NEGATIVE, Messages.get( GlandulaDeFuria.class, "furia_status" ) );
			hero.sprite.emitter().burst( Speck.factory( Speck.HEALING ), 6 );
		}
		GameScene.flash( 0x80FF2020 );
		Sample.INSTANCE.play( Assets.Sounds.CHALLENGE, 1f, 0.8f );
		return true;
	}

	private static final String ANDAR = "andar_usado";
	private static final String RAMO = "ramo_usado";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ANDAR, andarUsado );
		bundle.put( RAMO, ramoUsado );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		andarUsado = bundle.contains( ANDAR ) ? bundle.getInt( ANDAR ) : -1;
		ramoUsado = bundle.getInt( RAMO );
	}
}
