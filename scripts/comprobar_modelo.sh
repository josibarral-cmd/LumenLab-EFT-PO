#!/bin/sh
set -e
mkdir -p .pruebas
javac -encoding UTF-8 -d .pruebas src/main/java/cl/duoc/lumenlab/modelo/*.java scripts/PruebaModelo.java
java -cp .pruebas PruebaModelo
