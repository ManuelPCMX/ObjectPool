# =====================================================================
#  compilar.ps1 - Compila el código fuente y las pruebas (Windows)
#  Resultado: bin\app (aplicación) y bin\pruebas (pruebas)
#  Uso:  .\scripts\compilar.ps1
# =====================================================================
$ErrorActionPreference = 'Stop'

# Carpeta raíz del proyecto (la carpeta padre de "scripts").
$raiz = Split-Path -Parent $PSScriptRoot
$binApp = Join-Path $raiz 'bin\app'
$binPruebas = Join-Path $raiz 'bin\pruebas'

# 1) Limpiar compilaciones anteriores.
if (Test-Path (Join-Path $raiz 'bin')) { Remove-Item -Recurse -Force (Join-Path $raiz 'bin') }
New-Item -ItemType Directory -Force $binApp, $binPruebas | Out-Null

# 2) Compilar el código fuente.
$fuentes = Get-ChildItem -Recurse -Filter *.java (Join-Path $raiz 'codigo-fuente\src') | ForEach-Object { $_.FullName }
Write-Host "Compilando $($fuentes.Count) archivos de código fuente..."
javac -encoding UTF-8 -Xlint:all -d $binApp $fuentes
if ($LASTEXITCODE -ne 0) { Write-Host 'Error al compilar el código fuente.'; exit 1 }

# 3) Compilar las pruebas (necesitan el código fuente compilado en el classpath).
$pruebas = Get-ChildItem -Recurse -Filter *.java (Join-Path $raiz 'pruebas\src') | ForEach-Object { $_.FullName }
Write-Host "Compilando $($pruebas.Count) archivos de pruebas..."
javac -encoding UTF-8 -Xlint:all -cp $binApp -d $binPruebas $pruebas
if ($LASTEXITCODE -ne 0) { Write-Host 'Error al compilar las pruebas.'; exit 1 }

Write-Host 'Compilación exitosa.'
