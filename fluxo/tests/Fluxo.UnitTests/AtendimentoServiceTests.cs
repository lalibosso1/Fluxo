using Fluxo.Core;
using Moq;

namespace Fluxo.UnitTests;

public sealed class AtendimentoServiceTests
{
    private readonly Mock<IFluxoRepository> _repository = new();

    [Fact]
    public async Task Criar_DeveGerarSenhaERegistrarEvento()
    {
        var vinculo = new UnidadeServico
        {
            Id = 1,
            Servico = new Servico { PrefixoSenha = "RG", DuracaoMediaMinutos = 20 },
        };
        _repository.Setup(x => x.ObterVinculo(1)).ReturnsAsync(vinculo);
        _repository.Setup(x => x.ProximoNumero(1, "RG")).ReturnsAsync(7);
        Atendimento? salvo = null;
        string? evento = null;
        _repository
            .Setup(x => x.SalvarAtendimento(It.IsAny<Atendimento>(), It.IsAny<string>()))
            .Callback<Atendimento, string>(
                (a, e) =>
                {
                    salvo = a;
                    evento = e;
                }
            )
            .Returns(Task.CompletedTask);

        var (item, erro) = await new AtendimentoService(_repository.Object).Criar(3, 1);

        Assert.Null(erro);
        Assert.NotNull(item);
        Assert.Equal("RG-0007", item.NumeroSenha);
        Assert.Equal("AGUARDANDO", item.Status);
        Assert.Equal(3, item.UsuarioId);
        Assert.Same(item, salvo);
        Assert.Equal("CRIADA", evento);
    }

    [Fact]
    public async Task Criar_VinculoInexistente_DeveRetornarErro()
    {
        _repository.Setup(x => x.ObterVinculo(999)).ReturnsAsync((UnidadeServico?)null);

        var (item, erro) = await new AtendimentoService(_repository.Object).Criar(3, 999);

        Assert.Null(item);
        Assert.NotNull(erro);
        _repository.Verify(
            x => x.SalvarAtendimento(It.IsAny<Atendimento>(), It.IsAny<string>()),
            Times.Never
        );
    }

    [Fact]
    public async Task Cancelar_SenhaDeOutroCidadao_DeveNegar()
    {
        _repository
            .Setup(x => x.ObterAtendimento(10))
            .ReturnsAsync(
                new Atendimento
                {
                    Id = 10,
                    UsuarioId = 2,
                    Status = "AGUARDANDO",
                }
            );

        var (ok, erro) = await new AtendimentoService(_repository.Object).Cancelar(10, 5, false);

        Assert.False(ok);
        Assert.NotNull(erro);
        _repository.Verify(
            x => x.AtualizarAtendimento(It.IsAny<Atendimento>(), It.IsAny<string>()),
            Times.Never
        );
    }

    [Fact]
    public async Task Chamar_DeveMoverSenhaParaChamadoEAuditar()
    {
        var atendimento = new Atendimento { Id = 10, Status = "AGUARDANDO" };
        _repository.Setup(x => x.ObterAtendimento(10)).ReturnsAsync(atendimento);

        var (item, erro) = await new AtendimentoService(_repository.Object).Chamar(10);

        Assert.Null(erro);
        Assert.Equal("CHAMADO", item!.Status);
        _repository.Verify(x => x.AtualizarAtendimento(atendimento, "CHAMADA"), Times.Once);
    }
}
