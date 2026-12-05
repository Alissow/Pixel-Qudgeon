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

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.RegistroDePartidas;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Sucata;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Regras da oficina de robôs: montar, remontar, consertar, trocar módulos e desmontar.
//As janelas (WndMontar, WndRobo) e o Núcleo só chamam daqui.
public class Oficina {

	public static final int CUSTO_CONSERTO = 2;
	public static final float CURA_CONSERTO = 0.5f;

	public static int sucata( Hero hero ){
		Sucata s = hero.belongings.getItem( Sucata.class );
		return s == null ? 0 : s.quantity();
	}

	public static boolean pagar( Hero hero, int custo ){
		if (custo <= 0) return true;
		Sucata s = hero.belongings.getItem( Sucata.class );
		if (s == null || s.quantity() < custo) return false;
		if (s.quantity() == custo) {
			s.detachAll( hero.belongings.backpack );
		} else {
			s.quantity( s.quantity() - custo );
		}
		Item.updateQuickslot();
		return true;
	}

	public static void devolver( Hero hero, int quantidade ){
		if (quantidade <= 0) return;
		Sucata s = new Sucata( quantidade );
		if (!s.collect()) {
			Dungeon.level.drop( s, hero.pos ).sprite.drop();
		}
	}

	//ação MONTAR da sucata: sem robô, escolhe um chassi; com robô, abre a oficina dele
	public static void abrir( Hero hero ){
		NucleoDeRobo n = Robo.nucleo();
		if (n != null) {
			GameScene.show( new WndRobo( n ) );
		} else {
			GameScene.show( new WndMontar() );
		}
	}

	public static boolean montar( Hero hero, Chassi chassi ){
		if (Robo.nucleo() != null) return false;
		int lugar = lugarLivre( hero );
		if (lugar == -1) {
			GLog.w( Messages.get( Oficina.class, "sem_espaco" ) );
			return false;
		}
		if (!pagar( hero, chassi.custo )) {
			GLog.w( Messages.get( Oficina.class, "sem_sucata", chassi.custo, sucata( hero ) ) );
			return false;
		}
		NucleoDeRobo n = new NucleoDeRobo( chassi );
		if (!n.collect()) {
			//mochila cheia: o núcleo fica no chão, mas o robô nasce mesmo assim
			Dungeon.level.drop( n, hero.pos ).sprite.drop();
		}
		Robo r = surgir( hero, chassi, lugar );
		RegistroDePartidas.evento( "robo", chassi.name() );
		GLog.p( Messages.get( Oficina.class, "montou", r.name() ) );
		Moradores.evento( Moradores.Evento.ROBO );
		return true;
	}

	public static boolean remontar( Hero hero, NucleoDeRobo n ){
		if (Robo.ativo() != null) return false;
		int custo = n.chassi.custoRemontar();
		int lugar = lugarLivre( hero );
		if (lugar == -1) {
			GLog.w( Messages.get( Oficina.class, "sem_espaco" ) );
			return false;
		}
		if (!pagar( hero, custo )) {
			GLog.w( Messages.get( Oficina.class, "sem_sucata", custo, sucata( hero ) ) );
			return false;
		}
		Robo r = surgir( hero, n.chassi, lugar );
		GLog.p( Messages.get( Oficina.class, "remontou", r.name() ) );
		return true;
	}

	public static boolean consertar( Hero hero, Robo r ){
		if (r == null || r.HP >= r.HT) return false;
		if (!Dungeon.level.adjacent( hero.pos, r.pos )) {
			GLog.w( Messages.get( Oficina.class, "longe" ) );
			return false;
		}
		if (!pagar( hero, CUSTO_CONSERTO )) {
			GLog.w( Messages.get( Oficina.class, "sem_sucata", CUSTO_CONSERTO, sucata( hero ) ) );
			return false;
		}
		r.reparar( Math.max( 1, Math.round( r.HT * CURA_CONSERTO ) ), true );
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK, 1f, 1.3f );
		trabalhar( hero, r.pos );
		GLog.p( Messages.get( Oficina.class, "consertou", r.name() ) );
		return true;
	}

	public static boolean instalar( Hero hero, NucleoDeRobo n, ModuloRobo m ){
		if (!n.podeInstalar( m )) return false;
		if (!pagar( hero, m.custo )) return false;
		n.modulos.add( m );
		RegistroDePartidas.evento( "modulo", m.name() );
		Robo r = Robo.ativo();
		if (r != null) {
			r.atualizar();
			if (r.sprite != null) {
				r.sprite.centerEmitter().burst( SparkParticle.FACTORY, 12 );
				Onda.em( r.pos, 0x5FD6E0, 2f, 0.35f );
			}
		}
		Sample.INSTANCE.play( Assets.Sounds.EVOKE );
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK, 1f, 1.2f );
		trabalhar( hero, r != null ? r.pos : hero.pos );
		GLog.p( Messages.get( Oficina.class, "instalou", m.nome() ) );
		Item.updateQuickslot();
		return true;
	}

	//tirar um módulo não devolve sucata, como os mods de arma
	public static void remover( NucleoDeRobo n, ModuloRobo m ){
		if (!n.modulos.remove( m )) return;
		Robo r = Robo.ativo();
		if (r != null) r.atualizar();
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK, 1f, 0.7f );
		GLog.i( Messages.get( Oficina.class, "removeu", m.nome() ) );
		Item.updateQuickslot();
	}

	//desmonta o robô e o núcleo: devolve metade do chassi e dos módulos, e libera montar outro
	public static int devolucao( NucleoDeRobo n ){
		int total = Robo.ativo() != null ? n.chassi.custo / 2 : 0;
		for (ModuloRobo m : n.modulos) total += m.custo / 2;
		return total;
	}

	public static void desmontar( Hero hero, NucleoDeRobo n ){
		int volta = devolucao( n );
		Robo r = Robo.ativo();
		if (r != null) {
			if (r.sprite != null) {
				r.sprite.centerEmitter().burst( SparkParticle.FACTORY, 10 );
				Montagem.desfazer( r.sprite, hero.sprite );
				r.sprite.killAndErase();
			}
			r.destroy();
		}
		n.detachAll( hero.belongings.backpack );
		devolver( hero, volta );
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK, 1f, 0.8f );
		trabalhar( hero, hero.pos );
		GLog.i( Messages.get( Oficina.class, "desmontou", volta ) );
		Item.updateQuickslot();
	}

	// ---- auxiliares ----

	//gasta um turno; a animação de mexer nas peças devolve a vez quando acaba (Hero.onOperateComplete)
	private static void trabalhar( Hero hero, int onde ){
		if (hero.sprite != null) {
			hero.spend( 1f );
			hero.busy();
			hero.sprite.operate( onde );
		} else {
			hero.spendAndNext( 1f );
		}
	}

	//casa vizinha onde o robô pode aparecer
	public static int lugarLivre( Hero hero ){
		ArrayList<Integer> livres = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + i;
			if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && !Dungeon.level.avoid[c]
					&& Actor.findChar( c ) == null) {
				livres.add( c );
			}
		}
		return livres.isEmpty() ? -1 : Random.element( livres );
	}

	private static Robo surgir( Hero hero, Chassi chassi, int lugar ){
		Robo r = chassi.criar();
		r.pos = lugar;
		r.atualizar();
		r.HP = r.HT;
		GameScene.add( r );
		Dungeon.level.occupyCell( r );
		if (r.sprite != null && hero.sprite != null) {
			r.sprite.alpha( 0 );
			Montagem.montar( hero.sprite, r.sprite );
		}
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK, 1f, 1.3f );
		trabalhar( hero, lugar );
		Item.updateQuickslot();
		return r;
	}
}
