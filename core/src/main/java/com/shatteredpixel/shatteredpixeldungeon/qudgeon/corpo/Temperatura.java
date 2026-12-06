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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CouroDeSalamandra;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.FoleDeFornalha;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.Anomalia;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.AnomaliasDoAndar;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Criocinese;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Pirocinese;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

//Temperatura do corpo, como no Qud: tudo esquenta e esfria. O corpo puxa devagar para a temperatura
//em volta: o clima da região (cavernas frias, forja quente), anomalias do andar, fogo e gelo por perto,
//estar pegando fogo ou congelado, água nos pés. Calor e frio fortes cansam e atrapalham; no extremo
//a cópia pega fogo ou congela. Mutações de fogo e gelo dão tolerância. Escala interna -100..100,
//mostrada como graus (37 °C no zero). Números são palpites de Claude.
public class Temperatura extends Buff {

	public static final float TAXA = 0.08f;
	public static final float CALOR = 40f, INSOLACAO = 70f, EXTREMO = 95f;

	{
		type = buffType.NEUTRAL;
		announced = false;
	}

	public float valor = 0f;

	// ---- o que esquenta e esfria ----

	public static float ambiente( int andar ){
		if (andar <= 5) return 0f;
		if (andar <= 10) return -5f;
		if (andar <= 15) return -15f;
		if (andar <= 20) return 20f;
		return 25f;
	}

	public static float alvo( Hero hero ){
		float a = ambiente( Dungeon.depth );
		if (AnomaliasDoAndar.tem( Anomalia.FEBRE_DO_FOSSO )) a += 35f;
		if (AnomaliasDoAndar.tem( Anomalia.FRIO_DO_VAZIO )) a -= 35f;
		if (Enxerto.nivel( hero, FoleDeFornalha.class ) > 0) a += 15f;

		Level level = Dungeon.level;
		if (level != null && hero.pos >= 0) {
			boolean fogo = false, gelo = false, inferno = false, nevasca = false;
			for (int i : PathFinder.NEIGHBOURS9) {
				int c = hero.pos + i;
				if (c < 0 || c >= level.length()) continue;
				if (Blob.volumeAt( c, Fire.class ) > 0) fogo = true;
				if (Blob.volumeAt( c, Freezing.class ) > 0) gelo = true;
				if (Blob.volumeAt( c, Inferno.class ) > 0) inferno = true;
				if (Blob.volumeAt( c, Blizzard.class ) > 0) nevasca = true;
			}
			if (fogo) a += 45f;
			if (inferno) a += 60f;
			if (gelo) a -= 45f;
			if (nevasca) a -= 60f;
			if (level.water[hero.pos] && !hero.flying) a -= 15f;
		}
		if (hero.buff( Burning.class ) != null) a += 70f;
		if (hero.buff( Frost.class ) != null) a -= 70f;
		else if (hero.buff( Chill.class ) != null) a -= 40f;
		return Math.max( -100f, Math.min( 100f, a ) );
	}

	//quanto calor a mais o corpo aguenta antes de sofrer
	public static float toleranciaCalor( Hero hero ){
		return Mutacao.tem( hero, Pirocinese.class ) ? 20f : 0f;
	}

	public static float toleranciaFrio( Hero hero ){
		float t = 0f;
		if (Mutacao.tem( hero, Criocinese.class )) t += 20f;
		if (Enxerto.nivel( hero, FoleDeFornalha.class ) > 0) t += 10f;
		return t;
	}

	public static boolean imuneAoCalor( Hero hero ){
		return Enxerto.nivel( hero, CouroDeSalamandra.class ) >= 3 || hero.isImmune( Burning.class );
	}

	// ---- estado ----

	//-2 hipotermia, -1 frio, 0 normal, 1 calor, 2 insolação
	public static int estado( Char ch ){
		if (!(ch instanceof Hero)) return 0;
		Hero hero = (Hero) ch;
		Temperatura t = hero.buff( Temperatura.class );
		if (t == null) return 0;
		float v = t.valor;
		if (v > 0) {
			if (imuneAoCalor( hero )) return 0;
			float tol = toleranciaCalor( hero );
			if (v >= INSOLACAO + tol) return 2;
			if (v >= CALOR + tol) return 1;
		} else {
			float tol = toleranciaFrio( hero );
			if (v <= -INSOLACAO - tol) return -2;
			if (v <= -CALOR - tol) return -1;
		}
		return 0;
	}

	@Override
	public boolean act() {
		if (target instanceof Hero && target.isAlive()) {
			Hero hero = (Hero) target;
			int antes = estado( hero );
			valor += (alvo( hero ) - valor) * TAXA;

			if (valor >= EXTREMO + toleranciaCalor( hero ) && !imuneAoCalor( hero ) && hero.buff( Burning.class ) == null
					&& !Dungeon.level.water[hero.pos]) {
				GLog.n( Messages.get( this, "pegou_fogo" ) );
				Buff.affect( hero, Burning.class ).reignite( hero );
				valor = 60f;
			} else if (valor <= -EXTREMO - toleranciaFrio( hero ) && hero.buff( Frost.class ) == null) {
				GLog.n( Messages.get( this, "congelou" ) );
				Buff.affect( hero, Frost.class, 2f );
				valor = -60f;
			}

			int depois = estado( hero );
			if (depois != antes) {
				if (depois != 0 && Math.abs( depois ) > Math.abs( antes )) {
					GLog.w( Messages.get( this, "aviso_" + chave( depois ) ) );
				}
				BuffIndicator.refreshHero();
			}
		}
		spend( TICK );
		return true;
	}

	private static String chave( int estado ){
		switch (estado) {
			case -2: return "hipotermia";
			case -1: return "frio";
			case 1:  return "calor";
			case 2:  return "insolacao";
			default: return "normal";
		}
	}

	// ---- efeitos (ganchos) ----

	public static float fome( Char ch ){
		switch (Math.abs( estado( ch ) )) {
			case 1: return 1.2f;
			case 2: return 1.4f;
			default: return 1f;
		}
	}

	public static float regeneracao( Char ch ){
		switch (estado( ch )) {
			case 1: return 0.85f;
			case 2: return 0.6f;
			case -2: return 0.8f;
			default: return 1f;
		}
	}

	public static float velocidade( Char ch ){
		switch (estado( ch )) {
			case -1: return 0.9f;
			case -2: return 0.75f;
			default: return 1f;
		}
	}

	public static float precisao( Char ch ){
		switch (estado( ch )) {
			case 2: return 0.9f;
			case -2: return 0.85f;
			default: return 1f;
		}
	}

	// ---- textos ----

	public float graus(){
		return 37f + valor * 0.06f;
	}

	public static String formatarGraus( float g ){
		int dec = Math.round( g * 10 );
		return (dec / 10) + "," + Math.abs( dec % 10 );
	}

	@Override
	public int icon() {
		int e = estado( target );
		if (e > 0) return BuffIndicator.FIRE;
		if (e < 0) return BuffIndicator.FROST;
		return BuffIndicator.NONE;
	}

	@Override
	public void tintIcon( Image icon ) {
		switch (estado( target )) {
			case 2:  icon.hardlight( 0xFF4020 ); break;
			case 1:  icon.hardlight( 0xFFA040 ); break;
			case -1: icon.hardlight( 0xA0D8FF ); break;
			case -2: icon.hardlight( 0x4080FF ); break;
			default: break;
		}
	}

	@Override
	public String name() {
		return Messages.get( this, "name_" + chave( estado( target ) ) );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc_" + chave( estado( target ) ) ) + "\n\n"
				+ Messages.get( this, "graus", formatarGraus( graus() ) );
	}

	// ---- bundle ----

	private static final String VALOR = "valor";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( VALOR, valor );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		valor = bundle.getFloat( VALOR );
	}
}
