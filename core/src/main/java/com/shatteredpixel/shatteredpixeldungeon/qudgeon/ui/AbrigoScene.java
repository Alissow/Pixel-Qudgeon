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
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Construcao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Elevador;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CamaraDeEnxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.FragmentoDeMemoria;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.StartScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.RectF;

import java.util.ArrayList;

//O hub entre as cópias: mostra os Fragmentos de Memória guardados, as construções,
//o genoma e o modo Permamorte, e leva para a escolha de herói.
public class AbrigoScene extends PixelScene {

	private static final int GAP = 2;
	private static final int BTN_HEIGHT = 20;

	@Override
	public void create() {
		super.create();

		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.THEME_1, Assets.Music.THEME_2},
				new float[]{1, 1},
				false);

		uiCamera.visible = false;

		Abrigo.carregar();

		int w = Camera.main.width;
		int h = Camera.main.height;
		RectF insets = getCommonInsets();

		TitleBackground bg = new TitleBackground( w, h );
		add( bg );

		w -= insets.left + insets.right;
		h -= insets.top + insets.bottom;

		float largura = Math.min( w - 8, landscape() ? 300 : 190 );
		float esquerda = insets.left + (w - largura) / 2f;

		IconTitle titulo = new IconTitle( new ItemSprite( ItemSpriteSheet.FRAGMENTO ), Messages.get( this, "title" ) );
		titulo.setSize( largura, 0 );
		titulo.setPos( insets.left + (w - titulo.reqWidth()) / 2f, insets.top + 3 );
		align( titulo );
		add( titulo );

		RenderedTextBlock info = PixelScene.renderTextBlock( 6 );
		info.text( Messages.get( this, "info", Abrigo.fragmentos, Abrigo.copias, Abrigo.recorde ), (int)largura );
		info.setPos( insets.left + (w - info.width()) / 2f, titulo.bottom() + 3 );
		align( info );
		add( info );

		// ---- moradores do Abrigo, lado a lado ----
		FaixaMoradores faixa = new FaixaMoradores();
		float fimDoTopo = info.bottom();
		if (!faixa.vazia()) {
			faixa.setRect( esquerda, info.bottom() + 4, largura, FaixaMoradores.ALTURA );
			add( faixa );
			fimDoTopo = faixa.bottom();
		}

		// ---- linhas: Amuleto, moldes de classe, construções e genoma ----
		ArrayList<LinhaAbrigo> linhas = new ArrayList<>();

		//depois de uma vitória, o Amuleto espera uma decisão; depois, a linha guarda os finais vistos
		if (Moradores.amuletoPendente || Moradores.finaisVistos() > 0) {
			boolean pendenteAmuleto = Moradores.amuletoPendente;
			LinhaAbrigo linhaAmuleto = new LinhaAbrigo( new ItemSprite( ItemSpriteSheet.AMULET ),
					Messages.get( WndAmuleto.class, "title" ),
					pendenteAmuleto ? Messages.get( this, "amuleto_pendente" )
							: Messages.get( this, "amuleto_finais", Moradores.finaisVistos(), Moradores.Final.values().length ),
					pendenteAmuleto ? "!" : "" ) {
				@Override
				protected void onClick() {
					ShatteredPixelDungeon.scene().addToFront( new WndAmuleto() );
				}
			};
			if (pendenteAmuleto) {
				linhaAmuleto.corDoDetalhe( Window.TITLE_COLOR );
				linhaAmuleto.corDoMarcador( Window.TITLE_COLOR );
			}
			linhas.add( linhaAmuleto );
		}

		int prontos = Abrigo.moldesProntos();
		int totalMoldes = HeroClass.values().length;
		int menorCusto = Abrigo.menorCustoDeMolde();
		LinhaAbrigo linhaMoldes = new LinhaAbrigo( WndMolde.retrato( HeroClass.WARRIOR ),
				Messages.get( WndMoldes.class, "title" ),
				menorCusto < 0 ? Messages.get( this, "moldes_completos" ) : Messages.get( this, "moldes_proximo", menorCusto ),
				Messages.get( this, "moldes", prontos, totalMoldes ) ) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront( new WndMoldes() );
			}
		};
		if (Abrigo.algumMoldeAoAlcance()) {
			linhaMoldes.corDoMarcador( FragmentoDeMemoria.COR );
			linhaMoldes.corDoDetalhe( FragmentoDeMemoria.COR );
		} else if (prontos >= totalMoldes) {
			linhaMoldes.corDoMarcador( Window.TITLE_COLOR );
		}
		linhas.add( linhaMoldes );

		for (final Construcao c : Construcao.values()) {
			int nv = Abrigo.nivel( c );
			LinhaAbrigo linha = new LinhaAbrigo( c.icone(), c.nome(), c.resumo( nv ),
					Messages.get( this, "nivel", nv, Construcao.NIVEL_MAX ) ) {
				@Override
				protected void onClick() {
					if (c == Construcao.CAMARA) {
						ShatteredPixelDungeon.scene().addToFront( new WndCamara() );
					} else if (c == Construcao.ELEVADOR) {
						ShatteredPixelDungeon.scene().addToFront( new WndElevador() );
					} else {
						ShatteredPixelDungeon.scene().addToFront( new WndConstrucao( c ) );
					}
				}
			};
			if (c == Construcao.CAMARA && CamaraDeEnxerto.esperandoEscolha()) {
				linha.corDoDetalhe( Window.TITLE_COLOR );
			}
			if (Abrigo.podeMelhorar( c )) {
				linha.corDoMarcador( FragmentoDeMemoria.COR );
			} else if (nv >= Construcao.NIVEL_MAX) {
				linha.corDoMarcador( Window.TITLE_COLOR );
			}
			linhas.add( linha );
		}

		String genoma;
		boolean pendente = Abrigo.ultima != null && Abrigo.ultima.escolhaPendente();
		if (pendente) {
			genoma = Messages.get( this, "genoma_pendente", Abrigo.ultima.copia );
		} else if (Abrigo.genoma != null) {
			genoma = Mutacao.nome( Abrigo.genoma );
		} else {
			genoma = Messages.get( this, "genoma_vazio" );
		}
		LinhaAbrigo linhaGenoma = new LinhaAbrigo( new ItemSprite( ItemSpriteSheet.GENOMA ),
				Messages.get( WndGenoma.class, "title" ), genoma, pendente ? "!" : "" ) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront( new WndGenoma( false ) );
			}
		};
		if (pendente) {
			linhaGenoma.corDoDetalhe( Window.TITLE_COLOR );
			linhaGenoma.corDoMarcador( Window.TITLE_COLOR );
		}
		linhas.add( linhaGenoma );

		int colunas = landscape() ? 2 : 1;
		float larguraLinha = colunas == 1 ? largura : (largura - GAP) / 2f;
		float alturaLinha = 0;
		for (LinhaAbrigo l : linhas) {
			alturaLinha = Math.max( alturaLinha, l.alturaPara( larguraLinha ) );
		}

		// ---- botões de baixo ----
		final CheckBox permamorte = new CheckBox( Messages.get( this, "permamorte" ) ) {
			@Override
			protected void onClick() {
				super.onClick();
				Abrigo.permamorte( checked() );
			}
		};
		permamorte.checked( Abrigo.permamorte );

		IconButton infoPermamorte = new IconButton( Icons.get( Icons.INFO ) ) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront( new WndTitledMessage(
						Icons.get( Icons.WARNING ),
						Messages.get( AbrigoScene.class, "permamorte" ),
						Messages.get( AbrigoScene.class, "permamorte_desc" ) ) );
			}
		};

		int andarInicial = Elevador.andarEscolhido();
		StyledButton descer = new StyledButton( Chrome.Type.GREY_BUTTON_TR, andarInicial > 1
				? Messages.get( this, "descer_elevador", andarInicial )
				: Messages.get( this, "descer" ) ) {
			@Override
			protected void onClick() {
				comecar();
			}
		};
		descer.icon( Icons.get( Icons.ENTER ) );
		descer.textColor( Window.TITLE_COLOR );

		// ---- distribuição vertical ----
		int linhasDeLinhas = (linhas.size() + colunas - 1) / colunas;
		float topo = fimDoTopo + 4;
		float fundo = insets.top + h - 3;
		float necessario = linhasDeLinhas * alturaLinha + BTN_HEIGHT * 2;
		float folga = Math.max( GAP, Math.min( 8, (fundo - topo - necessario) / (linhasDeLinhas + 2) ) );

		//em telas altas, centraliza o bloco no espaço que sobra
		float alturaBloco = necessario + folga * (linhasDeLinhas + 1);
		float y = topo + Math.max( 0, (fundo - topo - alturaBloco) / 3f );
		for (int i = 0; i < linhas.size(); i++) {
			LinhaAbrigo l = linhas.get( i );
			int col = i % colunas;
			l.setRect( esquerda + col * (larguraLinha + GAP), y, larguraLinha, alturaLinha );
			align( l );
			add( l );
			if (col == colunas - 1 || i == linhas.size() - 1) {
				y += alturaLinha + folga;
			}
		}

		permamorte.setRect( esquerda, y, largura - BTN_HEIGHT - GAP, BTN_HEIGHT );
		add( permamorte );
		infoPermamorte.setRect( permamorte.right() + GAP, y, BTN_HEIGHT, BTN_HEIGHT );
		add( infoPermamorte );
		y += BTN_HEIGHT + folga;

		descer.setRect( esquerda, y, largura, BTN_HEIGHT );
		add( descer );

		ExitButton btnExit = new ExitButton();
		btnExit.setPos( Camera.main.width - btnExit.width() - insets.right, insets.top );
		add( btnExit );

		//histórico das cópias, para compartilhar com quem ajusta os números
		BotaoHistorico historico = new BotaoHistorico();
		historico.setPos( insets.left, insets.top );
		add( historico );

		fadeIn();

		//a fala de uma entrega ou o final escolhido, depois que o Abrigo foi refeito
		WndMorador.mostrarPendente();
		WndAmuleto.mostrarPendente();
	}

	private static void comecar(){
		if (GamesInProgress.checkAll().size() == 0) {
			GamesInProgress.selectedClass = null;
			GamesInProgress.curSlot = 1;
			ShatteredPixelDungeon.switchScene( HeroSelectScene.class );
		} else {
			ShatteredPixelDungeon.switchNoFade( StartScene.class );
		}
	}

	public static void atualizar(){
		if (ShatteredPixelDungeon.scene() instanceof AbrigoScene) {
			ShatteredPixelDungeon.seamlessResetScene();
		}
	}

	@Override
	protected void onBackPressed() {
		ShatteredPixelDungeon.switchNoFade( TitleScene.class );
	}
}
