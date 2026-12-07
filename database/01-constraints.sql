
CREATE UNIQUE INDEX IF NOT EXISTS uk_alerta_reposicao_ativo
ON alertas (produto_id)
WHERE tipo = 'REPOSICAO' AND status = 'ATIVO';

ALTER TABLE itens_venda DROP CONSTRAINT IF EXISTS ck_itens_venda_produto_ou_servico;
ALTER TABLE itens_venda ADD CONSTRAINT ck_itens_venda_produto_ou_servico
    CHECK ((produto_id IS NULL) <> (servico_id IS NULL));

ALTER TABLE itens_venda DROP CONSTRAINT IF EXISTS ck_itens_venda_quantidade;
ALTER TABLE itens_venda ADD CONSTRAINT ck_itens_venda_quantidade
    CHECK (quantidade > 0);

ALTER TABLE itens_venda DROP CONSTRAINT IF EXISTS ck_itens_venda_preco_unitario;
ALTER TABLE itens_venda ADD CONSTRAINT ck_itens_venda_preco_unitario
    CHECK (preco_unitario >= 0);

ALTER TABLE itens_venda DROP CONSTRAINT IF EXISTS ck_itens_venda_subtotal;
ALTER TABLE itens_venda ADD CONSTRAINT ck_itens_venda_subtotal
    CHECK (subtotal = quantidade * preco_unitario);

ALTER TABLE vendas DROP CONSTRAINT IF EXISTS ck_vendas_valor_total;
ALTER TABLE vendas ADD CONSTRAINT ck_vendas_valor_total
    CHECK (valor_total >= 0);

ALTER TABLE produtos DROP CONSTRAINT IF EXISTS ck_produtos_preco;
ALTER TABLE produtos ADD CONSTRAINT ck_produtos_preco
    CHECK (preco >= 0);

ALTER TABLE produtos DROP CONSTRAINT IF EXISTS ck_produtos_quantidade_estoque;
ALTER TABLE produtos ADD CONSTRAINT ck_produtos_quantidade_estoque
    CHECK (quantidade_estoque >= 0);

ALTER TABLE produtos DROP CONSTRAINT IF EXISTS ck_produtos_estoque_minimo;
ALTER TABLE produtos ADD CONSTRAINT ck_produtos_estoque_minimo
    CHECK (estoque_minimo >= 0);

ALTER TABLE servicos DROP CONSTRAINT IF EXISTS ck_servicos_preco;
ALTER TABLE servicos ADD CONSTRAINT ck_servicos_preco
    CHECK (preco >= 0);

ALTER TABLE movimentacoes_estoque DROP CONSTRAINT IF EXISTS ck_movimentacoes_estoque_quantidade;
ALTER TABLE movimentacoes_estoque ADD CONSTRAINT ck_movimentacoes_estoque_quantidade
    CHECK (quantidade > 0);

ALTER TABLE despesas DROP CONSTRAINT IF EXISTS ck_despesas_valor;
ALTER TABLE despesas ADD CONSTRAINT ck_despesas_valor
    CHECK (valor > 0);

ALTER TABLE despesas DROP CONSTRAINT IF EXISTS ck_despesas_data_pagamento;
ALTER TABLE despesas ADD CONSTRAINT ck_despesas_data_pagamento
    CHECK (
        (status_pagamento = 'PAGO' AND data_pagamento IS NOT NULL)
        OR (status_pagamento = 'PENDENTE' AND data_pagamento IS NULL)
    );

ALTER TABLE clientes DROP CONSTRAINT IF EXISTS ck_clientes_uf;
ALTER TABLE clientes ADD CONSTRAINT ck_clientes_uf
    CHECK (uf IN ('AC', 'AL', 'AP', 'AM', 'BA', 'CE', 'DF', 'ES', 'GO', 'MA', 'MT', 'MS', 'MG', 'PA',
                  'PB', 'PR', 'PE', 'PI', 'RJ', 'RN', 'RS', 'RO', 'RR', 'SC', 'SP', 'SE', 'TO'));

ALTER TABLE fornecedores DROP CONSTRAINT IF EXISTS ck_fornecedores_uf;
ALTER TABLE fornecedores ADD CONSTRAINT ck_fornecedores_uf
    CHECK (uf IN ('AC', 'AL', 'AP', 'AM', 'BA', 'CE', 'DF', 'ES', 'GO', 'MA', 'MT', 'MS', 'MG', 'PA',
                  'PB', 'PR', 'PE', 'PI', 'RJ', 'RN', 'RS', 'RO', 'RR', 'SC', 'SP', 'SE', 'TO'));

ALTER TABLE usuarios ALTER COLUMN status SET DEFAULT 'ATIVO';
ALTER TABLE categorias ALTER COLUMN status SET DEFAULT 'ATIVO';
ALTER TABLE produtos ALTER COLUMN status SET DEFAULT 'ATIVO';
ALTER TABLE servicos ALTER COLUMN status SET DEFAULT 'ATIVO';
ALTER TABLE clientes ALTER COLUMN status SET DEFAULT 'ATIVO';
ALTER TABLE fornecedores ALTER COLUMN status SET DEFAULT 'ATIVO';
ALTER TABLE alertas ALTER COLUMN status SET DEFAULT 'ATIVO';
ALTER TABLE vendas ALTER COLUMN status SET DEFAULT 'CONCLUIDA';

ALTER TABLE vendas ALTER COLUMN status_pagamento SET DEFAULT 'PENDENTE';
ALTER TABLE despesas ALTER COLUMN status_pagamento SET DEFAULT 'PENDENTE';

ALTER TABLE usuarios ALTER COLUMN data_criacao SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE produtos ALTER COLUMN data_criacao SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE servicos ALTER COLUMN data_criacao SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE clientes ALTER COLUMN data_criacao SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE fornecedores ALTER COLUMN data_criacao SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE despesas ALTER COLUMN data_criacao SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE vendas ALTER COLUMN data_venda SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE movimentacoes_estoque ALTER COLUMN data_movimentacao SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE alertas ALTER COLUMN data_geracao SET DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE produtos ALTER COLUMN quantidade_estoque SET DEFAULT 0;
ALTER TABLE produtos ALTER COLUMN estoque_minimo SET DEFAULT 0;
ALTER TABLE alertas ALTER COLUMN visualizado SET DEFAULT false;