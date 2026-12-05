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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Amostra;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.FragmentoDeMemoria;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.SeivaMutagenica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Sucata;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.NucleoDeRobo;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PointF;

import java.util.ArrayList;
import java.util.EnumMap;

//Visão em lista da mochila: cada item numa linha com nome e uma descrição curta,
//agrupados por categoria. Alterna com a grade de ícones pelo botão no título da mochila.
//Tocar faz o mesmo que na grade; segurar abre a descrição completa.
public class ListaDaMochila extends ScrollPane {

	private static final String PREF = "qudgeon_mochila_lista";

	public static boolean ativa(){
		return SPDSettings.getBoolean( PREF, false );
	}

	public static void ativa( boolean valor ){
		SPDSettings.put( PREF, valor );
	}

	//tamanho da caixa do ícone, à esquerda de cada linha
	private static final int ICONE = 22;
	private static final int GAP   = 1;

	private static final int COR_DESC = 0xB4B4AA;

	public enum Categoria {
		EQUIPADOS, ARMAS, ARREMESSO, ARMADURAS, VARINHAS, ANEIS, ARTEFATOS, ACESSORIOS,
		POCOES, PERGAMINHOS, PEDRAS, SEMENTES, COMIDA, BOMBAS, FEITICOS, MATERIAIS, OUTROS;

		public String titulo(){
			return Messages.get( ListaDaMochila.class, "cat_" + name().toLowerCase() );
		}
	}

	public static Categoria categoria( Item item ){
		if (item instanceof MissileWeapon)  return Categoria.ARREMESSO;
		if (item instanceof MeleeWeapon)    return Categoria.ARMAS;
		if (item instanceof Armor)          return Categoria.ARMADURAS;
		if (item instanceof Wand)           return Categoria.VARINHAS;
		if (item instanceof Ring)           return Categoria.ANEIS;
		if (item instanceof Artifact)       return Categoria.ARTEFATOS;
		if (item instanceof Trinket)        return Categoria.ACESSORIOS;
		if (item instanceof NucleoDeRobo)   return Categoria.MATERIAIS;
		if (item instanceof Potion)         return Categoria.POCOES;
		if (item instanceof Scroll)         return Categoria.PERGAMINHOS;
		if (item instanceof Runestone)      return Categoria.PEDRAS;
		if (item instanceof Plant.Seed)     return Categoria.SEMENTES;
		if (item instanceof Food)           return Categoria.COMIDA;
		if (item instanceof Bomb)           return Categoria.BOMBAS;
		if (item instanceof Spell)          return Categoria.FEITICOS;
		if (item instanceof Sucata || item instanceof Amostra
				|| item instanceof SeivaMutagenica || item instanceof FragmentoDeMemoria) {
			return Categoria.MATERIAIS;
		}
		return Categoria.OUTROS;
	}

	//uma linha de números úteis para armas e armaduras, seguida da primeira frase da descrição
	public static String descricaoCurta( Item item ){
		String numeros = null;
		if (item instanceof MeleeWeapon) {
			MeleeWeapon w = (MeleeWeapon) item;
			numeros = w.levelKnown
					? Messages.get( ListaDaMochila.class, "dano", w.min(), w.max(), w.STRReq() )
					: Messages.get( ListaDaMochila.class, "dano_tipico", w.min(0), w.max(0), w.STRReq(0) );
		} else if (item instanceof MissileWeapon) {
			MissileWeapon m = (MissileWeapon) item;
			numeros = m.levelKnown
					? Messages.get( ListaDaMochila.class, "dano_arremesso", m.min(), m.max() )
					: Messages.get( ListaDaMochila.class, "dano_arremesso_tipico", m.min(0), m.max(0) );
		} else if (item instanceof Armor) {
			Armor a = (Armor) item;
			numeros = a.levelKnown
					? Messages.get( ListaDaMochila.class, "defesa", a.DRMin(), a.DRMax(), a.STRReq() )
					: Messages.get( ListaDaMochila.class, "defesa_tipica", a.DRMin(0), a.DRMax(0), a.STRReq(0) );
		}

		String frase;
		try {
			frase = primeiraFrase( item.desc() );
		} catch (Exception e) {
			frase = "";
		}

		if (numeros == null) return frase;
		if (frase.isEmpty()) return numeros;
		return numeros + " " + frase;
	}

	private static String primeiraFrase( String texto ){
		if (texto == null) return "";
		//tira os marcadores de destaque e quebras de linha, que não cabem numa linha curta
		texto = texto.replace( "**", "" ).replace( "_", "" ).replace( '\n', ' ' ).trim();
		while (texto.contains( "  " )) texto = texto.replace( "  ", " " );
		for (int i = 12; i < texto.length() - 1; i++) {
			char c = texto.charAt( i );
			if ((c == '.' || c == '!' || c == '?') && texto.charAt( i + 1 ) == ' ') {
				return texto.substring( 0, i + 1 );
			}
		}
		return texto;
	}

	private final ArrayList<Component> itens = new ArrayList<>();
	private final ArrayList<Linha> linhas = new ArrayList<>();
	private RenderedTextBlock vazio;
	private int larguraMontada = -1;

	public ListaDaMochila( WndBag janela, Bag bag, WndBag.ItemSelector selector ){
		super( new Component() );

		EnumMap<Categoria, ArrayList<Item>> grupos = new EnumMap<>( Categoria.class );

		Belongings stuff = Dungeon.hero.belongings;
		boolean principal = bag == stuff.backpack;

		//equipados aparecem na mochila principal, e nas bolsas só quando se está escolhendo um item
		if (principal || selector != null) {
			Item[] equipados = { stuff.weapon, stuff.armor, stuff.artifact, stuff.misc, stuff.ring, stuff.secondWep };
			for (Item item : equipados) {
				if (item != null) adicionar( grupos, Categoria.EQUIPADOS, item, selector );
			}
		}

		//na mochila principal o conteúdo das bolsas entra junto, já que as categorias o separam
		for (Item item : bag.items.toArray( new Item[0] )) {
			if (item instanceof Bag) {
				if (principal) {
					for (Item dentro : ((Bag) item).items.toArray( new Item[0] )) {
						if (!(dentro instanceof Bag)) adicionar( grupos, categoria( dentro ), dentro, selector );
					}
				}
			} else {
				adicionar( grupos, categoria( item ), item, selector );
			}
		}

		for (Categoria cat : Categoria.values()) {
			ArrayList<Item> lista = grupos.get( cat );
			if (lista == null || lista.isEmpty()) continue;

			Cabecalho cab = new Cabecalho( cat.titulo() + " (" + lista.size() + ")" );
			content.add( cab );
			itens.add( cab );

			for (Item item : lista) {
				Linha linha = new Linha( item, janela );
				content.add( linha );
				itens.add( linha );
				linhas.add( linha );
			}
		}

		if (itens.isEmpty()) {
			vazio = PixelScene.renderTextBlock(
					Messages.get( ListaDaMochila.class, selector != null ? "vazio_escolha" : "vazio" ), 6 );
			vazio.hardlight( COR_DESC );
			content.add( vazio );
		}
	}

	private static void adicionar( EnumMap<Categoria, ArrayList<Item>> grupos, Categoria cat,
	                               Item item, WndBag.ItemSelector selector ){
		if (item.name() == null) return;
		//escolhendo um item, a lista mostra só os que servem
		if (selector != null && !selector.itemSelectable( item )) return;
		ArrayList<Item> lista = grupos.get( cat );
		if (lista == null) {
			lista = new ArrayList<>();
			grupos.put( cat, lista );
		}
		lista.add( item );
	}

	//dispõe as linhas para uma largura e devolve a altura total do conteúdo
	public float montar( int largura ){
		float pos = 0;
		for (Component c : itens) {
			float h;
			if (c instanceof Linha) {
				h = ((Linha) c).preparar( largura );
			} else {
				h = Cabecalho.ALTURA;
			}
			c.setRect( 0, pos, largura, h );
			pos += h + GAP;
		}
		if (vazio != null) {
			vazio.maxWidth( largura - 4 );
			vazio.setPos( 2, 4 );
			pos = vazio.bottom() + 4;
		}
		larguraMontada = largura;
		content.setSize( largura, Math.max( 0, pos - GAP ) );
		return content.height();
	}

	@Override
	protected void layout(){
		if (larguraMontada != (int) width) {
			montar( (int) width );
		}
		super.layout();
	}

	@Override
	protected void createChildren(){
		//igual ao da ScrollPane, mas arrastar a lista cancela o toque na linha que estava sob o dedo
		controller = new PointerController(){
			@Override
			protected void onDrag( PointerEvent event ){
				super.onDrag( event );
				if (event != null && PointF.distance( event.current, event.start ) > PixelScene.defaultZoom * 8) {
					for (Linha l : linhas) l.cancelarToque();
				}
			}
		};
		add( controller );

		thumb = new ColorBlock( 1, 1, THUMB_COLOR );
		thumb.am = THUMB_ALPHA;
		add( thumb );
	}

	public static class Cabecalho extends Component {

		public static final int ALTURA = 11;

		private RenderedTextBlock texto;
		private ColorBlock linha;

		public Cabecalho( String titulo ){
			super();
			texto = PixelScene.renderTextBlock( titulo, 7 );
			texto.hardlight( Window.TITLE_COLOR );
			add( texto );
			linha = new ColorBlock( 1, 1, 0xFF4A4D44 );
			add( linha );
		}

		@Override
		protected void layout(){
			if (texto == null) return;
			texto.setPos( x + 1, y + (height - 1 - texto.height()) / 2f + 1 );
			PixelScene.align( texto );
			linha.size( width, 1 );
			linha.x = x;
			linha.y = y + height - 1;
		}
	}

	public static class Linha extends InventorySlot {

		private final WndBag janela;
		private RenderedTextBlock nome;
		private RenderedTextBlock desc;
		private String textoDesc;

		private int larguraPreparada = -1;
		private float altura = ICONE;

		public Linha( Item item, WndBag janela ){
			super( item );
			this.janela = janela;

			//a lista por baixo também precisa do toque, para rolar
			hotArea.blockLevel = PointerArea.NEVER_BLOCK;

			nome = PixelScene.renderTextBlock( Messages.titleCase( item.name() ), 7 );
			add( nome );

			textoDesc = descricaoCurta( item );
			desc = PixelScene.renderTextBlock( 6 );
			add( desc );

			if (!active) {
				nome.alpha( 0.3f );
			}
		}

		public float preparar( int largura ){
			if (largura == larguraPreparada) return altura;
			larguraPreparada = largura;

			int larguraTexto = largura - ICONE - 5;
			nome.maxWidth( larguraTexto );
			encurtarDescricao( larguraTexto );

			float alturaTexto = nome.height() + (textoDesc.isEmpty() ? 0 : 1 + desc.height());
			altura = Math.max( ICONE, (float) Math.ceil( alturaTexto ) + 4 );

			int sobra = (int) ((altura - ICONE) / 2);
			setMargins( 0, sobra, largura - ICONE, (int) altura - ICONE - sobra );
			return altura;
		}

		//no máximo duas linhas de descrição; o resto fica para a janela de detalhes
		private void encurtarDescricao( int largura ){
			if (textoDesc.isEmpty()) return;
			desc.maxWidth( largura );
			desc.text( textoDesc );
			if (desc.nLines > 2) {
				String[] palavras = textoDesc.split( " " );
				int min = 1, max = palavras.length - 1;
				while (min < max) {
					int meio = (min + max + 1) / 2;
					desc.text( juntar( palavras, meio ) + "..." );
					if (desc.nLines <= 2) min = meio;
					else max = meio - 1;
				}
				desc.text( juntar( palavras, min ) + "..." );
			}
			desc.hardlight( COR_DESC );
			if (!active) desc.alpha( 0.3f );
		}

		private static String juntar( String[] palavras, int n ){
			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < n; i++) {
				if (i > 0) sb.append( ' ' );
				sb.append( palavras[i] );
			}
			String s = sb.toString();
			//não termina em vírgula antes das reticências
			while (s.endsWith( "," ) || s.endsWith( ";" ) || s.endsWith( ":" )) {
				s = s.substring( 0, s.length() - 1 );
			}
			return s;
		}

		@Override
		protected void layout(){
			super.layout();
			if (nome == null) return;

			float tx = x + ICONE + 3;
			float alturaTexto = nome.height() + (textoDesc.isEmpty() ? 0 : 1 + desc.height());
			nome.setPos( tx, y + (height - alturaTexto) / 2f );
			PixelScene.align( nome );
			desc.setPos( tx, nome.bottom() + 1 );
			PixelScene.align( desc );
		}

		@Override
		public void enable( boolean value ){
			super.enable( value );
			if (nome != null) nome.alpha( value ? 1f : 0.3f );
			if (desc != null) desc.alpha( value ? 1f : 0.3f );
		}

		//o nome já está escrito na linha; a dica de passar o mouse só atrapalharia ao rolar
		@Override
		protected String hoverText(){
			return null;
		}

		public void cancelarToque(){
			if (pressedButton == this) {
				pressedButton = null;
				hotArea.reset();
				onPointerUp();
			}
			clickReady = false;
		}

		@Override
		protected void onClick(){
			janela.tocarItem( item );
		}

		@Override
		protected void onRightClick(){
			janela.tocarItemDireito( item );
		}

		@Override
		protected boolean onLongClick(){
			return janela.segurarItem( item );
		}
	}

	//ícone desenhado em blocos: três linhas para a lista, quatro quadrados para a grade.
	//Mostra a visão para a qual o botão leva.
	public static class BotaoVisao extends Button {

		public static final int TAMANHO = 14;

		private static final int COR       = 0xB4B4AA;
		private static final int COR_TOQUE = Window.TITLE_COLOR;

		private final boolean paraLista;
		private final ArrayList<ColorBlock> blocos = new ArrayList<>();
		private final ArrayList<PointF> posicoes = new ArrayList<>();

		public BotaoVisao( boolean paraLista ){
			super();
			this.paraLista = paraLista;

			if (paraLista) {
				for (int i = 0; i < 3; i++) {
					bloco( 0, i * 4, 2, 2 );
					bloco( 3, i * 4, 7, 2 );
				}
			} else {
				for (int i = 0; i < 2; i++) {
					for (int j = 0; j < 2; j++) {
						bloco( i * 5, j * 5, 4, 4 );
					}
				}
			}
			setSize( TAMANHO, TAMANHO );
		}

		private void bloco( float dx, float dy, int w, int h ){
			ColorBlock b = new ColorBlock( w, h, 0xFFFFFFFF );
			b.hardlight( COR );
			add( b );
			blocos.add( b );
			posicoes.add( new PointF( dx, dy ) );
		}

		@Override
		protected void layout(){
			super.layout();
			//os dois ícones ocupam 10x10
			float ox = x + (width - 10) / 2f;
			float oy = y + (height - 10) / 2f;
			for (int i = 0; i < blocos.size(); i++) {
				ColorBlock b = blocos.get( i );
				b.x = ox + posicoes.get( i ).x;
				b.y = oy + posicoes.get( i ).y;
				PixelScene.align( b );
			}
		}

		@Override
		protected void onPointerDown(){
			for (ColorBlock b : blocos) b.hardlight( COR_TOQUE );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp(){
			for (ColorBlock b : blocos) b.hardlight( COR );
		}

		@Override
		protected String hoverText(){
			return Messages.get( ListaDaMochila.class, paraLista ? "ver_lista" : "ver_grade" );
		}
	}
}
