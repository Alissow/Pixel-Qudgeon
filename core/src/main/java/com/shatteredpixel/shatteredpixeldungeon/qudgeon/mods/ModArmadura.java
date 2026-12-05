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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.mods;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesMods;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Mods de armadura montados com Sucata. Cada armadura tem de 1 a 3 encaixes, conforme o tier, como as armas.
//Os efeitos entram por Armor (bloqueio, força, evasão e proc) e por Char.resist.
public enum ModArmadura implements Mod {

	CHAPAS     ( 9 ),
	FORRO_LEVE ( 5 ),
	CRAVOS     ( 7 ),
	JUNTAS     ( 7 ),
	ISOLANTE   ( 8 ),
	FILTRO     ( 6 );

	public final int custo;

	ModArmadura( int custo ){
		this.custo = custo;
	}

	@Override
	public int custo(){
		return custo;
	}

	@Override
	public String nome(){
		return Messages.get( ModArmadura.class, name().toLowerCase() + "_nome" );
	}

	@Override
	public String desc(){
		return Messages.get( ModArmadura.class, name().toLowerCase() + "_desc" );
	}

	@Override
	public Image icone(){
		return IconesMods.get( IconesMods.ARMADURA + ordinal() );
	}

	public static final float EVASAO_JUNTAS = 1.2f;
	public static final float RESISTENCIA   = 0.5f;

	private static final Class[] ELEMENTOS = new Class[]{
			Burning.class, Fire.class, Inferno.class,
			Chill.class, Frost.class, Freezing.class,
			Electricity.class, Shocking.class, WandOfLightning.class, ShockingTrap.class, StormTrap.class,
			Lightning.class
	};

	private static final Class[] GASES = new Class[]{
			ToxicGas.class, CorrosiveGas.class, Corrosion.class
	};

	// ---- encaixes ----

	public static boolean aceita( Item item ){
		return item instanceof Armor;
	}

	public static int encaixes( Armor a ){
		int tier = Math.max( 1, a.tier );
		return 1 + (tier >= 3 ? 1 : 0) + (tier >= 5 ? 1 : 0);
	}

	public static boolean tem( Armor a, ModArmadura m ){
		return a != null && a.mods.contains( m );
	}

	public static boolean podeInstalar( Armor a, ModArmadura m ){
		return !a.mods.contains( m ) && a.mods.size() < encaixes( a );
	}

	public static void instalar( Armor a, ModArmadura m ){
		if (podeInstalar( a, m )) {
			a.mods.add( m );
			Item.updateQuickslot();
		}
	}

	public static void remover( Armor a, ModArmadura m ){
		a.mods.remove( m );
		Item.updateQuickslot();
	}

	//a armadura de classe herda os mods da armadura que a originou (ClassArmor)
	public static void copiar( Armor de, Armor para ){
		para.mods.clear();
		para.mods.addAll( de.mods );
	}

	private static Armor vestida( Char ch ){
		return ch instanceof Hero ? ((Hero) ch).belongings.armor() : null;
	}

	// ---- efeitos ----

	//somado ao bloqueio máximo (Armor.DRMax)
	public static int bloqueio( Armor a ){
		return tem( a, CHAPAS ) ? Math.max( 1, a.tier ) : 0;
	}

	//força a menos exigida (Armor.STRReq)
	public static int forca( Armor a ){
		return tem( a, FORRO_LEVE ) ? 1 : 0;
	}

	//multiplica a evasão que passa pela armadura (Armor.evasionFactor)
	public static float evasao( Armor a ){
		return tem( a, JUNTAS ) ? EVASAO_JUNTAS : 1f;
	}

	//quando quem veste é atingido (Armor.proc): os cravos ferem quem bate de perto
	public static int proc( Armor a, Char atacante, Char defensor, int dano ){
		if (tem( a, CRAVOS ) && atacante != null && atacante != defensor && atacante.isAlive()
				&& Dungeon.level.adjacent( atacante.pos, defensor.pos )) {
			int ferida = Random.NormalIntRange( 1, Math.max( 1, a.tier ) + 1 );
			atacante.damage( ferida, CRAVOS );
			if (atacante.sprite != null && defensor.sprite != null) {
				atacante.sprite.bloodBurstA( defensor.sprite.center(), ferida );
			}
		}
		return dano;
	}

	//multiplica resistências de quem veste (Char.resist)
	public static float resistencia( Char ch, Class efeito ){
		Armor a = vestida( ch );
		if (a == null || a.mods.isEmpty()) return 1f;
		float r = 1f;
		if (tem( a, ISOLANTE ) && algum( ELEMENTOS, efeito )) {
			r *= RESISTENCIA;
		}
		if (tem( a, FILTRO ) && (algum( GASES, efeito ) || paralisiaDeGas( ch, efeito ))) {
			r *= RESISTENCIA;
		}
		return r;
	}

	private static boolean algum( Class[] lista, Class efeito ){
		for (Class c : lista) {
			if (c.isAssignableFrom( efeito )) return true;
		}
		return false;
	}

	//paralisia e tontura só contam quando vêm do gás em que o herói está
	private static boolean paralisiaDeGas( Char ch, Class efeito ){
		if (Dungeon.level == null || Dungeon.level.blobs == null) return false;
		if (Paralysis.class.isAssignableFrom( efeito )) {
			return Blob.volumeAt( ch.pos, ParalyticGas.class ) > 0 || Blob.volumeAt( ch.pos, StenchGas.class ) > 0;
		}
		if (Vertigo.class.isAssignableFrom( efeito )) {
			return Blob.volumeAt( ch.pos, ConfusionGas.class ) > 0;
		}
		return false;
	}

	// ---- bundle ----

	private static final String MODS = "qudgeon_mods";

	public static void guardar( Armor a, Bundle bundle ){
		if (a.mods.isEmpty()) return;
		String[] nomes = new String[a.mods.size()];
		for (int i = 0; i < nomes.length; i++) nomes[i] = a.mods.get( i ).name();
		bundle.put( MODS, nomes );
	}

	public static void restaurar( Armor a, Bundle bundle ){
		a.mods.clear();
		if (!bundle.contains( MODS )) return;
		for (String nome : bundle.getStringArray( MODS )) {
			try {
				a.mods.add( ModArmadura.valueOf( nome ) );
			} catch (IllegalArgumentException e) {
				//mod que não existe mais nesta versão
			}
		}
	}
}
