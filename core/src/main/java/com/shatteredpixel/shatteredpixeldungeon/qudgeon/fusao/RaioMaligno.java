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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

//Raio do Olho Maligno: o poder que o enxerto dá. Não é uma mutação: não aparece na lista de mutações,
//não evolui com pontos e não vai para o genoma. O nível acompanha o do enxerto, e ele some junto com o olho.
public class RaioMaligno extends MutacaoAtiva {

	public static final int COR_BOTAO = 0x8F3A4A;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.OLHOS; }
	@Override public int icone() { return IconesQudgeon.OLHO_MALIGNO; }

	//só sobe junto com o enxerto, nunca com Pontos de Mutação
	@Override
	public int nivelMax() {
		return nivel;
	}

	@Override
	public int corDoBotao() {
		return COR_BOTAO;
	}

	public static int danoMin( int nivel ){ return 5 + 2 * nivel; }
	public static int danoMax( int nivel ){ return 10 + 4 * nivel; }
	public static int recarga( int nivel ){ return 45 - 5 * nivel; }

	@Override
	public int recargaTotal( int nivel ) {
		return recarga( nivel );
	}

	@Override
	public int fomeUso() {
		return 30;
	}

	@Override
	public String desc() {
		String d = Messages.get( this, "desc", Math.round( danoMin( nivel ) * escala( Dungeon.hero ) ),
				Math.round( danoMax( nivel ) * escala( Dungeon.hero ) ) );
		d += "\n\n" + Messages.get( MutacaoAtiva.class, "uso", recargaTotal( nivel ), fomeUso() );
		if (!pronta()) {
			d += "\n" + Messages.get( MutacaoAtiva.class, "faltam", (int)Math.ceil( recarga ) );
		}
		return d;
	}

	@Override
	protected boolean executar( final Hero hero, Integer alvo ) {
		Ballistica raio = new Ballistica( hero.pos, alvo, Ballistica.STOP_SOLID );
		if (raio.dist < 1) return false;

		hero.busy();
		hero.sprite.zap( alvo, new Callback() {
			@Override
			public void call() {
				hero.sprite.idle();
				gastarTurno( hero );
			}
		} );
		hero.sprite.parent.add( new Beam.DeathRay( hero.sprite.center(),
				DungeonTilemap.raisedTileCenterToWorld( raio.collisionPos ) ) );
		Sample.INSTANCE.play( Assets.Sounds.RAY );
		PixelScene.shake( 1.5f, 0.3f );

		boolean terreno = false;
		for (int c : raio.subPath( 1, raio.dist )) {
			if (Dungeon.level.flamable[c]) {
				Dungeon.level.destroy( c );
				GameScene.updateMap( c );
				terreno = true;
			}
			Char ch = Actor.findChar( c );
			if (ch == null || ch == hero || ch instanceof NPC || ch.alignment == Char.Alignment.ALLY) continue;
			int dano = Math.round( Random.NormalIntRange( danoMin( nivel ), danoMax( nivel ) ) * escala( hero ) );
			ch.damage( dano, this );
			if (ch.sprite != null && Dungeon.level.heroFOV[c]) {
				ch.sprite.flash();
				CellEmitter.center( c ).burst( PurpleParticle.BURST, Random.IntRange( 1, 2 ) );
			}
		}
		if (terreno) Dungeon.observe();

		//o olho arde depois do raio
		float cego = OlhoMaligno.CEGUEIRA * Enxerto.estado( hero ).fator;
		Buff.prolong( hero, Blindness.class, cego );
		GLog.w( Messages.get( this, "ardeu" ) );
		Dungeon.observe();
		GameScene.updateFog();

		return true;
	}
}
