package app.plantilla.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.plantilla.R

/** Colores que cambian entre tema claro y oscuro. Rosa, azul y amarillo son los del gráfico y no cambian. */
class ColoresApp(
    val fondo: Color,
    val tarjeta: Color,
    val texto: Color,
    val textoSuave: Color,
    val violeta: Color,
    val violetaClaro: Color,
    val sobreVioleta: Color,
    val error: Color,
    val oscuro: Boolean,
)

val ColoresClaros = ColoresApp(
    fondo = Color(0xFFF9FBFF),
    tarjeta = Color.White,
    texto = Color(0xFF242424),
    textoSuave = Color(0xFF4A5655),
    violeta = Color(0xFF9C68B4),
    violetaClaro = Color(0xFFE9DFF0),
    sobreVioleta = Color.White,
    error = Color(0xFFB3261E),
    oscuro = false,
)

val ColoresOscuros = ColoresApp(
    fondo = Color(0xFF121018),
    tarjeta = Color(0xFF1C1925),
    texto = Color(0xFFEFEAF4),
    textoSuave = Color(0xFFB5AEC1),
    violeta = Color(0xFFC9A0DC),
    violetaClaro = Color(0xFF2E2540),
    sobreVioleta = Color(0xFF2B1737),
    error = Color(0xFFFFB4AB),
    oscuro = true,
)

val LocalColores = staticCompositionLocalOf { ColoresClaros }

/** Acceso a los colores del tema actual. */
object Paleta {
    val Fondo: Color @Composable @ReadOnlyComposable get() = LocalColores.current.fondo
    val Tarjeta: Color @Composable @ReadOnlyComposable get() = LocalColores.current.tarjeta
    val Texto: Color @Composable @ReadOnlyComposable get() = LocalColores.current.texto
    val TextoSuave: Color @Composable @ReadOnlyComposable get() = LocalColores.current.textoSuave
    val Violeta: Color @Composable @ReadOnlyComposable get() = LocalColores.current.violeta
    val VioletaClaro: Color @Composable @ReadOnlyComposable get() = LocalColores.current.violetaClaro
    val SobreVioleta: Color @Composable @ReadOnlyComposable get() = LocalColores.current.sobreVioleta
    val Error: Color @Composable @ReadOnlyComposable get() = LocalColores.current.error
    val Oscuro: Boolean @Composable @ReadOnlyComposable get() = LocalColores.current.oscuro

    // Los del gráfico: iguales en los dos temas.
    val Rosa = Color(0xFFF28F9F)
    val Azul = Color(0xFF7BB0F5)
    val Amarillo = Color(0xFFEBC668)
    val Lila = Color(0xFFE9DFF0)
}

val ArgPro = FontFamily(Font(R.font.arg_pro_rounded_bold, FontWeight.Bold))

val Inter = FontFamily(
    Font(R.font.inter, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.inter, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.inter, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
)

private fun estilo(familia: FontFamily, peso: FontWeight, tamano: Int, linea: Int) =
    TextStyle(fontFamily = familia, fontWeight = peso, fontSize = tamano.sp, lineHeight = linea.sp)

private val Tipografia = Typography(
    displayLarge = estilo(ArgPro, FontWeight.Bold, 57, 64),
    displayMedium = estilo(ArgPro, FontWeight.Bold, 45, 52),
    displaySmall = estilo(ArgPro, FontWeight.Bold, 36, 44),
    headlineLarge = estilo(ArgPro, FontWeight.Bold, 32, 40),
    headlineMedium = estilo(ArgPro, FontWeight.Bold, 28, 36),
    headlineSmall = estilo(ArgPro, FontWeight.Bold, 24, 32),
    titleLarge = estilo(ArgPro, FontWeight.Bold, 22, 28),
    titleMedium = estilo(Inter, FontWeight.SemiBold, 16, 24),
    titleSmall = estilo(Inter, FontWeight.Medium, 14, 20),
    bodyLarge = estilo(Inter, FontWeight.Normal, 16, 24),
    bodyMedium = estilo(Inter, FontWeight.Normal, 14, 20),
    bodySmall = estilo(Inter, FontWeight.Normal, 12, 16),
    labelLarge = estilo(Inter, FontWeight.Medium, 14, 20),
    labelMedium = estilo(Inter, FontWeight.Medium, 12, 16),
    labelSmall = estilo(Inter, FontWeight.Medium, 11, 16),
)

private fun esquema(c: ColoresApp): ColorScheme {
    val base = if (c.oscuro) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = c.violeta,
        onPrimary = c.sobreVioleta,
        primaryContainer = c.violetaClaro,
        onPrimaryContainer = c.texto,
        secondaryContainer = c.violetaClaro,
        onSecondaryContainer = c.texto,
        background = c.fondo,
        onBackground = c.texto,
        surface = c.tarjeta,
        onSurface = c.texto,
        onSurfaceVariant = c.textoSuave,
        surfaceVariant = c.violetaClaro,
        outline = c.violeta,
        outlineVariant = c.violetaClaro,
        surfaceContainerHigh = c.tarjeta,
        surfaceContainerHighest = c.violetaClaro,
        error = c.error,
    )
}

/** Tema de la app. [oscuro] decide los colores; por defecto sigue al teléfono. */
@Composable
fun AppTheme(oscuro: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colores = if (oscuro) ColoresOscuros else ColoresClaros
    CompositionLocalProvider(LocalColores provides colores) {
        MaterialTheme(colorScheme = esquema(colores), typography = Tipografia, content = content)
    }
}
