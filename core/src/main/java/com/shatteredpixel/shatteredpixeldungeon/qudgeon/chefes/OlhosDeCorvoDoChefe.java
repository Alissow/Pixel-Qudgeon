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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.OlhosDeCorvo;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Rei dos Anões: olhos de corvo-de-forja. Acerta mais. Brecha: a cobiça do corvo. Um item no chão perto dele
//às vezes prende o olhar do rei por um turno (jogue algo no chão perto dele).
public class OlhosDeCorvoDoChefe extends EnxertoDeChefe {

	public static final float PRECISAO = 1.2f;
	public static final int ALCANCE = 3;
	public static final float COBICA = 0.30f;
	public static final int ESPERA = 5;

	private int espera = 0;

	@Override
	public Class<? extends Enxerto> tecido() {
		return OlhosDeCorvo.class;
	}

	@Override
	public String folha() {
		return "sprites/qudgeon_chefe_rei_olhos.png";
	}

	@Override
	public float precisao() {
		return PRECISAO;
	}

	private boolean brilhoPerto(){
		for (Heap h : Dungeon.level.heaps.valueList()) {
			if (h.type != Heap.Type.HEAP || h.isEmpty()) continue;
			if (Dungeon.level.distance( h.pos, target.pos ) > ALCANCE) continue;
			if (new Ballistica( target.pos, h.pos, Ballistica.PROJECTILE ).collisionPos != h.pos
					&& h.pos != target.pos) continue;
			return true;
		}
		return false;
	}

	@Override
	public boolean act() {
		if (espera > 0) espera--;
		if (espera <= 0 && emLuta() && target.buff( Paralysis.class ) == null && brilhoPerto()) {
			if (Random.Float() < COBICA) {
				Buff.prolong( target, Paralysis.class, 1f );
				status( COR_STATUS, Messages.get( this, "brilho" ) );
				aviso( "cobica" );
				espera = ESPERA;
			}
		}
		spend( TICK );
		return true;
	}

	@Override
	public String vantagem() {
		return Messages.get( this, "vantagem", Math.round( (PRECISAO - 1f) * 100 ) );
	}

	@Override
	public String brecha() {
		return Messages.get( this, "brecha", ALCANCE, Math.round( COBICA * 100 ), ESPERA );
	}

	private static final String ESPERA_B = "espera";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ESPERA_B, espera );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		espera = bundle.getInt( ESPERA_B );
	}
}
