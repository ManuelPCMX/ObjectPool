# Especificación de caso de uso · Object Pool

## 1. Datos generales
| Campo | Valor |
|---|---|
| Patrón | Object Pool (Reserva de objetos) |
| Temática | Videojuego de rol (RPG) «Reino de Patrones» |
| Caso de uso | Invocar espíritus guardianes del gremio de magos |
| Paquete Java | `rpg.patrones.reserva` |

## 2. Problema
Invocar un espíritu guardián es costoso. Si cada mago invocara uno nuevo en cada combate y lo
destruyera al terminar, el gremio gastaría recursos sin parar y no habría límite de espíritus.

## 3. Solución con el patrón
`ReservaDeEspiritus` mantiene como máximo `capacidadMaxima` espíritus. `adquirir` reutiliza uno
libre o invoca uno nuevo; `devolver` lo limpia y lo deja disponible. Si todos están prestados,
la reserva falla de inmediato con `ReservaAgotadaException`.

## 4. Clases y roles
| Clase | Tipo | Rol en el patrón | Responsabilidad |
|---|---|---|---|
| `ReservaDeEspiritus` | clase | **Reserva (pool)** | Prestar, recibir y reutilizar espíritus sin superar la capacidad |
| `EspirituGuardian` | clase | **Recurso reutilizable** | Proteger a un aliado mientras está prestado |
| `ReservaAgotadaException` | excepción | **Política de agotamiento** | Avisar de que no quedan espíritus |
| `DemostracionReserva` | clase | Cliente | Ejecutar el caso de uso con tres magos |

## 5. Flujo del caso de uso
1. Se crea la reserva con capacidad 2; todavía no se invoca ningún espíritu.
2. Aldric y Morwen adquieren un espíritu cada uno (se invocan #1 y #2) y protegen a sus aliados.
3. Thalia pide un espíritu: la reserva está agotada (`ReservaAgotadaException`; `intentarAdquirir` devuelve vacío).
4. Aldric devuelve el espíritu #1; Thalia lo adquiere y recibe el mismo objeto, sin otro ritual.
5. Morwen devuelve el suyo; una segunda devolución y el uso del espíritu devuelto se rechazan.

## 6. Casos de prueba
| # | Descripción | Resultado esperado |
|---|---|---|
| 1 | Reserva recién creada | 0 creados, 0 prestados, capacidad disponible |
| 2 | Capacidad 0 o negativa | `IllegalArgumentException` |
| 3 | Dos adquisiciones | Dos espíritus distintos |
| 4 | Adquirir con la reserva agotada | `ReservaAgotadaException` |
| 5 | `intentarAdquirir` con la reserva agotada | `Optional` vacío |
| 6 | Adquirir tras una devolución | El mismo objeto devuelto |
| 7 | Devolver un espíritu usado | Estado limpio |
| 8 | Devolver dos veces | `IllegalStateException` |
| 9 | Devolver un espíritu ajeno o nulo | Excepción |
| 10 | Usar un espíritu devuelto | `IllegalStateException` |
| 11 | Adquirir sin invocador | `IllegalArgumentException` |
| 12 | 12 hilos y 3 espíritus | 0 entregas dobles; máximo 3 creados |

## 7. Criterios de aceptación
- [x] Compila sin avisos.
- [x] Todas las pruebas pasan.
- [x] Todo el código está comentado y en español.
- [x] Hay adquisición y devolución con capacidad máxima definida.
- [x] Un recurso nunca se entrega a dos consumidores a la vez.
- [x] La política de agotamiento está definida, demostrada y documentada en el README.
