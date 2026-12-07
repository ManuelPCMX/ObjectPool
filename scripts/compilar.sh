#!/usr/bin/env bash
# =====================================================================
#  compilar.sh - Compila el código fuente y las pruebas (Linux/macOS/Git Bash)
#  Resultado: bin/app (aplicación) y bin/pruebas (pruebas)
#  Uso:  ./scripts/compilar.sh
# =====================================================================
set -euo pipefail

# Carpeta raíz del proyecto (la carpeta padre de "scripts").
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
cd "$RAIZ"

# 1) Limpiar compilaciones anteriores.
rm -rf bin
mkdir -p bin/app bin/pruebas

# Archivos temporales con la lista de .java a compilar (se borran al terminar).
FUENTES="$(mktemp)"
PRUEBAS="$(mktemp)"
trap 'rm -f "$FUENTES" "$PRUEBAS"' EXIT

# 2) Compilar el código fuente.
find codigo-fuente/src -name "*.java" > "$FUENTES"
echo "Compilando $(wc -l < "$FUENTES") archivos de código fuente..."
javac -encoding UTF-8 -Xlint:all -d bin/app "@$FUENTES"

# 3) Compilar las pruebas con el código fuente en el classpath.
find pruebas/src -name "*.java" > "$PRUEBAS"
echo "Compilando $(wc -l < "$PRUEBAS") archivos de pruebas..."
javac -encoding UTF-8 -Xlint:all -cp bin/app -d bin/pruebas "@$PRUEBAS"

echo "Compilación exitosa."
