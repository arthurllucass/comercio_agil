CREATE OR REPLACE VIEW vw_faturamento_diario AS
SELECT
    v.data_venda::date AS data,
    COUNT(*) AS quantidade_vendas,
    SUM(v.valor_total) AS valor_faturado,
    ROUND(SUM(v.valor_total) / COUNT(*), 2) AS ticket_medio
FROM vendas v
WHERE v.status = 'CONCLUIDA'
GROUP BY v.data_venda::date;

CREATE OR REPLACE VIEW vw_produtos_vendidos_diario AS
SELECT
    v.data_venda::date AS data,
    p.id AS produto_id,
    p.nome,
    SUM(i.quantidade) AS quantidade_vendida,
    SUM(i.subtotal) AS valor_vendido,
    COUNT(DISTINCT v.id) AS numero_vendas
FROM itens_venda i
JOIN vendas v ON v.id = i.venda_id
JOIN produtos p ON p.id = i.produto_id
WHERE v.status = 'CONCLUIDA'
GROUP BY v.data_venda::date, p.id, p.nome;

CREATE OR REPLACE VIEW vw_estoque_abaixo_minimo AS
SELECT
    p.id AS produto_id,
    p.uuid,
    p.nome,
    p.quantidade_estoque,
    p.estoque_minimo,
    p.estoque_minimo - p.quantidade_estoque AS quantidade_faltante
FROM produtos p
WHERE p.status = 'ATIVO'
  AND p.quantidade_estoque <= p.estoque_minimo;

CREATE OR REPLACE VIEW vw_despesas_periodo AS
SELECT
    d.id,
    d.valor,
    d.data_despesa
FROM despesas d;
