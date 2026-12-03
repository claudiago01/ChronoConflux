#!/bin/sh
# Demostración por consola de las fases 1 a 3 (tablero, combate, guardado)
[ -f out/chronoconflux/app/DemoConsola.class ] || sh compilar.sh
java -cp out chronoconflux.app.DemoConsola
