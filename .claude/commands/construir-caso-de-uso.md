---
description: Orquesta el flujo agéntico completo para construir el caso de uso del patrón Object Pool (análisis, código, pruebas, documentación y revisión).
argument-hint: [temática]   ej.: rpg
---

# Orquestador del flujo agéntico · Patrón Object Pool

Construye (o reconstruye) el caso de uso del patrón **Object Pool**
con la temática **$ARGUMENTS** (si no se indica, usa «videojuego de rol (RPG)»)
siguiendo este flujo. Usa la herramienta Agent para delegar en cada subagente
de `.claude/agents/` y **no avances al paso siguiente hasta que el actual esté
aprobado**.

## Paso 1 · Análisis 🔍
Invoca a **analista-de-patrones** con el patrón Object Pool y la temática.
La especificación debe incluir: el recurso costoso, la reserva con **capacidad máxima**, las
operaciones de adquirir y devolver y la **política de agotamiento**.
Resultado esperado: `docs/flujo_agentico/especificaciones/object-pool.md`.

## Paso 2 · Desarrollo 👨‍💻
Invoca a **desarrollador-java** con la ruta de la especificación.
Resultado esperado: código en `codigo-fuente/src/rpg/patrones/reserva/`,
compilado sin avisos. Solo la reserva puede crear recursos, y nunca más que la capacidad máxima.

## Paso 3 · Pruebas 🧪
Invoca a **probador-java**. Las pruebas deben cubrir el agotamiento, la reutilización y una prueba con varios hilos.
- Si el informe es ❌ **FALLOS** → vuelve al Paso 2 pasando el informe al
  desarrollador. Máximo **3 vueltas**; si siguen los fallos, detente e informa
  al usuario.

## Paso 4 · Documentación 📝
Invoca a **documentador-tecnico**: diagramas UML, infografía (con íconos e
ilustraciones), documento `.md`, PNG y README (que debe documentar la política de agotamiento).

## Paso 5 · Revisión ✅
Invoca a **revisor-de-calidad**.
- Si responde ❌ **CAMBIOS NECESARIOS** → envía cada cambio al agente
  responsable indicado y repite la revisión (máximo 2 vueltas).

## Cierre
Muestra al usuario:
1. Tabla de archivos creados por tipo (código, pruebas, diagramas, docs).
2. Resultado de las pruebas (superadas / fallidas).
3. Registra la ejecución en `docs/flujo_agentico/bitacora.md` (fecha, vueltas de
   corrección y resultado).
