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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.Scene;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

//Desenha as partes enxertadas (e as mutações que aparecem no corpo) por cima ou por trás do sprite do herói,
//quadro a quadro. As partes ficam em sprites/qudgeon_enxertos.png (células 16x16, 16 por linha), desenhadas
//por tools/qudgeon/fusao.py, e as posições abaixo são relativas ao quadro de 12x15 do herói virado para a direita.
public class CamadasDoCorpo {

	public static final String ATLAS = "sprites/qudgeon_enxertos.png";
	//partes dos enxertos raros (de chefe), num atlas próprio desenhado por tools/qudgeon/chefes.py
	public static final String ATLAS_RAROS = "sprites/qudgeon_enxertos_raros.png";
	public static final int RAROS = 100;
	private static final int LARGURA_HEROI = 12;

	public static final int CABECA_CAO = 0;
	public static final int RABO_RATO  = 1;
	public static final int PINCA      = 2;
	public static final int CABECA_MORCEGO = 3;
	public static final int PATAS_ARANHA   = 4;
	public static final int RABO_LAGARTO   = 5;
	public static final int VENTOSA        = 6;
	//fase 3
	public static final int CARAPACA            = 7;
	public static final int CAUDA_ESCORPIAO     = 8;
	public static final int OLHOS_CORVO         = 9;
	public static final int OLHOS_CORVO_CAO     = 10;
	public static final int OLHOS_CORVO_MORCEGO = 11;
	public static final int OLHO_MALIGNO        = 12;
	//mutações
	public static final int ESPINHOS            = 13;
	public static final int ASAS                = 14;
	public static final int BRASA               = 15;
	public static final int BRASA_CAO           = 16;
	public static final int BRASA_MORCEGO       = 17;
	public static final int ECO                 = 18;
	public static final int BROTOS              = 19;
	//enxertos raros (camada - RAROS = célula do ATLAS_RAROS)
	public static final int BRACO_GOO        = 100;
	public static final int PERNAS_TENGU     = 101;
	public static final int FOLE             = 102;
	public static final int MAO_REI          = 103;
	public static final int OLHO_YOG         = 104;
	public static final int OLHO_YOG_CAO     = 105;
	public static final int OLHO_YOG_MORCEGO = 106;

	//cabeça sem enxerto (cabeca() devolve a camada da cabeça enxertada, ou isto)
	public static final int CABECA_HUMANA = -1;

	//por camada: largura, altura, x e y em relação ao quadro, e se fica atrás do corpo
	private static final int[][] DADOS = {
			{ 13, 9,  2, -1, 0 },  //cabeça de cão
			{  6, 7, -3,  5, 1 },  //rabo de rato
			{  7, 7,  8,  6, 0 },  //pinça de caranguejo
			{ 14,10,  1, -2, 0 },  //cabeça de morcego
			{ 16, 9, -3,  6, 1 },  //patas de aranha
			{  8, 6, -5,  8, 1 },  //rabo de lagarto
			{  6, 6,  9,  7, 0 },  //ventosa de sanguessuga
			{  9, 8, -3,  5, 1 },  //carapaça de besouro
			{ 14,16, -5, -4, 1 },  //cauda de escorpião: sobe pelas costas e o ferrão fica acima da cabeça
			{  6, 2,  5,  3, 0 },  //olhos de corvo no rosto
			{  3, 2,  8,  2, 0 },  //olho de corvo na cabeça de cão
			{  3, 2,  9,  2, 0 },  //olho de corvo na cabeça de morcego
			{  4, 3,  6,  1, 0 },  //olho maligno na testa
			{  5, 8, -2,  4, 1 },  //espinhos dorsais
			{  7,10, -4,  1, 1 },  //asas de membrana dobradas
			{  4, 1,  6,  4, 0 },  //olhos de brasa no rosto
			{  1, 1,  9,  3, 0 },  //olho de brasa na cabeça de cão
			{  1, 1, 10,  3, 0 },  //olho de brasa na cabeça de morcego
			{  3, 5,  0,  1, 0 },  //membrana de eco na orelha
			{  5, 3,  6, -2, 0 },  //brotos de folha no alto da cabeça
	};

	private static final int[][] DADOS_RAROS = {
			{  7, 7,  8,  6, 0 },  //braço de goo: gosma escura inchada no lugar da mão
			{ 12, 4,  0, 11, 1 },  //pernas de tengu: tufos de pena nas canelas
			{  6,10, -3,  2, 1 },  //fole de fornalha nas costas, com a chaminé para cima
			{  5, 5,  9,  8, 0 },  //mão do rei: luva de ferro com anel
			{  5, 4,  6,  1, 0 },  //olho de yog na testa
			{  4, 3,  8,  0, 0 },  //olho de yog na cabeça de cão
			{  4, 3,  9,  0, 0 },  //olho de yog na cabeça de morcego
	};

	private static int[] dados( int camada ){
		if (camada >= RAROS) {
			camada -= RAROS;
			return camada < DADOS_RAROS.length ? DADOS_RAROS[camada] : null;
		}
		return camada >= 0 && camada < DADOS.length ? DADOS[camada] : null;
	}

	//deslocamento de cada quadro da animação do herói (o corpo balança ao andar e ao atacar)
	private static final int[] DX = { 0, 0, 0, 0, 0, 0, 0, 0,  0, 0, 0, 0, 0,  -1, 0, 1,  0, 0,  0,  0, 0 };
	private static final int[] DY = { 0, 0, 0, 0, 1, 0, 0, 1,  0, 0, 0, 0, 0,   0, 0, 0,  0, 0,  0,  0, 0 };
	//quadros da animação de morte: as partes somem junto com o corpo
	private static final int MORTE_INICIO = 8;
	private static final int MORTE_FIM = 12;

	private static Image[] imagens;
	private static Image[] imagensRaras;
	private static Scene cenaDasImagens;

	private static Image imagem( int camada ){
		//refeitas a cada cena, para não guardar texturas de uma cena que já acabou
		if (imagens == null || cenaDasImagens != Game.scene()) {
			imagens = new Image[DADOS.length];
			imagensRaras = new Image[DADOS_RAROS.length];
			cenaDasImagens = Game.scene();
		}
		boolean rara = camada >= RAROS;
		Image[] cache = rara ? imagensRaras : imagens;
		int i = rara ? camada - RAROS : camada;
		if (cache[i] == null) {
			int[] d = dados( camada );
			Image img = new Image( rara ? ATLAS_RAROS : ATLAS );
			img.frame( (i % 16) * 16, (i / 16) * 16, d[0], d[1] );
			cache[i] = img;
		}
		return cache[i];
	}

	//qual cabeça o herói tem agora: a camada da cabeça enxertada (cão, morcego) ou CABECA_HUMANA
	public static int cabeca( Char ch ){
		if (ch == null) return CABECA_HUMANA;
		Enxerto e = Enxerto.naParte( ch, Mutacao.Parte.CABECA );
		if (e == null || e.camada() < 0) return CABECA_HUMANA;
		return e.camada();
	}

	//as camadas visíveis do corpo do herói, na ordem de desenho: as partes grandes primeiro e os detalhes por cima,
	//para que espinhos e asas apareçam sobre a cauda ou a carapaça e os olhos sobre a cabeça enxertada
	public static int[] camadas( Hero hero ){
		ArrayList<Integer> lista = new ArrayList<>();
		for (Enxerto e : Enxerto.doCorpo( hero )) {
			if (e.camada() >= 0) lista.add( e.camada() );
		}
		if (hero != null) {
			for (Mutacao m : Mutacao.instancias( hero )) {
				if (m.camada() >= 0) lista.add( m.camada() );
			}
		}
		Collections.sort( lista, new Comparator<Integer>() {
			@Override
			public int compare( Integer a, Integer b ) {
				return area( b ) - area( a );
			}
		} );
		int[] result = new int[lista.size()];
		for (int i = 0; i < result.length; i++) result[i] = lista.get( i );
		return result;
	}

	private static int area( int camada ){
		int[] d = dados( camada );
		return d == null ? 0 : d[0] * d[1];
	}

	//a folha de sprites do herói, com a pele trocada se houver um enxerto de pele (ou, sem ele, uma mutação de pele)
	public static String folha( Hero hero, HeroClass classe ){
		String base = classe.spritesheet();
		if (hero == null || !base.startsWith( "sprites/" )) return base;
		String pele = null;
		Enxerto enx = Enxerto.naParte( hero, Mutacao.Parte.PELE );
		if (enx != null) pele = enx.pele();
		if (pele == null) {
			for (Mutacao m : Mutacao.instancias( hero )) {
				if (m.pele() != null) {
					pele = m.pele();
					break;
				}
			}
		}
		if (pele != null) {
			return "sprites/qudgeon_" + pele + "_" + base.substring( "sprites/".length() );
		}
		return base;
	}

	public static void desenhar( CharSprite s, int[] camadas, int quadro, boolean atras ){
		desenhar( s, s.camera(), camadas, quadro, atras, 0 );
	}

	//desenha as camadas em volta de qualquer imagem do herói; dx desloca as partes (o retrato corta 1 pixel à esquerda)
	public static void desenhar( Image s, Camera camera, int[] camadas, int quadro, boolean atras, int dx ){
		if (quadro >= MORTE_INICIO && quadro <= MORTE_FIM) return;
		if (quadro < 0 || quadro >= DX.length) quadro = 0;
		for (int c : camadas) {
			int[] d = dados( c );
			if (d == null) continue;
			if ((d[4] == 1) != atras) continue;

			Image img = imagem( c );
			boolean virado = s.flipHorizontal;
			int ox = d[2] + (virado ? -DX[quadro] : DX[quadro]);
			int oy = d[3] + DY[quadro];
			float px = (virado ? (LARGURA_HEROI - ox - d[0]) : ox) + dx;

			if (img.flipHorizontal != virado) {
				//o espelhamento só entra nos vértices quando o quadro é refeito
				img.flipHorizontal = virado;
				img.frame( img.frame() );
			}
			img.x = s.x + px * s.scale.x;
			img.y = s.y + oy * s.scale.y;
			img.scale.set( s.scale );
			img.rm = s.rm; img.gm = s.gm; img.bm = s.bm; img.am = s.am;
			img.ra = s.ra; img.ga = s.ga; img.ba = s.ba; img.aa = s.aa;
			img.camera = camera;
			img.draw();
		}
	}

	//o retrato do herói (painel de status, janela do herói): o primeiro quadro com as partes enxertadas
	public static class Retrato extends Image {

		private int[] camadas = new int[0];

		public Retrato( Object textura ){
			super( textura );
		}

		public Retrato camadas( int[] camadas ){
			this.camadas = camadas == null ? new int[0] : camadas;
			return this;
		}

		@Override
		public void copy( Image other ) {
			super.copy( other );
			camadas = other instanceof Retrato ? ((Retrato) other).camadas : new int[0];
		}

		@Override
		public void draw() {
			if (camadas.length == 0) {
				super.draw();
				return;
			}
			Camera cam = camera();
			desenhar( this, cam, camadas, 0, true, -1 );
			super.draw();
			desenhar( this, cam, camadas, 0, false, -1 );
		}
	}
}
