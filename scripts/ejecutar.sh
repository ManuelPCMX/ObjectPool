#!/usr/bin/env bash
# =====================================================================
#  ejecutar.sh - Compila y ejecuta el caso de uso del patrón (Linux/macOS/Git Bash)
#  Uso:  ./scripts/ejecutar.sh
# =====================================================================
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
"$RAIZ/scripts/compilar.sh"

java -Dstdout.encoding=UTF-8 -cp "$RAIZ/bin/app" rpg.Principal "$@"
