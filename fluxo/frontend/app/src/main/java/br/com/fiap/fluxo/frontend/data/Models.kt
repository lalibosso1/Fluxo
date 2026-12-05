package br.com.fiap.fluxo.frontend.data

data class LoginRequest(val email: String, val senha: String)
data class RegisterRequest(val nome: String, val email: String, val senha: String)

data class UsuarioDto(
    val id: Int = 0,
    val nome: String = "",
    val email: String = "",
    val perfil: String = "CIDADAO"
)

data class AuthResponse(
    val token: String,
    val expiraEm: String = "",
    val usuario: UsuarioDto
)

data class UnidadeDto(
    val id: Int,
    val nome: String,
    val endereco: String = "",
    val bairro: String = "",
    val cidade: String = "",
    val uf: String = "",
    val capacidadeMaxima: Int = 0,
    val horarioFuncionamento: String = "",
    val servicos: List<UnidadeServicoDto> = emptyList()
)

data class UnidadeServicoDto(
    val id: Int,
    val servicoId: Int = 0,
    val nome: String = "",
    val descricao: String? = null,
    val duracaoMediaMinutos: Int = 0,
    val guichesDisponiveis: Int = 0
)

data class OcupacaoDto(
    val unidadeId: Int = 0,
    val ocupacaoAtual: Double? = null,
    val unidadeMedida: String? = null,
    val alerta: Boolean = false,
    val capacidade: Int = 0,
    val atualizadoEm: String? = null
)

data class AtendimentoCriadoDto(
    val id: Int,
    val numeroSenha: String,
    val status: String,
    val criadoEm: String = ""
)

data class AtendimentoDto(
    val id: Int,
    val numeroSenha: String,
    val status: String,
    val criadoEm: String = "",
    val pessoasNaFrente: Int = 0,
    val estimativaMinutos: Int = 0
)

data class MensagemDto(val mensagem: String = "")
