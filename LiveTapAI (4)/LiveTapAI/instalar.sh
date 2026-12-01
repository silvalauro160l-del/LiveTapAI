#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
echo "=== Live Tap AI: compilar e instalar ==="
if command -v gradle >/dev/null 2>&1; then G=gradle
elif [ -x ./gradlew ]; then G=./gradlew
else echo "Gradle não encontrado. Use o Android Studio (Build > Build APK) ou instale o Gradle 8.10."; exit 1; fi
$G assembleDebug
APK=app/build/outputs/apk/debug/app-debug.apk
echo "APK gerado: $APK"
if command -v adb >/dev/null 2>&1; then
  echo "Instalando no celular conectado por USB..."
  adb install -r "$APK"
else
  echo "adb não encontrado. Copie o APK para o celular e abra-o para instalar."
fi
