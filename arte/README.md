# Direção de arte • Crônicas da Maré

## Avatares jogáveis

Os retratos abaixo usam os mesmos identificadores das fichas salvas. Os JPGs de 384 × 384 ficam em [assets/img](../app/src/main/assets/img).

### A Luz de Brisaleira

![retrato_01](../app/src/main/assets/img/retrato_01.jpg) ![retrato_02](../app/src/main/assets/img/retrato_02.jpg) ![retrato_03](../app/src/main/assets/img/retrato_03.jpg) ![retrato_04](../app/src/main/assets/img/retrato_04.jpg)

![retrato_05](../app/src/main/assets/img/retrato_05.jpg) ![retrato_06](../app/src/main/assets/img/retrato_06.jpg) ![retrato_07](../app/src/main/assets/img/retrato_07.jpg) ![retrato_08](../app/src/main/assets/img/retrato_08.jpg)

### O Que Sonha Sob o Sal

![retrato_t01](../app/src/main/assets/img/retrato_t01.jpg) ![retrato_t02](../app/src/main/assets/img/retrato_t02.jpg) ![retrato_t03](../app/src/main/assets/img/retrato_t03.jpg) ![retrato_t04](../app/src/main/assets/img/retrato_t04.jpg)

![retrato_t05](../app/src/main/assets/img/retrato_t05.jpg) ![retrato_t06](../app/src/main/assets/img/retrato_t06.jpg) ![retrato_t07](../app/src/main/assets/img/retrato_t07.jpg) ![retrato_t08](../app/src/main/assets/img/retrato_t08.jpg)

[O Que Sonha Sob o Sal · Capa, três atos, cinco finais, retratos, inimigos e mapa regional](breu/README.md)

[A Luz de Brisaleira · Capa, três atos, finais, NPCs, inimigos e mapa](brisaleira/README.md)

Comece por [A Coroa de Brasa](coroa/). As pinturas originais deste lote foram geradas para o projeto com IA. Use os PNGs como referências visuais nas próximas ilustrações. As cópias leves já estão em app/src/main/assets/img. Não empacote os originais no aplicativo.

![Javali Dourado](../app/src/main/assets/img/cena_javali.jpg)

| Hugo Moleiro | Berta Cerveira |
| --- | --- |
| ![Hugo](../app/src/main/assets/img/npc_hugo.jpg) | ![Berta](../app/src/main/assets/img/npc_berta.jpg) |
| Cabelo castanho molhado, barba curta grisalha, farinha na camisa, avental de couro. | Lenço ocre, vestido verde, avental de linho, olhar atento. |

## Continuidade

A cena mostra a mão de Hugo pedindo socorro. O forcado descrito no roteiro ficou fora da ilustração. Preserve a história. Nas próximas cenas mantenha os traços dos rostos, roupas, materiais e escala. Aponte divergências antes de mudar o texto.

Use pintura a óleo figurativa, textura visível nas bordas, expressões naturais e contraste entre fogo âmbar e chuva azul-petróleo. Escolha o instante anterior à decisão. Não fixe a aparência dos heróis dos jogadores nem revele resultados possíveis. Evite letras, molduras, marcas e interface dentro da pintura.

Para ampliar a coleção, guarde o PNG com o mesmo nome-base em arte/coroa. Exporte JPEG sRGB sem metadados em app/src/main/assets/img, 1024 × 576 para cena e 384 × 384 para retrato. Preserve os 22% inferiores da cena para a faixa do título e centralize o rosto para recorte circular. Confira o resultado na escala de um chip de 24 dp. O gerador medieval ignora nomes com PNG nesta pasta. Se a arte ainda não existir, preserve o JPG anterior e registre a pendência.

O plano de implementação está em [PROMPT-MESA.md](../docs/PROMPT-MESA.md).

## Ato I • sete cenários em oito cenas

| Pedravau | O moinho saqueado |
| --- | --- |
| ![Bento e o poço](../app/src/main/assets/img/cena_pedravau.jpg) | ![Moinho](../app/src/main/assets/img/cena_moinho.jpg) |
| **Estrada da floresta** | **Boca da Toca Funda** |
| ![Estrada](../app/src/main/assets/img/cena_estrada_floresta.jpg) | ![Sentinelas](../app/src/main/assets/img/cena_toca_entrada.jpg) |
| **Salão de Gorgolho** | **Os mortos marcham** |
| ![Gorgolho](../app/src/main/assets/img/cena_toca_salao.jpg) | ![A praça à noite](../app/src/main/assets/img/cena_vila_noite.jpg) |

A abertura está no início deste guia. A cena c1_convocacao ainda reutiliza a vista da praça com Bento. Uma arte exclusiva para a chegada de Brunilda poderia usar a praça noturna após a batalha. A placa dos goblins reproduz a frase da aventura.

Para os retratos seguintes, use como referência o manto ocre e a barba de Bento na praça e a panela amassada e o manto de farinha de Gorgolho no salão. Para o ato II, confira CoroaAct2.kt e CoroaWorld.kt antes de compor o salão do castelo.

## Ato II • nove cenários

| Vale e castelo | Investigação e alianças | Descobertas e decisões |
| --- | --- | --- |
| [![Cruz dos Três Caminhos](../app/src/main/assets/img/cena_encruzilhada_medieval.jpg)](coroa/cena_encruzilhada_medieval.png) Cruz dos Três Caminhos | [![Salão de Corvalto](../app/src/main/assets/img/cena_salao_castelo.jpg)](coroa/cena_salao_castelo.png) Salão de Corvalto | [![Cripta dos barões](../app/src/main/assets/img/cena_cripta.jpg)](coroa/cena_cripta.png) Cripta dos barões |
| [![Aposentos do mordomo](../app/src/main/assets/img/cena_aposentos.jpg)](coroa/cena_aposentos.png) Aposentos do mordomo | [![Torre de Vidro-Negro](../app/src/main/assets/img/cena_torre.jpg)](coroa/cena_torre.png) Torre de Vidro-Negro | [![Laboratório de Aldemar](../app/src/main/assets/img/cena_torre_topo.jpg)](coroa/cena_torre_topo.png) Laboratório de Aldemar |
| [![Bosque Velho](../app/src/main/assets/img/cena_bosque.jpg)](coroa/cena_bosque.png) Bosque Velho | [![Acampamento da Horda](../app/src/main/assets/img/cena_acampamento_orc.jpg)](coroa/cena_acampamento_orc.png) Acampamento da Horda | [![Conselho de guerra](../app/src/main/assets/img/cena_conselho_guerra.jpg)](coroa/cena_conselho_guerra.png) Conselho de guerra |

Use o salão como referência dos rostos de Isolda, Rodrigo e Brunilda. O conselho reúne Isolda e Brunilda no mesmo ambiente. A cena do salão retrata a audiência inicial e continua sendo usada nas revisitas, mesmo se Rodrigo já tiver saído. Bico tem uma mancha clara no peito tanto na porta quanto no laboratório. O Monte Fendido visto na encruzilhada reaparece no mapa do conselho.

## Ato III • oito cenas e cinco finais

| Caminhos e encontros | A montanha |
| --- | --- |
| [![Sopé do Monte Fendido](../app/src/main/assets/img/cena_monte.jpg)](coroa/cena_monte.png) Sopé do Monte Fendido | [![Ponte do troll](../app/src/main/assets/img/cena_ponte.jpg)](coroa/cena_ponte.png) Ponte do troll |
| [![Minas velhas](../app/src/main/assets/img/cena_minas.jpg)](coroa/cena_minas.png) Minas velhas | [![Ossário dos mineiros](../app/src/main/assets/img/cena_ossario.jpg)](coroa/cena_ossario.png) Ossário dos mineiros |
| [![Salão da Fauce Rubra](../app/src/main/assets/img/cena_salao_dragao.jpg)](coroa/cena_salao_dragao.png) Salão da Fauce Rubra | [![Coroação sombria](../app/src/main/assets/img/cena_ritual.jpg)](coroa/cena_ritual.png) Coroação sombria |
| [![Despertar do dragão](../app/src/main/assets/img/cena_dragao.jpg)](coroa/cena_dragao.png) Despertar do dragão | [![Fúria da Fauce Rubra](../app/src/main/assets/img/cena_furia.jpg)](coroa/cena_furia.png) Fúria da Fauce Rubra |

Ao integrar este lote, inclua as referências de CoroaAct3.kt e CoroaWorld.kt. A imagem do despertar acompanha a conversa. A fúria aparece quando o diálogo se encerra em confronto e nos dois encontros de combate com Vharzul. Os PNGs ficam fora do APK.

<details>
<summary>Ver os cinco desfechos da campanha (spoilers)</summary>

[![O Sono do Dragão](../app/src/main/assets/img/fim_sono.jpg)](coroa/fim_sono.png) O Sono do Dragão

[![A Queda da Fauce Rubra](../app/src/main/assets/img/fim_dragao.jpg)](coroa/fim_dragao.png) A Queda da Fauce Rubra

[![O Pacto do Fogo](../app/src/main/assets/img/fim_pacto_fogo.jpg)](coroa/fim_pacto_fogo.png) O Pacto do Fogo

[![O Vale em Chamas](../app/src/main/assets/img/fim_chamas.jpg)](coroa/fim_chamas.png) O Vale em Chamas

[![O Senhor do Dragão](../app/src/main/assets/img/fim_sombrio.jpg)](coroa/fim_sombrio.png) O Senhor do Dragão

</details>

## Acervo da campanha

As 64 imagens referenciadas pela campanha têm originais PNG em [coroa](coroa/) e versões JPEG em app/src/main/assets/img. Há 24 cenários narrativos, cinco finais, 11 retratos de NPCs, 14 de adversários, oito de heróis, uma capa e um fundo de mapa. Algumas situações reutilizam a mesma pintura. O retrato extra de [Bico](coroa/extra_bico.png) fica apenas na pasta de arte.

### Castelo e mapa

| Corvalto | Vale de Corvalto |
| --- | --- |
| [![Corvalto](../app/src/main/assets/img/cena_castelo.jpg)](coroa/cena_castelo.png) | [![Vale de Corvalto](../app/src/main/assets/img/mapa_coroa.jpg)](coroa/mapa_coroa.png) |

O exterior do castelo serve de capa e de fundo no encontro com os guardas. Os 12 locais e as rotas do vale são desenhados por MapTab conforme as descobertas. Na validação em telas estreitas, confira a margem esquerda do nome da Torre de Vidro-Negro e a legibilidade onde os caminhos passam sob os nomes. Não grave os nomes na pintura.

### Heróis

| Bruna | Tália | Fino | Orlando |
| --- | --- | --- | --- |
| [![Bruna](../app/src/main/assets/img/retrato_m01.jpg)](coroa/retrato_m01.png) | [![Tália](../app/src/main/assets/img/retrato_m02.jpg)](coroa/retrato_m02.png) | [![Fino](../app/src/main/assets/img/retrato_m03.jpg)](coroa/retrato_m03.png) | [![Orlando](../app/src/main/assets/img/retrato_m04.jpg)](coroa/retrato_m04.png) |

| Zara | Benício | Anã | Bárbaro |
| --- | --- | --- | --- |
| [![Zara](../app/src/main/assets/img/retrato_m05.jpg)](coroa/retrato_m05.png) | [![Benício](../app/src/main/assets/img/retrato_m06.jpg)](coroa/retrato_m06.png) | [![Anã](../app/src/main/assets/img/retrato_m07.jpg)](coroa/retrato_m07.png) | [![Bárbaro](../app/src/main/assets/img/retrato_m08.jpg)](coroa/retrato_m08.png) |

### Personagens

Hugo e Berta aparecem na abertura deste guia.

| Isolda | Rodrigo | Brunilda | Bento |
| --- | --- | --- | --- |
| [![Isolda](../app/src/main/assets/img/npc_isolda.jpg)](coroa/npc_isolda.png) | [![Rodrigo](../app/src/main/assets/img/npc_rodrigo.jpg)](coroa/npc_rodrigo.png) | [![Brunilda](../app/src/main/assets/img/npc_brunilda.jpg)](coroa/npc_brunilda.png) | [![Bento](../app/src/main/assets/img/npc_bento.jpg)](coroa/npc_bento.png) |

| Aldemar | Morvan | Gorgolho | Ugra |
| --- | --- | --- | --- |
| [![Aldemar](../app/src/main/assets/img/npc_aldemar.jpg)](coroa/npc_aldemar.png) | [![Morvan](../app/src/main/assets/img/npc_morvan.jpg)](coroa/npc_morvan.png) | [![Gorgolho](../app/src/main/assets/img/npc_gorgolho.jpg)](coroa/npc_gorgolho.png) | [![Ugra](../app/src/main/assets/img/npc_ugra.jpg)](coroa/npc_ugra.png) |

### Criaturas e adversários

Vharzul, Gorgolho, Ugra, Rodrigo e Morvan usam o próprio retrato em combate. O troll jovem e Grumbo compartilham imagem.

| Vharzul | Troll | Lobo | Lobo-alfa |
| --- | --- | --- | --- |
| [![Vharzul](../app/src/main/assets/img/npc_vharzul.jpg)](coroa/npc_vharzul.png) | [![Troll](../app/src/main/assets/img/inimigo_troll.jpg)](coroa/inimigo_troll.png) | [![Lobo](../app/src/main/assets/img/inimigo_lobo.jpg)](coroa/inimigo_lobo.png) | [![Lobo-alfa](../app/src/main/assets/img/inimigo_lobo_alfa.jpg)](coroa/inimigo_lobo_alfa.png) |

| Goblin | Goblin arqueiro | Guerreiro orc | Lenhador |
| --- | --- | --- | --- |
| [![Goblin](../app/src/main/assets/img/inimigo_goblin.jpg)](coroa/inimigo_goblin.png) | [![Goblin arqueiro](../app/src/main/assets/img/inimigo_goblin_arqueiro.jpg)](coroa/inimigo_goblin_arqueiro.png) | [![Guerreiro orc](../app/src/main/assets/img/inimigo_orc.jpg)](coroa/inimigo_orc.png) | [![Lenhador](../app/src/main/assets/img/inimigo_valentao.jpg)](coroa/inimigo_valentao.png) |

| Esqueleto | Esqueleto arqueiro | Carniçal | Armadura animada |
| --- | --- | --- | --- |
| [![Esqueleto](../app/src/main/assets/img/inimigo_esqueleto.jpg)](coroa/inimigo_esqueleto.png) | [![Esqueleto arqueiro](../app/src/main/assets/img/inimigo_esqueleto_arqueiro.jpg)](coroa/inimigo_esqueleto_arqueiro.png) | [![Carniçal](../app/src/main/assets/img/inimigo_carnical.jpg)](coroa/inimigo_carnical.png) | [![Armadura animada](../app/src/main/assets/img/inimigo_armadura.jpg)](coroa/inimigo_armadura.png) |

| Aranha gigante | Aranha caçadora | Guarda de Corvalto |
| --- | --- | --- |
| [![Aranha gigante](../app/src/main/assets/img/inimigo_aranha.jpg)](coroa/inimigo_aranha.png) | [![Aranha caçadora](../app/src/main/assets/img/inimigo_aranha_filhote.jpg)](coroa/inimigo_aranha_filhote.png) | [![Guarda de Corvalto](../app/src/main/assets/img/inimigo_guarda_castelo.jpg)](coroa/inimigo_guarda_castelo.png) |
