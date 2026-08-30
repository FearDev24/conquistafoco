# CONQUISTA FOCO — START HERE

**Versão:** V1 funcional congelada — 29/08/2026  
**Plataforma inicial:** Android / Google Play  
**Nome:** Conquista Foco  
**Slogan:** **Recupere seu tempo. Cultive seu espaço.**

## Status deste pacote

Este pacote substitui todas as versões anteriores da documentação do Conquista Foco.

As decisões funcionais da V1 foram fechadas após duas rodadas de definição. O Codex não deve preencher lacunas com funcionalidades novas sem registrar uma decisão e pedir aprovação.

## Conceito em uma frase

> **Conquista Foco é um aplicativo Android de foco e consciência de uso digital cuja tela principal combina timer com um pequeno diorama panorâmico de jardim; o usuário pode apenas observar e deslizar o jardim horizontalmente, enquanto Capi se move de forma autônoma.**

## Regras imutáveis da V1

- aplicativo sempre em orientação vertical;
- diorama ocupa aproximadamente a metade superior da tela principal;
- mundo do diorama tem aproximadamente 2× a largura da viewport;
- usuário pode deslizar o diorama somente na horizontal para observar;
- não existe câmera vertical;
- usuário nunca controla a Capi;
- não existe joystick, toque-para-mover ou arrastar Capi;
- botão `Encontrar Capi` move somente a câmera até a posição atual da Capi;
- Capi se move autonomamente entre poucos pontos predefinidos;
- cama e lago são os únicos objetos interativos da Capi na V1;
- durante foco, o sistema escolhe aleatoriamente cama ou lago;
- Capi permanece nessa atividade durante toda a sessão;
- todo o restante do jardim é decoração estática;
- jardim começa quase vazio e fica mais bonito conforme o total de foco concluído cresce;
- não existe moeda virtual;
- não existe streak;
- itens desbloqueados vão para a coleção e o usuário decide se/e onde equipá-los em slots compatíveis;
- muro tem geometria fixa e apenas seu revestimento/aparência muda;
- cama e lago têm posição fixa e podem receber variantes visuais futuras;
- toda a V1 é local-first, sem conta e sem login;
- anúncios aparecem somente em telas secundárias aprovadas, nunca durante foco e nunca sobre outros apps.

## Arquivos principais

- `/docs/15_ESPECIFICACAO_CONGELADA_V1.md` — matriz final de decisões; autoridade máxima da V1;
- `/docs/14_DIORAMA_MODULAR_FINAL.md` — comportamento do jardim panorâmico;
- `/docs/02_REQUISITOS_FUNCIONAIS.md` — requisitos funcionais;
- `/docs/03_UX_FLUXOS_E_TELAS.md` — telas e fluxos;
- `/docs/04_ARQUITETURA_ANDROID.md` — arquitetura técnica;
- `/docs/05_DADOS_E_REGRAS.md` — regras e persistência;
- `/PROMPT_COPIAR_NO_CODEX.md` — prompt recomendado para iniciar;
- `/references/icon_concept.png` — referência conceitual de ícone;
- `/references/diorama_initial_reference.png` — referência visual do diorama inicial.

## Ordem de leitura do Codex

1. `START_HERE.md`
2. `docs/15_ESPECIFICACAO_CONGELADA_V1.md`
3. `docs/00_README_PRIMEIRO.md`
4. `docs/01_VISAO_DO_PRODUTO.md`
5. `docs/14_DIORAMA_MODULAR_FINAL.md`
6. `docs/02_REQUISITOS_FUNCIONAIS.md`
7. `docs/03_UX_FLUXOS_E_TELAS.md`
8. `docs/04_ARQUITETURA_ANDROID.md`
9. `docs/05_DADOS_E_REGRAS.md`
10. `docs/06_MONETIZACAO.md`
11. `docs/07_PRIVACIDADE_E_PLAY_STORE.md`
12. `docs/08_PIPELINE_DE_ARTES_E_SPRITES.md`
13. `docs/09_IDENTIDADE_VISUAL.md`
14. `docs/10_ROADMAP_IMPLEMENTACAO.md`
15. `docs/11_TESTES_E_CRITERIOS_DE_ACEITE.md`
16. `docs/13_DECISOES_RAPIDAS.md`
17. `docs/12_PROMPT_INICIAL_CODEX.md`

## Regra de precedência

Se houver conflito entre documentos, usar esta ordem:

1. `15_ESPECIFICACAO_CONGELADA_V1.md`;
2. `14_DIORAMA_MODULAR_FINAL.md`;
3. documento funcional/técnico mais específico;
4. versões anteriores somente como contexto histórico.

## Artes

O Codex **não deve esperar sprites finais**. Toda arte deve entrar por chaves semânticas e catálogo de assets. Placeholders são obrigatórios até a fase de integração visual.
