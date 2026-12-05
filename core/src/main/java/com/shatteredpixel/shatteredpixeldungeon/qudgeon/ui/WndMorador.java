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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.FragmentoDeMemoria;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Missao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Morador;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.RetratoMorador;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.watabou.noosa.audio.Sample;

//Conversa com um morador do Abrigo: a fala do capítulo atual, a missão que ele pede e o botão de entregar.
//Depois de entregar, o Abrigo é refeito (os fragmentos mudaram) e a fala da entrega aparece por cima.
public class WndMorador extends WndConversa {

	//entrega que acabou de acontecer, mostrada quando o Abrigo terminar de ser refeito
	private static Morador pendente;
	private static Moradores.Entrega entregaPendente;

	public static void mostrarPendente(){
		if (pendente != null) {
			ShatteredPixelDungeon.scene().addToFront( new WndMorador( pendente, entregaPendente ) );
			pendente = null;
			entregaPendente = null;
		}
	}

	public WndMorador( final Morador m ){
		super();

		boolean primeira = !Moradores.conhecido( m );
		Moradores.conhecer( m );

		int cap = Moradores.capitulo( m );
		boolean completo = cap >= Morador.CAPITULOS;
		boolean cumprida = Moradores.cumprida( m );
		final Missao missao = Moradores.missao( m );

		String fala;
		if (!completo) {
			fala = m.texto( "pedido_" + (cap + 1) );
		} else if (cumprida) {
			fala = m.texto( "fim" ) + "\n\n" + m.texto( "encargo_pronto" );
		} else {
			fala = m.texto( "fim" ) + "\n\n" + m.texto( "encargo_" + (1 + Moradores.encargosEntregues( m ) % 2) );
		}
		if (primeira) {
			fala = m.texto( "apresentacao" ) + "\n\n" + fala;
		}

		StringBuilder rodape = new StringBuilder();
		if (completo) {
			rodape.append( Messages.get( this, "favor", m.texto( "favor" ) ) ).append( "\n\n" );
			rodape.append( Messages.get( this, "encargo", missao.texto() ) );
		} else {
			rodape.append( Messages.get( this, "missao", cap + 1, Morador.CAPITULOS, missao.texto() ) );
		}
		rodape.append( "\n" ).append( Messages.get( this, "recompensa", missao.recompensa ) );
		rodape.append( "\n\n" ).append( Messages.get( this, cumprida ? "cumprida" : "andamento" ) );
		if (Abrigo.permamorte && !cumprida) {
			rodape.append( "\n\n" ).append( Messages.get( this, "permamorte" ) );
		}

		if (cumprida) {
			RedButton entregar = new RedButton( Messages.get( this, "entregar", missao.recompensa ) ) {
				@Override
				protected void onClick() {
					Moradores.Entrega e = Moradores.entregar( m );
					if (e == null) return;
					Sample.INSTANCE.play( Assets.Sounds.LEVELUP );
					pendente = m;
					entregaPendente = e;
					hide();
					AbrigoScene.atualizar();
				}
			};
			entregar.icon( new ItemSprite( ItemSpriteSheet.FRAGMENTO ) );
			entregar.textColor( FragmentoDeMemoria.COR );
			linha( entregar );
		}

		if (cap > 0) {
			RedButton lembrancas = new RedButton( Messages.get( this, "lembrancas", Math.min( cap, Morador.CAPITULOS ) ) ) {
				@Override
				protected void onClick() {
					ShatteredPixelDungeon.scene().addToFront( new WndLembrancas( m, Math.min( cap, Morador.CAPITULOS ) - 1 ) );
				}
			};
			linha( lembrancas );
		}

		montar( new RetratoMorador( m ), m.nome(), m.cor, m.faccao(), fala, rodape.toString() );
	}

	//a fala da entrega: o pedaço de história que a missão liberou
	private WndMorador( final Morador m, Moradores.Entrega e ){
		super();

		String fala;
		if (e.capitulo >= 0) {
			fala = m.texto( "entrega_" + (e.capitulo + 1) );
		} else {
			fala = m.texto( "encargo_feito_" + (1 + Moradores.encargosEntregues( m ) % 2) );
		}

		String rodape = Messages.get( this, "recebeu", e.recompensa );
		if (e.favor) {
			rodape += "\n\n" + Messages.get( this, "favor_novo", m.texto( "favor" ) );
		}

		RedButton continuar = new RedButton( Messages.get( this, "continuar" ) ) {
			@Override
			protected void onClick() {
				hide();
				ShatteredPixelDungeon.scene().addToFront( new WndMorador( m ) );
			}
		};
		linha( continuar );

		String subtitulo = e.capitulo >= 0
				? Messages.get( this, "capitulo", e.capitulo + 1, Morador.CAPITULOS )
				: m.faccao();
		montar( new RetratoMorador( m ), m.nome(), m.cor, subtitulo, fala, rodape );
	}
}
