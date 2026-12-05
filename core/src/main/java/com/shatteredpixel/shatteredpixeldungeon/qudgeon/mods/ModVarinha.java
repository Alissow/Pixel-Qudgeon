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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EnergyParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesMods;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Mods de varinha montados com Sucata. Toda varinha tem 2 encaixes, e a varinha dentro do cajado do mago
//também (os mods vão junto quando ela é imbuída). Os efeitos entram por Wand, Wand.Charger, DamageWand e Hero.
public enum ModVarinha implements Mod {

	CELULA    ( 10 ),
	DINAMO    ( 8 ),
	CAPACITOR ( 9 ),
	LENTE     ( 7 ),
	INDUCAO   ( 8 ),
	RESERVA   ( 6 );

	public final int custo;

	ModVarinha( int custo ){
		this.custo = custo;
	}

	@Override
	public int custo(){
		return custo;
	}

	@Override
	public String nome(){
		return Messages.get( ModVarinha.class, name().toLowerCase() + "_nome" );
	}

	@Override
	public String desc(){
		return Messages.get( ModVarinha.class, name().toLowerCase() + "_desc" );
	}

	@Override
	public Image icone(){
		return IconesMods.get( IconesMods.VARINHA + ordinal() );
	}

	public static final int   ENCAIXES         = 2;
	public static final float RECARGA_DINAMO   = 1.25f;
	public static final float CHANCE_CAPACITOR = 0.20f;
	public static final float DANO_LENTE       = 1.20f;
	public static final float CARGA_INDUCAO    = 0.125f;
	public static final float CARGA_RESERVA    = 0.5f;

	// ---- encaixes ----

	public static boolean aceita( Item item ){
		return item instanceof Wand && !(item instanceof Wand.PlaceHolder);
	}

	//a lente só faz sentido em varinha que causa dano direto
	public static boolean serve( Wand w, ModVarinha m ){
		return aceita( w ) && (m != LENTE || w instanceof DamageWand);
	}

	public static int encaixes( Wand w ){
		return aceita( w ) ? ENCAIXES : 0;
	}

	public static boolean tem( Wand w, ModVarinha m ){
		return w != null && w.mods.contains( m );
	}

	public static boolean podeInstalar( Wand w, ModVarinha m ){
		return serve( w, m ) && !w.mods.contains( m ) && w.mods.size() < encaixes( w );
	}

	public static void instalar( Wand w, ModVarinha m ){
		if (podeInstalar( w, m )) {
			w.mods.add( m );
			atualizarCargas( w );
		}
	}

	public static void remover( Wand w, ModVarinha m ){
		w.mods.remove( m );
		atualizarCargas( w );
	}

	//a célula muda as cargas máximas; dentro do cajado quem recalcula é o cajado (que soma a carga dele)
	private static void atualizarCargas( Wand w ){
		Hero hero = Dungeon.hero;
		if (hero != null) {
			for (MagesStaff cajado : hero.belongings.getAllItems( MagesStaff.class )) {
				if (cajado.imbuedWand() == w) {
					cajado.updateWand( false );
					return;
				}
			}
		}
		w.updateLevel();
		Item.updateQuickslot();
	}

	//todas as varinhas do herói, incluindo a do cajado
	private static ArrayList<Wand> varinhas( Hero hero ){
		ArrayList<Wand> lista = new ArrayList<>( hero.belongings.getAllItems( Wand.class ) );
		for (MagesStaff cajado : hero.belongings.getAllItems( MagesStaff.class )) {
			if (cajado.imbuedWand() != null && !lista.contains( cajado.imbuedWand() )) {
				lista.add( cajado.imbuedWand() );
			}
		}
		return lista;
	}

	// ---- efeitos ----

	//somado às cargas máximas (Wand.updateLevel)
	public static int cargasExtras( Wand w ){
		return tem( w, CELULA ) ? 1 : 0;
	}

	//multiplica a recarga por turno (Wand.Charger.recharge)
	public static float recarga( Wand w ){
		return tem( w, DINAMO ) ? RECARGA_DINAMO : 1f;
	}

	//cargas que um disparo gasta de fato (Wand.wandUsed): o capacitor às vezes poupa,
	//e a bateria de reserva devolve meia carga quando a varinha esvazia
	public static int cargasGastas( Wand w, int gasto ){
		if (tem( w, CAPACITOR ) && gasto > 0 && Random.Float() < CHANCE_CAPACITOR) {
			gasto = 0;
			Hero hero = Dungeon.hero;
			if (hero != null && hero.sprite != null) {
				hero.sprite.showStatus( CharSprite.POSITIVE, Messages.get( ModVarinha.class, "poupou" ) );
				hero.sprite.centerEmitter().burst( EnergyParticle.FACTORY, 6 );
			}
		}
		if (tem( w, RESERVA ) && gasto > 0 && w.curCharges - gasto <= 0) {
			w.partialCharge += CARGA_RESERVA;
		}
		return gasto;
	}

	//dano das varinhas de dano direto (DamageWand.damageRoll)
	public static int dano( Wand w, int dano ){
		return tem( w, LENTE ) ? Math.round( dano * DANO_LENTE ) : dano;
	}

	//golpe do herói que acertou (Hero.attackProc): a bobina de indução carrega a varinha
	//com golpes corpo a corpo, não com arremessos nem flechas
	public static void golpeou( Hero hero, KindOfWeapon arma ){
		if (arma instanceof MissileWeapon) return;
		boolean carregou = false;
		for (Wand w : varinhas( hero )) {
			if (tem( w, INDUCAO ) && w.curCharges < w.maxCharges) {
				w.gainCharge( CARGA_INDUCAO );
				carregou = true;
			}
		}
		if (carregou) {
			if (hero.sprite != null) hero.sprite.centerEmitter().burst( EnergyParticle.FACTORY, 2 );
			Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 0.3f, 1.6f );
			Item.updateQuickslot();
		}
	}

	// ---- bundle ----

	private static final String MODS = "qudgeon_mods";

	public static void guardar( Wand w, Bundle bundle ){
		if (w.mods.isEmpty()) return;
		String[] nomes = new String[w.mods.size()];
		for (int i = 0; i < nomes.length; i++) nomes[i] = w.mods.get( i ).name();
		bundle.put( MODS, nomes );
	}

	public static void restaurar( Wand w, Bundle bundle ){
		w.mods.clear();
		if (!bundle.contains( MODS )) return;
		for (String nome : bundle.getStringArray( MODS )) {
			try {
				w.mods.add( ModVarinha.valueOf( nome ) );
			} catch (IllegalArgumentException e) {
				//mod que não existe mais nesta versão
			}
		}
	}
}
