# 14 — Diorama modular final

## 1. Natureza do diorama

O diorama é um **palco panorâmico horizontal passivo** dentro da Home em portrait.

Não é mapa, tilemap, mundo aberto ou jogo controlável.

## 2. Dimensões e viewport

V1:

- container do diorama: aproximadamente metade superior da tela;
- `worldWidth`: aproximadamente 2× `viewportWidth`;
- `worldHeight`: igual à altura lógica do container;
- usuário arrasta somente no eixo X;
- sem deslocamento vertical;
- sem zoom;
- câmera limitada às bordas do mundo.

## 3. Estado inicial

- fundo/céu discreto;
- muro básico;
- revestimento básico;
- chão/grama;
- 2–3 prateleiras vazias;
- caminha básica;
- laguinho básico;
- Capi separada.

O estado inicial deve parecer acabado, porém pouco decorado.

## 4. Camadas

1. `SKY_BACKDROP`
2. `WALL_BASE`
3. `WALL_COVERING`
4. `WALL_FIXED_DETAILS`
5. `WALL_SHELVES`
6. `SHELF_DECOR`
7. `GROUND_BASE`
8. `BACK_GROUND_DECOR`
9. `INTERACTIVE_PROPS_BACK`
10. `MASCOT`
11. `INTERACTIVE_PROPS_FRONT`
12. `FRONT_GROUND_DECOR`
13. `AMBIENT_EFFECTS`

## 5. Slots

Criar aproximadamente 10–15 slots no total.

Sugestão inicial:

### Parede/prateleiras

- `SHELF_LEFT_1`
- `SHELF_LEFT_2`
- `SHELF_CENTER_1`
- `SHELF_CENTER_2`
- `SHELF_RIGHT_1`
- `SHELF_RIGHT_2`

### Chão

- `GROUND_LEFT_BACK`
- `GROUND_LEFT_FRONT`
- `GROUND_CENTER_FRONT`
- `GROUND_RIGHT_BACK`
- `GROUND_RIGHT_FRONT`

A quantidade exata pode ser ajustada dentro do intervalo sem alterar o conceito.

## 6. Cama e lago

São os únicos props interativos.

### BED

- posição fixa;
- `BED_ANCHOR` fixo;
- skin pode mudar, footprint deve ser compatível.

### POND

- posição fixa;
- `POND_APPROACH` fixo;
- swim zone fixa;
- skin pode mudar mantendo compatibilidade.

## 7. Muro

`WALL_BASE` é estrutural e não é trocado.

O usuário troca `WALL_COVERING`/aparência:

- pedra;
- tijolo;
- botânico;
- azulejo;
- madeira etc.

Nenhuma skin pode mudar slots ou rotas.

## 8. Capi

Capi é completamente autônoma.

O usuário não possui evento que mude destino dela.

Nós:

- `HOME`;
- `IDLE_LEFT`;
- `IDLE_CENTER`;
- `IDLE_RIGHT`;
- `BED_APPROACH`;
- `POND_APPROACH`.

## 9. Comportamento passivo

Capi alterna lentamente entre:

- idle;
- walk curto;
- sit;
- idle.

Ela pode estar fora da viewport. Isso é aceitável.

## 10. Encontrar Capi

Botão opcional na Home:

- consulta posição atual;
- move cameraX suavemente;
- não teleporta nem redireciona a Capi.

## 11. Foco

Ao iniciar:

1. sortear BED/POND;
2. persistir escolha;
3. suspender rotina passiva;
4. caminhar ao anchor;
5. entrar em `SLEEP_LOOP` ou `SWIM_LOOP`;
6. permanecer no mesmo estado durante toda a sessão.

Ao concluir:

- `WAKE_UP` ou `EXIT_POND`;
- `HAPPY` curta;
- retorno passivo.

Ao cancelar:

- retornar passivo;
- sem recompensa;
- sem expressão negativa.

## 12. Decoração

Todo o restante é estático e cosmético.

Usuário equipa por slots predefinidos. Pode remover e trocar itens.

Item desbloqueado não aparece automaticamente no jardim.

## 13. Progressão

Somente `completedFocusSeconds` desbloqueia decoração na V1.

Sem moeda, RNG, streak ou progresso por anúncio.

## 14. Regra de ouro

> **O usuário explora o jardim com a câmera; Capi explora o jardim sozinha.**

> **Capi é viva. Cama e lago são interativos. Todo o resto decora.**
