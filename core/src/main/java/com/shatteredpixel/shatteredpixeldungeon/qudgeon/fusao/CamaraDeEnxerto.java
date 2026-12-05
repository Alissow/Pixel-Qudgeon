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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Abrigo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.Construcao;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.HashSet;

//A Câmara de Enxerto do Abrigo: a ponte da fusão entre as cópias.
//Todo bicho de quem uma cópia pegou amostra fica com o tecido registrado (mesmo antes de construir).
//Com a Câmara construída, o jogador escolhe tecidos registrados e a próxima cópia nasce com eles:
//nv 1 uma amostra na mochila, nv 2 o enxerto já costurado, nv 3 dois enxertos costurados.
//O estado fica dentro do arquivo do Abrigo; Abrigo.carregar/salvar chamam carregar/salvar daqui.
public class CamaraDeEnxerto {

	private static final HashSet<Class<? extends Enxerto>> registrados = new HashSet<>();
	//em ordem de escolha: quando falta vaga, sai o mais antigo
	private static final ArrayList<Class<? extends Enxerto>> escolhidos = new ArrayList<>();

	//o que a cópia que acabou de nascer recebeu, para avisar quando a cena do jogo abrir
	private static String aviso = null;

	// ---- registro ----

	public static boolean registrado( Class<? extends Enxerto> c ){
		Abrigo.carregar();
		return registrados.contains( c );
	}

	public static int quantosRegistrados(){
		int n = 0;
		for (Class<? extends Enxerto> c : Enxerto.TODOS) {
			if (registrado( c )) n++;
		}
		return n;
	}

	//modo Permamorte desliga o Abrigo: nada volta da cópia, nem o registro dos tecidos
	public static void registrar( Class<? extends Enxerto> c, boolean avisar ){
		if (c == null || !Abrigo.Copia.temMeta()) return;
		if (registrado( c )) return;
		registrados.add( c );
		Abrigo.salvar();
		if (avisar) {
			GLog.p( Messages.get( CamaraDeEnxerto.class, "registrou", Enxerto.exemplo( c ).nomeDoBicho() ) );
		}
	}

	//quando a cópia termina, o que estiver no corpo também fica registrado
	public static void registrarCorpo( Hero hero ){
		for (Enxerto e : Enxerto.doCorpo( hero )) {
			registrar( e.getClass(), false );
		}
	}

	// ---- escolha para as próximas cópias ----

	public static int nivel(){
		return Abrigo.nivel( Construcao.CAMARA );
	}

	//quantos tecidos a próxima cópia leva
	public static int vagas(){
		switch (nivel()){
			case 0: return 0;
			case 1: case 2: return 1;
			default: return 2;
		}
	}

	//do nível 2 em diante a cópia já nasce com o enxerto costurado, sem precisar de Cuba
	public static boolean nasceEnxertado(){
		return nivel() >= 2;
	}

	public static boolean escolhido( Class<? extends Enxerto> c ){
		return escolhidos().contains( c );
	}

	//os escolhidos que valem agora: registrados, cabendo nas vagas
	public static ArrayList<Class<? extends Enxerto>> escolhidos(){
		Abrigo.carregar();
		ArrayList<Class<? extends Enxerto>> result = new ArrayList<>();
		int vagas = vagas();
		//os mais novos têm preferência quando a Câmara tem menos vagas do que escolhas guardadas
		for (int i = escolhidos.size() - 1; i >= 0 && result.size() < vagas; i--) {
			Class<? extends Enxerto> c = escolhidos.get( i );
			if (registrados.contains( c )) result.add( 0, c );
		}
		return result;
	}

	//os tecidos que sairiam se este fosse escolhido agora (vazio se nenhum)
	public static ArrayList<Class<? extends Enxerto>> substituidos( Class<? extends Enxerto> c ){
		ArrayList<Class<? extends Enxerto>> saem = new ArrayList<>();
		if (escolhido( c )) return saem;
		ArrayList<Class<? extends Enxerto>> atuais = escolhidos();
		Enxerto novo = Enxerto.exemplo( c );
		for (Class<? extends Enxerto> e : atuais) {
			Enxerto velho = Enxerto.exemplo( e );
			//a mesma parte do corpo não cabe duas vezes, e tecido de chefe é forte demais para dois na mesma cópia
			if (velho.parte() == novo.parte() || (novo.raro() && velho.raro())) saem.add( e );
		}
		if (atuais.size() - saem.size() >= vagas()) {
			for (Class<? extends Enxerto> e : atuais) {
				if (!saem.contains( e )) {
					saem.add( e );
					break;
				}
			}
		}
		return saem;
	}

	//o primeiro tecido que sairia, ou null
	public static Class<? extends Enxerto> substituido( Class<? extends Enxerto> c ){
		ArrayList<Class<? extends Enxerto>> saem = substituidos( c );
		return saem.isEmpty() ? null : saem.get( 0 );
	}

	public static void escolher( Class<? extends Enxerto> c ){
		if (!registrado( c ) || vagas() == 0 || escolhido( c )) return;
		ArrayList<Class<? extends Enxerto>> atuais = escolhidos();
		atuais.removeAll( substituidos( c ) );
		atuais.add( c );
		escolhidos.clear();
		escolhidos.addAll( atuais );
		Abrigo.salvar();
	}

	public static void tirar( Class<? extends Enxerto> c ){
		Abrigo.carregar();
		if (escolhidos.remove( c )) Abrigo.salvar();
	}

	//texto curto para a linha da Câmara no Abrigo
	public static String resumo(){
		if (nivel() <= 0) return null;
		ArrayList<Class<? extends Enxerto>> lista = escolhidos();
		if (lista.isEmpty()) {
			return Messages.get( CamaraDeEnxerto.class, quantosRegistrados() == 0 ? "resumo_sem_registro" : "resumo_escolha" );
		}
		StringBuilder nomes = new StringBuilder();
		for (Class<? extends Enxerto> c : lista) {
			if (nomes.length() > 0) nomes.append( ", " );
			nomes.append( nasceEnxertado() ? Enxerto.exemplo( c ).name() : Enxerto.exemplo( c ).nomeDoBicho() );
		}
		return Messages.get( CamaraDeEnxerto.class, nasceEnxertado() ? "resumo_enxertos" : "resumo_amostra", nomes );
	}

	//a Câmara está construída, tem tecido registrado e nada escolhido: o Abrigo chama a atenção
	public static boolean esperandoEscolha(){
		return vagas() > 0 && escolhidos().isEmpty() && quantosRegistrados() > 0;
	}

	// ---- início da cópia ----

	//chamado por Abrigo.inicioDaCopia (só fora do modo Permamorte), depois que a classe montou o herói
	public static void aplicar( Hero hero ){
		aviso = null;
		ArrayList<Class<? extends Enxerto>> lista = escolhidos();
		if (lista.isEmpty()) return;

		StringBuilder nomes = new StringBuilder();
		if (nasceEnxertado()) {
			for (Class<? extends Enxerto> c : lista) {
				if (Enxerto.naParte( hero, Enxerto.exemplo( c ).parte() ) != null) continue;
				Enxerto e = Buff.affect( hero, c );
				e.nivel = 1;
				e.quando = 0;
				e.aoMudar( hero );
				e.sincronizarPoder( hero );
				if (nomes.length() > 0) nomes.append( ", " );
				nomes.append( e.name() );
			}
			if (nomes.length() > 0) {
				Buff.affect( hero, CargaQuimerica.class );
				aviso = Messages.get( CamaraDeEnxerto.class, "nasceu_enxertado", nomes );
			}
		} else {
			for (Class<? extends Enxerto> c : lista) {
				new Amostra( c ).collect();
				if (nomes.length() > 0) nomes.append( ", " );
				nomes.append( Enxerto.exemplo( c ).nomeDoBicho() );
			}
			aviso = Messages.get( CamaraDeEnxerto.class, "nasceu_amostra", nomes );
		}
	}

	//chamado quando a cena do jogo abre o primeiro andar da cópia
	public static void anunciar(){
		if (aviso == null || Dungeon.hero == null) return;
		GLog.p( aviso );
		aviso = null;
	}

	// ---- arquivo do Abrigo ----

	private static final String REGISTRADOS = "camara_registrados";
	private static final String ESCOLHIDOS  = "camara_escolhidos";

	public static void carregar( Bundle b ){
		limpar();
		if (b.contains( REGISTRADOS )) {
			for (Class c : b.getClassArray( REGISTRADOS )) {
				Class<? extends Enxerto> e = comoEnxerto( c );
				if (e != null) registrados.add( e );
			}
		}
		if (b.contains( ESCOLHIDOS )) {
			for (Class c : b.getClassArray( ESCOLHIDOS )) {
				Class<? extends Enxerto> e = comoEnxerto( c );
				if (e != null && !escolhidos.contains( e )) escolhidos.add( e );
			}
		}
	}

	public static void salvar( Bundle b ){
		b.put( REGISTRADOS, registrados.toArray( new Class[0] ) );
		b.put( ESCOLHIDOS, escolhidos.toArray( new Class[0] ) );
	}

	public static void limpar(){
		registrados.clear();
		escolhidos.clear();
	}

	@SuppressWarnings("unchecked")
	private static Class<? extends Enxerto> comoEnxerto( Class c ){
		if (c != null && Enxerto.class.isAssignableFrom( c )) {
			return (Class<? extends Enxerto>) c;
		}
		return null;
	}
}
