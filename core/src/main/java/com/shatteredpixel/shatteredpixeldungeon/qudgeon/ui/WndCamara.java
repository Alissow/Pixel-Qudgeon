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
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Construcao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CamaraDeEnxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.FragmentoDeMemoria;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

//A Câmara de Enxerto no Abrigo: o nível da construção, o botão de melhorar e a grade de tecidos.
//Cada tecido registrado pode ser escolhido para a próxima cópia; os que faltam aparecem apagados.
public class WndCamara extends Window {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 160;
	private static final int GAP = 2;
	private static final int BTN_HEIGHT = 18;
	private static final int CELULA = 20;

	//algo mudou com a janela aberta: o Abrigo precisa se redesenhar ao fechar
	private boolean mudou;

	public WndCamara(){
		this( false );
	}

	private WndCamara( boolean mudou ){
		super();
		this.mudou = mudou;

		final Construcao c = Construcao.CAMARA;
		int largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		int nv = Abrigo.nivel( c );

		IconTitle titulo = new IconTitle( c.icone(),
				Messages.get( WndConstrucao.class, "title", c.nome(), nv, Construcao.NIVEL_MAX ) );
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );

		StringBuilder texto = new StringBuilder( c.descricao() );
		texto.append( "\n\n" ).append( Messages.get( WndConstrucao.class, "agora", c.efeito( nv ) ) );
		if (nv < Construcao.NIVEL_MAX) {
			texto.append( "\n\n" ).append( Messages.get( WndConstrucao.class, "proximo", c.efeito( nv + 1 ) ) );
		}
		if (Abrigo.permamorte) {
			texto.append( "\n\n" ).append( Messages.get( WndConstrucao.class, "permamorte" ) );
		}

		RenderedTextBlock corpo = PixelScene.renderTextBlock( texto.toString(), 6 );
		corpo.maxWidth( largura );
		corpo.setPos( 0, titulo.bottom() + 2*GAP );
		add( corpo );

		float y = corpo.bottom() + 2*GAP;

		if (nv < Construcao.NIVEL_MAX) {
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
						reabrir();
					}
				}
			};
			btn.icon( new ItemSprite( ItemSpriteSheet.FRAGMENTO ) );
			btn.enable( pode );
			if (pode) btn.textColor( FragmentoDeMemoria.COR );
			btn.setRect( 0, y, largura, BTN_HEIGHT );
			add( btn );
			y = btn.bottom() + 2*GAP;
		}

		// ---- tecidos ----
		String estado;
		if (CamaraDeEnxerto.vagas() == 0) {
			estado = Messages.get( this, "tecidos_sem_camara" );
		} else if (CamaraDeEnxerto.quantosRegistrados() == 0) {
			estado = Messages.get( this, "tecidos_nenhum" );
		} else {
			estado = Messages.get( this, CamaraDeEnxerto.vagas() > 1 ? "tecidos_escolher_2" : "tecidos_escolher_1" );
		}
		RenderedTextBlock cabecalho = PixelScene.renderTextBlock( 6 );
		cabecalho.text( Messages.get( this, "tecidos", CamaraDeEnxerto.quantosRegistrados(), Enxerto.TODOS.size() )
				+ " " + estado, largura );
		cabecalho.setPos( 0, y );
		add( cabecalho );
		y = cabecalho.bottom() + 2*GAP;

		int colunas = Math.max( 1, (largura + GAP) / (CELULA + GAP) );
		float recuo = (largura - (colunas * (CELULA + GAP) - GAP)) / 2f;
		int i = 0;
		for (final Class<? extends Enxerto> e : Enxerto.TODOS) {
			Tecido t = new Tecido( e );
			int col = i % colunas;
			int lin = i / colunas;
			t.setRect( recuo + col * (CELULA + GAP), y + lin * (CELULA + GAP), CELULA, CELULA );
			add( t );
			i++;
		}
		int linhas = (Enxerto.TODOS.size() + colunas - 1) / colunas;
		y += linhas * (CELULA + GAP);

		resize( largura, (int)y - GAP );
	}

	private void reabrir(){
		mudou = false;
		hide();
		ShatteredPixelDungeon.scene().addToFront( new WndCamara( true ) );
	}

	@Override
	public void hide() {
		super.hide();
		if (mudou) AbrigoScene.atualizar();
	}

	//um quadrado da grade: ícone do enxerto com fundo na cor do estado (escolhido, registrado ou desconhecido)
	private class Tecido extends Button {

		private final Class<? extends Enxerto> enxerto;
		private ColorBlock fundo;
		private Image icone;

		Tecido( Class<? extends Enxerto> enxerto ){
			super();
			this.enxerto = enxerto;

			boolean registrado = CamaraDeEnxerto.registrado( enxerto );
			boolean escolhido = CamaraDeEnxerto.escolhido( enxerto );

			boolean raro = Enxerto.exemplo( enxerto ).raro();
			//tecido de chefe tem fundo dourado quando registrado
			fundo = new ColorBlock( 1, 1, escolhido ? 0xCC000000 | (Enxerto.COR & 0xFFFFFF)
					: (registrado ? (raro ? 0x66C8A040 : 0x33FFFFFF) : 0x14FFFFFF) );
			add( fundo );

			icone = Enxerto.icone( enxerto );
			if (!registrado) {
				//tecido que nenhuma cópia trouxe ainda: só a silhueta
				icone.brightness( 0f );
				icone.alpha( 0.5f );
			}
			add( icone );
		}

		@Override
		protected void layout() {
			super.layout();
			fundo.x = x;
			fundo.y = y;
			fundo.size( width, height );
			icone.x = x + (width - icone.width()) / 2f;
			icone.y = y + (height - icone.height()) / 2f;
			PixelScene.align( icone );
		}

		@Override
		protected void onPointerDown() {
			fundo.brightness( 1.4f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			fundo.resetColor();
		}

		@Override
		protected void onClick() {
			ShatteredPixelDungeon.scene().addToFront( new WndTecido( enxerto ) );
		}
	}

	//detalhes de um tecido e o botão de levar ou parar de levar nas próximas cópias
	private class WndTecido extends Window {

		WndTecido( final Class<? extends Enxerto> c ){
			super();

			int largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
			Enxerto e = Enxerto.exemplo( c );
			boolean registrado = CamaraDeEnxerto.registrado( c );
			boolean escolhido = CamaraDeEnxerto.escolhido( c );

			Image img = Enxerto.icone( c );
			if (!registrado) img.brightness( 0.3f );
			IconTitle titulo = new IconTitle( img, e.name() );
			titulo.setRect( 0, 0, largura, 0 );
			add( titulo );

			StringBuilder texto = new StringBuilder();
			texto.append( Messages.get( WndCamara.class, "linha", e.parte().nome(), e.nomeDoBicho() ) );
			if (e.raro()) {
				texto.append( "\n" ).append( Messages.get( WndCamara.class, "raro" ) );
			}
			texto.append( "\n\n" ).append( e.vantagem( 1 ) );
			texto.append( "\n\n" ).append( Messages.get( Enxerto.class, "instinto", e.instinto( 1 ) ) );
			texto.append( "\n\n" );
			if (!registrado) {
				texto.append( Messages.get( WndCamara.class, "nao_registrado", e.nomeDoBicho() ) );
			} else if (CamaraDeEnxerto.vagas() == 0) {
				texto.append( Messages.get( WndCamara.class, "construa" ) );
			} else if (escolhido) {
				texto.append( Messages.get( WndCamara.class, CamaraDeEnxerto.nasceEnxertado() ? "escolhido_enxerto" : "escolhido_amostra" ) );
			} else {
				texto.append( Messages.get( WndCamara.class, "registrado" ) );
				StringBuilder saem = new StringBuilder();
				for (Class<? extends Enxerto> sai : CamaraDeEnxerto.substituidos( c )) {
					if (saem.length() > 0) saem.append( ", " );
					saem.append( Enxerto.exemplo( sai ).name() );
				}
				if (saem.length() > 0) {
					texto.append( " " ).append( Messages.get( WndCamara.class, "substitui", saem ) );
				}
			}

			RenderedTextBlock corpo = PixelScene.renderTextBlock( texto.toString(), 6 );
			corpo.maxWidth( largura );
			corpo.setPos( 0, titulo.bottom() + 2*GAP );
			add( corpo );

			float y = corpo.bottom() + 2*GAP;

			if (registrado && CamaraDeEnxerto.vagas() > 0) {
				RedButton btn = new RedButton( Messages.get( WndCamara.class, escolhido ? "tirar" : "levar" ) ) {
					@Override
					protected void onClick() {
						if (CamaraDeEnxerto.escolhido( c )) {
							CamaraDeEnxerto.tirar( c );
						} else {
							CamaraDeEnxerto.escolher( c );
							Sample.INSTANCE.play( SonsQudgeon.CUBA );
						}
						hide();
						reabrir();
					}
				};
				btn.icon( Enxerto.icone( c ) );
				if (!escolhido) btn.textColor( Enxerto.COR );
				btn.setRect( 0, y, largura, BTN_HEIGHT );
				add( btn );
				y = btn.bottom() + GAP;
			} else {
				y -= GAP;
			}

			resize( largura, (int)y - GAP );
		}
	}
}
