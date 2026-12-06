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

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.SonsQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.RegistroDePartidas;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.MutacaoFX;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.Onda;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MutacaoAtiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.BarraDeMutacoes;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.MutacaoIndicator;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.noosa.Game;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

//Um enxerto é carne de outro bicho costurada no corpo da cópia, numa Cuba de Enxerto.
//Ocupa uma parte do corpo (uma por parte), traz uma vantagem do bicho e um instinto dele,
//aparece no sprite do herói e soma carga quimérica: quanto mais misturado, mais os instintos disparam.
public abstract class Enxerto extends Buff {

	public static final int NIVEL_MAX = 3;
	//cor dos títulos e efeitos da fusão: carne viva
	public static final int COR = 0xE0806A;

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	public int nivel = 1;
	//quando foi enxertado (tempo de jogo), para saber qual é o mais novo
	public float quando;

	public static final ArrayList<Class<? extends Enxerto>> TODOS = new ArrayList<>(Arrays.asList(
			CabecaDeCao.class,
			RaboDeRato.class,
			EscamasDeSerpente.class,
			EstomagoDeCarnica.class,
			PincaDeCaranguejo.class,
			PeleDeGosma.class,
			PresasDeMorcego.class,
			GlandulaDeFuria.class,
			PatasDeAranha.class,
			RaboDeLagarto.class,
			Ventosa.class,
			//fase 3: cavernas, cidade dos anões e salões dos demônios
			CarapacaDeBesouro.class,
			OlhosDeCorvo.class,
			CouroDeSalamandra.class,
			CaudaDeEscorpiao.class,
			OlhoMaligno.class,
			//raros: um de cada chefe, só caem quando ele morre (qudgeon/chefes/QuimerasDosChefes)
			BracoDeGoo.class,
			PernasDeTengu.class,
			FoleDeFornalha.class,
			MaoDoRei.class,
			OlhoDeYog.class
	));

	public abstract Mutacao.Parte parte();

	//o bicho de onde vem a amostra (subclasses dele também servem, como o rato albino)
	public abstract Class<? extends Mob> bicho();

	public abstract int icone();

	//parte desenhada por cima do herói (CamadasDoCorpo), ou -1
	public int camada(){
		return -1;
	}

	//pele trocada nas folhas do herói ("escamas", "gosma"), ou null
	public String pele(){
		return null;
	}

	public int carga(){
		return cargaPorNivel() * nivel;
	}

	//quanto cada nível soma na carga quimérica (carne de chefe e o olho maligno pesam mais)
	public int cargaPorNivel(){
		return 1;
	}

	//tecido raro: vem de um chefe, a amostra brilha e a Câmara do Abrigo só aceita um por cópia
	public boolean raro(){
		return false;
	}

	//poder ativo que o enxerto dá (fica na barra de poderes como uma mutação ativa), ou null
	public Class<? extends MutacaoAtiva> poder(){
		return null;
	}

	//cria o poder do enxerto no herói, ou acerta o nível dele com o do enxerto
	public void sincronizarPoder( Char ch ){
		if (poder() == null || ch == null) return;
		MutacaoAtiva p = ch.buff( poder() );
		if (p == null) p = Buff.affect( ch, poder() );
		p.nivel = nivel;
		BarraDeMutacoes.atualizar();
	}

	@Override
	public void detach() {
		//o poder some junto com o enxerto
		if (target != null && poder() != null) {
			Buff p = target.buff( poder() );
			if (p != null) p.detach();
			BarraDeMutacoes.atualizar();
		}
		super.detach();
	}

	// ---- textos ----

	protected Object[] argsVantagem( int nivel ){
		return new Object[0];
	}

	protected Object[] argsInstinto( int nivel ){
		return new Object[0];
	}

	public String vantagem( int nivel ){
		return Messages.get( this, "vantagem", argsVantagem( nivel ) );
	}

	public String instinto( int nivel ){
		return Messages.get( this, "instinto", argsInstinto( nivel ) );
	}

	public String nomeDoBicho(){
		return Messages.get( this, "bicho" );
	}

	@Override
	public String name() {
		return Messages.get( this, "name" );
	}

	@Override
	public int icon() {
		return BuffIndicator.NONE;
	}

	@Override
	public String desc() {
		StringBuilder sb = new StringBuilder();
		sb.append( Messages.get( Enxerto.class, "linha", parte().nome(), nomeDoBicho(), nivel, NIVEL_MAX ) );
		if (raro()) {
			sb.append( "\n" ).append( Messages.get( Enxerto.class, "raro_linha", cargaPorNivel() ) );
		}
		sb.append( "\n\n" ).append( vantagem( nivel ) );
		sb.append( "\n\n" ).append( Messages.get( Enxerto.class, "instinto", instinto( nivel ) ) );
		if (nivel < NIVEL_MAX) {
			sb.append( "\n\n" ).append( Messages.get( Enxerto.class, "proximo", vantagem( nivel + 1 ) ) );
		}
		if (target != null) {
			Estado est = estado( target );
			sb.append( "\n\n" ).append( Messages.get( Enxerto.class, "carga_linha", carga( target ), est.nome() ) );
			if (est.fator > 1f) {
				sb.append( " " ).append( Messages.get( Enxerto.class, "fator_linha", Math.round( est.fator ) ) );
			}
		}
		return sb.toString();
	}

	//os instintos disparam mais quanto mais misturado o corpo estiver
	protected float chanceInstinto( float base ){
		return base * estado( target ).fator;
	}

	// ---- bundle ----

	private static final String NIVEL = "nivel";
	private static final String QUANDO = "quando";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( NIVEL, nivel );
		bundle.put( QUANDO, quando );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		nivel = Math.max( 1, bundle.getInt( NIVEL ) );
		quando = bundle.getFloat( QUANDO );
	}

	// ---- estado do corpo ----

	public enum Estado {
		ESTAVEL  ( 1f ),
		INQUIETO ( 2f ),
		CAOTICO  ( 3f ),
		REJEICAO ( 3f );

		public final float fator;

		Estado( float fator ){
			this.fator = fator;
		}

		public String nome(){
			return Messages.get( Enxerto.class, "estado_" + name().toLowerCase() );
		}

		public static Estado de( int carga ){
			if (carga >= 9) return REJEICAO;
			if (carga >= 6) return CAOTICO;
			if (carga >= 3) return INQUIETO;
			return ESTAVEL;
		}
	}

	public static int carga( Char ch ){
		int c = 0;
		for (Enxerto e : doCorpo( ch )) c += e.carga();
		return c;
	}

	public static Estado estado( Char ch ){
		return Estado.de( carga( ch ) );
	}

	// ---- consultas ----

	private static final HashMap<Class<? extends Enxerto>, Enxerto> exemplos = new HashMap<>();

	public static Enxerto exemplo( Class<? extends Enxerto> c ){
		Enxerto e = exemplos.get( c );
		if (e == null) {
			e = Reflection.newInstance( c );
			exemplos.put( c, e );
		}
		return e;
	}

	//o enxerto que a amostra deste bicho dá, ou null
	public static Class<? extends Enxerto> doBicho( Class<?> bicho ){
		for (Class<? extends Enxerto> c : TODOS) {
			if (exemplo( c ).bicho().isAssignableFrom( bicho )) return c;
		}
		return null;
	}

	public static ArrayList<Enxerto> doCorpo( Char ch ){
		ArrayList<Enxerto> result = new ArrayList<>();
		if (ch == null) return result;
		for (Class<? extends Enxerto> c : TODOS) {
			Enxerto e = ch.buff( c );
			if (e != null) result.add( e );
		}
		return result;
	}

	//os poderes ativos dados pelos enxertos do corpo
	public static ArrayList<MutacaoAtiva> poderes( Char ch ){
		ArrayList<MutacaoAtiva> result = new ArrayList<>();
		for (Enxerto e : doCorpo( ch )) {
			if (e.poder() == null) continue;
			MutacaoAtiva p = ch.buff( e.poder() );
			if (p != null) result.add( p );
		}
		return result;
	}

	public static Enxerto naParte( Char ch, Mutacao.Parte parte ){
		for (Enxerto e : doCorpo( ch )) {
			if (e.parte() == parte) return e;
		}
		return null;
	}

	public static int nivel( Char ch, Class<? extends Enxerto> c ){
		if (ch == null) return 0;
		Enxerto e = ch.buff( c );
		return e == null ? 0 : e.nivel;
	}

	public static Image icone( Class<? extends Enxerto> c ){
		return IconesQudgeon.get( exemplo( c ).icone() );
	}

	// ---- enxertar e arrancar ----

	public enum Resultado { NOVO, REFORCO, TROCA, MAXIMO }

	public static Resultado previsao( Char ch, Class<? extends Enxerto> c ){
		Enxerto atual = ch.buff( c );
		if (atual != null) {
			return atual.nivel >= NIVEL_MAX ? Resultado.MAXIMO : Resultado.REFORCO;
		}
		return naParte( ch, exemplo( c ).parte() ) != null ? Resultado.TROCA : Resultado.NOVO;
	}

	//texto curto do que acontece ao enxertar, para as listas da Cuba
	public static String descreverPrevisao( Char ch, Class<? extends Enxerto> c ){
		switch (previsao( ch, c )) {
			case REFORCO:
				return Messages.get( Enxerto.class, "prev_reforco", nivel( ch, c ) + 1 );
			case TROCA:
				return Messages.get( Enxerto.class, "prev_troca", naParte( ch, exemplo( c ).parte() ).name() );
			case MAXIMO:
				return Messages.get( Enxerto.class, "prev_maximo" );
			default:
				return Messages.get( Enxerto.class, "prev_novo", exemplo( c ).parte().nome() );
		}
	}

	public static void enxertar( Hero hero, Class<? extends Enxerto> c ){
		Resultado r = previsao( hero, c );
		if (r == Resultado.MAXIMO) return;
		Estado antes = estado( hero );

		Enxerto e;
		if (r == Resultado.REFORCO) {
			e = hero.buff( c );
			e.nivel++;
			GLog.p( Messages.get( Enxerto.class, "reforcou", e.name(), e.nivel ) );
		} else {
			if (r == Resultado.TROCA) {
				Enxerto velho = naParte( hero, exemplo( c ).parte() );
				GLog.w( Messages.get( Enxerto.class, "trocou", velho.name() ) );
				velho.detach();
			}
			e = Buff.affect( hero, c );
			e.nivel = 1;
			GLog.p( Messages.get( Enxerto.class, "enxertou", e.name(), e.parte().nome() ) );
		}
		e.quando = Statistics.duration;
		RegistroDePartidas.evento( "enx", c.getSimpleName() + ":" + e.nivel );
		e.aoMudar( hero );
		e.sincronizarPoder( hero );
		Buff.affect( hero, CargaQuimerica.class );

		efeito( hero, e.name() );
		atualizarCorpo( hero );

		Estado estado = estado( hero );
		if (estado != Estado.ESTAVEL && estado != antes) {
			GLog.w( Messages.get( Enxerto.class, "estado_agora", estado.nome() ) );
		}
		Moradores.evento( Moradores.Evento.ENXERTO );
	}

	public static void arrancar( Hero hero, Enxerto e ){
		int dano = Math.max( 1, hero.HT / 4 );
		GLog.n( Messages.get( Enxerto.class, "arrancou", e.name() ) );
		e.detach();
		//uma instância, não a classe: a fonte precisa ser um Hero.Doom para a morte contar
		hero.damage( dano, new CargaQuimerica() );
		if (hero.sprite != null) {
			Splash.at( hero.sprite.center(), 0xCC3322, 12 );
		}
		Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH, 1f, 0.8f );
		PixelScene.shake( 2, 0.4f );
		atualizarCorpo( hero );
	}

	//chamado quando o enxerto entra ou sobe de nível
	protected void aoMudar( Hero hero ){
	}

	public static void efeito( Hero hero, String nome ){
		if (hero.sprite == null || hero.sprite.parent == null) return;
		hero.sprite.parent.add( new MutacaoFX.Helice( hero.sprite, COR, 1.2f, 7f ) );
		new Flare( 6, 24 ).color( COR, true ).show( hero.sprite, 1.4f );
		Onda.em( hero.pos, 0x66DD66, 3f, 0.6f );
		Splash.at( hero.sprite.center(), 0x9ef07a, 14 );
		hero.sprite.showStatus( COR, nome );
		GameScene.flash( 0x5540AA40 );
		PixelScene.shake( 2, 0.5f );
		Sample.INSTANCE.play( SonsQudgeon.COSTURA );
	}

	//refaz o sprite do herói (pele e partes) e o indicador de mutações
	public static void atualizarCorpo( final Hero hero ){
		if (hero == Dungeon.hero && hero.sprite instanceof HeroSprite) {
			//trocar a textura do sprite precisa da thread de desenho (a rejeição chama isto da thread dos atores)
			Game.runOnRenderThread( new Callback() {
				@Override
				public void call() {
					if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).atualizarCorpo();
					GameScene.updateAvatar();
				}
			} );
		}
		MutacaoIndicator.atualizar();
		if (hero == Dungeon.hero && Dungeon.level != null && hero.sprite != null) {
			Dungeon.observe();
			GameScene.updateFog();
		}
	}
}
