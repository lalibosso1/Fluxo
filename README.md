<div align="center">

# 🚦 Fluxo

**Atendimento público mais simples, organizado e conectado.**

Fila virtual para serviços públicos com aplicativo Android, API REST, banco Oracle e telemetria IoT.

![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![ASP.NET Core](https://img.shields.io/badge/ASP.NET%20Core-JWT-512BD4?logo=dotnet&logoColor=white)
![Oracle](https://img.shields.io/badge/Oracle-EF%20Core-F80000?logo=oracle&logoColor=white)
![MQTT](https://img.shields.io/badge/MQTT-HiveMQ-660066?logo=mqtt&logoColor=white)
![Node-RED](https://img.shields.io/badge/Node--RED-IoT-8F0000?logo=nodered&logoColor=white)

FIAP • Global Solution 2026/2 • CitizenTech • Turma 3ESOA • Engenharia de Software

</div>

---

## 📌 Sobre o projeto

Sem saber quanto vai esperar ou quão cheia está a unidade, o cidadão decide no escuro. O **Fluxo** transforma a fila em informação e conecta a jornada do cidadão à situação real da unidade de atendimento.

| O problema | Com o Fluxo |
|---|---|
| Pouca previsibilidade: a espera é difícil de antecipar. | **Consulte unidades**, veja serviços e ocupação. |
| Deslocamento incerto: a unidade pode estar cheia na chegada. | **Retire uma senha** e acompanhe posição e previsão. |
| Fila fragmentada: a informação não acompanha a jornada. | **Atualize o atendimento**: a equipe chama e finaliza senhas. |

### Como funciona

- O **aplicativo Android** mostra unidades, senhas e ocupação.
- A **API REST** aplica as regras de atendimento e persiste os dados no **Oracle**.
- **Sensores simulados** (ocupação e temperatura) enviam telemetria por **MQTT** e **Node-RED** para a mesma API, que registra a leitura e retorna se houve alerta.

---

## 🏗️ Arquitetura

```mermaid
flowchart LR
    subgraph Mobile
        APP["📱 App Android<br/>Kotlin • Jetpack Compose"]
    end

    subgraph Backend
        API["⚙️ API Fluxo<br/>ASP.NET Core • JWT"]
        DB[("🗄️ Oracle<br/>dados e histórico")]
    end

    subgraph IoT
        INJ["Injects Node-RED<br/>leituras simuladas"]
        MQTT["HiveMQ<br/>broker MQTT"]
        SUB["Node-RED<br/>subscriber"]
    end

    APP -- "REST / JSON" --> API
    API -- "EF Core" --> DB
    INJ --> MQTT --> SUB
    SUB -- "POST /api/sensores/leituras" --> API
```

### Stack

| Camada | Tecnologias |
|---|---|
| Mobile | Kotlin, Jetpack Compose, Retrofit |
| API | ASP.NET Core, JWT Bearer, EF Core, Swagger |
| Banco de dados | Oracle Database |
| IoT | Node-RED, HiveMQ (MQTT) |
| Testes | Unitários e de integração (`WebApplicationFactory` + EF Core InMemory) |
| Documentação | Swagger, collection Postman |

---

## 🗂️ Conteúdo do projeto

O trabalho cobre seis partes da rubrica:

1. Banco de dados
2. API RESTful
3. Plano e execução de testes
4. Aplicativo mobile
5. Segurança da informação
6. Simulação IoT

<!-- AJUSTE: troque os nomes das pastas abaixo pelos que existem no seu repositório. -->

```text
.
├── database/    # scripts SQL (estrutura, carga inicial, consultas analíticas)
├── api/         # API ASP.NET Core (Controller • Service • Repository)
├── mobile/      # aplicativo Android (Kotlin + Jetpack Compose)
├── iot/         # fluxos Node-RED
├── tests/       # plano de testes, log de execução e projetos de teste
├── postman/     # collection Postman
└── docs/        # relatório técnico (PDF) e slides do pitch
```

---

## 1 · 🗄️ Banco de dados

O schema Oracle tem **8 entidades**, com chaves primárias e estrangeiras, constraints de domínio e cardinalidades que preservam integridade e histórico.

- **3 scripts SQL**: estrutura das tabelas, carga inicial e consultas analíticas.
- **5 consultas analíticas** com JOINs, agregações e funções analíticas.

### Modelo relacional

```mermaid
erDiagram
    TB_UNIDADE ||--o{ TB_SENSOR : possui
    TB_UNIDADE ||--o{ TB_UNIDADE_SERVICO : oferece
    TB_SERVICO ||--o{ TB_UNIDADE_SERVICO : disponivel_em
    TB_USUARIO ||--o{ TB_ATENDIMENTO : emite
    TB_UNIDADE_SERVICO ||--o{ TB_ATENDIMENTO : gera
    TB_ATENDIMENTO ||--o{ TB_EVENTO_FILA : registra_historico
    TB_SENSOR ||--o{ TB_LEITURA_SENSOR : gera

    TB_UNIDADE {
        int id PK
        string nome
        string endereco
        string bairro
        string cidade
        string uf
        int capacidade_maxima
        string horario_funcionamento
        int ativa
    }
    TB_SERVICO {
        int id PK
        string nome
        string descricao
        int duracao_media_minutos
        string prefixo_senha
    }
    TB_UNIDADE_SERVICO {
        int id PK
        int unidade_id FK
        int servico_id FK
        int guiches_disponiveis
        int ativo
    }
    TB_USUARIO {
        int id PK
        string nome
        string email UK
        string senha_hash
        string perfil
        int ativo
        date criado_em
    }
    TB_ATENDIMENTO {
        int id PK
        int usuario_id FK
        int unidade_servico_id FK
        string numero_senha UK
        string status
        date criado_em
        date atualizado_em
    }
    TB_EVENTO_FILA {
        int id PK
        int atendimento_id FK
        string tipo_evento
        string observacao
        date data_hora
    }
    TB_SENSOR {
        int id PK
        int unidade_id FK
        string identificador_hardware UK
        string tipo_sensor
        decimal limite_alerta
        int ativo
    }
    TB_LEITURA_SENSOR {
        int id PK
        int sensor_id FK
        decimal valor_medido
        string unidade_medida
        int alerta_disparado
        date data_hora
    }
```

### Consultas analíticas

1. Tempo médio de espera e de atendimento por serviço/unidade.
2. Taxas de cancelamento e conclusão por unidade.
3. Picos de atendimento por faixa horária.
4. Média e pico de ocupação IoT por unidade.
5. Ranking diário de unidades mais demandadas.

---

## 2 · 🔌 API RESTful

A API separa responsabilidades em três camadas:

| Camada | Responsabilidade |
|---|---|
| **Controller** | Rotas, DTOs e tradução HTTP |
| **Service** | Regras de autenticação, fila e sensores |
| **Repository** | Acesso ao Oracle via EF Core |

### Endpoints

| Método | Rota | Descrição | Resposta |
|---|---|---|---|
| `POST` | `/api/auth/register` | Cadastro de usuário | `201` |
| `POST` | `/api/auth/login` | Login | JWT |
| `GET` | `/api/unidades` | Catálogo de unidades | `200` |
| `GET` | `/api/unidades/{id}/ocupacao` | Ocupação da unidade | `200` |
| `POST` | `/api/atendimentos` | Retira senha (autenticado) | `201` |
| `GET` | `/api/atendimentos/minhas-senhas` | Lista as senhas do usuário | `200` |
| `GET` | `/api/atendimentos/{id}` | Detalhe e posição (autorização por usuário) | `200` |
| `POST` | `/api/atendimentos/{id}/chamar` | Chama a senha (**Admin**) | `200` |
| `PUT` | `/api/atendimentos/{id}/finalizar` | Finaliza o atendimento (**Admin**) | `200` |
| `DELETE` | `/api/atendimentos/{id}` | Cancelamento lógico, preservando a auditoria | `204` |
| `POST` | `/api/sensores/leituras` | Ingestão IoT, protegida por chave (`X-Sensor-Api-Key`) | `201` |

Os endpoints estão documentados no **Swagger** e na **collection Postman**. As validações e os status HTTP cobrem sucesso, autenticação, recurso inexistente e conflito de estado.

---

## 3 · ✅ Plano e execução de testes

O plano descreve **11 cenários** com entradas e resultados esperados, incluindo erros de autenticação, acesso negado, recurso inexistente, transições da fila e alertas de sensor.

| Resultado | Quantidade |
|---|---|
| Testes executados | **16** |
| Unitários aprovados | **10** |
| Integração aprovados | **6** |

**Cobertura**

- Cadastro e login, incluindo credenciais inválidas.
- Criação de senha, permissões e chamada administrativa.
- Leituras IoT abaixo e acima dos limites de alerta.
- `DELETE` repetido com preservação de auditoria e `PUT` repetido sem evento duplicado.

Os testes de integração usam `WebApplicationFactory` e EF Core InMemory, portanto **não dependem de um Oracle ativo**. O plano e o log completo estão na pasta `tests`.

---

## 4 · 📱 Aplicativo mobile

App Android em **Kotlin + Jetpack Compose**, consumindo a API via **Retrofit**, com fluxos para cidadãos e atendentes. Estados de carregamento, erro e resposta das ações orientam o usuário.

| Tela | Função |
|---|---|
| Login e cadastro | Acesso do cidadão e criação de conta |
| Unidades | Lista de unidades, horários e indicador de lotação |
| Minhas senhas | Acompanhamento das senhas retiradas |
| Detalhe da senha | Número da senha, pessoas à frente e tempo estimado |
| Painel do atendente | Chamar e finalizar atendimentos; ocupação das unidades |

O indicador visual de lotação usa o alerta e a ocupação retornados pela API.

---

## 5 · 🔐 Segurança da informação

| Controle | Implementação | Resultado |
|---|---|---|
| Senha | BCrypt com work factor 12 e salt individual | Nenhuma senha em texto puro |
| Autorização | JWT Bearer e RBAC (Cidadão/Admin) | Ações administrativas e de propriedade controladas |
| Validação | DTOs, DataAnnotations e limites de tamanho | Entradas inválidas rejeitadas |
| SQL Injection | Consultas EF Core/LINQ parametrizadas | Sem concatenação de SQL com entrada do usuário |
| Transporte | HTTPS no Kestrel (Production); tráfego em texto claro bloqueado no release mobile | Smoke test local: HTTP 200 via TLS 1.3 |
| IoT | Chave distinta e comparação em tempo constante | `POST` exige o header `X-Sensor-Api-Key` |

> **Nota sobre o certificado:** o smoke test HTTPS usou um certificado de desenvolvimento local. A rubrica não exige deploy público nem certificado de domínio.

---

## 6 · 📡 Simulação IoT

Nós *inject* do Node-RED simulam ocupação e temperatura e publicam em tópicos do HiveMQ. Um *subscriber* encaminha as mensagens recebidas para `POST /api/sensores/leituras`. A API persiste a leitura e retorna `alertaDisparado`.

```mermaid
flowchart LR
    A["Injects<br/>leituras simuladas"] --> B["HiveMQ<br/>broker MQTT"]
    B --> C["Node-RED<br/>subscriber"]
    C --> D["API REST<br/>POST /api/sensores/leituras"]
    D --> E[("Oracle<br/>histórico + alerta")]
```

### Sensores

| Sensor | Medida | Regra de alerta |
|---|---|---|
| `SENSOR-OCUP-001` | Ocupação (pessoas) | `>= 96` |
| `SENSOR-TEMP-001` | Temperatura (°C) | `> 27` ou `< 18` |

### Exemplos de resposta da API

Ocupação com alerta (106 pessoas):

```json
{
  "id": 152,
  "sensorId": 1,
  "valorMedido": 106,
  "unidadeMedida": "pessoas",
  "alertaDisparado": true,
  "dataHora": "2026-11-17T20:56:57.6160528-03:00"
}
```

Temperatura com alerta (27,8 °C):

```json
{
  "id": 129,
  "sensorId": 2,
  "valorMedido": 27.8,
  "unidadeMedida": "C",
  "alertaDisparado": true,
  "dataHora": "2026-11-17T20:54:57.7352495-03:00"
}
```

Os dois caminhos MQTT → API e os alertas foram validados pelo grupo (HTTP 201).

> **Limitação conhecida:** o app sinaliza ocupação alta, mas o alerta de temperatura é calculado e persistido apenas no backend, sem tela própria no app.

---

## 🌍 Impacto e ODS

Contribuições que a solução busca apoiar (o impacto em escala ainda não foi medido):

| ODS | Tema | Contribuição |
|---|---|---|
| **ODS 11** | Cidades e comunidades sustentáveis | Mais informação para organizar deslocamentos e reduzir aglomeração |
| **ODS 10** | Redução das desigualdades | Acesso mais claro a informações sobre serviços públicos |
| **ODS 9** | Inovação e infraestrutura | IoT, API e app conectados em um fluxo único |

### Evidências do projeto

| 8 | 11 | 16 | 2 |
|:---:|:---:|:---:|:---:|
| tabelas Oracle | cenários planejados | testes aprovados | sensores integrados |

---

## 🚀 Como executar

<!-- AJUSTE: confirme caminhos, nomes de variáveis e versões antes de publicar. -->

### Pré-requisitos

- .NET SDK compatível com o projeto
- Oracle Database acessível
- Android Studio (para o app)
- Node-RED e acesso a um broker MQTT (HiveMQ)

### Passo a passo

**1. Banco de dados** — execute os três scripts SQL, nesta ordem:

1. Estrutura das tabelas
2. Carga inicial
3. Consultas analíticas (somente `SELECT`)

**2. API**

```bash
cd api
# configure a connection string do Oracle, a chave do JWT e a chave de sensores
dotnet run
```

O Swagger fica disponível na URL exibida no console.

**3. Testes**

```bash
dotnet test
```

**4. Aplicativo Android**

Abra a pasta `mobile` no Android Studio, aponte a URL base da API e execute em um emulador ou dispositivo.

**5. Simulação IoT**

Importe o fluxo no Node-RED, configure o broker HiveMQ e a chave `X-Sensor-Api-Key`, e dispare os *injects*.

> ⚠️ **Nunca versione** connection strings, chaves de JWT ou a chave de sensores. Use variáveis de ambiente ou `appsettings` locais fora do controle de versão.

---

<div align="center">

**Fluxo** • CitizenTech • Global Solution 2026/2
3ESOA • Engenharia de Software • FIAP

*A fila começa antes do atendimento.*

</div>
