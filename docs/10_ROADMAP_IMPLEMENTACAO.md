# 10 — Roadmap de implementação

## Regra

Entregar incrementos executáveis e parar para teste entre fases importantes.

## Fase 0 — Fundação

- projeto Android Kotlin/Compose;
- targetSdk 36;
- portrait fixo;
- tema provisório;
- navegação;
- Room/DataStore;
- AssetCatalog placeholders;
- contratos do diorama panorâmico;
- testes básicos.

## Fase 1 — Onboarding + Usage Access

- onboarding;
- permissão/acesso de uso;
- seleção de apps;
- thresholds globais padrão;
- persistência.

## Fase 2 — Uso real

- UsageStatsManager;
- tempo de hoje por app;
- total monitorado;
- limites diários.

## Fase 3 — Alertas

- thresholds globais;
- notificações;
- snooze +5;
- evitar duplicidade.

## Fase 4 — Home + foco

- Home com diorama placeholder na metade superior;
- presets 15/25/45/60 + custom;
- timer;
- pausa;
- cancelamento sem recompensa;
- sessão concluída soma progresso.

## Fase 5 — Brain dump

- texto rápido;
- lista;
- resolver/arquivar/excluir;
- integração com foco.

## Fase 6 — Diorama panorâmico + Capi placeholder

- world ~2× viewport;
- swipe horizontal;
- limites de câmera;
- sem pan vertical;
- Find Capi;
- 10–15 slots;
- wall/ground/shelves/bed/pond placeholders;
- Capi autônoma;
- rotas fixas;
- BED/POND aleatório no foco.

## Fase 7 — Progressão + coleção

- completedFocusSeconds;
- thresholds determinísticos;
- popup novo item;
- coleção;
- equipar/remover em slots compatíveis;
- wall coverings;
- cama/lago permanecem em posição fixa.

## Fase 8 — Estatísticas

- foco hoje;
- uso monitorado hoje;
- tempo recuperado estimado quando houver baseline;
- estrutura para histórico Premium.

## Fase 9 — Ads

- banner de teste;
- somente Progresso/Coleção/Config permitidas;
- Premium desativa carregamento quando possível.

## Fase 10 — Premium vitalício

- Billing;
- `premium_lifetime`;
- entitlement;
- cosméticos/estatísticas extras;
- remover ads.

## Fase 11 — Artes finais

- ProductionAssetCatalog;
- sprites da Capi;
- panorama e objetos;
- bounds/anchors;
- Asset Gallery;
- testes de escala.

## Fase 12 — Release hardening

- permissões;
- Data Safety;
- política de privacidade;
- testes Android;
- Billing/Ads de teste;
- AAB.

## Fora da V1

- controle da Capi;
- movimentação vertical de câmera;
- zoom;
- tilemap;
- pathfinding geral;
- streak;
- moeda virtual;
- login/nuvem;
- bloqueio de apps;
- AccessibilityService;
- rewarded/interstitial ads.
