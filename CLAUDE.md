# GoodApps: guía para Claude

Este repositorio es un sistema para **diseñar y construir apps de Android y de iOS que retengan usuarios en la primera semana**. No es un paquete que se instala: se usa leyéndolo. Cuando alguien te pida hacer una app «usando este repo», seguí lo que dice este archivo.

## Qué hay

| Carpeta | Qué es |
| --- | --- |
| `Skills para apps/` | El método. Cada subcarpeta tiene un `SKILL.md` con instrucciones para una tarea (diseñar la primera sesión, escribir los textos, animar, revisar una pantalla…). Se leen como guías: no hace falta instalarlas |
| `Skills para apps/README.md` | El índice: qué guía usar para cada cosa y para cada plataforma |
| `Skills para apps/MOBILE.md` | Diccionario web a Compose, SwiftUI y React Native, y reglas propias de móvil |
| `Skills para apps/MOTION-TOKENS.md` | Los valores de movimiento, una sola tabla para las tres plataformas |
| `docs/SISTEMA_DE_DISENO.md` | El sistema de diseño visual y de arquitectura de las apps |
| `plantilla/` | Proyecto de Android (Kotlin + Jetpack Compose) que compila, con tema, componentes y gráfico |
| `tools/` | Scripts auxiliares |

## Qué hacer cuando te piden una app

1. **Leé `Skills para apps/retención/design-for-retention/SKILL.md` primero.** Es el punto de entrada: lleva de la idea a un diseño centrado en retención y dice qué otras guías leer, en qué orden.
2. **Hacé las preguntas que necesites en un solo mensaje** (el trabajo que resuelve la app, cada cuánto se usaría, para quién, plataforma, si hay evidencia de usuarios) y esperá las respuestas.
3. **Diseñá en este orden**, leyendo la guía de cada paso antes de escribirlo: definición de retención, tipo de app (`app-archetypes`), momento «aha» (`aha-moment`), primera sesión (`onboarding`), semana 1 (`week-one-playbook`), qué pasa con quien se va (`reengagement`), pantallas, textos (`ux-writing-app`), movimiento, ficha de la tienda (`store-presence`), precio (`monetizing-innovation`) y revisión final (`steve-jobs-design-review`, `ux-heuristics`).
4. **Guardá el diseño** en `docs/RETENTION-DESIGN.md` dentro de la carpeta de la app, con la plantilla que da `design-for-retention`. Mostrale al usuario las decisiones que más pesan (la definición de retención, el momento «aha» y el plan de los siete días) y esperá su aprobación antes de construir.
5. **Construí** recién entonces, con la plataforma que el usuario haya elegido (ver más abajo).

Cuando el pedido sea sobre una app que ya existe, el punto de partida es otro: `grow-app` si los usuarios no vuelven, `improve-app` si hay pantallas o flujos que arreglar. Para una pieza suelta, andá directo a la guía que corresponda (por ejemplo `ux-writing-app` para los textos).

## Construir según la plataforma

| Plataforma | Qué leer |
| --- | --- |
| Android (Kotlin + Jetpack Compose) | `animaciones/animate-compose`, `retención/android-material-design`, `animaciones/write-kotlin`, `docs/SISTEMA_DE_DISENO.md`, y arrancar desde `plantilla/` |
| iOS (Swift + SwiftUI) | `animaciones/animate-swiftui`, `retención/ios-hig-design`, `animaciones/write-swift` |
| React Native + Expo | `animaciones/animate-expo`, `animaciones/write-typescript`, y las dos guías de plataforma según el dispositivo |

Los valores de movimiento salen de `Skills para apps/MOTION-TOKENS.md` (en Compose, de `plantilla/.../ui/Movimiento.kt`). No pongas duraciones ni resortes sueltos en una pantalla.

Las rutas de arriba son relativas a `Skills para apps/`.

## Reglas

- **El diseño es de este repo; las decisiones técnicas son del usuario.** Qué base de datos, qué librería o qué arquitectura usar lo decide quien construye. Si hace falta una decisión técnica para avanzar, preguntala. No la tomes por tu cuenta.
- **La retención es una hipótesis, no una promesa.** Escribí cómo se mide, marcá la meta como hipótesis y no inventes números de referencia: salen de datos propios del usuario.
- **El ritmo natural de uso manda.** Un trabajo ocasional (un viaje, un proyecto) no se diseña con una curva diaria.
- **Valor antes de pedir.** Cuenta, permisos, perfil y pago se piden después de que la persona sintió el valor, salvo que el valor dependa de ellos.
- **Sin manipulación.** Nada de culpa, urgencia falsa ni presión en notificaciones, rachas o textos.
- **Probá en dispositivo real.** El movimiento y el rendimiento se juzgan en una versión de lanzamiento, en el teléfono más lento que se soporte. Decí con claridad qué se verificó y qué no (por ejemplo, si no hay SDK de Android o Mac en el entorno).
- **No modifiques las guías de `Skills para apps/`** para hacer una app. Si encontrás un error o un hueco en una, avisale al usuario.
- Los textos de interfaz en español usan voseo y comillas españolas; seguí `ux-writing-app`.

## Instalación opcional

`instalar.sh` convierte las guías en comandos de Claude Code (`/design-for-retention`, etc.). No es necesario para usar este repositorio.
