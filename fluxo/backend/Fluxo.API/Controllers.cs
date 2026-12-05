using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Security.Cryptography;
using System.Text;
using Fluxo.Core;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.IdentityModel.Tokens;

namespace Fluxo.API;

[ApiController]
[Route("api/auth")]
public sealed class AuthController(IAuthService auth, IConfiguration config) : ControllerBase
{
    [HttpPost("register")]
    public async Task<IActionResult> Register(RegisterRequest request)
    {
        var (u, error) = await auth.Registrar(request.Nome, request.Email, request.Senha);
        if (error != null)
            return Conflict(new { mensagem = error });
        return Created(
            "/api/auth/login",
            new
            {
                id = u!.Id,
                u.Nome,
                u.Email,
                u.Perfil,
            }
        );
    }

    [HttpPost("login")]
    public async Task<IActionResult> Login(LoginRequest request)
    {
        var (u, error) = await auth.Login(request.Email, request.Senha);
        if (error != null)
            return Unauthorized(new { mensagem = error });
        var key = config["Jwt:Key"]!;
        var claims = new[]
        {
            new Claim(ClaimTypes.NameIdentifier, u!.Id.ToString()),
            new Claim(ClaimTypes.Name, u.Nome),
            new Claim(ClaimTypes.Role, u.Perfil == "ADMIN" ? "Admin" : "Cidadao"),
            new Claim("perfil", u.Perfil),
        };
        var token = new JwtSecurityToken(
            config["Jwt:Issuer"] ?? "Fluxo",
            config["Jwt:Audience"] ?? "FluxoApp",
            claims,
            expires: DateTime.UtcNow.AddHours(2),
            signingCredentials: new SigningCredentials(
                new SymmetricSecurityKey(Encoding.UTF8.GetBytes(key)),
                SecurityAlgorithms.HmacSha256
            )
        );
        return Ok(
            new
            {
                token = new JwtSecurityTokenHandler().WriteToken(token),
                expiraEm = token.ValidTo,
                usuario = new
                {
                    id = u.Id,
                    u.Nome,
                    u.Email,
                    u.Perfil,
                },
            }
        );
    }
}

[ApiController]
[Route("api/unidades")]
public sealed class UnidadesController(IFluxoRepository repo, ISensorService sensors)
    : ControllerBase
{
    [HttpGet]
    public async Task<IActionResult> Listar() =>
        Ok(
            (await repo.ListarUnidades()).Select(u => new
            {
                id = u.Id,
                u.Nome,
                u.Endereco,
                u.Bairro,
                u.Cidade,
                u.Uf,
                u.CapacidadeMaxima,
                u.HorarioFuncionamento,
                servicos = u.Servicos.Select(v => new
                {
                    id = v.Id,
                    v.ServicoId,
                    v.Servico.Nome,
                    v.Servico.Descricao,
                    v.Servico.DuracaoMediaMinutos,
                    v.GuichesDisponiveis,
                }),
            })
        );

    [HttpGet("{id:int}")]
    public async Task<IActionResult> Obter(int id)
    {
        var u = await repo.ObterUnidade(id);
        return u is null
            ? NotFound()
            : Ok(
                new
                {
                    id = u.Id,
                    u.Nome,
                    u.Endereco,
                    u.Bairro,
                    u.Cidade,
                    u.Uf,
                    u.CapacidadeMaxima,
                    u.HorarioFuncionamento,
                    servicos = u.Servicos.Select(v => new
                    {
                        id = v.Id,
                        v.ServicoId,
                        v.Servico.Nome,
                        v.Servico.Descricao,
                        v.Servico.DuracaoMediaMinutos,
                        v.GuichesDisponiveis,
                    }),
                }
            );
    }

    [HttpGet("{id:int}/ocupacao")]
    public async Task<IActionResult> Ocupacao(int id)
    {
        var u = await repo.ObterUnidade(id);
        if (u is null)
            return NotFound();
        var l = await sensors.Ocupacao(id);
        var latest = l.FirstOrDefault();
        return Ok(
            new
            {
                unidadeId = id,
                ocupacaoAtual = latest?.ValorMedido,
                unidadeMedida = latest?.UnidadeMedida,
                alerta = latest?.AlertaDisparado == 1,
                atualizadoEm = latest?.DataHora,
                capacidade = u.CapacidadeMaxima,
                historico = l.Select(x => new
                {
                    id = x.Id,
                    x.ValorMedido,
                    x.UnidadeMedida,
                    alertaDisparado = x.AlertaDisparado == 1,
                    x.DataHora,
                    sensorId = x.SensorId,
                    tipoSensor = x.Sensor.TipoSensor,
                }),
            }
        );
    }
}

[ApiController]
[Route("api/atendimentos")]
[Authorize(Roles = "Cidadao,Admin")]
public sealed class AtendimentosController(IAtendimentoService service, IFluxoRepository repo)
    : ControllerBase
{
    int UsuarioId => int.Parse(User.FindFirstValue(ClaimTypes.NameIdentifier)!);
    bool Admin => User.IsInRole("Admin");

    [HttpPost]
    public async Task<IActionResult> Criar(AtendimentoRequest request)
    {
        var (a, error) = await service.Criar(UsuarioId, request.UnidadeServicoId);
        if (error != null)
            return error.Contains("não encontrado")
                ? NotFound(new { mensagem = error })
                : BadRequest(new { mensagem = error });
        return CreatedAtAction(
            nameof(Consultar),
            new { id = a!.Id },
            new
            {
                id = a.Id,
                a.NumeroSenha,
                a.Status,
                a.CriadoEm,
            }
        );
    }

    [HttpGet("minhas-senhas")]
    public async Task<IActionResult> Minhas() =>
        Ok(
            (await repo.MinhasSenhas(UsuarioId)).Select(a => new
            {
                id = a.Id,
                a.NumeroSenha,
                a.Status,
                a.CriadoEm,
            })
        );

    [HttpGet("{id:int}")]
    public async Task<IActionResult> Consultar(int id)
    {
        var (item, error) = await service.Consultar(id, UsuarioId, Admin);
        return error is null ? Ok(item)
            : error.StartsWith("Você") ? Forbid()
            : NotFound(new { mensagem = error });
    }

    [HttpDelete("{id:int}")]
    public async Task<IActionResult> Cancelar(int id)
    {
        var (ok, error) = await service.Cancelar(id, UsuarioId, Admin);
        if (ok)
            return NoContent();
        if (error is null)
            return Conflict();
        if (error == "Senha não encontrada.")
            return NotFound(new { mensagem = error });
        if (error.StartsWith("Você"))
            return Forbid();
        return Conflict(new { mensagem = error });
    }

    [HttpPost("{id:int}/chamar"), Authorize(Roles = "Admin")]
    public async Task<IActionResult> Chamar(int id)
    {
        var (a, error) = await service.Chamar(id);
        return error is null
                ? Ok(
                    new
                    {
                        id = a!.Id,
                        a.NumeroSenha,
                        a.Status,
                    }
                )
            : error == "Senha não encontrada." ? NotFound(new { mensagem = error })
            : Conflict(new { mensagem = error });
    }

    [HttpPut("{id:int}/finalizar"), Authorize(Roles = "Admin")]
    public async Task<IActionResult> Finalizar(int id)
    {
        var (a, error) = await service.Finalizar(id);
        return error is null
                ? Ok(
                    new
                    {
                        id = a!.Id,
                        a.NumeroSenha,
                        a.Status,
                    }
                )
            : error == "Senha não encontrada." ? NotFound(new { mensagem = error })
            : Conflict(new { mensagem = error });
    }
}

[ApiController]
[Route("api/sensores/leituras")]
public sealed class SensoresController(ISensorService sensors, IConfiguration config) : ControllerBase
{
    [HttpPost]
    public async Task<IActionResult> Registrar(LeituraRequest request)
    {
        var expectedKey = Encoding.UTF8.GetBytes(config["Sensor:ApiKey"]!);
        var providedKey = Encoding.UTF8.GetBytes(Request.Headers["X-Sensor-Api-Key"].ToString());
        if (!CryptographicOperations.FixedTimeEquals(expectedKey, providedKey))
            return Unauthorized(new { mensagem = "Chave de integracao invalida." });

        var (l, error) = await sensors.Registrar(
            request.IdentificadorHardware,
            request.ValorMedido,
            request.UnidadeMedida
        );
        return error is null
            ? StatusCode(
                201,
                new
                {
                    id = l!.Id,
                    l.SensorId,
                    l.ValorMedido,
                    l.UnidadeMedida,
                    alertaDisparado = l.AlertaDisparado == 1,
                    l.DataHora,
                }
            )
            : NotFound(new { mensagem = error });
    }
}
