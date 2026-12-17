# Como publicar uma versão

Fluxo recomendado, para não repetir o ritmo de ~20 versões em dois dias com
falha no primeiro push:

1. **Junte mudanças pequenas numa versão só.** Correção e ajuste esperam a
   próxima versão, salvo quebra grave.
2. Escreva a seção da versão no `CHANGELOG.md` (`## vX.Y.Z`), com o que muda
   para o jogador. Sem seção, não publica.
3. Suba `versionCode` (sempre maior que o da última release) e
   `versionName` em `app/build.gradle.kts` **antes** de criar a branch.
4. Rode `tools/pre-publicar.sh` localmente. Ele confere: versionName ×
   versão pedida, versionCode maior que o da última release, seção no
   changelog, trava contra sondas no `AiHostTest.kt` e `:engine:test`.
5. Se a versão mudou prompts do mestre (`Prompts.kt`, `Master.kt`,
   `Dialogue.kt`, `NpcMemory.kt`), rode antes o workflow **Mestre local
   Qwen** (`mestre.yml`) numa branch `auditoria/mestre-*` com o mesmo
   código e exija os 5 jobs verdes. Sonda (`probe(`) não é validação de IA.
6. Crie a branch `publicacao/vX.Y.Z` a partir do commit já com o bump e
   faça push. O `validar.yml` compila, roda os testes, assina com o segredo
   `CRONICAS_SIGNING`, confere o fingerprint do certificado
   (`25b4e7eb…751d`, falha se mudar) e cria a release com as notas da seção
   do changelog mais o aviso de assinatura e o SHA-256 do APK.

## Assinatura

A assinatura oficial e permanente é a do segredo `CRONICAS_SIGNING` do
GitHub (certificado `25b4e7eb926a6884af472a855a567beab010bc371ac9806794f312bbb8ba751d`),
desde a 1.7.3. Nunca troque a chave, nunca gere outra, nunca coloque
keystore ou senha no repositório ou em logs. Quem vem da 1.7.2 ou anterior
precisa exportar o backup, desinstalar, instalar a nova e importar (aviso no
`README` e no `CHANGELOG.md`).

## Branch padrão

A branch padrão ainda é a antiga (`claude/sharp-albattani-42s4cn`, 1.7.2).
Para o `workflow_dispatch` funcionar e quem clona receber o código atual, o
dono precisa criar `main` a partir da última `publicacao/v*` mais a
manutenção e trocar em **Settings → General → Default branch**. Workflows
que precisam existir na branch padrão: `validar.yml` (publicação) e
`mestre.yml` (validação do mestre IA). O `publicar-173.yml` é histórico da
transição de assinatura e não deve ser reutilizado.
