package br.com.fiap.fluxo.frontend.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.fiap.fluxo.frontend.ui.theme.FluxoGreenDark
import br.com.fiap.fluxo.frontend.ui.theme.FluxoInk
import br.com.fiap.fluxo.frontend.ui.theme.FluxoMuted

@Composable
fun LocalNetworkPermissionScreen(onRequestPermission: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        Text("Conexão com serviços locais", style = MaterialTheme.typography.headlineSmall, color = FluxoInk)
        Spacer(Modifier.height(12.dp))
        Text(
            "O Fluxo precisa acessar a rede local para conversar com a API de atendimento em execução no seu computador.",
            style = MaterialTheme.typography.bodyLarge,
            color = FluxoMuted
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onRequestPermission,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Permitir acesso à rede", color = FluxoGreenDark, fontWeight = FontWeight.SemiBold)
        }
    }
}
