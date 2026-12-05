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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

//Bafo Tóxico: o poder do Fole de Fornalha. Uma nuvem de gás tóxico em volta do herói, que não sofre com ela.
public class BafoToxico extends MutacaoAtiva {

	public static final int COR_BOTAO = 0x5A6A2A;

	@Override public Tipo tipo() { return Tipo.FISICA; }
	@Override public Parte parte() { return Parte.COSTAS; }
	@Override public int icone() { return IconesQudgeon.FOLE_DE_FORNALHA; }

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

	public static int gas( int nivel ){
		return 150 + 100 * nivel;
	}

	public static int recarga( int nivel ){
		return 45 - 5 * nivel;
	}

	@Override
	public int recargaTotal( int nivel ) {
		return recarga( nivel );
	}

	@Override
	public int fomeUso() {
		return 25;
	}

	@Override
	public String desc() {
		String d = Messages.get( this, "desc" );
		d += "\n\n" + Messages.get( MutacaoAtiva.class, "uso", recargaTotal( nivel ), fomeUso() );
		if (!pronta()) {
			d += "\n" + Messages.get( MutacaoAtiva.class, "faltam", (int) Math.ceil( recarga ) );
		}
		return d;
	}

	@Override
	protected boolean executar( Hero hero, Integer alvo ) {
		int total = gas( nivel );
		GameScene.add( Blob.seed( hero.pos, total / 3, ToxicGas.class ) );
		int resto = (total - total / 3) / 8;
		for (int i : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + i;
			if (c >= 0 && c < Dungeon.level.length() && !Dungeon.level.solid[c]) {
				GameScene.add( Blob.seed( c, resto, ToxicGas.class ) );
			}
		}
		CellEmitter.get( hero.pos ).burst( Speck.factory( Speck.TOXIC ), 8 );
		hero.sprite.showStatus( Enxerto.COR, Messages.get( this, "status" ) );
		Sample.INSTANCE.play( Assets.Sounds.GAS );
		animarUso( hero );
		gastarTurno( hero );
		return true;
	}
}
