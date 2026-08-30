# ADR 0004 — Uso diário via UsageStatsManager

## Status

Aceita em 29/08/2026.

## Decisão

A Fase 2 consulta `UsageStatsManager.queryAndAggregateUsageStats` entre o início do dia local e o instante atual. A UI cruza o resultado com a seleção persistida e soma apenas aplicativos habilitados.

Limites diários continuam sendo configuração por aplicativo, enquanto thresholds de alerta permanecem globais e separados.

## Consequências

- Sem Usage Access, a interface informa a ausência do acesso e não inventa valores.
- O tempo exibido é a estimativa oficial agregada fornecida pelo Android.
- Alertas, deduplicação de thresholds e snooze continuam fora desta fase.

