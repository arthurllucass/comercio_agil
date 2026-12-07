CREATE UNIQUE INDEX IF NOT EXISTS uk_alerta_reposicao_ativo
ON alertas (produto_id)
WHERE tipo = 'REPOSICAO' AND status = 'ATIVO';
