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

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Integracao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.BesouroCouraca;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.CaoDeEsgoto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.CorvoDeForja;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.SalamandraDeForja;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.LagartoCarcereiro;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.Sanguessuga;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Amostra de tecido de um bicho vivo. Na Cuba de Enxerto vira um enxerto no corpo do herói.
public class Amostra extends Item {

	public static final float CHANCE = 0.10f;
	public static final float CHANCE_BICHO_NOVO = 0.15f;
	//amostra de chefe brilha dourado
	private static final ItemSprite.Glowing BRILHO_RARO = new ItemSprite.Glowing( 0xFFCC44, 1.5f );

	{
		image = ItemSpriteSheet.AMOSTRA;
		stackable = true;
	}

	public Class<? extends Enxerto> enxerto;

	public Amostra(){
		this( RaboDeRato.class );
	}

	public Amostra( Class<? extends Enxerto> enxerto ){
		this.enxerto = enxerto;
	}

	public Enxerto exemplo(){
		return Enxerto.exemplo( enxerto );
	}

	@Override
	public boolean isSimilar( Item item ) {
		return item instanceof Amostra && ((Amostra) item).enxerto == enxerto;
	}

	@Override
	public String name() {
		return Messages.get( this, exemplo().raro() ? "name_rara" : "name", exemplo().nomeDoBicho() );
	}

	@Override
	public String desc() {
		Enxerto e = exemplo();
		String d = Messages.get( this, "desc", e.name(), e.parte().nome() );
		if (e.raro()) {
			d += "\n\n" + Messages.get( this, "desc_rara", e.cargaPorNivel() );
		}
		return d
				+ "\n\n" + e.vantagem( 1 )
				+ "\n\n" + Messages.get( Enxerto.class, "instinto", e.instinto( 1 ) );
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return exemplo().raro() ? BRILHO_RARO : null;
	}

	//pegar a amostra registra o tecido do bicho na Câmara de Enxerto do Abrigo
	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		if (super.doPickUp( hero, pos )) {
			CamaraDeEnxerto.registrar( enxerto, true );
			Moradores.evento( Moradores.Evento.AMOSTRA );
			return true;
		}
		return false;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 10 * quantity;
	}

	private static final String ENXERTO = "enxerto";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ENXERTO, enxerto );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		Class c = bundle.getClass( ENXERTO );
		if (c != null && Enxerto.class.isAssignableFrom( c )) {
			enxerto = c;
		}
	}

	//quando um bicho vivo morre, às vezes deixa uma amostra
	public static void talvezSoltar( Mob mob ){
		//mesma regra do espólio do Shattered: bicho que vale experiência e herói não muito acima dele
		if (!Integracao.deixaEspolio( mob )) return;
		Class<? extends Enxerto> e = Enxerto.doBicho( mob.getClass() );
		//tecido de chefe não cai ao acaso: QuimerasDosChefes solta sempre, na morte dele
		if (e == null || Enxerto.exemplo( e ).raro()) return;
		float chance = bichoNovo( mob ) ? CHANCE_BICHO_NOVO : CHANCE;
		if (Random.Float() < chance) {
			Dungeon.level.drop( new Amostra( e ), mob.pos ).sprite.drop();
		}
	}

	//os bichos criados pelo Pixel Qudgeon soltam amostra com mais frequência
	private static boolean bichoNovo( Mob mob ){
		return mob instanceof CaoDeEsgoto || mob instanceof LagartoCarcereiro || mob instanceof Sanguessuga
				|| mob instanceof BesouroCouraca || mob instanceof CorvoDeForja || mob instanceof SalamandraDeForja;
	}
}
