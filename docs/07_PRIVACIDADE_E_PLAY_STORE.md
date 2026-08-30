# 07 — Privacidade, permissões e Google Play

## Regra principal

O app lida com informações de uso do dispositivo, portanto transparência deve ser parte do produto, não apenas um texto jurídico.

## Dados locais da V1

Preferencialmente ficam somente no aparelho:

- apps escolhidos para monitoramento;
- sessões de uso inferidas;
- limites;
- sessões de foco;
- pensamentos do descarregador mental;
- progresso do jardim;
- preferências.

## Permissão / acesso de uso

O Android oferece `UsageStatsManager`, cujas consultas relevantes exigem `PACKAGE_USAGE_STATS` e que o usuário habilite o acesso na tela apropriada do sistema.

Antes de abrir essa configuração, mostrar uma explicação clara:

> “O Conquista Foco usa o acesso às estatísticas de uso para saber por quanto tempo os aplicativos que você escolher ficam em uso. Ele não lê mensagens, senhas nem o conteúdo do seu feed.”

O texto final deve ser revisado conforme o comportamento real do código.

## AccessibilityService

Não usar na V1.

Se for introduzido no futuro:

- analisar política atual do Google Play antes de programar;
- implementar disclosure destacado quando exigido;
- preencher declaração correspondente no Play Console;
- não alegar ser ferramenta de acessibilidade sem satisfazer os critérios aplicáveis.

## Foreground service

Caso seja necessário monitoramento ativo próximo do tempo real:

- manter notificação persistente apropriada;
- declarar tipo de FGS válido;
- se `specialUse` for necessário, explicar o caso de uso no manifest;
- lembrar que o caso pode ser revisado no Play Console.

## Ads

Anúncios somente dentro do ambiente do nosso app.

Nunca abrir anúncio quando o Conquista Foco está em background ou por cima de Instagram/TikTok/etc.

## SDKs de terceiros

Antes de publicar, auditar a versão real de:

- Google Mobile Ads SDK;
- Play Billing;
- qualquer analytics/crash SDK que tenha sido adicionado.

A declaração de Segurança dos dados deve incluir coleta/compartilhamento feito por SDKs, não só pelo código escrito por nós.

## Política de privacidade

Obrigatória para publicação.

Deve descrever, de acordo com a implementação real:

- quais dados são acessados;
- quais ficam locais;
- quais podem ser transmitidos por SDKs de publicidade/compra;
- finalidade;
- retenção;
- como o usuário pode apagar dados locais;
- contato do desenvolvedor.

## Conta

V1 não tem conta de usuário. Isso reduz coleta de dados e elimina necessidade de fluxo de exclusão de conta próprio.

## Saúde/TDAH

Não pedir diagnóstico médico para liberar recursos.

Não enviar ao AdMob sinal interno do tipo “usuário tem TDAH”.

Não segmentar publicidade com base em condição de saúde.

## Target API

A partir de 31/08/2026, novos apps e atualizações enviados ao Google Play precisam mirar Android 16 / API 36, salvo exceções de outras plataformas. Por isso o projeto deve nascer com `targetSdk 36`.

## Checklist antes de publicar

- [ ] política de privacidade pública e dentro do app;
- [ ] Data Safety preenchida com base no APK/AAB real;
- [ ] conferir permissões no manifest;
- [ ] conferir declarações de FGS;
- [ ] verificar SDK do AdMob;
- [ ] verificar consentimento publicitário aplicável aos países atendidos;
- [ ] verificar compra vitalícia em conta de teste;
- [ ] testar restauração/consulta de entitlement;
- [ ] usar IDs de anúncio de teste durante desenvolvimento;
- [ ] nenhuma unidade de anúncio real em builds de teste automatizado;
- [ ] revisar políticas novamente imediatamente antes do envio.

## Referências oficiais verificadas em 29/08/2026

- Android `UsageStatsManager`: https://developer.android.com/reference/android/app/usage/UsageStatsManager
- Foreground service types: https://developer.android.com/develop/background-work/services/fgs/service-types
- Política AccessibilityService: https://support.google.com/googleplay/android-developer/answer/10964491
- Política de dados do usuário: https://support.google.com/googleplay/android-developer/answer/10144311
- Requisitos de target API: https://support.google.com/googleplay/android-developer/answer/11926878
- AdMob banners: https://developers.google.com/admob/android/banner
- Diretrizes de intersticiais: https://support.google.com/admob/answer/6066980
- One-time products / Play Billing: https://developer.android.com/google/play/billing/one-time-products
