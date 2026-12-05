using Fluxo.Core;
using Moq;

namespace Fluxo.UnitTests;

public sealed class SensorServiceTests
{
    [Theory]
    [InlineData(79, 0)]
    [InlineData(80, 1)]
    public async Task Registrar_Ocupacao_DeveCompararLimiteDoSensor(decimal valor, int esperado)
    {
        var repository = new Mock<IFluxoRepository>();
        repository
            .Setup(x => x.ObterSensor("SENSOR-OCUP-001"))
            .ReturnsAsync(
                new Sensor
                {
                    Id = 1,
                    IdentificadorHardware = "SENSOR-OCUP-001",
                    TipoSensor = "OCUPACAO_PESSOAS",
                    LimiteAlerta = 80,
                }
            );
        LeituraSensor? salva = null;
        repository
            .Setup(x => x.SalvarLeitura(It.IsAny<LeituraSensor>()))
            .Callback<LeituraSensor>(l => salva = l)
            .Returns(Task.CompletedTask);

        var (leitura, erro) = await new SensorService(repository.Object).Registrar(
            "SENSOR-OCUP-001",
            valor,
            "pessoas"
        );

        Assert.Null(erro);
        Assert.NotNull(leitura);
        Assert.Equal(esperado, leitura.AlertaDisparado);
        Assert.Same(leitura, salva);
    }

    [Fact]
    public async Task Registrar_HardwareDesconhecido_DeveRetornarErroSemSalvar()
    {
        var repository = new Mock<IFluxoRepository>();
        repository.Setup(x => x.ObterSensor("desconhecido")).ReturnsAsync((Sensor?)null);

        var (leitura, erro) = await new SensorService(repository.Object).Registrar(
            "desconhecido",
            12,
            "pessoas"
        );

        Assert.Null(leitura);
        Assert.NotNull(erro);
        repository.Verify(x => x.SalvarLeitura(It.IsAny<LeituraSensor>()), Times.Never);
    }
}
