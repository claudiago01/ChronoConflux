#!/bin/sh
# Compila y ejecuta las 35 pruebas automáticas (sin librerías externas)
set -e
SEP=":"
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) SEP=";" ;; esac
sh compilar.sh
rm -rf out-test
javac --release 11 -encoding UTF-8 -cp out -d out-test test/chronoconflux/*.java
java -cp "out${SEP}out-test" chronoconflux.PruebasChronoConflux
