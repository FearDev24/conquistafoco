# 03 — UX, fluxos e telas

## Orientação

O aplicativo funciona **somente em portrait na V1**.

O diorama é horizontal dentro da tela vertical.

## Navegação principal sugerida

Bottom navigation enxuta:

1. **Início** — diorama + foco + resumo do dia;
2. **Apps** — monitoramento e limites;
3. **Progresso** — estatísticas;
4. **Coleção** — decoração.

Configurações podem ficar no ícone de engrenagem no topo. O descarregador mental deve ter acesso rápido reutilizável.

## Tela A — Splash

- logo;
- fundo simples;
- sem publicidade.

## Tela B — Onboarding

1. `Recupere seu tempo`;
2. explicação do monitoramento;
3. privacidade/local-first;
4. Usage Access;
5. escolher apps;
6. mostrar alertas globais padrão e permitir editar/pular.

## Tela C — Início

É a tela principal depois do onboarding.

### Metade superior: diorama

- viewport panorâmica horizontal;
- aproximadamente 50% da altura útil;
- mundo ~2× largura da viewport;
- swipe horizontal;
- sem scroll vertical;
- Capi autônoma;
- botão discreto `Encontrar Capi`;
- botão `Decorar`/atalho para coleção quando apropriado.

### Metade inferior: foco e resumo

- presets 15 / 25 / 45 / 60;
- opção personalizada;
- CTA `Começar foco`;
- minutos focados hoje;
- tempo em apps monitorados hoje;
- tempo recuperado estimado quando disponível;
- acesso `Tirar da cabeça`.

**Não exibir banner na Home na V1.**

## Tela D — Sessão de foco ativa

- timer em destaque;
- tarefa opcional;
- diorama/Capi ainda visíveis sem exigir interação;
- pausar;
- encerrar;
- `Tirar da cabeça`;
- zero anúncios.

Ao iniciar, Capi escolhe aleatoriamente cama ou lago e permanece nesse estado visual até a sessão acabar.

## Tela E — Conclusão de foco

Se concluída:

- “Sessão concluída”;
- minutos focados;
- reação feliz curta;
- se cruzou um marco: tela curta `Novo item conquistado`;
- botão continuar.

Se cancelada antes do fim:

- retorno calmo;
- sem recompensa;
- sem linguagem de falha;
- Capi volta à rotina passiva.

## Tela F — Novo item conquistado

Aparece somente quando uma sessão concluída cruza um marco.

Mostrar:

- sprite/placeholder do item;
- nome;
- categoria;
- texto curto;
- `Ver na coleção`;
- `Agora não`.

O item **não é equipado automaticamente**.

## Tela G — Descarregador mental

- campo único;
- `Guardar e voltar`;
- lista posterior;
- interação de poucos segundos.

## Tela H — Apps monitorados

- nome/ícone;
- toggle monitorado;
- uso de hoje;
- limite diário opcional.

Configurações globais de alertas ficam em uma área única, não repetidas por app.

## Tela I — Progresso

Grátis:

- foco de hoje;
- uso monitorado de hoje;
- tempo recuperado estimado quando calculável;
- histórico simples suficiente para contexto.

Premium:

- histórico ampliado;
- gráficos e comparações adicionais.

Banner pode existir aqui para usuário gratuito, separado dos controles.

## Tela J — Coleção / Decorar

- itens conquistados;
- itens bloqueados;
- itens Premium claramente identificados;
- selecionar item -> mostrar slots compatíveis -> equipar;
- remover item -> volta para coleção;
- nenhum drag livre.

Banner discreto permitido para usuário gratuito.

## Tela K — Premium

- compra única;
- preço vindo do Google Play;
- remover anúncios;
- mais cosméticos;
- estatísticas avançadas;
- sem urgência falsa.

## Tela L — Configurações

- alertas globais;
- apps monitorados;
- notificações;
- privacidade;
- premium;
- sobre;
- política de privacidade.

Banner opcional somente se não prejudicar a clareza.

## Fluxo: observar o jardim

1. usuário abre Home;
2. vê parte do jardim;
3. arrasta horizontalmente;
4. câmera respeita limites do mundo;
5. Capi continua a rotina independentemente da câmera;
6. `Encontrar Capi` anima somente o offset da câmera até a posição dela.

## Fluxo: iniciar foco

1. escolher preset/personalizado;
2. tocar `Começar foco`;
3. persistir sessão;
4. sortear `BED` ou `POND`;
5. Capi caminha autonomamente;
6. entra em `SLEEP_LOOP` ou `SWIM_LOOP`;
7. timer continua independente da animação;
8. atividade não muda durante a sessão;
9. concluir -> reação feliz -> recompensa se houver marco.

## Fluxo: cancelar foco

1. usuário encerra antes do término;
2. confirmar encerramento quando apropriado;
3. persistir sessão incompleta/cancelada;
4. não adicionar ao progresso cosmético;
5. Capi volta à rotina passiva;
6. sem mensagem punitiva.
