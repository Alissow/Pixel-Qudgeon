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
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//Animação da montagem: engrenagens, placas, parafusos, molas e fios saem da mochila do herói,
//voam em arco até a casa do robô e, quando a última chega, o robô acende no meio de faíscas.
//Ao desmontar, as peças fazem o caminho de volta.
public class Montagem extends Image {

	private static final int TIPOS = 6;
	private static final float VOO = 0.45f;
	private static final int PECAS = 9;

	private static TextureFilm film;

	private final PointF de;
	private final PointF ate;
	private final float atraso;
	private final float altura;
	private final CharSprite acender;
	private float tempo;

	private Montagem( PointF de, PointF ate, float atraso, CharSprite acender ){
		super( RoboSprite.FOLHA );
		if (film == null) {
			film = new TextureFilm( TextureCache.get( RoboSprite.FOLHA ), 16, 16 );
		}
		frame( film.get( 3 * RoboSprite.POR_LINHA + Random.Int( TIPOS ) ) );
		origin.set( width / 2f, height / 2f );
		this.de = de;
		this.ate = ate;
		this.atraso = atraso;
		this.altura = Random.Float( 8, 18 );
		this.acender = acender;
		angularSpeed = Random.Float( -720, 720 );
		visible = false;
		posicionar( 0 );
	}

	private void posicionar( float p ){
		float suave = p * p * (3 - 2 * p);
		float px = de.x + (ate.x - de.x) * suave;
		float py = de.y + (ate.y - de.y) * suave - (float)Math.sin( p * Math.PI ) * altura;
		x = px - width / 2f;
		y = py - height / 2f;
	}

	@Override
	public void update() {
		super.update();
		tempo += Game.elapsed;
		float p = (tempo - atraso) / VOO;
		if (p < 0) return;
		if (p >= 1) {
			if (acender != null) acende( acender );
			killAndErase();
			return;
		}
		visible = true;
		posicionar( p );
	}

	private static void acende( CharSprite s ){
		s.alpha( 1f );
		s.flash();
		s.centerEmitter().burst( SparkParticle.FACTORY, 16 );
		if (s.ch != null) Onda.em( s.ch.pos, 0x5FD6E0, 2.5f, 0.45f );
		Sample.INSTANCE.play( SonsQudgeon.ROBO_LIGA );
	}

	private static PointF espalhar( PointF p, float raio ){
		return new PointF( p.x + Random.Float( -raio, raio ), p.y + Random.Float( -raio, raio ) );
	}

	//peças do herói para o robô; o robô fica apagado até a última chegar
	public static void montar( CharSprite heroi, CharSprite robo ){
		PointF de = heroi.center();
		PointF ate = robo.center();
		for (int i = 0; i < PECAS; i++) {
			float atraso = i * 0.05f;
			GameScene.effect( new Montagem( espalhar( de, 4 ), espalhar( ate, 2 ), atraso,
					i == PECAS - 1 ? robo : null ) );
		}
	}

	//peças do robô de volta para o herói
	public static void desfazer( CharSprite robo, CharSprite heroi ){
		if (heroi == null) return;
		PointF de = robo.center();
		PointF ate = heroi.center();
		for (int i = 0; i < PECAS; i++) {
			GameScene.effect( new Montagem( espalhar( de, 4 ), espalhar( ate, 2 ), i * 0.04f, null ) );
		}
	}
}
