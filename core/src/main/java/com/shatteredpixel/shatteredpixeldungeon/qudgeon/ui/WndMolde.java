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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.FragmentoDeMemoria;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import java.util.Locale;

//Um molde do Tanque de Impressão: o que a classe faz, quanto custa restaurar e a pista que barateia.
//Abre pelo Abrigo e também ao tocar numa classe bloqueada na escolha de herói.
public class WndMolde extends Window {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 160;
	private static final int GAP = 2;
	private static final int BTN_HEIGHT = 18;

	public WndMolde( final HeroClass cl ){
		super();

		int largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		boolean pronto = Abrigo.temMolde( cl );

		IconTitle titulo = new IconTitle( retrato( cl ), Messages.titleCase( cl.title() ) );
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );

		StringBuilder texto = new StringBuilder( cl.shortDesc() );
		texto.append( "\n\n" );
		if (pronto) {
			texto.append( Messages.get( WndMolde.class, cl == HeroClass.WARRIOR ? "original" : "pronto" ) );
		} else {
			texto.append( Messages.get( WndMolde.class, "custo", Abrigo.custoMolde( cl ), Abrigo.fragmentos ) );
			texto.append( "\n\n" );
			texto.append( Messages.get( WndMolde.class, Abrigo.temPista( cl ) ? "pista_achada" : "pista" ) );
			if (!Abrigo.temPista( cl )) {
				texto.append( " " ).append( Messages.get( WndMolde.class, "pista_" + cl.name().toLowerCase( Locale.ENGLISH ) ) );
			}
		}

		RenderedTextBlock corpo = PixelScene.renderTextBlock( texto.toString(), 6 );
		corpo.maxWidth( largura );
		corpo.setPos( 0, titulo.bottom() + 2*GAP );
		add( corpo );

		float y = corpo.bottom() + 2*GAP;

		if (!pronto) {
			int custo = Abrigo.custoMolde( cl );
			boolean pode = Abrigo.podeRestaurar( cl );
			String rotulo = pode
					? Messages.get( WndMolde.class, "restaurar", custo )
					: (custo - Abrigo.fragmentos == 1
						? Messages.get( WndMolde.class, "falta_um" )
						: Messages.get( WndConstrucao.class, "faltam", custo - Abrigo.fragmentos ));
			RedButton btn = new RedButton( rotulo ) {
				@Override
				protected void onClick() {
					if (Abrigo.restaurarMolde( cl )) {
						Sample.INSTANCE.play( SonsQudgeon.CONSTRUIR );
						hide();
						restaurado( cl );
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

		resize( largura, (int)y - GAP );
	}

	//chamado depois que o molde foi restaurado e a janela fechou
	protected void restaurado( HeroClass cl ){
		AbrigoScene.atualizar();
	}

	//o rosto da classe, o mesmo da escolha de herói
	public static Image retrato( HeroClass cl ){
		Image img = new Image( cl.spritesheet(), 0, 90, 12, 15 );
		if (!Abrigo.temMolde( cl )) img.brightness( 0.3f );
		return img;
	}
}
