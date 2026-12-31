package app.plantilla.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * Tokens de movimiento de GoodApps. Una sola fuente de valores: ninguna pantalla escribe una duración o un resorte suelto.
 * La tabla maestra y las versiones para SwiftUI y React Native están en `Skills para apps/MOTION-TOKENS.md`.
 *
 * Los resortes de Compose no se definen por duración: la rigidez sale de (2π / duración en segundos)² con masa 1
 * (0,4 s ≈ 247 y 0,3 s ≈ 439). Es un punto de partida; afinarlo en un dispositivo real.
 */
object Movimiento {
    // Duraciones, en milisegundos.
    const val PRESIONAR_MS = 160
    const val RAPIDA_MS = 150
    const val ENTRADA_MS = 250
    const val SALIDA_MS = 200
    const val REDUCIDO_MS = 150

    // Escalas y umbrales de gestos.
    const val ESCALA_PRESION = 0.97f
    const val ESCALA_ENTRADA = 0.95f
    const val RESISTENCIA_BORDE = 0.2f
    const val UMBRAL_DISTANCIA = 0.45f
    const val UMBRAL_VELOCIDAD_DP_S = 500f
    const val ESCALON_MS = 50

    // Curvas.
    val Salida = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
    val EnPantalla = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)
    val HojaIOS = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

    // Rigidez equivalente a 0,4 s y 0,3 s de duración perceptual.
    private const val RIGIDEZ_400_MS = 247f
    private const val RIGIDEZ_300_MS = 439f

    /** Por defecto para todo lo que se toca: sin rebote. */
    fun <T> asentar(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = RIGIDEZ_400_MS)

    /** Volver a su lugar o cambiar de posición tras un arrastre. */
    fun <T> reubicar(): SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = RIGIDEZ_400_MS)

    /** Hojas inferiores y cajones. */
    fun <T> hoja(): SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = RIGIDEZ_300_MS)

    /** Respuesta al toque. */
    fun <T> presionar(): TweenSpec<T> = tween(durationMillis = PRESIONAR_MS, easing = Salida)

    fun <T> rapida(): TweenSpec<T> = tween(durationMillis = RAPIDA_MS, easing = Salida)

    fun <T> entrada(): TweenSpec<T> = tween(durationMillis = ENTRADA_MS, easing = Salida)

    /** Un poco más rápida que la entrada y por el mismo eje. */
    fun <T> salida(): TweenSpec<T> = tween(durationMillis = SALIDA_MS, easing = Salida)

    /** Variante con movimiento reducido: solo opacidad, corta. Menos y más suave, no cero. */
    fun <T> reducido(): TweenSpec<T> = tween(durationMillis = REDUCIDO_MS, easing = Salida)
}
