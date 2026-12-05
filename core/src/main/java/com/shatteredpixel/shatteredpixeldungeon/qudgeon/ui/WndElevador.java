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
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Construcao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Elevador;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.FragmentoDeMemoria;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.audio.Sample;

//O Elevador do Abrigo: escolher a parada das próximas cópias, ver o que elas levam e melhorar a construção.
public class WndElevador extends Window {

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 250;
	private static final int GAP = 2;
	private static final int BTN_HEIGHT = 18;

	private int largura;
	private float y;

	public WndElevador(){
		super();

		Abrigo.carregar();
		final Construcao c = Construcao.ELEVADOR;
		int nv = Abrigo.nivel( c );
		boolean paisagem = PixelScene.landscape();
		largura = paisagem ? WIDTH_L : WIDTH_P;

		IconTitle titulo = new IconTitle( c.icone(),
				Messages.get( WndConstrucao.class, "title", c.nome(), nv, Construcao.NIVEL_MAX ) );
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );
		y = titulo.bottom() + 2*GAP;

		texto( c.descricao() );

		if (nv > 0) {
			// ---- paradas: duas colunas na horizontal, uma na vertical ----
			texto( Messages.get( this, "escolha" ) );

			int escolhida = Elevador.paradaValida();
			int colunas = paisagem ? 2 : 1;
			float larguraBtn = colunas == 1 ? largura : (largura - GAP) / 2f;
			StringBuilder fechadas = new StringBuilder();
			for (int p = 0; p < Elevador.PARADAS.length; p++) {
				final int parada = p;
				boolean liberada = Elevador.liberada( p );
				if (!liberada) {
					if (fechadas.length() > 0) fechadas.append( ", " );
					fechadas.append( Elevador.construida( p )
							? Messages.get( this, "parada_alcance", Elevador.regiao( p ), Elevador.andar( p ) )
							: Messages.get( this, "parada_nivel", Elevador.regiao( p ), p ) );
				}
				String rotulo = Messages.get( this, "parada", Elevador.regiao( p ), Elevador.andar( p ) );
				RedButton btn = new RedButton( rotulo, 7 ) {
					@Override
					protected void onClick() {
						if (parada == Elevador.paradaValida()) return;
						Abrigo.escolherParada( parada );
						//recria a cena e, com ela, esta janela já atualizada (PixelScene.saveWindows)
						AbrigoScene.atualizar();
					}
				};
				btn.icon( Icons.get( p == escolhida ? Icons.CHECKED : Icons.UNCHECKED ) );
				btn.enable( liberada );
				if (p == escolhida) btn.textColor( Window.TITLE_COLOR );
				int col = p % colunas;
				btn.setRect( col * (larguraBtn + GAP), y, larguraBtn, BTN_HEIGHT );
				add( btn );
				if (col == colunas - 1 || p == Elevador.PARADAS.length - 1) {
					y = btn.bottom() + GAP;
				}
			}
			y += GAP;
			if (fechadas.length() > 0) {
				texto( Messages.get( this, "fechadas", fechadas.toString() ) );
			}

			// ---- o que a cópia leva para a parada escolhida ----
			if (escolhida > 0) {
				texto( Elevador.kit( Elevador.andar( escolhida ) ) );
				texto( Messages.get( this, "regras" ) );
			}

			if (Abrigo.permamorte) {
				texto( Messages.get( this, "permamorte" ) );
			}
		} else {
			texto( Messages.get( WndConstrucao.class, "proximo", c.efeito( 1 ) ) );
		}

		// ---- construir ou melhorar ----
		if (nv < Construcao.NIVEL_MAX) {
			//a próxima parada já aparece em "Fechadas"
			int custo = Abrigo.custo( c );
			boolean pode = Abrigo.podeMelhorar( c );
			String rotulo = pode
					? Messages.get( WndConstrucao.class, nv == 0 ? "construir" : "melhorar", custo )
					: Messages.get( WndConstrucao.class, "faltam", custo - Abrigo.fragmentos );
			RedButton btn = new RedButton( rotulo ) {
				@Override
				protected void onClick() {
					if (Abrigo.melhorar( c )) {
						Sample.INSTANCE.play( SonsQudgeon.CONSTRUIR );
						//a parada recém-aberta já fica escolhida, se alguma cópia chegou lá
						int nova = Abrigo.nivel( c );
						if (Elevador.liberada( nova )) Abrigo.escolherParada( nova );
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

		resize( largura, (int)y - GAP );
	}

	private void texto( String s ){
		RenderedTextBlock bloco = PixelScene.renderTextBlock( s, 6 );
		bloco.maxWidth( largura );
		bloco.setPos( 0, y );
		add( bloco );
		y = bloco.bottom() + 2*GAP;
	}
}
