# ADR 0007 — Brain dump local-first integrado ao foco

## Status

Aceito — Fase 5.

## Decisão

O descarregador mental usa a entidade Room `brain_dump_items`, exposta por um DAO e por um serviço independente da interface. Cada item guarda texto, instante de criação, origem (`home` ou `focus`) e estado (`inbox`, `resolved` ou `archived`). Excluir remove o registro após confirmação.

A tela é uma rota sobre a Home. Abrir ou fechar essa rota não altera a sessão de foco: o `HomeViewModel` permanece associado à entrada de navegação da Home e seu cronômetro continua ativo. O salvamento usa somente texto e retorna imediatamente à tela anterior.

## Limites da V1

Não há voz, categoria obrigatória, data, lembrete, conta, backend ou anúncios nesta superfície.
