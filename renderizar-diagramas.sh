#!/bin/sh
# Genera los PNG de docs/diagrams/ a partir de docs/plantuml/*.puml.
# Uso: sh renderizar-diagramas.sh ruta/a/plantuml.jar
# (descarga plantuml.jar desde https://plantuml.com/download; los diagramas
#  usan el motor "smetana", por lo que no hace falta instalar Graphviz)
JAR=${1:-plantuml.jar}
java -Djava.awt.headless=true -jar "$JAR" -charset UTF-8 -tpng -o ../diagrams docs/plantuml/*.puml
