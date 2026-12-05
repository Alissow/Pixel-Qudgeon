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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.CorvoDeForja;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.HashSet;

//Olhos de Corvo: o herói enxerga mais longe e vê itens e ouro através das paredes.
//Mas, como o corvo, não resiste a uma coisa brilhando no chão: às vezes larga tudo e vai buscar.
public class OlhosDeCorvo extends Enxerto {

	//montes de itens que o herói já viu neste andar (não vai para o save: no andar novo começa vazio)
	private HashSet<Integer> vistos = null;
	private int andar = -1;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.OLHOS;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return CorvoDeForja.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.OLHOS_DE_CORVO;
	}

	@Override
	public int camada() {
		//os olhos ficam onde estiverem os olhos da cabeça atual (humana, de cão ou de morcego)
		switch (CamadasDoCorpo.cabeca( target )) {
			case CamadasDoCorpo.CABECA_CAO:     return CamadasDoCorpo.OLHOS_CORVO_CAO;
			case CamadasDoCorpo.CABECA_MORCEGO: return CamadasDoCorpo.OLHOS_CORVO_MORCEGO;
			default:                            return CamadasDoCorpo.OLHOS_CORVO;
		}
	}

	public static int visaoExtra( int nivel ){
		return nivel;
	}

	public static int raioItens( int nivel ){
		return 4 + 2 * nivel;
	}

	public static float chanceCobica( int nivel ){
		return 0.15f + 0.05f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ visaoExtra( nivel ), raioItens( nivel ) };
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ Math.round( chanceCobica( nivel ) * 100 ) };
	}

	//casas a mais de visão (Level.updateFieldOfView)
	public static int visaoExtra( Char ch ){
		int n = nivel( ch, OlhosDeCorvo.class );
		return n > 0 ? visaoExtra( n ) : 0;
	}

	//itens e ouro perto do herói aparecem através das paredes (Level.updateFieldOfView, junto da visão mental)
	public static void verItens( Level level, Char ch, boolean[] visaoMental ){
		int n = nivel( ch, OlhosDeCorvo.class );
		if (n == 0) return;
		int raio = raioItens( n );
		for (Heap heap : level.heaps.valueList()) {
			if (level.distance( ch.pos, heap.pos ) > raio) continue;
			for (int i : PathFinder.NEIGHBOURS9) {
				int c = heap.pos + i;
				if (c >= 0 && c < visaoMental.length) visaoMental[c] = true;
			}
		}
	}

	@Override
	public boolean act() {
		if (target instanceof Hero && target.isAlive() && Dungeon.level != null) {
			Hero hero = (Hero) target;
			boolean primeiraVez = vistos == null || andar != Dungeon.depth;
			if (primeiraVez) {
				vistos = new HashSet<>();
				andar = Dungeon.depth;
			}
			Heap alvo = null;
			for (Heap heap : Dungeon.level.heaps.valueList()) {
				if (!heap.seen || vistos.contains( heap.pos )) continue;
				vistos.add( heap.pos );
				//só o que está jogado no chão brilha para o corvo (baús, túmulos e lojas não)
				if (primeiraVez || heap.type != Heap.Type.HEAP || heap.isEmpty()) continue;
				if (heap.pos == hero.pos || !Dungeon.level.heroFOV[heap.pos]) continue;
				//só o que ele vê com os próprios olhos, não o que enxerga através das paredes
				if (new Ballistica( hero.pos, heap.pos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID ).collisionPos != heap.pos) continue;
				if (alvo == null && Random.Float() < chanceInstinto( chanceCobica( nivel ) )) {
					alvo = heap;
				}
			}
			if (alvo != null) {
				hero.interrupt();
				hero.curAction = new HeroAction.PickUp( alvo.pos );
				GLog.w( Messages.get( this, "cobica", alvo.peek().name() ) );
				if (hero.sprite != null) {
					hero.sprite.showStatus( CharSprite.WARNING, Messages.get( this, "cobica_status" ) );
				}
			}
		}
		spend( TICK );
		return true;
	}
}
