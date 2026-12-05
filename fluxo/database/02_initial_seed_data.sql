-- ============================================================
-- FLUXO - CitizenTech Global Solution 2026/2 - FIAP
-- Script 02: Dados de Demonstracao (DML - Seed Data)
-- SGBD: Oracle Database (12c R2 ou superior)
-- Executar APOS o script 01_create_database_and_tables.sql
-- ============================================================

-- ============================================================
-- USUARIOS
-- Senhas geradas com BCrypt work factor 12.
-- Senha real de TODOS os usuarios de teste: "Fiap@2026"
-- ============================================================
INSERT INTO TB_USUARIO (nome, email, senha_hash, perfil) VALUES
  ('Admin Poupatempo',
   'admin@fluxo.gov.br',
   '$2a$12$3M0FyzoL44JZze.v3M8qruRlPoeofnej90UEGBd67fdcJnd3UW42e',
   'ADMIN');

INSERT INTO TB_USUARIO (nome, email, senha_hash, perfil) VALUES
  ('Ana Beatriz Souza',
   'ana.souza@email.com',
   '$2a$12$3M0FyzoL44JZze.v3M8qruRlPoeofnej90UEGBd67fdcJnd3UW42e',
   'CIDADAO');

INSERT INTO TB_USUARIO (nome, email, senha_hash, perfil) VALUES
  ('Carlos Eduardo Lima',
   'carlos.lima@email.com',
   '$2a$12$3M0FyzoL44JZze.v3M8qruRlPoeofnej90UEGBd67fdcJnd3UW42e',
   'CIDADAO');

INSERT INTO TB_USUARIO (nome, email, senha_hash, perfil) VALUES
  ('Fatima Aparecida Nunes',
   'fatima.nunes@email.com',
   '$2a$12$3M0FyzoL44JZze.v3M8qruRlPoeofnej90UEGBd67fdcJnd3UW42e',
   'CIDADAO');

INSERT INTO TB_USUARIO (nome, email, senha_hash, perfil) VALUES
  ('Renato Oliveira Martins',
   'renato.martins@email.com',
   '$2a$12$3M0FyzoL44JZze.v3M8qruRlPoeofnej90UEGBd67fdcJnd3UW42e',
   'CIDADAO');

-- ============================================================
-- UNIDADES DE ATENDIMENTO
-- ============================================================
INSERT INTO TB_UNIDADE (nome, endereco, bairro, cidade, uf, capacidade_maxima, horario_funcionamento) VALUES
  ('Poupatempo Se',
   'Praca do Carmo, s/n',
   'Se', 'Sao Paulo', 'SP', 120,
   'Seg-Sex 08:00-17:00 | Sab 08:00-12:00');

INSERT INTO TB_UNIDADE (nome, endereco, bairro, cidade, uf, capacidade_maxima, horario_funcionamento) VALUES
  ('UBS Vila Mariana',
   'Rua Vergueiro, 3550',
   'Vila Mariana', 'Sao Paulo', 'SP', 40,
   'Seg-Sex 07:00-16:00');

INSERT INTO TB_UNIDADE (nome, endereco, bairro, cidade, uf, capacidade_maxima, horario_funcionamento) VALUES
  ('Posto de Atendimento ao Cidadao Lapa',
   'Av. Antarctica, 760',
   'Lapa', 'Sao Paulo', 'SP', 60,
   'Seg-Sex 08:00-18:00');

-- ============================================================
-- SERVICOS PUBLICOS
-- ============================================================
INSERT INTO TB_SERVICO (nome, descricao, duracao_media_minutos, prefixo_senha) VALUES
  ('Emissao de RG (2a Via)',
   'Solicitacao e emissao da segunda via da Carteira de Identidade (RG).',
   25, 'RG');

INSERT INTO TB_SERVICO (nome, descricao, duracao_media_minutos, prefixo_senha) VALUES
  ('Vacinacao Adulto',
   'Aplicacao de vacinas do calendario nacional do adulto.',
   10, 'VA');

INSERT INTO TB_SERVICO (nome, descricao, duracao_media_minutos, prefixo_senha) VALUES
  ('Cartao SUS - Primeira Via',
   'Cadastro e emissao do Cartao Nacional de Saude (SUS) para novos usuarios.',
   15, 'CS');

INSERT INTO TB_SERVICO (nome, descricao, duracao_media_minutos, prefixo_senha) VALUES
  ('Atendimento Geral / Triagem',
   'Atendimento inicial para direcionar o cidadao ao servico correto.',
   8, 'AT');

-- ============================================================
-- VINCULO UNIDADE x SERVICO
-- Poupatempo Se (id=1): RG e Atendimento Geral
-- UBS Vila Mariana (id=2): Vacinacao, Cartao SUS e Atendimento Geral
-- Posto Lapa (id=3): RG, Cartao SUS e Atendimento Geral
-- ============================================================
-- tb_unidade_servico id=1
INSERT INTO TB_UNIDADE_SERVICO (unidade_id, servico_id, guiches_disponiveis) VALUES (1, 1, 5);
-- tb_unidade_servico id=2
INSERT INTO TB_UNIDADE_SERVICO (unidade_id, servico_id, guiches_disponiveis) VALUES (1, 4, 3);
-- tb_unidade_servico id=3
INSERT INTO TB_UNIDADE_SERVICO (unidade_id, servico_id, guiches_disponiveis) VALUES (2, 2, 2);
-- tb_unidade_servico id=4
INSERT INTO TB_UNIDADE_SERVICO (unidade_id, servico_id, guiches_disponiveis) VALUES (2, 3, 1);
-- tb_unidade_servico id=5
INSERT INTO TB_UNIDADE_SERVICO (unidade_id, servico_id, guiches_disponiveis) VALUES (2, 4, 1);
-- tb_unidade_servico id=6
INSERT INTO TB_UNIDADE_SERVICO (unidade_id, servico_id, guiches_disponiveis) VALUES (3, 1, 2);
-- tb_unidade_servico id=7
INSERT INTO TB_UNIDADE_SERVICO (unidade_id, servico_id, guiches_disponiveis) VALUES (3, 3, 1);
-- tb_unidade_servico id=8
INSERT INTO TB_UNIDADE_SERVICO (unidade_id, servico_id, guiches_disponiveis) VALUES (3, 4, 2);

-- ============================================================
-- ATENDIMENTOS (SENHAS VIRTUAIS)
-- Oracle: datas com TO_DATE('YYYY-MM-DD HH24:MI:SS', 'YYYY-MM-DD HH24:MI:SS')
-- ============================================================
-- Poupatempo / RG (unidade_servico_id=1)
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (2, 1, 'RG-0001', 'FINALIZADO',     TO_DATE('2026-11-12 08:10:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 08:48:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (3, 1, 'RG-0002', 'FINALIZADO',     TO_DATE('2026-11-12 08:20:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 09:10:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (4, 1, 'RG-0003', 'CANCELADO',      TO_DATE('2026-11-12 08:35:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 08:36:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (5, 1, 'RG-0004', 'FINALIZADO',     TO_DATE('2026-11-12 09:00:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 09:40:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (2, 1, 'RG-0005', 'EM_ATENDIMENTO', TO_DATE('2026-11-12 09:30:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 10:05:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (3, 1, 'RG-0006', 'CHAMADO',        TO_DATE('2026-11-12 09:45:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 10:15:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (4, 1, 'RG-0007', 'AGUARDANDO',     TO_DATE('2026-11-12 10:00:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 10:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (5, 1, 'RG-0008', 'AGUARDANDO',     TO_DATE('2026-11-12 10:10:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 10:10:00','YYYY-MM-DD HH24:MI:SS'));

-- Poupatempo / Atendimento Geral (unidade_servico_id=2)
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (2, 2, 'AT-0001', 'FINALIZADO',     TO_DATE('2026-11-12 08:05:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 08:14:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (3, 2, 'AT-0002', 'AGUARDANDO',     TO_DATE('2026-11-12 10:20:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 10:20:00','YYYY-MM-DD HH24:MI:SS'));

-- UBS / Vacinacao (unidade_servico_id=3)
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (4, 3, 'VA-0001', 'FINALIZADO',     TO_DATE('2026-11-12 07:30:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 07:42:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (5, 3, 'VA-0002', 'FINALIZADO',     TO_DATE('2026-11-12 07:45:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 07:58:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (2, 3, 'VA-0003', 'CANCELADO',      TO_DATE('2026-11-12 08:00:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 08:01:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (3, 3, 'VA-0004', 'AGUARDANDO',     TO_DATE('2026-11-12 10:25:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 10:25:00','YYYY-MM-DD HH24:MI:SS'));

-- UBS / Cartao SUS (unidade_servico_id=4)
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (4, 4, 'CS-0001', 'FINALIZADO',     TO_DATE('2026-11-12 07:15:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 07:33:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (5, 4, 'CS-0002', 'AGUARDANDO',     TO_DATE('2026-11-12 10:30:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 10:30:00','YYYY-MM-DD HH24:MI:SS'));

-- Posto Lapa / RG (unidade_servico_id=6)
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (2, 6, 'RG-0001', 'FINALIZADO',     TO_DATE('2026-11-12 08:30:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 09:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (3, 6, 'RG-0002', 'FINALIZADO',     TO_DATE('2026-11-12 09:00:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 09:28:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_ATENDIMENTO (usuario_id, unidade_servico_id, numero_senha, status, criado_em, atualizado_em) VALUES
  (4, 6, 'RG-0003', 'AGUARDANDO',     TO_DATE('2026-11-12 10:00:00','YYYY-MM-DD HH24:MI:SS'), TO_DATE('2026-11-12 10:00:00','YYYY-MM-DD HH24:MI:SS'));

-- ============================================================
-- EVENTOS DE FILA (HISTORICO DE ESTADOS)
-- ============================================================
-- RG-0001 Poupatempo (id=1) - ciclo completo
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (1, 'CRIADA',                TO_DATE('2026-11-12 08:10:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (1, 'CHAMADA',               TO_DATE('2026-11-12 08:35:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (1, 'ATENDIMENTO_INICIADO',  TO_DATE('2026-11-12 08:38:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (1, 'ATENDIMENTO_FINALIZADO',TO_DATE('2026-11-12 08:48:00','YYYY-MM-DD HH24:MI:SS'));

-- RG-0002 (id=2) - ciclo completo
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (2, 'CRIADA',                TO_DATE('2026-11-12 08:20:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (2, 'CHAMADA',               TO_DATE('2026-11-12 08:55:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (2, 'ATENDIMENTO_INICIADO',  TO_DATE('2026-11-12 09:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (2, 'ATENDIMENTO_FINALIZADO',TO_DATE('2026-11-12 09:10:00','YYYY-MM-DD HH24:MI:SS'));

-- RG-0003 (id=3) - cancelado
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (3, 'CRIADA',   TO_DATE('2026-11-12 08:35:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (3, 'CANCELADA', TO_DATE('2026-11-12 08:36:00','YYYY-MM-DD HH24:MI:SS'));

-- RG-0004 (id=4) - ciclo completo
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (4, 'CRIADA',                TO_DATE('2026-11-12 09:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (4, 'CHAMADA',               TO_DATE('2026-11-12 09:28:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (4, 'ATENDIMENTO_INICIADO',  TO_DATE('2026-11-12 09:30:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (4, 'ATENDIMENTO_FINALIZADO',TO_DATE('2026-11-12 09:40:00','YYYY-MM-DD HH24:MI:SS'));

-- RG-0005 (id=5) - em andamento
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (5, 'CRIADA',               TO_DATE('2026-11-12 09:30:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (5, 'CHAMADA',              TO_DATE('2026-11-12 10:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (5, 'ATENDIMENTO_INICIADO', TO_DATE('2026-11-12 10:05:00','YYYY-MM-DD HH24:MI:SS'));

-- RG-0006 (id=6) - chamado
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (6, 'CRIADA',  TO_DATE('2026-11-12 09:45:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (6, 'CHAMADA', TO_DATE('2026-11-12 10:15:00','YYYY-MM-DD HH24:MI:SS'));

-- VA-0001 (id=11) e VA-0002 (id=12) UBS - ciclos completos
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (11, 'CRIADA',                TO_DATE('2026-11-12 07:30:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (11, 'CHAMADA',               TO_DATE('2026-11-12 07:38:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (11, 'ATENDIMENTO_INICIADO',  TO_DATE('2026-11-12 07:40:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (11, 'ATENDIMENTO_FINALIZADO',TO_DATE('2026-11-12 07:42:00','YYYY-MM-DD HH24:MI:SS'));

INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (12, 'CRIADA',                TO_DATE('2026-11-12 07:45:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (12, 'CHAMADA',               TO_DATE('2026-11-12 07:50:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (12, 'ATENDIMENTO_INICIADO',  TO_DATE('2026-11-12 07:52:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (12, 'ATENDIMENTO_FINALIZADO',TO_DATE('2026-11-12 07:58:00','YYYY-MM-DD HH24:MI:SS'));

-- VA-0003 (id=13) - cancelado
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (13, 'CRIADA',   TO_DATE('2026-11-12 08:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (13, 'CANCELADA', TO_DATE('2026-11-12 08:01:00','YYYY-MM-DD HH24:MI:SS'));

-- CS-0001 (id=15) - ciclo completo
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (15, 'CRIADA',                TO_DATE('2026-11-12 07:15:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (15, 'CHAMADA',               TO_DATE('2026-11-12 07:22:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (15, 'ATENDIMENTO_INICIADO',  TO_DATE('2026-11-12 07:25:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_EVENTO_FILA (atendimento_id, tipo_evento, data_hora) VALUES (15, 'ATENDIMENTO_FINALIZADO',TO_DATE('2026-11-12 07:33:00','YYYY-MM-DD HH24:MI:SS'));

-- ============================================================
-- SENSORES IoT (Node-RED + HiveMQ)
-- Dois sensores por unidade: OCUPACAO e TEMPERATURA
-- ============================================================
-- Poupatempo Se (capacidade=120 -> 80% = 96 pessoas)
INSERT INTO TB_SENSOR (unidade_id, identificador_hardware, tipo_sensor, limite_alerta) VALUES (1, 'SENSOR-OCUP-001', 'OCUPACAO_PESSOAS',     96.00);
INSERT INTO TB_SENSOR (unidade_id, identificador_hardware, tipo_sensor, limite_alerta) VALUES (1, 'SENSOR-TEMP-001', 'TEMPERATURA_AMBIENTE',  27.00);
-- UBS Vila Mariana (capacidade=40 -> 80% = 32 pessoas)
INSERT INTO TB_SENSOR (unidade_id, identificador_hardware, tipo_sensor, limite_alerta) VALUES (2, 'SENSOR-OCUP-002', 'OCUPACAO_PESSOAS',     32.00);
INSERT INTO TB_SENSOR (unidade_id, identificador_hardware, tipo_sensor, limite_alerta) VALUES (2, 'SENSOR-TEMP-002', 'TEMPERATURA_AMBIENTE',  27.00);
-- Posto Lapa (capacidade=60 -> 80% = 48 pessoas)
INSERT INTO TB_SENSOR (unidade_id, identificador_hardware, tipo_sensor, limite_alerta) VALUES (3, 'SENSOR-OCUP-003', 'OCUPACAO_PESSOAS',     48.00);
INSERT INTO TB_SENSOR (unidade_id, identificador_hardware, tipo_sensor, limite_alerta) VALUES (3, 'SENSOR-TEMP-003', 'TEMPERATURA_AMBIENTE',  27.00);

-- ============================================================
-- LEITURAS DE SENSOR
-- ============================================================
-- Sensor Ocupacao Poupatempo (id=1, limite=96 pessoas)
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (1,  12, 'pessoas', 0, TO_DATE('2026-11-12 08:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (1,  34, 'pessoas', 0, TO_DATE('2026-11-12 08:30:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (1,  67, 'pessoas', 0, TO_DATE('2026-11-12 09:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (1,  98, 'pessoas', 1, TO_DATE('2026-11-12 09:30:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (1, 103, 'pessoas', 1, TO_DATE('2026-11-12 10:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (1,  89, 'pessoas', 0, TO_DATE('2026-11-12 10:30:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (1,  72, 'pessoas', 0, TO_DATE('2026-11-12 11:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (1,  45, 'pessoas', 0, TO_DATE('2026-11-12 14:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (1,  18, 'pessoas', 0, TO_DATE('2026-11-12 16:30:00','YYYY-MM-DD HH24:MI:SS'));

-- Sensor Temperatura Poupatempo (id=2, limite=27°C)
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (2, 21.5, 'graus C', 0, TO_DATE('2026-11-12 08:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (2, 23.0, 'graus C', 0, TO_DATE('2026-11-12 09:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (2, 27.8, 'graus C', 1, TO_DATE('2026-11-12 10:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (2, 28.5, 'graus C', 1, TO_DATE('2026-11-12 11:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (2, 25.0, 'graus C', 0, TO_DATE('2026-11-12 14:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (2, 22.0, 'graus C', 0, TO_DATE('2026-11-12 16:30:00','YYYY-MM-DD HH24:MI:SS'));

-- Sensor Ocupacao UBS (id=3, limite=32 pessoas)
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (3,  5, 'pessoas', 0, TO_DATE('2026-11-12 07:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (3, 18, 'pessoas', 0, TO_DATE('2026-11-12 08:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (3, 33, 'pessoas', 1, TO_DATE('2026-11-12 09:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (3, 27, 'pessoas', 0, TO_DATE('2026-11-12 10:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (3, 14, 'pessoas', 0, TO_DATE('2026-11-12 13:00:00','YYYY-MM-DD HH24:MI:SS'));

-- Sensor Temperatura UBS (id=4, limite=27°C)
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (4, 22.0, 'graus C', 0, TO_DATE('2026-11-12 07:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (4, 24.5, 'graus C', 0, TO_DATE('2026-11-12 09:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (4, 26.8, 'graus C', 0, TO_DATE('2026-11-12 11:00:00','YYYY-MM-DD HH24:MI:SS'));

-- Sensor Ocupacao Lapa (id=5, limite=48 pessoas)
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (5,  8, 'pessoas', 0, TO_DATE('2026-11-12 08:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (5, 22, 'pessoas', 0, TO_DATE('2026-11-12 09:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (5, 51, 'pessoas', 1, TO_DATE('2026-11-12 10:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (5, 39, 'pessoas', 0, TO_DATE('2026-11-12 11:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (5, 15, 'pessoas', 0, TO_DATE('2026-11-12 15:00:00','YYYY-MM-DD HH24:MI:SS'));

-- Sensor Temperatura Lapa (id=6, limite=27°C)
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (6, 20.0, 'graus C', 0, TO_DATE('2026-11-12 08:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (6, 25.0, 'graus C', 0, TO_DATE('2026-11-12 10:00:00','YYYY-MM-DD HH24:MI:SS'));
INSERT INTO TB_LEITURA_SENSOR (sensor_id, valor_medido, unidade_medida, alerta_disparado, data_hora) VALUES (6, 26.5, 'graus C', 0, TO_DATE('2026-11-12 12:00:00','YYYY-MM-DD HH24:MI:SS'));

COMMIT;
