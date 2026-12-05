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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;

import java.util.ArrayList;

//Janelas da Cuba de Enxerto: escolher a amostra (ou arrancar um enxerto) e confirmar.
public class WndCuba {

	public static void mostrar( final CubaDeEnxerto cuba ){
		final Hero hero = Dungeon.hero;
		final ArrayList<Amostra> amostras = hero.belongings.getAllItems( Amostra.class );
		final ArrayList<Enxerto> enxertos = Enxerto.doCorpo( hero );

		StringBuilder texto = new StringBuilder( Messages.get( WndCuba.class, "texto" ) );
		texto.append( "\n\n" ).append( Messages.get( WndCuba.class, "carga",
				Enxerto.carga( hero ), Enxerto.estado( hero ).nome() ) );
		if (amostras.isEmpty()) {
			texto.append( "\n\n" ).append( Messages.get( WndCuba.class, "sem_amostras" ) );
		}

		final int nAmostras = amostras.size();
		final boolean podeArrancar = !enxertos.isEmpty();
		String[] opcoes = new String[nAmostras + (podeArrancar ? 1 : 0) + 1];
		for (int i = 0; i < nAmostras; i++) {
			Amostra a = amostras.get( i );
			//botões de opção têm altura fixa: só o nome cabe; a previsão aparece na confirmação
			opcoes[i] = a.exemplo().name() + " (" + a.quantity() + ")";
		}
		if (podeArrancar) opcoes[nAmostras] = Messages.get( WndCuba.class, "arrancar" );
		opcoes[opcoes.length - 1] = Messages.get( WndCuba.class, "sair" );

		GameScene.show( new WndOptions( IconesQudgeon.get( IconesQudgeon.CUBA ),
				Messages.get( CubaDeEnxerto.class, "name" ), texto.toString(), opcoes ) {

			@Override
			protected void onSelect( int index ) {
				if (index < nAmostras) {
					confirmar( cuba, amostras.get( index ) );
				} else if (podeArrancar && index == nAmostras) {
					escolherArrancar( cuba );
				}
			}

			@Override
			protected boolean enabled( int index ) {
				if (index < nAmostras) {
					return Enxerto.previsao( hero, amostras.get( index ).enxerto ) != Enxerto.Resultado.MAXIMO;
				}
				return true;
			}

			@Override
			protected boolean hasIcon( int index ) {
				return index < nAmostras;
			}

			@Override
			protected Image getIcon( int index ) {
				return Enxerto.icone( amostras.get( index ).enxerto );
			}

			@Override
			protected boolean hasInfo( int index ) {
				return index < nAmostras;
			}

			@Override
			protected void onInfo( int index ) {
				Enxerto e = amostras.get( index ).exemplo();
				GameScene.show( new WndTitledMessage( Enxerto.icone( e.getClass() ), e.name(), e.desc() ) );
			}
		} );
	}

	private static void confirmar( final CubaDeEnxerto cuba, final Amostra amostra ){
		final Hero hero = Dungeon.hero;
		final Class<? extends Enxerto> c = amostra.enxerto;
		Enxerto e = amostra.exemplo();

		//cada nível soma cargaPorNivel (2 no olho maligno e nos tecidos de chefe)
		int cargaDepois = Enxerto.carga( hero ) + e.cargaPorNivel();
		if (Enxerto.previsao( hero, c ) == Enxerto.Resultado.TROCA) {
			cargaDepois -= Enxerto.naParte( hero, e.parte() ).carga();
		}
		String texto = Enxerto.descreverPrevisao( hero, c ) + "\n\n" + e.vantagem( Enxerto.nivel( hero, c ) + 1 )
				+ "\n\n" + Messages.get( Enxerto.class, "instinto", e.instinto( Enxerto.nivel( hero, c ) + 1 ) )
				+ "\n\n" + Messages.get( WndCuba.class, "carga_depois", cargaDepois,
						Enxerto.Estado.de( cargaDepois ).nome() );

		GameScene.show( new WndOptions( Enxerto.icone( c ), e.name(), texto,
				Messages.get( WndCuba.class, "enxertar" ), Messages.get( WndCuba.class, "voltar" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) {
					amostra.detach( hero.belongings.backpack );
					cuba.usar();
					Enxerto.enxertar( hero, c );
					hero.spendAndNext( Actor.TICK );
				} else {
					mostrar( cuba );
				}
			}
		} );
	}

	private static void escolherArrancar( final CubaDeEnxerto cuba ){
		final Hero hero = Dungeon.hero;
		final ArrayList<Enxerto> enxertos = Enxerto.doCorpo( hero );
		String[] opcoes = new String[enxertos.size() + 1];
		for (int i = 0; i < enxertos.size(); i++) {
			opcoes[i] = enxertos.get( i ).name() + " - " + enxertos.get( i ).parte().nome();
		}
		opcoes[enxertos.size()] = Messages.get( WndCuba.class, "voltar" );

		GameScene.show( new WndOptions( IconesQudgeon.get( IconesQudgeon.ENXERTO ),
				Messages.get( WndCuba.class, "arrancar" ),
				Messages.get( WndCuba.class, "arrancar_texto", Math.max( 1, hero.HT / 4 ) ), opcoes ) {
			@Override
			protected void onSelect( int index ) {
				if (index < enxertos.size()) {
					cuba.usar();
					Enxerto.arrancar( hero, enxertos.get( index ) );
					hero.spendAndNext( Actor.TICK );
				} else {
					mostrar( cuba );
				}
			}

			@Override
			protected boolean hasIcon( int index ) {
				return index < enxertos.size();
			}

			@Override
			protected Image getIcon( int index ) {
				return IconesQudgeon.get( enxertos.get( index ).icone() );
			}
		} );
	}
}
