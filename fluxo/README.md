# Fluxo — Global Solution 2026/2

Aplicativo CitizenTech para acompanhar unidades e filas de atendimento público. O projeto integra banco Oracle, API REST em ASP.NET Core, app Android em Kotlin e simulação de sensores IoT com Node-RED e HiveMQ.

## Estrutura

- `database/`: scripts Oracle, carga de dados e [diagrama ER](database/diagrama_er.md).
- `backend/`: solução .NET, API e arquivos para importar no Postman.
- `frontend/`: aplicativo Android Kotlin/Jetpack Compose.
- `iot/`: flow exportado do Node-RED.
- `tests/`: [plano de testes](tests/Plano_de_Testes.md), projetos automatizados e [log de execução](tests/logs%20de%20execu%C3%A7%C3%A3o.md).


## 1. Banco Oracle

É necessário ter acesso a um Oracle 19c ou superior e usar um cliente como SQL Developer ou DBeaver. Os objetos são criados no schema do usuário conectado.

No SQL Developer, execute os scripts com **F5 (Run Script)** **(alt + x no DBeaver)**, nesta ordem:

1. `database/01_create_database_and_tables.sql`: cria as tabelas, chaves e constraints. Na primeira execução, selecione a partir do primeiro `CREATE TABLE`, ignorando o bloco inicial de remoção.
2. `database/02_initial_seed_data.sql`: inclui dados de demonstração.
3. `database/03_analytical_queries.sql`: executa as consultas analíticas (é necessário rodar uma por vez).

Para recriar o schema do zero, execute primeiro o bloco de `DROP` no início do script 01 e depois o restante. Isso apaga os dados dessas tabelas.

O seed inclui estas contas de demonstração, todas com a senha `Fiap@2026`:

| Perfil | E-mail |
|---|---|
| Admin | `admin@fluxo.gov.br` |
| Cidadão | `ana.souza@email.com` |
| Cidadão | `carlos.lima@email.com` |
| Cidadão | `fatima.nunes@email.com` |
| Cidadão | `renato.martins@email.com` |

## 2. API .NET

Requisitos: .NET 8 SDK e Oracle acessível com os scripts 01 e 02 executados. No PowerShell, entre em `backend`, configure a conexão e gere duas chaves aleatórias distintas:

```powershell
$env:ConnectionStrings__Oracle = "User Id=SEU_USUARIO;Password=SUA_SENHA;Data Source=oracle.fiap.com.br:1521/ORCL"

# Para outro Host:
# $env:ConnectionStrings__Oracle = "User Id=SEU_USUARIO;Password=SUA_SENHA;Data Source=HOST:1521/SERVICO"

$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$jwtBytes = New-Object byte[] 32
$rng.GetBytes($jwtBytes)
$env:Jwt__Key = [Convert]::ToBase64String($jwtBytes)

$sensorBytes = New-Object byte[] 32
$rng.GetBytes($sensorBytes)
$env:Sensor__ApiKey = [Convert]::ToBase64String($sensorBytes)
$rng.Dispose()

dotnet restore Fluxo.sln
dotnet run --project Fluxo.API
```

Substitua os dados Oracle pelos da sua instalação. As variáveis ficam disponíveis apenas nos processos iniciados a partir dessa janela do PowerShell.

Em ambiente Development, a API usa HTTP na porta 5000; Swagger fica em [http://localhost:5000/swagger](http://localhost:5000/swagger). Para o emulador Android, a URL correspondente é `http://10.0.2.2:5000/`.

Em Production, o Kestrel escuta HTTPS na porta 5001 e exige um certificado PFX provisionado fora do repositório:

```powershell
$env:ASPNETCORE_ENVIRONMENT = "Production"
$env:Kestrel__Certificates__Default__Path = "CAMINHO\api.pfx"
$env:Kestrel__Certificates__Default__Password = "SENHA_DO_PFX"
dotnet run --no-launch-profile --project Fluxo.API
```

Acesse `https://localhost:5001/swagger` no próprio computador. `0.0.0.0` é o endereço de escuta do servidor. Um certificado de desenvolvimento serve para testes locais; um ambiente público precisa de certificado válido para o domínio.

### Endpoints principais

| Método | Rota | Acesso |
|---|---|---|
| POST | `/api/auth/register` | Público |
| POST | `/api/auth/login` | Público; retorna JWT |
| GET | `/api/unidades`, `/api/unidades/{id}` | Público |
| GET | `/api/unidades/{id}/ocupacao` | Público |
| POST | `/api/atendimentos` | Cidadão autenticado |
| GET | `/api/atendimentos/minhas-senhas`, `/api/atendimentos/{id}` | JWT |
| DELETE | `/api/atendimentos/{id}` | Dono da senha ou Admin; cancelamento lógico |
| POST | `/api/atendimentos/{id}/chamar` | Admin |
| PUT | `/api/atendimentos/{id}/finalizar` | Admin |
| POST | `/api/sensores/leituras` | Header `X-Sensor-Api-Key` |

O Swagger documenta os payloads e respostas. No botão **Authorize**, informe o JWT como Bearer token. O cancelamento usa DELETE, preserva o registro e a auditoria e retorna 204.

### Postman

Importe no Postman:

- `backend/postman/Fluxo-API.postman_collection.json`
- `backend/postman/Fluxo-local.postman_environment.json`

Ative o environment **Fluxo local** e ajuste `baseUrl` conforme o endereço da API. Faça login para a collection salvar o JWT no environment. Use o usuário Admin para chamar ou finalizar atendimentos.

Para testar telemetria, copie o valor carregado pela API na janela em que ela foi iniciada:

```powershell
$env:Sensor__ApiKey
```

Cole-o na variável local/segura `sensorApiKey` do environment. A collection envia essa variável no header `X-Sensor-Api-Key`. Não exporte nem compartilhe o environment com o segredo preenchido. Se receber 401, confirme que a chave é idêntica à carregada pela API.

## 3. App Android

Requisitos: Android Studio com JDK 17 e Android SDK Platform 37. Abra a pasta `frontend`, aguarde a sincronização do Gradle, inicie a API e execute a configuração `app` em um emulador ou aparelho.

O emulador padrão usa `http://10.0.2.2:5000/`.
```powershell
.\gradlew.bat assembleDebug -PfluxoApiBaseUrl=http://192.168.0.10:5000/
```

Troque o IP pelo endereço do computador que hospeda a API e permita a conexão no firewall. Para compilar pelo terminal, na pasta `frontend`:

```powershell
.\gradlew.bat :app:assembleDebug
```

Uma versão release exige URL HTTPS acessível pelo dispositivo e terminada em barra:

```powershell
.\gradlew.bat assembleRelease -PfluxoApiBaseUrl=https://api.seudominio/
```

Também é possível definir `FLUXO_API_BASE_URL`. A permissão de rede local pode ser solicitada no Android 17/API 37; autorize-a para o app acessar a API local.

## 4. Sensores IoT — Node-RED e HiveMQ

O flow completo está em [iot/fluxo flow node red.json](iot/fluxo%20flow%20node%20red.json). Ele simula sensores de ocupação e temperatura, publica via MQTT no broker público `broker.hivemq.com:1883`, assina os tópicos da unidade 1 e envia as leituras à API.

| Leitura | Tópico | Alerta da API |
|---|---|---|
| Ocupação em pessoas | `fiap/fluxo/unidade/1/ocupacao` | A partir de 96 pessoas |
| Temperatura em C | `fiap/fluxo/unidade/1/temperatura` | Acima de 27 C ou abaixo de 18 C |

O broker é público: use somente dados simulados e um Client ID diferente por instância do Node-RED. A rota recebe `POST /api/sensores/leituras`; HTTP 201 confirma a leitura e a resposta inclui `alertaDisparado`.

### Configurar SENSOR_API_KEY

A API lê `Sensor__ApiKey`; o flow Node-RED lê `SENSOR_API_KEY`. Configure o mesmo segredo nos dois processos. Na janela da API, consulte e copie a chave com `$env:Sensor__ApiKey`. Em outra janela do PowerShell, antes de iniciar o Node-RED:

```powershell
$env:SENSOR_API_KEY = "COLE_A_MESMA_CHAVE"
node-red
```

Se o Node-RED já estava aberto, encerre-o e inicie-o novamente para herdar a variável. Não grave o segredo no flow, no Debug nem no arquivo exportado. HTTP 401 indica chave ausente ou diferente.

### Executar o flow e acompanhar os envios

1. Inicie a API e o servidor Node-RED (`node-red`); abra [http://localhost:1880](http://localhost:1880).
2. No menu do editor, escolha **Import > select a file to import** e selecione `iot/fluxo flow node red.json`. Importe-o como um novo flow.
3. Confira os dois nós Inject, o broker MQTT e a URL `http://localhost:5000/api/sensores/leituras`. Clique **Deploy**.
4. Abra a aba **Debug**. Os Injects publicam a cada 10 segundos; também é possível dispará-los pelos botões ao lado dos nós. O Debug mostra a resposta da API e `alertaDisparado`.
5. Como os dados são aleatórios, aguarde leituras que atinjam os limites. O histórico de ocupação pode ser visualizado em `GET http://localhost:5000/api/unidades/1/ocupacao`.

O histórico exibido pela rota de ocupação e pela tela atual do app é de ocupação; leituras e alertas de temperatura são salvos e retornados pelo POST, mas não aparecem nessa tela.

## Testes

Na pasta `backend`, execute:

```powershell
dotnet test Fluxo.sln --configuration Release --logger "console;verbosity=normal"
```

Os testes de integração usam EF Core InMemory e não exigem conexão com Oracle. O log salvo no projeto registra 10 testes unitários e 6 de integração aprovados; os casos estão no [plano de testes](tests/Plano_de_Testes.md).

## Segurança implementada

- Senhas com hash BCrypt, validação de entradas e autorização por perfil.
- JWT assinado com HMAC-SHA256; chaves JWT e IoT fortes, distintas e configuradas fora do código.
- Entity Framework Core com consultas parametrizadas.
- HTTPS exigido em release; tráfego HTTP local é destinado ao desenvolvimento.

## Uso de IA generativa

Codex foi utilizado como apoio para revisar requisitos, diagnosticar problemas, implementar e revisar partes do código e preparar documentação e evidências. As decisões finais, desenvolvimento geral, revisão, execução e validação do projeto foram responsabilidade do grupo.

## Grupo

**Fluxo** — Turma **3ESOA**, Engenharia de Software.

- Samuel Batista Viana — RM556566
- Larissa Queiroz Mattos Bosso — RM556599
- Otávio Augusto Cimino Sampietro Uzal — RM555007
