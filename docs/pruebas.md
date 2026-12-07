# 🧪 Pruebas · Patrón Object Pool

## Estrategia
- **Pruebas unitarias automáticas** escritas en Java puro.
- Se usa un **mini marco de pruebas propio** ([Verificador.java](../pruebas/src/rpg/pruebas/Verificador.java))
  para no depender de JUnit ni de descargas: el proyecto se prueba solo con el JDK.
- Verifican la **propiedad esencial del patrón**: capacidad máxima, uso exclusivo de cada recurso,
  reutilización del mismo objeto y política de agotamiento.
- Incluyen una **prueba de concurrencia** con 12 hilos y 6 000 intentos de adquisición que detecta
  si un espíritu se entrega a dos consumidores a la vez.
- [EjecutorDePruebas.java](../pruebas/src/rpg/pruebas/EjecutorDePruebas.java) termina con
  código de salida `0` si todo pasa y `1` si algo falla (útil para integración continua).

## Cómo ejecutarlas
```powershell
.\scripts\probar.ps1      # Windows
./scripts/probar.sh       # Linux / macOS / Git Bash
```

## Casos de prueba ([PruebasReserva.java](../pruebas/src/rpg/pruebas/PruebasReserva.java))
| # | Prueba | Qué demuestra |
|---|---|---|
| 1 | La reserva empieza vacía | Creación bajo demanda: 0 creados, capacidad disponible completa |
| 2 | La capacidad máxima debe ser mayor que cero | Validación del constructor |
| 3 | `adquirir` entrega espíritus distintos | Nunca el mismo recurso a dos consumidores |
| 4 | Reserva agotada con `adquirir` | `ReservaAgotadaException`; no se crea de más |
| 5 | Reserva agotada con `intentarAdquirir` | `Optional` vacío, sin excepción |
| 6 | Un espíritu devuelto se reutiliza | Mismo objeto, `vecesPrestado` = 2, sin invocar otro |
| 7 | Al devolverlo se limpia el estado | Sin invocador y sin escudos |
| 8 | No se puede devolver dos veces | `IllegalStateException` |
| 9 | No se acepta un espíritu ajeno ni nulo | `IllegalStateException` / `IllegalArgumentException` |
| 10 | Un espíritu devuelto no se puede seguir usando | `proteger` lanza `IllegalStateException` |
| 11 | `adquirir` exige el nombre del invocador | `IllegalArgumentException`; no se crea nada |
| 12 | 12 hilos compiten por 3 espíritus | 0 entregas dobles; como máximo 3 creados |

## Último resultado
Ejecutado el 06/12/2026 con OpenJDK 26 en Windows 11:
```text
PRUEBAS AUTOMÁTICAS - PATRÓN OBJECT POOL

== Object Pool - ReservaDeEspiritus ==
  [OK]    la reserva empieza vacía: los espíritus se invocan bajo demanda
  [OK]    la capacidad máxima debe ser mayor que cero
  [OK]    adquirir entrega espíritus distintos a consumidores distintos
  [OK]    reserva agotada: adquirir lanza ReservaAgotadaException y no crea de más
  [OK]    reserva agotada: intentarAdquirir devuelve vacío sin excepción
  [OK]    un espíritu devuelto se reutiliza: mismo objeto y sin invocar otro
  [OK]    al devolverlo se limpia el estado del espíritu
  [OK]    no se puede devolver dos veces el mismo espíritu
  [OK]    no se acepta un espíritu de otra reserva ni un valor nulo
  [OK]    un espíritu devuelto no se puede seguir usando
  [OK]    adquirir exige el nombre del invocador
  [OK]    12 hilos compiten por 3 espíritus: nunca se comparte uno ni se supera la capacidad

------------------------------------------------------------
Pruebas superadas: 12
Pruebas fallidas:  0
RESULTADO: TODAS LAS PRUEBAS PASARON
------------------------------------------------------------
```
Además, el código compila con `javac -Xlint:all` **sin ningún aviso**.
