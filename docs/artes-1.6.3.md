# Relação das imagens do APK (1.6.3)

São 199 pinturas em `app/src/main/assets/img`, todas em JPG sRGB:
- cenas, capas e finais em 1024 × 576;
- mapas em 1024 × 1024;
- retratos, personagens e adversários em 384 × 384.

Os PNGs originais ficam em [arte/](../arte) e não vão para o APK.

Como a coleção é conferida:
- `ArtTest` gera esta tabela a partir do conteúdo do jogo, com `RPG_ARTE=<arquivo>`;
- toda imagem citada existe, e todo JPG do APK aparece em algum lugar do jogo;
- [tools/art/check-apk.py](../tools/art/check-apk.py) confere, byte a byte, que o pacote leva exatamente esses 199 arquivos.

Três pinturas ficam só em arte/, como referência de galeria (veja os README de cada pasta):
- `extra_bico`;
- `npc_ferraz_1919`;
- `npc_celeste_1919`.

Os 40 retratos jogáveis estão no APK como JPG de 384 × 384, mas os PNGs originais deles não estão no repositório.

| Campanha | Imagem | Tamanho | Onde aparece |
| --- | --- | --- | --- |
| Tela inicial | `capa_inicio` | 1024×576, 175 KB | tela inicial |
| A Luz de Brisaleira | `capa_brisaleira` | 1024×576, 216 KB | capa (escolha da aventura e prefácio) |
| A Luz de Brisaleira | `cena_armazem` | 1024×576, 281 KB | cena 2: O armazém de sal; combate: O Armazém de Sal |
| A Luz de Brisaleira | `cena_arquivo` | 1024×576, 320 KB | cena 2: O Arquivo de Sal |
| A Luz de Brisaleira | `cena_barco_bruma` | 1024×576, 257 KB | cena 3: O barco na bruma |
| A Luz de Brisaleira | `cena_benedita` | 1024×576, 270 KB | cena 2: Benedita sob pressão |
| A Luz de Brisaleira | `cena_brisaleira_chegada` | 1024×576, 280 KB | cena 1: Chegada a Brisaleira |
| A Luz de Brisaleira | `cena_bruma` | 1024×576, 276 KB | cena 2: A Noite da Bruma; combate: A Noite da Bruma; combate: A Noite da Bruma (com aliados) |
| A Luz de Brisaleira | `cena_casa` | 1024×576, 264 KB | cena 1: A casa da faroleira |
| A Luz de Brisaleira | `cena_confronto` | 1024×576, 264 KB | cena 3: Vozes na gruta; combate: O Inspetor na Gruta; combate: A Fúria de Taren |
| A Luz de Brisaleira | `cena_conselho` | 1024×576, 277 KB | cena 1: Conselho ao amanhecer |
| A Luz de Brisaleira | `cena_decisao` | 1024×576, 249 KB | cena 3: O destino do farol |
| A Luz de Brisaleira | `cena_depois_bruma` | 1024×576, 303 KB | cena 2: Depois da bruma |
| A Luz de Brisaleira | `cena_docas` | 1024×576, 228 KB | cena 1: As docas; combate: Vultos na Bruma |
| A Luz de Brisaleira | `cena_encruzilhada` | 1024×576, 286 KB | cena 2: A Estrada das Falésias |
| A Luz de Brisaleira | `cena_farol` | 1024×576, 240 KB | cena 1: O Farol da Vigília; combate: Lanternas no Farol |
| A Luz de Brisaleira | `cena_farol_topo` | 1024×576, 228 KB | cena 1: A sala da lâmpada |
| A Luz de Brisaleira | `cena_gruta_conchas` | 1024×576, 367 KB | cena 2: A Gruta das Conchas; combate: A Prova do Arpão; combate: Ataque à Gruta das Conchas |
| A Luz de Brisaleira | `cena_gruta_eco` | 1024×576, 280 KB | cena 3: A descida |
| A Luz de Brisaleira | `cena_ilda_livre` | 1024×576, 265 KB | cena 2: A faroleira livre |
| A Luz de Brisaleira | `cena_passadico` | 1024×576, 180 KB | cena 1: O passadiço |
| A Luz de Brisaleira | `cena_porta_canto` | 1024×576, 295 KB | cena 3: A parede de madrepérola |
| A Luz de Brisaleira | `cena_salinas` | 1024×576, 280 KB | cena 2: As salinas do Consórcio; combate: Alarme nas Salinas; combate: Ataque às Salinas |
| A Luz de Brisaleira | `cena_taverna` | 1024×576, 281 KB | cena 1: Taverna Âncora Torta; combate: Briga na Âncora Torta |
| A Luz de Brisaleira | `cena_vila` | 1024×576, 276 KB | cena 1: A praça de Brisaleira |
| A Luz de Brisaleira | `fim_bruma` | 1024×576, 216 KB | final: A Bruma Vence; desfecho: A Bruma Vence |
| A Luz de Brisaleira | `fim_luz` | 1024×576, 227 KB | final: A Luz Renovada; desfecho: A Luz Renovada |
| A Luz de Brisaleira | `fim_pacto` | 1024×576, 355 KB | final: O Pacto das Duas Marés; desfecho: O Pacto das Duas Marés |
| A Luz de Brisaleira | `fim_passagem` | 1024×576, 306 KB | final: A Passagem dos Afogados; desfecho: A Passagem dos Afogados |
| A Luz de Brisaleira | `fim_vendida` | 1024×576, 255 KB | final: A Luz Vendida; desfecho: A Luz Vendida |
| A Luz de Brisaleira | `inimigo_afogado` | 384×384, 94 KB | adversário: Afogado da bruma |
| A Luz de Brisaleira | `inimigo_afogado_errante` | 384×384, 61 KB | adversário: Afogado errante |
| A Luz de Brisaleira | `inimigo_besteiro` | 384×384, 76 KB | adversário: Lanterna Parda (besteiro) |
| A Luz de Brisaleira | `inimigo_capitao` | 384×384, 77 KB | adversário: Capitão Afogado |
| A Luz de Brisaleira | `inimigo_estivador` | 384×384, 89 KB | adversário: Estivador brigão |
| A Luz de Brisaleira | `inimigo_guarda` | 384×384, 74 KB | adversário: Guarda do Consórcio |
| A Luz de Brisaleira | `inimigo_mercenario` | 384×384, 79 KB | adversário: Lanterna Parda (espadachim) |
| A Luz de Brisaleira | `inimigo_quina` | 384×384, 80 KB | adversário: Lázaro Quina |
| A Luz de Brisaleira | `inimigo_recife` | 384×384, 104 KB | adversário: Guerreiro do Recife |
| A Luz de Brisaleira | `inimigo_taren` | 384×384, 105 KB | adversário: Taren |
| A Luz de Brisaleira | `mapa_base` | 1024×1024, 505 KB | mapa |
| A Luz de Brisaleira | `npc_anselmo` | 384×384, 88 KB | personagem: Frei Anselmo |
| A Luz de Brisaleira | `npc_benedita` | 384×384, 78 KB | personagem: Benedita Coralina |
| A Luz de Brisaleira | `npc_ilda` | 384×384, 79 KB | personagem: Ilda Maresia |
| A Luz de Brisaleira | `npc_joca` | 384×384, 77 KB | personagem: Joca Ferrugem |
| A Luz de Brisaleira | `npc_nilo` | 384×384, 66 KB | personagem: Nilo das Redes |
| A Luz de Brisaleira | `npc_quina` | 384×384, 63 KB | personagem: Lázaro Quina |
| A Luz de Brisaleira | `npc_rosa` | 384×384, 65 KB | personagem: Rosa Vidal |
| A Luz de Brisaleira | `npc_salua` | 384×384, 97 KB | personagem: Saluá |
| A Luz de Brisaleira | `npc_taren` | 384×384, 90 KB | personagem: Taren |
| A Luz de Brisaleira | `npc_tome` | 384×384, 72 KB | personagem: Tomé Maresia |
| A Luz de Brisaleira | `retrato_01` | 384×384, 61 KB | avatar: Marinheira de lenço vermelho; avatar padrão |
| A Luz de Brisaleira | `retrato_02` | 384×384, 54 KB | avatar feminino: Arcanista; avatar: Erudita de óculos redondos; personagem pronto: Teodora Lume; avatar padrão |
| A Luz de Brisaleira | `retrato_03` | 384×384, 67 KB | avatar feminino: Guardião; avatar: Guerreira de trança; personagem pronto: Marta Salgueiro; avatar padrão |
| A Luz de Brisaleira | `retrato_04` | 384×384, 49 KB | avatar masculino: Batedor; avatar: Batedor encapuzado; personagem pronto: Ilan Corvo; avatar padrão |
| A Luz de Brisaleira | `retrato_05` | 384×384, 61 KB | avatar feminino: Vigia da Maré; avatar: Sacerdotisa de véu azul; personagem pronto: Irmã Celeste; avatar padrão |
| A Luz de Brisaleira | `retrato_06` | 384×384, 70 KB | avatar: Velho lobo-do-mar; avatar padrão |
| A Luz de Brisaleira | `retrato_07` | 384×384, 63 KB | avatar: Jovem de cabelo cacheado; avatar padrão |
| A Luz de Brisaleira | `retrato_08` | 384×384, 56 KB | avatar: Mercenária de cicatriz; avatar padrão |
| A Luz de Brisaleira | `retrato_bclasse0` | 384×384, 71 KB | avatar masculino: Guardião; avatar: Guardião de armadura |
| A Luz de Brisaleira | `retrato_bclasse1` | 384×384, 73 KB | avatar feminino: Batedor; avatar: Batedora de capuz |
| A Luz de Brisaleira | `retrato_bclasse2` | 384×384, 74 KB | avatar masculino: Arcanista; avatar: Arcanista de óculos |
| A Luz de Brisaleira | `retrato_bclasse3` | 384×384, 81 KB | avatar masculino: Vigia da Maré; avatar: Sacerdote da Maré |
| A Coroa de Brasa | `cena_acampamento_orc` | 1024×576, 324 KB | cena 2: O acampamento da Horda; combate: O desafio de Ugra |
| A Coroa de Brasa | `cena_aposentos` | 1024×576, 229 KB | cena 2: Os aposentos do mordomo |
| A Coroa de Brasa | `cena_bosque` | 1024×576, 301 KB | cena 2: O Bosque Velho; combate: A teia do Bosque Velho |
| A Coroa de Brasa | `cena_castelo` | 1024×576, 331 KB | capa (escolha da aventura e prefácio); combate: Alarme no castelo |
| A Coroa de Brasa | `cena_conselho_guerra` | 1024×576, 299 KB | cena 2: O conselho de guerra |
| A Coroa de Brasa | `cena_cripta` | 1024×576, 251 KB | cena 2: A cripta dos barões |
| A Coroa de Brasa | `cena_dragao` | 1024×576, 277 KB | cena 3: O despertar do dragão |
| A Coroa de Brasa | `cena_encruzilhada_medieval` | 1024×576, 312 KB | cena 2: A Cruz dos Três Caminhos |
| A Coroa de Brasa | `cena_estrada_floresta` | 1024×576, 250 KB | cena 1: A estrada da floresta; combate: Lobos na estrada |
| A Coroa de Brasa | `cena_furia` | 1024×576, 276 KB | cena 3: A fúria da Fauce Rubra; combate: A Fauce Rubra; combate: A Fauce Rubra (com aliados) |
| A Coroa de Brasa | `cena_javali` | 1024×576, 249 KB | cena 1: O Javali Dourado; combate: Briga no Javali Dourado |
| A Coroa de Brasa | `cena_minas` | 1024×576, 258 KB | cena 3: As minas velhas |
| A Coroa de Brasa | `cena_moinho` | 1024×576, 300 KB | cena 1: O moinho saqueado |
| A Coroa de Brasa | `cena_monte` | 1024×576, 289 KB | cena 3: A base do Monte Fendido |
| A Coroa de Brasa | `cena_ossario` | 1024×576, 281 KB | cena 3: O ossário dos mineiros; combate: O Ossário |
| A Coroa de Brasa | `cena_pedravau` | 1024×576, 290 KB | cena 1: A praça de Pedravau; cena 1: O corvo de Corvalto |
| A Coroa de Brasa | `cena_ponte` | 1024×576, 316 KB | cena 3: A ponte do troll; combate: O troll da ponte |
| A Coroa de Brasa | `cena_ritual` | 1024×576, 281 KB | cena 3: A coroação sombria |
| A Coroa de Brasa | `cena_salao_castelo` | 1024×576, 240 KB | cena 2: O salão de Corvalto; combate: O mordomo desmascarado |
| A Coroa de Brasa | `cena_salao_dragao` | 1024×576, 273 KB | cena 3: O salão da Fauce Rubra; combate: Morvan, o Necromante; combate: Morvan, o Necromante (com aliados) |
| A Coroa de Brasa | `cena_toca_entrada` | 1024×576, 245 KB | cena 1: A boca da Toca Funda; combate: Sentinelas da Toca Funda |
| A Coroa de Brasa | `cena_toca_salao` | 1024×576, 334 KB | cena 1: O salão de Gorgolho; combate: O salão de Gorgolho |
| A Coroa de Brasa | `cena_torre` | 1024×576, 234 KB | cena 2: A porta da Torre de Vidro-Negro; combate: As armaduras da torre |
| A Coroa de Brasa | `cena_torre_topo` | 1024×576, 303 KB | cena 2: O laboratório de Aldemar |
| A Coroa de Brasa | `cena_vila_noite` | 1024×576, 323 KB | cena 1: Os mortos marcham; combate: Os ossudos atacam Pedravau |
| A Coroa de Brasa | `fim_chamas` | 1024×576, 328 KB | final: O Vale em Chamas; desfecho: O Vale em Chamas |
| A Coroa de Brasa | `fim_dragao` | 1024×576, 203 KB | final: A Queda da Fauce Rubra; desfecho: A Queda da Fauce Rubra |
| A Coroa de Brasa | `fim_pacto_fogo` | 1024×576, 305 KB | final: O Pacto do Fogo; desfecho: O Pacto do Fogo |
| A Coroa de Brasa | `fim_sombrio` | 1024×576, 230 KB | final: O Senhor do Dragão; desfecho: O Senhor do Dragão |
| A Coroa de Brasa | `fim_sono` | 1024×576, 238 KB | final: O Sono do Dragão; desfecho: O Sono do Dragão |
| A Coroa de Brasa | `inimigo_aranha` | 384×384, 76 KB | adversário: Aranha gigante |
| A Coroa de Brasa | `inimigo_aranha_filhote` | 384×384, 83 KB | adversário: Aranha caçadora |
| A Coroa de Brasa | `inimigo_armadura` | 384×384, 85 KB | adversário: Armadura animada |
| A Coroa de Brasa | `inimigo_carnical` | 384×384, 61 KB | adversário: Carniçal |
| A Coroa de Brasa | `inimigo_esqueleto` | 384×384, 81 KB | adversário: Esqueleto |
| A Coroa de Brasa | `inimigo_esqueleto_arqueiro` | 384×384, 64 KB | adversário: Esqueleto arqueiro |
| A Coroa de Brasa | `inimigo_goblin` | 384×384, 76 KB | adversário: Goblin da Toca Funda |
| A Coroa de Brasa | `inimigo_goblin_arqueiro` | 384×384, 71 KB | adversário: Goblin arqueiro |
| A Coroa de Brasa | `inimigo_guarda_castelo` | 384×384, 69 KB | adversário: Guarda de Corvalto |
| A Coroa de Brasa | `inimigo_lobo` | 384×384, 67 KB | adversário: Lobo cinzento |
| A Coroa de Brasa | `inimigo_lobo_alfa` | 384×384, 74 KB | adversário: Lobo-alfa |
| A Coroa de Brasa | `inimigo_orc` | 384×384, 70 KB | adversário: Guerreiro orc |
| A Coroa de Brasa | `inimigo_troll` | 384×384, 89 KB | adversário: Troll da ponte; adversário: Troll jovem |
| A Coroa de Brasa | `inimigo_valentao` | 384×384, 78 KB | adversário: Lenhador brigão |
| A Coroa de Brasa | `mapa_coroa` | 1024×1024, 342 KB | mapa |
| A Coroa de Brasa | `npc_aldemar` | 384×384, 95 KB | personagem: Mestre Aldemar |
| A Coroa de Brasa | `npc_bento` | 384×384, 81 KB | personagem: Velho Bento |
| A Coroa de Brasa | `npc_berta` | 384×384, 63 KB | personagem: Berta Cerveira |
| A Coroa de Brasa | `npc_brunilda` | 384×384, 79 KB | personagem: Capitã Brunilda Ferraz |
| A Coroa de Brasa | `npc_gorgolho` | 384×384, 103 KB | adversário: Gorgolho; personagem: Gorgolho |
| A Coroa de Brasa | `npc_hugo` | 384×384, 67 KB | personagem: Hugo Moleiro |
| A Coroa de Brasa | `npc_isolda` | 384×384, 75 KB | personagem: Dona Isolda de Corvalto |
| A Coroa de Brasa | `npc_morvan` | 384×384, 78 KB | adversário: Morvan, o Necromante; personagem: Morvan, o Necromante |
| A Coroa de Brasa | `npc_rodrigo` | 384×384, 70 KB | adversário: Dom Rodrigo; personagem: Dom Rodrigo |
| A Coroa de Brasa | `npc_ugra` | 384×384, 100 KB | adversário: Ugra Dente-Partido; personagem: Ugra Dente-Partido |
| A Coroa de Brasa | `npc_vharzul` | 384×384, 87 KB | adversário: Vharzul, a Fauce Rubra; adversário: Vharzul, a Fauce Rubra (ferido e sonolento); personagem: Vharzul, a Fauce Rubra |
| A Coroa de Brasa | `retrato_m01` | 384×384, 79 KB | avatar feminino: Guerreiro(a); avatar: Cavaleira de armadura; personagem pronto: Bruna Escudo-de-Ferro |
| A Coroa de Brasa | `retrato_m02` | 384×384, 85 KB | avatar feminino: Arqueiro(a); avatar: Arqueira de capuz verde; personagem pronto: Tália Arco-Verde |
| A Coroa de Brasa | `retrato_m03` | 384×384, 65 KB | avatar masculino: Ladino(a); avatar: Ladino de máscara; personagem pronto: Fino Ligeiro |
| A Coroa de Brasa | `retrato_m04` | 384×384, 89 KB | avatar masculino: Mago(a); avatar: Mago de barba branca; personagem pronto: Orlando Cinzel |
| A Coroa de Brasa | `retrato_m05` | 384×384, 76 KB | avatar feminino: Feiticeiro(a); avatar: Feiticeira de olhos de brasa; personagem pronto: Zara Brasa |
| A Coroa de Brasa | `retrato_m06` | 384×384, 79 KB | avatar masculino: Clérigo(a); avatar: Clérigo de manto dourado; personagem pronto: Irmão Benício |
| A Coroa de Brasa | `retrato_m07` | 384×384, 83 KB | avatar: Anã de tranças ruivas |
| A Coroa de Brasa | `retrato_m08` | 384×384, 80 KB | avatar: Bárbaro de cicatrizes |
| A Coroa de Brasa | `retrato_mclasse0` | 384×384, 68 KB | avatar masculino: Guerreiro(a); avatar: Cavaleiro de armadura |
| A Coroa de Brasa | `retrato_mclasse1` | 384×384, 71 KB | avatar masculino: Arqueiro(a); avatar: Arqueiro de capuz |
| A Coroa de Brasa | `retrato_mclasse2` | 384×384, 54 KB | avatar feminino: Ladino(a); avatar: Ladina de máscara |
| A Coroa de Brasa | `retrato_mclasse3` | 384×384, 75 KB | avatar feminino: Mago(a); avatar: Maga de manto azul |
| A Coroa de Brasa | `retrato_mclasse4` | 384×384, 67 KB | avatar masculino: Feiticeiro(a); avatar: Feiticeiro de olhos de brasa |
| A Coroa de Brasa | `retrato_mclasse5` | 384×384, 78 KB | avatar feminino: Clérigo(a); avatar: Clériga de manto branco |
| O Que Sonha Sob o Sal | `capa_breu` | 1024×576, 136 KB | capa (escolha da aventura e prefácio) |
| O Que Sonha Sob o Sal | `cena_1919` | 1024×576, 181 KB | cena 3: Sessão 47 |
| O Que Sonha Sob o Sal | `cena_ala_leste` | 1024×576, 248 KB | cena 2: A Ala Leste |
| O Que Sonha Sob o Sal | `cena_arquivo_asilo` | 1024×576, 235 KB | cena 2: O arquivo |
| O Que Sonha Sob o Sal | `cena_asilo` | 1024×576, 224 KB | cena 2: Santa Clara do Mar |
| O Que Sonha Sob o Sal | `cena_cais` | 1024×576, 218 KB | cena 1: O Cais dos Pescadores |
| O Que Sonha Sob o Sal | `cena_capela` | 1024×576, 223 KB | cena 2: A capela do asilo |
| O Que Sonha Sob o Sal | `cena_cemiterio` | 1024×576, 211 KB | cena 1: O Cemitério da Encosta |
| O Que Sonha Sob o Sal | `cena_chegada` | 1024×576, 212 KB | cena 1: O último ônibus |
| O Que Sonha Sob o Sal | `cena_contencao` | 1024×576, 177 KB | cena 2: Contenção |
| O Que Sonha Sob o Sal | `cena_corredor` | 1024×576, 258 KB | combate: A Irmandade do Sono |
| O Que Sonha Sob o Sal | `cena_descida` | 1024×576, 168 KB | cena 3: A escada sob o altar |
| O Que Sonha Sob o Sal | `cena_diretor` | 1024×576, 225 KB | cena 2: A sala do Dr. Ferraz |
| O Que Sonha Sob o Sal | `cena_enfermaria` | 1024×576, 204 KB | cena 2: A enfermaria geral |
| O Que Sonha Sob o Sal | `cena_hidroterapia` | 1024×576, 209 KB | cena 2: A hidroterapia; combate: A coisa da banheira |
| O Que Sonha Sob o Sal | `cena_igreja` | 1024×576, 188 KB | cena 1: A Igreja de Sant'Ana |
| O Que Sonha Sob o Sal | `cena_igreja_afogada` | 1024×576, 241 KB | cena 3: A igreja que afundou; combate: Os fiéis da igreja afogada |
| O Que Sonha Sob o Sal | `cena_largo` | 1024×576, 223 KB | cena 1: A praça da igreja |
| O Que Sonha Sob o Sal | `cena_madrugada` | 1024×576, 234 KB | cena 1: Três e trinta e três |
| O Que Sonha Sob o Sal | `cena_patio` | 1024×576, 204 KB | cena 2: O pátio interno |
| O Que Sonha Sob o Sal | `cena_pensao` | 1024×576, 204 KB | cena 1: Pensão Iracema |
| O Que Sonha Sob o Sal | `cena_porta` | 1024×576, 199 KB | cena 3: A Porta; combate: O Arauto da Porta; combate: Ferraz e o Arauto enfraquecido |
| O Que Sonha Sob o Sal | `cena_porta_aberta` | 1024×576, 199 KB | cena 3: A Porta entreaberta |
| O Que Sonha Sob o Sal | `cena_praia` | 1024×576, 161 KB | cena 1: A Praia do Breu |
| O Que Sonha Sob o Sal | `cena_quarto_fundos` | 1024×576, 237 KB | combate: O quarto dos fundos |
| O Que Sonha Sob o Sal | `cena_quarto_noite` | 1024×576, 203 KB | cena 1: A noite na pensão |
| O Que Sonha Sob o Sal | `cena_sessao` | 1024×576, 184 KB | cena 2: A Grande Sessão |
| O Que Sonha Sob o Sal | `cena_sonambulos` | 1024×576, 260 KB | combate: A procissão das 3h33 |
| O Que Sonha Sob o Sal | `cena_sonho` | 1024×576, 186 KB | cena 1: O sonho |
| O Que Sonha Sob o Sal | `cena_travessia` | 1024×576, 168 KB | cena 2: A travessia |
| O Que Sonha Sob o Sal | `fim_despertar` | 1024×576, 239 KB | final: O despertar; desfecho: O despertar |
| O Que Sonha Sob o Sal | `fim_internados` | 1024×576, 217 KB | final: A Turma de 1926; desfecho: A Turma de 1926 |
| O Que Sonha Sob o Sal | `fim_mare` | 1024×576, 178 KB | final: Maré Alta; desfecho: Maré Alta |
| O Que Sonha Sob o Sal | `fim_sonho` | 1024×576, 228 KB | final: Bom Dia, Turma de 1919; desfecho: Bom Dia, Turma de 1919 |
| O Que Sonha Sob o Sal | `fim_vigilia` | 1024×576, 121 KB | final: A Vigília; desfecho: A Vigília |
| O Que Sonha Sob o Sal | `inimigo_afogado_breu` | 384×384, 62 KB | adversário: Afogado |
| O Que Sonha Sob o Sal | `inimigo_arauto` | 384×384, 62 KB | adversário: O Rei Afogado, Arauto do Fundo |
| O Que Sonha Sob o Sal | `inimigo_arauto_fraco` | 384×384, 68 KB | adversário: O Rei Afogado (desfazendo-se) |
| O Que Sonha Sob o Sal | `inimigo_banheira` | 384×384, 51 KB | adversário: A coisa da banheira |
| O Que Sonha Sob o Sal | `inimigo_damiao` | 384×384, 55 KB | adversário: Damião, o enfermeiro-chefe |
| O Que Sonha Sob o Sal | `inimigo_enfermeiro` | 384×384, 59 KB | adversário: Enfermeiro da Irmandade |
| O Que Sonha Sob o Sal | `inimigo_ferraz` | 384×384, 60 KB | adversário: Dr. Otaviano Ferraz |
| O Que Sonha Sob o Sal | `inimigo_sonambulo` | 384×384, 45 KB | adversário: Sonâmbulo do Breu |
| O Que Sonha Sob o Sal | `inimigo_tiao` | 384×384, 58 KB | adversário: Tião, o que voltou |
| O Que Sonha Sob o Sal | `mapa_breu` | 1024×1024, 841 KB | mapa |
| O Que Sonha Sob o Sal | `npc_arrais` | 384×384, 53 KB | personagem: Mestre Joaquim Arrais |
| O Que Sonha Sob o Sal | `npc_celeste` | 384×384, 41 KB | personagem: Irmã Celeste |
| O Que Sonha Sob o Sal | `npc_damiao` | 384×384, 46 KB | diário (adversário fora do combate): Damião, o enfermeiro-chefe |
| O Que Sonha Sob o Sal | `npc_elias` | 384×384, 39 KB | personagem: Padre Elias Montenegro |
| O Que Sonha Sob o Sal | `npc_ferraz` | 384×384, 50 KB | personagem: Dr. Otaviano Ferraz |
| O Que Sonha Sob o Sal | `npc_iracema` | 384×384, 57 KB | personagem: Dona Iracema |
| O Que Sonha Sob o Sal | `npc_lucio` | 384×384, 42 KB | personagem: Lúcio |
| O Que Sonha Sob o Sal | `retrato_t01` | 384×384, 51 KB | avatar masculino: Ex-combatente; avatar: Ex-soldado de chapéu; personagem pronto: Antônio Coutinho |
| O Que Sonha Sob o Sal | `retrato_t02` | 384×384, 47 KB | avatar feminino: Detetive; avatar: Detetive de sobretudo; personagem pronto: Helena Vasconcelos |
| O Que Sonha Sob o Sal | `retrato_t03` | 384×384, 49 KB | avatar feminino: Médico(a); avatar: Médica de cabelo curto; personagem pronto: Dra. Lúcia Prado |
| O Que Sonha Sob o Sal | `retrato_t04` | 384×384, 50 KB | avatar masculino: Ocultista; avatar: Ocultista de óculos redondos; personagem pronto: Augusto Menezes |
| O Que Sonha Sob o Sal | `retrato_t05` | 384×384, 65 KB | avatar feminino: Repórter; avatar: Repórter de boina; personagem pronto: Clara Sampaio |
| O Que Sonha Sob o Sal | `retrato_t06` | 384×384, 41 KB | avatar masculino: Religioso(a); avatar: Padre jovem; personagem pronto: Padre Inácio |
| O Que Sonha Sob o Sal | `retrato_t07` | 384×384, 61 KB | avatar: Pescadora de lenço; personagem pronto: Dita do Mar |
| O Que Sonha Sob o Sal | `retrato_t08` | 384×384, 44 KB | avatar: Herdeira de luto |
| O Que Sonha Sob o Sal | `retrato_tclasse0` | 384×384, 60 KB | avatar feminino: Ex-combatente; avatar: Veterana de guerra |
| O Que Sonha Sob o Sal | `retrato_tclasse1` | 384×384, 61 KB | avatar masculino: Detetive; avatar: Detetive de chapéu |
| O Que Sonha Sob o Sal | `retrato_tclasse2` | 384×384, 62 KB | avatar masculino: Médico(a); avatar: Médico de bigode |
| O Que Sonha Sob o Sal | `retrato_tclasse3` | 384×384, 64 KB | avatar feminino: Ocultista; avatar: Ocultista de cabelos brancos |
| O Que Sonha Sob o Sal | `retrato_tclasse4` | 384×384, 63 KB | avatar masculino: Repórter; avatar: Repórter de boné |
| O Que Sonha Sob o Sal | `retrato_tclasse5` | 384×384, 49 KB | avatar feminino: Religioso(a); avatar: Freira de véu preto |
