package app.plantilla.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun Tarjeta(modifier: Modifier = Modifier, resaltada: Boolean = false, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Paleta.Tarjeta,
        border = BorderStroke(if (resaltada) 2.dp else 1.dp, if (resaltada) Paleta.Violeta else Paleta.VioletaClaro),
        content = content,
    )
}

@Composable
fun Casilla(marcada: Boolean, onCambio: (Boolean) -> Unit) {
    Checkbox(
        checked = marcada,
        onCheckedChange = onCambio,
        colors = CheckboxDefaults.colors(
            checkedColor = Paleta.Violeta,
            uncheckedColor = Paleta.Violeta,
            checkmarkColor = Paleta.SobreVioleta,
        ),
    )
}

@Composable
fun BotonTexto(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier = modifier) {
        Text(texto, style = MaterialTheme.typography.labelLarge, color = Paleta.Violeta)
    }
}

@Composable
fun Encabezado(titulo: String, subtitulo: String? = null, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(titulo, style = MaterialTheme.typography.headlineMedium, color = Paleta.Texto)
        if (subtitulo != null) {
            Text(subtitulo, style = MaterialTheme.typography.bodyLarge, color = Paleta.TextoSuave)
        }
    }
}

val LeyendaDia = listOf(
    Paleta.Rosa to "Mañana",
    Paleta.Azul to "Tarde",
    Paleta.Amarillo to "Noche",
    Paleta.Lila to "Falta",
)

val LeyendaGastos = listOf(
    Paleta.Rosa to "Comida",
    Paleta.Azul to "Transporte",
    Paleta.Amarillo to "Compras y paseos",
    Paleta.Lila to "Queda",
)

@Composable
fun Leyenda(items: List<Pair<Color, String>> = LeyendaDia, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        items.forEach { (color, texto) -> PuntoLeyenda(color, texto) }
    }
}

@Composable
private fun PuntoLeyenda(color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Spacer(Modifier.size(10.dp).background(color, CircleShape))
        Spacer(Modifier.size(6.dp))
        Text(texto, style = MaterialTheme.typography.labelMedium, color = Paleta.TextoSuave)
    }
}

