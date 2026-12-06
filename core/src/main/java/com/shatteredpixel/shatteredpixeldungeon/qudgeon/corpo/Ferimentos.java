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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.corpo;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Ganchos;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Ferimentos localizados: golpes fortes machucam uma parte do corpo (cabeça, tronco, braços ou pernas)
//e cada parte atrapalha uma coisa. As mesmas partes onde entram mutações e enxertos.
//Saram sozinhos com o tempo (mais rápido descansando e com a regeneração do corpo); atadura acelera
//e poção de cura fecha tudo. Números são palpites de Claude.
public class Ferimentos extends Buff {

	public enum Local {
		CABECA ( 15 ), TRONCO ( 35 ), BRACOS ( 25 ), PERNAS ( 25 );

		public final int peso;

		Local( int peso ){
			this.peso = peso;
		}

		public String nome(){
			return Messages.get( Ferimentos.class, "local_" + name().toLowerCase() );
		}

		//com o artigo certo ("nas pernas", "na cabeça")
		public String em(){
			return Messages.get( Ferimentos.class, "em_" + name().toLowerCase() );
		}
	}

	public static final int GRAVIDADE_MAX = 3;
	//golpes abaixo desta fração da vida máxima não ferem
	public static final float FRACAO_MINIMA = 0.12f;

	{
		type = buffType.NEGATIVE;
		announced = false;
	}

	private int[] gravidade = new int[Local.values().length];
	private float[] cura = new float[Local.values().length];

	//turnos para descer um nível de gravidade
	public static float tempo( int gravidade ){
		return 100 + 60 * gravidade;
	}

	public int gravidade( Local l ){
		return gravidade[l.ordinal()];
	}

	public boolean vazio(){
		for (int g : gravidade) if (g > 0) return false;
		return true;
	}

	public int pior(){
		int p = 0;
		for (int g : gravidade) p = Math.max( p, g );
		return p;
	}

	// ---- tempo ----

	@Override
	public boolean act() {
		float ritmo = Ganchos.regeneracao( target );
		if (target instanceof Hero && ((Hero) target).resting) ritmo *= 2f;
		for (Local l : Local.values()) {
			int i = l.ordinal();
			if (gravidade[i] <= 0) continue;
			cura[i] -= ritmo;
			if (cura[i] <= 0) {
				gravidade[i]--;
				cura[i] = tempo( gravidade[i] );
				if (gravidade[i] == 0) {
					GLog.p( Messages.get( this, "sarou", l.em() ) );
				} else {
					GLog.i( Messages.get( this, "melhorou", l.em(), nomeGravidade( gravidade[i] ) ) );
				}
				Dungeon.observe();
			}
		}
		if (vazio()) {
			detach();
		} else {
			spend( TICK );
		}
		return true;
	}

	// ---- ferir e curar ----

	//o herói levou um golpe (Ganchos.atingido): golpes fortes podem ferir
	public static void talvezFerir( Hero hero, int dano ){
		if (dano <= 0 || !hero.isAlive()) return;
		float frac = dano / (float) hero.HT;
		if (frac < FRACAO_MINIMA) return;
		float chance = Math.min( 0.5f, frac * 1.2f );
		if (Random.Float() < chance) {
			ferir( hero, sortearLocal(), 1 );
		}
	}

	public static Local sortearLocal(){
		int total = 0;
		for (Local l : Local.values()) total += l.peso;
		int r = Random.Int( total );
		for (Local l : Local.values()) {
			if (r < l.peso) return l;
			r -= l.peso;
		}
		return Local.TRONCO;
	}

	public static void ferir( Hero hero, Local l, int niveis ){
		Ferimentos f = Buff.affect( hero, Ferimentos.class );
		int i = l.ordinal();
		int antes = f.gravidade[i];
		f.gravidade[i] = Math.min( GRAVIDADE_MAX, antes + niveis );
		f.cura[i] = tempo( f.gravidade[i] );
		if (f.gravidade[i] != antes) {
			GLog.w( Messages.get( Ferimentos.class, "ferido", l.em(), nomeGravidade( f.gravidade[i] ) ) );
			if (hero.sprite != null) {
				hero.sprite.showStatus( CharSprite.WARNING, Messages.get( Ferimentos.class, "status", l.em() ) );
			}
		}
		BuffIndicator.refreshHero();
		Dungeon.observe();
	}

	//a pior ferida desce um nível (atadura); devolve false se não havia ferida
	public boolean tratarPior(){
		int melhor = -1;
		for (int i = 0; i < gravidade.length; i++) {
			if (gravidade[i] > 0 && (melhor < 0 || gravidade[i] > gravidade[melhor])) melhor = i;
		}
		if (melhor < 0) return false;
		gravidade[melhor]--;
		cura[melhor] = tempo( gravidade[melhor] ) * 0.5f;
		if (vazio()) detach();
		BuffIndicator.refreshHero();
		return true;
	}

	//poção de cura (Ganchos.curado)
	public static void curarTudo( Char ch ){
		Ferimentos f = ch.buff( Ferimentos.class );
		if (f != null) {
			f.detach();
			if (ch == Dungeon.hero) GLog.p( Messages.get( Ferimentos.class, "curado" ) );
		}
	}

	// ---- efeitos (ganchos) ----

	private static int g( Char ch, Local l ){
		if (ch == null) return 0;
		Ferimentos f = ch.buff( Ferimentos.class );
		return f == null ? 0 : f.gravidade( l );
	}

	public static float precisao( Char ch ){
		return (1f - 0.1f * g( ch, Local.BRACOS )) * (1f - 0.05f * g( ch, Local.CABECA ));
	}

	public static int danoCausado( Char ch, int dano ){
		int b = g( ch, Local.BRACOS );
		if (b == 0) return dano;
		return Math.max( 1, Math.round( dano * (1f - 0.08f * b) ) );
	}

	public static float velocidade( Char ch ){
		return 1f - 0.12f * g( ch, Local.PERNAS );
	}

	public static float evasao( Char ch ){
		return 1f - 0.08f * g( ch, Local.PERNAS );
	}

	public static int visaoPerdida( Char ch ){
		return g( ch, Local.CABECA );
	}

	public static float regeneracao( Char ch ){
		return 1f - 0.2f * g( ch, Local.TRONCO );
	}

	// ---- textos ----

	public static String nomeGravidade( int g ){
		return Messages.get( Ferimentos.class, "gravidade_" + Math.max( 1, Math.min( 3, g ) ) );
	}

	@Override
	public int icon() {
		return vazio() ? BuffIndicator.NONE : BuffIndicator.BLEEDING;
	}

	@Override
	public void tintIcon( Image icon ) {
		switch (pior()) {
			case 1: icon.hardlight( 0xE0C060 ); break;
			case 2: icon.hardlight( 0xFF8040 ); break;
			default: icon.hardlight( 0xFF3030 ); break;
		}
	}

	@Override
	public String name() {
		return Messages.get( this, "name" );
	}

	@Override
	public String desc() {
		StringBuilder sb = new StringBuilder( Messages.get( this, "desc" ) );
		for (Local l : Local.values()) {
			int gr = gravidade( l );
			if (gr <= 0) continue;
			sb.append( "\n\n_" ).append( Messages.capitalize( l.nome() ) ).append( " (" ).append( nomeGravidade( gr ) ).append( ")_: " );
			sb.append( Messages.get( this, "efeito_" + l.name().toLowerCase(), efeito( l, gr ) ) );
			sb.append( " " ).append( Messages.get( this, "turnos", Math.round( cura[l.ordinal()] ) ) );
		}
		return sb.toString();
	}

	private static int efeito( Local l, int gr ){
		switch (l) {
			case CABECA: return gr;
			case TRONCO: return 20 * gr;
			case BRACOS: return 10 * gr;
			default:     return 12 * gr;
		}
	}

	// ---- bundle ----

	private static final String GRAVIDADE = "gravidade";
	private static final String CURA = "cura";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( GRAVIDADE, gravidade );
		bundle.put( CURA, cura );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		int[] g = bundle.getIntArray( GRAVIDADE );
		float[] c = bundle.getFloatArray( CURA );
		if (g != null) for (int i = 0; i < Math.min( g.length, gravidade.length ); i++) gravidade[i] = g[i];
		if (c != null) for (int i = 0; i < Math.min( c.length, cura.length ); i++) cura[i] = c[i];
	}
}
