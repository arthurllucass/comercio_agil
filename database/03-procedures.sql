CREATE OR REPLACE PROCEDURE gerar_alertas_reposicao(p_produto_id BIGINT)
LANGUAGE plpgsql
AS $$
DECLARE
    v_nome VARCHAR;
    v_quantidade_estoque INTEGER;
    v_estoque_minimo INTEGER;
    v_status VARCHAR;
    v_descricao TEXT;
BEGIN
    SELECT nome, quantidade_estoque, estoque_minimo, status
    INTO v_nome, v_quantidade_estoque, v_estoque_minimo, v_status
    FROM produtos
    WHERE id = p_produto_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Produto % não encontrado', p_produto_id;
    END IF;

    IF v_status = 'ATIVO' AND v_quantidade_estoque <= v_estoque_minimo THEN
        v_descricao := 'Estoque atual: ' || v_quantidade_estoque
                || '. Estoque mínimo: ' || v_estoque_minimo
                || '. Regra aplicada: alerta gerado quando o estoque atual é menor ou igual ao estoque mínimo ('
                || v_quantidade_estoque || ' <= ' || v_estoque_minimo || ').'
                || ' Recomendação: repor o estoque do produto.';

        UPDATE alertas
        SET visualizado = CASE WHEN descricao IS DISTINCT FROM v_descricao THEN FALSE ELSE visualizado END,
            descricao = v_descricao
        WHERE produto_id = p_produto_id
          AND tipo = 'REPOSICAO'
          AND status = 'ATIVO';

        IF NOT FOUND THEN
            INSERT INTO alertas (produto_id, tipo, titulo, descricao, data_geracao, visualizado, status)
            VALUES (
                p_produto_id,
                'REPOSICAO',
                LEFT('Reposição de estoque: ' || v_nome, 150),
                v_descricao,
                CURRENT_TIMESTAMP,
                FALSE,
                'ATIVO'
            );
        END IF;
    ELSE
        UPDATE alertas
        SET status = 'INATIVO'
        WHERE produto_id = p_produto_id
          AND tipo = 'REPOSICAO'
          AND status = 'ATIVO';
    END IF;
END;
$$;
