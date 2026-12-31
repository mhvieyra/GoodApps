package app.plantilla.chart

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Typeface
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class RingChartRenderTest {
    private val salida = File("build/chart-test").apply { mkdirs() }
    private val fondo = Color.rgb(249, 251, 255)

    private fun renderer() = RingChartRenderer(
        tipoNumero = Typeface.createFromFile(File("src/main/res/font/arg_pro_rounded_bold.otf")),
        tipoTexto = Typeface.createFromFile(File("src/main/res/font/inter.ttf")),
    )

    private fun render(d: RingData, nombre: String): Bitmap {
        val bmp = Bitmap.createBitmap(586, 500, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(fondo)
        renderer().draw(c, 586f, d)
        FileOutputStream(File(salida, "$nombre.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return bmp
    }

    @Test
    fun calcoDeLaReferencia() {
        // Mismos valores que la referencia: 1260 de 2000, repartidos en 3 tramos.
        val bmp = render(RingData("Calories", 357f, 532f, 371f, 2000f, "1260", "2000"), "render")
        val archivoRef = java.io.File("../referencia/grafico_referencia.png")
        org.junit.Assume.assumeTrue("Sin imagen de referencia: se saltea la comparación", archivoRef.exists())
        val ref = BitmapFactory.decodeFile(archivoRef.path)
        assertTrue("no se pudo leer la referencia", ref != null && ref.width == 586 && ref.height == 500)

        // Un pixel cuenta como distinto solo si ningún pixel a 2 px o menos de la referencia se le parece:
        // así los bordes suavizados distintos (medio píxel de diferencia) no cuentan como error.
        var total = 0
        var distintos = 0
        val diff = Bitmap.createBitmap(586, 500, Bitmap.Config.ARGB_8888)
        for (y in 0 until 500) for (x in 0 until 586) {
            // Se excluye el recuadro de los textos del centro (la tipografía es otra).
            val enTexto = x in 190..410 && y in 170..350
            if (enTexto) { diff.setPixel(x, y, Color.rgb(230, 230, 230)); continue }
            val a = bmp.getPixel(x, y)
            var mejor = Int.MAX_VALUE
            for (dy in -2..2) for (dx in -2..2) {
                val xx = (x + dx).coerceIn(0, 585); val yy = (y + dy).coerceIn(0, 499)
                val b = ref.getPixel(xx, yy)
                val d = abs(Color.red(a) - Color.red(b)) + abs(Color.green(a) - Color.green(b)) + abs(Color.blue(a) - Color.blue(b))
                if (d < mejor) mejor = d
            }
            total++
            if (mejor > 60) { distintos++; diff.setPixel(x, y, Color.RED) } else diff.setPixel(x, y, Color.WHITE)
        }
        FileOutputStream(File(salida, "diff.png")).use { diff.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val fraccion = distintos.toDouble() / total
        File(salida, "resultado.txt").writeText("pixelesDistintos=$distintos de $total (${fraccion * 100}%)\n")
        println("RESULTADO pixelesDistintos=$distintos de $total (${fraccion * 100}%)")
        assertTrue("el gráfico se aleja de la referencia: $fraccion", fraccion < 0.002)
    }

    @Test
    fun otrosEstados() {
        render(RingData("Hoy", 0f, 0f, 0f, 0f, "0", "0"), "vacio")
        render(RingData("Hoy", 0f, 0f, 0f, 5f, "0", "5"), "sin_hechas")
        render(RingData("Hoy", 1f, 2f, 1f, 4f, "4", "4"), "completo")
        render(RingData("Día 3", 2f, 0f, 0f, 6f, "2", "6"), "solo_manana")
        render(RingData("Día 3", 0f, 0f, 1f, 7f, "1", "7"), "solo_noche")
        render(RingData("Hoy", 1f, 1f, 1f, 12f, "3", "12"), "tres_chicos")
    }
}
