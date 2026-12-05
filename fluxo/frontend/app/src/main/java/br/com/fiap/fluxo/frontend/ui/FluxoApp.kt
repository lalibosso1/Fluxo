package br.com.fiap.fluxo.frontend.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.com.fiap.fluxo.frontend.ui.theme.FluxoMuted
import br.com.fiap.fluxo.frontend.ui.theme.FluxoPaper

@Composable
fun FluxoApp(
    viewModel: FluxoViewModel,
    hasLocalNetworkPermission: Boolean,
    localNetworkPermissionDenied: Boolean,
    onRequestLocalNetworkPermission: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    if (!hasLocalNetworkPermission) {
        if (localNetworkPermissionDenied) {
            LocalNetworkPermissionScreen(onRequestLocalNetworkPermission)
        } else {
            Column(
                Modifier.fillMaxSize().background(FluxoPaper),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                CircularProgressIndicator()
                Text(
                    "Solicitando acesso à rede local…",
                    modifier = Modifier.padding(top = 16.dp),
                    color = FluxoMuted
                )
            }
        }
        return
    }

    LaunchedEffect(hasLocalNetworkPermission) {
        viewModel.onLocalNetworkPermissionGranted()
    }

    val snackbar = remember { SnackbarHostState() }
    val isAdmin = state.user?.perfil.equals("ADMIN", ignoreCase = true)

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = FluxoPaper,
        contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (state.screen != AppScreen.AUTH) {
                FluxoNavigationBar(
                    current = state.screen,
                    isAdmin = isAdmin,
                    onNavigate = viewModel::navigate,
                    onSignOut = viewModel::signOut
                )
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (state.screen) {
                AppScreen.AUTH -> AuthScreen(
                    isRegistering = state.isRegistering,
                    busy = state.isLoading,
                    onSubmit = viewModel::signIn,
                    onRegister = viewModel::register,
                    onToggle = viewModel::toggleAuthMode
                )
                AppScreen.UNITS -> UnitsScreen(
                    state,
                    viewModel::loadUnits,
                    viewModel::selectUnit,
                    viewModel::createTicket
                )
                AppScreen.TICKETS -> TicketsScreen(
                    state.tickets,
                    state.isLoading,
                    viewModel::loadTickets,
                    viewModel::openTicket
                )
                AppScreen.TICKET_DETAIL -> TicketDetailScreen(
                    state.selectedTicket,
                    state.isLoading,
                    viewModel::refreshTicket,
                    viewModel::cancelTicket
                ) { viewModel.navigate(AppScreen.TICKETS) }
                AppScreen.ADMIN -> AdminScreen(
                    state.units,
                    state.occupancy,
                    state.isLoading,
                    viewModel::adminCall,
                    viewModel::adminFinish,
                    viewModel::loadUnits
                )
            }
            if (state.isLoading) {
                Box(
                    Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(24.dp),
                        strokeWidth = 3.dp
                    )
                }
            }
        }
    }
}

