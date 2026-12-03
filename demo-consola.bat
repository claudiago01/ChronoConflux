@echo off
cd /d "%~dp0"
rem Demostracion por consola de las fases 1 a 3 (tablero, combate, guardado)
if not exist out\chronoconflux\app\DemoConsola.class call :compilar || exit /b 1
java -Dstdout.encoding=UTF-8 -cp out chronoconflux.app.DemoConsola
exit /b %ERRORLEVEL%
:compilar
if exist out rmdir /s /q out
dir /s /b src\*.java > fuentes.txt
javac --release 11 -encoding UTF-8 -d out @fuentes.txt
set RES=%ERRORLEVEL%
del fuentes.txt
if %RES% neq 0 echo Error de compilacion
exit /b %RES%
