# =====================================================================
#  generar-imagenes.ps1 - Exporta a PNG la infografía y el diagrama del flujo
#  Usa Microsoft Edge o Google Chrome en modo "headless" (sin ventana).
#  Uso:  .\scripts\generar-imagenes.ps1
#  Los diagramas UML (docs\uml\) se entregan solo en SVG.
# =====================================================================
$ErrorActionPreference = 'Stop'
$raiz = Split-Path -Parent $PSScriptRoot

# 1) Buscar un navegador instalado.
$navegadores = @(
    "${env:ProgramFiles(x86)}\Microsoft\Edge\Application\msedge.exe",
    "$env:ProgramFiles\Microsoft\Edge\Application\msedge.exe",
    "$env:ProgramFiles\Google\Chrome\Application\chrome.exe"
)
$navegador = $navegadores | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $navegador) { Write-Host 'No se encontró Edge ni Chrome.'; exit 1 }

# El navegador escribe avisos en stderr que no son errores reales: no detenerse por ellos.
$ErrorActionPreference = 'Continue'

# Perfil temporal para no interferir con el navegador del usuario.
$perfil = Join-Path $env:TEMP 'reino-patrones-perfil'

# 2) Imágenes que se exportan a PNG (origen SVG -> destino PNG).
#    Los diagramas UML de docs\uml\ se entregan SOLO en SVG y no se exportan.
$imagenes = @(
    @{ Svg = 'docs\fuentes\infografia_patron.svg'; Png = 'docs\infografia_patron.png' },
    @{ Svg = 'docs\flujo_agentico\diagrama-flujo-agentico.svg'; Png = 'docs\flujo_agentico\diagrama-flujo-agentico.png' }
)
foreach ($imagen in $imagenes) {
    $svg = Join-Path $raiz $imagen.Svg
    $png = Join-Path $raiz $imagen.Png
    if (-not (Test-Path $svg)) { Write-Host "No existe: $($imagen.Svg)"; continue }

    # Leer ancho y alto declarados en la etiqueta <svg>.
    $contenido = Get-Content $svg -Raw -Encoding UTF8
    $ancho = [regex]::Match($contenido, 'width="(\d+)"').Groups[1].Value
    $alto = [regex]::Match($contenido, 'height="(\d+)"').Groups[1].Value
    $url = ([Uri]$svg).AbsoluteUri

    # Captura de pantalla del SVG con su tamaño exacto (escala 2x para mayor nitidez).
    & $navegador --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=2 `
        "--user-data-dir=$perfil" "--window-size=$ancho,$alto" "--screenshot=$png" $url 2>&1 | Out-Null
    Write-Host "PNG generado: $($imagen.Svg) -> $($imagen.Png)"
}
