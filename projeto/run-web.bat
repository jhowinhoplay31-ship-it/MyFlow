@echo off
chcp 65001 >nul
cd /d "%~dp0"
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot"
set "MAVEN_HOME=%~dp0tools\apache-maven-3.9.6"
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo Java 17 nao encontrado.
    pause
    exit /b 1
)

if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo Maven nao encontrado em tools\apache-maven-3.9.6
    echo Execute o projeto pela primeira vez via Cursor ou instale o Maven.
    pause
    exit /b 1
)

echo Compilando e empacotando...
call mvn -q package -DskipTests
if errorlevel 1 (
    echo Erro no build.
    pause
    exit /b 1
)

echo.
echo Servidor: http://localhost:8080/
echo Swagger:  http://localhost:8080/swagger-ui.html
echo.
"%JAVA_HOME%\bin\java.exe" -jar target\gestao-projetos-1.0.0.jar
pause
