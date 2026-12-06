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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes;

import com.shatteredpixel.shatteredpixeldungeon.qudgeon.moradores.Moradores;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.SonsQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.RegistroDePartidas;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.efeitos.MutacaoFX;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.IconesQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.ui.MutacaoIndicator;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

//Uma mutação é um buff permanente do corpo da cópia: sempre traz um benefício e um custo.
//Mutações físicas e mentais sobem de nível com Pontos de Mutação (ganhos ao subir de nível);
//defeitos só têm custo, e quem aceita um ganha pontos na hora.
//Os efeitos ficam nos pontos do jogo que cada uma altera, reunidos em qudgeon.Ganchos.
public abstract class Mutacao extends Buff {

	public enum Tipo {
		FISICA  ( 0x7FD957 ),
		MENTAL  ( 0xB98CFF ),
		DEFEITO ( 0xE0604F );

		public final int cor;

		Tipo( int cor ){
			this.cor = cor;
		}

		public String nome(){
			return Messages.get( Mutacao.class, "tipo_" + name().toLowerCase() );
		}
	}

	//a parte do corpo que a mutação ocupa. Hoje é só informativa; serve de base para
	//as fusões com criaturas (cada parte poderá vir de um bicho e ter sprite próprio)
	public enum Parte {
		CABECA, OLHOS, PELE, BRACOS, PERNAS, COSTAS, ORGAOS, MENTE;

		public String nome(){
			return Messages.get( Mutacao.class, "parte_" + name().toLowerCase() );
		}
	}

	public static final int NIVEL_MAX = 5;
	//pontos que um defeito dá ao ser aceito
	public static final int PONTOS_DO_DEFEITO = 3;

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	public int nivel = 1;

	//todas as mutações que a seiva pode dar, na ordem em que aparecem nas listas
	public static final ArrayList<Class<? extends Mutacao>> TODAS = new ArrayList<>(Arrays.asList(
			//físicas
			PeleDeCasca.class,
			OlhosDeBrasa.class,
			Fotossintese.class,
			MembranaDeEco.class,
			EspinhosDorsais.class,
			CoracaoDuplo.class,
			PernasDeMola.class,
			GlandulaCorrosiva.class,
			OrgaoEletrico.class,
			PeleCamaleonica.class,
			AsasDeMembrana.class,
			GarrasEscavadoras.class,
			//mentais
			Precognicao.class,
			PulsoTelecinetico.class,
			Lampejo.class,
			PavorProjetado.class,
			Discordia.class,
			Pirocinese.class,
			Criocinese.class,
			Clarividencia.class
	));

	public static final ArrayList<Class<? extends Mutacao>> DEFEITOS = new ArrayList<>(Arrays.asList(
			OssosFrageis.class,
			MetabolismoAcelerado.class,
			Miopia.class,
			Tremores.class
	));

	public abstract Tipo tipo();

	public abstract Parte parte();

	//posição do ícone no atlas de ícones do Qudgeon
	public abstract int icone();

	public boolean ativa(){
		return false;
	}

	//parte desenhada junto com o herói (CamadasDoCorpo), ou -1. Os enxertos são desenhados por cima.
	public int camada(){
		return -1;
	}

	//pele trocada nas folhas do herói ("casca"), ou null. Um enxerto de pele tem prioridade.
	public String pele(){
		return null;
	}

	public int nivelMax(){
		return tipo() == Tipo.DEFEITO ? 1 : NIVEL_MAX;
	}

	// ---- textos ----

	//números do benefício no nível pedido, na ordem dos %s da chave "beneficio"
	protected Object[] argsBeneficio( int nivel ){
		return new Object[0];
	}

	protected Object[] argsCusto(){
		return new Object[0];
	}

	public String beneficio( int nivel ){
		return Messages.get( this, "beneficio", argsBeneficio( nivel ) );
	}

	public String custo(){
		return Messages.get( this, "custo", argsCusto() );
	}

	@Override
	public String name() {
		return Messages.get( this, "name" );
	}

	@Override
	public int icon() {
		//as mutações ficam no indicador próprio, não na barra de buffs
		return BuffIndicator.NONE;
	}

	@Override
	public String desc() {
		StringBuilder sb = new StringBuilder();
		sb.append( "_" ).append( tipo().nome() ).append( "_ - " ).append( parte().nome() );
		if (nivelMax() > 1) {
			sb.append( " - " ).append( Messages.get( Mutacao.class, "nivel", nivel, nivelMax() ) );
		}
		sb.append( "\n\n" );
		if (tipo() != Tipo.DEFEITO) {
			sb.append( beneficio( nivel ) ).append( "\n\n" );
		}
		sb.append( Messages.get( Mutacao.class, "custo", custo() ) );
		if (nivel < nivelMax()) {
			sb.append( "\n\n" ).append( Messages.get( Mutacao.class, "proximo", beneficio( nivel + 1 ) ) );
		}
		return sb.toString();
	}

	// ---- evolução ----

	//Pontos de Mutação para subir do nível atual para o próximo
	public int custoEvolucao(){
		return nivel;
	}

	public boolean podeEvoluir( Hero hero ){
		return nivel < nivelMax() && PontosDeMutacao.pontos( hero ) >= custoEvolucao();
	}

	public void evoluir( Hero hero ){
		if (!podeEvoluir( hero )) return;
		PontosDeMutacao.gastar( hero, custoEvolucao() );
		nivel++;
		RegistroDePartidas.evento( "evo", getClass().getSimpleName() + ":" + nivel );
		aoEvoluir( hero );
		MutacaoFX.evolucao( hero, this );
		GLog.p( Messages.get( Mutacao.class, "evoluiu", name(), nivel ) );
		atualizarVisao( hero );
	}

	protected void aoEvoluir( Hero hero ){
	}

	protected void aoGanhar( Hero hero ){
	}

	// ---- bundle ----

	private static final String NIVEL = "nivel";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( NIVEL, nivel );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//saves do primeiro marco do Abrigo não tinham nível
		nivel = bundle.contains( NIVEL ) ? Math.max( 1, bundle.getInt( NIVEL ) ) : 1;
	}

	// ---- consultas estáticas, usadas pelo Abrigo e pelas janelas ----

	public static Mutacao exemplo( Class<? extends Mutacao> mutacao ){
		return Reflection.newInstance( mutacao );
	}

	public static String nome( Class<? extends Mutacao> mutacao ){
		return Messages.get( mutacao, "name" );
	}

	public static String descricao( Class<? extends Mutacao> mutacao ){
		return exemplo( mutacao ).desc();
	}

	//benefício e custo em uma linha, para as listas de escolha
	public static String resumo( Class<? extends Mutacao> mutacao ){
		Mutacao m = exemplo( mutacao );
		if (m.tipo() == Tipo.DEFEITO) {
			return Messages.get( Mutacao.class, "custo", m.custo() );
		}
		return m.beneficio( 1 ) + " " + Messages.get( Mutacao.class, "custo", m.custo() );
	}

	public static Image icone( Class<? extends Mutacao> mutacao ){
		return IconesQudgeon.get( exemplo( mutacao ).icone() );
	}

	public static ArrayList<Class<? extends Mutacao>> doCorpo( Char ch ){
		ArrayList<Class<? extends Mutacao>> result = new ArrayList<>();
		for (Class<? extends Mutacao> m : TODAS) {
			if (ch.buff( m ) != null) result.add( m );
		}
		for (Class<? extends Mutacao> m : DEFEITOS) {
			if (ch.buff( m ) != null) result.add( m );
		}
		return result;
	}

	//as instâncias, na ordem das listas: físicas, mentais, defeitos
	public static ArrayList<Mutacao> instancias( Char ch ){
		ArrayList<Mutacao> result = new ArrayList<>();
		for (Class<? extends Mutacao> c : doCorpo( ch )) {
			result.add( ch.buff( c ) );
		}
		return result;
	}

	public static ArrayList<Class<? extends Mutacao>> disponiveis( Char ch ){
		ArrayList<Class<? extends Mutacao>> result = new ArrayList<>( TODAS );
		result.removeAll( doCorpo( ch ) );
		return result;
	}

	//até n mutações que o personagem ainda não tem, em ordem aleatória
	public static ArrayList<Class<? extends Mutacao>> sortear( Char ch, int n ){
		ArrayList<Class<? extends Mutacao>> opcoes = disponiveis( ch );
		ArrayList<Class<? extends Mutacao>> result = new ArrayList<>();
		while (!opcoes.isEmpty() && result.size() < n) {
			result.add( opcoes.remove( Random.Int( opcoes.size() ) ) );
		}
		return result;
	}

	//um defeito que o personagem ainda não tem, ou null
	public static Class<? extends Mutacao> sortearDefeito( Char ch ){
		ArrayList<Class<? extends Mutacao>> opcoes = new ArrayList<>( DEFEITOS );
		opcoes.removeAll( doCorpo( ch ) );
		return opcoes.isEmpty() ? null : Random.element( opcoes );
	}

	//dá a mutação ao herói durante a run, com efeito visual e mensagem
	public static void ganhar( Hero hero, Class<? extends Mutacao> mutacao ){
		if (hero.buff( mutacao ) != null) return;

		Mutacao m = Buff.affect( hero, mutacao );
		m.aoGanhar( hero );
		RegistroDePartidas.evento( m.tipo() == Tipo.DEFEITO ? "def" : "mut", mutacao );

		if (m.tipo() == Tipo.DEFEITO) {
			PontosDeMutacao.ganhar( hero, PONTOS_DO_DEFEITO );
			GLog.w( Messages.get( Mutacao.class, "ganhou_defeito", m.name(), PONTOS_DO_DEFEITO ) );
			Sample.INSTANCE.play( SonsQudgeon.DEFEITO );
		} else {
			GLog.p( Messages.get( Mutacao.class, "ganhou", m.name() ) );
			Sample.INSTANCE.play( SonsQudgeon.MUTAR );
		}
		MutacaoFX.ganho( hero, m );
		MutacaoIndicator.atualizar();

		//refaz o sprite (algumas mutações aparecem no corpo) e o que o herói enxerga
		Enxerto.atualizarCorpo( hero );
		Moradores.verificar();
	}

	//várias mutações mudam o que o herói enxerga na hora
	protected static void atualizarVisao( Hero hero ){
		if (hero == Dungeon.hero && Dungeon.level != null && hero.sprite != null) {
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	public static boolean tem( Char ch, Class<? extends Mutacao> mutacao ){
		return ch != null && ch.buff( mutacao ) != null;
	}

	//nível da mutação no personagem, 0 se não tem
	public static int nivel( Char ch, Class<? extends Mutacao> mutacao ){
		if (ch == null) return 0;
		Mutacao m = ch.buff( mutacao );
		return m == null ? 0 : m.nivel;
	}

	//dano dos poderes cresce com o nível do herói: 1x no nível 1, 3x no nível 26
	public static float escala( Hero hero ){
		return 1f + (hero.lvl - 1) * 0.08f;
	}
}
