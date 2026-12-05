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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Morador;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.RetratoMorador;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//Os moradores presentes no Abrigo, lado a lado, logo abaixo do título.
//Tocar num morador abre a conversa; o "!" marca quem tem novidade (apresentação ou missão para entregar).
public class FaixaMoradores extends Component {

	public static final int ALTURA = 25;

	private final ArrayList<BotaoMorador> botoes = new ArrayList<>();

	public FaixaMoradores(){
		super();
		for (Morador m : Morador.values()) {
			if (!m.presente()) continue;
			BotaoMorador b = new BotaoMorador( m );
			add( b );
			botoes.add( b );
		}
	}

	public boolean vazia(){
		return botoes.isEmpty();
	}

	@Override
	protected void layout() {
		super.layout();
		if (botoes.isEmpty()) return;
		//cada morador ocupa no máximo 44 de largura, centralizados
		float cada = Math.min( 44, width / botoes.size() );
		float x = this.x + (width - cada * botoes.size()) / 2f;
		for (BotaoMorador b : botoes) {
			b.setRect( x, y, cada, height );
			x += cada;
		}
	}

	private static class BotaoMorador extends Button {

		private final Morador morador;
		private RetratoMorador retrato;
		private RenderedTextBlock nome;
		private RenderedTextBlock marcador;

		BotaoMorador( Morador m ){
			super();
			morador = m;

			retrato = new RetratoMorador( m );
			add( retrato );

			nome.text( m.texto( "curto" ) );
			nome.hardlight( m.cor );
		}

		@Override
		protected void createChildren() {
			super.createChildren();

			nome = PixelScene.renderTextBlock( 6 );
			add( nome );

			marcador = PixelScene.renderTextBlock( "!", 8 );
			marcador.hardlight( Window.TITLE_COLOR );
			add( marcador );
		}

		@Override
		protected void layout() {
			super.layout();

			retrato.x = x + (width - retrato.width()) / 2f;
			retrato.y = y;
			PixelScene.align( retrato );

			nome.setPos( x + (width - nome.width()) / 2f, retrato.y + retrato.height() + 2 );
			PixelScene.align( nome );

			marcador.setPos( retrato.x + retrato.width(), y - 1 );
			PixelScene.align( marcador );
		}

		@Override
		public void update() {
			super.update();
			//o marcador some assim que a conversa apresenta o morador
			marcador.visible = Moradores.novidade( morador );
		}

		@Override
		protected void onPointerDown() {
			retrato.brightness( 1.3f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			retrato.resetColor();
		}

		@Override
		protected void onClick() {
			ShatteredPixelDungeon.scene().addToFront( new WndMorador( morador ) );
		}
	}
}
