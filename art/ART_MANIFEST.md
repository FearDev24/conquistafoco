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

## Pacote modular do jardim

- Originais preservados em `pacote assets cap/`.
- `ceu mais floresta.png` → `garden_sky_forest.png`.
- `muro do jardim.png` → `garden_wall_basic.png`.
- `solo do jardin.png` → `garden_ground_grass.png`.
- `cama da capi.png` → `prop_bed_garden.png`.
- `lago do jardim.png` → `prop_pond_leaves.png`.
- `lago sem folhas.png` → `prop_pond_clear.png`.
- Céu, muro e solo são renderizados em camadas independentes, sem deformação.
- A lagoa troca de folhas para água livre no primeiro frame de entrada da Capi,
  mantendo escala, posição e anchor idênticos.
# Ícone adaptativo

- `generated/adaptive_icon_foreground_v1.png` → `app/src/main/res/drawable-nodpi/ic_launcher_foreground.png`
- Modo: ImageGen integrado, edição de `references/icon_concept.png`.
- Prompt: “Edit the referenced Conquista Foco app icon into an Android adaptive icon FOREGROUND asset. Preserve the same friendly pixel-art capybara holding a tiny potted sprout, with the same warm brown and natural green palette. Remove the rounded-square cream background, outer green border, clock circle, clock ticks, clock hand, ground plants, shadows, and all background elements. Output only the centered capybara holding the pot and sprout on a fully transparent canvas. Keep all important artwork inside the central 66% safe zone with generous transparent padding on every side so it survives circle, rounded-square, squircle, and teardrop launcher masks. Square 1024x1024 PNG, crisp polished pixel-art edges, no text, no logo letters, no border, no drop shadow, transparent background.”

## Animações extraídas de vídeo

- Fontes: `capidle.mp4`, `cap dormindo.mp4` e `capi mergulhando.mp4`.
- Extração reproduzível: `tools/extract_capi_frames.py`.
- Saída: `art/animation/capiwalksleep/`, com PNGs transparentes individuais, sheets 4×N e `animation.json`.
- Reprodução no app: 4 FPS na espera e flutuação, 6 FPS nos demais movimentos,
  alinhamento `bottomCenter` e escala normalizada por família de vídeo.
- Fluxo ocioso: 40 frames esperando, piscando, sentando, bebendo e voltando em loop.
- A sombra clara do chão presente no vídeo de espera é removida durante o chroma key.
- No jardim, a espera alterna com passeios curtos; a caminhada é espelhada ao voltar
  ou ao seguir para cama/lago, mantendo a Capi voltada para o sentido do movimento.
- Fluxo cama: 12 frames andando → 12 deitando → 12 dormindo em loop.
- Fluxo lago: 12 frames andando → 18 entrando, emergindo e fechando os olhos →
  16 frames somente boiando/piscando em loop suave.
- O intervalo totalmente submerso do vídeo de mergulho foi deliberadamente descartado.
- Não há troca para imagem estática nem deslocamento vertical procedural: todo movimento
  visual da Capi no diorama vem dos frames extraídos dos vídeos.
