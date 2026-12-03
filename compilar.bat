@echo off
cd /d "%~dp0"
rem Compila el juego en la carpeta out\ (requiere JDK 11 o superior)
call :compilar || exit /b 1
echo Compilacion correcta: clases en out\
exit /b 0
:compilar
if exist out rmdir /s /q out
dir /s /b src\*.java > fuentes.txt
javac --release 11 -encoding UTF-8 -d out @fuentes.txt
set RES=%ERRORLEVEL%
del fuentes.txt
if %RES% neq 0 echo Error de compilacion
exit /b %RES%
