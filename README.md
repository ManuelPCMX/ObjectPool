# 👻 Patrón Object Pool · Reino de Patrones

### Reserva de objetos — Los espíritus del gremio de magos

> Proyecto de **Ingeniería de Software** que implementa en Java el patrón
> **Object Pool** (reserva de objetos) mediante un caso de uso de **«Reino de
> Patrones»**, un videojuego de rol (RPG) original. Invocar un espíritu guardián
> es costoso, así que el gremio de magos mantiene una **reserva con capacidad
> máxima**: los magos **adquieren** un espíritu, lo usan en exclusiva y lo
> **devuelven** para que otro lo **reutilice**. Si la reserva se agota, falla de
> inmediato con `ReservaAgotadaException`.
> El proyecto incluye un **flujo agéntico** de 5 agentes de IA y la validación
> humana del equipo.

☕ Java 17+ (probado con OpenJDK 26) · 🧪 12 pruebas, 0 fallidas · 📐 2 diagramas UML (SVG) · 🖼️ 1 infografía · 🤖 5 agentes · 🇪🇸 100 % en español

![Infografía del patrón Object Pool](docs/infografia_patron.png)

---

## 📑 Contenido
1. [Problema y caso de uso](#-problema-y-caso-de-uso)
2. [Patrón aplicado](#-patrón-aplicado)
3. [Política de agotamiento y reglas de la reserva](#-política-de-agotamiento-y-reglas-de-la-reserva)
4. [Estructura de carpetas](#-estructura-de-carpetas)
5. [Requisitos](#-requisitos)
6. [Instrucciones para ejecutar](#-instrucciones-para-ejecutar)
7. [Diagramas UML](#-diagramas-uml)
8. [Pruebas](#-pruebas)
9. [Flujo agéntico](#-flujo-agéntico)
10. [Documentación](#-documentación)
11. [Cumplimiento de la tarea](#-cumplimiento-de-la-tarea)
12. [Tecnologías y referencias](#-tecnologías-y-referencias)

---

## 🎮 Problema y caso de uso

| | |
|---|---|
| **Problema** | Un espíritu guardián protege a los aliados en combate, pero invocarlo exige un ritual largo y caro. Si cada mago invocara uno nuevo en cada combate y lo destruyera al terminar, el gremio gastaría recursos sin parar y no habría límite de espíritus sueltos por el reino. |
| **Caso de uso** | **Invocar espíritus guardianes del gremio de magos.** Los magos Aldric, Morwen y Thalia piden espíritus a la reserva del gremio (capacidad 2), los usan para proteger a sus aliados y los devuelven al terminar para que otro mago los reutilice. |
| **Actor** | Los magos del gremio, que son los consumidores del recurso (representados por la clase cliente `DemostracionReserva`). |
| **Variantes** | **Adquisición** de un espíritu nuevo, **agotamiento** de la reserva (con excepción o con `Optional` vacío), **devolución**, **reutilización** del mismo objeto y **rechazo** de una doble devolución o del uso de un espíritu ya devuelto. |

---

## 💡 Patrón aplicado

> Un **Object Pool** mantiene un conjunto de objetos **costosos de crear** listos para usarse. En lugar de crear y destruir, los consumidores **adquieren** un objeto de la reserva, lo usan **en exclusiva** y lo **devuelven** para que otro lo reutilice. La reserva tiene una **capacidad máxima** y define qué ocurre cuando se agota.

| Rol del patrón | Clase | Archivo |
|---|---|---|
| **Reserva (pool)** | `ReservaDeEspiritus` (`adquirir`, `intentarAdquirir`, `devolver`; capacidad máxima) | [ReservaDeEspiritus.java](codigo-fuente/src/rpg/patrones/reserva/ReservaDeEspiritus.java) |
| **Recurso reutilizable** | `EspirituGuardian` (solo la reserva lo crea, asigna y libera) | [EspirituGuardian.java](codigo-fuente/src/rpg/patrones/reserva/EspirituGuardian.java) |
| **Política de agotamiento** | `ReservaAgotadaException` | [ReservaAgotadaException.java](codigo-fuente/src/rpg/patrones/reserva/ReservaAgotadaException.java) |
| Cliente / consumidores | `DemostracionReserva` (los magos Aldric, Morwen y Thalia) | [DemostracionReserva.java](codigo-fuente/src/rpg/patrones/reserva/DemostracionReserva.java) |

**Adquisición con capacidad máxima (reutilizar → crear → agotada):**
```java
public synchronized EspirituGuardian adquirir(String invocador) {
    EspirituGuardian espiritu = libres.pollFirst();   // 1.º reutilizar uno libre
    if (espiritu == null) {
        if (creados == capacidadMaxima) {             // 3.º reserva agotada
            throw new ReservaAgotadaException(invocador.trim(), capacidadMaxima);
        }
        creados++;                                    // 2.º invocar uno nuevo (costoso)
        espiritu = new EspirituGuardian(creados);
    }
    espiritu.asignarA(invocador.trim());
    prestados.add(espiritu);                          // sale de «libres»: uso exclusivo
    return espiritu;
}
```

**Devolución: se limpia el estado y queda disponible:**
```java
public synchronized void devolver(EspirituGuardian espiritu) {
    if (!prestados.remove(espiritu)) {                // no es de esta reserva o ya se devolvió
        throw new IllegalStateException(espiritu.obtenerNombre()
                + " no está prestado por esta reserva (ya fue devuelto o pertenece a otra).");
    }
    espiritu.liberar();                               // el siguiente mago lo recibe «como nuevo»
    libres.addLast(espiritu);
}
```

**El consumidor adquiere, usa y devuelve:**
```java
ReservaDeEspiritus reserva = new ReservaDeEspiritus(2);
EspirituGuardian espiritu = reserva.adquirir("Aldric");
espiritu.proteger("Sir Arturo");
reserva.devolver(espiritu);
```

---

## ⛔ Política de agotamiento y reglas de la reserva

### Política de agotamiento: fallo inmediato

Cuando los `capacidadMaxima` espíritus están prestados, la reserva **falla de
inmediato**: **no espera** a que alguien devuelva uno y **no crea** espíritus
por encima de la capacidad.

| Método | Qué hace cuando la reserva está agotada | Para quién |
|---|---|---|
| `adquirir(invocador)` | Lanza `ReservaAgotadaException` (no comprobada) con el mensaje «Reserva agotada: los N espíritus están en uso. X debe esperar a que alguien devuelva uno.» | Quien considera el agotamiento un error |
| `intentarAdquirir(invocador)` | Devuelve `Optional.empty()`, sin excepción | Quien prefiere preguntar y decidir (reintentar más tarde, usar otra táctica…) |

**¿Por qué esta política?** En un combate por turnos el mago no puede quedarse
bloqueado esperando: es mejor saber al instante que no hay espíritus y elegir
otra acción. Otras políticas posibles, que este proyecto **no** usa, son
*bloquear* hasta que se devuelva un recurso (habitual en reservas de conexiones)
o *crecer* creando recursos extra (que elimina el límite).

En la demostración, con capacidad 2, el tercer mago (Thalia) recibe la
excepción; después de que Aldric devuelve su espíritu, Thalia lo adquiere y
recibe **el mismo objeto**.

### Otras reglas de la reserva

| Regla | Cómo se cumple |
|---|---|
| **Capacidad máxima definida** | Se fija en el constructor (`new ReservaDeEspiritus(2)`); debe ser mayor que cero |
| **Creación bajo demanda** | La reserva empieza vacía; un espíritu se invoca la primera vez que hace falta |
| **Nunca el mismo recurso a dos consumidores** | Al prestarse, el espíritu sale de `libres` y entra en `prestados`; todos los métodos son `synchronized`, así que se cumple también con varios hilos (prueba con 12 hilos) |
| **Devolución controlada** | Solo se aceptan espíritus prestados por **esta** reserva; una doble devolución lanza `IllegalStateException` |
| **Estado limpio** | `liberar()` borra el invocador y los escudos antes de volver a prestarlo |
| **Uso después de devolver** | `proteger()` lanza `IllegalStateException` si el espíritu ya está en la reserva |
| **Solo la reserva crea recursos** | El constructor de `EspirituGuardian` es visible solo en el paquete |

---

## 📁 Estructura de carpetas

```text
📦 ObjectPool/
│
├── 📘 README.md                          ← este documento
├── 📏 CLAUDE.md                          ← reglas comunes para los agentes de IA
├── 🙈 .gitignore / .gitattributes
│
├── 🤖 .claude/                           ← implementación del flujo agéntico
│   ├── agents/                           ← los 5 agentes especializados
│   │   ├── analista-de-patrones.md
│   │   ├── desarrollador-java.md
│   │   ├── probador-java.md
│   │   ├── documentador-tecnico.md
│   │   └── revisor-de-calidad.md
│   └── commands/
│       └── construir-caso-de-uso.md      ← orquestador: /construir-caso-de-uso
│
├── ☕ codigo-fuente/                      ← CÓDIGO JAVA
│   └── src/rpg/
│       ├── Principal.java                ← punto de entrada (main)
│       ├── utilidades/
│       │   └── Consola.java              ← formato de la salida por consola
│       └── patrones/reserva/           ← CLASES DEL PATRÓN
│           ├── EspirituGuardian.java         ← «Recurso reutilizable»
│           ├── ReservaDeEspiritus.java       ← «Reserva»: adquirir, devolver y capacidad máxima
│           ├── ReservaAgotadaException.java  ← política de agotamiento
│           ├── DemostracionReserva.java      ← «Cliente»: ejecuta el caso de uso
│
├── 🧪 pruebas/                           ← PRUEBAS AUTOMÁTICAS
│   └── src/rpg/pruebas/
│       ├── Verificador.java                  ← mini marco de pruebas (sin dependencias)
│       ├── PruebasReserva.java               ← pruebas del patrón
│       └── EjecutorDePruebas.java            ← ejecuta las pruebas
│
├── 📚 docs/                              ← DOCUMENTACIÓN Y ENTREGABLES
│   ├── flujo_agentico.md                 ← flujo de trabajo asistido (entregable 4)
│   ├── infografia_patron.png             ← infografía del patrón (entregable 6)
│   ├── uml/                              ← diagramas UML, solo SVG (entregable 5)
│   │   ├── diagrama-clases.svg
│   │   └── diagrama-secuencia.svg
│   ├── README.md                         ← índice de la documentación
│   ├── object-pool.md                    ← el patrón explicado a fondo
│   ├── diagramas-uml.md                  ← notación de los diagramas
│   ├── guia-de-ejecucion.md              ← requisitos y solución de problemas
│   ├── pruebas.md                        ← estrategia y resultados
│   ├── fuentes/
│   │   └── infografia_patron.svg         ← fuente editable de la infografía
│   └── flujo_agentico/                   ← material de apoyo del flujo agéntico
│       ├── bitacora.md                   ← registro de ejecuciones y correcciones
│       ├── diagrama-flujo-agentico.svg / .png
│       ├── especificaciones/object-pool.md
│       └── plantillas/especificacion-caso-de-uso.md
│
└── ⚙️ scripts/                            ← AUTOMATIZACIÓN
    ├── compilar.ps1 / compilar.sh
    ├── ejecutar.ps1 / ejecutar.sh
    ├── probar.ps1   / probar.sh
    └── generar-imagenes.ps1              ← exporta la infografía SVG a PNG
```

> La carpeta `bin/` se crea al compilar y no se sube al repositorio.

---

## 🧰 Requisitos

- **JDK 17 o superior** (probado con OpenJDK 26). `java -version` y `javac -version` deben funcionar.
- No se necesita Maven, Gradle, ninguna librería externa ni conexión a internet.
- Opcional: PowerShell (Windows) o Bash (Linux, macOS o Git Bash) para los scripts.

---

## 🚀 Instrucciones para ejecutar

Desde la carpeta raíz del proyecto:

**Windows (PowerShell)**
```powershell
.\scripts\ejecutar.ps1     # compila y ejecuta el caso de uso
.\scripts\probar.ps1       # compila y ejecuta las pruebas
```

**Linux / macOS / Git Bash**
```bash
./scripts/ejecutar.sh
./scripts/probar.sh
```

**Manual (sin scripts)**
```bash
javac -encoding UTF-8 -d bin/app $(find codigo-fuente/src -name "*.java")
java -Dstdout.encoding=UTF-8 -cp bin/app rpg.Principal
```

Si PowerShell bloquea los scripts: `powershell -ExecutionPolicy Bypass -File .\scripts\ejecutar.ps1`.
Más detalles en la [guía de ejecución](docs/guia-de-ejecucion.md).

### Salida del programa

La demostración muestra, con una reserva de capacidad 2, la **adquisición**, la **política de
agotamiento**, la **devolución** y la **reutilización** de un espíritu.

```text
======================================================================
  PATRÓN OBJECT POOL  -  LOS ESPÍRITUS DEL GREMIO DE MAGOS
======================================================================

  La reserva del gremio
----------------------------------------------------------------------
   * Se crea con capacidad máxima 2. Todavía no se invoca ningún espíritu.
   * Estado: capacidad 2 | invocados 0 | prestados 0 | disponibles 2

  Adquisición (uso exclusivo)
----------------------------------------------------------------------
   [1] Aldric adquiere  -> Espíritu #1 (ritual de invocación: es nuevo)
   * Espíritu #1 (invocado por Aldric) protege a Sir Arturo [escudos activos: 1]
   [2] Morwen adquiere  -> Espíritu #2 (ritual de invocación: es nuevo)
   * Espíritu #2 (invocado por Morwen) protege a Lyra [escudos activos: 1]
   * ¿Aldric y Morwen tienen espíritus distintos? SÍ
   * Estado: capacidad 2 | invocados 2 | prestados 2 | disponibles 0

  Agotamiento (política: fallo inmediato, sin esperar ni crecer)
----------------------------------------------------------------------
   [3] Thalia adquiere  -> rechazada: Reserva agotada: los 2 espíritus están en uso. Thalia debe esperar a que alguien devuelva uno.
   [4] Thalia usa intentarAdquirir() -> vacío (sin excepción)
   * Estado: capacidad 2 | invocados 2 | prestados 2 | disponibles 0

  Devolución y reutilización
----------------------------------------------------------------------
   [5] Aldric devuelve  -> Espíritu #1 (libre) | capacidad 2 | invocados 2 | prestados 1 | disponibles 1
   [6] Thalia adquiere  -> Espíritu #1 (reutilizado, sin ritual)
   * Espíritu #1 (invocado por Thalia) protege a Kael [escudos activos: 1]
   * ¿Es el mismo objeto que usó Aldric? SÍ  |  veces prestado: 2
   * Espíritus invocados en total: 2 (se atendieron 3 préstamos con 2 rituales)

  Protecciones de la reserva
----------------------------------------------------------------------
   [7] Morwen devuelve  -> Espíritu #2 (libre)
   [8] Morwen devuelve otra vez -> rechazada: Espíritu #2 no está prestado por esta reserva (ya fue devuelto o pertenece a otra).
   [9] Morwen usa el espíritu devuelto -> rechazada: Espíritu #2 está en la reserva: adquiérelo antes de usarlo.
   * Estado final: capacidad 2 | invocados 2 | prestados 1 | disponibles 1

Fin de la aventura. ¡Gracias por jugar en el Reino de Patrones!
```

---

## 📐 Diagramas UML

Se entregan **únicamente en formato SVG** dentro de [`docs/uml/`](docs/uml/).

| Diagrama de clases (roles del patrón) | Diagrama de secuencia (caso de uso) |
|:-:|:-:|
| [<img src="docs/uml/diagrama-clases.svg" width="420">](docs/uml/diagrama-clases.svg) | [<img src="docs/uml/diagrama-secuencia.svg" width="420">](docs/uml/diagrama-secuencia.svg) |

Notación explicada en [docs/diagramas-uml.md](docs/diagramas-uml.md).

---

## 🧪 Pruebas

**12 pruebas superadas · 0 fallidas** · compilación con `javac -Xlint:all` sin avisos.

- ✅ La reserva empieza vacía y respeta la **capacidad máxima**.
- ✅ `adquirir` entrega espíritus **distintos** a consumidores distintos.
- ✅ **Agotamiento**: `adquirir` lanza `ReservaAgotadaException` e `intentarAdquirir` devuelve vacío; no se crea de más.
- ✅ **Reutilización**: el espíritu devuelto es el mismo objeto que se vuelve a prestar, con el estado limpio.
- ✅ Se rechazan la doble devolución, los espíritus de otra reserva y el uso tras devolver.
- ✅ **12 hilos** compiten por 3 espíritus: nunca se comparte uno ni se supera la capacidad.

Detalle y resultado completo en [docs/pruebas.md](docs/pruebas.md).

---

## 🤖 Flujo agéntico

El proyecto incluye un **flujo agéntico para Claude Code**: un orquestador
(`/construir-caso-de-uso`) coordina a **5 agentes especializados** (analista,
desarrollador, probador, documentador y revisor), y el **equipo valida** cada
resultado antes de entregarlo.

![Flujo agéntico](docs/flujo_agentico/diagrama-flujo-agentico.png)

Objetivo, entradas, pasos, agentes y herramientas, archivos generados y
validación humana: **[docs/flujo_agentico.md](docs/flujo_agentico.md)**.

---

## 📚 Documentación

| Documento | Contenido |
|---|---|
| [docs/flujo_agentico.md](docs/flujo_agentico.md) | Flujo de trabajo asistido por IA y validación humana |
| [docs/uml/](docs/uml/) | Diagrama de clases y diagrama de secuencia (SVG) |
| [docs/infografia_patron.png](docs/infografia_patron.png) | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| [docs/object-pool.md](docs/object-pool.md) | Definición, caso de uso, participantes, código, ventajas y limitaciones |
| [docs/guia-de-ejecucion.md](docs/guia-de-ejecucion.md) | Requisitos, ejecución y solución de problemas |
| [docs/pruebas.md](docs/pruebas.md) | Estrategia de pruebas y resultados |
| [CLAUDE.md](CLAUDE.md) | Reglas comunes que respetan todos los agentes |

---

## ✅ Cumplimiento de la tarea

**Criterios de aceptación del patrón Object Pool**

| Criterio | Dónde se cumple |
|---|---|
| Implementa adquisición y devolución de recursos reutilizables con capacidad máxima definida | `ReservaDeEspiritus(capacidadMaxima)` con `adquirir`, `intentarAdquirir` y `devolver` ([ReservaDeEspiritus.java](codigo-fuente/src/rpg/patrones/reserva/ReservaDeEspiritus.java)) |
| Impide entregar simultáneamente el mismo recurso a más de un consumidor y define qué ocurre cuando la reserva se agota | Conjuntos `libres` y `prestados` con métodos `synchronized` (prueba con 12 hilos); al agotarse, `ReservaAgotadaException` u `Optional` vacío |
| Demuestra en ejecución la adquisición, devolución, reutilización y política de agotamiento | [Salida del programa](#salida-del-programa): pasos 1–2 (adquisición), 3–4 (agotamiento), 5 (devolución) y 6 (reutilización) |
| Documenta esa política en el README | Sección [Política de agotamiento y reglas de la reserva](#-política-de-agotamiento-y-reglas-de-la-reserva) |

**Entregables obligatorios**

| # | Entregable | Dónde |
|:-:|---|---|
| 1 | URL del repositorio Git | <https://github.com/ManuelPCMX/ObjectPool> |
| 2 | Código Java ejecutable, organizado en carpetas y en español | [`codigo-fuente/`](codigo-fuente/), [`pruebas/`](pruebas/), [`scripts/`](scripts/) |
| 3 | README con problema, caso de uso, patrón, estructura, requisitos y ejecución | Este archivo |
| 4 | `docs/flujo_agentico.md` | [docs/flujo_agentico.md](docs/flujo_agentico.md) |
| 5 | UML de clases y de secuencia, solo SVG, en `docs/uml/` | [docs/uml/](docs/uml/) |
| 6 | `docs/infografia_patron.png` | [docs/infografia_patron.png](docs/infografia_patron.png) |

---

## 🔧 Tecnologías y referencias

**Tecnologías:** Java 17+ (OpenJDK 26) · PowerShell / Bash · SVG · Git · Claude Code (agentes y comandos).

**Referencias**
- Nystrom, R. (2014). *Game Programming Patterns*, capítulo «Object Pool». https://gameprogrammingpatterns.com/object-pool.html
- Kircher, M. y Jain, P. (2004). *Pattern-Oriented Software Architecture, Volume 3: Patterns for Resource Management* («Pooling»). Wiley.
- Goetz, B. et al. (2006). *Java Concurrency in Practice*. Addison-Wesley.
- Gamma, E., Helm, R., Johnson, R. y Vlissides, J. (1994). *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley.

---

<p align="center">⚔️ Reino de Patrones · Patrón Object Pool · Ingeniería de Software</p>
