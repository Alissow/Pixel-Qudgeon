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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Tag;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

//Barra de poderes na borda direita da tela, abaixo do botão de mutações: um botão por poder,
//até LIMITE. Poderes novos entram sozinhos enquanto houver vaga; a janela de mutações escolhe quais ficam.
//Tocar usa o poder; segurar abre os detalhes.
public class BarraDeMutacoes extends Component {

	public static final int LIMITE = 5;
	private static final int GAP = 1;

	//topo da pilha de etiquetas de baixo (atacar, pegar, explorar...), atualizado pelo GameScene.layoutTags
	public static float limiteInferior = Float.MAX_VALUE;

	private static BarraDeMutacoes instancia;

	private final ArrayList<BotaoDePoder> botoes = new ArrayList<>();
	private boolean sujo = true;

	public BarraDeMutacoes(){
		super();
		instancia = this;
	}

	//chamado pelo GameScene ao montar a interface
	public static void criar( Group cena, Camera camera ){
		BarraDeMutacoes b = new BarraDeMutacoes();
		b.camera = camera;
		cena.add( b );
	}

	public static void atualizar(){
		if (instancia != null) instancia.sujo = true;
	}

	// ---- quais poderes ficam na barra (MutacaoAtiva.barra: 0 = ainda não decidido, -1 = fora, >0 = ordem) ----

	public static ArrayList<MutacaoAtiva> ativas( Hero hero ){
		ArrayList<MutacaoAtiva> lista = new ArrayList<>();
		for (Mutacao m : Mutacao.instancias( hero )) {
			if (m instanceof MutacaoAtiva) lista.add( (MutacaoAtiva) m );
		}
		//poderes dados por enxertos (o raio do Olho Maligno) entram na mesma barra
		lista.addAll( Enxerto.poderes( hero ) );
		return lista;
	}

	//poderes ganhos depois da última vez entram na barra se houver vaga
	public static void organizar( Hero hero ){
		ArrayList<MutacaoAtiva> lista = ativas( hero );
		int usados = 0;
		int maior = 0;
		for (MutacaoAtiva a : lista) {
			if (a.barra > 0) {
				usados++;
				maior = Math.max( maior, a.barra );
			}
		}
		for (MutacaoAtiva a : lista) {
			if (a.barra == 0) {
				if (usados < LIMITE) {
					a.barra = ++maior;
					usados++;
				} else {
					a.barra = -1;
				}
			}
		}
	}

	public static ArrayList<MutacaoAtiva> naBarra( Hero hero ){
		organizar( hero );
		ArrayList<MutacaoAtiva> lista = new ArrayList<>();
		for (MutacaoAtiva a : ativas( hero )) {
			if (a.barra > 0) lista.add( a );
		}
		Collections.sort( lista, new Comparator<MutacaoAtiva>() {
			@Override
			public int compare( MutacaoAtiva a, MutacaoAtiva b ) {
				return Integer.compare( a.barra, b.barra );
			}
		} );
		return lista;
	}

	public static int quantos( Hero hero ){
		return naBarra( hero ).size();
	}

	//põe ou tira um poder da barra; retorna false se a barra já estava cheia
	public static boolean alternar( Hero hero, MutacaoAtiva a ){
		organizar( hero );
		if (a.barra > 0) {
			a.barra = -1;
		} else {
			if (quantos( hero ) >= LIMITE) return false;
			int maior = 0;
			for (MutacaoAtiva o : ativas( hero )) maior = Math.max( maior, o.barra );
			a.barra = maior + 1;
		}
		atualizar();
		return true;
	}

	// ---- interface ----

	@Override
	public void update() {
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) {
			if (!botoes.isEmpty()) limpar();
			super.update();
			return;
		}

		if (sujo) {
			sujo = false;
			//só recria os botões se a lista de poderes mudou (o aviso também vem a cada uso e recarga)
			ArrayList<MutacaoAtiva> lista = naBarra( hero );
			boolean igual = lista.size() == botoes.size();
			for (int i = 0; igual && i < lista.size(); i++) {
				igual = botoes.get( i ).poder == lista.get( i );
			}
			if (!igual) {
				limpar();
				for (MutacaoAtiva a : lista) {
					BotaoDePoder b = new BotaoDePoder( a );
					add( b );
					botoes.add( b );
				}
			}
		}

		Camera c = camera();
		boolean esquerda = SPDSettings.flipTags();
		float y = MutacaoIndicator.fundo() + 2;
		for (BotaoDePoder b : botoes) {
			if (b.flipado() != esquerda) b.flip( esquerda );
			float x = (esquerda || c == null) ? 0 : c.width - Tag.SIZE;
			if (b.left() != x || b.top() != y) b.setRect( x, y, Tag.SIZE, Tag.SIZE );
			//só aparece se couber acima das etiquetas de baixo
			b.visible = b.active = y + Tag.SIZE <= limiteInferior;
			y += Tag.SIZE + GAP;
		}

		super.update();
	}

	private void limpar(){
		for (BotaoDePoder b : botoes) {
			b.killAndErase();
			b.destroy();
		}
		botoes.clear();
	}

	@Override
	public void destroy() {
		super.destroy();
		if (instancia == this) instancia = null;
	}

	private static class BotaoDePoder extends Tag {

		private final MutacaoAtiva poder;

		private Image icone;
		private BitmapText texto;
		private int mostrado = Integer.MIN_VALUE;

		BotaoDePoder( MutacaoAtiva poder ){
			super( poder.corDoBotao() );
			//o Tag pinta o fundo antes de guardar a cor: repinta com a cor certa
			brightnessWithColor( 1f );
			this.poder = poder;
			setSize( SIZE, SIZE );

			icone = IconesQudgeon.get( poder.icone() );
			add( icone );
			texto = new BitmapText( PixelScene.pixelFont );
			add( texto );
		}

		boolean flipado(){
			return flipped;
		}

		@Override
		protected void layout() {
			super.layout();
			if (icone == null) return;
			icone.x = x + (width - icone.width()) / 2f + (flipped ? -1 : 1);
			icone.y = y + (height - icone.height()) / 2f;
			PixelScene.align( icone );
			texto.x = x + (width - texto.width()) / 2f + (flipped ? -1 : 1);
			texto.y = y + (height - texto.baseLine()) / 2f;
			PixelScene.align( texto );
		}

		@Override
		public void update() {
			super.update();
			int faltam = poder.pronta() ? 0 : (int)Math.ceil( poder.recarga );
			if (faltam != mostrado) {
				boolean ficouPronto = mostrado > 0 && faltam == 0;
				mostrado = faltam;
				if (faltam > 0) {
					icone.alpha( 0.35f );
					texto.text( Integer.toString( faltam ) );
				} else {
					icone.alpha( 1f );
					texto.text( "" );
				}
				texto.measure();
				layout();
				if (ficouPronto) flash();
			}
		}

		@Override
		protected void onPointerDown() {
			brightnessWithColor( 1.5f );
		}

		@Override
		protected void onPointerUp() {
			brightnessWithColor( 1f );
		}

		@Override
		protected void onClick() {
			super.onClick();
			Hero hero = Dungeon.hero;
			if (hero == null || !hero.ready || hero.buff( poder.getClass() ) != poder) return;
			poder.usar( hero );
		}

		@Override
		protected boolean onLongClick() {
			Hero hero = Dungeon.hero;
			if (hero == null || !hero.ready) return false;
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
			GameScene.show( new WndMutacao( poder, null ) );
			return true;
		}

		@Override
		protected String hoverText() {
			return poder.name();
		}
	}
}
