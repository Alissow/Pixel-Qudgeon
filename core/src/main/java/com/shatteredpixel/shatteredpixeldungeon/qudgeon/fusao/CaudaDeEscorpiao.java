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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.HashSet;

//Cauda de Escorpião: a cauda dispara sozinha um espinho que aleija o inimigo acordado mais próximo, de tempos em tempos.
//Mas, como o escorpião, o herói foge do corpo a corpo: quando um inimigo encosta, às vezes recua uma casa sem querer.
public class CaudaDeEscorpiao extends Enxerto {

	public static final int ALCANCE = 4;
	public static final int ALEIJAR = 3;

	//turnos até o próximo espinho
	private float recarga = 0;
	//inimigos que já estavam do lado (não vai para o save)
	private HashSet<Integer> aoLado = null;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.COSTAS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return Scorpio.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.CAUDA_DE_ESCORPIAO;
	}

	@Override
	public int camada() {
		return CamadasDoCorpo.CAUDA_ESCORPIAO;
	}

	public static int recargaEspinho( int nivel ){
		return 11 - 2 * nivel;
	}

	public static int danoMin( int nivel ){
		return 2 + nivel;
	}

	public static int danoMax( int nivel ){
		return 6 + 2 * nivel;
	}

	public static float chanceRecuo( int nivel ){
		return 0.1f + 0.05f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ recargaEspinho( nivel ), ALCANCE, danoMin( nivel ), danoMax( nivel ), ALEIJAR };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( chanceRecuo( nivel ) * 100 ) };
	}

	@Override
	public boolean act() {
		if (target instanceof Hero && target.isAlive() && Dungeon.level != null) {
			Hero hero = (Hero) target;
			if (recarga > 0) recarga--;
			if (recarga <= 0 && espinho( hero )) {
				recarga = recargaEspinho( nivel );
			}
			recuo( hero );
		}
		spend( TICK );
		return true;
	}

	//o inimigo acordado mais próximo, à vista e em linha livre
	private static Char alvo( Hero hero ){
		Char melhor = null;
		int melhorDist = Integer.MAX_VALUE;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (m.alignment != Char.Alignment.ENEMY || !m.isAlive() || m.state == m.SLEEPING) continue;
			if (!Dungeon.level.heroFOV[m.pos] || m.invisible > 0) continue;
			int d = Dungeon.level.distance( hero.pos, m.pos );
			if (d > ALCANCE || d >= melhorDist) continue;
			if (new Ballistica( hero.pos, m.pos, Ballistica.PROJECTILE ).collisionPos != m.pos) continue;
			melhor = m;
			melhorDist = d;
		}
		return melhor;
	}

	private boolean espinho( final Hero hero ){
		//não entrega o herói invisível
		if (hero.invisible > 0 || hero.buff( Invisibility.class ) != null) return false;
		final Char alvo = alvo( hero );
		if (alvo == null) return false;

		int dano = Math.round( Random.NormalIntRange( danoMin( nivel ), danoMax( nivel ) ) * Mutacao.escala( hero ) );
		if (hero.sprite != null && hero.sprite.parent != null && alvo.sprite != null) {
			((MissileSprite) hero.sprite.parent.recycle( MissileSprite.class )).reset(
					hero.sprite, alvo.pos, new Espinho(), null );
		}
		Sample.INSTANCE.play( Assets.Sounds.ATK_SPIRITBOW, 1f, 1.4f );
		alvo.damage( dano, this );
		if (alvo.isAlive()) {
			Buff.prolong( alvo, Cripple.class, ALEIJAR );
		}
		if (alvo instanceof Mob && alvo.isAlive()) {
			((Mob) alvo).aggro( hero );
		}
		return true;
	}

	//quando um inimigo novo encosta, às vezes o herói recua uma casa sozinho, como o escorpião
	private void recuo( Hero hero ){
		HashSet<Integer> agora = new HashSet<>();
		Char novo = null;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.adjacent( hero.pos, m.pos )) {
				agora.add( m.id() );
				if (aoLado != null && !aoLado.contains( m.id() )) novo = m;
			}
		}
		aoLado = agora;
		if (novo == null || hero.rooted || hero.paralysed > 0) return;
		if (Random.Float() >= chanceInstinto( chanceRecuo( nivel ) )) return;

		//a casa livre ao lado mais longe de quem chegou
		int melhor = -1;
		int melhorDist = 1;
		for (int i : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + i;
			if (c < 0 || c >= Dungeon.level.length()) continue;
			if (!Dungeon.level.passable[c] || Dungeon.level.avoid[c] || Actor.findChar( c ) != null) continue;
			int d = Dungeon.level.distance( c, novo.pos );
			if (d > melhorDist) {
				melhor = c;
				melhorDist = d;
			}
		}
		if (melhor == -1) return;

		hero.interrupt();
		int de = hero.pos;
		hero.move( melhor, false );
		if (hero.sprite != null) {
			hero.sprite.move( de, melhor );
			hero.sprite.showStatus( CharSprite.WARNING, Messages.get( this, "recuou_status" ) );
		}
		GLog.w( Messages.get( this, "recuou" ) );
		Dungeon.observe();
		GameScene.updateFog();
	}

	//só para desenhar o espinho voando
	public static class Espinho extends Item {
		{
			image = ItemSpriteSheet.THROWING_SPIKE;
		}
	}

	private static final String RECARGA = "recarga";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( RECARGA, recarga );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		recarga = bundle.getFloat( RECARGA );
	}
}
