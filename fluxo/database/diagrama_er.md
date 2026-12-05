# Diagrama Entidade-Relacionamento — Projeto Fluxo

> **SGBD:** MySQL 8.0 | **Normalização:** 3FN | **Engine:** InnoDB

```mermaid
erDiagram
    tb_usuario {
        int id PK
        varchar nome
        varchar email UK
        varchar senha_hash
        enum perfil
        tinyint ativo
        datetime criado_em
    }

    tb_unidade {
        int id PK
        varchar nome
        varchar endereco
        varchar bairro
        varchar cidade
        char uf
        int capacidade_maxima
        varchar horario_funcionamento
        tinyint ativa
    }

    tb_servico {
        int id PK
        varchar nome
        text descricao
        int duracao_media_minutos
        char prefixo_senha
    }

    tb_unidade_servico {
        int id PK
        int unidade_id FK
        int servico_id FK
        int guiches_disponiveis
        tinyint ativo
    }

    tb_atendimento {
        int id PK
        int usuario_id FK
        int unidade_servico_id FK
        varchar numero_senha UK
        enum status
        datetime criado_em
        datetime atualizado_em
    }

    tb_evento_fila {
        int id PK
        int atendimento_id FK
        enum tipo_evento
        varchar observacao
        datetime data_hora
    }

    tb_sensor {
        int id PK
        int unidade_id FK
        varchar identificador_hardware UK
        enum tipo_sensor
        decimal limite_alerta
        tinyint ativo
    }

    tb_leitura_sensor {
        int id PK
        int sensor_id FK
        decimal valor_medido
        varchar unidade_medida
        tinyint alerta_disparado
        datetime data_hora
    }

    tb_usuario       ||--o{ tb_atendimento      : "emite"
    tb_unidade       ||--o{ tb_unidade_servico  : "oferece"
    tb_servico       ||--o{ tb_unidade_servico  : "disponivel_em"
    tb_unidade_servico ||--o{ tb_atendimento    : "gera"
    tb_atendimento   ||--o{ tb_evento_fila      : "registra_historico"
    tb_unidade       ||--o{ tb_sensor           : "possui"
    tb_sensor        ||--o{ tb_leitura_sensor   : "gera"
```

## Cardinalidades

| Relacionamento | Cardinalidade | Descrição |
|---|---|---|
| `tb_usuario` → `tb_atendimento` | 1 : N | Um usuário pode ter várias senhas ao longo do tempo |
| `tb_unidade` ↔ `tb_servico` | N : N via `tb_unidade_servico` | Uma unidade oferece vários serviços; um serviço está em várias unidades |
| `tb_unidade_servico` → `tb_atendimento` | 1 : N | Cada senha pertence a um par unidade/serviço específico |
| `tb_atendimento` → `tb_evento_fila` | 1 : N | Cada senha tem um histórico completo de transições de estado |
| `tb_unidade` → `tb_sensor` | 1 : N | Uma unidade pode ter múltiplos sensores IoT instalados |
| `tb_sensor` → `tb_leitura_sensor` | 1 : N | Cada sensor gera leituras periódicas armazenadas no histórico |

## Fluxo de Vida de uma Senha (tb_atendimento.status)

```
AGUARDANDO → CHAMADO → EM_ATENDIMENTO → FINALIZADO
                    ↘
                     CANCELADO
```

> [!NOTE]
> Um atendimento com status `FINALIZADO` ou `CANCELADO` **não pode retornar** a estados anteriores.
> Essa regra de negócio é implementada na camada de **Service** no backend C#.

## Tipos de Evento (tb_evento_fila.tipo_evento)

| Evento | Disparado quando |
|---|---|
| `CRIADA` | Cidadão emite a senha (POST /api/atendimentos) |
| `CHAMADA` | Atendente chama a próxima senha (POST /api/atendimentos/{id}/chamar) |
| `ATENDIMENTO_INICIADO` | Cidadão se apresenta e o atendimento começa |
| `ATENDIMENTO_FINALIZADO` | Atendimento concluído com sucesso |
| `CANCELADA` | Cidadão ou sistema cancela a senha |

## Tipos de Sensor IoT (tb_sensor.tipo_sensor)

| Tipo | Mede | Unidade | Limite de Alerta |
|---|---|---|---|
| `OCUPACAO_PESSOAS` | Pessoas presentes na sala de espera | pessoas | 80% da `capacidade_maxima` da unidade |
| `TEMPERATURA_AMBIENTE` | Temperatura da recepção | °C | 27°C (calor) / 18°C (frio) |
