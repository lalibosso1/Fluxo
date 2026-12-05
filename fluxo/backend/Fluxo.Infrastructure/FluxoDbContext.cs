using Fluxo.Core;
using Microsoft.EntityFrameworkCore;

namespace Fluxo.Infrastructure;

public sealed class FluxoDbContext(DbContextOptions<FluxoDbContext> options) : DbContext(options)
{
    public DbSet<Usuario> Usuarios => Set<Usuario>();
    public DbSet<Unidade> Unidades => Set<Unidade>();
    public DbSet<Servico> Servicos => Set<Servico>();
    public DbSet<UnidadeServico> UnidadeServicos => Set<UnidadeServico>();
    public DbSet<Atendimento> Atendimentos => Set<Atendimento>();
    public DbSet<EventoFila> Eventos => Set<EventoFila>();
    public DbSet<Sensor> Sensores => Set<Sensor>();
    public DbSet<LeituraSensor> Leituras => Set<LeituraSensor>();

    protected override void OnModelCreating(ModelBuilder b)
    {
        b.Entity<Usuario>(e =>
        {
            e.ToTable("TB_USUARIO");
            e.HasKey(x => x.Id);
            e.Property(x => x.Id).HasColumnName("ID").ValueGeneratedOnAdd();
            e.Property(x => x.Nome).HasColumnName("NOME");
            e.Property(x => x.Email).HasColumnName("EMAIL");
            e.Property(x => x.SenhaHash).HasColumnName("SENHA_HASH");
            e.Property(x => x.Perfil).HasColumnName("PERFIL");
            e.Property(x => x.Ativo).HasColumnName("ATIVO");
            e.Property(x => x.CriadoEm).HasColumnName("CRIADO_EM");
            e.HasIndex(x => x.Email).IsUnique();
        });
        b.Entity<Unidade>(e =>
        {
            e.ToTable("TB_UNIDADE");
            e.HasKey(x => x.Id);
            e.Property(x => x.Id).HasColumnName("ID").ValueGeneratedOnAdd();
            e.Property(x => x.Nome).HasColumnName("NOME");
            e.Property(x => x.Endereco).HasColumnName("ENDERECO");
            e.Property(x => x.Bairro).HasColumnName("BAIRRO");
            e.Property(x => x.Cidade).HasColumnName("CIDADE");
            e.Property(x => x.Uf).HasColumnName("UF");
            e.Property(x => x.CapacidadeMaxima).HasColumnName("CAPACIDADE_MAXIMA");
            e.Property(x => x.HorarioFuncionamento).HasColumnName("HORARIO_FUNCIONAMENTO");
            e.Property(x => x.Ativa).HasColumnName("ATIVA");
        });
        b.Entity<Servico>(e =>
        {
            e.ToTable("TB_SERVICO");
            e.HasKey(x => x.Id);
            e.Property(x => x.Id).HasColumnName("ID").ValueGeneratedOnAdd();
            e.Property(x => x.Nome).HasColumnName("NOME");
            e.Property(x => x.Descricao).HasColumnName("DESCRICAO");
            e.Property(x => x.DuracaoMediaMinutos).HasColumnName("DURACAO_MEDIA_MINUTOS");
            e.Property(x => x.PrefixoSenha).HasColumnName("PREFIXO_SENHA");
        });
        b.Entity<UnidadeServico>(e =>
        {
            e.ToTable("TB_UNIDADE_SERVICO");
            e.HasKey(x => x.Id);
            e.Property(x => x.Id).HasColumnName("ID").ValueGeneratedOnAdd();
            e.Property(x => x.UnidadeId).HasColumnName("UNIDADE_ID");
            e.Property(x => x.ServicoId).HasColumnName("SERVICO_ID");
            e.Property(x => x.GuichesDisponiveis).HasColumnName("GUICHES_DISPONIVEIS");
            e.Property(x => x.Ativo).HasColumnName("ATIVO");
            e.HasOne(x => x.Unidade).WithMany(x => x.Servicos).HasForeignKey(x => x.UnidadeId);
            e.HasOne(x => x.Servico).WithMany().HasForeignKey(x => x.ServicoId);
        });
        b.Entity<Atendimento>(e =>
        {
            e.ToTable("TB_ATENDIMENTO");
            e.HasKey(x => x.Id);
            e.Property(x => x.Id).HasColumnName("ID").ValueGeneratedOnAdd();
            e.Property(x => x.UsuarioId).HasColumnName("USUARIO_ID");
            e.Property(x => x.UnidadeServicoId).HasColumnName("UNIDADE_SERVICO_ID");
            e.Property(x => x.NumeroSenha).HasColumnName("NUMERO_SENHA");
            e.Property(x => x.Status).HasColumnName("STATUS");
            e.Property(x => x.CriadoEm).HasColumnName("CRIADO_EM");
            e.Property(x => x.AtualizadoEm).HasColumnName("ATUALIZADO_EM");
            e.HasOne(x => x.Usuario).WithMany().HasForeignKey(x => x.UsuarioId);
            e.HasOne(x => x.UnidadeServico).WithMany().HasForeignKey(x => x.UnidadeServicoId);
        });
        b.Entity<EventoFila>(e =>
        {
            e.ToTable("TB_EVENTO_FILA");
            e.HasKey(x => x.Id);
            e.Property(x => x.Id).HasColumnName("ID").ValueGeneratedOnAdd();
            e.Property(x => x.AtendimentoId).HasColumnName("ATENDIMENTO_ID");
            e.Property(x => x.TipoEvento).HasColumnName("TIPO_EVENTO");
            e.Property(x => x.Observacao).HasColumnName("OBSERVACAO");
            e.Property(x => x.DataHora).HasColumnName("DATA_HORA");
        });
        b.Entity<Sensor>(e =>
        {
            e.ToTable("TB_SENSOR");
            e.HasKey(x => x.Id);
            e.Property(x => x.Id).HasColumnName("ID").ValueGeneratedOnAdd();
            e.Property(x => x.UnidadeId).HasColumnName("UNIDADE_ID");
            e.Property(x => x.IdentificadorHardware).HasColumnName("IDENTIFICADOR_HARDWARE");
            e.Property(x => x.TipoSensor).HasColumnName("TIPO_SENSOR");
            e.Property(x => x.LimiteAlerta).HasColumnName("LIMITE_ALERTA");
            e.Property(x => x.Ativo).HasColumnName("ATIVO");
            e.HasOne(x => x.Unidade).WithMany().HasForeignKey(x => x.UnidadeId);
        });
        b.Entity<LeituraSensor>(e =>
        {
            e.ToTable("TB_LEITURA_SENSOR");
            e.HasKey(x => x.Id);
            e.Property(x => x.Id).HasColumnName("ID").ValueGeneratedOnAdd();
            e.Property(x => x.SensorId).HasColumnName("SENSOR_ID");
            e.Property(x => x.ValorMedido).HasColumnName("VALOR_MEDIDO");
            e.Property(x => x.UnidadeMedida).HasColumnName("UNIDADE_MEDIDA");
            e.Property(x => x.AlertaDisparado).HasColumnName("ALERTA_DISPARADO");
            e.Property(x => x.DataHora).HasColumnName("DATA_HORA");
            e.HasOne(x => x.Sensor).WithMany().HasForeignKey(x => x.SensorId);
        });
    }
}
