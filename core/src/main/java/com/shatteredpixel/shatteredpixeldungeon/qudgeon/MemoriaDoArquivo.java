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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon;

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CamaraDeEnxerto;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

//O Arquivo guarda o que as cópias anteriores aprenderam: poções e pergaminhos
//identificados em qualquer run começam conhecidos nas próximas.
public class MemoriaDoArquivo {

	private static int pocoes = 0;
	private static int pergaminhos = 0;
	private static boolean anunciar = false;

	//chamado em Dungeon.init, logo depois de sortear as cores e runas da run
	public static void inicioDaCopia() {
		pocoes = Potion.lembrarDeCopiasAnteriores();
		pergaminhos = Scroll.lembrarDeCopiasAnteriores();
		anunciar = pocoes + pergaminhos > 0;
	}

	//chamado quando a cena do jogo abre o primeiro andar da run
	public static void anunciar() {
		//Pixel Qudgeon: e o que a Câmara de Enxerto imprimiu nesta cópia
		CamaraDeEnxerto.anunciar();
		//as missões dos moradores: lembrete no primeiro andar e conferir o andar novo
		Moradores.anunciar();
		Moradores.verificar();
		if (!anunciar) return;
		anunciar = false;
		GLog.p(Messages.get(MemoriaDoArquivo.class, "lembrou", pocoes, pergaminhos));
	}
}
