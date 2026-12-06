-- Impede que um produto tenha mais de um alerta de reposição ativo.
-- Alertas inativos e alertas de outros tipos não são afetados.
CREATE UNIQUE INDEX IF NOT EXISTS uk_alerta_reposicao_ativo
ON alertas (produto_id)
WHERE tipo = 'REPOSICAO' AND status = 'ATIVO';