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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Construcao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Sucata;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PontosDeMutacao;
import com.watabou.utils.Random;

import java.util.Locale;

import static com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Objetivo.*;

//Os moradores do Abrigo. Cada um tem um arco de 5 missões que conta a sua parte da história;
//no fim do arco dá um favor que vale para todas as cópias seguintes e passa a pedir encargos avulsos.
//Textos em messages/qudgeon/moradores.properties; arte em sprites/qudgeon_moradores.png (tools/qudgeon/moradores.py).
public enum Morador {

	//sucateira dos Ferrugentos: máquinas, sucata, robôs
	REBITE( 0xE07A4A, new Missao[]{
			new Missao( SUCATA,     6,  4 ),
			new Missao( MOD,        1,  5 ),
			new Missao( ROBO,       1,  7 ),
			new Missao( ANDAR,      11, 9 ),
			new Missao( CHEFE,      3,  12 ) } ),

	//irmão do Coro do Micélio: seiva, amostras, enxertos
	LIQUEN( 0x9ACB6A, new Missao[]{
			new Missao( SEIVAS,     1,  4 ),
			new Missao( AMOSTRAS,   2,  5 ),
			new Missao( ENXERTO,    1,  7 ),
			new Missao( MUTACOES,   3,  9 ),
			new Missao( ENXERTOS_NO_CORPO, 16, 2, 12 ) } ),

	//capitã da Vigília de Sal: chefes, disciplina, descer sem gambiarra
	HALITA( 0xBCD4E4, new Missao[]{
			new Missao( CHEFE,      1,  5 ),
			new Missao( INIMIGOS,   30, 5 ),
			new Missao( PURO,       8,  7 ),
			new Missao( CHEFE,      2,  9 ),
			new Missao( CHEFE,      4,  12 ) } ),

	//a cópia que ficou: fragmentos, moldes, o fundo do Fosso
	ECO( 0x7FD8E2, new Missao[]{
			new Missao( FRAGMENTOS, 5,  4 ),
			new Missao( FRAGMENTOS, 10, 5 ),
			new Missao( OUTRA_CLASSE, 8, 7 ),
			new Missao( FRAGMENTOS, 15, 9 ),
			new Missao( ANDAR,      21, 12 ) } );

	public static final int CAPITULOS = 5;

	//favores no fim do arco
	public static final int SUCATA_DO_FAVOR     = 4;
	public static final int PONTOS_DO_FAVOR     = 2;
	public static final float BONUS_DO_FAVOR    = 0.2f;

	public final int cor;
	private final Missao[] arco;

	Morador( int cor, Missao[] arco ){
		this.cor = cor;
		this.arco = arco;
	}

	public Missao capitulo( int i ){
		return arco[Math.max( 0, Math.min( i, CAPITULOS - 1 ) )];
	}

	private String chave( String sufixo ){
		return name().toLowerCase( Locale.ENGLISH ) + "_" + sufixo;
	}

	public String texto( String sufixo, Object... args ){
		return Messages.get( Morador.class, chave( sufixo ), args );
	}

	public String nome(){
		return texto( "nome" );
	}

	public String faccao(){
		return texto( "faccao" );
	}

	public String descricao(){
		return texto( "desc" );
	}

	//os moradores chegam ao Abrigo aos poucos, conforme as cópias avançam
	public boolean presente(){
		switch (this){
			case REBITE: default:
				return true;
			case ECO:
				return Abrigo.copias >= 2;
			case LIQUEN:
				return Abrigo.copias >= 3 || Abrigo.nivel( Construcao.ESTUFA ) >= 1;
			case HALITA:
				return Abrigo.copias >= 4 || Abrigo.recorde >= 5;
		}
	}

	//o favor que o morador faz a todas as cópias depois do arco (o de Eco vale no fim da cópia)
	public void aplicarFavor( Hero hero ){
		switch (this){
			case REBITE:
				new Sucata().quantity( SUCATA_DO_FAVOR ).collect();
				break;
			case LIQUEN:
				PontosDeMutacao.ganhar( hero, PONTOS_DO_FAVOR );
				break;
			case HALITA:
				new PotionOfHealing().identify().collect();
				break;
			case ECO:
				break;
		}
	}

	//encargo avulso, sorteado depois do arco; fica mais exigente conforme o recorde das cópias
	public Missao sortearEncargo(){
		//região mais funda que alguma cópia já alcançou (1 a 5)
		int regiao = Math.max( 1, Math.min( 5, (Abrigo.recorde + 4) / 5 ) );
		int andar = Math.max( 4, Math.min( 24, Abrigo.recorde - 2 + Random.Int( 4 ) ) );
		switch (this){
			case REBITE: default:
				switch (Random.Int( 4 )){
					case 0: default:    return new Missao( SUCATA, 6 + Random.Int( 5 ), 4 );
					case 1:             return new Missao( MOD, 1 + Random.Int( 2 ), 4 );
					case 2:             return new Missao( ROBO, 1, 5 );
					case 3:             return new Missao( ANDAR, andar, 3 + andar / 6 );
				}
			case LIQUEN:
				switch (Random.Int( 4 )){
					case 0: default:    return new Missao( SEIVAS, 1 + Random.Int( 2 ), 4 );
					case 1:             return new Missao( AMOSTRAS, 1 + Random.Int( 3 ), 4 );
					case 2:             return new Missao( ENXERTO, 1, 5 );
					case 3:             return new Missao( MUTACOES, 2 + Random.Int( 2 ), 5 );
				}
			case HALITA:
				switch (Random.Int( 3 )){
					case 0: default:    return new Missao( INIMIGOS, 20 + 5 * Random.Int( 6 ), 4 );
					case 1:
						int chefe = 1 + Random.Int( Math.min( 4, regiao ) );
						return new Missao( CHEFE, chefe, 3 + chefe );
					case 2:
						int puro = Math.max( 4, Math.min( 12, andar - 2 ) );
						return new Missao( PURO, puro, 3 + puro / 4 );
				}
			case ECO:
				switch (Random.Int( 3 )){
					case 0: default:
						int frag = 6 + Random.Int( 9 );
						return new Missao( FRAGMENTOS, frag, 3 + frag / 5 );
					case 1:             return new Missao( ANDAR, andar, 3 + andar / 6 );
					case 2:
						int outro = Math.max( 4, Math.min( 16, andar - 2 ) );
						return new Missao( OUTRA_CLASSE, outro, 3 + outro / 5 );
				}
		}
	}
}
