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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PontosDeMutacao;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.tweeners.Delayer;

//Detalhes de uma mutação: o que faz no nível atual e no próximo, o custo, e os botões de evoluir e usar.
public class WndMutacao extends Window {

	private static final int WIDTH_P = 126;
	private static final int WIDTH_L = 170;
	private static final int GAP = 2;
	private static final int BTN = 18;

	public WndMutacao( final Mutacao m, final Window pai ){
		super();
		int largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		final Hero hero = Dungeon.hero;

		IconTitle titulo = new IconTitle( IconesQudgeon.get( m.icone() ), m.name() );
		titulo.color( m.tipo().cor );
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );
		float y = titulo.bottom() + 2 * GAP;

		RenderedTextBlock texto = PixelScene.renderTextBlock( m.desc(), 6 );
		texto.maxWidth( largura );
		texto.setPos( 0, y );
		add( texto );
		y = texto.bottom() + 2 * GAP;

		if (m.nivel < m.nivelMax()) {
			RedButton evoluir = new RedButton( Messages.get( this, "evoluir", m.custoEvolucao(),
					PontosDeMutacao.pontos( hero ) ) ) {
				@Override
				protected void onClick() {
					m.evoluir( hero );
					hide();
					if (pai != null) pai.hide();
					//reabre a lista depois do efeito, para dar tempo de ver a evolução no herói
					if (hero.sprite != null && hero.sprite.parent != null) {
						hero.sprite.parent.add( new Delayer( 1.2f ) {
							@Override
							protected void onComplete() {
								if (hero.isAlive()) GameScene.show( new WndMutacoes() );
							}
						} );
					} else {
						GameScene.show( new WndMutacoes() );
					}
				}
			};
			evoluir.enable( m.podeEvoluir( hero ) );
			evoluir.icon( IconesQudgeon.get( IconesQudgeon.PONTOS ) );
			evoluir.setRect( 0, y, largura, BTN );
			add( evoluir );
			y = evoluir.bottom() + GAP;
		}

		if (m instanceof MutacaoAtiva) {
			final MutacaoAtiva a = (MutacaoAtiva) m;
			RedButton usar = new RedButton( a.pronta()
					? Messages.get( this, "usar" )
					: Messages.get( this, "recarregando", (int)Math.ceil( a.recarga ) ) ) {
				@Override
				protected void onClick() {
					hide();
					if (pai != null) pai.hide();
					a.usar( hero );
				}
			};
			usar.enable( a.pronta() && hero.ready );
			usar.setRect( 0, y, largura, BTN );
			add( usar );
			y = usar.bottom() + GAP;
		}

		resize( largura, (int)(y - GAP) );
	}
}
