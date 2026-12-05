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
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.RegistroDePartidas;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

//Botão do canto do Abrigo que abre o histórico das cópias,
//com o número de partidas ainda não enviadas ao lado.
public class BotaoHistorico extends IconButton {

	public static final int TAMANHO = 20;

	private RenderedTextBlock contagem;
	private int mostrada = -1;

	public BotaoHistorico(){
		super( Icons.get( Icons.STATS ) );
		setSize( TAMANHO, TAMANHO );
	}

	@Override
	protected void createChildren() {
		super.createChildren();
		contagem = PixelScene.renderTextBlock( 6 );
		contagem.hardlight( Window.TITLE_COLOR );
		add( contagem );
	}

	@Override
	protected void layout() {
		super.layout();
		if (contagem != null && icon != null) {
			contagem.setPos( icon.x + icon.width() + 1, icon.y + (icon.height() - contagem.height()) / 2f );
			PixelScene.align( contagem );
		}
	}

	@Override
	public void update() {
		super.update();
		int novas = RegistroDePartidas.novas();
		if (novas != mostrada) {
			mostrada = novas;
			//texto vazio não limpa um RenderedTextBlock: esconde em vez disso
			contagem.visible = novas > 0;
			if (novas > 0) contagem.text( Integer.toString( novas ) );
			layout();
		}
	}

	@Override
	protected void onClick() {
		ShatteredPixelDungeon.scene().addToFront( new WndHistorico() );
	}

	@Override
	protected String hoverText() {
		return Messages.get( WndHistorico.class, "title" );
	}
}
