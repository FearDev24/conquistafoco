# ADR 0001 — Módulo único organizado por feature

## Status

Aceita em 29/08/2026.

## Decisão

A V1 começa com um único módulo Android `app`, organizado em `core` e `feature`. Dependências externas e recursos do Android ficam atrás de repositórios/contratos.

## Motivo

É a estrutura prescrita pela documentação e reduz custo de build no MVP, sem misturar UI, persistência, assets e acesso de uso. Modularização Gradle futura só deve ocorrer diante de uma necessidade mensurável.

