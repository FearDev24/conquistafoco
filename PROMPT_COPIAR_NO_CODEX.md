# PROMPT — INICIAR CONQUISTA FOCO NO CODEX

Quero que você desenvolva o aplicativo Android **Conquista Foco** usando este repositório/pacote como fonte de verdade.

Antes de escrever código:

1. leia `START_HERE.md`;
2. leia `docs/15_ESPECIFICACAO_CONGELADA_V1.md` integralmente;
3. siga a ordem de leitura indicada no START_HERE;
4. faça um resumo breve do que entendeu;
5. aponte qualquer conflito real antes de programar;
6. em caso de conflito, `15_ESPECIFICACAO_CONGELADA_V1.md` tem precedência.

## Restrições que não podem ser reinterpretadas

- Android Kotlin + Jetpack Compose;
- portrait apenas;
- Home combina diorama + timer;
- diorama ocupa ~metade superior da Home;
- mundo do diorama ~2× largura da viewport;
- usuário pode apenas deslizar horizontalmente para observar;
- usuário nunca controla Capi;
- `Encontrar Capi` move apenas câmera;
- sem joystick/tap-to-move/pathfinding geral;
- cama e lago são únicos props interativos da Capi;
- durante foco, BED/POND é escolhido aleatoriamente uma vez e mantido até o fim;
- decoração usa 10–15 slots predefinidos;
- muro tem geometria fixa e revestimento trocável;
- cama/lago têm posições fixas;
- progresso cosmético usa apenas foco concluído;
- sessão cancelada não gera recompensa;
- sem moeda virtual;
- sem streak;
- thresholds de uso são globais;
- V1 alerta, não bloqueia apps;
- brain dump é texto + lista;
- local-first, sem login e sem backend;
- banner apenas em Progresso/Coleção/Config, nunca Home/foco/brain dump/conclusão;
- sem AccessibilityService;
- sem intersticiais/rewarded ads.

## Primeira execução

Implemente **somente Fase 0 e Fase 1** de `docs/10_ROADMAP_IMPLEMENTACAO.md`.

Desde o primeiro commit:

- targetSdk 36;
- Room/DataStore preparados;
- AssetCatalog com placeholders;
- contratos de viewport horizontal e cena preparados;
- nenhuma regra ligada diretamente a nome de PNG;
- onboarding;
- Usage Access;
- seleção de apps;
- thresholds globais persistidos;
- testes básicos;
- build executável.

Não implemente Ads/Billing reais ainda. Não peça sprites finais.

Ao terminar:

- execute testes;
- registre decisões técnicas em `/docs/decisions/`;
- liste o que foi implementado;
- liste limitações;
- diga exatamente o que testar no aparelho;
- **pare antes da Fase 2**.
