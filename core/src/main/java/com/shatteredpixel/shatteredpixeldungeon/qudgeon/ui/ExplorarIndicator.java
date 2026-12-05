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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.AutoExplorar;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Tag;
import com.watabou.noosa.Image;

//Botão de auto-explorar, no canto da tela acima da barra de ferramentas.
//Fica apagado com inimigos à vista (tocar explica o motivo) e vira um botão de parar durante a exploração.
//Segurar o botão abre as opções do explorador.
public class ExplorarIndicator extends Tag {

	public static final String ICONE = "interfaces/qudgeon_explorar.png";

	private Image icon;
	private boolean explorando = false;

	public ExplorarIndicator() {
		super(0x7E9A5A);

		setSize( SIZE, SIZE );

		visible = false;
	}

	@Override
	protected void createChildren() {
		super.createChildren();

		icon = new Image( ICONE );
		icon.frame( 0, 0, 16, 16 );
		add( icon );
	}

	@Override
	protected void layout() {
		super.layout();

		if (!flipped)   icon.x = x + (SIZE - icon.width()) / 2f + 1;
		else            icon.x = x + width - (SIZE + icon.width()) / 2f - 1;
		icon.y = y + (height - icon.height()) / 2f;
		PixelScene.align(icon);
	}

	@Override
	protected void onPointerDown() {
		brightnessWithColor(1.5f);
	}

	@Override
	protected void onPointerUp() {
		brightnessWithColor(1f);
	}

	@Override
	protected void onClick() {
		super.onClick();
		if (AutoExplorar.ativo()) {
			//GameScene.cancel() também desliga o auto-explorar
			GameScene.cancel();
		} else if (Dungeon.hero.ready && !GameScene.cancel()) {
			AutoExplorar.iniciar();
		}
	}

	//segurar abre as opções do explorador
	@Override
	protected boolean onLongClick() {
		GameScene.show( new WndOpcoesExplorar() );
		return true;
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase(Messages.get(this, AutoExplorar.ativo() ? "parar" : "explorar"));
	}

	@Override
	public void update() {
		boolean ativo = AutoExplorar.ativo();
		boolean aparecer = Dungeon.hero != null && Dungeon.hero.isAlive();

		if (visible != aparecer) {
			visible = aparecer;
			if (visible) flash();
		}
		if (!visible) {
			super.update();
			return;
		}

		if (ativo != explorando) {
			explorando = ativo;
			icon.frame( ativo ? 16 : 0, 0, 16, 16 );
		}

		//apagado com inimigos à vista ou enquanto o herói está ocupado com outra coisa
		boolean disponivel = ativo || (Dungeon.hero.ready && !AutoExplorar.inimigoVisivel(Dungeon.hero));
		icon.alpha( disponivel ? 1f : 0.4f );

		super.update();
	}
}
