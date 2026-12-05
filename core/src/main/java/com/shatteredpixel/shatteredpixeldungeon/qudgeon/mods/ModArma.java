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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Modificações de arma montadas com Sucata. Cada arma corpo a corpo tem de 1 a 3 encaixes
//(conforme o tier) e não aceita o mesmo mod duas vezes. Os efeitos entram pelos métodos estáticos,
//chamados por Weapon, MeleeWeapon, Char e Hero.
public enum ModArma {

	SERRILHADA      ( 6 ),
	CONTRAPESO      ( 4 ),
	GUME            ( 5 ),
	CABO_LEVE       ( 5 ),
	BOBINA          ( 8 ),
	NUCLEO_TERMICO  ( 8 ),
	PERFURADOR      ( 7 ),
	HASTE           ( 12 ),
	GUARDA          ( 6 ),
	SIFAO           ( 9 ),
	SERVO_MOTOR     ( 10 );

	public final int custo;

	ModArma( int custo ){
		this.custo = custo;
	}

	public String nome(){
		return Messages.get( ModArma.class, name().toLowerCase() + "_nome" );
	}

	public String desc(){
		return Messages.get( ModArma.class, name().toLowerCase() + "_desc" );
	}

	public int icone(){
		return IconesQudgeon.MODS + ordinal();
	}

	public static final float CHANCE_SERRILHADA = 0.25f;
	public static final float CHANCE_BOBINA     = 0.20f;
	public static final float CHANCE_TERMICO    = 0.15f;
	public static final float CHANCE_SIFAO      = 0.25f;

	// ---- encaixes ----

	public static boolean aceita( Weapon w ){
		return w instanceof MeleeWeapon;
	}

	public static int encaixes( Weapon w ){
		if (!aceita( w )) return 0;
		int tier = ((MeleeWeapon) w).tier;
		return 1 + (tier >= 3 ? 1 : 0) + (tier >= 5 ? 1 : 0);
	}

	public static boolean tem( KindOfWeapon w, ModArma m ){
		return w instanceof Weapon && ((Weapon) w).mods.contains( m );
	}

	public static boolean podeInstalar( Weapon w, ModArma m ){
		return aceita( w ) && !w.mods.contains( m ) && w.mods.size() < encaixes( w );
	}

	public static void instalar( Weapon w, ModArma m ){
		if (podeInstalar( w, m )) w.mods.add( m );
	}

	public static void remover( Weapon w, ModArma m ){
		w.mods.remove( m );
	}

	// ---- efeitos ----

	//depois que a arma acerta (Weapon.proc)
	public static int proc( Weapon w, Char atacante, Char defensor, int dano ){
		if (w.mods.isEmpty()) return dano;

		if (w.mods.contains( SERRILHADA ) && dano > 0 && Random.Float() < CHANCE_SERRILHADA) {
			Buff.affect( defensor, Bleeding.class ).set( Math.max( 1, dano * 0.6f ), ModArma.class );
		}

		if (w.mods.contains( NUCLEO_TERMICO ) && Random.Float() < CHANCE_TERMICO && defensor.isAlive()) {
			Buff.affect( defensor, Burning.class ).reignite( defensor );
		}

		if (w.mods.contains( BOBINA ) && Random.Float() < CHANCE_BOBINA) {
			choque( w, atacante, defensor );
		}

		if (w.mods.contains( SIFAO ) && dano > 0 && atacante.HP < atacante.HT
				&& Random.Float() < CHANCE_SIFAO) {
			int cura = Math.min( atacante.HT - atacante.HP, Math.max( 1, Math.round( dano * 0.3f ) ) );
			atacante.HP += cura;
			if (atacante.sprite != null) {
				atacante.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( cura ),
						FloatingText.HEALING );
				atacante.sprite.emitter().burst( Speck.factory( Speck.HEALING ), 2 );
			}
		}

		return dano;
	}

	//um arco elétrico no alvo e em mais um inimigo vizinho
	private static void choque( Weapon w, Char atacante, Char defensor ){
		int tier = w instanceof MeleeWeapon ? ((MeleeWeapon) w).tier : 1;
		ArrayList<Char> alvos = new ArrayList<>();
		alvos.add( defensor );
		for (int i : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar( defensor.pos + i );
			if (ch != null && ch != atacante && ch.alignment != atacante.alignment && ch.isAlive()) {
				alvos.add( ch );
				break;
			}
		}
		ArrayList<Lightning.Arc> arcos = new ArrayList<>();
		Char anterior = atacante;
		for (Char ch : alvos) {
			if (anterior.sprite != null && ch.sprite != null) {
				arcos.add( new Lightning.Arc( anterior.sprite.center(), ch.sprite.center() ) );
			}
			anterior = ch;
			if (ch != defensor || defensor.isAlive()) {
				ch.damage( Random.NormalIntRange( 1, 2 + 2 * tier ), BOBINA );
			}
			if (ch.sprite != null) ch.sprite.centerEmitter().burst( SparkParticle.FACTORY, 5 );
		}
		if (!arcos.isEmpty() && atacante.sprite != null && atacante.sprite.parent != null) {
			atacante.sprite.parent.addToFront( new Lightning( arcos, null ) );
		}
	}

	//multiplica a precisão (Weapon.accuracyFactor)
	public static float precisao( Weapon w ){
		return w.mods.contains( CONTRAPESO ) ? 1.2f : 1f;
	}

	//dano extra (MeleeWeapon.damageRoll)
	public static int dano( Weapon w, int dano ){
		if (!w.mods.contains( GUME )) return dano;
		return dano + Math.max( 1, Math.round( dano * 0.15f ) );
	}

	//força a menos exigida (Weapon.STRReq)
	public static int forca( Weapon w ){
		return w.mods.contains( CABO_LEVE ) ? 1 : 0;
	}

	//alcance extra (Weapon.reachFactor)
	public static int alcance( Weapon w ){
		return w.mods.contains( HASTE ) ? 1 : 0;
	}

	//somado ao multiplicador de velocidade de ataque (Weapon.speedMultiplier)
	public static float velocidade( Weapon w ){
		return w.mods.contains( SERVO_MOTOR ) ? 0.15f : 0f;
	}

	//armadura do alvo depois da ponta perfurante (Char.attack)
	public static int armaduraDoAlvo( Char atacante, int dr ){
		if (atacante instanceof Hero && tem( ((Hero) atacante).belongings.attackingWeapon(), PERFURADOR )) {
			return dr / 2;
		}
		return dr;
	}

	//bloqueio extra do guarda-mão (Hero.drRoll, via Ganchos)
	public static int bloqueio( Hero hero ){
		KindOfWeapon w = hero.belongings.weapon();
		if (w instanceof MeleeWeapon && tem( w, GUARDA )) {
			return Random.NormalIntRange( 0, ((MeleeWeapon) w).tier + 1 );
		}
		return 0;
	}

	// ---- bundle ----

	private static final String MODS = "qudgeon_mods";

	public static void guardar( Weapon w, Bundle bundle ){
		if (w.mods.isEmpty()) return;
		String[] nomes = new String[w.mods.size()];
		for (int i = 0; i < nomes.length; i++) nomes[i] = w.mods.get( i ).name();
		bundle.put( MODS, nomes );
	}

	public static void restaurar( Weapon w, Bundle bundle ){
		w.mods.clear();
		if (!bundle.contains( MODS )) return;
		for (String nome : bundle.getStringArray( MODS )) {
			try {
				w.mods.add( ModArma.valueOf( nome ) );
			} catch (IllegalArgumentException e) {
				//mod que não existe mais nesta versão
			}
		}
	}

	//linhas para a descrição da arma
	public static String info( Weapon w ){
		if (!aceita( w )) return "";
		StringBuilder sb = new StringBuilder();
		sb.append( Messages.get( ModArma.class, "encaixes", w.mods.size(), encaixes( w ) ) );
		for (ModArma m : w.mods) {
			sb.append( "\n_" ).append( m.nome() ).append( ":_ " ).append( m.desc() );
		}
		return sb.toString();
	}
}
