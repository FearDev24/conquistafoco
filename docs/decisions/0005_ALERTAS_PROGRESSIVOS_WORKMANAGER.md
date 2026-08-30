# ADR 0005 — Alertas progressivos com UsageEvents e WorkManager

## Status

Aceita em 29/08/2026.

## Decisão

A Fase 3 identifica a sessão foreground atual com eventos oficiais do `UsageStatsManager`, avalia os thresholds globais e executa verificações locais pelo WorkManager.

Para cada sessão são persistidos: pacote, início, thresholds já cruzados e horário de snooze. Ao detectar vários thresholds cruzados entre verificações, o app mostra somente o mais alto e marca os anteriores, evitando uma sequência de notificações atrasadas.

## Consequências

- Cada threshold dispara no máximo uma vez por sessão.
- `+5 min` posterga a próxima intervenção da mesma sessão.
- A verificação periódica respeita o mínimo de 15 minutos do WorkManager; portanto, um alerta pode chegar depois do minuto exato.
- Não há bloqueio, overlay, `AccessibilityService` ou anúncio sobre outro aplicativo.
- Uma solução quase em tempo real exigiria avaliar foreground service e políticas do Google Play numa fase futura, antes de publicação.

