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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//Oficina do robô: estado, conserto, remontagem, módulos e desmontagem.
public class WndRobo extends Window {

	private static final int WIDTH_P = 126;
	private static final int WIDTH_L = 170;
	private static final int ALTURA_LINHA = 18;
	private static final int ALTURA_BOTAO = 18;
	private static final int GAP = 2;

	private final NucleoDeRobo nucleo;

	public WndRobo( final NucleoDeRobo nucleo ){
		super();
		this.nucleo = nucleo;
		int largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		final Hero hero = Dungeon.hero;
		final Robo robo = Robo.ativo();

		IconTitle titulo = new IconTitle( IconesRobos.get( nucleo.chassi.icone ), Messages.titleCase( nucleo.chassi.nome() ) );
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );
		float y = titulo.bottom() + GAP;

		String estado = robo != null
				? Messages.get( this, "ativo", robo.HP, robo.HT )
				: Messages.get( this, "destruido" );
		RenderedTextBlock info = PixelScene.renderTextBlock( estado + " "
				+ Messages.get( this, "sucata", Oficina.sucata( hero ) ), 6 );
		info.maxWidth( largura );
		info.setPos( 0, y );
		add( info );
		y = info.bottom() + 2 * GAP;

		if (robo != null) {
			RedButton consertar = new RedButton( Messages.get( this, "consertar", Oficina.CUSTO_CONSERTO ), 7 ) {
				@Override
				protected void onClick() {
					if (Oficina.consertar( hero, robo )) reabrir();
				}
			};
			consertar.enable( robo.HP < robo.HT && Oficina.sucata( hero ) >= Oficina.CUSTO_CONSERTO );
			consertar.setRect( 0, y, (largura - GAP) / 2f, ALTURA_BOTAO );
			add( consertar );

			RedButton comandar = new RedButton( Messages.get( this, "comandar" ), 7 ) {
				@Override
				protected void onClick() {
					hide();
					nucleo.execute( hero, NucleoDeRobo.AC_COMANDAR );
				}
			};
			comandar.setRect( consertar.right() + GAP, y, (largura - GAP) / 2f, ALTURA_BOTAO );
			add( comandar );
			y = comandar.bottom() + 2 * GAP;
		} else {
			final int custo = nucleo.chassi.custoRemontar();
			RedButton remontar = new RedButton( Messages.get( this, "remontar", custo ), 7 ) {
				@Override
				protected void onClick() {
					if (Oficina.remontar( hero, nucleo )) hide();
				}
			};
			remontar.enable( Oficina.sucata( hero ) >= custo );
			remontar.setRect( 0, y, largura, ALTURA_BOTAO );
			add( remontar );
			y = remontar.bottom() + 2 * GAP;
		}

		RenderedTextBlock rotulo = PixelScene.renderTextBlock( Messages.get( this, "modulos",
				nucleo.modulos.size(), nucleo.encaixes() ), 6 );
		rotulo.maxWidth( largura );
		rotulo.setPos( 0, y );
		add( rotulo );
		y = rotulo.bottom() + GAP;

		Component conteudo = new Component();
		final ArrayList<Linha> linhas = new ArrayList<>();
		float cy = 0;
		ArrayList<ModuloRobo> ordem = new ArrayList<>( nucleo.modulos );
		for (ModuloRobo m : ModuloRobo.values()) if (!ordem.contains( m )) ordem.add( m );
		for (ModuloRobo m : ordem) {
			Linha l = new Linha( m, hero );
			l.setRect( 0, cy, largura, ALTURA_LINHA );
			conteudo.add( l );
			linhas.add( l );
			cy = l.bottom() + 1;
		}
		conteudo.setSize( largura, cy );

		float altura = Math.min( cy, PixelScene.uiCamera.height * 0.8f - y - ALTURA_BOTAO - 3 * GAP - 10 );
		float fundoLista = y + altura + 2 * GAP;
		resize( largura, (int)(fundoLista + ALTURA_BOTAO) );

		ScrollPane rolagem = new ScrollPane( conteudo ) {
			@Override
			public void onClick( float x, float y ) {
				for (Linha l : linhas) {
					if (l.inside( x, y )) {
						escolher( l.modulo, hero );
						return;
					}
				}
			}
		};
		add( rolagem );
		rolagem.setRect( 0, y, largura, altura );

		RedButton desmontar = new RedButton( Messages.get( this, "desmontar" ), 7 ) {
			@Override
			protected void onClick() {
				confirmarDesmontar( hero );
			}
		};
		desmontar.textColor( 0xFF9A80 );
		desmontar.setRect( 0, fundoLista, largura, ALTURA_BOTAO );
		add( desmontar );
	}

	private void reabrir(){
		hide();
		GameScene.show( new WndRobo( nucleo ) );
	}

	private void escolher( final ModuloRobo m, final Hero hero ){
		final boolean instalado = nucleo.modulos.contains( m );
		final boolean cabe = nucleo.modulos.size() < nucleo.encaixes();
		final boolean podePagar = Oficina.sucata( hero ) >= m.custo;

		String texto = m.desc() + "\n\n";
		String botao;
		if (instalado) {
			texto += Messages.get( this, "remover_aviso" );
			botao = Messages.get( this, "remover" );
		} else if (!cabe) {
			texto += Messages.get( this, "sem_encaixe" );
			botao = null;
		} else if (!podePagar) {
			texto += Messages.get( this, "sem_sucata", m.custo, Oficina.sucata( hero ) );
			botao = null;
		} else {
			botao = Messages.get( this, "instalar", m.custo );
		}

		String[] opcoes = botao == null ? new String[0] : new String[]{ botao };
		GameScene.show( new WndOptions( IconesRobos.get( m.icone() ), m.nome(), texto, opcoes ) {
			@Override
			protected void onSelect( int index ) {
				if (instalado) {
					Oficina.remover( nucleo, m );
				} else if (!Oficina.instalar( hero, nucleo, m )) {
					return;
				}
				reabrir();
			}
		} );
	}

	private void confirmarDesmontar( final Hero hero ){
		int volta = Oficina.devolucao( nucleo );
		GameScene.show( new WndOptions( IconesRobos.get( nucleo.chassi.icone ),
				Messages.get( this, "desmontar" ),
				Messages.get( this, "desmontar_aviso", volta ),
				Messages.get( this, "desmontar_sim" ), Messages.get( this, "desmontar_nao" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) {
					Oficina.desmontar( hero, nucleo );
					WndRobo.this.hide();
				}
			}
		} );
	}

	private class Linha extends Component {

		final ModuloRobo modulo;
		private ColorBlock fundo;
		private Image icone;
		private RenderedTextBlock nome;
		private RenderedTextBlock custo;

		Linha( ModuloRobo modulo, Hero hero ){
			super();
			this.modulo = modulo;
			boolean instalado = nucleo.modulos.contains( modulo );

			fundo = new ColorBlock( 1, 1, instalado ? 0x445FD6E0 : 0x22FFFFFF );
			add( fundo );
			icone = IconesRobos.get( modulo.icone() );
			add( icone );
			nome = PixelScene.renderTextBlock( modulo.nome(), 6 );
			if (instalado) nome.hardlight( 0x5FD6E0 );
			add( nome );
			custo = PixelScene.renderTextBlock( instalado
					? Messages.get( WndRobo.class, "instalado" )
					: Integer.toString( modulo.custo ), 6 );
			if (!instalado && Oficina.sucata( hero ) < modulo.custo) custo.hardlight( 0xCC5555 );
			add( custo );
		}

		@Override
		protected void layout() {
			fundo.x = x;
			fundo.y = y;
			fundo.size( width, height );
			icone.x = x + 1;
			icone.y = y + (height - icone.height()) / 2f;
			custo.setPos( x + width - custo.width() - 3, y + (height - custo.height()) / 2f );
			nome.maxWidth( (int)(custo.left() - icone.x - 20) );
			nome.setPos( icone.x + 18, y + (height - nome.height()) / 2f );
			PixelScene.align( icone );
			PixelScene.align( nome );
			PixelScene.align( custo );
		}
	}
}
