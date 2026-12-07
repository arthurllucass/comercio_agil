-- Valida se a categoria utilizada no produto é do tipo PRODUTO.
-- Impede o cadastro ou alteração caso a categoria seja de outro tipo.
CREATE OR REPLACE FUNCTION fn_validar_categoria_produto()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_tipo VARCHAR;
BEGIN
    SELECT tipo INTO v_tipo FROM categorias WHERE id = NEW.categoria_id;

    IF v_tipo IS DISTINCT FROM 'PRODUTO' THEN
        RAISE EXCEPTION 'Produto exige uma categoria do tipo PRODUTO';
    END IF;

    RETURN NEW;
END;
$$;


-- Valida se a categoria utilizada no serviço é do tipo SERVICO.
-- Impede o cadastro ou alteração caso a categoria seja de outro tipo.
CREATE OR REPLACE FUNCTION fn_validar_categoria_servico()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_tipo VARCHAR;
BEGIN
    SELECT tipo INTO v_tipo FROM categorias WHERE id = NEW.categoria_id;

    IF v_tipo IS DISTINCT FROM 'SERVICO' THEN
        RAISE EXCEPTION 'Serviço exige uma categoria do tipo SERVICO';
    END IF;

    RETURN NEW;
END;
$$;


-- Valida se a categoria utilizada na despesa é do tipo DESPESA.
-- Impede o cadastro ou alteração caso a categoria seja de outro tipo.
CREATE OR REPLACE FUNCTION fn_validar_categoria_despesa()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_tipo VARCHAR;
BEGIN
    SELECT tipo INTO v_tipo FROM categorias WHERE id = NEW.categoria_id;

    IF v_tipo IS DISTINCT FROM 'DESPESA' THEN
        RAISE EXCEPTION 'Despesa exige uma categoria do tipo DESPESA';
    END IF;

    RETURN NEW;
END;
$$;


-- Calcula o total da venda pela soma dos subtotais dos itens (RN-05).
-- Devolve 0 quando a venda não tem itens ou não existe.
CREATE OR REPLACE FUNCTION fn_calcular_total_venda(p_venda_id BIGINT)
RETURNS NUMERIC(12, 2)
LANGUAGE sql
STABLE
AS $$
    SELECT COALESCE(SUM(i.subtotal), 0)::NUMERIC(12, 2)
    FROM itens_venda i
    WHERE i.venda_id = p_venda_id;
$$;


-- Classificação ABC dos produtos vendidos no período (RF-17), com a mesma regra da API:
-- só vendas concluídas, ordem por valor vendido (desc), nome e id, e a classe definida
-- pela participação acumulada antes do produto (abaixo de 80% é A, abaixo de 95% é B, o resto é C).
CREATE OR REPLACE FUNCTION fn_classificar_abc(p_data_inicio DATE, p_data_fim DATE)
RETURNS TABLE (
    posicao INTEGER,
    produto_id BIGINT,
    nome VARCHAR,
    quantidade_vendida BIGINT,
    valor_vendido NUMERIC,
    participacao NUMERIC,
    participacao_acumulada NUMERIC,
    classe CHAR(1)
)
LANGUAGE sql
STABLE
AS $$
    WITH vendidos AS (
        SELECT
            p.id AS id_produto,
            p.nome AS nome_produto,
            SUM(i.quantidade)::BIGINT AS quantidade,
            SUM(i.quantidade * i.preco_unitario) AS valor
        FROM itens_venda i
        JOIN vendas v ON v.id = i.venda_id
        JOIN produtos p ON p.id = i.produto_id
        WHERE v.status = 'CONCLUIDA'
          AND v.data_venda >= p_data_inicio
          AND v.data_venda < p_data_fim + 1
        GROUP BY p.id, p.nome
        HAVING SUM(i.quantidade * i.preco_unitario) > 0
    ),
    acumulados AS (
        SELECT
            vendidos.*,
            SUM(valor) OVER () AS total,
            ROW_NUMBER() OVER ordem AS ordem_produto,
            SUM(valor) OVER (ordem ROWS UNBOUNDED PRECEDING) AS valor_acumulado,
            COALESCE(SUM(valor) OVER (ordem ROWS BETWEEN UNBOUNDED PRECEDING AND 1 PRECEDING), 0)
                AS valor_acumulado_anterior
        FROM vendidos
        WINDOW ordem AS (ORDER BY valor DESC, nome_produto ASC, id_produto ASC)
    )
    SELECT
        ordem_produto::INTEGER,
        id_produto,
        nome_produto,
        quantidade,
        valor,
        ROUND(valor * 100 / total, 2),
        ROUND(valor_acumulado * 100 / total, 2),
        CASE
            WHEN valor_acumulado_anterior * 100 < 80 * total THEN 'A'
            WHEN valor_acumulado_anterior * 100 < 95 * total THEN 'B'
            ELSE 'C'
        END
    FROM acumulados
    ORDER BY ordem_produto;
$$;
