package br.com.fiap.fluxo.frontend.ui

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import br.com.fiap.fluxo.frontend.ui.theme.FluxoCard

@Composable
fun FluxoNavigationBar(
    current: AppScreen,
    isAdmin: Boolean,
    onNavigate: (AppScreen) -> Unit,
    onSignOut: () -> Unit
) {
    NavigationBar(containerColor = FluxoCard) {
        NavigationBarItem(
            selected = current == AppScreen.UNITS,
            onClick = { onNavigate(AppScreen.UNITS) },
            icon = { Text("⌂", fontSize = 21.sp) },
            label = { Text("Unidades") }
        )
        NavigationBarItem(
            selected = current == AppScreen.TICKETS || current == AppScreen.TICKET_DETAIL,
            onClick = { onNavigate(AppScreen.TICKETS) },
            icon = { Text("▤", fontSize = 19.sp) },
            label = { Text("Minhas senhas") }
        )
        if (isAdmin) {
            NavigationBarItem(
                selected = current == AppScreen.ADMIN,
                onClick = { onNavigate(AppScreen.ADMIN) },
                icon = { Text("◫", fontSize = 19.sp) },
                label = { Text("Atendente") }
            )
        }
        NavigationBarItem(
            selected = false,
            onClick = onSignOut,
            icon = { Text("↪", fontSize = 19.sp) },
            label = { Text("Sair") }
        )
    }
}
