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
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;

//Botão largo com ícone, título, uma linha de detalhe e um marcador à direita.
//Usado nas linhas do Abrigo (construções e genoma).
public class LinhaAbrigo extends Button {

	private static final int ALTURA_ICONE = 16;

	protected NinePatch bg;
	protected Image icone;
	protected RenderedTextBlock titulo;
	protected RenderedTextBlock detalhe;
	protected RenderedTextBlock marcador;

	public LinhaAbrigo( Image icone, String titulo, String detalhe, String marcador ){
		super();

		this.icone = icone;
		add( icone );

		this.titulo.text( titulo );
		this.detalhe.text( detalhe );
		this.marcador.text( marcador );
	}

	@Override
	protected void createChildren() {
		super.createChildren();

		bg = Chrome.get( Chrome.Type.GREY_BUTTON_TR );
		add( bg );

		titulo = PixelScene.renderTextBlock( 8 );
		titulo.hardlight( Window.TITLE_COLOR );
		add( titulo );

		detalhe = PixelScene.renderTextBlock( 6 );
		add( detalhe );

		marcador = PixelScene.renderTextBlock( 6 );
		add( marcador );
	}

	public void corDoMarcador( int cor ){
		marcador.hardlight( cor );
	}

	public void corDoDetalhe( int cor ){
		detalhe.hardlight( cor );
	}

	//altura que a linha precisa para a largura dada
	public float alturaPara( float largura ){
		detalhe.maxWidth( larguraDoTexto( largura ) );
		return Math.max( ALTURA_ICONE + 6, titulo.height() + detalhe.height() + 8 );
	}

	private int larguraDoTexto( float largura ){
		return (int)(largura - bg.marginHor() - ALTURA_ICONE - 6);
	}

	@Override
	protected void layout() {
		super.layout();

		bg.x = x;
		bg.y = y;
		bg.size( width, height );

		float esquerda = x + bg.marginLeft() + 1;

		icone.x = esquerda + (ALTURA_ICONE - icone.width()) / 2f;
		icone.y = y + (height - icone.height()) / 2f;
		PixelScene.align( icone );

		float textoX = esquerda + ALTURA_ICONE + 3;
		float textoW = larguraDoTexto( width );

		marcador.setPos( x + width - bg.marginRight() - marcador.width() - 1, 0 );
		titulo.maxWidth( (int)(textoW - marcador.width() - 4) );
		detalhe.maxWidth( (int)textoW );

		float alturaTexto = titulo.height() + 2 + detalhe.height();
		float topo = y + (height - alturaTexto) / 2f;

		titulo.setPos( textoX, topo );
		marcador.setPos( marcador.left(), topo + (titulo.height() - marcador.height()) / 2f );
		detalhe.setPos( textoX, titulo.bottom() + 2 );

		PixelScene.align( titulo );
		PixelScene.align( marcador );
		PixelScene.align( detalhe );
	}

	@Override
	protected void onPointerDown() {
		bg.brightness( 1.2f );
		Sample.INSTANCE.play( Assets.Sounds.CLICK );
	}

	@Override
	protected void onPointerUp() {
		bg.resetColor();
	}
}
