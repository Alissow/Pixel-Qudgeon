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

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.RegistroDePartidas;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Game;

import java.util.ArrayList;

//Histórico das cópias: quantas partidas estão anotadas, as últimas, e os botões
//de compartilhar (Android) e copiar o texto para mandar ao Claude.
public class WndHistorico extends Window {

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 200;
	private static final int GAP = 2;
	private static final int BTN_HEIGHT = 18;
	private static final int ULTIMAS = 5;

	public WndHistorico(){
		super();

		int largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		int total = RegistroDePartidas.total();
		int novas = RegistroDePartidas.novas();

		IconTitle titulo = new IconTitle( Icons.get( Icons.STATS ), Messages.get( this, "title" ) );
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );

		RenderedTextBlock texto = PixelScene.renderTextBlock( Messages.get( this, "desc" ), 6 );
		texto.maxWidth( largura );
		texto.setPos( 0, titulo.bottom() + 2*GAP );
		add( texto );
		float y = texto.bottom() + 4*GAP;

		RenderedTextBlock contagem = PixelScene.renderTextBlock( total == 0
				? Messages.get( this, "vazio" )
				: Messages.get( this, "contagem", total, novas ), 6 );
		contagem.maxWidth( largura );
		contagem.setPos( 0, y );
		add( contagem );
		y = contagem.bottom() + 2*GAP;

		ArrayList<String> ultimas = RegistroDePartidas.ultimosResumos( ULTIMAS );
		for (String r : ultimas) {
			RenderedTextBlock linha = PixelScene.renderTextBlock( r, 6 );
			linha.hardlight( 0x999999 );
			linha.maxWidth( largura );
			linha.setPos( 0, y );
			add( linha );
			y = linha.bottom() + GAP;
		}
		if (!ultimas.isEmpty()) y += GAP;

		final boolean podeCompartilhar = Game.platform.canShareText();
		float larguraBotao = podeCompartilhar ? (largura - GAP) / 2f : largura;

		RedButton copiar = new RedButton( Messages.get( this, "copiar" ) ) {
			@Override
			protected void onClick() {
				Game.platform.copyText( RegistroDePartidas.texto() );
				RegistroDePartidas.marcarEnviado();
				hide();
				ShatteredPixelDungeon.scene().addToFront( new WndMessage( Messages.get( WndHistorico.class, "copiado" ) ) );
			}
		};
		copiar.icon( Icons.get( Icons.COPY ) );
		copiar.enable( total > 0 );

		if (podeCompartilhar) {
			RedButton compartilhar = new RedButton( Messages.get( this, "compartilhar" ) ) {
				@Override
				protected void onClick() {
					hide();
					if (Game.platform.shareText( Messages.get( WndHistorico.class, "assunto" ), RegistroDePartidas.texto() )) {
						RegistroDePartidas.marcarEnviado();
					}
				}
			};
			compartilhar.icon( Icons.get( Icons.ENTER ) );
			compartilhar.textColor( Window.TITLE_COLOR );
			compartilhar.enable( total > 0 );
			compartilhar.setRect( 0, y, larguraBotao, BTN_HEIGHT );
			add( compartilhar );
			copiar.setRect( compartilhar.right() + GAP, y, larguraBotao, BTN_HEIGHT );
		} else {
			copiar.setRect( 0, y, larguraBotao, BTN_HEIGHT );
		}
		add( copiar );

		resize( largura, (int)copiar.bottom() );
	}
}
