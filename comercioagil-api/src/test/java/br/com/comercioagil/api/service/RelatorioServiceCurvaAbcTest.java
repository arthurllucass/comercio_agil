package br.com.comercioagil.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import br.com.comercioagil.api.dto.venda.filter.CurvaAbcFilterDTO;
import br.com.comercioagil.api.dto.venda.response.CurvaAbcResponseDTO;
import br.com.comercioagil.api.dto.venda.response.ItemCurvaAbcResponseDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=none")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(RelatorioService.class)
class RelatorioServiceCurvaAbcTest {

    private static final LocalDate JANEIRO_INICIO = LocalDate.of(2099, 1, 1);
    private static final LocalDate JANEIRO_FIM = LocalDate.of(2099, 1, 31);
    private static final LocalDate FEVEREIRO_FIM = LocalDate.of(2099, 2, 28);

    @Autowired
    private RelatorioService relatorioService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String sufixo;
    private Long categoriaId;
    private Long clienteId;
    private Long usuarioId;

    @BeforeEach
    void prepararDados() {
        Boolean funcaoInstalada = jdbcTemplate.queryForObject(
                "select exists (select 1 from pg_proc where proname = 'fn_classificar_abc')", Boolean.class);
        assumeTrue(
                Boolean.TRUE.equals(funcaoInstalada),
                "Execute database/02-functions.sql antes deste teste para instalar a fn_classificar_abc");

        sufixo = UUID.randomUUID().toString().substring(0, 8);
        categoriaId = inserirCategoria();
        clienteId = inserirCliente();
        usuarioId = inserirUsuario();

        Long notebook = inserirProduto("AVL Notebook Inspiron 15");
        Long ssd = inserirProduto("AVL SSD 480 GB");
        Long headset = inserirProduto("AVL Headset gamer");
        Long teclado = inserirProduto("AVL Teclado mecanico");
        Long mouse = inserirProduto("AVL Mouse sem fio");
        Long caboB = inserirProduto("AVL Cabo HDMI B");
        Long caboA = inserirProduto("AVL Cabo HDMI A");
        Long somenteCancelado = inserirProduto("AVL Produto cancelado");

        Long venda1 = inserirVenda(LocalDateTime.of(2099, 1, 5, 10, 0), "CONCLUIDA");
        inserirItem(venda1, notebook, 2, "21000.00");
        inserirItem(venda1, mouse, 10, "300.00");
        inserirItem(venda1, caboB, 10, "150.00");

        Long venda2 = inserirVenda(LocalDateTime.of(2099, 1, 18, 15, 30), "CONCLUIDA");
        inserirItem(venda2, ssd, 3, "3000.00");
        inserirItem(venda2, teclado, 8, "500.00");
        inserirItem(venda2, caboA, 5, "300.00");

        Long venda3 = inserirVenda(LocalDateTime.of(2099, 1, 31, 23, 59), "CONCLUIDA");
        inserirItem(venda3, headset, 14, "500.00");
        inserirItem(venda3, teclado, 4, "500.00");

        Long cancelada = inserirVenda(LocalDateTime.of(2099, 1, 20, 9, 0), "CANCELADA");
        inserirItem(cancelada, somenteCancelado, 1, "99999.00");
        inserirItem(cancelada, notebook, 5, "21000.00");

        Long fevereiro = inserirVenda(LocalDateTime.of(2099, 2, 10, 11, 0), "CONCLUIDA");
        inserirItem(fevereiro, mouse, 200, "300.00");
        inserirItem(fevereiro, caboA, 1, "1500.00");
    }

    @Test
    void curvaAbcDoPeriodoIgualAFuncaoSql() {
        CurvaAbcResponseDTO resposta = relatorioService.curvaAbc(new CurvaAbcFilterDTO(JANEIRO_INICIO, JANEIRO_FIM));

        assertIgualAFuncaoSql(resposta, JANEIRO_INICIO, JANEIRO_FIM);
        assertThat(nomes(resposta))
                .containsExactly(
                        "AVL Notebook Inspiron 15",
                        "AVL SSD 480 GB",
                        "AVL Headset gamer",
                        "AVL Teclado mecanico",
                        "AVL Mouse sem fio",
                        "AVL Cabo HDMI A",
                        "AVL Cabo HDMI B");
        assertThat(resposta.produtos())
                .extracting(ItemCurvaAbcResponseDTO::classe)
                .containsExactly("A", "A", "A", "B", "B", "C", "C");
        assertThat(resposta.valorTotal()).isEqualByComparingTo("70000.00");
    }

    @Test
    void periodoComOutrosDadosIgualAFuncaoSql() {
        CurvaAbcResponseDTO resposta = relatorioService.curvaAbc(new CurvaAbcFilterDTO(JANEIRO_INICIO, FEVEREIRO_FIM));

        assertIgualAFuncaoSql(resposta, JANEIRO_INICIO, FEVEREIRO_FIM);
        assertThat(nomes(resposta)).startsWith("AVL Mouse sem fio", "AVL Notebook Inspiron 15");
        assertThat(nomes(resposta)).containsSubsequence("AVL Cabo HDMI A", "AVL Cabo HDMI B");
    }

    @Test
    void periodoSemVendasIgualAFuncaoSql() {
        LocalDate inicio = LocalDate.of(2099, 6, 1);
        LocalDate fim = LocalDate.of(2099, 6, 30);

        CurvaAbcResponseDTO resposta = relatorioService.curvaAbc(new CurvaAbcFilterDTO(inicio, fim));

        assertIgualAFuncaoSql(resposta, inicio, fim);
        assertThat(resposta.produtos()).isEmpty();
        assertThat(resposta.totalProdutos()).isZero();
        assertThat(resposta.valorTotal()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    private void assertIgualAFuncaoSql(CurvaAbcResponseDTO resposta, LocalDate inicio, LocalDate fim) {
        List<LinhaAbc> esperadas = jdbcTemplate.query(
                """
                select posicao, produto_id, nome, quantidade_vendida, valor_vendido,
                    participacao, participacao_acumulada, classe
                from fn_classificar_abc(?, ?)
                order by posicao
                """,
                (rs, rowNum) -> new LinhaAbc(
                        rs.getInt("posicao"),
                        rs.getLong("produto_id"),
                        rs.getString("nome"),
                        rs.getLong("quantidade_vendida"),
                        rs.getBigDecimal("valor_vendido"),
                        rs.getBigDecimal("participacao"),
                        rs.getBigDecimal("participacao_acumulada"),
                        rs.getString("classe").trim()),
                inicio,
                fim);

        assertThat(resposta.totalProdutos()).isEqualTo(esperadas.size());
        assertThat(resposta.produtos()).hasSameSizeAs(esperadas);

        BigDecimal totalEsperado =
                esperadas.stream().map(LinhaAbc::valorVendido).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(resposta.valorTotal()).isEqualByComparingTo(totalEsperado);

        for (int i = 0; i < esperadas.size(); i++) {
            LinhaAbc esperada = esperadas.get(i);
            ItemCurvaAbcResponseDTO obtido = resposta.produtos().get(i);

            assertThat(obtido.posicao()).isEqualTo(esperada.posicao());
            assertThat(obtido.produtoId()).isEqualTo(esperada.produtoId());
            assertThat(obtido.nome()).isEqualTo(esperada.nome());
            assertThat(obtido.quantidadeVendida()).isEqualTo(esperada.quantidadeVendida());
            assertThat(obtido.valorVendido()).isEqualByComparingTo(esperada.valorVendido());
            assertThat(obtido.participacao()).isEqualByComparingTo(esperada.participacao());
            assertThat(obtido.participacaoAcumulada()).isEqualByComparingTo(esperada.participacaoAcumulada());
            assertThat(obtido.classe()).isEqualTo(esperada.classe());
        }
    }

    private List<String> nomes(CurvaAbcResponseDTO resposta) {
        return resposta.produtos().stream()
                .map(ItemCurvaAbcResponseDTO::nome)
                .filter(nome -> nome.startsWith("AVL "))
                .toList();
    }

    private Long inserirCategoria() {
        return jdbcTemplate.queryForObject(
                "insert into categorias (nome, descricao, tipo, status) values (?, ?, 'PRODUTO', 'ATIVO') returning id",
                Long.class,
                "Categoria AVL " + sufixo,
                "Categoria fictícia do teste da curva ABC");
    }

    private Long inserirCliente() {
        return jdbcTemplate.queryForObject("""
                insert into clientes (nome, documento, tipo, telefone, cep, logradouro, numero, bairro, cidade, uf,
                    status, data_criacao)
                values (?, ?, 'PESSOA_FISICA', '62999990000', '74000000', 'Rua Teste', '1', 'Centro', 'Goiânia',
                    'GO', 'ATIVO', current_timestamp)
                returning id
                """, Long.class, "Cliente AVL " + sufixo, documentoFicticio());
    }

    private Long inserirUsuario() {
        return jdbcTemplate.queryForObject(
                """
                insert into usuarios (nome, cpf, email, senha, role, status, data_criacao)
                values (?, ?, ?, 'senha-ficticia-sem-uso', 'OPERADOR', 'ATIVO', current_timestamp)
                returning id
                """, Long.class, "Usuário AVL " + sufixo, documentoFicticio(), "avl-" + sufixo + "@comercioagil.test");
    }

    private Long inserirProduto(String nome) {
        return jdbcTemplate.queryForObject("""
                insert into produtos (uuid, nome, descricao, preco, quantidade_estoque, estoque_minimo,
                    categoria_id, status, data_criacao)
                values (?, ?, 'Produto fictício do teste da curva ABC', 100.00, 0, 0, ?, 'ATIVO', current_timestamp)
                returning id
                """, Long.class, UUID.randomUUID(), nome, categoriaId);
    }

    private Long inserirVenda(LocalDateTime dataVenda, String status) {
        return jdbcTemplate.queryForObject("""
                insert into vendas (cliente_id, usuario_id, data_venda, valor_total, status, status_pagamento)
                values (?, ?, ?, 0, ?, 'PAGO')
                returning id
                """, Long.class, clienteId, usuarioId, dataVenda, status);
    }

    private void inserirItem(Long vendaId, Long produtoId, int quantidade, String precoUnitario) {
        BigDecimal preco = new BigDecimal(precoUnitario);
        jdbcTemplate.update("""
                insert into itens_venda (venda_id, produto_id, quantidade, preco_unitario, subtotal)
                values (?, ?, ?, ?, ?)
                """, vendaId, produtoId, quantidade, preco, preco.multiply(BigDecimal.valueOf(quantidade)));
    }

    private String documentoFicticio() {
        return String.valueOf(Math.abs(UUID.randomUUID().getMostSignificantBits()))
                .concat("00000000000")
                .substring(0, 11);
    }

    private record LinhaAbc(
            Integer posicao,
            Long produtoId,
            String nome,
            Long quantidadeVendida,
            BigDecimal valorVendido,
            BigDecimal participacao,
            BigDecimal participacaoAcumulada,
            String classe) {}
}
