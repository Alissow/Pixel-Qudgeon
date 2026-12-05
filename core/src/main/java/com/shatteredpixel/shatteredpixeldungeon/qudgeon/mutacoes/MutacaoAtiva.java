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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.RegistroDePartidas;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.MutacaoIndicator;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

//Mutação com poder ativo: usada pela janela de mutações, com recarga em turnos
//e um custo de fome a cada uso, além do custo permanente de toda mutação.
public abstract class MutacaoAtiva extends Mutacao {

	public float recarga = 0;

	//lugar na barra de poderes: 0 = ainda não decidido, -1 = fora da barra, >0 = ordem na barra
	public int barra = 0;

	@Override
	public boolean ativa() {
		return true;
	}

	//turnos de recarga depois de um uso, no nível pedido
	public abstract int recargaTotal( int nivel );

	//fome gasta a cada uso (comida comum sacia 300)
	public int fomeUso(){
		return 20;
	}

	//cor do botão na barra de poderes
	public int corDoBotao(){
		return tipo() == Tipo.MENTAL ? 0x6A4FA8 : 0x4E8F3A;
	}

	public boolean quebraInvisibilidade(){
		return true;
	}

	public boolean precisaAlvo(){
		return true;
	}

	//alcance máximo do alvo, em casas (0 = sem limite além da visão)
	public int alcance(){
		return 0;
	}

	public String prompt(){
		return Messages.get( this, "prompt" );
	}

	public boolean pronta(){
		return recarga <= 0;
	}

	//faz o efeito. Retorna false se o uso foi cancelado (alvo inválido), sem gastar recarga.
	//Quem retorna true é responsável por gastar o turno do herói (normalmente no fim da animação).
	protected abstract boolean executar( Hero hero, Integer alvo );

	public void usar( final Hero hero ){
		if (!pronta()) {
			GLog.w( Messages.get( MutacaoAtiva.class, "recarregando", name(), (int)Math.ceil( recarga ) ) );
			return;
		}
		if (!hero.ready) return;

		if (!precisaAlvo()) {
			disparar( hero, null );
			return;
		}

		GameScene.selectCell( new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				if (cell == null) return;
				if (cell == hero.pos) {
					GLog.w( Messages.get( MutacaoAtiva.class, "em_si" ) );
					return;
				}
				int limite = alcance();
				if (limite > 0 && Dungeon.level.distance( hero.pos, cell ) > limite) {
					GLog.w( Messages.get( MutacaoAtiva.class, "longe", limite ) );
					return;
				}
				disparar( hero, cell );
			}

			@Override
			public String prompt() {
				return MutacaoAtiva.this.prompt();
			}
		} );
	}

	private void disparar( Hero hero, Integer alvo ){
		if (executar( hero, alvo )) {
			RegistroDePartidas.usou( getClass() );
			recarga = recargaTotal( nivel );
			Hunger fome = hero.buff( Hunger.class );
			if (fome != null && fomeUso() > 0) {
				fome.affectHunger( -fomeUso() );
			}
			if (quebraInvisibilidade()) Invisibility.dispel( hero );
			MutacaoIndicator.atualizar();
		}
	}

	@Override
	public boolean act() {
		if (recarga > 0) {
			recarga--;
			if (recarga <= 0) {
				recarga = 0;
				MutacaoIndicator.atualizar();
			}
		}
		spend( TICK );
		return true;
	}

	@Override
	protected void aoEvoluir( Hero hero ) {
		//evoluir também recarrega o poder
		recarga = 0;
	}

	@Override
	public String desc() {
		String d = super.desc();
		d += "\n\n" + Messages.get( MutacaoAtiva.class, "uso", recargaTotal( nivel ), fomeUso() );
		if (!pronta()) {
			d += "\n" + Messages.get( MutacaoAtiva.class, "faltam", (int)Math.ceil( recarga ) );
		}
		return d;
	}

	// ---- utilidades para os poderes ----

	//primeiro personagem na linha até o alvo
	protected static Char alvoNaLinha( Hero hero, int alvo ){
		Ballistica b = new Ballistica( hero.pos, alvo, Ballistica.PROJECTILE );
		return Actor.findChar( b.collisionPos );
	}

	protected static boolean inimigo( Hero hero, Char ch ){
		return ch != null && ch != hero && ch.alignment != hero.alignment && ch.isAlive();
	}

	//animação de "usar" sem disparar a ação pendente do herói (abrir porta, baú...)
	protected static void animarUso( final Hero hero ){
		hero.sprite.operate( hero.pos, new Callback() {
			@Override
			public void call() {
				hero.sprite.idle();
			}
		} );
	}

	protected static void gastarTurno( Hero hero ){
		hero.spendAndNext( Actor.TICK );
	}

	private static final String RECARGA = "recarga";
	private static final String BARRA = "barra";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( RECARGA, recarga );
		bundle.put( BARRA, barra );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		recarga = bundle.getFloat( RECARGA );
		barra = bundle.getInt( BARRA );
	}
}
