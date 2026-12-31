package app.plantilla.chart

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Datos del gráfico: tres tramos de color (mañana, tarde, noche), el total y los textos del centro. */
data class RingData(
    val etiqueta: String,
    val manana: Float,
    val tarde: Float,
    val noche: Float,
    val total: Float,
    val centro: String,
    val abajo: String,
)

/** Colores del gráfico que cambian con el tema. Rosa, azul y amarillo (y sus paredes 3D) son siempre los mismos. */
data class PaletaGrafico(
    val lila: Int,
    val linea: Int,
    val etiqueta: Int,
    val numero: Int,
    val abajo: Int,
) {
    companion object {
        /** El calco de la imagen de referencia. */
        val Clara = PaletaGrafico(
            lila = Color.rgb(233, 223, 240), linea = Color.rgb(156, 104, 180),
            etiqueta = Color.rgb(74, 86, 85), numero = Color.rgb(36, 36, 36), abajo = Color.rgb(77, 89, 89),
        )
        /** Para fondo oscuro: sin tarjeta blanca, textos claros y anillo «falta» en violeta oscuro. */
        val Oscura = PaletaGrafico(
            lila = Color.rgb(52, 42, 70), linea = Color.rgb(201, 160, 220),
            etiqueta = Color.rgb(181, 174, 193), numero = Color.rgb(239, 234, 244), abajo = Color.rgb(205, 199, 215),
        )
    }
}

/**
 * Dibuja el anillo 3D calcado de la imagen de referencia (586 x 500).
 * Todas las medidas están en el espacio de diseño de la referencia y se escalan al ancho pedido.
 */
class RingChartRenderer(
    private val tipoNumero: Typeface,
    private val tipoTexto: Typeface,
) {
    companion object {
        const val ANCHO = 586f
        const val ALTO = 500f

        // Elipses medidas sobre la referencia.
        private const val CX = 296.75f
        private const val CY_BASE = 269.7f
        private const val ELEVACION = 19.5f
        private const val CY_CARA = CY_BASE - ELEVACION
        private const val RX_EXT = 224.75f
        private const val RX_INT = 169.9f
        private const val RY_EXT = 184.0f
        private const val RY_INT = 141.0f
        private const val RADIO_ESQUINA = 4f
        private const val GROSOR_BORDE = 1.6f

        // Separaciones entre tramos, en grados.
        private const val HUECO = 1.2f
        private const val HUECO_LILA_INICIO = 0.7f
        private const val HUECO_CIERRE = 2.0f

        private val LINEA = Color.rgb(156, 104, 180)
    }

    private class Pieza(
        val arriba: Int,
        val abajo: Int,
        val yArriba: Float,
        val yAbajo: Float,
        val pared: Int,
    )

    private val rosa = Pieza(Color.rgb(254, 164, 179), Color.rgb(230, 120, 138), 69f, 181f, Color.rgb(169, 62, 86))
    private val azul = Pieza(Color.rgb(153, 195, 254), Color.rgb(102, 155, 228), 181f, 437f, Color.rgb(51, 110, 181))
    private val amarillo = Pieza(Color.rgb(253, 218, 144), Color.rgb(230, 188, 97), 350f, 431f, Color.rgb(168, 117, 23))

    private val pincelRelleno = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val pincelBorde = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = GROSOR_BORDE
        strokeJoin = Paint.Join.ROUND
    }
    private val pincelTexto = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pincelLinea = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.9f
        strokeCap = Paint.Cap.ROUND
        color = LINEA
    }

    // Texto: tamaño y baseline salen de las cajas medidas en la referencia.
    private class MedidaTexto(val tamano: Float, val bajoBaseline: Float)

    private fun medir(tipo: Typeface, textoRef: String, arriba: Float, abajo: Float): MedidaTexto {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = tipo; textSize = 100f }
        val r = Rect()
        p.getTextBounds(textoRef, 0, textoRef.length, r)
        val tamano = 100f * (abajo - arriba) / r.height()
        return MedidaTexto(tamano, r.bottom * tamano / 100f)
    }

    private val medidaEtiqueta = medir(tipoTexto, "Calories", 182f, 203f)
    private val medidaNumero = medir(tipoNumero, "1260", 222f, 284f)
    private val medidaAbajo = medir(tipoTexto, "2000", 317f, 343f)

    /** Dibuja el gráfico ocupando [anchoPx] de ancho; el alto es anchoPx * 500 / 586. */
    fun draw(canvas: Canvas, anchoPx: Float, datos: RingData, paleta: PaletaGrafico = PaletaGrafico.Clara) {
        val escala = anchoPx / ANCHO
        canvas.save()
        canvas.scale(escala, escala)
        dibujarAnillo(canvas, datos, paleta)
        dibujarTextos(canvas, datos, paleta)
        canvas.restore()
    }

    // ---------- anillo ----------

    private fun dibujarAnillo(canvas: Canvas, d: RingData, paleta: PaletaGrafico) {
        val total = d.total
        val valores = floatArrayOf(max(0f, d.manana), max(0f, d.tarde), max(0f, d.noche))
        val hecho = valores.sum()
        val hayHecho = total > 0f && hecho > 0f
        val consumido = if (total > 0f) min(1f, hecho / total) * 360f else 0f

        // Tramo de fondo (lo que falta): plano, sobre la base.
        if (!hayHecho) {
            canvas.drawPath(anilloCompleto(CY_BASE), pincelRelleno.apply { shader = null; color = paleta.lila })
        } else if (consumido < 359.5f) {
            val ini = consumido + HUECO_LILA_INICIO
            val fin = 360f - HUECO_CIERRE
            if (fin - ini > 0.6f) {
                canvas.drawPath(sector(CY_BASE, ini, fin), pincelRelleno.apply { shader = null; color = paleta.lila })
            }
        }
        if (!hayHecho) return

        // Tramos de color, con sus límites acumulados.
        val piezas = listOf(rosa, azul, amarillo)
        val limites = FloatArray(4)
        for (i in 0..2) limites[i + 1] = limites[i] + valores[i] / total * 360f
        val usadas = (0..2).filter { valores[it] > 0f }
        val hayLila = consumido < 359.5f
        val trazos = HashMap<Int, Path>()
        for ((orden, i) in usadas.withIndex()) {
            val primera = orden == 0
            val ultima = orden == usadas.size - 1
            val ini = limites[i] + if (primera) 0f else HUECO
            val fin = limites[i + 1] - when {
                !ultima -> HUECO
                hayLila -> 0f
                else -> HUECO_CIERRE
            }
            if (fin - ini > 0.6f) trazos[i] = sector(CY_CARA, ini, fin)
        }
        // Orden de dibujo de la referencia: amarillo, rosa y azul al frente.
        for (i in intArrayOf(2, 0, 1)) {
            val trazo = trazos[i] ?: continue
            dibujarBloque(canvas, trazo, piezas[i])
        }
    }

    private fun dibujarBloque(canvas: Canvas, cara: Path, pieza: Pieza) {
        // Pared: la cara barrida hacia abajo hasta la base, como un solo trazo
        // (así el suavizado de bordes no deja rayas).
        val pared = Path()
        var dy = 0f
        while (dy < ELEVACION) {
            pared.addPath(cara, 0f, dy)
            dy += 1f
        }
        pared.addPath(cara, 0f, ELEVACION)
        pincelRelleno.shader = null
        pincelRelleno.color = pieza.pared
        canvas.drawPath(pared, pincelRelleno)
        // Cara superior con degradé vertical y borde del color de la pared.
        pincelRelleno.shader = LinearGradient(0f, pieza.yArriba, 0f, pieza.yAbajo, pieza.arriba, pieza.abajo, Shader.TileMode.CLAMP)
        canvas.drawPath(cara, pincelRelleno)
        pincelRelleno.shader = null
        pincelBorde.color = pieza.pared
        canvas.drawPath(cara, pincelBorde)
    }

    private fun punto(cx: Float, cy: Float, rx: Float, ry: Float, grados: Float): PointF {
        val t = grados * PI / 180.0
        return PointF((cx + rx * sin(t)).toFloat(), (cy - ry * cos(t)).toFloat())
    }

    private fun lerp(a: PointF, b: PointF, distancia: Float): PointF {
        val largo = hypot(b.x - a.x, b.y - a.y)
        val k = if (largo == 0f) 0f else min(0.5f, distancia / largo)
        return PointF(a.x + (b.x - a.x) * k, a.y + (b.y - a.y) * k)
    }

    /** Variación angular (en grados) que equivale a [largo] px sobre la elipse en [grados]. */
    private fun deltaGrados(rx: Float, ry: Float, grados: Float, largo: Float): Float {
        val t = grados * PI / 180.0
        val velocidad = hypot(rx * cos(t), ry * sin(t)).toFloat() // px por radián
        return (largo / velocidad * 180.0 / PI).toFloat()
    }

    private fun anilloCompleto(cy: Float): Path = Path().apply {
        fillType = Path.FillType.EVEN_ODD
        addOval(RectF(CX - RX_EXT, cy - RY_EXT, CX + RX_EXT, cy + RY_EXT), Path.Direction.CW)
        addOval(RectF(CX - RX_INT, cy - RY_INT, CX + RX_INT, cy + RY_INT), Path.Direction.CW)
    }

    /** Sector de anillo elíptico entre [a0] y [a1] (grados desde las 12, hacia la derecha), con esquinas redondeadas. */
    private fun sector(cy: Float, a0: Float, a1: Float): Path {
        val r = min(RADIO_ESQUINA, (a1 - a0) * 0.2f) // esquinas más chicas en tramos finitos
        val radio = max(0.5f, r)
        fun ext(g: Float) = punto(CX, cy, RX_EXT, RY_EXT, g)
        fun int(g: Float) = punto(CX, cy, RX_INT, RY_INT, g)

        val dExt0 = deltaGrados(RX_EXT, RY_EXT, a0, radio)
        val dExt1 = deltaGrados(RX_EXT, RY_EXT, a1, radio)
        val dInt0 = deltaGrados(RX_INT, RY_INT, a0, radio)
        val dInt1 = deltaGrados(RX_INT, RY_INT, a1, radio)

        val p = Path()
        // Arco exterior.
        val s0 = a0 + dExt0
        val s1 = a1 - dExt1
        val pasos = max(2, ceil((s1 - s0) / 0.5f).toInt())
        for (i in 0..pasos) {
            val g = s0 + (s1 - s0) * i / pasos
            val q = ext(g)
            if (i == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y)
        }
        // Esquina exterior del final y borde del final.
        val e1 = ext(a1)
        val i1 = int(a1)
        val f1 = lerp(e1, i1, radio)
        p.quadTo(e1.x, e1.y, f1.x, f1.y)
        val g1 = lerp(i1, e1, radio)
        p.lineTo(g1.x, g1.y)
        val h1 = int(a1 - dInt1)
        p.quadTo(i1.x, i1.y, h1.x, h1.y)
        // Arco interior, de vuelta.
        val t0 = a0 + dInt0
        val t1 = a1 - dInt1
        val pasosInt = max(2, ceil((t1 - t0) / 0.5f).toInt())
        for (i in pasosInt downTo 0) {
            val g = t0 + (t1 - t0) * i / pasosInt
            val q = int(g)
            p.lineTo(q.x, q.y)
        }
        // Esquina interior del inicio y borde del inicio.
        val e0 = ext(a0)
        val i0 = int(a0)
        val j0 = lerp(i0, e0, radio)
        p.quadTo(i0.x, i0.y, j0.x, j0.y)
        val k0 = lerp(e0, i0, radio)
        p.lineTo(k0.x, k0.y)
        val inicioExt = ext(a0 + dExt0)
        p.quadTo(e0.x, e0.y, inicioExt.x, inicioExt.y)
        p.close()
        return p
    }

    // ---------- textos ----------

    private fun dibujarTextos(canvas: Canvas, d: RingData, paleta: PaletaGrafico) {
        pincelLinea.color = paleta.linea
        canvas.drawLine(232f, 301.5f, 362f, 301.5f, pincelLinea)
        texto(canvas, d.etiqueta, tipoTexto, medidaEtiqueta, 203f, paleta.etiqueta)
        texto(canvas, d.centro, tipoNumero, medidaNumero, 284f, paleta.numero)
        texto(canvas, d.abajo, tipoTexto, medidaAbajo, 343f, paleta.abajo)
    }

    private fun texto(canvas: Canvas, s: String, tipo: Typeface, m: MedidaTexto, bordeInferior: Float, color: Int) {
        pincelTexto.typeface = tipo
        pincelTexto.textSize = m.tamano
        pincelTexto.color = color
        val ancho = pincelTexto.measureText(s)
        canvas.drawText(s, 297f - ancho / 2f, bordeInferior - m.bajoBaseline, pincelTexto)
    }
}
