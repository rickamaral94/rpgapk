# Claude Code | Crônicas da Maré • uma mesa que lembra das escolhas

Trabalhe em https://github.com/rickamaral94/rpgapk como desenvolvedor Android/Kotlin, designer de RPG e mestre de mesa. Implemente e teste no repositório. Comece pela entrega 1, faça commits pequenos e avance na ordem abaixo enquanto puder verificar cada etapa. Se faltar tempo, deixe o jogo funcional, indique o último teste e registre a próxima tarefa concreta. Não publique release, altere assinatura ou faça merge por conta própria.

## Antes de editar

1. Confira branch, alterações locais, README, docs/RELATORIO.md, motor, conteúdos, testes e telas atuais. Integre os arquivos de arte/mesa-javali se ainda faltarem, preservando trabalho posterior. Leia arte/README.md. Use os JPGs prontos no APK e os PNGs como referência visual. Não substitua pinturas por desenhos procedurais.
2. Preserve as três campanhas, jogo offline, uma a quatro pessoas, dados físicos, saves, backups, acessibilidade, vozes e mestre guiado sem download. Mantenha o pacote e a assinatura existentes. Alvo de desempenho Android 13 ARM64, Odin 2 Portal Pro com 12 GB, sem root. Valide também celular em retrato e tela larga.
3. Separe a experiência de tela do tipo de mestre. A mesma regra precisa valer com IA local ou roteiro. O modelo propõe uma intenção. Kotlin valida alvos, recursos, risco e efeitos, fixa a dificuldade antes da rolagem, resolve uma vez, persiste e fornece fatos ao narrador. Nunca aceite comandos executáveis, concessão arbitrária de XP ou mudanças de estado vindas da prosa.

## Entrega 1 • Uma sessão jogável no Javali Dourado

Use c1_javali de A Coroa de Brasa. A chuva, o alaúde interrompido e a mão de Hugo estendida devem conduzir a pergunta “O que vocês fazem?”. Evite narrar decisões ou sentimentos pelo herói. Deixe o grupo conversar sem avançar o turno.

- Em GameScreen, ofereça Guiado (opções visíveis), Mesa clássica (ação livre primeiro, sugestões recolhidas) e Imersivo (arte, fala, entrada de ação e atalhos discretos para ficha, dados e ajuda). Guarde a preferência por campanha. Preserve os controles de acessibilidade, pular voz e retorno ao guiado. Oculte pistas mecânicas no imersivo, respeite testes secretos e mantenha os cálculos públicos consultáveis quando cabível.
- Em Master e Session, diferencie pergunta, fala em personagem, hipótese, recusa, tentativa e confirmação. “Não quero aceitar a missão do moleiro” nunca aceita a missão. “E se a gente sair?” não desloca o grupo. “Quero falar com Berta antes de decidir” abre o diálogo. Em caso de ambiguidade ou decisão irreversível, confirme em uma frase com opção de corrigir. Cancelar preserva turno, recursos e estado. Aplique isso também ao fallback.
- Corrija a privacidade nas três campanhas. Uma visão privada não entra na voz pública, prévia, acessibilidade compartilhada, histórico coletivo, resumo ou contexto público do modelo. Suspenda a voz antes de passar o aparelho. Mostre apenas o destinatário até que ele toque para ler. Ao fechar, cubra a tela e permita revelar ao grupo por decisão explícita. Teste retomada, rotação e troca de jogador com uma visão de O Que Sonha Sob o Sal.
- Mostre a cena e os retratos entregues. Verifique o título sobreposto, chips de conversa e nomes com fonte ampliada. Preserve o texto da aventura. Registre a diferença visual do forcado indicada no guia.

## Entrega 2 • Improvisação com consequências verificáveis

Amplie FreeActionPlan, PendingCheck, Engine, Content e Saves com intenções tipadas e efeitos autorizados por cena. Reutilize escolhas existentes quando equivalentes. Evite criar uma árvore para cada frase. Exponha oportunidades por alvo, verbo, condição e custo. Separe ação trivial sem dado, tentativa incerta e impossibilidade com justificativa. Permita que outro jogador explique como ajuda antes de rolar, sem duplicar a vantagem automática.

Implemente três abordagens na estalagem e pelo menos uma repercussão posterior no moinho ou na estrada para cada uma.

| Declaração | Resultado possível | Falha que mantém a história em movimento |
| --- | --- | --- |
| “Peço voluntários aos lenhadores.” | Um guia acompanha a equipe e ajuda a encontrar rastros | Um deles exige pagamento que o grupo pode recusar |
| “Pergunto a Berta quem voltou da estrada.” | Uma testemunha indica um caminho protegido da chuva | Berta pede um favor antes de indicar a testemunha |
| “Examino a lama nas botas de Hugo.” | Identifico uma pista que facilita a investigação no moinho | Gasto tempo e descubro onde comparar a amostra |

Defina pistas novas coerentes com CoroaAct1 e CoroaWorld. Não revele segredos futuros nem exija essas soluções para avançar. Mostre o risco antes do dado. O resultado depende da abordagem e dos fatos. Use margens de sucesso e complicações como regra opcional, sem mudar as regras dos saves existentes. Impeça repetir recompensa por paráfrase, toque duplo, interrupção da IA ou recarga. Se o narrador falhar depois da resolução, recupere o texto factual sem rolar de novo.

## Entrega 3 • Pessoas que se lembram

- Ficha narrativa opcional com ideal, defeito, medo, origem, objetivo, segredo, crença, vínculo e limite moral. Permita pular. Faça um vínculo reaparecer em missão pessoal, conversa de acampamento e epílogo. Ofereça inspiração por interpretação com limites claros.
- Modele para cada NPC interesses, conhecimento, humor, lealdades, relações com outros NPCs e confiança por herói. Guarde promessas, dívidas, testemunhas, emoções e descobertas com IDs, momento, participantes, visibilidade e situação. Recuperar por relevância e orçamento de contexto. Nunca atribuir conhecimento a quem não presenciou o fato ou recebeu a notícia.
- Teste uma promessa quebrada com Berta após 20 ações, saída do app e retorno. Ela deve cobrar o personagem correto. Uma dívida quitada não reaparece. O mestre deve poder dizer “não sei”.
- Adicione sessão zero com tom, temas evitados, letalidade, estilo e duração. Ao encerrar, salve pendências, decisões, vínculos, XP e gancho. Na retomada ofereça “Anteriormente...” narrado, pulável e baseado somente em fatos autorizados.

## Entrega 4 • Conversa e ritmo da mesa

Implemente pressionar para falar por toque ou controle, reconhecimento offline em pt-BR, transcrição corrigível, jogador ativo explícito, interrupção da voz e cancelamento. Peça microfone só ao ativar. Evite a voz do mestre voltar pelo microfone. Sem permissão ou modelo, mantenha teclado. Não grave áudio por padrão. Diferencie pergunta ao mestre de fala para um NPC.

Mantenha Qwen 2.5 1.5B como referência. Compare modelos opcionais de 3–4B e, se couber, 7B quantizado. Verifique licença, formato, hash e compatibilidade antes de oferecer download. Meça tempo até a primeira frase, tokens/s, RAM, temperatura, erros de intenção e vazamento de fatos em sessões repetíveis. Compare CPU e Vulkan somente quando disponíveis. Teste cache de contexto, voz antecipada e cancelamento sem reutilizar segredos entre jogadores. Não declare resultados de hardware que não utilizou.

## Próximas entregas, cada uma com teste de ponta a ponta

5. Mundo vivo. Calendário, clima, viagens, rotinas, facções, rumores e economia regional. Avance tempo apenas por ações do jogo. Avise sobre urgência antes de escolhas demoradas. A chuva apaga rastros, mas preserva uma rota alternativa para Elinor. Descanso com vigília, refeições, conversas, sonhos e cartas.
6. Combate e exploração. Preserve o teatro da mente. Acrescente reações, ações preparadas, moral, cobertura, interação com cenário, cooperação e negociação. Ofereça mapas regional, local e tático opcionais com névoa, marcadores, boatos e anotações. Cartas e pergaminhos devem ter transcrição acessível.
7. Progressão. Ancestralidades originais, especializações, talentos, idiomas, profissões, mentores, itens com história, cicatrizes e multiclasse opcional. Teste equilíbrio solo e com quatro heróis.
8. Atmosfera. Vozes distintas por NPC, música em camadas, áudio espacial opcional, vibração, retratos expressivos, luz e chuva discretas. Dados 3D opcionais apenas representam o resultado já calculado. Ofereça redução de movimento e volumes separados.
9. Rede local opcional. Anfitrião autoritativo, pareamento por código, tela pública e celulares individuais. Envie só dados autorizados a cada cliente. Teste reconexão no meio de uma rolagem, perda de rede e retomada local. Preserve o modo de passar o aparelho.
10. Campanhas abertas e personalizadas. Separe conteúdo de regras, versione o formato, valide referências e permita continuidade dos heróis após o epílogo. Mantenha as campanhas autorais completas.

## Critérios para concluir cada entrega

- Crie testes determinísticos para mestre guiado e IA simulada, inclusive JSON inválido, cancelamento e retorno ao roteiro. Teste migração de save antigo, backup, restauração e salvamento entre proposta e dado. Rode as campanhas com sucessos e falhas, solo e em grupo.
- Execute ./gradlew :engine:test :app:assembleDebug e, com aparelho ou emulador, ./gradlew :app:connectedDebugAndroidTest. Confira as dependências nativas do projeto. Diferencie testes simulados, modelo real, emulador e hardware físico.
- Registre arquivos alterados, decisões, comandos, resultados, limitações, capturas e roteiro curto para reproduzir. Se algo falhar, corrija e repita. Não marque como concluído o que só foi planejado. Entregue a primeira sessão funcional antes de expandir o conteúdo.
