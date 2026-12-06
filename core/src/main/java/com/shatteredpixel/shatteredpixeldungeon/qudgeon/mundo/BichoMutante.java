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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.SeivaMutagenica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

//Bicho mutante: um bicho comum que a Maré Cinza deformou. Quanto mais fundo, mais deles
//(Estranheza.chanceDeMutante) e mais estranhas as mutações. Aparece com uma aura da cor da mutação,
//é anunciado quando a cópia o vê e a mutação entra na descrição ao examinar o bicho.
//Dá mais experiência e pode soltar Seiva Mutagênica. Números são palpites de Claude.
public abstract class BichoMutante extends Buff {

	public static final float EXP_EXTRA = 1.5f;
	public static final float CHANCE_SEIVA = 0.10f;

	{
		type = buffType.POSITIVE;
		announced = false;
		revivePersists = true;
	}

	//andar a partir do qual a mutação aparece
	public abstract int andarMinimo();

	public abstract int cor();

	//já aplicou o efeito de uma vez só (vida maior, nível máximo)
	protected boolean aplicado = false;
	//a cópia já foi avisada deste bicho
	protected boolean visto = false;

	public static final ArrayList<Class<? extends BichoMutante>> TODAS = new ArrayList<>( Arrays.asList(
			Gigante.class, Bicefalo.class, Couracado.class, Translucido.class, Esporulento.class,
			Febril.class, Gelido.class, Espinhento.class, Regenerador.class, Vampirico.class,
			Eletrico.class, Acido.class, Psiquico.class, Fasico.class
	) );

	// ---- nascimento (Ganchos.bichoNasceu, só na primeira vez que o bicho entra no jogo) ----

	public static void talvezMutar( Mob m ){
		if (!podeMutar( m )) return;
		int andar = Dungeon.depth;
		if (Random.Float() >= Estranheza.chanceDeMutante( andar )) return;
		mutar( m, andar );
		while (Random.Float() < Estranheza.chanceDeOutraMutacao( andar ) && mutacoes( m ).size() < 3) {
			if (!mutar( m, andar )) break;
		}
	}

	public static boolean podeMutar( Mob m ){
		return m != null
				&& Dungeon.branch == 0
				&& !Dungeon.bossLevel()
				&& m.alignment == Char.Alignment.ENEMY
				&& !(m instanceof NPC)
				&& !(m instanceof Mimic)
				&& !Char.hasProp( m, Char.Property.BOSS )
				&& !Char.hasProp( m, Char.Property.MINIBOSS )
				&& !Char.hasProp( m, Char.Property.IMMOVABLE )
				&& m.EXP > 0;
	}

	//dá uma mutação que o bicho ainda não tem; false se não sobrou nenhuma
	public static boolean mutar( Mob m, int andar ){
		ArrayList<Class<? extends BichoMutante>> opcoes = new ArrayList<>();
		for (Class<? extends BichoMutante> c : TODAS) {
			if (m.buff( c ) == null && Reflection.newInstance( c ).andarMinimo() <= andar) opcoes.add( c );
		}
		if (opcoes.isEmpty()) return false;
		Buff.affect( m, Random.element( opcoes ) );
		return true;
	}

	public static ArrayList<BichoMutante> mutacoes( Char ch ){
		ArrayList<BichoMutante> result = new ArrayList<>();
		if (ch == null || ch instanceof Hero) return result;
		result.addAll( ch.buffs( BichoMutante.class ) );
		return result;
	}

	// ---- vida do buff ----

	@Override
	public boolean attachTo( Char target ) {
		if (!super.attachTo( target )) return false;
		if (target instanceof Mob) {
			Mob m = (Mob) target;
			//experiência não é salva no bicho: reaplica a cada carga
			m.EXP = Math.round( m.EXP * EXP_EXTRA );
			if (!aplicado) {
				aplicado = true;
				m.maxLvl += 2;
				aoMutar( m );
			}
		}
		return true;
	}

	//efeito de uma vez só, na hora da mutação (vida maior etc.)
	protected void aoMutar( Mob m ){
	}

	@Override
	public boolean act() {
		if (!visto && target.isAlive() && target.pos >= 0 && Dungeon.level != null
				&& target.pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[target.pos]) {
			boolean outroAvisou = false;
			for (BichoMutante b : mutacoes( target )) {
				if (b != this && b.visto) outroAvisou = true;
			}
			for (BichoMutante b : mutacoes( target )) b.visto = true;
			if (!outroAvisou) {
				GLog.w( Messages.get( BichoMutante.class, "visto", target.name(), nomes( target ) ) );
			}
		}
		spend( TICK );
		return true;
	}

	public static String nomes( Char ch ){
		StringBuilder sb = new StringBuilder();
		for (BichoMutante b : mutacoes( ch )) {
			if (sb.length() > 0) sb.append( ", " );
			sb.append( b.name().toLowerCase() );
		}
		return sb.toString();
	}

	@Override
	public String name() {
		return Messages.get( this, "name" );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc" );
	}

	@Override
	public int icon() {
		return BuffIndicator.CORRUPT;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( cor() );
	}

	@Override
	public void fx( boolean on ) {
		if (target == null || target.sprite == null) return;
		if (on) target.sprite.aura( cor(), 3 );
		else    target.sprite.clearAura();
	}

	// ---- efeitos (cada mutação muda só o que precisa), mesmos pontos dos enxertos dos chefes ----

	public float precisao(){ return 1f; }
	public float evasao(){ return 1f; }
	public int armadura(){ return 0; }
	public float danoCausado( Char alvo, float dano ){ return dano; }
	public void acertou( Char alvo, int dano ){ }
	public float danoDoGolpe( Char atacante, float dano ){ return dano; }
	public void atingido( Char atacante, int dano ){ }
	public int danoTomado( int dano, Object src ){ return dano; }
	public float resistencia( Class efeito ){ return 1f; }
	public void morreu(){ }

	// ---- consultas para os ganchos ----

	public static float precisao( Char ch ){
		float f = 1f;
		for (BichoMutante b : mutacoes( ch )) f *= b.precisao();
		return f;
	}

	public static float evasao( Char ch ){
		float f = 1f;
		for (BichoMutante b : mutacoes( ch )) f *= b.evasao();
		return f;
	}

	public static int armadura( Char ch ){
		int dr = 0;
		for (BichoMutante b : mutacoes( ch )) dr += b.armadura();
		return dr;
	}

	public static float resistencia( Char ch, Class efeito ){
		float f = 1f;
		for (BichoMutante b : mutacoes( ch )) f *= b.resistencia( efeito );
		return f;
	}

	public static float danoDoGolpe( Char atacante, Char alvo, float dano ){
		for (BichoMutante b : mutacoes( atacante )) dano = b.danoCausado( alvo, dano );
		for (BichoMutante b : mutacoes( alvo )) dano = b.danoDoGolpe( atacante, dano );
		return dano;
	}

	public static void golpeAcertou( Char atacante, Char alvo, int dano ){
		if (dano < 0 || atacante == null || alvo == null) return;
		if (atacante.isAlive()) for (BichoMutante b : mutacoes( atacante )) b.acertou( alvo, dano );
		if (alvo.isAlive()) for (BichoMutante b : mutacoes( alvo )) b.atingido( atacante, dano );
	}

	public static int danoTomado( Char ch, int dano, Object src ){
		for (BichoMutante b : mutacoes( ch )) dano = b.danoTomado( dano, src );
		return Math.max( 0, dano );
	}

	public static String info( Char ch ){
		ArrayList<BichoMutante> lista = mutacoes( ch );
		if (lista.isEmpty()) return "";
		StringBuilder sb = new StringBuilder( "\n\n" ).append( Messages.get( BichoMutante.class, "titulo" ) );
		for (BichoMutante b : lista) {
			sb.append( "\n\n_" ).append( b.name() ).append( "_: " ).append( b.desc() );
		}
		return sb.toString();
	}

	//Ganchos.inimigoMorreu
	public static void aoMorrer( Mob m ){
		ArrayList<BichoMutante> lista = mutacoes( m );
		if (lista.isEmpty() || Dungeon.level == null || m.pos < 0) return;
		for (BichoMutante b : lista) b.morreu();
		if (Random.Float() < CHANCE_SEIVA * lista.size()) {
			Dungeon.level.drop( new SeivaMutagenica(), m.pos ).sprite.drop();
		}
	}

	protected boolean heroiVe(){
		return target != null && Dungeon.level != null && target.pos >= 0
				&& target.pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[target.pos];
	}

	// ---- bundle ----

	private static final String APLICADO = "aplicado";
	private static final String VISTO = "visto";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( APLICADO, aplicado );
		bundle.put( VISTO, visto );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		aplicado = bundle.getBoolean( APLICADO );
		visto = bundle.getBoolean( VISTO );
	}

	// ================= as mutações =================

	//Gigante: 60% mais vida e golpes 25% mais fortes, mas fácil de acertar
	public static class Gigante extends BichoMutante {
		@Override public int andarMinimo() { return 3; }
		@Override public int cor() { return 0xD08040; }
		@Override protected void aoMutar( Mob m ) {
			float pct = m.HP / (float) m.HT;
			m.HT = Math.round( m.HT * 1.6f );
			m.HP = Math.max( 1, Math.round( m.HT * pct ) );
		}
		@Override public float danoCausado( Char alvo, float dano ) { return dano * 1.25f; }
		@Override public float evasao() { return 0.8f; }
		@Override public void fx( boolean on ) {
			super.fx( on );
			if (target != null && target.sprite != null) target.sprite.scale.set( on ? 1.2f : 1f );
		}
	}

	//Bicéfalo: duas cabeças miram melhor
	public static class Bicefalo extends BichoMutante {
		@Override public int andarMinimo() { return 3; }
		@Override public int cor() { return 0xE0D060; }
		@Override public float precisao() { return 1.5f; }
	}

	//Couraçado: placas calcificadas seguram golpes, mas pesam
	public static class Couracado extends BichoMutante {
		@Override public int andarMinimo() { return 5; }
		@Override public int cor() { return 0x9090A0; }
		@Override public int armadura() { return Random.NormalIntRange( 1, 2 + Dungeon.depth / 3 ); }
		@Override public float evasao() { return 0.8f; }
	}

	//Translúcido: quase invisível, difícil de acertar, golpes mais fracos
	public static class Translucido extends BichoMutante {
		@Override public int andarMinimo() { return 6; }
		@Override public int cor() { return 0xA0E0FF; }
		@Override public float evasao() { return 1.6f; }
		@Override public float danoCausado( Char alvo, float dano ) { return dano * 0.9f; }
		@Override public void fx( boolean on ) {
			super.fx( on );
			if (target != null && target.sprite != null) target.sprite.alpha( on ? 0.5f : 1f );
		}
	}

	//Esporulento: ao morrer, solta uma nuvem de esporos que confunde
	public static class Esporulento extends BichoMutante {
		@Override public int andarMinimo() { return 6; }
		@Override public int cor() { return 0x80C050; }
		@Override public void morreu() {
			GameScene.add( Blob.seed( target.pos, 100 + 5 * Dungeon.depth, ConfusionGas.class ) );
			Sample.INSTANCE.play( Assets.Sounds.GAS );
		}
	}

	//Febril: o corpo queima; golpes podem incendiar, imune a fogo
	public static class Febril extends BichoMutante {
		@Override public int andarMinimo() { return 8; }
		@Override public int cor() { return 0xFF7030; }
		@Override public void acertou( Char alvo, int dano ) {
			if (Random.Int( 3 ) == 0 && !Dungeon.level.water[alvo.pos]) {
				Buff.affect( alvo, Burning.class ).reignite( alvo );
			}
		}
		@Override public float resistencia( Class efeito ) {
			return efeito == Burning.class ? 0f : 1f;
		}
	}

	//Gélido: golpes gelam, resiste ao frio
	public static class Gelido extends BichoMutante {
		@Override public int andarMinimo() { return 8; }
		@Override public int cor() { return 0x70C0FF; }
		@Override public void acertou( Char alvo, int dano ) {
			Buff.affect( alvo, Chill.class, 3f );
		}
		@Override public float resistencia( Class efeito ) {
			return (efeito == Chill.class || efeito == Frost.class) ? 0.25f : 1f;
		}
	}

	//Espinhento: quem bate de perto se fere em um quarto do dano
	public static class Espinhento extends BichoMutante {
		@Override public int andarMinimo() { return 9; }
		@Override public int cor() { return 0xC0A060; }
		@Override public void atingido( Char atacante, int dano ) {
			if (atacante == null || !atacante.isAlive() || !Dungeon.level.adjacent( atacante.pos, target.pos )) return;
			int volta = Math.max( 1, dano / 4 );
			atacante.damage( volta, this );
			if (atacante == Dungeon.hero && !atacante.isAlive()) {
				Dungeon.fail( this );
				GLog.n( Messages.get( BichoMutante.class, "morte_espinhos" ) );
			}
		}
	}

	//Regenerador: fecha feridas a olhos vistos
	public static class Regenerador extends BichoMutante {
		@Override public int andarMinimo() { return 10; }
		@Override public int cor() { return 0x60FF90; }
		@Override public boolean act() {
			if (target.isAlive() && target.HP < target.HT) {
				int cura = Math.min( target.HT - target.HP, 1 + target.HT / 40 );
				target.HP += cura;
				if (heroiVe() && target.sprite != null) {
					target.sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
				}
			}
			return super.act();
		}
	}

	//Vampírico: bebe 40% do dano que causa
	public static class Vampirico extends BichoMutante {
		@Override public int andarMinimo() { return 12; }
		@Override public int cor() { return 0xC02040; }
		@Override public void acertou( Char alvo, int dano ) {
			int cura = Math.min( target.HT - target.HP, Math.round( dano * 0.4f ) );
			if (cura > 0) {
				target.HP += cura;
				if (target.sprite != null && heroiVe()) target.sprite.showStatus( CharSprite.POSITIVE, "+" + cura );
			}
		}
	}

	//Elétrico: quem bate de perto leva choque
	public static class Eletrico extends BichoMutante {
		@Override public int andarMinimo() { return 12; }
		@Override public int cor() { return 0xFFFF60; }
		@Override public void atingido( Char atacante, int dano ) {
			if (atacante == null || !atacante.isAlive() || !Dungeon.level.adjacent( atacante.pos, target.pos )) return;
			atacante.damage( 2 + Dungeon.depth / 4, this );
			if (atacante.sprite != null) atacante.sprite.centerEmitter().burst( SparkParticle.FACTORY, 6 );
			if (heroiVe()) Sample.INSTANCE.play( Assets.Sounds.LIGHTNING, 0.6f );
			if (atacante == Dungeon.hero && !atacante.isAlive()) {
				Dungeon.fail( this );
				GLog.n( Messages.get( BichoMutante.class, "morte_choque" ) );
			}
		}
	}

	//Ácido: golpes deixam gosma cáustica
	public static class Acido extends BichoMutante {
		@Override public int andarMinimo() { return 14; }
		@Override public int cor() { return 0x90FF30; }
		@Override public void acertou( Char alvo, int dano ) {
			if (Random.Int( 3 ) == 0) Buff.affect( alvo, Ooze.class ).set( Ooze.DURATION );
		}
	}

	//Psíquico: golpes embaralham a cabeça
	public static class Psiquico extends BichoMutante {
		@Override public int andarMinimo() { return 16; }
		@Override public int cor() { return 0xC080FF; }
		@Override public void acertou( Char alvo, int dano ) {
			if (Random.Int( 4 ) == 0) Buff.affect( alvo, Vertigo.class, 3f );
		}
	}

	//Fásico: ao ser ferido, às vezes some e reaparece por perto
	public static class Fasico extends BichoMutante {
		@Override public int andarMinimo() { return 18; }
		@Override public int cor() { return 0x8060FF; }
		@Override public void atingido( Char atacante, int dano ) {
			if (!target.isAlive() || Random.Int( 10 ) >= 3) return;
			ArrayList<Integer> casas = new ArrayList<>();
			PathFinder.buildDistanceMap( target.pos, Dungeon.level.passable, 4 );
			for (int i = 0; i < PathFinder.distance.length; i++) {
				if (PathFinder.distance[i] >= 2 && PathFinder.distance[i] <= 4
						&& Actor.findChar( i ) == null && !Dungeon.level.pit[i]) {
					casas.add( i );
				}
			}
			if (!casas.isEmpty()) {
				ScrollOfTeleportation.teleportToLocation( target, Random.element( casas ) );
			}
		}
	}
}
