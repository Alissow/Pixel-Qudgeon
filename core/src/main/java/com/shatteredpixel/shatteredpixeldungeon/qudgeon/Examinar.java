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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Identification;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.Oficina;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

//Examinar com sucata: quem mexe com peças entende o que tem na mão. Abrir, medir e testar uma arma
//ou armadura desconhecida com algumas peças de sucata revela o nível, o encantamento e a maldição,
//sem precisar de pergaminho nem de vestir para ver. Como o "tinker" do Qud, a sucata vira conhecimento,
//e compete com os mods pelo mesmo estoque. Custa o tier do item (palpite de Claude).
//Varinhas e anéis são outra coisa: continuam com a identificação do Shattered.
public class Examinar {

	public static final float TEMPO = 1f;

	//sucata para examinar o item, ou 0 se ele não pode ser examinado assim
	public static int custo( Item item ){
		if (item instanceof MeleeWeapon) return Math.max( 1, ((MeleeWeapon) item).tier );
		if (item instanceof MissileWeapon) return Math.max( 1, ((MissileWeapon) item).tier );
		if (item instanceof Armor) return Math.max( 1, ((Armor) item).tier );
		return 0;
	}

	public static boolean disponivel( Hero hero, Item item ){
		int custo = custo( item );
		return custo > 0 && hero != null && hero.isAlive() && hero.ready
				&& !item.isIdentified() && hero.belongings.contains( item )
				&& Oficina.sucata( hero ) >= custo;
	}

	public static String nomeDoBotao( Item item ){
		return Messages.get( Examinar.class, "botao", custo( item ) );
	}

	public static void examinar( Hero hero, Item item ){
		if (!disponivel( hero, item )) return;
		if (!Oficina.pagar( hero, custo( item ) )) return;

		item.identify();
		Item.updateQuickslot();

		if (hero.sprite != null) {
			hero.sprite.operate( hero.pos );
			hero.sprite.centerEmitter().burst( SparkParticle.FACTORY, 10 );
			if (hero.sprite.parent != null) hero.sprite.parent.add( new Identification( hero.sprite.center().offset( 0, -16 ) ) );
		}
		Sample.INSTANCE.play( SonsQudgeon.FERRAMENTA );
		GLog.i( Messages.get( Examinar.class, "examinou", item.name() ) );
		hero.spendAndNext( TEMPO );
	}
}
