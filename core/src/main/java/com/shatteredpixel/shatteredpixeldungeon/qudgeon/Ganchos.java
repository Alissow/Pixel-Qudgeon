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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.AsasDeMembrana;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Clarividencia;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.CoracaoDuplo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Criocinese;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Discordia;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.EspinhosDorsais;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Fotossintese;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.GarrasEscavadoras;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.Escavacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.Anomalia;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.AnomaliaSentida;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.AnomaliasDoAndar;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.BichoMutante;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.corpo.Carga;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.corpo.Corpo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.corpo.Ferimentos;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.corpo.Temperatura;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.GlandulaCorrosiva;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MembranaDeEco;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.MetabolismoAcelerado;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Miopia;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.OlhosDeBrasa;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.OrgaoEletrico;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.OssosFrageis;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PavorProjetado;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PeleCamaleonica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PeleDeCasca;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PernasDeMola;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Pirocinese;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PontosDeMutacao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Precognicao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.PulsoTelecinetico;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mutacoes.Tremores;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.mods.ModArma;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.BesouroCouraca;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.robos.Robo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.CaoDeEsgoto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.CorvoDeForja;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.SalamandraDeForja;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.LagartoCarcereiro;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.bichos.Sanguessuga;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Amostra;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CabecaDeCao;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CarapacaDeBesouro;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CouroDeSalamandra;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.OlhosDeCorvo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CargaQuimerica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.CubaDeEnxerto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.EscamasDeSerpente;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.EstomagoDeCarnica;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.PeleDeGosma;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.PincaDeCaranguejo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.GlandulaDeFuria;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.PatasDeAranha;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.PresasDeMorcego;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.RaboDeLagarto;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.RaboDeRato;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.Ventosa;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.BracoDeGoo;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.FoleDeFornalha;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.MaoDoRei;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.OlhoDeYog;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.fusao.PernasDeTengu;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.chefes.CamadasDoChefe;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.chefes.EnxertoDeChefe;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.chefes.QuimerasDosChefes;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.qudgeon.alquimia.ReceitasQudgeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

//Pontos de entrada do conteúdo do Pixel Qudgeon no código do Shattered.
//Cada arquivo do jogo base chama só uma linha daqui, para os merges com o Shattered ficarem simples.
public class Ganchos {

	// ---- classes ----

	//a classe pode ser escolhida (HeroClass.isUnlocked): só com o molde restaurado no Abrigo
	public static boolean classeLiberada( HeroClass cl ){
		return Abrigo.temMolde( cl );
	}

	// ---- herói ----

	//somado à rolagem de armadura (Hero.drRoll)
	public static int armadura( Hero hero ){
		int dr = PeleDeCasca.armaduraExtra( hero );
		dr += Robo.projetor( hero );
		dr -= PeleCamaleonica.armaduraPerdida( hero );
		dr += ModArma.bloqueio( hero );
		dr += EscamasDeSerpente.armadura( hero );
		dr += CarapacaDeBesouro.armadura( hero );
		return dr;
	}

	//multiplica a velocidade de movimento (Hero.speed)
	public static float velocidade( Hero hero ){
		return PeleDeCasca.velocidade( hero ) * Criocinese.velocidade( hero ) * RaboDeRato.velocidade( hero )
				* Carga.velocidade( hero ) * Ferimentos.velocidade( hero ) * Temperatura.velocidade( hero );
	}

	//somado à vida máxima (Hero.updateHT)
	public static int vidaMax( Hero hero ){
		return CoracaoDuplo.vidaExtra( hero );
	}

	//multiplica a precisão (Hero.attackSkill)
	public static float precisao( Hero hero ){
		return PulsoTelecinetico.precisao( hero ) * Tremores.precisao( hero ) * GarrasEscavadoras.precisao( hero )
				* Ferimentos.precisao( hero ) * Temperatura.precisao( hero );
	}

	//multiplica a evasão (Hero.defenseSkill)
	public static float evasao( Hero hero ){
		return Precognicao.evasao( hero ) * PernasDeMola.evasao( hero ) * Discordia.evasao( hero )
				* RaboDeRato.evasao( hero ) * Carga.evasao( hero ) * Ferimentos.evasao( hero );
	}

	//multiplica o dano recebido de qualquer fonte (Hero.damage)
	public static float danoRecebido( Hero hero, Object src ){
		return AsasDeMembrana.danoRecebido( hero )
				* OssosFrageis.danoRecebido( hero )
				* OrgaoEletrico.vulnerabilidade( hero, src )
				* Pirocinese.vulnerabilidade( hero, src )
				* CarapacaDeBesouro.danoRecebido( hero, src );
	}

	//dano recebido já multiplicado, antes de arredondar (Hero.damage)
	public static float limitarDano( Hero hero, float dano ){
		return PeleDeGosma.limitar( hero, dano );
	}

	//quando o herói é atingido por um inimigo (Hero.defenseProc)
	public static void atingido( Hero hero, Char atacante, int dano ){
		EspinhosDorsais.espetar( hero, atacante, dano );
		RaboDeRato.covardia( hero, atacante, dano );
		PatasDeAranha.atingido( hero, atacante, dano );
		RaboDeLagarto.atingido( hero, atacante, dano );
		CarapacaDeBesouro.atingido( hero, atacante, dano );
		PernasDeTengu.atingido( hero, atacante, dano );
		Ferimentos.talvezFerir( hero, dano );
	}

	//golpe do herói que acertou (Hero.attackProc)
	public static int atacou( Hero hero, Char alvo, int dano ){
		dano = PincaDeCaranguejo.atacou( hero, alvo, dano );
		dano = PresasDeMorcego.atacou( hero, alvo, dano );
		dano = CouroDeSalamandra.atacou( hero, alvo, dano );
		dano = BracoDeGoo.atacou( hero, alvo, dano );
		MaoDoRei.atacou( hero, alvo );
		dano = Ferimentos.danoCausado( hero, dano );
		return Ventosa.atacou( hero, alvo, dano );
	}

	//o herói ia morrer agora (Hero.die): true se algo o manteve vivo
	public static boolean evitarMorte( Hero hero ){
		return GlandulaDeFuria.evitarMorte( hero );
	}

	//quando o herói sobe de nível (Hero.earnExp)
	public static void subiuDeNivel( Hero hero ){
		PontosDeMutacao.subiuDeNivel( hero );
	}

	//força extra exigida pelas armaduras (Armor.STRReq)
	public static int forcaArmadura( Char ch ){
		return EspinhosDorsais.forcaExtra( ch );
	}

	// ---- qualquer personagem (na prática só o herói tem mutações) ----

	//multiplica a fome ganha por turno (Hunger)
	public static float fome( Char ch ){
		return Fotossintese.fome( ch ) * CoracaoDuplo.fome( ch ) * MetabolismoAcelerado.fome( ch )
				* FoleDeFornalha.fome( ch ) * Carga.fome( ch ) * Temperatura.fome( ch );
	}

	//multiplica o quanto a comida sacia (Hunger.satisfy)
	public static float saciedade( Char ch ){
		return GlandulaCorrosiva.saciedade( ch );
	}

	//multiplica a velocidade de regeneração (Regeneration)
	public static float regeneracao( Char ch ){
		return Fotossintese.regeneracao( ch ) * Precognicao.regeneracao( ch ) * PavorProjetado.regeneracao( ch )
				* CargaQuimerica.regeneracao( ch ) * PresasDeMorcego.regeneracao( ch )
				* Ferimentos.regeneracao( ch ) * Temperatura.regeneracao( ch );
	}

	//alcance da visão (Level.updateFieldOfView)
	public static float visao( Char ch, float visao ){
		int perda = OlhosDeBrasa.visaoPerdida( ch ) + Miopia.visaoPerdida( ch ) + Clarividencia.visaoPerdida( ch )
				- OlhosDeCorvo.visaoExtra( ch ) - OlhoDeYog.visaoExtra( ch )
				+ Ferimentos.visaoPerdida( ch ) + (AnomaliasDoAndar.tem( Anomalia.NEVOA_DE_ESPOROS ) ? 2 : 0);
		if (perda == 0) return visao;
		return Math.max( 1, visao - perda );
	}

	//inimigos vistos através das paredes (Level.updateFieldOfView)
	public static int visaoTermica( Char ch ){
		return Math.max( OlhosDeBrasa.alcanceTermico( ch ), CabecaDeCao.faro( ch ) );
	}

	//itens e ouro que o herói enxerga através das paredes, marcados junto da visão mental (Level.updateFieldOfView)
	public static void verItens( Level level, Char ch, boolean[] visaoMental ){
		OlhosDeCorvo.verItens( level, ch, visaoMental );
	}

	//somado à furtividade (Char.stealth)
	public static float furtividade( Char ch ){
		return MembranaDeEco.furtividade( ch );
	}

	//multiplica resistências: abaixo de 1 resiste, acima de 1 é vulnerável (Char.resist)
	public static float resistencia( Char ch, Class efeito ){
		return EscamasDeSerpente.resistencia( ch, efeito ) * PeleDeGosma.resistencia( ch, efeito )
				* CouroDeSalamandra.resistencia( ch, efeito ) * EnxertoDeChefe.resistencia( ch, efeito )
				* BichoMutante.resistencia( ch, efeito );
	}

	//carne misteriosa não traz efeito ruim (MysteryMeat.satisfy)
	public static boolean estomagoForte( Char ch ){
		return EstomagoDeCarnica.estomagoForte( ch );
	}

	// ---- masmorra ----

	//um inimigo morreu (Mob.die)
	public static void inimigoMorreu( Mob mob ){
		Amostra.talvezSoltar( mob );
		EstomagoDeCarnica.aoMorrer( mob );
		QuimerasDosChefes.aoMorrer( mob );
		MaoDoRei.aoMorrer( mob );
		BichoMutante.aoMorrer( mob );
		AnomaliasDoAndar.bichoMorreu( mob );
	}

	// ---- chefes com enxertos (qudgeon/chefes) e golpes entre quaisquer personagens ----

	//um bicho entrou na lista de atores (Mob.onAdd): os chefes recebem os enxertos deles
	public static void bichoEntrou( Mob mob ){
		QuimerasDosChefes.preparar( mob );
	}

	//somado à armadura do alvo de um golpe (Char.attack)
	public static int armaduraDoBicho( Char alvo ){
		return EnxertoDeChefe.armadura( alvo ) + BichoMutante.armadura( alvo );
	}

	//dano de um golpe antes da armadura do alvo (Char.attack)
	public static float danoDoGolpe( Char atacante, Char alvo, float dano ){
		dano = EnxertoDeChefe.danoDoGolpe( atacante, alvo, dano );
		return BichoMutante.danoDoGolpe( atacante, alvo, dano );
	}

	//golpe que acertou, depois do dano entrar (Char.attack)
	public static void golpeAcertou( Char atacante, Char alvo, int dano ){
		EnxertoDeChefe.golpeAcertou( atacante, alvo, dano );
		BichoMutante.golpeAcertou( atacante, alvo, dano );
	}

	//multiplica a rolagem de precisão de quem ataca (Char.hit)
	public static float precisaoDoBicho( Char atacante ){
		return EnxertoDeChefe.precisao( atacante ) * BichoMutante.precisao( atacante );
	}

	//multiplica a rolagem de esquiva de quem defende (Char.hit)
	public static float evasaoDoBicho( Char defensor ){
		return EnxertoDeChefe.evasao( defensor ) * BichoMutante.evasao( defensor );
	}

	//qualquer dano já com resistências (Char.damage)
	public static int danoNoBicho( Char ch, int dano, Object src ){
		dano = EnxertoDeChefe.danoTomado( ch, dano, src );
		return BichoMutante.danoTomado( ch, dano, src );
	}

	//texto a mais ao examinar um bicho (Mob.info)
	public static String infoDoBicho( Mob mob ){
		return EnxertoDeChefe.info( mob ) + BichoMutante.info( mob );
	}

	//desenha o que vai por cima do sprite, depois dele (CharSprite.draw)
	public static void desenharBicho( CharSprite sprite ){
		CamadasDoChefe.desenhar( sprite );
	}

	//bichos novos entram na rotação de cada andar (MobSpawner.getMobRotation)
	public static void bichosDoAndar( int andar, ArrayList<Class<? extends Mob>> bichos ){
		if (andar >= 2 && andar <= 5) {
			bichos.add( CaoDeEsgoto.class );
		}
		if (andar >= 6 && andar <= 10) {
			bichos.add( LagartoCarcereiro.class );
		}
		if (andar >= 7 && andar <= 12) {
			bichos.add( Sanguessuga.class );
		}
		if (andar >= 11 && andar <= 15) {
			bichos.add( BesouroCouraca.class );
		}
		if (andar >= 16 && andar <= 20) {
			bichos.add( CorvoDeForja.class );
		}
		if (andar >= 17 && andar <= 20) {
			bichos.add( SalamandraDeForja.class );
		}
	}

	//depois de criar os bichos de um andar comum (RegularLevel.createMobs)
	public static void bichosCriados( RegularLevel level ){
		CubaDeEnxerto.talvezColocar( level );
		AnomaliasDoAndar.sortear( level );
		Escavacao.colocarPicareta( level );
		Corpo.itensDoAndar( level );
	}

	// ---- mundo: paredes destrutíveis (qudgeon/mundo) ----

	//o herói tocou numa parede vizinha e tem com o que cavar (Hero.handle)
	public static boolean podeCavar( Hero hero, int cell ){
		return Escavacao.podeComecar( hero, cell );
	}

	//um golpe de escavação fora da mina do ferreiro (Hero.actMine)
	public static boolean cavar( Hero hero, int cell ){
		return Escavacao.cavar( hero, cell );
	}

	//uma bomba explodiu (Bomb.explode)
	public static void explosao( int cell, int raio ){
		Escavacao.explosao( cell, raio );
	}

	// ---- mundo cada vez mais estranho: anomalias e bichos mutantes (qudgeon/mundo) ----

	//um bicho entrou no jogo pela primeira vez (Mob.onAdd, só na primeira vez)
	public static void bichoNasceu( Mob mob ){
		BichoMutante.talvezMutar( mob );
	}

	//salas a mais na lista de um andar comum, antes das secretas (RegularLevel.initRooms)
	public static void salasDoAndar( ArrayList<com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room> salas ){
		com.shatteredpixel.shatteredpixeldungeon.qudgeon.mundo.salas.SalasEstranhas.adicionar( salas );
	}

	//a cena do jogo abriu num andar, ao descer, subir ou carregar (GameScene.create)
	public static void entrouNoAndar( Hero hero ){
		Corpo.garantir( hero );
		AnomaliaSentida.aoEntrar( hero );
	}

	// ---- corpo: carga, ferimentos e temperatura (qudgeon/corpo) ----

	//poção de cura (PotionOfHealing.cure)
	public static void curado( Char ch ){
		Ferimentos.curarTudo( ch );
	}

	//o herói caiu num abismo e chegou ao andar de baixo (Chasm.heroLand)
	public static void caiu( Hero hero ){
		Ferimentos.ferir( hero, Ferimentos.Local.PERNAS, 1 );
	}

	//texto do peso carregado, para a mochila (WndBag)
	public static String cargaNaMochila(){
		return com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero == null ? ""
				: "  " + Carga.texto( com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero );
	}

	// ---- integração com sistemas do Shattered (qudgeon/Integracao) ----

	//fator de força dos bichos novos na subida com o Amuleto (AscensionChallenge)
	public static void bichosNaSubida( HashMap<Class<? extends Mob>, Float> fatores ){
		Integracao.bichosNaSubida( fatores );
	}

	//entradas do bestiário (Bestiary)
	public static Class<?>[] bichosDoBestiario(){
		return Integracao.bichosDoBestiario();
	}

	public static Class<?>[] neutrosDoBestiario(){
		return Integracao.neutrosDoBestiario();
	}

	public static Class<?>[] aliadosDoBestiario(){
		return Integracao.aliadosDoBestiario();
	}

	//entradas do catálogo de itens (Catalog)
	public static Class<?>[] consumiveisDoCatalogo(){
		return Integracao.consumiveisDoCatalogo();
	}

	public static Class<?>[] equipamentosDoCatalogo(){
		return Integracao.equipamentosDoCatalogo();
	}

	//itens a mais no estoque de uma loja (ShopRoom.generateItems)
	public static void estoqueDaLoja( ArrayList<Item> itens ){
		Integracao.estoqueDaLoja( itens );
	}

	//receitas de alquimia do fork para esta quantidade de pilhas na panela (Recipe.findRecipes)
	public static List<Recipe> receitas( int pilhas ){
		return ReceitasQudgeon.receitas( pilhas );
	}

	//um item vai substituir outro (transmutação, reforja do ferreiro, imbuir o cajado): os mods passam
	public static void herdarMods( Item de, Item para ){
		Integracao.herdarMods( de, para );
	}
}
