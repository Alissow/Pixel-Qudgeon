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

package com.shatteredpixel.shatteredpixeldungeon.qudgeon.chefes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Enxerto;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

import java.util.ArrayList;

//Enxerto que um chefe carrega: carne de um bicho costurada no corpo dele, com uma vantagem na luta
//e uma brecha (o instinto do bicho) que o jogador pode aproveitar. Aparece no sprite do chefe
//(CamadasDoChefe), no ícone da barra de vida do chefe e na descrição ao examiná-lo.
//Não é o mesmo buff do herói: o efeito no chefe é escrito aqui, e o enxerto do herói só empresta nome e ícone.
public abstract class EnxertoDeChefe extends Buff {

	{
		//carne costurada, não magia: neutro, para o dardo purificador do Shattered (que arranca os
		//buffs positivos dos inimigos) não arrancar os enxertos do chefe no meio da luta
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	//o enxerto do herói que tem o mesmo tecido (nome e ícone)
	public abstract Class<? extends Enxerto> tecido();

	//folha com a parte enxertada desenhada quadro a quadro, na mesma grade da folha do chefe, ou null
	public String folha(){
		return null;
	}

	//a parte ainda aparece no corpo (o rabo do Tengu, por exemplo, pode cair)
	public boolean visivel(){
		return true;
	}

	protected Mob chefe(){
		return (Mob) target;
	}

	//a luta está acontecendo: o andar do chefe foi trancado
	protected boolean emLuta(){
		return target != null && target.isAlive() && Dungeon.level != null && Dungeon.level.locked
				&& Dungeon.hero != null && Dungeon.hero.isAlive();
	}

	protected boolean heroiVe(){
		return target != null && Dungeon.level != null && target.pos >= 0
				&& target.pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[target.pos];
	}

	protected void status( int cor, String texto ){
		if (target.sprite != null && heroiVe()) target.sprite.showStatus( cor, texto );
	}

	protected void aviso( String chave, Object... args ){
		if (heroiVe()) {
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w( Messages.get( this, chave, args ) );
		}
	}

	// ---- efeitos (cada enxerto muda só o que precisa) ----

	//multiplica a precisão do chefe
	public float precisao(){
		return 1f;
	}

	//multiplica a esquiva do chefe
	public float evasao(){
		return 1f;
	}

	//somado à armadura do chefe em cada golpe recebido
	public int armadura(){
		return 0;
	}

	//dano do golpe do chefe, antes da armadura do alvo
	public float danoCausado( Char alvo, float dano ){
		return dano;
	}

	//golpe do chefe que acertou
	public void acertou( Char alvo, int dano ){
	}

	//golpe recebido de um personagem, antes da armadura do chefe
	public float danoDoGolpe( Char atacante, float dano ){
		return dano;
	}

	//golpe recebido de um personagem, que acertou
	public void atingido( Char atacante, int dano ){
	}

	//qualquer dano que o chefe vai receber (já com resistências), antes de escudos
	public int danoTomado( int dano, Object src ){
		return dano;
	}

	//abaixo de 1 resiste, acima de 1 é vulnerável
	public float resistencia( Class efeito ){
		return 1f;
	}

	// ---- textos ----

	@Override
	public String name() {
		return Enxerto.exemplo( tecido() ).name();
	}

	public String vantagem(){
		return Messages.get( this, "vantagem" );
	}

	public String brecha(){
		return Messages.get( this, "brecha" );
	}

	@Override
	public String desc() {
		String d = Messages.get( EnxertoDeChefe.class, "veio", Enxerto.exemplo( tecido() ).nomeDoBicho() )
				+ "\n\n" + vantagem()
				+ "\n\n" + Messages.get( EnxertoDeChefe.class, "brecha_linha", brecha() );
		String estado = estado();
		if (estado != null) d += "\n\n" + estado;
		return d;
	}

	//linha extra sobre o estado atual (rabo caído, olho mirando...), ou null
	protected String estado(){
		return null;
	}

	@Override
	public int icon() {
		return BuffIndicator.CORRUPT;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( Enxerto.COR );
	}

	@Override
	public void fx( boolean on ) {
		if (target == null || target.sprite == null) return;
		if (on) CamadasDoChefe.ligar( target.sprite, this );
		else    CamadasDoChefe.desligar( target.sprite, this );
	}

	// ---- consultas para os ganchos ----

	public static ArrayList<EnxertoDeChefe> doCorpo( Char ch ){
		ArrayList<EnxertoDeChefe> result = new ArrayList<>();
		if (ch == null || ch instanceof Hero) return result;
		result.addAll( ch.buffs( EnxertoDeChefe.class ) );
		return result;
	}

	public static float precisao( Char ch ){
		float f = 1f;
		for (EnxertoDeChefe e : doCorpo( ch )) f *= e.precisao();
		return f;
	}

	public static float evasao( Char ch ){
		float f = 1f;
		for (EnxertoDeChefe e : doCorpo( ch )) f *= e.evasao();
		return f;
	}

	public static int armadura( Char ch ){
		int dr = 0;
		for (EnxertoDeChefe e : doCorpo( ch )) dr += e.armadura();
		return dr;
	}

	public static float resistencia( Char ch, Class efeito ){
		float f = 1f;
		for (EnxertoDeChefe e : doCorpo( ch )) f *= e.resistencia( efeito );
		return f;
	}

	//golpe de um personagem em outro, antes da armadura: o atacante e o alvo podem mudar o dano
	public static float danoDoGolpe( Char atacante, Char alvo, float dano ){
		for (EnxertoDeChefe e : doCorpo( atacante )) dano = e.danoCausado( alvo, dano );
		for (EnxertoDeChefe e : doCorpo( alvo )) dano = e.danoDoGolpe( atacante, dano );
		return dano;
	}

	//depois que o dano do golpe entrou (Char.attack)
	public static void golpeAcertou( Char atacante, Char alvo, int dano ){
		if (dano < 0 || atacante == null || alvo == null) return;
		if (atacante.isAlive()) for (EnxertoDeChefe e : doCorpo( atacante )) e.acertou( alvo, dano );
		if (alvo.isAlive()) for (EnxertoDeChefe e : doCorpo( alvo )) e.atingido( atacante, dano );
	}

	public static int danoTomado( Char ch, int dano, Object src ){
		for (EnxertoDeChefe e : doCorpo( ch )) dano = e.danoTomado( dano, src );
		return Math.max( 0, dano );
	}

	//o texto que o jogador lê ao examinar o chefe
	public static String info( Char ch ){
		ArrayList<EnxertoDeChefe> lista = doCorpo( ch );
		if (lista.isEmpty()) return "";
		StringBuilder sb = new StringBuilder( "\n\n" ).append( Messages.get( EnxertoDeChefe.class, "titulo" ) );
		for (EnxertoDeChefe e : lista) {
			sb.append( "\n\n_" ).append( e.name() ).append( "_ " ).append( e.vantagem() );
			sb.append( " " ).append( Messages.get( EnxertoDeChefe.class, "brecha_linha", e.brecha() ) );
		}
		return sb.toString();
	}

	public static final int COR_STATUS = CharSprite.WARNING;
}
