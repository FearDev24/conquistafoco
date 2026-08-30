# 08 — Pipeline de artes e sprites

## Objetivo

Programar primeiro com placeholders e substituir artes posteriormente sem reescrever regra de negócio.

## Composição final

O diorama é **panorâmico**, aproximadamente 2× a largura visível, e não um tilemap.

Componentes:

1. céu/fundo discreto;
2. muro estrutural fixo;
3. revestimento do muro;
4. prateleiras;
5. ground/grama;
6. cama em posição fixa;
7. lago em posição fixa;
8. decoração estática em slots;
9. Capi animada separadamente.

## Arte do mundo

A arte deve considerar o `worldWidth` completo, não apenas um screenshot da viewport.

Não achatar em um único PNG os elementos que precisam ser trocados.

### Estruturais

- base/fundo;
- muro;
- chão;
- prateleiras.

### Trocáveis

- revestimento do muro;
- decoração de prateleira;
- flores/vasos/estátuas;
- skins futuras de cama/lago.

### Animado

- Capi.

## Capi

Estados V1:

- `IDLE`;
- `WALK`;
- `SIT`;
- `LIE_DOWN`;
- `SLEEP_LOOP`;
- `WAKE_UP`;
- `ENTER_POND`;
- `SWIM_LOOP`;
- `EXIT_POND`;
- `HAPPY`.

Não criar 4 direções. Movimento principal é lateral.

## Cama e lago

Devem ser desenhados para anchors fixos.

Cada variante futura precisa respeitar:

- footprint compatível;
- ponto de aproximação;
- zona de sobreposição da Capi;
- perspectiva;
- z-order.

## Decoração

Produzir itens estáticos pensando em **10–15 slots totais** já definidos pelo layout lógico.

Cada asset deve vir com:

- `assetKey`;
- categoria;
- slot(s) compatível(is);
- bounds recomendados;
- z-order;
- transparência quando sobreposto.

## Muro

A geometria do muro não muda. Revestimentos devem ter mesma projeção e encaixe.

## Estrutura sugerida

```text
art/
  mascot/
  diorama/
    base/
    wall_coverings/
    interactive/
    shelf_decor/
    ground_decor/
```

## Placeholders

Na programação inicial usar formas simples para:

- Capi;
- wall/ground;
- shelves;
- bed;
- pond;
- slots e decorações.

## Asset Gallery

Tela debug obrigatória para revisar:

- todos os estados da Capi;
- bed/pond;
- revestimentos;
- itens decorativos;
- nomes de chaves;
- bounds/baselines;
- compatibilidade de slots.

## Regra de ouro

> **A arte se adapta aos contratos do diorama; a regra de negócio não deve ser reescrita para cada PNG.**
