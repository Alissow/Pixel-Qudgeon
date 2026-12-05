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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.noosa.Game;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Cuba de Enxerto: tanque de vidro com líquido vivo, largado na masmorra por quem fazia essas fusões.
//Funciona uma vez: enxerta uma amostra no herói ou arranca um enxerto.
public class CubaDeEnxerto extends NPC {

	public static final float CHANCE_POR_ANDAR = 0.4f;

	{
		spriteClass = CubaSprite.class;

		properties.add( Property.IMMOVABLE );
		properties.add( Property.INORGANIC );
	}

	public boolean usada = false;

	@Override
	protected boolean act() {
		spend( TICK );
		return super.act();
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
		//vidro grosso: nada acontece
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;
		if (usada) {
			GLog.i( Messages.get( this, "vazia" ) );
		} else {
			//interact roda na thread dos atores: janelas só podem ser criadas na thread de desenho
			//(no Android, criar a janela fora dela derruba o jogo; na versão web não aparece)
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					WndCuba.mostrar( CubaDeEnxerto.this );
				}
			} );
		}
		return true;
	}

	public void usar(){
		usada = true;
		if (sprite instanceof CubaSprite) ((CubaSprite) sprite).esvaziar();
	}

	@Override
	public String description() {
		return Messages.get( this, usada ? "desc_usada" : "desc" );
	}

	private static final String USADA = "usada";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( USADA, usada );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		usada = bundle.getBoolean( USADA );
	}

	//chamada ao criar os bichos de um andar comum: garantida no andar 2, depois 40% por andar
	public static void talvezColocar( RegularLevel level ){
		if (Dungeon.branch != 0 || Dungeon.depth < 2) return;
		if (Dungeon.depth != 2 && Random.Float() >= CHANCE_POR_ANDAR) return;

		Room entrada = level.room( level.entrance() );
		ArrayList<Room> salas = new ArrayList<>();
		for (Room r : level.rooms()) {
			if (r instanceof StandardRoom && r != entrada) salas.add( r );
		}
		if (salas.isEmpty()) return;
		Random.shuffle( salas );

		for (Room sala : salas) {
			for (int tentativa = 0; tentativa < 20; tentativa++) {
				int cell = level.pointToCell( sala.random( 1 ) );
				if (cell == level.exit() || cell == level.entrance()) continue;
				if (!level.passable[cell] || level.solid[cell] || level.findMob( cell ) != null) continue;
				if (level.heaps.get( cell ) != null || level.traps.get( cell ) != null || level.plants.get( cell ) != null) continue;
				if (!sala.canPlaceCharacter( level.cellToPoint( cell ), level )) continue;
				CubaDeEnxerto cuba = new CubaDeEnxerto();
				cuba.pos = cell;
				level.mobs.add( cuba );
				return;
			}
		}
	}
}
