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

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CamaraDeEnxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.itens.SeivaMutagenica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;

//O Abrigo é a progressão que sobrevive à morte: Fragmentos de Memória guardados,
//construções compradas com eles, os moldes de classe do Tanque de Impressão,
//o genoma (1 mutação herdada) e as estatísticas das cópias.
//Fica num arquivo próprio, separado dos jogos salvos, como as medalhas do Shattered.
public class Abrigo {

	public static final String ARQUIVO = "abrigo.dat";

	public static final int FRAGMENTOS_INICIAIS = 5;
	public static final int BONUS_VITORIA       = 30;
	//chance de um inimigo que ainda dá experiência soltar um fragmento
	public static final float CHANCE_FRAGMENTO  = 0.10f;
	//fração a mais de fragmentos por desafio ativo na cópia
	public static final float BONUS_POR_DESAFIO = 0.10f;

	private static boolean carregado = false;

	public static int fragmentos;
	private static final int[] niveis = new int[Construcao.values().length];
	//classes cujo molde já foi restaurado (o Guerreiro vem pronto e não entra aqui)
	private static final HashSet<HeroClass> moldes = new HashSet<>();
	public static int copias;
	public static int recorde;
	public static int vitorias;
	public static boolean permamorte;
	public static Class<? extends Mutacao> genoma;
	//parada do Elevador escolhida para as próximas cópias (0 = sem elevador, andar 1)
	public static int parada;

	//resumo da última cópia que terminou, usado na janela de fim e na escolha do genoma
	public static Resultado ultima;

	public static class Resultado {
		public int copia;
		public boolean vitoria;
		public boolean permamorte;
		public int andar;
		public int coletados;
		public int bonus;
		public ArrayList<Class<? extends Mutacao>> mutacoes = new ArrayList<>();
		public boolean genomaDecidido;

		public int total(){
			return permamorte ? 0 : coletados + bonus;
		}

		public boolean escolhaPendente(){
			return !genomaDecidido && !mutacoes.isEmpty();
		}
	}

	//estado da cópia em andamento, guardado junto com o jogo salvo
	public static class Copia {
		public static int numero;
		public static int fragmentos;
		public static boolean permamorte;
		//andar onde a cópia começou (o Elevador pode deixá-la mais fundo)
		public static int inicio = 1;
		//evita creditar a mesma morte duas vezes
		private static boolean encerrada;

		private static final String NUMERO      = "qudgeon_copia";
		private static final String FRAGMENTOS  = "qudgeon_fragmentos";
		private static final String PERMAMORTE  = "qudgeon_permamorte";
		private static final String INICIO      = "qudgeon_inicio";

		public static void storeInBundle( Bundle bundle ){
			bundle.put( NUMERO, numero );
			bundle.put( FRAGMENTOS, fragmentos );
			bundle.put( PERMAMORTE, permamorte );
			bundle.put( INICIO, inicio );
			Moradores.Copia.storeInBundle( bundle );
		}

		public static void restoreFromBundle( Bundle bundle ){
			numero      = bundle.getInt( NUMERO );
			fragmentos  = bundle.getInt( FRAGMENTOS );
			permamorte  = bundle.getBoolean( PERMAMORTE );
			//jogos salvos antes do Elevador não têm a chave: começaram no andar 1
			inicio      = bundle.contains( INICIO ) ? bundle.getInt( INICIO ) : 1;
			encerrada   = false;
			Moradores.Copia.restoreFromBundle( bundle );
		}

		public static int andarInicial(){
			return Math.max( 1, inicio );
		}

		public static boolean temMeta(){
			return !permamorte;
		}
	}

	// ---- nível das construções ----

	public static int nivel( Construcao c ){
		carregar();
		return niveis[c.ordinal()];
	}

	public static int custo( Construcao c ){
		return c.custo( nivel(c) );
	}

	public static boolean podeMelhorar( Construcao c ){
		int custo = custo(c);
		return custo > 0 && fragmentos >= custo;
	}

	public static boolean melhorar( Construcao c ){
		if (!podeMelhorar(c)) return false;
		fragmentos -= custo(c);
		niveis[c.ordinal()]++;
		salvar();
		return true;
	}

	//quantos registros da história o Arquivo já liberou
	public static int registrosLiberados(){
		switch (nivel(Construcao.ARQUIVO)){
			case 0: default: return 1;
			case 1: return 3;
			case 2: return 5;
			case 3: return TOTAL_REGISTROS;
		}
	}

	public static final int TOTAL_REGISTROS = 8;

	//quantas mutações uma Seiva Mutagênica oferece para escolher
	public static int escolhasDaSeiva(){
		if (Copia.temMeta() && nivel(Construcao.ESTUFA) >= 2) return 3;
		return 2;
	}

	// ---- moldes do Tanque de Impressão: é assim que as classes são liberadas ----

	//custo do próximo molde, pelo número de moldes já restaurados: quem escolhe a ordem é o jogador
	private static final int[] CUSTOS_MOLDE = {6, 10, 15, 20, 30};

	public static boolean temMolde( HeroClass cl ){
		if (cl == HeroClass.WARRIOR) return true;
		carregar();
		return moldes.contains( cl );
	}

	//moldes prontos, contando o Guerreiro
	public static int moldesProntos(){
		carregar();
		return 1 + moldes.size();
	}

	//a medalha de desbloqueio do Shattered virou a pista da classe: ganhá-la deixa o molde pela metade
	public static Badges.Badge medalhaDaPista( HeroClass cl ){
		switch (cl){
			case MAGE:      return Badges.Badge.UNLOCK_MAGE;
			case ROGUE:     return Badges.Badge.UNLOCK_ROGUE;
			case HUNTRESS:  return Badges.Badge.UNLOCK_HUNTRESS;
			case DUELIST:   return Badges.Badge.UNLOCK_DUELIST;
			case CLERIC:    return Badges.Badge.UNLOCK_CLERIC;
			default:        return null;
		}
	}

	public static boolean temPista( HeroClass cl ){
		Badges.Badge medalha = medalhaDaPista( cl );
		if (medalha == null) return false;
		Badges.loadGlobal();
		return Badges.isUnlocked( medalha );
	}

	//-1 quando o molde já está pronto
	public static int custoMolde( HeroClass cl ){
		if (temMolde( cl )) return -1;
		int custo = CUSTOS_MOLDE[Math.min( moldes.size(), CUSTOS_MOLDE.length - 1 )];
		if (temPista( cl )) custo = (custo + 1) / 2;
		return custo;
	}

	public static boolean podeRestaurar( HeroClass cl ){
		int custo = custoMolde( cl );
		return custo > 0 && fragmentos >= custo;
	}

	public static boolean algumMoldeAoAlcance(){
		for (HeroClass cl : HeroClass.values()) {
			if (podeRestaurar( cl )) return true;
		}
		return false;
	}

	//o molde mais barato que ainda falta, ou -1 se todos estão prontos
	public static int menorCustoDeMolde(){
		int menor = -1;
		for (HeroClass cl : HeroClass.values()) {
			int custo = custoMolde( cl );
			if (custo > 0 && (menor < 0 || custo < menor)) menor = custo;
		}
		return menor;
	}

	public static boolean restaurarMolde( HeroClass cl ){
		if (!podeRestaurar( cl )) return false;
		fragmentos -= custoMolde( cl );
		moldes.add( cl );
		salvar();
		return true;
	}

	// ---- ciclo de uma cópia ----

	//chamado por Dungeon.init(), depois que a classe montou o herói
	public static void inicioDaCopia( Hero hero ){
		carregar();

		copias++;
		Copia.numero = copias;
		Copia.fragmentos = 0;
		Copia.permamorte = permamorte;
		Copia.encerrada = false;

		//uma escolha de genoma não feita expira quando a próxima cópia nasce
		ultima = null;

		Copia.inicio = 1;
		if (!permamorte) {
			//o Elevador vem antes das outras construções: ele troca a armadura que a Bancada melhora
			int andar = Elevador.andarDaProxima();
			if (andar > 1) {
				Elevador.equipar( hero, andar );
				Copia.inicio = andar;
				Dungeon.depth = andar;
			}
			aplicarConstrucoes( hero );
			if (genoma != null) {
				Buff.affect( hero, genoma );
			}
		}
		//contadores das missões dos moradores e, fora do Permamorte, os favores de quem terminou o arco
		Moradores.inicioDaCopia( hero, !permamorte );

		salvar();
	}

	private static void aplicarConstrucoes( Hero hero ){
		int enfermaria = nivel(Construcao.ENFERMARIA);
		if (enfermaria > 0) {
			hero.HTBoost += 3 * enfermaria;
			hero.updateHT( true );
		}

		int bancada = nivel(Construcao.BANCADA);
		if (bancada >= 1 && hero.belongings.armor != null) {
			hero.belongings.armor.upgrade();
		}
		if (bancada >= 2 && hero.belongings.weapon != null) {
			hero.belongings.weapon.upgrade();
		}
		if (bancada >= 3) {
			new ScrollOfUpgrade().identify().collect();
		}

		int estufa = nivel(Construcao.ESTUFA);
		if (estufa >= 1) {
			new SeivaMutagenica().quantity( estufa >= 3 ? 2 : 1 ).collect();
		}

		CamaraDeEnxerto.aplicar( hero );
	}

	//chamado quando a cópia morre (Dungeon.fail) ou vence (Dungeon.win)
	public static void fimDaCopia( boolean vitoria ){
		if (Copia.encerrada || Dungeon.hero == null) return;
		Copia.encerrada = true;
		carregar();

		Resultado r = new Resultado();
		r.copia = Copia.numero;
		r.vitoria = vitoria;
		r.permamorte = Copia.permamorte;
		r.andar = Math.max( Statistics.deepestFloor, Dungeon.depth );
		r.coletados = Copia.fragmentos;
		//o bônus conta só os andares que a cópia percorreu: descer de elevador não rende fragmentos
		r.bonus = Math.max( 0, r.andar - Copia.andarInicial() + 1 ) + (vitoria ? BONUS_VITORIA : 0);
		if (!r.permamorte) {
			//defeitos não vão para o genoma
			for (Class<? extends Mutacao> m : Mutacao.doCorpo( Dungeon.hero )) {
				if (Mutacao.exemplo( m ).tipo() != Mutacao.Tipo.DEFEITO) r.mutacoes.add( m );
			}
			CamaraDeEnxerto.registrarCorpo( Dungeon.hero );
			//desafios do Shattered valem para o Abrigo: cada um ativo rende 10% a mais (palpite de Claude)
			int desafios = Challenges.activeChallenges();
			if (desafios > 0) {
				r.bonus += Math.round( (r.coletados + r.bonus) * BONUS_POR_DESAFIO * desafios );
			}
			//favor de Eco e o Amuleto que uma vitória traz para o Abrigo
			r.bonus += Moradores.bonusDeFragmentos( r.coletados + r.bonus );
			Moradores.fimDaCopia( vitoria );
		}
		r.genomaDecidido = r.mutacoes.isEmpty();

		fragmentos += r.total();
		recorde = Math.max( recorde, r.andar );
		if (vitoria) vitorias++;

		ultima = r;
		salvar();
	}

	public static void gravarGenoma( Class<? extends Mutacao> mutacao ){
		carregar();
		genoma = mutacao;
		if (ultima != null) ultima.genomaDecidido = true;
		salvar();
	}

	public static void manterGenoma(){
		carregar();
		if (ultima != null) ultima.genomaDecidido = true;
		salvar();
	}

	public static void permamorte( boolean valor ){
		carregar();
		permamorte = valor;
		salvar();
	}

	// ---- Elevador ----

	public static void escolherParada( int p ){
		carregar();
		parada = Math.max( 0, Math.min( p, Elevador.PARADAS.length - 1 ) );
		salvar();
	}

	//chamado quando uma cópia chega a um andar mais fundo que todos os anteriores dela,
	//para o recorde (que libera as paradas do Elevador) valer mesmo antes da cópia morrer
	public static void alcancou( int andar ){
		carregar();
		if (andar > recorde) {
			recorde = andar;
			salvar();
		}
	}

	// ---- arquivo ----

	private static final String FRAGMENTOS  = "fragmentos";
	private static final String NIVEL       = "nivel_";
	private static final String COPIAS      = "copias";
	private static final String RECORDE     = "recorde";
	private static final String VITORIAS    = "vitorias";
	private static final String PERMAMORTE  = "permamorte";
	private static final String GENOMA      = "genoma";
	private static final String MOLDES      = "moldes";
	private static final String PARADA      = "parada";
	private static final String ULTIMA      = "ultima";

	private static final String R_COPIA     = "copia";
	private static final String R_VITORIA   = "vitoria";
	private static final String R_PERMA     = "permamorte";
	private static final String R_ANDAR     = "andar";
	private static final String R_COLETADOS = "coletados";
	private static final String R_BONUS     = "bonus";
	private static final String R_MUTACOES  = "mutacoes";
	private static final String R_DECIDIDO  = "decidido";

	public static void carregar(){
		if (carregado) return;
		carregado = true;

		try {
			Bundle b = FileUtils.bundleFromFile( ARQUIVO );
			fragmentos = b.getInt( FRAGMENTOS );
			for (Construcao c : Construcao.values()) {
				niveis[c.ordinal()] = Math.min( Construcao.NIVEL_MAX, b.getInt( NIVEL + c.name() ) );
			}
			copias      = b.getInt( COPIAS );
			recorde     = b.getInt( RECORDE );
			vitorias    = b.getInt( VITORIAS );
			permamorte  = b.getBoolean( PERMAMORTE );
			genoma      = b.contains( GENOMA ) ? comoMutacao( b.getClass( GENOMA ) ) : null;

			moldes.clear();
			if (b.contains( MOLDES )) {
				for (String nome : b.getStringArray( MOLDES )) {
					try {
						HeroClass cl = HeroClass.valueOf( nome );
						if (cl != HeroClass.WARRIOR) moldes.add( cl );
					} catch (IllegalArgumentException e) {
						//classe que não existe mais: ignora
					}
				}
			}
			parada      = b.getInt( PARADA );

			ultima = null;
			if (b.contains( ULTIMA )) {
				Bundle u = b.getBundle( ULTIMA );
				Resultado r = new Resultado();
				r.copia         = u.getInt( R_COPIA );
				r.vitoria       = u.getBoolean( R_VITORIA );
				r.permamorte    = u.getBoolean( R_PERMA );
				r.andar         = u.getInt( R_ANDAR );
				r.coletados     = u.getInt( R_COLETADOS );
				r.bonus         = u.getInt( R_BONUS );
				if (u.contains( R_MUTACOES )) {
					for (Class c : u.getClassArray( R_MUTACOES )) {
						Class<? extends Mutacao> m = comoMutacao( c );
						if (m != null) r.mutacoes.add( m );
					}
				}
				r.genomaDecidido = u.getBoolean( R_DECIDIDO );
				ultima = r;
			}

			CamaraDeEnxerto.carregar( b );
			Moradores.carregar( b );

		} catch (IOException e) {
			//primeira vez: o Abrigo começa com alguns fragmentos para a primeira construção
			fragmentos = FRAGMENTOS_INICIAIS;
			for (int i = 0; i < niveis.length; i++) niveis[i] = 0;
			copias = recorde = vitorias = 0;
			permamorte = false;
			genoma = null;
			moldes.clear();
			parada = 0;
			ultima = null;
			CamaraDeEnxerto.limpar();
			Moradores.limpar();
		}
	}

	public static void salvar(){
		Bundle b = new Bundle();
		b.put( FRAGMENTOS, fragmentos );
		for (Construcao c : Construcao.values()) {
			b.put( NIVEL + c.name(), niveis[c.ordinal()] );
		}
		b.put( COPIAS, copias );
		b.put( RECORDE, recorde );
		b.put( VITORIAS, vitorias );
		b.put( PERMAMORTE, permamorte );
		if (genoma != null) b.put( GENOMA, genoma );

		String[] nomes = new String[moldes.size()];
		int i = 0;
		for (HeroClass cl : moldes) nomes[i++] = cl.name();
		b.put( MOLDES, nomes );
		b.put( PARADA, parada );

		if (ultima != null) {
			Bundle u = new Bundle();
			u.put( R_COPIA, ultima.copia );
			u.put( R_VITORIA, ultima.vitoria );
			u.put( R_PERMA, ultima.permamorte );
			u.put( R_ANDAR, ultima.andar );
			u.put( R_COLETADOS, ultima.coletados );
			u.put( R_BONUS, ultima.bonus );
			u.put( R_MUTACOES, ultima.mutacoes.toArray( new Class[0] ) );
			u.put( R_DECIDIDO, ultima.genomaDecidido );
			b.put( ULTIMA, u );
		}

		CamaraDeEnxerto.salvar( b );
		Moradores.salvar( b );

		try {
			FileUtils.bundleToFile( ARQUIVO, b );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	@SuppressWarnings("unchecked")
	private static Class<? extends Mutacao> comoMutacao( Class c ){
		if (c != null && Mutacao.class.isAssignableFrom( c )) {
			return (Class<? extends Mutacao>) c;
		}
		return null;
	}

	//para testes e para o botão de zerar
	public static void zerar(){
		FileUtils.deleteFile( ARQUIVO );
		carregado = false;
		carregar();
	}
}
