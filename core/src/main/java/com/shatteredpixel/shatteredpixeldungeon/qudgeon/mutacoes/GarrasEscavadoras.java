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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;

//Garras Escavadoras (passiva): unhas largas e duras como pá. Cava paredes sem ferramenta
//(Escavacao.forca), mais rápido a cada nível. Custo: dedos rombudos, -15% de precisão com armas de arremesso.
public class GarrasEscavadoras extends Mutacao {

	public static final float PRECISAO_ARREMESSO = 0.85f;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.BRACOS; }
	@Override public int icone() { return IconesQudgeon.GARRAS_ESCAVADORAS; }

	//dano por golpe na parede, antes do bônus de força
	public static int forca( int nivel ){
		return 4 + 2 * nivel;
	}

	@Override
	protected Object[] argsBeneficio( int nivel ) {
		return new Object[]{ forca( nivel ) };
	}

	public static float precisao( Hero hero ){
		if (!tem( hero, GarrasEscavadoras.class )) return 1f;
		return hero.belongings.attackingWeapon() instanceof MissileWeapon ? PRECISAO_ARREMESSO : 1f;
	}
}
