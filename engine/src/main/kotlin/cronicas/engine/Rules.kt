package cronicas.engine

import kotlinx.serialization.Serializable

/*
 * Sistema "Maré d20" — regras próprias inspiradas em RPGs d20 clássicos.
 * Tudo aqui é dado estático: o estado da campanha só guarda IDs que apontam para estas definições.
 */

@Serializable
enum class Attr(val sigla: String, val nome: String, val descricao: String) {
    FOR("FOR", "Força", "Músculos e potência física. Usada em ataques corpo a corpo pesados e Atletismo."),
    DES("DES", "Destreza", "Reflexos e precisão. Usada em arcos, adagas, Defesa e Furtividade."),
    VIG("VIG", "Vigor", "Resistência do corpo. Aumenta os Pontos de Vida a cada nível."),
    INT("INT", "Intelecto", "Raciocínio e estudo. Base das magias do Arcanista e de Investigação."),
    INU("INU", "Intuição", "Percepção e sensibilidade. Base das preces da Vigia da Maré e de Percepção."),
    PRE("PRE", "Presença", "Carisma e firmeza. Usada para persuadir, enganar e intimidar.");
}

@Serializable
enum class Skill(val attr: Attr, val nome: String, val descricao: String) {
    ATLETISMO(Attr.FOR, "Atletismo", "Escalar, nadar, empurrar, saltar."),
    ACROBACIA(Attr.DES, "Acrobacia", "Equilíbrio, piruetas, escapar de agarrões."),
    FURTIVIDADE(Attr.DES, "Furtividade", "Mover-se sem ser visto ou ouvido."),
    LADINAGEM(Attr.DES, "Ladinagem", "Abrir fechaduras, desarmar armadilhas, mãos leves."),
    INVESTIGACAO(Attr.INT, "Investigação", "Procurar pistas, deduzir, examinar documentos."),
    ARCANISMO(Attr.INT, "Arcanismo", "Conhecer magia, runas e fenômenos sobrenaturais."),
    HISTORIA(Attr.INT, "História", "Lembrar lendas, nomes antigos e acontecimentos."),
    PERCEPCAO(Attr.INU, "Percepção", "Notar o que está escondido ou distante."),
    SOBREVIVENCIA(Attr.INU, "Sobrevivência", "Rastrear, ler o mar e o tempo, orientar-se."),
    MEDICINA(Attr.INU, "Medicina", "Tratar feridos e estabilizar quem caiu."),
    PERSPICACIA(Attr.INU, "Perspicácia", "Perceber mentiras e intenções."),
    PERSUASAO(Attr.PRE, "Persuasão", "Convencer com argumentos e boa-fé."),
    ENGANACAO(Attr.PRE, "Enganação", "Mentir, disfarçar, blefar."),
    INTIMIDACAO(Attr.PRE, "Intimidação", "Ameaçar e impor medo.");

    companion object {
        fun parse(s: String): Skill? {
            val n = Text.fold(s)
            return entries.firstOrNull { Text.fold(it.name) == n || Text.fold(it.nome) == n }
        }
    }
}

@Serializable
enum class Zone(val nome: String, val descricao: String) {
    PERTO("Perto", "Em contato com o inimigo: permite ataques corpo a corpo. Ataques à distância daqui têm desvantagem se houver inimigo perto."),
    LONGE("Longe", "Afastado da luta: só ataques à distância e magias alcançam."),
    COBERTURA("Atrás de cobertura", "Longe e protegido: +3 de Defesa contra ataques à distância e magias de ataque.");
}

@Serializable
enum class Condition(val nome: String, val efeito: String) {
    CAIDO("Caído", "Ataques corpo a corpo contra você têm vantagem; seus ataques têm desvantagem. Levantar gasta o movimento."),
    ATORDOADO("Atordoado", "Perde o próximo turno. Ataques contra você têm vantagem."),
    ENVENENADO("Envenenado", "Desvantagem em ataques e testes."),
    AMEDRONTADO("Amedrontado", "Desvantagem em ataques e não pode se mover para Perto."),
    ADORMECIDO("Adormecido", "Perde os turnos até sofrer dano. Ataques contra você têm vantagem."),
    CONTIDO("Contido", "Não pode se mover e tem desvantagem em ataques."),
    ABENCOADO("Abençoado", "+1d4 em ataques e testes."),
    PROTEGIDO("Protegido", "+2 de Defesa."),
    ESCUDO_ARCANO("Escudo Cintilante", "+5 de Defesa."),
    ESQUIVANDO("Esquivando", "Ataques contra você têm desvantagem."),
    ESCONDIDO("Escondido", "Seu próximo ataque tem vantagem; atacar revela sua posição."),
    AJUDADO("Ajudado", "Seu próximo ataque ou teste tem vantagem."),
    INCONSCIENTE("Inconsciente", "Com 0 PV: fora de ação até ser curado ou estabilizado."),
    EXAUSTO("Exausto", "Desvantagem em testes de perícia até um descanso longo.");
}

enum class Resource(val nome: String, val descricao: String, val recarga: Rest) {
    FOLEGO("Fôlego", "Energia de combate de guerreiros e arqueiros.", Rest.CURTO),
    SEGUNDO_FOLEGO("Segundo Fôlego", "Uso da cura de emergência dos combatentes.", Rest.CURTO),
    ESQUIVA("Esquiva Instintiva", "Usos da Esquiva Instintiva.", Rest.CURTO),
    FOCO("Pontos de Foco", "Energia mágica de quem conjura magias arcanas.", Rest.LONGO),
    GRACA("Pontos de Graça", "Bênçãos divinas para curar e proteger.", Rest.LONGO),
    KIT("Usos do kit de curandeiro", "Bandagens e ervas.", Rest.NUNCA);
}

enum class Rest(val nome: String) { CURTO("descanso curto"), LONGO("descanso longo"), NUNCA("não recarrega") }

enum class AbilityUse(val nome: String) {
    ACAO("Ação"), ACAO_BONUS("Ação bônus"), PASSIVA("Passiva"), EXPLORACAO("Fora de combate");
}

enum class TargetType { SELF, ALLY, ENEMY, ALL_ENEMIES_NEAR, ALL_ALLIES, ENEMY_GROUP }

/** Efeito mecânico de uma habilidade, interpretado pelo motor de combate. */
sealed class AbilityEffect {
    /** Ataque com arma (+ dados extras). */
    data class WeaponAttack(val extraDice: String = "", val attacks: Int = 1) : AbilityEffect()
    /** Ataque mágico com rolagem contra Defesa. */
    data class SpellAttack(val dice: String, val attr: Attr, val rangedOk: Boolean = true) : AbilityEffect()
    /** Teste de resistência do alvo contra a CD do conjurador. */
    data class SaveDamage(val dice: String, val save: Attr, val attr: Attr, val halfOnSave: Boolean, val pushAway: Boolean = false, val maxTargets: Int = 1) : AbilityEffect()
    data class SaveCondition(val condition: Condition, val rounds: Int, val save: Attr, val attr: Attr, val maxTargets: Int = 1) : AbilityEffect()
    data class Heal(val dice: String, val attr: Attr?, val plusLevel: Boolean = false) : AbilityEffect()
    data class GiveCondition(val condition: Condition, val rounds: Int, val maxTargets: Int = 1) : AbilityEffect()
}

data class Ability(
    val id: String,
    val nome: String,
    val oQueFaz: String,
    val quando: String,
    val uso: AbilityUse,
    val custo: Pair<Resource, Int>? = null,
    val alvo: TargetType = TargetType.SELF,
    val efeitos: List<AbilityEffect> = emptyList(),
    val isSpell: Boolean = false,
    val nivelMinimo: Int = 1,
) {
    fun custoTexto(): String = custo?.let { "${it.second} ${it.first.nome} (recupera em ${it.first.recarga.nome})" } ?: "Sem custo"
}

enum class WeaponKind { CORPO, DISTANCIA, ARREMESSO }

data class ItemDef(
    val id: String,
    val nome: String,
    val descricao: String,
    val tipo: ItemType,
    val dano: String = "",
    val attr: Attr? = null,
    val arma: WeaponKind? = null,
    val acuidade: Boolean = false,
    val defesaBase: Int = 0,
    val desMax: Int = 99,
    val bonusDefesa: Int = 0,
    val cura: String = "",
    val valor: Int = 0,
    val missao: Boolean = false,
)

enum class ItemType(val nome: String) { ARMA("Arma"), ARMADURA("Armadura"), ESCUDO("Escudo"), CONSUMIVEL("Consumível"), FERRAMENTA("Ferramenta"), MISSAO("Item de missão") }

data class ClassDef(
    val id: String,
    val nome: String,
    val resumo: String,
    val papel: String,
    val dadoVida: Int,
    val atributoPrincipal: Attr,
    val arranjoRecomendado: Map<Attr, Int>,
    val periciasOpcoes: List<Skill>,
    val periciasEscolhas: Int,
    val periciasRecomendadas: List<Skill>,
    val equipamento: List<String>,
    val armaInicial: String,
    val armaduraInicial: String?,
    val escudoInicial: Boolean,
    val habilidadesPorNivel: Map<Int, List<String>>,
    val recursosPorNivel: Map<Resource, List<Int>>, // índice = nível-1
    val magiasEscolhas: Int = 0,
    val magiasOpcoes: List<String> = emptyList(),
    val magiasRecomendadas: List<String> = emptyList(),
    val atributoMagia: Attr? = null,
)

data class OriginDef(
    val id: String,
    val nome: String,
    val historia: String,
    val pericias: List<Skill>,
    val bonusAtributos: Map<Attr, Int>,
    val item: String,
    val traco: String,
)

object Rules {
    const val MAX_LEVEL = 5
    val XP_FOR_LEVEL = listOf(0, 100, 300, 600, 1000) // XP total para atingir nível 1..5
    const val POINT_BUY_TOTAL = 27
    val STANDARD_ARRAY = listOf(15, 14, 13, 12, 10, 8)
    val POINT_COST = mapOf(8 to 0, 9 to 1, 10 to 2, 11 to 3, 12 to 4, 13 to 5, 14 to 7, 15 to 9)

    fun mod(score: Int): Int = Math.floorDiv(score - 10, 2)
    fun proficiency(level: Int): Int = if (level >= 5) 3 else 2
    fun levelForXp(xp: Int): Int = XP_FOR_LEVEL.indexOfLast { xp >= it } + 1
    fun pointBuyCost(attrs: Map<Attr, Int>): Int = Attr.entries.sumOf { POINT_COST[attrs[it] ?: 8] ?: 99 }

    /** Faixas de dificuldade. O mestre (IA ou guiado) escolhe a faixa; o motor converte em número. */
    enum class Dificuldade(val nome: String, val cd: Int) {
        TRIVIAL("trivial", 8), FACIL("fácil", 10), MEDIA("média", 13), DIFICIL("difícil", 16), MUITO_DIFICIL("muito difícil", 19);
        companion object {
            fun parse(s: String): Dificuldade? {
                val f = Text.fold(s).replace(" ", "_")
                return entries.firstOrNull { Text.fold(it.name) == f || Text.fold(it.nome).replace(" ", "_") == f }
            }
            fun forDc(dc: Int): Dificuldade = entries.lastOrNull { dc >= it.cd } ?: TRIVIAL
        }
    }

    // ---------------- Itens ----------------
    val items: Map<String, ItemDef> = listOf(
        ItemDef("espada_longa", "Espada longa", "Lâmina versátil de aço salino.", ItemType.ARMA, "1d8", Attr.FOR, WeaponKind.CORPO, valor = 15),
        ItemDef("machadinha", "Machadinha", "Pode ser arremessada (alcança inimigos Longe).", ItemType.ARMA, "1d6", Attr.FOR, WeaponKind.ARREMESSO, valor = 5),
        ItemDef("adaga", "Adaga", "Leve e precisa: usa Destreza. Pode ser arremessada.", ItemType.ARMA, "1d4", Attr.DES, WeaponKind.ARREMESSO, acuidade = true, valor = 2),
        ItemDef("rapieira", "Rapieira", "Lâmina fina de duelo: usa Destreza.", ItemType.ARMA, "1d8", Attr.DES, WeaponKind.CORPO, acuidade = true, valor = 25),
        ItemDef("arco_curto", "Arco curto", "Ataque à distância com Destreza.", ItemType.ARMA, "1d6", Attr.DES, WeaponKind.DISTANCIA, valor = 25),
        ItemDef("besta_leve", "Besta leve", "Ataque à distância potente com Destreza.", ItemType.ARMA, "1d8", Attr.DES, WeaponKind.DISTANCIA, valor = 25),
        ItemDef("cajado", "Cajado de madeira-de-deriva", "Bastão simples; também serve de foco mágico.", ItemType.ARMA, "1d6", Attr.FOR, WeaponKind.CORPO, valor = 2),
        ItemDef("maca", "Maça de bronze", "Arma de impacto dos templos.", ItemType.ARMA, "1d6", Attr.FOR, WeaponKind.CORPO, valor = 5),
        ItemDef("arpao", "Arpão", "Arma de pesca; pode ser arremessada.", ItemType.ARMA, "1d6", Attr.FOR, WeaponKind.ARREMESSO, valor = 5),
        ItemDef("gibao", "Gibão de couro", "Defesa 11 + Destreza.", ItemType.ARMADURA, defesaBase = 11, valor = 10),
        ItemDef("escamas", "Cota de escamas", "Defesa 14 + Destreza (máx. +2).", ItemType.ARMADURA, defesaBase = 14, desMax = 2, valor = 50),
        ItemDef("cota_malha", "Cota de malha", "Defesa 16 (Destreza não soma).", ItemType.ARMADURA, defesaBase = 16, desMax = 0, valor = 75),
        ItemDef("escudo", "Escudo", "+2 de Defesa.", ItemType.ESCUDO, bonusDefesa = 2, valor = 10),
        ItemDef("pocao_cura", "Poção de cura", "Recupera 2d4+2 PV. Usar é uma ação.", ItemType.CONSUMIVEL, cura = "2d4+2", valor = 50),
        ItemDef("kit_curandeiro", "Kit de curandeiro", "Bandagens e ervas: estabiliza um aliado caído (volta com 1 PV) sem teste.", ItemType.FERRAMENTA, valor = 5),
        ItemDef("ferramentas_ladrao", "Ferramentas de ladrão", "Gazuas e limas: vantagem para abrir fechaduras.", ItemType.FERRAMENTA, valor = 25),
        ItemDef("corda", "Corda de cânhamo (15 m)", "Útil para escalar e descer.", ItemType.FERRAMENTA, valor = 1),
        ItemDef("lanterna", "Lanterna de óleo", "Ilumina a escuridão e afasta um pouco a bruma.", ItemType.FERRAMENTA, valor = 5),
        ItemDef("rede", "Rede de pesca", "Lembrança de casa. Pode prender um inimigo fora de combate.", ItemType.FERRAMENTA, valor = 1),
        ItemDef("diario_tinta", "Caderno e tinta", "Para copiar símbolos e anotar pistas.", ItemType.FERRAMENTA, valor = 2),
        ItemDef("insignia_velha", "Insígnia antiga da Companhia", "Prova que você já serviu à guarda mercante.", ItemType.FERRAMENTA, valor = 0),
        ItemDef("simbolo_mare", "Símbolo da Maré", "Concha de madrepérola consagrada: foco das preces.", ItemType.FERRAMENTA, valor = 5),
        ItemDef("racao", "Rações de viagem", "Peixe seco e pão de algas.", ItemType.CONSUMIVEL, valor = 1),
        // Aventura medieval
        ItemDef("espada_curta", "Espada curta", "Lâmina leve: usa Destreza ou Força, a que for maior.", ItemType.ARMA, "1d6", Attr.DES, WeaponKind.CORPO, acuidade = true, valor = 10),
        ItemDef("arco_longo", "Arco longo", "Arco de teixo, alcance enorme: ataque à distância com Destreza.", ItemType.ARMA, "1d8", Attr.DES, WeaponKind.DISTANCIA, valor = 50),
        ItemDef("martelo_guerra", "Martelo de guerra", "Cabeça de ferro que amassa armaduras e ossos.", ItemType.ARMA, "1d8", Attr.FOR, WeaponKind.CORPO, valor = 15),
        ItemDef("cajado_carvalho", "Cajado de carvalho", "Bastão entalhado com runas; também serve de foco mágico.", ItemType.ARMA, "1d6", Attr.FOR, WeaponKind.CORPO, valor = 5),
        ItemDef("brasao_corvalto", "Brasão de Corvalto", "Escudo de pano com o corvo de prata: você serviu no castelo.", ItemType.FERRAMENTA, valor = 0),
        ItemDef("livro_runas", "Cartilha de runas", "Caderno de aprendiz cheio de runas copiadas à mão.", ItemType.FERRAMENTA, valor = 5),
        ItemDef("simbolo_aurora", "Símbolo da Aurora", "Sol de bronze num cordão: foco das preces do Templo da Aurora.", ItemType.FERRAMENTA, valor = 5),
        ItemDef("dados_osso", "Dados de osso", "Lembrança das mesas de taverna. Bons para puxar conversa.", ItemType.FERRAMENTA, valor = 1),
        ItemDef("tocha", "Tochas", "Iluminam cavernas e espantam feras.", ItemType.FERRAMENTA, valor = 1),
        // Itens de missão (aventura medieval)
        ItemDef("flecha_negra", "Flecha de penas negras", "Flecha tosca de goblin, com ponta de osso e um cheiro de cripta.", ItemType.MISSAO, missao = true),
        ItemDef("amuleto_osso", "Amuleto de osso entalhado", "Um crânio pequeno com olhos de vidro verde; esquenta perto de mortos-vivos.", ItemType.MISSAO, missao = true),
        ItemDef("chave_cripta", "Chave da cripta de Corvalto", "Chave de ferro preto com um corvo no anel.", ItemType.MISSAO, missao = true),
        ItemDef("cartas_rodrigo", "Cartas de Dom Rodrigo", "Correspondência secreta do mordomo com alguém que assina apenas 'M.'.", ItemType.MISSAO, missao = true),
        ItemDef("coroa_brasa", "Coroa de Brasa", "Aro de ferro escuro com uma pedra que arde por dentro. Foi forjada para fazer um dragão dormir.", ItemType.MISSAO, missao = true),
        ItemDef("pergaminho_sono", "Pergaminho da Palavra de Sono", "As sílabas antigas que, ditas com a Coroa, devolvem um dragão ao sono.", ItemType.MISSAO, missao = true),
        ItemDef("mapa_minas", "Mapa das Minas de Monte Fendido", "Desenho anão dos túneis sob a montanha, com uma passagem secreta marcada.", ItemType.MISSAO, missao = true),
        // Itens de missão
        ItemDef("chave_farol", "Chave do Farol da Vigília", "Abre a porta de ferro do farol e o alçapão da cisterna.", ItemType.MISSAO, missao = true),
        ItemDef("pagina_diario", "Página rasgada de diário", "Fala de um navio chamado Estrela de Ondral e de 'luzes que mentiram'.", ItemType.MISSAO, missao = true),
        ItemDef("concha_canto", "Concha-Canto", "Flauta de concha entalhada com espirais: objeto sagrado dos Filhos do Recife.", ItemType.MISSAO, missao = true),
        ItemDef("selo_consorcio", "Selo do Consórcio do Sal Branco", "Lacre de cera com uma balança sobre ondas.", ItemType.MISSAO, missao = true),
        ItemDef("diario_primeiro", "Diário do Primeiro Faroleiro", "Confissão de Aurélio Brisa sobre a Noite das Lanternas Falsas.", ItemType.MISSAO, missao = true),
        ItemDef("pedra_aurora", "Pedra-Aurora", "O cristal que alimenta o farol. Pulsa como um coração e tem uma rachadura fina.", ItemType.MISSAO, missao = true),
        ItemDef("ordem_quina", "Ordem assinada por Lázaro Quina", "Instruções para 'reter a faroleira até que cante'.", ItemType.MISSAO, missao = true),
    ).associateBy { it.id }

    fun item(id: String): ItemDef = items[id] ?: error("Item desconhecido: $id")

    // ---------------- Habilidades e magias ----------------
    val abilities: Map<String, Ability> = listOf(
        // Guardião
        Ability("golpe_vigoroso", "Golpe Vigoroso", "Ataque corpo a corpo com a arma que causa +1d8 de dano se acertar.",
            "Em combate, no seu turno, estando Perto do alvo.", AbilityUse.ACAO, Resource.FOLEGO to 1, TargetType.ENEMY,
            listOf(AbilityEffect.WeaponAttack(extraDice = "1d8"))),
        Ability("segundo_folego", "Segundo Fôlego", "Você recupera 1d10 + seu nível em Pontos de Vida.",
            "Em combate, no seu turno, junto com outra ação.", AbilityUse.ACAO_BONUS, Resource.SEGUNDO_FOLEGO to 1, TargetType.SELF,
            listOf(AbilityEffect.Heal("1d10", null, plusLevel = true))),
        Ability("postura_muralha", "Postura de Muralha", "Você fica Protegido (+2 de Defesa) até o início do seu próximo turno.",
            "Em combate, no seu turno.", AbilityUse.ACAO_BONUS, null, TargetType.SELF,
            listOf(AbilityEffect.GiveCondition(Condition.PROTEGIDO, 1)), nivelMinimo = 2),
        Ability("furia_ondas", "Fúria das Ondas", "Ao usar a ação Atacar, você ataca duas vezes.",
            "Sempre que atacar com arma.", AbilityUse.PASSIVA, nivelMinimo = 3),
        // Batedor
        Ability("ataque_furtivo", "Ataque Furtivo", "Uma vez por turno, +2d6 de dano se você tiver vantagem, estiver Escondido, ou se um aliado estiver Perto do alvo. Sobe para 3d6 no nível 3.",
            "Automático ao acertar um ataque que cumpra a condição.", AbilityUse.PASSIVA),
        Ability("passo_sombrio", "Passo Sombrio", "Tenta se esconder (Furtividade contra CD 12). Precisa estar Longe ou atrás de cobertura.",
            "Em combate, no seu turno, junto com outra ação.", AbilityUse.ACAO_BONUS, null, TargetType.SELF),
        Ability("esquiva_instintiva", "Esquiva Instintiva", "Quando um ataque te acerta, o dano cai pela metade (automático).",
            "Reação automática, uma vez por descanso curto.", AbilityUse.PASSIVA, Resource.ESQUIVA to 1, nivelMinimo = 2),
        // Arcanista
        Ability("dardo_arcano", "Dardo Arcano", "Ataque mágico à distância: 1d10 de dano arcano (Intelecto).",
            "Em combate, como ação. Funciona de Longe.", AbilityUse.ACAO, null, TargetType.ENEMY,
            listOf(AbilityEffect.SpellAttack("1d10", Attr.INT)), isSpell = true),
        Ability("luz_fria", "Luz Fria", "Cria uma luz azulada que não esquenta nem apaga com vento ou bruma.",
            "Fora de combate, à vontade. Dá vantagem para enxergar na bruma.", AbilityUse.EXPLORACAO, null, TargetType.SELF, isSpell = true),
        Ability("escudo_cintilante", "Escudo Cintilante", "Você ganha +5 de Defesa até o início do seu próximo turno.",
            "Em combate, junto com outra ação.", AbilityUse.ACAO_BONUS, Resource.FOCO to 1, TargetType.SELF,
            listOf(AbilityEffect.GiveCondition(Condition.ESCUDO_ARCANO, 1)), isSpell = true),
        Ability("nevoa_sono", "Névoa do Sono", "Até 2 inimigos fazem teste de Vigor contra sua CD de magia; quem falhar fica Adormecido por 2 rodadas (acorda se sofrer dano).",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.FOCO to 1, TargetType.ENEMY_GROUP,
            listOf(AbilityEffect.SaveCondition(Condition.ADORMECIDO, 2, Attr.VIG, Attr.INT, maxTargets = 2)), isSpell = true),
        Ability("chama_salina", "Chama Salina", "Um jato de fogo azul: um inimigo faz teste de Destreza; sofre 3d6 de dano (metade se passar).",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.FOCO to 1, TargetType.ENEMY,
            listOf(AbilityEffect.SaveDamage("3d6", Attr.DES, Attr.INT, halfOnSave = true)), isSpell = true),
        Ability("rajada_mare", "Rajada de Maré", "Todos os inimigos Perto fazem teste de Vigor: 3d8 de dano e são empurrados para Longe (metade e sem empurrão se passarem).",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.FOCO to 2, TargetType.ALL_ENEMIES_NEAR,
            listOf(AbilityEffect.SaveDamage("3d8", Attr.VIG, Attr.INT, halfOnSave = true, pushAway = true)), isSpell = true, nivelMinimo = 3),
        // Vigia da Maré
        Ability("lume_cortante", "Lume Cortante", "Um raio de luz: o inimigo faz teste de Destreza ou sofre 1d8 de dano radiante (Intuição).",
            "Em combate, como ação. Funciona de Longe.", AbilityUse.ACAO, null, TargetType.ENEMY,
            listOf(AbilityEffect.SaveDamage("1d8", Attr.DES, Attr.INU, halfOnSave = false)), isSpell = true),
        Ability("toque_restaurador", "Toque Restaurador", "Um aliado (ou você) recupera 1d8 + Intuição PV. Levanta quem está inconsciente.",
            "Em combate como ação, ou fora de combate.", AbilityUse.ACAO, Resource.GRACA to 1, TargetType.ALLY,
            listOf(AbilityEffect.Heal("1d8", Attr.INU)), isSpell = true),
        Ability("bencao_mare", "Bênção da Maré", "Até 3 aliados ficam Abençoados (+1d4 em ataques e testes) por 3 rodadas.",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.GRACA to 1, TargetType.ALL_ALLIES,
            listOf(AbilityEffect.GiveCondition(Condition.ABENCOADO, 3, maxTargets = 3)), isSpell = true),
        Ability("palavra_comando", "Palavra de Comando", "Um inimigo faz teste de Intuição; se falhar, fica Atordoado por 1 rodada.",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.GRACA to 1, TargetType.ENEMY,
            listOf(AbilityEffect.SaveCondition(Condition.ATORDOADO, 1, Attr.INU, Attr.INU)), isSpell = true),
        Ability("onda_revigorante", "Onda Revigorante", "Todos os aliados recuperam 1d8 + Intuição PV.",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.GRACA to 2, TargetType.ALL_ALLIES,
            listOf(AbilityEffect.Heal("1d8", Attr.INU)), isSpell = true, nivelMinimo = 3),
        // ---- Aventura medieval: Guerreiro
        Ability("golpe_poderoso", "Golpe Poderoso", "Ataque com a arma que causa +1d8 de dano se acertar.",
            "Em combate, no seu turno, com o alvo ao alcance da arma.", AbilityUse.ACAO, Resource.FOLEGO to 1, TargetType.ENEMY,
            listOf(AbilityEffect.WeaponAttack(extraDice = "1d8"))),
        Ability("ataque_extra", "Ataque Extra", "Ao usar a ação Atacar, você ataca duas vezes.",
            "Sempre que atacar com arma.", AbilityUse.PASSIVA, nivelMinimo = 3),
        // Arqueiro
        Ability("tiro_certeiro", "Tiro Certeiro", "Um disparo mirado com a arma equipada que causa +1d8 de dano se acertar.",
            "Em combate, no seu turno. Com o arco, funciona de Longe ou atrás de cobertura.", AbilityUse.ACAO, Resource.FOLEGO to 1, TargetType.ENEMY,
            listOf(AbilityEffect.WeaponAttack(extraDice = "1d8"))),
        Ability("flecha_imobilizadora", "Flecha Imobilizadora", "Uma flecha prende a roupa ou a pata do alvo no chão: ele faz teste de Destreza ou fica Contido por 2 rodadas (não se move e ataca com desvantagem).",
            "Em combate, como ação. Funciona de Longe.", AbilityUse.ACAO, Resource.FOLEGO to 1, TargetType.ENEMY,
            listOf(AbilityEffect.SaveCondition(Condition.CONTIDO, 2, Attr.DES, Attr.DES))),
        Ability("camuflagem", "Camuflagem", "Tenta se esconder (Furtividade contra CD 12) para que o próximo disparo tenha vantagem. Precisa estar Longe ou atrás de cobertura.",
            "Em combate, no seu turno, junto com outra ação.", AbilityUse.ACAO_BONUS, null, TargetType.SELF, nivelMinimo = 2),
        Ability("disparo_duplo", "Disparo Duplo", "Ao usar a ação Atacar, você dispara (ou golpeia) duas vezes.",
            "Sempre que atacar com arma.", AbilityUse.PASSIVA, nivelMinimo = 3),
        // Mago
        Ability("luz_arcana", "Luz Arcana", "Uma esfera de luz branca flutua sobre sua mão e ilumina cavernas e criptas.",
            "Fora de combate, à vontade. Dá vantagem para enxergar no escuro.", AbilityUse.EXPLORACAO, null, TargetType.SELF, isSpell = true),
        Ability("orbe_de_fogo", "Orbe de Fogo", "Uma bola de chamas explode num inimigo: ele faz teste de Destreza e sofre 3d6 de dano (metade se passar).",
            "Em combate, como ação. Funciona de Longe.", AbilityUse.ACAO, Resource.FOCO to 1, TargetType.ENEMY,
            listOf(AbilityEffect.SaveDamage("3d6", Attr.DES, Attr.INT, halfOnSave = true)), isSpell = true),
        Ability("teia_arcana", "Teia Arcana", "Fios brilhantes prendem até 2 inimigos: cada um faz teste de Destreza ou fica Contido por 2 rodadas.",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.FOCO to 1, TargetType.ENEMY_GROUP,
            listOf(AbilityEffect.SaveCondition(Condition.CONTIDO, 2, Attr.DES, Attr.INT, maxTargets = 2)), isSpell = true),
        Ability("onda_de_choque", "Onda de Choque", "Um trovão explode ao seu redor: todos os inimigos Perto fazem teste de Vigor, sofrem 3d8 de dano e são empurrados para Longe (metade e sem empurrão se passarem).",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.FOCO to 2, TargetType.ALL_ENEMIES_NEAR,
            listOf(AbilityEffect.SaveDamage("3d8", Attr.VIG, Attr.INT, halfOnSave = true, pushAway = true)), isSpell = true, nivelMinimo = 3),
        // Feiticeiro
        Ability("raio_de_fogo", "Raio de Fogo", "Ataque mágico à distância: 1d10 de dano de fogo (Presença).",
            "Em combate, como ação. Funciona de Longe.", AbilityUse.ACAO, null, TargetType.ENEMY,
            listOf(AbilityEffect.SpellAttack("1d10", Attr.PRE)), isSpell = true),
        Ability("truques_feiticeiro", "Truques de Feiticeiro", "Faíscas nos dedos, chamas que mudam de cor, uma voz que ecoa: pequenos prodígios que impressionam.",
            "Fora de combate, à vontade. Ajuda a impressionar ou distrair.", AbilityUse.EXPLORACAO, null, TargetType.SELF, isSpell = true),
        Ability("relampago_cadeia", "Relâmpago em Cadeia", "Um raio salta entre até 2 inimigos: cada um faz teste de Destreza e sofre 2d8 de dano (metade se passar).",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.FOCO to 1, TargetType.ENEMY_GROUP,
            listOf(AbilityEffect.SaveDamage("2d8", Attr.DES, Attr.PRE, halfOnSave = true, maxTargets = 2)), isSpell = true),
        Ability("olhar_encantador", "Olhar Encantador", "Seus olhos brilham: um inimigo faz teste de Intuição ou fica Atordoado por 1 rodada.",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.FOCO to 1, TargetType.ENEMY,
            listOf(AbilityEffect.SaveCondition(Condition.ATORDOADO, 1, Attr.INU, Attr.PRE)), isSpell = true),
        Ability("presenca_aterradora", "Presença Aterradora", "Sua sombra cresce na parede: até 2 inimigos fazem teste de Intuição ou ficam Amedrontados por 2 rodadas.",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.FOCO to 1, TargetType.ENEMY_GROUP,
            listOf(AbilityEffect.SaveCondition(Condition.AMEDRONTADO, 2, Attr.INU, Attr.PRE, maxTargets = 2)), isSpell = true),
        Ability("explosao_ignea", "Explosão Ígnea", "Uma explosão de fogo atinge até 3 inimigos: cada um faz teste de Destreza e sofre 4d6 de dano (metade se passar).",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.FOCO to 2, TargetType.ENEMY_GROUP,
            listOf(AbilityEffect.SaveDamage("4d6", Attr.DES, Attr.PRE, halfOnSave = true, maxTargets = 3)), isSpell = true, nivelMinimo = 3),
        // Clérigo
        Ability("bencao_divina", "Bênção Divina", "Até 3 aliados ficam Abençoados (+1d4 em ataques e testes) por 3 rodadas.",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.GRACA to 1, TargetType.ALL_ALLIES,
            listOf(AbilityEffect.GiveCondition(Condition.ABENCOADO, 3, maxTargets = 3)), isSpell = true),
        Ability("escudo_da_fe", "Escudo da Fé", "Um aliado (ou você) fica Protegido (+2 de Defesa) por 3 rodadas.",
            "Em combate, junto com outra ação.", AbilityUse.ACAO_BONUS, Resource.GRACA to 1, TargetType.ALLY,
            listOf(AbilityEffect.GiveCondition(Condition.PROTEGIDO, 3)), isSpell = true),
        Ability("expulsar_mortos", "Expulsar Mortos-Vivos", "Você ergue o símbolo sagrado e a luz da aurora queima: até 3 inimigos fazem teste de Intuição ou ficam Amedrontados por 2 rodadas. Feito para esqueletos e outros mortos, mas assusta qualquer um.",
            "Em combate, como ação.", AbilityUse.ACAO, Resource.GRACA to 1, TargetType.ENEMY_GROUP,
            listOf(AbilityEffect.SaveCondition(Condition.AMEDRONTADO, 2, Attr.INU, Attr.INU, maxTargets = 3)), isSpell = true, nivelMinimo = 2),
    ).associateBy { it.id }

    fun ability(id: String): Ability = abilities[id] ?: error("Habilidade desconhecida: $id")

    // ---------------- Classes ----------------
    val classes: Map<String, ClassDef> = listOf(
        ClassDef(
            "guardiao", "Guardião", "Combatente de armadura pesada que protege o grupo na linha de frente.",
            "Linha de frente: aguenta golpes e derruba inimigos Perto.", 10, Attr.FOR,
            mapOf(Attr.FOR to 15, Attr.VIG to 14, Attr.DES to 13, Attr.PRE to 12, Attr.INU to 10, Attr.INT to 8),
            listOf(Skill.ATLETISMO, Skill.INTIMIDACAO, Skill.PERCEPCAO, Skill.SOBREVIVENCIA, Skill.ACROBACIA, Skill.PERSUASAO), 2,
            listOf(Skill.ATLETISMO, Skill.PERCEPCAO),
            listOf("machadinha", "corda", "racao", "pocao_cura"), "espada_longa", "cota_malha", true,
            mapOf(1 to listOf("golpe_vigoroso", "segundo_folego"), 2 to listOf("postura_muralha"), 3 to listOf("furia_ondas")),
            mapOf(Resource.FOLEGO to listOf(2, 2, 3, 3, 4), Resource.SEGUNDO_FOLEGO to listOf(1, 1, 1, 2, 2)),
        ),
        ClassDef(
            "batedor", "Batedor", "Especialista ágil em furtividade, armadilhas e golpes precisos.",
            "Dano alto com Ataque Furtivo; ótimo em investigar e se esconder.", 8, Attr.DES,
            mapOf(Attr.DES to 15, Attr.INU to 14, Attr.VIG to 13, Attr.INT to 12, Attr.PRE to 10, Attr.FOR to 8),
            listOf(Skill.ACROBACIA, Skill.FURTIVIDADE, Skill.LADINAGEM, Skill.PERCEPCAO, Skill.INVESTIGACAO, Skill.ENGANACAO, Skill.SOBREVIVENCIA, Skill.PERSPICACIA), 3,
            listOf(Skill.FURTIVIDADE, Skill.PERCEPCAO, Skill.LADINAGEM),
            listOf("adaga", "arco_curto", "corda", "racao", "pocao_cura"), "rapieira", "gibao", false,
            mapOf(1 to listOf("ataque_furtivo", "passo_sombrio"), 2 to listOf("esquiva_instintiva")),
            mapOf(Resource.ESQUIVA to listOf(0, 1, 1, 1, 2)),
        ),
        ClassDef(
            "arcanista", "Arcanista", "Estudioso da magia das marés e das estrelas.",
            "Magias de controle e dano de Longe; frágil Perto dos inimigos.", 6, Attr.INT,
            mapOf(Attr.INT to 15, Attr.DES to 14, Attr.VIG to 13, Attr.INU to 12, Attr.PRE to 10, Attr.FOR to 8),
            listOf(Skill.ARCANISMO, Skill.HISTORIA, Skill.INVESTIGACAO, Skill.PERSPICACIA, Skill.MEDICINA, Skill.PERSUASAO), 2,
            listOf(Skill.ARCANISMO, Skill.INVESTIGACAO),
            listOf("adaga", "diario_tinta", "lanterna", "racao", "pocao_cura"), "cajado", null, false,
            mapOf(1 to listOf("dardo_arcano", "luz_fria"), 3 to listOf("rajada_mare")),
            mapOf(Resource.FOCO to listOf(3, 4, 6, 7, 8)),
            magiasEscolhas = 2, magiasOpcoes = listOf("escudo_cintilante", "nevoa_sono", "chama_salina"),
            magiasRecomendadas = listOf("nevoa_sono", "chama_salina"), atributoMagia = Attr.INT,
        ),
        ClassDef(
            "vigia", "Vigia da Maré", "Devota do mar que cura, abençoa e expulsa a bruma.",
            "Suporte: mantém o grupo de pé e enfraquece inimigos.", 8, Attr.INU,
            mapOf(Attr.INU to 15, Attr.VIG to 14, Attr.FOR to 13, Attr.PRE to 12, Attr.DES to 10, Attr.INT to 8),
            listOf(Skill.MEDICINA, Skill.PERSPICACIA, Skill.HISTORIA, Skill.PERSUASAO, Skill.PERCEPCAO, Skill.ARCANISMO), 2,
            listOf(Skill.MEDICINA, Skill.PERSPICACIA),
            listOf("simbolo_mare", "kit_curandeiro", "racao", "pocao_cura"), "maca", "escamas", true,
            mapOf(1 to listOf("lume_cortante", "toque_restaurador"), 3 to listOf("onda_revigorante")),
            mapOf(Resource.GRACA to listOf(3, 4, 6, 7, 8)),
            magiasEscolhas = 1, magiasOpcoes = listOf("bencao_mare", "palavra_comando"),
            magiasRecomendadas = listOf("bencao_mare"), atributoMagia = Attr.INU,
        ),
        // ---- Aventura medieval
        ClassDef(
            "guerreiro", "Guerreiro(a)", "Mestre das armas e da armadura, sempre na frente da batalha.",
            "Linha de frente: aguenta golpes, protege os amigos e bate forte Perto.", 10, Attr.FOR,
            mapOf(Attr.FOR to 15, Attr.VIG to 14, Attr.DES to 13, Attr.PRE to 12, Attr.INU to 10, Attr.INT to 8),
            listOf(Skill.ATLETISMO, Skill.INTIMIDACAO, Skill.PERCEPCAO, Skill.SOBREVIVENCIA, Skill.ACROBACIA, Skill.HISTORIA), 2,
            listOf(Skill.ATLETISMO, Skill.INTIMIDACAO),
            listOf("machadinha", "tocha", "racao", "pocao_cura"), "espada_longa", "cota_malha", true,
            mapOf(1 to listOf("golpe_poderoso", "segundo_folego"), 2 to listOf("postura_muralha"), 3 to listOf("ataque_extra")),
            mapOf(Resource.FOLEGO to listOf(2, 2, 3, 3, 4), Resource.SEGUNDO_FOLEGO to listOf(1, 1, 1, 2, 2)),
        ),
        ClassDef(
            "arqueiro", "Arqueiro(a)", "Atirador de olhos de falcão que acerta de longe o que os outros nem veem.",
            "Dano à distância, de Longe ou atrás de cobertura; ótimo em rastrear e vigiar.", 10, Attr.DES,
            mapOf(Attr.DES to 15, Attr.INU to 14, Attr.VIG to 13, Attr.FOR to 12, Attr.INT to 10, Attr.PRE to 8),
            listOf(Skill.PERCEPCAO, Skill.SOBREVIVENCIA, Skill.FURTIVIDADE, Skill.ATLETISMO, Skill.MEDICINA, Skill.INVESTIGACAO), 2,
            listOf(Skill.PERCEPCAO, Skill.SOBREVIVENCIA),
            listOf("espada_curta", "corda", "racao", "pocao_cura"), "arco_longo", "gibao", false,
            mapOf(1 to listOf("tiro_certeiro", "flecha_imobilizadora"), 2 to listOf("camuflagem"), 3 to listOf("disparo_duplo")),
            mapOf(Resource.FOLEGO to listOf(2, 2, 3, 3, 4)),
            atributoMagia = Attr.DES,
        ),
        ClassDef(
            "ladino", "Ladino(a)", "Gatuno ágil que abre fechaduras, some nas sombras e acerta onde dói.",
            "Dano alto com Ataque Furtivo; ótimo em fechaduras, armadilhas e conversas tortas.", 8, Attr.DES,
            mapOf(Attr.DES to 15, Attr.INU to 14, Attr.VIG to 13, Attr.PRE to 12, Attr.INT to 10, Attr.FOR to 8),
            listOf(Skill.ACROBACIA, Skill.FURTIVIDADE, Skill.LADINAGEM, Skill.PERCEPCAO, Skill.INVESTIGACAO, Skill.ENGANACAO, Skill.PERSPICACIA, Skill.PERSUASAO), 3,
            listOf(Skill.FURTIVIDADE, Skill.LADINAGEM, Skill.ENGANACAO),
            listOf("adaga", "arco_curto", "corda", "racao", "pocao_cura"), "espada_curta", "gibao", false,
            mapOf(1 to listOf("ataque_furtivo", "passo_sombrio"), 2 to listOf("esquiva_instintiva")),
            mapOf(Resource.ESQUIVA to listOf(0, 1, 1, 1, 2)),
        ),
        ClassDef(
            "mago", "Mago(a)", "Estudioso de grimórios que dobra o mundo com fórmulas e runas.",
            "Magias de controle e de área, de Longe; frágil Perto dos inimigos.", 6, Attr.INT,
            mapOf(Attr.INT to 15, Attr.DES to 14, Attr.VIG to 13, Attr.INU to 12, Attr.PRE to 10, Attr.FOR to 8),
            listOf(Skill.ARCANISMO, Skill.HISTORIA, Skill.INVESTIGACAO, Skill.PERSPICACIA, Skill.MEDICINA, Skill.PERSUASAO), 2,
            listOf(Skill.ARCANISMO, Skill.HISTORIA),
            listOf("adaga", "livro_runas", "tocha", "racao", "pocao_cura"), "cajado_carvalho", null, false,
            mapOf(1 to listOf("dardo_arcano", "luz_arcana"), 3 to listOf("onda_de_choque")),
            mapOf(Resource.FOCO to listOf(3, 4, 6, 7, 8)),
            magiasEscolhas = 2, magiasOpcoes = listOf("escudo_cintilante", "nevoa_sono", "orbe_de_fogo", "teia_arcana"),
            magiasRecomendadas = listOf("nevoa_sono", "orbe_de_fogo"), atributoMagia = Attr.INT,
        ),
        ClassDef(
            "feiticeiro", "Feiticeiro(a)", "Nasceu com magia no sangue: fogo e raios saem de dentro, não de livros.",
            "Dano mágico forte e encantamentos; usa Presença em vez de estudo.", 6, Attr.PRE,
            mapOf(Attr.PRE to 15, Attr.VIG to 14, Attr.DES to 13, Attr.INU to 12, Attr.INT to 10, Attr.FOR to 8),
            listOf(Skill.ARCANISMO, Skill.ENGANACAO, Skill.INTIMIDACAO, Skill.PERSUASAO, Skill.PERSPICACIA, Skill.HISTORIA), 2,
            listOf(Skill.INTIMIDACAO, Skill.PERSUASAO),
            listOf("adaga", "tocha", "racao", "pocao_cura"), "cajado_carvalho", null, false,
            mapOf(1 to listOf("raio_de_fogo", "truques_feiticeiro"), 3 to listOf("explosao_ignea")),
            mapOf(Resource.FOCO to listOf(3, 4, 6, 7, 8)),
            magiasEscolhas = 2, magiasOpcoes = listOf("escudo_cintilante", "relampago_cadeia", "olhar_encantador", "presenca_aterradora"),
            magiasRecomendadas = listOf("relampago_cadeia", "olhar_encantador"), atributoMagia = Attr.PRE,
        ),
        ClassDef(
            "clerigo", "Clérigo(a)", "Servo do Templo da Aurora: cura, abençoa e espanta os mortos-vivos.",
            "Suporte: mantém o grupo de pé e é a arma do grupo contra esqueletos e espectros.", 8, Attr.INU,
            mapOf(Attr.INU to 15, Attr.VIG to 14, Attr.FOR to 13, Attr.PRE to 12, Attr.DES to 10, Attr.INT to 8),
            listOf(Skill.MEDICINA, Skill.PERSPICACIA, Skill.HISTORIA, Skill.PERSUASAO, Skill.ARCANISMO, Skill.PERCEPCAO), 2,
            listOf(Skill.MEDICINA, Skill.HISTORIA),
            listOf("simbolo_aurora", "kit_curandeiro", "racao", "pocao_cura"), "maca", "escamas", true,
            mapOf(1 to listOf("lume_cortante", "toque_restaurador"), 2 to listOf("expulsar_mortos"), 3 to listOf("onda_revigorante")),
            mapOf(Resource.GRACA to listOf(3, 4, 6, 7, 8)),
            magiasEscolhas = 1, magiasOpcoes = listOf("bencao_divina", "palavra_comando", "escudo_da_fe"),
            magiasRecomendadas = listOf("bencao_divina"), atributoMagia = Attr.INU,
        ),
    ).associateBy { it.id }

    fun clazz(id: String): ClassDef = classes[id] ?: error("Classe desconhecida: $id")

    // ---------------- Origens ----------------
    val origins: Map<String, OriginDef> = listOf(
        OriginDef("pescador", "Pescador(a) de Brisaleira", "Cresceu nos barcos da vila e conhece cada rocha da enseada.",
            listOf(Skill.ATLETISMO, Skill.SOBREVIVENCIA), mapOf(Attr.VIG to 1, Attr.FOR to 1), "rede",
            "Gente da vila: os moradores de Brisaleira confiam em você e falam mais à vontade."),
        OriginDef("erudito", "Erudito(a) do Arquivo de Sal", "Passou anos copiando mapas e crônicas no arquivo do templo.",
            listOf(Skill.HISTORIA, Skill.INVESTIGACAO), mapOf(Attr.INT to 1, Attr.INU to 1), "diario_tinta",
            "Letra antiga: você consegue ler escritas e símbolos antigos que outros não entendem."),
        OriginDef("contrabandista", "Contrabandista arrependido(a)", "Já atravessou cargas proibidas pela bruma; hoje tenta andar na linha.",
            listOf(Skill.FURTIVIDADE, Skill.ENGANACAO), mapOf(Attr.DES to 1, Attr.PRE to 1), "ferramentas_ladrao",
            "Rotas secretas: você conhece passagens escondidas e sabe falar a língua dos portos."),
        OriginDef("novico", "Noviço(a) do Templo das Marés", "Criado(a) entre cânticos e curas no templo da enseada.",
            listOf(Skill.MEDICINA, Skill.PERSPICACIA), mapOf(Attr.INU to 1, Attr.VIG to 1), "kit_curandeiro",
            "Cânticos antigos: você reconhece rezas e cantos sagrados, até os de outros povos."),
        OriginDef("ex_guarda", "Ex-guarda da Companhia", "Serviu como guarda de caravanas do Consórcio do Sal Branco antes de largar o uniforme.",
            listOf(Skill.INTIMIDACAO, Skill.PERCEPCAO), mapOf(Attr.FOR to 1, Attr.PRE to 1), "insignia_velha",
            "Conhece o regulamento: você sabe como o Consórcio pensa e reconhece seus agentes."),
        // ---- Aventura medieval
        OriginDef("escudeiro", "Escudeiro(a) de Corvalto", "Cresceu limpando armaduras e cuidando de cavalos no Castelo de Corvalto.",
            listOf(Skill.ATLETISMO, Skill.HISTORIA), mapOf(Attr.FOR to 1, Attr.VIG to 1), "brasao_corvalto",
            "Gente do castelo: guardas e criados de Corvalto confiam em você e abrem portas que estariam fechadas."),
        OriginDef("cacador", "Caçador(a) do Bosque Velho", "Viveu de armadilhas e trilhas no Bosque Velho, entre lobos e aranhas.",
            listOf(Skill.SOBREVIVENCIA, Skill.PERCEPCAO), mapOf(Attr.DES to 1, Attr.INU to 1), "corda",
            "Trilheiro: você lê pegadas, conhece as feras do bosque e não se perde nas matas."),
        OriginDef("aprendiz", "Aprendiz da Torre", "Varreu o chão e copiou grimórios na torre de um mago antes de seguir caminho.",
            listOf(Skill.ARCANISMO, Skill.INVESTIGACAO), mapOf(Attr.INT to 1, Attr.INU to 1), "livro_runas",
            "Olho de runa: você reconhece selos, círculos mágicos e escritas arcanas."),
        OriginDef("estalajadeiro", "Filho(a) de estalajadeiro", "Cresceu servindo canecas e ouvindo histórias de viajantes numa estalagem de estrada.",
            listOf(Skill.PERSUASAO, Skill.PERSPICACIA), mapOf(Attr.PRE to 1, Attr.INU to 1), "dados_osso",
            "Ouvido de taverna: as pessoas contam boatos a você sem perceber."),
        OriginDef("andarilho", "Andarilho(a) das estradas", "Já foi ladrão de estrada; hoje diz que só rouba de quem merece.",
            listOf(Skill.FURTIVIDADE, Skill.ENGANACAO), mapOf(Attr.DES to 1, Attr.PRE to 1), "ferramentas_ladrao",
            "Lei da estrada: você conhece atalhos, esconderijos e o jeito de bandidos e goblins."),
        OriginDef("acolito", "Acólito(a) do Templo da Aurora", "Foi criado no templo, entre preces ao sol nascente e ritos para os mortos.",
            listOf(Skill.MEDICINA, Skill.PERSPICACIA), mapOf(Attr.INU to 1, Attr.VIG to 1), "kit_curandeiro",
            "Rito dos mortos: você sabe como os mortos-vivos se erguem e como fazê-los descansar."),
    ).associateBy { it.id }

    fun origin(id: String): OriginDef = origins[id] ?: error("Origem desconhecida: $id")

    val portraits = listOf(
        "retrato_01" to "Marinheira de lenço vermelho",
        "retrato_02" to "Erudito de óculos redondos",
        "retrato_03" to "Guerreira de trança",
        "retrato_04" to "Batedor encapuzado",
        "retrato_05" to "Sacerdotisa de véu azul",
        "retrato_06" to "Velho lobo-do-mar",
        "retrato_07" to "Jovem de cabelo cacheado",
        "retrato_08" to "Mercenária de cicatriz",
    )
}
