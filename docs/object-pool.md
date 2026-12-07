# 👻 Object Pool — Los espíritus del gremio de magos

> **Definición:** Un **Object Pool** mantiene un conjunto de objetos **costosos de crear** listos para usarse. En lugar de crear y destruir, los consumidores **adquieren** un objeto de la reserva, lo usan **en exclusiva** y lo **devuelven** para que otro lo reutilice. La reserva tiene una **capacidad máxima** y define qué ocurre cuando se agota.

![Infografía Object Pool](infografia_patron.png)

## 1. Caso de uso en el RPG
| | |
|---|---|
| **Problema** | Un espíritu guardián protege a los aliados en combate, pero invocarlo exige un ritual largo y caro. Si cada mago invocara uno nuevo en cada combate y lo destruyera al terminar, el gremio gastaría recursos sin parar y no habría límite de espíritus sueltos por el reino. |
| **Solución** | El gremio tiene una `ReservaDeEspiritus` con capacidad máxima. Los magos llaman a `adquirir`, usan el espíritu en exclusiva y llaman a `devolver`. La reserva reutiliza los espíritus devueltos y, si no queda ninguno, lanza `ReservaAgotadaException`. |

## 2. Estructura UML
### Diagrama de clases
![Diagrama de clases Object Pool](uml/diagrama-clases.svg)

### Diagrama de secuencia
![Diagrama de secuencia Object Pool](uml/diagrama-secuencia.svg)

## 3. Participantes
| Clase | Rol | Archivo |
|---|---|---|
| `ReservaDeEspiritus` (`adquirir`, `intentarAdquirir`, `devolver`; capacidad máxima) | **Reserva (pool)** | [ReservaDeEspiritus.java](../codigo-fuente/src/rpg/patrones/reserva/ReservaDeEspiritus.java) |
| `EspirituGuardian` (solo la reserva lo crea, asigna y libera) | **Recurso reutilizable** | [EspirituGuardian.java](../codigo-fuente/src/rpg/patrones/reserva/EspirituGuardian.java) |
| `ReservaAgotadaException` | **Política de agotamiento** | [ReservaAgotadaException.java](../codigo-fuente/src/rpg/patrones/reserva/ReservaAgotadaException.java) |
| `DemostracionReserva` (los magos Aldric, Morwen y Thalia) | Cliente / consumidores | [DemostracionReserva.java](../codigo-fuente/src/rpg/patrones/reserva/DemostracionReserva.java) |

## 4. Código clave
```java
public synchronized EspirituGuardian adquirir(String invocador) {
    EspirituGuardian espiritu = libres.pollFirst();   // 1.º reutilizar
    if (espiritu == null) {
        if (creados == capacidadMaxima) {             // 3.º agotada
            throw new ReservaAgotadaException(invocador.trim(), capacidadMaxima);
        }
        creados++;                                    // 2.º crear (costoso)
        espiritu = new EspirituGuardian(creados);
    }
    espiritu.asignarA(invocador.trim());
    prestados.add(espiritu);
    return espiritu;
}

public synchronized void devolver(EspirituGuardian espiritu) {
    if (!prestados.remove(espiritu)) {
        throw new IllegalStateException("… no está prestado por esta reserva …");
    }
    espiritu.liberar();
    libres.addLast(espiritu);
}
```

**¿Por qué dos colecciones?** `libres` guarda los espíritus listos para reutilizar y `prestados` los que tiene algún mago. Un espíritu está siempre en una de las dos, nunca en ambas: así es imposible prestarlo dos veces y se puede detectar una devolución repetida o ajena. `prestados` compara por **identidad** (`IdentityHashMap`), porque lo que importa es que sea *ese* objeto.

## 5. Salida de la demostración (resumen)
```text
Adquisición (uso exclusivo)
 [1] Aldric adquiere  -> Espíritu #1 (ritual de invocación: es nuevo)
 [2] Morwen adquiere  -> Espíritu #2 (ritual de invocación: es nuevo)
Agotamiento (política: fallo inmediato, sin esperar ni crecer)
 [3] Thalia adquiere  -> rechazada: Reserva agotada: los 2 espíritus están en uso. …
Devolución y reutilización
 [5] Aldric devuelve  -> Espíritu #1 (libre) | capacidad 2 | invocados 2 | prestados 1 | disponibles 1
 [6] Thalia adquiere  -> Espíritu #1 (reutilizado, sin ritual)
 * ¿Es el mismo objeto que usó Aldric? SÍ  |  veces prestado: 2
```

## 6. Pruebas ([PruebasReserva.java](../pruebas/src/rpg/pruebas/PruebasReserva.java))
- ✅ La reserva empieza vacía y respeta la **capacidad máxima**.
- ✅ `adquirir` entrega espíritus **distintos** a consumidores distintos.
- ✅ **Agotamiento**: `adquirir` lanza `ReservaAgotadaException` e `intentarAdquirir` devuelve vacío; no se crea de más.
- ✅ **Reutilización**: el espíritu devuelto es el mismo objeto que se vuelve a prestar, con el estado limpio.
- ✅ Se rechazan la doble devolución, los espíritus de otra reserva y el uso tras devolver.
- ✅ **12 hilos** compiten por 3 espíritus: nunca se comparte uno ni se supera la capacidad.

## 7. Ventajas y limitaciones
| 👍 Ventajas | 👎 Limitaciones |
|---|---|
| Ahorra el costo de crear y destruir objetos caros una y otra vez | El consumidor debe acordarse de devolver el recurso; si no, la reserva se agota |
| Limita cuántos recursos existen a la vez (capacidad máxima) | Hay que limpiar bien el estado al devolver, o un consumidor verá datos de otro |
| Reduce el trabajo del recolector de basura | Hay que decidir y documentar qué pasa cuando se agota |
| Hace el rendimiento más predecible | Con hilos exige sincronización; para objetos baratos no compensa |

## 8. Relación con otros patrones y principios
- **Singleton:** normalmente hay una sola reserva compartida por recurso (aquí, la del gremio).
- **Factory Method:** la reserva puede delegar en una fábrica la creación de los recursos nuevos.
- **Flyweight:** también reutiliza objetos, pero los **comparte** entre muchos clientes a la vez; la reserva los presta **en exclusiva**.
- **Lazy Initialization:** esta reserva crea los espíritus bajo demanda, no todos al empezar.
- Ejemplos reales: reservas de conexiones a bases de datos, reservas de hilos (`ExecutorService`) y reservas de proyectiles o partículas en videojuegos.
