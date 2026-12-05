using Fluxo.Core;
using Moq;

namespace Fluxo.UnitTests;

public sealed class AuthServiceTests
{
    private readonly Mock<IFluxoRepository> _repository = new();

    private AuthService CreateService() => new(_repository.Object);

    [Fact]
    public async Task Registrar_DeveCriarCidadaoComSenhaHash()
    {
        _repository.Setup(x => x.EmailExiste("ana@example.com")).ReturnsAsync(false);
        Usuario? salvo = null;
        _repository
            .Setup(x => x.CriarUsuario(It.IsAny<Usuario>()))
            .Callback<Usuario>(u => salvo = u)
            .Returns(Task.CompletedTask);

        var (usuario, erro) = await CreateService()
            .Registrar(" Ana Souza ", "ANA@example.com", "Senha@2026");

        Assert.Null(erro);
        Assert.NotNull(usuario);
        Assert.Equal("ana@example.com", usuario.Email);
        Assert.Equal("CIDADAO", usuario.Perfil);
        Assert.NotEqual("Senha@2026", usuario.SenhaHash);
        Assert.True(BCrypt.Net.BCrypt.Verify("Senha@2026", usuario.SenhaHash));
        Assert.Same(usuario, salvo);
    }

    [Fact]
    public async Task Registrar_EmailDuplicado_DeveRetornarErroSemCriarUsuario()
    {
        _repository.Setup(x => x.EmailExiste("ana@example.com")).ReturnsAsync(true);

        var (usuario, erro) = await CreateService()
            .Registrar("Ana", "ana@example.com", "Senha@2026");

        Assert.Null(usuario);
        Assert.NotNull(erro);
        _repository.Verify(x => x.CriarUsuario(It.IsAny<Usuario>()), Times.Never);
    }

    [Fact]
    public async Task Login_SenhaIncorreta_DeveRetornarErro()
    {
        _repository
            .Setup(x => x.UsuarioPorEmail("ana@example.com"))
            .ReturnsAsync(
                new Usuario
                {
                    Email = "ana@example.com",
                    SenhaHash = BCrypt.Net.BCrypt.HashPassword("SenhaCorreta@2026"),
                }
            );

        var (usuario, erro) = await CreateService().Login("ana@example.com", "senha-errada");

        Assert.Null(usuario);
        Assert.Equal("E-mail ou senha inválidos.", erro);
    }
}
