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


package com.shatteredpixel.shatteredpixeldungeon.qudgeon.corpo;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Berry;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DarkGold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Amostra;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.FragmentoDeMemoria;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Picareta;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.SeivaMutagenica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.Sucata;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.Anomalia;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.AnomaliasDoAndar;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.NucleoDeRobo;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

//Peso e carga, como no Qud: cada item pesa (em kg) e a força diz quanto a cópia carrega sem sofrer.
//Passar do limite nunca impede de pegar nada; só deixa a cópia lenta, desajeitada e faminta.
//Os efeitos entram pelos ganchos de velocidade, evasão e fome. O buff Carga só mostra o ícone.
//Números (pesos e limites) são palpites de Claude, para ajustar com o histórico das partidas.
public class Carga extends Buff {

	//capacidade = BASE + POR_FORCA * força
	public static final float BASE = 25f;
	public static final float POR_FORCA = 2f;
	//acima de 100% da capacidade: sobrecarregado; acima de 150%: esmagado
	public static final float LIMITE_ESMAGADO = 1.5f;

	{
		//NEUTRAL: buff permanente; NEGATIVE seria apagado por limpeza (poção, Clérigo, Monge)
		type = buffType.NEUTRAL;
		announced = false;
	}

	// ---- pesos ----

	//peso de uma unidade do item, em kg
	public static float pesoUnitario( Item it ){
		if (it instanceof Gold || it instanceof Key || it instanceof FragmentoDeMemoria) return 0f;
		if (it instanceof Picareta || it instanceof Pickaxe) return 4f;
		if (it instanceof MagesStaff) return 2f;
		if (it instanceof SpiritBow) return 1.5f;
		if (it instanceof MeleeWeapon) {
			switch (((MeleeWeapon) it).tier) {
				case 1: return 1.5f;
				case 2: return 2.5f;
				case 3: return 4f;
				case 4: return 6f;
				default: return 8f;
			}
		}
		if (it instanceof Dart) return 0.1f;
		if (it instanceof MissileWeapon) {
			switch (((MissileWeapon) it).tier) {
				case 1: return 0.2f;
				case 2: return 0.4f;
				case 3: return 0.8f;
				case 4: return 1.2f;
				default: return 2f;
			}
		}
		if (it instanceof ClassArmor) return 8f;
		if (it instanceof Armor) {
			switch (((Armor) it).tier) {
				case 1: return 3f;
				case 2: return 6f;
				case 3: return 10f;
				case 4: return 14f;
				default: return 18f;
			}
		}
		if (it instanceof Bag) return 0.5f;
		if (it instanceof Potion) return 0.4f;
		if (it instanceof Scroll) return 0.1f;
		if (it instanceof Spell) return 0.2f;
		if (it instanceof Runestone) return 0.2f;
		if (it instanceof Plant.Seed) return 0.02f;
		if (it instanceof Wand) return 0.5f;
		if (it instanceof Ring) return 0.05f;
		if (it instanceof Artifact) return 1f;
		if (it instanceof Trinket) return 0.3f;
		if (it instanceof Bomb) return 1.2f;
		if (it instanceof Berry) return 0.1f;
		if (it instanceof SmallRation) return 0.3f;
		if (it instanceof Pasty) return 0.4f;
		if (it instanceof Food) return 0.6f;
		if (it instanceof Dewdrop) return 0.05f;
		if (it instanceof Waterskin) return 1f;
		if (it instanceof Honeypot) return 1f;
		if (it instanceof Torch) return 0.5f;
		if (it instanceof Ankh) return 0.5f;
		if (it instanceof DarkGold) return 0.3f;
		if (it instanceof Sucata) return 0.5f;
		if (it instanceof Amostra || it instanceof SeivaMutagenica) return 0.3f;
		if (it instanceof NucleoDeRobo) return 2f;
		if (it instanceof Atadura) return 0.1f;
		return 0.5f;
	}

	public static float peso( Item it ){
		return pesoUnitario( it ) * Math.max( 1, it.quantity() );
	}

	public static float total( Hero hero ){
		float soma = 0;
		for (Item it : hero.belongings) {
			soma += peso( it );
		}
		return soma;
	}

	public static float capacidade( Hero hero ){
		float c = BASE + POR_FORCA * hero.STR();
		if (AnomaliasDoAndar.tem( Anomalia.GRAVIDADE_PESADA )) c *= 0.75f;
		if (AnomaliasDoAndar.tem( Anomalia.GRAVIDADE_LEVE )) c *= 1.4f;
		return c;
	}

	//0 normal, 1 sobrecarregado, 2 esmagado
	public static int estado( Char ch ){
		if (!(ch instanceof Hero)) return 0;
		Hero hero = (Hero) ch;
		float r = total( hero ) / capacidade( hero );
		if (r > LIMITE_ESMAGADO) return 2;
		if (r > 1f) return 1;
		return 0;
	}

	// ---- efeitos (ganchos) ----

	public static float velocidade( Char ch ){
		switch (estado( ch )) {
			case 1: return 0.8f;
			case 2: return 0.5f;
			default: return 1f;
		}
	}

	public static float evasao( Char ch ){
		float f;
		switch (estado( ch )) {
			case 1: f = 0.85f; break;
			case 2: f = 0.6f; break;
			default: f = 1f;
		}
		if (AnomaliasDoAndar.tem( Anomalia.GRAVIDADE_LEVE )) f *= 1.1f;
		return f;
	}

	public static float fome( Char ch ){
		switch (estado( ch )) {
			case 1: return 1.2f;
			case 2: return 1.5f;
			default: return 1f;
		}
	}

	//"12,5/45 kg", para a mochila
	public static String texto( Hero hero ){
		return Messages.get( Carga.class, "kg", formatar( total( hero ) ), formatar( capacidade( hero ) ) );
	}

	public static String formatar( float kg ){
		int dec = Math.round( kg * 10 );
		if (dec % 10 == 0) return Integer.toString( dec / 10 );
		return (dec / 10) + "," + (dec % 10);
	}

	// ---- o ícone ----

	@Override
	public boolean act() {
		spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		return estado( target ) == 0 ? BuffIndicator.NONE : BuffIndicator.WEAKNESS;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( estado( target ) == 2 ? 0xFF5030 : 0xC8A060 );
	}

	@Override
	public String name() {
		return Messages.get( this, estado( target ) == 2 ? "name_esmagado" : "name" );
	}

	@Override
	public String desc() {
		Hero hero = (Hero) target;
		return Messages.get( this, estado( target ) == 2 ? "desc_esmagado" : "desc",
				formatar( total( hero ) ), formatar( capacidade( hero ) ) );
	}
}
