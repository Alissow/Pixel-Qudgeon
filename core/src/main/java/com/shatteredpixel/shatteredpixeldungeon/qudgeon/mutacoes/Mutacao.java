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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PoisonParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

//Uma mutação é um buff permanente do corpo da cópia: sempre traz um benefício e um custo.
//Os efeitos ficam nos pontos do jogo que cada uma altera (Hero, Level, Regeneration, Hunger...),
//que só perguntam se o herói tem a mutação.
public abstract class Mutacao extends Buff {

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	//todas as mutações que existem nesta versão, na ordem em que aparecem nas listas
	public static final ArrayList<Class<? extends Mutacao>> TODAS = new ArrayList<>(Arrays.asList(
			PeleDeCasca.class,
			OlhosDeBrasa.class,
			Fotossintese.class,
			MembranaDeEco.class
	));

	@Override
	public String desc() {
		return descricao( getClass() );
	}

	public static String nome( Class<? extends Mutacao> mutacao ){
		return Messages.get( mutacao, "name" );
	}

	public static String descricao( Class<? extends Mutacao> mutacao ){
		return Messages.get( mutacao, "beneficio" ) + "\n\n"
				+ Messages.get( Mutacao.class, "custo", Messages.get( mutacao, "custo" ) );
	}

	public static Image icone( Class<? extends Mutacao> mutacao ){
		Mutacao m = Reflection.newInstance( mutacao );
		return new BuffIcon( m, true );
	}

	public static ArrayList<Class<? extends Mutacao>> doCorpo( Char ch ){
		ArrayList<Class<? extends Mutacao>> result = new ArrayList<>();
		for (Class<? extends Mutacao> m : TODAS) {
			if (ch.buff( m ) != null) result.add( m );
		}
		return result;
	}

	public static ArrayList<Class<? extends Mutacao>> disponiveis( Char ch ){
		ArrayList<Class<? extends Mutacao>> result = new ArrayList<>( TODAS );
		result.removeAll( doCorpo( ch ) );
		return result;
	}

	//até n mutações que o personagem ainda não tem, em ordem aleatória
	public static ArrayList<Class<? extends Mutacao>> sortear( Char ch, int n ){
		ArrayList<Class<? extends Mutacao>> opcoes = disponiveis( ch );
		ArrayList<Class<? extends Mutacao>> result = new ArrayList<>();
		while (!opcoes.isEmpty() && result.size() < n) {
			result.add( opcoes.remove( Random.Int( opcoes.size() ) ) );
		}
		return result;
	}

	//dá a mutação ao herói durante a run, com efeito visual e mensagem
	public static void ganhar( Hero hero, Class<? extends Mutacao> mutacao ){
		if (hero.buff( mutacao ) != null) return;

		Buff.affect( hero, mutacao );

		if (hero.sprite != null) {
			hero.sprite.emitter().burst( PoisonParticle.SPLASH, 12 );
		}
		Sample.INSTANCE.play( Assets.Sounds.DRINK, 1f, 0.8f );
		GLog.p( Messages.get( Mutacao.class, "ganhou", nome( mutacao ) ) );

		//Olhos de Brasa e Membrana de Eco mudam o que o herói enxerga na hora
		if (hero == Dungeon.hero && Dungeon.level != null) {
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	public static boolean tem( Char ch, Class<? extends Mutacao> mutacao ){
		return ch != null && ch.buff( mutacao ) != null;
	}
}
