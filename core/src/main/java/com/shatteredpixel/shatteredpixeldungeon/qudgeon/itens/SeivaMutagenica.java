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

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Seiva Mutagênica: beber dá uma mutação que o corpo ainda não tem.
//Deixa escolher entre duas (três com a Estufa de Seiva no nível 2 ou mais),
//e às vezes oferece também um defeito, que dá Pontos de Mutação.
public class SeivaMutagenica extends Item {

	public static final String AC_BEBER = "BEBER";

	private static final float TEMPO_PARA_BEBER = 1f;

	{
		image = ItemSpriteSheet.SEIVA;
		stackable = true;
		defaultAction = AC_BEBER;
		bones = true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_BEBER );
		return actions;
	}

	@Override
	public void execute( final Hero hero, String action ) {
		super.execute( hero, action );

		if (action.equals( AC_BEBER )) {
			beber( hero );
		}
	}

	//chance de a seiva também oferecer um defeito, que dá Pontos de Mutação a quem aceitar
	public static final float CHANCE_DEFEITO = 0.35f;

	private void beber( final Hero hero ){
		final ArrayList<Class<? extends Mutacao>> opcoes = Mutacao.sortear( hero, Abrigo.escolhasDaSeiva() );
		if (Random.Float() < CHANCE_DEFEITO || opcoes.isEmpty()) {
			Class<? extends Mutacao> defeito = Mutacao.sortearDefeito( hero );
			if (defeito != null) opcoes.add( defeito );
		}
		if (opcoes.isEmpty()) {
			GLog.w( Messages.get( this, "sem_efeito" ) );
			return;
		}

		detach( hero.belongings.backpack );
		Moradores.evento( Moradores.Evento.SEIVA );
		hero.spend( TEMPO_PARA_BEBER );
		hero.busy();
		hero.sprite.operate( hero.pos );
		Sample.INSTANCE.play( Assets.Sounds.DRINK );

		if (opcoes.size() == 1) {
			Mutacao.ganhar( hero, opcoes.get( 0 ) );
			return;
		}

		String[] nomes = new String[opcoes.size()];
		StringBuilder texto = new StringBuilder( Messages.get( this, "escolha" ) );
		for (int i = 0; i < opcoes.size(); i++) {
			Mutacao m = Mutacao.exemplo( opcoes.get( i ) );
			if (m.tipo() == Mutacao.Tipo.DEFEITO) {
				nomes[i] = Messages.get( this, "opcao_defeito", m.name(), Mutacao.PONTOS_DO_DEFEITO );
			} else {
				nomes[i] = m.name();
			}
			texto.append( "\n\n_" ).append( m.name() ).append( "_ (" ).append( m.tipo().nome() );
			if (m.ativa()) texto.append( ", " ).append( Messages.get( this, "poder" ) );
			texto.append( "): " ).append( Mutacao.resumo( opcoes.get( i ) ) );
		}

		GameScene.show( new WndOptions( new ItemSprite( this ), Messages.titleCase( name() ), texto.toString(), nomes ) {
			@Override
			protected void onSelect( int index ) {
				Mutacao.ganhar( hero, opcoes.get( index ) );
			}

			@Override
			protected boolean hasIcon( int index ) {
				return true;
			}

			@Override
			protected Image getIcon( int index ) {
				return Mutacao.icone( opcoes.get( index ) );
			}

			@Override
			public void onBackPressed() {
				//a seiva já foi bebida: a escolha é obrigatória
			}
		} );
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
		return 30 * quantity;
	}
}
