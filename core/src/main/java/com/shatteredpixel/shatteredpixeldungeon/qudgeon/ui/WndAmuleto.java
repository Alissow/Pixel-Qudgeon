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
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.RetratoMorador;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

//O Amuleto de Yendor no Abrigo, depois de uma vitória: com quem ele fica decide o final desta tentativa.
//Cada facção só aceita o Amuleto de quem terminou o arco do seu morador; devolver ao tanque sempre pode.
//Sem Amuleto pendente, a janela serve para reler os finais já vistos.
public class WndAmuleto extends WndConversa {

	//final escolhido agora, mostrado quando o Abrigo terminar de ser refeito
	private static Moradores.Final pendente;

	public static void mostrarPendente(){
		if (pendente != null) {
			ShatteredPixelDungeon.scene().addToFront( new WndFinal( pendente ) );
			pendente = null;
		}
	}

	public WndAmuleto(){
		super();

		final boolean escolhendo = Moradores.amuletoPendente;

		for (final Moradores.Final f : Moradores.Final.values()) {
			String rotulo;
			boolean pode;
			if (escolhendo) {
				pode = Moradores.podeEscolher( f );
				rotulo = Messages.get( WndAmuleto.class, pode ? f.chave() + "_botao" : f.chave() + "_bloqueado" );
			} else {
				pode = Moradores.finalVisto( f );
				rotulo = pode ? Messages.get( WndAmuleto.class, f.chave() + "_titulo" ) : Messages.get( WndAmuleto.class, "nao_visto" );
			}
			RedButton b = new RedButton( rotulo, 6 ) {
				@Override
				protected void onClick() {
					if (escolhendo) {
						confirmar( f );
					} else {
						ShatteredPixelDungeon.scene().addToFront( new WndFinal( f ) );
					}
				}
			};
			b.icon( icone( f ) );
			b.enable( pode );
			if (escolhendo && pode) b.textColor( Window.TITLE_COLOR );
			linha( b );
		}

		String fala;
		String rodape;
		if (escolhendo) {
			fala = Messages.get( this, "intro" );
			rodape = Messages.get( this, "regra" );
			RedButton depois = new RedButton( Messages.get( this, "depois" ) ) {
				@Override
				protected void onClick() {
					hide();
				}
			};
			linha( depois );
		} else {
			fala = Messages.get( this, "reler" );
			rodape = Messages.get( this, "vistos", Moradores.finaisVistos(), Moradores.Final.values().length );
		}

		montar( new ItemSprite( ItemSpriteSheet.AMULET ), Messages.get( this, "title" ), Window.TITLE_COLOR,
				null, fala, rodape );
	}

	private void confirmar( final Moradores.Final f ){
		ShatteredPixelDungeon.scene().addToFront( new WndOptions( icone( f ),
				Messages.get( WndAmuleto.class, f.chave() + "_titulo" ),
				Messages.get( WndAmuleto.class, "confirmar_" + f.chave() ),
				Messages.get( WndAmuleto.class, "sim" ),
				Messages.get( WndAmuleto.class, "nao" ) ) {
			@Override
			protected void onSelect( int index ) {
				if (index != 0) return;
				Moradores.escolherFinal( f );
				Sample.INSTANCE.play( Assets.Sounds.BOSS );
				pendente = f;
				WndAmuleto.this.hide();
				AbrigoScene.atualizar();
			}
		} );
	}

	public static Image icone( Moradores.Final f ){
		if (f.morador != null) return new RetratoMorador( f.morador, false );
		return new ItemSprite( ItemSpriteSheet.AMULET );
	}

	//o epílogo de um final
	public static class WndFinal extends WndConversa {

		public WndFinal( Moradores.Final f ){
			super();

			RedButton fechar = new RedButton( Messages.get( WndAmuleto.class, "fechar" ) ) {
				@Override
				protected void onClick() {
					hide();
				}
			};
			linha( fechar );

			montar( icone( f ), Messages.get( WndAmuleto.class, f.chave() + "_titulo" ), Window.TITLE_COLOR,
					null, Messages.get( WndAmuleto.class, f.chave() + "_texto" ),
					Messages.get( WndAmuleto.class, "epilogo" ) );
		}
	}
}
