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

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.SeivaMutagenica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Image;

import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.MutacaoIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

//Pontos de Mutação da cópia: 1 a cada nível que o herói sobe, 3 por defeito aceito.
//Gastos para evoluir mutações. Não voltam para o Abrigo.
public class PontosDeMutacao extends Buff {

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	public int pontos = 0;

	public static int pontos( Char ch ){
		PontosDeMutacao p = ch.buff( PontosDeMutacao.class );
		return p == null ? 0 : p.pontos;
	}

	public static void ganhar( Hero hero, int n ){
		Buff.affect( hero, PontosDeMutacao.class ).pontos += n;
		MutacaoIndicator.atualizar();
	}

	public static void gastar( Hero hero, int n ){
		PontosDeMutacao p = Buff.affect( hero, PontosDeMutacao.class );
		p.pontos = Math.max( 0, p.pontos - n );
		MutacaoIndicator.atualizar();
	}

	// ---- despertar uma mutação nova ----

	//Como no Qud: além de evoluir as mutações que já tem, a cópia pode gastar pontos para
	//despertar uma mutação nova, escolhida entre três que o corpo ainda não tem.
	//Assim os níveis do herói alimentam o genoma mesmo sem achar Seiva. Número de Claude, palpite.
	public static final int CUSTO_DESPERTAR = 4;
	public static final int OPCOES_DESPERTAR = 3;

	public static boolean podeDespertar( Hero hero ){
		return pontos( hero ) >= CUSTO_DESPERTAR && !Mutacao.disponiveis( hero ).isEmpty();
	}

	//mostra as opções; os pontos só saem quando o jogador escolhe uma (voltar não gasta nada)
	public static void despertar( final Hero hero ){
		if (!podeDespertar( hero )) return;
		final ArrayList<Class<? extends Mutacao>> opcoes = Mutacao.sortear( hero, OPCOES_DESPERTAR );
		String[] nomes = new String[opcoes.size()];
		StringBuilder texto = new StringBuilder( Messages.get( PontosDeMutacao.class, "despertar_texto", CUSTO_DESPERTAR ) );
		for (int i = 0; i < opcoes.size(); i++) {
			Mutacao m = Mutacao.exemplo( opcoes.get( i ) );
			nomes[i] = m.name();
			texto.append( "\n\n_" ).append( m.name() ).append( "_ (" ).append( m.tipo().nome() );
			if (m.ativa()) texto.append( ", " ).append( Messages.get( SeivaMutagenica.class, "poder" ) );
			texto.append( "): " ).append( Mutacao.resumo( opcoes.get( i ) ) );
		}
		GameScene.show( new WndOptions( new ItemSprite( ItemSpriteSheet.GENOMA ),
				Messages.get( PontosDeMutacao.class, "despertar_titulo" ), texto.toString(), nomes ) {
			@Override
			protected void onSelect( int index ) {
				if (!podeDespertar( hero ) || hero.buff( opcoes.get( index ) ) != null) return;
				gastar( hero, CUSTO_DESPERTAR );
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
		} );
	}

	//chamado quando o herói sobe de nível
	public static void subiuDeNivel( Hero hero ){
		ganhar( hero, 1 );
		GLog.p( Messages.get( PontosDeMutacao.class, "ganhou", pontos( hero ) ) );
	}

	private static final String PONTOS = "pontos";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PONTOS, pontos );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		pontos = bundle.getInt( PONTOS );
	}
}
