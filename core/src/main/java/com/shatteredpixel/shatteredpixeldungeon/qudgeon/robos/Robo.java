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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.SonsQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Sucata;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;

//Companheiro montado com sucata. A força acompanha o nível do herói; os módulos e o chassi
//vêm do Núcleo que fica na mochila (NucleoDeRobo). Segue o herói entre andares como os outros
//aliados comandáveis e recebe ordens pelo Núcleo. Robôs não se regeneram: conserta-se com sucata.
public abstract class Robo extends DirectableAlly {

	{
		properties.add( Property.INORGANIC );
		immunities.add( AllyBuff.class );

		HP = HT = 10;
	}

	public static final float CHANCE_BOBINA = 0.25f;
	public static final float CHANCE_CHAMAS = 0.20f;

	//turnos entre uma ação especial e outra
	protected int recarga = 0;
	private int relogio = 0;

	public abstract Chassi chassi();

	// ---- números de cada chassi, em função do nível do herói ----

	protected abstract int vidaBase( int nivel );
	protected abstract int evasaoBase( int nivel );
	protected abstract int precisaoBase( int nivel );
	protected abstract int danoMin( int nivel );
	protected abstract int danoMax( int nivel );
	protected int armaduraMin( int nivel ){ return 0; }
	protected int armaduraMax( int nivel ){ return nivel / 4; }

	protected static int nivelHeroi(){
		return Dungeon.hero == null ? 1 : Math.max( 1, Dungeon.hero.lvl );
	}

	// ---- o robô ativo e o núcleo ----

	//último robô achado; a interface (barra rápida, janelas) pergunta pelo robô fora da thread dos atores
	private static Robo ultimo;

	//o robô do herói no andar atual, se estiver inteiro
	public static Robo ativo(){
		if (Dungeon.level == null) return null;
		Robo r = ultimo;
		if (r != null && r.isAlive() && Dungeon.level.mobs.contains( r )) return r;
		try {
			for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (m instanceof Robo && m.isAlive()) {
					ultimo = (Robo) m;
					return ultimo;
				}
			}
		} catch (ConcurrentModificationException e) {
			//a lista mudou no meio da busca: na próxima pergunta ele aparece
		}
		return null;
	}

	public static NucleoDeRobo nucleo(){
		if (Dungeon.hero == null) return null;
		return Dungeon.hero.belongings.getItem( NucleoDeRobo.class );
	}

	public boolean tem( ModuloRobo m ){
		NucleoDeRobo n = nucleo();
		return n != null && n.modulos.contains( m );
	}

	public static boolean ativoTem( ModuloRobo m ){
		Robo r = ativo();
		return r != null && r.tem( m );
	}

	//vida e evasão seguem o nível do herói; chamado a cada turno e ao montar
	public void atualizar(){
		int nivel = nivelHeroi();
		int novo = vidaBase( nivel );
		if (tem( ModuloRobo.BATERIA )) novo = Math.round( novo * 1.35f );
		if (novo != HT) {
			if (novo > HT) HP += novo - HT;
			HT = novo;
			HP = Math.min( HP, HT );
		}
		defenseSkill = evasaoBase( nivel );
	}

	// ---- combate ----

	@Override
	public int attackSkill( Char target ) {
		return precisaoBase( nivelHeroi() );
	}

	@Override
	public int damageRoll() {
		int nivel = nivelHeroi();
		return Random.NormalIntRange( danoMin( nivel ), danoMax( nivel ) );
	}

	@Override
	public int drRoll() {
		int nivel = nivelHeroi();
		int dr = super.drRoll() + Random.NormalIntRange( armaduraMin( nivel ), armaduraMax( nivel ) );
		if (tem( ModuloRobo.BLINDAGEM )) dr += Random.NormalIntRange( 1, 2 + nivel / 3 );
		return dr;
	}

	@Override
	public float attackDelay() {
		float delay = super.attackDelay();
		if (tem( ModuloRobo.SERVOMOTORES )) delay *= 0.75f;
		return delay;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		modulosNoGolpe( enemy, damage );
		return damage;
	}

	//bobina e lança-chamas valem para qualquer golpe do robô, inclusive o disparo do Faísca
	protected void modulosNoGolpe( Char alvo, int dano ){
		if (alvo == null || !alvo.isAlive()) return;
		if (tem( ModuloRobo.LANCA_CHAMAS ) && Random.Float() < CHANCE_CHAMAS) {
			Buff.affect( alvo, Burning.class ).reignite( alvo );
		}
		if (tem( ModuloRobo.BOBINA ) && Random.Float() < CHANCE_BOBINA) {
			choque( alvo );
		}
	}

	//um arco elétrico salta do alvo para outro inimigo vizinho
	private void choque( Char alvo ){
		Char outro = null;
		for (int i : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar( alvo.pos + i );
			if (ch != null && ch != this && ch.alignment == Alignment.ENEMY && ch.isAlive()) {
				outro = ch;
				break;
			}
		}
		Char destino = outro != null ? outro : alvo;
		destino.damage( Random.NormalIntRange( 1, 2 + nivelHeroi() / 2 ), new Choque() );
		if (alvo.sprite != null && destino.sprite != null && alvo.sprite.parent != null) {
			alvo.sprite.parent.addToFront( new Lightning( alvo.sprite.center(), destino.sprite.center(), null ) );
			destino.sprite.centerEmitter().burst( SparkParticle.FACTORY, 4 );
		}
	}

	public static class Choque {}

	@Override
	public void damage( int dmg, Object src ) {
		super.damage( dmg, src );
		Item.updateQuickslot();
	}

	// ---- turno ----

	@Override
	protected boolean act() {
		atualizar();
		relogio++;
		if (recarga > 0) recarga--;

		if (tem( ModuloRobo.AUTORREPARO ) && relogio % 5 == 0 && HP < HT) {
			reparar( Math.max( 1, HT / 20 ), false );
		}
		if (tem( ModuloRobo.SCANNER ) && relogio % 3 == 0) {
			escanear();
		}

		//a ação especial olha em volta antes do turno normal: atualiza a visão aqui
		//(depois de trocar de andar a visão antiga tem outro tamanho)
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		if (recarga <= 0 && especial()) {
			return true;
		}

		int antes = pos;
		boolean resultado = super.act();
		//como a sombra do ladino: volta para a animação parada quando não andou
		if (sprite != null && (pos == target || antes == pos) && sprite.looping()) {
			sprite.idle();
		}
		return resultado;
	}

	//ação especial do chassi (barreira, sirene); true se gastou o turno
	protected boolean especial(){
		return false;
	}

	public void reparar( int quanto, boolean comSucata ){
		int cura = Math.min( quanto, HT - HP );
		if (cura <= 0) return;
		HP += cura;
		if (sprite != null) {
			sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( cura ), FloatingText.HEALING );
			sprite.centerEmitter().burst( SparkParticle.FACTORY, comSucata ? 10 : 3 );
			if (comSucata) CellEmitter.get( pos ).burst( Speck.factory( Speck.FORGE ), 2 );
		}
		Item.updateQuickslot();
	}

	//revela armadilhas e passagens secretas perto do robô
	private void escanear(){
		if (SPDSettings.intro()) return;
		boolean achou = false;
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (!Dungeon.level.secret[cell] || Dungeon.level.distance( pos, cell ) > 2) continue;
			Trap trap = Dungeon.level.traps.get( cell );
			if (trap != null && !trap.canBeSearched) continue;
			int antigo = Dungeon.level.map[cell];
			GameScene.discoverTile( cell, antigo );
			Dungeon.level.discover( cell );
			ScrollOfMagicMapping.discover( cell );
			achou = true;
		}
		if (achou) {
			if (sprite != null) sprite.showStatus( CharSprite.NEUTRAL, Messages.get( Robo.class, "achou" ) );
			Sample.INSTANCE.play( Assets.Sounds.SECRET );
			GLog.w( Messages.get( Robo.class, "scanner_achou", name() ) );
		}
	}

	// ---- ordens ----

	public void bipe( String chave ){
		if (sprite != null) sprite.showStatus( CharSprite.NEUTRAL, Messages.get( Robo.class, chave ) );
		Sample.INSTANCE.play( SonsQudgeon.BIP );
	}

	@Override
	public void defendPos( int cell ) {
		bipe( "ordem_posicao" );
		super.defendPos( cell );
	}

	@Override
	public void followHero() {
		bipe( "ordem_seguir" );
		super.followHero();
	}

	@Override
	public void targetChar( Char ch ) {
		bipe( "ordem_atacar" );
		super.targetChar( ch );
	}

	// ---- fim ----

	@Override
	public void die( Object cause ) {
		int onde = pos;
		super.die( cause );
		if (sprite != null) {
			sprite.centerEmitter().burst( SparkParticle.FACTORY, 14 );
			CellEmitter.get( onde ).burst( SmokeParticle.FACTORY, 6 );
		}
		Sample.INSTANCE.play( SonsQudgeon.ROBO_QUEBRA );
		//sobram uns parafusos
		if (Dungeon.level.passable[onde] && Random.Int( 2 ) == 0) {
			Dungeon.level.drop( new Sucata( 1 ), onde ).sprite.drop( onde );
		}
		GLog.n( Messages.get( Robo.class, "destruido", name(), chassi().custoRemontar() ) );
		Item.updateQuickslot();
	}

	@Override
	public String description() {
		StringBuilder sb = new StringBuilder( super.description() );
		sb.append( "\n\n" ).append( Messages.get( Robo.class, "estado", HP, HT ) );
		NucleoDeRobo n = nucleo();
		if (n != null && !n.modulos.isEmpty()) {
			sb.append( "\n" ).append( Messages.get( Robo.class, "modulos" ) );
			for (int i = 0; i < n.modulos.size(); i++) {
				sb.append( i == 0 ? " " : ", " ).append( n.modulos.get( i ).nome() );
			}
		}
		return sb.toString();
	}

	// ---- bundle ----

	private static final String RECARGA = "recarga";
	private static final String RELOGIO = "relogio";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( RECARGA, recarga );
		bundle.put( RELOGIO, relogio );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		recarga = bundle.getInt( RECARGA );
		relogio = bundle.getInt( RELOGIO );
	}

	//armadura extra do herói com o projetor de escudo, enquanto o robô está do lado (Ganchos.armadura)
	public static int projetor( Hero hero ){
		Robo r = ativo();
		if (r == null || !r.tem( ModuloRobo.PROJETOR ) || !Dungeon.level.adjacent( r.pos, hero.pos )) return 0;
		return Random.NormalIntRange( 1, 1 + nivelHeroi() / 4 );
	}

	//inimigos acordados que o robô vê a até "raio" casas (para a barreira e a sirene)
	protected ArrayList<Mob> inimigosVisiveis( int raio ){
		ArrayList<Mob> lista = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs) {
			if (m.alignment == Alignment.ENEMY && m.isAlive() && fieldOfView != null
					&& fieldOfView[m.pos] && m.invisible <= 0
					&& Dungeon.level.distance( pos, m.pos ) <= raio
					&& m.state != m.SLEEPING && m.state != m.PASSIVE) {
				lista.add( m );
			}
		}
		return lista;
	}
}
