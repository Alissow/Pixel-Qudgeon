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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.FragmentoDeMemoria;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

import java.util.ArrayList;

//O Tanque de Impressão: os moldes das seis classes. Cada molde restaurado libera a classe
//para as próximas cópias; o Guerreiro vem pronto.
public class WndMoldes extends Window {

	private static final int WIDTH_P = 124;
	private static final int WIDTH_L = 230;
	private static final int GAP = 2;

	//algum molde foi restaurado enquanto a janela estava aberta: o Abrigo precisa se redesenhar
	private boolean mudou;

	public WndMoldes(){
		this( false );
	}

	private WndMoldes( boolean mudou ){
		super();
		this.mudou = mudou;

		boolean paisagem = PixelScene.landscape();
		int largura = paisagem ? WIDTH_L : WIDTH_P;

		IconTitle titulo = new IconTitle( WndMolde.retrato( HeroClass.WARRIOR ), Messages.get( WndMoldes.class, "title" ) );
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );

		RenderedTextBlock corpo = PixelScene.renderTextBlock(
				Messages.get( WndMoldes.class, "desc", Abrigo.fragmentos ), 6 );
		corpo.maxWidth( largura );
		corpo.setPos( 0, titulo.bottom() + 2*GAP );
		add( corpo );

		ArrayList<LinhaAbrigo> linhas = new ArrayList<>();
		for (final HeroClass cl : HeroClass.values()) {
			LinhaAbrigo linha = new LinhaAbrigo( WndMolde.retrato( cl ), Messages.titleCase( cl.title() ),
					detalhe( cl ), Abrigo.podeRestaurar( cl ) ? "!" : "" ) {
				@Override
				protected void onClick() {
					ShatteredPixelDungeon.scene().addToFront( new WndMolde( cl ) {
						@Override
						protected void restaurado( HeroClass cl ) {
							//reabre a lista já atualizada, por cima do Abrigo
							WndMoldes.this.mudou = false;
							WndMoldes.this.hide();
							ShatteredPixelDungeon.scene().addToFront( new WndMoldes( true ) );
						}
					} );
				}
			};
			if (Abrigo.podeRestaurar( cl )) {
				linha.corDoMarcador( FragmentoDeMemoria.COR );
				linha.corDoDetalhe( FragmentoDeMemoria.COR );
			} else if (Abrigo.temMolde( cl )) {
				linha.corDoDetalhe( Window.TITLE_COLOR );
			}
			linhas.add( linha );
		}

		int colunas = paisagem ? 2 : 1;
		float larguraLinha = colunas == 1 ? largura : (largura - GAP) / 2f;
		float alturaLinha = 0;
		for (LinhaAbrigo l : linhas) {
			alturaLinha = Math.max( alturaLinha, l.alturaPara( larguraLinha ) );
		}

		float y = corpo.bottom() + 2*GAP;
		for (int i = 0; i < linhas.size(); i++) {
			LinhaAbrigo l = linhas.get( i );
			int col = i % colunas;
			l.setRect( col * (larguraLinha + GAP), y, larguraLinha, alturaLinha );
			add( l );
			if (col == colunas - 1 || i == linhas.size() - 1) {
				y += alturaLinha + GAP;
			}
		}

		resize( largura, (int)y - GAP );
	}

	private static String detalhe( HeroClass cl ){
		if (Abrigo.temMolde( cl )) {
			return Messages.get( WndMoldes.class, cl == HeroClass.WARRIOR ? "original" : "pronto" );
		}
		return Messages.get( WndMoldes.class, Abrigo.temPista( cl ) ? "custo_pista" : "custo", Abrigo.custoMolde( cl ) );
	}

	@Override
	public void hide() {
		super.hide();
		if (mudou) AbrigoScene.atualizar();
	}
}
