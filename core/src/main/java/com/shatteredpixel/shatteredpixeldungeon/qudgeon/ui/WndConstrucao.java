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
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.SonsQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Construcao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.FragmentoDeMemoria;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.audio.Sample;

//Detalhes de uma construção do Abrigo e o botão para melhorá-la.
public class WndConstrucao extends Window {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 160;
	private static final int GAP = 2;
	private static final int BTN_HEIGHT = 18;

	public WndConstrucao( final Construcao c ){
		super();

		int largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		int nv = Abrigo.nivel( c );

		IconTitle titulo = new IconTitle( c.icone(),
				Messages.get( this, "title", c.nome(), nv, Construcao.NIVEL_MAX ) );
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );

		StringBuilder texto = new StringBuilder( c.descricao() );
		texto.append( "\n\n" ).append( Messages.get( this, "agora", c.efeito( nv ) ) );
		if (nv < Construcao.NIVEL_MAX) {
			texto.append( "\n\n" ).append( Messages.get( this, "proximo", c.efeito( nv + 1 ) ) );
		}
		if (Abrigo.permamorte) {
			texto.append( "\n\n" ).append( Messages.get( this, "permamorte" ) );
		}

		RenderedTextBlock corpo = PixelScene.renderTextBlock( texto.toString(), 6 );
		corpo.maxWidth( largura );
		corpo.setPos( 0, titulo.bottom() + 2*GAP );
		add( corpo );

		float y = corpo.bottom() + 2*GAP;

		if (nv < Construcao.NIVEL_MAX) {
			int custo = Abrigo.custo( c );
			boolean pode = Abrigo.podeMelhorar( c );
			String rotulo = pode
					? Messages.get( this, nv == 0 ? "construir" : "melhorar", custo )
					: Messages.get( this, "faltam", custo - Abrigo.fragmentos );
			RedButton btn = new RedButton( rotulo ) {
				@Override
				protected void onClick() {
					if (Abrigo.melhorar( c )) {
						Sample.INSTANCE.play( SonsQudgeon.CONSTRUIR );
						hide();
						AbrigoScene.atualizar();
					}
				}
			};
			btn.icon( new ItemSprite( ItemSpriteSheet.FRAGMENTO ) );
			btn.enable( pode );
			if (pode) btn.textColor( FragmentoDeMemoria.COR );
			btn.setRect( 0, y, largura, BTN_HEIGHT );
			add( btn );
			y = btn.bottom() + GAP;
		}

		if (c == Construcao.ARQUIVO) {
			RedButton ler = new RedButton( Messages.get( this, "ler", Abrigo.registrosLiberados() ) ) {
				@Override
				protected void onClick() {
					hide();
					ShatteredPixelDungeon.scene().addToFront( new WndArquivo( 0 ) );
				}
			};
			ler.setRect( 0, y, largura, BTN_HEIGHT );
			add( ler );
			y = ler.bottom() + GAP;
		}

		resize( largura, (int)y - GAP );
	}
}
