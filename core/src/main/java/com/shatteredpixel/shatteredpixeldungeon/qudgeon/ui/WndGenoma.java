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
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.FragmentoDeMemoria;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.audio.Sample;

//O genoma guarda 1 mutação que a próxima cópia já ganha ao nascer.
//Com resumo = true, é a janela que aparece quando a cópia morre: mostra os fragmentos
//que voltaram para o Abrigo e pede a mutação a gravar.
public class WndGenoma extends Window {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 160;
	private static final int GAP = 2;
	private static final int BTN_HEIGHT = 18;

	private final boolean resumo;
	private int largura;
	private float y;

	//usado pelo Abrigo, e para reabrir a janela depois que a cena é recriada
	public WndGenoma(){
		this( false );
	}

	public WndGenoma( final boolean resumo ){
		super();
		this.resumo = resumo;

		largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		Abrigo.carregar();
		final Abrigo.Resultado r = Abrigo.ultima;
		boolean mostraResumo = resumo && r != null;

		IconTitle titulo;
		if (mostraResumo) {
			titulo = new IconTitle( new ItemSprite( ItemSpriteSheet.FRAGMENTO ), r.vitoria
					? Messages.get( this, "venceu", r.copia )
					: Messages.get( this, "morreu", r.copia, r.andar ) );
		} else {
			titulo = new IconTitle( new ItemSprite( ItemSpriteSheet.GENOMA ), Messages.get( this, "title" ) );
		}
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );
		y = titulo.bottom() + 2*GAP;

		if (mostraResumo) {
			if (r.permamorte) {
				texto( Messages.get( this, "resumo_permamorte" ) );
			} else {
				texto( Messages.get( this, r.vitoria ? "resumo_vitoria" : "resumo",
						r.total(), r.coletados, r.bonus, Abrigo.fragmentos ) );
			}
		} else {
			texto( Messages.get( this, "explicacao" ) );
		}

		if (Abrigo.genoma != null) {
			texto( Messages.get( this, "gravada", Mutacao.nome( Abrigo.genoma ) ) );
		} else if (!mostraResumo || !r.permamorte) {
			texto( Messages.get( this, "vazio" ) );
		}

		if (r != null && r.escolhaPendente()) {
			texto( Messages.get( this, "escolha", r.copia ) );

			for (final Class<? extends Mutacao> m : r.mutacoes) {
				RedButton gravar = new RedButton( Mutacao.nome( m ) ) {
					@Override
					protected void onClick() {
						Abrigo.gravarGenoma( m );
						Sample.INSTANCE.play( SonsQudgeon.MUTAR );
						reabrir();
					}
				};
				gravar.icon( Mutacao.icone( m ) );
				gravar.leftJustify = true;
				if (m == Abrigo.genoma) gravar.textColor( FragmentoDeMemoria.COR );
				gravar.setRect( 0, y, largura - BTN_HEIGHT - GAP, BTN_HEIGHT );
				add( gravar );

				IconButton info = new IconButton( Icons.get( Icons.INFO ) ) {
					@Override
					protected void onClick() {
						ShatteredPixelDungeon.scene().addToFront( new WndTitledMessage(
								Mutacao.icone( m ), Mutacao.nome( m ), Mutacao.descricao( m ) ) );
					}
				};
				info.setRect( gravar.right() + GAP, y, BTN_HEIGHT, BTN_HEIGHT );
				add( info );

				y = gravar.bottom() + GAP;
			}

			RedButton manter = new RedButton( Messages.get( this, Abrigo.genoma != null ? "manter" : "nao_gravar" ) ) {
				@Override
				protected void onClick() {
					Abrigo.manterGenoma();
					reabrir();
				}
			};
			manter.setRect( 0, y, largura, BTN_HEIGHT );
			add( manter );
			y = manter.bottom() + 2*GAP;
		} else if (Abrigo.genoma != null) {
			//sem escolha pendente: mostra o que a mutação gravada faz
			texto( Mutacao.descricao( Abrigo.genoma ) );
		}

		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			RedButton abrigo = new RedButton( Messages.get( this, "ir_abrigo" ) ) {
				@Override
				protected void onClick() {
					ShatteredPixelDungeon.switchScene( AbrigoScene.class );
				}
			};
			abrigo.icon( new ItemSprite( ItemSpriteSheet.FRAGMENTO ) );
			abrigo.textColor( Window.TITLE_COLOR );
			abrigo.setRect( 0, y, largura, BTN_HEIGHT );
			add( abrigo );
			y = abrigo.bottom() + GAP;
		}

		resize( largura, (int)(y - GAP) );
	}

	private void texto( String t ){
		RenderedTextBlock bloco = PixelScene.renderTextBlock( t, 6 );
		bloco.maxWidth( largura );
		bloco.setPos( 0, y );
		add( bloco );
		y = bloco.bottom() + 2*GAP;
	}

	private void reabrir(){
		if (ShatteredPixelDungeon.scene() instanceof AbrigoScene) {
			//recria a cena (atualiza a linha do genoma) e esta janela junto, pelo construtor sem argumentos
			AbrigoScene.atualizar();
		} else {
			hide();
			GameScene.show( new WndGenoma( resumo ) );
		}
	}
}
