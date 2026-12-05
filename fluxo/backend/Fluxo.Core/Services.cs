namespace Fluxo.Core;

public sealed class AuthService(IFluxoRepository repo) : IAuthService
{
    public async Task<(Usuario?, string?)> Registrar(string nome, string email, string senha)
    {
        if (await repo.EmailExiste(email))
            return (null, "Este e-mail já está cadastrado.");
        var u = new Usuario
        {
            Nome = nome.Trim(),
            Email = email.Trim().ToLowerInvariant(),
            SenhaHash = BCrypt.Net.BCrypt.HashPassword(senha, 12),
            Perfil = "CIDADAO",
            Ativo = 1,
            CriadoEm = DateTime.Now,
        };
        await repo.CriarUsuario(u);
        return (u, null);
    }

    public async Task<(Usuario?, string?)> Login(string email, string senha)
    {
        var u = await repo.UsuarioPorEmail(email.Trim().ToLowerInvariant());
        return u is null || !BCrypt.Net.BCrypt.Verify(senha, u.SenhaHash)
            ? (null, "E-mail ou senha inválidos.")
            : (u, null);
    }
}

public sealed class AtendimentoService(IFluxoRepository repo) : IAtendimentoService
{
    public async Task<(Atendimento?, string?)> Criar(int uid, int vinculoId)
    {
        var v = await repo.ObterVinculo(vinculoId);
        if (v is null)
            return (null, "Unidade/serviço não encontrado.");
        var n = await repo.ProximoNumero(vinculoId, v.Servico.PrefixoSenha);
        var a = new Atendimento
        {
            UsuarioId = uid,
            UnidadeServicoId = vinculoId,
            NumeroSenha = $"{v.Servico.PrefixoSenha}-{n:0000}",
            Status = "AGUARDANDO",
            CriadoEm = DateTime.Now,
            AtualizadoEm = DateTime.Now,
        };
        await repo.SalvarAtendimento(a, "CRIADA");
        return (a, null);
    }

    public async Task<(object?, string?)> Consultar(int id, int uid, bool admin)
    {
        var a = await repo.ObterAtendimento(id);
        if (a is null)
            return (null, "Senha não encontrada.");
        if (!admin && a.UsuarioId != uid)
            return (null, "Você não tem acesso a esta senha.");
        var frente = (await repo.Aguardando(a.UnidadeServicoId)).Count(x =>
            x.CriadoEm < a.CriadoEm
        );
        return (
            new
            {
                a.Id,
                a.NumeroSenha,
                a.Status,
                a.CriadoEm,
                PessoasNaFrente = frente,
                EstimativaMinutos = frente * a.UnidadeServico.Servico.DuracaoMediaMinutos,
            },
            null
        );
    }

    public async Task<(bool, string?)> Cancelar(int id, int uid, bool admin)
    {
        var a = await repo.ObterAtendimento(id);
        if (a is null)
            return (false, "Senha não encontrada.");
        if (!admin && a.UsuarioId != uid)
            return (false, "Você não tem acesso a esta senha.");
        if (a.Status == "CANCELADO")
            return (true, null);
        if (a.Status != "AGUARDANDO")
            return (false, "Somente senhas aguardando podem ser canceladas.");
        a.Status = "CANCELADO";
        await repo.AtualizarAtendimento(a, "CANCELADA");
        return (true, null);
    }

    public async Task<(Atendimento?, string?)> Chamar(int id)
    {
        var a = await repo.ObterAtendimento(id);
        if (a is null)
            return (null, "Senha não encontrada.");
        if (a.Status != "AGUARDANDO")
            return (null, "A senha não está aguardando.");
        a.Status = "CHAMADO";
        await repo.AtualizarAtendimento(a, "CHAMADA");
        return (a, null);
    }

    public async Task<(Atendimento?, string?)> Finalizar(int id)
    {
        var a = await repo.ObterAtendimento(id);
        if (a is null)
            return (null, "Senha não encontrada.");
        if (a.Status == "FINALIZADO")
            return (a, null);
        if (a.Status != "CHAMADO" && a.Status != "EM_ATENDIMENTO")
            return (null, "A senha precisa estar chamada ou em atendimento.");
        a.Status = "FINALIZADO";
        await repo.AtualizarAtendimento(a, "ATENDIMENTO_FINALIZADO");
        return (a, null);
    }
}

public sealed class SensorService(IFluxoRepository repo) : ISensorService
{
    public async Task<(LeituraSensor?, string?)> Registrar(
        string hardware,
        decimal valor,
        string unidade
    )
    {
        var s = await repo.ObterSensor(hardware);
        if (s is null)
            return (null, "Sensor não encontrado ou inativo.");
        var alerta =
            s.TipoSensor == "TEMPERATURA_AMBIENTE"
                ? (valor > s.LimiteAlerta || valor < 18)
                : valor >= s.LimiteAlerta;
        var l = new LeituraSensor
        {
            SensorId = s.Id,
            ValorMedido = valor,
            UnidadeMedida = unidade,
            AlertaDisparado = alerta ? 1 : 0,
            DataHora = DateTime.Now,
        };
        await repo.SalvarLeitura(l);
        return (l, null);
    }

    public Task<List<LeituraSensor>> Ocupacao(int unidadeId) => repo.LeiturasDaUnidade(unidadeId);
}
