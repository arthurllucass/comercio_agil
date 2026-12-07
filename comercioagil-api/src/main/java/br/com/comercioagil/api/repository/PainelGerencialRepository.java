package br.com.comercioagil.api.repository;

import br.com.comercioagil.api.dto.painelgerencial.response.ProdutoEstoqueBaixoDTO;
import br.com.comercioagil.api.dto.painelgerencial.response.ProdutoMaisVendidoDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PainelGerencialRepository {

    private static final String SQL_FATURAMENTO = """
            SELECT COALESCE(SUM(valor_total), 0)
            FROM vw_faturamento_periodo
            WHERE data_venda >= ? AND data_venda < ?
            """;

    private static final String SQL_DESPESAS = """
            SELECT COALESCE(SUM(valor), 0)
            FROM vw_despesas_periodo
            WHERE data_despesa >= ? AND data_despesa <= ?
            """;

    private static final String SQL_PRODUTOS_MAIS_VENDIDOS = """
            SELECT produto_id, produto_nome, SUM(quantidade) AS quantidade_vendida
            FROM vw_produtos_mais_vendidos
            WHERE data_venda >= ? AND data_venda < ?
            GROUP BY produto_id, produto_nome
            ORDER BY quantidade_vendida DESC, produto_nome
            """;

    private static final String SQL_PRODUTOS_ESTOQUE_BAIXO = """
            SELECT id, nome, quantidade_estoque, estoque_minimo
            FROM vw_produtos_estoque_baixo
            ORDER BY nome
            """;

    private final JdbcTemplate jdbcTemplate;

    public PainelGerencialRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public BigDecimal somarFaturamento(LocalDateTime inicio, LocalDateTime fimExclusivo) {
        return jdbcTemplate.queryForObject(SQL_FATURAMENTO, BigDecimal.class, inicio, fimExclusivo);
    }

    public BigDecimal somarDespesas(LocalDate dataInicio, LocalDate dataFim) {
        return jdbcTemplate.queryForObject(SQL_DESPESAS, BigDecimal.class, dataInicio, dataFim);
    }

    public List<ProdutoMaisVendidoDTO> buscarProdutosMaisVendidos(LocalDateTime inicio, LocalDateTime fimExclusivo) {
        return jdbcTemplate.query(
                SQL_PRODUTOS_MAIS_VENDIDOS,
                (rs, rowNum) -> new ProdutoMaisVendidoDTO(
                        rs.getLong("produto_id"), rs.getString("produto_nome"), rs.getLong("quantidade_vendida")),
                inicio,
                fimExclusivo);
    }

    public List<ProdutoEstoqueBaixoDTO> buscarProdutosEstoqueBaixo() {
        return jdbcTemplate.query(
                SQL_PRODUTOS_ESTOQUE_BAIXO,
                (rs, rowNum) -> new ProdutoEstoqueBaixoDTO(
                        rs.getLong("id"),
                        rs.getString("nome"),
                        rs.getInt("quantidade_estoque"),
                        rs.getInt("estoque_minimo")));
    }
}
