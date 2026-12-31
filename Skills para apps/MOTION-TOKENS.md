# Tokens de movimiento de GoodApps

Una sola tabla de valores para las tres plataformas, así `animate-compose`, `animate-swiftui` y `animate-expo` usan los mismos números y una app se siente igual en Android, iOS y React Native. Las skills piden «valores sin aproximar»: esta es la fuente.

**De dónde salen.** No son valores nuevos: son los de la tabla de `animate-expo` y de `emil-design-eng` (resortes de 400 ms y 300 ms, curva de salida fuerte, escala de presión 0,97, entrada desde 0,95), traducidos a cada plataforma. Lo que sí es nuevo es la traducción, y hay que **probarla en un dispositivo real** antes de darla por buena. Si cambiás un valor, cambialo acá y en los tres lugares de código.

## 1. Tabla maestra

| Token | Valor | Para qué |
| --- | --- | --- |
| `presionar` | 160 ms, curva `curvaSalida` | Respuesta al toque de un botón o tarjeta |
| `escalaPresion` | 0,97 | Escala mientras está presionado |
| `rapida` | 150 ms, curva `curvaSalida` | Cambios casi imperceptibles (selección de fila, íconos) |
| `entrada` | 250 ms, curva `curvaSalida` | Aparece un diálogo, un aviso, un menú |
| `salida` | 200 ms, curva `curvaSalida` | Se va; siempre un poco más rápida que la entrada y por el mismo eje |
| `escalaEntrada` | 0,95 (más opacidad 0) | Nunca entrar desde escala 0 |
| `asentar` | resorte, 400 ms, amortiguación 1,0 | Por defecto para todo lo que se toca; sin rebote |
| `reubicar` | resorte, 400 ms, amortiguación 0,8 | Volver a su lugar o cambiar de posición tras un arrastre |
| `hoja` | resorte, 300 ms, amortiguación 0,8 | Hojas inferiores, cajones |
| `escalon` | 30 a 80 ms entre elementos (50 por defecto), solo los primeros visibles | Entrada en cascada |
| `resistenciaBorde` | 0,2 del recorrido | Efecto elástico al pasar un límite |
| `umbralDistancia` | 40 a 50 % del recorrido | Descartar por distancia |
| `umbralVelocidad` | 500 dp/s (pt/s) | Descartar por velocidad, solo si el gesto apunta hacia donde va el elemento |
| `reducido` | 150 ms, solo opacidad | Variante con movimiento reducido: menos y más suave, no cero |

**Curvas** (las mismas que `animate-expo`; en `Movimiento.kt` se llaman `Salida`, `EnPantalla` y `HojaIOS`):

| Nombre | Curva | Uso |
| --- | --- | --- |
| `curvaSalida` | cubic-bezier(0,23; 1; 0,32; 1) | Entradas y salidas, la curva por defecto |
| `curvaEnPantalla` | cubic-bezier(0,77; 0; 0,175; 1) | Movimiento dentro de la pantalla, de un punto a otro |
| `curvaHojaIOS` | cubic-bezier(0,32; 0,72; 0; 1) | Solo para imitar la hoja de iOS sin resorte |

**Reglas que acompañan a los números** (vienen de las skills, no se negocian):
- Lo que se toca o se puede interrumpir usa resorte. La curva fija es para lo que se mira sin tocar.
- Cualquier acción que se repite cien veces por día no se anima.
- Los cambios de pestaña no se deslizan.
- Háptica en el mismo cuadro que el cambio visual, nunca durante un arrastre continuo.
- Movimiento reducido se entrega junto con la animación.

## 2. Traducción por plataforma

### Resortes: de «duración + amortiguación» a cada API

Los tokens se escriben como en la tabla (duración perceptual y amortiguación), que es la forma de Apple y de Reanimated. Para las otras dos hay que convertir.

| Plataforma | Cómo se escribe `asentar` (400 ms, 1,0) y `reubicar` (400 ms, 0,8) | Conversión |
| --- | --- | --- |
| React Native (Reanimated) | `{ duration: 400, dampingRatio: 1 }` y `{ duration: 400, dampingRatio: 0.8 }` | Directo |
| SwiftUI | `.spring(duration: 0.4, bounce: 0)` y `.spring(duration: 0.4, bounce: 0.2)` | `bounce = 1 − amortiguación` (aproximación; comprobar el valor exacto en la documentación de la versión) |
| Jetpack Compose | `spring(dampingRatio = 1f, stiffness = 247f)` y `spring(dampingRatio = 0.8f, stiffness = 247f)` | `rigidez ≈ (2π / duración en segundos)²`, con masa 1. 0,4 s da unos 247; 0,3 s da unos 439 |

La conversión de Compose es una **aproximación inicial**: Compose no tiene resortes por duración. Se afina mirando la animación en un dispositivo real, y entonces se fijan los números en `Movimiento.kt`.

### Compose

El código vive en `plantilla/app/src/main/java/app/plantilla/ui/Movimiento.kt` (objeto `Movimiento`). Ejemplo:

```kotlin
val escala by animateFloatAsState(
    targetValue = if (presionado) Movimiento.ESCALA_PRESION else 1f,
    animationSpec = Movimiento.presionar(),
    label = "escala",
)
Box(Modifier.graphicsLayer { scaleX = escala; scaleY = escala })
```

### SwiftUI

```swift
enum Movimiento {
    static let asentar = Animation.spring(duration: 0.4, bounce: 0)
    static let reubicar = Animation.spring(duration: 0.4, bounce: 0.2)
    static let hoja = Animation.spring(duration: 0.3, bounce: 0.2)
    static let presionar = Animation.timingCurve(0.23, 1, 0.32, 1, duration: 0.16)
    static let entrada = Animation.timingCurve(0.23, 1, 0.32, 1, duration: 0.25)
    static let salida = Animation.timingCurve(0.23, 1, 0.32, 1, duration: 0.2)
    static let reducido = Animation.easeOut(duration: 0.15)
    static let escalaPresion: CGFloat = 0.97
    static let escalaEntrada: CGFloat = 0.95
}
```

### React Native + Expo

```ts
import { Easing, ReduceMotion } from 'react-native-reanimated';

export const movimiento = {
  curvaSalida: Easing.bezier(0.23, 1, 0.32, 1),
  curvaEnPantalla: Easing.bezier(0.77, 0, 0.175, 1),
  curvaHojaIOS: Easing.bezier(0.32, 0.72, 0, 1),
  asentar: { duration: 400, dampingRatio: 1, reduceMotion: ReduceMotion.System },
  reubicar: { duration: 400, dampingRatio: 0.8, reduceMotion: ReduceMotion.System },
  hoja: { duration: 300, dampingRatio: 0.8, reduceMotion: ReduceMotion.System },
  presionar: { duration: 160 },
  entrada: { duration: 250 },
  salida: { duration: 200 },
  escalaPresion: 0.97,
  escalaEntrada: 0.95,
} as const;
```

Guardalo como `theme/movimiento.ts` y que ninguna pantalla escriba un número de duración.

## 3. Cómo se usa

1. Antes de animar, pasá por la compuerta de la skill de tu plataforma (¿debe animarse? ¿para qué?).
2. Elegí un token. Si ninguno sirve, **proponé un token nuevo** y agregalo acá y en los tres códigos; no pongas un número suelto en una pantalla.
3. Probá en un dispositivo real, en build de release, y con movimiento reducido activado.
4. Si el dispositivo contradice un valor, cambiá el token, no la pantalla.
