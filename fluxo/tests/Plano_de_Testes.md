# Plano de testes - Fluxo (Etapa 3)

Os testes automatizados ficam na solucao `backend/Fluxo.sln`. Os unitarios usam xUnit e Moq para isolar os repositorios. Os testes de endpoint usam `WebApplicationFactory<Program>` e um banco EF Core InMemory com nome exclusivo por fabrica; nao precisam de Oracle ativo.

## Casos planejados

| ID | Cenario e entrada | Resultado esperado | Cobertura automatizada |
|---|---|---|---|
| TC01 | POST `/api/auth/register` com nome, email novo e senha com 8+ caracteres | 201 Created; perfil CIDADAO e hash BCrypt | Integracao e `AuthServiceTests` |
| TC02 | Repetir cadastro com email existente | 409 Conflict; usuario nao duplicado | Integracao e `AuthServiceTests` |
| TC03 | POST `/api/auth/login` com email ausente ou senha incorreta | 401 Unauthorized | Integracao e `AuthServiceTests` |
| TC04 | Cidadao autenticado solicita senha com `unidadeServicoId` existente | 201 Created; senha sequencial, status AGUARDANDO e evento CRIADA | Integracao e `AtendimentoServiceTests` |
| TC05 | Solicitar senha com `unidadeServicoId` inexistente | 404 Not Found | Integracao |
| TC06 | Cidadao autenticado consulta senha de outro cidadao | 403 Forbidden | Integracao e `AtendimentoServiceTests` |
| TC07 | Admin chama senha AGUARDANDO | 200 OK; status CHAMADO e evento CHAMADA | Integracao e `AtendimentoServiceTests` |
| TC08 | Leitura de ocupacao abaixo do limite do sensor | 201 Created; alertaDisparado false | Integracao e `SensorServiceTests` |
| TC09 | Leitura de ocupacao no/acima do limite | 201 Created; alertaDisparado true | Integracao e `SensorServiceTests` |
| TC10 | DELETE de senha propria AGUARDANDO, repetido; DELETE de senha alheia | 204 nas chamadas proprias, 403 para outra pessoa; status CANCELADO e um evento CANCELADA | Integracao |
| TC11 | Admin finaliza por PUT e repete a chamada | 200 com FINALIZADO nas duas chamadas; um evento ATENDIMENTO_FINALIZADO | Integracao |

## Execucao

No PowerShell, dentro da pasta `backend`:

```powershell
dotnet restore Fluxo.sln
dotnet test Fluxo.sln --configuration Release --logger "console;verbosity=normal"
```

Os testes de integracao substituem o provider Oracle por EF Core InMemory apenas no host de teste. Nenhum teste conecta, limpa ou altera o schema Oracle do desenvolvedor. As evidencias de execucao podem ser geradas redirecionando a saida do comando para um arquivo de log antes da entrega.

## Execucao realizada

Em 14/11/2026, `dotnet test Fluxo.sln --configuration Release --logger "console;verbosity=normal"` concluiu com sucesso: 10 testes unitarios e 4 testes de integracao aprovados (14 no total). O host de integracao usa InMemory e nao depende de uma instancia Oracle.
