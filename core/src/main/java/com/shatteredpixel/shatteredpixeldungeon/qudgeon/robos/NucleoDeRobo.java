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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//Núcleo do robô: a mente do companheiro, ligada por rádio ao chassi. Fica na mochila e guarda
//o modelo e os módulos. Dá ordens ao robô (pode ir na barra rápida), abre a oficina e, se o
//chassi for destruído, remonta o robô pela metade do preço.
public class NucleoDeRobo extends Item {

	public static final String AC_COMANDAR = "COMANDAR";
	public static final String AC_OFICINA  = "OFICINA";
	public static final String AC_REMONTAR = "REMONTAR";

	{
		image = ItemSpriteSheet.NUCLEO_ROBO;
		unique = true;
		bones = false;
		stackable = false;
		defaultAction = AC_COMANDAR;
	}

	public Chassi chassi = Chassi.FAISCA;
	public ArrayList<ModuloRobo> modulos = new ArrayList<>();

	public NucleoDeRobo(){
		super();
	}

	public NucleoDeRobo( Chassi chassi ){
		super();
		this.chassi = chassi;
	}

	public int encaixes(){
		return chassi.encaixes;
	}

	public boolean podeInstalar( ModuloRobo m ){
		return !modulos.contains( m ) && modulos.size() < encaixes();
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		//não se larga nem se joga a mente do robô
		actions.remove( AC_DROP );
		actions.remove( AC_THROW );
		if (Robo.ativo() != null) {
			actions.add( AC_COMANDAR );
		} else {
			actions.add( AC_REMONTAR );
		}
		actions.add( AC_OFICINA );
		return actions;
	}

	@Override
	public String defaultAction() {
		return Robo.ativo() != null ? AC_COMANDAR : AC_REMONTAR;
	}

	@Override
	public String actionName( String action, Hero hero ) {
		if (action.equals( AC_REMONTAR )) {
			return Messages.get( this, "ac_remontar", chassi.custoRemontar() );
		}
		return super.actionName( action, hero );
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );

		if (action.equals( AC_COMANDAR )) {
			if (Robo.ativo() == null) {
				GLog.w( Messages.get( this, "sem_robo" ) );
				return;
			}
			GameScene.selectCell( comandante );

		} else if (action.equals( AC_REMONTAR )) {
			Oficina.remontar( hero, this );

		} else if (action.equals( AC_OFICINA )) {
			GameScene.show( new WndRobo( this ) );
		}
	}

	private static final CellSelector.Listener comandante = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			if (cell == null) return;
			Robo r = Robo.ativo();
			if (r != null) r.directTocell( cell );
		}

		@Override
		public String prompt() {
			return Messages.get( NucleoDeRobo.class, "prompt_comandar" );
		}
	};

	@Override
	public String name() {
		return Messages.get( this, "name", chassi.nome() );
	}

	@Override
	public String desc() {
		StringBuilder sb = new StringBuilder( Messages.get( this, "desc", chassi.nome() ) );
		Robo r = Robo.ativo();
		sb.append( "\n\n" );
		if (r != null) {
			sb.append( Messages.get( this, "ativo", r.HP, r.HT ) );
		} else {
			sb.append( Messages.get( this, "destruido", chassi.custoRemontar() ) );
		}
		sb.append( "\n\n" ).append( Messages.get( this, "encaixes", modulos.size(), encaixes() ) );
		for (ModuloRobo m : modulos) {
			sb.append( "\n_" ).append( m.nome() ).append( ":_ " ).append( m.desc() );
		}
		return sb.toString();
	}

	@Override
	public String status() {
		Robo r = Robo.ativo();
		if (r == null) return "0%";
		return (r.HP * 100 / Math.max( 1, r.HT )) + "%";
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
		return 0;
	}

	private static final String CHASSI  = "chassi";
	private static final String MODULOS = "modulos";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CHASSI, chassi.name() );
		String[] nomes = new String[modulos.size()];
		for (int i = 0; i < nomes.length; i++) nomes[i] = modulos.get( i ).name();
		bundle.put( MODULOS, nomes );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		try {
			chassi = Chassi.valueOf( bundle.getString( CHASSI ) );
		} catch (IllegalArgumentException e) {
			chassi = Chassi.FAISCA;
		}
		modulos.clear();
		if (bundle.contains( MODULOS )) {
			for (String nome : bundle.getStringArray( MODULOS )) {
				ModuloRobo m = ModuloRobo.porNome( nome );
				if (m != null && !modulos.contains( m )) modulos.add( m );
			}
		}
	}
}
