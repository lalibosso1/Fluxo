package br.com.fiap.fluxo.frontend.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.fiap.fluxo.frontend.data.AuthResponse
import br.com.fiap.fluxo.frontend.data.FluxoApi
import br.com.fiap.fluxo.frontend.data.FluxoApiClient
import br.com.fiap.fluxo.frontend.data.LoginRequest
import br.com.fiap.fluxo.frontend.data.OcupacaoDto
import br.com.fiap.fluxo.frontend.data.RegisterRequest
import br.com.fiap.fluxo.frontend.data.SecureTokenStore
import br.com.fiap.fluxo.frontend.data.AtendimentoDto
import br.com.fiap.fluxo.frontend.data.AtendimentoCriadoDto
import br.com.fiap.fluxo.frontend.data.UnidadeDto
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Response

enum class AppScreen {
    AUTH,
    UNITS,
    TICKETS,
    TICKET_DETAIL,
    ADMIN
}

data class FluxoUiState(
    val screen: AppScreen = AppScreen.AUTH,
    val isRegistering: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val user: br.com.fiap.fluxo.frontend.data.UsuarioDto? = null,
    val units: List<UnidadeDto> = emptyList(),
    val occupancy: Map<Int, OcupacaoDto> = emptyMap(),
    val tickets: List<AtendimentoCriadoDto> = emptyList(),
    val selectedTicket: AtendimentoDto? = null,
    val selectedUnitId: Int? = null
)

class FluxoViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenStore = SecureTokenStore(application)
    private val api: FluxoApi = FluxoApiClient.get(application)
    private var sessionResumed = false
    private val _state = MutableStateFlow(FluxoUiState())
    val state: StateFlow<FluxoUiState> = _state.asStateFlow()

    init {
        if (tokenStore.read() != null) {
            _state.value = _state.value.copy(
                screen = AppScreen.UNITS,
                user = br.com.fiap.fluxo.frontend.data.UsuarioDto(perfil = tokenStore.readProfile() ?: "CIDADAO")
            )

        }
    }

    fun onLocalNetworkPermissionGranted() {
        if (sessionResumed) return
        sessionResumed = true
        if (tokenStore.read() != null) loadUnits()
    }

    fun toggleAuthMode() {
        _state.value = _state.value.copy(
            isRegistering = !_state.value.isRegistering,
            error = null
        )
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            showError("Informe seu e-mail e sua senha.")
            return
        }
        runRequest {
            val response = api.login(LoginRequest(email.trim(), password))
            val result = response.requireBody()
            acceptLogin(result)
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.length < 8) {
            showError("Preencha seus dados. A senha precisa ter pelo menos 8 caracteres.")
            return
        }
        runRequest {
            val response = api.register(RegisterRequest(name.trim(), email.trim(), password))
            response.requireBody()
            val login = api.login(LoginRequest(email.trim(), password)).requireBody()
            acceptLogin(login)
        }
    }

    private fun acceptLogin(response: AuthResponse) {
        tokenStore.save(response.token, response.usuario.perfil)
        _state.value = _state.value.copy(
            user = response.usuario,
            screen = AppScreen.UNITS,
            isLoading = false,
            error = null
        )
        loadUnits()
    }

    fun loadUnits() {
        runRequest {
            val units = api.listUnits().requireBody()
            val occupancyResults = coroutineScope {
                units.map { unit ->
                async {
                    runCatching { api.getOccupancy(unit.id).requireBody() }
                        .getOrNull()
                        ?.let { unit.id to it }
                }
            }.awaitAll().filterNotNull().toMap()
            }

            _state.value = _state.value.copy(
                units = units,
                occupancy = occupancyResults
            )
        }
    }

    fun selectUnit(unitId: Int?) {
        _state.value = _state.value.copy(selectedUnitId = unitId, error = null)
    }

    fun createTicket(unitServiceId: Int) {
        runRequest {
            val created = api.createTicket(mapOf("unidadeServicoId" to unitServiceId))
                .requireBody()
            val detail = api.getTicket(created.id).requireBody()
            _state.value = _state.value.copy(
                selectedTicket = detail,
                screen = AppScreen.TICKET_DETAIL
            )
            loadTickets()
        }
    }

    fun loadTickets() {
        runRequest {
            val tickets = api.myTickets().requireBody()
            _state.value = _state.value.copy(tickets = tickets)
        }
    }

    fun openTicket(ticketId: Int) {
        runRequest {
            _state.value = _state.value.copy(
                selectedTicket = api.getTicket(ticketId).requireBody(),
                screen = AppScreen.TICKET_DETAIL
            )
        }
    }

    fun refreshTicket() {
        val id = _state.value.selectedTicket?.id ?: return
        runRequest {
            _state.value = _state.value.copy(selectedTicket = api.getTicket(id).requireBody())
        }
    }

    fun cancelTicket() {
        val id = _state.value.selectedTicket?.id ?: return
        runRequest {
            api.cancelTicket(id).requireSuccessful()
            _state.value = _state.value.copy(
                selectedTicket = _state.value.selectedTicket?.copy(status = "CANCELADO"),
                error = null
            )
            loadTickets()
        }
    }

    fun adminCall(id: Int) {
        runRequest {
            api.callTicket(id).requireBody()
            _state.value = _state.value.copy(error = "Senha chamada com sucesso.")
        }
    }

    fun adminFinish(id: Int) {
        runRequest {
            api.finishTicket(id).requireBody()
            _state.value = _state.value.copy(error = "Atendimento finalizado.")
        }
    }

    fun navigate(screen: AppScreen) {
        _state.value = _state.value.copy(screen = screen, error = null)
        if (screen == AppScreen.TICKETS) loadTickets()
        if (screen == AppScreen.UNITS) loadUnits()
    }

    fun signOut() {
        tokenStore.clear()
        _state.value = FluxoUiState()
    }

    fun clearMessage() {
        _state.value = _state.value.copy(error = null)
    }

    private fun showError(message: String) {
        _state.value = _state.value.copy(error = message)
    }

    private fun runRequest(block: suspend () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                block()
            } catch (exception: Exception) {
                showError(exception.message ?: "NÃ£o foi possÃ­vel conectar Ã  API.")
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    private fun <T> Response<T>.requireBody(): T {
        requireSuccessful()
        return body() ?: error("A API retornou uma resposta vazia.")
    }

    private fun Response<*>.requireSuccessful() {
        if (isSuccessful) return
        val message = errorBody()?.string()?.let {
            runCatching { JSONObject(it).optString("mensagem") }.getOrNull()
        }
        error(message?.takeIf(String::isNotBlank) ?: "Erro HTTP ${code()}.")
    }
}
