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

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PontosDeMutacao;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.shatteredpixel.shatteredpixeldungeon.Assets;

import java.util.ArrayList;

//Lista as mutações do corpo da cópia, por tipo, com nível e estado dos poderes.
//Tocar numa linha abre os detalhes (evoluir, usar); o botão "Usar" dispara o poder direto.
public class WndMutacoes extends Window {

	private static final int WIDTH_P = 126;
	private static final int WIDTH_L = 170;
	private static final int ALTURA_LINHA = 20;
	private static final int GAP = 2;

	private final int largura;
	//no modo de edição, o botão de cada poder vira a caixa que põe ou tira o poder da barra da tela
	private final boolean editando;
	private RedButton botaoBarra;

	public WndMutacoes(){
		this( false );
	}

	public WndMutacoes( final boolean editando ){
		super();
		this.editando = editando;
		largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		final Hero hero = Dungeon.hero;

		IconTitle titulo = new IconTitle( new ItemSprite( ItemSpriteSheet.GENOMA ), Messages.get( this, "title" ) );
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );
		float y = titulo.bottom() + GAP;

		int pontos = PontosDeMutacao.pontos( hero );
		String textoInfo = editando
				? Messages.get( this, "barra_dica", BarraDeMutacoes.LIMITE )
				: Messages.get( this, "pontos", pontos );
		RenderedTextBlock info = PixelScene.renderTextBlock( textoInfo, 6 );
		info.maxWidth( largura );
		info.setPos( 0, y );
		add( info );
		y = info.bottom() + 2 * GAP;

		//gastar pontos numa mutação nova, escolhida entre três (como no Qud)
		if (!editando && PontosDeMutacao.podeDespertar( hero )) {
			RedButton despertar = new RedButton( Messages.get( this, "despertar", PontosDeMutacao.CUSTO_DESPERTAR ), 6 ) {
				@Override
				protected void onClick() {
					hide();
					PontosDeMutacao.despertar( hero );
				}
			};
			despertar.textColor( 0xFFE070 );
			despertar.setRect( 0, y, largura, 16 );
			add( despertar );
			y = despertar.bottom() + 2 * GAP;
		}

		boolean temPoder = !BarraDeMutacoes.ativas( hero ).isEmpty();
		if (temPoder) {
			botaoBarra = new RedButton( textoBotaoBarra( hero ), 6 ) {
				@Override
				protected void onClick() {
					hide();
					GameScene.show( new WndMutacoes( !editando ) );
				}
			};
			botaoBarra.setRect( 0, y, largura, 16 );
			add( botaoBarra );
			y = botaoBarra.bottom() + 2 * GAP;
		}

		ArrayList<Mutacao> lista = Mutacao.instancias( hero );
		ArrayList<Enxerto> enxertos = Enxerto.doCorpo( hero );
		if (lista.isEmpty() && enxertos.isEmpty()) {
			RenderedTextBlock vazio = PixelScene.renderTextBlock( Messages.get( this, "vazio" ), 6 );
			vazio.maxWidth( largura );
			vazio.setPos( 0, y );
			add( vazio );
			resize( largura, (int)vazio.bottom() );
			return;
		}

		final Component conteudo = new Component();
		final ArrayList<Linha> linhas = new ArrayList<>();
		float cy = 0;
		Mutacao.Tipo tipoAtual = null;
		for (Mutacao m : lista) {
			if (m.tipo() != tipoAtual) {
				tipoAtual = m.tipo();
				RenderedTextBlock cab = PixelScene.renderTextBlock( tipoAtual.nome(), 7 );
				cab.hardlight( tipoAtual.cor );
				cab.setPos( 0, cy + 1 );
				conteudo.add( cab );
				cy = cab.bottom() + GAP;
			}
			Linha l = new Linha( m, null, hero );
			l.setRect( 0, cy, largura, ALTURA_LINHA );
			conteudo.add( l );
			linhas.add( l );
			cy = l.bottom() + 1;
		}

		//enxertos de bichos ficam numa seção própria, com a carga quimérica do corpo
		if (!enxertos.isEmpty()) {
			RenderedTextBlock cab = PixelScene.renderTextBlock( Messages.get( this, "enxertos" ), 7 );
			cab.hardlight( Enxerto.COR );
			cab.setPos( 0, cy + 1 );
			conteudo.add( cab );
			cy = cab.bottom() + 1;

			RenderedTextBlock carga = PixelScene.renderTextBlock( Messages.get( this, "carga",
					Enxerto.carga( hero ), Enxerto.estado( hero ).nome() ), 5 );
			carga.hardlight( 0xAAAAAA );
			carga.maxWidth( largura );
			carga.setPos( 0, cy );
			conteudo.add( carga );
			cy = carga.bottom() + GAP;

			for (Enxerto e : enxertos) {
				Linha l = new Linha( null, e, hero );
				l.setRect( 0, cy, largura, ALTURA_LINHA );
				conteudo.add( l );
				linhas.add( l );
				cy = l.bottom() + 1;
			}
		}
		conteudo.setSize( largura, cy );

		float maxAltura = PixelScene.uiCamera.height * 0.8f - y - 10;
		float altura = Math.min( cy, maxAltura );
		//a janela precisa ter o tamanho final antes do painel de rolagem calcular a câmera dele
		resize( largura, (int)(y + altura) );

		ScrollPane rolagem = new ScrollPane( conteudo ) {
			@Override
			public void onClick( float x, float y ) {
				for (Linha l : linhas) {
					if (l.clicar( x, y )) return;
				}
			}
		};
		add( rolagem );
		rolagem.setRect( 0, y, largura, altura );
	}

	private String textoBotaoBarra( Hero hero ){
		if (editando) return Messages.get( this, "barra_pronto" );
		return Messages.get( this, "barra_editar", BarraDeMutacoes.quantos( hero ), BarraDeMutacoes.LIMITE );
	}

	private class Linha extends Component {

		private final Mutacao m;
		private final Enxerto enx;
		private final Hero hero;
		//o poder ativo da linha: a própria mutação ativa, ou o poder que o enxerto dá
		private final MutacaoAtiva poder;

		private ColorBlock fundo;
		private Image icone;
		private RenderedTextBlock nome;
		private RenderedTextBlock estado;
		private NinePatch botao;
		private RenderedTextBlock textoBotao;
		private Image caixa;

		Linha( Mutacao m, Enxerto enx, Hero hero ){
			super();
			this.m = m;
			this.enx = enx;
			this.hero = hero;
			MutacaoAtiva p = m instanceof MutacaoAtiva ? (MutacaoAtiva) m : null;
			if (enx != null && enx.poder() != null) p = hero.buff( enx.poder() );
			this.poder = p;

			fundo = new ColorBlock( 1, 1, 0x22FFFFFF );
			add( fundo );

			if (enx != null) {
				icone = IconesQudgeon.get( enx.icone() );
				add( icone );
				nome = PixelScene.renderTextBlock( enx.name() + " "
						+ Messages.get( WndMutacoes.class, "nv", enx.nivel, Enxerto.NIVEL_MAX ), 6 );
				add( nome );
				estado = PixelScene.renderTextBlock( enx.parte().nome(), 5 );
				estado.hardlight( 0xAAAAAA );
				add( estado );
				criarBotaoDoPoder();
				return;
			}

			icone = IconesQudgeon.get( m.icone() );
			add( icone );

			String n = m.name();
			if (m.nivelMax() > 1) n += " " + Messages.get( WndMutacoes.class, "nv", m.nivel, m.nivelMax() );
			nome = PixelScene.renderTextBlock( n, 6 );
			if (m.podeEvoluir( hero )) nome.hardlight( 0xFFE070 );
			add( nome );

			String e = m.parte().nome();
			if (m.podeEvoluir( hero )) e = Messages.get( WndMutacoes.class, "pode_evoluir" );
			estado = PixelScene.renderTextBlock( e, 5 );
			estado.hardlight( 0xAAAAAA );
			add( estado );

			criarBotaoDoPoder();
		}

		private void criarBotaoDoPoder(){
			if (poder != null && editando) {
				botao = Chrome.get( Chrome.Type.GREY_BUTTON );
				add( botao );
				caixa = new Image();
				atualizarCaixa();
				add( caixa );
			} else if (poder != null) {
				MutacaoAtiva a = poder;
				botao = Chrome.get( a.pronta() ? Chrome.Type.RED_BUTTON : Chrome.Type.GREY_BUTTON );
				add( botao );
				textoBotao = PixelScene.renderTextBlock( a.pronta()
						? Messages.get( WndMutacoes.class, "usar" )
						: Integer.toString( (int)Math.ceil( a.recarga ) ), 6 );
				if (!a.pronta()) textoBotao.hardlight( 0x999999 );
				add( textoBotao );
			}
		}

		@Override
		protected void layout() {
			fundo.x = x;
			fundo.y = y;
			fundo.size( width, height );

			icone.x = x + 2;
			icone.y = y + (height - icone.height()) / 2f;
			PixelScene.align( icone );

			float direita = x + width;
			if (botao != null) {
				botao.size( 26, height - 4 );
				botao.x = x + width - botao.width() - 1;
				botao.y = y + 2;
				if (caixa != null) {
					caixa.x = botao.x + (botao.width() - caixa.width()) / 2f;
					caixa.y = botao.y + (botao.height() - caixa.height()) / 2f;
					PixelScene.align( caixa );
				} else {
					textoBotao.setPos( botao.x + (botao.width() - textoBotao.width()) / 2f,
							botao.y + (botao.height() - textoBotao.height()) / 2f );
					PixelScene.align( textoBotao );
				}
				direita = botao.x - 2;
			}

			float tx = icone.x + 16 + 3;
			nome.maxWidth( (int)(direita - tx) );
			nome.setPos( tx, y + 2 );
			estado.maxWidth( (int)(direita - tx) );
			estado.setPos( tx, nome.bottom() + 1 );
			PixelScene.align( nome );
			PixelScene.align( estado );
		}

		private void atualizarCaixa(){
			BarraDeMutacoes.organizar( hero );
			caixa.copy( Icons.get( poder.barra > 0 ? Icons.CHECKED : Icons.UNCHECKED ) );
		}

		boolean clicar( float px, float py ){
			if (!inside( px, py )) return false;
			if (caixa != null && px >= botao.x) {
				MutacaoAtiva a = poder;
				if (BarraDeMutacoes.alternar( hero, a )) {
					Sample.INSTANCE.play( Assets.Sounds.CLICK );
					atualizarCaixa();
					if (botaoBarra != null) botaoBarra.text( textoBotaoBarra( hero ) );
				} else {
					GameScene.show( new WndMessage( Messages.get( WndMutacoes.class, "barra_cheia", BarraDeMutacoes.LIMITE ) ) );
				}
				return true;
			}
			if (botao != null && px >= botao.x) {
				MutacaoAtiva a = poder;
				if (a.pronta()) {
					hide();
					a.usar( hero );
				} else {
					a.usar( hero ); //só avisa quanto falta
				}
				return true;
			}
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
			if (enx != null) {
				GameScene.show( new WndTitledMessage( IconesQudgeon.get( enx.icone() ), enx.name(), enx.desc() ) );
				return true;
			}
			GameScene.show( new WndMutacao( m, WndMutacoes.this ) );
			return true;
		}
	}
}
