@echo off
cd /d "%~dp0"
rem Ejecuta ChronoConflux (compila si hace falta)
if not exist out\chronoconflux\app\Main.class call :compilar || exit /b 1
java -cp out chronoconflux.app.Main
exit /b %ERRORLEVEL%
:compilar
if exist out rmdir /s /q out
dir /s /b src\*.java > fuentes.txt
javac --release 11 -encoding UTF-8 -d out @fuentes.txt
set RES=%ERRORLEVEL%
del fuentes.txt
if %RES% neq 0 echo Error de compilacion
exit /b %RES%
