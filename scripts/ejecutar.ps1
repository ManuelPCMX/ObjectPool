# =====================================================================
#  ejecutar.ps1 - Compila y ejecuta el caso de uso del patrón (Windows)
#  Uso:  .\scripts\ejecutar.ps1
# =====================================================================
$raiz = Split-Path -Parent $PSScriptRoot

# Mostrar tildes y eñes correctamente en la consola.
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

& (Join-Path $PSScriptRoot 'compilar.ps1')
if ($LASTEXITCODE -ne 0) { exit 1 }

java '-Dstdout.encoding=UTF-8' -cp (Join-Path $raiz 'bin\app') rpg.Principal @args
exit $LASTEXITCODE
