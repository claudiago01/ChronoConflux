@echo off
cd /d "%~dp0"
rem Compila y ejecuta las 35 pruebas automaticas (sin librerias externas)
call :compilar || exit /b 1
if exist out-test rmdir /s /q out-test
javac --release 11 -encoding UTF-8 -cp out -d out-test test\chronoconflux\*.java || exit /b 1
java -Dstdout.encoding=UTF-8 -cp "out;out-test" chronoconflux.PruebasChronoConflux
exit /b %ERRORLEVEL%
:compilar
if exist out rmdir /s /q out
dir /s /b src\*.java > fuentes.txt
javac --release 11 -encoding UTF-8 -d out @fuentes.txt
set RES=%ERRORLEVEL%
del fuentes.txt
if %RES% neq 0 echo Error de compilacion
exit /b %RES%
