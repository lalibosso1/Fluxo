package br.com.fiap.fluxo.frontend.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import br.com.fiap.fluxo.frontend.data.OcupacaoDto
import br.com.fiap.fluxo.frontend.data.UnidadeDto
import br.com.fiap.fluxo.frontend.ui.theme.FluxoGreen
import br.com.fiap.fluxo.frontend.ui.theme.FluxoGreenDark
import br.com.fiap.fluxo.frontend.ui.theme.FluxoInk
import br.com.fiap.fluxo.frontend.ui.theme.FluxoMuted

@Composable
fun AdminScreen(
    units: List<UnidadeDto>,
    occupancy: Map<Int, OcupacaoDto>,
    busy: Boolean,
    onCall: (Int) -> Unit,
    onFinish: (Int) -> Unit,
    onRefresh: () -> Unit
) {
    var ticketId by remember { mutableStateOf("") }
    val parsedId = ticketId.toIntOrNull()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(20.dp).padding(top = 14.dp)
    ) {
        Text("GESTÃO DA FILA", style = MaterialTheme.typography.labelLarge, color = FluxoGreen)
        Spacer(Modifier.height(6.dp))
        Text("Painel do atendente", style = MaterialTheme.typography.headlineSmall, color = FluxoInk)
        Spacer(Modifier.height(8.dp))
        Text("Informe o ID do atendimento para atualizar seu status.", color = FluxoMuted)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = ticketId,
            onValueChange = { ticketId = it.filter(Char::isDigit) },
            label = { Text("ID do atendimento") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { parsedId?.let(onCall) },
                enabled = !busy && parsedId != null,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Chamar senha") }
            OutlinedButton(
                onClick = { parsedId?.let(onFinish) },
                enabled = !busy && parsedId != null,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Finalizar", color = FluxoGreenDark) }
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Ocupação das unidades", style = MaterialTheme.typography.titleMedium, color = FluxoInk)
            TextButton(onClick = onRefresh) { Text("Atualizar", color = FluxoGreenDark) }
        }
        units.forEach { unit ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(unit.nome, modifier = Modifier.weight(1f), color = FluxoInk)
                OccupancyBadge(occupancy[unit.id], unit.capacidadeMaxima)
            }
        }
    }
}
