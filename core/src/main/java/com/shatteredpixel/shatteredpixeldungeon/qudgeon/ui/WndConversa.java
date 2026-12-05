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

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//Janela de conversa usada pelos moradores do Abrigo e pelo Amuleto: título com retrato, subtítulo,
//a fala (que rola quando não cabe na tela do celular), um quadro de rodapé e linhas de botões.
public class WndConversa extends Window {

	protected static final int WIDTH_P = 132;
	protected static final int WIDTH_L = 200;
	protected static final int GAP = 2;
	protected static final int BTN_HEIGHT = 18;

	protected final int largura;

	private final ArrayList<RedButton[]> botoes = new ArrayList<>();

	public WndConversa(){
		super();
		largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
	}

	//uma linha de botões, lado a lado
	protected void linha( RedButton... linha ){
		botoes.add( linha );
	}

	//monta a janela; rodape pode ser null
	protected void montar( Image icone, String titulo, int corTitulo, String subtitulo, String fala, String rodape ){
		IconTitle cabecalho = new IconTitle( icone, titulo );
		cabecalho.color( corTitulo );
		cabecalho.setRect( 0, 0, largura, 0 );
		add( cabecalho );
		float y = cabecalho.bottom();

		if (subtitulo != null) {
			RenderedTextBlock sub = PixelScene.renderTextBlock( subtitulo, 6 );
			sub.hardlight( 0xAAAAAA );
			sub.maxWidth( largura );
			sub.setPos( 0, y + GAP );
			add( sub );
			y = sub.bottom();
		}
		y += 2*GAP;

		RenderedTextBlock texto = PixelScene.renderTextBlock( fala, 6 );
		texto.maxWidth( largura );

		RenderedTextBlock quadro = null;
		float alturaQuadro = 0;
		if (rodape != null) {
			quadro = PixelScene.renderTextBlock( rodape, 6 );
			quadro.maxWidth( largura );
			alturaQuadro = quadro.height() + 3*GAP;
		}
		float alturaBotoes = botoes.size() * (BTN_HEIGHT + GAP);

		//a fala rola quando a janela inteira não cabe na tela
		float maxTexto = PixelScene.uiCamera.height * 0.85f - y - alturaQuadro - alturaBotoes - GAP;
		float alturaTexto = Math.min( texto.height(), Math.max( 30, maxTexto ) );
		boolean rola = texto.height() > alturaTexto + 0.5f;

		float fim = y + alturaTexto + alturaQuadro + GAP + alturaBotoes;
		//a janela precisa do tamanho final antes de o painel de rolagem calcular a câmera dele
		resize( largura, (int)Math.ceil( fim ) );

		if (rola) {
			Component conteudo = new Component();
			texto.setPos( 0, 0 );
			conteudo.add( texto );
			conteudo.setSize( largura, texto.height() + 1 );
			ScrollPane rolagem = new ScrollPane( conteudo );
			add( rolagem );
			rolagem.setRect( 0, y, largura, alturaTexto );
		} else {
			texto.setPos( 0, y );
			add( texto );
		}
		y += alturaTexto + GAP;

		if (quadro != null) {
			y += 2*GAP;
			quadro.setPos( 0, y );
			add( quadro );
			y = quadro.bottom() + GAP;
		}

		y += GAP;
		for (RedButton[] l : botoes) {
			float w = (largura - GAP * (l.length - 1)) / (float) l.length;
			float x = 0;
			for (RedButton b : l) {
				b.setRect( x, y, w, BTN_HEIGHT );
				add( b );
				x += w + GAP;
			}
			y += BTN_HEIGHT + GAP;
		}
	}
}
