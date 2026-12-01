@echo off
chcp 65001 >nul
echo === Live Tap AI: compilar e instalar ===
cd /d "%~dp0"

set GRADLE_CMD=
where gradle >nul 2>&1
if %errorlevel%==0 set GRADLE_CMD=gradle
if "%GRADLE_CMD%"=="" if exist gradlew.bat set GRADLE_CMD=gradlew.bat
if "%GRADLE_CMD%"=="" goto nogradle

call %GRADLE_CMD% assembleDebug
if errorlevel 1 goto fail

set APK=app\build\outputs\apk\debug\app-debug.apk
echo.
echo APK gerado: %APK%

where adb >nul 2>&1
if errorlevel 1 goto noadb
echo Instalando no celular conectado por USB (depuracao USB ativada)...
adb install -r "%APK%"
goto end

:noadb
echo adb nao encontrado. Copie o APK acima para o celular e abra-o para instalar.
goto end

:nogradle
echo Gradle nao encontrado. Abra esta pasta no Android Studio e use Build ^> Build APK(s),
echo ou instale o Gradle 8.10 e rode este arquivo de novo.
goto end

:fail
echo A compilacao falhou. Veja as mensagens acima.

:end
pause
