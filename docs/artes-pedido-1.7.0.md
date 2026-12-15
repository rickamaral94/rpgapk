# Pedido de artes: A Luz de Brisaleira II, O Mar que Recua (1.7.0)

O capítulo 2 já funciona com pinturas do capítulo 1 no lugar das que faltam. Esta lista diz o que pintar, com o nome de arquivo que o jogo vai usar.

Para trocar uma imagem provisória:
1. Pinte a imagem e coloque o arquivo com o nome indicado.
2. Mude a referência no conteúdo (`Brisa2Act1.kt`, `Brisa2Act2.kt`, `Brisa2Act3.kt` ou `Brisa2World.kt`).
3. Rode o `ArtTest` e o `tools/art/check-apk.py`. Eles conferem se toda imagem citada existe e se todo JPG do APK é usado.

**Formatos:** os mesmos da coleção da 1.6.3. Cenas e finais em 1024 × 576, retratos e adversários em 384 × 384, JPG sRGB no APK e o PNG original em `arte/`.

**Estilo:** pintura a óleo digital, a mesma da Brisaleira:
- costa atlântica, luz baixa, maresia;
- casacas azuis do Consórcio, conchas e tranças do Recife.

**Cenário:** um ano depois do capítulo 1. O mar recuou e deixou a baía seca: lama, poças, peixes morrendo, barcos tombados e o casco de um navio antigo à vista.

## Prioridade 1: rostos que hoje usam um retrato emprestado

| Arquivo novo | Quem | Hoje usa | Descrição |
| --- | --- | --- | --- |
| `npc_aina` | Ainá, cantora do Recife | `retrato_01` (um retrato jogável) | Moça de 16 anos, tranças com contas de concha, pulsos marcados por grilhões. Corajosa e envergonhada. Hoje, se um jogador escolher a "Marinheira de lenço vermelho", Ainá aparece com o rosto dele. |
| `npc_otilia` | Otília Brandão, Superintendente do Consórcio | `npc_isolda` (a herdeira de Corvalto, da Coroa de Brasa) | Mulher de quarenta e poucos anos, cabelo negro preso, casaca azul-escura, livro de contas debaixo do braço. Educada, fria, precisa. |
| `inimigo_otilia` | Otília em combate | `npc_isolda` | A mesma Otília, com florete fino e um apito de prata. O rochedo do sino ao fundo. |

## Prioridade 2: lugares novos

| Arquivo novo | Cena (id) | Hoje usa | Descrição |
| --- | --- | --- | --- |
| `cena_baia_seca` | b1_chegada, b1_leito | `cena_brisaleira_chegada`, `cena_docas` | A baía de Brisaleira sem água: lama até o recife, barcos tombados, moradores salvando peixes nas poças, estacas do Consórcio marcando uma trilha. |
| `cena_sino_noite` | b1_sino, b1_otilia, b3_sino | `cena_passadico` | O rochedo do Sino Afogado à meia-noite, lua cheia, o sino de bronze numa armação de madeira, guardas com lanternas. |
| `cena_casco_estrela` | b2_estrela | `cena_docas` | O casco da Estrela de Ondral, um navio de 120 anos, encalhado na lama, coberto de cracas, com mergulhadores de capacete de latão em volta. |
| `cena_cabine_estrela` | b2_cabine | `cena_gruta_eco` | A cabine do capitão: uma viga caída, um cofre de chumbo, o diário de bordo, luz entrando pelas frestas do casco. |
| `cena_garca_branca` | b2_garca | `cena_barco_bruma` | O navio Garça Branca, do Consórcio, ancorado além do recife em águas fundas, com atiradores no convés. |
| `cena_porao_garca` | b2_porao | `cena_armazem` | O porão da Garça: Ainá acorrentada perto de um tubo de latão que leva a voz ao sino, e Quina numa mesinha com chá. |
| `cena_recife_canto` | b2_recife | `cena_gruta_eco` | A gruta do Recife com o coro de cantoras, conchas e água verde e luminosa. |
| `cena_vespera_onda` | b3_vespera, b3_onda | `cena_bruma` | A noite da maré grande: a parede escura do mar se erguendo além do recife e a vila com algumas janelas acesas. |
| `cena_canto_retorno` | b3_canto | `cena_farol` | Cantar o Retorno dentro do sino, com a onda chegando ao fundo. |

## Prioridade 3: finais

| Arquivo novo | Final | Hoje usa | Descrição |
| --- | --- | --- | --- |
| `fim2_carta` | A Carta do Sal | `fim_pacto` | Magistrados de Porto Aurífero com a Carta do Sal. As salinas voltam ao povo do Recife. |
| `fim2_mare_mansa` | A Maré Mansa | `cena_depois_bruma` | O mar voltando devagar, os barcos boiando de novo, o casco da Estrela afundando em silêncio. |
| `fim2_silencio` | O Preço do Silêncio | `fim_vendida` | A Carta num cofre do Consórcio. Moedas na vila e o Recife olhando de longe. |
| `fim2_onda` | A Grande Onda | `fim_bruma` | A manhã depois da onda: tábuas pelas ruas, gente reconstruindo. |
| `fim2_queimada` | A Carta Queimada | `cena_barco_bruma` | Otília no rochedo com a Carta virando cinza na lanterna, e o bote do Consórcio esperando. |

## Prioridade 4: adversários

| Arquivo novo | Adversário | Hoje usa | Descrição |
| --- | --- | --- | --- |
| `inimigo_mergulhador` | Mergulhador do Consórcio | `inimigo_mercenario` | Roupa de lona, capacete de latão, faca de mergulho e arpão curto. |
| `inimigo_tripulante` | Tripulante da Estrela | `inimigo_afogado` | Afogado de 120 anos, coberto de cracas, de uniforme de marinheiro antigo. |
| `inimigo_capitao_estrela` | Capitão da Estrela | `inimigo_capitao` | Coroa de corais negros e espada roída pelo sal. Pode ser uma variação do Capitão Afogado do capítulo 1. |

Os guardas veteranos e os atiradores podem continuar com `inimigo_guarda` e `inimigo_besteiro`: são os mesmos uniformes do Consórcio.
