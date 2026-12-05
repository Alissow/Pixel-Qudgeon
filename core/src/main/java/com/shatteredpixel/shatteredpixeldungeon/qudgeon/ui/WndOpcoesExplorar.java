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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.AutoExplorar;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

//Opções do auto-explorar, abertas segurando o botão de explorar.
public class WndOpcoesExplorar extends Window {

	private static final int WIDTH		= 120;
	private static final int MARGEM		= 2;
	private static final int BTN_HEIGHT	= 18;

	public WndOpcoesExplorar() {
		super();

		RenderedTextBlock titulo = PixelScene.renderTextBlock( Messages.get(this, "titulo"), 9 );
		titulo.hardlight( TITLE_COLOR );
		titulo.setPos( (WIDTH - titulo.width()) / 2f, MARGEM );
		PixelScene.align( titulo );
		add( titulo );

		CheckBox mato = new CheckBox( Messages.get(this, "pisar_mato") ) {
			@Override
			protected void onClick() {
				super.onClick();
				AutoExplorar.pisarMato( checked() );
			}
		};
		mato.checked( AutoExplorar.pisarMato() );
		mato.setRect( 0, titulo.bottom() + 2*MARGEM, WIDTH, BTN_HEIGHT );
		add( mato );

		RenderedTextBlock info = PixelScene.renderTextBlock( Messages.get(this, "pisar_mato_info"), 6 );
		info.maxWidth( WIDTH );
		info.setPos( 0, mato.bottom() + MARGEM );
		PixelScene.align( info );
		add( info );

		resize( WIDTH, (int)Math.ceil( info.bottom() ) );
	}
}
