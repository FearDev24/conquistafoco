# Conquista Foco

Aplicativo Android de foco e consciência de uso digital cuja tela inicial combina um timer com um pequeno diorama panorâmico de jardim. Capi se move de forma autônoma; o usuário observa e desliza o jardim horizontalmente.

## Contrato da V1

A V1 funcional está congelada e é local-first: orientação vertical, sem conta ou login, sem moeda virtual, sem streak, sem joystick, sem controle direto da Capi e sem anúncios durante uma sessão de foco. As decisões autoritativas estão em docs/15_ESPECIFICACAO_CONGELADA_V1.md.

## Stack e validação

Kotlin, Jetpack Compose, Room, DataStore e Android Gradle Plugin, com compileSdk/targetSdk 36 e minSdk 26.

Em 07/12/2026, o Gradle Wrapper oficial foi executado com JDK 21.0.11 e Android SDK local:

    .\gradlew.bat --no-daemon test

Resultado: BUILD SUCCESSFUL, 57 tarefas acionáveis executadas. Nenhum local.properties ou configuração específica da máquina foi adicionado ao repositório. A aceitação em emulador/dispositivo continua sendo uma etapa separada.

## Desenvolvimento assistido por IA

Este é um caso individualizado de desenvolvimento assistido por agente para um produto com especificação congelada. O fluxo lê as decisões antes de codificar, implementa uma interação/estado por vez, executa a suíte Gradle e recusa expansão de escopo que contradiga a V1. A evidência é o build/teste Android; não há alegação de publicação na Play Store, teste em aparelho ou credenciais de release.
