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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.HashSet;
import java.util.Locale;

//Estado dos moradores do Abrigo: em que capítulo do arco cada um está, se a missão atual já foi
//cumprida (e espera ser entregue no Abrigo), os encargos depois do arco e o destino do Amuleto.
//Fica no abrigo.dat, junto com o resto do Abrigo; os contadores da cópia em andamento ficam no jogo salvo.
public class Moradores {

	private static final int N = Morador.values().length;

	//capítulo atual do arco de cada morador (Morador.CAPITULOS = arco terminado, só encargos)
	private static final int[] capitulo = new int[N];
	//a missão atual já foi cumprida numa cópia e espera a entrega
	private static final boolean[] cumprida = new boolean[N];
	//o jogador já conversou com o morador (missões só contam depois da primeira conversa)
	private static final boolean[] conhecido = new boolean[N];
	//encargo avulso depois do arco
	private static final Missao[] encargo = new Missao[N];
	private static final int[] encargosEntregues = new int[N];

	//uma cópia venceu e trouxe o Amuleto: falta decidir com quem ele fica
	public static boolean amuletoPendente;
	private static final HashSet<Final> finais = new HashSet<>();

	//os destinos possíveis do Amuleto de Yendor, um por facção e um do próprio Arquivista
	public enum Final {
		REBITE( Morador.REBITE ),
		LIQUEN( Morador.LIQUEN ),
		HALITA( Morador.HALITA ),
		ARQUIVISTA( null );

		public final Morador morador;

		Final( Morador morador ){
			this.morador = morador;
		}

		public String chave(){
			return name().toLowerCase( Locale.ENGLISH );
		}
	}

	// ---- contadores da cópia em andamento ----

	public static class Copia {
		public static int seivas;
		public static int amostras;
		public static int enxertos;
		public static int robos;
		public static int mods;
		//bit N = chefe da região N derrotado nesta cópia
		public static int chefes;

		public static void zerar(){
			seivas = amostras = enxertos = robos = mods = chefes = 0;
		}

		private static final String SEIVAS      = "moradores_seivas";
		private static final String AMOSTRAS    = "moradores_amostras";
		private static final String ENXERTOS    = "moradores_enxertos";
		private static final String ROBOS       = "moradores_robos";
		private static final String MODS        = "moradores_mods";
		private static final String CHEFES      = "moradores_chefes";

		public static void storeInBundle( Bundle b ){
			b.put( SEIVAS, seivas );
			b.put( AMOSTRAS, amostras );
			b.put( ENXERTOS, enxertos );
			b.put( ROBOS, robos );
			b.put( MODS, mods );
			b.put( CHEFES, chefes );
		}

		//jogos salvos antes dos moradores não têm as chaves: getInt devolve 0
		public static void restoreFromBundle( Bundle b ){
			seivas      = b.getInt( SEIVAS );
			amostras    = b.getInt( AMOSTRAS );
			enxertos    = b.getInt( ENXERTOS );
			robos       = b.getInt( ROBOS );
			mods        = b.getInt( MODS );
			chefes      = b.getInt( CHEFES );
		}
	}

	public enum Evento {
		SEIVA, AMOSTRA, ENXERTO, ROBO, MOD
	}

	// ---- consultas ----

	public static int capitulo( Morador m ){
		Abrigo.carregar();
		return capitulo[m.ordinal()];
	}

	public static boolean arcoCompleto( Morador m ){
		return capitulo( m ) >= Morador.CAPITULOS;
	}

	public static boolean conhecido( Morador m ){
		Abrigo.carregar();
		return conhecido[m.ordinal()];
	}

	public static boolean cumprida( Morador m ){
		Abrigo.carregar();
		return cumprida[m.ordinal()];
	}

	public static int encargosEntregues( Morador m ){
		Abrigo.carregar();
		return encargosEntregues[m.ordinal()];
	}

	//a missão que o morador está pedindo agora
	public static Missao missao( Morador m ){
		Abrigo.carregar();
		int i = m.ordinal();
		if (capitulo[i] < Morador.CAPITULOS) return m.capitulo( capitulo[i] );
		if (encargo[i] == null) {
			encargo[i] = m.sortearEncargo();
			Abrigo.salvar();
		}
		return encargo[i];
	}

	//o morador tem algo novo: ainda não foi apresentado ou tem missão para entregar
	public static boolean novidade( Morador m ){
		return m.presente() && (!conhecido( m ) || cumprida( m ));
	}

	public static boolean algumaNovidade(){
		for (Morador m : Morador.values()) {
			if (novidade( m )) return true;
		}
		return false;
	}

	public static int quantosPresentes(){
		int n = 0;
		for (Morador m : Morador.values()) {
			if (m.presente()) n++;
		}
		return n;
	}

	// ---- ações no Abrigo ----

	public static void conhecer( Morador m ){
		Abrigo.carregar();
		if (!conhecido[m.ordinal()]) {
			conhecido[m.ordinal()] = true;
			Abrigo.salvar();
		}
	}

	//o que a entrega rendeu, para a janela mostrar
	public static class Entrega {
		//capítulo do arco entregue (0 a 4), ou -1 para um encargo avulso
		public int capitulo;
		public int recompensa;
		//o arco terminou agora e o favor passa a valer
		public boolean favor;
	}

	public static Entrega entregar( Morador m ){
		Abrigo.carregar();
		int i = m.ordinal();
		if (!cumprida[i]) return null;

		Entrega e = new Entrega();
		Missao feita = missao( m );
		e.recompensa = feita.recompensa;
		Abrigo.fragmentos += feita.recompensa;
		cumprida[i] = false;

		if (capitulo[i] < Morador.CAPITULOS) {
			e.capitulo = capitulo[i];
			capitulo[i]++;
			e.favor = capitulo[i] >= Morador.CAPITULOS;
		} else {
			e.capitulo = -1;
			encargosEntregues[i]++;
		}
		//o encargo seguinte é sorteado na hora (e o primeiro, logo depois do arco)
		encargo[i] = null;
		if (capitulo[i] >= Morador.CAPITULOS) {
			encargo[i] = m.sortearEncargo();
		}

		Abrigo.salvar();
		return e;
	}

	// ---- o Amuleto ----

	public static boolean podeEscolher( Final f ){
		return f.morador == null || arcoCompleto( f.morador );
	}

	public static boolean finalVisto( Final f ){
		Abrigo.carregar();
		return finais.contains( f );
	}

	public static int finaisVistos(){
		Abrigo.carregar();
		return finais.size();
	}

	public static void escolherFinal( Final f ){
		Abrigo.carregar();
		finais.add( f );
		amuletoPendente = false;
		Abrigo.salvar();
	}

	// ---- ciclo da cópia ----

	//chamado por Abrigo.inicioDaCopia: zera os contadores e, fora do Permamorte, aplica os favores
	public static void inicioDaCopia( Hero hero, boolean meta ){
		Copia.zerar();
		lembrar = meta;
		if (!meta) return;
		for (Morador m : Morador.values()) {
			if (arcoCompleto( m )) m.aplicarFavor( hero );
		}
	}

	//fragmentos a mais que voltam no fim da cópia (favor de Eco)
	public static int bonusDeFragmentos( int total ){
		if (total <= 0 || !arcoCompleto( Morador.ECO )) return 0;
		return (int)Math.ceil( total * Morador.BONUS_DO_FAVOR );
	}

	//chamado por Abrigo.fimDaCopia, fora do Permamorte
	public static void fimDaCopia( boolean vitoria ){
		verificar();
		if (vitoria) amuletoPendente = true;
	}

	private static boolean lembrar = false;

	//lembrete das missões em aberto quando a cópia chega ao primeiro andar
	public static void anunciar(){
		if (!lembrar) return;
		lembrar = false;
		if (!Abrigo.Copia.temMeta()) return;
		StringBuilder lista = new StringBuilder();
		for (Morador m : Morador.values()) {
			if (!m.presente() || !conhecido( m ) || cumprida( m )) continue;
			if (lista.length() > 0) lista.append( " " );
			lista.append( Messages.get( Moradores.class, "lembrete_item", m.nome(), missao( m ).texto() ) );
		}
		if (lista.length() > 0) {
			GLog.i( Messages.get( Moradores.class, "lembrete", lista.toString() ) );
		}
	}

	// ---- acontecimentos na masmorra ----

	public static void evento( Evento e ){
		switch (e){
			case SEIVA:     Copia.seivas++; break;
			case AMOSTRA:   Copia.amostras++; break;
			case ENXERTO:   Copia.enxertos++; break;
			case ROBO:      Copia.robos++; break;
			case MOD:       Copia.mods++; break;
		}
		verificar();
	}

	//Badges.validateBossSlain: o andar do chefe diz de que região ele era
	public static void chefeDerrotado( int andar ){
		if (andar % 5 == 0 && andar >= 5 && andar <= 20) {
			Copia.chefes |= 1 << (andar / 5);
			verificar();
		}
	}

	//confere as missões abertas contra a cópia em andamento; a missão cumprida fica marcada
	//no Abrigo na hora, então vale mesmo que a cópia morra logo depois
	public static void verificar(){
		Abrigo.carregar();
		Hero hero = Dungeon.hero;
		if (hero == null || Dungeon.level == null || !Abrigo.Copia.temMeta()) return;

		boolean mudou = false;
		for (Morador m : Morador.values()) {
			int i = m.ordinal();
			if (cumprida[i] || !conhecido( m ) || !m.presente()) continue;
			if (missao( m ).cumprida( hero )) {
				cumprida[i] = true;
				mudou = true;
				GLog.p( Messages.get( Moradores.class, "cumprida", m.nome(), missao( m ).recompensa ) );
				if (hero.sprite != null) {
					hero.sprite.showStatus( m.cor, Messages.get( Moradores.class, "status" ) );
				}
			}
		}
		if (mudou) {
			Sample.INSTANCE.play( Assets.Sounds.BADGE );
			Abrigo.salvar();
		}
	}

	// ---- arquivo do Abrigo ----

	private static final String CAPITULO    = "moradores_capitulo_";
	private static final String CUMPRIDA    = "moradores_cumprida_";
	private static final String CONHECIDO   = "moradores_conhecido_";
	private static final String ENCARGO     = "moradores_encargo_";
	private static final String ENTREGUES   = "moradores_entregues_";
	private static final String PENDENTE    = "amuleto_pendente";
	private static final String FINAIS      = "amuleto_finais";

	public static void carregar( Bundle b ){
		limpar();
		for (Morador m : Morador.values()) {
			int i = m.ordinal();
			capitulo[i]          = Math.max( 0, Math.min( Morador.CAPITULOS, b.getInt( CAPITULO + m.name() ) ) );
			cumprida[i]          = b.getBoolean( CUMPRIDA + m.name() );
			conhecido[i]         = b.getBoolean( CONHECIDO + m.name() );
			encargosEntregues[i] = b.getInt( ENTREGUES + m.name() );
			if (b.contains( ENCARGO + m.name() )) {
				encargo[i] = Missao.deBundle( b.getBundle( ENCARGO + m.name() ) );
			}
		}
		amuletoPendente = b.getBoolean( PENDENTE );
		if (b.contains( FINAIS )) {
			for (String nome : b.getStringArray( FINAIS )) {
				try {
					finais.add( Final.valueOf( nome ) );
				} catch (IllegalArgumentException e) {
					//final que não existe mais: ignora
				}
			}
		}
	}

	public static void salvar( Bundle b ){
		for (Morador m : Morador.values()) {
			int i = m.ordinal();
			b.put( CAPITULO + m.name(), capitulo[i] );
			b.put( CUMPRIDA + m.name(), cumprida[i] );
			b.put( CONHECIDO + m.name(), conhecido[i] );
			b.put( ENTREGUES + m.name(), encargosEntregues[i] );
			if (encargo[i] != null) b.put( ENCARGO + m.name(), encargo[i].bundle() );
		}
		b.put( PENDENTE, amuletoPendente );
		String[] nomes = new String[finais.size()];
		int j = 0;
		for (Final f : finais) nomes[j++] = f.name();
		b.put( FINAIS, nomes );
	}

	public static void limpar(){
		for (int i = 0; i < N; i++) {
			capitulo[i] = 0;
			cumprida[i] = false;
			conhecido[i] = false;
			encargo[i] = null;
			encargosEntregues[i] = 0;
		}
		amuletoPendente = false;
		finais.clear();
	}
}
