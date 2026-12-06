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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PontosDeMutacao;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Tag;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;

//Etiqueta no canto direito da tela, abaixo do indicador de perigo: abre a janela de mutações.
//Aparece quando a cópia tem alguma mutação ou Pontos de Mutação; pisca quando há pontos para gastar,
//e mostra quantos poderes estão prontos para usar.
public class MutacaoIndicator extends Tag {

	public static final int COR = 0x4E8F3A;

	private static MutacaoIndicator instancia;

	private ItemSprite icone;
	private BitmapText texto;
	private float tempo;
	private boolean sujo = true;

	public MutacaoIndicator(){
		super( COR );
		setSize( SIZE, SIZE );
		visible = false;
		instancia = this;
	}

	//chamado pelo GameScene ao montar a interface
	public static void criar( Group cena, Camera camera ){
		MutacaoIndicator m = new MutacaoIndicator();
		m.camera = camera;
		cena.add( m );
	}

	public static void atualizar(){
		if (instancia != null) instancia.sujo = true;
		BarraDeMutacoes.atualizar();
	}

	//base da etiqueta, onde começa a barra de poderes
	public static float fundo(){
		if (instancia != null) return instancia.top() + SIZE;
		return (PixelScene.landscape() ? 46 : 62) + SIZE;
	}

	@Override
	protected void createChildren() {
		super.createChildren();
		icone = new ItemSprite( ItemSpriteSheet.GENOMA );
		add( icone );
		texto = new BitmapText( PixelScene.pixelFont );
		add( texto );
	}

	@Override
	protected void layout() {
		super.layout();
		icone.x = x + (width - icone.width()) / 2f + (flipped ? -1 : 1);
		icone.y = y + (height - icone.height()) / 2f;
		PixelScene.align( icone );
		texto.x = flipped ? x + 2 : x + width - texto.width() - 1;
		texto.y = y + height - texto.baseLine() - 2;
		PixelScene.align( texto );
	}

	@Override
	public void update() {
		super.update();
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) {
			visible = false;
			return;
		}

		//se posiciona sozinho no canto direito, abaixo do painel do menu e do indicador de perigo
		Camera c = camera();
		if (SPDSettings.flipTags() != flipped) flip( SPDSettings.flipTags() );
		if (c != null) {
			float topo = PixelScene.landscape() ? 46 : 62;
			float esquerda = flipped ? 0 : c.width - width;
			if (x != esquerda || y != topo) setPos( esquerda, topo );
		}

		if (sujo) {
			sujo = false;
			boolean antes = visible;
			visible = !Mutacao.doCorpo( hero ).isEmpty() || PontosDeMutacao.pontos( hero ) > 0
					|| !Enxerto.doCorpo( hero ).isEmpty();
			int prontas = 0;
			for (MutacaoAtiva a : BarraDeMutacoes.ativas( hero )) {
				if (a.pronta()) prontas++;
			}
			texto.text( prontas > 0 ? Integer.toString( prontas ) : "" );
			texto.measure();
			layout();
			if (visible && !antes) flash();
		}

		//pisca enquanto houver pontos para gastar: evoluir uma mutação ou despertar uma nova
		if (visible && temEvolucao( hero )) {
			tempo += Game.elapsed;
			icone.brightness( 1f + 0.6f * (float)Math.abs( Math.sin( tempo * StatusPane.FLASH_RATE / 2f ) ) );
		} else {
			icone.resetColor();
		}
	}

	private static boolean temEvolucao( Hero hero ){
		for (Mutacao m : Mutacao.instancias( hero )) {
			if (m.podeEvoluir( hero )) return true;
		}
		//pontos que já dão para despertar uma mutação nova
		return PontosDeMutacao.podeDespertar( hero );
	}

	@Override
	protected void onPointerDown() {
		brightnessWithColor( 1.5f );
	}

	@Override
	protected void onPointerUp() {
		brightnessWithColor( 1f );
	}

	@Override
	protected void onClick() {
		super.onClick();
		if (Dungeon.hero != null && Dungeon.hero.ready) {
			GameScene.show( new WndMutacoes() );
		}
	}

	@Override
	protected String hoverText() {
		return Messages.get( WndMutacoes.class, "title" );
	}

	@Override
	public void destroy() {
		super.destroy();
		if (instancia == this) instancia = null;
	}
}
