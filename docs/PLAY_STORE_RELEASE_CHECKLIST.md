# Checklist de release — Google Play

Atualizado em 01/09/2026.

## Automatizado no projeto

- Target SDK 36 e minSdk 26.
- App Bundle gerado por `bundleRelease`.
- UMP 4.0.0 solicita/atualiza consentimento antes de inicializar o Mobile Ads SDK.
- Usuários premium e builds release sem credenciais reais nunca solicitam anúncios.
- IDs de teste ficam restritos ao build debug; IDs release vêm de propriedades Gradle locais/CI.
- Backup do banco e DataStore desativado; tráfego HTTP em claro bloqueado.
- Ícone adaptativo com foreground na área segura.

## Bloqueios antes de enviar à produção

1. Criar o app e o banner no AdMob e configurar no ambiente de assinatura/CI:
   - `ADMOB_APP_ID=ca-app-pub-...~...`
   - `ADMOB_BANNER_ID=ca-app-pub-.../...`
2. Criar as mensagens regulatórias no painel **Privacidade e mensagens** do AdMob. O SDK não inventa o texto do consentimento: ele exibe a mensagem publicada no painel.
3. Hospedar uma política de privacidade pública e informar sua URL no Play Console e no app.
4. Preencher **Segurança dos dados** conforme o comportamento final dos SDKs Google Mobile Ads e Play Billing.
5. Criar o produto único `premium_lifetime` no Play Console e ativá-lo.
6. Configurar chave de upload/Play App Signing e assinar o AAB de produção.
7. Incrementar `versionCode` e definir um `versionName` de lançamento.
8. Executar teste fechado com contas licenciadas: compra, restauração, consentimento, revogação e anúncios.

## Comandos de validação

```powershell
.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest
.\gradlew.bat bundleRelease
```

O AAB local fica em `app/build/outputs/bundle/release/app-release.aab`. Sem as propriedades acima, ele é deliberadamente compilado com anúncios desativados.

## Referências oficiais

- UMP Android: https://developers.google.com/admob/android/privacy
- IDs de teste: https://developers.google.com/admob/android/test-ads
- Segurança dos dados: https://support.google.com/googleplay/android-developer/answer/10787469
- Requisitos de target API: https://developer.android.com/google/play/requirements/target-sdk
