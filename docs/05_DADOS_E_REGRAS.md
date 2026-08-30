# 05 — Dados e regras de negócio

## Entidades

### MonitoredApp

- packageName;
- displayNameCache;
- enabled;
- dailyLimitMinutes nullable;
- createdAt;
- updatedAt.

**Não armazenar thresholds por app na V1.**

### UsageAlertPreferences

Preferência global:

- thresholdsMinutes: lista ordenada;
- snoozeMinutes, padrão 5;
- enabled.

### AppUsageSession

- id;
- packageName;
- startAt;
- endAt;
- durationSeconds;
- alertsTriggered.

### FocusSession

- id;
- label nullable;
- plannedDurationSeconds;
- actualDurationSeconds;
- startAt;
- endAt;
- status: `active`, `paused`, `completed`, `cancelled`, `interrupted`;
- mascotFocusMode: `bed` ou `pond`.

### BrainDumpItem

- id;
- text;
- createdAt;
- origin;
- status: `inbox`, `resolved`, `archived`.

### DioramaUnlock

- itemId;
- unlockedAt;
- thresholdCompletedFocusSeconds.

### EquippedDecoration

- slotId;
- itemId nullable;
- updatedAt.

## Foco concluído e progresso

Definir:

`completedFocusSeconds = soma(actualDurationSeconds) apenas onde status == completed`

Uma sessão encerrada antecipadamente:

- pode permanecer no histórico;
- **não entra em `completedFocusSeconds`**;
- não desbloqueia item;
- não gera popup de recompensa.

## Desbloqueios

Fonte única na V1: `completedFocusSeconds` acumulado.

Exemplo configurável:

- 25 min -> primeiro vaso/planta;
- 60 min -> flor;
- 180 min -> planta de prateleira;
- 360 min -> estátua;
- 600 min -> revestimento do muro.

Valores são dados/configuração, não regras espalhadas em UI.

Ao cruzar um ou mais thresholds em uma sessão concluída:

1. registrar unlock uma única vez;
2. mostrar `Novo item conquistado`;
3. adicionar à coleção;
4. **não equipar automaticamente**.

## Slots

Configuração inicial: 10 a 15 slots totais.

Cada item declara `compatibleSlotIds` ou categoria compatível.

Regras:

- um item principal por slot;
- item pode ser removido;
- item removido continua conquistado;
- equipar outro substitui o anterior;
- sem coordenada livre pelo usuário.

## Muro

`wallBase` é estrutural e fixo.

`wallCoveringId` é cosmético e selecionável.

Trocar revestimento não altera:

- largura do mundo;
- prateleiras;
- slots;
- anchors;
- caminhos da Capi.

## Cama e lago

Posições fixas.

Variantes futuras alteram somente visual e metadados compatíveis.

## Capi passiva

Fora de foco:

- ficar idle por períodos;
- ocasionalmente escolher um nó passivo;
- caminhar;
- sentar/idle.

Movimento deve ser de baixa frequência.

Capi continua sua rotina mesmo se estiver fora da viewport atual do usuário.

## Encontrar Capi

`FindCapi`:

- lê posição atual da Capi;
- calcula cameraX;
- anima viewport até ela;
- não altera destino, estado ou posição lógica da Capi.

## Foco + Capi

No início da sessão:

- sortear BED/POND com distribuição simples (ex. 50/50);
- persistir a escolha;
- Capi vai até o anchor.

Enquanto ativa/pausada:

- manter mesma atividade visual;
- não sortear novamente.

Conclusão:

- sair/acordar;
- `HAPPY` curta;
- retornar passivo.

Cancelamento:

- retorno passivo;
- sem tristeza/punição.

## Alertas de uso

Thresholds globais. Para cada sessão de uso, cada threshold dispara no máximo uma vez.

Snooze `+5 min` posterga somente a próxima intervenção daquela sessão.

## Tempo recuperado

É métrica de feedback, **não de progressão cosmética**.

Não declarar “tempo recuperado” sem base. Quando houver baseline suficiente, usar comparação transparente com média recente ou outro método documentado.

## Streak

Não existe na V1.

Ausência nunca remove itens, foco acumulado ou estado da Capi.

## Conta e nuvem

Não existem na V1. Dados permanecem localmente no dispositivo, salvo dados mínimos processados pelos SDKs de Ads/Billing conforme suas próprias integrações e políticas.
