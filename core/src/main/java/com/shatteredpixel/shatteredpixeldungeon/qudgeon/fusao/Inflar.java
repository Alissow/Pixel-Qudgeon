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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.audio.Sample;

//Inflar: o poder do Braço de Goo. Não é mutação: sobe junto com o enxerto e some com ele.
public class Inflar extends MutacaoAtiva {

	public static final int COR_BOTAO = 0x3A3A44;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.BRACOS; }
	@Override public int icone() { return IconesQudgeon.BRACO_DE_GOO; }

	@Override
	public int nivelMax() {
		return nivel;
	}

	@Override
	public int corDoBotao() {
		return COR_BOTAO;
	}

	@Override
	public boolean precisaAlvo() {
		return false;
	}

	//"2x", "2,5x", "3x"
	public static String texto( int nivel ){
		float m = BracoDeGoo.multiplicador( nivel );
		if (m == Math.round( m )) return Math.round( m ) + "x";
		return (int) m + "," + Math.round( (m - (int) m) * 10 ) + "x";
	}

	public static int recarga( int nivel ){
		return 35 - 5 * nivel;
	}

	@Override
	public int recargaTotal( int nivel ) {
		return recarga( nivel );
	}

	@Override
	public String desc() {
		String d = Messages.get( this, "desc", texto( nivel ), (int) BracoDeGoo.Inflado.DURACAO );
		d += "\n\n" + Messages.get( MutacaoAtiva.class, "uso", recargaTotal( nivel ), fomeUso() );
		if (!pronta()) {
			d += "\n" + Messages.get( MutacaoAtiva.class, "faltam", (int) Math.ceil( recarga ) );
		}
		return d;
	}

	@Override
	protected boolean executar( Hero hero, Integer alvo ) {
		Buff.affect( hero, BracoDeGoo.Inflado.class, BracoDeGoo.Inflado.DURACAO );
		hero.sprite.burst( 0x000000, 10 );
		hero.sprite.showStatus( Enxerto.COR, Messages.get( this, "status" ) );
		Sample.INSTANCE.play( Assets.Sounds.CHALLENGE, 0.8f, 0.6f );
		PixelScene.shake( 1, 0.3f );
		animarUso( hero );
		gastarTurno( hero );
		return true;
	}
}
