-- ============================================================
-- FLUXO - CitizenTech Global Solution 2026/2 - FIAP
-- Script 01: Criacao do Schema e Tabelas (DDL) - SQL PURO
-- SGBD: Oracle Database (12c R2 ou superior)
-- Cliente: SQL Developer, DBeaver, Oracle Live SQL
-- ============================================================
-- INSTRUCAO: Se precisar re-executar do zero, rode primeiro o
-- bloco de DROPs abaixo (na ordem correta de FKs), depois o restante.
-- ============================================================

-- ==============================
-- REMOCAO DAS TABELAS (re-run)
-- Execute este bloco separado se as tabelas ja existirem.
-- ==============================
DROP TABLE TB_LEITURA_SENSOR CASCADE CONSTRAINTS PURGE;
DROP TABLE TB_SENSOR          CASCADE CONSTRAINTS PURGE;
DROP TABLE TB_EVENTO_FILA     CASCADE CONSTRAINTS PURGE;
DROP TABLE TB_ATENDIMENTO     CASCADE CONSTRAINTS PURGE;
DROP TABLE TB_UNIDADE_SERVICO CASCADE CONSTRAINTS PURGE;
DROP TABLE TB_SERVICO         CASCADE CONSTRAINTS PURGE;
DROP TABLE TB_UNIDADE         CASCADE CONSTRAINTS PURGE;
DROP TABLE TB_USUARIO         CASCADE CONSTRAINTS PURGE;

-- ============================================================
-- TB_USUARIO
-- ============================================================
CREATE TABLE TB_USUARIO (
    id          NUMBER         GENERATED ALWAYS AS IDENTITY,
    nome        VARCHAR2(120)  NOT NULL,
    email       VARCHAR2(180)  NOT NULL,
    senha_hash  VARCHAR2(255)  NOT NULL,
    perfil      VARCHAR2(10)   DEFAULT 'CIDADAO' NOT NULL,
    ativo       NUMBER(1)      DEFAULT 1 NOT NULL,
    criado_em   DATE           DEFAULT SYSDATE NOT NULL,
    CONSTRAINT pk_usuario       PRIMARY KEY (id),
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('CIDADAO','ADMIN')),
    CONSTRAINT ck_usuario_ativo  CHECK (ativo IN (0,1))
);

-- ============================================================
-- TB_UNIDADE
-- ============================================================
CREATE TABLE TB_UNIDADE (
    id                    NUMBER         GENERATED ALWAYS AS IDENTITY,
    nome                  VARCHAR2(150)  NOT NULL,
    endereco              VARCHAR2(255)  NOT NULL,
    bairro                VARCHAR2(100)  NOT NULL,
    cidade                VARCHAR2(100)  DEFAULT 'Sao Paulo' NOT NULL,
    uf                    CHAR(2)        DEFAULT 'SP' NOT NULL,
    capacidade_maxima     NUMBER(5)      DEFAULT 50 NOT NULL,
    horario_funcionamento VARCHAR2(100)  NOT NULL,
    ativa                 NUMBER(1)      DEFAULT 1 NOT NULL,
    CONSTRAINT pk_unidade            PRIMARY KEY (id),
    CONSTRAINT ck_unidade_capacidade CHECK (capacidade_maxima > 0),
    CONSTRAINT ck_unidade_ativa      CHECK (ativa IN (0,1))
);

-- ============================================================
-- TB_SERVICO
-- ============================================================
CREATE TABLE TB_SERVICO (
    id                    NUMBER         GENERATED ALWAYS AS IDENTITY,
    nome                  VARCHAR2(150)  NOT NULL,
    descricao             VARCHAR2(500),
    duracao_media_minutos NUMBER(5)      DEFAULT 15 NOT NULL,
    prefixo_senha         CHAR(2)        DEFAULT 'SA' NOT NULL,
    CONSTRAINT pk_servico         PRIMARY KEY (id),
    CONSTRAINT ck_servico_duracao CHECK (duracao_media_minutos > 0)
);

-- ============================================================
-- TB_UNIDADE_SERVICO  (N:N entre unidade e servico)
-- ============================================================
CREATE TABLE TB_UNIDADE_SERVICO (
    id                   NUMBER     GENERATED ALWAYS AS IDENTITY,
    unidade_id           NUMBER     NOT NULL,
    servico_id           NUMBER     NOT NULL,
    guiches_disponiveis  NUMBER(3)  DEFAULT 1 NOT NULL,
    ativo                NUMBER(1)  DEFAULT 1 NOT NULL,
    CONSTRAINT pk_unidade_servico  PRIMARY KEY (id),
    CONSTRAINT uq_unidade_servico  UNIQUE (unidade_id, servico_id),
    CONSTRAINT fk_us_unidade       FOREIGN KEY (unidade_id) REFERENCES TB_UNIDADE(id),
    CONSTRAINT fk_us_servico       FOREIGN KEY (servico_id) REFERENCES TB_SERVICO(id),
    CONSTRAINT ck_us_guiches       CHECK (guiches_disponiveis > 0),
    CONSTRAINT ck_us_ativo         CHECK (ativo IN (0,1))
);

-- ============================================================
-- TB_ATENDIMENTO  (senha virtual na fila)
-- Status: AGUARDANDO -> CHAMADO -> EM_ATENDIMENTO -> FINALIZADO
--                                                 \-> CANCELADO
-- ============================================================
CREATE TABLE TB_ATENDIMENTO (
    id                   NUMBER        GENERATED ALWAYS AS IDENTITY,
    usuario_id           NUMBER        NOT NULL,
    unidade_servico_id   NUMBER        NOT NULL,
    numero_senha         VARCHAR2(10)  NOT NULL,
    status               VARCHAR2(20)  DEFAULT 'AGUARDANDO' NOT NULL,
    criado_em            DATE          DEFAULT SYSDATE NOT NULL,
    atualizado_em        DATE          DEFAULT SYSDATE NOT NULL,
    CONSTRAINT pk_atendimento         PRIMARY KEY (id),
    CONSTRAINT uq_atendimento_senha   UNIQUE (unidade_servico_id, numero_senha),
    CONSTRAINT fk_at_usuario          FOREIGN KEY (usuario_id)
                                          REFERENCES TB_USUARIO(id),
    CONSTRAINT fk_at_unidade_servico  FOREIGN KEY (unidade_servico_id)
                                          REFERENCES TB_UNIDADE_SERVICO(id),
    CONSTRAINT ck_at_status           CHECK (status IN (
        'AGUARDANDO','CHAMADO','EM_ATENDIMENTO','FINALIZADO','CANCELADO'
    ))
);

CREATE INDEX idx_atendimento_fila
    ON TB_ATENDIMENTO (unidade_servico_id, status, criado_em);

-- ============================================================
-- TB_EVENTO_FILA  (historico auditavel de transicoes)
-- ============================================================
CREATE TABLE TB_EVENTO_FILA (
    id              NUMBER         GENERATED ALWAYS AS IDENTITY,
    atendimento_id  NUMBER         NOT NULL,
    tipo_evento     VARCHAR2(30)   NOT NULL,
    observacao      VARCHAR2(255),
    data_hora       DATE           DEFAULT SYSDATE NOT NULL,
    CONSTRAINT pk_evento_fila    PRIMARY KEY (id),
    CONSTRAINT fk_ef_atendimento FOREIGN KEY (atendimento_id)
                                     REFERENCES TB_ATENDIMENTO(id),
    CONSTRAINT ck_ef_tipo CHECK (tipo_evento IN (
        'CRIADA','CHAMADA','ATENDIMENTO_INICIADO',
        'ATENDIMENTO_FINALIZADO','CANCELADA'
    ))
);

CREATE INDEX idx_evento_atendimento
    ON TB_EVENTO_FILA (atendimento_id, data_hora);

-- ============================================================
-- TB_SENSOR  (dispositivo IoT simulado via Node-RED/HiveMQ)
-- ============================================================
CREATE TABLE TB_SENSOR (
    id                     NUMBER        GENERATED ALWAYS AS IDENTITY,
    unidade_id             NUMBER        NOT NULL,
    identificador_hardware VARCHAR2(60)  NOT NULL,
    tipo_sensor            VARCHAR2(30)  NOT NULL,
    limite_alerta          NUMBER(8,2)   NOT NULL,
    ativo                  NUMBER(1)     DEFAULT 1 NOT NULL,
    CONSTRAINT pk_sensor                 PRIMARY KEY (id),
    CONSTRAINT uq_sensor_identificador   UNIQUE (identificador_hardware),
    CONSTRAINT fk_sen_unidade            FOREIGN KEY (unidade_id)
                                             REFERENCES TB_UNIDADE(id),
    CONSTRAINT ck_sen_tipo  CHECK (tipo_sensor IN (
        'OCUPACAO_PESSOAS','TEMPERATURA_AMBIENTE'
    )),
    CONSTRAINT ck_sen_ativo CHECK (ativo IN (0,1))
);

-- ============================================================
-- TB_LEITURA_SENSOR  (medicoes periodicas enviadas pelos sensores)
-- ============================================================
CREATE TABLE TB_LEITURA_SENSOR (
    id               NUMBER        GENERATED ALWAYS AS IDENTITY,
    sensor_id        NUMBER        NOT NULL,
    valor_medido     NUMBER(8,2)   NOT NULL,
    unidade_medida   VARCHAR2(20)  NOT NULL,
    alerta_disparado NUMBER(1)     DEFAULT 0 NOT NULL,
    data_hora        DATE          DEFAULT SYSDATE NOT NULL,
    CONSTRAINT pk_leitura_sensor PRIMARY KEY (id),
    CONSTRAINT fk_ls_sensor      FOREIGN KEY (sensor_id)
                                     REFERENCES TB_SENSOR(id),
    CONSTRAINT ck_ls_alerta      CHECK (alerta_disparado IN (0,1))
);

CREATE INDEX idx_leitura_sensor_data
    ON TB_LEITURA_SENSOR (sensor_id, data_hora);
