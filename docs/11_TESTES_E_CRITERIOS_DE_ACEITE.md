# 11 — Testes e critérios de aceite

## Geral

- build verde ao fim de cada fase;
- nenhuma feature exige arte final;
- sem dependência paga obrigatória;
- sem permissão não documentada.

## Home / orientação

- [ ] app permanece portrait;
- [ ] Home abre após onboarding;
- [ ] diorama ocupa aproximadamente metade superior sem cobrir controles;
- [ ] timer fica acessível na mesma tela.

## Diorama / câmera

- [ ] mundo é maior que viewport (~2×);
- [ ] swipe move somente horizontalmente;
- [ ] não existe pan vertical;
- [ ] câmera não ultrapassa limite esquerdo/direito;
- [ ] Capi pode continuar ativa fora da viewport;
- [ ] `Encontrar Capi` move somente a câmera;
- [ ] nenhuma interação de toque move Capi;
- [ ] nenhum joystick existe;
- [ ] não existe zoom na V1.

## Capi

- [ ] rotina passiva usa nós predefinidos;
- [ ] usuário não escolhe destino;
- [ ] foco sorteia BED/POND uma vez;
- [ ] atividade permanece a mesma até fim;
- [ ] conclusão executa saída/acordar + reação feliz;
- [ ] cancelamento retorna passivo sem reação negativa;
- [ ] falha visual não altera timer.

## Foco

- [ ] presets 15/25/45/60;
- [ ] duração customizada;
- [ ] pausa/retomada;
- [ ] sessão concluída soma progresso;
- [ ] sessão encerrada cedo não soma progresso cosmético;
- [ ] brain dump não zera timer;
- [ ] zero anúncios durante sessão.

## Desbloqueio

- [ ] usa somente completedFocusSeconds;
- [ ] threshold dispara uma vez;
- [ ] popup aparece após sessão concluída que cruzou marco;
- [ ] item vai para coleção;
- [ ] item não é autoequipado;
- [ ] sem moeda virtual;
- [ ] sem streak.

## Decoração

- [ ] 10–15 slots definidos;
- [ ] slot aceita apenas categoria compatível;
- [ ] item pode ser removido;
- [ ] parede mantém geometria ao trocar revestimento;
- [ ] cama mantém posição/anchor ao trocar skin;
- [ ] lago mantém posição/zona ao trocar skin.

## Alertas

- [ ] thresholds são globais;
- [ ] não há threshold individual por app;
- [ ] cada threshold dispara uma vez por sessão;
- [ ] snooze não duplica;
- [ ] V1 não bloqueia aplicativo.

## Brain dump

- [ ] somente texto é necessário para salvar;
- [ ] não exige categoria/data;
- [ ] lista posterior funciona;
- [ ] resolver/arquivar/excluir.

## Estatísticas

- [ ] mostra foco de hoje;
- [ ] mostra uso monitorado de hoje;
- [ ] tempo recuperado só aparece com cálculo defensável;
- [ ] não influencia desbloqueios.

## Ads

- [ ] nenhum banner na Home;
- [ ] nenhum banner em foco;
- [ ] nenhum banner no brain dump;
- [ ] nenhum anúncio na conclusão/recompensa;
- [ ] banner apenas em superfícies secundárias aprovadas;
- [ ] Premium remove anúncios.

## Local-first

- [ ] app funciona sem login;
- [ ] app funciona sem backend;
- [ ] dados principais persistem localmente.

## Arte

- [ ] PlaceholderAssetCatalog pode ser trocado sem mudar ViewModels;
- [ ] Asset Gallery lista assets;
- [ ] nenhuma regra depende de nome físico de PNG.
