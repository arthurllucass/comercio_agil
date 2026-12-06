-- Cria uma trigger para validar se a categoria do produto é do tipo PRODUTO.
-- Executada antes de inserir ou alterar a categoria de um produto.
DROP TRIGGER IF EXISTS trg_validar_categoria_produto ON produtos;

CREATE TRIGGER trg_validar_categoria_produto
BEFORE INSERT OR UPDATE OF categoria_id ON produtos
FOR EACH ROW
EXECUTE FUNCTION fn_validar_categoria_produto();


-- Cria uma trigger para validar se a categoria do serviço é do tipo SERVICO.
-- Executada antes de inserir ou alterar a categoria de um serviço.
DROP TRIGGER IF EXISTS trg_validar_categoria_servico ON servicos;

CREATE TRIGGER trg_validar_categoria_servico
BEFORE INSERT OR UPDATE OF categoria_id ON servicos
FOR EACH ROW
EXECUTE FUNCTION fn_validar_categoria_servico();


-- Cria uma trigger para validar se a categoria da despesa é do tipo DESPESA.
-- Executada antes de inserir ou alterar a categoria de uma despesa.
DROP TRIGGER IF EXISTS trg_validar_categoria_despesa ON despesas;

CREATE TRIGGER trg_validar_categoria_despesa
BEFORE INSERT OR UPDATE OF categoria_id ON despesas
FOR EACH ROW
EXECUTE FUNCTION fn_validar_categoria_despesa();