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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIntuition;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PontosDeMutacao;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.SurfaceScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//O Elevador do Abrigo: depois que alguma cópia chegou ao primeiro andar de uma região,
//as próximas podem começar ali. Cada nível da construção abre uma parada.
//
//Para a cópia não chegar fraca demais, ela leva o que o jogo garante nos andares pulados
//(aprimoramentos, força, estiletes, catalisador, a máscara do Tengu) e um equipamento básico
//da região. Os achados aleatórios ficam para trás: pular andares custa poder e fragmentos.
public class Elevador {

	//andar onde cada parada deixa a cópia; o índice é o nível do Elevador que a abre
	public static final int[] PARADAS = {1, 6, 11, 16};

	public static final int OURO_POR_REGIAO = 300;

	// ---- paradas ----

	public static int andar( int parada ){
		return PARADAS[Math.max( 0, Math.min( parada, PARADAS.length - 1 ) )];
	}

	//nome da região de uma parada (Esgotos, Prisão...)
	public static String regiao( int parada ){
		return Messages.get( Elevador.class, "regiao_" + Math.max( 0, Math.min( parada, PARADAS.length - 1 ) ) );
	}

	//a parada precisa do Elevador no nível dela
	public static boolean construida( int parada ){
		return parada <= Abrigo.nivel( Construcao.ELEVADOR );
	}

	//e de alguma cópia ter chegado ao andar dela
	public static boolean alcancada( int parada ){
		Abrigo.carregar();
		return Abrigo.recorde >= andar( parada );
	}

	public static boolean liberada( int parada ){
		return parada == 0 || (construida( parada ) && alcancada( parada ));
	}

	//o Elevador é uma construção: não funciona em Permamorte
	public static boolean funciona(){
		Abrigo.carregar();
		return !Abrigo.permamorte;
	}

	//parada que vale para a próxima cópia: a escolhida, se ainda estiver liberada
	public static int paradaValida(){
		Abrigo.carregar();
		int p = Abrigo.parada;
		while (p > 0 && !liberada( p )) p--;
		return p;
	}

	//andar onde a próxima cópia começa, como o Abrigo mostra
	public static int andarEscolhido(){
		if (!funciona()) return 1;
		return andar( paradaValida() );
	}

	//andar onde a cópia que está nascendo começa: o desafio diário é igual para todos, sempre no andar 1
	public static int andarDaProxima(){
		if (Dungeon.daily) return 1;
		return andarEscolhido();
	}

	//linha do Elevador no Abrigo
	public static String resumo(){
		if (!funciona()) return Messages.get( Elevador.class, "resumo_desligado" );
		int p = paradaValida();
		return Messages.get( Elevador.class, "resumo", regiao( p ), andar( p ) );
	}

	// ---- o que a cópia leva ----

	//chamado por Abrigo.inicioDaCopia, antes das outras construções (a Bancada melhora a armadura nova)
	public static void equipar( Hero hero, int andar ){
		int regioes = (andar - 1) / 5;
		if (regioes <= 0) return;

		//o kit sai da semente da run, para que a mesma semente dê o mesmo kit
		Random.pushGenerator( Dungeon.seed + 31L * andar );

		//nível e o que vem com ele: vida, precisão, evasão e Pontos de Mutação
		int niveis = Math.max( 0, Math.min( andar, Hero.MAX_LEVEL ) - hero.lvl );
		hero.niveisDoElevador( niveis );
		hero.HP = hero.HT;
		if (niveis > 0) {
			PontosDeMutacao.ganhar( hero, niveis );
			StatusPane.talentBlink = 10f;
		}

		//as 2 Poções de Força garantidas por região já bebidas
		hero.STR += 2 * regioes;

		//itens limitados que o jogo garante por região: entregues aqui e marcados para não sobrar no caminho
		Dungeon.LimitedDrops.STRENGTH_POTIONS.count = 2 * regioes;
		Dungeon.LimitedDrops.UPGRADE_SCROLLS.count = 3 * regioes;
		Dungeon.LimitedDrops.ARCANE_STYLI.count = regioes;
		Dungeon.LimitedDrops.LAB_ROOM.count = regioes;
		Dungeon.LimitedDrops.TRINKET_CATA.drop();
		Dungeon.LimitedDrops.INT_STONE.drop();

		dar( new ScrollOfUpgrade().identify().quantity( 3 * regioes ) );
		dar( new Stylus().quantity( regioes ) );
		dar( new TrinketCatalyst() );
		dar( new StoneOfIntuition() );

		if (!Dungeon.isChallenged( Challenges.NO_HEALING )) {
			dar( new PotionOfHealing().identify().quantity( regioes ) );
		}
		if (!Dungeon.isChallenged( Challenges.NO_FOOD )) {
			dar( new Food().quantity( regioes ) );
		}
		Dungeon.gold += OURO_POR_REGIAO * regioes;

		//a armadura de pano vira uma do nível da região, com as melhorias e o selo do Guerreiro
		trocarArmadura( hero, regioes );

		//uma arma comum do nível da região, para usar ou não
		MeleeWeapon arma = (MeleeWeapon) Reflection.newInstance(
				Random.element( Generator.wepTiers[Math.min( regioes, Generator.wepTiers.length - 1 )].classes ) );
		if (arma != null) dar( arma.identify() );

		//pulou a Prisão: a máscara do Tengu (subclasse) e a varinha do Fazedor de Varinhas
		if (regioes >= 2) {
			dar( new TengusMask() );
			Wand varinha = (Wand) Reflection.newInstance( Random.element( Generator.Category.WAND.classes ) );
			if (varinha != null) {
				varinha.upgrade();
				dar( varinha.identify() );
			}
		}
		//pulou as Cavernas: um anel
		if (regioes >= 3) {
			Ring anel = (Ring) Reflection.newInstance( Random.element( Generator.Category.RING.classes ) );
			if (anel != null) dar( anel.identify() );
		}

		//as bolsas das lojas puladas (a do andar de chegada continua à venda)
		if (regioes >= 2) {
			dar( new ScrollHolder() );
			Dungeon.LimitedDrops.SCROLL_HOLDER.drop();
		}
		if (regioes >= 3) {
			dar( new PotionBandolier() );
			Dungeon.LimitedDrops.POTION_BANDOLIER.drop();
		}

		Random.popGenerator();

		anunciar = true;
	}

	private static void dar( Item item ){
		if (item == null || Challenges.isItemBlocked( item )) return;
		item.cursed = false;
		item.collect();
	}

	private static void trocarArmadura( Hero hero, int regioes ){
		Armor velha = hero.belongings.armor;
		if (!(velha instanceof ClothArmor)) return;

		Armor nova;
		switch (regioes) {
			case 1:  nova = new LeatherArmor(); break;
			case 2:  nova = new MailArmor(); break;
			default: nova = new ScaleArmor(); break;
		}

		BrokenSeal selo = velha.detachSeal();
		int melhorias = velha.trueLevel();

		nova.identify();
		if (melhorias > 0) nova.upgrade( melhorias );
		hero.belongings.armor = nova;
		if (selo != null) nova.affixSeal( selo );
	}

	//resumo do que a cópia leva para uma parada, num parágrafo
	public static String kit( int andar ){
		int regioes = (andar - 1) / 5;
		if (regioes <= 0) return Messages.get( Elevador.class, "kit_nenhum" );

		ArrayList<String> itens = new ArrayList<>();
		itens.add( Messages.get( Elevador.class, "kit_aprimoramentos", 3 * regioes ) );
		itens.add( Messages.get( Elevador.class, "kit_armadura_" + Math.min( regioes, 3 ) ) );
		itens.add( Messages.get( Elevador.class, "kit_arma", regioes + 1 ) );
		if (regioes >= 2) itens.add( Messages.get( Elevador.class, "kit_mascara" ) );
		if (regioes >= 2) itens.add( Messages.get( Elevador.class, "kit_varinha" ) );
		if (regioes >= 3) itens.add( Messages.get( Elevador.class, "kit_anel" ) );
		if (regioes >= 2) itens.add( Messages.get( Elevador.class, regioes >= 3 ? "kit_bolsas" : "kit_bolsa" ) );
		itens.add( Messages.get( Elevador.class, regioes == 1 ? "kit_canetas_1" : "kit_canetas", regioes ) );
		itens.add( Messages.get( Elevador.class, regioes == 1 ? "kit_cura_1" : "kit_cura", regioes ) );
		itens.add( Messages.get( Elevador.class, regioes == 1 ? "kit_racao_1" : "kit_racao", regioes ) );
		itens.add( Messages.get( Elevador.class, "kit_catalisador" ) );
		itens.add( Messages.get( Elevador.class, "kit_ouro", OURO_POR_REGIAO * regioes ) );

		StringBuilder comeco = new StringBuilder();
		for (int i = 0; i < itens.size() - 1; i++) {
			if (i > 0) comeco.append( ", " );
			comeco.append( itens.get( i ) );
		}
		String lista = Messages.get( Elevador.class, "kit_lista", comeco.toString(), itens.get( itens.size() - 1 ) );
		return Messages.get( Elevador.class, "kit", Math.min( andar, Hero.MAX_LEVEL ), 10 + 2 * regioes, lista );
	}

	// ---- na masmorra ----

	private static boolean anunciar = false;

	//chamado quando a cena do jogo abre um andar novo (o mais fundo até agora)
	public static void novoAndar(){
		Abrigo.alcancou( Dungeon.depth );
		RegistroDePartidas.chegou( Dungeon.depth );

		if (anunciar) {
			anunciar = false;
			if (Dungeon.depth > 1) {
				GLog.p( Messages.get( Elevador.class, "chegou", Dungeon.depth ) );
			}
		}
	}

	//a escada de subida do andar onde o elevador deixou a cópia é o próprio elevador
	public static boolean ehSubida( LevelTransition transition ){
		int inicio = Abrigo.Copia.andarInicial();
		return inicio > 1
				&& Dungeon.branch == 0
				&& Dungeon.depth == inicio
				&& transition.type == LevelTransition.Type.REGULAR_ENTRANCE;
	}

	//sem o Amuleto o elevador não sobe; com ele, leva a cópia à superfície (vitória)
	public static boolean subir( final Hero hero ){
		if (hero.belongings.getItem( Amulet.class ) == null) {
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					GameScene.show( new WndMessage( Messages.get( Elevador.class, "sem_amuleto" ) ) );
				}
			} );
			return false;
		}

		Statistics.ascended = true;
		Game.switchScene( SurfaceScene.class, new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate() {
			}

			@Override
			public void afterCreate() {
				Badges.validateHappyEnd();
				Dungeon.win( Amulet.class );
				Dungeon.deleteGame( GamesInProgress.curSlot, true );
				Badges.saveGlobal();
			}
		} );
		return true;
	}
}
