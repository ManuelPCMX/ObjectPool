#!/usr/bin/env bash
# =====================================================================
#  probar.sh - Compila y ejecuta las pruebas automáticas (Linux/macOS/Git Bash)
#  Uso:  ./scripts/probar.sh
#  Código de salida: 0 = todas las pruebas pasaron, 1 = hubo fallos
# =====================================================================
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
"$RAIZ/scripts/compilar.sh"

# Separador del classpath: ";" en Windows (Git Bash), ":" en Linux/macOS.
SEPARADOR=":"
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) SEPARADOR=";" ;; esac

cd "$RAIZ"
java -Dstdout.encoding=UTF-8 -cp "bin/app${SEPARADOR}bin/pruebas" rpg.pruebas.EjecutorDePruebas
