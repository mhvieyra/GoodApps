package app.plantilla.chart

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.content.res.ResourcesCompat
import app.plantilla.R

/** Aire de la imagen de referencia que no se dibuja en pantalla (en unidades de diseño). */
private const val RECORTE_ARRIBA = 50f
private const val RECORTE_ABAJO = 40f

@Composable
fun RingChart(datos: RingData, descripcion: String, modifier: Modifier = Modifier, oscuro: Boolean = false) {
    val contexto = LocalContext.current
    val renderer = remember {
        RingChartRenderer(
            tipoNumero = ResourcesCompat.getFont(contexto, R.font.arg_pro_rounded_bold)!!,
            tipoTexto = ResourcesCompat.getFont(contexto, R.font.inter)!!,
        )
    }
    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(RingChartRenderer.ANCHO / (RingChartRenderer.ALTO - RECORTE_ARRIBA - RECORTE_ABAJO))
            .semantics { contentDescription = descripcion },
    ) {
        drawIntoCanvas { c ->
            // La imagen de referencia tiene aire arriba y abajo: se recorta para que no quede un hueco vacío.
            c.nativeCanvas.translate(0f, -RECORTE_ARRIBA * size.width / RingChartRenderer.ANCHO)
            renderer.draw(c.nativeCanvas, size.width, datos, if (oscuro) PaletaGrafico.Oscura else PaletaGrafico.Clara)
        }
    }
}
