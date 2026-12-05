package br.com.fiap.fluxo.frontend.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.fiap.fluxo.frontend.data.OcupacaoDto
import br.com.fiap.fluxo.frontend.data.UnidadeDto
import br.com.fiap.fluxo.frontend.data.UnidadeServicoDto
import br.com.fiap.fluxo.frontend.ui.theme.FluxoBorder
import br.com.fiap.fluxo.frontend.ui.theme.FluxoCard
import br.com.fiap.fluxo.frontend.ui.theme.FluxoGreen
import br.com.fiap.fluxo.frontend.ui.theme.FluxoGreenDark
import br.com.fiap.fluxo.frontend.ui.theme.FluxoInk
import br.com.fiap.fluxo.frontend.ui.theme.FluxoMint
import br.com.fiap.fluxo.frontend.ui.theme.FluxoMuted

@Composable
fun UnitsScreen(
    state: FluxoUiState,
    onRefresh: () -> Unit,
    onSelectUnit: (Int?) -> Unit,
    onCreateTicket: (Int) -> Unit
) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp).padding(top = 20.dp, bottom = 24.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("FLUXO · SERVIÇOS PÚBLICOS", style = MaterialTheme.typography.labelLarge, color = FluxoGreen)
                Spacer(Modifier.height(6.dp))
                Text("Unidades próximas", style = MaterialTheme.typography.headlineSmall, color = FluxoInk)
            }
            TextButton(onClick = onRefresh) { Text("Atualizar", color = FluxoGreenDark) }
        }
        Spacer(Modifier.height(8.dp))
        Text("Escolha onde quer ser atendido.", color = FluxoMuted)
        Spacer(Modifier.height(20.dp))

        if (state.units.isEmpty() && !state.isLoading) {
            EmptyCard(
                title = "Nenhuma unidade encontrada",
                detail = "Tente atualizar a lista quando a API estiver disponível.",
                action = "Tentar novamente",
                onAction = onRefresh
            )
        }

        state.units.forEach { unit ->
            UnitCard(
                unit = unit,
                occupancy = state.occupancy[unit.id],
                expanded = state.selectedUnitId == unit.id,
                onToggle = { onSelectUnit(if (state.selectedUnitId == unit.id) null else unit.id) },
                onCreateTicket = onCreateTicket
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun UnitCard(
    unit: UnidadeDto,
    occupancy: OcupacaoDto?,
    expanded: Boolean,
    onToggle: () -> Unit,
    onCreateTicket: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = FluxoCard),
        border = BorderStroke(1.dp, FluxoBorder)
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                androidx.compose.foundation.layout.Box(
                    Modifier.size(44.dp).background(FluxoMint, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⌖", fontSize = 24.sp, color = FluxoGreenDark)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(unit.nome, style = MaterialTheme.typography.titleMedium, color = FluxoInk)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        listOf(unit.endereco, unit.bairro, unit.cidade)
                            .filter(String::isNotBlank).joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = FluxoMuted
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OccupancyBadge(occupancy, unit.capacidadeMaxima)
                Spacer(Modifier.width(8.dp))
                Text(
                    unit.horarioFuncionamento.ifBlank { "Horário não informado" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = FluxoMuted
                )
            }
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = onToggle,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (expanded) "Fechar serviços" else "Ver serviços", color = FluxoGreenDark)
            }
            if (expanded) {
                Spacer(Modifier.height(10.dp))
                if (unit.servicos.isEmpty()) {
                    Text("Esta unidade não tem serviços disponíveis no momento.", color = FluxoMuted)
                } else {
                    unit.servicos.forEach { ServiceRow(it, onCreateTicket) }
                }
            }
        }
    }
}
