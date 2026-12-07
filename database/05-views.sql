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

-- Itens de produtos vendidos em vendas concluídas, com a data da venda para filtrar o período.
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
