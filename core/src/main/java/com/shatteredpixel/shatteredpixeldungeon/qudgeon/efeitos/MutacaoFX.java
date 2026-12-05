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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.PointF;

//Efeito de quando o corpo muda: uma dupla hélice de luz sobe em volta do herói,
//com clarão e anel na cor do tipo da mutação.
public class MutacaoFX {

	public static void ganho( Hero hero, Mutacao m ){
		CharSprite s = hero.sprite;
		if (s == null || s.parent == null) return;
		int cor = m.tipo().cor;

		s.parent.add( new Helice( s, cor, 1.4f, 7f ) );
		new Flare( 7, 26 ).color( cor, true ).show( s, 1.6f );
		Onda.em( hero.pos, cor, 3.5f, 0.6f );
		Onda.em( hero.pos, 0xFFFFFF, 2f, 0.4f, 0.15f );
		s.showStatus( cor, m.name() );
		GameScene.flash( 0x55000000 | cor );
		PixelScene.shake( m.tipo() == Mutacao.Tipo.DEFEITO ? 2 : 1, 0.4f );
	}

	public static void evolucao( Hero hero, Mutacao m ){
		CharSprite s = hero.sprite;
		if (s == null || s.parent == null) return;
		int cor = m.tipo().cor;

		s.parent.add( new Helice( s, 0xFFE070, 1.0f, 9f ) );
		new Flare( 9, 32 ).color( 0xFFE070, true ).show( s, 1.2f );
		Onda.em( hero.pos, cor, 2.5f, 0.5f );
		s.emitter().burst( Speck.factory( Speck.STAR ), 8 );
		s.showStatus( 0xFFE070, Messages.get( Mutacao.class, "nivel_status", m.nivel ) );
	}

	//dois fios de partículas que sobem girando, como uma molécula de DNA
	public static class Helice extends Group {

		private static final float INTERVALO = 0.025f;

		private final CharSprite alvo;
		private final int cor;
		private final float vida;
		private final float raio;
		private float tempo;
		private float acumulado;

		public Helice( CharSprite alvo, int cor, float vida, float raio ){
			this.alvo = alvo;
			this.cor = cor;
			this.vida = vida;
			this.raio = raio;
		}

		@Override
		public void update() {
			super.update();
			tempo += Game.elapsed;
			if (tempo < vida) {
				acumulado += Game.elapsed;
				while (acumulado >= INTERVALO) {
					acumulado -= INTERVALO;
					soltar();
				}
			} else if (countLiving() == 0) {
				killAndErase();
			}
		}

		private void soltar(){
			PointF c = alvo.center();
			float base = alvo.y + alvo.height;
			float fase = tempo * 9f;
			for (int fio = 0; fio < 2; fio++) {
				Fio p = (Fio) recycle( Fio.class );
				p.reset( c.x, base, fase + fio * (float)Math.PI, raio,
						fio == 0 ? cor : 0xFFFFFF );
			}
		}

		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}
	}

	public static class Fio extends PixelParticle {

		private float cx;
		private float angulo;
		private float raio;

		public void reset( float cx, float y, float angulo, float raio, int cor ){
			super.reset( cx, y, cor, 2f, 0.9f );
			this.cx = cx;
			this.angulo = angulo;
			this.raio = raio;
			speed.set( 0, -22f );
		}

		@Override
		public void update() {
			super.update();
			angulo += 7f * Game.elapsed;
			float profundidade = (float)Math.sin( angulo );
			x = cx + (float)Math.cos( angulo ) * raio;
			//o fio de trás fica mais apagado, dando a ilusão de volume
			am = (left / lifespan) * (0.55f + 0.45f * profundidade);
			size( 1f + (profundidade + 1f) * 0.6f );
		}
	}
}
