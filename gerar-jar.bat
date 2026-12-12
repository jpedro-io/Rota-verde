@echo off
REM RotaVerde - gera o jar executavel com o Maven wrapper
REM Detecta o JAVA_HOME sozinho a partir do java que esta no PATH.

cd /d "%~dp0"

if defined JAVA_HOME goto :build
goto :detectar

:detectar
for /f "delims=" %%i in ('where java 2^>nul') do (
    set "JAVA_EXE=%%i"
    goto :calcular
)
echo [erro] Java nao encontrado no PATH.
echo        Instale o JDK 21 ou mais novo e reabra o terminal.
exit /b 1

:calcular
for %%i in ("%JAVA_EXE%") do set "JAVA_BIN=%%~dpi"
for %%i in ("%JAVA_BIN%..") do set "JAVA_HOME=%%~fi"
echo [ok] JAVA_HOME detectado: %JAVA_HOME%

:build
echo.
echo Gerando o jar (na primeira vez o Maven baixa dependencias, pode demorar)...
call mvnw.cmd clean package -DskipTests
if errorlevel 1 goto :falhou

if not exist dist mkdir dist
copy /y "target\rotaverde-1.0.0.jar" "dist\" >nul
echo.
echo [ok] jar atualizado em dist\rotaverde-1.0.0.jar
echo Agora rode:  java -jar dist\rotaverde-1.0.0.jar
exit /b 0

:falhou
echo.
echo [erro] A geracao do jar falhou. Leia a mensagem acima.
echo        Erros comuns:
echo          - "invalid target release": o pom.xml pede uma versao de Java mais nova que a instalada.
echo          - "JAVA_HOME not found": rode este .bat no lugar do mvnw.cmd.
exit /b 1
