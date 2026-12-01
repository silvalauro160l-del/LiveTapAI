# Live Tap AI

Assistente flutuante para lives: temporizador regressivo (5/10/20/30 min), pausa/retomada,
contador de ações **manuais**, janela flutuante, notificação persistente e botão de emergência.

## Como gerar o APK
1. Abra a pasta `LiveTapAI` no Android Studio (Koala 2024.1 ou mais novo, JDK 17).
2. Aguarde o *Gradle Sync* (baixa Gradle 8.10.2 e as dependências; precisa de internet).
3. Menu **Build ▸ Build APK(s)** (ou `./gradlew assembleDebug`).
   - Debug: `app/build/outputs/apk/debug/app-debug.apk`
   - Release (assinado com a chave de debug, para uso pessoal): `./gradlew assembleRelease`
4. Copie o APK para o celular e instale (permita "instalar apps desconhecidos").

## Atalhos de instalação
- **Windows:** dê dois cliques em `instalar.bat` (precisa de JDK 17, Android SDK e Gradle no PATH).
- **Linux/macOS:** `./instalar.sh`
- **Sem instalar nada:** suba a pasta para um repositório no GitHub; a aba *Actions* ▸ *Gerar APK*
  compila na nuvem e entrega o `app-debug.apk` em *Artifacts*.

## Estrutura
app/src/main/java/com/livetapai/app/
- MainActivity.kt, LiveTapApp.kt
- session/SessionManager.kt: estado e temporizador (fonte única da verdade)
- service/SessionService.kt: Foreground Service, parada automática, histórico
- service/NotificationHelper.kt: notificação persistente (Pausar/Retomar, ENCERRAR)
- overlay/OverlayController.kt: janela flutuante via WindowManager + Compose
- data/: preferências e histórico (SharedPreferences, só local)
- ui/: tema, tela principal, conteúdo do overlay

## Segurança
- Nenhum AccessibilityService: o app não consegue tocar, curtir ou interagir com outros apps.
- Nada de rede (sem permissão INTERNET), nenhuma coleta de dados pessoais.
- O serviço só inicia com toque em INICIAR e para por: ENCERRAR (app, overlay ou notificação), fim do tempo.
