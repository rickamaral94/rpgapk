# Direção de arte • Crônicas da Maré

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
