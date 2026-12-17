# `publicar-173.yml` (removido na manutenção pós-2.0.9)

Workflow da transição de assinatura da 1.7.3. Disparava só em push para
`publicacao/v1.7.3`: baixava o APK sem assinatura de uma execução anterior
(ID de execução fixo no arquivo), inseria um bloco de assinatura APK v2
pronto (dados públicos do certificado `25b4e7eb…751d`) e conferia o
resultado com o `apksigner`.

Foi removido porque estava inerte e dependia de um ID de execução escrito à
mão. **A lógica não deve ser reutilizada:** toda publicação assina pelo
`validar.yml`, com o segredo `CRONICAS_SIGNING`, e falha se o fingerprint
do certificado mudar.

O conteúdo original continua no histórico do git (último commit que o
alterou: `93194b2`).
