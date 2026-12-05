using System.Net;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json;
using Fluxo.Core;
using Fluxo.Infrastructure;
using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.DependencyInjection.Extensions;

namespace Fluxo.IntegrationTests;

public sealed class AtendimentosEndpointTests
{
    [Fact]
    public async Task RegistroValidoEDuplicado_DeveRetornar201E409()
    {
        using var factory = new FluxoApiFactory();
        using var client = factory.CreateClient();
        var payload = new
        {
            nome = "Nova Pessoa",
            email = "nova.pessoa@example.com",
            senha = "Senha@2026",
        };

        var created = await client.PostAsJsonAsync("/api/auth/register", payload);
        var duplicate = await client.PostAsJsonAsync("/api/auth/register", payload);

        Assert.Equal(HttpStatusCode.Created, created.StatusCode);
        Assert.Equal(HttpStatusCode.Conflict, duplicate.StatusCode);
    }

    [Fact]
    public async Task LoginInvalido_DeveRetornar401()
    {
        using var factory = new FluxoApiFactory();
        using var client = factory.CreateClient();

        var response = await client.PostAsJsonAsync(
            "/api/auth/login",
            new { email = "ausente@example.com", senha = "senha-errada" }
        );

        Assert.Equal(HttpStatusCode.Unauthorized, response.StatusCode);
    }

    [Fact]
    public async Task Atendimento_DeveEmitirNegarAcessoEPermitirChamadaAdmin()
    {
        using var factory = new FluxoApiFactory();
        await SeedAsync(factory.Services);
        using var client = factory.CreateClient();

        var semToken = await client.PostAsJsonAsync(
            "/api/atendimentos",
            new { unidadeServicoId = 1 }
        );
        Assert.Equal(HttpStatusCode.Unauthorized, semToken.StatusCode);

        var tokenCidadao = await LoginAsync(client, "ana@example.com", "Cidadao@2026");
        client.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue(
            "Bearer",
            tokenCidadao
        );
        var invalido = await client.PostAsJsonAsync(
            "/api/atendimentos",
            new { unidadeServicoId = 999 }
        );
        Assert.Equal(HttpStatusCode.NotFound, invalido.StatusCode);

        var criado = await client.PostAsJsonAsync(
            "/api/atendimentos",
            new { unidadeServicoId = 1 }
        );
        Assert.Equal(HttpStatusCode.Created, criado.StatusCode);
        using var criadoJson = JsonDocument.Parse(await criado.Content.ReadAsStringAsync());
        var atendimentoId = criadoJson.RootElement.GetProperty("id").GetInt32();

        var proibido = await client.GetAsync("/api/atendimentos/2");
        Assert.Equal(HttpStatusCode.Forbidden, proibido.StatusCode);

        var tokenAdmin = await LoginAsync(client, "admin@example.com", "Admin@2026");
        client.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue(
            "Bearer",
            tokenAdmin
        );
        var chamado = await client.PostAsync($"/api/atendimentos/{atendimentoId}/chamar", null);
        Assert.Equal(HttpStatusCode.OK, chamado.StatusCode);
        using var chamadoJson = JsonDocument.Parse(await chamado.Content.ReadAsStringAsync());
        Assert.Equal("CHAMADO", chamadoJson.RootElement.GetProperty("status").GetString());

        using var scope = factory.Services.CreateScope();
        var db = scope.ServiceProvider.GetRequiredService<FluxoDbContext>();
        Assert.Contains(
            await db.Eventos.ToListAsync(),
            evento => evento.AtendimentoId == atendimentoId && evento.TipoEvento == "CHAMADA"
        );
    }

    [Fact]
    public async Task Delete_CancelaLogicamentePreservaAuditoriaEPermiteRepeticao()
    {
        using var factory = new FluxoApiFactory();
        await SeedAsync(factory.Services);
        using var client = factory.CreateClient();
        var token = await LoginAsync(client, "ana@example.com", "Cidadao@2026");
        client.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue(
            "Bearer",
            token
        );

        var outroUsuario = await client.DeleteAsync("/api/atendimentos/2");
        Assert.Equal(HttpStatusCode.Forbidden, outroUsuario.StatusCode);

        var criado = await client.PostAsJsonAsync(
            "/api/atendimentos",
            new { unidadeServicoId = 1 }
        );
        Assert.Equal(HttpStatusCode.Created, criado.StatusCode);
        using var json = JsonDocument.Parse(await criado.Content.ReadAsStringAsync());
        var id = json.RootElement.GetProperty("id").GetInt32();

        var cancelado = await client.DeleteAsync($"/api/atendimentos/{id}");
        var repetido = await client.DeleteAsync($"/api/atendimentos/{id}");
        Assert.Equal(HttpStatusCode.NoContent, cancelado.StatusCode);
        Assert.Equal(HttpStatusCode.NoContent, repetido.StatusCode);

        using var scope = factory.Services.CreateScope();
        var db = scope.ServiceProvider.GetRequiredService<FluxoDbContext>();
        Assert.Equal("CANCELADO", (await db.Atendimentos.SingleAsync(a => a.Id == id)).Status);
        Assert.Single(
            await db.Eventos
                .Where(e => e.AtendimentoId == id && e.TipoEvento == "CANCELADA")
                .ToListAsync()
        );
    }

    [Fact]
    public async Task PutFinalizar_PermiteRepeticaoSemDuplicarAuditoria()
    {
        using var factory = new FluxoApiFactory();
        await SeedAsync(factory.Services);
        using var client = factory.CreateClient();
        var token = await LoginAsync(client, "admin@example.com", "Admin@2026");
        client.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", token);

        var chamada = await client.PostAsync("/api/atendimentos/2/chamar", null);
        Assert.Equal(HttpStatusCode.OK, chamada.StatusCode);
        var primeira = await client.PutAsync("/api/atendimentos/2/finalizar", null);
        var repetida = await client.PutAsync("/api/atendimentos/2/finalizar", null);
        Assert.Equal(HttpStatusCode.OK, primeira.StatusCode);
        Assert.Equal(HttpStatusCode.OK, repetida.StatusCode);
        using var json = JsonDocument.Parse(await repetida.Content.ReadAsStringAsync());
        Assert.Equal("FINALIZADO", json.RootElement.GetProperty("status").GetString());

        using var scope = factory.Services.CreateScope();
        var db = scope.ServiceProvider.GetRequiredService<FluxoDbContext>();
        Assert.Single(
            await db.Eventos
                .Where(e => e.AtendimentoId == 2 && e.TipoEvento == "ATENDIMENTO_FINALIZADO")
                .ToListAsync()
        );
    }

    [Fact]
    public async Task Sensor_DevePersistirLeituraECalcularAlertaNosDoisLimites()
    {
        using var factory = new FluxoApiFactory();
        await SeedAsync(factory.Services);
        using var client = factory.CreateClient();
        client.DefaultRequestHeaders.Add(
            "X-Sensor-Api-Key",
            "integration-test-sensor-api-key-at-least-32-bytes"
        );

        var normal = await client.PostAsJsonAsync(
            "/api/sensores/leituras",
            new
            {
                identificadorHardware = "OCC-1",
                valorMedido = 79,
                unidadeMedida = "pessoas",
            }
        );
        var alerta = await client.PostAsJsonAsync(
            "/api/sensores/leituras",
            new
            {
                identificadorHardware = "OCC-1",
                valorMedido = 85,
                unidadeMedida = "pessoas",
            }
        );

        Assert.Equal(HttpStatusCode.Created, normal.StatusCode);
        Assert.Equal(HttpStatusCode.Created, alerta.StatusCode);
        using var normalJson = JsonDocument.Parse(await normal.Content.ReadAsStringAsync());
        using var alertaJson = JsonDocument.Parse(await alerta.Content.ReadAsStringAsync());
        Assert.False(normalJson.RootElement.GetProperty("alertaDisparado").GetBoolean());
        Assert.True(alertaJson.RootElement.GetProperty("alertaDisparado").GetBoolean());
    }

    private static async Task<string> LoginAsync(HttpClient client, string email, string senha)
    {
        var response = await client.PostAsJsonAsync("/api/auth/login", new { email, senha });
        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        using var json = JsonDocument.Parse(await response.Content.ReadAsStringAsync());
        return json.RootElement.GetProperty("token").GetString()!;
    }

    private static async Task SeedAsync(IServiceProvider services)
    {
        using var scope = services.CreateScope();
        var db = scope.ServiceProvider.GetRequiredService<FluxoDbContext>();
        await db.Database.EnsureCreatedAsync();
        db.Usuarios.AddRange(
            NewUser(1, "Cidadã de Teste", "ana@example.com", "Cidadao@2026", "CIDADAO"),
            NewUser(2, "Admin de Teste", "admin@example.com", "Admin@2026", "ADMIN"),
            NewUser(3, "Outro Cidadão", "outro@example.com", "Outro@2026", "CIDADAO")
        );
        var unidade = new Unidade
        {
            Id = 1,
            Nome = "Unidade Teste",
            Endereco = "Rua 1",
            Bairro = "Centro",
            Cidade = "Sao Paulo",
            Uf = "SP",
            CapacidadeMaxima = 100,
            HorarioFuncionamento = "08:00-17:00",
            Ativa = 1,
        };
        var servico = new Servico
        {
            Id = 1,
            Nome = "RG",
            DuracaoMediaMinutos = 20,
            PrefixoSenha = "RG",
        };
        db.Unidades.Add(unidade);
        db.Servicos.Add(servico);
        db.UnidadeServicos.Add(
            new UnidadeServico
            {
                Id = 1,
                UnidadeId = 1,
                ServicoId = 1,
                Unidade = unidade,
                Servico = servico,
                GuichesDisponiveis = 2,
                Ativo = 1,
            }
        );
        db.Atendimentos.Add(
            new Atendimento
            {
                Id = 2,
                UsuarioId = 3,
                UnidadeServicoId = 1,
                NumeroSenha = "RG-0001",
                Status = "AGUARDANDO",
                CriadoEm = DateTime.Now.AddMinutes(-1),
                AtualizadoEm = DateTime.Now,
            }
        );
        db.Sensores.Add(
            new Sensor
            {
                Id = 1,
                UnidadeId = 1,
                Unidade = unidade,
                IdentificadorHardware = "OCC-1",
                TipoSensor = "OCUPACAO_PESSOAS",
                LimiteAlerta = 80,
                Ativo = 1,
            }
        );
        await db.SaveChangesAsync();
    }

    private static Usuario NewUser(
        int id,
        string nome,
        string email,
        string senha,
        string perfil
    ) =>
        new()
        {
            Id = id,
            Nome = nome,
            Email = email,
            SenhaHash = BCrypt.Net.BCrypt.HashPassword(senha),
            Perfil = perfil,
            Ativo = 1,
            CriadoEm = DateTime.Now,
        };
}

internal sealed class FluxoApiFactory : WebApplicationFactory<Program>
{
    private readonly string _databaseName = $"FluxoIntegration_{Guid.NewGuid():N}";

    public FluxoApiFactory()
    {
        Environment.SetEnvironmentVariable("ASPNETCORE_ENVIRONMENT", "Testing");
        Environment.SetEnvironmentVariable(
            "Jwt__Key",
            "integration-test-key-with-at-least-32-bytes"
        );
        Environment.SetEnvironmentVariable("Jwt__Issuer", "Fluxo");
        Environment.SetEnvironmentVariable("Jwt__Audience", "FluxoApp");
        Environment.SetEnvironmentVariable("Sensor__ApiKey", "integration-test-sensor-api-key-at-least-32-bytes");
        Environment.SetEnvironmentVariable(
            "ConnectionStrings__Oracle",
            "User Id=test;Password=test;Data Source=localhost"
        );
    }

    protected override void ConfigureWebHost(IWebHostBuilder builder)
    {
        builder.UseEnvironment("Testing");
        builder.ConfigureAppConfiguration(
            (_, configuration) =>
                configuration.AddInMemoryCollection(
                    new Dictionary<string, string?>
                    {
                        ["Jwt:Key"] = "integration-test-key-with-at-least-32-bytes",
                        ["Jwt:Issuer"] = "Fluxo",
                        ["Jwt:Audience"] = "FluxoApp",
                        ["Sensor:ApiKey"] = "integration-test-sensor-api-key-at-least-32-bytes",
                        ["ConnectionStrings:Oracle"] =
                            "User Id=test;Password=test;Data Source=localhost",
                    }
                )
        );
        builder.ConfigureServices(services =>
        {
            services.RemoveAll<DbContextOptions<FluxoDbContext>>();
            services.RemoveAll<FluxoDbContext>();
            services.AddDbContext<FluxoDbContext>(options =>
                options.UseInMemoryDatabase(_databaseName)
            );
        });
    }
}
