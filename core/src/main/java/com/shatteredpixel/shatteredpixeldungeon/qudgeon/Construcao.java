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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CamaraDeEnxerto;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Image;

import java.util.Locale;

//Construções do Abrigo. Cada uma tem 3 níveis comprados com Fragmentos de Memória,
//e o efeito vale para todas as cópias impressas depois da compra.
public enum Construcao {

	ENFERMARIA  ( ItemSpriteSheet.POTION_CRIMSON ),
	BANCADA     ( ItemSpriteSheet.ARTIFACT_TOOLKIT ),
	ESTUFA      ( ItemSpriteSheet.SEIVA ),
	ARQUIVO     ( ItemSpriteSheet.ARTIFACT_SPELLBOOK ),
	CAMARA      ( ItemSpriteSheet.AMOSTRA ),
	//cada nível abre uma parada (ver Elevador); custa mais porque encurta as runs
	ELEVADOR    ( -1, new int[]{10, 15, 25} );

	public static final int NIVEL_MAX = 3;

	//custo para ir do nível N para o N+1
	private static final int[] CUSTOS = {5, 10, 20};

	private final int sprite;
	//custos próprios; null usa CUSTOS
	private final int[] custos;

	Construcao( int sprite ){
		this( sprite, null );
	}

	Construcao( int sprite, int[] custos ){
		this.sprite = sprite;
		this.custos = custos;
	}

	public Image icone(){
		if (this == ELEVADOR) return Icons.get( Icons.STAIRS );
		return new ItemSprite( sprite );
	}

	//-1 quando já está no nível máximo
	public int custo( int nivelAtual ){
		if (nivelAtual >= NIVEL_MAX) return -1;
		return (custos != null ? custos : CUSTOS)[nivelAtual];
	}

	private String chave( String sufixo ){
		return name().toLowerCase(Locale.ENGLISH) + "_" + sufixo;
	}

	public String nome(){
		return Messages.get(Construcao.class, chave("nome"));
	}

	public String descricao(){
		return Messages.get(Construcao.class, chave("desc"));
	}

	//linha curta do Abrigo: o efeito do nível, o que a Câmara de Enxerto vai imprimir
	//ou a parada escolhida no Elevador
	public String resumo( int nivel ){
		if (this == CAMARA && nivel > 0) return CamaraDeEnxerto.resumo();
		if (this == ELEVADOR && nivel > 0) return Elevador.resumo();
		return efeito( nivel );
	}

	//o que a construção faz no nível dado; nível 0 tem texto próprio
	public String efeito( int nivel ){
		if (nivel <= 0) {
			if (this == ARQUIVO) return Messages.get(Construcao.class, chave("nv0"));
			return Messages.get(Construcao.class, "nao_construida");
		}
		return Messages.get(Construcao.class, chave("nv" + Math.min(nivel, NIVEL_MAX)));
	}

}
