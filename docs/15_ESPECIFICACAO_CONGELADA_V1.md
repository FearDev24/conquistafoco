# 15 — Especificação congelada da V1

**Status:** FROZEN / autoridade máxima da V1  
**Data:** 29/08/2026

Este documento consolida as decisões aprovadas antes do início da programação.

## Produto e tela principal

1. primeira tela pós-onboarding: **diorama + timer na mesma tela**;
2. diorama ocupa aproximadamente a metade superior;
3. mundo horizontal com aproximadamente 2× a largura visível;
4. app permanece portrait;
5. usuário pode deslizar o diorama horizontalmente somente para observar;
6. usuário nunca controla a Capi;
7. `Encontrar Capi` move somente a câmera.

## Decoração e progressão

8. decoração entra somente em slots predefinidos;
9. usar aproximadamente 10–15 slots totais;
10. item desbloqueado vai para coleção;
11. usuário decide quando equipar;
12. usuário pode remover item e devolvê-lo à coleção;
13. progresso cosmético vem **somente do total de foco concluído**;
14. não há moeda virtual;
15. não há streak;
16. ao desbloquear item, mostrar tela curta `Novo item conquistado` após a sessão;
17. muro mantém geometria fixa; troca-se apenas revestimento/aparência;
18. cama e lago permanecem em posições fixas; apenas skins podem mudar.

## Capi

19. fora do foco: idle + caminhada autônoma curta + sentar;
20. ao iniciar foco: sistema escolhe aleatoriamente cama ou lago;
21. Capi permanece na atividade escolhida até o fim da sessão;
22. usuário não escolhe destino nem atividade;
23. sessão cancelada retorna Capi à rotina sem punição.

## Foco

24. presets: 15, 25, 45 e 60 minutos;
25. permitir duração personalizada;
26. sessão encerrada antes do fim **não gera recompensa nem progresso cosmético**;
27. sessão concluída soma ao total usado nos desbloqueios.

## Monitoramento

28. V1 apenas alerta; não bloqueia apps;
29. thresholds de alerta são globais;
30. limite diário continua podendo ser definido por app;
31. sem AccessibilityService na V1.

## Descarregador mental

32. texto rápido + lista posterior;
33. sem voz, categoria obrigatória, data ou lembrete na V1.

## Estatísticas

34. foco de hoje;
35. tempo em apps monitorados hoje;
36. tempo recuperado estimado quando houver cálculo suficiente;
37. análises/histórico adicionais podem ser Premium.

## Monetização

38. versão gratuita mantém todas as funções principais;
39. Premium vitalício remove anúncios e libera mais cosméticos/estatísticas;
40. banners apenas em telas secundárias aprovadas;
41. sem banner na Home;
42. sem anúncio durante foco, brain dump ou conclusão;
43. sem intersticiais e rewarded ads na V1.

## Dados

44. local-first;
45. sem conta;
46. sem login;
47. sem backend próprio na V1.

## Tom

48. personalidade da Capi e da interface: **calma e acolhedora**;
49. sem mensagens punitivas, streak ou culpa;
50. o diorama deve apoiar o foco, nunca competir pela atenção.

## Mudanças futuras

Qualquer alteração em um item deste documento depois que a programação começar deve gerar um ADR/DEC em `/docs/decisions/` antes de implementação.
