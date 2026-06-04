@echo off
chcp 65001 >nul
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot"
cd /d "%~dp0"
if not exist "target\classes" mkdir "target\classes"
dir /s /b "src\main\java\com\gestao\*.java" > "%TEMP%\gestao-sources.txt"
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d "target\classes" @"%TEMP%\gestao-sources.txt"
if errorlevel 1 (echo Erro na compilacao. & pause & exit /b 1)
"%JAVA_HOME%\bin\java.exe" -cp "target\classes" com.gestao.Main
pause
