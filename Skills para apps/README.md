# Skills para apps

Colección de skills para diseñar, construir y hacer crecer apps móviles. Se usan con las tres vías de GoodApps:

- **Android nativo**: Kotlin 2.4 + Jetpack Compose
- **iOS nativo**: Swift + SwiftUI
- **Multiplataforma**: React Native + Expo

Las skills vienen de tres fuentes (ver las licencias en el repositorio) y estaban escritas con ejemplos web. Se adaptaron para móvil **sin quitar nada**: lo web quedó como referencia y se agregó el equivalente nativo. El puente está en [`MOBILE.md`](MOBILE.md): léelo primero.

## Cómo está organizado

| Carpeta | Para qué |
| --- | --- |
| `animaciones/` | Movimiento, gestos, pulido de interfaz y código (Swift y Kotlin) |
| `onboarding/` | Cuestionario de bienvenida pensado para convertir |
| `retención/` | Hábito, abandono, diseño, producto, negocio y arquitectura |
| `MOBILE.md` | Diccionario web → Compose / SwiftUI / React Native, y reglas propias de móvil |
| `MOTION-TOKENS.md` | Tokens de movimiento de GoodApps, una sola tabla para las tres plataformas |

## Qué skill usar según la plataforma

| Necesito | Compose | SwiftUI | React Native + Expo |
| --- | --- | --- | --- |
| Animar | `animate-compose` | `animate-swiftui` | `animate-expo` |
| Gestos | `gestures` | `gestures` | `gestures` |
| Guías de diseño | `android-material-design` | `ios-hig-design` | las dos |
| Escribir el lenguaje | `write-kotlin` | `write-swift` | `write-typescript` |
| Rendimiento de animación | `improve-animations` → `PERFORMANCE-MOBILE.md` | igual | igual |
| Rendimiento de la app (arranque, cuelgues, batería, tamaño) | `mobile-performance` | `mobile-performance` | `mobile-performance` |
| Valores de movimiento | `MOTION-TOKENS.md` + `Movimiento.kt` | `MOTION-TOKENS.md` | `MOTION-TOKENS.md` |

## Qué se agregó

Skills nuevas:

| Skill | Carpeta | Qué hace |
| --- | --- | --- |
| `animate-compose` | animaciones | Animaciones en Jetpack Compose: fase de lectura del estado, APIs, resortes, gestos, atrás predictivo |
| `animate-swiftui` | animaciones | Animaciones en SwiftUI: resortes, `PhaseAnimator`, `KeyframeAnimator`, gestos, Reduce Motion |
| `write-kotlin` | animaciones | Kotlin moderno: tipos, corrutinas, Flow, estado, estabilidad en Compose, funciones de Kotlin 2.4 |
| `android-material-design` | retención | Material 3 para Android: navegación, insets, color dinámico, atrás, notificaciones, accesibilidad |
| `write-typescript` | animaciones | TypeScript estricto para React Native y Expo: tipos del dominio, hooks, navegación, tipado de animaciones, async |
| `mobile-performance` | retención | Rendimiento de apps nativas y React Native: arranque, cuadros, cuelgues, batería, tamaño; reemplaza a `high-perf-browser` en móvil |

Archivos nuevos dentro de skills existentes:

| Archivo | Skill |
| --- | --- |
| `PERFORMANCE-MOBILE.md` | `improve-animations` |
| `CATALOG-MOBILE.md` | `break-ui` |
| `PICKER-MOBILE.md` | `prototype` |
| `references/mobile.md` | `refactoring-ui` |
| `references/mobile-accessibility-checklist.md` | `ux-heuristics` |
| `references/mobile-architecture.md` | `clean-architecture` |
| `references/mobile-backend.md` | `system-design` |
| `references/app-store-billing.md` | `monetizing-innovation` |
| `references/mobile-notifications.md` | `hooked-ux` |
| `references/mobile-sharing.md` | `contagious` |

Skills existentes con secciones o notas móviles agregadas: `emil-design-eng`, `animation-vocabulary`, `apple-design`, `gestures`, `choreograph`, `improve-animations`, `break-ui`, `prototype`, `ui-research`, `learn-taste`, `animate-expo`, `write-swift`, `onboarding`, `create-app`, `improve-app`, `ios-hig-design`, `microinteractions`, `design-everyday-things`, `refactoring-ui`, `ux-heuristics`, `lean-startup`, `influence-psychology`.

## Sin cambios (ya valen para móvil)

`jobs-to-be-done`, `continuous-discovery`, `inspired-product`, `lean-analytics`, `lean-ux`, `design-sprint`, `37signals-way`, `made-to-stick`, `drive-motivation`, `improve-retention`, `grow-app`, `steve-jobs-design-review`, `clean-code`, `domain-driven-design`, `software-design-philosophy`, `pragmatic-programmer`. Son de método, no de plataforma.

## Idioma

El contenido original de las skills está en inglés. Lo agregado en las skills y sus archivos también, para que se lea igual por dentro. `README.md` y `MOBILE.md` están en español.

## Skills nombradas que no están en esta carpeta

Algunas skills de las fuentes originales se nombran entre sí, pero no vinieron en la carpeta. No las reescribí: son contenido de terceros y no corresponde inventarlas. Mientras no se agreguen, esto es lo que se usa en su lugar:

| Skill nombrada | Qué usar mientras tanto |
| --- | --- |
| `high-perf-browser` (rendimiento web) | En apps: `mobile-performance` |
| `web-typography` | `refactoring-ui` → `references/mobile.md` (escala tipográfica y texto escalable) |
| `mom-test` (preguntas de entrevista) | `continuous-discovery` → `references/interview-snapshots.md`, y `jobs-to-be-done` |
| `refactoring-patterns` | `clean-code` |
| `ddia-systems` (datos y concurrencia) | `system-design` → `references/database-scaling.md` y `references/mobile-backend.md` |
| `storybrand-messaging` | `made-to-stick` |
| `hundred-million-offers` | `monetizing-innovation` → `references/packaging-tiers.md` y `references/app-store-billing.md` |
| `negotiation` | `influence-psychology` |
| `pick-ui-library` | `ui-research` (para decidir una librería: Compose, SwiftUI o React Native) |

Ninguna skill deja de funcionar por esto; esas referencias solo quedan sin destino.

## Pendientes

- Probar los tokens de movimiento en un dispositivo real: la rigidez de los resortes de Compose es una traducción de los valores de Apple y de Reanimated, y `Movimiento.kt` no se compiló todavía en este entorno (no hay SDK de Android).
- Decidir si las skills nuevas se quedan en inglés por dentro, como el resto, o se traducen.
