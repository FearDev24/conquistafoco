# 02 — Requisitos funcionais

## RF-01 — Onboarding

Explicar de forma curta:

1. objetivo do app;
2. uso de estatísticas de uso do Android;
3. o que o app não lê (mensagens, senhas, fotos, conteúdo de feed);
4. necessidade do Usage Access;
5. seleção dos apps monitorados;
6. armazenamento local na V1.

## RF-02 — Seleção de apps monitorados

O usuário pode:

- pesquisar apps instalados elegíveis;
- ativar/desativar monitoramento;
- ver tempo de hoje;
- definir limite diário opcional por app.

### Alertas

Os **intervalos de alerta são globais na V1**, compartilhados pelos apps monitorados. Não criar thresholds diferentes por app.

Padrão sugerido inicial:

- 10 min;
- 20 min;
- 30 min;
- 45 min;
- 60 min.

O usuário pode editar o conjunto global.

## RF-03 — Monitoramento

Usar `UsageStatsManager`/eventos oficiais do Android, com autorização explícita.

Registrar localmente sessões aproximadas, duração, alertas disparados e totais diários.

V1 não detecta scroll e não usa `AccessibilityService`.

## RF-04 — Alertas progressivos

Cada limiar global dispara no máximo uma vez por sessão de uso.

Possíveis ações:

- `Voltar ao foco`;
- `+5 min`;
- `Anotar`.

V1 apenas alerta. Não bloquear o app monitorado.

## RF-05 — Limite diário

Limite opcional por app. Estados:

- abaixo;
- próximo;
- atingido;
- acima.

O limite gera aviso, não bloqueio.

## RF-06 — Home + Modo Foco

A primeira tela após onboarding combina **diorama + foco**.

Pré-sessão:

- 15 min;
- 25 min;
- 45 min;
- 60 min;
- duração personalizada;
- nome opcional da tarefa;
- botão iniciar.

Durante sessão:

- cronômetro;
- tarefa opcional;
- Capi em cama ou lago;
- `Tirar da cabeça`;
- pausar;
- encerrar;
- zero anúncios.

### Encerramento antecipado

Se o usuário encerrar antes do tempo planejado:

- sessão fica `cancelled`/`incomplete`;
- **não gera progresso cosmético nem recompensa**;
- tempo real pode ser guardado para histórico técnico, mas não soma ao `completedFocusSeconds` usado para desbloqueios.

## RF-07 — Escolha de ação da Capi no foco

Ao iniciar uma sessão, o sistema escolhe aleatoriamente entre:

- `BED`;
- `POND`.

A escolha persiste para aquela sessão. Capi não troca de atividade no meio.

## RF-08 — Descarregador mental

V1 deliberadamente simples:

- um campo de texto;
- `Guardar e voltar`;
- lista posterior de itens;
- resolver/arquivar/excluir.

Sem voz, categoria obrigatória, data obrigatória ou lembrete na V1.

## RF-09 — Estatísticas essenciais

A V1 gratuita deve mostrar prioritariamente:

- minutos de foco concluídos hoje;
- tempo total nos apps monitorados hoje;
- tempo recuperado estimado/indicador equivalente, apenas quando houver base de cálculo suficiente.

Não transformar a V1 em ferramenta analítica complexa.

Premium pode liberar histórico ampliado e análises adicionais.

## RF-10 — Diorama panorâmico

- app em portrait;
- diorama aproximadamente na metade superior;
- largura lógica aproximada de 2× a viewport;
- câmera somente horizontal;
- gesto de arrastar esquerda/direita;
- limites rígidos para não mostrar área fora do mundo;
- sem zoom na V1;
- sem pan vertical;
- botão `Encontrar Capi` centraliza a câmera na Capi sem mover a personagem.

## RF-11 — Decoração

V1 usa aproximadamente **10 a 15 slots totais**, bem definidos.

O usuário:

- desbloqueia item;
- recebe uma tela curta de `Novo item conquistado` após a sessão que gerou o marco;
- item vai para a coleção;
- decide quando equipar;
- escolhe apenas slot compatível;
- pode remover o item e devolvê-lo à coleção.

Não existe posicionamento livre.

## RF-12 — Progressão

Fonte única de desbloqueio cosmético da V1:

> **tempo total de sessões de foco concluídas.**

Não usar tempo recuperado de redes sociais para desbloquear itens na V1.

Não usar moeda virtual ou streak.

## RF-13 — Muro, cama e lago

### Muro

- geometria/posição fixa;
- usuário troca apenas revestimento/aparência.

### Cama

- posição fixa;
- anchor lógico fixo;
- variantes visuais futuras devem manter compatibilidade.

### Lago

- posição fixa;
- zona de entrada/nado fixa;
- variantes visuais futuras devem manter compatibilidade.

## RF-14 — Capi

Usuário não controla Capi por nenhum meio.

Fora de foco:

- `IDLE`;
- `WALK` entre nós predefinidos;
- `SIT`.

Durante foco:

- `BED`: caminhar -> deitar -> `SLEEP_LOOP`;
- `POND`: caminhar -> entrar -> `SWIM_LOOP`.

Ao concluir:

- acordar/sair;
- `HAPPY` curta;
- rotina passiva.

## RF-15 — Premium vitalício

Todas as funções principais continuam utilizáveis gratuitamente.

Premium vitalício:

- remove anúncios;
- libera mais decorações/variações cosméticas;
- libera estatísticas/histórico avançados.

Não bloquear monitoramento, foco ou descarregador mental por pagamento.

## RF-16 — Publicidade

Banner discreto apenas em telas secundárias aprovadas, como:

- estatísticas/progresso;
- coleção/personalização;
- configurações quando fizer sentido visualmente.

Não colocar banner na tela principal Home/Diorama na V1.

Nunca mostrar anúncio:

- durante foco;
- no descarregador mental;
- em onboarding/permissões;
- em notificações;
- sobre outro app;
- imediatamente após alerta de distração;
- na tela de conclusão/recompensa.

Sem intersticiais e sem rewarded ads na V1.

## RF-17 — Dados e conta

V1 é totalmente local-first:

- sem conta;
- sem login Google;
- sem backend próprio;
- sem sincronização obrigatória.
