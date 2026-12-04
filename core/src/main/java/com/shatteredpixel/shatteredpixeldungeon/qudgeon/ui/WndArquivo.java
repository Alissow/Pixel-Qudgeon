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
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Construcao;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

//Registros de memória liberados pelo Arquivo, um por página.
public class WndArquivo extends Window {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 180;
	private static final int GAP = 2;
	private static final int BTN_HEIGHT = 16;

	public WndArquivo( final int pagina ){
		super();

		int largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		final int liberados = Abrigo.registrosLiberados();
		final int atual = Math.max( 0, Math.min( pagina, liberados - 1 ) );

		IconTitle titulo = new IconTitle( Construcao.ARQUIVO.icone(),
				Messages.get( this, "title", atual + 1 ) );
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );

		RenderedTextBlock texto = PixelScene.renderTextBlock(
				Messages.get( Abrigo.class, "registro_" + (atual + 1) ), 6 );
		texto.maxWidth( largura );
		texto.setPos( 0, titulo.bottom() + 2*GAP );
		add( texto );

		float y = texto.bottom() + 2*GAP;

		RenderedTextBlock rodape = PixelScene.renderTextBlock(
				Messages.get( this, "rodape", liberados, Abrigo.TOTAL_REGISTROS ), 6 );
		rodape.hardlight( 0x999999 );
		rodape.maxWidth( largura );
		rodape.setPos( (largura - rodape.width()) / 2f, y );
		add( rodape );
		y = rodape.bottom() + 2*GAP;

		RedButton anterior = new RedButton( "" ) {
			@Override
			protected void onClick() {
				hide();
				ShatteredPixelDungeon.scene().addToFront( new WndArquivo( atual - 1 ) );
			}
		};
		anterior.icon( Icons.get( Icons.LEFTARROW ) );
		anterior.enable( atual > 0 );
		anterior.setRect( 0, y, (largura - GAP) / 2f, BTN_HEIGHT );
		add( anterior );

		RedButton proximo = new RedButton( "" ) {
			@Override
			protected void onClick() {
				hide();
				ShatteredPixelDungeon.scene().addToFront( new WndArquivo( atual + 1 ) );
			}
		};
		proximo.icon( Icons.get( Icons.RIGHTARROW ) );
		proximo.enable( atual < liberados - 1 );
		proximo.setRect( anterior.right() + GAP, y, (largura - GAP) / 2f, BTN_HEIGHT );
		add( proximo );

		resize( largura, (int)proximo.bottom() );
	}
}
