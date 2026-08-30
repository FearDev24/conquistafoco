# 04 — Arquitetura Android

## Stack

- Kotlin;
- Jetpack Compose;
- Material 3 customizado;
- Coroutines + Flow;
- Room;
- DataStore;
- WorkManager quando apropriado;
- `UsageStatsManager`;
- Notifications API;
- Google Mobile Ads SDK;
- Google Play Billing.

## SDK

- `targetSdk 36`;
- `minSdk 26` sugerido, revisável antes da publicação.

## Estrutura

MVP em módulo único `app`, organizado por feature.

```text
core/
  data/
  database/
  design/
  notifications/
  ads/
  billing/
  assets/
  usage/
feature/
  onboarding/
  home/
  focus/
  braindump/
  monitoredapps/
  diorama/
  progress/
  collection/
  premium/
  settings/
```

## Orientação

V1 fixa em portrait. Não implementar landscape como modo alternativo.

## Diorama: sistema de mundo + viewport

O diorama deve ter um **sistema lógico próprio de coordenadas**, independente de pixels físicos do aparelho.

Parâmetros V1:

- `worldWidth ≈ 2.0 * viewportWidth`;
- `worldHeight = viewportHeight` do container;
- câmera só possui offset X;
- `cameraX` limitado a `[0, worldWidth - viewportWidth]`;
- sem `cameraY` variável;
- sem zoom;
- swipe horizontal altera somente `cameraX`;
- `FindCapi` calcula cameraX necessário para centralizar a Capi, com clamp nos limites.

Usar coordenadas normalizadas ou unidades lógicas para anchors/slots; não hardcodar coordenadas em pixels de um aparelho específico.

## Usuário x Capi

Eventos de toque/drag na viewport **não podem ser convertidos em comando de movimento da Capi**.

Não implementar:

- joystick;
- tap-to-move;
- drag da Capi;
- navigation mesh;
- pathfinding geral.

`MascotController` é autônomo e recebe somente eventos do sistema (`PASSIVE`, `FOCUS_BED`, `FOCUS_POND`, `SESSION_COMPLETE`, `SESSION_CANCELLED`).

## Rotas da Capi

Poucos nós fixos:

- `CAPI_HOME`;
- `CAPI_IDLE_LEFT`;
- `CAPI_IDLE_CENTER`;
- `CAPI_IDLE_RIGHT`;
- `CAPI_BED_APPROACH`;
- `CAPI_POND_APPROACH`.

Trajetórias simples predefinidas/interpoladas são suficientes.

## Assets

Criar camada semântica obrigatória:

```kotlin
enum class MascotState {
  IDLE, WALK, SIT, LIE_DOWN, SLEEP_LOOP, WAKE_UP,
  ENTER_POND, SWIM_LOOP, EXIT_POND, HAPPY
}

enum class InteractivePropType { BED, POND }

enum class DecorationCategory {
  WALL_COVERING, SHELF_PLANT, FLOWER, BUSH, POT, STATUE, ORNAMENT
}

interface AssetCatalog {
  fun mascot(state: MascotState): VisualAsset
  fun interactiveProp(type: InteractivePropType, variantId: String): VisualAsset
  fun decoration(assetKey: String): VisualAsset
  fun wallCovering(assetKey: String): VisualAsset
}
```

Nenhuma ViewModel deve depender de `R.drawable`.

## Slots

Criar entre 10 e 15 slots totais na configuração inicial, divididos entre parede/prateleiras/chão.

Cada slot define:

- id;
- categoria aceita;
- coordenada lógica;
- z-order;
- bounds recomendados.

## Muro, cama e lago

### Muro

Geometria fixa. `wallCoveringId` troca aparência sem alterar anchors/slots.

### Cama

Posição e `BED_ANCHOR` fixos.

### Lago

Posição, `POND_ANCHOR` e swim area fixos.

## Foco

`FocusSessionService` é fonte de verdade.

`FocusMascotCoordinator`:

1. sorteia BED/POND no início;
2. salva escolha na sessão;
3. comanda animação;
4. não pode afetar tempo/persistência;
5. mantém a mesma atividade até fim/cancelamento.

Sessão cancelada não soma a `completedFocusSeconds`.

## Monitoramento

`UsageStatsManager` isolado atrás de interfaces. V1 sem `AccessibilityService` e sem bloqueio de apps.

Alertas são globais; armazenar thresholds uma vez no DataStore.

## Banco local

Room:

- sessões de uso;
- sessões de foco;
- brain dump;
- desbloqueios;
- itens equipados;
- resumos/cache quando necessário.

DataStore:

- onboarding;
- apps monitorados;
- thresholds globais;
- limites por app quando simples ou referência equivalente;
- wall covering;
- variantes cama/lago;
- preferências visuais;
- estado Premium em cache revalidável;
- notificações.

## Backend/login

Não existe na V1.

Não adicionar Firebase, Supabase, login Google ou sincronização “por conveniência”.

## Ads

Abstrair `AdController`.

Superfícies aprovadas V1:

- Progresso/Estatísticas;
- Coleção/Personalização;
- Configurações opcionalmente.

Home, foco, brain dump e conclusão não exibem anúncios.

## Billing

Produto não consumível sugerido: `premium_lifetime`.

Preço sempre fornecido pela Play Store.
