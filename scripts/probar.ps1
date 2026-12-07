# =====================================================================
#  probar.ps1 - Compila y ejecuta las pruebas automáticas (Windows)
#  Uso:  .\scripts\probar.ps1
#  Código de salida: 0 = todas las pruebas pasaron, 1 = hubo fallos
# =====================================================================
$raiz = Split-Path -Parent $PSScriptRoot

# Mostrar tildes y eñes correctamente en la consola.
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

& (Join-Path $PSScriptRoot 'compilar.ps1')
if ($LASTEXITCODE -ne 0) { exit 1 }

# El classpath incluye la aplicación y las pruebas (separador ";" en Windows).
$classpath = (Join-Path $raiz 'bin\app') + ';' + (Join-Path $raiz 'bin\pruebas')
java '-Dstdout.encoding=UTF-8' -cp $classpath rpg.pruebas.EjecutorDePruebas
exit $LASTEXITCODE
