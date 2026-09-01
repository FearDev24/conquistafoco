# Manifesto de arte V1

Assets gerados com o modo integrado da skill `imagegen`, usando as referências
`references/diorama_initial_reference.png` e `references/icon_concept.png`.

## Fontes preservadas

- `generated/diorama_base_v1.png` — panorama estrutural sem objetos trocáveis.
- `generated/capi_states_atlas_v1.png` — atlas 5×2 dos dez estados da Capi.
- `generated/interactive_props_atlas_v1.png` — cama e lago básicos.
- `generated/decorations_atlas_v1.png` — cinco decorações V1.

## Chaves semânticas

- `mascot.idle`, `walk`, `sit`, `lie_down`, `sleep_loop`, `wake_up`,
  `enter_pond`, `swim_loop`, `exit_pond`, `happy`;
- `prop.bed.basic`, `prop.pond.basic`;
- `decoration.basic_pot`, `garden_flower`, `shelf_plant`, `garden_statue`;
- `wall.wall_warm`.

## Prompts finais resumidos

1. Remover cama, lago, Capi e decorações do panorama de referência, preservando
   céu, árvores, muro, prateleiras, grama, perspectiva e pixel art.
2. Criar atlas transparente 5×2 da mesma Capi com os dez estados congelados.
3. Criar atlas transparente 2×1 com cama e lago nos footprints fixos.
4. Criar atlas transparente 5×1 com vaso, flores, planta de prateleira,
   estátua e revestimento botânico.

Os PNGs recortados para runtime ficam em `app/src/main/res/drawable-nodpi`.
