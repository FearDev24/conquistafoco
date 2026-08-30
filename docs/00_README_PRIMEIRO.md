# Conquista Foco — documentação de desenvolvimento

**Status:** V1 funcional congelada para início do desenvolvimento  
**Data-base:** 29/08/2026  
**Plataforma inicial:** Android / Google Play  
**Título:** Conquista Foco  
**Mascote:** Capi, capivara em pixel art

## Objetivo

Permitir que o Codex desenvolva o aplicativo antes das artes finais existirem, sem inventar funcionalidades fora do escopo aprovado.

A autoridade máxima das decisões da V1 é `15_ESPECIFICACAO_CONGELADA_V1.md`.

## Produto

Conquista Foco combina:

- monitoramento de tempo em aplicativos escolhidos;
- alertas progressivos globais;
- sessões de foco;
- descarregador mental simples;
- estatísticas essenciais;
- um diorama panorâmico de jardim com progressão cosmética;
- anúncios discretos na versão gratuita;
- compra vitalícia para remover anúncios e liberar conteúdo/estatísticas adicionais.

## Diorama

O diorama é horizontal, com aproximadamente 2× a largura da viewport, exibido na metade superior da tela principal vertical.

O usuário pode:

- deslizar o cenário para esquerda/direita;
- observar a Capi;
- tocar em `Encontrar Capi` para centralizar a câmera nela;
- abrir a coleção e equipar/remover decorações em slots definidos.

O usuário não pode:

- mover Capi;
- usar joystick;
- tocar em um ponto para mandar Capi até lá;
- mover câmera verticalmente;
- posicionar objetos livremente por coordenadas.

## Estado inicial

- muro básico de geometria fixa;
- revestimento básico;
- grama/chão;
- prateleiras vazias;
- caminha básica em posição fixa;
- laguinho básico em posição fixa;
- Capi separada do cenário;
- nenhum conjunto ornamental importante pré-equipado.

## Progressão

A V1 usa **tempo total de foco concluído** como fonte de desbloqueio cosmético.

Não usar:

- moeda virtual;
- loot box;
- RNG para recompensas;
- streak;
- punição por ausência;
- progresso baseado em assistir anúncio.

## Arte e código

A regra de negócio nunca deve conhecer nomes físicos de PNG. Usar contratos como `AssetCatalog`, `MascotState`, `DioramaSlot`, `DecorationItem` e `DioramaSceneDefinition`.
