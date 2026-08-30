# ADR 0008 — Diorama panorâmico e Capi placeholder

## Status

Aceito — Fase 6.

## Decisão

A Home renderiza um mundo lógico com duas vezes a largura da viewport em um `Canvas` Compose. O gesto altera somente `cameraX`, limitado pelo contrato `DioramaCamera`; não há câmera vertical, zoom, tilemap ou comando de movimento. `Encontrar Capi` apenas centraliza a câmera no anchor lógico atual.

Os objetos cama, lago e slots são placeholders desenhados por chaves/anchors semânticos. A Capi é um marcador visual autônomo derivado do estado da sessão; a entrada do usuário nunca é convertida em movimento da personagem.
