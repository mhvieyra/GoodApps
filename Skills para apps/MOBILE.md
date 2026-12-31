# Guía móvil: cómo leer estas skills para apps nativas

Estas skills nacieron con ejemplos web (CSS, hover, DOM, Framer Motion, landing pages). Las apps de GoodApps se hacen con **Kotlin + Jetpack Compose**, **Swift + SwiftUI** y **React Native + Expo**. Este archivo es el puente: cada skill lo enlaza, y cuando un ejemplo web no aplica, acá está el equivalente.

Regla general: **los principios no cambian, las herramientas sí.** Interrumpibilidad, 1:1 con el dedo, frecuencia antes de animar, resortes en vez de curvas fijas, feedback inmediato: todo eso vale igual. Lo que cambia es el API, las unidades y lo que el dispositivo ya te da gratis.

## 1. Qué skill usar según la plataforma

| Necesito | Compose (Android) | SwiftUI (iOS) | React Native + Expo |
| --- | --- | --- | --- |
| Construir una animación | `animate-compose` | `animate-swiftui` | `animate-expo` |
| Gestos (arrastrar, deslizar, hojas) | `gestures` + `animate-compose` | `gestures` + `animate-swiftui` | `gestures` + `animate-expo` |
| Pulir detalles, decidir si animar | `emil-design-eng` | `emil-design-eng` | `emil-design-eng` |
| Movimiento estilo Apple | `apple-design` (sección móvil) | `apple-design` + `animate-swiftui` | `apple-design` + `animate-expo` |
| Guías de diseño de la plataforma | `android-material-design` | `ios-hig-design` | ambas, según el dispositivo |
| Escribir el lenguaje bien | `write-kotlin` | `write-swift` | `write-typescript` |
| Revisar rendimiento de animaciones | `improve-animations` → `PERFORMANCE-MOBILE.md` | igual | igual |
| Rendimiento de la app (arranque, cuelgues, batería, tamaño) | `mobile-performance` | `mobile-performance` | `mobile-performance` |
| Probar con datos extremos | `break-ui` → `CATALOG-MOBILE.md` | igual | igual |
| Variantes para comparar | `prototype` → `PICKER-MOBILE.md` | igual | igual |

## 2. Diccionario web → móvil

| Concepto web | Compose | SwiftUI | React Native / Expo (Reanimated) |
| --- | --- | --- | --- |
| `transition` de CSS | `animate*AsState`, `updateTransition` | `withAnimation`, `.animation(_:value:)` | `withTiming` / `withSpring`, o transiciones CSS de Reanimated 4 |
| `@keyframes` | `InfiniteTransition`, `Animatable` con `keyframes {}` | `KeyframeAnimator`, `PhaseAnimator` | `withSequence`, `withRepeat`, o animaciones CSS de Reanimated 4 |
| Spring (Motion / Framer) | `spring(dampingRatio, stiffness)` | `.spring(duration:bounce:)` | `withSpring` |
| `transform` + `opacity` (barato) | `Modifier.graphicsLayer { }` (lambda) | `.offset`, `.scaleEffect`, `.opacity` | `transform` y `opacity` en `useAnimatedStyle` |
| `will-change`, capa compuesta | `graphicsLayer`, evitar leer estado en composición | `.drawingGroup()` solo si se mide | hilo de UI (worklets), nunca `setState` por frame |
| Pointer Events + `setPointerCapture` | `pointerInput` + `detectDragGestures`, `draggable`, `AnchoredDraggable` | `DragGesture`, `.gesture` | Gesture Handler (`Gesture.Pan()`) |
| `touch-action` | `nestedScroll`, `Modifier.scrollable` con orientación | `scrollDisabled`, prioridad de gestos | `simultaneousWithExternalGesture`, `activeOffsetX/Y` |
| Hover | No existe. Va en press, foco o nada | No existe (salvo iPad con puntero: `.hoverEffect`) | No existe. Solo `Pressable` |
| `:active` (feedback de press) | `Modifier.clickable` + `interactionSource`, `collectIsPressedAsState` | `ButtonStyle` con `configuration.isPressed` | `Pressable` con `pressed` |
| `prefers-reduced-motion` | Escala de animación del sistema (ver sección 4) | `@Environment(\.accessibilityReduceMotion)` | `useReducedMotion()` o `AccessibilityInfo.isReduceMotionEnabled()` |
| `px`, `rem` | `dp` y `sp` | puntos (pt) y Dynamic Type | unidades lógicas; `allowFontScaling` |
| Viewport, media queries | `WindowSizeClass`, `BoxWithConstraints` | `horizontalSizeClass`, `ViewThatFits` | `useWindowDimensions` |
| `position: sticky`, safe areas | `WindowInsets`, `Modifier.safeDrawingPadding()` | safe area, `.safeAreaInset` | `react-native-safe-area-context` |
| Teclado físico / atajos | Poco relevante; foco con D-pad y teclado bluetooth | `.keyboardShortcut` (iPad) | Poco relevante |
| Tooltip | Poco común. Preferir texto visible o `TooltipBox` | Poco común | Poco común |
| Modal / drawer | `ModalBottomSheet`, `ModalNavigationDrawer` | `.sheet`, `presentationDetents` | `@gorhom/bottom-sheet` o hoja nativa de la ruta |
| `Intl`, textos largos | `plurals`, `stringResource`, `TextOverflow` | `String(localized:)`, `lineLimit` | `i18n-js` / `expo-localization` |
| DevTools de animación | Layout Inspector, Compose tracing | Instruments (Animation Hitches) | Perf Monitor, perfilador de Hermes |
| Lighthouse / Web Vitals | Macrobenchmark, Baseline Profiles | MetricKit, Instruments | Perfilador de React, tiempo de arranque en release |

## 3. Cosas que en móvil se hacen distinto

- **No hay hover.** Todo afford que la web ponía en hover tiene que vivir en el press, en la posición o en un texto visible. Nada que solo se descubra pasando el cursor.
- **Objetivo táctil mínimo.** 48 dp en Android (guía de Material y de accesibilidad de Android), 44 pt en iOS (HIG). Si el ícono es más chico, agrandá la zona táctil sin agrandar el dibujo.
- **El dedo tapa lo que toca.** El feedback tiene que verse alrededor del dedo, no debajo.
- **Gestos del sistema mandan.** Gesto de atrás de Android (incluido el predictivo), deslizar desde el borde izquierdo en iOS, barra de inicio. No los pises con gestos propios cerca de los bordes.
- **Safe areas e insets.** Muesca, isla dinámica, barra de gestos, barra de estado. Todo contenido interactivo va dentro; el fondo puede ir por detrás.
- **Teclado en pantalla.** Cambia la altura útil. Probar formularios con el teclado abierto, en pantallas chicas y en horizontal.
- **Texto escalable.** Dynamic Type (iOS), escala de fuente (Android, hasta 200 %). Ningún layout puede depender de una altura de texto fija.
- **Háptica.** Es parte del feedback. Compose: `HapticFeedback`. SwiftUI: `.sensoryFeedback`. Expo: `expo-haptics`. Debe sonar en el mismo frame que el cambio visual, y apagarse con la preferencia del sistema.
- **Permisos y notificaciones.** Se piden en contexto, con una pantalla previa que explique el valor. En Android 13 o más, las notificaciones piden permiso en tiempo de ejecución; en iOS el permiso se pide una sola vez, por eso se prepara el terreno.
- **Offline primero.** La red falla. Las apps de GoodApps guardan los datos en el teléfono: el estado local es la fuente de verdad.
- **Dispositivo lento.** La referencia es el teléfono más lento que soportás, en build de release. El simulador y el emulador no cuentan como verificación.
- **Ciclo de vida.** La app se pausa, se mata y se restaura. Toda pantalla guarda su estado y se reconstruye sola.
- **Tiendas.** Cuenta como parte del producto: ficha, capturas, política de privacidad, facturación (App Store y Play Billing), revisión. Las skills de monetización y crecimiento lo tratan en sus archivos `mobile`.

## 4. Movimiento reducido y accesibilidad, por plataforma

- **Android**: no hay un solo flag. El sistema expone la escala de duración de animaciones (opciones de desarrollador y ajustes de accesibilidad "Quitar animaciones"). No asumas que tus animaciones la respetan: comprobá en un dispositivo con las animaciones quitadas y, si no responden, leé el ajuste del sistema (`Settings.Global.ANIMATOR_DURATION_SCALE`) y gateá a mano los resortes y gestos propios.
- **iOS**: `accessibilityReduceMotion` en el entorno de SwiftUI. Reducir no es quitar: cambiar desplazamientos por fundidos.
- **React Native / Expo**: `useReducedMotion()` de Reanimated y `AccessibilityInfo`.
- **Lectores de pantalla**: TalkBack (Android) y VoiceOver (iOS). En Compose: `Modifier.semantics`, `contentDescription`, `clickable(onClickLabel = …)`. En SwiftUI: `.accessibilityLabel`, `.accessibilityHint`. En RN: `accessibilityLabel`, `accessibilityRole`.

## 5. Valores que conviene verificar antes de fijarlos

Las skills piden "valores sin aproximar". Para móvil, los números concretos (rigidez y amortiguación de resortes, duraciones) los define el sistema de diseño de cada proyecto. Hasta que existan tokens propios:

- **Compose**: usar los resortes de `MaterialTheme.motionScheme` (Material 3 Expressive los expone como especificaciones "spatial" y "effects", en velocidades rápida, por defecto y lenta). Las APIs expresivas siguen marcadas como experimentales, hay que optar explícitamente por usarlas.
- **SwiftUI**: `.spring(duration:bounce:)` con `bounce: 0` como base y rebote solo en gestos con inercia.
- **Reanimated**: los `springConfig` de la tabla de `animate-expo`.

**Los tokens propios de GoodApps ya existen:** [`MOTION-TOKENS.md`](MOTION-TOKENS.md) (con `Movimiento.kt` en la plantilla de Compose). Usalos antes que cualquier otro valor.

Cuando una skill diga "valor de la tabla" y la tabla sea web, tomá la **intención** (rápido, sin rebote, desacelerado) y traducila a estos tokens.

## 6. Versiones de referencia

- Kotlin 2.4 (publicada en junio de 2026; los parámetros de contexto y los campos de respaldo explícitos pasaron a estables, y el compilador K1 ya no se soporta).
- Jetpack Compose y Material 3 (incluido Material 3 Expressive, parcialmente experimental).
- Swift 6 con SwiftUI.
- Reanimated 4 (requiere la Nueva Arquitectura de React Native y el paquete `react-native-worklets`) sobre Expo.

Ante la duda, mirar la documentación oficial de la versión que use el proyecto, no esta lista.
