#!/bin/sh
# Ejecuta ChronoConflux (compila si hace falta)
[ -f out/chronoconflux/app/Main.class ] || sh compilar.sh
java -cp out chronoconflux.app.Main
