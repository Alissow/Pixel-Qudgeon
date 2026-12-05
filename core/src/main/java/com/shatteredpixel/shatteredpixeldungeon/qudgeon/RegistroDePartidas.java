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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mods.Mod;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mods.Mods;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Mutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PontosDeMutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.ModuloRobo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.NucleoDeRobo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.Oficina;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.Robo;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

//Histórico das cópias: cada partida que termina vira uma linha de JSON num arquivo local
//(classe, andar, causa da morte, mutações, enxertos, mods, robô, fragmentos, tempo...).
//Nada sai do aparelho sozinho: o jogador compartilha ou copia o texto pela janela WndHistorico
//e manda para quem vai ajustar os números. As chaves estão em docs/registro-de-partidas.md.
public class RegistroDePartidas {

	public static final String ARQUIVO = "partidas.dat";
	//sobe quando as chaves mudarem de sentido, para quem lê o texto saber
	public static final int FORMATO = 1;
	//partidas guardadas no aparelho (as mais antigas saem)
	public static final int MAXIMO = 300;
	//tamanho máximo do texto exportado: a janela de compartilhar do Android não aguenta muito mais
	public static final int LIMITE_TEXTO = 150000;
	//eventos guardados por partida (ganhar mutação, enxertar, instalar mod, montar robô)
	private static final int MAX_EVENTOS = 250;

	// ---- cópia em andamento: vai junto com o jogo salvo ----

	private static long inicio;
	private static float segundos;
	private static String abrigo;
	private static String corpoInicial;
	private static final ArrayList<String> andares = new ArrayList<>();
	private static final ArrayList<String> eventos = new ArrayList<>();
	private static final LinkedHashMap<String, Integer> usos = new LinkedHashMap<>();
	private static int ultimoAndar;
	//evita registrar a mesma morte duas vezes
	private static boolean registrada;

	//chamado por Dungeon.init(), depois que o Abrigo montou a cópia
	public static void inicio( Hero hero ){
		inicio = agora();
		segundos = 0;
		andares.clear();
		eventos.clear();
		usos.clear();
		ultimoAndar = 0;
		registrada = false;
		abrigo = fotoDoAbrigo();
		corpoInicial = corpo( hero, false );
	}

	//chamado quando a cópia chega a um andar mais fundo que todos os anteriores dela
	public static void chegou( int andar ){
		Hero h = Dungeon.hero;
		if (h == null || andar <= ultimoAndar) return;
		ultimoAndar = andar;
		andares.add( "[" + andar + "," + h.lvl + "," + (int)Statistics.duration + "," + (int)segundos
				+ "," + h.HP + "," + h.HT + "]" );
	}

	//tipo: mut, evo, enx, mod, robo, modulo
	public static void evento( String tipo, String nome ){
		if (Dungeon.hero == null || eventos.size() >= MAX_EVENTOS) return;
		StringBuilder sb = new StringBuilder( "[" );
		texto( sb, tipo );
		sb.append( ',' );
		texto( sb, nome );
		sb.append( ',' ).append( Dungeon.depth ).append( ',' ).append( (int)Statistics.duration ).append( ']' );
		eventos.add( sb.toString() );
	}

	public static void evento( String tipo, Class<?> c ){
		evento( tipo, c.getSimpleName() );
	}

	//um poder ativo (mutação ou enxerto) foi usado
	public static void usou( Class<?> poder ){
		String nome = poder.getSimpleName();
		Integer n = usos.get( nome );
		usos.put( nome, n == null ? 1 : n + 1 );
	}

	//tempo de tela na masmorra, chamado a cada quadro pela cena do jogo
	public static void tempo( float dt ){
		if (Dungeon.hero == null || !Dungeon.hero.isAlive() || registrada) return;
		segundos += Math.max( 0f, Math.min( dt, 1f ) );
	}

	private static final String INICIO     = "qudgeon_reg_inicio";
	private static final String SEGUNDOS   = "qudgeon_reg_segundos";
	private static final String ABRIGO     = "qudgeon_reg_abrigo";
	private static final String CORPO      = "qudgeon_reg_corpo";
	private static final String ANDARES    = "qudgeon_reg_andares";
	private static final String EVENTOS    = "qudgeon_reg_eventos";
	private static final String USOS_NOMES = "qudgeon_reg_usos_nomes";
	private static final String USOS_VEZES = "qudgeon_reg_usos_vezes";
	private static final String ULTIMO     = "qudgeon_reg_ultimo";

	public static void storeInBundle( Bundle bundle ){
		bundle.put( INICIO, inicio );
		bundle.put( SEGUNDOS, segundos );
		if (abrigo != null) bundle.put( ABRIGO, abrigo );
		if (corpoInicial != null) bundle.put( CORPO, corpoInicial );
		bundle.put( ANDARES, andares.toArray( new String[0] ) );
		bundle.put( EVENTOS, eventos.toArray( new String[0] ) );
		String[] nomes = new String[usos.size()];
		int[] vezes = new int[usos.size()];
		int i = 0;
		for (Map.Entry<String, Integer> e : usos.entrySet()) {
			nomes[i] = e.getKey();
			vezes[i] = e.getValue();
			i++;
		}
		bundle.put( USOS_NOMES, nomes );
		bundle.put( USOS_VEZES, vezes );
		bundle.put( ULTIMO, ultimoAndar );
	}

	public static void restoreFromBundle( Bundle bundle ){
		//jogos salvos antes do histórico não têm as chaves: o começo fica desconhecido (0)
		inicio          = bundle.contains( INICIO ) ? bundle.getLong( INICIO ) : 0;
		segundos        = bundle.getFloat( SEGUNDOS );
		abrigo          = bundle.contains( ABRIGO ) ? bundle.getString( ABRIGO ) : null;
		corpoInicial    = bundle.contains( CORPO ) ? bundle.getString( CORPO ) : null;
		andares.clear();
		if (bundle.contains( ANDARES )) {
			for (String s : bundle.getStringArray( ANDARES )) andares.add( s );
		}
		eventos.clear();
		if (bundle.contains( EVENTOS )) {
			for (String s : bundle.getStringArray( EVENTOS )) eventos.add( s );
		}
		usos.clear();
		if (bundle.contains( USOS_NOMES )) {
			String[] nomes = bundle.getStringArray( USOS_NOMES );
			int[] vezes = bundle.getIntArray( USOS_VEZES );
			for (int i = 0; i < nomes.length && i < vezes.length; i++) usos.put( nomes[i], vezes[i] );
		}
		ultimoAndar = bundle.getInt( ULTIMO );
		registrada  = false;
	}

	// ---- fim da cópia ----

	//chamado por Dungeon.fail e Dungeon.win, depois de Abrigo.fimDaCopia e antes do ranking
	//(que tira os buffs do herói, e com eles as mutações e os enxertos)
	public static void fim( boolean vitoria, Object causa ){
		Hero h = Dungeon.hero;
		if (registrada || h == null) return;
		registrada = true;

		try {
			String linha = linhaDaPartida( h, vitoria, causa );
			String resumo = resumoDaPartida( h, vitoria, causa );
			carregar();
			partidas.add( linha );
			resumos.add( resumo );
			//o envio é contado pela hora em que a partida terminou: com vários jogos salvos,
			//uma partida que começou antes pode terminar depois de um envio
			marcas.add( agora() );
			while (partidas.size() > MAXIMO) {
				partidas.remove( 0 );
				resumos.remove( 0 );
				marcas.remove( 0 );
			}
			salvar();
		} catch (Exception e) {
			//o histórico nunca pode atrapalhar o fim da partida
			ShatteredPixelDungeon.reportException( e );
		}
	}

	private static String linhaDaPartida( Hero h, boolean vitoria, Object causa ){
		Abrigo.Resultado r = Abrigo.ultima != null && Abrigo.ultima.copia == Abrigo.Copia.numero ? Abrigo.ultima : null;

		Obj o = new Obj();
		o.put( "n", Abrigo.Copia.numero );
		o.put( "ts", inicio );
		o.put( "ini", inicio > 0 ? data( inicio ) : null );
		o.put( "fim", data( agora() ) );
		o.put( "v", Game.version + "/" + Game.versionCode );
		o.put( "res", vitoria ? "vitoria" : "morte" );
		if (!vitoria) {
			Class<?> c = classeDaCausa( causa );
			o.put( "causa", c == null ? null : c.getSimpleName() );
			o.put( "causa_nome", nomeDaCausa( causa ) );
		}
		o.put( "classe", h.heroClass.name() );
		if (h.subClass != null && h.subClass != HeroSubClass.NONE) o.put( "sub", h.subClass.name() );
		if (h.armorAbility != null) o.put( "hab", h.armorAbility.getClass().getSimpleName() );
		o.put( "nv", h.lvl );
		o.put( "hp", Math.max( 0, h.HP ) );
		o.put( "ht", h.HT );
		o.put( "for", h.STR() );
		o.put( "andar", Math.max( Statistics.deepestFloor, Dungeon.depth ) );
		o.put( "morreu_em", Dungeon.depth );
		o.put( "inicio", Abrigo.Copia.andarInicial() );
		o.put( "turnos", (int)Statistics.duration );
		o.put( "seg", (int)segundos );
		o.put( "abates", Statistics.enemiesSlain );
		o.put( "ouro", Statistics.goldCollected );
		o.put( "comida", Statistics.foodEaten );
		o.put( "melhorias", Statistics.upgradesUsed );
		o.put( "perma", Abrigo.Copia.permamorte );
		if (Dungeon.challenges != 0) o.put( "desafios", Dungeon.challenges );
		if (Dungeon.daily) o.put( "diaria", true );
		if (Dungeon.customSeedText != null && !Dungeon.customSeedText.isEmpty()) o.put( "semente", true );

		if (r != null) {
			Obj f = new Obj();
			f.put( "col", r.coletados );
			f.put( "bonus", r.bonus );
			f.put( "total", r.total() );
			f.put( "abrigo", Abrigo.fragmentos );
			o.raw( "frag", f.fim() );
		}

		o.raw( "corpo", corpo( h, true ) );
		if (corpoInicial != null) o.raw( "corpo_ini", corpoInicial );
		o.put( "pm", PontosDeMutacao.pontos( h ) );
		o.put( "sucata", Oficina.sucata( h ) );

		o.raw( "equip", equipamento( h ) );
		String outros = modsNaMochila( h );
		if (outros != null) o.raw( "mods_mochila", outros );

		NucleoDeRobo n = Robo.nucleo();
		if (n != null) {
			Obj rb = new Obj();
			rb.put( "chassi", n.chassi.name() );
			ArrayList<String> mods = new ArrayList<>();
			for (ModuloRobo m : n.modulos) mods.add( m.name() );
			rb.raw( "modulos", textos( mods ) );
			rb.put( "vivo", Robo.ativo() != null );
			o.raw( "robo", rb.fim() );
		}

		if (!usos.isEmpty()) {
			Obj u = new Obj();
			for (Map.Entry<String, Integer> e : usos.entrySet()) u.put( e.getKey(), e.getValue() );
			o.raw( "usos", u.fim() );
		}
		o.raw( "andares", lista( andares ) );
		if (!eventos.isEmpty()) o.raw( "ev", lista( eventos ) );
		if (abrigo != null) o.raw( "abr", abrigo );

		return o.fim();
	}

	//mutações (com nível), defeitos e enxertos (com nível) do herói
	private static String corpo( Hero h, boolean completo ){
		Obj c = new Obj();
		Obj mut = new Obj();
		ArrayList<String> def = new ArrayList<>();
		for (Mutacao m : Mutacao.instancias( h )) {
			if (m.tipo() == Mutacao.Tipo.DEFEITO) {
				def.add( m.getClass().getSimpleName() );
			} else {
				mut.put( m.getClass().getSimpleName(), m.nivel );
			}
		}
		c.raw( "mut", mut.fim() );
		if (!def.isEmpty()) c.raw( "def", textos( def ) );

		Obj enx = new Obj();
		for (Enxerto e : Enxerto.doCorpo( h )) enx.put( e.getClass().getSimpleName(), e.nivel );
		c.raw( "enx", enx.fim() );
		if (completo) {
			c.put( "carga", Enxerto.carga( h ) );
			c.put( "estado", Enxerto.estado( h ).name() );
		}
		return c.fim();
	}

	private static String equipamento( Hero h ){
		Obj e = new Obj();
		e.raw( "arma", item( h.belongings.weapon() ) );
		if (h.belongings.secondWep() != null) e.raw( "arma2", item( h.belongings.secondWep() ) );
		e.raw( "armadura", item( h.belongings.armor() ) );
		e.raw( "artefato", item( h.belongings.artifact() ) );
		e.raw( "anel", item( h.belongings.ring() ) );
		e.raw( "extra", item( h.belongings.misc() ) );
		return e.fim();
	}

	//itens com mods que não estão equipados (varinhas, armas de arremesso, reservas)
	private static String modsNaMochila( Hero h ){
		ArrayList<String> lista = new ArrayList<>();
		for (Item it : h.belongings) {
			if (it == null || it.isEquipped( h )) continue;
			if (Mods.instalados( it ).isEmpty()) continue;
			lista.add( item( it ) );
		}
		return lista.isEmpty() ? null : lista( lista );
	}

	private static String item( Item it ){
		if (it == null) return "null";
		Obj o = new Obj();
		o.put( "i", it.getClass().getSimpleName() );
		if (it.level() != 0) o.put( "nv", it.level() );
		if (it.quantity() > 1) o.put( "qtd", it.quantity() );
		if (it instanceof Weapon && ((Weapon) it).enchantment != null) {
			o.put( "enc", ((Weapon) it).enchantment.getClass().getSimpleName() );
		}
		if (it instanceof Armor && ((Armor) it).glyph != null) {
			o.put( "enc", ((Armor) it).glyph.getClass().getSimpleName() );
		}
		if (it.cursed) o.put( "maldito", true );
		List<? extends Mod> mods = Mods.instalados( it );
		if (!mods.isEmpty()) {
			ArrayList<String> nomes = new ArrayList<>();
			for (Mod m : mods) nomes.add( m.name() );
			o.raw( "mods", textos( nomes ) );
		}
		return o.fim();
	}

	//o Abrigo como estava quando a cópia nasceu
	private static String fotoDoAbrigo(){
		Obj a = new Obj();
		a.put( "frag", Abrigo.fragmentos );
		a.put( "copias", Abrigo.copias );
		a.put( "recorde", Abrigo.recorde );
		a.put( "vitorias", Abrigo.vitorias );
		a.put( "moldes", Abrigo.moldesProntos() );
		a.put( "genoma", Abrigo.genoma == null ? null : Abrigo.genoma.getSimpleName() );
		Obj c = new Obj();
		for (Construcao k : Construcao.values()) c.put( k.name(), Abrigo.nivel( k ) );
		a.raw( "constr", c.fim() );
		return a.fim();
	}

	private static Class<?> classeDaCausa( Object causa ){
		if (causa == null) return null;
		return causa instanceof Class ? (Class<?>) causa : causa.getClass();
	}

	private static String nomeDaCausa( Object causa ){
		if (causa == null) return null;
		if (causa instanceof Char) return ((Char) causa).name();
		String nome = Messages.get( classeDaCausa( causa ), "name" );
		return nome.contains( Messages.NO_TEXT_FOUND ) ? null : nome;
	}

	//uma linha curta para a janela do histórico
	private static String resumoDaPartida( Hero h, boolean vitoria, Object causa ){
		String fimDela;
		if (vitoria) {
			fimDela = Messages.get( RegistroDePartidas.class, "vitoria" );
		} else {
			String nome = nomeDaCausa( causa );
			fimDela = nome == null ? Messages.get( RegistroDePartidas.class, "morte" ) : nome;
		}
		return Messages.get( RegistroDePartidas.class, "resumo",
				Abrigo.Copia.numero,
				Messages.capitalize( h.heroClass.title() ),
				h.lvl,
				Math.max( Statistics.deepestFloor, Dungeon.depth ),
				fimDela,
				Math.max( 1, Math.round( segundos / 60f ) ) );
	}

	// ---- arquivo do histórico ----

	private static boolean carregado = false;
	private static final ArrayList<String> partidas = new ArrayList<>();
	private static final ArrayList<String> resumos = new ArrayList<>();
	//hora em que cada partida terminou (o começo, que identifica a partida, fica no "ts" do JSON)
	private static final ArrayList<Long> marcas = new ArrayList<>();
	//fim da última partida que já foi compartilhada ou copiada
	private static long enviadoAte;

	private static final String PARTIDAS = "partidas";
	private static final String RESUMOS  = "resumos";
	private static final String MARCAS   = "fins";
	private static final String ENVIADO  = "enviado_ate";

	public static void carregar(){
		if (carregado) return;
		carregado = true;
		partidas.clear();
		resumos.clear();
		marcas.clear();
		enviadoAte = 0;
		try {
			Bundle b = FileUtils.bundleFromFile( ARQUIVO );
			String[] p = b.getStringArray( PARTIDAS );
			String[] r = b.contains( RESUMOS ) ? b.getStringArray( RESUMOS ) : new String[0];
			long[] m = b.contains( MARCAS ) ? b.getLongArray( MARCAS ) : new long[0];
			for (int i = 0; i < p.length; i++) {
				partidas.add( p[i] );
				resumos.add( i < r.length ? r[i] : "" );
				marcas.add( i < m.length ? m[i] : 0L );
			}
			enviadoAte = b.getLong( ENVIADO );
		} catch (IOException e) {
			//ainda não terminou nenhuma partida
		}
	}

	private static void salvar(){
		Bundle b = new Bundle();
		b.put( PARTIDAS, partidas.toArray( new String[0] ) );
		b.put( RESUMOS, resumos.toArray( new String[0] ) );
		long[] m = new long[marcas.size()];
		for (int i = 0; i < m.length; i++) m[i] = marcas.get( i );
		b.put( MARCAS, m );
		b.put( ENVIADO, enviadoAte );
		try {
			FileUtils.bundleToFile( ARQUIVO, b );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	public static int total(){
		carregar();
		return partidas.size();
	}

	//partidas que terminaram depois do último envio
	public static int novas(){
		carregar();
		int n = 0;
		for (long m : marcas) if (m > enviadoAte) n++;
		return n;
	}

	//as últimas partidas, da mais nova para a mais antiga
	public static ArrayList<String> ultimosResumos( int quantas ){
		carregar();
		ArrayList<String> r = new ArrayList<>();
		for (int i = resumos.size() - 1; i >= 0 && r.size() < quantas; i--) r.add( resumos.get( i ) );
		return r;
	}

	//o texto para compartilhar: cabeçalho comentado e uma partida por linha, das mais antigas para as mais novas.
	//Se passar do limite, ficam de fora as mais antigas.
	public static String texto(){
		carregar();
		int primeira = partidas.size();
		int tamanho = 0;
		while (primeira > 0 && tamanho + partidas.get( primeira - 1 ).length() + 1 <= LIMITE_TEXTO) {
			primeira--;
			tamanho += partidas.get( primeira ).length() + 1;
		}

		StringBuilder sb = new StringBuilder();
		sb.append( "# Pixel Qudgeon: histórico das cópias (formato " ).append( FORMATO ).append( ")\n" );
		sb.append( "# jogo " ).append( Game.version ).append( " build " ).append( Game.versionCode )
				.append( ", exportado em " ).append( data( agora() ) ).append( '\n' );
		int mostradas = partidas.size() - primeira;
		sb.append( "# " ).append( mostradas ).append( " partidas" );
		if (primeira > 0) sb.append( " (as " ).append( primeira ).append( " mais antigas ficaram de fora)" );
		sb.append( ", " ).append( novas() ).append( " novas desde o último envio\n" );
		sb.append( "# uma partida por linha em JSON; chaves explicadas em docs/registro-de-partidas.md\n" );
		for (int i = primeira; i < partidas.size(); i++) {
			sb.append( partidas.get( i ) ).append( '\n' );
		}
		return sb.toString();
	}

	public static void marcarEnviado(){
		carregar();
		for (long m : marcas) enviadoAte = Math.max( enviadoAte, m );
		salvar();
	}

	// ---- utilidades ----

	private static long agora(){
		return System.currentTimeMillis();
	}

	private static String data( long ms ){
		try {
			return new SimpleDateFormat( "yyyy-MM-dd HH:mm", Locale.ROOT ).format( new Date( ms ) );
		} catch (Exception e) {
			return Long.toString( ms );
		}
	}

	private static String lista( Collection<String> jsons ){
		StringBuilder sb = new StringBuilder( "[" );
		boolean primeiro = true;
		for (String s : jsons) {
			if (!primeiro) sb.append( ',' );
			primeiro = false;
			sb.append( s );
		}
		return sb.append( ']' ).toString();
	}

	private static String textos( Collection<String> valores ){
		StringBuilder sb = new StringBuilder( "[" );
		boolean primeiro = true;
		for (String s : valores) {
			if (!primeiro) sb.append( ',' );
			primeiro = false;
			texto( sb, s );
		}
		return sb.append( ']' ).toString();
	}

	private static void texto( StringBuilder sb, String s ){
		if (s == null) {
			sb.append( "null" );
			return;
		}
		sb.append( '"' );
		for (int i = 0; i < s.length(); i++) {
			char ch = s.charAt( i );
			switch (ch) {
				case '"':  sb.append( "\\\"" ); break;
				case '\\': sb.append( "\\\\" ); break;
				case '\n': sb.append( "\\n" ); break;
				case '\r': sb.append( "\\r" ); break;
				case '\t': sb.append( "\\t" ); break;
				default:
					if (ch < 0x20) {
						String hex = Integer.toHexString( ch );
						sb.append( "\\u" );
						for (int k = hex.length(); k < 4; k++) sb.append( '0' );
						sb.append( hex );
					} else {
						sb.append( ch );
					}
			}
		}
		sb.append( '"' );
	}

	//objeto JSON montado na ordem das chaves, para o texto ficar fácil de ler
	private static class Obj {
		private final StringBuilder sb = new StringBuilder( "{" );
		private boolean primeiro = true;

		private Obj chave( String k ){
			if (!primeiro) sb.append( ',' );
			primeiro = false;
			texto( sb, k );
			sb.append( ':' );
			return this;
		}

		Obj put( String k, String v ){
			chave( k );
			texto( sb, v );
			return this;
		}

		Obj put( String k, long v ){
			chave( k ).sb.append( v );
			return this;
		}

		Obj put( String k, boolean v ){
			chave( k ).sb.append( v );
			return this;
		}

		Obj raw( String k, String json ){
			chave( k ).sb.append( json == null ? "null" : json );
			return this;
		}

		String fim(){
			return sb.toString() + "}";
		}
	}
}
