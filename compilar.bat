@echo off
REM Compila o RotaVerde sem Maven (javac + java) e abre o app.
REM O JAR em dist\ e usado como biblioteca: ja contem JavaFX e o driver do PostgreSQL.

setlocal
set JAR=%~dp0dist\rotaverde-1.0.0.jar
set SAIDA=%~dp0out

where javac >nul 2>&1
if errorlevel 1 (
  echo javac nao encontrado. Instale o JDK 21 em https://adoptium.net
  pause
  exit /b 1
)
if not exist "%JAR%" (
  echo JAR nao encontrado em dist\. Rode mvnw.cmd clean package antes.
  pause
  exit /b 1
)

echo [1/3] compilando fontes...
if exist "%SAIDA%" rmdir /s /q "%SAIDA%"
mkdir "%SAIDA%"
dir /s /b "%~dp0src\main\java\*.java" > "%~dp0fontes.txt"
javac -encoding UTF-8 -nowarn -cp "%JAR%" -d "%SAIDA%" @"%~dp0fontes.txt"
if errorlevel 1 (
  echo.
  echo Erros de compilacao acima.
  pause
  exit /b 1
)

echo [2/3] copiando recursos...
xcopy "%~dp0src\main\resources" "%SAIDA%" /E /I /Y >nul

echo [3/3] iniciando o RotaVerde...
java -cp "%SAIDA%;%JAR%" br.edu.ifba.rotaverse.Launcher
if errorlevel 1 pause
