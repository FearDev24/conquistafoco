# ADR 0002 — Persistência da Fase 1 em DataStore

## Status

Aceita em 29/08/2026.

## Decisão

Onboarding, seleção de aplicativos e thresholds globais usam Preferences DataStore. As entidades previstas para histórico e progressão ficam preparadas em Room.

## Motivo

As configurações da Fase 1 são pequenas e reativas. Thresholds existem uma única vez, globalmente; nenhum threshold por aplicativo é persistido.

