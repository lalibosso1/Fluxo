namespace Fluxo.Core;

public sealed class Usuario
{
    public int Id { get; set; }
    public string Nome { get; set; } = "";
    public string Email { get; set; } = "";
    public string SenhaHash { get; set; } = "";
    public string Perfil { get; set; } = "CIDADAO";
    public int Ativo { get; set; } = 1;
    public DateTime CriadoEm { get; set; }
}

public sealed class Unidade
{
    public int Id { get; set; }
    public string Nome { get; set; } = "";
    public string Endereco { get; set; } = "";
    public string Bairro { get; set; } = "";
    public string Cidade { get; set; } = "";
    public string Uf { get; set; } = "SP";
    public int CapacidadeMaxima { get; set; }
    public string HorarioFuncionamento { get; set; } = "";
    public int Ativa { get; set; }
    public ICollection<UnidadeServico> Servicos { get; set; } = [];
}

public sealed class Servico
{
    public int Id { get; set; }
    public string Nome { get; set; } = "";
    public string? Descricao { get; set; }
    public int DuracaoMediaMinutos { get; set; }
    public string PrefixoSenha { get; set; } = "";
}

public sealed class UnidadeServico
{
    public int Id { get; set; }
    public int UnidadeId { get; set; }
    public int ServicoId { get; set; }
    public int GuichesDisponiveis { get; set; }
    public int Ativo { get; set; }
    public Unidade Unidade { get; set; } = null!;
    public Servico Servico { get; set; } = null!;
}

public sealed class Atendimento
{
    public int Id { get; set; }
    public int UsuarioId { get; set; }
    public int UnidadeServicoId { get; set; }
    public string NumeroSenha { get; set; } = "";
    public string Status { get; set; } = "AGUARDANDO";
    public DateTime CriadoEm { get; set; }
    public DateTime AtualizadoEm { get; set; }
    public Usuario Usuario { get; set; } = null!;
    public UnidadeServico UnidadeServico { get; set; } = null!;
}

public sealed class EventoFila
{
    public int Id { get; set; }
    public int AtendimentoId { get; set; }
    public string TipoEvento { get; set; } = "";
    public string? Observacao { get; set; }
    public DateTime DataHora { get; set; }
}

public sealed class Sensor
{
    public int Id { get; set; }
    public int UnidadeId { get; set; }
    public string IdentificadorHardware { get; set; } = "";
    public string TipoSensor { get; set; } = "";
    public decimal LimiteAlerta { get; set; }
    public int Ativo { get; set; }
    public Unidade Unidade { get; set; } = null!;
}

public sealed class LeituraSensor
{
    public int Id { get; set; }
    public int SensorId { get; set; }
    public decimal ValorMedido { get; set; }
    public string UnidadeMedida { get; set; } = "";
    public int AlertaDisparado { get; set; }
    public DateTime DataHora { get; set; }
    public Sensor Sensor { get; set; } = null!;
}

public interface IFluxoRepository
{
    Task<Usuario?> UsuarioPorEmail(string email);
    Task<bool> EmailExiste(string email);
    Task<Usuario?> UsuarioPorId(int id);
    Task CriarUsuario(Usuario usuario);
    Task<List<Unidade>> ListarUnidades();
    Task<Unidade?> ObterUnidade(int id);
    Task<UnidadeServico?> ObterVinculo(int id);
    Task<Atendimento?> ObterAtendimento(int id);
    Task<List<Atendimento>> MinhasSenhas(int usuarioId);
    Task<int> ProximoNumero(int vinculoId, string prefixo);
    Task<List<Atendimento>> Aguardando(int vinculoId);
    Task SalvarAtendimento(Atendimento atendimento, string evento);
    Task AtualizarAtendimento(Atendimento atendimento, string evento);
    Task<Sensor?> ObterSensor(string hardware);
    Task<List<LeituraSensor>> LeiturasDaUnidade(int unidadeId);
    Task SalvarLeitura(LeituraSensor leitura);
}

public interface IAuthService
{
    Task<(Usuario? User, string? Error)> Registrar(string nome, string email, string senha);
    Task<(Usuario? User, string? Error)> Login(string email, string senha);
}

public interface IAtendimentoService
{
    Task<(Atendimento? Item, string? Error)> Criar(int usuarioId, int unidadeServicoId);
    Task<(object? Item, string? Error)> Consultar(int id, int usuarioId, bool admin);
    Task<(bool Ok, string? Error)> Cancelar(int id, int usuarioId, bool admin);
    Task<(Atendimento? Item, string? Error)> Chamar(int id);
    Task<(Atendimento? Item, string? Error)> Finalizar(int id);
}

public interface ISensorService
{
    Task<(LeituraSensor? Item, string? Error)> Registrar(
        string hardware,
        decimal valor,
        string unidade
    );
    Task<List<LeituraSensor>> Ocupacao(int unidadeId);
}
