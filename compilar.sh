#!/usr/bin/env bash
# Compila o RotaVerde sem Maven (javac + java) e abre o app
# O JAR em dist/ e usado como biblioteca: ele ja contem o JavaFX e o driver do PostgreSQL

set -e
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR="$DIR/dist/rotaverde-1.0.0.jar"
SAIDA="$DIR/out"

command -v javac >/dev/null 2>&1 || { echo "javac nao encontrado. Instale o JDK 21 (https://adoptium.net)."; exit 1; }
[ -f "$JAR" ] || { echo "JAR nao encontrado em dist/. Rode ./mvnw clean package antes."; exit 1; }

echo "[1/3] compilando fontes..."
rm -rf "$SAIDA" && mkdir -p "$SAIDA"
find "$DIR/src/main/java" -name "*.java" > "$DIR/fontes.txt"
javac -encoding UTF-8 -nowarn -cp "$JAR" -d "$SAIDA" @"$DIR/fontes.txt"

echo "[2/3] copiando recursos (css, imagens, sql)..."
cp -r "$DIR/src/main/resources/." "$SAIDA/"

echo "[3/3] iniciando o RotaVerde..."
exec java -cp "$SAIDA:$JAR" br.edu.ifba.rotaverse.Launcher
