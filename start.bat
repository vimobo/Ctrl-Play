@echo off
echo.
echo ====================================
echo GRUPO CTRL+PLAY - FloraTrack
echo Java 17 + Maven 3.9
echo ====================================
echo.

REM Verificar Java 17 (usa JAVA_HOME si está configurado)
if "%JAVA_HOME%"=="" (
  echo JAVA_HOME no está configurado. Asegúrate de tener Java 17 instalado.
  echo Configurando con rutas estándar...
  REM Intentar detectar Java 17 en rutas comunes
  if exist "C:\Program Files\Java\jdk-17*\bin\java.exe" (
    for /d %%D in ("C:\Program Files\Java\jdk-17*") do set JAVA_HOME=%%D
  )
  if exist "C:\Program Files (x86)\Java\jdk-17*\bin\java.exe" (
    for /d %%D in ("C:\Program Files (x86)\Java\jdk-17*") do set JAVA_HOME=%%D
  )
)
if not "%JAVA_HOME%"=="" (
  set PATH=%JAVA_HOME%\bin;%PATH%
)
echo INFO: Verificando Java...
java -version
echo.

REM Verificar si se pasó argumento para iniciar backend o frontend
if "%1"=="backend" goto start_backend
if "%1"=="frontend" goto start_frontend
if "%1"=="" goto start_both

echo Uso: start.bat [backend^|frontend^|ambos]
echo.
echo Ejemplos:
echo   start.bat backend   - Inicia solo Backend
echo   start.bat frontend  - Inicia solo Frontend
echo   start.bat           - Inicia ambos (en ventanas separadas)
echo.
goto end

:start_both
echo Iniciando Backend en nueva ventana...
start "FloraTrack Backend" cmd /k "call %~dp0start.bat backend"
echo.
timeout /t 3 /nobreak
echo Iniciando Frontend en nueva ventana...
start "FloraTrack Frontend" cmd /k "call %~dp0start.bat frontend"
echo.
echo Abra http://localhost:4200 en su navegador
goto end

:start_backend
echo 🌿 FloraTrack - Iniciando Backend...
echo Directorio: %cd%
echo.
cd /d "%~dp0backend"
echo.
echo Compilando y ejecutando Spring Boot %28Java 17%29...
echo Backend disponible en: http://localhost:8080
echo Consola H2 en: http://localhost:8080/h2-console
echo.
mvn spring-boot:run
goto end

:start_frontend
echo 🌿 FloraTrack - Iniciando Frontend...
echo Directorio: %cd%
echo.
cd /d "%~dp0frontend"
echo.
if not exist "node_modules" (
    echo Instalando dependencias...
    call npm install
    echo.
)
echo Iniciando servidor Angular...
echo Frontend disponible en: http://localhost:4200
echo.
call ng serve --open
goto end

:end
