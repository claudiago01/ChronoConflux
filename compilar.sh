#!/bin/sh
# Compila el juego en la carpeta out/ (requiere JDK 11 o superior)
set -e
rm -rf out
find src -name "*.java" > fuentes.txt
javac --release 11 -encoding UTF-8 -d out @fuentes.txt
rm -f fuentes.txt
echo "Compilación correcta: clases en out/"
