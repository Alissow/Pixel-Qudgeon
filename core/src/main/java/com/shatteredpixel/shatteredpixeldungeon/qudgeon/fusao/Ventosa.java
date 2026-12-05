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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.Sanguessuga;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

//Ventosa: golpes corpo a corpo fazem o alvo sangrar e devolvem 1 de vida;
//mas na água a ventosa às vezes gruda no chão e prende o herói.
public class Ventosa extends Enxerto {

	//última casa vista, para saber quando o herói entrou numa casa nova (não vai para o save)
	private int ultimaCasa = -1;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.BRACOS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Sanguessuga.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.VENTOSA;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.VENTOSA;
	}

	public static int sangria( int nivel ){
		return 1 + nivel;
	}

	public static float chanceGrudar( int nivel ){
		return 0.10f + 0.05f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ sangria( nivel ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( chanceGrudar( nivel ) * 100 ) };
	}

	//golpe do herói que acertou (Hero.attackProc)
	public static int atacou( Hero hero, Char alvo, int dano ){
		Ventosa v = hero.buff( Ventosa.class );
		if (v == null || alvo == null || dano <= 0 || hero.belongings.attackingWeapon() instanceof MissileWeapon) return dano;
		if (alvo.properties().contains( Char.Property.INORGANIC )) return dano;

		if (alvo.isAlive()) {
			Buff.affect( alvo, Bleeding.class ).set( sangria( v.nivel ) );
		}
		if (hero.HP < hero.HT) {
			hero.HP++;
			if (hero.sprite != null) {
				hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, "1", FloatingText.HEALING );
			}
		}
		return dano;
	}

	@Override
	public boolean act() {
		if (target instanceof Hero && target.isAlive()) {
			Hero hero = (Hero) target;
			if (hero.pos != ultimaCasa) {
				if (ultimaCasa != -1 && Dungeon.level.water[hero.pos] && !hero.flying
						&& Random.Float() < chanceInstinto( chanceGrudar( nivel ) )) {
					Buff.prolong( hero, Roots.class, 1f );
					GLog.w( Messages.get( this, "grudou" ) );
				}
				ultimaCasa = hero.pos;
			}
		}
		spend( TICK );
		return true;
	}
}
