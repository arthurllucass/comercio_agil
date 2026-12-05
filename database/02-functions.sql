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