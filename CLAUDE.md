# Reglas del proyecto «Reino de Patrones — Object Pool»

Este archivo lo lee Claude Code automáticamente. Define las convenciones que
**todos los agentes** del flujo agéntico deben respetar.

## Objetivo
Caso de uso en Java que pone en práctica el patrón **Object Pool**
(Reserva de objetos) dentro de la temática de un **videojuego de rol (RPG)**
original llamado «Reino de Patrones».

Caso de uso actual: **Los espíritus del gremio de magos** (invocar espíritus guardianes del gremio de magos).

## Convenciones obligatorias
1. **Todo en español**: nombres de clases, métodos, variables, comentarios,
   mensajes de consola y documentación. Se permiten el nombre en inglés del
   patrón (Object Pool) y las palabras clave de Java.
2. **Identificadores sin tildes ni ñ** (por ejemplo `obtenerDanio`) para evitar
   problemas de codificación. Los textos (`String`) y comentarios sí llevan tildes.
3. **Cada clase y cada método público lleva Javadoc** explicando qué hace y qué
   rol cumple en el patrón.
4. **Código del patrón** en `codigo-fuente/src/rpg/patrones/reserva/`, con la
   clase `DemostracionReserva` que ejecuta el caso de uso paso a paso desde `rpg.Principal`.
5. **Reglas del patrón**:
   - La reserva (`ReservaDeEspiritus`) tiene **capacidad máxima** fija y es la **única** que crea, asigna y libera espíritus.
   - Un recurso prestado **nunca** se entrega a otro consumidor hasta que se devuelve; los métodos de la reserva son `synchronized`.
   - Política de agotamiento: **fallo inmediato** (`ReservaAgotadaException` en `adquirir`, `Optional` vacío en `intentarAdquirir`).
6. **Pruebas sin dependencias externas** en `pruebas/src/rpg/pruebas/`
   (`PruebasReserva`, registrada en `EjecutorDePruebas`).
7. **Documentación del patrón**:
   - Diagramas UML: `docs/uml/diagrama-clases.svg` y `docs/uml/diagrama-secuencia.svg` (**solo SVG**).
   - Infografía: `docs/infografia_patron.png` (fuente: `docs/fuentes/infografia_patron.svg`).
     Debe tener **íconos e ilustraciones**, no solo texto.
   - Documento: `docs/object-pool.md` y flujo agéntico: `docs/flujo_agentico.md`.
   - Especificación: `docs/flujo_agentico/especificaciones/object-pool.md`.
8. Las imágenes se escriben en **SVG**; solo la infografía y el diagrama del flujo se exportan a PNG con
   `scripts/generar-imagenes.ps1`.

## Comandos
| Acción | Windows (PowerShell) | Linux / macOS / Git Bash |
|---|---|---|
| Compilar | `.\scripts\compilar.ps1` | `./scripts/compilar.sh` |
| Ejecutar | `.\scripts\ejecutar.ps1` | `./scripts/ejecutar.sh` |
| Probar | `.\scripts\probar.ps1` | `./scripts/probar.sh` |
| Imágenes PNG | `.\scripts\generar-imagenes.ps1` | — |

## Definición de «terminado»
- `probar` termina con **0 pruebas fallidas** y el compilador no muestra avisos.
- La demostración se ejecuta sin errores y muestra la adquisición, el agotamiento, la devolución y la reutilización.
- Existen el código, las pruebas, los diagramas, la infografía, la documentación
  y la especificación del patrón, y el `README.md` está actualizado.
