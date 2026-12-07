
-- Vendas concluídas, para calcular o faturamento por período.
CREATE OR REPLACE VIEW vw_faturamento_periodo AS
SELECT
    v.id,
    v.data_venda,
    v.valor_total
FROM vendas v
WHERE v.status = 'CONCLUIDA';

-- Despesas registradas, pagas ou pendentes, para somar por período.
CREATE OR REPLACE VIEW vw_despesas_periodo AS
SELECT
    d.id,
    d.valor,
    d.data_despesa
FROM despesas d;

-- Itens de produtos vendidos em vendas concluídas.
CREATE OR REPLACE VIEW vw_produtos_mais_vendidos AS
SELECT
    v.data_venda,
    p.id AS produto_id,
    p.nome AS produto_nome,
    iv.quantidade
FROM itens_venda iv
JOIN vendas v ON v.id = iv.venda_id
JOIN produtos p ON p.id = iv.produto_id
WHERE v.status = 'CONCLUIDA';

-- Produtos ativos com saldo atual menor ou igual ao estoque mínimo.
CREATE OR REPLACE VIEW vw_produtos_estoque_baixo AS
SELECT
    p.id,
    p.nome,
    p.quantidade_estoque,
    p.estoque_minimo
FROM produtos p
WHERE p.status = 'ATIVO'
  AND p.quantidade_estoque <= p.estoque_minimo;

-- Faturamento diário das vendas concluídas.
CREATE OR REPLACE VIEW vw_faturamento_diario AS
SELECT
    v.data_venda::date AS data,
    COUNT(*) AS quantidade_vendas,
    SUM(v.valor_total) AS valor_faturado,
    ROUND(SUM(v.valor_total) / COUNT(*), 2) AS ticket_medio
FROM vendas v
WHERE v.status = 'CONCLUIDA'
GROUP BY v.data_venda::date;

-- Produtos vendidos diariamente.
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

-- Produtos com estoque abaixo ou igual ao mínimo.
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
