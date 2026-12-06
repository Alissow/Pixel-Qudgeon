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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens;

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Integracao;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.SonsQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mods.Mods;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.Oficina;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.WndModificar;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Sucata: peças, molas e fios. Com ela se montam mods em armas (corpo a corpo e de arremesso), varinhas e armaduras.
//Vem do chão dos andares, de inimigos (muito dos robôs) e de desmontar armas e armaduras.
public class Sucata extends Item {

	public static final String AC_MODIFICAR = "MODIFICAR";
	public static final String AC_DESMONTAR = "DESMONTAR";
	public static final String AC_MONTAR = "MONTAR";

	public static final float CHANCE_INIMIGO = 0.10f;

	{
		image = ItemSpriteSheet.SUCATA;
		stackable = true;
		defaultAction = AC_MODIFICAR;
		bones = false;
	}

	public Sucata(){
		this( 1 );
	}

	public Sucata( int quantidade ){
		quantity = quantidade;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_MODIFICAR );
		actions.add( AC_DESMONTAR );
		actions.add( AC_MONTAR );
		return actions;
	}

	@Override
	public void execute( final Hero hero, String action ) {
		super.execute( hero, action );

		if (action.equals( AC_MODIFICAR )) {
			GameScene.selectItem( new WndBag.ItemSelector() {
				@Override
				public String textPrompt() {
					return Messages.get( Sucata.class, "prompt_modificar" );
				}

				@Override
				public boolean itemSelectable( Item item ) {
					return Mods.aceita( item );
				}

				@Override
				public void onSelect( Item item ) {
					if (item != null && Mods.aceita( item )) {
						WndModificar.abrir( item );
					}
				}
			} );

		} else if (action.equals( AC_DESMONTAR )) {
			GameScene.selectItem( new WndBag.ItemSelector() {
				@Override
				public String textPrompt() {
					return Messages.get( Sucata.class, "prompt_desmontar" );
				}

				@Override
				public boolean itemSelectable( Item item ) {
					return rende( item ) > 0 && !item.isEquipped( hero );
				}

				@Override
				public void onSelect( Item item ) {
					if (item != null) desmontar( hero, item );
				}
			} );

		} else if (action.equals( AC_MONTAR )) {
			//robôs e drones companheiros: qudgeon/robos
			Oficina.abrir( hero );
		}
	}

	//quanta sucata um item rende ao ser desmontado (0 = não pode). Os mods montados devolvem metade do preço.
	public static int rende( Item item ){
		if (item == null || item.unique) return 0;
		int nivel = Math.max( 0, item.level() );
		if (item instanceof MeleeWeapon) {
			MeleeWeapon w = (MeleeWeapon) item;
			return w.tier + nivel + (encantada( w ) ? 2 : 0) + Mods.reembolso( w );
		}
		if (item instanceof MissileWeapon && Mods.aceita( item )) {
			//um jogo completo de armas de arremesso rende como uma arma do mesmo tier
			MissileWeapon w = (MissileWeapon) item;
			int base = w.tier + nivel + (encantada( w ) ? 2 : 0);
			return Math.max( 1, Math.round( base * w.quantity() / (float) w.defaultQuantity() ) )
					+ Mods.reembolso( w );
		}
		if (item instanceof Armor) {
			Armor a = (Armor) item;
			return a.tier + nivel + (a.glyph != null && !a.glyph.curse() ? 2 : 0) + Mods.reembolso( a );
		}
		return 0;
	}

	//maldição também fica no campo do encantamento, mas não rende peças boas
	private static boolean encantada( Weapon w ){
		return w.enchantment != null && !w.enchantment.curse();
	}

	public static void desmontar( Hero hero, Item item ){
		int n = rende( item );
		if (n <= 0) return;
		item.detachAll( hero.belongings.backpack );
		Sucata s = new Sucata( n );
		if (!s.collect()) {
			Dungeon.level.drop( s, hero.pos ).sprite.drop();
		}
		hero.sprite.operate( hero.pos );
		hero.spend( 1f );
		hero.busy();
		hero.sprite.centerEmitter().burst( SparkParticle.FACTORY, 12 );
		CellEmitter.get( hero.pos ).burst( Speck.factory( Speck.WOOL ), 3 );
		Sample.INSTANCE.play( SonsQudgeon.SUCATA );
		GLog.p( Messages.get( Sucata.class, "desmontou", item.name(), n ) );
		updateQuickslot();
	}

	//inimigos às vezes deixam sucata; robôs e golens sempre.
	//Segue a regra do espólio do Shattered: nada de bicho sem experiência nem de herói muito acima dele.
	public static void talvezSoltar( Mob mob ){
		if (!Integracao.deixaEspolio( mob ) && !(mob instanceof DM300)) return;
		int qtd = 0;
		if (mob instanceof DM100 || mob instanceof DM200 || mob instanceof Golem) {
			qtd = Random.NormalIntRange( 2, 4 );
		} else if (mob instanceof DM300) {
			qtd = 10;
		} else if (mob.EXP > 0 && Dungeon.hero.lvl <= mob.maxLvl && Random.Float() < CHANCE_INIMIGO) {
			qtd = Random.IntRange( 1, 2 );
		}
		if (qtd > 0) {
			Dungeon.level.drop( new Sucata( qtd ), mob.pos ).sprite.drop();
		}
	}

	//pilha encontrada no chão de um andar
	public static Sucata pilha(){
		return new Sucata( Random.NormalIntRange( 2, 4 ) + Dungeon.depth / 5 );
	}

	//juntar sucata na mochila pode cumprir a missão de Tia Rebite
	@Override
	public boolean collect( Bag container ) {
		if (super.collect( container )) {
			Moradores.verificar();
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

	//3 de ouro cada: na loja (5x o valor, mais caro em andares fundos) um monte de 4 sai por volta de uma ração
	@Override
	public int value() {
		return 3 * quantity;
	}

	//na panela de alquimia, cada peça vale 1 de energia
	@Override
	public int energyVal() {
		return quantity;
	}
}
