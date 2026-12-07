# ▶️ Guía de ejecución · Patrón Object Pool

## Requisitos
| Herramienta | Versión | Para qué |
|---|---|---|
| ☕ JDK (Java) | 17 o superior (probado con **OpenJDK 26**) | Compilar y ejecutar |
| 🪟 PowerShell **o** 🐧 Bash | Windows PowerShell 5.1+ / Bash 4+ | Ejecutar los scripts |
| 🌐 Microsoft Edge o Google Chrome | Cualquiera reciente | *(Opcional)* regenerar los PNG |

No se necesita Maven, Gradle ni conexión a internet: el proyecto usa solo el JDK.

Comprueba Java con:
```bash
java -version
javac -version
```

## Windows (PowerShell)
```powershell
# Desde la carpeta raíz del proyecto
.\scripts\compilar.ps1           # compila código y pruebas en bin\
.\scripts\ejecutar.ps1           # ejecuta el caso de uso
.\scripts\probar.ps1             # ejecuta las pruebas
.\scripts\generar-imagenes.ps1   # (opcional) SVG -> PNG
```
Si PowerShell bloquea los scripts, ejecútalos así:
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\probar.ps1
```

## Linux / macOS / Git Bash
```bash
chmod +x scripts/*.sh            # solo la primera vez
./scripts/compilar.sh
./scripts/ejecutar.sh
./scripts/probar.sh
```

## Ejecución manual (sin scripts)
```bash
javac -encoding UTF-8 -d bin/app $(find codigo-fuente/src -name "*.java")
java -Dstdout.encoding=UTF-8 -cp bin/app rpg.Principal
```

## Desde VS Code
1. Instala la extensión **Extension Pack for Java**.
2. Abre la carpeta raíz del proyecto.
3. Abre `codigo-fuente/src/rpg/Principal.java` y pulsa **Run** sobre `main`.

## Solución de problemas
| Síntoma | Causa | Solución |
|---|---|---|
| Se ven símbolos raros en lugar de tildes | La consola no usa UTF-8 | Usa los scripts (ya configuran UTF-8) o ejecuta `chcp 65001` |
| `javac no se reconoce…` | Java no está en el PATH | Instala el JDK y agrega su carpeta `bin` al PATH |
| `Could not find or load main class` | No se compiló o el classpath es incorrecto | Ejecuta primero `compilar` |
| Los scripts `.ps1` no se ejecutan | Política de ejecución de PowerShell | Usa `-ExecutionPolicy Bypass` (ver arriba) |
