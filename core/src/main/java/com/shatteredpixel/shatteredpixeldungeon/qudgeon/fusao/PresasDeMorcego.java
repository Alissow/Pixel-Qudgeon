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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Random;

//Presas de Morcego: mordidas corpo a corpo devolvem vida; em troca, o corpo quase não se regenera sozinho.
public class PresasDeMorcego extends Enxerto {

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.CABECA;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Bat.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.PRESAS_DE_MORCEGO;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.CABECA_MORCEGO;
	}

	public static float cura( int nivel ){
		return 0.05f + 0.05f * nivel;
	}

	//quanto da regeneração natural sobra
	public static float sede( int nivel ){
		return 0.6f - 0.1f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ Math.round( cura( nivel ) * 100 ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( (1f - sede( nivel )) * 100 ) };
	}

	//golpe do herói que acertou (Hero.attackProc)
	public static int atacou( Hero hero, Char alvo, int dano ){
		PresasDeMorcego p = hero.buff( PresasDeMorcego.class );
		if (p == null || dano <= 0 || hero.belongings.attackingWeapon() instanceof MissileWeapon) return dano;
		if (alvo == null || alvo.properties().contains( Char.Property.INORGANIC )) return dano;

		//a parte quebrada vira chance de 1 a mais
		float total = Math.min( dano, alvo.HP ) * cura( p.nivel );
		int cura = (int) total;
		if (Random.Float() < total - cura) cura++;
		cura = Math.min( cura, hero.HT - hero.HP );
		if (cura > 0) {
			hero.HP += cura;
			if (hero.sprite != null) {
				hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( cura ), FloatingText.HEALING );
			}
		}
		return dano;
	}

	public static float regeneracao( Char ch ){
		int n = nivel( ch, PresasDeMorcego.class );
		return n == 0 ? 1f : sede( n );
	}
}
