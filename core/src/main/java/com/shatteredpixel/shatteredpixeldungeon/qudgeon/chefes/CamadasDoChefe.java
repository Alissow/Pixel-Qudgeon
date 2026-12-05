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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.chefes;

import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.Scene;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;

//Desenha as partes enxertadas por cima do sprite dos chefes. Cada parte tem uma folha própria com a mesma
//grade da folha do chefe (tools/qudgeon/chefes.py), então basta copiar o quadro atual do chefe para ela.
//As partes que ficam atrás do corpo já vêm cortadas na folha, então tudo é desenhado por cima.
public class CamadasDoChefe {

	private static final IdentityHashMap<CharSprite, ArrayList<EnxertoDeChefe>> ligados = new IdentityHashMap<>();
	private static final HashMap<String, Image> imagens = new HashMap<>();
	private static Scene cena;

	private static void conferirCena(){
		//sprites e texturas de uma cena que já acabou não servem mais
		if (cena != Game.scene()) {
			cena = Game.scene();
			ligados.clear();
			imagens.clear();
		}
	}

	public static synchronized void ligar( CharSprite s, EnxertoDeChefe e ){
		if (s == null || e.folha() == null) return;
		conferirCena();
		ArrayList<EnxertoDeChefe> lista = ligados.get( s );
		if (lista == null) {
			lista = new ArrayList<>();
			ligados.put( s, lista );
		}
		if (!lista.contains( e )) lista.add( e );
	}

	public static synchronized void desligar( CharSprite s, EnxertoDeChefe e ){
		if (s == null) return;
		ArrayList<EnxertoDeChefe> lista = ligados.get( s );
		if (lista != null) {
			lista.remove( e );
			if (lista.isEmpty()) ligados.remove( s );
		}
	}

	//chamado no fim de CharSprite.draw
	public static synchronized void desenhar( CharSprite s ){
		if (ligados.isEmpty()) return;
		conferirCena();
		ArrayList<EnxertoDeChefe> lista = ligados.get( s );
		if (lista == null) return;
		RectF quadro = s.frame();
		if (quadro == null) return;
		for (EnxertoDeChefe e : lista) {
			if (!e.visivel()) continue;
			Image img = imagem( e.folha() );
			//a folha da parte tem o mesmo tamanho da folha do chefe: o retângulo do quadro vale para as duas
			img.flipHorizontal = s.flipHorizontal;
			img.frame( quadro );
			img.x = s.x;
			img.y = s.y;
			img.scale.set( s.scale );
			img.origin.set( s.origin );
			img.angle = s.angle;
			img.rm = s.rm; img.gm = s.gm; img.bm = s.bm; img.am = s.am;
			img.ra = s.ra; img.ga = s.ga; img.ba = s.ba; img.aa = s.aa;
			img.camera = s.camera();
			img.draw();
		}
	}

	private static Image imagem( String folha ){
		Image img = imagens.get( folha );
		if (img == null) {
			img = new Image( folha );
			imagens.put( folha, img );
		}
		return img;
	}
}
