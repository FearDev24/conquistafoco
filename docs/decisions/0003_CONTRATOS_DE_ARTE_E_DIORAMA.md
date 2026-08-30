# ADR 0003 — Contratos semânticos antes das artes

## Status

Aceita em 29/08/2026.

## Decisão

ViewModels e regras não referenciam `R.drawable`. `AssetCatalog`, estados da Capi, props interativos, cena lógica, slots e câmera horizontal são contratos independentes das imagens finais.

## Motivo

Permite substituir placeholders por assets definitivos sem alterar regras. A implementação visual completa do diorama permanece fora desta entrega.

