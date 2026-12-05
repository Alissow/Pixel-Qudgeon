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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Sucata;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mods.Mod;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mods.Mods;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//Bancada portátil: mostra os encaixes do item (arma, arma de arremesso, varinha ou armadura)
//e os mods que dá para montar nele com a sucata da mochila.
public class WndModificar extends Window {

	private static final int WIDTH_P = 126;
	private static final int WIDTH_L = 170;
	private static final int ALTURA_LINHA = 18;
	private static final int GAP = 2;

	private final Item item;

	public WndModificar( final Item item ){
		super();
		this.item = item;
		int largura = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		final Hero hero = Dungeon.hero;

		IconTitle titulo = new IconTitle( item );
		titulo.setRect( 0, 0, largura, 0 );
		add( titulo );
		float y = titulo.bottom() + GAP;

		String texto = Messages.get( this, "info",
				Mods.instalados( item ).size(), Mods.encaixes( item ), sucata( hero ) );
		if (item instanceof MissileWeapon) {
			texto += " " + Messages.get( this, "info_arremesso" );
		}
		RenderedTextBlock info = PixelScene.renderTextBlock( texto, 6 );
		info.maxWidth( largura );
		info.setPos( 0, y );
		add( info );
		y = info.bottom() + 2 * GAP;

		Component conteudo = new Component();
		final ArrayList<Linha> linhas = new ArrayList<>();
		float cy = 0;
		for (Mod m : Mods.opcoes( item )) {
			Linha l = new Linha( m, hero );
			l.setRect( 0, cy, largura, ALTURA_LINHA );
			conteudo.add( l );
			linhas.add( l );
			cy = l.bottom() + 1;
		}
		conteudo.setSize( largura, cy );

		float altura = Math.min( cy, PixelScene.uiCamera.height * 0.8f - y - 10 );
		resize( largura, (int)(y + altura) );

		ScrollPane rolagem = new ScrollPane( conteudo ) {
			@Override
			public void onClick( float x, float y ) {
				for (Linha l : linhas) {
					if (l.inside( x, y )) {
						escolher( l.mod, hero );
						return;
					}
				}
			}
		};
		add( rolagem );
		rolagem.setRect( 0, y, largura, altura );
	}

	public static int sucata( Hero hero ){
		Sucata s = hero.belongings.getItem( Sucata.class );
		return s == null ? 0 : s.quantity();
	}

	//abre a bancada certa: o cajado do mago pergunta se o mod vai no cajado ou na varinha dentro dele
	public static void abrir( final Item item ){
		if (item instanceof MagesStaff && ((MagesStaff) item).imbuedWand() != null) {
			final MagesStaff cajado = (MagesStaff) item;
			final Wand varinha = cajado.imbuedWand();
			GameScene.show( new WndOptions( new ItemSprite( cajado ),
					Messages.titleCase( cajado.name() ),
					Messages.get( WndModificar.class, "cajado_pergunta" ),
					Messages.get( WndModificar.class, "cajado_arma" ),
					Messages.get( WndModificar.class, "cajado_varinha" ) ) {
				@Override
				protected void onSelect( int index ) {
					GameScene.show( new WndModificar( index == 0 ? cajado : varinha ) );
				}
			} );
		} else {
			GameScene.show( new WndModificar( item ) );
		}
	}

	private void escolher( final Mod m, final Hero hero ){
		final boolean instalado = Mods.instalado( item, m );
		final boolean cabe = Mods.instalados( item ).size() < Mods.encaixes( item );
		final int custo = Mods.custo( item, m );
		final boolean podePagar = sucata( hero ) >= custo;

		String texto = m.desc() + "\n\n";
		String botao;
		if (instalado) {
			texto += Messages.get( this, "remover_aviso" );
			botao = Messages.get( this, "remover" );
		} else if (!cabe) {
			texto += Messages.get( this, "sem_encaixe" );
			botao = null;
		} else if (!podePagar) {
			texto += Messages.get( this, "sem_sucata", custo, sucata( hero ) );
			botao = null;
		} else {
			botao = Messages.get( this, "instalar", custo );
		}

		String[] opcoes = botao == null ? new String[0] : new String[]{ botao };
		GameScene.show( new WndOptions( m.icone(), m.nome(), texto, opcoes ) {
			@Override
			protected void onSelect( int index ) {
				if (instalado) {
					Mods.remover( item, m );
					GLog.i( Messages.get( WndModificar.class, "removeu", m.nome() ) );
					Sample.INSTANCE.play( SonsQudgeon.FERRAMENTA );
				} else {
					Sucata s = hero.belongings.getItem( Sucata.class );
					if (s == null || s.quantity() < custo || !Mods.podeInstalar( item, m )) return;
					if (s.quantity() == custo) {
						s.detachAll( hero.belongings.backpack );
					} else {
						s.quantity( s.quantity() - custo );
					}
					Mods.instalar( item, m );
					efeito( hero );
					GLog.p( Messages.get( WndModificar.class, "instalou", m.nome(), item.name() ) );
				}
				Item.updateQuickslot();
				WndModificar.this.hide();
				GameScene.show( new WndModificar( item ) );
			}
		} );
	}

	private static void efeito( Hero hero ){
		if (hero.sprite == null) return;
		hero.sprite.centerEmitter().burst( SparkParticle.FACTORY, 16 );
		CellEmitter.get( hero.pos ).burst( Speck.factory( Speck.FORGE ), 2 );
		Onda.em( hero.pos, 0xFFB040, 2f, 0.35f );
		Sample.INSTANCE.play( SonsQudgeon.ENCAIXE );
		hero.sprite.operate( hero.pos );
		hero.spend( 1f );
		hero.busy();
	}

	private class Linha extends Component {

		final Mod mod;
		private ColorBlock fundo;
		private Image icone;
		private RenderedTextBlock nome;
		private RenderedTextBlock custo;

		Linha( Mod mod, Hero hero ){
			super();
			this.mod = mod;
			boolean instalado = Mods.instalado( item, mod );
			int preco = Mods.custo( item, mod );

			fundo = new ColorBlock( 1, 1, instalado ? 0x44FFB040 : 0x22FFFFFF );
			add( fundo );
			icone = mod.icone();
			add( icone );
			nome = PixelScene.renderTextBlock( mod.nome(), 6 );
			if (instalado) nome.hardlight( 0xFFB040 );
			add( nome );
			custo = PixelScene.renderTextBlock( instalado
					? Messages.get( WndModificar.class, "instalado" )
					: Integer.toString( preco ), 6 );
			if (!instalado && sucata( hero ) < preco) custo.hardlight( 0xCC5555 );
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
