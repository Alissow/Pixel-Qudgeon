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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.SalamandraDeForja;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Couro de Salamandra: o fogo quase não pega no herói (no nível 3, nem pega) e os golpes dele incendeiam.
//Mas o couro de brasa não aguenta água: molhado, o herói fica fraco.
public class CouroDeSalamandra extends Enxerto {

	//turnos de fraqueza depois de sair da água (multiplicados pelo estado do corpo)
	public static final int SECAR = 2;

	private boolean molhado = false;

	@Override
	public Mutacao.Parte parte() {
		return Mutacao.Parte.PELE;
	}

	@Override
	public Class<? extends Mob> bicho() {
		return SalamandraDeForja.class;
	}

	@Override
	public int icone() {
		return IconesQudgeon.COURO_DE_SALAMANDRA;
	}

	@Override
	public String pele() {
		return "salamandra";
	}

	//dano de queimadura que o couro segura (no nível 3 o herói não pega fogo)
	public static float protecao( int nivel ){
		return nivel >= 3 ? 1f : 0.25f + 0.25f * nivel;
	}

	public static float chanceIncendiar( int nivel ){
		return 0.05f + 0.05f * nivel;
	}

	@Override
	protected Object[] argsVantagem( int nivel ) {
		return new Object[]{ Math.round( protecao( nivel ) * 100 ), Math.round( chanceIncendiar( nivel ) * 100 ) };
	}

	@Override
	public String vantagem( int nivel ) {
		if (nivel >= 3) {
			return Messages.get( this, "vantagem_imune", Math.round( chanceIncendiar( nivel ) * 100 ) );
		}
		return super.vantagem( nivel );
	}

	@Override
	protected Object[] argsInstinto( int nivel ) {
		return new Object[]{ SECAR };
	}

	private void atualizarImunidade(){
		if (nivel >= 3) immunities.add( Burning.class );
		else immunities.remove( Burning.class );
	}

	@Override
	protected void aoMudar( Hero hero ) {
		atualizarImunidade();
		Burning b = hero.buff( Burning.class );
		if (nivel >= 3 && b != null) b.detach();
	}

	//multiplica o dano de queimadura (Char.resist)
	public static float resistencia( Char ch, Class efeito ){
		int n = nivel( ch, CouroDeSalamandra.class );
		if (n == 0 || !Burning.class.isAssignableFrom( efeito )) return 1f;
		return 1f - protecao( n );
	}

	//golpe corpo a corpo que acertou (Hero.attackProc)
	public static int atacou( Hero hero, Char alvo, int dano ){
		int n = nivel( hero, CouroDeSalamandra.class );
		if (n == 0 || alvo == null || !alvo.isAlive()) return dano;
		if (!Dungeon.level.adjacent( hero.pos, alvo.pos )) return dano;
		if (Random.Float() < chanceIncendiar( n )) {
			Buff.affect( alvo, Burning.class ).reignite( alvo );
		}
		return dano;
	}

	@Override
	public boolean act() {
		if (target instanceof Hero && target.isAlive() && Dungeon.level != null) {
			Hero hero = (Hero) target;
			boolean agua = !hero.flying && Dungeon.level.water[hero.pos];
			if (agua) {
				Buff.prolong( hero, Weakness.class, Math.round( SECAR * estado( hero ).fator ) );
				if (!molhado) GLog.w( Messages.get( this, "molhou" ) );
			}
			molhado = agua;
		}
		spend( TICK );
		return true;
	}

	private static final String MOLHADO = "molhado";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( MOLHADO, molhado );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		molhado = bundle.getBoolean( MOLHADO );
		atualizarImunidade();
	}
}
