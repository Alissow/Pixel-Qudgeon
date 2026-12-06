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

import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.gltextures.TextureCache;

//Atlas de ícones 16x16 do Pixel Qudgeon (interfaces/qudgeon_icones.png), 8 por linha:
//mutações, defeitos e mods de arma. Desenhado por tools/qudgeon/icones.py.
public class IconesQudgeon {

	public static final String ATLAS = "interfaces/qudgeon_icones.png";
	public static final int TAMANHO = 16;

	//mutações físicas
	public static final int PELE_DE_CASCA       = 0;
	public static final int OLHOS_DE_BRASA      = 1;
	public static final int FOTOSSINTESE        = 2;
	public static final int MEMBRANA_DE_ECO     = 3;
	public static final int ESPINHOS            = 4;
	public static final int CORACAO_DUPLO       = 5;
	public static final int PERNAS_DE_MOLA      = 6;
	public static final int GLANDULA_CORROSIVA  = 7;
	public static final int ORGAO_ELETRICO      = 8;
	public static final int PELE_CAMALEONICA    = 9;
	public static final int ASAS                = 10;
	//mentais
	public static final int PRECOGNICAO         = 11;
	public static final int PULSO               = 12;
	public static final int LAMPEJO             = 13;
	public static final int PAVOR               = 14;
	public static final int DISCORDIA           = 15;
	public static final int PIROCINESE          = 16;
	public static final int CRIOCINESE          = 17;
	public static final int CLARIVIDENCIA       = 18;
	//defeitos
	public static final int OSSOS_FRAGEIS       = 19;
	public static final int METABOLISMO         = 20;
	public static final int MIOPIA              = 21;
	public static final int TREMORES            = 22;
	//outros
	public static final int PONTOS              = 23;
	//mods de arma, na ordem de ModArma
	public static final int MODS                = 24;
	public static final int ENCAIXE_VAZIO       = 35;
	//enxertos da fusão com criaturas
	public static final int CABECA_DE_CAO       = 36;
	public static final int RABO_DE_RATO        = 37;
	public static final int ESCAMAS             = 38;
	public static final int ESTOMAGO            = 39;
	public static final int PINCA               = 40;
	public static final int PELE_DE_GOSMA       = 41;
	public static final int ENXERTO             = 42;
	public static final int CUBA                = 43;
	//enxertos da prisão e das cavernas
	public static final int PRESAS_DE_MORCEGO   = 44;
	public static final int GLANDULA_DE_FURIA   = 45;
	public static final int PATAS_DE_ARANHA     = 46;
	public static final int RABO_DE_LAGARTO     = 47;
	public static final int VENTOSA             = 48;
	//enxertos da fase 3 (linha 8 do atlas)
	public static final int CARAPACA            = 64;
	public static final int OLHOS_DE_CORVO      = 65;
	public static final int COURO_DE_SALAMANDRA = 66;
	public static final int CAUDA_DE_ESCORPIAO  = 67;
	public static final int OLHO_MALIGNO        = 68;
	//enxertos raros dos chefes: atlas próprio (interfaces/qudgeon_chefes.png, tools/qudgeon/chefes.py),
	//índice - CHEFES = célula, para não disputar células do atlas principal com outros trabalhos
	public static final String ATLAS_CHEFES = "interfaces/qudgeon_chefes.png";
	public static final int CHEFES              = 200;
	public static final int BRACO_DE_GOO        = 200;
	public static final int PERNAS_DE_TENGU     = 201;
	public static final int FOLE_DE_FORNALHA    = 202;
	public static final int MAO_DO_REI          = 203;
	public static final int OLHO_DE_YOG         = 204;

	//paredes, mundo estranho e corpo (qudgeon/mundo, qudgeon/corpo): atlas próprio
	//(interfaces/qudgeon_mundo.png, tools/qudgeon/mundo.py), índice - MUNDO = célula
	public static final String ATLAS_MUNDO = "interfaces/qudgeon_mundo.png";
	public static final int MUNDO               = 300;
	public static final int GARRAS_ESCAVADORAS  = 300;

	private static TextureFilm film;
	private static TextureFilm filmChefes;
	private static TextureFilm filmMundo;

	public static Image get( int indice ){
		if (indice >= MUNDO) {
			Image img = new Image( ATLAS_MUNDO );
			if (filmMundo == null) {
				filmMundo = new TextureFilm( TextureCache.get( ATLAS_MUNDO ), TAMANHO, TAMANHO );
			}
			img.frame( filmMundo.get( indice - MUNDO ) );
			return img;
		}
		if (indice >= CHEFES) {
			Image img = new Image( ATLAS_CHEFES );
			if (filmChefes == null) {
				filmChefes = new TextureFilm( TextureCache.get( ATLAS_CHEFES ), TAMANHO, TAMANHO );
			}
			img.frame( filmChefes.get( indice - CHEFES ) );
			return img;
		}
		Image img = new Image( ATLAS );
		if (film == null) {
			film = new TextureFilm( TextureCache.get( ATLAS ), TAMANHO, TAMANHO );
		}
		img.frame( film.get( indice ) );
		return img;
	}
}
