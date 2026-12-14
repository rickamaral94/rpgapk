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
