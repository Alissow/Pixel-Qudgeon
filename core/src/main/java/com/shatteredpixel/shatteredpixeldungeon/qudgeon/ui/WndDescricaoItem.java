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

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;

//Descrição de um item da mochila, aberta ao segurar o dedo sobre ele.
//Como esse gesto antes punha o item no acesso rápido, a janela oferece um botão para isso.
public class WndDescricaoItem extends WndInfoItem {

	private static final int BTN_HEIGHT = 16;
	private static final int GAP        = 2;

	public WndDescricaoItem( final Item item, final Window mochila, boolean acessoRapido ) {
		super( item );

		if (acessoRapido && item.defaultAction() != null) {
			RedButton btn = new RedButton( Messages.get(WndDescricaoItem.class, "acesso_rapido") ) {
				@Override
				protected void onClick() {
					hide();
					if (mochila != null) mochila.hide();
					QuickSlotButton.set( item );
				}
			};
			btn.setRect( 0, height + GAP, width, BTN_HEIGHT );
			add( btn );
			resize( width, (int)btn.bottom() );
		}
	}
}
