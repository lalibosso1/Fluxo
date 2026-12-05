package br.com.fiap.fluxo.frontend.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.fiap.fluxo.frontend.data.OcupacaoDto
import br.com.fiap.fluxo.frontend.data.UnidadeServicoDto
import br.com.fiap.fluxo.frontend.ui.theme.FluxoGreen
import br.com.fiap.fluxo.frontend.ui.theme.FluxoGreenDark
import br.com.fiap.fluxo.frontend.ui.theme.FluxoMint
import br.com.fiap.fluxo.frontend.ui.theme.FluxoMuted
import br.com.fiap.fluxo.frontend.ui.theme.FluxoRed
import br.com.fiap.fluxo.frontend.ui.theme.FluxoPaper

@Composable
fun OccupancyBadge(occupancy: OcupacaoDto?, capacity: Int) {
    val count = occupancy?.ocupacaoAtual
    val isFull = occupancy?.alerta == true ||
        (count != null && capacity > 0 && count / capacity * 100 >= 80)
    val label = when {
        count == null -> "Lotação indisponível"
        isFull -> "Lotação alta"
        count / maxOf(capacity, 1) * 100 >= 50 -> "Movimento moderado"
        else -> "Pouco movimento"
    }
    val color = if (isFull) FluxoRed else FluxoGreen
    val tint = if (isFull) Color(0xFFF8E8E3) else FluxoMint

    Surface(color = tint, shape = RoundedCornerShape(50)) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(7.dp).background(color, CircleShape))
            Spacer(Modifier.width(6.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = color)
        }
    }
}

@Composable
fun ServiceRow(service: UnidadeServicoDto, onCreateTicket: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .padding(top = 10.dp)
            .background(FluxoPaper, RoundedCornerShape(15.dp))
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(service.nome, fontWeight = FontWeight.SemiBold)
            Text(
                service.descricao?.takeIf(String::isNotBlank)
                    ?: "Tempo médio: ${service.duracaoMediaMinutos} min",
                style = MaterialTheme.typography.bodyMedium,
                color = FluxoMuted
            )
        }
        TextButton(onClick = { onCreateTicket(service.id) }) {
            Text("Retirar senha", color = FluxoGreenDark, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun EmptyCard(title: String, detail: String, action: String, onAction: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E5DC))
    ) {
        Column(Modifier.fillMaxWidth().padding(22.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = FluxoMuted)
            TextButton(onClick = onAction) { Text(action, color = FluxoGreenDark) }
        }
    }
}
