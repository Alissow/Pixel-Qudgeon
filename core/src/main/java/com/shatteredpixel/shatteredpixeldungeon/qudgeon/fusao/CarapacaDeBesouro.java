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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.SonsQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.BesouroCouraca;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//Carapaça de Besouro: armadura nas costas, e golpes físicos que vêm de longe (ferrões, dardos, flechas) perdem força.
//Mas, como o besouro, o herói às vezes se fecha na carapaça quando leva um golpe forte.
public class CarapacaDeBesouro extends Enxerto {

	public static final int TURNOS_ENCOLHIDO = 2;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.COSTAS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return BesouroCouraca.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.CARAPACA;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.CARAPACA;
	}

	public static int armadura( int nivel ){
		return nivel;
	}

	//quanto do dano de golpes à distância a carapaça segura
	public static float reducaoLonge( int nivel ){
		return 0.2f + 0.1f * nivel;
	}

	public static float chanceEncolher( int nivel ){
		return 0.2f + 0.05f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ armadura( nivel ), Math.round( reducaoLonge( nivel ) * 100 ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( chanceEncolher( nivel ) * 100 ), TURNOS_ENCOLHIDO };
	}

	//somado à armadura (Hero.drRoll)
	public static int armadura( Hero hero ){
		int n = nivel( hero, CarapacaDeBesouro.class );
		return n > 0 ? armadura( n ) : 0;
	}

	//multiplica o dano recebido (Hero.damage)
	public static float danoRecebido( Hero hero, Object src ){
		float m = 1f;
		int n = nivel( hero, CarapacaDeBesouro.class );
		if (n > 0 && src instanceof Char && src != hero && Dungeon.level != null
				&& !Dungeon.level.adjacent( hero.pos, ((Char) src).pos )) {
			m *= 1f - reducaoLonge( n );
		}
		if (hero.buff( Encolhido.class ) != null) {
			m *= 0.5f;
		}
		return m;
	}

	//golpe recebido, antes do dano entrar (Hero.defenseProc): um golpe forte pode fazer o herói se fechar
	public static void atingido( Hero hero, Char atacante, int dano ){
		CarapacaDeBesouro c = hero.buff( CarapacaDeBesouro.class );
		if (c == null || dano < hero.HT / 4 || dano >= hero.HP) return;
		if (hero.buff( Encolhido.class ) != null) return;
		if (Random.Float() < c.chanceInstinto( chanceEncolher( c.nivel ) )) {
			Buff.affect( hero, Encolhido.class, TURNOS_ENCOLHIDO );
			Buff.prolong( hero, Paralysis.class, TURNOS_ENCOLHIDO );
			GLog.w( Messages.get( CarapacaDeBesouro.class, "encolheu" ) );
			if (hero.sprite != null) {
				hero.sprite.showStatus( CharSprite.WARNING, Messages.get( CarapacaDeBesouro.class, "encolheu_status" ) );
			}
			Sample.INSTANCE.play( SonsQudgeon.CARAPACA );
		}
	}

	//fechado na carapaça: não age, mas recebe metade do dano
	public static class Encolhido extends FlavourBuff {

		{
			type = buffType.NEUTRAL;
			announced = true;
		}

		@Override
		public int icon() {
			return BuffIndicator.ARMOR;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight( 0x3C7A7E );
		}

		@Override
		public float iconFadePercent() {
			return Math.max( 0, (TURNOS_ENCOLHIDO - visualcooldown()) / TURNOS_ENCOLHIDO );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", dispTurns() );
		}
	}
}
