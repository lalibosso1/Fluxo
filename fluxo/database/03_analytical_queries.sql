-- ============================================================
-- FLUXO - CitizenTech Global Solution 2026/2 - FIAP
-- Script 03: Consultas Analiticas (DML - SELECT)
-- SGBD: Oracle Database (12c R2 ou superior)
-- Executar APOS os scripts 01 e 02.
-- ============================================================

-- ============================================================
-- CONSULTA 1: Tempo medio de espera e de atendimento por
--             servico e unidade
-- Oracle: subtrai DATEs para obter dias -> multiplica por 1440 para minutos
-- ============================================================
SELECT
    u.nome                                                            AS unidade,
    s.nome                                                            AS servico,
    COUNT(DISTINCT a.id)                                              AS total_finalizadas,
    ROUND(AVG(
        (ef_chamada.data_hora - ef_criada.data_hora) * 1440
    ), 1)                                                             AS tempo_medio_espera_min,
    ROUND(AVG(
        (ef_fim.data_hora - ef_inicio.data_hora) * 1440
    ), 1)                                                             AS tempo_medio_atendimento_min
FROM
    TB_ATENDIMENTO a
    JOIN TB_UNIDADE_SERVICO us ON a.unidade_servico_id = us.id
    JOIN TB_UNIDADE          u  ON us.unidade_id        = u.id
    JOIN TB_SERVICO          s  ON us.servico_id        = s.id
    LEFT JOIN TB_EVENTO_FILA ef_criada  ON ef_criada.atendimento_id  = a.id
                                       AND ef_criada.tipo_evento     = 'CRIADA'
    LEFT JOIN TB_EVENTO_FILA ef_chamada ON ef_chamada.atendimento_id = a.id
                                       AND ef_chamada.tipo_evento    = 'CHAMADA'
    LEFT JOIN TB_EVENTO_FILA ef_inicio  ON ef_inicio.atendimento_id  = a.id
                                       AND ef_inicio.tipo_evento     = 'ATENDIMENTO_INICIADO'
    LEFT JOIN TB_EVENTO_FILA ef_fim     ON ef_fim.atendimento_id     = a.id
                                       AND ef_fim.tipo_evento        = 'ATENDIMENTO_FINALIZADO'
WHERE
    a.status = 'FINALIZADO'
GROUP BY
    u.id, u.nome, s.id, s.nome
ORDER BY
    u.nome, s.nome;


-- ============================================================
-- CONSULTA 2: Taxa de cancelamento e taxa de conclusao por
--             unidade (SUM(CASE WHEN) + ROUND)
-- ============================================================
SELECT
    u.nome                                                            AS unidade,
    COUNT(a.id)                                                       AS total_senhas_emitidas,
    SUM(CASE WHEN a.status = 'FINALIZADO'                 THEN 1 ELSE 0 END) AS total_finalizadas,
    SUM(CASE WHEN a.status = 'CANCELADO'                  THEN 1 ELSE 0 END) AS total_canceladas,
    SUM(CASE WHEN a.status IN ('AGUARDANDO','CHAMADO',
                               'EM_ATENDIMENTO')          THEN 1 ELSE 0 END) AS total_em_andamento,
    ROUND(
        SUM(CASE WHEN a.status = 'CANCELADO' THEN 1 ELSE 0 END)
        / COUNT(a.id) * 100
    , 1)                                                              AS taxa_cancelamento_pct
FROM
    TB_ATENDIMENTO a
    JOIN TB_UNIDADE_SERVICO us ON a.unidade_servico_id = us.id
    JOIN TB_UNIDADE          u  ON us.unidade_id        = u.id
GROUP BY
    u.id, u.nome
ORDER BY
    total_senhas_emitidas DESC;


-- ============================================================
-- CONSULTA 3: Pico de atendimento por faixa de horario
-- Oracle: EXTRACT(HOUR FROM CAST(data AS TIMESTAMP)) 
-- ============================================================
SELECT
    u.nome                                                   AS unidade,
    EXTRACT(HOUR FROM CAST(a.criado_em AS TIMESTAMP))        AS hora_emissao,
    COUNT(a.id)                                              AS qtd_senhas_emitidas
FROM
    TB_ATENDIMENTO a
    JOIN TB_UNIDADE_SERVICO us ON a.unidade_servico_id = us.id
    JOIN TB_UNIDADE          u  ON us.unidade_id        = u.id
GROUP BY
    u.id, u.nome,
    EXTRACT(HOUR FROM CAST(a.criado_em AS TIMESTAMP))
ORDER BY
    u.nome, hora_emissao;


-- ============================================================
-- CONSULTA 4: Media e pico de ocupacao dos sensores IoT por
--             unidade e tipo de sensor (AVG + MAX + MIN + SUM)
-- ============================================================
SELECT
    u.nome                              AS unidade,
    sen.tipo_sensor,
    COUNT(ls.id)                        AS total_leituras,
    MIN(ls.valor_medido)                AS valor_minimo,
    ROUND(AVG(ls.valor_medido), 1)      AS media,
    MAX(ls.valor_medido)                AS valor_maximo,
    sen.limite_alerta                   AS limite_configurado,
    SUM(ls.alerta_disparado)            AS total_alertas_disparados,
    ROUND(
        SUM(ls.alerta_disparado) / COUNT(ls.id) * 100
    , 1)                                AS pct_leituras_em_alerta
FROM
    TB_LEITURA_SENSOR ls
    JOIN TB_SENSOR   sen ON ls.sensor_id   = sen.id
    JOIN TB_UNIDADE  u   ON sen.unidade_id = u.id
GROUP BY
    u.id, u.nome, sen.id, sen.tipo_sensor, sen.limite_alerta
ORDER BY
    u.nome, sen.tipo_sensor;


-- ============================================================
-- CONSULTA 5: Ranking diario de unidades mais demandadas
--             usando DENSE_RANK() OVER (window function - Oracle 12c+)
-- ============================================================
SELECT
    ranking,
    unidade,
    data_referencia,
    total_senhas_emitidas,
    total_finalizadas,
    total_canceladas
FROM (
    SELECT
        DENSE_RANK() OVER (
            PARTITION BY TRUNC(a.criado_em)
            ORDER BY COUNT(a.id) DESC
        )                                                           AS ranking,
        u.nome                                                      AS unidade,
        TRUNC(a.criado_em)                                          AS data_referencia,
        COUNT(a.id)                                                 AS total_senhas_emitidas,
        SUM(CASE WHEN a.status = 'FINALIZADO' THEN 1 ELSE 0 END)   AS total_finalizadas,
        SUM(CASE WHEN a.status = 'CANCELADO'  THEN 1 ELSE 0 END)   AS total_canceladas
    FROM
        TB_ATENDIMENTO a
        JOIN TB_UNIDADE_SERVICO us ON a.unidade_servico_id = us.id
        JOIN TB_UNIDADE          u  ON us.unidade_id        = u.id
    GROUP BY
        TRUNC(a.criado_em), u.id, u.nome
)
ORDER BY
    data_referencia, ranking;
