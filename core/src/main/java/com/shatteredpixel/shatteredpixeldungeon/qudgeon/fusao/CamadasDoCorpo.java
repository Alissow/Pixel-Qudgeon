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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.Scene;

import java.util.ArrayList;

//Desenha as partes enxertadas por cima (ou por trás) do sprite do herói, quadro a quadro.
//As partes ficam em sprites/qudgeon_enxertos.png (células 16x16), desenhadas por tools/qudgeon/fusao.py,
//e as posições abaixo são relativas ao quadro de 12x15 do herói virado para a direita.
public class CamadasDoCorpo {

	public static final String ATLAS = "sprites/qudgeon_enxertos.png";
	private static final int LARGURA_HEROI = 12;

	public static final int CABECA_CAO = 0;
	public static final int RABO_RATO  = 1;
	public static final int PINCA      = 2;

	//por camada: largura, altura, x e y em relação ao quadro, e se fica atrás do corpo
	private static final int[][] DADOS = {
			{ 13, 9,  2, -1, 0 },  //cabeça de cão
			{  6, 7, -3,  5, 1 },  //rabo de rato
			{  7, 7,  8,  6, 0 },  //pinça de caranguejo
	};

	//deslocamento de cada quadro da animação do herói (o corpo balança ao andar e ao atacar)
	private static final int[] DX = { 0, 0, 0, 0, 0, 0, 0, 0,  0, 0, 0, 0, 0,  -1, 0, 1,  0, 0,  0,  0, 0 };
	private static final int[] DY = { 0, 0, 0, 0, 1, 0, 0, 1,  0, 0, 0, 0, 0,   0, 0, 0,  0, 0,  0,  0, 0 };
	//quadros da animação de morte: as partes somem junto com o corpo
	private static final int MORTE_INICIO = 8;
	private static final int MORTE_FIM = 12;

	private static Image[] imagens;
	private static Scene cenaDasImagens;

	private static Image imagem( int camada ){
		//refeitas a cada cena, para não guardar texturas de uma cena que já acabou
		if (imagens == null || cenaDasImagens != Game.scene()) {
			imagens = new Image[DADOS.length];
			cenaDasImagens = Game.scene();
		}
		if (imagens[camada] == null) {
			Image img = new Image( ATLAS );
			img.frame( camada * 16, 0, DADOS[camada][0], DADOS[camada][1] );
			imagens[camada] = img;
		}
		return imagens[camada];
	}

	//as camadas visíveis do corpo do herói, na ordem de desenho
	public static int[] camadas( Hero hero ){
		ArrayList<Integer> lista = new ArrayList<>();
		for (Enxerto e : Enxerto.doCorpo( hero )) {
			if (e.camada() >= 0) lista.add( e.camada() );
		}
		int[] result = new int[lista.size()];
		for (int i = 0; i < result.length; i++) result[i] = lista.get( i );
		return result;
	}

	//a folha de sprites do herói, com a pele trocada se houver um enxerto de pele
	public static String folha( Hero hero, HeroClass classe ){
		String base = classe.spritesheet();
		Enxerto pele = hero == null ? null : Enxerto.naParte( hero, Mutacao.Parte.PELE );
		if (pele != null && pele.pele() != null && base.startsWith( "sprites/" )) {
			return "sprites/qudgeon_" + pele.pele() + "_" + base.substring( "sprites/".length() );
		}
		return base;
	}

	public static void desenhar( CharSprite s, int[] camadas, int quadro, boolean atras ){
		if (quadro >= MORTE_INICIO && quadro <= MORTE_FIM) return;
		if (quadro < 0 || quadro >= DX.length) quadro = 0;
		for (int c : camadas) {
			if (c < 0 || c >= DADOS.length) continue;
			int[] d = DADOS[c];
			if ((d[4] == 1) != atras) continue;

			Image img = imagem( c );
			boolean virado = s.flipHorizontal;
			int ox = d[2] + (virado ? -DX[quadro] : DX[quadro]);
			int oy = d[3] + DY[quadro];
			float px = virado ? (LARGURA_HEROI - ox - d[0]) : ox;

			img.flipHorizontal = virado;
			img.x = s.x + px * s.scale.x;
			img.y = s.y + oy * s.scale.y;
			img.scale.set( s.scale );
			img.rm = s.rm; img.gm = s.gm; img.bm = s.bm; img.am = s.am;
			img.ra = s.ra; img.ga = s.ga; img.ba = s.ba; img.aa = s.aa;
			img.camera = s.camera();
			img.draw();
		}
	}
}
