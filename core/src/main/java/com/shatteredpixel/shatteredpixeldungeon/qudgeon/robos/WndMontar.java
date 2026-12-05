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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//Bancada de montagem: escolher qual robô construir com a sucata da mochila.
public class WndMontar extends Window {

	private static final int WIDTH_P = 126;
	private static final int WIDTH_L = 170;
	private static final int ALTURA_LINHA = 20;
	private static final int GAP = 2;

	public WndMontar(){
		super();
		int largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		final Hero hero = Dungeon.hero;

		IconTitle titulo = new IconTitle( IconesRobos.get( IconesRobos.FAISCA ), Messages.get( this, "title" ) );
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );
		float y = titulo.bottom() + GAP;

		RenderedTextBlock info = PixelScene.renderTextBlock( Messages.get( this, "info", Oficina.sucata( hero ) ), 6 );
		info.maxWidth( largura );
		info.setPos( 0, y );
		add( info );
		y = info.bottom() + 2 * GAP;

		Component conteudo = new Component();
		final ArrayList<Linha> linhas = new ArrayList<>();
		float cy = 0;
		for (Chassi c : Chassi.values()) {
			Linha l = new Linha( c, hero );
			l.setRect( 0, cy, largura, ALTURA_LINHA );
			conteudo.add( l );
			linhas.add( l );
			cy = l.bottom() + 1;
		}
		conteudo.setSize( largura, cy );

		float altura = Math.min( cy, PixelScene.uiCamera.height * 0.8f - y - 10 );
		resize( largura, (int)(y + altura) );

		ScrollPane rolagem = new ScrollPane( conteudo ) {
			@Override
			public void onClick( float x, float y ) {
				for (Linha l : linhas) {
					if (l.inside( x, y )) {
						escolher( l.chassi, hero );
						return;
					}
				}
			}
		};
		add( rolagem );
		rolagem.setRect( 0, y, largura, altura );
	}

	private void escolher( final Chassi c, final Hero hero ){
		boolean podePagar = Oficina.sucata( hero ) >= c.custo;
		String texto = c.desc() + "\n\n" + Messages.get( this, "encaixes", c.encaixes );
		String[] opcoes;
		if (podePagar) {
			opcoes = new String[]{ Messages.get( this, "montar", c.custo ) };
		} else {
			texto += "\n\n" + Messages.get( this, "sem_sucata", c.custo, Oficina.sucata( hero ) );
			opcoes = new String[0];
		}
		GameScene.show( new WndOptions( IconesRobos.get( c.icone ), c.nome(), texto, opcoes ) {
			@Override
			protected void onSelect( int index ) {
				if (Oficina.montar( hero, c )) {
					WndMontar.this.hide();
				}
			}
		} );
	}

	private class Linha extends Component {

		final Chassi chassi;
		private ColorBlock fundo;
		private Image icone;
		private RenderedTextBlock nome;
		private RenderedTextBlock custo;

		Linha( Chassi chassi, Hero hero ){
			super();
			this.chassi = chassi;
			fundo = new ColorBlock( 1, 1, 0x22FFFFFF );
			add( fundo );
			icone = IconesRobos.get( chassi.icone );
			add( icone );
			nome = PixelScene.renderTextBlock( chassi.nome(), 7 );
			add( nome );
			custo = PixelScene.renderTextBlock( Integer.toString( chassi.custo ), 6 );
			if (Oficina.sucata( hero ) < chassi.custo) custo.hardlight( 0xCC5555 );
			add( custo );
		}

		@Override
		protected void layout() {
			fundo.x = x;
			fundo.y = y;
			fundo.size( width, height );
			icone.x = x + 1;
			icone.y = y + (height - icone.height()) / 2f;
			custo.setPos( x + width - custo.width() - 3, y + (height - custo.height()) / 2f );
			nome.maxWidth( (int)(custo.left() - icone.x - 20) );
			nome.setPos( icone.x + 19, y + (height - nome.height()) / 2f );
			PixelScene.align( icone );
			PixelScene.align( nome );
			PixelScene.align( custo );
		}
	}
}
