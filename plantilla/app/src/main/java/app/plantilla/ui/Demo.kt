package app.plantilla.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.plantilla.chart.RingChart
import app.plantilla.chart.RingData

/** Pantalla de muestra con todos los componentes del sistema. Reemplazala por tu app. */
@Composable
fun Demo(modifier: Modifier = Modifier) {
    var marcada by remember { mutableStateOf(false) }
    var oscuroForzado by remember { mutableStateOf<Boolean?>(null) }
    Surface(modifier.fillMaxSize(), color = Paleta.Fondo) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Encabezado("Plantilla", "Sistema de diseño en acción")
            RingChart(
                datos = RingData(etiqueta = "Hoy", manana = 2f, tarde = 3f, noche = 1f, total = 8f, centro = "6", abajo = "8"),
                descripcion = "Hoy: 6 de 8",
                oscuro = Paleta.Oscuro,
            )
            Leyenda()
            Tarjeta(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Tarjeta", style = MaterialTheme.typography.titleMedium)
                    Text("Texto suave para detalles.", style = MaterialTheme.typography.bodyMedium, color = Paleta.TextoSuave)
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Casilla(marcada) { marcada = it }
                        Text("Casilla", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.weight(1f))
                        BotonTexto("Acción", { })
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
