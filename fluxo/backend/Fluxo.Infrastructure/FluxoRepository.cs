using Fluxo.Core;
using Microsoft.EntityFrameworkCore;

namespace Fluxo.Infrastructure;

public sealed class FluxoRepository(FluxoDbContext db) : IFluxoRepository
{
    public Task<Usuario?> UsuarioPorEmail(string email) =>
        db.Usuarios.SingleOrDefaultAsync(x => x.Email == email && x.Ativo == 1);

    public Task<bool> EmailExiste(string email) => db.Usuarios.AnyAsync(x => x.Email == email);

    public Task<Usuario?> UsuarioPorId(int id) => db.Usuarios.FindAsync(id).AsTask();

    public async Task CriarUsuario(Usuario u)
    {
        db.Usuarios.Add(u);
        await db.SaveChangesAsync();
    }

    public Task<List<Unidade>> ListarUnidades() =>
        db
            .Unidades.Where(x => x.Ativa == 1)
            .Include(x => x.Servicos.Where(s => s.Ativo == 1))
                .ThenInclude(x => x.Servico)
            .ToListAsync();

    public Task<Unidade?> ObterUnidade(int id) =>
        db
            .Unidades.Where(x => x.Id == id && x.Ativa == 1)
            .Include(x => x.Servicos.Where(s => s.Ativo == 1))
                .ThenInclude(x => x.Servico)
            .SingleOrDefaultAsync();

    public Task<UnidadeServico?> ObterVinculo(int id) =>
        db
            .UnidadeServicos.Include(x => x.Servico)
            .Include(x => x.Unidade)
            .SingleOrDefaultAsync(x => x.Id == id && x.Ativo == 1);

    public Task<Atendimento?> ObterAtendimento(int id) =>
        db
            .Atendimentos.Include(x => x.UnidadeServico)
                .ThenInclude(x => x.Servico)
            .SingleOrDefaultAsync(x => x.Id == id);

    public Task<List<Atendimento>> MinhasSenhas(int uid) =>
        db
            .Atendimentos.Where(x =>
                x.UsuarioId == uid && x.Status != "FINALIZADO" && x.Status != "CANCELADO"
            )
            .OrderByDescending(x => x.CriadoEm)
            .ToListAsync();

    public async Task<int> ProximoNumero(int vid, string prefixo)
    {
        var codigos = await db
            .Atendimentos.Where(x => x.UnidadeServicoId == vid)
            .Select(x => x.NumeroSenha)
            .ToListAsync();
        return codigos
                .Select(x => int.TryParse(x.Split('-').Last(), out var n) ? n : 0)
                .DefaultIfEmpty()
                .Max() + 1;
    }

    public Task<List<Atendimento>> Aguardando(int vid) =>
        db
            .Atendimentos.Where(x => x.UnidadeServicoId == vid && x.Status == "AGUARDANDO")
            .OrderBy(x => x.CriadoEm)
            .ToListAsync();

    public async Task SalvarAtendimento(Atendimento a, string evento)
    {
        db.Atendimentos.Add(a);
        await db.SaveChangesAsync();
        db.Eventos.Add(
            new EventoFila
            {
                AtendimentoId = a.Id,
                TipoEvento = evento,
                DataHora = DateTime.Now,
            }
        );
        await db.SaveChangesAsync();
    }

    public async Task AtualizarAtendimento(Atendimento a, string evento)
    {
        a.AtualizadoEm = DateTime.Now;
        db.Eventos.Add(
            new EventoFila
            {
                AtendimentoId = a.Id,
                TipoEvento = evento,
                DataHora = DateTime.Now,
            }
        );
        await db.SaveChangesAsync();
    }

    public Task<Sensor?> ObterSensor(string hw) =>
        db
            .Sensores.Include(x => x.Unidade)
            .SingleOrDefaultAsync(x => x.IdentificadorHardware == hw && x.Ativo == 1);

    public Task<List<LeituraSensor>> LeiturasDaUnidade(int uid) =>
        db
            .Leituras.Include(x => x.Sensor)
            .Where(x => x.Sensor.UnidadeId == uid && x.Sensor.TipoSensor == "OCUPACAO_PESSOAS")
            .OrderByDescending(x => x.DataHora)
            .Take(20)
            .ToListAsync();

    public async Task SalvarLeitura(LeituraSensor l)
    {
        db.Leituras.Add(l);
        await db.SaveChangesAsync();
    }
}
