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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mods.ModArma;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Órgão Elétrico (ativa): solta uma descarga que acerta o alvo e salta para até nível inimigos próximos.
//Custo: dano elétrico te causa 50% a mais.
public class OrgaoEletrico extends MutacaoAtiva {

	public static final float VULNERABILIDADE = 1.5f;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.ORGAOS; }
	@Override public int icone() { return IconesQudgeon.ORGAO_ELETRICO; }

	public static int danoMin( int nivel ){ return 2 + nivel; }
	public static int danoMax( int nivel ){ return 6 + 2 * nivel; }
	public static int saltos( int nivel ){ return nivel; }

	@Override
	public int recargaTotal( int nivel ) {
		return 20 - 2 * nivel;
	}

	@Override
	public int alcance() {
		return 6;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ danoMin( nivel ), danoMax( nivel ), saltos( nivel ) };
	}

	@Override
	protected Object[] argsCusto() {
		return new Object[]{ Math.round( (VULNERABILIDADE - 1) * 100 ) };
	}

	public static boolean eletrico( Object src ){
		return src instanceof Electricity || src instanceof Shocking || src instanceof WandOfLightning
				|| src instanceof ShockingTrap || src instanceof StormTrap
				|| src instanceof Lightning || src == ModArma.BOBINA;
	}

	public static float vulnerabilidade( Char ch, Object src ){
		return tem( ch, OrgaoEletrico.class ) && eletrico( src ) ? VULNERABILIDADE : 1f;
	}

	@Override
	protected boolean executar( final Hero hero, Integer alvo ) {
		Ballistica linha = new Ballistica( hero.pos, alvo, Ballistica.MAGIC_BOLT );
		Char primeiro = Actor.findChar( linha.collisionPos );

		final ArrayList<Char> atingidos = new ArrayList<>();
		ArrayList<Lightning.Arc> arcos = new ArrayList<>();
		if (primeiro != null && primeiro != hero) {
			atingidos.add( primeiro );
			arcos.add( new Lightning.Arc( hero.sprite.center(), primeiro.sprite.center() ) );
			encadear( hero, primeiro, saltos( nivel ), atingidos, arcos );
		} else {
			arcos.add( new Lightning.Arc( hero.sprite.center(), linha.collisionPos ) );
		}

		final int n = nivel;
		hero.busy();
		hero.sprite.zap( alvo );
		Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
		GameScene.flash( 0x44FFFFCC );
		PixelScene.shake( 1.5f, 0.3f );
		hero.sprite.parent.addToFront( new Lightning( arcos, new Callback() {
			@Override
			public void call() {
				for (Char ch : atingidos) {
					int dano = Math.round( Random.NormalIntRange( danoMin( n ), danoMax( n ) ) * escala( hero ) );
					if (Dungeon.level.water[ch.pos] && !ch.flying) dano = Math.round( dano * 1.5f );
					ch.damage( dano, OrgaoEletrico.this );
					if (ch.sprite != null) {
						ch.sprite.centerEmitter().burst( SparkParticle.FACTORY, 8 );
						ch.sprite.flash();
					}
					Onda.em( ch.pos, 0xFFFF88, 1.5f, 0.25f );
				}
				hero.sprite.idle();
				gastarTurno( hero );
			}
		} ) );
		hero.sprite.centerEmitter().burst( SparkParticle.FACTORY, 6 );
		return true;
	}

	//salta do último atingido para o inimigo mais próximo (até 2 casas) ainda não atingido
	private static void encadear( Hero hero, Char de, int restantes, ArrayList<Char> atingidos, ArrayList<Lightning.Arc> arcos ){
		if (restantes <= 0) return;
		Char melhor = null;
		int w = Dungeon.level.width();
		int x0 = de.pos % w, y0 = de.pos / w;
		int melhorDist = Integer.MAX_VALUE;
		for (int dy = -2; dy <= 2; dy++) {
			for (int dx = -2; dx <= 2; dx++) {
				int x = x0 + dx, y = y0 + dy;
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				int cell = x + y * w;
				Char ch = Actor.findChar( cell );
				int d = Math.abs( dx ) + Math.abs( dy );
				if (inimigo( hero, ch ) && !atingidos.contains( ch ) && Dungeon.level.heroFOV[cell] && d < melhorDist) {
					melhor = ch;
					melhorDist = d;
				}
			}
		}
		if (melhor == null) return;
		atingidos.add( melhor );
		arcos.add( new Lightning.Arc( de.sprite.center(), melhor.sprite.center() ) );
		encadear( hero, melhor, restantes - 1, atingidos, arcos );
	}
}
