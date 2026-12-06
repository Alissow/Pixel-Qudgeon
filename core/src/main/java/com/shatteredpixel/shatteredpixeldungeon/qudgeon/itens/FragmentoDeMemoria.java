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

import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.SonsQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Fragmento de Memória: não vai para a mochila. Ao ser pego, soma na contagem da cópia,
//e o total volta para o Abrigo quando a cópia morre ou vence.
public class FragmentoDeMemoria extends Item {

	public static final int COR = 0x5FD6E0;

	{
		image = ItemSpriteSheet.FRAGMENTO;
		stackable = true;
	}

	public FragmentoDeMemoria() {
		this( 1 );
	}

	public FragmentoDeMemoria( int quantidade ) {
		this.quantity = quantidade;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		return new ArrayList<>();
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		Abrigo.Copia.fragmentos += quantity;
		//não passa pela mochila: marca no catálogo do diário aqui
		Catalog.setSeen( FragmentoDeMemoria.class );

		GameScene.pickUp( this, pos );
		hero.sprite.showStatus( COR, Messages.get( this, "status", quantity ) );
		GLog.p( Messages.get( this, "absorvido", Abrigo.Copia.fragmentos ) );
		Moradores.verificar();
		hero.spendAndNext( pickupDelay() );

		Sample.INSTANCE.play( SonsQudgeon.FRAGMENTO );

		return true;
	}

	//inimigos que ainda dão experiência às vezes soltam um fragmento ao morrer
	public static void talvezSoltar( Mob mob ){
		if (!Abrigo.Copia.temMeta()) return;
		if (mob.EXP <= 0 || Dungeon.hero == null || Dungeon.hero.lvl > mob.maxLvl) return;
		if (Random.Float() < Abrigo.CHANCE_FRAGMENTO) {
			Dungeon.level.drop( new FragmentoDeMemoria(), mob.pos ).sprite.drop();
		}
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing( COR, 1.5f );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}
