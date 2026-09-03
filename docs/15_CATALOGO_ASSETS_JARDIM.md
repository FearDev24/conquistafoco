# Catálogo modular de assets do jardim

## Regra central

A Capi é a referência visual do mundo. O tamanho original de um PNG nunca define
sozinho seu tamanho no app. Todo asset preserva a proporção original, usa escala
lógica e declara anchor, camada, tipo de posicionamento e status no `AssetCatalog`.

## Pacote atual

| Chave | Arquivo de origem | Categoria | Anchor | Escala | Status |
| --- | --- | --- | --- | --- | --- |
| `environment.sky_forest` | `ceu mais floresta.png` | céu/floresta | top-left | largura do mundo | VISUALLY_VALIDATED |
| `environment.wall_basic` | `muro do jardim.png` | muro | top-left | largura do mundo | VISUALLY_VALIDATED |
| `environment.ground_grass` | `solo do jardin.png` | chão | top-left | largura do mundo | VISUALLY_VALIDATED |
| `prop.bed.garden` | `cama da capi.png` | cama | bottom-center | 0,55 viewport | VISUALLY_VALIDATED |
| `prop.pond.leaves` | `lago do jardim.png` | lago vazio | bottom-center | 0,72 viewport | VISUALLY_VALIDATED |
| `prop.pond.clear` | `lago sem folhas.png` | lago ocupado | bottom-center | 0,72 viewport | VISUALLY_VALIDATED |

Os arquivos originais permanecem em `pacote assets cap`. As cópias com nomes
compatíveis com Android ficam em `app/src/main/res/drawable-nodpi`.

## Estado da lagoa

- Fora da lagoa e durante a aproximação: `prop.pond.leaves`.
- A partir do primeiro frame de entrada: `prop.pond.clear`.
- Durante flutuação e futura saída: `prop.pond.clear`.
- Após retornar ao jardim: `prop.pond.leaves`.

As duas imagens usam exatamente o mesmo anchor, posição e escala.

## Como adicionar um asset

1. Colocar a arte original em `pacote assets cap` sem modificar arquivos antigos.
2. Copiar para `drawable-nodpi` com nome Android em `snake_case`.
3. Cadastrar um `VisualAsset` no `ProductionAssetCatalog`.
4. Definir `defaultScale`, `anchor`, `placement`, `layer`, sobreposição, status e tags.
5. Adicionar o item à galeria de assets para comparação visual.
6. Validar no diorama junto da Capi, do chão e do muro em uma tela física.
7. Promover o status para `READY` somente após validar escala e composição.

Não adicionar condicionais de arquivo espalhadas pela interface. Variações visuais,
como os dois estados da lagoa, são resolvidas por chave no catálogo central.
