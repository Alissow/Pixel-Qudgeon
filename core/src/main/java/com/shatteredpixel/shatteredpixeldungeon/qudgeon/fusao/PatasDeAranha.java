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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.HashSet;

//Patas de Aranha: imune a teias, e quem bate de perto às vezes fica preso numa teia;
//mas quando um inimigo chega do lado, o herói às vezes congela fingindo de morto.
public class PatasDeAranha extends Enxerto {

	{
		immunities.add( Web.class );
	}

	//inimigos que já estavam do lado (não vai para o save)
	private HashSet<Integer> aoLado = null;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.PERNAS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Spinner.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.PATAS_DE_ARANHA;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.PATAS_ARANHA;
	}

	public static float chanceTeia( int nivel ){
		return 0.15f + 0.05f * nivel;
	}

	public static float chanceFingir( int nivel ){
		return 0.15f + 0.05f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ Math.round( chanceTeia( nivel ) * 100 ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( chanceFingir( nivel ) * 100 ) };
	}

	//golpe recebido (Hero.defenseProc)
	public static void atingido( Hero hero, Char atacante, int dano ){
		PatasDeAranha p = hero.buff( PatasDeAranha.class );
		if (p == null || atacante == null || !atacante.isAlive()) return;
		if (!Dungeon.level.adjacent( hero.pos, atacante.pos )) return;
		if (Random.Float() < chanceTeia( p.nivel )) {
			GameScene.add( Blob.seed( atacante.pos, 20, Web.class ) );
			GLog.p( Messages.get( PatasDeAranha.class, "teia", atacante.name() ) );
		}
	}

	@Override
	public boolean act() {
		if (target instanceof Hero && target.isAlive()) {
			Hero hero = (Hero) target;
			HashSet<Integer> agora = new HashSet<>();
			boolean novo = false;
			for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.adjacent( hero.pos, m.pos )) {
					agora.add( m.id() );
					if (aoLado != null && !aoLado.contains( m.id() )) novo = true;
				}
			}
			if (novo && hero.buff( Paralysis.class ) == null && Random.Float() < chanceInstinto( chanceFingir( nivel ) )) {
				Buff.prolong( hero, Paralysis.class, 1f );
				GLog.w( Messages.get( this, "fingiu" ) );
				if (hero.sprite != null) {
					hero.sprite.showStatus( CharSprite.WARNING, Messages.get( this, "fingiu_status" ) );
				}
			}
			aoLado = agora;
		}
		spend( TICK );
		return true;
	}
}
