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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Pernas de Tengu (raro, do chefe da prisão): pernas de salto, com penas escuras nas canelas.
//O poder Salto leva o herói a uma casa à vista. Instinto: inquieto como o Tengu, às vezes salta sozinho
//para uma casa perto quando leva um golpe.
public class PernasDeTengu extends Enxerto {

	public static final int SALTO_SOZINHO = 3;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.PERNAS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Tengu.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.PERNAS_DE_TENGU;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.PERNAS_TENGU;
	}

	@Override
	public boolean raro() {
		return true;
	}

	@Override
	public int cargaPorNivel() {
		return 2;
	}

	@Override
	public Class<? extends MutacaoAtiva> poder() {
		return Salto.class;
	}

	public static float chanceInquieto( int nivel ){
		return 0.06f + 0.02f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ Salto.alcance( nivel ), Salto.recarga( nivel ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( chanceInquieto( nivel ) * 100 ), SALTO_SOZINHO };
	}

	//golpe recebido (Hero.defenseProc)
	public static void atingido( Hero hero, Char atacante, int dano ){
		PernasDeTengu p = hero.buff( PernasDeTengu.class );
		if (p == null || dano <= 0 || hero.rooted || hero.paralysed > 0) return;
		if (Random.Float() >= p.chanceInstinto( chanceInquieto( p.nivel ) )) return;

		ArrayList<Integer> casas = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (Dungeon.level.distance( hero.pos, c ) > SALTO_SOZINHO || c == hero.pos) continue;
			if (!Dungeon.level.passable[c] || Dungeon.level.avoid[c] || Actor.findChar( c ) != null) continue;
			casas.add( c );
		}
		if (casas.isEmpty()) return;
		saltar( hero, Random.element( casas ) );
		GLog.w( Messages.get( PernasDeTengu.class, "saltou" ) );
		if (hero.sprite != null) {
			hero.sprite.showStatus( CharSprite.WARNING, Messages.get( PernasDeTengu.class, "saltou_status" ) );
		}
	}

	//o salto do Tengu: some numa nuvem e aparece no destino
	public static void saltar( Hero hero, int destino ){
		hero.interrupt();
		CellEmitter.get( hero.pos ).burst( Speck.factory( Speck.WOOL ), 6 );
		ScrollOfTeleportation.appear( hero, destino );
		CellEmitter.get( destino ).burst( Speck.factory( Speck.WOOL ), 6 );
		Dungeon.level.occupyCell( hero );
		Dungeon.observe();
		GameScene.updateFog();
	}
}
