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
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Morador;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.RetratoMorador;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;

//As falas de entrega que o morador já contou, uma por página, para reler a história.
public class WndLembrancas extends WndConversa {

	public WndLembrancas( final Morador m, int pagina ){
		super();

		final int total = Math.max( 1, Math.min( Moradores.capitulo( m ), Morador.CAPITULOS ) );
		final int atual = Math.max( 0, Math.min( pagina, total - 1 ) );

		RedButton anterior = new RedButton( "" ) {
			@Override
			protected void onClick() {
				hide();
				ShatteredPixelDungeon.scene().addToFront( new WndLembrancas( m, atual - 1 ) );
			}
		};
		anterior.icon( Icons.get( Icons.LEFTARROW ) );
		anterior.enable( atual > 0 );

		RedButton proximo = new RedButton( "" ) {
			@Override
			protected void onClick() {
				hide();
				ShatteredPixelDungeon.scene().addToFront( new WndLembrancas( m, atual + 1 ) );
			}
		};
		proximo.icon( Icons.get( Icons.RIGHTARROW ) );
		proximo.enable( atual < total - 1 );
		linha( anterior, proximo );

		montar( new RetratoMorador( m ), m.nome(), m.cor,
				Messages.get( this, "subtitulo", atual + 1, total ),
				m.texto( "entrega_" + (atual + 1) ), null );
	}
}
