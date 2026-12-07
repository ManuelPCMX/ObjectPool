# 📐 Diagramas UML · Patrón Object Pool

Diagramas necesarios para entender el caso de uso **Los espíritus del gremio de magos**. Están en
formato **SVG** (vectorial). Se entregan **únicamente en SVG** dentro de `docs/uml/`.

| Archivo | Qué muestra |
|---|---|
| [diagrama-clases.svg](uml/diagrama-clases.svg) | Clases, su **rol en el patrón** (reserva, recurso reutilizable, política de agotamiento, cliente), atributos, métodos y relaciones |
| [diagrama-secuencia.svg](uml/diagrama-secuencia.svg) | El **flujo** del caso de uso: adquisición con creación del recurso, agotamiento, devolución y reutilización del mismo objeto |

## Notación usada
| Símbolo | Significado |
|---|---|
| `«interface»`, `«cliente»`… | Estereotipo: tipo de elemento o rol en el patrón |
| `+` / `−` / `~` | Público / privado / visible solo en el paquete |
| Texto subrayado | Miembro `static` |
| Línea punteada con triángulo hueco ┄▷ | Realización (`implements`) |
| Línea continua con flecha abierta ──> | Asociación (una clase guarda a la otra en un campo) |
| Línea punteada con flecha abierta ┄> | Dependencia («usa», «create») |
| Flecha con punta rellena → (secuencia) | Llamada a un método |
| Flecha punteada ┄> (secuencia) | Retorno, creación («create») o excepción (en rojo) |
| Marco `alt […]` | Camino alternativo (aquí, la reserva agotada) |
| Círculos numerados | Orden de los pasos del flujo |

## Diagrama de clases
![Diagrama de clases](uml/diagrama-clases.svg)

## Diagrama de secuencia
![Diagrama de secuencia](uml/diagrama-secuencia.svg)
