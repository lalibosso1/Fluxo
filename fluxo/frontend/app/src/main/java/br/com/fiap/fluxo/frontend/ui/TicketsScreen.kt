package br.com.fiap.fluxo.frontend.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.fiap.fluxo.frontend.data.AtendimentoCriadoDto
import br.com.fiap.fluxo.frontend.data.AtendimentoDto
import br.com.fiap.fluxo.frontend.ui.theme.FluxoBorder
import br.com.fiap.fluxo.frontend.ui.theme.FluxoCard
import br.com.fiap.fluxo.frontend.ui.theme.FluxoGreen
import br.com.fiap.fluxo.frontend.ui.theme.FluxoGreenDark
import br.com.fiap.fluxo.frontend.ui.theme.FluxoInk
import br.com.fiap.fluxo.frontend.ui.theme.FluxoMuted
import br.com.fiap.fluxo.frontend.ui.theme.FluxoRed

@Composable
fun TicketsScreen(
    tickets: List<AtendimentoCriadoDto>,
    busy: Boolean,
    onRefresh: () -> Unit,
    onOpen: (Int) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .padding(top = 14.dp)
    ) {
        Text("ACOMPANHAMENTO", style = MaterialTheme.typography.labelLarge, color = FluxoGreen)
        Spacer(Modifier.height(6.dp))
        Text("Minhas senhas", style = MaterialTheme.typography.headlineSmall, color = FluxoInk)
        Spacer(Modifier.height(8.dp))
        Text("Acompanhe sua posição e previsão de atendimento.", color = FluxoMuted)
        Spacer(Modifier.height(20.dp))

        if (tickets.isEmpty() && !busy) {
            EmptyCard(
                "Você ainda não tem senhas",
                "Escolha uma unidade e retire sua primeira senha digital.",
                "Atualizar",
                onRefresh
            )
        }
        tickets.forEach { ticket ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = FluxoCard),
                border = BorderStroke(1.dp, FluxoBorder),
                onClick = { onOpen(ticket.id) }
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(ticket.numeroSenha, style = MaterialTheme.typography.titleLarge, color = FluxoInk)
                        Text(statusLabel(ticket.status), color = FluxoMuted)
                    }
                    Text("Ver fila  ›", color = FluxoGreenDark, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        OutlinedButton(
            onClick = onRefresh,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Atualizar senhas", color = FluxoGreenDark) }
    }
}

@Composable
fun TicketDetailScreen(
    ticket: AtendimentoDto?,
    busy: Boolean,
    onRefresh: () -> Unit,
    onCancel: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .padding(top = 14.dp)
    ) {
        TextButton(onClick = onBack) { Text("‹  Minhas senhas", color = FluxoGreenDark) }
        Spacer(Modifier.height(8.dp))
        Text("SUA SENHA", style = MaterialTheme.typography.labelLarge, color = FluxoGreen)
        Spacer(Modifier.height(2.dp))
        Text("ID: ${ticket?.id}", style = MaterialTheme.typography.labelSmall, color = FluxoGreen)
        Spacer(Modifier.height(6.dp))
        Text("Acompanhe sua vez.", style = MaterialTheme.typography.headlineSmall, color = FluxoInk)
        Spacer(Modifier.height(20.dp))

        if (ticket == null) {
            EmptyCard("Senha indisponível", "Não foi possível carregar os detalhes.", "Tentar novamente", onRefresh)
            return
        }

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = FluxoGreenDark)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("NÚMERO DA SENHA", color = FluxoCard.copy(alpha = 0.75f))
                Spacer(Modifier.height(12.dp))
                Text(ticket.numeroSenha, color = FluxoCard, style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(12.dp))
                Text(statusLabel(ticket.status), color = FluxoCard, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TicketMetric(
                Modifier.weight(1f),
                ticket.pessoasNaFrente.toString(),
                "pessoas à frente"
            )
            TicketMetric(
                Modifier.weight(1f),
                if (ticket.estimativaMinutos > 0) "~${ticket.estimativaMinutos} min" else "Sua vez",
                "tempo estimado"
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "A previsão pode mudar conforme o ritmo de atendimento da unidade.",
            style = MaterialTheme.typography.bodyMedium,
            color = FluxoMuted
        )
        Spacer(Modifier.height(18.dp))
        OutlinedButton(
            onClick = onRefresh,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Atualizar posição", color = FluxoGreenDark) }
        if (ticket.status == "AGUARDANDO") {
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onCancel, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text("Cancelar senha", color = FluxoRed)
            }
        }
    }
}

@Composable
private fun TicketMetric(modifier: Modifier, value: String, label: String) {
    Card(
        modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = FluxoCard),
        border = BorderStroke(1.dp, FluxoBorder)
    ) {
        Column(Modifier.padding(17.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = FluxoGreenDark)
            Spacer(Modifier.height(5.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = FluxoMuted)
        }
    }
}

fun statusLabel(status: String): String = when (status.uppercase()) {
    "AGUARDANDO" -> "Aguardando"
    "CHAMADO" -> "Chamado"
    "EM_ATENDIMENTO" -> "Em atendimento"
    "FINALIZADO" -> "Finalizado"
    "CANCELADO" -> "Cancelado"
    else -> status.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
}
