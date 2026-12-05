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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.SonsQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

//Sprites dos robôs, desenhados por tools/qudgeon/robos.py: uma linha de quadros 16x16 por chassi
//em sprites/qudgeon_robos.png (20 quadros por linha). A animação "zap" é o disparo do Faísca,
//a barreira do Zelador e a sirene da Sentinela.
public abstract class RoboSprite extends MobSprite {

	public static final String FOLHA = "sprites/qudgeon_robos.png";
	public static final int POR_LINHA = 20;

	protected TextureFilm quadros;

	protected RoboSprite( int linha ){
		super();
		texture( FOLHA );
		quadros = new TextureFilm( texture, 16, 16 );
		int c = linha * POR_LINHA;
		montar( c );
		play( idle );
	}

	protected abstract void montar( int c );

	protected void quadros( Animation a, int c, int... indices ){
		Object[] ids = new Object[indices.length];
		for (int i = 0; i < indices.length; i++) ids[i] = c + indices[i];
		a.frames( quadros, ids );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == zap) {
			idle();
		}
		super.onComplete( anim );
	}

	//faíscas amarelas em vez de sangue
	@Override
	public int blood() {
		return 0xFFFFD84A;
	}

	public static class FaiscaSprite extends RoboSprite {

		public FaiscaSprite(){
			super( 0 );
		}

		@Override
		protected void montar( int c ) {
			idle = new Animation( 6, true );
			quadros( idle, c, 0, 1, 2, 1, 0, 3 );
			run = new Animation( 14, true );
			quadros( run, c, 4, 5, 6, 7 );
			attack = new Animation( 14, false );
			quadros( attack, c, 8, 9, 10 );
			zap = new Animation( 12, false );
			quadros( zap, c, 8, 9, 9, 10 );
			die = new Animation( 10, false );
			quadros( die, c, 11, 12, 13, 14, 15 );
		}

		@Override
		public void zap( int cell ) {
			Char alvo = Actor.findChar( cell );
			//o arco sai do olho, não do meio do desenho
			PointF olho = center();
			olho.x += (flipHorizontal ? -3 : 3) * scale.x;
			Callback depois = new Callback() {
				@Override
				public void call() {
					if (ch != null) ch.next();
				}
			};
			if (alvo != null && alvo.sprite != null) {
				parent.add( new Lightning( olho, alvo.sprite.destinationCenter(), depois ) );
			} else {
				parent.add( new Lightning( olho, cell, depois ) );
			}
			Sample.INSTANCE.play( SonsQudgeon.ARCO, 0.8f );
			super.zap( cell );
		}
	}

	public static class ZeladorSprite extends RoboSprite {

		public ZeladorSprite(){
			super( 1 );
		}

		@Override
		protected void montar( int c ) {
			idle = new Animation( 5, true );
			quadros( idle, c, 0, 1, 2, 3 );
			run = new Animation( 12, true );
			quadros( run, c, 4, 5, 6, 7 );
			attack = new Animation( 12, false );
			quadros( attack, c, 8, 9, 0 );
			zap = new Animation( 8, false );
			quadros( zap, c, 10, 11, 11, 10 );
			die = new Animation( 10, false );
			quadros( die, c, 12, 13, 14, 15 );
		}
	}

	public static class SentinelaSprite extends RoboSprite {

		public SentinelaSprite(){
			super( 2 );
		}

		@Override
		protected void montar( int c ) {
			idle = new Animation( 3, true );
			quadros( idle, c, 0, 1, 2, 1 );
			run = new Animation( 10, true );
			quadros( run, c, 4, 5, 6, 7 );
			attack = new Animation( 12, false );
			quadros( attack, c, 8, 8, 9, 10 );
			zap = new Animation( 8, false );
			quadros( zap, c, 11, 12, 11, 12, 11, 12 );
			die = new Animation( 8, false );
			quadros( die, c, 13, 14, 15, 16 );
		}
	}
}
