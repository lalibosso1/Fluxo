```powershell
PS D:\Arquivos\Curso\FIAP\Ano 3\GS2\GS_CitizenTech_Fluxo\backend> dotnet test Fluxo.sln --configuration Release --logger "console;verbosity=normal"
  Determinando os projetos a serem restaurados...
  Todos os projetos estão atualizados para restauração.
  Fluxo.Core -> D:\Arquivos\Curso\FIAP\Ano 3\GS2\GS_CitizenTech_Fluxo\backend\Fluxo.Core\bin\Release\net8.0\Fluxo.Core.dll
  Fluxo.Infrastructure -> D:\Arquivos\Curso\FIAP\Ano 3\GS2\GS_CitizenTech_Fluxo\backend\Fluxo.Infrastructure\bin\Release\net8.0\Fluxo.Infrastructure.dll
  Fluxo.UnitTests -> D:\Arquivos\Curso\FIAP\Ano 3\GS2\GS_CitizenTech_Fluxo\tests\Fluxo.UnitTests\bin\Release\net8.0\Fluxo.UnitTests.dll
Execução de teste para D:\Arquivos\Curso\FIAP\Ano 3\GS2\GS_CitizenTech_Fluxo\tests\Fluxo.UnitTests\bin\Release\net8.0\Fluxo.UnitTests.dll (.NETCoreApp,Version=v8.0)
Versão do VSTest 17.11.2 (x64)

Iniciando execução de teste, espere...
1 arquivos de teste no total corresponderam ao padrão especificado.
  Fluxo.API -> D:\Arquivos\Curso\FIAP\Ano 3\GS2\GS_CitizenTech_Fluxo\backend\Fluxo.API\bin\Release\net8.0\Fluxo.API.dll
[xUnit.net 00:00:00.00] xUnit.net VSTest Adapter v2.8.2+699d445a1a (64-bit .NET 8.0.34)
[xUnit.net 00:00:00.09]   Discovering: Fluxo.UnitTests
[xUnit.net 00:00:00.12]   Discovered:  Fluxo.UnitTests
[xUnit.net 00:00:00.12]   Starting:    Fluxo.UnitTests
  Aprovado Fluxo.UnitTests.SensorServiceTests.Registrar_HardwareDesconhecido_DeveRetornarErroSemSalvar [49 ms]
  Aprovado Fluxo.UnitTests.AtendimentoServiceTests.Criar_VinculoInexistente_DeveRetornarErro [51 ms]
  Aprovado Fluxo.UnitTests.AtendimentoServiceTests.Criar_DeveGerarSenhaERegistrarEvento [4 ms]
  Aprovado Fluxo.UnitTests.SensorServiceTests.Registrar_Ocupacao_DeveCompararLimiteDoSensor(valor: 80, esperado: 1) [4 ms]
  Aprovado Fluxo.UnitTests.SensorServiceTests.Registrar_Ocupacao_DeveCompararLimiteDoSensor(valor: 79, esperado: 0) [< 1 ms]
  Aprovado Fluxo.UnitTests.AtendimentoServiceTests.Chamar_DeveMoverSenhaParaChamadoEAuditar [4 ms]
  Aprovado Fluxo.UnitTests.AtendimentoServiceTests.Cancelar_SenhaDeOutroCidadao_DeveNegar [1 ms]
  Aprovado Fluxo.UnitTests.AuthServiceTests.Login_SenhaIncorreta_DeveRetornarErro [477 ms]
  Aprovado Fluxo.UnitTests.AuthServiceTests.Registrar_DeveCriarCidadaoComSenhaHash [437 ms]
[xUnit.net 00:00:01.09]   Finished:    Fluxo.UnitTests
  Aprovado Fluxo.UnitTests.AuthServiceTests.Registrar_EmailDuplicado_DeveRetornarErroSemCriarUsuario [< 1 ms]

Execução de Teste Bem-sucedida.
Total de testes: 10
     Aprovados: 10
Tempo total: 1,8026 Segundos
  Fluxo.IntegrationTests -> D:\Arquivos\Curso\FIAP\Ano 3\GS2\GS_CitizenTech_Fluxo\tests\Fluxo.IntegrationTests\bin\Release\net8.0\Fluxo.IntegrationTests.dll
Execução de teste para D:\Arquivos\Curso\FIAP\Ano 3\GS2\GS_CitizenTech_Fluxo\tests\Fluxo.IntegrationTests\bin\Release\net8.0\Fluxo.IntegrationTests.dll (.NETCoreApp,Version=v8.0)
Versão do VSTest 17.11.2 (x64)

Iniciando execução de teste, espere...
1 arquivos de teste no total corresponderam ao padrão especificado.
[xUnit.net 00:00:00.00] xUnit.net VSTest Adapter v2.8.2+699d445a1a (64-bit .NET 8.0.34)
[xUnit.net 00:00:00.15]   Discovering: Fluxo.IntegrationTests
[xUnit.net 00:00:00.17]   Discovered:  Fluxo.IntegrationTests
[xUnit.net 00:00:00.17]   Starting:    Fluxo.IntegrationTests
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 0 entities to in-memory store.
  Aprovado Fluxo.IntegrationTests.AtendimentosEndpointTests.LoginInvalido_DeveRetornar401 [711 ms]
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 8 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 2 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 2 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 0 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 8 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 1 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 1 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 0 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 8 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 1 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 1 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 2 entities to in-memory store.
  Aprovado Fluxo.IntegrationTests.AtendimentosEndpointTests.PutFinalizar_PermiteRepeticaoSemDuplicarAuditoria [912 ms]
  Aprovado Fluxo.IntegrationTests.AtendimentosEndpointTests.Sensor_DevePersistirLeituraECalcularAlertaNosDoisLimites [397 ms]
  Aprovado Fluxo.IntegrationTests.AtendimentosEndpointTests.Atendimento_DeveEmitirNegarAcessoEPermitirChamadaAdmin [625 ms]
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 1 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 0 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 8 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 1 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 1 entities to in-memory store.
info: Microsoft.EntityFrameworkCore.Update[30100]
      Saved 2 entities to in-memory store.
[xUnit.net 00:00:03.60]   Finished:    Fluxo.IntegrationTests
  Aprovado Fluxo.IntegrationTests.AtendimentosEndpointTests.RegistroValidoEDuplicado_DeveRetornar201E409 [245 ms]
  Aprovado Fluxo.IntegrationTests.AtendimentosEndpointTests.Delete_CancelaLogicamentePreservaAuditoriaEPermiteRepeticao [501 ms]

Execução de Teste Bem-sucedida.
Total de testes: 6
     Aprovados: 6
Tempo total: 4,3909 Segundos
```