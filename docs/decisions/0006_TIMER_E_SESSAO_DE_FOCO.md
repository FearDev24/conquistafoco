# ADR 0006 — Timer e persistência das sessões de foco

## Status

Aceita em 29/08/2026.

## Decisão

`FocusSessionService` centraliza a criação e as transições persistidas da sessão. A UI mantém a contagem responsiva em memória e grava progresso a cada dez segundos e em toda pausa, conclusão ou cancelamento.

BED/POND é sorteado uma única vez no início e armazenado na própria sessão. Cancelamentos guardam o tempo técnico realizado, mas usam status `cancelled` e não entram na soma de foco concluído.

## Consequências

- Uma interrupção abrupta pode perder no máximo alguns segundos visuais, sem criar recompensa indevida.
- A conclusão soma somente sessões com status `completed`.
- O placeholder visual da Capi reflete o modo persistido, mas animações e diorama panorâmico continuam reservados para a Fase 6.

